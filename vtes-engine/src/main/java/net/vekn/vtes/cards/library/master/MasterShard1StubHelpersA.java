package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Factory and helper definitions for Slices 1 and 2 of Master Shard 1 ({@link MasterCardsAtoB}):
 * implements all 8 newly completed stubs ({@code 100017}, {@code 100023}, {@code 100067},
 * {@code 100106}, {@code 100120}, {@code 102371}, {@code 100141}, {@code 100156}) and all 25
 * remediated Master cards ({@code 100009} through {@code 100143}).
 */
public final class MasterShard1StubHelpersA {

    private static final String CARD_ALVUSIA = "100041";
    private static final String CARD_AYE = "100120";
    private static final String CARD_ORUN = "101331";
    private static final String CARD_SECURE_HAVEN = "101711";

    private static final String CLAN_BLOOD_BROTHER = "Blood Brother";
    private static final String CLAN_GARGOYLE = "Gargoyle";
    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_OSEBO = "Osebo";
    private static final String CLAN_TOREADOR = "Toreador";

    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";
    private static final String TYPE_EQUIPMENT = "Equipment";
    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String PROMPT_CHOOSE_HAND_DISCARD = "Choose a card from your hand to discard";
    private static final String MODE_UNLOCK = "UNLOCK";
    private static final String MODE_EQUIP = "EQUIP";
    private static final String MODE_BLEED = "BLEED";
    private static final String MODE_STRENGTH = "STRENGTH";
    private static final String OPT_YES = "YES";
    private static final String OPT_NO = "NO";
    private static final String UNIQUE_CIRCLE_PREFIX = "unique:";
    private static final String ALVUSIA_STRENGTH_KEY_PREFIX = "counterBuffStrength:" + CARD_ALVUSIA + ":";
    private static final String AYE_BURN_QUEUED_ATTR = "ayeBurnQueued";

    private static final Pattern VAMPIRE_SUFFIX_PATTERN =
            Pattern.compile("\\s*\\((?:ADV|G\\d+|GANY)\\)", Pattern.CASE_INSENSITIVE);

    private static final List<ArgumentPromptSpec.OptionItem> STANDARD_BLOOD_BROTHER_CIRCLES = List.of(
            new ArgumentPromptSpec.OptionItem("Atlanta", "Atlanta Circle"),
            new ArgumentPromptSpec.OptionItem("Budapest", "Budapest Circle"),
            new ArgumentPromptSpec.OptionItem("Chicago", "Chicago Circle"),
            new ArgumentPromptSpec.OptionItem("Detroit", "Detroit Circle"),
            new ArgumentPromptSpec.OptionItem("Kiev", "Kiev Circle"),
            new ArgumentPromptSpec.OptionItem("Mexico City", "Mexico City Circle"),
            new ArgumentPromptSpec.OptionItem("New Orleans", "New Orleans Circle"),
            new ArgumentPromptSpec.OptionItem("New York", "New York Circle"),
            new ArgumentPromptSpec.OptionItem("Pittsburgh", "Pittsburgh Circle"),
            new ArgumentPromptSpec.OptionItem("Torrance", "Torrance Circle"),
            new ArgumentPromptSpec.OptionItem("Washington", "Washington Circle"));

    private MasterShard1StubHelpersA() {
    }

    // =========================================================================
    // Public Static Engine Hook Helpers
    // =========================================================================

