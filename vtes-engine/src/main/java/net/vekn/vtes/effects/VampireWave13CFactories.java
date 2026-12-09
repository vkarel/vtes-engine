package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Wave 13C vampire special-text abilities (completing G2 &amp; G5 to 100%,
 * plus Group 4 A–B):
 * <ul>
 *   <li>{@code 200974} Mélusine d'Anjou (G5): during her action, burn 1 blood for -2 intercept on a younger blocking vampire</li>
 *   <li>{@code 200018} Afifa, The Herald (G4): prey burns 1 pool when you put a Gehenna card in play; if none put in play during your discard phase, another ready controlled vampire burns 1 blood or you burn 1 pool</li>
 *   <li>{@code 200026} Aimee Laroux (G4): burn 1 pool + 4 transfers for +1 level of [mel]; cannot play reaction cards</li>
 *   <li>{@code 200034} Aksinya Daclau (G4): once/turn after blocks declined on bleed against you, discard a Master to redirect bleed to any other Methuselah</li>
 *   <li>{@code 200037} Al-Muntaquim, The Avenger (G4): unlock phase burn controlled Caitiff for permanent +1 bleed; optional unlock after Gehenna event; cannot use [cel]</li>
 *   <li>{@code 200054} Alicia Barrows (G4): unlock phase with Edge, look at another Methuselah's hand and discard up to 2 Gehenna event cards</li>
 *   <li>{@code 201575} Alicia Cortez (G4): post-action after successful directed action, discard Political Action to lock younger vampire controlled by target Methuselah</li>
 *   <li>{@code 200086} Andrew Stuart (G4): as he plays a [tha] card (before replacement), reveal top library card; if also [tha], cancel and burn 1 blood</li>
 *   <li>{@code 200116} Antonio d'Erlette (G4): influence phase while ready, spend 4 transfers to search library/hand for a playable Mage ally and put it into play paying normal cost</li>
 *   <li>{@code 200158} Babalawo Alafin (G4): unlock phase while ready, discard 2 cards (draw afterward); if same card, each other Methuselah gets -1 hand size until their next unlock phase</li>
 *   <li>{@code 200175} Basir (G4): gains 1 blood when Master: Discipline placed on him via master action; cannot block or play reaction cards</li>
 * </ul>
 */
public final class VampireWave13CFactories {

    /** Self-expiring EOT marker on a player indicating they put a Gehenna card in play this turn ({@code Afifa, The Herald} {@code 200018}). */
    public static final String AFIFA_GEHENNA_PLAYED_THIS_TURN =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("afifaGehennaPlayedThisTurn");

    /** Permanent integer attribute counting Caitiff burned by {@code Al-Muntaquim, The Avenger} ({@code 200037}) for +1 bleed each. */
    public static final String AL_MUNTAQUIM_BLEED_BONUS = "alMuntaquimBleedBonus";

    /** Self-expiring EOT marker arming optional unlock for {@code Al-Muntaquim, The Avenger} ({@code 200037}) after a Gehenna event is played. */
    public static final String AL_MUNTAQUIM_UNLOCK_READY =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("alMuntaquimUnlockReady");

    /** Serialized hand summary attribute recorded by {@code Alicia Barrows} ({@code 200054}) when inspecting an opponent's hand. */
    public static final String ALICIA_REVEALED_HAND = "aliciaRevealedHand";

    /** Serialized card ID attribute recording the top library card revealed by {@code Andrew Stuart} ({@code 200086}). */
    public static final String ANDREW_LAST_REVEALED_CARD = "andrewLastRevealedCard";

    /** Self-expiring controller-unlock marker on other Methuselahs reducing hand size by 1 each ({@code Babalawo Alafin} {@code 200158}). */
    public static final String ALAFIN_HAND_PENALTY =
            MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("alafinHandPenalty");

    private VampireWave13CFactories() {
    }

