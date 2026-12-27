package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.*;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations for Action Shard 2 C-prefix cards ({@code 100280} through {@code 100441},
 * 24 cards).
 */
public final class ActionShard2StubHelpersC {

    private static final List<String> GREAT_BEAST_DISCIPLINE_OPTIONS = List.of(
            Disciplines.ABOMBWE,
            Disciplines.ANIMALISM,
            Disciplines.AUSPEX,
            Disciplines.BLOOD_SORCERY,
            Disciplines.CELERITY,
            Disciplines.CHIMERSTRY,
            Disciplines.DAIMOINON,
            Disciplines.DEMENTATION,
            Disciplines.DOMINATE,
            Disciplines.FORTITUDE,
            Disciplines.MELPOMINEE,
            Disciplines.MYTHERCERIA,
            Disciplines.NECROMANCY,
            Disciplines.OBEAH,
            Disciplines.OBFUSCATE,
            Disciplines.OBLIVION,
            Disciplines.OBTENEBRATION,
            Disciplines.POTENCE,
            Disciplines.PRESENCE,
            Disciplines.PROTEAN,
            Disciplines.QUIETUS,
            Disciplines.SANGUINUS,
            Disciplines.SERPENTIS,
            Disciplines.SPIRITUS,
            Disciplines.TEMPORIS,
            Disciplines.THANATOSIS,
            Disciplines.VALEREN,
            Disciplines.VICISSITUDE,
            Disciplines.VISCERATIKA);

    private ActionShard2StubHelpersC() {
    }

    // =========================================================================
    // 1. 100280 Call the Great Beast
    // =========================================================================

