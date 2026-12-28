package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.*;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations for Action Shard 2 D-prefix cards ({@code 100486} through {@code 100592},
 * 10 cards).
 */
public final class ActionShard2StubHelpersD {

    /**
     * Standard vampire game-action ID granting the second minion-phase unlock from
     * {@code Dual Form [pro]} ({@code 100592}).
     */
    public static final String DUAL_FORM_UNLOCK_AGAIN = "100592:unlock_again";

    private ActionShard2StubHelpersD() {
    }

    // =========================================================================
    // 1. 100486 Daemonic Possession
    // =========================================================================

    /**
     * Builds {@code Daemonic Possession} ({@code 100486}): 2 blood, 0 stealth, undirected
     * ({@code [LSJ 20010627]} {@code [ANK 20180202]}); {@code [nec]} choose a minion controlled by
     * another Methuselah when burned from play since your last turn ({@code [LSJ 20020429]}
     * {@code [ANK 20200420-3]}) and move it from their owner's ash heap to your ready region with
     * 1 blood or life, locked; {@code [NEC]} as above, unlocked (able to act this turn per
     * {@code [LSJ 20100302-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder daemonicPossession(String id) {
        return CardBuilder.create(id)
                .name("Daemonic Possession")
                .type(CardTypes.ACTION)
                .disciplines("nec")
                .bloodCost(2)
                .gameAction(daemonicPossessionMode(false))
                .gameAction(daemonicPossessionMode(true));
    }

    private static GameActionDefinitionBuilder daemonicPossessionMode(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> {
                            PlayerView ctrl = action.actingPlayer();
                            View target = action.targetCard().orElse(null);
                            if (target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            Card def = target.optionalCard().orElse(null);
                            if (def == null || (!def.isVampire() && !def.isImbued() && !def.isAlly())) {
                                return;
                            }
                            UUID prevOwnerId = target.optionalId(Attributes.OWNER).orElse(target.controllerId());
                            target.set(Attributes.CONTROLLER, ctrl.id());
                            target.set(Attributes.LOCKED, !superior);
                            target.clearUsedThisTurn();
                            target.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
                            target.set(Attributes.ATTEMPTED_ACTION_THIS_TURN, (String) null);
                            if (def.isVampire()) {
                                target.set(Attributes.BLOOD, 1);
                            } else {
                                target.set(Attributes.LIFE, 1);
                                if (def.isAlly()) {
                                    int printedLife = Math.max(1, CardCostCalculator.parsePrintedCost(def, Card.LIFE));
                                    target.set(Attributes.STARTING_LIFE, printedLife);
                                    if (Disciplines.ALL.stream().anyMatch(d -> def.get(d) != null)) {
                                        target.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                                    }
                                }
                            }
                            target.moveTo(Region.READY);
                            target.syncProvidedGameActions();
                            game.checkContest(target);
                            if (prevOwnerId != null && game.hasView(prevOwnerId)) {
                                game.view().player(prevOwnerId).reconcile();
                            }
                            ctrl.reconcile();
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a minion controlled by another Methuselah burned since your last turn")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> daemonicPossessionCandidates(av.game(), av.controllerId()))
                        .build())
                .assignable(superior ? vampireWithSuperior("nec") : vampireWith("nec"))
                .usable(allOf(
                        readyWithBlood(2),
                        (game, s) -> s != null && !daemonicPossessionCandidates(game, s.controllerId()).isEmpty()));
    }

    private static List<UUID> daemonicPossessionCandidates(Game game, UUID actingPlayerId) {
        if (game == null || actingPlayerId == null) {
            return List.of();
        }
        PlayerView caller = game.view().player(actingPlayerId);
        String raw = caller.optionalString(Attributes.RECENT_BURNED_FROM_PLAY).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        Set<String> validBurnedMinionIds = new HashSet<>();
        for (String tok : raw.split(",")) {
            String trimmed = tok.trim();
            int colon = trimmed.indexOf(':');
            if (colon > 0 && colon < trimmed.length() - 1) {
                String entityIdStr = trimmed.substring(0, colon).trim();
                String prevCtrlStr = trimmed.substring(colon + 1).trim();
                if (!actingPlayerId.toString().equals(prevCtrlStr)) {
                    validBurnedMinionIds.add(entityIdStr);
                }
            }
        }
        if (validBurnedMinionIds.isEmpty()) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                        && v.optionalBoolean(Attributes.BURNED_FROM_PLAY, false)
                        && validBurnedMinionIds.contains(v.id().toString())
                        && v.optionalCard().map(c -> c.isVampire() || c.isImbued() || c.isAlly()).orElse(false))
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 2. 100509 Death Pact
    // =========================================================================

    /**
     * Builds {@code Death Pact} ({@code 100509}): 1 blood, +1 stealth; {@code [nec]} D put on a
     * ready vampire; if that vampire is burned, move this card onto the vampire who brought it
     * into play as a 2-life wraith retainer allowing bearer once each combat to treat 1 aggravated
     * damage inflicted on them as normal; {@code [NEC]} retainer has 3 life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deathPact(String id) {
        return CardBuilder.create(id)
                .name("Death Pact")
                .type(CardTypes.ACTION)
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(deathPactMode(false))
                .gameAction(deathPactMode(true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":agg_to_normal")
                        .name("Death Pact: Treat 1 Aggravated Damage as Normal")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && CardTypes.RETAINER.equalsIgnoreCase(provider.get(Card.TYPE))
                                && !provider.isUsedInCombat(id + ":agg_to_normal")
                                && game.view().currentCombat()
                                .filter(c -> c.isCombatant(subject.id()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(ret ->
                                av.subject().ifPresent(bearer ->
                                        game.view().currentCombat().ifPresent(combat -> {
                                            ret.markUsedInCombat(id + ":agg_to_normal");
                                            String prev = combat.optionalString(Attributes.DEATH_PACT_AGG_TO_NORMAL).orElse("");
                                            String token = bearer.id() + ":1";
                                            combat.set(Attributes.DEATH_PACT_AGG_TO_NORMAL,
                                                    prev.isBlank() ? token : prev + "," + token);
                                        })))));
    }

    private static GameActionDefinitionBuilder deathPactMode(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View target = action.targetMinion().orElse(null);
                            if (actor == null || target == null
                                    || !isReady().test(game, target) || target.isAnyContested()) {
                                return;
                            }
                            ActionCardHelpers.attachActionCardToView(game, action, target, card -> {
                                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                card.set(Attributes.ACTING_MINION, actor.id());
                                card.setEffectLevel(superior
                                        ? Attributes.EFFECT_LEVEL_SUPERIOR
                                        : Attributes.EFFECT_LEVEL_INFERIOR);
                            });
                        }))
                .argument(ActionCardHelpers.readyVampireTargetArg())
                .assignable(superior ? vampireWithSuperior("nec") : vampireWith("nec"))
                .usable(allOf(readyWithBlood(1), existsViewMatching(allOf(isVampire(), isReady(), notAnyContested()))));
    }

    /**
     * Lifecycle hook invoked before recursive attachment burning when {@code host} is burned to
     * {@link Region#ASH_HEAP}: transforms any active pre-retainer {@code Death Pact} ({@code 100509})
     * attached to {@code host} into a 2- or 3-life wraith retainer attached to the vampire that
     * originally brought it into play (or burns it if that vampire is no longer in play).
     *
     * @param game active game, may be null
     * @param host host entity burning to {@link Region#ASH_HEAP}, may be null
     */
    public static void reattachDeathPactOnHostBurnIfApplicable(Game game, View host) {
        if (game == null || host == null) {
            return;
        }
        // Shell Break (101763) [LSJ 20010627]: applies when ANY attached minion (vampire OR unique ally) burns.
        List<View> shellBreaks = host.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "101763".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                        && !CardTypes.RETAINER.equalsIgnoreCase(att.get(Card.TYPE)))
                .toList();
        for (View sb : shellBreaks) {
            host.detachView(sb);
            View creator = sb.optionalId(Attributes.ACTING_MINION)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> !v.id().equals(host.id())
                            && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                            && !v.isAnyContested()
                            && isVampire().test(game, v)
                            && !v.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value())
                    .orElse(null);
            if (creator == null) {
                StandardGameActions.burnPermanentToAshHeap(game, sb);
                continue;
            }
            sb.set(Attributes.CONTROLLER, creator.controllerId());
            sb.set(Card.TYPE, CardTypes.RETAINER);
            sb.set(Card.SUBTYPE, CardSubtypes.WRAITH);
            sb.set(Attributes.LIFE, 2);
            sb.set(Attributes.STARTING_LIFE, 2);
            sb.set(Attributes.IMMUNE_TO_NON_AGGRAVATED, true);
            sb.set(Attributes.LOCKED, false);
            creator.attachView(sb);
            sb.syncProvidedGameActions();
            creator.reconcile();
            if (creator.controllerId() != null && game.hasView(creator.controllerId())) {
                game.view().player(creator.controllerId()).reconcile();
            }
        }
        if (!isVampire().test(game, host)) {
            return;
        }
        List<View> deathPacts = host.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && "100509".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                        && !CardTypes.RETAINER.equalsIgnoreCase(att.get(Card.TYPE)))
                .toList();
        for (View pact : deathPacts) {
            host.detachView(pact);
            View creator = pact.optionalId(Attributes.ACTING_MINION)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> !v.id().equals(host.id())
                            && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                            && !v.isAnyContested()
                            && isVampire().test(game, v)
                            && !v.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value())
                    .orElse(null);
            if (creator == null) {
                StandardGameActions.burnPermanentToAshHeap(game, pact);
                continue;
            }
            boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                    pact.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
            int life = sup ? 3 : 2;
            pact.set(Attributes.CONTROLLER, creator.controllerId());
            pact.set(Card.TYPE, CardTypes.RETAINER);
            pact.set(Card.SUBTYPE, CardSubtypes.WRAITH);
            pact.set(Attributes.LIFE, life);
            pact.set(Attributes.STARTING_LIFE, life);
            pact.set(Attributes.LOCKED, false);
            creator.attachView(pact);
            pact.syncProvidedGameActions();
            creator.reconcile();
            if (creator.controllerId() != null && game.hasView(creator.controllerId())) {
                game.view().player(creator.controllerId()).reconcile();
            }
        }
    }

    // =========================================================================
    // 3. 100512 Decompose
    // =========================================================================

    /**
     * Builds {@code Decompose} ({@code 100512}): +1 stealth; {@code [thn]} D attach to any minion
     * (-1 stealth on non-hunt actions, cannot use additional strikes or play additional-strike
     * cards per {@code [LSJ 20011214-5]}, bearer can burn 2 blood/life during their unlock phase to
     * burn this card); {@code [THN]} as {@code [thn]} and presses cost +1 blood or life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder decompose(String id) {
        BiPredicate<Game, View> anyControlledMinion = (game, v) -> isMinion().test(game, v)
                && !v.isAnyContested()
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR);
        return CardBuilder.create(id)
                .name("Decompose")
                .type(CardTypes.ACTION)
                .disciplines("thn")
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (Optional.of(actingMinion.id()).equals(source.attachedToId())
                                && action.actionKind() != ActionKind.HUNT) {
                            return -1;
                        }
                        return 0;
                    }
                })
                .combatEffect(CombatEffectDefinition.builder(id + ":no_add_strikes")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .additionalStrikesForbidden(true))
                .gameAction(decomposeMode(anyControlledMinion, false))
                .gameAction(decomposeMode(anyControlledMinion, true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_self")
                        .name("Decompose: Burn 2 Blood/Life to Burn Decompose")
                        .use()
                        .assignable(isMinion())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null
                                    || !subject.isInPlay()
                                    || subject.isAnyContested()
                                    || !Optional.of(subject.id()).equals(provider.attachedToId())
                                    || !Objects.equals(subject.controllerId(), game.view().activePlayerId())) {
                                return false;
                            }
                            return isVampire().test(game, subject)
                                    ? subject.optionalInteger(Attributes.BLOOD, 0) >= 2
                                    : subject.optionalInteger(Attributes.LIFE, 0) >= 2;
                        })
                        .evaluate((game, av) -> av.provider()
                                .filter(View::isInPlay)
                                .ifPresent(card -> av.subject().ifPresent(host -> {
                                    if (isVampire().test(game, host)) {
                                        if (host.optionalInteger(Attributes.BLOOD, 0) < 2) {
                                            return;
                                        }
                                        StandardGameActions.payBlood(host, 2);
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                    } else {
                                        int cur = host.optionalInteger(Attributes.LIFE, 0);
                                        if (cur < 2) {
                                            return;
                                        }
                                        int rem = cur - 2;
                                        host.set(Attributes.LIFE, rem);
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                        if (rem <= 0) {
                                            boolean imbued = host.optionalCard().map(Card::isImbued).orElse(false);
                                            game.queue().push(Events.changeMinionRegion(
                                                    host.id(),
                                                    imbued ? Region.INCAPACITATED : Region.ASH_HEAP,
                                                    RegionChangeCause.ZERO_LIFE));
                                        }
                                    }
                                    game.reconcile();
                                }))));
    }

    private static GameActionDefinitionBuilder decomposeMode(
            BiPredicate<Game, View> targetFilter, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> targetFilter.test(game, t))
                                .ifPresent(target -> ActionCardHelpers.attachActionCardToView(game, action, target, card -> {
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.setEffectLevel(superior
                                            ? Attributes.EFFECT_LEVEL_SUPERIOR
                                            : Attributes.EFFECT_LEVEL_INFERIOR);
                                }))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> targetFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(superior ? vampireWithSuperior("thn") : vampireWith("thn"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(targetFilter)));
    }

    // =========================================================================
    // 4. 100527 Derange
    // =========================================================================

    /**
     * Builds {@code Derange} ({@code 100527}): Malkavian or Malkavian antitribu
     * ({@code [ANK 20190203]}), +1 stealth D action; put on a younger non-Malkavian/non-Malkavian-
     * antitribu vampire; attached vampire has acting vampire's snapshotted clan &amp; sect
     * ({@code [LSJ 20070707]}, most recent override wins per {@code [LSJ 20021209]}
     * {@code [LSJ 20100811]}), does not unlock as normal, can burn 1 blood during their unlock
     * phase to unlock, and can move this card to another non-Malkavian/antitribu vampire as a D
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder derange(String id) {
        BiPredicate<Game, View> nonMalkVampire = (game, v) -> isVampire().test(game, v)
                && !v.isAnyContested()
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                && !hasAnyClan(Clan.MALKAVIAN, Clan.MALKAVIAN_ANTITRIBU).test(game, v);
        BiPredicate<View, View> youngerNonMalk = (actor, v) -> nonMalkVampire.test(actor.game(), v)
                && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor);

        return CardBuilder.create(id)
                .name("Derange")
                .type(CardTypes.ACTION)
                .clan("Malkavian / Malkavian antitribu")
                .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CLAN;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || provider.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(host.game(), provider)
                                || !Optional.of(host.id()).equals(provider.attachedToId())) {
                            return current;
                        }
                        View winning = host.attachedViews().stream()
                                .filter(a -> a.isInPlay()
                                        && !a.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(host.game(), a)
                                        && (id.equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                        || "100353".equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                        || "101625".equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                        && a.optionalString(Attributes.CLAN).isPresent())
                                .max(Comparator.comparingInt(a -> a.optionalInteger("clanOverrideSeq", 0)))
                                .orElse(null);
                        if (winning == null || !provider.id().equals(winning.id())) {
                            return current;
                        }
                        return winning.optionalString(Attributes.CLAN)
                                .map(c -> current.alter(c, "Derange (" + c + ")"))
                                .orElse(current);
                    }
                })
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.SECT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || provider.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(host.game(), provider)
                                || !Optional.of(host.id()).equals(provider.attachedToId())) {
                            return current;
                        }
                        return provider.optionalString(Attributes.SECT)
                                .map(s -> current.alter(s, "Derange (" + s + ")"))
                                .orElse(current);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    if (actor == null || target == null || !youngerNonMalk.test(actor, target)) {
                                        return;
                                    }
                                    String snapClan = evaluatedClan(actor)
                                            .map(Clan::displayName)
                                            .orElseGet(() -> actor.get(Card.CLAN));
                                    Sect snapSect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    int seq = game.view().optionalInteger("clanOverrideCounter", 0) + 1;
                                    game.view().set("clanOverrideCounter", seq);
                                    ActionCardHelpers.attachActionCardToView(game, action, target, card -> {
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        if (snapClan != null && !snapClan.isBlank()) {
                                            card.set(Attributes.CLAN, snapClan);
                                        }
                                        card.set(Attributes.SECT, snapSect.name());
                                        card.set("clanOverrideSeq", seq);
                                    });
                                    game.checkTitleContest(target);
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(youngerNonMalk))
                        .assignable(allOf(isVampire(), hasAnyClan(Clan.MALKAVIAN, Clan.MALKAVIAN_ANTITRIBU)))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(youngerNonMalk))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Derange: Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isReady(),
                                isLocked(),
                                canPayBlood(1),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn()
                                && Objects.equals(subject.controllerId(), game.view().activePlayerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(card ->
                                av.subject().ifPresent(host -> {
                                    card.markUsedThisTurn();
                                    StandardGameActions.payBlood(host, 1);
                                    host.set(Attributes.LOCKED, false);
                                }))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move")
                        .name("Derange: Move to Another Vampire")
                        .action(ActionDefinition.builder(id + ":move")
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View derangeCard = ActionCardHelpers.findActionSource(game, action).orElse(null);
                                    View actor = action.actingMinion();
                                    View dest = action.targetMinion().orElse(null);
                                    if (derangeCard == null || !derangeCard.isInPlay()
                                            || actor == null || dest == null
                                            || dest.id().equals(actor.id())
                                            || !nonMalkVampire.test(game, dest)) {
                                        return;
                                    }
                                    // [LSJ 20070707]: Preserves snapshotted clan & sect and controller; refreshes recency.
                                    int seq = game.view().optionalInteger("clanOverrideCounter", 0) + 1;
                                    game.view().set("clanOverrideCounter", seq);
                                    derangeCard.set("clanOverrideSeq", seq);
                                    derangeCard.attachedTo().ifPresent(old -> old.detachView(derangeCard));
                                    dest.attachView(derangeCard);
                                    derangeCard.syncProvidedGameActions();
                                    actor.reconcile();
                                    dest.reconcile();
                                    game.checkTitleContest(actor);
                                    game.checkTitleContest(dest);
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    UUID actorId = av.subjectId().orElse(null);
                                    return av.game().views()
                                            .filter(v -> !v.id().equals(actorId) && nonMalkVampire.test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && game.views().anyMatch(v -> !v.id().equals(subject.id())
                                && nonMalkVampire.test(game, v))));
    }

    // =========================================================================
    // 5. 100528 Descent into Darkness
    // =========================================================================

    /**
     * Builds {@code Descent into Darkness} ({@code 100528}): 1 blood, +1 stealth; {@code [obt]} put
     * this card in play and move acting vampire and all cards/counters on them out of play
     * ({@code [LSJ 20040526]} {@code [LSJ 20060124]} {@code [LSJ 20060908]} {@code [LSJ 20080816]});
     * during your influence phase, that vampire can gain 2 blood and you can choose to burn this
     * card to return the vampire to play in their prior region, locked; {@code [OBT]} returned
     * vampire is unlocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder descentIntoDarkness(String id) {
        return CardBuilder.create(id)
                .name("Descent into Darkness")
                .type(CardTypes.ACTION)
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(descentMode(false))
                .gameAction(descentMode(true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":influence_act")
                        .name("Descent into Darkness: Gain 2 Blood and/or Return Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                isActivePlayer(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && provider.optionalId(Attributes.DESCENT_OUT_OF_PLAY_HOST)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(h -> h.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                        && isVampire().test(game, h))
                                .isPresent())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose Descent into Darkness influence phase action")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                                    boolean alreadyGained = av.provider()
                                            .map(View::isUsedThisTurn)
                                            .orElse(false);
                                    if (!alreadyGained) {
                                        opts.add(new ArgumentPromptSpec.OptionItem(
                                                "GAIN_AND_RETURN",
                                                "Gain 2 blood and burn Descent into Darkness to return vampire"));
                                        opts.add(new ArgumentPromptSpec.OptionItem(
                                                "GAIN_STAY",
                                                "Gain 2 blood and keep vampire out of play"));
                                    }
                                    opts.add(new ArgumentPromptSpec.OptionItem(
                                            "RETURN_ONLY",
                                            "Burn Descent into Darkness to return vampire without gaining blood"));
                                    return opts;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(View::isInPlay)
                                .ifPresent(descent -> {
                                    View host = descent.optionalId(Attributes.DESCENT_OUT_OF_PLAY_HOST)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (host == null
                                            || host.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
                                        return;
                                    }
                                    String choice = av.optionalString(Attributes.OPTION).orElse("GAIN_AND_RETURN");
                                    if (("GAIN_AND_RETURN".equalsIgnoreCase(choice)
                                            || "GAIN_STAY".equalsIgnoreCase(choice))
                                            && !descent.isUsedThisTurn()) {
                                        descent.markUsedThisTurn();
                                        StandardGameActions.gainBloodCapped(host, 2);
                                    }
                                    if ("GAIN_AND_RETURN".equalsIgnoreCase(choice)
                                            || "RETURN_ONLY".equalsIgnoreCase(choice)) {
                                        returnDescentVampireToPlay(game, descent, host);
                                    }
                                })));
    }

    private static GameActionDefinitionBuilder descentMode(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View card = action.sourceCard().orElse(null);
                            if (actor == null || card == null || !actor.isInPlay()) {
                                return;
                            }
                            // [LSJ 20060124]: If played by an ally, the ally goes out of play and can never come back.
                            if (!isVampire().test(game, actor)) {
                                actor.burn(Region.REMOVED);
                                return;
                            }
                            PlayerView ctrl = action.actingPlayer();
                            Region priorRegion = actor.optionalEnum(Attributes.REGION, Region.class, Region.READY);
                            actor.set(Attributes.DESCENT_PRIOR_REGION, priorRegion.name());
                            actor.set(Attributes.CONTROLLER, ctrl.id());

                            // [LSJ 20080816]: Attached cards move out of play with the vampire (leaving any contest).
                            for (View att : List.copyOf(actor.attachedViews())) {
                                att.set(Attributes.CONTESTED, false);
                                att.set(Attributes.CONTESTED_IN_PLAY, false);
                                att.set(Attributes.PRE_CONTEST_REGION, (String) null);
                                att.moveTo(Region.REMOVED);
                            }
                            actor.moveTo(Region.REMOVED);

                            card.set(Attributes.CONTROLLER, ctrl.id());
                            card.setEffectLevel(superior
                                    ? Attributes.EFFECT_LEVEL_SUPERIOR
                                    : Attributes.EFFECT_LEVEL_INFERIOR);
                            card.set(Attributes.DESCENT_OUT_OF_PLAY_HOST, actor.id());
                            card.moveTo(Region.IN_PLAY);
                            ctrl.attachView(card);
                            card.syncProvidedGameActions();
                            ctrl.reconcile();
                            game.reconcile();
                        }))
                .assignable(superior ? vampireWithSuperior("obt") : vampireWith("obt"))
                .usable(readyWithBlood(1));
    }

    private static void returnDescentVampireToPlay(Game game, View descentCard, View host) {
        UUID ctrlId = descentCard.controllerId();
        boolean superior = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                descentCard.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
        Region priorRegion = Region.READY;
        String rawPrior = host.optionalString(Attributes.DESCENT_PRIOR_REGION).orElse("READY");
        try {
            priorRegion = Region.valueOf(rawPrior);
        } catch (IllegalArgumentException ignored) {
            // default READY
        }
        if (priorRegion != Region.READY && priorRegion != Region.TORPOR) {
            priorRegion = Region.READY;
        }
        descentCard.set(Attributes.DESCENT_OUT_OF_PLAY_HOST, (UUID) null);
        host.set(Attributes.DESCENT_PRIOR_REGION, (String) null);
        host.set(Attributes.CONTROLLER, ctrlId);
        host.moveTo(priorRegion);
        host.set(Attributes.LOCKED, priorRegion == Region.TORPOR || !superior);
        host.syncProvidedGameActions();

        // [LSJ 20060908]: All cards on the vampire come back unlocked.
        for (View att : List.copyOf(host.attachedViews())) {
            if (att.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED) {
                att.moveTo(Region.IN_PLAY);
                att.set(Attributes.LOCKED, false);
                att.syncProvidedGameActions();
                game.checkContest(att);
            }
        }
        game.checkContest(host);
        StandardGameActions.burnPermanentToAshHeap(game, descentCard);
        if (ctrlId != null && game.hasView(ctrlId)) {
            game.view().player(ctrlId).reconcile();
        }
        game.reconcile();
    }

    // =========================================================================
    // 6. 100559 Distant Friend
    // =========================================================================

    /**
     * Builds {@code Distant Friend} ({@code 100559}): +1 stealth; {@code [dom][pre]} D choose a
     * vampire and put this card in play (if successful, unlock acting vampire at end of turn; burn
     * during a non-auto-passing referendum per {@code [PIB 20150105]} to change chosen vampire's
     * cast votes and ballots); {@code [DOM][PRE]} as above and can also force the chosen vampire to
     * cast uncast votes and ballots.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder distantFriend(String id) {
        BiPredicate<Game, View> controlledVamp = (game, v) -> isVampire().test(game, v)
                && !v.isAnyContested()
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR);
        return CardBuilder.create(id)
                .name("Distant Friend")
                .type(CardTypes.ACTION)
                .disciplines("dom pre")
                .gameAction(distantFriendMode(controlledVamp, false))
                .gameAction(distantFriendMode(controlledVamp, true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":override_votes")
                        .name("Distant Friend: Burn to Override Chosen Vampire's Votes & Ballots")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !Objects.equals(provider.controllerId(), subject.id())) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null
                                    || ref.state() != ReferendumState.POLLING
                                    || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                    || !Optional.of(subject.id()).equals(ref.impulsePlayerId())) {
                                return false;
                            }
                            UUID targetId = provider.optionalId(Attributes.TARGET_MINION).orElse(null);
                            View target = targetId != null && game.hasView(targetId) ? game.getView(targetId) : null;
                            if (target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || target.isAnyContested()) {
                                return false;
                            }
                            boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                            return sup || ref.primaryVoteSideOfMinion(targetId) != null;
                        })
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose how the chosen vampire's votes and ballots are cast")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("FOR", "Votes and ballots in favor"),
                                        new ArgumentPromptSpec.OptionItem("AGAINST", "Votes and ballots against"),
                                        new ArgumentPromptSpec.OptionItem("ABSTAIN", "Abstain (cancel votes and ballots)")))
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(View::isInPlay)
                                .ifPresent(card -> {
                                    UUID targetId = card.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    String choice = av.optionalString(Attributes.OPTION).orElse("FOR").trim();
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    game.view().currentReferendum().ifPresent(ref -> {
                                        if (targetId == null || !game.hasView(targetId)) {
                                            return;
                                        }
                                        if ("ABSTAIN".equalsIgnoreCase(choice)) {
                                            ref.cancelMinionVotesAndAbstain(targetId, "Distant Friend");
                                        } else {
                                            VoteSide side = "AGAINST".equalsIgnoreCase(choice)
                                                    ? VoteSide.AGAINST
                                                    : VoteSide.FOR;
                                            ref.forceMinionVotesAndBallots(targetId, side);
                                        }
                                    });
                                })));
    }

    private static GameActionDefinitionBuilder distantFriendMode(
            BiPredicate<Game, View> controlledVamp, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View target = action.targetMinion().orElse(null);
                            if (actor != null && actor.isInPlay()) {
                                actor.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true);
                            }
                            if (target == null || !controlledVamp.test(game, target)) {
                                return;
                            }
                            ActionCardHelpers.putActionCardInPlayOnController(game, action, card -> {
                                card.set(Attributes.TARGET_MINION, target.id());
                                card.setEffectLevel(superior
                                        ? Attributes.EFFECT_LEVEL_SUPERIOR
                                        : Attributes.EFFECT_LEVEL_INFERIOR);
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> controlledVamp.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(superior ? vampireWithAllSuperior("dom", "pre") : vampireWithAll("dom", "pre"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(controlledVamp)));
    }

    // =========================================================================
    // 7. 100562 Dive into Madness
    // =========================================================================

    /**
     * Builds {@code Dive into Madness} ({@code 100562}): +1 stealth; {@code [dem]} acting vampire
     * gets superior Dementation until end of turn and unlocks (playable even if already {@code [DEM]}
     * per {@code [PIB 20130311]}); {@code [DEM]} attach to acting vampire (+1 bleed, max 2 per
     * vampire, older vampires can burn as a D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder diveIntoMadness(String id) {
        return CardBuilder.create(id)
                .name("Dive into Madness")
                .type(CardTypes.ACTION)
                .disciplines("dem")
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.isInPlay()) {
                                        actor.set(Attributes.DIVE_INTO_MADNESS_DEM_EOT, true);
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(vampireWith("dem"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null && countAttachedCopies(actor, id) < 2) {
                                        ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    }
                                }))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && countAttachedCopies(subject, id) < 2)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_directed")
                        .name("Burn Dive into Madness")
                        .action(ActionDefinition.builder(id + ":burn_directed")
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            av.set(Attributes.TARGET_CARD, src.id());
                            if (src.controllerId() != null) {
                                av.set(Attributes.TARGET_PLAYER, src.controllerId());
                            }
                        }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || subject == null) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            return host != null
                                    && ActionCardHelpers.capacityOf(subject) > ActionCardHelpers.capacityOf(host);
                        }));
    }

    private static long countAttachedCopies(View bearer, String cardId) {
        return bearer.attachedViews().stream()
                .filter(a -> a.isInPlay()
                        && !a.isAnyContested()
                        && cardId.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    // =========================================================================
    // 8. 100566 Divine Sign
    // =========================================================================

    /**
     * Builds {@code Divine Sign} ({@code 100566}): +1 stealth; {@code [nec]} D choose any minion,
     * attach to acting minion (max 1 Divine Sign per minion), and unlock acting minion (+2
     * intercept against chosen minion; chosen minion can burn as D action); {@code [NEC]} as above
     * and if bearer blocks chosen minion, chosen minion's controller plays with an open hand during
     * the resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder divineSign(String id) {
        return CardBuilder.create(id)
                .name("Divine Sign")
                .type(CardTypes.ACTION)
                .disciplines("nec")
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.INTERCEPT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || provider.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(host.game(), provider)
                                || !Optional.of(host.id()).equals(provider.attachedToId())) {
                            return current;
                        }
                        boolean vsChosen = host.game().view().currentAction()
                                .map(a -> Optional.of(a.actingMinionId())
                                        .equals(provider.optionalId(Attributes.TARGET_MINION)))
                                .orElse(false);
                        if (!vsChosen) {
                            return current;
                        }
                        int base = ActionCardHelpers.parseInt(current.value(), 0);
                        return current.alter(String.valueOf(base + 2), "Divine Sign (+2 intercept)");
                    }
                })
                .gameAction(divineSignMode(id, false))
                .gameAction(divineSignMode(id, true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_directed")
                        .name("Burn Divine Sign")
                        .action(ActionDefinition.builder(id + ":burn_directed")
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            av.set(Attributes.TARGET_CARD, src.id());
                            if (src.controllerId() != null) {
                                av.set(Attributes.TARGET_PLAYER, src.controllerId());
                            }
                        }))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && subject != null
                                && Optional.of(subject.id()).equals(provider.optionalId(Attributes.TARGET_MINION))));
    }

    private static GameActionDefinitionBuilder divineSignMode(String id, boolean superior) {
        BiPredicate<Game, View> anyInPlayMinion = (game, v) -> isMinion().test(game, v)
                && !v.isAnyContested()
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR);
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View chosen = action.targetMinion().orElse(null);
                            if (actor == null || chosen == null || !actor.isInPlay()
                                    || !notHasAttachedCard(id).test(game, actor)) {
                                return;
                            }
                            ActionCardHelpers.attachActionCardToView(game, action, actor, card -> {
                                card.set(Attributes.TARGET_MINION, chosen.id());
                                card.setEffectLevel(superior
                                        ? Attributes.EFFECT_LEVEL_SUPERIOR
                                        : Attributes.EFFECT_LEVEL_INFERIOR);
                            });
                            actor.set(Attributes.LOCKED, false);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> anyInPlayMinion.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(superior ? vampireWithSuperior("nec") : vampireWith("nec"))
                .usable(allOf(
                        isReadyAndUnlocked(),
                        notHasAttachedCard(id),
                        existsViewMatching(anyInPlayMinion)));
    }

    // =========================================================================
    // 9. 100589 Drink the Blood of Ahriman
    // =========================================================================

    /**
     * Builds {@code Drink the Blood of Ahriman} ({@code 100589}): Lasombra, +1 stealth; attach to
     * acting Lasombra (+1 strength, cards requiring Obtenebration cost bearer 1 fewer blood; during
     * your unlock phase controller chooses whether bearer burns 1 blood or this card is burned per
     * {@code [ANK 20220503]}; burns if any ranged aggravated damage is inflicted on bearer even if
     * prevented or immune per {@code [ANK 20210324-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder drinkTheBloodOfAhriman(String id) {
        return CardBuilder.create(id)
                .name("Drink the Blood of Ahriman")
                .type(CardTypes.ACTION)
                .clan("Lasombra")
                .attributeEffect(Attributes.STRENGTH, 1)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext ctx) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View ahrimanView, CostContext ctx) {
                        if (ahrimanView == null
                                || ctx.card() == null
                                || ctx.payingMinion() == null
                                || !Optional.of(ctx.payingMinion().id()).equals(ahrimanView.attachedToId())) {
                            return CostDelta.ZERO;
                        }
                        if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                            return CostDelta.ZERO;
                        }
                        List<String> usedDiscs = ctx.gameActionDefinition() != null
                                ? ctx.gameActionDefinition().requiredDisciplines()
                                : List.of();
                        boolean requiresObt = !usedDiscs.isEmpty()
                                ? usedDiscs.stream().anyMatch(d -> "obt".equalsIgnoreCase(d)
                                || Disciplines.OBTENEBRATION.equalsIgnoreCase(d))
                                : ctx.card().get(Disciplines.OBTENEBRATION) != null;
                        return requiresObt ? CostDelta.blood(-1) : CostDelta.ZERO;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_upkeep")
                        .name("Drink the Blood of Ahriman: Burn 1 Blood or Burn Card")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                isActivePlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn()
                                && Objects.equals(provider.controllerId(), subject.id()))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether attached Lasombra burns 1 blood or Drink the Blood of Ahriman is burned")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                                    boolean canPay = av.provider()
                                            .flatMap(View::attachedTo)
                                            .map(h -> h.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                            .orElse(false);
                                    if (canPay) {
                                        opts.add(new ArgumentPromptSpec.OptionItem(
                                                "BURN_BLOOD", "Attached Lasombra burns 1 blood"));
                                    }
                                    opts.add(new ArgumentPromptSpec.OptionItem(
                                            "BURN_CARD", "Burn Drink the Blood of Ahriman"));
                                    return opts;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(View::isInPlay)
                                .ifPresent(card -> {
                                    card.markUsedThisTurn();
                                    String choice = av.optionalString(Attributes.OPTION).orElse("BURN_CARD");
                                    View bearer = card.attachedTo().orElse(null);
                                    if ("BURN_BLOOD".equalsIgnoreCase(choice)
                                            && bearer != null
                                            && bearer.isInPlay()
                                            && bearer.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(bearer, 1);
                                    } else {
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                    }
                                    game.reconcile();
                                })));
    }

    // =========================================================================
    // 10. 100592 Dual Form
    // =========================================================================

    /**
     * Builds {@code Dual Form} ({@code 100592}): 2 blood, +1 stealth; {@code [pro]} unlock acting
     * vampire and allow unlocking it once more during this minion phase; {@code [PRO]} permanently
     * reduce acting vampire's capacity by 1 (floored at 1 per {@code [RTR 19990712]}, persisting in
     * uncontrolled per {@code [LSJ 20051103]}), put this card in play locked as a non-unique
     * vampire copying clan, sect, new capacity, and current Disciplines ({@code [ANK 20170226]}
     * {@code [LSJ 20050116]}), optionally move up to 2 blood from acting vampire, and burn all
     * other members of the Dual Form chain if any leaves ready ({@code [LSJ 20050117]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dualForm(String id) {
        String moveBloodPromptId = id + ":move_blood";
        return CardBuilder.create(id)
                .name("Dual Form")
                .type(CardTypes.ACTION)
                .disciplines("pro")
                .bloodCost(2)
                .providedGameAction(GameActionDefinitionBuilder.create(moveBloodPromptId)
                        .name("Dual Form: Move Up to 2 Blood")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood (0 to 2) to move from acting vampire to Dual Form")
                                .min(0)
                                .max(av -> {
                                    int actorBlood = av.optionalId(Attributes.ACTING_MINION)
                                            .filter(av.game()::hasView)
                                            .map(av.game()::getView)
                                            .map(a -> a.optionalInteger(Attributes.BLOOD, 0))
                                            .orElse(0);
                                    int cap = av.optionalId(Attributes.TARGET_MINION)
                                            .filter(av.game()::hasView)
                                            .map(av.game()::getView)
                                            .map(ActionCardHelpers::capacityOf)
                                            .orElse(2);
                                    return Math.max(0, Math.min(2, Math.min(actorBlood, cap)));
                                })
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> {
                            View actor = av.optionalId(Attributes.ACTING_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            View clone = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            int move = Math.max(0, Math.min(2, av.optionalInteger(Attributes.AMOUNT, 0)));
                            if (move > 0 && actor != null && clone != null
                                    && actor.isInPlay() && clone.isInPlay()) {
                                int actual = Math.min(move, actor.optionalInteger(Attributes.BLOOD, 0));
                                int room = Math.max(0,
                                        ActionCardHelpers.capacityOf(clone)
                                                - clone.optionalInteger(Attributes.BLOOD, 0));
                                int transferred = Math.min(actual, room);
                                if (transferred > 0) {
                                    StandardGameActions.payBlood(actor, transferred);
                                    StandardGameActions.gainBloodCapped(clone, transferred);
                                }
                            }
                            av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .ifPresent(act -> {
                                        act.set(Attributes.FOLLOWUP_DONE, true);
                                        game.queue().push(Events.resolveAction(act.id()));
                                    });
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.isInPlay()) {
                                        actor.set(Attributes.LOCKED, false);
                                        int charges = actor.optionalInteger(Attributes.DUAL_FORM_EXTRA_UNLOCK, 0);
                                        actor.set(Attributes.DUAL_FORM_EXTRA_UNLOCK, charges + 1);
                                    }
                                }))
                        .assignable(vampireWith("pro"))
                        .usable(readyWithBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    View card = action.sourceCard().orElse(null);
                                    if (actor == null || card == null
                                            || actor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                                        return;
                                    }
                                    // [LSJ 20050116] [LSJ 20051103] [RTR 19990712]: Reduce capacity by 1 first (floored at 1).
                                    int currentCap = ActionCardHelpers.capacityOf(actor);
                                    if (currentCap > 1) {
                                        int prevDelta = actor.optionalInteger(Attributes.PERMANENT_CAPACITY_DELTA, 0);
                                        actor.set(Attributes.PERMANENT_CAPACITY_DELTA, prevDelta - 1);
                                    }
                                    int copiedCap = Math.max(1, ActionCardHelpers.capacityOf(actor));
                                    String copiedClan = evaluatedClan(actor)
                                            .map(Clan::displayName)
                                            .orElseGet(() -> actor.get(Card.CLAN));
                                    Sect copiedSect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    // [ANK 20170226]: Snapshot current effective disciplines onto the new vampire.
                                    Map<String, DisciplineLevel> snapDiscs = new LinkedHashMap<>();
                                    for (String disc : Disciplines.ALL) {
                                        DisciplineLevel lvl = CardRequirements.effectiveDisciplineLevel(actor, disc);
                                        if (lvl == DisciplineLevel.INFERIOR || lvl == DisciplineLevel.SUPERIOR) {
                                            snapDiscs.put(disc, lvl);
                                        }
                                    }
                                    // [LSJ 20050117]: Link into the same Dual Form chain if actor already belongs to one.
                                    String group = actor.optionalString(Attributes.DUAL_FORM_GROUP)
                                            .filter(s -> !s.isBlank())
                                            .orElseGet(() -> UUID.randomUUID().toString());
                                    actor.set(Attributes.DUAL_FORM_GROUP, group);

                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, copiedCap);
                                    card.set(Attributes.BLOOD, 0);
                                    card.set(Attributes.LOCKED, true);
                                    card.set(Attributes.SECT, copiedSect.name());
                                    if (copiedClan != null && !copiedClan.isBlank()) {
                                        card.set(Attributes.CLAN, copiedClan);
                                    }
                                    for (Map.Entry<String, DisciplineLevel> e : snapDiscs.entrySet()) {
                                        card.set(e.getKey(), e.getValue().name());
                                    }
                                    card.set(Attributes.DUAL_FORM_GROUP, group);
                                    card.moveTo(Region.READY);
                                    card.syncProvidedGameActions();
                                    PlayerView ctrl = action.actingPlayer();
                                    ctrl.reconcile();
                                    game.reconcile();

                                    if (actor.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                moveBloodPromptId,
                                                ctrl.id(),
                                                ctrl.id(),
                                                action.id(),
                                                Map.of(
                                                        Attributes.ACTING_MINION, actor.id().toString(),
                                                        Attributes.TARGET_MINION, card.id().toString()));
                                    }
                                }))
                        .assignable(allOf(vampireWithSuperior("pro"), isNonSterile()))
                        .usable(readyWithBlood(2)));
    }

    /**
     * Creates the standard vampire {@link GameActionDefinition} allowing a vampire with
     * {@link Attributes#DUAL_FORM_EXTRA_UNLOCK} charges from {@code Dual Form [pro]} ({@code 100592})
     * to unlock again during the current minion phase.
     *
     * @return the {@code Dual Form [pro]} extra minion-phase unlock definition
     */
    public static GameActionDefinition dualFormExtraUnlock() {
        return GameActionDefinitionBuilder.create(DUAL_FORM_UNLOCK_AGAIN)
                .name("Dual Form: Unlock Again")
                .use()
                .assignable(isVampire().and((g, s) -> s != null
                        && s.optionalInteger(Attributes.DUAL_FORM_EXTRA_UNLOCK, 0) > 0))
                .usable((game, subject) -> game != null
                        && subject != null
                        && game.view().phase() == Phase.MINION
                        && game.view().currentWindow() == GameWindow.MINION_PHASE_ACTION
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentAction().isEmpty()
                        && game.view().currentCombat().isEmpty()
                        && Objects.equals(subject.controllerId(), game.view().activePlayerId())
                        && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !subject.isAnyContested()
                        && subject.optionalBoolean(Attributes.LOCKED, false)
                        && subject.optionalInteger(Attributes.DUAL_FORM_EXTRA_UNLOCK, 0) > 0)
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    int rem = vamp.optionalInteger(Attributes.DUAL_FORM_EXTRA_UNLOCK, 0) - 1;
                    vamp.set(Attributes.DUAL_FORM_EXTRA_UNLOCK, rem > 0 ? String.valueOf(rem) : null);
                    vamp.set(Attributes.LOCKED, false);
                }))
                .build();
    }
}
