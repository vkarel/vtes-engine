package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 3 vampire special-text abilities introduced in Wave 10B.
 * <p>
 * Covers active abilities, cost modifiers, combat effects, attribute effects, and serialized
 * markers for 20 Group 3 vampires:
 * <ul>
 *   <li>{@code 200212} Boss Callihan (cannot rescue other vampires from torpor — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200224} Brunhilde (ADV) (Go Anarch costs 0 blood for controlled vampires; MERGED D enter combat with non-Anarch vampire)</li>
 *   <li>{@code 200332} Delizbieta of the Dark Eyes (+1 intercept on actions directed at controlled Ravnos — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200351} Doctor Streck (after successful bleed, target Methuselah discards 1 card at random — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200378} Dr. Julius Sutphen (younger vampires must burn 1 blood to attempt to block — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200379} Dr. Julius Sutphen (ADV) (burn 1 blood for +1 stealth during directed action; MERGED Archbishop of Atlanta + +1 strength vs Camarilla)</li>
 *   <li>{@code 200401} Edith Blount (if Enid Blount is ready &amp; controlled, 1 optional maneuver + 1 optional press each combat)</li>
 *   <li>{@code 200402} Edward Neally (master phase action for +1 EOT hand size; +1 stealth D action 1 blood to look at prey's hand)</li>
 *   <li>{@code 200403} Edward Vignes (burn a [dom] card from hand to cause an action directed at Edward to fail)</li>
 *   <li>{@code 200414} Elizabeth Dimitros (Hesha Ruhadze cannot block Elizabeth — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200423} Enid Blount (if Edith Blount is ready &amp; controlled, Edith may burn 1 blood for +1 stealth on Enid's action)</li>
 *   <li>{@code 200428} Erebus (Wraith allies/retainers cost 1 fewer blood or pool)</li>
 *   <li>{@code 200431} Erichtho (Mage allies/retainers cost 1 fewer blood or pool)</li>
 *   <li>{@code 200448} Eze, The Demon Prince (+1 vote; once/turn mandatory unlock after non-hunt action — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200456} Falhu Shibaba (any Laibon may take a D action costing 1 blood to lock Falhu and skip his next unlock)</li>
 *   <li>{@code 200462} Feo Ramos (during controller's unlock phase, older opponent Sabbat vampire may burn 1 blood to lock Feo)</li>
 *   <li>{@code 200499} Gemini (during unlock phase, move 1 blood from prey's uncontrolled minion to prey's pool)</li>
 *   <li>{@code 200503} Gengis (ADV) (blocked by titled vampire -> skips next unlock via {@link VampireSpecialRules}; MERGED +1 level aus &amp; cel)</li>
 *   <li>{@code 200589} Henri Lavenant (+1 hand size while in combat — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200604} Horatio Ballard (if untitled Camarilla, +1 stealth political action to become Prince of Chicago)</li>
 * </ul>
 */
public final class VampireWave10BFactories {

    /** Serialized vampire attribute storing the last hand summary Edward Neally inspected. */
    public static final String EDWARD_NEALLY_REVEALED_HAND = "edwardNeallyRevealedHand";

    /** Serialized vampire attribute marking that Eze used his once-per-turn non-hunt unlock this turn. */
    public static final String EZE_UNLOCK_USED_THIS_TURN = "ezeUnlockUsedThisTurn";

    /** KRCG card IDs for all Wraith allies and retainers (matching Erebus's discount). */
    private static final Set<String> WRAITH_CARD_IDS = Set.of(
            "100044", "100254", "100331", "100634", "100719", "102322",
            "100823", "100832", "102327", "101182", "102386", "101264",
            "101519", "102292", "102296", "101853", "102053", "102107");

    /** KRCG card IDs for all Mage allies and retainers (matching Erichtho's discount). */
    private static final Set<String> MAGE_CARD_IDS = Set.of(
            "101194", "101272", "101329", "101337", "101750",
            "101930", "101937", "101963", "102103");

    private VampireWave10BFactories() {
    }

    /**
     * Builds the Go Anarch cost discount of {@code Brunhilde (ADV)} ({@code 200224}): the action
     * to become Anarch costs vampires you control 0 blood while Brunhilde is ready.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier brunhildeGoAnarchCostModifier() {
        return context -> {
            if (context == null || context.game() == null || context.actionType() != GameActionType.ACTION
                    || context.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            Game game = context.game();
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null || !StandardGameActions.GO_ANARCH.equals(action.actionDefinitionId())) {
                return CostModifier.CostDelta.ZERO;
            }
            return VampireSpecialRules.hasFreeGoAnarch(game, context.payingMinion())
                    ? CostModifier.CostDelta.blood(-(context.baseBloodCost() + context.variableBloodCost()))
                    : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the {@code [MERGED]} enter-combat action of {@code Brunhilde (ADV)} ({@code 200224}):
     * enter combat with a non-Anarch vampire as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder brunhildeMergedEnterCombat() {
        String actionId = "200224:merged_enter_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Brunhilde (MERGED): Enter Combat with a Non-Anarch Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !v.id().equals(actor.id()))
                                .filter(v -> CardRequirements.isVampire().test(av.game(), v))
                                .filter(v -> !CardRequirements.hasSect(Sect.ANARCH).test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && actor.optionalBoolean(Attributes.MERGED, false)
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && !v.id().equals(actor.id())
                                                && CardRequirements.isVampire().test(game, v)
                                                && !CardRequirements.hasSect(Sect.ANARCH).test(game, v))));
    }

    /**
     * Builds the directed-action stealth ability of {@code Dr. Julius Sutphen (ADV)}
     * ({@code 200379}): during a directed action, burn 1 blood to get {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder juliusAdvBurnBloodForStealth() {
        return GameActionDefinitionBuilder.create("200379:directed_stealth")
                .name("Dr. Julius Sutphen (ADV): Burn 1 Blood for +1 Stealth (Directed Action)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(ActionView::isDirected)
                                .filter(a -> provider.id().equals(a.actingMinionId()))
                                .filter(a -> a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                        || a.state() == ActionState.MODIFY_ACTION
                                        || a.state() == ActionState.SELECT_BLOCKERS
                                        || a.state() == ActionState.BLOCK_ATTEMPT)
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(julius -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (julius.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(julius, 1);
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            }
                        })));
    }

    /**
     * Builds the {@code [MERGED]} conditional strength bonus of {@code Dr. Julius Sutphen (ADV)}
     * ({@code 200379}): {@code +1} strength in combat with a Camarilla vampire.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect juliusAdvMergedCamarillaStrength() {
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
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)
                        || host.game() == null) {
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
                if (!CardRequirements.isVampire().test(game, opp)
                        || !CardRequirements.hasSect(Sect.CAMARILLA).test(game, opp)) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Dr. Julius Sutphen (MERGED: +1 strength vs Camarilla)");
            }
        };
    }

    /**
     * Builds the combat effect of {@code Edith Blount} ({@code 200401}): if {@code Enid Blount}
     * ({@code 200423}) is in your ready region, Edith gets 1 optional maneuver and 1 optional press
     * each combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder edithBlountCombatGrants() {
        CombatCondition enidReady = (game, combat, minion, source) -> minion != null
                && !minion.isContested()
                && game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && minion.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && "200423".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        return CombatEffectDefinition.builder("200401:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("200401:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen(enidReady)
                        .build())
                .pressGrant(PressGrant.builder("200401:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen(enidReady)
                        .build());
    }

    /**
     * Builds the master-phase hand-size increase ability of {@code Edward Neally} ({@code 200402}):
     * spend 1 master phase action to increase your hand size by 1 for the remainder of the turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder edwardNeallyMasterHandSize() {
        return GameActionDefinitionBuilder.create("200402:master_hand_size")
                .name("Edward Neally: Use Master Phase Action for +1 Hand Size Until End of Turn")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject instanceof PlayerView pv
                        && pv.id().equals(provider.controllerId())
                        && pv.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.MASTER
                        && pv.masterActions() >= 1)
                .evaluate((game, av) -> av.subject().ifPresent(s -> {
                    if (s instanceof PlayerView pv && pv.masterActions() >= 1) {
                        pv.set(Attributes.MASTER_ACTIONS, pv.masterActions() - 1);
                        pv.set(Attributes.HAND_SIZE, pv.optionalInteger(Attributes.HAND_SIZE, 7) + 1);
                        pv.set(Attributes.TEMP_HAND_SIZE_EOT, pv.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0) + 1);
                    }
                }));
    }

    /**
     * Builds the prey-hand inspection action of {@code Edward Neally} ({@code 200402}): +1 stealth
     * directed action costing 1 blood to look at your prey's hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder edwardNeallyLookPreyHand() {
        String actionId = "200402:look_prey_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Edward Neally: Look at Prey's Hand (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(edward -> {
                            if (edward.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(edward, 1);
                                PlayerView ctrl = game.view().player(edward.controllerId());
                                PlayerView prey = ctrl != null ? ctrl.prey() : null;
                                String summary = prey == null || prey.hand().isEmpty()
                                        ? "(empty hand)"
                                        : String.join(", ", prey.hand().stream()
                                                .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                                                .toList());
                                edward.set(EDWARD_NEALLY_REVEALED_HAND, summary);
                                game.view().recordActionStatusLog(
                                        edward.controllerId(),
                                        edward.id(),
                                        "edward_neally_prey_hand",
                                        "Edward Neally: looked at prey's hand",
                                        summary);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(), canPayBlood(1)));
    }

    /**
     * Builds the action-cancelling ability of {@code Edward Vignes} ({@code 200403}): burn a card
     * requiring Dominate {@code [dom]} from your hand to cause an action directed at Edward to fail
     * (not usable during an active block attempt or once blocked).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder edwardVignesBurnDomToFailAction() {
        return GameActionDefinitionBuilder.create("200403:burn_dom_fail_action")
                .name("Edward Vignes: Burn [dom] Card from Hand to Cause Directed Action at Edward to Fail")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider().map(edward -> findDomHandCards(av.game(), edward.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !action.isDirected()
                            || action.state() == ActionState.BLOCK_ATTEMPT
                            || action.state() == ActionState.IN_COMBAT
                            || action.state() == ActionState.RESOLVING
                            || action.state() == ActionState.RESOLVED
                            || action.blockingMinionId().isPresent()
                            || !action.targetMinion().map(t -> provider.id().equals(t.id())).orElse(false)) {
                        return false;
                    }
                    return !findDomHandCards(game, provider.controllerId()).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(edward -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    ActionView action = game.view().currentAction().orElse(null);
                    if (cardId == null || action == null || !game.hasView(cardId)) {
                        return;
                    }
                    View domCard = game.getView(cardId);
                    PlayerView ctrl = game.view().player(edward.controllerId());
                    domCard.moveTo(Region.ASH_HEAP);
                    if (ctrl != null) {
                        ctrl.reconcile();
                    }
                    action.failFromEffect();
                }));
    }

    private static List<UUID> findDomHandCards(Game game, UUID playerId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(Disciplines.DOMINATE) != null
                                && !card.get(Disciplines.DOMINATE).isBlank())
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    /**
     * Builds the sibling-stealth ability of {@code Enid Blount} ({@code 200423}): if
     * {@code Edith Blount} ({@code 200401}) is in your ready region, Edith may burn 1 blood to
     * give Enid {@code +1} stealth for the current action (repeatable per LSJ 20040617).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder enidBlountEdithStealth() {
        return GameActionDefinitionBuilder.create("200423:edith_burn_stealth")
                .name("Enid Blount: Burn 1 Blood on Edith Blount for +1 Stealth")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(a -> provider.id().equals(a.actingMinionId()))
                                .filter(a -> a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                        || a.state() == ActionState.MODIFY_ACTION
                                        || a.state() == ActionState.SELECT_BLOCKERS
                                        || a.state() == ActionState.BLOCK_ATTEMPT)
                                .isPresent()
                        && findReadyEdithWithBlood(game, provider.controllerId()) != null)
                .evaluate((game, av) -> av.provider().ifPresent(enid -> game.view().currentAction()
                        .ifPresent(action -> {
                            View edith = findReadyEdithWithBlood(game, enid.controllerId());
                            if (edith != null) {
                                StandardGameActions.payBlood(edith, 1);
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            }
                        })));
    }

    private static View findReadyEdithWithBlood(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "200401".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .findFirst()
                .orElse(null);
    }

    /**
     * Builds the Wraith cost discount of {@code Erebus} ({@code 200428}): Wraith allies and
     * retainers cost Erebus 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier erebusWraithDiscount() {
        return allyOrRetainerDiscount("200428", "Wraith", WRAITH_CARD_IDS);
    }

    /**
     * Builds the Mage cost discount of {@code Erichtho} ({@code 200431}): actions to recruit or
     * employ Mage allies and retainers cost Erichtho 1 less pool or blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier erichthoMageDiscount() {
        return allyOrRetainerDiscount("200431", "Mage", MAGE_CARD_IDS);
    }

    private static CostModifier allyOrRetainerDiscount(
            String vampireCardId, String subtypeName, Set<String> matchingCardIds) {
        return context -> {
            if (context == null || context.card() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !vampireCardId.equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card card = context.card();
            boolean isAllyOrRetainer = card.isAlly() || "Retainer".equalsIgnoreCase(card.get(Card.TYPE));
            boolean matchesSubtype = subtypeName.equalsIgnoreCase(card.get(Card.SUBTYPE))
                    || matchingCardIds.contains(card.id());
            if (!isAllyOrRetainer || !matchesSubtype) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (context.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the vulnerability action provided by {@code Falhu Shibaba} ({@code 200456}): any
     * Laibon may take a directed action costing 1 blood to lock Falhu and cause him not to unlock
     * as normal on his next unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder falhuShibabaLockAction() {
        String actionId = "200456:laibon_lock_falhu";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Falhu Shibaba: Lock Falhu and Skip His Next Unlock (1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            View falhu = action.targetMinion().orElse(null);
                            if (falhu != null && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(actor, 1);
                                falhu.set(Attributes.LOCKED, true);
                                falhu.set(Attributes.SKIP_NEXT_UNLOCK, true);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> "200456".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(allOf(isVampire(), CardRequirements.hasSect(Sect.LAIBON)))
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && "200456".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))));
    }

    /**
     * Builds the opponent unlock-phase lock ability provided by {@code Feo Ramos} ({@code 200462}):
     * during Feo's controller's unlock phase, an older Sabbat vampire controlled by another
     * Methuselah can burn 1 blood to lock Feo.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder feoRamosOpponentLock() {
        return GameActionDefinitionBuilder.create("200462:lock_feo")
                .name("Feo Ramos: Burn 1 Blood on Older Opponent Sabbat Vampire to Lock Feo")
                .use()
                .allowOutOfTurn()
                .assignable(allOf(isVampire(), CardRequirements.hasSect(Sect.SABBAT)))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !subject.isContested()
                        && !provider.controllerId().equals(subject.controllerId())
                        && provider.controllerId().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && subject.integerValue(Attributes.CAPACITY, 0).value()
                                > provider.integerValue(Attributes.CAPACITY, 0).value()
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .evaluate((game, av) -> av.provider().ifPresent(feo -> av.subject().ifPresent(sabbat -> {
                    if (sabbat.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(sabbat, 1);
                        feo.set(Attributes.LOCKED, true);
                    }
                })));
    }

    /**
     * Builds the unlock-phase ability of {@code Gemini} ({@code 200499}): during your unlock phase,
     * if Gemini is ready, move 1 blood from a minion in your prey's uncontrolled region to prey's
     * pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder geminiUnlockMoveBloodToPool() {
        String actionId = "200499:unlock_drain_prey_uncontrolled";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gemini: Move 1 Blood from Prey's Uncontrolled Minion to Prey's Pool")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider()
                                .map(gemini -> findPreyUncontrolledWithBlood(av.game(), gemini.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !provider.isUsedThisTurn(actionId)
                        && !findPreyUncontrolledWithBlood(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(gemini -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(uncontrolled -> {
                            int blood = uncontrolled.optionalInteger(Attributes.BLOOD, 0);
                            if (blood >= 1) {
                                uncontrolled.set(Attributes.BLOOD, blood - 1);
                                PlayerView ctrl = game.view().player(gemini.controllerId());
                                PlayerView prey = ctrl != null ? ctrl.prey() : null;
                                if (prey != null) {
                                    prey.set(Attributes.POOL, prey.pool() + 1);
                                }
                                gemini.markUsedThisTurn(actionId);
                            }
                        })));
    }

    private static List<UUID> findPreyUncontrolledWithBlood(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

    /**
     * Builds a {@code [MERGED]} +1 discipline level {@link AttributeEffect} (promoting
     * {@code NONE -> INFERIOR} and {@code INFERIOR -> SUPERIOR}) for merged advanced vampires such
     * as {@code Gengis (ADV)} ({@code 200503}).
     *
     * @param disciplineKey full discipline name from {@link Disciplines}
     * @param desc          description label
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect mergedDisciplineLevelUpEffect(String disciplineKey, String desc) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return disciplineKey;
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
                String cur = value != null ? value.value() : null;
                DisciplineLevel next;
                if (cur == null || cur.isBlank() || DisciplineLevel.NONE.name().equalsIgnoreCase(cur)) {
                    next = DisciplineLevel.INFERIOR;
                } else if (DisciplineLevel.INFERIOR.name().equalsIgnoreCase(cur)) {
                    next = DisciplineLevel.SUPERIOR;
                } else {
                    return value;
                }
                return (value != null ? value : Value.of(DisciplineLevel.NONE.name()))
                        .alter(next.name(), desc);
            }
        };
    }

    /**
     * Builds the Prince-claiming political action of {@code Horatio Ballard} ({@code 200604}): if
     * Horatio is an untitled Camarilla vampire, call a referendum to become Prince of Chicago as a
     * +1 stealth political action (base political stealth 1 + 1 = 2).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder horatioBecomePrinceOfChicago() {
        String actionId = "200604:become_prince_chicago";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Horatio Ballard: Call Referendum to Become Prince of Chicago (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("200604:ref")
                        .resolvePassed((game, ref) -> ref.callingMinionId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(horatio -> {
                                    horatio.set(Attributes.TITLE, Title.PRINCE);
                                    horatio.set(Attributes.CITY, "Chicago");
                                    game.checkTitleContest(horatio);
                                })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        CardRequirements.hasSect(Sect.CAMARILLA),
                        CardRequirements.isNonTitled()));
    }
}
