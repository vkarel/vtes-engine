package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 4 vampire special-text abilities introduced in Wave 13A.
 * <p>
 * Covers 25 Group 4 vampires:
 * <ul>
 *   <li>{@code 200008} Abiku (+1 stealth when hunting via {@link VampireActionRules})</li>
 *   <li>{@code 200011} Adana de Sforza (combat cards cost Adana -1 blood)</li>
 *   <li>{@code 200013} Adhiambo (+1 stealth equipping weapon from hand or entering combat via {@link VampireActionRules})</li>
 *   <li>{@code 200046} Alessandro Garcia (+1 strength in combat with Lasombra)</li>
 *   <li>{@code 200050} Alexis Sorokin (once/combat strike: dodge; D steal equipment; +1 bleed vs ready Toreador)</li>
 *   <li>{@code 200065} Amaravati (polling: burn 2 blood to give each ready Banu Haqim you control +1 vote)</li>
 *   <li>{@code 200073} Amenophobis (+1 bleed vs Edge holder; draw 1 card &amp; discard down after any successful [ser] action)</li>
 *   <li>{@code 200087} Andy (older vampire opposing Andy gets 1 optional press each combat)</li>
 *   <li>{@code 200108} Antara (+1 intercept vs Sabbat; burns 1 blood after any Methuselah plays a Gehenna event)</li>
 *   <li>{@code 200111} Antoinette Dubois (Toreador and Toreador antitribu cannot block her)</li>
 *   <li>{@code 200114} Antón de Concepción (1 optional maneuver during first round of combat)</li>
 *   <li>{@code 200130} Aren, Priest of Eshu (+1 stealth political; opposing voters burn 1 blood when tallied)</li>
 *   <li>{@code 200138} Armin Brenner (+1 pool after a referendum called by Armin passes)</li>
 *   <li>{@code 200141} Arriette Sylla (-1 bleed if she has no Orun)</li>
 *   <li>{@code 200147} Assad Salhoum (+1 blood on successful block before combat begins)</li>
 *   <li>{@code 200153} Ayo Igoli (+1 vote per ready titled vampire you control; discard phase move 2 blood to uncontrolled Laibon)</li>
 *   <li>{@code 200154} Azaneal (actions to put vampires in play cost -1 blood or pool)</li>
 *   <li>{@code 200168} Baron Dieudonne (minion phase burn 1 blood to unlock after successful action)</li>
 *   <li>{@code 200176} Batsheva (+1 strength in combat with Tzimisce)</li>
 *   <li>{@code 200177} Batsheva (ADV) (+1 strength vs Malkavian; MERGED +1 strength + bonus vs Malkavian/Tzimisce)</li>
 *   <li>{@code 200187} Bela Kardoza (polling: burn X blood for +X votes)</li>
 *   <li>{@code 200191} Bernard, the Scourge (+1 stealth political action to call blood hunt on cap &lt;= 4 vampire)</li>
 *   <li>{@code 200200} Black Annis (D enter combat with predator/prey minion; other non-hunt actions cost +1 blood)</li>
 *   <li>{@code 200231} Cagliostro, The Grand Copht (+1 discard phase action; if blocked &amp; combat occurs, put 1 corruption counter on blocker after combat)</li>
 *   <li>{@code 200237} Callirus (unlock phase burn 1 blood to burn 1 card on him)</li>
 * </ul>
 */
public final class VampireWave13AFactories {

    /** KRCG card ID for {@code Orun} ({@code Arriette Sylla} {@code 200141}). */
    public static final String CARD_ORUN = "101331";

    /** Integer counter on {@code Amenophobis} ({@code 200073}) tracking pending draws after successful [ser] actions. */
    public static final String AMENOPHOBIS_SER_DRAW_COUNT = "amenophobisSerDrawCount";

    /** UUID attribute on {@code Cagliostro} ({@code 200231}) recording the blocking minion for post-combat corruption counter. */
    public static final String CAGLIOSTRO_BLOCKER_ID = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("cagliostroBlockerId");

    private VampireWave13AFactories() {
    }