    /**
     * Returns any action-scoped {@code +1 strength} bonus granted to {@code host} by
     * {@code Alvusia} ({@code 100041}) whose source copy has already burned to the ash heap
     * on its last counter, avoiding double-counting while an active in-play {@code Alvusia}
     * still applies {@link MasterCardHelpers#actionScopedStrengthEffect(String, String)}.
     *
     * @param game active game instance, may be {@code null}
     * @param host candidate minion view, may be {@code null}
     * @return non-negative residual strength bonus for the current action
     */
    public static int alvusiaBurnedActionStrengthBonus(Game game, View host) {
        if (game == null || host == null) {
            return 0;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return 0;
        }
        int bonus = action.optionalInteger(ALVUSIA_STRENGTH_KEY_PREFIX + host.id(), 0);
        if (bonus <= 0) {
            return 0;
        }
        boolean activeAlvusiaInPlay = game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, v)
                && CARD_ALVUSIA.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        return activeAlvusiaInPlay ? 0 : bonus;
    }

    // =========================================================================
    // Card Builders (33 Cards — Alphabetical / Audit Order)
    // =========================================================================

    /**
     * Builds {@code Abombwe} ({@code 100009}): Master: Discipline, Trifle; put on a Laibon or on
     * a vampire with Protean {@code [pro]} (ready or in torpor, not already superior
     * {@code [ABO]}); grants {@code +1} Abombwe and {@code +1} capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder abombwe(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Abombwe")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .disciplineMaster()
                .disciplineMasterEffects("abo")
                .gameAction(MasterCardHelpers.disciplineMaster(
                        "abo", anyOf(hasSect(Sect.LAIBON), hasActualDiscipline("pro"))));
    }

    /**
     * Builds {@code Absolution of the Diabolist} ({@code 100012}): Master: out-of-turn (1 pool),
     * playable during your minion phase; requires a ready Justicar or Inner Circle member; only
     * usable when a vampire is about to be burned by a blood hunt; cancels that blood hunt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder absolutionOfTheDiabolist(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.masterCard(id, "Absolution of the Diabolist", null, 1, false, false, false, false)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                controlsMinionMatching(allOf(
                                        isReady(),
                                        isVampire(),
                                        hasAnyTitle(Title.INNER_CIRCLE, Title.JUSTICAR))),
                                (game, subject) -> isBloodHuntBurnPending(game)))
                        .evaluate((game, av) -> {
                            ReferendumView ref = game.view().currentReferendum()
                                    .filter(r -> r.isBloodHunt()
                                            && r.optionalBoolean(Attributes.BLOOD_HUNT_BURN_PENDING, false))
                                    .orElse(null);
                            if (ref != null) {
                                ref.set(Attributes.BLOOD_HUNT_BURN_PENDING, false);
                                ref.endUnsuccessfullyAndCleanup();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Academia de Campeões, São Paulo} ({@code 102368}): Brujah unique location;
     * during your discard phase, lock to move up to two combat cards requiring Potence
     * {@code [pot]} from your ash heap to the bottom of your library in any order.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder academiaDeCampeoesSaoPaulo(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        Predicate<Card> potCombat = c -> MasterCardHelpers.hasCardType(c, "Combat")
                && MasterCardHelpers.requiresDiscipline(c, Disciplines.POTENCE);
        return CardBuilder.create(id)
                .name("Academia de Campe\u00f5es, S\u00e3o Paulo")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_BRUJAH)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(MasterCardHelpers.CLAN_BRUJAH)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":recycle")
                        .name("Academia de Campe\u00f5es: Move up to 2 [pot] Combat Cards to Bottom of Library")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.DISCARD),
                                inWindow(GameWindow.DISCARD_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject)
                                && !ashHeapMatching(game, subject.id(), potCombat).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose up to 2 combat cards requiring Potence [pot] from your ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(1, 2)
                                .candidates(av -> ashHeapMatching(av.game(), av.controllerId(), potCombat))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            List<UUID> chosen = MasterCardHelpers.parseUuidList(
                                    av.optionalString(Attributes.TARGET_CARD_2).orElse(""));
                            int moved = 0;
                            for (UUID cid : chosen) {
                                if (moved >= 2) {
                                    break;
                                }
                                CardView card = findCardViewSafe(game, cid).orElse(null);
                                if (card != null
                                        && ctrl.id().equals(card.controllerId())
                                        && card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                        && card.optionalCard().filter(potCombat).isPresent()) {
                                    MasterCardHelpers.moveToBottomOfLibrary(ctrl, card);
                                    moved++;
                                }
                            }
                            if (moved > 0) {
                                loc.set(Attributes.LOCKED, true);
                                game.reconcile();
                            }
                        })));
    }

    /**
     * Builds {@code Achilles' Heel} ({@code 100017}): Unique, Blood Brother; put on a vampire
     * controlled by another Methuselah and choose a Blood Brother circle (including unique circles
     * of one per {@code [LSJ 20020609]}); while that vampire is in torpor, Blood Brothers of the
     * chosen circle get {@code +1 bleed} against that vampire's controller; any minion can burn
     * this card as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder achillesHeel(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> opponentVampire = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReadyOrTorpor(v);
        return CardBuilder.create(id)
                .name("Achilles' Heel")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_BLOOD_BROTHER)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int bleedDelta(
                            Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                        if (game == null || source == null || actingMinion == null || targetPlayer == null
                                || !source.isInPlay()
                                || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(game, source)) {
                            return 0;
                        }
                        View host = source.attachedTo().orElse(null);
                        if (host == null
                                || host.isAnyContested()
                                || host.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                                || !Objects.equals(host.controllerId(), targetPlayer.id())) {
                            return 0;
                        }
                        if (!isVampire().test(game, actingMinion)
                                || !hasClan(CLAN_BLOOD_BROTHER).test(game, actingMinion)) {
                            return 0;
                        }
                        String chosenCircle = source.optionalString(Attributes.ACHILLES_HEEL_CIRCLE).orElse("");
                        return matchesAchillesHeelCircle(actingMinion, chosenCircle) ? 1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(CLAN_BLOOD_BROTHER),
                                (game, subject) -> subject != null && game.views().anyMatch(v ->
                                        opponentVampire.test(game, v)
                                                && !subject.id().equals(v.controllerId()))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an opponent's vampire to receive Achilles' Heel")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> opponentVampire.test(av.game(), v)
                                                && !av.controllerId().equals(v.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.ACHILLES_HEEL_CIRCLE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a Blood Brother circle")
                                .options(av -> buildBloodBrotherCircleOptions(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            View target = findViewSafe(game, targetId).orElse(null);
                            String circle = av.optionalString(Attributes.ACHILLES_HEEL_CIRCLE).orElse("");
                            if (target == null
                                    || !opponentVampire.test(game, target)
                                    || av.controllerId().equals(target.controllerId())
                                    || circle.isBlank()) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(card -> card.set(Attributes.ACHILLES_HEEL_CIRCLE, circle));
                            game.reconcile();
                        }))
                .providedGameAction(burnPermanentDirectedActionStrict(
                        id + ":burn", "Burn Achilles' Heel", isMinion(), null));
    }

    /**
     * Builds {@code Aching Beauty} ({@code 100018}): Toreador, cost 2 pool; put on any ready or
     * torpored Toreador; when that Toreador is blocked, the blocking minion's controller burns
     * 1 pool before block resolution (enforced in {@link ActionView#applyAchingBeautyIfBlocked}
     * per {@code [ANK 20220116]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder achingBeauty(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validToreador = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && hasClan(CLAN_TOREADOR).test(game, v)
                && isReadyOrTorpor(v);
        return CardBuilder.create(id)
                .name("Aching Beauty")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_TOREADOR)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .usable(allOf(
                                controlsReadyClan(CLAN_TOREADOR),
                                existsViewMatching(validToreador)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Toreador to receive Aching Beauty")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validToreador.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> validToreador.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                        }));
    }

    /**
     * Builds {@code Acquired Ventrue Assets} ({@code 100019}): Giovanni; put in play with 1 blood
     * per Giovanni you control (ready or torpor); during your master phase, move 1 blood to a
     * Giovanni you control (ready or torpor); burns if 0 blood; any non-Ventrue minion can burn
     * this card as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder acquiredVentrueAssets(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> controlledGiovanni = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReadyOrTorpor(v)
                && vampireOfClan(CLAN_GIOVANNI).test(game, v);
        return CardBuilder.create(id)
                .name("Acquired Ventrue Assets")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_GIOVANNI)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(CLAN_GIOVANNI))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int giovanniCount = (int) game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && controlledGiovanni.test(game, v))
                                    .count();
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (giovanniCount <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.BLOOD, giovanniCount);
                                }
                                game.reconcile();
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Acquired Ventrue Assets: Move 1 Blood to Giovanni")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> activeInPlayControlledBy(game, provider, subject)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && controlledGiovanni.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Giovanni you control to receive 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && controlledGiovanni.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!activeInPlayControlledBy(game, card, ctrl)) {
                                return;
                            }
                            int remaining = card.optionalInteger(Attributes.BLOOD, 0);
                            if (remaining <= 0) {
                                return;
                            }
                            View vamp = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(vid -> findViewSafe(game, vid))
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && controlledGiovanni.test(game, v))
                                    .orElse(null);
                            if (vamp == null) {
                                return;
                            }
                            StandardGameActions.gainBloodCapped(vamp, 1);
                            if (remaining - 1 <= 0) {
                                card.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.BLOOD, remaining - 1);
                            }
                            game.reconcile();
                        })))
                .providedGameAction(burnPermanentDirectedActionStrict(
                        id + ":burn", "Burn Acquired Ventrue Assets",
                        allOf(isMinion(), not(hasClan(MasterCardHelpers.CLAN_VENTRUE))), null));
    }

    /**
     * Builds {@code The Admonitions} ({@code 100023}): Unique master; put in play; lock to
     * discard 1 card if you control a ready Sabbat vampire; lock to draw 2 cards if you control
     * a ready Black Hand vampire ({@code [RTR 20040501]}, {@code [LSJ 20060620]}); during your
     * discard phase, control passes counter-clockwise to the next Methuselah controlling a ready
     * Sabbat vampire (or burns if none, keeping control if only you do per {@code [LSJ 20031121]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theAdmonitions(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Admonitions")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard")
                        .name("The Admonitions: Lock to Discard 1 Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), noActiveGameAction()))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject)
                                && subject instanceof PlayerView p
                                && !p.hand().isEmpty()
                                && controlsReadySabbat(game, p.id()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description(PROMPT_CHOOSE_HAND_DISCARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> MasterCardHelpers.handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, card, ctrl)
                                    || !controlsReadySabbat(game, ctrl.id())) {
                                return;
                            }
                            CardView chosen = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findCardViewSafe(game, cid))
                                    .filter(c -> ctrl.id().equals(c.controllerId())
                                            && c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                                    .orElse(null);
                            if (chosen == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            ctrl.discardCard(chosen);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":draw")
                        .name("The Admonitions: Lock to Draw 2 Cards")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), noActiveGameAction()))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject)
                                && controlsReadyBlackHand(game, subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, card, ctrl)
                                    || !controlsReadyBlackHand(game, ctrl.id())) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 2);
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_pass")
                        .name("The Admonitions: Pass Counter-Clockwise in Discard Phase")
                        .onPhaseEnd(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> card.isInPlay()
                                        && !card.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, card))
                                .ifPresent(card -> passAdmonitionsCounterClockwise(game, card))));
    }

    /**
     * Builds {@code Agent of Power} ({@code 100025}): Unique, Master: Discipline, Trifle; put on
     * a vampire you control (ready or in torpor) and choose a Discipline for {@code +1} level;
     * burns during your discard phase using {@link StandardGameActions#burnPermanentToAshHeap};
     * includes on-enter-play discipline choice fallback when entering play outside normal play
     * ({@code [LSJ 20071001-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder agentOfPower(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String chooseDiscId = id + ":choose_discipline";
        GameActionDefinition chooseDiscPrompt = GameActionDefinitionBuilder.create(chooseDiscId)
                .name("Agent of Power: Choose a Discipline")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                        .description("Choose a Discipline for Agent of Power")
                        .options(MasterCardHelpers.VAMPIRE_DISCIPLINE_OPTIONS)
                        .build())
                .evaluate((game, av) -> {
                    String discipline = av.optionalString(Attributes.OPTION).orElse("");
                    if (discipline.isBlank()) {
                        return;
                    }
                    av.optionalId(Attributes.TARGET_CARD)
                            .flatMap(cid -> findViewSafe(game, cid))
                            .filter(View::isInPlay)
                            .ifPresent(card -> {
                                card.set(Attributes.OPTION, discipline);
                                game.reconcile();
                            });
                })
                .build();

        BiPredicate<Game, View> controlledVamp = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReadyOrTorpor(v);

        return CardBuilder.create(id)
                .name("Agent of Power")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .disciplineMaster()
                .trifle()
                .attributeEffect(MasterCardHelpers.dynamicChosenDisciplineEffect("Agent of Power"))
                .providedGameAction(chooseDiscPrompt)
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_play_disc")
                        .name("Agent of Power: Choose Discipline on Enter Play Fallback")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> card.isInPlay()
                                        && card.optionalString(Attributes.OPTION).filter(s -> !s.isBlank()).isEmpty())
                                .ifPresent(card -> {
                                    UUID ctrlId = card.optionalId(Attributes.CONTROLLER).orElse(null);
                                    if (ctrlId != null && game.hasView(ctrlId)) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, chooseDiscId, ctrlId, ctrlId, null,
                                                Map.of(Attributes.TARGET_CARD, card.id().toString()));
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_burn")
                        .name("Agent of Power: Burn During Controller's Discard Phase")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView p
                                && game.views().anyMatch(v -> p.id().equals(v.controllerId())
                                        && controlledVamp.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control to receive Agent of Power")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && controlledVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .description("Choose a Discipline for Agent of Power")
                                .options(MasterCardHelpers.VAMPIRE_DISCIPLINE_OPTIONS)
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> av.controllerId().equals(v.controllerId())
                                            && controlledVamp.test(game, v))
                                    .orElse(null);
                            String discipline = av.optionalString(Attributes.OPTION).orElse("");
                            if (target == null || discipline.isBlank()) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            av.provider().ifPresent(card -> card.set(Attributes.OPTION, discipline));
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Al's Army Apparatus} ({@code 100035}): Brujah unique location; during your
     * minion phase, lock to search your library for a weapon, move it to your hand, shuffle your
     * library, and then open a follow-up prompt ({@code 100035:discard}) to discard 1 card from
     * your hand (including the newly searched weapon, with no silent auto-discard).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder alsArmyApparatus(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String discardPromptId = id + ":discard";
        GameActionDefinition discardPrompt = GameActionDefinitionBuilder.create(discardPromptId)
                .name("Al's Army Apparatus: Discard 1 Card")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description(PROMPT_CHOOSE_HAND_DISCARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> MasterCardHelpers.handIds(av.game(), av.controllerId()))
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .flatMap(cid -> findCardViewSafe(game, cid))
                            .filter(c -> ctrl.id().equals(c.controllerId())
                                    && c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                            .ifPresent(c -> {
                                ctrl.discardCard(c);
                                game.reconcile();
                            });
                })
                .build();

        return CardBuilder.create(id)
                .name("Al's Army Apparatus")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_BRUJAH)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(MasterCardHelpers.CLAN_BRUJAH)))
                .providedGameAction(discardPrompt)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":search_weapon")
                        .name("Al's Army Apparatus: Search Library for Weapon")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject)
                                && !MasterCardHelpers.libraryMatching(
                                        game, subject.id(), MasterShard1StubHelpersA::isWeaponCard).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a weapon from your library to move to your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> MasterCardHelpers.libraryMatching(
                                        av.game(), av.controllerId(), MasterShard1StubHelpersA::isWeaponCard))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            CardView weapon = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findCardViewSafe(game, cid))
                                    .filter(c -> ctrl.id().equals(c.controllerId())
                                            && c.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                            && c.optionalCard().filter(MasterShard1StubHelpersA::isWeaponCard).isPresent())
                                    .orElse(null);
                            if (weapon == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            weapon.moveTo(Region.HAND);
                            weapon.set(Attributes.INDEX, ctrl.hand().size());
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.library());
                            game.reconcile();
                            if (!ctrl.hand().isEmpty()) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, discardPromptId, ctrl.id(), ctrl.id(), null, Map.of());
                            }
                        })));
    }

    /**
     * Builds {@code Alamut} ({@code 100037}): Banu Haqim unique location (1 pool); after a
     * Banu Haqim you control successfully bleeds a Methuselah, put the pool lost on this card;
     * during the polling step of a political action (not a blood hunt, with referendum impulse),
     * burn X counters to give a ready vampire you control {@code +X} votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder alamut(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Alamut")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_BANU_HAQIM)
                .poolCost(1)
                .trigger(TriggerDefinitionBuilder.create(id + ":bleed_counters")
                        .name("Alamut: Gain Counters on Banu Haqim Bleed")
                        .onBleedResolved()
                        .effect((game, trigger, context) -> {
                            int poolLost = context.bleedPoolLost();
                            UUID actorId = context.subjectId();
                            if (poolLost <= 0 || actorId == null || !game.hasView(actorId)) {
                                return;
                            }
                            View actor = game.getView(actorId);
                            if (!isVampire().test(game, actor)
                                    || !hasClan(MasterCardHelpers.CLAN_BANU_HAQIM).test(game, actor)) {
                                return;
                            }
                            UUID actorCtrlId = actor.controllerId();
                            trigger.source(game)
                                    .filter(v -> v.isInPlay()
                                            && !v.isAnyContested()
                                            && !CombatModifier.isPermanentSuppressed(game, v)
                                            && Objects.equals(actorCtrlId, v.controllerId()))
                                    .ifPresent(alamut -> alamut.set(
                                            Attributes.COUNTERS,
                                            alamut.optionalInteger(Attributes.COUNTERS, 0) + poolLost));
                        }))
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(MasterCardHelpers.CLAN_BANU_HAQIM)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Alamut: Burn Counters for +X Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                (game, subject) -> hasPoliticalPollingImpulse(game, subject)
                                        && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                                && isReadyUncontestedVampire(game, v))))
                        .usable((game, provider, subject) -> activeInPlayControlledBy(game, provider, subject)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to gain votes")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyUncontestedVampire(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many counters to burn from Alamut")
                                .min(av -> 1)
                                .max(av -> Math.max(1, av.provider()
                                        .map(p -> p.optionalInteger(Attributes.COUNTERS, 0))
                                        .orElse(0)))
                                .unit("counters")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(alamut -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!activeInPlayControlledBy(game, alamut, ctrl)
                                    || !hasPoliticalPollingImpulse(game, ctrl)) {
                                return;
                            }
                            int available = alamut.optionalInteger(Attributes.COUNTERS, 0);
                            int spend = Math.min(available, Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)));
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && isReadyUncontestedVampire(game, v))
                                    .orElse(null);
                            if (spend <= 0 || target == null) {
                                return;
                            }
                            alamut.set(Attributes.COUNTERS, available - spend);
                            game.view().currentReferendum()
                                    .filter(ref -> !ref.isBloodHunt())
                                    .ifPresent(ref -> ref.addMinionBonusVotes(target.id(), spend));
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Alvusia} ({@code 100041}): Tremere unique master; enters play with 1 counter
     * per Tremere and Gargoyle you control; during an action burn 1 counter to give a slave
     * Gargoyle you control {@code +1 bleed} (only during a bleed action by that Gargoyle before
     * action resolution per {@code [ANK 20231124]}) or {@code +1 strength} (stored on
     * {@link ActionView} so even the last counter's strength bonus survives Alvusia burning);
     * adds 1 counter when a Tremere or Gargoyle enters play during your influence phase (using
     * {@link Attributes#ALVUSIA_PREV_MINION_COUNT} rather than {@link Attributes#INDEX}); burns
     * if it has 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder alvusia(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> slaveGargoyle = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && vampireOfClan(CLAN_GARGOYLE).test(game, v)
                && isSlave().test(game, v);
        return CardBuilder.create(id)
                .name("Alvusia")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(MasterCardHelpers.CLAN_TREMERE)
                .attributeEffect(MasterCardHelpers.actionScopedStrengthEffect(id, "Alvusia"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(MasterCardHelpers.CLAN_TREMERE))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int totalCount = countControlledTremereOrGargoyle(game, ctrl.id(), false);
                            int readyCount = countControlledTremereOrGargoyle(game, ctrl.id(), true);
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                card.set(Attributes.ALVUSIA_PREV_MINION_COUNT, readyCount);
                                if (totalCount <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.COUNTERS, totalCount);
                                }
                                game.reconcile();
                            });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":influence_snapshot")
                        .name("Alvusia: Snapshot Controlled Tremere/Gargoyle Count at Influence Begin")
                        .onPhaseBegin(Phase.INFLUENCE)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .ifPresent(src -> src.set(
                                        Attributes.ALVUSIA_PREV_MINION_COUNT,
                                        countControlledTremereOrGargoyle(game, src.controllerId(), true)))))
                .trigger(TriggerDefinitionBuilder.create(id + ":influence_counter")
                        .name("Alvusia: Add Counters for Tremere/Gargoyle Entering Play in Influence Phase")
                        .onPhaseEnd(Phase.INFLUENCE)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .ifPresent(src -> {
                                    int current = countControlledTremereOrGargoyle(game, src.controllerId(), true);
                                    int prev = src.optionalInteger(Attributes.ALVUSIA_PREV_MINION_COUNT, current);
                                    if (current > prev) {
                                        src.set(Attributes.COUNTERS,
                                                src.optionalInteger(Attributes.COUNTERS, 0) + (current - prev));
                                    }
                                    src.set(Attributes.ALVUSIA_PREV_MINION_COUNT, current);
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":buff")
                        .name("Alvusia: Burn Counter for +1 Bleed or +1 Strength")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction(), noActiveGameAction()))
                        .usable((game, provider, subject) -> activeInPlayControlledBy(game, provider, subject)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && slaveGargoyle.test(game, v)))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to grant +1 bleed or +1 strength")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                                    if (canAlvusiaBuffBleed(av.game(), av.controllerId(), slaveGargoyle)) {
                                        opts.add(new ArgumentPromptSpec.OptionItem(MODE_BLEED, "+1 bleed"));
                                    }
                                    opts.add(new ArgumentPromptSpec.OptionItem(MODE_STRENGTH, "+1 strength"));
                                    return opts;
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a slave Gargoyle you control")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    String mode = av.optionalString(Attributes.OPTION).orElse(MODE_STRENGTH);
                                    if (MODE_BLEED.equalsIgnoreCase(mode)) {
                                        return av.game().view().currentAction()
                                                .map(ActionView::actingMinion)
                                                .filter(a -> av.controllerId().equals(a.controllerId())
                                                        && slaveGargoyle.test(av.game(), a))
                                                .map(a -> List.of(a.id()))
                                                .orElse(List.of());
                                    }
                                    return av.game().views()
                                            .filter(v -> av.controllerId().equals(v.controllerId())
                                                    && slaveGargoyle.test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            ActionView action = game.view().currentAction().orElse(null);
                            if (!activeInPlayControlledBy(game, card, ctrl) || action == null) {
                                return;
                            }
                            int remaining = card.optionalInteger(Attributes.COUNTERS, 0);
                            if (remaining <= 0) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && slaveGargoyle.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            String mode = av.optionalString(Attributes.OPTION).orElse("").toUpperCase(Locale.ROOT);
                            if (MODE_BLEED.equals(mode)) {
                                if (!canAlvusiaBuffBleed(game, ctrl.id(), slaveGargoyle)
                                        || !target.id().equals(action.actingMinionId())) {
                                    return;
                                }
                                action.set(Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            } else if (MODE_STRENGTH.equals(mode)) {
                                String key = ALVUSIA_STRENGTH_KEY_PREFIX + target.id();
                                action.set(key, action.optionalInteger(key, 0) + 1);
                            } else {
                                return;
                            }
                            if (remaining - 1 <= 0) {
                                card.set(Attributes.COUNTERS, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.COUNTERS, remaining - 1);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Anachronism} ({@code 100050}): cost 1 pool; put on a vampire with capacity
     * above 6; burns all ranged weapons currently on that vampire except {@code Ivory Bow}
     * ({@code 101014}) using {@link StandardCardFollowUpActions#isRangedWeaponOtherThanIvoryBow}
     * ({@code [LSJ 20060825]}) and grants {@link Attributes#CANNOT_HAVE_OR_USE_RANGED_WEAPONS}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder anachronism(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReadyOrTorpor(v)
                && isVampire().test(game, v)
                && MasterCardHelpers.capacityOf(v) > 6;
        return MasterCardHelpers.masterCard(id, "Anachronism", null, 1, false, false, false, false)
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(
                        Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS,
                        "Cannot have or use ranged weapons except Ivory Bow (Anachronism)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire with capacity above 6 to receive Anachronism")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> validHost.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            List<View> rangedWeapons = target.attachedViews().stream()
                                    .filter(w -> w.isInPlay()
                                            && w.optionalCard()
                                                    .map(StandardCardFollowUpActions::isRangedWeaponOtherThanIvoryBow)
                                                    .orElse(false))
                                    .toList();
                            rangedWeapons.forEach(w -> StandardGameActions.burnPermanentToAshHeap(game, w));
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code The Anarch Free Press} ({@code 100052}): Unique, requires a ready Anarch,
     * cost 1 pool; lock to give an Anarch you control {@code +1 intercept}; lock after any Anarch
     * successfully hunts (gaining at least 1 blood per {@code [LSJ 20050720-2]}) to add 1 blood
     * to that Anarch.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theAnarchFreePress(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Anarch Free Press")
                .type(MasterCardHelpers.MASTER_TYPE)
                .sect(Sect.ANARCH)
                .unique()
                .poolCost(1)
                .trigger(TriggerDefinitionBuilder.create(id + ":anarch_hunt_followup")
                        .name("The Anarch Free Press: Optional Follow-up on Anarch Hunt")
                        .onHuntBloodGained()
                        .effect((game, trigger, context) -> {
                            if (context.huntBloodGained() <= 0) {
                                return;
                            }
                            UUID actorId = context.subjectId();
                            UUID actionId = context.actionViewId().orElse(null);
                            if (actorId == null || actionId == null || !game.hasView(actorId)) {
                                return;
                            }
                            View actor = game.getView(actorId);
                            if (!isVampire().test(game, actor)
                                    || !hasSect(Sect.ANARCH).test(game, actor)) {
                                return;
                            }
                            trigger.source(game)
                                    .filter(CardView.class::isInstance)
                                    .filter(press -> press.isInPlay()
                                            && !press.isAnyContested()
                                            && !CombatModifier.isPermanentSuppressed(game, press)
                                            && !press.optionalBoolean(Attributes.LOCKED, false))
                                    .ifPresent(press -> {
                                        UUID pressCtrlId = press.controllerId();
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                StandardGameActions.ANARCH_FREE_PRESS_HUNT,
                                                pressCtrlId,
                                                pressCtrlId,
                                                actionId,
                                                Map.of(
                                                        Attributes.TARGET_CARD, press.id().toString(),
                                                        Attributes.TARGET_MINION, actor.id().toString()));
                                    });
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(controlsReadyVampireOfSect(Sect.ANARCH))
                        .evaluate((game, av) -> Optional.ofNullable(av.controller())
                                .ifPresent(p -> StandardGameActions.putPlayedMasterInPlay(game, av, p))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("The Anarch Free Press: +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from The Anarch Free Press"))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Anarch Railroad} ({@code 100054}): Unique location, cost 2 pool; controller-owned
     * {@code USE} ability ({@code 100054:use}) during a block attempt when an Anarch needs stealth
     * to lock this location and give that Anarch {@code +1 stealth}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder anarchRailroad(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Anarch Railroad")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(StandardGameActions.locationStealthUse(
                        StandardGameActions.ANARCH_RAILROAD_STEALTH,
                        "Anarch Railroad",
                        hasSect(Sect.ANARCH),
                        true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":assist")
                        .name("Anarch Railroad: Lock for +1 Stealth (Another Player's Anarch)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                noActiveGameAction(),
                                (game, subject) -> isAnarchNeedingStealth(game)
                                        && game.view().currentAction()
                                                .map(a -> !subject.id().equals(a.actingPlayerId()))
                                                .orElse(false)))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(railroad -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            ActionView action = game.view().currentAction().orElse(null);
                            if (!unlockedActiveControlledBy(game, railroad, ctrl)
                                    || action == null
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || !isAnarchNeedingStealth(game)) {
                                return;
                            }
                            railroad.set(Attributes.LOCKED, true);
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            action.reconcile();
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Anarch Troublemaker} ({@code 100058}): Unique master; during your unlock phase,
     * give your prey control of Anarch Troublemaker (without locking it) and either lock up to
     * two vampires they control (ready or in torpor, even if already locked per
     * {@code [PIB 20121031]}) or burn an equipment on one of their minions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder anarchTroublemaker(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> preyVampire = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReadyOrTorpor(v)
                && isVampire().test(game, v);
        return CardBuilder.create(id)
                .name("Anarch Troublemaker")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_vampires")
                        .name("Anarch Troublemaker: Give Control & Lock Vampires")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> activeInPlayControlledBy(game, provider, subject)
                                && activePreyOf(game, subject.id()).isPresent())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose up to 2 vampires your prey controls to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .selections(0, 2)
                                .maxSelections(av -> activePreyOf(av.game(), av.controllerId())
                                        .map(prey -> (int) Math.min(2L, av.game().views()
                                                .filter(v -> prey.id().equals(v.controllerId())
                                                        && preyVampire.test(av.game(), v))
                                                .count()))
                                        .orElse(0))
                                .candidates(av -> activePreyOf(av.game(), av.controllerId())
                                        .map(prey -> av.game().views()
                                                .filter(v -> prey.id().equals(v.controllerId())
                                                        && preyVampire.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            PlayerView prey = activePreyOf(game, ctrl.id()).orElse(null);
                            if (!activeInPlayControlledBy(game, card, ctrl) || prey == null) {
                                return;
                            }
                            List<UUID> targets = MasterCardHelpers.parseUuidList(
                                    av.optionalString(Attributes.TARGET_MINION).orElse(""));
                            int locked = 0;
                            for (UUID tid : targets) {
                                if (locked >= 2) {
                                    break;
                                }
                                View v = findViewSafe(game, tid).orElse(null);
                                if (v != null && prey.id().equals(v.controllerId())
                                        && preyVampire.test(game, v)) {
                                    v.set(Attributes.LOCKED, true);
                                    locked++;
                                }
                            }
                            StandardGameActions.transferPermanentControl(game, card, prey);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_equipment")
                        .name("Anarch Troublemaker: Give Control & Burn Equipment")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> activeInPlayControlledBy(game, provider, subject)
                                && !preyMinionEquipmentIds(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an equipment on one of your prey's minions to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> preyMinionEquipmentIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            PlayerView prey = activePreyOf(game, ctrl.id()).orElse(null);
                            if (!activeInPlayControlledBy(game, card, ctrl) || prey == null) {
                                return;
                            }
                            View eq = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findViewSafe(game, cid))
                                    .filter(v -> isEquipmentOnPlayerMinion(game, v, prey.id()))
                                    .orElse(null);
                            if (eq == null) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, eq);
                            StandardGameActions.transferPermanentControl(game, card, prey);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Angel of Berlin} ({@code 100067}): Master: out-of-turn; requires a ready
     * Imbued; not usable during combat ({@code [LSJ 20060410]}); choose to unlock an Imbued OR
     * equip a ready Imbued you control with an equipment card from your hand, checking
     * requirements and paying non-action-discounted costs as normal ({@code [LSJ 20100725]},
     * {@code [LSJ 20080815]}, {@code [ANK 20201229]}, {@code [ANK 20230824]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder angelOfBerlin(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Angel of Berlin")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                not(hasActiveCombat()),
                                controlsMinionMatching(allOf(isReady(), isImbued())),
                                (game, subject) -> subject instanceof PlayerView p
                                        && (!lockedReadyImbuedIds(game).isEmpty()
                                                || !controlledReadyImbuedWithEquipIds(game, p.id()).isEmpty())))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose an effect for Angel of Berlin")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                                    if (!lockedReadyImbuedIds(av.game()).isEmpty()) {
                                        opts.add(new ArgumentPromptSpec.OptionItem(MODE_UNLOCK, "Unlock an Imbued"));
                                    }
                                    if (!controlledReadyImbuedWithEquipIds(av.game(), av.controllerId()).isEmpty()) {
                                        opts.add(new ArgumentPromptSpec.OptionItem(
                                                MODE_EQUIP, "Equip a ready Imbued you control from hand"));
                                    }
                                    return opts;
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an Imbued")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    String mode = av.optionalString(Attributes.OPTION).orElse(MODE_UNLOCK);
                                    if (MODE_EQUIP.equalsIgnoreCase(mode)) {
                                        return controlledReadyImbuedWithEquipIds(av.game(), av.controllerId());
                                    }
                                    return lockedReadyImbuedIds(av.game());
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an equipment card from your hand to equip")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(mid -> findViewSafe(av.game(), mid))
                                        .map(imb -> eligibleHandEquipmentForImbued(av.game(), imb))
                                        .orElse(List.of()))
                                .build()
                                .when(av -> MODE_EQUIP.equalsIgnoreCase(
                                        av.optionalString(Attributes.OPTION).orElse(""))))
                        .evaluate((game, av) -> {
                            String mode = av.optionalString(Attributes.OPTION).orElse("").toUpperCase(Locale.ROOT);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(mid -> findViewSafe(game, mid))
                                    .orElse(null);
                            if (MODE_UNLOCK.equals(mode)) {
                                if (target != null
                                        && target.isInPlay()
                                        && !target.isAnyContested()
                                        && isReady().test(game, target)
                                        && isImbued().test(game, target)) {
                                    target.set(Attributes.LOCKED, false);
                                }
                            } else if (MODE_EQUIP.equals(mode)) {
                                PlayerView ctrl = game.view().player(av.controllerId());
                                CardView equip = av.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findCardViewSafe(game, cid))
                                        .orElse(null);
                                if (target != null
                                        && equip != null
                                        && ctrl.id().equals(target.controllerId())
                                        && isReady().test(game, target)
                                        && isImbued().test(game, target)
                                        && ctrl.id().equals(equip.controllerId())
                                        && equip.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                        && isEligibleAngelOfBerlinEquip(game, target, equip)) {
                                    equipImbuedFromHand(game, ctrl, target, equip);
                                }
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Animalism} ({@code 100070}): Master: Discipline; put on a vampire (ready or
     * in torpor, not already superior {@code [ANI]}); grants {@code +1} Animalism and {@code +1}
     * capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder animalism(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Animalism")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMaster()
                .disciplineMasterEffects("ani")
                .gameAction(MasterCardHelpers.disciplineMaster("ani", null));
    }

    /**
     * Builds {@code Antediluvian Awakening} ({@code 100073}): Unique master; during each
     * Methuselah's unlock phase, that Methuselah burns 1 pool unless they burn a vampire they
     * control with capacity 4 or more to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder antediluvianAwakening(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String unlockBurnKey = id + ":unlock_burn";
        BiPredicate<Game, View> cap4Vamp = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReadyOrTorpor(v)
                && isVampire().test(game, v)
                && hasMinCapacity(4).test(game, v);
        return CardBuilder.create(id)
                .name("Antediluvian Awakening")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockBurnKey)
                        .name("Antediluvian Awakening: Burn 1 Pool")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(unlockBurnKey)
                                && subject instanceof PlayerView active
                                && !active.isOusted())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            if (!src.isInPlay() || src.isAnyContested() || src.isUsedThisTurn(unlockBurnKey)) {
                                return;
                            }
                            src.markUsedThisTurn(unlockBurnKey);
                            PlayerView active = game.view().player(av.controllerId());
                            if (!active.isOusted()) {
                                StandardGameActions.payPool(game, active, 1);
                            }
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":sacrifice")
                        .name("Antediluvian Awakening: Burn Capacity 4+ Vampire to Burn This Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(unlockBurnKey)
                                && subject instanceof PlayerView player
                                && !player.isOusted()
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                        && cap4Vamp.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control with capacity 4 or more to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && cap4Vamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!card.isInPlay() || card.isAnyContested() || card.isUsedThisTurn(unlockBurnKey)) {
                                return;
                            }
                            View vamp = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(vid -> findViewSafe(game, vid))
                                    .filter(v -> av.controllerId().equals(v.controllerId())
                                            && cap4Vamp.test(game, v))
                                    .orElse(null);
                            if (vamp == null) {
                                return;
                            }
                            game.queue().push(Events.changeMinionRegion(
                                    vamp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Arcane Library} ({@code 100081}): Tremere unique location (2 pool); lock
     * during your influence phase to add 1 uncapped blood to a Tremere in your uncontrolled
     * region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder arcaneLibrary(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return clanUncontrolledBloodLocation(
                id, "Arcane Library", MasterCardHelpers.CLAN_TREMERE, 2);
    }

    /**
     * Builds {@code Arcanum Chapterhouse, Alexandria} ({@code 100082}): Unique location; each of
     * your predator and prey burns 1 pool during their unlock phase for each uncontested Hunting
     * Ground they control; any minion may burn this card as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder arcanumChapterhouseAlexandria(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String burnKey = id + ":unlock_burn";
        return CardBuilder.create(id)
                .name("Arcanum Chapterhouse, Alexandria")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(burnKey)
                        .name("Arcanum Chapterhouse, Alexandria: Burn Pool for Hunting Grounds")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.isUsedThisTurn(burnKey)
                                    || !(subject instanceof PlayerView active)
                                    || active.isOusted()) {
                                return false;
                            }
                            if (!isPredatorOrPreyOf(game, provider.controllerId(), active.id())) {
                                return false;
                            }
                            return countControlledHuntingGrounds(game, active.id()) > 0;
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            if (!src.isInPlay() || src.isAnyContested() || src.isUsedThisTurn(burnKey)) {
                                return;
                            }
                            src.markUsedThisTurn(burnKey);
                            PlayerView active = game.view().player(av.controllerId());
                            if (!active.isOusted() && isPredatorOrPreyOf(game, src.controllerId(), active.id())) {
                                int hgCount = countControlledHuntingGrounds(game, active.id());
                                if (hgCount > 0) {
                                    StandardGameActions.payPool(game, active, hgCount);
                                }
                            }
                            game.reconcile();
                        })))
                .providedGameAction(burnPermanentDirectedActionStrict(
                        id + ":burn", "Burn Arcanum Chapterhouse, Alexandria", isMinion(), null));
    }

    /**
     * Builds {@code Archon Investigation} ({@code 100085}): Out-of-turn (3 pool); only usable if
     * a minion is bleeding you for 4 or more after blocks are declined and before resolution /
     * {@code Spying Mission} diversion ({@code [LSJ 19980105]}); respects targeting immunity
     * ({@code Mimir}) and {@code Secure Haven} {@code +1} pool surcharge ({@code [LSJ 20010817]},
     * {@code [PIB 20131013]}); burns the bleeding minion cleanly and ends the action immediately.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder archonInvestigation(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Archon Investigation")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .variablePoolCost((game, av) -> {
                            View actor = currentBleedActor(game);
                            return actor != null && hasActiveSecureHaven(game, actor) ? 1 : 0;
                        })
                        .usable((game, provider, subject) -> {
                            if (game == null || !(subject instanceof PlayerView player)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.actionKind() != ActionKind.BLEED
                                    || action.state() != ActionState.BLOCKS_DECLINED
                                    || action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)
                                    || !player.id().equals(action.targetPlayerId().orElse(null))
                                    || action.bleedAmount() < 4) {
                                return false;
                            }
                            View actor = action.actingMinion();
                            if (actor == null || !actor.isInPlay()
                                    || isBlockedByMasterTargetingImmunity(player.id(), actor)) {
                                return false;
                            }
                            int requiredPool = 3 + (hasActiveSecureHaven(game, actor) ? 1 : 0);
                            return canPayCardPool(requiredPool).test(game, provider, subject);
                        })
                        .evaluate((game, av) -> {
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action != null
                                    && action.actionKind() == ActionKind.BLEED
                                    && !action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)
                                    && action.bleedAmount() >= 4) {
                                View actor = action.actingMinion();
                                if (actor != null && actor.isInPlay()) {
                                    actor.burn(Region.ASH_HEAP);
                                }
                                action.endImmediatelyUnsuccessfully();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Art Museum} ({@code 100095}): Toreador unique location (2 pool); lock during
     * your influence phase to add 1 uncapped blood to a Toreador in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder artMuseum(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return clanUncontrolledBloodLocation(id, "Art Museum", CLAN_TOREADOR, 2);
    }

    /**
     * Builds {@code The Art of Love} ({@code 100096}): Toreador antitribu; take control of an
     * ally controlled by another Methuselah until the end of your turn (uses
     * {@link StandardGameActions#transferPermanentControl}, tracks
     * {@link Attributes#TEMPORARY_CONTROL_RETURN_TO} and {@link Attributes#TEMPORARY_CONTROL_STEALER}
     * per {@code [ANK 20210313]}, and checks contesting).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theArtOfLove(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> stealableAlly = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isAlly().test(game, v);
        return MasterCardHelpers.masterCard(
                        id, "The Art of Love", MasterCardHelpers.CLAN_TOREADOR_ANTITRIBU, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(MasterCardHelpers.CLAN_TOREADOR_ANTITRIBU),
                                (game, subject) -> subject != null && game.views().anyMatch(v ->
                                        stealableAlly.test(game, v)
                                                && !subject.id().equals(v.controllerId()))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an ally controlled by another Methuselah to take control of")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR, Region.INCAPACITATED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> stealableAlly.test(av.game(), v)
                                                && !av.controllerId().equals(v.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView stealer = game.view().player(av.controllerId());
                            View ally = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> stealableAlly.test(game, v)
                                            && !stealer.id().equals(v.controllerId()))
                                    .orElse(null);
                            if (ally != null) {
                                UUID prevCtrlId = ally.controllerId();
                                StandardGameActions.transferPermanentControl(game, ally, stealer);
                                ally.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, prevCtrlId);
                                ally.set(Attributes.TEMPORARY_CONTROL_STEALER, stealer.id());
                                game.checkContest(ally);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Artistically Inept} ({@code 100101}): Brujah, cost 1 pool; put on any ready
     * Brujah; Toreador cannot attempt to block that vampire's actions; any Toreador may burn this
     * card as a {@code (D)} action requiring Toreador ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder artisticallyInept(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> readyBrujah = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isVampire().test(game, v)
                && hasClan(MasterCardHelpers.CLAN_BRUJAH).test(game, v);
        return MasterCardHelpers.masterCard(
                        id, "Artistically Inept", MasterCardHelpers.CLAN_BRUJAH, 1, false, false, false, false)
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        if (game == null || source == null || actor == null || candidateBlocker == null
                                || !source.isInPlay()
                                || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(game, source)) {
                            return false;
                        }
                        return source.attachedToId().map(actor.id()::equals).orElse(false)
                                && isVampire().test(game, candidateBlocker)
                                && hasClan(CLAN_TOREADOR).test(game, candidateBlocker);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                controlsReadyClan(MasterCardHelpers.CLAN_BRUJAH),
                                existsViewMatching(readyBrujah)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Brujah to receive Artistically Inept")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyBrujah.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> readyBrujah.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }))
                .providedGameAction(burnPermanentDirectedActionStrict(
                        id + ":burn", "Burn Artistically Inept", vampireOfClan(CLAN_TOREADOR), CLAN_TOREADOR));
    }

    /**
     * Builds {@code Ashur Tablets} ({@code 100106}): only one Ashur Tablets can be played each
     * turn ({@link Attributes#ASHUR_TABLETS_PLAYED_THIS_TURN}); put in play; if you control 3
     * copies in play, remove all copies in play across all Methuselahs from the game, gain 3 pool,
     * and choose up to 13 library cards from your ash heap ({@code [PIB 20130119]},
     * {@code [LSJ 20091030]}), revealing and moving 1 to hand ({@code [LSJ 20081129]}) and
     * shuffling the rest into your library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ashurTablets(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String chooseCardsId = id + ":choose_cards";
        GameActionDefinition chooseCardsPrompt = GameActionDefinitionBuilder.create(chooseCardsId)
                .name("Ashur Tablets: Choose up to 13 Library Cards from Ash Heap")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose up to 13 library cards from your ash heap")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(0, 13)
                        .maxSelections(av -> Math.min(13, ashHeapLibraryCardIds(av.game(), av.controllerId()).size()))
                        .candidates(av -> ashHeapLibraryCardIds(av.game(), av.controllerId()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                        .description("Choose 1 of the chosen cards to put into your hand")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> MasterCardHelpers.parseUuidList(
                                av.optionalString(Attributes.TARGET_CARD).orElse("")))
                        .build()
                        .when(av -> !MasterCardHelpers.parseUuidList(
                                av.optionalString(Attributes.TARGET_CARD).orElse("")).isEmpty()))
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    List<UUID> chosenIds = MasterCardHelpers.parseUuidList(
                            av.optionalString(Attributes.TARGET_CARD).orElse(""));
                    if (chosenIds.isEmpty()) {
                        return;
                    }
                    List<CardView> validChosen = new ArrayList<>();
                    Set<UUID> seen = new HashSet<>();
                    for (UUID cid : chosenIds) {
                        if (validChosen.size() >= 13 || !seen.add(cid)) {
                            continue;
                        }
                        findCardViewSafe(game, cid)
                                .filter(c -> ctrl.id().equals(c.controllerId())
                                        && c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                        && c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                .ifPresent(validChosen::add);
                    }
                    if (validChosen.isEmpty()) {
                        return;
                    }
                    UUID toHandId = av.optionalId(Attributes.TARGET_CARD_2)
                            .filter(hid -> validChosen.stream().anyMatch(c -> c.id().equals(hid)))
                            .orElse(validChosen.getFirst().id());
                    for (CardView cv : validChosen) {
                        if (cv.id().equals(toHandId)) {
                            cv.moveTo(Region.HAND);
                            cv.set(Attributes.INDEX, ctrl.hand().size());
                            String shownName = cv.optionalCard().map(Card::name).orElse(cv.id().toString());
                            av.set(Attributes.LOG_DETAIL, "revealed " + shownName + " to hand");
                        } else {
                            cv.moveTo(Region.LIBRARY);
                        }
                    }
                    ctrl.reconcile();
                    ctrl.shuffle(ctrl.library());
                    game.reconcile();
                })
                .build();

        return CardBuilder.create(id)
                .name("Ashur Tablets")
                .type(MasterCardHelpers.MASTER_TYPE)
                .providedGameAction(chooseCardsPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView
                                && !game.view().optionalBoolean(Attributes.ASHUR_TABLETS_PLAYED_THIS_TURN, false))
                        .evaluate((game, av) -> {
                            game.view().set(Attributes.ASHUR_TABLETS_PLAYED_THIS_TURN, true);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            List<View> myCopies = game.views()
                                    .filter(v -> v.isInPlay()
                                            && !v.isAnyContested()
                                            && !CombatModifier.isPermanentSuppressed(game, v)
                                            && ctrl.id().equals(v.controllerId())
                                            && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .toList();
                            if (myCopies.size() >= 3) {
                                game.views()
                                        .filter(v -> v.isInPlay()
                                                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .toList()
                                        .forEach(copy -> copy.burn(Region.REMOVED));
                                MasterCardHelpers.gainPool(ctrl, 3);
                                game.reconcile();
                                if (!ashHeapLibraryCardIds(game, ctrl.id()).isEmpty()) {
                                    StandardGameActions.openFollowUpPrompt(
                                            game, chooseCardsId, ctrl.id(), ctrl.id(), null, Map.of());
                                }
                            } else {
                                game.reconcile();
                            }
                        }));
    }

    /**
     * Builds {@code Auspex} ({@code 100114}): Master: Discipline; put on a vampire (ready or in
     * torpor, not already superior {@code [AUS]}); grants {@code +1} Auspex and {@code +1}
     * capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder auspex(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Auspex")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMaster()
                .disciplineMasterEffects("aus")
                .gameAction(MasterCardHelpers.disciplineMaster("aus", null));
    }

    /**
     * Builds {@code Aye} ({@code 100120}): Master: trifle; put on a Laibon; effects apply only
     * while host is Laibon ({@code [ANK 20221208]}); lock to cancel a Frenzy card played on host
     * in {@link GameWindow#CANCEL_WINDOW} ({@code [LSJ 20051113]}, {@code [LSJ 20061207]}); burn
     * 1 blood and lock 3 Aye to wake for the current action ({@code [ANK 20181122-2]},
     * {@code [ANK 20180623]}); burn 1 Aye when host burns a minion, equipment, or location in
     * play; burns if host has more {@code Orun} and {@code Aye} than capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder aye(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validLaibon = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReadyOrTorpor(v)
                && isVampire().test(game, v)
                && hasSect(Sect.LAIBON).test(game, v);

        return CardBuilder.create(id)
                .name("Aye")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(validLaibon))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Laibon to receive Aye")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validLaibon.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> validLaibon.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_frenzy")
                        .name("Aye: Lock to Cancel Frenzy Card")
                        .use()
                        .cancelWindow()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && isReady().test(game, subject)
                                && isVampire().test(game, subject)
                                && hasSect(Sect.LAIBON).test(game, subject)
                                && isFrenzyCardPlayedOnMinion(game, subject))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(aye -> aye.set(Attributes.LOCKED, true));
                            av.cancelParent();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":wake")
                        .name("Aye: Burn 1 Blood and Lock 3 Aye to Wake")
                        .reaction(ActionEffectDefinition.reaction().wakesSubject())
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                isLocked(),
                                isVampire(),
                                hasSect(Sect.LAIBON),
                                canPayBlood(1),
                                not(isAwakeForCurrentAction()),
                                not(inReferendumState(ReferendumState.POST_REFERENDUM))))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && unlockedAyeOnHost(game, subject).size() >= 3)
                        .evaluate((game, av) -> av.subject().ifPresent(host -> {
                            if (!isVampire().test(game, host)
                                    || !hasSect(Sect.LAIBON).test(game, host)
                                    || host.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            List<View> unlocked = unlockedAyeOnHost(game, host);
                            if (unlocked.size() < 3) {
                                return;
                            }
                            StandardGameActions.payBlood(host, 1);
                            int locked = 0;
                            View prov = av.provider().orElse(null);
                            if (prov != null && unlocked.stream().anyMatch(a -> a.id().equals(prov.id()))) {
                                prov.set(Attributes.LOCKED, true);
                                locked++;
                            }
                            for (View a : unlocked) {
                                if (locked >= 3) {
                                    break;
                                }
                                if (prov != null && a.id().equals(prov.id())) {
                                    continue;
                                }
                                a.set(Attributes.LOCKED, true);
                                locked++;
                            }
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_kill")
                        .name("Aye: Burn 1 Aye When Host Burns Minion, Equipment, or Location")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(aye -> aye.isInPlay()
                                        && !aye.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, aye)
                                        && !aye.optionalBoolean(AYE_BURN_QUEUED_ATTR, false))
                                .ifPresent(aye -> {
                                    View host = aye.attachedTo().orElse(null);
                                    if (host == null
                                            || !host.isInPlay()
                                            || !isVampire().test(game, host)
                                            || !hasSect(Sect.LAIBON).test(game, host)) {
                                        return;
                                    }
                                    String burnerId = context.metadata().get(TriggerContext.META_BURNER_ID);
                                    if (!host.id().toString().equals(burnerId)) {
                                        return;
                                    }
                                    if (!wasInPlayMinionEquipmentOrLocationBurned(game, context)) {
                                        return;
                                    }
                                    View firstUnqueued = host.attachedViews().stream()
                                            .filter(a -> a.isInPlay()
                                                    && !a.isAnyContested()
                                                    && !CombatModifier.isPermanentSuppressed(game, a)
                                                    && CARD_AYE.equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                                    && !a.optionalBoolean(AYE_BURN_QUEUED_ATTR, false))
                                            .findFirst()
                                            .orElse(null);
                                    if (firstUnqueued != null && firstUnqueued.id().equals(aye.id())) {
                                        aye.set(AYE_BURN_QUEUED_ATTR, true);
                                        game.queue().push(Events.burnPermanent(aye.id(), Region.ASH_HEAP));
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":capacity_check")
                        .name("Aye: Burn If Host Has More Orun and Aye Than Capacity")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(aye -> aye.isInPlay()
                                        && !aye.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, aye))
                                .ifPresent(aye -> {
                                    View host = aye.attachedTo().orElse(null);
                                    if (host == null
                                            || !host.isInPlay()
                                            || !isVampire().test(game, host)
                                            || !hasSect(Sect.LAIBON).test(game, host)) {
                                        return;
                                    }
                                    int cap = MasterCardHelpers.capacityOf(host);
                                    long total = host.attachedViews().stream()
                                            .filter(att -> att.isInPlay()
                                                    && isAyeOrOrunCard(att))
                                            .count();
                                    if (total > cap) {
                                        StandardGameActions.burnPermanentToAshHeap(game, aye);
                                    }
                                })));
    }

    /**
     * Builds {@code Bar Último Trago, Campina Grande} ({@code 102371}): Unique location; when a
     * minion you control successfully blocks, you may lock this location so that during the
     * resulting combat neither combatant can use equipment and during the first round both
     * combatants take 1R environmental damage during normal strike resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder barUltimoTragoCampinaGrande(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String combatEffId = id + ":combat_effect";
        String lockPromptId = id + ":lock_prompt";

        CombatEffectDefinition combatEff = CombatEffectDefinition.builder(combatEffId)
                .duration(CombatEffectDuration.COMBAT)
                .equipmentForbidden(true)
                .onStrikeResolve((game, combat, eff) -> {
                    if (combat.round() == 1 && combat.strikePass() == 0) {
                        eff.subjectId().ifPresent(subId -> combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(subId)
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(eff.id())
                                .sourceCardId(id)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(1)
                                .build()));
                    }
                })
                .build();

        GameActionDefinition lockPrompt = GameActionDefinitionBuilder.create(lockPromptId)
                .name("Bar \u00daltimo Trago, Campina Grande: Lock for Resulting Combat")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to lock Bar \u00daltimo Trago, Campina Grande for this combat")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(
                                        OPT_YES, "Lock Bar \u00daltimo Trago (no equipment; 1R env damage round 1)"),
                                new ArgumentPromptSpec.OptionItem(OPT_NO, "Decline")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION).orElse(OPT_NO);
                    if (!OPT_YES.equalsIgnoreCase(choice)) {
                        return;
                    }
                    View bar = av.optionalId(Attributes.TARGET_CARD)
                            .flatMap(cid -> findViewSafe(game, cid))
                            .orElse(null);
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (bar == null
                            || combat == null
                            || !bar.isInPlay()
                            || bar.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, bar)
                            || bar.optionalBoolean(Attributes.LOCKED, false)
                            || !av.controllerId().equals(bar.controllerId())) {
                        return;
                    }
                    bar.set(Attributes.LOCKED, true);
                    combat.set(Attributes.BAR_ULTIMO_TRAGO_COMBAT, true);
                    combat.attachEffect(combatEffId, combat.actingMinionId(), bar.id(), id);
                    combat.attachEffect(combatEffId, combat.defendingMinionId(), bar.id(), id);
                    combat.reconcile();
                    game.reconcile();
                })
                .build();

        return CardBuilder.create(id)
                .name("Bar \u00daltimo Trago, Campina Grande")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .combatEffect(combatEff)
                .providedGameAction(lockPrompt)
                .gameAction(StandardGameActions.locationPlay(0, null))
                .trigger(TriggerDefinitionBuilder.create(id + ":block_combat_start")
                        .name("Bar \u00daltimo Trago: Optional Lock on Successful Block Combat Start")
                        .onCombatStart()
                        .effect((game, trigger, context) -> {
                            if (!context.combatFromBlock()) {
                                return;
                            }
                            UUID defenderId = context.defendingMinionId().orElse(null);
                            if (defenderId == null || !game.hasView(defenderId)) {
                                return;
                            }
                            View defender = game.getView(defenderId);
                            trigger.source(game)
                                    .filter(bar -> bar.isInPlay()
                                            && !bar.isAnyContested()
                                            && !CombatModifier.isPermanentSuppressed(game, bar)
                                            && !bar.optionalBoolean(Attributes.LOCKED, false)
                                            && Objects.equals(bar.controllerId(), defender.controllerId()))
                                    .ifPresent(bar -> StandardGameActions.openFollowUpPrompt(
                                            game,
                                            lockPromptId,
                                            bar.controllerId(),
                                            bar.controllerId(),
                                            null,
                                            Map.of(Attributes.TARGET_CARD, bar.id().toString())));
                        }));
    }

    /**
     * Builds {@code The Barrens} ({@code 100135}): Unique location; controller can lock to
     * discard a card and draw up to hand size afterward ({@code [RTR 20040501]},
     * {@code [ANK 20200616]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theBarrens(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Barrens")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use")
                        .name("The Barrens: Discard and Draw")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                (game, subject) -> subject instanceof PlayerView pv
                                        && !pv.hand().isEmpty()
                                        && hasBarrensTimingOpportunity(game, pv)))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description(PROMPT_CHOOSE_HAND_DISCARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> MasterCardHelpers.handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(barrens -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, barrens, ctrl)) {
                                return;
                            }
                            CardView chosen = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findCardViewSafe(game, cid))
                                    .filter(c -> ctrl.id().equals(c.controllerId())
                                            && c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                                    .orElse(null);
                            if (chosen == null) {
                                return;
                            }
                            barrens.set(Attributes.LOCKED, true);
                            ctrl.discardCard(chosen);
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Bastille Opera House} ({@code 100140}): Unique location; lock during the
     * polling step of a political action (with referendum impulse, not a blood hunt) to get
     * {@code +1} splittable vote per ready Daughter of Cacophony you control, or lock and burn
     * this location for {@code +1} splittable vote if you control none.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bastilleOperaHouse(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Bastille Opera House")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Bastille Opera House: Lock for Bonus Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                MasterShard1StubHelpersA::hasPoliticalPollingImpulse))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, loc, ctrl)
                                    || !hasPoliticalPollingImpulse(game, ctrl)) {
                                return;
                            }
                            int daughters = (int) game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && isReadyUncontestedVampire(game, v)
                                            && hasClan(MasterCardHelpers.CLAN_DAUGHTER).test(game, v))
                                    .count();
                            loc.set(Attributes.LOCKED, true);
                            int votes = daughters > 0 ? daughters : 1;
                            game.view().currentReferendum()
                                    .filter(ref -> !ref.isBloodHunt())
                                    .ifPresent(ref -> ref.addPlayerBonusVotes(ctrl.id(), votes));
                            if (daughters <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Battle Frenzy} ({@code 100141}): Master: out-of-turn, Frenzy, Osebo; playable
     * during combat on an Osebo not immune to frenzy; grants a mandatory unlimited additional
     * strike each round this combat ({@code [PIB 20121028]}) and burns 1 blood during the press
     * step each round (skipped if combat ends prematurely per {@code [LSJ 20010312]},
     * {@code [LSJ 20001027]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder battleFrenzy(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String combatEffId = id + ":combat_effect";
        CombatEffectDefinition combatEff = CombatEffectDefinition.builder(combatEffId)
                .duration(CombatEffectDuration.COMBAT)
                .additionalStrikes(1)
                .limitedAdditionalStrike(false)
                .additionalStrikeCurrentRoundOnly(false)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                    combat.set(Attributes.BATTLE_FRENZY_TARGET, subId);
                    CombatStep step = combat.step();
                    if (step != CombatStep.PRESS
                            && step != CombatStep.END_OF_ROUND
                            && step != CombatStep.END_OF_COMBAT
                            && combat.canGainAdditionalStrike(subId)
                            && !combat.isAdditionalStrikesForbidden(subId)) {
                        combat.addAdditionalStrikes(subId, 1);
                    }
                }))
                .onPressStep((game, combat, eff) -> eff.subjectId().ifPresent(subId -> findViewSafe(game, subId)
                        .filter(osebo -> osebo.isInPlay()
                                && osebo.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .ifPresent(osebo -> StandardGameActions.payBlood(osebo, 1))))
                .build();

        return CardBuilder.create(id)
                .name("Battle Frenzy")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .frenzy()
                .clan(CLAN_OSEBO)
                .combatEffect(combatEff)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(CLAN_OSEBO),
                                hasActiveCombat(),
                                (game, subject) -> !eligibleBattleFrenzyTargets(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an Osebo in combat")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleBattleFrenzyTargets(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .orElse(null);
                            if (combat != null
                                    && target != null
                                    && combat.isCombatant(target.id())
                                    && isVampire().test(game, target)
                                    && hasClan(CLAN_OSEBO).test(game, target)
                                    && canBeAffectedByFrenzy().test(game, target)) {
                                UUID cardEntityId = av.provider().map(View::id).orElse(null);
                                combat.attachEffect(combatEffId, target.id(), cardEntityId, id);
                                combat.reconcile();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Bay and Howl} ({@code 100143}): Gangrel antitribu; move 1 blood from each
     * ready Gangrel antitribu you control to a Gangrel antitribu in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bayAndHowl(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.clanBloodToUncontrolledMaster(id, "Bay and Howl", "Gangrel antitribu");
    }

    /**
     * Builds {@code Betrayer} ({@code 100156}): Master; put in play and name a Methuselah who
     * controls a vampire also in your uncontrolled region ({@code [RTR 19980928]}) and secretly
     * choose that uncontrolled vampire ({@code [LSJ 19990419]}); that vampire's current controller
     * burns 1 pool during their unlock phase (cumulative; nullified while contested; burns if the
     * chosen vampire is burned per {@code [RTR 19941109]}); once per turn the affected controller
     * can burn 1 pool to guess the vampire's name and burn Betrayer if correct.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder betrayer(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String unlockKey = id + ":unlock_burn";
        String guessKey = id + ":guess";
        return CardBuilder.create(id)
                .name("Betrayer")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView p
                                && !betrayerEligibleTargetPlayers(game, p.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.BETRAYER_TARGET_PLAYER)
                                .description("Choose a Methuselah who controls a vampire also in your uncontrolled region")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> betrayerEligibleTargetPlayers(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.BETRAYER_SECRET_VAMP)
                                .description("Choose an uncontrolled vampire shared with the named Methuselah")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> betrayerMatchingUncontrolledVampires(
                                        av.game(),
                                        av.controllerId(),
                                        av.optionalId(Attributes.BETRAYER_TARGET_PLAYER).orElse(null)))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            UUID targetPlayerId = av.optionalId(Attributes.BETRAYER_TARGET_PLAYER).orElse(null);
                            View secretUnc = av.optionalId(Attributes.BETRAYER_SECRET_VAMP)
                                    .flatMap(uid -> findViewSafe(game, uid))
                                    .filter(u -> ctrl.id().equals(u.controllerId())
                                            && u.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                            && isVampire().test(game, u))
                                    .orElse(null);
                            View matchingInPlay = (targetPlayerId != null && secretUnc != null)
                                    ? findMatchingInPlayVampireForPlayer(game, targetPlayerId, secretUnc).orElse(null)
                                    : null;
                            if (matchingInPlay == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            av.provider().ifPresent(card -> {
                                card.set(Attributes.BETRAYER_TARGET_PLAYER, targetPlayerId);
                                card.set(Attributes.BETRAYER_SECRET_VAMP, secretUnc.id());
                                card.set(Attributes.TARGET_MINION, matchingInPlay.id());
                            });
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockKey)
                        .name("Betrayer: Burn 1 Pool")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.isUsedThisTurn(unlockKey)
                                    || !(subject instanceof PlayerView active)
                                    || active.isOusted()) {
                                return false;
                            }
                            View tracked = resolveActiveBetrayerVampire(game, provider);
                            return tracked != null && active.id().equals(tracked.controllerId());
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!card.isInPlay() || card.isAnyContested() || card.isUsedThisTurn(unlockKey)) {
                                return;
                            }
                            PlayerView active = game.view().player(av.controllerId());
                            View tracked = resolveActiveBetrayerVampire(game, card);
                            if (tracked == null || !active.id().equals(tracked.controllerId()) || active.isOusted()) {
                                return;
                            }
                            card.markUsedThisTurn(unlockKey);
                            StandardGameActions.payPool(game, active, 1);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(guessKey)
                        .name("Betrayer: Burn 1 Pool to Guess Vampire Name")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                isActivePlayer(),
                                canPayPool(1),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.isUsedThisTurn(guessKey)
                                    || !(subject instanceof PlayerView active)
                                    || active.isOusted()) {
                                return false;
                            }
                            View tracked = resolveActiveBetrayerVampire(game, provider);
                            return tracked != null && active.id().equals(tracked.controllerId());
                        })
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a vampire name to guess for Betrayer")
                                .options(av -> buildBetrayerGuessOptions(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView active = game.view().player(av.controllerId());
                            View tracked = resolveActiveBetrayerVampire(game, card);
                            if (!card.isInPlay()
                                    || card.isAnyContested()
                                    || card.isUsedThisTurn(guessKey)
                                    || tracked == null
                                    || !active.id().equals(tracked.controllerId())
                                    || active.pool() < 1) {
                                return;
                            }
                            String guess = av.optionalString(Attributes.OPTION).orElse("").trim();
                            if (guess.isEmpty()) {
                                return;
                            }
                            card.markUsedThisTurn(guessKey);
                            StandardGameActions.payPool(game, active, 1);
                            String actualName = vampireBaseName(tracked);
                            if (!actualName.isEmpty() && actualName.equalsIgnoreCase(guess)) {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            }
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":target_burned")
                        .name("Betrayer: Burn When Chosen Vampire Is Burned")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> {
                                    UUID trackedId = card.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (trackedId != null && trackedId.equals(context.subjectId())) {
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":state_check")
                        .name("Betrayer: Burn If Chosen Vampire Leaves Play")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> {
                                    UUID trackedId = card.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (trackedId == null) {
                                        return;
                                    }
                                    View tracked = findViewSafe(game, trackedId).orElse(null);
                                    if (tracked == null || !tracked.isInPlay()) {
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                    }
                                })));
    }

    // =========================================================================
    // Private Shared Helpers
    // =========================================================================

    private static CardBuilder clanUncontrolledBloodLocation(
            String id, String name, String clan, int poolCost) {
        BiPredicate<Game, View> uncClanVamp = (game, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && isVampire().test(game, v)
                && hasClan(clan).test(game, v);
        return CardBuilder.create(id)
                .name(name)
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(clan)
                .poolCost(poolCost)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(poolCost, controlsReadyClan(clan)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use")
                        .name(name + ": Put Blood on Uncontrolled " + clan)
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> unlockedActiveControlledBy(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && uncClanVamp.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a " + clan + " in your uncontrolled region to gain 1 blood")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && uncClanVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!unlockedActiveControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && uncClanVamp.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            StandardGameActions.gainBlood(target, 1);
                            game.reconcile();
                        })));
    }

    private static GameActionDefinitionBuilder burnPermanentDirectedActionStrict(
            String actionId, String actionName, BiPredicate<Game, View> actorFilter, String requiredClan) {
        ActionDefinition.Builder ad = ActionDefinition.builder()
                .directed(true)
                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                        .or(() -> action.optionalId(Attributes.PROVIDER))
                        .flatMap(cid -> findViewSafe(game, cid))
                        .filter(View::isInPlay)
                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)));
        if (requiredClan != null && !requiredClan.isBlank()) {
            ad.requiredClan(requiredClan);
        }
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ad)
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null);
    }

    private static BiPredicate<Game, View> noActiveGameAction() {
        return (game, subject) -> game != null
                && game.view().currentGameAction().isEmpty()
                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                && game.view().currentWindow() != GameWindow.PAY_COST;
    }

    private static boolean activeInPlayControlledBy(Game game, View provider, View subject) {
        return provider != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && subject instanceof PlayerView player
                && !player.isOusted()
                && player.id().equals(provider.controllerId());
    }

    private static boolean unlockedActiveControlledBy(Game game, View provider, View subject) {
        return activeInPlayControlledBy(game, provider, subject)
                && !provider.optionalBoolean(Attributes.LOCKED, false);
    }

    private static boolean isReadyOrTorpor(View v) {
        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
        return r == Region.READY || r == Region.TORPOR;
    }

    private static boolean isReadyUncontestedVampire(Game game, View v) {
        return v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isAnyContested()
                && isVampire().test(game, v);
    }

    private static Optional<View> findViewSafe(Game game, UUID id) {
        if (game == null || id == null || !game.hasView(id)) {
            return Optional.empty();
        }
        return Optional.of(game.getView(id));
    }

    private static Optional<CardView> findCardViewSafe(Game game, UUID id) {
        return findViewSafe(game, id).filter(CardView.class::isInstance).map(CardView.class::cast);
    }

    private static boolean isWeaponCard(Card c) {
        return c != null && c.weaponDefinition().isPresent();
    }

    private static List<UUID> ashHeapMatching(Game game, UUID playerId, Predicate<Card> pred) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().filter(pred).isPresent())
                .map(View::id)
                .toList();
    }

    private static List<UUID> ashHeapLibraryCardIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(View::id)
                .toList();
    }

    private static boolean isBloodHuntBurnPending(Game game) {
        return game != null && game.view().currentReferendum()
                .filter(ref -> ref.isBloodHunt()
                        && ref.optionalBoolean(Attributes.BLOOD_HUNT_BURN_PENDING, false))
                .isPresent();
    }

    private static boolean hasPoliticalPollingImpulse(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentReferendum()
                .filter(ref -> !ref.isBloodHunt()
                        && ref.state() == ReferendumState.POLLING
                        && ref.impulsePlayerId().map(subject.id()::equals).orElse(false))
                .isPresent();
    }

    private static List<ArgumentPromptSpec.OptionItem> buildBloodBrotherCircleOptions(Game game) {
        List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>(STANDARD_BLOOD_BROTHER_CIRCLES);
        Set<String> seenValues = new HashSet<>();
        for (ArgumentPromptSpec.OptionItem item : items) {
            seenValues.add(item.value().toLowerCase(Locale.ROOT));
        }
        game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && hasClan(CLAN_BLOOD_BROTHER).test(game, v))
                .forEach(bb -> {
                    String explicit = explicitBloodBrotherCircle(bb);
                    if (explicit != null && !explicit.regionMatches(true, 0, UNIQUE_CIRCLE_PREFIX, 0, 7)) {
                        if (seenValues.add(explicit.toLowerCase(Locale.ROOT))) {
                            items.add(new ArgumentPromptSpec.OptionItem(explicit, explicit + " Circle"));
                        }
                    } else {
                        String uniqueToken = UNIQUE_CIRCLE_PREFIX + bb.id();
                        if (seenValues.add(uniqueToken.toLowerCase(Locale.ROOT))) {
                            String name = bb.optionalCard().map(Card::name).orElse(bb.id().toString());
                            items.add(new ArgumentPromptSpec.OptionItem(uniqueToken, "Circle of " + name));
                        }
                    }
                });
        return items;
    }

    private static boolean matchesAchillesHeelCircle(View bb, String chosenCircle) {
        if (bb == null || chosenCircle == null || chosenCircle.isBlank()) {
            return false;
        }
        if (ActionModifier.isWildcardBloodBrotherCircle(bb)) {
            return true;
        }
        String trimmed = chosenCircle.trim();
        if (trimmed.regionMatches(true, 0, UNIQUE_CIRCLE_PREFIX, 0, UNIQUE_CIRCLE_PREFIX.length())) {
            String targetId = trimmed.substring(UNIQUE_CIRCLE_PREFIX.length()).trim();
            if (targetId.equalsIgnoreCase(bb.id().toString())) {
                return true;
            }
            String assigned = bb.optionalString(Attributes.NEW_BLOOD_CIRCLE).orElse("");
            return trimmed.equalsIgnoreCase(assigned);
        }
        String explicit = explicitBloodBrotherCircle(bb);
        if (explicit != null) {
            return explicit.equalsIgnoreCase(trimmed);
        }
        boolean printedBloodBrother = bb.optionalCard()
                .map(c -> CLAN_BLOOD_BROTHER.equalsIgnoreCase(c.get(Card.CLAN)))
                .orElse(false);
        if (!printedBloodBrother) {
            return false;
        }
        int expectedGroup = mapCircleNameToGroup(trimmed);
        int actualGroup = bb.optionalCard()
                .map(c -> c.get(Card.GROUP))
                .map(MasterShard1StubHelpersA::parseGroupInt)
                .orElse(-1);
        return expectedGroup >= 0 && expectedGroup == actualGroup;
    }

    private static String explicitBloodBrotherCircle(View v) {
        String raw = v.optionalString(Attributes.NEW_BLOOD_CIRCLE)
                .filter(s -> !s.isBlank())
                .or(() -> v.optionalString(Card.SUBTYPE).filter(s -> !s.isBlank()))
                .orElse(null);
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if ("Unique".equalsIgnoreCase(trimmed)) {
            return UNIQUE_CIRCLE_PREFIX + v.id();
        }
        return trimmed;
    }

    private static int mapCircleNameToGroup(String circle) {
        int parsed = parseGroupInt(circle);
        if (parsed >= 0) {
            return parsed;
        }
        String lower = circle.toLowerCase(Locale.ROOT);
        if (lower.startsWith("group ")) {
            return parseGroupInt(lower.substring(6));
        }
        return switch (lower) {
            case "torrance", "torrance circle", "chicago", "chicago circle" -> 2;
            case "new york", "new york circle", "new orleans", "new orleans circle" -> 3;
            case "washington", "washington circle", "atlanta", "atlanta circle", "budapest", "budapest circle" -> 4;
            case "detroit", "detroit circle", "pittsburgh", "pittsburgh circle",
                    "kiev", "kiev circle", "mexico city", "mexico city circle" -> 5;
            default -> -1;
        };
    }

    private static int parseGroupInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return -1;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static boolean controlsReadySabbat(Game game, UUID playerId) {
        return game.views().anyMatch(v -> playerId.equals(v.controllerId())
                && isReadyUncontestedVampire(game, v)
                && hasSect(Sect.SABBAT).test(game, v));
    }

    private static boolean controlsReadyBlackHand(Game game, UUID playerId) {
        return game.views().anyMatch(v -> playerId.equals(v.controllerId())
                && isReadyUncontestedVampire(game, v)
                && isBlackHand().test(game, v));
    }

    private static void passAdmonitionsCounterClockwise(Game game, View card) {
        PlayerView currentCtrl = game.view().player(card.controllerId());
        if (currentCtrl == null) {
            return;
        }
        int maxSteps = Math.max(1, game.view().players().size());
        PlayerView cursor = currentCtrl.predator();
        PlayerView recipient = null;
        for (int i = 0; i < maxSteps && cursor != null; i++) {
            if (!cursor.isOusted() && controlsReadySabbat(game, cursor.id())) {
                recipient = cursor;
                break;
            }
            if (cursor.id().equals(currentCtrl.id())) {
                break;
            }
            cursor = cursor.predator();
        }
        if (recipient == null && !currentCtrl.isOusted() && controlsReadySabbat(game, currentCtrl.id())) {
            recipient = currentCtrl;
        }
        if (recipient == null) {
            StandardGameActions.burnPermanentToAshHeap(game, card);
        } else if (!recipient.id().equals(currentCtrl.id())) {
            StandardGameActions.transferPermanentControl(game, card, recipient);
        }
        game.reconcile();
    }

    private static int countControlledTremereOrGargoyle(Game game, UUID controllerId, boolean readyOnly) {
        return (int) game.views()
                .filter(v -> controllerId.equals(v.controllerId())
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && (readyOnly ? isReady().test(game, v) : isReadyOrTorpor(v))
                        && isVampire().test(game, v)
                        && (hasClan(MasterCardHelpers.CLAN_TREMERE).test(game, v)
                                || hasClan(CLAN_GARGOYLE).test(game, v)))
                .count();
    }

    private static boolean canAlvusiaBuffBleed(
            Game game, UUID controllerId, BiPredicate<Game, View> slaveGargoyle) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.actionKind() != ActionKind.BLEED
                || action.outcome().isPresent()
                || action.state() == ActionState.RESOLVING
                || action.state() == ActionState.POST_ACTION) {
            return false;
        }
        View actor = action.actingMinion();
        return actor != null
                && controllerId.equals(actor.controllerId())
                && slaveGargoyle.test(game, actor);
    }

    private static boolean isAnarchNeedingStealth(Game game) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.BLOCK_ATTEMPT
                || action.blockingMinionId().isEmpty()
                || action.intercept() < action.stealth()) {
            return false;
        }
        View actor = action.actingMinion();
        return actor != null
                && isVampire().test(game, actor)
                && hasSect(Sect.ANARCH).test(game, actor);
    }

    private static Optional<PlayerView> activePreyOf(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(game.view().player(playerId).prey())
                .filter(prey -> !prey.isOusted());
    }

    private static boolean isEquipmentOnPlayerMinion(Game game, View v, UUID playerId) {
        if (v == null || !v.isInPlay() || v.isAnyContested()) {
            return false;
        }
        boolean isEquipment = v.optionalCard()
                .map(c -> TYPE_EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
        if (!isEquipment) {
            return false;
        }
        return v.attachedTo()
                .filter(host -> host.isInPlay()
                        && playerId.equals(host.controllerId())
                        && isMinion().test(game, host))
                .isPresent();
    }

    private static List<UUID> preyMinionEquipmentIds(Game game, UUID playerId) {
        return activePreyOf(game, playerId)
                .map(prey -> game.views()
                        .filter(v -> isEquipmentOnPlayerMinion(game, v, prey.id()))
                        .map(View::id)
                        .toList())
                .orElse(List.of());
    }

    private static List<UUID> lockedReadyImbuedIds(Game game) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isLocked().test(game, v)
                        && isImbued().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> controlledReadyImbuedWithEquipIds(Game game, UUID playerId) {
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isImbued().test(game, v)
                        && !eligibleHandEquipmentForImbued(game, v).isEmpty())
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleHandEquipmentForImbued(Game game, View imbued) {
        PlayerView ctrl = game.view().player(imbued.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> isEligibleAngelOfBerlinEquip(game, imbued, c))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleAngelOfBerlinEquip(Game game, View imbued, View cardView) {
        if (game == null || imbued == null || cardView == null || cardView.optionalCard().isEmpty()) {
            return false;
        }
        if (imbued.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return false;
        }
        Card card = cardView.card();
        if (!TYPE_EQUIPMENT.equalsIgnoreCase(card.get(Card.TYPE))) {
            return false;
        }
        if (imbued.booleanValue(Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value()
                && StandardCardFollowUpActions.isRangedWeaponOtherThanIvoryBow(card)) {
            return false;
        }
        if (card.gameActions(game).noneMatch(ga -> ga.isAssignable(game, imbued))) {
            return false;
        }
        PlayerView ctrl = game.view().player(imbued.controllerId());
        CardCostCalculator.EffectiveCost effective = angelOfBerlinEffectiveCost(game, ctrl, imbued, cardView);
        if (ctrl.pool() < effective.poolCost()) {
            return false;
        }
        if (effective.bloodCost() > 0 && imbued.optionalInteger(Attributes.LIFE, 0) < effective.bloodCost()) {
            return false;
        }
        return effective.convictionCost() <= 0
                || imbued.optionalInteger(Attributes.CONVICTION, 0) >= effective.convictionCost();
    }

    private static CardCostCalculator.EffectiveCost angelOfBerlinEffectiveCost(
            Game game, PlayerView ctrl, View imbued, View cardView) {
        Card card = cardView.card();
        int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        int convictionCost = CardCostCalculator.parsePrintedCost(card, Card.CONVICTION_COST);
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                game, card, cardView, GameActionType.MASTER, imbued, ctrl, null,
                bloodCost, poolCost, 0, 0, convictionCost, 0, null);
        return CardCostCalculator.effectiveCost(ctx);
    }

    private static void equipImbuedFromHand(Game game, PlayerView ctrl, View imbued, CardView equip) {
        CardCostCalculator.EffectiveCost effective = angelOfBerlinEffectiveCost(game, ctrl, imbued, equip);
        if (effective.poolCost() > 0) {
            StandardGameActions.payPool(game, ctrl, effective.poolCost());
        }
        if (effective.bloodCost() > 0) {
            int nextLife = Math.max(0, imbued.optionalInteger(Attributes.LIFE, 0) - effective.bloodCost());
            imbued.set(Attributes.LIFE, nextLife);
        }
        if (effective.convictionCost() > 0) {
            int nextConv = Math.max(0, imbued.optionalInteger(Attributes.CONVICTION, 0) - effective.convictionCost());
            imbued.set(Attributes.CONVICTION, nextConv);
        }
        equip.moveTo(Region.IN_PLAY);
        equip.set(Attributes.CONTROLLER, ctrl.id());
        imbued.attachView(equip);
        game.checkContest(equip);
        equip.syncProvidedGameActions();
        imbued.reconcile();
        ctrl.reconcile();
    }

    private static boolean isPredatorOrPreyOf(Game game, UUID ownerId, UUID candidateId) {
        if (ownerId == null || candidateId == null || !game.hasView(ownerId)) {
            return false;
        }
        PlayerView ctrl = game.view().player(ownerId);
        PlayerView pred = ctrl.predator();
        PlayerView prey = ctrl.prey();
        return (pred != null && candidateId.equals(pred.id()))
                || (prey != null && candidateId.equals(prey.id()));
    }

    private static int countControlledHuntingGrounds(Game game, UUID playerId) {
        return (int) game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, v)
                        && playerId.equals(v.controllerId())
                        && v.optionalCard().map(Card::isHuntingGround).orElse(false))
                .count();
    }

    private static View currentBleedActor(Game game) {
        if (game == null) {
            return null;
        }
        return game.view().currentAction()
                .filter(a -> a.actionKind() == ActionKind.BLEED)
                .map(ActionView::actingMinion)
                .orElse(null);
    }

    private static boolean hasActiveSecureHaven(Game game, View minion) {
        return minion != null && minion.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && CARD_SECURE_HAVEN.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static boolean isBlockedByMasterTargetingImmunity(UUID masterPlayerId, View target) {
        if (target == null || !target.isInPlay() || target.isAnyContested()) {
            return false;
        }
        if (masterPlayerId.equals(target.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        if (target.booleanValue(Attributes.IMMUNE_TO_OTHER_PLAYER_MASTERS, false).value()) {
            return true;
        }
        boolean baseImmune = target.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.IMMUNE_TO_OTHER_PLAYER_MASTERS)))
                .orElse(false);
        boolean mergedImmune = target.optionalMergedCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.IMMUNE_TO_OTHER_PLAYER_MASTERS)))
                .orElse(false);
        return baseImmune || mergedImmune;
    }

    private static boolean isFrenzyCardPlayedOnMinion(Game game, View host) {
        GameActionView currentGa = game.view().currentGameAction().orElse(null);
        if (currentGa == null) {
            return false;
        }
        boolean isFrenzy = currentGa.provider()
                .flatMap(View::optionalCard)
                .map(Card::isFrenzy)
                .orElse(false);
        if (!isFrenzy) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat != null && combat.isCombatant(host.id()) && combat.isFrenzyCancelForbidden(host.id())) {
            return false;
        }
        if (Optional.of(host.id()).equals(currentGa.optionalId(Attributes.TARGET_MINION))
                || Optional.of(host.id()).equals(currentGa.optionalId(Attributes.TARGET_MINION_2))
                || Optional.of(host.id()).equals(currentGa.subjectId())) {
            return true;
        }
        UUID subjectId = currentGa.subjectId().orElse(null);
        return combat != null
                && subjectId != null
                && combat.isCombatant(subjectId)
                && host.id().equals(combat.opposingMinionId(subjectId));
    }

    private static List<View> unlockedAyeOnHost(Game game, View host) {
        return host.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && !att.optionalBoolean(Attributes.LOCKED, false)
                        && CARD_AYE.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
    }

    private static boolean isAyeOrOrunCard(View att) {
        String cid = att.optionalString(Attributes.CARD_ID).orElse(null);
        return CARD_AYE.equals(cid) || CARD_ORUN.equals(cid);
    }

    private static boolean wasInPlayMinionEquipmentOrLocationBurned(Game game, TriggerContext context) {
        String fromReg = context.metadata().get(TriggerContext.META_FROM_REGION);
        boolean wasInPlay = Region.READY.name().equals(fromReg)
                || Region.TORPOR.name().equals(fromReg)
                || Region.IN_PLAY.name().equals(fromReg);
        if (!wasInPlay) {
            return false;
        }
        if (Boolean.parseBoolean(context.metadata().get(TriggerContext.META_WAS_MINION))) {
            return true;
        }
        UUID burnedId = context.subjectId();
        return findViewSafe(game, burnedId)
                .flatMap(View::optionalCard)
                .map(c -> TYPE_EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE)) || c.isLocation())
                .orElse(false);
    }

    private static boolean hasBarrensTimingOpportunity(Game game, PlayerView player) {
        if (isActivePlayer().test(game, player)) {
            return true;
        }
        UUID pid = player.id();
        if (game.view().currentAction()
                .flatMap(ActionView::impulsePlayerId)
                .map(pid::equals)
                .orElse(false)) {
            return true;
        }
        if (game.view().currentCombat()
                .flatMap(CombatView::impulsePlayerId)
                .map(pid::equals)
                .orElse(false)) {
            return true;
        }
        return game.view().currentReferendum()
                .flatMap(ReferendumView::impulsePlayerId)
                .map(pid::equals)
                .orElse(false);
    }

    private static List<UUID> eligibleBattleFrenzyTargets(Game game) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return List.of();
        }
        List<UUID> targets = new ArrayList<>(2);
        for (UUID cid : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            findViewSafe(game, cid)
                    .filter(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && isVampire().test(game, v)
                            && hasClan(CLAN_OSEBO).test(game, v)
                            && canBeAffectedByFrenzy().test(game, v))
                    .ifPresent(v -> targets.add(v.id()));
        }
        return targets;
    }

    private static List<UUID> betrayerEligibleTargetPlayers(Game game, UUID playingPlayerId) {
        return game.view().players().stream()
                .filter(p -> !p.isOusted() && !p.id().equals(playingPlayerId))
                .filter(p -> !betrayerMatchingUncontrolledVampires(game, playingPlayerId, p.id()).isEmpty())
                .map(View::id)
                .toList();
    }

    private static List<UUID> betrayerMatchingUncontrolledVampires(
            Game game, UUID playingPlayerId, UUID targetPlayerId) {
        if (playingPlayerId == null || targetPlayerId == null || playingPlayerId.equals(targetPlayerId)) {
            return List.of();
        }
        return game.views()
                .filter(u -> playingPlayerId.equals(u.controllerId())
                        && u.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && isVampire().test(game, u)
                        && findMatchingInPlayVampireForPlayer(game, targetPlayerId, u).isPresent())
                .map(View::id)
                .toList();
    }

    private static Optional<View> findMatchingInPlayVampireForPlayer(
            Game game, UUID targetPlayerId, View uncontrolledVampire) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && targetPlayerId.equals(v.controllerId())
                        && isReadyOrTorpor(v)
                        && isVampire().test(game, v)
                        && sameVampireIdentity(uncontrolledVampire, v))
                .findFirst();
    }

    private static View resolveActiveBetrayerVampire(Game game, View betrayer) {
        UUID trackedId = betrayer.optionalId(Attributes.TARGET_MINION).orElse(null);
        View tracked = findViewSafe(game, trackedId).orElse(null);
        if (tracked == null || !tracked.isInPlay() || tracked.isAnyContested()) {
            return null;
        }
        return tracked;
    }

    private static List<ArgumentPromptSpec.OptionItem> buildBetrayerGuessOptions(Game game, UUID activePlayerId) {
        LinkedHashMap<String, String> names = new LinkedHashMap<>();
        game.views()
                .filter(v -> v.isInPlay()
                        && activePlayerId.equals(v.controllerId())
                        && isReadyOrTorpor(v)
                        && isVampire().test(game, v))
                .forEach(v -> {
                    String base = vampireBaseName(v);
                    if (!base.isEmpty()) {
                        names.putIfAbsent(base.toLowerCase(Locale.ROOT), base);
                    }
                });
        return names.values().stream()
                .map(n -> new ArgumentPromptSpec.OptionItem(n, n))
                .toList();
    }

    private static boolean sameVampireIdentity(View a, View b) {
        if (a == null || b == null) {
            return false;
        }
        String cidA = a.optionalString(Attributes.CARD_ID).orElse(null);
        String cidB = b.optionalString(Attributes.CARD_ID).orElse(null);
        if (cidA != null && cidA.equals(cidB)) {
            return true;
        }
        String nameA = vampireBaseName(a);
        String nameB = vampireBaseName(b);
        return !nameA.isEmpty() && nameA.equalsIgnoreCase(nameB);
    }

    private static String vampireBaseName(View v) {
        if (v == null) {
            return "";
        }
        String raw = v.optionalCard().map(Card::name).orElse("");
        if (raw.isBlank()) {
            return "";
        }
        return VAMPIRE_SUFFIX_PATTERN.matcher(raw).replaceAll("").trim();
    }
}
