package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 vampire special-text abilities introduced in Wave 11C.
 * <p>
 * Covers 20 Group 2 vampires:
 * <ul>
 *   <li>{@code 200306} Cynthia Ingold (Sabbat; +1 strength vs Camarilla vampire — via {@link VampireCombatRules})</li>
 *   <li>{@code 200318} Danny Larkshill (+1 strength vs younger vampire — via {@link VampireCombatRules})</li>
 *   <li>{@code 200320} Darius Styx (D action: look at 1 random card from another Methuselah's hand; if equipment or retainer, put it on Darius ignoring requirements and cost)</li>
 *   <li>{@code 200328} Dedefra (Independent; +1 strength vs Camarilla vampire — via {@link VampireCombatRules})</li>
 *   <li>{@code 200331} Delilah Monroe (-1 intercept vs older vampires — via {@link VampireActionRules})</li>
 *   <li>{@code 200357} Dominique (D action: put a vandal counter on a location; burn when counters reach printed cost or 1 if costless)</li>
 *   <li>{@code 200358} Dominique (ADV) (unlock phase: burn controlled location to gain X pool = printed cost; MERGED Anarch Baron of Paris)</li>
 *   <li>{@code 200364} Dónal O'Connor (any vampire blocking Dónal burns 1 blood before combat — via {@link VampireActionRules})</li>
 *   <li>{@code 200386} Dragos (does not burn blood to pay the cost of combat cards he plays)</li>
 *   <li>{@code 200395} Dylan (ADV) (+1 stealth when bleeding — via {@link VampireActionRules})</li>
 *   <li>{@code 200405} Egothha (unlock phase: prey burns top card of library; if master, Egothha gains 1 blood — via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200412} Elisabetta Romano (+1 bleed vs Methuselah controlling a ready Ministry — via {@link VampireActionRules})</li>
 *   <li>{@code 200426} Enzo Giovanni (ADV) (polling step: burn 1 blood for +4 votes against; MERGED if referendum fails, prey burns 1 pool — via {@link VampireReferendumRules})</li>
 *   <li>{@code 200433} Erinyi (-1 strength vs Gangrel antitribu — via {@link VampireCombatRules}; Flight)</li>
 *   <li>{@code 200438} Ethan Locke (D action: steal a Discipline master card from another vampire if Ethan does not already possess that Discipline at superior)</li>
 *   <li>{@code 200440} Etrius (+1 stealth D action: steal up to 3 blood from a Tremere vampire)</li>
 *   <li>{@code 200450} Ezmerelda (unlock phase: remove Ezmerelda from the game to gain 11 pool)</li>
 *   <li>{@code 200464} Ferox, The Rock Lord (D action enter combat with a Nosferatu; younger vampires burn 1 blood to attempt to block; cannot commit diablerie; Flight)</li>
 *   <li>{@code 200467} Fidus, The Shrunken Beast (+1 stealth on undirected actions — via {@link VampireActionRules}; Flight)</li>
 *   <li>{@code 200478} François Villon (+1 stealth D action: steal up to 2 blood from a younger vampire)</li>
 * </ul>
 */
public final class VampireWave11CFactories {

    /** Optional serialized card UUID on {@code Darius Styx} ({@code 200320}) to deterministically select the peeked hand card in tests. */
    public static final String DARIUS_FORCED_CARD = "dariusForcedCard";

    /** Serialized integer counting vandal counters placed on a location by {@code Dominique} ({@code 200357}). */
    public static final String VANDAL_COUNTERS = "vandalCounters";

    /** Serialized integer on a {@link ReferendumView} accumulating votes against granted by {@code Enzo Giovanni (ADV)} ({@code 200426}). */
    public static final String ENZO_ADV_AGAINST_VOTES = "enzoAdvAgainstVotes";

    private VampireWave11CFactories() {
    }

    /**
     * Builds the directed hand-peek-and-steal action of {@code Darius Styx} ({@code 200320}): look
     * at 1 random card from another Methuselah's hand; if it is an equipment or retainer card, put
     * it on Darius ignoring requirements and cost.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder dariusLookHandStealAction() {
        String actionId = "200320:look_hand_steal";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Darius Styx: Look at Random Card in Methuselah's Hand")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View darius = action.actingMinion().orElse(null);
                            UUID targetPlayerId = action.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            if (darius == null || targetPlayerId == null || !game.hasView(targetPlayerId)) {
                                return;
                            }
                            PlayerView targetPlayer = game.view().player(targetPlayerId);
                            if (targetPlayer == null || targetPlayer.isOusted() || targetPlayer.hand().isEmpty()) {
                                return;
                            }
                            List<CardView> hand = targetPlayer.hand();
                            CardView picked = darius.optionalId(DARIUS_FORCED_CARD)
                                    .flatMap(forcedId -> hand.stream()
                                            .filter(c -> forcedId.equals(c.id()))
                                            .findFirst())
                                    .orElseGet(() -> hand.get(ThreadLocalRandom.current().nextInt(hand.size())));
                            darius.set(DARIUS_FORCED_CARD, (UUID) null);
                            Optional<Card> cardOpt = picked.optionalCard();
                            if (cardOpt.isEmpty()) {
                                return;
                            }
                            Card card = cardOpt.get();
                            boolean isRetainer = "Retainer".equalsIgnoreCase(card.get(Card.TYPE));
                            boolean isEquipOrRetainer = "Equipment".equalsIgnoreCase(card.get(Card.TYPE))
                                    || isRetainer;
                            if (!isEquipOrRetainer
                                    || Boolean.parseBoolean(darius.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
                                return;
                            }
                            UUID dariusCtrlId = darius.controllerId();
                            picked.set(Attributes.CONTROLLER, dariusCtrlId);
                            if (isRetainer) {
                                int life = Math.max(1, CardCostCalculator.parsePrintedCost(card, Card.LIFE));
                                picked.set(Attributes.LIFE, life);
                            }
                            picked.moveTo(Region.IN_PLAY);
                            darius.attachView(picked);
                            game.checkContest(picked);
                            targetPlayer.reconcile();
                            PlayerView dariusCtrl = game.view().player(dariusCtrlId);
                            if (dariusCtrl != null) {
                                dariusCtrl.reconcile();
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            UUID actorCtrlId = actor.controllerId();
                            return av.game().view().players().stream()
                                    .filter(p -> !p.isOusted()
                                            && !p.id().equals(actorCtrlId)
                                            && !p.hand().isEmpty())
                                    .map(PlayerView::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && game.view().players().stream().anyMatch(p -> !p.isOusted()
                                        && !p.id().equals(subject.controllerId())
                                        && !p.hand().isEmpty())));
    }

    /**
     * Builds the directed vandal-counter action of {@code Dominique} ({@code 200357}): place a
     * vandal counter on a location; if the location has vandal counters equal to or exceeding its
     * printed pool cost (or 1 if it has no cost), burn the location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder dominiqueVandalLocationAction() {
        String actionId = "200357:vandal_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Dominique: Put a Vandal Counter on a Location")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            UUID locId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (locId == null || !game.hasView(locId)) {
                                return;
                            }
                            View loc = game.getView(locId);
                            if (!loc.isInPlay() || !loc.optionalCard().map(Card::isLocation).orElse(false)) {
                                return;
                            }
                            int counters = loc.optionalInteger(VANDAL_COUNTERS, 0) + 1;
                            loc.set(VANDAL_COUNTERS, counters);
                            int cost = loc.optionalCard()
                                    .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST))
                                    .orElse(0);
                            int threshold = Math.max(1, cost);
                            if (counters >= threshold) {
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            UUID actorCtrlId = actor.controllerId();
                            return av.game().views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                    .filter(v -> !actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.isInPlay()
                                        && !v.isContested()
                                        && v.optionalCard().map(Card::isLocation).orElse(false)
                                        && !subject.controllerId().equals(
                                                v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

    /**
     * Builds the unlock-phase location-burning ability of {@code Dominique (ADV)} ({@code 200358}):
     * during controller's unlock phase, burn a controlled location to gain pool equal to its
     * printed pool cost.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder dominiqueAdvBurnLocationForPool() {
        return GameActionDefinitionBuilder.create("200358:burn_location_for_pool")
                .name("Dominique (ADV): Burn a Location to Gain Pool Equal to Its Cost")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> {
                            View dom = av.provider().orElse(null);
                            if (dom == null) {
                                return List.of();
                            }
                            UUID ctrlId = dom.controllerId();
                            return av.game().views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK
                            || !subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    UUID ctrlId = provider.controllerId();
                    return game.views().anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && v.optionalCard().map(Card::isLocation).orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(dom -> {
                    UUID locId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (locId == null || !game.hasView(locId)) {
                        return;
                    }
                    View loc = game.getView(locId);
                    int poolGain = loc.optionalCard()
                            .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST))
                            .orElse(0);
                    StandardGameActions.burnPermanentToAshHeap(game, loc);
                    PlayerView ctrl = game.view().player(dom.controllerId());
                    if (ctrl != null && poolGain > 0) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + poolGain);
                    }
                }));
    }

    /**
     * Builds the {@code [MERGED]} Anarch sect attribute effect of {@code Dominique (ADV)}
     * ({@code 200358}).
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect dominiqueAdvMergedAnarchSect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.SECT;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                return (value != null ? value : Value.of(Sect.SABBAT.name()))
                        .alter(Sect.ANARCH.name(), "Dominique (ADV) [MERGED: Anarch]");
            }
        };
    }

    /**
     * Builds the {@code [MERGED]} Paris city attribute effect of {@code Dominique (ADV)}
     * ({@code 200358}).
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect dominiqueAdvMergedCityParis() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.CITY;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                return (value != null ? value : Value.of(""))
                        .alter("Paris", "Dominique (ADV) [MERGED: Baron of Paris]");
            }
        };
    }

    /**
     * Builds the combat-card blood-cost waiver {@link CostModifier} of {@code Dragos}
     * ({@code 200386}): Dragos does not burn blood to pay the cost of combat cards he plays.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier dragosCombatCostModifier() {
        return ctx -> {
            if (ctx == null || ctx.payingMinion() == null || ctx.payingMinion().isContested()) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"200386".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean isCombatCard = ctx.actionType() == GameActionType.COMBAT
                    || (ctx.card() != null && "Combat".equalsIgnoreCase(ctx.card().get(Card.TYPE)));
            if (!isCombatCard) {
                return CostModifier.CostDelta.ZERO;
            }
            int totalBlood = ctx.baseBloodCost() + ctx.variableBloodCost();
            return totalBlood > 0 ? CostModifier.CostDelta.blood(-totalBlood) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the polling-step vote ability of {@code Enzo Giovanni (ADV)} ({@code 200426}): during
     * the polling step of any political action, burn 1 blood to gain {@code +4} votes against the
     * referendum.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder enzoAdvBurnForAgainstVotes() {
        return GameActionDefinitionBuilder.create("200426:burn_for_against_votes")
                .name("Enzo Giovanni (ADV): Burn 1 Blood for +4 Votes Against")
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
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null && ref.state() == ReferendumState.POLLING;
                })
                .evaluate((game, av) -> av.provider().ifPresent(enzo -> game.view().currentReferendum()
                        .ifPresent(ref -> {
                            if (enzo.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(enzo, 1);
                                ref.set(ENZO_ADV_AGAINST_VOTES,
                                        ref.optionalInteger(ENZO_ADV_AGAINST_VOTES, 0) + 4);
                            }
                        })));
    }

    /**
     * Builds the directed Discipline-master stealing action of {@code Ethan Locke} ({@code 200438}):
     * steal a Discipline master card from another vampire (moving it to Ethan) if Ethan does not
     * already possess the superior level of that Discipline.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ethanStealDisciplineAction() {
        String actionId = "200438:steal_discipline_card";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ethan Locke: Steal a Discipline Master Card")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View ethan = action.actingMinion().orElse(null);
                            UUID cardId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (ethan == null || cardId == null || !game.hasView(cardId)) {
                                return;
                            }
                            View discCard = game.getView(cardId);
                            if (!isEligibleDisciplineTargetForEthan(game, ethan, discCard)) {
                                return;
                            }
                            discCard.attachedToId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(oldHost -> oldHost.detachView(discCard));
                            discCard.set(Attributes.CONTROLLER, ethan.controllerId());
                            ethan.attachView(discCard);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> {
                            View ethan = av.subject().orElse(null);
                            if (ethan == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> isEligibleDisciplineTargetForEthan(av.game(), ethan, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && game.views().anyMatch(v -> isEligibleDisciplineTargetForEthan(game, subject, v))));
    }

    private static boolean isEligibleDisciplineTargetForEthan(Game game, View ethan, View cardView) {
        if (game == null || ethan == null || cardView == null || !cardView.isInPlay() || cardView.isContested()) {
            return false;
        }
        Card card = cardView.optionalCard().orElse(null);
        if (card == null || (!card.isDisciplineMaster() && !StandardGameActions.isDisciplineCard(cardView))) {
            return false;
        }
        UUID hostId = cardView.attachedToId().orElse(null);
        if (hostId == null || hostId.equals(ethan.id()) || !game.hasView(hostId)) {
            return false;
        }
        View host = game.getView(hostId);
        if (!host.isInPlay() || !CardRequirements.isVampire().test(game, host)) {
            return false;
        }
        if (ethan.controllerId().equals(host.controllerId())) {
            return false;
        }
        Optional<String> rawDisc = card.disciplineGranted();
        if (rawDisc.isEmpty()) {
            return false;
        }
        String discKey = resolveDisciplineKey(rawDisc.get());
        return ethan.enumValue(discKey, DisciplineLevel.class, DisciplineLevel.NONE).value()
                != DisciplineLevel.SUPERIOR;
    }

    private static String resolveDisciplineKey(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        try {
            String mapped = DisciplineHelper.toDiscipline(raw);
            return mapped != null ? mapped : raw;
        } catch (RuntimeException ignored) {
            return raw;
        }
    }

    /**
     * Builds the {@code +1} stealth directed blood-stealing action of {@code Etrius}
     * ({@code 200440}): steal up to 3 blood from a Tremere vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder etriusStealBloodTremereAction() {
        String actionId = "200440:steal_blood_tremere";
        return stealBloodDirectedAction(
                actionId,
                "Etrius: Steal up to 3 Blood from a Tremere Vampire (+1 Stealth)",
                1,
                3,
                (game, actor, target) -> !actor.controllerId().equals(target.controllerId())
                        && CardRequirements.isVampire().test(game, target)
                        && CardRequirements.hasClan("Tremere").test(game, target));
    }

    /**
     * Builds the unlock-phase removal ability of {@code Ezmerelda} ({@code 200450}): if Ezmerelda
     * is ready during controller's unlock phase, remove her from the game to gain 11 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ezmereldaRemoveForPool() {
        return GameActionDefinitionBuilder.create("200450:rfg_for_pool")
                .name("Ezmerelda: Remove from Game to Gain 11 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && subject.id().equals(game.view().activePlayerId()))
                .evaluate((game, av) -> av.provider().ifPresent(ez -> {
                    UUID ctrlId = ez.controllerId();
                    ez.burn(Region.REMOVED);
                    PlayerView ctrl = game.view().player(ctrlId);
                    if (ctrl != null) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 11);
                    }
                }));
    }

    /**
     * Builds the directed enter-combat action of {@code Ferox, The Rock Lord} ({@code 200464}):
     * enter combat with a ready Nosferatu controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder feroxEnterCombatNosferatuAction() {
        return VampireAbilityFactories.enterCombatAction(
                "200464",
                "Ferox: Enter Combat with a Nosferatu",
                0,
                0,
                (actor, target) -> actor != null
                        && target != null
                        && !actor.controllerId().equals(target.controllerId())
                        && CardRequirements.isVampire().test(actor.game(), target)
                        && CardRequirements.hasClan("Nosferatu").test(actor.game(), target));
    }

    /**
     * Builds the {@code +1} stealth directed blood-stealing action of {@code François Villon}
     * ({@code 200478}): steal up to 2 blood from a younger vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder francoisStealBloodYoungerAction() {
        String actionId = "200478:steal_blood_younger";
        return stealBloodDirectedAction(
                actionId,
                "François Villon: Steal up to 2 Blood from a Younger Vampire (+1 Stealth)",
                1,
                2,
                (game, actor, target) -> !actor.controllerId().equals(target.controllerId())
                        && CardRequirements.isVampire().test(game, target)
                        && target.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value());
    }

    @FunctionalInterface
    private interface TargetPredicate {
        boolean test(Game game, View actor, View target);
    }

    private static GameActionDefinitionBuilder stealBloodDirectedAction(
            String actionId,
            String name,
            int bonusStealth,
            int maxBlood,
            TargetPredicate targetPredicate) {
        ActionDefinition.Builder actionDef = ActionDefinition.builder(actionId)
                .directed(true)
                .resolveAction((game, action) -> {
                    View actor = action.actingMinion().orElse(null);
                    View target = action.targetMinion().orElse(null);
                    if (actor == null || target == null || !target.isInPlay()) {
                        return;
                    }
                    int stolen = Math.min(maxBlood, target.optionalInteger(Attributes.BLOOD, 0));
                    if (stolen > 0) {
                        StandardGameActions.payBlood(target, stolen);
                        StandardGameActions.gainBloodCapped(actor, stolen);
                    }
                });
        if (bonusStealth > 0) {
            actionDef.baseStealth(bonusStealth);
        }
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(actionDef)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !v.id().equals(actor.id()))
                                    .filter(v -> targetPredicate.test(av.game(), actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && !v.id().equals(subject.id())
                                        && targetPredicate.test(game, subject, v))));
    }
}
