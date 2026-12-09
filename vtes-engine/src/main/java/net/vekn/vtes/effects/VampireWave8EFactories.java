package net.vekn.vtes.effects;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable ability factories for Wave 8E Group 6 (V5) crypt vampires — completing the final 20
 * Group 6 vampires and bringing Group 6 to 100% special-text coverage.
 */
public final class VampireWave8EFactories {

    private static final Set<String> MITHRAS_CARD_IDS = Set.of("201001", "201645");

    private VampireWave8EFactories() {
    }

    /**
     * Builds the enter-combat action of {@code Adisa} ({@code 201636}): enter combat with an ally
     * or younger vampire as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder adisaRush() {
        return VampireAbilityFactories.enterCombatAction(
                "201636", "Adisa: Enter Combat with Ally or Younger Vampire", 0, 0,
                (actor, cand) -> isAlly().test(actor.game(), cand)
                        || (isVampire().test(actor.game(), cand)
                                && cand.integerValue(Attributes.CAPACITY, 0).value()
                                        < actor.integerValue(Attributes.CAPACITY, 0).value()));
    }

    /**
     * Builds the discard-phase blood-gain ability of {@code Ayse Dhanial} ({@code 201637}): while
     * Ayse is ready, spend 1 discard phase action to add 1 blood to Ayse.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ayseDiscardForBlood() {
        return GameActionDefinitionBuilder.create("201637:discard_blood")
                .name("Ayse Dhanial: Spend Discard Phase Action to Gain 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().player(subject.id()).optionalInteger(Attributes.DISCARD_ACTIONS, 0) >= 1)
                .evaluate((game, av) -> av.provider().ifPresent(ayse -> {
                    PlayerView ctrl = game.view().player(ayse.controllerId());
                    int remaining = ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0);
                    if (remaining >= 1) {
                        ctrl.set(Attributes.DISCARD_ACTIONS, remaining - 1);
                        StandardGameActions.gainBloodCapped(ayse, 1);
                    }
                }));
    }

    /**
     * Builds the lock-for-stealth ability of {@code Daria} ({@code 201639}): lock Daria (even in
     * torpor) to give another acting Nosferatu +1 stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder dariaLockForNosferatuStealth() {
        return GameActionDefinitionBuilder.create("201639:lock_stealth")
                .name("Daria: Lock to Give Another Nosferatu +1 Stealth")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                .filter(a -> a.blockingMinionId().isPresent())
                                .filter(a -> a.intercept() >= a.stealth())
                                .flatMap(ActionView::actingMinion)
                                .filter(actor -> !actor.id().equals(provider.id()))
                                .filter(actor -> hasClan("Nosferatu").test(game, actor))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(daria -> game.view().currentAction()
                        .ifPresent(action -> {
                            daria.set(Attributes.LOCKED, true);
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                        })));
    }

    /**
     * Builds the post-bleed retaliation combat ability of {@code The Guardian} ({@code 201641}):
     * lock after resolution of a successful bleed against controller to enter combat with the
     * acting minion (who is the acting combatant).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder guardianRetaliateCombat() {
        return GameActionDefinitionBuilder.create("201641:retaliate_combat")
                .name("The Guardian: Lock to Enter Combat with Bleeding Minion")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat().isEmpty()
                        && provider.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(opp -> opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(guardian -> {
                    UUID oppId = guardian.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET).orElse(null);
                    guardian.set(Attributes.GUARDIAN_RETALIATE_TARGET, (UUID) null);
                    if (oppId != null && game.hasView(oppId)) {
                        guardian.set(Attributes.LOCKED, true);
                        // Ruling [ANK 20221102]: opponent is the acting minion in this combat
                        CombatView.createStandalone(game, oppId, guardian.id());
                    }
                }));
    }

    /**
     * Builds the conditional strength bonus of {@code Mickey Wheeler} ({@code 201644}): +1
     * strength in combat with an older vampire.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect mickeyStrengthVsOlder() {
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
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested()) {
                    return value;
                }
                CombatView combat = host.game().view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return value;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !host.game().hasView(oppId)) {
                    return value;
                }
                View opp = host.game().getView(oppId);
                if (!isVampire().test(host.game(), opp)
                        || opp.integerValue(Attributes.CAPACITY, 0).value()
                                <= host.integerValue(Attributes.CAPACITY, 0).value()) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 strength vs older vampire (Mickey Wheeler)");
            }
        };
    }

    /**
     * Builds the blood-for-location payment ability of {@code Regina Blake} ({@code 201648}): pay
     * 1 of Regina's blood (even in torpor) toward the blood or pool cost of the next location card
     * controller plays.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder reginaPayForLocation() {
        return GameActionDefinitionBuilder.create("201648:pay_location_blood")
                .name("Regina Blake: Use 1 Blood to Reduce Location Card Cost by 1")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !game.view().player(subject.id()).optionalBoolean(Attributes.REGINA_LOCATION_DISCOUNT, false))
                .evaluate((game, av) -> av.provider().ifPresent(regina -> {
                    StandardGameActions.payBlood(regina, 1);
                    game.view().player(regina.controllerId()).set(Attributes.REGINA_LOCATION_DISCOUNT, true);
                }));
    }

    /**
     * Builds the location {@link CostModifier} paired with {@link #reginaPayForLocation()}.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier reginaLocationCostModifier() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingPlayer() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!ctx.card().isLocation()
                    || !ctx.payingPlayer().optionalBoolean(Attributes.REGINA_LOCATION_DISCOUNT, false)) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the post-bleed hand-discard ability of {@code Richard de Worde} ({@code 201649}):
     * after Richard successfully bleeds, look at target Methuselah's hand and optionally burn 1
     * blood to discard 1 card from it.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder richardPostBleedDiscard() {
        return GameActionDefinitionBuilder.create("201649:discard_hand_card")
                .name("Richard de Worde: Look at Target's Hand & Burn 1 Blood to Discard 1 Card")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider()
                                .flatMap(r -> r.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER))
                                .map(pid -> av.game().view().player(pid).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && provider.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER)
                                .map(pid -> !game.view().player(pid).hand().isEmpty())
                                .orElse(false))
                .evaluate((game, av) -> av.provider().ifPresent(richard -> {
                    UUID targetPid = richard.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER).orElse(null);
                    richard.set(Attributes.RICHARD_BLEED_TARGET_PLAYER, (UUID) null);
                    if (targetPid == null) {
                        return;
                    }
                    PlayerView targetPlayer = game.view().player(targetPid);
                    if (!targetPlayer.hand().isEmpty()) {
                        game.view().set(Attributes.LAST_REVEALED_CARD, targetPlayer.hand().getFirst().id());
                    }
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(card -> {
                                StandardGameActions.payBlood(richard, 1);
                                card.moveTo(Region.ASH_HEAP);
                                targetPlayer.reconcile();
                            });
                }));
    }

    /**
     * Builds the Mithras bleed bonus of {@code Rose Abawi} ({@code 201650}): +1 bleed while
     * controller controls Mithras ({@code 201001} or {@code 201645}).
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect roseMithrasBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested()) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null || action.actionKind() != ActionKind.BLEED
                        || !host.id().equals(action.actingMinionId())) {
                    return value;
                }
                UUID ctrlId = host.controllerId();
                boolean controlsMithras = host.game().views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && MITHRAS_CARD_IDS.contains(v.optionalString(Attributes.CARD_ID).orElse("")));
                if (!controlsMithras) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 bleed while controlling Mithras (Rose Abawi)");
            }
        };
    }

    /**
     * Builds the innate combat effects of {@code Rowena} ({@code 201651}): prevent 1
     * non-aggravated damage each round, plus strike: combat ends against a werewolf.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder rowenaCombatEffect() {
        return CombatEffectDefinition.builder("201651:combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder("201651:prevent")
                        .amount(1)
                        .allowedTypes(DamageType.NORMAL)
                        .allowedSources(
                                DamageSourceKind.MINION,
                                DamageSourceKind.RETAINER,
                                DamageSourceKind.CARD)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .strikeDefinition(StrikeDefinition.builder("201651:werewolf_sce", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId != null && game.hasView(oppId)) {
                                View opp = game.getView(oppId);
                                String sub = opp.optionalString(Card.SUBTYPE)
                                        .or(() -> opp.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                                        .orElse("");
                                if ("Werewolf".equalsIgnoreCase(sub)) {
                                    combat.enterEndOfCombat();
                                }
                            }
                        })
                        .build());
    }

    /**
     * Builds the unlock-phase transfer ability of {@code Sri Sansa} ({@code 201652}): move 1 blood
     * or life between Sri (even in torpor) and a controlled mortal or mage ally (respecting
     * capacity and starting life).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sriSansaUnlockTransfer() {
        String actionId = "201652:unlock_transfer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sri Sansa: Move 1 Blood/Life Between Sri and Controlled Mortal/Mage Ally")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(sri -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> sri.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isMortalOrMageAlly(v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(av -> List.of(
                                new ArgumentPromptSpec.OptionItem("TO_ALLY", "Move 1 blood to ally as life"),
                                new ArgumentPromptSpec.OptionItem("FROM_ALLY", "Move 1 life from ally as blood")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isMortalOrMageAlly(v)))
                .evaluate((game, av) -> av.provider().ifPresent(sri -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(ally -> {
                            String dir = av.optionalString(Attributes.OPTION).orElse("TO_ALLY");
                            if ("FROM_ALLY".equalsIgnoreCase(dir)) {
                                int life = ally.optionalInteger(Attributes.LIFE, 0);
                                if (life >= 1) {
                                    ally.set(Attributes.LIFE, life - 1);
                                    StandardGameActions.gainBloodCapped(sri, 1);
                                    sri.markUsedThisTurn(actionId);
                                }
                            } else {
                                int sriBlood = sri.optionalInteger(Attributes.BLOOD, 0);
                                int curLife = ally.optionalInteger(Attributes.LIFE, 0);
                                int startLife = ally.optionalCard()
                                        .map(c -> c.get(Card.LIFE))
                                        .map(Integer::parseInt)
                                        .orElse(curLife + 1);
                                if (sriBlood >= 1 && curLife < startLife) {
                                    StandardGameActions.payBlood(sri, 1);
                                    ally.set(Attributes.LIFE, curLife + 1);
                                    sri.markUsedThisTurn(actionId);
                                }
                            }
                        })));
    }

    private static boolean isMortalOrMageAlly(View v) {
        if (!v.optionalCard().map(Card::isAlly).orElse(false)) {
            return false;
        }
        String sub = v.optionalString(Card.SUBTYPE)
                .or(() -> v.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                .orElse("");
        return sub.equalsIgnoreCase("Mortal") || sub.equalsIgnoreCase("Mage");
    }

    /**
     * Builds the post-Gangrel-action unlock ability of {@code Keegan} ({@code 201659}): once each
     * turn during the resolve-action ({@link ActionState#POST_ACTION}) step of a successful action
     * performed by Keegan requiring a Gangrel, unlock Keegan.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder keeganUnlockAfterGangrelAction() {
        String actionId = "201659:unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Keegan: Unlock After Successful Gangrel Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || !provider.id().equals(action.actingMinionId())) {
                        return false;
                    }
                    if (action.state() != ActionState.POST_ACTION
                            && game.view().currentWindow() != GameWindow.POST_ACTION) {
                        return false;
                    }
                    return action.sourceCard().flatMap(View::optionalCard)
                            .or(() -> action.optionalCardId().map(game.cards()::byId))
                            .map(c -> "Gangrel".equalsIgnoreCase(c.get(Card.CLAN)))
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(keegan -> {
                    keegan.set(Attributes.LOCKED, false);
                    keegan.markUsedThisTurn(actionId);
                    game.reconcile();
                }));
    }

    /**
     * Builds the innate press-to-continue combat effect of {@code Adrino Manauara} ({@code 201664}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder adrinoPressToContinue() {
        return CombatEffectDefinition.builder("201664:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201664:press")
                        .direction(PressDirection.CONTINUE)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the minion-phase unlock ability of {@code Dónal O'Connor} ({@code 201695}): during
     * controller's minion phase (even in torpor), burn 1 blood to unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder donalMinionPhaseUnlock() {
        return GameActionDefinitionBuilder.create("201695:unlock")
                .name("D\u00f3nal O'Connor: Burn 1 Blood to Unlock")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && subject.isInPlay()
                                && !subject.isContested()
                                && subject.optionalBoolean(Attributes.LOCKED, false)))
                .evaluate((game, av) -> av.subject().ifPresent(donal -> {
                    StandardGameActions.payBlood(donal, 1);
                    donal.set(Attributes.LOCKED, false);
                }));
    }

    /**
     * Builds the cardinal bleed bonus of {@code Damian} ({@code 201747}): +1 bleed while
     * controller controls a ready Cardinal.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect damianCardinalBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested()) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null || action.actionKind() != ActionKind.BLEED
                        || !host.id().equals(action.actingMinionId())) {
                    return value;
                }
                UUID ctrlId = host.controllerId();
                boolean hasReadyCardinal = host.game().views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.CARDINAL);
                if (!hasReadyCardinal) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 bleed while controlling ready Cardinal (Damian)");
            }
        };
    }

    /**
     * Builds the steal-equipment action of {@code Saankaláxt} ({@code 201786}): Ⓓ action costing
     * 1 blood to steal an equipment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saankalaxtStealEquipment() {
        return GameActionDefinitionBuilder.create("201786:steal_equipment")
                .name("Saankal\u00e1xt: Steal an Equipment (1 Blood)")
                .action(ActionDefinition.builder("201786:steal_equipment")
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            View equip = action.targetCard().orElse(null);
                            if (actor == null || equip == null) {
                                return;
                            }
                            StandardGameActions.payBlood(actor, 1);
                            equip.attachedToId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(prevHost -> prevHost.detachView(equip));
                            equip.set(Attributes.CONTROLLER, actor.controllerId());
                            actor.attachView(equip);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(View::isInPlay)
                                .filter(v -> v.optionalCard()
                                        .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false))
                                .filter(v -> !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.isInPlay()
                                        && v.optionalCard()
                                                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                                .orElse(false)
                                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }
}
