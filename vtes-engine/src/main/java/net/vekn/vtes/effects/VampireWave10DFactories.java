package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 3 vampire special-text abilities introduced in Wave 10D.
 * <p>
 * Covers active abilities, combat effects, cost modifiers, and attribute effects for 20 Group 3
 * vampires:
 * <ul>
 *   <li>{@code 200943} Martin Franckel (-1 bleed vs Methuselah without ready Tremere / Tremere antitribu — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200966} Maxwell (once/turn burn 1 blood for +1 stealth on [pre] action; untitled Camarilla +1 stealth referendum for Prince of Chicago)</li>
 *   <li>{@code 200976} Menele (ADV) (while Helena ready, minion cards cost -1 blood; MERGED close-range strike: steal 2 blood/life)</li>
 *   <li>{@code 200987} Miguel Santo Domingo (during bleed, burn 1 blood to give another controlled acting Sabbat vampire +1 bleed)</li>
 *   <li>{@code 200992} Mina Grotius (when predator/prey vampire burned, +3 blood via {@link VampireSpecialRules}; once/action burn 1 blood for +1 bleed)</li>
 *   <li>{@code 201075} Olga Triminov (Black Hand vampires may steal Olga as a D action costing 1 pool)</li>
 *   <li>{@code 201076} Oliver Thrace (opposing vampires cannot S:CE; once/action burn [tha] card from hand for +1 bleed)</li>
 *   <li>{@code 201087} Owain Evans, The Wanderer (during any Methuselah's unlock phase, move 1 blood to a vampire they control)</li>
 *   <li>{@code 201125} Pieter van Dorn (D action: burn 1 blood from a ready Tremere)</li>
 *   <li>{@code 201142} Quentin King III (ADV) (MERGED: unlock phase move 1 blood to ready older vampire; once/action burn 1 blood for +1 bleed)</li>
 *   <li>{@code 201170} Rebekah (polling step: discard [aus] card from hand for +2 votes, once/referendum)</li>
 *   <li>{@code 201232} Sandra White (diablerizing an older vampire burns 1 pool from victim's controller — via {@link VampireSpecialRules})</li>
 *   <li>{@code 201257} Sébastien Goulet (allies/retainers cost -1 blood/pool; once/action burn 1 blood for +1 bleed)</li>
 *   <li>{@code 201258} Sébastien Goulet (ADV) (+1 stealth on recruit/employ via {@link VampireSpecialRules}; MERGED +1 stealth D steal ally/retainer)</li>
 *   <li>{@code 201291} Sir Ralph Hamilton (+1 strength vs younger Camarilla vampire; Ministries +1 bleed vs controller via {@link VampireSpecialRules})</li>
 *   <li>{@code 201325} Sundown (polling step: burn 1 blood for +1 vote once/referendum)</li>
 *   <li>{@code 201335} Tabitha Fisk (unlock phase: controlled archbishop may move 1 blood to Tabitha)</li>
 *   <li>{@code 201338} Tammy Walenski (1 optional maneuver each combat)</li>
 *   <li>{@code 201354} Teresita, The Godmother (+1 intercept vs Camarilla vampires — via {@link VampireSpecialRules})</li>
 *   <li>{@code 201356} Terrell Harding (+1 stealth D action: steal 1 blood from a younger vampire)</li>
 * </ul>
 */
public final class VampireWave10DFactories {

    private static final String MINA_BLEED_ACTION = "minaBleedAction";
    private static final String OLIVER_BLEED_ACTION = "oliverBleedAction";
    private static final String QUENTIN_BLEED_ACTION = "quentinBleedAction";
    private static final String SEBASTIEN_BLEED_ACTION = "sebastienBleedAction";
    private static final String REBEKAH_USED_REF = "usedRef:201170";
    private static final String SUNDOWN_USED_REF = "usedRef:201325";

    private VampireWave10DFactories() {
    }

    /**
     * Builds the once-per-turn stealth ability of {@code Maxwell} ({@code 200966}): burn 1 blood
     * to get {@code +1} stealth on an action requiring Presence {@code [pre]}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder maxwellPreStealth() {
        String actionId = "200966:pre_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Maxwell: Burn 1 Blood for +1 Stealth on [pre] Action (Once Per Turn)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && action.intercept() >= action.stealth()
                            && VampireSpecialRules.actionRequiresDiscipline(game, action, Disciplines.PRESENCE);
                })
                .evaluate((game, av) -> av.provider().ifPresent(maxwell -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (maxwell.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(maxwell, 1);
                                maxwell.markUsedThisTurn(actionId);
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            }
                        })));
    }

    /**
     * Builds the Prince-claiming political action of {@code Maxwell} ({@code 200966}): if untitled
     * Camarilla, call a referendum to become Prince of Chicago as a +1 stealth political action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder maxwellBecomePrinceOfChicago() {
        String actionId = "200966:become_prince_chicago";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Maxwell: Call Referendum to Become Prince of Chicago (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("200966:ref")
                        .resolvePassed((game, ref) -> ref.callingMinionId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(maxwell -> {
                                    maxwell.set(Attributes.TITLE, Title.PRINCE);
                                    maxwell.set(Attributes.CITY, "Chicago");
                                    game.checkTitleContest(maxwell);
                                })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        CardRequirements.hasSect(Sect.CAMARILLA),
                        CardRequirements.isNonTitled()));
    }

    /**
     * Builds the Helena blood discount of {@code Menele (ADV)} ({@code 200976}): while
     * {@code Helena} ({@code 200586} or {@code 200587}) is ready, minion cards cost Menele 1 fewer
     * blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier meneleHelenaBloodDiscount() {
        return context -> {
            if (context == null || context.game() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !"200976".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))
                    || context.actionType() == GameActionType.MASTER
                    || (context.baseBloodCost() + context.variableBloodCost()) <= 0) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean helenaReady = context.game().views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && ("200586".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                    || "200587".equals(v.optionalString(Attributes.CARD_ID).orElse(null))));
            return helenaReady ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the {@code [MERGED]} close-range blood-stealing strike of {@code Menele (ADV)}
     * ({@code 200976}): strike: steal 2 blood or life (becoming blood).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder meneleMergedStealStrike() {
        return CombatEffectDefinition.builder("200976:combat")
                .duration(CombatEffectDuration.COMBAT)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (("200976:combat".equals(candidate.strikeDefinitionId())
                            || "200976:steal_2".equals(candidate.strikeDefinitionId()))
                            && striker != null
                            && !striker.optionalBoolean(Attributes.MERGED, false)) {
                        return Optional.of("Menele (ADV) must be merged to use steal 2 blood/life strike");
                    }
                    return Optional.empty();
                })
                .strikeDefinition(StrikeDefinition.builder("200976:steal_2", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (!striker.optionalBoolean(Attributes.MERGED, false)
                                    || opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            if (CardRequirements.isVampire().test(game, opp)) {
                                int stolen = Math.min(2, opp.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    StandardGameActions.payBlood(opp, stolen);
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            } else {
                                int curLife = opp.optionalInteger(Attributes.LIFE, 0);
                                int stolen = Math.min(2, curLife);
                                if (stolen > 0) {
                                    int rem = curLife - stolen;
                                    if (rem <= 0) {
                                        opp.burn(Region.ASH_HEAP);
                                    } else {
                                        opp.set(Attributes.LIFE, rem);
                                    }
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            }
                        })
                        .build());
    }

    /**
     * Builds the Sabbat bleed-boost ability of {@code Miguel Santo Domingo} ({@code 200987}):
     * during a bleed action by another controlled Sabbat vampire, burn 1 blood from Miguel to give
     * it {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder miguelBoostSabbatBleed() {
        return GameActionDefinitionBuilder.create("200987:boost_sabbat_bleed")
                .name("Miguel Santo Domingo: Burn 1 Blood to Give Another Controlled Sabbat Vampire +1 Bleed")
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
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.state() == ActionState.RESOLVING
                            || action.state() == ActionState.RESOLVED) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    return actor != null
                            && !actor.id().equals(provider.id())
                            && provider.controllerId().equals(actor.controllerId())
                            && CardRequirements.isVampire().test(game, actor)
                            && CardRequirements.hasSect(Sect.SABBAT).test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(miguel -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (miguel.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(miguel, 1);
                                action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            }
                        })));
    }

    /**
     * Reusable factory for once-per-action "burn 1 blood to get +1 bleed" abilities (used by
     * {@code Mina Grotius}, {@code Quentin King III (ADV) [MERGED]}, and {@code Sébastien Goulet}).
     *
     * @param actionId      unique action identifier
     * @param label         human-readable label
     * @param usedActionKey serialized vampire attribute storing the action UUID once used
     * @param requireMerged {@code true} if gated on {@link Attributes#MERGED}
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder oncePerActionBurnBloodForBleed(
            String actionId, String label, String usedActionKey, boolean requireMerged) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(label)
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || (requireMerged && !provider.optionalBoolean(Attributes.MERGED, false))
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
                            && !action.id().toString().equals(provider.optionalString(usedActionKey).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(vamp -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (vamp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(vamp, 1);
                                vamp.set(usedActionKey, action.id().toString());
                                action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            }
                        })));
    }

    /**
     * Builds the once-per-action bleed boost of {@code Mina Grotius} ({@code 200992}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder minaBurnBloodForBleed() {
        return oncePerActionBurnBloodForBleed(
                "200992:burn_for_bleed",
                "Mina Grotius: Burn 1 Blood for +1 Bleed (Once Per Action)",
                MINA_BLEED_ACTION,
                false);
    }

    /**
     * Builds the {@code [MERGED]} once-per-action bleed boost of {@code Quentin King III (ADV)}
     * ({@code 201142}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder quentinAdvMergedBleed() {
        return oncePerActionBurnBloodForBleed(
                "201142:merged_bleed",
                "Quentin King III (MERGED): Burn 1 Blood for +1 Bleed (Once Per Action)",
                QUENTIN_BLEED_ACTION,
                true);
    }

    /**
     * Builds the once-per-action bleed boost of {@code Sébastien Goulet} ({@code 201257}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sebastienBurnBloodForBleed() {
        return oncePerActionBurnBloodForBleed(
                "201257:burn_for_bleed",
                "Sébastien Goulet: Burn 1 Blood for +1 Bleed (Once Per Action)",
                SEBASTIEN_BLEED_ACTION,
                false);
    }

    /**
     * Builds the vulnerability action provided by {@code Olga Triminov} ({@code 201075}): Black
     * Hand vampires can steal Olga as a directed action costing 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder olgaBlackHandStealAction() {
        String actionId = "201075:black_hand_steal";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Olga Triminov: Black Hand Steal Olga (1 Pool)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            View olga = action.targetMinion().orElse(null);
                            PlayerView actorCtrl = game.view().player(actor.controllerId());
                            if (olga != null && actorCtrl != null && actorCtrl.pool() >= 1) {
                                StandardGameActions.payPool(game, actorCtrl, 1);
                                olga.set(Attributes.CONTROLLER, actorCtrl.id());
                                game.reconcile();
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> "201075".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(allOf(isVampire(), CardRequirements.isBlackHand()))
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null && ctrl.pool() >= 1
                                    && game.views().anyMatch(v ->
                                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    && !v.isContested()
                                                    && !actor.controllerId().equals(
                                                            v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && "201075".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                        }));
    }

    /**
     * Builds the anti-S:CE combat effect of {@code Oliver Thrace} ({@code 201076}): vampires
     * opposing Oliver in combat may not end combat as a strike.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder oliverForbidsOpposingSce() {
        return CombatEffectDefinition.builder("201076:combat")
                .duration(CombatEffectDuration.COMBAT)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (candidate.kind() != StrikeKind.COMBAT_ENDS
                            || striker == null
                            || !CardRequirements.isVampire().test(game, striker)) {
                        return Optional.empty();
                    }
                    UUID oliverId = effect.subjectId().orElse(null);
                    if (oliverId != null && !oliverId.equals(striker.id())) {
                        return Optional.of("Vampires opposing Oliver Thrace cannot strike: combat ends");
                    }
                    return Optional.empty();
                });
    }

    /**
     * Builds the once-per-action bleed boost of {@code Oliver Thrace} ({@code 201076}): burn a
     * card requiring Blood Sorcery {@code [tha]} from hand to get {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder oliverBurnThaForBleed() {
        return GameActionDefinitionBuilder.create("201076:burn_tha_bleed")
                .name("Oliver Thrace: Burn [tha] Card from Hand for +1 Bleed (Once Per Action)")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(oliver -> findHandCardsWithDiscipline(
                                        av.game(), oliver.controllerId(), Disciplines.BLOOD_SORCERY))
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
                    return action != null
                            && action.actionKind() == ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && action.state() != ActionState.RESOLVING
                            && action.state() != ActionState.RESOLVED
                            && !action.id().toString().equals(provider.optionalString(OLIVER_BLEED_ACTION).orElse(null))
                            && !findHandCardsWithDiscipline(game, provider.controllerId(), Disciplines.BLOOD_SORCERY)
                                    .isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(oliver -> game.view().currentAction()
                        .ifPresent(action -> {
                            UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (cardId == null || !game.hasView(cardId)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(oliver.controllerId());
                            game.getView(cardId).moveTo(Region.ASH_HEAP);
                            if (ctrl != null) {
                                ctrl.reconcile();
                            }
                            oliver.set(OLIVER_BLEED_ACTION, action.id().toString());
                            action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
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
     * Builds the unlock-phase blood-granting ability of {@code Owain Evans, The Wanderer}
     * ({@code 201087}): during any Methuselah's unlock phase while Owain is ready, move 1 blood
     * from the blood bank to a vampire that Methuselah controls (once per unlock phase).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder owainAnyUnlockBlood() {
        String actionId = "201087:unlock_give_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Owain Evans: Move 1 Blood to a Vampire Controlled by Active Methuselah")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> findActivePlayerVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && !provider.isUsedThisTurn(actionId)
                        && !findActivePlayerVampires(game).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(owain -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(vamp -> {
                            owain.markUsedThisTurn(actionId);
                            StandardGameActions.gainBloodCapped(vamp, 1);
                        })));
    }

    private static List<UUID> findActivePlayerVampires(Game game) {
        UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (activeId == null) {
            return List.of();
        }
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> activeId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the Tremere-burning action of {@code Pieter van Dorn} ({@code 201125}): burn 1 blood
     * from a ready Tremere as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder pieterBurnTremereBlood() {
        String actionId = "201125:burn_tremere_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Pieter van Dorn: Burn 1 Blood from a Ready Tremere")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(trem -> {
                            if (trem.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(trem, 1);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyTremere(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> !findReadyTremere(game).isEmpty()));
    }

    private static List<UUID> findReadyTremere(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Tremere").test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@code [MERGED]} unlock-phase blood ability of {@code Quentin King III (ADV)}
     * ({@code 201142}): during your unlock phase while ready, move 1 blood from the blood bank to
     * a ready older vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder quentinAdvMergedUnlockBlood() {
        String actionId = "201142:merged_unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Quentin King III (MERGED): Move 1 Blood to a Ready Older Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(q -> findReadyOlderVampires(av.game(), q))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !provider.isUsedThisTurn(actionId)
                        && !findReadyOlderVampires(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(quentin -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(older -> {
                            quentin.markUsedThisTurn(actionId);
                            StandardGameActions.gainBloodCapped(older, 1);
                        })));
    }

    private static List<UUID> findReadyOlderVampires(Game game, View ref) {
        int cap = ref.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() > cap)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the polling-step Auspex-discard vote ability of {@code Rebekah} ({@code 201170}):
     * once per non-auto-passing referendum, discard a card requiring Auspex {@code [aus]} to get
     * {@code +2} votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rebekahPollingDiscardAusForVotes() {
        return GameActionDefinitionBuilder.create("201170:polling_aus_votes")
                .name("Rebekah: Discard [aus] Card for +2 Votes (Once Per Referendum)")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(r -> findHandCardsWithDiscipline(av.game(), r.controllerId(), Disciplines.AUSPEX))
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
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && !ref.id().toString().equals(provider.optionalString(REBEKAH_USED_REF).orElse(null))
                            && !findHandCardsWithDiscipline(game, provider.controllerId(), Disciplines.AUSPEX)
                                    .isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(rebekah -> game.view().currentReferendum()
                        .ifPresent(ref -> {
                            UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (cardId == null || !game.hasView(cardId)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(rebekah.controllerId());
                            game.getView(cardId).moveTo(Region.ASH_HEAP);
                            if (ctrl != null) {
                                ctrl.reconcile();
                            }
                            rebekah.set(REBEKAH_USED_REF, ref.id().toString());
                            ref.addMinionBonusVotes(rebekah.id(), 2);
                        })));
    }

    /**
     * Builds the ally/retainer cost discount of {@code Sébastien Goulet} ({@code 201257}): allies
     * and retainers cost Sébastien 1 less blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier sebastienAllyRetainerDiscount() {
        return context -> {
            if (context == null || context.card() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !"201257".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card card = context.card();
            if (!card.isAlly() && !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.basePoolCost() + context.variablePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (context.baseBloodCost() + context.variableBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the {@code [MERGED]} steal action of {@code Sébastien Goulet (ADV)} ({@code 201258}):
     * steal an ally or retainer as a +1 stealth directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sebastienAdvMergedStealAllyOrRetainer() {
        String actionId = "201258:merged_steal_ally_retainer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sébastien Goulet (MERGED): Steal an Ally or Retainer (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(seb -> {
                            View target = action.targetCard().or(action::targetMinion).orElse(null);
                            if (target == null || !target.isInPlay()) {
                                return;
                            }
                            if (target.optionalCard().map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false)) {
                                target.attachedTo().ifPresent(oldHost -> oldHost.detachView(target));
                                target.set(Attributes.CONTROLLER, seb.controllerId());
                                seb.attachView(target);
                            } else {
                                target.set(Attributes.CONTROLLER, seb.controllerId());
                            }
                            game.reconcile();
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .candidates(av -> av.subject().map(seb -> findOpponentAlliesOrRetainers(av.game(), seb))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && actor.optionalBoolean(Attributes.MERGED, false)
                                && !findOpponentAlliesOrRetainers(game, actor).isEmpty()));
    }

    private static List<UUID> findOpponentAlliesOrRetainers(Game game, View seb) {
        UUID ctrlId = seb.controllerId();
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard()
                        .map(c -> c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the conditional {@code +1} strength bonus of {@code Sir Ralph Hamilton}
     * ({@code 201291}) in combat with a younger Camarilla vampire.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect ralphYoungerCamarillaStrength() {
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
                if (!CardRequirements.isVampire().test(game, opp)
                        || !CardRequirements.hasSect(Sect.CAMARILLA).test(game, opp)
                        || opp.integerValue(Attributes.CAPACITY, 0).value()
                                >= host.integerValue(Attributes.CAPACITY, 0).value()) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Sir Ralph Hamilton (+1 strength vs younger Camarilla)");
            }
        };
    }

    /**
     * Builds the polling vote ability of {@code Sundown} ({@code 201325}): once per referendum,
     * burn 1 blood for {@code +1} vote.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sundownPollingVote() {
        return VampireWave10AFactories.pollingBurnBloodForVote(
                "201325:polling_vote",
                "Sundown: Burn 1 Blood for +1 Vote (Once Per Referendum)",
                SUNDOWN_USED_REF,
                false);
    }

    /**
     * Builds the unlock-phase blood-transfer ability of {@code Tabitha Fisk} ({@code 201335}):
     * during your unlock phase, an archbishop you control can move 1 blood to Tabitha.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tabithaArchbishopBloodTransfer() {
        String actionId = "201335:unlock_archbishop_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Tabitha Fisk: Move 1 Blood from Controlled Archbishop to Tabitha")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(tab -> findControlledArchbishopsWithBlood(av.game(), tab))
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
                        && !findControlledArchbishopsWithBlood(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(tabitha -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(ab -> {
                            if (ab.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(ab, 1);
                                StandardGameActions.gainBloodCapped(tabitha, 1);
                                tabitha.markUsedThisTurn(actionId);
                            }
                        })));
    }

    private static List<UUID> findControlledArchbishopsWithBlood(Game game, View tabitha) {
        UUID ctrlId = tabitha.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(tabitha.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> !v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.ARCHBISHOP)
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-combat optional maneuver combat effect of {@code Tammy Walenski}
     * ({@code 201338}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder tammyOptionalManeuver() {
        return CombatEffectDefinition.builder("201338:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("201338:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the blood-stealing action of {@code Terrell Harding} ({@code 201356}): steal 1 blood
     * from a younger vampire as a +1 stealth directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder terrellStealBloodAction() {
        String actionId = "201356:steal_blood_younger";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Terrell Harding: Steal 1 Blood from a Younger Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(terrell ->
                                action.targetMinion().ifPresent(target -> {
                                    if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(target, 1);
                                        StandardGameActions.gainBloodCapped(terrell, 1);
                                    }
                                }))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(t -> findReadyYoungerVampires(av.game(), t))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findReadyYoungerVampires(game, actor).isEmpty()));
    }

    private static List<UUID> findReadyYoungerVampires(Game game, View ref) {
        int cap = ref.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(ref.id()))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .map(View::id)
                .toList();
    }
}
