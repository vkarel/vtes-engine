package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasRawBlood;
import static net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Master Trophy card implementations and audit remediations for {@link MasterCardsStoU},
 * covering all 13 Trophy cards ({@code 102027 Trophy: Chosen} through
 * {@code 102039 Trophy: Wealth}).
 * <p>
 * All Trophy cards enter play unattached via their Master action and activate when placed on a
 * vampire (e.g., via {@link StandardMinionLifecycleActions#redListSearchTrophy()}), with full
 * enter-play / move-to-vampire follow-up prompts, passive effects, suppression checks, and cost
 * payment hooks.
 */
public final class MasterShard6TrophyHelpers {

    private static final String CARD_TROPHY_CHOSEN = "102027";
    private static final String CARD_TROPHY_CLAN_RESPECT = "102028";
    private static final String CARD_TROPHY_DIABLERIE = "102029";
    private static final String CARD_TROPHY_DISCIPLINE = "102030";
    private static final String CARD_TROPHY_DOMAIN = "102031";
    private static final String CARD_TROPHY_HUNTING_GROUND = "102032";
    private static final String CARD_TROPHY_LIBRARY = "102033";
    private static final String CARD_TROPHY_NO_QUESTIONS = "102034";
    private static final String CARD_TROPHY_PROGENY = "102035";
    private static final String CARD_TROPHY_RETAINERS = "102036";
    private static final String CARD_TROPHY_REVERED = "102037";
    private static final String CARD_TROPHY_SAFE_PASSAGE = "102038";
    private static final String CARD_TROPHY_WEALTH = "102039";

    private static final String OPT_KEEP = "KEEP";
    private static final String OPT_BURN = "BURN";
    private static final String TYPE_EQUIPMENT = "Equipment";
    private static final String TYPE_RETAINER = "Retainer";
    private static final String USED_ACTION_PREFIX = "usedAction:";
    private static final String NO_QUESTIONS_USED_PREFIX = "trophyNoQuestionsUsed:";

    private static final List<ArgumentPromptSpec.OptionItem> VAMPIRE_CLAN_OPTIONS = List.of(
                    "Abomination",
                    "Ahrimane",
                    "Akunanse",
                    "Baali",
                    "Banu Haqim",
                    "Blood Brother",
                    "Brujah",
                    "Brujah antitribu",
                    "Caitiff",
                    "Daughter of Cacophony",
                    "Gangrel",
                    "Gangrel antitribu",
                    "Gargoyle",
                    "Giovanni",
                    "Guruhi",
                    "Harbinger of Skulls",
                    "Hecata",
                    "Ishtarri",
                    "Kiasyd",
                    "Lasombra",
                    "Malkavian",
                    "Malkavian antitribu",
                    "Ministry",
                    "Nagaraja",
                    "Nosferatu",
                    "Nosferatu antitribu",
                    "Osebo",
                    "Pander",
                    "Ravnos",
                    "Salubri",
                    "Salubri antitribu",
                    "Samedi",
                    "Toreador",
                    "Toreador antitribu",
                    "Tremere",
                    "Tremere antitribu",
                    "True Brujah",
                    "Tzimisce",
                    "Ventrue",
                    "Ventrue antitribu")
            .stream()
            .map(clan -> new ArgumentPromptSpec.OptionItem(clan, clan))
            .toList();

    private MasterShard6TrophyHelpers() {
    }

    /**
     * Registers all 13 Trophy Master cards ({@code 102027}–{@code 102039}) into {@code cards}.
     *
     * @param cards destination map keyed by card ID, must not be {@code null}
     */
    static void register(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards is null");
        add(cards, trophyChosen(CARD_TROPHY_CHOSEN));
        add(cards, trophyClanRespect(CARD_TROPHY_CLAN_RESPECT));
        add(cards, trophyDiablerie(CARD_TROPHY_DIABLERIE));
        add(cards, trophyDiscipline(CARD_TROPHY_DISCIPLINE));
        add(cards, trophyDomain(CARD_TROPHY_DOMAIN));
        add(cards, trophyHuntingGround(CARD_TROPHY_HUNTING_GROUND));
        add(cards, trophyLibrary(CARD_TROPHY_LIBRARY));
        add(cards, trophyNoQuestions(CARD_TROPHY_NO_QUESTIONS));
        add(cards, trophyProgeny(CARD_TROPHY_PROGENY));
        add(cards, trophyRetainers(CARD_TROPHY_RETAINERS));
        add(cards, trophyRevered(CARD_TROPHY_REVERED));
        add(cards, trophySafePassage(CARD_TROPHY_SAFE_PASSAGE));
        add(cards, trophyWealth(CARD_TROPHY_WEALTH));
    }

    // =========================================================================
    // 1. 102027 Trophy: Chosen
    // =========================================================================

    /**
     * Builds {@code Trophy: Chosen} ({@code 102027}): Master, Trophy. When moved to a vampire,
     * opens {@code 102027:choose_effect} to either keep (+4 blood capped, become Sabbat, unlock)
     * or burn with no other effect ({@code [LSJ 20070309-1]}). While attached, the vampire is
     * Black Hand (retained even on sect change per {@code [LSJ 20070322]} {@code [ANK 20180807]})
     * and Seraph if already Black Hand upon receiving this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyChosen(String id) {
        Objects.requireNonNull(id, "Card id is null");
        GameActionDefinition chooseEffectPrompt = GameActionDefinitionBuilder.create(id + ":choose_effect")
                .name("Trophy: Chosen: Keep or Burn")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to keep Trophy: Chosen or burn it instead")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(
                                        OPT_KEEP,
                                        "Keep Trophy: Chosen (+4 blood, become Sabbat, unlock, Black Hand)"),
                                new ArgumentPromptSpec.OptionItem(
                                        OPT_BURN,
                                        "Burn Trophy: Chosen (no other effect)")))
                        .build())
                .evaluate((game, av) -> {
                    View trophy = av.subject().or(av::provider).orElse(null);
                    if (trophy == null || !trophy.isInPlay()) {
                        return;
                    }
                    String choice = av.optionalString(Attributes.OPTION).orElse(OPT_KEEP).trim();
                    if (OPT_BURN.equalsIgnoreCase(choice)) {
                        // [LSJ 20070309-1]: Burning has no other effect (no blood, no sect change, no unlock).
                        StandardGameActions.burnPermanentToAshHeap(game, trophy);
                        game.reconcile();
                        return;
                    }
                    if (OPT_KEEP.equalsIgnoreCase(choice)) {
                        trophy.attachedTo()
                                .filter(host -> host.isInPlay() && isVampire().test(game, host))
                                .ifPresent(host -> {
                                    StandardGameActions.gainBloodCapped(host, 4);
                                    host.set(Attributes.SECT, Sect.SABBAT.name());
                                    host.set(Attributes.LOCKED, false);
                                    host.reconcile();
                                });
                        game.reconcile();
                    }
                })
                .build();

        return CardBuilder.create(id)
                .name("Trophy: Chosen")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .attributeEffect(attachedVampireBooleanEffect(
                        Card.BLACK_HAND, "Black Hand from Trophy: Chosen", false))
                .attributeEffect(attachedVampireBooleanEffect(
                        Card.SERAPH, "Seraph from Trophy: Chosen", true))
                .gameAction(playUnattachedTrophy(0))
                .providedGameAction(chooseEffectPrompt);
    }

    // =========================================================================
    // 2. 102028 Trophy: Clan Respect
    // =========================================================================

    /**
     * Builds {@code Trophy: Clan Respect} ({@code 102028}): Master, Trophy. When entering play
     * (either as a Master card or directly via Red List search via {@code 102028:choose_clan}),
     * choose a clan stored in {@link Attributes#TROPHY_CLAN_RESPECT}. Vampires of that clan
     * cannot block the attached vampire (enforced in {@link ActionModifier}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyClanRespect(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String clanPromptDesc = "Choose a clan for Trophy: Clan Respect";
        GameActionDefinition chooseClanPrompt = GameActionDefinitionBuilder.create(id + ":choose_clan")
                .name("Trophy: Clan Respect: Choose a Clan")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(clanChoiceArgument(clanPromptDesc))
                .evaluate((game, av) -> {
                    View trophy = av.subject().or(av::provider).orElse(null);
                    if (trophy == null || !trophy.isInPlay()) {
                        return;
                    }
                    String chosenClan = normalizeClan(av.mandatoryString(Attributes.CLAN));
                    if (!chosenClan.isBlank()) {
                        trophy.set(Attributes.TROPHY_CLAN_RESPECT, chosenClan);
                        game.reconcile();
                    }
                })
                .build();

        return CardBuilder.create(id)
                .name("Trophy: Clan Respect")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .argument(clanChoiceArgument(clanPromptDesc))
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            String chosenClan = normalizeClan(av.mandatoryString(Attributes.CLAN));
                            StandardGameActions.putPlayedMasterInPlay(game, av, player);
                            resolvePlayedCard(game, av)
                                    .ifPresent(card -> card.set(Attributes.TROPHY_CLAN_RESPECT, chosenClan));
                            game.reconcile();
                        }))
                .providedGameAction(chooseClanPrompt);
    }

    // =========================================================================
    // 3. 102029 Trophy: Diablerie
    // =========================================================================

    /**
     * Builds {@code Trophy: Diablerie} ({@code 102029}): Master, Trophy. Enters play unattached;
     * while attached to a vampire, passively grants {@code +2 stealth} when attempting diablerie
     * and sets {@link Attributes#CANNOT_CALL_BLOOD_HUNT} ({@code [LSJ 20050222]}). Burned at the
     * end of a successful diablerie by {@link GameEventHandler}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyDiablerie(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Trophy: Diablerie")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .attributeEffect(attachedVampireBooleanEffect(
                        Attributes.CANNOT_CALL_BLOOD_HUNT,
                        "Cannot call blood hunt from Trophy: Diablerie",
                        false))
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (action == null || source == null || actingMinion == null
                                || action.definition().actionKind() != ActionKind.DIABLERIE
                                || !isActiveInPlayPermanent(game, source)
                                || !isVampire().test(game, actingMinion)) {
                            return 0;
                        }
                        return source.attachedToId().map(actingMinion.id()::equals).orElse(false) ? 2 : 0;
                    }
                })
                .gameAction(playUnattachedTrophy(0));
    }

    // =========================================================================
    // 4. 102030 Trophy: Discipline
    // =========================================================================

    /**
     * Builds {@code Trophy: Discipline} ({@code 102030}): Master, Trophy. When entering play
     * (either as a Master card or directly via Red List search via {@code 102030:choose_discipline}),
     * choose a Discipline stored in {@link Attributes#TROPHY_DISCIPLINE}. While attached, passively
     * grants that Discipline at {@link DisciplineLevel#SUPERIOR} to the attached vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyDiscipline(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String discPromptDesc = "Choose a Discipline for Trophy: Discipline";
        GameActionDefinition chooseDisciplinePrompt = GameActionDefinitionBuilder.create(id + ":choose_discipline")
                .name("Trophy: Discipline: Choose a Discipline")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(disciplineChoiceArgument(discPromptDesc))
                .evaluate((game, av) -> {
                    View trophy = av.subject().or(av::provider).orElse(null);
                    if (trophy == null || !trophy.isInPlay()) {
                        return;
                    }
                    String chosen = normalizeDisciplineName(av.mandatoryString(Attributes.OPTION));
                    if (chosen != null && !chosen.isBlank()) {
                        trophy.set(Attributes.TROPHY_DISCIPLINE, chosen);
                        game.reconcile();
                    }
                })
                .build();

        return CardBuilder.create(id)
                .name("Trophy: Discipline")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean appliesTo(String attribute, View provider, View host) {
                        if (attribute == null || provider == null || host == null
                                || !isActiveInPlayPermanent(provider.game(), provider)
                                || !isVampire().test(provider.game(), host)
                                || !provider.attachedToId().map(host.id()::equals).orElse(false)) {
                            return false;
                        }
                        String chosen = provider.optionalString(Attributes.TROPHY_DISCIPLINE).orElse(null);
                        if (chosen == null || chosen.isBlank()) {
                            return false;
                        }
                        String canonical = normalizeDisciplineName(chosen);
                        return canonical.equalsIgnoreCase(attribute) || chosen.equalsIgnoreCase(attribute);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        String desc = "Superior discipline from Trophy: Discipline";
                        return current != null
                                ? current.alter(DisciplineLevel.SUPERIOR.name(), desc)
                                : Value.of(DisciplineLevel.SUPERIOR.name(), desc);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .argument(disciplineChoiceArgument(discPromptDesc))
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            String chosen = normalizeDisciplineName(av.mandatoryString(Attributes.OPTION));
                            StandardGameActions.putPlayedMasterInPlay(game, av, player);
                            resolvePlayedCard(game, av)
                                    .ifPresent(card -> card.set(Attributes.TROPHY_DISCIPLINE, chosen));
                            game.reconcile();
                        }))
                .providedGameAction(chooseDisciplinePrompt);
    }

    private static String normalizeDisciplineName(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String trimmed = raw.trim();
        return trimmed.length() == 3 ? DisciplineHelper.toDiscipline(trimmed) : trimmed;
    }

    // =========================================================================
    // 5. 102031 Trophy: Domain
    // =========================================================================

    /**
     * Builds {@code Trophy: Domain} ({@code 102031}): Master, Trophy. Attached vampire has
     * {@code +1 intercept}. Once each action, attached vampire can burn 1 blood to unlock and
     * attempt to block during {@link ActionState#SELECT_BLOCKERS} (enforcing
     * {@code [LSJ 20010714-2]}, {@code [ANK 20180623]}, {@code [LSJ 20090514]}, and extra block
     * costs) or during {@link ActionState#BLOCK_ATTEMPT} while already attempting to block
     * ({@code [ANK 20181122-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyDomain(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String usedKey = USED_ACTION_PREFIX + id;
        return CardBuilder.create(id)
                .name("Trophy: Domain")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .attributeEffect(Attributes.INTERCEPT, 1,
                        host -> host != null && isVampire().test(host.game(), host))
                .gameAction(playUnattachedTrophy(0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_block")
                        .name("Trophy: Domain: Burn 1 Blood to Unlock and Block")
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, effect) -> effect.subject().ifPresent(vamp -> {
                                    StandardGameActions.payBlood(vamp, 1);
                                    vamp.set(Attributes.LOCKED, false);
                                })))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), hasActiveAction()))
                        .usable((game, provider, subject) -> canUseTrophyDomainUnlockBlock(
                                game, provider, subject, usedKey))
                        .evaluate((game, av) -> av.provider().ifPresent(provider ->
                                game.view().currentAction()
                                        .ifPresent(action -> provider.set(usedKey, action.id().toString())))));
    }

    // =========================================================================
    // 6. 102032 Trophy: Hunting Ground
    // =========================================================================

    /**
     * Builds {@code Trophy: Hunting Ground} ({@code 102032}): Master, Trophy, non-derivative
     * Hunting ground (not a location, not unique per {@code [ANK 20170430]}
     * {@code [LSJ 20080610]}). During your unlock phase, attached ready vampire gains 2 blood
     * from the blood bank (max 1 hunting ground per vampire per turn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyHuntingGround(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Trophy: Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .huntingGround()
                .gameAction(playUnattachedTrophy(0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Trophy: Hunting Ground: Gain 2 Blood")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable(MasterShard6TrophyHelpers::isValidTrophyHuntingGroundUse)
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(host -> {
                            if (game.view().phase() != Phase.UNLOCK
                                    || !av.controllerId().equals(game.view().activePlayerId())
                                    || !isValidTrophyHuntingGroundUse(game, provider, host)) {
                                return;
                            }
                            provider.set(Attributes.HUNTING_GROUND_USED, 1);
                            host.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                            StandardGameActions.gainBloodCapped(host, 2);
                            game.reconcile();
                        }))));
    }

    // =========================================================================
    // 7. 102033 Trophy: Library
    // =========================================================================

    /**
     * Builds {@code Trophy: Library} ({@code 102033}): Master, Trophy. Controller of the attached
     * ready uncontested vampire gets {@code +2} hand size (max 2 per vampire enforced in
     * {@link StandardMinionLifecycleActions}). Does not apply while the host is in torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyLibrary(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Trophy: Library")
                .type(MasterCardHelpers.MASTER_TYPE)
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
                        if (provider == null
                                || !(host instanceof PlayerView target)
                                || !isActiveInPlayPermanent(provider.game(), provider)) {
                            return current;
                        }
                        boolean attachedToReadyControlledVamp = provider.attachedToId()
                                .filter(provider.game()::hasView)
                                .map(provider.game()::getView)
                                .filter(h -> h.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !h.isAnyContested()
                                        && isVampire().test(provider.game(), h))
                                .map(h -> target.id().equals(h.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .orElse(false);
                        if (!attachedToReadyControlledVamp) {
                            return current;
                        }
                        int base = current != null && current.value() != null && !current.value().isBlank()
                                ? Integer.parseInt(current.value())
                                : 0;
                        return current != null
                                ? current.alter(Integer.toString(base + 2), "Trophy: Library")
                                : Value.of(Integer.toString(base + 2), "Trophy: Library");
                    }
                })
                .gameAction(playUnattachedTrophy(0));
    }

    // =========================================================================
    // 8. 102034 Trophy: No Questions
    // =========================================================================

    /**
     * Builds {@code Trophy: No Questions} ({@code 102034}): Master, Trophy. Receives 2 counters
     * when placed on a vampire; when the attached vampire announces an action, may burn 1 counter
     * (once per action) to make the action unblockable, burning this card when the last counter
     * is removed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyNoQuestions(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Trophy: No Questions")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .gameAction(playUnattachedTrophy(0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unblockable")
                        .name("Trophy: No Questions: Burn Counter for Unblockable")
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, effect, blocker) -> true))
                        .assignable(isVampire())
                        .usable(allOf(isActingMinion(), inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                .map(action -> !action.optionalBoolean(
                                        NO_QUESTIONS_USED_PREFIX + provider.id(), false))
                                .orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(trophy -> {
                            if (!isActiveInPlayPermanent(game, trophy)) {
                                return;
                            }
                            int counters = trophy.optionalInteger(Attributes.COUNTERS, 0);
                            if (counters <= 0) {
                                return;
                            }
                            game.view().currentAction().ifPresent(action ->
                                    action.set(NO_QUESTIONS_USED_PREFIX + trophy.id(), true));
                            int remaining = counters - 1;
                            if (remaining <= 0) {
                                trophy.set(Attributes.COUNTERS, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, trophy);
                            } else {
                                trophy.set(Attributes.COUNTERS, remaining);
                            }
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 9. 102035 Trophy: Progeny
    // =========================================================================

    /**
     * Builds {@code Trophy: Progeny} ({@code 102035}): Master, Trophy, capacity 2. When moved to
     * a non-sterile vampire via Red List search, becomes a ready 2-capacity non-unique vampire of
     * the same clan and sect with 2 blood and opens {@code 102035:choose_discipline_card} to
     * optionally search library (shuffle afterward), ash heap, or hand for a Discipline card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyProgeny(String id) {
        Objects.requireNonNull(id, "Card id is null");
        GameActionDefinition chooseDisciplineCardPrompt = GameActionDefinitionBuilder
                .create(id + ":choose_discipline_card")
                .name("Trophy: Progeny: Find a Discipline Card")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Discipline card from your library, ash heap, or hand for Trophy: Progeny (or leave empty to decline)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.ASH_HEAP, Region.HAND)
                        .selections(0, 1)
                        .candidates(av -> {
                            if (!(av.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            List<UUID> ids = new ArrayList<>();
                            player.library().stream()
                                    .filter(StandardMinionLifecycleActions::isDisciplineCard)
                                    .map(View::id)
                                    .forEach(ids::add);
                            player.ashHeap().stream()
                                    .filter(StandardMinionLifecycleActions::isDisciplineCard)
                                    .map(View::id)
                                    .forEach(ids::add);
                            player.hand().stream()
                                    .filter(StandardMinionLifecycleActions::isDisciplineCard)
                                    .map(View::id)
                                    .forEach(ids::add);
                            return ids;
                        })
                        .build())
                .evaluate((game, av) -> {
                    if (!(av.controller() instanceof PlayerView player)) {
                        return;
                    }
                    View progeny = av.subject().or(av::provider).orElse(null);
                    String raw = av.optionalString(Attributes.TARGET_CARD).orElse("").trim();
                    if (raw.isEmpty() || "none".equalsIgnoreCase(raw) || "skip".equalsIgnoreCase(raw)) {
                        return;
                    }
                    UUID cardId = UUID.fromString(raw);
                    if (!game.hasView(cardId) || progeny == null || !progeny.isInPlay()) {
                        return;
                    }
                    View discCard = game.getView(cardId);
                    Region sourceRegion = discCard.optionalEnum(Attributes.REGION, Region.class, null);
                    if ((sourceRegion != Region.LIBRARY && sourceRegion != Region.ASH_HEAP && sourceRegion != Region.HAND)
                            || !player.id().equals(discCard.optionalId(Attributes.OWNER).orElse(null))
                            || !StandardMinionLifecycleActions.isDisciplineCard(discCard)) {
                        return;
                    }
                    discCard.set(Attributes.CONTROLLER, player.id());
                    discCard.moveTo(Region.IN_PLAY);
                    progeny.attachView(discCard);
                    game.checkContest(discCard);
                    discCard.syncProvidedGameActions();
                    progeny.reconcile();
                    player.reconcile();
                    if (sourceRegion == Region.LIBRARY) {
                        player.shuffle(player.library());
                    } else if (sourceRegion == Region.HAND) {
                        GameEventHandler.enqueueDrawToHandSize(game, player.id());
                    }
                    String discName = discCard.optionalCard().map(Card::name).orElse("Discipline");
                    game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Attached " + discName + " to Trophy: Progeny");
                    game.reconcile();
                })
                .build();

        return CardBuilder.create(id)
                .name("Trophy: Progeny")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .capacity(2)
                .gameAction(playUnattachedTrophy(0))
                .providedGameAction(chooseDisciplineCardPrompt);
    }

    // =========================================================================
    // 10. 102036 Trophy: Retainers
    // =========================================================================

    /**
     * Builds {@code Trophy: Retainers} ({@code 102036}): Master, Trophy. Once during your unlock
     * phase while attached to a ready uncontested vampire, you may search your library (shuffle
     * afterward) or hand for a retainer that the vampire can employ, paying non-action costs
     * directly (not an action per {@code [LSJ 20080815]}, {@code [LSJ 20090115-1]},
     * {@code [ANK 20170309]}, {@code [ANK 20201229]}, {@code [ANK 20230824]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyRetainers(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String employId = id + ":employ_retainer";
        return CardBuilder.create(id)
                .name("Trophy: Retainers")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .gameAction(playUnattachedTrophy(0))
                .providedGameAction(GameActionDefinitionBuilder.create(employId)
                        .name("Trophy: Retainers: Search and Employ Retainer")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> {
                            if (!isActiveInPlayPermanent(game, provider)
                                    || provider.isUsedThisTurn(employId)
                                    || !(subject instanceof PlayerView player)
                                    || player.isOusted()) {
                                return false;
                            }
                            View host = attachedReadyVampire(game, provider);
                            if (host == null || !player.id().equals(host.controllerId())) {
                                return false;
                            }
                            return !player.library().isEmpty()
                                    || !eligibleRetainerCards(game, player, host).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a retainer from your library or hand to employ (or leave empty to decline)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY, Region.HAND)
                                .selections(0, 1)
                                .candidates(av -> {
                                    if (!(av.controller() instanceof PlayerView player)) {
                                        return List.of();
                                    }
                                    View provider = av.provider().orElse(null);
                                    View host = attachedReadyVampire(av.game(), provider);
                                    if (host == null || !player.id().equals(host.controllerId())) {
                                        return List.of();
                                    }
                                    return eligibleRetainerCards(av.game(), player, host);
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!(av.controller() instanceof PlayerView player)
                                    || player.isOusted()
                                    || game.view().phase() != Phase.UNLOCK
                                    || !player.id().equals(game.view().activePlayerId())
                                    || !isActiveInPlayPermanent(game, provider)
                                    || provider.isUsedThisTurn(employId)) {
                                return;
                            }
                            View host = attachedReadyVampire(game, provider);
                            if (host == null || !player.id().equals(host.controllerId())) {
                                return;
                            }
                            provider.markUsedThisTurn(employId);
                            String raw = av.optionalString(Attributes.TARGET_CARD).orElse("").trim();
                            if (raw.isEmpty() || "none".equalsIgnoreCase(raw) || "skip".equalsIgnoreCase(raw)) {
                                if (!player.library().isEmpty()) {
                                    player.shuffle(player.library());
                                }
                                game.reconcile();
                                return;
                            }
                            UUID cardId = UUID.fromString(raw);
                            if (!game.hasView(cardId)) {
                                return;
                            }
                            View retainer = game.getView(cardId);
                            Region sourceRegion = retainer.optionalEnum(Attributes.REGION, Region.class, null);
                            if ((sourceRegion != Region.LIBRARY && sourceRegion != Region.HAND)
                                    || !player.id().equals(retainer.optionalId(Attributes.OWNER).orElse(null))
                                    || !isEligibleRetainer(game, player, host, retainer)) {
                                return;
                            }
                            Card staticCard = retainer.optionalCard().orElse(null);
                            if (staticCard == null) {
                                return;
                            }
                            CardCostCalculator.EffectiveCost eff = nonActionRetainerCost(
                                    game, player, host, retainer, staticCard);
                            if (host.optionalInteger(Attributes.BLOOD, 0) < eff.bloodCost()
                                    || player.pool() < eff.poolCost()) {
                                return;
                            }
                            if (eff.bloodCost() > 0) {
                                StandardGameActions.payBlood(host, eff.bloodCost());
                            }
                            if (eff.poolCost() > 0) {
                                StandardGameActions.payPool(game, player, eff.poolCost());
                            }
                            String level = resolveRetainerDisciplineLevel(game, staticCard, host);
                            if (level != null) {
                                retainer.set(Attributes.EFFECT_LEVEL, level);
                            }
                            int life = Conversions.optionalInteger(staticCard.get(Card.LIFE)).orElse(1);
                            if (life > 0) {
                                retainer.set(Attributes.LIFE, life);
                                retainer.set(Attributes.STARTING_LIFE, life);
                            }
                            retainer.set(Attributes.CONTROLLER, player.id());
                            retainer.moveTo(Region.IN_PLAY);
                            host.attachView(retainer);
                            game.checkContest(retainer);
                            retainer.syncProvidedGameActions();
                            host.reconcile();
                            player.reconcile();
                            if (sourceRegion == Region.LIBRARY) {
                                player.shuffle(player.library());
                            } else {
                                GameEventHandler.enqueueDrawToHandSize(game, player.id());
                            }
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "Employed " + staticCard.name() + " via Trophy: Retainers");
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 11. 102037 Trophy: Revered
    // =========================================================================

    /**
     * Builds {@code Trophy: Revered} ({@code 102037}): Master, Trophy. Attached ready uncontested
     * vampire gets {@code +2 bleed} (max 1 per vampire enforced in
     * {@link StandardMinionLifecycleActions}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyRevered(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Trophy: Revered")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .attributeEffect(Attributes.BLEED_AMOUNT, 2,
                        host -> host != null
                                && host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !host.isAnyContested()
                                && isVampire().test(host.game(), host))
                .gameAction(playUnattachedTrophy(0));
    }

    // =========================================================================
    // 12. 102038 Trophy: Safe Passage
    // =========================================================================

    /**
     * Builds {@code Trophy: Safe Passage} ({@code 102038}): Master, Trophy. While the attached
     * vampire is ready, it cannot be the target of other Methuselahs' actions (enforced with
     * suppression checks in {@link CardRequirements#isBlockedByTargetingImmunity}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophySafePassage(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Trophy: Safe Passage")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .hostImmuneToOtherPlayerActions(true)
                .gameAction(playUnattachedTrophy(0));
    }

    // =========================================================================
    // 13. 102039 Trophy: Wealth
    // =========================================================================

    /**
     * Builds {@code Trophy: Wealth} ({@code 102039}): Master, Trophy. Enters play unattached with
     * 0 counters and receives 5 counters when placed on a vampire via Red List search. Attached
     * vampire can spend these counters to pay some or all of the blood or pool cost of equipment
     * via {@code 102039:pay_blood} and {@code 102039:pay_pool}, burning this card when the last
     * counter is removed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trophyWealth(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Trophy: Wealth")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trophy()
                .gameAction(playUnattachedTrophy(0))
                .alternateCostSource(trophyWealthAlternateCostSource(id))
                .providedGameAction(trophyWealthPayAction(
                        id + ":pay_blood", "Trophy: Wealth: Pay Equipment Blood Cost", true))
                .providedGameAction(trophyWealthPayAction(
                        id + ":pay_pool", "Trophy: Wealth: Pay Equipment Pool Cost", false));
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static GameActionDefinitionBuilder playUnattachedTrophy(int initialCounters) {
        return GameActionDefinitionBuilder.create()
                .master()
                .evaluate((game, av) -> {
                    PlayerView player = game.view().player(av.controllerId());
                    StandardGameActions.putPlayedMasterInPlay(game, av, player);
                    if (initialCounters > 0) {
                        resolvePlayedCard(game, av)
                                .ifPresent(card -> card.set(Attributes.COUNTERS, initialCounters));
                    }
                    game.reconcile();
                });
    }

    private static Optional<View> resolvePlayedCard(Game game, GameActionView av) {
        return av.provider()
                .filter(v -> v.type() == EntityType.CARD)
                .or(() -> av.subject().filter(v -> v.type() == EntityType.CARD))
                .or(() -> av.optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                        .filter(game::hasView)
                        .map(game::getView));
    }

    private static boolean isActiveInPlayPermanent(Game game, View view) {
        return game != null
                && view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }

    private static View attachedReadyVampire(Game game, View provider) {
        if (game == null || provider == null) {
            return null;
        }
        return provider.attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !host.isAnyContested()
                        && isVampire().test(game, host))
                .orElse(null);
    }

    private static AttributeEffect attachedVampireBooleanEffect(
            String attribute, String explanation, boolean requireChosenWasBlackHand) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public boolean test(View provider, View host) {
                if (provider == null || host == null
                        || !isActiveInPlayPermanent(provider.game(), provider)
                        || !isVampire().test(provider.game(), host)
                        || !provider.attachedToId().map(host.id()::equals).orElse(false)) {
                    return false;
                }
                return !requireChosenWasBlackHand
                        || provider.optionalBoolean(Attributes.TROPHY_CHOSEN_WAS_BLACK_HAND, false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null
                        ? current.alter(Boolean.TRUE.toString(), explanation)
                        : Value.of(Boolean.TRUE.toString(), explanation);
            }
        };
    }

    private static OptionChoiceArgument clanChoiceArgument(String description) {
        return OptionChoiceArgument.builder(Attributes.CLAN, ArgumentPromptSpec.OptionDomain.CLAN)
                .description(description)
                .options(VAMPIRE_CLAN_OPTIONS)
                .build();
    }

    private static OptionChoiceArgument disciplineChoiceArgument(String description) {
        return OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                .description(description)
                .options(MasterCardHelpers.VAMPIRE_DISCIPLINE_OPTIONS)
                .build();
    }

    private static String normalizeClan(String rawClan) {
        if (rawClan == null) {
            return "";
        }
        String trimmed = rawClan.trim();
        for (Clan c : Clan.values()) {
            if (c.name().equalsIgnoreCase(trimmed)) {
                trimmed = c.displayName();
                break;
            }
        }
        if ("Assamite".equalsIgnoreCase(trimmed)) {
            return "Banu Haqim";
        }
        if ("Followers of Set".equalsIgnoreCase(trimmed)) {
            return "Ministry";
        }
        if ("Blood Brothers".equalsIgnoreCase(trimmed)) {
            return "Blood Brother";
        }
        if ("Daughters of Cacophony".equalsIgnoreCase(trimmed)) {
            return "Daughter of Cacophony";
        }
        if ("Harbingers of Skulls".equalsIgnoreCase(trimmed)) {
            return "Harbinger of Skulls";
        }
        if ("Ahrimanes".equalsIgnoreCase(trimmed)) {
            return "Ahrimane";
        }
        return trimmed;
    }

    private static boolean canUseTrophyDomainUnlockBlock(
            Game game, View provider, View subject, String usedKey) {
        if (!isActiveInPlayPermanent(game, provider)
                || subject == null
                || !subject.isInPlay()
                || subject.isAnyContested()
                || !isReady().test(game, subject)
                || !isVampire().test(game, subject)
                || !provider.attachedToId().map(subject.id()::equals).orElse(false)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.id().toString().equals(provider.optionalString(usedKey).orElse(null))) {
            return false;
        }
        UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null
                || ctrlId.equals(action.actingPlayerId())
                || !Optional.of(ctrlId).equals(action.impulsePlayerId())) {
            return false;
        }
        // [ANK 20181122-2]: Usable while already attempting to block (even if unlocked).
        if (action.state() == ActionState.BLOCK_ATTEMPT
                && Optional.of(subject.id()).equals(action.blockingMinionId())) {
            return hasRawBlood(1).test(game, subject);
        }
        if (action.state() != ActionState.SELECT_BLOCKERS
                || action.blockingMinionId().isPresent()) {
            return false;
        }
        if (!isLocked().test(game, subject)
                || action.isBlockingForbidden(subject)
                || action.hasAttemptedBlock(subject.id())
                || action.hasDeclinedBlocks(ctrlId)) {
            return false;
        }
        boolean canDeclare = action.canPlayerDeclareBlock(ctrlId)
                || (action.isCrossTableBlockWindowOpen() && action.allowsPassiveCrossTableBlock(subject));
        if (!canDeclare) {
            return false;
        }
        if (StandardGameActions.CARD_PROPAGANDA.equals(action.optionalCardId().orElse(null))
                && isTitled().test(game, subject)) {
            return false;
        }
        if (!action.canMinionPayBlockAttemptCosts(subject)) {
            return false;
        }
        int extraBlockCost = extraBlockAttemptBloodCost(game, action, subject);
        return hasRawBlood(1 + extraBlockCost).test(game, subject);
    }

    private static int extraBlockAttemptBloodCost(Game game, ActionView action, View blocker) {
        int total = 0;
        for (String spec : action.blockAttemptCosts()) {
            if (action.doesCostSpecApplyTo(blocker, spec)) {
                String[] parts = spec.split(":", 2);
                int amount = parts.length == 2
                        ? Conversions.optionalInteger(parts[1].trim()).orElse(1)
                        : 1;
                total += Math.max(0, amount);
            }
        }
        View actor = action.actingMinion();
        total += Math.max(0, ActionModifier.blockAttemptBloodCost(game, action, actor, blocker));
        total += Math.max(0, ActionModifier.blockAttemptBloodOrLifeCost(game, action, actor, blocker));
        return total;
    }

    private static boolean isValidTrophyHuntingGroundUse(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                && subject != null
                && subject.isInPlay()
                && !subject.isAnyContested()
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && isVampire().test(game, subject)
                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                && subject.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0;
    }

    private static List<UUID> eligibleRetainerCards(Game game, PlayerView player, View host) {
        if (host == null || host.isAnyContested()
                || Boolean.parseBoolean(host.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
            return List.of();
        }
        List<UUID> eligible = new ArrayList<>();
        for (View card : player.library()) {
            if (isEligibleRetainer(game, player, host, card)) {
                eligible.add(card.id());
            }
        }
        for (View card : player.hand()) {
            if (isEligibleRetainer(game, player, host, card)) {
                eligible.add(card.id());
            }
        }
        return eligible;
    }

    private static boolean isEligibleRetainer(Game game, PlayerView player, View host, View cardView) {
        if (cardView == null || host == null || host.isAnyContested()
                || Boolean.parseBoolean(host.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
            return false;
        }
        Card staticCard = cardView.optionalCard().orElse(null);
        if (staticCard == null || !MasterCardHelpers.hasCardType(staticCard, TYPE_RETAINER)) {
            return false;
        }
        CardCostCalculator.EffectiveCost eff = nonActionRetainerCost(game, player, host, cardView, staticCard);
        if (host.optionalInteger(Attributes.BLOOD, 0) < eff.bloodCost()
                || player.pool() < eff.poolCost()) {
            return false;
        }
        return CardRequirements.evaluateWithoutPlayAsAliases(() ->
                staticCard.gameActions(game)
                        .filter(def -> def.type() == GameActionType.ACTION)
                        .anyMatch(def -> def.isAssignable(game, host)));
    }

    private static CardCostCalculator.EffectiveCost nonActionRetainerCost(
            Game game, PlayerView player, View host, View cardView, Card staticCard) {
        int printedBlood = CardCostCalculator.parsePrintedCost(staticCard, Card.BLOOD_COST);
        int printedPool = CardCostCalculator.parsePrintedCost(staticCard, Card.POOL_COST);
        // [LSJ 20090115-1] [ANK 20170309] [ANK 20230824]: Not an action; pass GameActionType.MASTER
        // so action-specific cost reductions (e.g. Charisma, Erichtho) do not apply while
        // non-action cost reductions do.
        return CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                game, staticCard, cardView, GameActionType.MASTER, host, player, null,
                printedBlood, printedPool, 0, 0));
    }

    private static String resolveRetainerDisciplineLevel(Game game, Card staticCard, View host) {
        List<GameActionDefinition> actionDefs = staticCard.gameActions(game)
                .filter(d -> d.type() == GameActionType.ACTION && d.isAssignable(game, host))
                .toList();
        boolean hasSup = actionDefs.stream()
                .anyMatch(d -> d.requiredDisciplines().stream()
                        .anyMatch(code -> hasSuperiorDiscipline(code).test(game, host)));
        if (hasSup) {
            return DisciplineLevel.SUPERIOR.name();
        }
        boolean hasInf = actionDefs.stream().anyMatch(d -> !d.requiredDisciplines().isEmpty());
        return hasInf ? DisciplineLevel.INFERIOR.name() : null;
    }

    private static CostModifier.AlternateCostSource trophyWealthAlternateCostSource(String cardId) {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return 0;
            }

            @Override
            public int sharedBloodAndPoolContribution(CostModifier.CostContext context) {
                if (context == null
                        || context.game() == null
                        || context.payingMinion() == null
                        || context.card() == null
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())
                        || !MasterCardHelpers.hasCardType(context.card(), TYPE_EQUIPMENT)) {
                    return 0;
                }
                Game game = context.game();
                View minion = context.payingMinion();
                if (!minion.isInPlay() || minion.isAnyContested() || !isVampire().test(game, minion)) {
                    return 0;
                }
                return minion.attachedViews().stream()
                        .filter(v -> isActiveInPlayPermanent(game, v)
                                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .mapToInt(v -> Math.max(0, v.optionalInteger(Attributes.COUNTERS, 0)))
                        .sum();
            }
        };
    }

    private static GameActionDefinitionBuilder trophyWealthPayAction(
            String actionId, String name, boolean blood) {
        String remAttr = blood ? Attributes.BLOOD_COST_REMAINING : Attributes.POOL_COST_REMAINING;
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .use()
                .usableInPayCost()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> isEligibleTrophyWealthPay(
                        game, provider, subject, remAttr))
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how many Trophy: Wealth counters to spend")
                        .min(av -> 1)
                        .max(av -> {
                            int counters = av.provider()
                                    .map(p -> p.optionalInteger(Attributes.COUNTERS, 0))
                                    .orElse(0);
                            int rem = CardCostCalculator.findActivePayCostView(av.game())
                                    .map(pay -> pay.optionalInteger(remAttr, 0))
                                    .orElse(0);
                            return Math.max(1, Math.min(counters, rem));
                        })
                        .unit("counters")
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                    if (!isEligibleTrophyWealthPay(game, provider, av.controller(), remAttr)) {
                        return;
                    }
                    View pay = CardCostCalculator.findActivePayCostView(game).orElse(null);
                    if (pay == null) {
                        return;
                    }
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    int rem = pay.optionalInteger(remAttr, 0);
                    int amount = av.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0 || amount > counters || amount > rem) {
                        return;
                    }
                    int remaining = counters - amount;
                    if (remaining <= 0) {
                        provider.set(Attributes.COUNTERS, 0);
                        StandardGameActions.burnPermanentToAshHeap(game, provider);
                    } else {
                        provider.set(Attributes.COUNTERS, remaining);
                    }
                    CardCostCalculator.reduceRemainingCost(game, blood ? amount : 0, blood ? 0 : amount);
                    game.reconcile();
                }));
    }

    private static boolean isEligibleTrophyWealthPay(
            Game game, View provider, View subject, String remAttr) {
        if (!isActiveInPlayPermanent(game, provider)
                || provider.optionalInteger(Attributes.COUNTERS, 0) < 1
                || !(subject instanceof PlayerView)
                || !provider.controllerId().equals(subject.id())) {
            return false;
        }
        View host = provider.attachedTo().orElse(null);
        if (host == null || !host.isInPlay() || host.isAnyContested() || !isVampire().test(game, host)) {
            return false;
        }
        View pay = CardCostCalculator.findActivePayCostView(game).orElse(null);
        if (pay == null
                || !subject.id().equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null))
                || pay.optionalInteger(remAttr, 0) <= 0
                || !pay.optionalId(Attributes.COST_PAYING_MINION).map(host.id()::equals).orElse(false)) {
            return false;
        }
        return pay.optionalId(Attributes.COST_SOURCE_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(src -> !src.isInPlay())
                .flatMap(View::optionalCard)
                .filter(c -> MasterCardHelpers.hasCardType(c, TYPE_EQUIPMENT))
                .isPresent();
    }
}