    /**
     * Builds the in-action intercept reduction of {@code Mélusine d'Anjou} ({@code 200974}):
     * during an action she performs, burn 1 blood to give a younger blocking vampire -2 intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder melusineReduceIntercept() {
        return GameActionDefinitionBuilder.create("200974:reduce_intercept")
                .name("M\u00e9lusine d'Anjou: Burn 1 Blood for -2 Intercept on Younger Blocking Vampire")
                .modifier(ActionEffectDefinition.modifier()
                        .delta(Attributes.INTERCEPT, -2, "M\u00e9lusine d'Anjou (-2 intercept)"))
                .assignable(isVampire())
                .usable(allOf(isReady(), canPayBlood(1), canGainStealth()))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || subject == null || !provider.id().equals(subject.id())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || !provider.id().equals(action.actingMinionId())) {
                        return false;
                    }
                    View blocker = action.blockingMinion().orElse(null);
                    if (blocker == null || !isVampire().test(game, blocker)) {
                        return false;
                    }
                    return blocker.integerValue(Attributes.CAPACITY, 0).value()
                            < provider.integerValue(Attributes.CAPACITY, 0).value();
                })
                .evaluate((game, av) -> av.provider().ifPresent(melusine -> StandardGameActions.payBlood(melusine, 1)));
    }

    /**
     * Builds the mandatory discard-phase pool burn fallback of {@code Afifa, The Herald}
     * ({@code 200018}): if controller did not put a Gehenna card in play during their discard
     * phase, burn 1 pool (alternative to burning 1 blood on another ready vampire).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder afifaDiscardBurnPool() {
        return GameActionDefinitionBuilder.create("200018:discard_burn_pool")
                .name("Afifa, The Herald: Burn 1 Pool (No Gehenna Card Played)")
                .use()
                .mandatory()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.DISCARD), isActivePlayer()))
                .usable((game, provider, subject) -> afifaDiscardObligationPending(game, provider, subject))
                .evaluate((game, av) -> av.provider().ifPresent(afifa -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    StandardGameActions.payPool(game, ctrl, 1);
                    afifa.markUsedThisTurn();
                }));
    }

    /**
     * Builds the discard-phase alternate blood burn of {@code Afifa, The Herald} ({@code 200018}):
     * burn 1 blood on another ready vampire you control instead of burning 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder afifaDiscardBurnBlood() {
        return GameActionDefinitionBuilder.create("200018:discard_burn_blood")
                .name("Afifa, The Herald: Burn 1 Blood on Another Ready Vampire (No Gehenna Card Played)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.DISCARD), isActivePlayer()))
                .usable((game, provider, subject) -> afifaDiscardObligationPending(game, provider, subject)
                        && !otherReadyControlledVampiresWithBlood(game, provider).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready vampire you control to burn 1 blood")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(p -> otherReadyControlledVampiresWithBlood(av.game(), p).stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(afifa -> {
                    View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                    StandardGameActions.payBlood(target, 1);
                    afifa.markUsedThisTurn();
                }));
    }

    private static boolean afifaDiscardObligationPending(Game game, View provider, View subject) {
        if (provider == null || !provider.isInPlay() || provider.isContested()
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || provider.isUsedThisTurn()
                || subject == null || !subject.id().equals(provider.controllerId())) {
            return false;
        }
        PlayerView ctrl = game.view().player(subject.id());
        return !ctrl.optionalBoolean(AFIFA_GEHENNA_PLAYED_THIS_TURN, false);
    }

    private static List<View> otherReadyControlledVampiresWithBlood(Game game, View afifa) {
        UUID ctrlId = afifa.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(afifa.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .toList();
    }

    /**
     * Builds the influence-phase training ability of {@code Aimee Laroux} ({@code 200026}):
     * burn 1 pool and use 4 transfers to give Aimee +1 level of Melpominee {@code [mel]}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder aimeeGainMelpominee() {
        return GameActionDefinitionBuilder.create("200026:gain_melpominee")
                .name("Aimee Laroux: Burn 1 Pool & 4 Transfers for +1 Level of Melpominee")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer(), canPayPool(1)))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject == null || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    if (ctrl.transfers() < 4) {
                        return false;
                    }
                    DisciplineLevel current = provider.enumValue(
                            Disciplines.MELPOMINEE, DisciplineLevel.class, DisciplineLevel.NONE).value();
                    return current != DisciplineLevel.SUPERIOR;
                })
                .evaluate((game, av) -> av.provider().ifPresent(aimee -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    StandardGameActions.payPool(game, ctrl, 1);
                    ctrl.set(Attributes.TRANSFERS, ctrl.transfers() - 4);
                    DisciplineLevel current = aimee.enumValue(
                            Disciplines.MELPOMINEE, DisciplineLevel.class, DisciplineLevel.NONE).value();
                    DisciplineLevel next = current == DisciplineLevel.NONE
                            ? DisciplineLevel.INFERIOR
                            : DisciplineLevel.SUPERIOR;
                    aimee.set(Disciplines.MELPOMINEE, next.name());
                }));
    }

    /**
     * Builds the bleed-redirection ability of {@code Aksinya Daclau} ({@code 200034}): once each
     * turn after blocks are declined on a bleed against you, if Aksinya is ready and unlocked,
     * discard a Master card from hand to redirect the bleed to any other Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder aksinyaRedirectBleed() {
        return GameActionDefinitionBuilder.create("200034:redirect_bleed")
                .name("Aksinya Daclau: Discard Master to Redirect Bleed")
                .reaction(ActionEffectDefinition.reaction()
                        .onAttach(StandardGameActions.redirectBleedOnAttach(false)))
                .assignable(isVampire())
                .usable(allOf(isReadyAndUnlocked(), inActionState(ActionState.BLOCKS_DECLINED),
                        isBleedAction(), isDirectedAtController()))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || provider.isUsedThisTurn()
                            || subject == null || !provider.id().equals(subject.id())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    boolean hasMasterInHand = ctrl.hand().stream()
                            .anyMatch(c -> c.optionalCard()
                                    .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                                    .orElse(false));
                    return hasMasterInHand && !redirectCandidatePlayers(game, provider.controllerId()).isEmpty();
                })
                .argument(EntityChoiceArgument.builder(Attributes.SOURCE_CARD)
                        .description("Choose a Master card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                                        .orElse(false))
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose another Methuselah to redirect the bleed to")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> redirectCandidatePlayers(av.game(), av.controllerId()))
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(aksinya -> {
                    UUID masterCardId = av.mandatoryId(Attributes.SOURCE_CARD);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), masterCardId);
                    aksinya.markUsedThisTurn();
                }));
    }

    private static List<UUID> redirectCandidatePlayers(Game game, UUID controllerId) {
        UUID actingPlayerId = game.view().currentAction()
                .map(ActionView::actingPlayerId)
                .orElse(null);
        return game.view().players().stream()
                .filter(p -> !p.isOusted()
                        && !p.id().equals(controllerId)
                        && !p.id().equals(actingPlayerId))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the permanent bleed bonus attribute effect of {@code Al-Muntaquim, The Avenger}
     * ({@code 200037}), adding {@link #AL_MUNTAQUIM_BLEED_BONUS} to his bleed.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect alMuntaquimBleedBonusEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                int bonus = host != null ? host.optionalInteger(AL_MUNTAQUIM_BLEED_BONUS, 0) : 0;
                if (bonus <= 0) {
                    return current;
                }
                int base = Conversions.optionalInteger(current.value()).orElse(0);
                return current.alter(String.valueOf(base + bonus),
                        "Al-Muntaquim, The Avenger (+" + bonus + " bleed)");
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }
        };
    }

    /**
     * Builds the unlock-phase Caitiff sacrifice of {@code Al-Muntaquim, The Avenger} ({@code 200037}):
     * burn a Caitiff you control for +1 bleed until the end of the game.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alMuntaquimBurnCaitiffForBleed() {
        return GameActionDefinitionBuilder.create("200037:burn_caitiff_bleed")
                .name("Al-Muntaquim: Burn Controlled Caitiff for Permanent +1 Bleed")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && subject != null && subject.id().equals(provider.controllerId())
                        && !controlledCaitiffVampires(game, subject.id()).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a Caitiff you control to burn")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> controlledCaitiffVampires(av.game(), av.controllerId()).stream()
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(alMuntaquim -> {
                    View caitiff = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                    caitiff.burn(Region.ASH_HEAP);
                    alMuntaquim.set(AL_MUNTAQUIM_BLEED_BONUS,
                            alMuntaquim.optionalInteger(AL_MUNTAQUIM_BLEED_BONUS, 0) + 1);
                }));
    }

    /**
     * Builds the optional Gehenna-event unlock of {@code Al-Muntaquim, The Avenger} ({@code 200037}):
     * after a Gehenna event is played, he can unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alMuntaquimGehennaUnlock() {
        return GameActionDefinitionBuilder.create("200037:gehenna_unlock")
                .name("Al-Muntaquim: Unlock After Gehenna Event Played")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(AL_MUNTAQUIM_UNLOCK_READY, false)
                        && subject != null && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(alMuntaquim -> {
                    alMuntaquim.set(AL_MUNTAQUIM_UNLOCK_READY, (String) null);
                    alMuntaquim.set(Attributes.LOCKED, false);
                }));
    }

    private static List<View> controlledCaitiffVampires(Game game, UUID ctrlId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v) && hasClan("Caitiff").test(game, v))
                .toList();
    }

    /**
     * Builds the Edge-gated hand inspection and Gehenna discard ability of {@code Alicia Barrows}
     * ({@code 200054}): during your unlock phase while holding the Edge, look at another
     * Methuselah's hand and discard up to 2 Gehenna event cards from it.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder aliciaBarrowsDiscardGehenna() {
        return GameActionDefinitionBuilder.create("200054:edge_discard_gehenna")
                .name("Alicia Barrows: Inspect Opponent Hand & Discard Up to 2 Gehenna Events")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isUsedThisTurn()
                        && subject != null && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                        && game.view().players().stream()
                                .anyMatch(p -> !p.isOusted() && !p.id().equals(subject.id())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose another Methuselah whose hand to inspect")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.game().view().players().stream()
                                .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(alicia -> {
                    PlayerView target = game.view().player(av.mandatoryId(Attributes.TARGET_PLAYER));
                    String summary = target.hand().stream()
                            .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                            .reduce((a, b) -> a + ", " + b)
                            .orElse("");
                    alicia.set(ALICIA_REVEALED_HAND, summary);
                    List<CardView> gehennaEvents = target.hand().stream()
                            .filter(c -> c.optionalCard()
                                    .map(card -> card.isGehenna() && "Event".equalsIgnoreCase(card.get(Card.TYPE)))
                                    .orElse(false))
                            .limit(2)
                            .toList();
                    for (CardView ge : gehennaEvents) {
                        StandardGameActions.discardCardFromHandWithoutDraw(game, target.id(), ge.id());
                    }
                    alicia.markUsedThisTurn();
                }));
    }

    /**
     * Builds the post-action ability of {@code Alicia Cortez} ({@code 201575}): after Alicia
     * performs a successful directed action, discard a Political Action card to lock a younger
     * vampire controlled by the target Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder aliciaCortezPostActionLock() {
        return GameActionDefinitionBuilder.create("201575:post_action_lock")
                .name("Alicia Cortez: Discard Political Action to Lock Younger Target Vampire")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || provider.isUsedInAction()
                            || subject == null || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || !action.isDirected()
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || !provider.id().equals(action.actingMinionId())
                            || (action.state() != ActionState.POST_ACTION
                                    && game.view().currentWindow() != GameWindow.POST_ACTION)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    boolean hasPolitical = ctrl.hand().stream().anyMatch(VampireWave13CFactories::isPoliticalActionCard);
                    return hasPolitical && !aliciaCortezLockCandidates(game, provider, action).isEmpty();
                })
                .argument(EntityChoiceArgument.builder(Attributes.SOURCE_CARD)
                        .description("Choose a Political Action card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .filter(VampireWave13CFactories::isPoliticalActionCard)
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a younger vampire controlled by the target Methuselah to lock")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .flatMap(p -> av.game().view().currentAction()
                                        .map(act -> aliciaCortezLockCandidates(av.game(), p, act).stream()
                                                .map(View::id)
                                                .toList()))
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(alicia -> {
                    UUID polCardId = av.mandatoryId(Attributes.SOURCE_CARD);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), polCardId);
                    View victim = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                    victim.set(Attributes.LOCKED, true);
                    alicia.markUsedInAction();
                }));
    }

    private static boolean isPoliticalActionCard(CardView c) {
        return c.optionalCard()
                .map(card -> "Political Action".equalsIgnoreCase(card.get(Card.TYPE)))
                .orElse(false);
    }

    private static List<View> aliciaCortezLockCandidates(Game game, View alicia, ActionView action) {
        UUID targetPlayerId = action.targetPlayerId().orElseGet(() -> action.targetMinion()
                .flatMap(m -> m.optionalId(Attributes.CONTROLLER))
                .orElse(null));
        if (targetPlayerId == null) {
            return List.of();
        }
        int aliciaCap = alicia.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < aliciaCap)
                .toList();
    }

    /**
     * Builds the influence-phase mage search of {@code Antonio d'Erlette} ({@code 200116}):
     * while Antonio is ready, spend 4 transfers to search your library (shuffle afterward) and/or
     * hand for a Mage ally he could play and put it into play paying its normal cost.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder antonioSearchMageAlly() {
        return GameActionDefinitionBuilder.create("200116:search_mage_ally")
                .name("Antonio d'Erlette: Spend 4 Transfers to Put Mage Ally Into Play")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject == null || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl.transfers() >= 4 && !playableMageAllies(game, ctrl, provider).isEmpty();
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Mage ally from your library or hand to put into play")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.HAND)
                        .candidates(av -> av.provider()
                                .map(p -> playableMageAllies(av.game(), av.game().view().player(av.controllerId()), p)
                                        .stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(antonio -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    ctrl.set(Attributes.TRANSFERS, ctrl.transfers() - 4);
                    CardView allyCard = game.getView(av.mandatoryId(Attributes.TARGET_CARD), CardView.class);
                    boolean fromLibrary = allyCard.region() == Region.LIBRARY;
                    Card card = allyCard.optionalCard().orElseThrow();
                    int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
                    int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
                    if (poolCost > 0) {
                        StandardGameActions.payPool(game, ctrl, poolCost);
                    }
                    if (bloodCost > 0) {
                        StandardGameActions.payBlood(antonio, bloodCost);
                    }
                    int startingLife = Math.max(1, CardCostCalculator.parsePrintedCost(card, Card.LIFE));
                    allyCard.set(Attributes.LIFE, startingLife);
                    allyCard.set(Attributes.CONTROLLER, ctrl.id());
                    allyCard.moveTo(Region.READY);
                    if (fromLibrary) {
                        List<CardView> lib = new ArrayList<>(ctrl.library());
                        Collections.shuffle(lib);
                        for (int i = 0; i < lib.size(); i++) {
                            lib.get(i).set(Attributes.INDEX, i);
                        }
                    }
                    game.checkContest(allyCard);
                    game.reconcile();
                }));
    }

    private static List<CardView> playableMageAllies(Game game, PlayerView ctrl, View antonio) {
        List<CardView> pool = new ArrayList<>();
        pool.addAll(ctrl.hand());
        pool.addAll(ctrl.library());
        return pool.stream()
                .filter(cv -> cv.optionalCard()
                        .map(card -> card.isAlly() && card.hasSubtype("Mage")
                                && canAntonioPlayMageAlly(game, ctrl, antonio, card))
                        .orElse(false))
                .toList();
    }

    private static boolean canAntonioPlayMageAlly(Game game, PlayerView ctrl, View antonio, Card card) {
        String clanReq = card.get(Card.CLAN);
        if (clanReq != null && !clanReq.isBlank() && !CardRequirements.hasClan(clanReq).test(game, antonio)) {
            return false;
        }
        int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        return ctrl.pool() >= poolCost && antonio.optionalInteger(Attributes.BLOOD, 0) >= bloodCost;
    }

    /**
     * Builds the unlock-phase discard-two ability of {@code Babalawo Alafin} ({@code 200158}):
     * if ready during controller's unlock phase, discard 2 cards (draw afterward); if the two
     * cards are the same, each other Methuselah's hand size is -1 until their next unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder babalawoAlafinDiscardTwo() {
        return GameActionDefinitionBuilder.create("200158:unlock_discard_two")
                .name("Babalawo Alafin: Discard 2 Cards (Same Card: Other Methuselahs -1 Hand Size)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isUsedThisTurn()
                        && subject != null && subject.id().equals(provider.controllerId())
                        && game.view().player(subject.id()).hand().size() >= 2)
                .argument(EntityChoiceArgument.builder(Attributes.SOURCE_CARD)
                        .description("Choose the first card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a second card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            UUID first = av.optionalId(Attributes.SOURCE_CARD).orElse(null);
                            return av.game().view().player(av.controllerId()).hand().stream()
                                    .filter(c -> !c.id().equals(first))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(alafin -> {
                    UUID firstId = av.mandatoryId(Attributes.SOURCE_CARD);
                    UUID secondId = av.mandatoryId(Attributes.TARGET_CARD);
                    String firstCardId = game.getView(firstId).optionalString(Attributes.CARD_ID).orElse(null);
                    String secondCardId = game.getView(secondId).optionalString(Attributes.CARD_ID).orElse(null);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), firstId);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), secondId);
                    GameEventHandler.enqueueDrawToHandSize(game, av.controllerId());
                    if (firstCardId != null && firstCardId.equals(secondCardId)) {
                        for (PlayerView p : game.view().players()) {
                            if (!p.isOusted() && !p.id().equals(av.controllerId())) {
                                p.set(ALAFIN_HAND_PENALTY, p.optionalInteger(ALAFIN_HAND_PENALTY, 0) + 1);
                            }
                        }
                    }
                    alafin.markUsedThisTurn();
                }));
    }
}