    /**
     * Builds {@code Call the Great Beast} ({@code 100280}): Baali, 1 blood, +1 stealth; put on
     * acting Baali with X ritual counters (X = capacity); bearer can add 1 counter as +1 stealth
     * action (putting 11th counter puts a vampire in play per {@code [LSJ 20060815]}); at 11+
     * counters, move to ready region, burn Baali, choose 3 Disciplines at superior, becoming a
     * 9-cap unique clanless Independent infernal vampire with 4 strength, 3 bleed, 9 blood, D rush,
     * and 1 damage prevention per combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder callTheGreatBeast(String id) {
        String chooseDiscId = id + ":choose_disciplines";
        return CardBuilder.create(id)
                .name("Call the Great Beast")
                .type(CardTypes.ACTION)
                .clan("Baali")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .preventionSpec(DamagePreventionSpec.builder("prevent1")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .packetMatcher((game, combat, packet) -> packet.targetMinionId() != null
                                        && game.hasView(packet.targetMinionId())
                                        && game.getView(packet.targetMinionId())
                                        .optionalBoolean(Attributes.BECAME_VAMPIRE, false))
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View baali = action.actingMinion();
                                    View card = action.sourceCard().orElse(null);
                                    if (baali == null || card == null) {
                                        return;
                                    }
                                    int cap = ActionCardHelpers.capacityOf(baali);
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.COUNTERS, cap);
                                    card.moveTo(Region.IN_PLAY);
                                    baali.attachView(card);
                                    card.syncProvidedGameActions();
                                    game.reconcile();
                                    if (cap >= 11) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, chooseDiscId, action.actingPlayerId(), card.id(), action.id());
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.BAALI))
                        .usable(allOf(
                                readyWithBlood(1),
                                // [LSJ 20101130]: Cannot play with an 11-capacity vampire if you already control Great Beast.
                                (game, subject) -> subject != null
                                        && (ActionCardHelpers.capacityOf(subject) < 11
                                        || (isNonSterile().test(game, subject)
                                        && !controlsGreatBeastVampire(game, subject.controllerId()))))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Call the Great Beast: Add 1 Ritual Counter")
                        .action(ActionDefinition.builder(id + ":add_counter")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(c -> c.isInPlay() && !c.optionalBoolean(Attributes.BECAME_VAMPIRE, false))
                                        .ifPresent(card -> card.set(Attributes.COUNTERS,
                                                card.optionalInteger(Attributes.COUNTERS, 0) + 1))))
                        .assignable(vampireOfClan(Clan.BAALI))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !provider.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) < 10
                                && ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && inPhase(Phase.MINION).test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":awaken")
                        .name("Call the Great Beast: Add 11th Ritual Counter and Awaken")
                        .action(ActionDefinition.builder(id + ":awaken")
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View card = action.sourceCard().orElse(null);
                                    if (card == null || !card.isInPlay()
                                            || card.optionalBoolean(Attributes.BECAME_VAMPIRE, false)) {
                                        return;
                                    }
                                    int next = card.optionalInteger(Attributes.COUNTERS, 0) + 1;
                                    card.set(Attributes.COUNTERS, next);
                                    if (next >= 11) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, chooseDiscId, action.actingPlayerId(), card.id(), action.id());
                                    }
                                }))
                        // [LSJ 20060815] [LSJ 20011212] [LSJ 20080604]: Requires non-sterile Baali.
                        .assignable(allOf(vampireOfClan(Clan.BAALI), isNonSterile()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !provider.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) == 10
                                && ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && inPhase(Phase.MINION).test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)
                                && !controlsGreatBeastVampire(game, subject.controllerId())))
                .providedGameAction(GameActionDefinitionBuilder.create(chooseDiscId)
                        .name("Call the Great Beast: Choose 3 Superior Disciplines")
                        .use()
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .description("Choose 3 Disciplines for Call the Great Beast at superior")
                                .selections(3, 3)
                                .options(GREAT_BEAST_DISCIPLINE_OPTIONS.stream()
                                        .map(d -> new ArgumentPromptSpec.OptionItem(d, d))
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View beast = av.subject().orElse(null);
                            if (beast != null && beast.isInPlay()) {
                                View baali = beast.attachedTo().orElse(null);
                                if (baali != null) {
                                    baali.detachView(beast);
                                    baali.reconcile();
                                }
                                UUID ctrlId = av.controllerId();
                                beast.set(Attributes.CONTROLLER, ctrlId);
                                beast.set(Attributes.COUNTERS, (String) null);
                                beast.set(Attributes.BECAME_VAMPIRE, true);
                                beast.set(Attributes.CAPACITY, 9);
                                beast.set(Attributes.BLOOD, 9);
                                beast.set(Attributes.STRENGTH, 4);
                                beast.set(Attributes.BLEED_AMOUNT, 3);
                                beast.set(Attributes.SECT, Sect.INDEPENDENT.name());
                                beast.set(Attributes.CLAN, "");
                                beast.set(Card.INFERNAL, "true");
                                beast.set(Attributes.LOCKED, false);
                                String chosenRaw = av.optionalString(Attributes.OPTION).orElse("");
                                for (String tok : chosenRaw.split(",")) {
                                    String disc = tok.trim();
                                    if (!disc.isEmpty()) {
                                        beast.set(disc, DisciplineLevel.SUPERIOR.name());
                                    }
                                }
                                beast.moveTo(Region.READY);
                                beast.syncProvidedGameActions();
                                if (baali != null && baali.isInPlay()) {
                                    StandardGameActions.burnPermanentToAshHeap(game, baali);
                                }
                                contestOtherGreatBeasts(game, beast);
                                game.view().player(ctrlId).reconcile();
                                game.reconcile();
                            }
                            resumeFollowUpAction(game, av);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Call the Great Beast: Enter Combat")
                        .action(ActionDefinition.builder(id + ":rush")
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(allOf(isMinion(), isReady())))
                        .assignable((game, subject) -> subject != null
                                && subject.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                                && id.equals(subject.optionalString(Attributes.CARD_ID).orElse(null)))
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.id().equals(subject.id())
                                && subject.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                                && inPhase(Phase.MINION).test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)
                                && ActionCardHelpers.existsOtherReadyMinion((actor, t) ->
                                isMinion().test(game, t) && !actor.controllerId().equals(t.controllerId()))
                                .test(game, subject)));
    }

    private static boolean controlsGreatBeastVampire(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        return game.views().anyMatch(v -> (v.isInPlay() || v.isAnyContested())
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && "100280".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                && v.optionalBoolean(Attributes.BECAME_VAMPIRE, false));
    }

    private static void contestOtherGreatBeasts(Game game, View enteringBeast) {
        List<View> allBeasts = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && "100280".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.optionalBoolean(Attributes.BECAME_VAMPIRE, false))
                .toList();
        if (allBeasts.size() > 1) {
            boolean twoPlayer = game.view().players().stream().filter(p -> !p.isOusted()).count() <= 2;
            for (View b : allBeasts) {
                if (twoPlayer) {
                    b.contestInPlay();
                } else {
                    b.contest();
                }
            }
        }
    }

    // =========================================================================
    // 2. 100316 Chain of Command
    // =========================================================================

    /**
     * Builds {@code Chain of Command} ({@code 100316}): cost X blood, +1 stealth; {@code [dom]}
     * put X younger uncontrolled vampires in play with +1 blood from blood bank (no unique
     * vampires already in play or duplicate uniques); commanded vampires must bleed; when one
     * bleeds successfully or all that can bleed have, move all surviving members to bottom of
     * crypt; {@code [DOM]} move X+1 younger vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chainOfCommand(String id) {
        return CardBuilder.create(id)
                .name("Chain of Command")
                .type(CardTypes.ACTION)
                .disciplines("dom")
                .bloodCost("X")
                .gameAction(chainOfCommandMode(false))
                .gameAction(chainOfCommandMode(true));
    }

    private static GameActionDefinitionBuilder chainOfCommandMode(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .putsVampireInPlay()
                        .variableBloodCost((game, action) -> {
                            int count = ActionCardHelpers.parseUuidCsv(
                                    action.optionalString(Attributes.TARGET_CARD).orElse("")).size();
                            return Math.max(0, superior ? count - 1 : count);
                        })
                        .resolveAction((game, action) -> {
                            List<UUID> chosenIds = ActionCardHelpers.parseUuidCsv(
                                    action.optionalString(Attributes.TARGET_CARD).orElse(""));
                            if (chosenIds.isEmpty()) {
                                return;
                            }
                            PlayerView ctrl = action.actingPlayer();
                            String groupId = UUID.randomUUID().toString();
                            for (UUID uid : chosenIds) {
                                if (!game.hasView(uid)) {
                                    continue;
                                }
                                View v = game.getView(uid);
                                if (v.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                        || !ctrl.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        || isUniqueVampireAlreadyInPlay(game, v)) {
                                    continue;
                                }
                                v.set(Attributes.CONTROLLER, ctrl.id());
                                v.set(Attributes.LOCKED, false);
                                v.set(Attributes.BLOOD, v.optionalInteger(Attributes.BLOOD, 0) + 1);
                                v.set(Attributes.CHAIN_OF_COMMAND_GROUP, groupId);
                                v.set(Attributes.CHAIN_OF_COMMAND_BLED, false);
                                v.moveTo(Region.READY);
                                v.syncProvidedGameActions();
                            }
                            ctrl.reconcile();
                            game.reconcile();
                            // [LSJ 20040518-2]: If none of the vampires can bleed, move them all to bottom of crypt immediately.
                            if (!anyGroupMemberCanStillBleed(game, groupId)) {
                                returnChainOfCommandGroupToCryptBottom(game, groupId);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose younger uncontrolled vampires to put into play")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .selections(1, 12)
                        .maxSelections(av -> av.subject()
                                .map(actor -> Math.max(1, actor.optionalInteger(Attributes.BLOOD, 0) + (superior ? 1 : 0)))
                                .orElse(1))
                        .candidates(av -> chainOfCommandCandidateIds(av.game(), av.subject().orElse(null)))
                        .validator((av, chosen) -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null || chosen.isEmpty()) {
                                return false;
                            }
                            int requiredBlood = Math.max(0, superior ? chosen.size() - 1 : chosen.size());
                            if (actor.optionalInteger(Attributes.BLOOD, 0) < requiredBlood) {
                                return false;
                            }
                            // [LSJ 20040722]: Cannot bring out two copies of the same unique vampire.
                            Set<String> seenUniqueKeys = new HashSet<>();
                            for (UUID uid : chosen) {
                                if (!av.game().hasView(uid)) {
                                    return false;
                                }
                                View v = av.game().getView(uid);
                                Card c = v.optionalCard().orElse(null);
                                if (c != null && c.isUnique()) {
                                    String key = c.name();
                                    if (!seenUniqueKeys.add(key)) {
                                        return false;
                                    }
                                }
                            }
                            return true;
                        })
                        .build())
                .assignable(superior ? vampireWithSuperior("dom") : vampireWith("dom"))
                .usable(allOf(
                        superior ? isReadyAndUnlocked() : readyWithBlood(1),
                        isNonSterile(),
                        (game, subject) -> !chainOfCommandCandidateIds(game, subject).isEmpty()));
    }

    private static List<UUID> chainOfCommandCandidateIds(Game game, View actor) {
        if (game == null || actor == null || actor.controllerId() == null) {
            return List.of();
        }
        int actorCap = ActionCardHelpers.capacityOf(actor);
        return game.view().player(actor.controllerId()).uncontrolled().stream()
                .filter(v -> isVampire().test(game, v))
                .filter(v -> ActionCardHelpers.capacityOf(v) < actorCap)
                .filter(v -> !isUniqueVampireAlreadyInPlay(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isUniqueVampireAlreadyInPlay(Game game, View candidate) {
        Card candCard = candidate.optionalCard().orElse(null);
        if (candCard == null || !candCard.isUnique()) {
            return false;
        }
        String name = candCard.name();
        return game.views().anyMatch(v -> !v.id().equals(candidate.id())
                && (v.isInPlay() || v.isAnyContested())
                && isVampire().test(game, v)
                && v.optionalCard().filter(Card::isUnique).map(c -> name.equals(c.name())).orElse(false));
    }

    /**
     * Post-action hook invoked by {@link GameEventHandler} when an action completes: if the acting
     * minion belongs to a {@code Chain of Command} ({@code 100316}) group and either bled
     * successfully or no group member can still bleed, moves all surviving in-play members of that
     * group to the bottom of their owner's crypt ({@code [LSJ 20040616]} {@code [LSJ 20040518-2]}).
     *
     * @param game    current game instance
     * @param action  completed action view
     * @param outcome final action outcome
     */
    public static void applyPostActionChainOfCommand(Game game, ActionView action, ActionOutcome outcome) {
        if (game == null || action == null) {
            return;
        }
        View actor = action.actingMinion();
        if (actor == null) {
            return;
        }
        if (action.optionalBoolean("coagulatedEntityApplied", false) && actor.isInPlay()) {
            actor.set(Attributes.CAPACITY, action.optionalString("coagulatedPrevCap").orElse(null));
            actor.set(Attributes.STRENGTH, action.optionalString("coagulatedPrevStr").orElse(null));
            int restoredCap = ActionCardHelpers.capacityOf(actor);
            if (restoredCap > 0 && actor.optionalInteger(Attributes.BLOOD, 0) > restoredCap) {
                actor.set(Attributes.BLOOD, restoredCap);
            }
        }
        String groupId = actor.optionalString(Attributes.CHAIN_OF_COMMAND_GROUP).orElse("");
        if (groupId.isBlank()) {
            return;
        }
        if (action.actionKind() == ActionKind.BLEED) {
            actor.set(Attributes.CHAIN_OF_COMMAND_BLED, true);
        }
        boolean bledSuccessfully = action.actionKind() == ActionKind.BLEED
                && outcome == ActionOutcome.SUCCESSFUL
                && (action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) > 0 || action.bleedAmount() > 0);
        if (bledSuccessfully || !anyGroupMemberCanStillBleed(game, groupId)) {
            returnChainOfCommandGroupToCryptBottom(game, groupId);
        }
    }

    private static boolean anyGroupMemberCanStillBleed(Game game, String groupId) {
        GameActionDefinition bleedDef = game.gameActionDefinitions()
                .findById(StandardGameActions.BLEED)
                .orElse(null);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && groupId.equals(v.optionalString(Attributes.CHAIN_OF_COMMAND_GROUP).orElse(null))
                        && !v.optionalBoolean(Attributes.CHAIN_OF_COMMAND_BLED, false)
                        && !v.optionalBoolean(Attributes.LOCKED, false))
                .anyMatch(v -> bleedDef == null || ActionModifier.actionDefinitionProhibitionReason(
                        game, v, StandardGameActions.BLEED).isEmpty());
    }

    private static void returnChainOfCommandGroupToCryptBottom(Game game, String groupId) {
        List<View> survivors = game.views()
                .filter(v -> (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && groupId.equals(v.optionalString(Attributes.CHAIN_OF_COMMAND_GROUP).orElse(null)))
                .toList();
        for (View v : survivors) {
            v.set(Attributes.CHAIN_OF_COMMAND_GROUP, (String) null);
            v.set(Attributes.CHAIN_OF_COMMAND_BLED, (String) null);
            // [LSJ 20041201-2]: Library token vampires burn instead of entering the crypt.
            if (v.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                    || v.optionalCard().map(c -> !c.isCrypt()).orElse(false)) {
                StandardGameActions.burnPermanentToAshHeap(game, v);
                continue;
            }
            for (View att : List.copyOf(v.attachedViews())) {
                if (att.isInPlay()) {
                    StandardGameActions.burnPermanentToAshHeap(game, att);
                } else {
                    v.detachView(att);
                }
            }
            UUID ownerId = v.optionalId(Attributes.OWNER).orElse(v.controllerId());
            PlayerView owner = ownerId != null && game.hasView(ownerId) ? game.view().player(ownerId) : null;
            v.set(Attributes.BLOOD, 0);
            v.set(Attributes.LOCKED, false);
            if (owner != null) {
                v.set(Attributes.CONTROLLER, owner.id());
                int maxIdx = owner.crypt().stream()
                        .mapToInt(c -> c.optionalInteger(Attributes.INDEX, -1))
                        .max()
                        .orElse(-1);
                v.set(Attributes.INDEX, maxIdx + 1);
            }
            v.moveTo(Region.CRYPT);
            v.revokeProvidedGameActions();
            if (owner != null) {
                owner.reconcile();
            }
        }
        game.reconcile();
    }

    // =========================================================================
    // 3. 100320 Chameleon
    // =========================================================================

    /**
     * Builds {@code Chameleon} ({@code 100320}): Baron, Anarch ({@code [LSJ 20080603]}), cost X
     * blood, +1 stealth D action; take control of a younger vampire of capacity X who entered play
     * since your last minion phase (excluding merges per {@code [PIB 20150728]}, usable on own
     * vampire per {@code [LSJ 20080803-2]}) and make that vampire Anarch.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chameleon(String id) {
        return CardBuilder.create(id)
                .name("Chameleon")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .variableBloodCost((game, action) -> action.targetMinion()
                                        .map(ActionCardHelpers::capacityOf)
                                        .orElse(0))
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> !t.isAnyContested()
                                                && (t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                || t.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR))
                                        .ifPresent(target -> {
                                            PlayerView newCtrl = action.actingPlayer();
                                            if (!newCtrl.id().equals(target.controllerId())) {
                                                CryptCardHelpers.transferMinionControl(game, target, newCtrl);
                                            }
                                            target.set(Attributes.SECT, Sect.ANARCH.name());
                                            game.checkTitleContest(target);
                                            game.reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> chameleonTargets(av.game(), av.subject().orElse(null)).stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> !chameleonTargets(game, subject).isEmpty())));
    }

    private static List<View> chameleonTargets(Game game, View actor) {
        if (game == null || actor == null || actor.controllerId() == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(actor.controllerId());
        String rawEntered = ctrl.optionalString(Attributes.RECENT_ENTERED_PLAY_MINIONS).orElse("");
        if (rawEntered.isBlank()) {
            return List.of();
        }
        Set<String> enteredIds = new HashSet<>(Arrays.asList(rawEntered.split(",")));
        int actorCap = ActionCardHelpers.capacityOf(actor);
        int actorBlood = actor.optionalInteger(Attributes.BLOOD, 0);
        return game.views()
                .filter(v -> !v.isAnyContested()
                        && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && enteredIds.contains(v.id().toString())
                        && isVampire().test(game, v))
                .filter(v -> {
                    int cap = ActionCardHelpers.capacityOf(v);
                    return cap < actorCap && cap <= actorBlood;
                })
                .toList();
    }

    // =========================================================================
    // 4. 100330 Charge of the Buffalo
    // =========================================================================

    /**
     * Builds {@code Charge of the Buffalo} ({@code 100330}): {@code [for]} D enter combat with a
     * locked minion (fizzles if unlocked at resolution per {@code [ANK 20210124]}); {@code [spi]}
     * D enter combat with a minion, set round-1 range to close (skipping Determine Range per
     * {@code [RTR 19970630]}), and acting vampire's round-1 initial strike is hand strike at +1
     * damage; {@code [SPI]} as {@code [spi]} at +2 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chargeOfTheBuffalo(String id) {
        BiPredicate<Game, View> lockedMinion = allOf(isMinion(), isReady(), isLocked());
        BiPredicate<Game, View> anyReadyMinion = allOf(isMinion(), isReady());
        return CardBuilder.create(id)
                .name("Charge of the Buffalo")
                .type(CardTypes.ACTION)
                .disciplines("spi for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> action.targetMinion()
                                        // [ANK 20210124]: Fizzles if target is no longer locked when unblocked action resolves.
                                        .filter(t -> isReady().test(game, t)
                                                && !t.isAnyContested()
                                                && t.optionalBoolean(Attributes.LOCKED, false))
                                        .ifPresent(t -> StandardGameActions.resolveEnterCombatAction(game, action))))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(lockedMinion))
                        .assignable(vampireWith("for"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                ActionCardHelpers.existsOtherReadyMinion((actor, t) ->
                                        lockedMinion.test(actor.game(), t)
                                                && !actor.controllerId().equals(t.controllerId())))))
                .gameAction(chargeOfTheBuffaloSpiMode(1, anyReadyMinion, vampireWith("spi")))
                .gameAction(chargeOfTheBuffaloSpiMode(2, anyReadyMinion, vampireWithSuperior("spi")));
    }

    private static GameActionDefinitionBuilder chargeOfTheBuffaloSpiMode(
            int handBonus, BiPredicate<Game, View> anyReadyMinion, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .enterCombat()
                        .directed((game, actionView) -> {
                            if (actionView != null) {
                                actionView.set(Attributes.CHARGE_BUFFALO_CLOSE_RANGE, true);
                                actionView.set(Attributes.CHARGE_BUFFALO_HAND_BONUS, handBonus);
                            }
                            return true;
                        })
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(StandardGameActions.otherControllerMinionTargetArgument(anyReadyMinion))
                .assignable(assignable)
                .usable(allOf(
                        isReadyAndUnlocked(),
                        ActionCardHelpers.existsOtherReadyMinion((actor, t) ->
                                anyReadyMinion.test(actor.game(), t)
                                        && !actor.controllerId().equals(t.controllerId()))));
    }

    // =========================================================================
    // 5. 100334 Charming Lobby
    // =========================================================================

    /**
     * Builds {@code Charming Lobby} ({@code 100334}): +1 stealth political action; {@code [pre]}
     * call a referendum listed on a political action card in your hand (play that card at
     * resolution per {@code [ANK 20220704]}) or allowed by an effect in play; if that referendum
     * passes, the next referendum called by any vampire passes automatically
     * ({@code [PIB 20110719]} {@code [TOM 19950921]}); {@code [PRE]} +2 votes in that first
     * referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder charmingLobby(String id) {
        return CardBuilder.create(id)
                .name("Charming Lobby")
                .type(CardTypes.ACTION)
                .disciplines("pre")
                .gameAction(charmingLobbyMode(false))
                .gameAction(charmingLobbyMode(true));
    }

    private static GameActionDefinitionBuilder charmingLobbyMode(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.POLITICAL)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            // Handled via ActionView.startReferendum -> startCharmingLobbyReferendum
                        }))
                .evaluate((game, av) -> {
                    if (superior) {
                        av.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
                    } else {
                        av.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                    }
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a political action card in hand or an in-play card allowing a referendum")
                        .entityTypes(EntityType.MINION, EntityType.CARD, EntityType.PERMANENT)
                        .regions(Region.HAND, Region.READY, Region.IN_PLAY)
                        .candidates(av -> av.subject()
                                .map(actor -> eligibleCharmingLobbySources(av.game(), actor).stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(superior ? vampireWithSuperior("pre") : vampireWith("pre"))
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, actor) -> !eligibleCharmingLobbySources(game, actor).isEmpty()));
    }

    private static List<View> eligibleCharmingLobbySources(Game game, View actor) {
        if (game == null || actor == null || actor.controllerId() == null) {
            return List.of();
        }
        PlayerView caller = game.view().player(actor.controllerId());
        List<View> result = new ArrayList<>();
        // 1. Political action cards strictly in hand ([ANK 20201029]: excludes "as if from hand").
        for (CardView hc : caller.hand()) {
            if (matchingHandPoliticalReferendum(game, actor, hc).isPresent()) {
                result.add(hc);
            }
        }
        // 2. Effects in play providing a political action usable by this vampire.
        for (View inPlay : game.views().filter(v -> v.isInPlay() && !v.isAnyContested()).toList()) {
            if (matchingInPlayPoliticalReferendum(game, actor, inPlay).isPresent()) {
                result.add(inPlay);
            }
        }
        return result;
    }

    private static Optional<ReferendumDefinition> matchingHandPoliticalReferendum(
            Game game, View actor, View handCardView) {
        if (handCardView == null
                || handCardView.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
            return Optional.empty();
        }
        Card polCard = handCardView.optionalCard().orElse(null);
        if (polCard == null || !CardTypes.POLITICAL_ACTION.equals(polCard.get(Card.TYPE))) {
            return Optional.empty();
        }
        String polId = polCard.id();
        PlayerView caller = game.view().player(actor.controllerId());
        String prohibitedPol = caller.optionalString(Attributes.PROHIBITED_POLITICAL_ACTIONS_THIS_TURN).orElse("");
        if (!prohibitedPol.isBlank() && Arrays.asList(prohibitedPol.split(",")).contains(polId)) {
            return Optional.empty();
        }
        if (Boolean.parseBoolean(polCard.get(Attributes.ONCE_PER_GAME))) {
            String playedCsv = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
            if (Arrays.asList(playedCsv.split(",")).contains(polId)) {
                return Optional.empty();
            }
        }
        int poolCost = CardCostCalculator.parsePrintedCost(polCard, Card.POOL_COST);
        int bloodCost = CardCostCalculator.parsePrintedCost(polCard, Card.BLOOD_COST);
        if (caller.pool() < poolCost || actor.optionalInteger(Attributes.BLOOD, 0) < bloodCost) {
            return Optional.empty();
        }
        List<ReferendumDefinition> refDefs = polCard.definedReferendumDefinitions();
        if (refDefs.isEmpty()) {
            return Optional.empty();
        }
        List<GameActionDefinition> polActions = polCard.definedGameActions().stream()
                .filter(ga -> ga.type() == GameActionType.ACTION)
                .toList();
        ReferendumDefinition chosen = null;
        for (int i = 0; i < polActions.size(); i++) {
            GameActionDefinition ga = polActions.get(i);
            if (ga.isAssignable(game, actor)) {
                String refId = game.actionDefinitions().findById(ga.id())
                        .flatMap(ActionDefinition::referendumDefinitionId)
                        .orElse(ga.id());
                chosen = game.referendumDefinitions().findById(refId)
                        .orElse(i < refDefs.size() ? refDefs.get(i) : refDefs.getFirst());
            }
        }
        return Optional.ofNullable(chosen);
    }

    private static Optional<ReferendumDefinition> matchingInPlayPoliticalReferendum(
            Game game, View actor, View inPlayView) {
        Card card = inPlayView.optionalCard().orElse(null);
        if (card == null || CombatModifier.isPermanentSuppressed(game, inPlayView)) {
            return Optional.empty();
        }
        for (String gaId : card.providedGameActionIds()) {
            GameActionDefinition ga = game.gameActionDefinitions().findById(gaId).orElse(null);
            ActionDefinition ad = game.actionDefinitions().findById(gaId).orElse(null);
            if (ga == null || ad == null || ad.actionKind() != ActionKind.POLITICAL) {
                continue;
            }
            boolean assignedToActor = actor.gameActionEntries().stream()
                    .anyMatch(e -> gaId.equals(e.definition().id())
                            && inPlayView.id().equals(e.providerId()));
            if (!assignedToActor && !inPlayView.controllerId().equals(actor.controllerId())) {
                continue;
            }
            if (!ga.isAssignable(game, actor)) {
                continue;
            }
            String refId = ad.referendumDefinitionId().orElse(ad.id());
            Optional<ReferendumDefinition> refOpt = game.referendumDefinitions().findById(refId);
            if (refOpt.isPresent()) {
                return refOpt;
            }
        }
        return Optional.empty();
    }

    /**
     * Invoked by {@link ActionView} when an unblocked {@code Charming Lobby} ({@code 100334})
     * action enters referendum resolution: plays the chosen Political Action card from hand (or
     * invokes the chosen in-play referendum effect), pays any printed cost of the chosen card, and
     * opens its referendum terms ({@code [ANK 20220704]} {@code [ANK 20201029-2]}).
     *
     * @param game   active game
     * @param action resolving {@code Charming Lobby} action view
     */
    public static void startCharmingLobbyReferendum(Game game, ActionView action) {
        View target = action.targetCard().orElse(null);
        View actor = action.actingMinion();
        if (target == null || actor == null) {
            action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
            game.queue().pushFirst(Events.resolveAction(action.id()));
            return;
        }
        Region targetRegion = target.optionalEnum(Attributes.REGION, Region.class, null);
        if (targetRegion == Region.HAND) {
            ReferendumDefinition refDef = matchingHandPoliticalReferendum(game, actor, target).orElse(null);
            if (refDef == null) {
                action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
                game.queue().pushFirst(Events.resolveAction(action.id()));
                return;
            }
            Card polCard = target.optionalCard().orElseThrow();
            int poolCost = CardCostCalculator.parsePrintedCost(polCard, Card.POOL_COST);
            int bloodCost = CardCostCalculator.parsePrintedCost(polCard, Card.BLOOD_COST);
            if (poolCost > 0) {
                StandardGameActions.payPool(game, action.actingPlayer(), poolCost);
            }
            if (bloodCost > 0) {
                StandardGameActions.payBlood(actor, bloodCost);
            }
            if (Boolean.parseBoolean(polCard.get(Attributes.ONCE_PER_GAME))) {
                String prev = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
                game.view().set(Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                        prev.isBlank() ? polCard.id() : prev + "," + polCard.id());
            }
            // Move Charming Lobby itself to ash heap and promote the played Political Action card
            // to AS_IS_PLAYED as action's SOURCE_CARD (replacing it from library per [ANK 20220704],
            // and allowing Delaying Tactics to return it to hand per [ANK 20201029-2]).
            action.sourceCard().ifPresent(lobbyCard -> GameEventHandler.movePlayedCardToAshHeap(game, lobbyCard));
            target.moveTo(Region.AS_IS_PLAYED);
            action.set(Attributes.SOURCE_CARD, target.id());
            action.actingPlayer().reconcile();
            GameEventHandler.enqueueDrawToHandSize(game, action.actingPlayerId());

            enterCharmingLobbyReferendum(game, action, refDef, target.id(), false);
            return;
        }
        if (target.isInPlay() && !target.isAnyContested()) {
            ReferendumDefinition refDef = matchingInPlayPoliticalReferendum(game, actor, target).orElse(null);
            if (refDef != null) {
                enterCharmingLobbyReferendum(
                        game, action, refDef, action.sourceCardId().orElse(target.id()), true);
                return;
            }
        }
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        game.queue().pushFirst(Events.resolveAction(action.id()));
    }

    private static void enterCharmingLobbyReferendum(
            Game game, ActionView action, ReferendumDefinition refDef, UUID sourceCardId, boolean noCardVote) {
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        action.set(Attributes.ACTION_STEP, ActionState.REFERENDUM);
        action.set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
        action.set(Attributes.BLOCKING_MINION, (UUID) null);
        action.set(Attributes.IMPULSE_PLAYER, (UUID) null);
        action.set(Attributes.CONSECUTIVE_PASSES, 0);
        game.view().startReferendumTerms(
                refDef.termsGameActionId(),
                action.actingPlayerId(),
                action.actingMinionId(),
                action.id(),
                sourceCardId);
        if (noCardVote) {
            game.view().currentReferendum()
                    .ifPresent(ref -> ref.set(Attributes.BUJO_REFERENDUM_NO_CARD_VOTE, true));
        }
    }

    // =========================================================================
    // 6. 100340 Children of Stone
    // =========================================================================

    /**
     * Builds {@code Children of Stone} ({@code 100340}): +2 stealth action; {@code [tha]} equip
     * with an equipment card from hand at -1 pool or -1 blood ({@code [TOM 19960130]});
     * {@code [vis]} search library (shuffle afterward) and/or hand for a Gargoyle creature retainer
     * and employ it; {@code [VIS]} as {@code [vis]} at -1 blood or -1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder childrenOfStone(String id) {
        String searchPromptId = id + ":employ_gargoyle_creature";
        return CardBuilder.create(id)
                .name("Children of Stone")
                .type(CardTypes.ACTION)
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> resolveChildrenOfStoneEquip(game, action)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an eligible equipment card in your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(actor -> eligibleHandEquipmentForStone(av.game(), actor).stream()
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWith("tha"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, actor) -> !eligibleHandEquipmentForStone(game, actor).isEmpty())))
                .gameAction(childrenOfStoneVisMode(false, searchPromptId))
                .gameAction(childrenOfStoneVisMode(true, searchPromptId))
                .providedGameAction(GameActionDefinitionBuilder.create(searchPromptId)
                        .name("Children of Stone: Choose Gargoyle Creature Retainer")
                        .use()
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Gargoyle creature retainer from your hand or library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND, Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> {
                                    ActionView parent = av.optionalId(Attributes.ACTION)
                                            .filter(av.game()::hasView)
                                            .map(aid -> av.game().getView(aid, ActionView.class))
                                            .orElse(null);
                                    if (parent == null) {
                                        return List.of();
                                    }
                                    boolean discount = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                            parent.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                                    return eligibleGargoyleCreatureRetainers(
                                            av.game(), parent.actingMinion(), discount ? 1 : 0).stream()
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            ActionView parent = av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .orElse(null);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            boolean searchedLib = true;
                            if (parent != null) {
                                boolean discount = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        parent.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                                UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                                View chosen = chosenId != null && game.hasView(chosenId) ? game.getView(chosenId) : null;
                                if (chosen != null) {
                                    Region fromRegion = chosen.optionalEnum(Attributes.REGION, Region.class, null);
                                    searchedLib = fromRegion == Region.LIBRARY;
                                    employGargoyleCreatureRetainer(
                                            game, parent.actingMinion(), ctrl, chosen, discount ? 1 : 0,
                                            fromRegion == Region.HAND);
                                }
                            }
                            if (searchedLib) {
                                shufflePlayerLibrary(ctrl);
                            }
                            resumeFollowUpAction(game, av);
                        }));
    }

    private static GameActionDefinitionBuilder childrenOfStoneVisMode(boolean superior, String searchPromptId) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.EMPLOY)
                        .baseStealth(2)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            PlayerView ctrl = action.actingPlayer();
                            List<CardView> matches = eligibleGargoyleCreatureRetainers(
                                    game, action.actingMinion(), superior ? 1 : 0);
                            if (matches.isEmpty()) {
                                shufflePlayerLibrary(ctrl);
                                return;
                            }
                            StandardGameActions.openFollowUpPrompt(
                                    game, searchPromptId, ctrl.id(), ctrl.id(), action.id());
                        }))
                .evaluate((game, av) -> av.setEffectLevel(
                        superior ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR))
                .assignable(superior ? vampireWithSuperior("vis") : vampireWith("vis"))
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()));
    }

    private static List<CardView> eligibleHandEquipmentForStone(Game game, View actor) {
        if (game == null || actor == null || actor.controllerId() == null
                || actor.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                || actor.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(actor.controllerId());
        int actorBlood = actor.optionalInteger(Attributes.BLOOD, 0);
        int ctrlPool = ctrl.pool();
        return ctrl.hand().stream()
                .filter(cv -> cv.optionalCard().map(c -> {
                    if (!CardTypes.EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE))) {
                        return false;
                    }
                    if (actor.booleanValue(Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value()
                            && net.vekn.vtes.effects.standard.StandardCardFollowUpActions
                            .isRangedWeaponOtherThanIvoryBow(c)) {
                        return false;
                    }
                    if (c.isUnique() && game.wouldSelfContest(ctrl.id(), cv)) {
                        return false;
                    }
                    boolean assignable = c.definedGameActions().stream()
                            .filter(ga -> ga.type() == GameActionType.ACTION)
                            .anyMatch(ga -> ga.isAssignable(game, actor));
                    if (!assignable) {
                        return false;
                    }
                    int pCost = CardCostCalculator.parsePrintedCost(c, Card.POOL_COST);
                    int bCost = CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST);
                    // Discount of 1 pool OR 1 blood.
                    boolean affordablePoolDisc = ctrlPool >= Math.max(0, pCost - 1) && actorBlood >= bCost;
                    boolean affordableBloodDisc = ctrlPool >= pCost && actorBlood >= Math.max(0, bCost - 1);
                    return affordablePoolDisc || affordableBloodDisc;
                }).orElse(false))
                .toList();
    }

    private static void resolveChildrenOfStoneEquip(Game game, ActionView action) {
        View actor = action.actingMinion();
        View target = action.targetCard().orElse(null);
        if (actor == null || !(target instanceof CardView card)
                || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
            return;
        }
        PlayerView ctrl = action.actingPlayer();
        Card def = card.optionalCard().orElse(null);
        if (def == null) {
            return;
        }
        int pCost = CardCostCalculator.parsePrintedCost(def, Card.POOL_COST);
        int bCost = CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST);
        if (pCost > 0 && (bCost == 0 || ctrl.pool() - (pCost - 1) >= 0)) {
            pCost = Math.max(0, pCost - 1);
        } else if (bCost > 0) {
            bCost = Math.max(0, bCost - 1);
        }
        if (ctrl.pool() < pCost || actor.optionalInteger(Attributes.BLOOD, 0) < bCost) {
            return;
        }
        if (pCost > 0) {
            StandardGameActions.payPool(game, ctrl, pCost);
        }
        if (bCost > 0) {
            StandardGameActions.payBlood(actor, bCost);
        }
        card.set(Attributes.CONTROLLER, ctrl.id());
        card.set(Attributes.LOCKED, false);
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
        card.syncProvidedGameActions();
        game.checkContest(card);
        ctrl.reconcile();
        game.reconcile();
        GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
    }

    private static List<CardView> eligibleGargoyleCreatureRetainers(Game game, View actor, int discount) {
        if (game == null || actor == null || actor.controllerId() == null
                || actor.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(actor.controllerId());
        int actorBlood = actor.optionalInteger(Attributes.BLOOD, 0);
        int ctrlPool = ctrl.pool();
        List<CardView> candidates = new ArrayList<>();
        candidates.addAll(ctrl.hand());
        candidates.addAll(ctrl.library());
        return candidates.stream()
                .filter(cv -> cv.optionalCard().map(c -> {
                    if (!CardTypes.RETAINER.equalsIgnoreCase(c.get(Card.TYPE))
                            || !c.hasSubtype(CardSubtypes.GARGOYLE_CREATURE)) {
                        return false;
                    }
                    if (c.isUnique() && game.wouldSelfContest(ctrl.id(), cv)) {
                        return false;
                    }
                    boolean assignable = c.definedGameActions().stream()
                            .filter(ga -> ga.type() == GameActionType.ACTION)
                            .anyMatch(ga -> ga.isAssignable(game, actor));
                    if (!assignable) {
                        return false;
                    }
                    int pCost = CardCostCalculator.parsePrintedCost(c, Card.POOL_COST);
                    int bCost = CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST);
                    boolean affordablePoolDisc = ctrlPool >= Math.max(0, pCost - discount) && actorBlood >= bCost;
                    boolean affordableBloodDisc = ctrlPool >= pCost && actorBlood >= Math.max(0, bCost - discount);
                    return affordablePoolDisc || affordableBloodDisc;
                }).orElse(false))
                .toList();
    }

    private static void employGargoyleCreatureRetainer(
            Game game, View actor, PlayerView ctrl, View retView, int discount, boolean fromHand) {
        Card def = retView.optionalCard().orElse(null);
        if (def == null || actor == null || !actor.isInPlay()) {
            return;
        }
        int pCost = CardCostCalculator.parsePrintedCost(def, Card.POOL_COST);
        int bCost = CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST);
        if (discount > 0) {
            if (pCost > 0) {
                pCost = Math.max(0, pCost - discount);
            } else if (bCost > 0) {
                bCost = Math.max(0, bCost - discount);
            }
        }
        if (ctrl.pool() < pCost || actor.optionalInteger(Attributes.BLOOD, 0) < bCost) {
            return;
        }
        if (pCost > 0) {
            StandardGameActions.payPool(game, ctrl, pCost);
        }
        if (bCost > 0) {
            StandardGameActions.payBlood(actor, bCost);
        }
        int life = Math.max(1, CardCostCalculator.parsePrintedCost(def, Card.LIFE));
        retView.set(Attributes.CONTROLLER, ctrl.id());
        retView.set(Attributes.LOCKED, false);
        retView.set(Attributes.LIFE, life);
        retView.set(Attributes.STARTING_LIFE, life);
        retView.moveTo(Region.IN_PLAY);
        actor.attachView(retView);
        retView.syncProvidedGameActions();
        game.checkContest(retView);
        ctrl.reconcile();
        game.reconcile();
        if (fromHand) {
            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
        }
    }

    private static void shufflePlayerLibrary(PlayerView player) {
        if (player == null) {
            return;
        }
        player.reconcile();
        List<CardView> lib = new ArrayList<>(player.library());
        Collections.shuffle(lib);
        for (int i = 0; i < lib.size(); i++) {
            lib.get(i).set(Attributes.INDEX, i);
        }
        player.reconcile();
    }

    // =========================================================================
    // 7. 100341 Chill of Oblivion
    // =========================================================================

    /**
     * Builds {@code Chill of Oblivion} ({@code 100341}): +1 stealth action; {@code [nec]} put on a
     * ready vampire you control (max 1 per vampire; bearer can burn in combat to treat aggravated
     * damage as normal until end of combat); {@code [NEC]} as above and acting vampire unlocks
     * during your next discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chillOfOblivion(String id) {
        BiPredicate<View, View> ownEligibleVamp = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !v.isAnyContested()
                && actor.controllerId().equals(v.controllerId())
                && notHasAttachedCard(id).test(actor.game(), v);
        return CardBuilder.create(id)
                .name("Chill of Oblivion")
                .type(CardTypes.ACTION)
                .disciplines("nec")
                .gameAction(chillOfOblivionMode(id, ownEligibleVamp, false))
                .gameAction(chillOfOblivionMode(id, ownEligibleVamp, true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_combat")
                        .name("Chill of Oblivion: Burn to Treat Aggravated Damage as Normal")
                        .combat(CombatEffectDefinition.builder(id + ":agg_to_normal")
                                .duration(CombatEffectDuration.COMBAT)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && game.view().currentCombat()
                                .filter(c -> c.isCombatant(subject.id()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    private static GameActionDefinitionBuilder chillOfOblivionMode(
            String id, BiPredicate<View, View> ownEligibleVamp, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.targetMinion()
                                    .filter(t -> ownEligibleVamp.test(actor, t))
                                    .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                            game, action, target, null));
                            if (superior && actor != null && actor.isInPlay()) {
                                actor.set(Attributes.UNLOCK_YOUR_NEXT_DISCARD_PHASE, action.actingPlayerId());
                            }
                        }))
                .argument(ActionCardHelpers.actorScopedMinionArgument(ownEligibleVamp))
                .assignable(superior ? vampireWithSuperior("nec") : vampireWith("nec"))
                .usable(allOf(
                        isReadyAndUnlocked(),
                        ActionCardHelpers.existsActorScopedView(ownEligibleVamp)));
    }

    // =========================================================================
    // 8. 100355 Clandestine Contract
    // =========================================================================

    /**
     * Builds {@code Clandestine Contract} ({@code 100355}): Contract, Banu Haqim cap 5+, 1 pool,
     * +1 stealth D action; enter combat with a minion and put this card on target minion recording
     * this Banu Haqim; chosen Banu Haqim can enter combat with attached minion as +1 stealth D
     * action ({@code [ANK 20220910]} {@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder clandestineContract(String id) {
        BiPredicate<Game, View> eligibleActor = allOf(vampireOfClan(Clan.BANU_HAQIM), hasMinCapacity(5));
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady());
        return CardBuilder.create(id)
                .name("Clandestine Contract")
                .type(CardTypes.ACTION)
                .subtype("Contract")
                .clan("Banu Haqim")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    if (actor == null || target == null
                                            || !isReady().test(game, target) || target.isAnyContested()) {
                                        return;
                                    }
                                    action.sourceCard().ifPresent(card -> {
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.set(Attributes.ACTING_MINION, actor.id());
                                        card.moveTo(Region.IN_PLAY);
                                        target.attachView(card);
                                        card.syncProvidedGameActions();
                                        game.reconcile();
                                    });
                                    CombatView.createFromAction(game, action, actor.id(), target.id(), false);
                                }))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(readyMinion))
                        .assignable(eligibleActor)
                        .usable(allOf(
                                readyWithPool(1),
                                ActionCardHelpers.existsOtherReadyMinion((actor, t) ->
                                        readyMinion.test(actor.game(), t)
                                                && !actor.controllerId().equals(t.controllerId())))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Clandestine Contract: Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.findActionSource(game, action)
                                            .flatMap(View::attachedToId)
                                            .ifPresent(hostId -> action.set(Attributes.TARGET_MINION, hostId));
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .evaluate((game, av) -> av.provider()
                                .flatMap(View::attachedTo)
                                .ifPresent(host -> {
                                    av.set(Attributes.TARGET_MINION, host.id());
                                    if (host.controllerId() != null) {
                                        av.set(Attributes.TARGET_PLAYER, host.controllerId());
                                    }
                                }))
                        .assignable(eligibleActor)
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null
                                    || !Optional.of(subject.id()).equals(provider.optionalId(Attributes.ACTING_MINION))) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            return host != null
                                    && host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !host.isAnyContested()
                                    && !subject.controllerId().equals(host.controllerId());
                        }));
    }

    // =========================================================================
    // 9. 100359 Clio's Kiss
    // =========================================================================

    /**
     * Builds {@code Clio's Kiss} ({@code 100359}): 1 blood, +1 stealth; {@code [dom]} D burn 1 pool
     * from a Methuselah contesting a card with you; {@code [tem]} exchange a card from hand for a
     * non-unique non-master library card in your ash heap ({@code [LSJ 20000222]}); {@code [TEM]} D
     * choose a Methuselah contesting a vampire with you — they yield their copy and if no other
     * Methuselah is contesting the vampire, turn it face up unlocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cliosKiss(String id) {
        return CardBuilder.create(id)
                .name("Clio's Kiss")
                .type(CardTypes.ACTION)
                .disciplines("tem dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetPlayer()
                                        .filter(tp -> !tp.isOusted()
                                                && isContestingCardWith(game, action.actingPlayerId(), tp.id(), false))
                                        .ifPresent(tp -> StandardGameActions.payPool(game, tp, 1))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> playersContestingWith(av.game(), av.controllerId(), false))
                                .build())
                        .assignable(vampireWith("dom"))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, s) -> s != null && !playersContestingWith(game, s.controllerId(), false).isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    View handCard = action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    View ashCard = action.optionalId(Attributes.TARGET_CARD_2)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    if (handCard == null || ashCard == null
                                            || handCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                                            || ashCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                                            || !ctrl.id().equals(handCard.controllerId())
                                            || !ctrl.id().equals(ashCard.ownerId())) {
                                        return;
                                    }
                                    int handIdx = handCard.optionalInteger(Attributes.INDEX, ctrl.hand().size());
                                    handCard.moveTo(Region.ASH_HEAP);
                                    ashCard.set(Attributes.CONTROLLER, ctrl.id());
                                    ashCard.set(Attributes.INDEX, handIdx);
                                    ashCard.moveTo(Region.HAND);
                                    ctrl.reconcile();
                                    List<CardView> newHand = ctrl.hand();
                                    for (int i = 0; i < newHand.size(); i++) {
                                        newHand.get(i).set(Attributes.INDEX, i);
                                    }
                                    ctrl.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card in your hand to exchange")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> {
                                    UUID playedId = av.provider().map(View::id).orElse(null);
                                    return av.game().view().player(av.controllerId()).hand().stream()
                                            .filter(c -> !c.id().equals(playedId))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose a non-unique non-master library card in your ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> cliosKissEligibleAshHeapCards(av.game(), av.controllerId()))
                                .build())
                        .assignable(vampireWith("tem"))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, s) -> s != null
                                        && game.view().player(s.controllerId()).hand().size() >= 2
                                        && !cliosKissEligibleAshHeapCards(game, s.controllerId()).isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetPlayer()
                                        .filter(tp -> !tp.isOusted())
                                        .ifPresent(tp -> yieldContestedVampiresAgainstCaller(
                                                game, action.actingPlayerId(), tp.id()))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> playersContestingWith(av.game(), av.controllerId(), true))
                                .build())
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, s) -> s != null && !playersContestingWith(game, s.controllerId(), true).isEmpty())));
    }

    private static List<UUID> cliosKissEligibleAshHeapCards(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        return game.view().player(playerId).ashHeap().stream()
                .filter(cv -> cv.optionalCard().map(c -> !c.isCrypt()
                        && !c.isUnique()
                        && !CardTypes.MASTER.equalsIgnoreCase(c.get(Card.TYPE))).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> playersContestingWith(Game game, UUID callerId, boolean vampiresOnly) {
        if (game == null || callerId == null) {
            return List.of();
        }
        return game.view().players().stream()
                .filter(p -> !p.isOusted() && !p.id().equals(callerId))
                .filter(p -> isContestingCardWith(game, callerId, p.id(), vampiresOnly))
                .map(View::id)
                .toList();
    }

    private static boolean isContestingCardWith(Game game, UUID callerId, UUID otherPlayerId, boolean vampiresOnly) {
        List<View> callerContested = game.views()
                .filter(v -> v.isAnyContested()
                        && callerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && (!vampiresOnly || isVampire().test(game, v)))
                .toList();
        if (callerContested.isEmpty()) {
            return false;
        }
        for (View mine : callerContested) {
            String myName = mine.optionalCard().map(Card::name).orElse(null);
            if (myName == null) {
                continue;
            }
            boolean match = game.views().anyMatch(v -> !v.id().equals(mine.id())
                    && v.isAnyContested()
                    && otherPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                    && (!vampiresOnly || isVampire().test(game, v))
                    && myName.equals(v.optionalCard().map(Card::name).orElse(null)));
            if (match) {
                return true;
            }
        }
        return false;
    }

    private static void yieldContestedVampiresAgainstCaller(Game game, UUID callerId, UUID targetPlayerId) {
        List<View> callerContestedVamps = game.views()
                .filter(v -> v.isAnyContested()
                        && callerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isVampire().test(game, v))
                .toList();
        for (View mine : callerContestedVamps) {
            String myName = mine.optionalCard().map(Card::name).orElse(null);
            if (myName == null) {
                continue;
            }
            List<View> theirs = game.views()
                    .filter(v -> v.isAnyContested()
                            && targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isVampire().test(game, v)
                            && myName.equals(v.optionalCard().map(Card::name).orElse(null)))
                    .toList();
            for (View yielded : theirs) {
                for (View att : List.copyOf(yielded.attachedViews())) {
                    yielded.detachView(att);
                    att.set(Attributes.CONTESTED_IN_PLAY, false);
                    att.set(Attributes.LOCKED, false);
                    att.moveTo(Region.ASH_HEAP);
                    att.optionalId(Attributes.OWNER)
                            .filter(game::hasView)
                            .map(game.view()::player)
                            .ifPresent(PlayerView::reconcile);
                }
                UUID yOwner = yielded.optionalId(Attributes.OWNER).orElse(targetPlayerId);
                yielded.set(Attributes.CONTESTED_IN_PLAY, false);
                yielded.set(Attributes.CONTESTED, false);
                yielded.set(Attributes.PRE_CONTEST_REGION, (String) null);
                yielded.set(Attributes.LOCKED, false);
                yielded.set(Attributes.BLOOD, 0);
                yielded.moveTo(Region.ASH_HEAP);
                if (game.hasView(yOwner)) {
                    game.view().player(yOwner).reconcile();
                }
                if (!targetPlayerId.equals(yOwner) && game.hasView(targetPlayerId)) {
                    game.view().player(targetPlayerId).reconcile();
                }
            }
            boolean stillContestedByOthers = game.views().anyMatch(v -> !v.id().equals(mine.id())
                    && v.isAnyContested()
                    && isVampire().test(game, v)
                    && myName.equals(v.optionalCard().map(Card::name).orElse(null)));
            if (!stillContestedByOthers && mine.isAnyContested()) {
                Region restore = mine.optionalEnum(Attributes.PRE_CONTEST_REGION, Region.class, Region.READY);
                if (restore != Region.READY && restore != Region.TORPOR) {
                    restore = Region.READY;
                }
                mine.set(Attributes.CONTESTED_IN_PLAY, false);
                mine.set(Attributes.CONTESTED, false);
                mine.set(Attributes.PRE_CONTEST_REGION, (String) null);
                mine.moveTo(restore);
                mine.set(Attributes.LOCKED, false);
                mine.syncProvidedGameActions();
                game.view().player(callerId).reconcile();
            }
        }
        game.reconcile();
    }

    // =========================================================================
    // 10. 100360 Cloak of Blood
    // =========================================================================

    /**
     * Builds {@code Cloak of Blood} ({@code 100360}): requires vampire with capacity &gt; 5 who can
     * commit diablerie; D diablerize a vampire in torpor (fizzles if no longer in torpor per
     * {@code [ANK 20210124]}), optionally gain 1 level of a Discipline the victim had, and gain +2
     * votes in the resulting blood hunt referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cloakOfBlood(String id) {
        String gainDiscPromptId = id + ":gain_discipline";
        BiPredicate<Game, View> torporTarget = (game, v) -> isVampire().test(game, v)
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                && !v.isAnyContested()
                && v.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) <= 0;
        return CardBuilder.create(id)
                .name("Cloak of Blood")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.DIABLERIE)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    View victim = action.targetMinion().orElse(null);
                                    if (actor == null || victim == null || !torporTarget.test(game, victim)) {
                                        return;
                                    }
                                    if (action.optionalString("cloakVictimDisciplines").isEmpty()) {
                                        List<String> upgradeable = victimDisciplinesUpgradeableBy(actor, victim);
                                        action.set("cloakVictimDisciplines",
                                                upgradeable.isEmpty() ? "NONE" : String.join(",", upgradeable));
                                    }
                                    StandardMinionLifecycleActions.resolveDiablerieAction(game, action);
                                    if (game.view().currentGameAction().isPresent()) {
                                        // Older-vampire library discipline search is active; it re-queues ResolveActionEvent.
                                        return;
                                    }
                                    applyCloakOfBloodPostDiablerie(game, action, actor, gainDiscPromptId);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> torporTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(isVampire(), hasMinCapacity(6), isNotBloodCursed()))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                existsViewMatching(torporTarget),
                                (game, subject) -> subject != null
                                        && ActionModifier.actionDefinitionProhibitionReason(
                                        game, subject, StandardGameActions.DIABLERIE).isEmpty())))
                .providedGameAction(GameActionDefinitionBuilder.create(gainDiscPromptId)
                        .name("Cloak of Blood: Optionally Gain 1 Level of Victim's Discipline")
                        .use()
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a Discipline from the victim to gain 1 level, or PASS")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                                    ActionView act = av.optionalId(Attributes.ACTION)
                                            .filter(av.game()::hasView)
                                            .map(aid -> av.game().getView(aid, ActionView.class))
                                            .orElse(null);
                                    if (act != null) {
                                        String raw = act.optionalString("cloakVictimDisciplines").orElse("NONE");
                                        if (!"NONE".equals(raw) && !raw.isBlank()) {
                                            for (String d : raw.split(",")) {
                                                String trimmed = d.trim();
                                                if (!trimmed.isEmpty()) {
                                                    opts.add(new ArgumentPromptSpec.OptionItem(trimmed, trimmed));
                                                }
                                            }
                                        }
                                    }
                                    opts.add(new ArgumentPromptSpec.OptionItem("PASS", "Do not gain a Discipline level"));
                                    return opts;
                                })
                                .build())
                        .evaluate((game, av) -> {
                            String choice = av.optionalString(Attributes.OPTION).orElse("PASS").trim();
                            View actor = av.subject().orElse(null);
                            if (actor != null && actor.isInPlay() && !"PASS".equalsIgnoreCase(choice)) {
                                DisciplineLevel cur = actor.enumValue(choice, DisciplineLevel.class, null).value();
                                if (cur == null || cur == DisciplineLevel.NONE) {
                                    actor.set(choice, DisciplineLevel.INFERIOR.name());
                                } else if (cur == DisciplineLevel.INFERIOR) {
                                    actor.set(choice, DisciplineLevel.SUPERIOR.name());
                                }
                            }
                            resumeFollowUpAction(game, av);
                        }));
    }

    private static List<String> victimDisciplinesUpgradeableBy(View actor, View victim) {
        List<String> result = new ArrayList<>();
        for (String disc : Disciplines.ALL) {
            DisciplineLevel victimLvl = victim.enumValue(disc, DisciplineLevel.class, null).value();
            if (victimLvl != DisciplineLevel.INFERIOR && victimLvl != DisciplineLevel.SUPERIOR) {
                continue;
            }
            DisciplineLevel actorLvl = actor.enumValue(disc, DisciplineLevel.class, null).value();
            if (actorLvl != DisciplineLevel.SUPERIOR) {
                result.add(disc);
            }
        }
        return result;
    }

    private static void applyCloakOfBloodPostDiablerie(
            Game game, ActionView action, View actor, String gainDiscPromptId) {
        game.view().currentReferendum().ifPresent(ref -> {
            if (ref.isBloodHunt()) {
                String existing = ref.optionalString(Attributes.MINION_BONUS_VOTES).orElse("");
                String token = actor.id() + ":2";
                ref.set(Attributes.MINION_BONUS_VOTES,
                        existing.isBlank() ? token : existing + "," + token);
            }
        });
        String raw = action.optionalString("cloakVictimDisciplines").orElse("NONE");
        if (!"NONE".equals(raw) && !raw.isBlank() && actor.isInPlay()) {
            StandardGameActions.openFollowUpPrompt(
                    game, gainDiscPromptId, action.actingPlayerId(), actor.id(), action.id());
        }
    }

    // =========================================================================
    // 11. 100369 Coagulated Entity
    // =========================================================================

    /**
     * Builds {@code Coagulated Entity} ({@code 100369}): choose X other ready same-circle Blood
     * Brothers you control ({@code [LSJ 20020609]}); {@code [san]} D enter combat with a ready
     * minion controlled by another Methuselah; if successful, acting vampire gets +X strength and
     * +X capacity during this action, and before combat begins each chosen Blood Brother must move
     * 1 blood to acting vampire or this action is canceled; {@code [SAN]} as above and acting
     * vampire may prevent up to X damage during that combat ({@code [RTR 20041202]}
     * {@code [ANK 20200318]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder coagulatedEntity(String id) {
        String supCarryoverId = id + ":sup_prevent";
        return CardBuilder.create(id)
                .name("Coagulated Entity")
                .type(CardTypes.ACTION)
                .disciplines("san")
                .combatEffect(CombatEffectDefinition.builder(supCarryoverId)
                        .duration(CombatEffectDuration.COMBAT)
                        .preventionSpec(DamagePreventionSpec.builder(id + ":prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.UNLIMITED)
                                .packetMatcher((game, combat, packet) ->
                                        combat.optionalInteger("coagulatedPreventionPool", 0) > 0)
                                .build())
                        .onPreventedPacket((game, combat, eff, packet, prevented) -> {
                            if (prevented > 0) {
                                int cur = combat.optionalInteger("coagulatedPreventionPool", 0);
                                combat.set("coagulatedPreventionPool", Math.max(0, cur - prevented));
                            }
                        }))
                .gameAction(coagulatedEntityMode(id, supCarryoverId, false))
                .gameAction(coagulatedEntityMode(id, supCarryoverId, true));
    }

    private static GameActionDefinitionBuilder coagulatedEntityMode(
            String id, String supCarryoverId, boolean superior) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady());
        ActionDefinition.Builder actBuilder = ActionDefinition.builder()
                .directed(true)
                .enterCombat();
        if (superior) {
            actBuilder.combatCarryover(CombatCarryoverSpec.onEnterCombat(
                    CombatCarryoverSpec.Target.ACTING_MINION, supCarryoverId));
        }
        return GameActionDefinitionBuilder.create()
                .action(actBuilder
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View target = action.targetMinion().orElse(null);
                            if (actor == null || target == null
                                    || !isReady().test(game, target) || target.isAnyContested()) {
                                return;
                            }
                            List<UUID> helpers = ActionCardHelpers.parseUuidCsv(
                                    action.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            // Verify every chosen Blood Brother can move 1 blood before combat begins.
                            List<View> helperViews = new ArrayList<>(helpers.size());
                            for (UUID hid : helpers) {
                                View h = game.hasView(hid) ? game.getView(hid) : null;
                                if (h == null
                                        || h.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                        || h.isAnyContested()
                                        || h.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                    // Canceled before combat begins!
                                    return;
                                }
                                helperViews.add(h);
                            }
                            int x = helperViews.size();
                            if (x > 0) {
                                int baseCap = ActionCardHelpers.capacityOf(actor);
                                int baseStr = actor.integerValue(Attributes.STRENGTH, 1).value();
                                action.set("coagulatedEntityApplied", true);
                                action.set("coagulatedPrevCap", actor.get(Attributes.CAPACITY));
                                action.set("coagulatedPrevStr", actor.get(Attributes.STRENGTH));
                                actor.set(Attributes.CAPACITY, baseCap + x);
                                actor.set(Attributes.STRENGTH, baseStr + x);
                                for (View h : helperViews) {
                                    StandardGameActions.payBlood(h, 1);
                                    StandardGameActions.gainBloodCapped(actor, 1);
                                }
                            }
                            CombatView combat = CombatView.createFromAction(
                                    game, action, actor.id(), target.id(), false);
                            if (x > 0 && superior) {
                                combat.set("coagulatedPreventionPool", x);
                            }
                        }))
                .argument(StandardGameActions.otherControllerMinionTargetArgument(readyMinion))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                        .description("Choose X other ready Blood Brothers in the same circle")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 10)
                        .candidates(av -> av.subject()
                                .map(s -> ActionCardHelpers.otherReadyCircleBloodBrothers(av.game(), s).stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(superior ? vampireWithSuperior("san") : vampireWith("san"))
                .usable(allOf(
                        isReadyAndUnlocked(),
                        ActionCardHelpers.existsOtherReadyMinion((actor, t) ->
                                readyMinion.test(actor.game(), t)
                                        && !actor.controllerId().equals(t.controllerId()))));
    }

    // =========================================================================
    // 12. 100375 Cold Amber's Hold
    // =========================================================================

    /**
     * Builds {@code Cold Amber's Hold} ({@code 100375}): 2 blood, D action; give this card to
     * another Methuselah (max 1 Cold Amber's Hold per Methuselah) and move an action card from that
     * Methuselah's ash heap to this card (burned if Cold Amber's Hold leaves play per
     * {@code [LSJ 20021128]}); chosen action costs that Methuselah's vampires +1 blood; any vampire
     * can move up to 4 blood to this card as a +1 stealth action; burn when it has 4 blood counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder coldAmbersHold(String id) {
        return CardBuilder.create(id)
                .name("Cold Amber's Hold")
                .type(CardTypes.ACTION)
                .bloodCost(2)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext ctx) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View holdView, CostContext ctx) {
                        if (holdView == null
                                || ctx.actionType() != GameActionType.ACTION
                                || ctx.card() == null
                                || ctx.payingMinion() == null
                                || !isVampire().test(ctx.game(), ctx.payingMinion())) {
                            return CostDelta.ZERO;
                        }
                        if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                            return CostDelta.ZERO;
                        }
                        UUID victimPid = holdView.controllerId();
                        String lockedActionCardId = holdView.optionalString(
                                Attributes.COLD_AMBER_SURCHARGE_CARD_ID).orElse("");
                        if (victimPid != null
                                && victimPid.equals(ctx.payingMinion().controllerId())
                                && !lockedActionCardId.isBlank()
                                && lockedActionCardId.equals(ctx.card().id())) {
                            return CostDelta.blood(1);
                        }
                        return CostDelta.ZERO;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView targetPlayer = action.targetPlayer().orElse(null);
                                    View ashAction = action.targetCard().orElse(null);
                                    View holdCard = action.sourceCard().orElse(null);
                                    if (targetPlayer == null || targetPlayer.isOusted()
                                            || holdCard == null || ashAction == null
                                            || playerHasColdAmbersHold(game, targetPlayer.id())
                                            || ashAction.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                                            || !targetPlayer.id().equals(ashAction.ownerId())) {
                                        return;
                                    }
                                    String chosenCardId = ashAction.optionalString(Attributes.CARD_ID).orElse("");
                                    holdCard.set(Attributes.CONTROLLER, targetPlayer.id());
                                    holdCard.set(Attributes.BLOOD, 0);
                                    holdCard.set(Attributes.COLD_AMBER_STORED_CARD, ashAction.id());
                                    holdCard.set(Attributes.COLD_AMBER_SURCHARGE_CARD_ID, chosenCardId);
                                    holdCard.moveTo(Region.IN_PLAY);
                                    targetPlayer.attachView(holdCard);

                                    ashAction.moveTo(Region.REMOVED);
                                    holdCard.attachView(ashAction);

                                    holdCard.syncProvidedGameActions();
                                    targetPlayer.reconcile();
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> coldAmbersEligiblePlayers(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an action card in that Methuselah's ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.optionalId(Attributes.TARGET_PLAYER)
                                        .map(pid -> coldAmbersEligibleAshCards(av.game(), pid))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                readyWithBlood(2),
                                (game, s) -> s != null && !coldAmbersEligiblePlayers(game, s.controllerId()).isEmpty())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Cold Amber's Hold: Move Blood")
                        .action(ActionDefinition.builder(id + ":move_blood")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View hold = ActionCardHelpers.findActionSource(game, action).orElse(null);
                                    if (actor == null || hold == null || !hold.isInPlay() || hold.isAnyContested()) {
                                        return;
                                    }
                                    int current = hold.optionalInteger(Attributes.BLOOD, 0);
                                    int needed = Math.max(0, 4 - current);
                                    int requested = action.optionalInteger(Attributes.AMOUNT, 1);
                                    int move = Math.max(0, Math.min(requested,
                                            Math.min(needed, actor.optionalInteger(Attributes.BLOOD, 0))));
                                    if (move <= 0) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(actor, move);
                                    int updated = current + move;
                                    hold.set(Attributes.BLOOD, updated);
                                    if (updated >= 4) {
                                        StandardGameActions.burnPermanentToAshHeap(game, hold);
                                    }
                                    game.reconcile();
                                }))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood (1 to 4) to move onto Cold Amber's Hold")
                                .min(1)
                                .max(av -> {
                                    int holdBlood = av.provider().map(p -> p.optionalInteger(Attributes.BLOOD, 0)).orElse(0);
                                    int actorBlood = av.subject().map(s -> s.optionalInteger(Attributes.BLOOD, 0)).orElse(1);
                                    return Math.max(1, Math.min(4 - holdBlood, actorBlood));
                                })
                                .unit("blood")
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), readyWithBlood(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && provider.optionalInteger(Attributes.BLOOD, 0) < 4));
    }

    private static boolean playerHasColdAmbersHold(Game game, UUID playerId) {
        return game.views().anyMatch(v -> v.isInPlay()
                && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && "100375".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static List<UUID> coldAmbersEligiblePlayers(Game game, UUID actingPlayerId) {
        if (game == null || actingPlayerId == null) {
            return List.of();
        }
        return game.view().players().stream()
                .filter(p -> !p.isOusted() && !p.id().equals(actingPlayerId))
                .filter(p -> !playerHasColdAmbersHold(game, p.id()))
                .filter(p -> !coldAmbersEligibleAshCards(game, p.id()).isEmpty())
                .map(View::id)
                .toList();
    }

    private static List<UUID> coldAmbersEligibleAshCards(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return List.of();
        }
        return game.view().player(playerId).ashHeap().stream()
                .filter(cv -> cv.optionalCard()
                        .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(CardTypes.ACTION)
                                && !CardTypes.POLITICAL_ACTION.equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 13. 100387 Community Justice
    // =========================================================================

    /**
     * Builds {@code Community Justice} ({@code 100387}): Independent or Anarch vampire, +1 stealth
     * D action; burn a vampire who has diablerized a vampire of the same clan as this acting
     * vampire since your last turn ({@code [LSJ 20020429]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder communityJustice(String id) {
        return CardBuilder.create(id)
                .name("Community Justice")
                .type(CardTypes.ACTION)
                .sect(Sect.INDEPENDENT, Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> t.isInPlay() && !t.isAnyContested() && isVampire().test(game, t))
                                        .ifPresent(victim -> victim.burn(Region.ASH_HEAP))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> communityJusticeTargets(av.game(), av.subject().orElse(null)).stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(isVampire(), hasAnySect(Sect.INDEPENDENT, Sect.ANARCH)))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> !communityJusticeTargets(game, subject).isEmpty())));
    }

    private static List<View> communityJusticeTargets(Game game, View actor) {
        if (game == null || actor == null || actor.controllerId() == null) {
            return List.of();
        }
        Clan actorClan = evaluatedClan(actor).orElse(null);
        if (actorClan == null) {
            return List.of();
        }
        String raw = game.view().player(actor.controllerId())
                .optionalString(Attributes.RECENT_DIABLERIE_CLANS)
                .orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        String suffix = ":" + actorClan.displayName();
        Set<String> offenderIds = new HashSet<>();
        for (String tok : raw.split(",")) {
            String trimmed = tok.trim();
            if (trimmed.endsWith(suffix)) {
                offenderIds.add(trimmed.substring(0, trimmed.length() - suffix.length()));
            }
        }
        if (offenderIds.isEmpty()) {
            return List.of();
        }
        return game.views()
                .filter(v -> !v.isAnyContested()
                        && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && isVampire().test(game, v)
                        && offenderIds.contains(v.id().toString()))
                .toList();
    }

    // =========================================================================
    // 14. 100388 Compel the Spirit
    // =========================================================================

    /**
     * Builds {@code Compel the Spirit} ({@code 100388}): 1 blood, +1 stealth; {@code [nec]} move an
     * ally or retainer burned from play since your last turn from your ash heap to your hand
     * ({@code [RTR 19980928]} {@code [LSJ 20020429]} {@code [LSJ 20071014]}); {@code [NEC]} move it
     * to your ready region (or acting minion if a retainer) ignoring requirements and cost with
     * starting life (fresh instance able to act this turn per {@code [LSJ 20010627]}
     * {@code [LSJ 20100302-1]}, inferior discipline level per {@code [RBK employ-retainer]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder compelTheSpirit(String id) {
        return CardBuilder.create(id)
                .name("Compel the Spirit")
                .type(CardTypes.ACTION)
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(compelTheSpiritMode(false))
                .gameAction(compelTheSpiritMode(true));
    }

    private static GameActionDefinitionBuilder compelTheSpiritMode(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            PlayerView ctrl = action.actingPlayer();
                            View actor = action.actingMinion();
                            View card = action.targetCard().orElse(null);
                            if (card == null
                                    || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                                    || !ctrl.id().equals(card.ownerId())) {
                                return;
                            }
                            Card def = card.optionalCard().orElse(null);
                            if (def == null) {
                                return;
                            }
                            if (!superior) {
                                card.set(Attributes.CONTROLLER, ctrl.id());
                                card.set(Attributes.INDEX, ctrl.hand().size());
                                card.moveTo(Region.HAND);
                                ctrl.reconcile();
                                return;
                            }
                            int startingLife = Math.max(0, CardCostCalculator.parsePrintedCost(def, Card.LIFE));
                            card.set(Attributes.CONTROLLER, ctrl.id());
                            card.set(Attributes.LOCKED, false);
                            card.clearUsedThisTurn();
                            card.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
                            card.set(Attributes.ATTEMPTED_ACTION_THIS_TURN, (String) null);
                            if (Disciplines.ALL.stream().anyMatch(d -> def.get(d) != null)) {
                                card.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                            }
                            if (def.isAlly()) {
                                card.set(Attributes.LIFE, startingLife);
                                card.set(Attributes.STARTING_LIFE, startingLife);
                                card.moveTo(Region.READY);
                                card.syncProvidedGameActions();
                                game.checkContest(card);
                            } else if (actor != null && actor.isInPlay()) {
                                if (startingLife > 0) {
                                    card.set(Attributes.LIFE, startingLife);
                                    card.set(Attributes.STARTING_LIFE, startingLife);
                                }
                                card.moveTo(Region.IN_PLAY);
                                actor.attachView(card);
                                card.syncProvidedGameActions();
                                game.checkContest(card);
                            }
                            ctrl.reconcile();
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an ally or retainer burned from play since your last turn")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> compelTheSpiritCandidates(av.game(), av.controllerId()))
                        .build())
                .assignable(superior ? vampireWithSuperior("nec") : vampireWith("nec"))
                .usable(allOf(
                        readyWithBlood(1),
                        (game, s) -> s != null && !compelTheSpiritCandidates(game, s.controllerId()).isEmpty()));
    }

    private static List<UUID> compelTheSpiritCandidates(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        PlayerView player = game.view().player(playerId);
        String raw = player.optionalString(Attributes.RECENT_BURNED_FROM_PLAY).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        Set<String> recentIds = new HashSet<>();
        for (String tok : raw.split(",")) {
            int colon = tok.indexOf(':');
            if (colon > 0) {
                recentIds.add(tok.substring(0, colon).trim());
            } else if (!tok.isBlank()) {
                recentIds.add(tok.trim());
            }
        }
        return player.ashHeap().stream()
                .filter(cv -> cv.optionalBoolean(Attributes.BURNED_FROM_PLAY, false)
                        && recentIds.contains(cv.id().toString())
                        && cv.optionalCard().map(c -> c.isAlly()
                        || (c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(CardTypes.RETAINER)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 15. 100395 Concordance
    // =========================================================================

    /**
     * Builds {@code Concordance} ({@code 100395}): 1 blood, +1 stealth; {@code [ser]} D bleed
     * capped at 1 pool; {@code [dai]} requires infernal vampire — attach to acting vampire (treats
     * aggravated damage as normal, +1 strength, -1 stealth; persists even if vampire stops being
     * infernal per {@code [LSJ 20090207]}); {@code [DAI]} as {@code [dai]} plus grants Flight and
     * influence-phase burn 1 blood to unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder concordance(String id) {
        return CardBuilder.create(id)
                .name("Concordance")
                .type(CardTypes.ACTION)
                .disciplines("dai ser")
                .bloodCost(1)
                .attributeEffect(Attributes.STRENGTH, 1)
                .attributeEffect(Attributes.STEALTH, -1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Disciplines.FLIGHT;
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
                                || !Optional.of(host.id()).equals(provider.attachedToId())
                                || !Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
                            return current;
                        }
                        String cur = current.value();
                        if (cur == null || cur.isBlank() || DisciplineLevel.NONE.name().equalsIgnoreCase(cur)) {
                            return current.alter(DisciplineLevel.INFERIOR.name(), "Concordance [DAI] (Flight)");
                        }
                        return current;
                    }
                })
                .combatEffect(CombatEffectDefinition.builder(id + ":agg_to_normal")
                        .duration(CombatEffectDuration.COMBAT)
                        .treatAggravatedAsNormal(true))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.capBleedAmount(action, 1);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(vampireWith("ser"))
                        .usable(readyWithBlood(1)))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 1, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        allOf(vampireWith("dai"), isInfernal()), false))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 1, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        allOf(vampireWithSuperior("dai"), isInfernal()), false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":influence_unlock")
                        .name("Concordance: Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isReady(),
                                isLocked(),
                                canPayBlood(1),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && subject.controllerId().equals(game.view().activePlayerId()))
                        .evaluate((game, av) -> av.subject().ifPresent(bearer -> {
                            StandardGameActions.payBlood(bearer, 1);
                            bearer.set(Attributes.LOCKED, false);
                        })));
    }

    // =========================================================================
    // 16-19. Condemnation Cycle (100397, 100398, 100399, 100400)
    // =========================================================================

    private static GameActionDefinitionBuilder condemnationLockYoungerMode(String disciplineCode) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> isReady().test(game, t) && !t.isAnyContested())
                                .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                .argument(ActionCardHelpers.youngerReadyVampireArg())
                .assignable(vampireWith(disciplineCode))
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, s) -> !ActionCardHelpers.youngerReadyVampires(game, s).isEmpty()));
    }

    private static GameActionDefinitionBuilder condemnationAttachMode(
            boolean superior, boolean vampiresOnly) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View target = action.targetMinion().orElse(null);
                            View card = action.sourceCard().orElse(null);
                            if (target == null || card == null
                                    || !isReady().test(game, target) || target.isAnyContested()) {
                                return;
                            }
                            if (vampiresOnly && !isVampire().test(game, target)) {
                                return;
                            }
                            // Burn all other condemnation cards on this minion before/on attach.
                            List<View> otherCondemnations = target.attachedViews().stream()
                                    .filter(att -> att.isInPlay()
                                            && !att.id().equals(card.id())
                                            && att.optionalCard().map(c -> c.hasSubtype("Condemnation")).orElse(false))
                                    .toList();
                            card.setEffectLevel(superior
                                    ? Attributes.EFFECT_LEVEL_SUPERIOR
                                    : Attributes.EFFECT_LEVEL_INFERIOR);
                            card.set(Attributes.CONTROLLER, action.actingPlayerId());
                            card.moveTo(Region.IN_PLAY);
                            target.attachView(card);
                            card.syncProvidedGameActions();
                            for (View old : otherCondemnations) {
                                StandardGameActions.burnPermanentToAshHeap(game, old);
                            }
                            game.reconcile();
                        }))
                .argument(vampiresOnly ? ActionCardHelpers.readyVampireTargetArg() : ActionCardHelpers.anyReadyMinionArg())
                .assignable(allOf(
                        superior ? vampireWithSuperior("dai") : vampireWith("dai"),
                        isInfernal()))
                .usable(allOf(
                        isReadyAndUnlocked(),
                        existsViewMatching(allOf(
                                vampiresOnly ? isVampire() : isMinion(),
                                isReady(),
                                notAnyContested()))));
    }

    /**
     * Builds {@code Condemnation: Betrayed} ({@code 100397}): +1 stealth, Condemnation;
     * {@code [ser]} D lock a younger vampire; {@code [dai]} infernal — D attach to a ready minion
     * (bleed actions cost attached minion +1 blood; allies cannot pay blood costs; burn all other
     * condemnation cards on target); {@code [DAI]} as {@code [dai]} and attached minion's
     * controller burns the top card of their library during their unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder condemnationBetrayed(String id) {
        return CardBuilder.create(id)
                .name("Condemnation: Betrayed")
                .type(CardTypes.ACTION)
                .subtype("Condemnation")
                .disciplines("dai ser")
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> actionDefinitionProhibitionReason(
                            Game game, View source, View actingMinion, String actionDefId) {
                        if (!Optional.of(actingMinion.id()).equals(source.attachedToId())) {
                            return Optional.empty();
                        }
                        boolean isBleed = StandardGameActions.BLEED.equals(actionDefId)
                                || game.actionDefinitions().findById(actionDefId)
                                .map(ad -> ad.actionKind() == ActionKind.BLEED)
                                .orElse(false);
                        if (!isBleed) {
                            return Optional.empty();
                        }
                        if (!isVampire().test(game, actingMinion)) {
                            return Optional.of("Allies cannot pay blood costs for bleed actions (Condemnation: Betrayed)");
                        }
                        int baseCardBlood = game.gameActionDefinitions().findById(actionDefId)
                                .flatMap(GameActionDefinition::cardId)
                                .map(cid -> game.cards().byId(cid))
                                .map(c -> CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST))
                                .orElse(0);
                        long betrayedCount = actingMinion.attachedViews().stream()
                                .filter(att -> att.isInPlay()
                                        && !att.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, att)
                                        && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                                .count();
                        if (actingMinion.optionalInteger(Attributes.BLOOD, 0) < baseCardBlood + betrayedCount) {
                            return Optional.of("Insufficient blood for bleed action (Condemnation: Betrayed)");
                        }
                        return Optional.empty();
                    }
                })
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext ctx) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View betrayedView, CostContext ctx) {
                        if (betrayedView == null
                                || ctx.actionType() != GameActionType.ACTION
                                || ctx.payingMinion() == null
                                || !Optional.of(ctx.payingMinion().id()).equals(betrayedView.attachedToId())) {
                            return CostDelta.ZERO;
                        }
                        String gaId = ctx.gameActionDefinition() != null ? ctx.gameActionDefinition().id() : null;
                        boolean isBleed = StandardGameActions.BLEED.equals(gaId)
                                || (gaId != null && ctx.game() != null
                                && ctx.game().actionDefinitions().findById(gaId)
                                .map(ad -> ad.actionKind() == ActionKind.BLEED)
                                .orElse(false));
                        return isBleed ? CostDelta.blood(1) : CostDelta.ZERO;
                    }
                })
                .gameAction(condemnationLockYoungerMode("ser"))
                .gameAction(condemnationAttachMode(false, false))
                .gameAction(condemnationAttachMode(true, false))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_mill")
                        .name("Condemnation: Betrayed: Burn Top Library Card")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src)
                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .flatMap(View::attachedTo)
                                .filter(host -> host.isInPlay() && !host.isAnyContested()
                                        && Objects.equals(context.subjectId(), host.controllerId()))
                                .ifPresent(host -> {
                                    PlayerView hostCtrl = game.view().player(host.controllerId());
                                    if (!hostCtrl.library().isEmpty()) {
                                        hostCtrl.library().getFirst().moveTo(Region.ASH_HEAP);
                                        hostCtrl.reconcile();
                                    }
                                })));
    }

    /**
     * Builds {@code Condemnation: Doomed} ({@code 100398}): +1 stealth, Condemnation; {@code [obf]}
     * D lock a younger vampire; {@code [dai]} infernal — D attach to a ready minion (-1 stealth,
     * burn other condemnations); {@code [DAI]} as {@code [dai]} and if attached minion is blocked,
     * their controller burns 1 pool before block resolution ({@code [ANK 20220116]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder condemnationDoomed(String id) {
        return CardBuilder.create(id)
                .name("Condemnation: Doomed")
                .type(CardTypes.ACTION)
                .subtype("Condemnation")
                .disciplines("dai obf")
                .attributeEffect(Attributes.STEALTH, -1)
                .gameAction(condemnationLockYoungerMode("obf"))
                .gameAction(condemnationAttachMode(false, false))
                .gameAction(condemnationAttachMode(true, false));
    }

    /**
     * Builds {@code Condemnation: Languid} ({@code 100399}): +1 stealth, Condemnation;
     * {@code [pre]} D lock a younger vampire; {@code [dai]} infernal — D attach to a ready minion
     * (-1 strength, burn other condemnations); {@code [DAI]} as {@code [dai]} and attached minion
     * cannot press in combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder condemnationLanguid(String id) {
        return CardBuilder.create(id)
                .name("Condemnation: Languid")
                .type(CardTypes.ACTION)
                .subtype("Condemnation")
                .disciplines("dai pre")
                .attributeEffect(Attributes.STRENGTH, -1)
                .gameAction(condemnationLockYoungerMode("pre"))
                .gameAction(condemnationAttachMode(false, false))
                .gameAction(condemnationAttachMode(true, false));
    }

    /**
     * Builds {@code Condemnation: Mute} ({@code 100400}): +1 stealth, Condemnation; {@code [chi]}
     * D lock a younger vampire; {@code [dai]} infernal — D attach to a ready vampire (-3 votes, not
     * ballots per {@code [PIB 20110802]}, burn other condemnations); {@code [DAI]} as {@code [dai]}
     * and attached vampire burns 1 blood after a referendum passes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder condemnationMute(String id) {
        return CardBuilder.create(id)
                .name("Condemnation: Mute")
                .type(CardTypes.ACTION)
                .subtype("Condemnation")
                .disciplines("dai chi")
                .attributeEffect(Attributes.VOTES, -3)
                .gameAction(condemnationLockYoungerMode("chi"))
                .gameAction(condemnationAttachMode(false, true))
                .gameAction(condemnationAttachMode(true, true));
    }

    // =========================================================================
    // 20. 100415 Consignment to Duat
    // =========================================================================

    /**
     * Builds {@code Consignment to Duat} ({@code 100415}): 1 blood, +1 stealth; {@code [ser]} D
     * steal 1 blood or life (becoming blood) from a ready minion (can target 0-blood vampire per
     * {@code [RTR 20010711]}); {@code [SER]} D attach to a ready minion (max 1 per minion; during
     * attached minion's unlock phase, burn 1 blood/life or go to torpor; burns after acting minion
     * enters combat or leaves ready region).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder consignmentToDuat(String id) {
        BiPredicate<Game, View> eligibleAttachTarget = allOf(
                isMinion(), isReady(), notAnyContested(), notHasAttachedCard(id));
        return CardBuilder.create(id)
                .name("Consignment to Duat")
                .type(CardTypes.ACTION)
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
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
                                    if (isVampire().test(game, target)) {
                                        if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                            StandardGameActions.payBlood(target, 1);
                                            StandardGameActions.gainBloodCapped(actor, 1);
                                        }
                                    } else {
                                        int life = target.optionalInteger(Attributes.LIFE, 0);
                                        if (life >= 1) {
                                            int rem = life - 1;
                                            target.set(Attributes.LIFE, rem);
                                            StandardGameActions.gainBloodCapped(actor, 1);
                                            if (rem <= 0) {
                                                boolean imbued = target.optionalCard().map(Card::isImbued).orElse(false);
                                                game.queue().push(Events.changeMinionRegion(
                                                        target.id(),
                                                        imbued ? Region.INCAPACITATED : Region.ASH_HEAP,
                                                        RegionChangeCause.ZERO_LIFE));
                                            }
                                        }
                                    }
                                }))
                        .argument(ActionCardHelpers.anyReadyMinionArg())
                        .assignable(vampireWith("ser"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    if (actor == null || target == null || !eligibleAttachTarget.test(game, target)) {
                                        return;
                                    }
                                    ActionCardHelpers.attachActionCardToView(game, action, target, card -> {
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.set(Attributes.ACTING_MINION, actor.id());
                                    });
                                }))
                        .argument(ActionCardHelpers.inPlayMinionArgument(eligibleAttachTarget))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(eligibleAttachTarget))))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_drain")
                        .name("Consignment to Duat: Burn 1 Blood/Life or Torpor")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .flatMap(View::attachedTo)
                                .filter(host -> host.isInPlay()
                                        && !host.isAnyContested()
                                        && Objects.equals(context.subjectId(), host.controllerId()))
                                .ifPresent(host -> {
                                    if (isVampire().test(game, host)) {
                                        int cur = host.optionalInteger(Attributes.BLOOD, 0);
                                        if (cur >= 1) {
                                            StandardGameActions.payBlood(host, 1);
                                        } else if (host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                            game.queue().push(Events.changeMinionRegion(
                                                    host.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                        }
                                    } else {
                                        int cur = host.optionalInteger(Attributes.LIFE, 0);
                                        if (cur >= 1) {
                                            int rem = cur - 1;
                                            host.set(Attributes.LIFE, rem);
                                            if (rem <= 0) {
                                                boolean imbued = host.optionalCard().map(Card::isImbued).orElse(false);
                                                game.queue().push(Events.changeMinionRegion(
                                                        host.id(),
                                                        imbued ? Region.INCAPACITATED : Region.ASH_HEAP,
                                                        RegionChangeCause.ZERO_LIFE));
                                            }
                                        }
                                    }
                                })));
    }

    // =========================================================================
    // 21. 100418 Contagion
    // =========================================================================

    /**
     * Builds {@code Contagion} ({@code 100418}): Unique, requires infernal vampire, +1 stealth;
     * {@code [dai]} attach to acting vampire (during each other Methuselah's unlock phase, they
     * burn 1 pool if bearer is ready); {@code [DAI]} as {@code [dai]} and once each combat bearer
     * can strike: put 1 corruption counter on opposing minion and optionally burn counters at
     * threshold to steal opposing minion after strike resolution, ending combat
     * ({@code [ANK 20200909]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder contagion(String id) {
        String stealPromptId = id + ":steal_prompt";
        return CardBuilder.create(id)
                .name("Contagion")
                .type(CardTypes.ACTION)
                .disciplines("dai")
                .infernal()
                .unique()
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 1, 0, Attributes.EFFECT_LEVEL_INFERIOR,
                        allOf(vampireWith("dai"), isInfernal()), false))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 1, 0, Attributes.EFFECT_LEVEL_SUPERIOR,
                        allOf(vampireWithSuperior("dai"), isInfernal()), false))
                .trigger(TriggerDefinitionBuilder.create(id + ":other_unlock_pool")
                        .name("Contagion: Other Methuselah Burns 1 Pool")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .filter(src -> context.subjectId() != null
                                        && !Objects.equals(context.subjectId(), src.controllerId()))
                                .flatMap(View::attachedTo)
                                .filter(bearer -> bearer.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !bearer.isAnyContested())
                                .ifPresent(bearer -> {
                                    PlayerView activePlayer = game.view().player(context.subjectId());
                                    if (activePlayer != null && !activePlayer.isOusted()) {
                                        StandardGameActions.payPool(game, activePlayer, 1);
                                    }
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":strike")
                        .name("Contagion: Strike — Place Corruption Counter")
                        .combat(CombatEffectDefinition.builder(id + ":strike_eff")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":corrupt_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(Set.of(CombatRange.CLOSE, CombatRange.LONG))
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            // [ANK 20200909]: Does not happen if strike is dodged.
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            UUID oppId = combat.opposingMinionId(striker.id());
                                            View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                                            if (opp == null || !opp.isInPlay() || opp.isAnyContested()) {
                                                return;
                                            }
                                            UUID ctrlId = striker.controllerId();
                                            MinionActionResolvers.addCorruptionCounter(opp, ctrlId, 1);
                                            int count = MinionActionResolvers.corruptionCounters(opp, ctrlId);
                                            int threshold = isVampire().test(game, opp)
                                                    ? ActionCardHelpers.capacityOf(opp)
                                                    : Math.max(0, opp.optionalCard()
                                                    .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST)
                                                            + CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST))
                                                    .orElse(0));
                                            if (count >= threshold && !ctrlId.equals(opp.controllerId())) {
                                                StandardGameActions.openFollowUpPrompt(
                                                        game, stealPromptId, ctrlId, opp.id(), combat.id());
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && !provider.isUsedInCombat(id + ":strike")
                                && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                        && c.isCombatant(subject.id())
                                        && c.declaredStrike(subject.id()).isEmpty())
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(p -> p.markUsedInCombat(id + ":strike"))))
                .providedGameAction(GameActionDefinitionBuilder.create(stealPromptId)
                        .name("Contagion: Burn Corruption Counters to Steal Opposing Minion")
                        .use()
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn corruption counters to steal opposing minion (ending combat)")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("STEAL", "Burn corruption counters, steal minion, and end combat"),
                                        new ArgumentPromptSpec.OptionItem("PASS", "Keep corruption counters")))
                                .build())
                        .evaluate((game, av) -> {
                            if ("STEAL".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse("PASS"))) {
                                View opp = av.subject().orElse(null);
                                PlayerView ctrl = game.view().player(av.controllerId());
                                if (opp != null && opp.isInPlay() && ctrl != null && !ctrl.isOusted()) {
                                    int count = MinionActionResolvers.corruptionCounters(opp, ctrl.id());
                                    if (count > 0 && MinionActionResolvers.burnCorruptionCounters(opp, ctrl.id(), count)) {
                                        CryptCardHelpers.transferMinionControl(game, opp, ctrl);
                                        game.view().currentCombat().ifPresent(combat -> {
                                            combat.markEndCombatAfterStrikeResolved();
                                            if (combat.step() != CombatStep.END_OF_COMBAT
                                                    && combat.step() != CombatStep.DAMAGE_RESOLUTION) {
                                                combat.enterEndOfCombat();
                                            }
                                        });
                                    }
                                }
                            }
                        }));
    }

    // =========================================================================
    // 22. 100436 Covenant of Blood
    // =========================================================================

    /**
     * Builds {@code Covenant of Blood} ({@code 100436}): requires ready non-Camarilla vampire cap
     * &gt; 7, 1 blood; put in play; any non-Camarilla vampire may enter combat with any Camarilla
     * vampire controlled by another Methuselah as a D action; any vampire may burn this card as a D
     * action (Camarilla vampires get -1 stealth on that burn action; non-cross-restrictive per
     * {@code [LSJ 20100909]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder covenantOfBlood(String id) {
        BiPredicate<Game, View> camarillaVamp = allOf(isVampire(), isReady(), hasSect(Sect.CAMARILLA));
        return CardBuilder.create(id)
                .name("Covenant of Blood")
                .type(CardTypes.ACTION)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction(MinionActionResolvers::putPlayedActionCardInPlay))
                        .assignable(allOf(isVampire(), hasNotSect(Sect.CAMARILLA), hasMinCapacity(8)))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Covenant of Blood: Enter Combat with Camarilla Vampire")
                        .action(ActionDefinition.builder(id + ":rush")
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(camarillaVamp))
                        .assignable(allOf(isVampire(), hasNotSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && ActionCardHelpers.existsOtherReadyMinion((actor, t) ->
                                camarillaVamp.test(game, t) && !actor.controllerId().equals(t.controllerId()))
                                .test(game, subject)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Covenant of Blood: Burn Card")
                        .action(ActionDefinition.builder(id + ":burn")
                                .baseStealth((game, action) -> action != null
                                        && hasSect(Sect.CAMARILLA).test(game, action.actingMinion()) ? -1 : 0)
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
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()));
    }

    // =========================================================================
    // 23. 100440 Create Gargoyle
    // =========================================================================

    /**
     * Builds {@code Create Gargoyle} ({@code 100440}): Tremere or Tremere antitribu
     * ({@code [ANK 20190203]}), non-sterile, 2 pool, +1 stealth; put in play as a 2-capacity slave
     * Gargoyle of same sect enslaved to acting vampire's clan with basic Visceratika and Flight;
     * optionally search hand, library (shuffle afterward), and/or ash heap for a Master: Discipline
     * to attach, move up to 3 blood from acting vampire, and this Gargoyle cannot act this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder createGargoyle(String id) {
        String setupPromptId = id + ":setup";
        return CardBuilder.create(id)
                .name("Create Gargoyle")
                .type(CardTypes.ACTION)
                .clan("Tremere / Tremere antitribu")
                .capacity(2)
                .poolCost(2)
                .providedGameAction(tokenVampireSetupPrompt(setupPromptId, "Create Gargoyle: Discipline & Blood", 3))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View card = action.sourceCard().orElse(null);
                                    View actor = action.actingMinion();
                                    if (card == null || actor == null) {
                                        return;
                                    }
                                    String slaveMasterClan = evaluatedClan(actor)
                                            .map(Clan::displayName)
                                            .orElse("Tremere");
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.CAMARILLA).value();
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, 2);
                                    card.set(Attributes.BLOOD, 0);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.CLAN, Clan.GARGOYLE.displayName());
                                    card.set(Card.SLAVE_CLAN, slaveMasterClan);
                                    card.set(Attributes.SECT, sect.name());
                                    card.set(Disciplines.VISCERATIKA, DisciplineLevel.INFERIOR.name());
                                    card.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR.name());
                                    card.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                    card.moveTo(Region.READY);
                                    card.syncProvidedGameActions();
                                    PlayerView ctrl = action.actingPlayer();
                                    ctrl.reconcile();
                                    game.reconcile();
                                    openTokenVampireSetupIfApplicable(
                                            game, action, ctrl, actor, card, setupPromptId, 3);
                                }))
                        .assignable(allOf(
                                isVampire(),
                                hasAnyClan(Clan.TREMERE, Clan.TREMERE_ANTITRIBU),
                                isNonSterile()))
                        .usable(readyWithPool(2)));
    }

    // =========================================================================
    // 24. 100441 Creation Rites
    // =========================================================================

    /**
     * Builds {@code Creation Rites} ({@code 100441}): non-sterile Archbishop, Priscus, Cardinal, or
     * Regent, 1 blood, +1 stealth; put in play as a 1-capacity non-unique Sabbat vampire of acting
     * vampire's clan who cannot perform actions this turn; optionally search library (shuffle
     * afterward), hand, and/or ash heap for a Master: Discipline card to attach, and move up to 1
     * blood from acting vampire ({@code [PIB 20150418]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder creationRites(String id) {
        String setupPromptId = id + ":setup";
        return CardBuilder.create(id)
                .name("Creation Rites")
                .type(CardTypes.ACTION)
                .capacity(1)
                .bloodCost(1)
                .providedGameAction(tokenVampireSetupPrompt(setupPromptId, "Creation Rites: Discipline & Blood", 1))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View card = action.sourceCard().orElse(null);
                                    View actor = action.actingMinion();
                                    if (card == null || actor == null) {
                                        return;
                                    }
                                    String actorClan = evaluatedClan(actor)
                                            .map(Clan::displayName)
                                            .orElseGet(() -> actor.get(Card.CLAN));
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, 1);
                                    card.set(Attributes.BLOOD, 0);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.SECT, Sect.SABBAT.name());
                                    if (actorClan != null && !actorClan.isBlank()) {
                                        card.set(Attributes.CLAN, actorClan);
                                    }
                                    card.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                    card.moveTo(Region.READY);
                                    card.syncProvidedGameActions();
                                    PlayerView ctrl = action.actingPlayer();
                                    ctrl.reconcile();
                                    game.reconcile();
                                    openTokenVampireSetupIfApplicable(
                                            game, action, ctrl, actor, card, setupPromptId, 1);
                                }))
                        .assignable(allOf(
                                vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT),
                                isNonSterile()))
                        .usable(readyWithBlood(1)));
    }

    private static GameActionDefinitionBuilder tokenVampireSetupPrompt(
            String promptId, String name, int maxBloodMove) {
        return GameActionDefinitionBuilder.create(promptId)
                .name(name)
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Master: Discipline card from hand, library, or ash heap (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.LIBRARY, Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> allOwnedDisciplineMasterIds(av.game(), av.controllerId()))
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how much blood (0 to " + maxBloodMove + ") to move from acting vampire")
                        .min(0)
                        .max(av -> {
                            int actorBlood = av.optionalId(Attributes.ACTING_MINION)
                                    .filter(av.game()::hasView)
                                    .map(av.game()::getView)
                                    .map(a -> a.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(maxBloodMove, Math.max(0, actorBlood));
                        })
                        .unit("blood")
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    View newVamp = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    View actor = av.optionalId(Attributes.ACTING_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    if (newVamp != null && newVamp.isInPlay()) {
                        UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                        View dc = chosenId != null && game.hasView(chosenId) ? game.getView(chosenId) : null;
                        boolean fromHand = false;
                        boolean searchedLib = dc == null;
                        if (dc != null && ctrl.id().equals(dc.ownerId())
                                && StandardGameActions.isDisciplineCard(dc)) {
                            Region r = dc.optionalEnum(Attributes.REGION, Region.class, null);
                            fromHand = r == Region.HAND;
                            searchedLib = r == Region.LIBRARY;
                            dc.set(Attributes.CONTROLLER, ctrl.id());
                            dc.set(Attributes.LOCKED, false);
                            dc.moveTo(Region.IN_PLAY);
                            newVamp.attachView(dc);
                            dc.syncProvidedGameActions();
                        }
                        if (searchedLib) {
                            shufflePlayerLibrary(ctrl);
                        }
                        ctrl.reconcile();
                        game.reconcile();
                        int moveBlood = Math.max(0, Math.min(maxBloodMove, av.optionalInteger(Attributes.AMOUNT, 0)));
                        if (moveBlood > 0 && actor != null && actor.isInPlay()) {
                            int actual = Math.min(moveBlood, actor.optionalInteger(Attributes.BLOOD, 0));
                            int room = Math.max(0,
                                    ActionCardHelpers.capacityOf(newVamp)
                                            - newVamp.optionalInteger(Attributes.BLOOD, 0));
                            int moved = Math.min(actual, room);
                            if (moved > 0) {
                                StandardGameActions.payBlood(actor, moved);
                                StandardGameActions.gainBloodCapped(newVamp, moved);
                            }
                        }
                        if (fromHand) {
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                        }
                    }
                    resumeFollowUpAction(game, av);
                });
    }

    private static List<UUID> allOwnedDisciplineMasterIds(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        PlayerView p = game.view().player(playerId);
        List<UUID> ids = new ArrayList<>();
        p.hand().stream().filter(StandardGameActions::isDisciplineCard).map(View::id).forEach(ids::add);
        p.library().stream().filter(StandardGameActions::isDisciplineCard).map(View::id).forEach(ids::add);
        p.ashHeap().stream().filter(StandardGameActions::isDisciplineCard).map(View::id).forEach(ids::add);
        return ids;
    }

    private static void openTokenVampireSetupIfApplicable(
            Game game,
            ActionView action,
            PlayerView ctrl,
            View actor,
            View tokenVamp,
            String promptId,
            int maxBloodMove) {
        boolean hasDisc = !allOwnedDisciplineMasterIds(game, ctrl.id()).isEmpty();
        boolean canMoveBlood = maxBloodMove > 0 && actor.optionalInteger(Attributes.BLOOD, 0) > 0;
        if (!hasDisc && !canMoveBlood) {
            return;
        }
        StandardGameActions.openFollowUpPrompt(
                game,
                promptId,
                ctrl.id(),
                ctrl.id(),
                action.id(),
                Map.of(
                        Attributes.TARGET_MINION, tokenVamp.id().toString(),
                        Attributes.ACTING_MINION, actor.id().toString()));
    }

    private static void resumeFollowUpAction(Game game, GameActionView av) {
        av.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(aid -> game.getView(aid, ActionView.class))
                .ifPresent(act -> {
                    act.set(Attributes.FOLLOWUP_DONE, true);
                    game.queue().push(Events.resolveAction(act.id()));
                });
    }
}
