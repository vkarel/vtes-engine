package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 3 vampire special-text abilities introduced in Wave 10F.
 * <p>
 * Covers active abilities, combat effects, and attribute effects for 20 Group 3 vampires:
 * <ul>
 *   <li>{@code 200284} Cock Robin (once/turn unlocks after successful [ani] action — via card modifiers and triggers)</li>
 *   <li>{@code 200436} Esau (when declaring bleed, burn 1 blood to flip a coin: heads -> +1 bleed)</li>
 *   <li>{@code 200532} Gracis Nostinus (younger vampire failing to block locks at end of action — via card modifiers and triggers)</li>
 *   <li>{@code 200574} Harry Reese (+1 damage on damage-dealing strikes vs non-mortal allies — via card modifiers and triggers)</li>
 *   <li>{@code 200624} Ignazio Giovanni (D action: enter combat with predator/prey vampire cap ≤ 6)</li>
 *   <li>{@code 200629} Ilyana Ravidovich (+2 controller votes on Blood Hunt on Ilyana via card modifiers and triggers; once/action burn 1 blood for +1 intercept)</li>
 *   <li>{@code 200678} Jaroslav Pascek (+2 damage with melee weapons via card modifiers and triggers; D action: 1 damage to each of prey's Sabbat vampires)</li>
 *   <li>{@code 200724} Joseph O'Grady (polling step: burn 1 blood for +1 vote once/referendum)</li>
 *   <li>{@code 200736} Julio Martinez (Sabbat bishop; burn 1 blood for +1 intercept blocking Camarilla vampire, repeatable)</li>
 *   <li>{@code 200776} Khalid (master phase: spend master action + discard [obf] card from hand for +1 pool)</li>
 *   <li>{@code 200785} Kisha Bhimji (-1 stealth on non-hunt actions — via card modifiers and triggers)</li>
 *   <li>{@code 200795} Kurt Densch (unlock phase: burn 1 blood to move top card of library to bottom)</li>
 *   <li>{@code 200835} Lille Haake (+1 bleed vs Methuselah with ready Sabbat via card modifiers and triggers; master phase: spend master action to discard a hand card)</li>
 *   <li>{@code 200923} Maria Stone (ADV) (MERGED: negates -1 strength penalty &amp; gains superior Spiritus [SPI])</li>
 *   <li>{@code 200937} Mark Decker (additional +1 strength in combat with a werewolf)</li>
 *   <li>{@code 200957} Matata (1 optional press each combat)</li>
 *   <li>{@code 200958} Mateusz Gryzbowsky (at long range, strikes inflict 1 less damage — via card modifiers and triggers)</li>
 *   <li>{@code 200975} Menele (unlock phase: move 2 blood to a younger uncontrolled vampire)</li>
 *   <li>{@code 201006} Montano ([obt] cards cost -1 blood; during an action, burn 1 blood to give a controlled minion +1 stealth even if locked/torpor)</li>
 *   <li>{@code 201030} Nahir (master phase: spend master action + 1 pool for 1 research counter; +1 hand size per research counter via card modifiers and triggers)</li>
 * </ul>
 */
public final class VampireWave10FFactories {

    /** Serialized vampire attribute flag marking {@code Cock Robin} ({@code 200284}) once-per-turn unlock used. */
    public static final String COCK_ROBIN_UNLOCK_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("cockRobinUnlockUsed");

    /** Optional deterministic test override ({@code "HEADS"} / {@code "TAILS"}) for {@code Esau} ({@code 200436}). */
    public static final String ESAU_FORCED_FLIP = "esauForcedFlip";

    /** Serialized action attribute listing comma-separated younger failed blockers for {@code Gracis Nostinus} ({@code 200532}). */
    public static final String GRACIS_FAILED_BLOCKERS = "gracisFailedBlockers";

    /** Serialized vampire attribute storing research counters on {@code Nahir} ({@code 201030}). */
    public static final String NAHIR_RESEARCH_COUNTERS = "nahirResearchCounters";

    private static final String ESAU_USED_ACTION = "esauBleedAction";
    private static final String JOSEPH_USED_REF = "usedRef:200724";

    private VampireWave10FFactories() {
    }

    /**
     * Builds the coin-flip bleed boost of {@code Esau} ({@code 200436}): when Esau declares a bleed
     * action, burn 1 blood to flip a coin; on heads, Esau gets {@code +1} bleed for that action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder esauCoinFlipBleed() {
        return GameActionDefinitionBuilder.create("200436:coin_flip_bleed")
                .name("Esau: Burn 1 Blood and Flip a Coin (Heads -> +1 Bleed)")
                .use()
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
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.actionKind() == ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && action.state() != ActionState.RESOLVING
                            && action.state() != ActionState.RESOLVED
                            && !action.id().toString().equals(provider.optionalString(ESAU_USED_ACTION).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(esau -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (esau.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(esau, 1);
                            esau.set(ESAU_USED_ACTION, action.id().toString());
                            String forced = esau.optionalString(ESAU_FORCED_FLIP).orElse(null);
                            boolean heads = forced != null
                                    ? "HEADS".equalsIgnoreCase(forced)
                                    : ThreadLocalRandom.current().nextBoolean();
                            if (heads) {
                                action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            }
                        })));
    }

    /**
     * Builds the enter-combat directed action of {@code Ignazio Giovanni} ({@code 200624}): enter
     * combat with a vampire of capacity 6 or less controlled by your predator or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ignazioEnterCombatAction() {
        String actionId = "200624:enter_combat_cap6";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ignazio Giovanni: Enter Combat with Predator/Prey Vampire (Cap <= 6)")
                .action(ActionDefinition.builder(actionId)
                        .enterCombat()
                        .directed(true)
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(ig -> findPredatorOrPreyCap6Vampires(av.game(), ig))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findPredatorOrPreyCap6Vampires(game, actor).isEmpty()));
    }

    private static List<UUID> findPredatorOrPreyCap6Vampires(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null || ctrl.isOusted()) {
            return List.of();
        }
        UUID preyId = ctrl.prey() != null ? ctrl.prey().id() : null;
        UUID predId = ctrl.predator() != null ? ctrl.predator().id() : null;
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> {
                    UUID vCtrl = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    return vCtrl != null && !vCtrl.equals(ctrl.id())
                            && (vCtrl.equals(preyId) || vCtrl.equals(predId));
                })
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() <= 6)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the Sabbat-damaging directed action of {@code Jaroslav Pascek} ({@code 200678}):
     * inflict 1 damage on each of your prey's Sabbat vampires.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jaroslavDamagePreySabbat() {
        String actionId = "200678:damage_prey_sabbat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jaroslav Pascek: Inflict 1 Damage on Each of Your Prey's Sabbat Vampires")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetPlayerId().ifPresent(preyId ->
                                game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> CardRequirements.isVampire().test(game, v))
                                        .filter(v -> CardRequirements.hasSect(Sect.SABBAT).test(game, v))
                                        .toList()
                                        .forEach(sab -> VampireWave9DFactories.applyOneDamageToMinion(game, sab)))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject().map(actor -> {
                            PlayerView ctrl = av.game().view().player(actor.controllerId());
                            if (ctrl == null || ctrl.prey() == null || ctrl.prey().isOusted()) {
                                return List.<UUID>of();
                            }
                            return List.of(ctrl.prey().id());
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted();
                        }));
    }

    /**
     * Builds the polling-step vote ability of {@code Joseph O'Grady} ({@code 200724}): once per
     * referendum, burn 1 blood for {@code +1} vote.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder josephPollingVote() {
        return VampireWave10AFactories.pollingBurnBloodForVote(
                "200724:polling_vote",
                "Joseph O'Grady: Burn 1 Blood for +1 Vote (Once Per Referendum)",
                JOSEPH_USED_REF,
                false);
    }

    /**
     * Builds the repeatable intercept ability of {@code Julio Martinez} ({@code 200736}): burn 1
     * blood to get {@code +1} intercept when attempting to block a Camarilla vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder julioBurnBloodForInterceptVsCamarilla() {
        return GameActionDefinitionBuilder.create("200736:burn_for_intercept")
                .name("Julio Martinez: Burn 1 Blood for +1 Intercept Blocking Camarilla Vampire")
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
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.BLOCK_ATTEMPT
                            || !action.blockingMinionId().map(provider.id()::equals).orElse(false)
                            || action.stealth() <= action.intercept()) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    return actor != null
                            && CardRequirements.isVampire().test(game, actor)
                            && CardRequirements.hasSect(Sect.CAMARILLA).test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(julio -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (julio.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(julio, 1);
                                action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            }
                        })));
    }

    /**
     * Builds the master-phase pool-gain ability of {@code Khalid} ({@code 200776}): spend a master
     * phase action and discard a card requiring Obfuscate {@code [obf]} from hand to gain 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder khalidMasterDiscardObfForPool() {
        return GameActionDefinitionBuilder.create("200776:master_discard_obf_pool")
                .name("Khalid: Master Phase Action + Discard [obf] Card to Gain 1 Pool")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(k -> findHandCardsWithDiscipline(av.game(), k.controllerId(), Disciplines.OBFUSCATE))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.MASTER) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null
                            && ctrl.masterActions() >= 1
                            && !findHandCardsWithDiscipline(game, ctrl.id(), Disciplines.OBFUSCATE).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(khalid -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .ifPresent(cardId -> {
                            PlayerView ctrl = game.view().player(khalid.controllerId());
                            if (ctrl == null || ctrl.masterActions() < 1) {
                                return;
                            }
                            ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                            game.getView(cardId).moveTo(Region.ASH_HEAP);
                            ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                            ctrl.reconcile();
                        })));
    }

    private static List<UUID> findHandCardsWithDiscipline(Game game, UUID playerId, String disciplineKey) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(disciplineKey) != null && !card.get(disciplineKey).isBlank())
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    /**
     * Builds the unlock-phase library-bottoming ability of {@code Kurt Densch} ({@code 200795}):
     * during your unlock phase, burn 1 blood to move the top card of your library to the bottom.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder kurtUnlockScryBottom() {
        String actionId = "200795:unlock_bottom_library";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kurt Densch: Burn 1 Blood to Move Top Card of Library to Bottom")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.UNLOCK) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(kurt -> {
                    PlayerView ctrl = game.view().player(kurt.controllerId());
                    if (ctrl == null || kurt.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    List<CardView> lib = ctrl.library();
                    if (lib.isEmpty()) {
                        return;
                    }
                    StandardGameActions.payBlood(kurt, 1);
                    kurt.markUsedThisTurn(actionId);
                    if (lib.size() > 1) {
                        CardView top = lib.getFirst();
                        for (int i = 1; i < lib.size(); i++) {
                            lib.get(i).set(Attributes.INDEX, i - 1);
                        }
                        top.set(Attributes.INDEX, lib.size() - 1);
                        ctrl.reconcile();
                    }
                }));
    }

    /**
     * Builds the master-phase discard ability of {@code Lille Haake} ({@code 200835}): spend a
     * master phase action to discard a card from your hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lilleMasterDiscardCard() {
        return GameActionDefinitionBuilder.create("200835:master_discard_hand")
                .name("Lille Haake: Master Phase Action to Discard a Card from Hand")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider().map(lille -> {
                            PlayerView ctrl = av.game().view().player(lille.controllerId());
                            return ctrl != null ? ctrl.hand().stream().map(CardView::id).toList() : List.<UUID>of();
                        }).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.MASTER) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.masterActions() >= 1 && !ctrl.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(lille -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .ifPresent(cardId -> {
                            PlayerView ctrl = game.view().player(lille.controllerId());
                            if (ctrl == null || ctrl.masterActions() < 1) {
                                return;
                            }
                            ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                            game.getView(cardId).moveTo(Region.ASH_HEAP);
                            ctrl.reconcile();
                        })));
    }

    /**
     * Builds the {@code [MERGED]} strength restoration effect of {@code Maria Stone (ADV)}
     * ({@code 200923}): removes the {@code -1} strength penalty from her special text.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect mariaAdvMergedStrength() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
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
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 0;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Maria Stone (ADV) [MERGED: no -1 strength]");
            }
        };
    }

    /**
     * Builds the {@code [MERGED]} superior Spiritus {@code [SPI]} effect of {@code Maria Stone
     * (ADV)} ({@code 200923}).
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect mariaAdvMergedSpiritus() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Disciplines.SPIRITUS;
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
                return (value != null ? value : Value.of(DisciplineLevel.INFERIOR.toString()))
                        .alter(DisciplineLevel.SUPERIOR.toString(), "Maria Stone (ADV) [MERGED: superior SPI]");
            }
        };
    }

    /**
     * Builds the conditional {@code +1} strength bonus of {@code Mark Decker} ({@code 200937}) in
     * combat with a werewolf.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect markDeckerWerewolfStrength() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || host.game() == null) {
                    return value;
                }
                Game game = host.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return value;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !game.hasView(oppId)) {
                    return value;
                }
                View opp = game.getView(oppId);
                if (!isWerewolf(opp)) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Mark Decker (+1 strength vs werewolf)");
            }
        };
    }

    private static boolean isWerewolf(View minion) {
        return minion.optionalCard()
                .map(card -> {
                    String subtype = card.get(Card.SUBTYPE);
                    if (subtype != null && subtype.toLowerCase(Locale.ROOT).contains("werewolf")) {
                        return true;
                    }
                    String name = card.name();
                    return name != null && name.toLowerCase(Locale.ROOT).contains("werewolf");
                })
                .orElse(false);
    }

    /**
     * Builds the once-per-combat optional press combat effect of {@code Matata} ({@code 200957}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder matataOptionalPress() {
        return CombatEffectDefinition.builder("200957:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200957:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the unlock-phase uncontrolled blood transfer ability of {@code Menele}
     * ({@code 200975}): during your unlock phase, move 2 blood from Menele to a younger vampire in
     * your uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder meneleUnlockMoveBloodToUncontrolled() {
        String actionId = "200975:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Menele: Move 2 Blood to a Younger Uncontrolled Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider().map(m -> findYoungerUncontrolledVampires(av.game(), m))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !findYoungerUncontrolledVampires(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(menele -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (menele.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                StandardGameActions.payBlood(menele, 2);
                                menele.markUsedThisTurn(actionId);
                                target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 2);
                            }
                        })));
    }

    private static List<UUID> findYoungerUncontrolledVampires(Game game, View ref) {
        UUID ctrlId = ref.controllerId();
        int cap = ref.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        || ctrlId.equals(v.optionalId(Attributes.OWNER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the stealth-granting ability of {@code Montano} ({@code 201006}): during an action,
     * burn 1 blood from Montano (even while locked or in torpor) to give a controlled acting minion
     * {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder montanoBurnBloodForStealth() {
        return GameActionDefinitionBuilder.create("201006:burn_for_stealth")
                .name("Montano: Burn 1 Blood to Give Controlled Acting Minion +1 Stealth")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.BLOCK_ATTEMPT
                            || action.blockingMinionId().isEmpty()
                            || action.intercept() < action.stealth()) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    return actor != null && provider.controllerId().equals(actor.controllerId());
                })
                .evaluate((game, av) -> av.provider().ifPresent(montano -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (montano.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(montano, 1);
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            }
                        })));
    }

    /**
     * Builds the master-phase research counter ability of {@code Nahir} ({@code 201030}): while
     * Nahir is ready, spend a master phase action and burn 1 pool to put 1 research counter on her.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder nahirMasterResearchCounter() {
        return GameActionDefinitionBuilder.create("201030:master_research_counter")
                .name("Nahir: Master Phase Action + 1 Pool to Add 1 Research Counter")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.MASTER) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.masterActions() >= 1 && ctrl.pool() >= 1;
                })
                .evaluate((game, av) -> av.provider().ifPresent(nahir -> {
                    PlayerView ctrl = game.view().player(nahir.controllerId());
                    if (ctrl == null || ctrl.masterActions() < 1 || ctrl.pool() < 1) {
                        return;
                    }
                    ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                    StandardGameActions.payPool(game, ctrl, 1);
                    nahir.set(NAHIR_RESEARCH_COUNTERS, nahir.optionalInteger(NAHIR_RESEARCH_COUNTERS, 0) + 1);
                }));
    }
}