    /**
     * Cost modifier for {@code Adana de Sforza} ({@code 200011}): combat cards cost Adana 1 fewer
     * blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier adanaCombatDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"200011".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean isCombat = ctx.actionType() == GameActionType.COMBAT
                    || "Combat".equalsIgnoreCase(ctx.card().get(Card.TYPE));
            return (isCombat && ctx.baseBloodCost() > 0)
                    ? CostModifier.CostDelta.blood(-1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Cost modifier for {@code Azaneal} ({@code 200154}): actions to put vampires in play cost
     * Azaneal 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier azanealPutVampireDiscount() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"200154".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean putsVamp = ctx.card().gameActions(ctx.game()).anyMatch(ga ->
                    ctx.game().actionDefinitions().findById(ga.id())
                            .map(ActionDefinition::putsVampireInPlay)
                            .orElse(false));
            if (!putsVamp) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            if (ctx.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds a conditional {@code +1} strength {@link AttributeEffect} in combat with a vampire of
     * {@code targetClan} (used by {@code Alessandro Garcia} {@code 200046} and {@code Batsheva}
     * {@code 200176}).
     *
     * @param vampireName display name for modifier trace
     * @param targetClan  opposing vampire clan name
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect conditionalOpponentClanStrength(String vampireName, String targetClan) {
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
                if (!hasClan(targetClan).test(game, opp)) {
                    return value;
                }
                int base = parseIntSafe(value != null ? value.value() : null, 1);
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), vampireName + " (+1 strength vs " + targetClan + ")");
            }
        };
    }

    /**
     * Builds the strength modifier of {@code Batsheva (ADV)} ({@code 200177}): {@code +1} strength
     * in combat with a Malkavian; when {@code [MERGED]}, also {@code +1} innate strength (and
     * retains {@code +1} vs Tzimisce when opposing a Tzimisce).
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect batshevaAdvStrength() {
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
                boolean merged = host.optionalBoolean(Attributes.MERGED, false);
                int bonus = merged ? 1 : 0;
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat != null && combat.isCombatant(host.id())) {
                    UUID oppId = combat.opposingMinionId(host.id());
                    if (oppId != null && game.hasView(oppId)) {
                        View opp = game.getView(oppId);
                        if (hasClan("Malkavian").test(game, opp)
                                || (merged && hasClan("Tzimisce").test(game, opp))) {
                            bonus += 1;
                        }
                    }
                }
                if (bonus == 0) {
                    return value;
                }
                int base = parseIntSafe(value != null ? value.value() : null, 1);
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + bonus), "Batsheva (ADV) strength bonus");
            }
        };
    }

    /**
     * Builds the once-per-combat dodge strike of {@code Alexis Sorokin} ({@code 200050}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alexisSorokinDodge() {
        String actionId = "200050:dodge";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alexis Sorokin: Strike: Dodge (Once per Combat)")
                .combat(CombatEffectDefinition.builder("200050:dodge_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200050:dodge_strike", StrikeKind.DODGE)
                                .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombat(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(a -> a.markUsedInCombat(actionId)));
    }

    /**
     * Builds the directed equipment-steal action of {@code Alexis Sorokin} ({@code 200050}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alexisSorokinStealEquipment() {
        return GameActionDefinitionBuilder.create("200050:steal_equipment")
                .name("Alexis Sorokin: Steal an Equipment (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View alexis = action.actingMinion().orElse(null);
                            View host = action.targetMinion().orElse(null);
                            View eq = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (alexis == null || host == null || eq == null || !eq.isInPlay()) {
                                return;
                            }
                            host.detachView(eq);
                            eq.set(Attributes.CONTROLLER, alexis.controllerId());
                            alexis.attachView(eq);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(a -> findMinionsWithEquipment(av.game(), a.id()))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(av.game()::hasView)
                                .map(av.game()::getView)
                                .map(host -> host.attachedViews().stream()
                                        .filter(View::isInPlay)
                                        .filter(att -> att.optionalCard()
                                                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findMinionsWithEquipment(game, subject.id()).isEmpty()));
    }

    private static List<UUID> findMinionsWithEquipment(Game game, UUID excludeId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested() && !excludeId.equals(v.id()))
                .filter(v -> v.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && att.optionalCard()
                                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false)))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the polling-step vote boost of {@code Amaravati} ({@code 200065}): burn 2 blood to
     * give each ready Banu Haqim you control {@code +1} vote.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder amaravatiBanuHaqimVotes() {
        return GameActionDefinitionBuilder.create("200065:banu_votes")
                .name("Amaravati: Burn 2 Blood to Give Each Controlled Ready Banu Haqim +1 Vote")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 2
                                && game.view().currentReferendum()
                                        .filter(r -> r.state() == ReferendumState.POLLING)
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(amar -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || amar.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    StandardGameActions.payBlood(amar, 2);
                    UUID ctrlId = amar.controllerId();
                    game.views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                            .filter(v -> !v.isContested())
                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .filter(v -> isVampire().test(game, v) && hasClan("Banu Haqim").test(game, v))
                            .toList()
                            .forEach(bh -> ref.addMinionBonusVotes(bh.id(), 1));
                }));
    }

    /**
     * Builds the optional draw ability of {@code Amenophobis} ({@code 200073}): draw 1 card
     * (discard down afterward) after resolution of any successful action requiring {@code [ser]}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder amenophobisSerpentisDraw() {
        return GameActionDefinitionBuilder.create("200073:ser_draw")
                .name("Amenophobis: Draw 1 Card (Discard Down) After [ser] Action")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(AMENOPHOBIS_SER_DRAW_COUNT, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(am -> {
                    PlayerView ctrl = game.view().player(am.controllerId());
                    int count = am.optionalInteger(AMENOPHOBIS_SER_DRAW_COUNT, 0);
                    if (ctrl == null || count < 1 || ctrl.library().isEmpty()) {
                        return;
                    }
                    drawTopLibraryCard(ctrl);
                    if (ctrl.hand().size() > ctrl.handSize()) {
                        ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                    }
                    if (count > 1) {
                        am.set(AMENOPHOBIS_SER_DRAW_COUNT, count - 1);
                    } else {
                        am.set(AMENOPHOBIS_SER_DRAW_COUNT, (String) null);
                    }
                }));
    }

    /**
     * Builds the opponent-press ability provided by {@code Andy} ({@code 200087}): an older
     * vampire opposing Andy gets 1 optional press each combat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder andyOlderOpponentPress() {
        String actionId = "200087:older_opponent_press";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Andy: Older Opposing Vampire Gets 1 Optional Press")
                .combat(CombatEffectDefinition.builder("200087:press_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("200087:press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(isReady(), isCombatant(), hasCombatImpulse(), inCombatStep(CombatStep.PRESS)))
                .usable((game, provider, subject) -> {
                    if (provider == null || provider.isContested() || subject == null || subject.isContested()
                            || subject.isUsedInCombat(actionId)) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || !combat.isCombatant(provider.id())
                            || !provider.id().equals(combat.opposingMinionId(subject.id()))) {
                        return false;
                    }
                    return subject.integerValue(Attributes.CAPACITY, 0).value()
                            > provider.integerValue(Attributes.CAPACITY, 0).value();
                })
                .evaluate((game, av) -> av.subject().ifPresent(opp -> opp.markUsedInCombat(actionId)));
    }

    /**
     * Builds the first-round optional maneuver of {@code Antón de Concepción} ({@code 200114}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder antonRound1Maneuver() {
        String actionId = "200114:round1_maneuver";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Antón de Concepción: 1 Optional Maneuver (Round 1)")
                .combat(CombatEffectDefinition.builder("200114:maneuver_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.DETERMINE_RANGE)
                        .maneuverGrant(ManeuverGrant.builder("200114:maneuver")
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.DETERMINE_RANGE),
                        (game, subject) -> {
                            if (subject == null || subject.isContested() || subject.isUsedInCombat(actionId)) {
                                return false;
                            }
                            return game.view().currentCombat()
                                    .map(c -> c.round() == 1)
                                    .orElse(false);
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(a -> a.markUsedInCombat(actionId)));
    }

    /**
     * Builds the discard-phase blood transfer ability of {@code Ayo Igoli} ({@code 200153}): use a
     * discard phase action to move 2 blood from Ayo to a Laibon in controller's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ayoDiscardMoveBlood() {
        String actionId = "200153:discard_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ayo Igoli: Discard Phase Action Move 2 Blood to Uncontrolled Laibon")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider()
                                .map(a -> findUncontrolledLaibon(av.game(), a.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && subject instanceof PlayerView p
                        && p.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && isActivePlayer().test(game, p)
                        && p.optionalInteger(Attributes.DISCARD_ACTIONS, 0) >= 1
                        && !findUncontrolledLaibon(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(ayo -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            PlayerView ctrl = game.view().player(ayo.controllerId());
                            if (ctrl == null || ayo.optionalInteger(Attributes.BLOOD, 0) < 2) {
                                return;
                            }
                            StandardGameActions.payBlood(ayo, 2);
                            target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 2);
                            ctrl.set(Attributes.DISCARD_ACTIONS,
                                    Math.max(0, ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0) - 1));
                        })));
    }

    private static List<UUID> findUncontrolledLaibon(Game game, UUID playerId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        || playerId.equals(v.ownerId()))
                .filter(v -> hasSect(Sect.LAIBON).test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the post-action unlock ability of {@code Baron Dieudonne} ({@code 200168}): during
     * controller's minion phase, in the resolve-action ({@link ActionState#POST_ACTION}) step of
     * a successful action Dieudonne performed, burn 1 blood to unlock him.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder baronDieudonneUnlock() {
        return GameActionDefinitionBuilder.create("200168:unlock")
                .name("Baron Dieudonne: Burn 1 Blood to Unlock After Successful Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MINION
                            || !isActivePlayer().test(game, subject)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || !provider.id().equals(action.actingMinionId())) {
                        return false;
                    }
                    return action.state() == ActionState.POST_ACTION
                            || game.view().currentWindow() == GameWindow.POST_ACTION;
                })
                .evaluate((game, av) -> av.provider().ifPresent(baron -> {
                    if (baron.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(baron, 1);
                    baron.set(Attributes.LOCKED, false);
                    game.reconcile();
                }));
    }

    /**
     * Builds the polling-step X-blood vote boost of {@code Bela Kardoza} ({@code 200187}): burn
     * {@code X} blood to get {@code +X} votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder belaKardozaBurnXVotes() {
        return GameActionDefinitionBuilder.create("200187:burn_x_votes")
                .name("Bela Kardoza: Burn X Blood for +X Votes")
                .use()
                .allowOutOfTurn()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(av -> 1)
                        .max(av -> av.subject()
                                .map(b -> Math.max(1, b.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && game.view().currentReferendum()
                                        .filter(r -> r.state() == ReferendumState.POLLING)
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(bela -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    int x = av.optionalInteger(Attributes.AMOUNT, 0);
                    if (ref == null || x < 1 || bela.optionalInteger(Attributes.BLOOD, 0) < x) {
                        return;
                    }
                    StandardGameActions.payBlood(bela, x);
                    ref.addMinionBonusVotes(bela.id(), x);
                }));
    }

    /**
     * Builds the {@code +1} stealth political blood-hunt action of {@code Bernard, the Scourge}
     * ({@code 200191}): call a blood hunt on a ready vampire with capacity 4 or less.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder bernardCallBloodHuntSmall() {
        return GameActionDefinitionBuilder.create("200191:blood_hunt_small")
                .name("Bernard, the Scourge: Call Blood Hunt on Cap <= 4 Vampire (+1 Stealth Political)")
                .action(ActionDefinition.builder().political().baseStealth(1))
                .political(ReferendumDefinition.builder("200191:ref")
                        .onStart((game, ref) -> {
                            ref.set(Attributes.BLOOD_HUNT, true);
                            ref.action()
                                    .flatMap(a -> a.optionalId(Attributes.TARGET_MINION))
                                    .ifPresent(id -> ref.set(Attributes.TARGET_MINION, id));
                        })
                        .resolvePassed((game, ref) -> ref.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(View::burn)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findSmallReadyVampires(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findSmallReadyVampires(game).isEmpty()));
    }

    private static List<UUID> findSmallReadyVampires(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() <= 4)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the unlock-phase card-burning ability of {@code Callirus} ({@code 200237}): burn 1
     * blood to burn one card on him.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder callirusUnlockBurnAttached() {
        return GameActionDefinitionBuilder.create("200237:unlock_burn_attached")
                .name("Callirus: Burn 1 Blood to Burn One Card Attached to Callirus")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.provider()
                                .map(c -> c.attachedViews().stream().filter(View::isInPlay).map(View::id).toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && provider.attachedViews().stream().anyMatch(View::isInPlay))
                .evaluate((game, av) -> av.provider().ifPresent(callirus -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(View::isInPlay)
                        .ifPresent(att -> {
                            if (callirus.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(callirus, 1);
                            att.burn();
                            game.reconcile();
                        })));
    }

    private static void drawTopLibraryCard(PlayerView player) {
        player.reconcile();
        if (player.library().isEmpty()) {
            return;
        }
        CardView top = player.library().stream()
                .min(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                .orElse(player.library().getFirst());
        int nextHandIdx = player.hand().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, -1))
                .max()
                .orElse(-1) + 1;
        top.moveTo(Region.HAND);
        top.set(Attributes.INDEX, nextHandIdx);
        player.reconcile();
    }

    private static int parseIntSafe(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
