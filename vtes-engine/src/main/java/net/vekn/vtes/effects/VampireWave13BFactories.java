package net.vekn.vtes.effects;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Factory methods for Wave 13B Group 4 crypt vampire abilities (29 special-text vampires).
 * <ul>
 *   <li>{@code 200250} Caroline Bishops (cannot block non-Camarilla vampires — via
 *       {@link VampireActionRules})</li>
 *   <li>{@code 200259} Céleste Lamontagne (S:CE vs werewolf; +1 intercept vs Camarilla whose
 *       controller controls a Gehenna card — via {@link VampireActionRules})</li>
 *   <li>{@code 200269} Chaundice (twice each combat prevent 2 non-aggravated damage from opposing
 *       minion's strikes)</li>
 *   <li>{@code 200288} Conrad Adoula (while Conrad is acting, reaction cards cost younger vampires
 *       +1 blood)</li>
 *   <li>{@code 200292} Count Germaine (opposing minions cannot use weapons; D enter combat with
 *       Toreador controlled by another Methuselah)</li>
 *   <li>{@code 200293} Count Germaine (ADV) (+2 bleed vs Methuselah controlling titled
 *       non-Independent/non-Anarch vampire — via {@link VampireActionRules}; {@code [MERGED]}
 *       Anarch + 1 optional press each combat)</li>
 *   <li>{@code 200305} Cybele (if unlocked at start of master phase, +1 master phase action; D
 *       bleed +2 costing 1 blood)</li>
 *   <li>{@code 200307} Cyscek (ready after Gehenna event played: gain Edge and caster burns 1
 *       pool — via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200308} Daliah (gain 1 blood after entering combat)</li>
 *   <li>{@code 200325} Darvag, The Butcher of Rus (D burn a location)</li>
 *   <li>{@code 200347} Dirk (titled vampires get +1 intercept attempting to block Dirk — via
 *       {@link VampireActionRules})</li>
 *   <li>{@code 200350} Dmitri Borodin (once per combat burn 1 blood to prevent all strike damage;
 *       during action burn 1 blood for +1 stealth)</li>
 *   <li>{@code 200359} Dominique Santo Paulo (+1 strength vs Nosferatu or Nosferatu antitribu —
 *       via {@link VampireCombatRules})</li>
 *   <li>{@code 200363} Don Michael Antonio Giovanni (cannot strike: combat ends or press to end
 *       combat; +1 strength on combat rounds after the first — via {@link VampireCombatRules})</li>
 *   <li>{@code 200372} Doyle Fincher (discard phase: if any of prey's ready vampires are below
 *       capacity, add 1 blood to one of them and 1 blood to Doyle)</li>
 *   <li>{@code 200377} Dr. John Dee (Ventrue opposing John cannot strike: combat ends; during
 *       polling discard a {@code [tha]} card for +2 votes)</li>
 *   <li>{@code 200390} Drusilla Euphemia (D action costing 2 blood: take control of a ready
 *       Ventrue until end of turn)</li>
 *   <li>{@code 200399} Echo (+1 strength vs Red List minion — via {@link VampireCombatRules})</li>
 *   <li>{@code 200409} Elihu (+2 damage with melee weapons and melee weapon strikes cannot be
 *       dodged — via {@link VampireCombatRules})</li>
 *   <li>{@code 200441} Eugene (once per combat strike: dodge)</li>
 *   <li>{@code 200443} Eurayle Gelasia Mylonas (unlock a minion as an action; +2 stealth if you
 *       control that minion — via {@link VampireActionRules})</li>
 *   <li>{@code 200452} Fabrizia Contreraz (-2 votes while prey controls no ready Camarilla
 *       vampires — via {@link VampireReferendumRules})</li>
 *   <li>{@code 200455} Fakir al Sidi (polling before votes/ballots cast: burn 3 blood to fail the
 *       referendum; 1 optional press each combat)</li>
 *   <li>{@code 200458} Father Juan Carlos (during bleed action burn 1 blood for -1 bleed and +1
 *       stealth)</li>
 *   <li>{@code 200475} Francis Milliner (+1 strength vs Toreador or Toreador antitribu — via
 *       {@link VampireCombatRules})</li>
 *   <li>{@code 200485} Frondator (rescuing a vampire from torpor costs 1 fewer blood — via
 *       {@link VampireLifecycleRules})</li>
 *   <li>{@code 200493} Ganhuru (prevent 1 non-aggravated damage each combat; if Ubende is ready,
 *       gain 1 pool whenever Ganhuru successfully bleeds prey — via {@link VampireActionRules})</li>
 *   <li>{@code 200505} Gentha Shale (+1 bleed vs Methuselah controlling a ready Ministry — via
 *       {@link VampireActionRules})</li>
 *   <li>{@code 200535} Gravitnir (polling: burn 1 blood to force acting vampire to abstain)</li>
 * </ul>
 */
public final class VampireWave13BFactories {

    /** Action definition ID for Cybele's ({@code 200305}) 1-blood {@code +2} bleed action. */
    public static final String CYBELE_BLEED_ACTION = "200305:bleed";

    /** Action definition ID for Eurayle Gelasia Mylonas's ({@code 200443}) unlock-minion action. */
    public static final String EURAYLE_UNLOCK_ACTION = "200443:unlock_minion";

    /** Referendum flag tracking Gravitnir's ({@code 200535}) once-per-referendum abstain use. */
    public static final String GRAVITNIR_USED_IN_REF = "gravitnirUsedInRef";

    private VampireWave13BFactories() {
    }

    /**
     * Builds the innate combat effect of {@code Céleste Lamontagne} ({@code 200259}): she can
     * strike: combat ends in combat with a werewolf.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder celesteLamontagneCombatEffect() {
        return CombatEffectDefinition.builder("200259:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("200259:werewolf_sce", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId != null && game.hasView(oppId) && isWerewolf(game.getView(oppId))) {
                                combat.enterEndOfCombat();
                            }
                        })
                        .build())
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (striker == null
                            || !Objects.equals(striker.id(), effect.subjectId().orElse(null))
                            || !"200259:werewolf_sce".equals(candidate.strikeDefinitionId())) {
                        return Optional.empty();
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    if (oppId == null || !game.hasView(oppId) || !isWerewolf(game.getView(oppId))) {
                        return Optional.of("Céleste Lamontagne can only strike: combat ends against a werewolf");
                    }
                    return Optional.empty();
                });
    }

    private static boolean isWerewolf(View view) {
        if (view == null) {
            return false;
        }
        Card card = view.optionalCard().orElse(null);
        if (card == null) {
            return false;
        }
        String sub = card.get(Card.SUBTYPE);
        if (sub != null && sub.toLowerCase(Locale.ROOT).contains("werewolf")) {
            return true;
        }
        String name = card.name();
        return name != null && name.toLowerCase(Locale.ROOT).contains("werewolf");
    }

    /**
     * Builds the innate combat damage prevention of {@code Chaundice} ({@code 200269}): twice each
     * combat, prevent 2 non-aggravated damage from the opposing minion's strikes.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder chaundiceCombatEffect() {
        return CombatEffectDefinition.builder("200269:combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder("200269:prevent_1")
                        .amount(2)
                        .allowedTypes(DamageType.NORMAL)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build())
                .preventionSpec(DamagePreventionSpec.builder("200269:prevent_2")
                        .amount(2)
                        .allowedTypes(DamageType.NORMAL)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the cost modifier of {@code Conrad Adoula} ({@code 200288}): while Conrad is acting,
     * reaction cards cost younger vampires 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier conradAdoulaReactionCostModifier() {
        return ctx -> {
            if (ctx.game() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean isReaction = ctx.actionType() == GameActionType.REACTION
                    || (ctx.card() != null && "Reaction".equalsIgnoreCase(ctx.card().get(Card.TYPE)));
            if (!isReaction || !isVampire().test(ctx.game(), ctx.payingMinion())) {
                return CostModifier.CostDelta.ZERO;
            }
            ActionView action = ctx.game().view().currentAction().orElse(null);
            if (action == null) {
                return CostModifier.CostDelta.ZERO;
            }
            View actor = action.actingMinion().orElse(null);
            if (actor == null
                    || actor.isContested()
                    || !"200288".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
            int payerCap = ctx.payingMinion().integerValue(Attributes.CAPACITY, 0).value();
            return payerCap < actorCap ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the innate combat effect of {@code Count Germaine} ({@code 200292}): minions opposing
     * Germaine in combat cannot use weapons.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder countGermaineCombatEffect() {
        return CombatEffectDefinition.builder("200292:combat")
                .duration(CombatEffectDuration.COMBAT)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (striker == null || candidate.kind() != StrikeKind.WEAPON_STRIKE) {
                        return Optional.empty();
                    }
                    UUID germaineId = effect.subjectId().orElse(null);
                    if (germaineId != null && !germaineId.equals(striker.id())) {
                        return Optional.of("Minions opposing Count Germaine cannot use weapons");
                    }
                    return Optional.empty();
                });
    }

    /**
     * Builds the directed combat action of {@code Count Germaine} ({@code 200292}): enter combat
     * with any ready Toreador controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder countGermaineEnterCombatToreador() {
        return GameActionDefinitionBuilder.create("200292:enter_combat_toreador")
                .name("Count Germaine: Enter Combat with Another Methuselah's Toreador")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(g -> findOtherPlayersReadyByClan(av.game(), g.controllerId(), "Toreador"))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findOtherPlayersReadyByClan(game, subject.controllerId(), "Toreador").isEmpty()));
    }

    private static List<UUID> findOtherPlayersReadyByClan(Game game, UUID controllerId, String clan) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !Objects.equals(controllerId, v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.hasClan(clan).test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@code [MERGED]} sect override of {@code Count Germaine (ADV)} ({@code 200293}):
     * while merged, Germaine is an Anarch instead of Independent.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect countGermaineAdvMergedSect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.SECT;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View view, Value<String> value) {
                if (view != null
                        && !view.isContested()
                        && "200293".equals(view.optionalString(Attributes.CARD_ID).orElse(null))
                        && view.optionalBoolean(Attributes.MERGED, false)) {
                    return value.alter(Sect.ANARCH.name(), "Count Germaine (ADV) [MERGED]: Anarch");
                }
                return value;
            }
        };
    }

    /**
     * Builds the {@code [MERGED]} combat press of {@code Count Germaine (ADV)} ({@code 200293}):
     * while merged, Germaine gets 1 optional press each combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder countGermaineAdvPressCombatEffect() {
        return CombatEffectDefinition.builder("200293:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200293:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> minion != null
                                && !minion.isContested()
                                && minion.optionalBoolean(Attributes.MERGED, false))
                        .build());
    }

    /**
     * Builds the master-phase trigger of {@code Cybele} ({@code 200305}): if Cybele is ready and
     * unlocked at the start of her controller's master phase, controller gets {@code +1} master
     * phase action.
     *
     * @return configured {@link TriggerDefinition}
     */
    public static TriggerDefinition cybeleExtraMasterActionTrigger() {
        return TriggerDefinitionBuilder.create("200305:master_action")
                .onPhaseBegin(Phase.MASTER)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(cybele -> {
                    if (cybele.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || cybele.isContested()
                            || cybele.optionalBoolean(Attributes.LOCKED, false)
                            || !cybele.controllerId().equals(
                                    game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(cybele.controllerId());
                    if (ctrl != null) {
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.optionalInteger(Attributes.MASTER_ACTIONS, 1) + 1);
                    }
                }))
                .build();
    }

    /**
     * Builds the innate bleed action of {@code Cybele} ({@code 200305}): bleed with {@code +2}
     * bleed as a directed action costing 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder cybeleBleedAction() {
        return GameActionDefinitionBuilder.create(CYBELE_BLEED_ACTION)
                .name("Cybele: Bleed with +2 Bleed (Cost 1 Blood)")
                .action(ActionDefinition.builder(CYBELE_BLEED_ACTION)
                        .bleed()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().ifPresent(cybele -> {
                                if (cybele.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(cybele, 1);
                                }
                            });
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isContested()));
    }

    /**
     * Builds the innate combat effect of {@code Daliah} ({@code 200308}): after Daliah enters
     * combat, she gains 1 blood from the blood bank (capped at capacity).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder daliahCombatEffect() {
        return CombatEffectDefinition.builder("200308:combat")
                .duration(CombatEffectDuration.COMBAT)
                .onAttach((game, combat, effect) -> effect.subject()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(daliah -> StandardGameActions.gainBloodCapped(daliah, 1)));
    }

    /**
     * Builds the directed burn-location action of {@code Darvag, The Butcher of Rus}
     * ({@code 200325}): burn a location in play.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder darvagBurnLocationAction() {
        return GameActionDefinitionBuilder.create("200325:burn_location")
                .name("Darvag, The Butcher of Rus: Burn a Location")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(loc -> {
                                    loc.burn();
                                    game.reconcile();
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findInPlayLocations(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findInPlayLocations(game).isEmpty()));
    }

    private static List<UUID> findInPlayLocations(Game game) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-combat strike-damage prevention of {@code Dmitri Borodin}
     * ({@code 200350}): burn 1 blood to prevent all damage from an opposing minion's strike.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder dmitriBorodinCombatEffect() {
        return CombatEffectDefinition.builder("200350:combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder("200350:prevent_all")
                        .amount(99)
                        .bloodCost(1)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the combat restrictions of {@code Don Michael Antonio Giovanni} ({@code 200363}):
     * Michael cannot strike: combat ends or press to end combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder donMichaelCombatEffect() {
        return CombatEffectDefinition.builder("200363:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressToEndForbidden(true)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (striker == null || candidate.kind() != StrikeKind.COMBAT_ENDS) {
                        return Optional.empty();
                    }
                    UUID michaelId = effect.subjectId().orElse(null);
                    if (michaelId != null && michaelId.equals(striker.id())) {
                        return Optional.of("Don Michael Antonio Giovanni cannot strike: combat ends");
                    }
                    return Optional.empty();
                });
    }

    /**
     * Builds the discard-phase blood-addition action of {@code Doyle Fincher} ({@code 200372}):
     * if any of your prey's ready vampires are not at full capacity, move 1 blood from the blood
     * bank to one of those vampires and 1 blood from the blood bank to Doyle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder doyleFincherDiscardAction() {
        String actionId = "200372:discard_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Doyle Fincher: Add 1 Blood to Damaged Prey Vampire and Doyle")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(doyle -> findPreyDamagedReadyVampires(av.game(), doyle.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(CardRequirements.isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject instanceof PlayerView pv
                        && pv.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && !findPreyDamagedReadyVampires(game, pv.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(doyle -> {
                    View target = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (target == null || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                        return;
                    }
                    doyle.markUsedThisTurn(actionId);
                    StandardGameActions.gainBloodCapped(target, 1);
                    StandardGameActions.gainBloodCapped(doyle, 1);
                }));
    }

    private static List<UUID> findPreyDamagedReadyVampires(Game game, UUID controllerId) {
        PlayerView ctrl = controllerId != null ? game.view().player(controllerId) : null;
        if (ctrl == null || ctrl.preyId() == null) {
            return List.of();
        }
        UUID preyId = ctrl.preyId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) < v.integerValue(Attributes.CAPACITY, 0).value())
                .map(View::id)
                .toList();
    }

    /**
     * Builds the anti-Ventrue S:CE combat effect of {@code Dr. John Dee} ({@code 200377}):
     * Ventrue in combat with John cannot strike: combat ends.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder drJohnDeeCombatEffect() {
        return CombatEffectDefinition.builder("200377:combat")
                .duration(CombatEffectDuration.COMBAT)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (striker == null || candidate.kind() != StrikeKind.COMBAT_ENDS) {
                        return Optional.empty();
                    }
                    UUID johnId = effect.subjectId().orElse(null);
                    if (johnId != null
                            && !johnId.equals(striker.id())
                            && CardRequirements.hasClan("Ventrue").test(game, striker)) {
                        return Optional.of("Ventrue in combat with Dr. John Dee cannot strike: combat ends");
                    }
                    return Optional.empty();
                });
    }

    /**
     * Builds the polling-step vote ability of {@code Dr. John Dee} ({@code 200377}): discard a
     * card requiring Blood Sorcery {@code [tha]} from hand to get {@code +2} votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder drJohnDeeDiscardThaForVotes() {
        return GameActionDefinitionBuilder.create("200377:discard_tha_votes")
                .name("Dr. John Dee: Discard [tha] Card for +2 Votes")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.subject()
                                .map(john -> findHandCardsRequiringDiscipline(
                                        av.game(), john.controllerId(), Disciplines.BLOOD_SORCERY))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && game.view().currentReferendum()
                                        .filter(r -> r.state() == ReferendumState.POLLING)
                                        .isPresent()
                                && !findHandCardsRequiringDiscipline(
                                        game, subject.controllerId(), Disciplines.BLOOD_SORCERY).isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(john -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    CardView card = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, CardView.class))
                            .orElse(null);
                    if (ref == null || card == null || card.region() != Region.HAND) {
                        return;
                    }
                    card.moveTo(Region.ASH_HEAP);
                    ref.addMinionBonusVotes(john.id(), 2);
                    game.reconcile();
                }));
    }

    private static List<UUID> findHandCardsRequiringDiscipline(Game game, UUID controllerId, String disciplineKey) {
        if (controllerId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(controllerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> {
                            String req = card.get(disciplineKey);
                            return req != null && !req.isBlank();
                        })
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    /**
     * Builds the directed Ventrue-theft action of {@code Drusilla Euphemia} ({@code 200390}):
     * take control of a ready Ventrue until the end of the turn as a directed action costing 2
     * blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder drusillaStealVentrueAction() {
        return GameActionDefinitionBuilder.create("200390:steal_ventrue")
                .name("Drusilla Euphemia: Take Control of Ready Ventrue Until End of Turn (2 Blood)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View drusilla = action.actingMinion().orElse(null);
                            View target = action.targetMinion().orElse(null);
                            if (drusilla == null || target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                                return;
                            }
                            if (drusilla.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                StandardGameActions.payBlood(drusilla, 2);
                            }
                            UUID newCtrl = drusilla.controllerId();
                            UUID oldCtrl = target.controllerId();
                            if (newCtrl != null && !newCtrl.equals(oldCtrl)) {
                                if (target.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).isEmpty()
                                        && oldCtrl != null) {
                                    target.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, oldCtrl);
                                }
                                target.set(Attributes.CONTROLLER, newCtrl);
                                game.reconcile();
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(d -> findOtherPlayersReadyByClan(av.game(), d.controllerId(), "Ventrue"))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        canPayBlood(2),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findOtherPlayersReadyByClan(game, subject.controllerId(), "Ventrue").isEmpty()));
    }

    /**
     * Builds the once-per-combat dodge strike of {@code Eugene} ({@code 200441}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder eugeneDodgeAction() {
        String actionId = "200441:dodge";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Eugene: Strike: Dodge (Once per Combat)")
                .combat(CombatEffectDefinition.builder("200441:dodge_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200441:dodge_strike", StrikeKind.DODGE)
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
                .evaluate((game, av) -> av.subject().ifPresent(e -> e.markUsedInCombat(actionId)));
    }

    /**
     * Builds the unlock-minion action of {@code Eurayle Gelasia Mylonas} ({@code 200443}): unlock
     * a ready locked minion as an action (gets {@code +2} stealth via {@link VampireActionRules}
     * if controlled by Eurayle's controller).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder eurayleUnlockMinionAction() {
        return GameActionDefinitionBuilder.create(EURAYLE_UNLOCK_ACTION)
                .name("Eurayle Gelasia Mylonas: Unlock a Minion (+2 Stealth if Yours)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .ifPresent(v -> v.set(Attributes.LOCKED, false))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyLockedMinions(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findReadyLockedMinions(game).isEmpty()));
    }

    private static List<UUID> findReadyLockedMinions(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the polling-step fail ability of {@code Fakir al Sidi} ({@code 200455}): burn 3 blood
     * during the polling step of a political action before votes and ballots are cast to have the
     * referendum fail.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fakirAlSidiFailReferendum() {
        return GameActionDefinitionBuilder.create("200455:fail_referendum")
                .name("Fakir al Sidi: Burn 3 Blood Before Votes/Ballots to Fail Referendum")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(3),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            return ref != null
                                    && ref.state() == ReferendumState.POLLING
                                    && !ref.isBloodHunt()
                                    && ref.castVotesFor() == 0
                                    && ref.castVotesAgainst() == 0
                                    && ref.ballotsFor() == 0
                                    && ref.ballotsAgainst() == 0;
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(fakir -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POLLING
                            || ref.castVotesFor() != 0
                            || ref.castVotesAgainst() != 0
                            || ref.ballotsFor() != 0
                            || ref.ballotsAgainst() != 0
                            || fakir.optionalInteger(Attributes.BLOOD, 0) < 3) {
                        return;
                    }
                    StandardGameActions.payBlood(fakir, 3);
                    ref.failFromEffect();
                }));
    }

    /**
     * Builds the once-per-combat optional press of {@code Fakir al Sidi} ({@code 200455}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder fakirAlSidiCombatEffect() {
        return CombatEffectDefinition.builder("200455:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200455:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the bleed-trade modifier of {@code Father Juan Carlos} ({@code 200458}): during a
     * bleed action he is performing, burn 1 blood to get {@code -1} bleed and {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fatherJuanCarlosBleedStealth() {
        String actionId = "200458:bleed_for_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Father Juan Carlos: Burn 1 Blood for -1 Bleed and +1 Stealth")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        canGainStealth(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            return action != null
                                    && action.definition().actionKind() == ActionKind.BLEED
                                    && subject.id().equals(action.actingMinionId())
                                    && !action.optionalBoolean(actionId, false);
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(juan -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || juan.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(juan, 1);
                    action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - 1);
                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    action.set(actionId, true);
                }));
    }

    /**
     * Builds the innate once-per-combat damage prevention of {@code Ganhuru} ({@code 200493}):
     * prevent 1 non-aggravated damage each combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder ganhuruCombatEffect() {
        return CombatEffectDefinition.builder("200493:combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder("200493:prevent")
                        .amount(1)
                        .allowedTypes(DamageType.NORMAL)
                        .allowedSources(
                                DamageSourceKind.MINION,
                                DamageSourceKind.RETAINER,
                                DamageSourceKind.CARD)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the polling-step abstain ability of {@code Gravitnir} ({@code 200535}): during the
     * polling step of a political action, burn 1 blood to force the acting vampire to abstain.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder gravitnirForceAbstain() {
        return GameActionDefinitionBuilder.create("200535:force_abstain")
                .name("Gravitnir: Burn 1 Blood to Force Acting Vampire to Abstain")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null
                                    || ref.state() != ReferendumState.POLLING
                                    || ref.isBloodHunt()
                                    || ref.optionalBoolean(GRAVITNIR_USED_IN_REF, false)) {
                                return false;
                            }
                            return ref.callingMinion()
                                    .filter(m -> isVampire().test(game, m))
                                    .filter(m -> !ref.isMinionAbstaining(m.id()))
                                    .isPresent();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(gravitnir -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || gravitnir.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    ref.callingMinion().ifPresent(acting -> {
                        StandardGameActions.payBlood(gravitnir, 1);
                        ref.set(GRAVITNIR_USED_IN_REF, true);
                        ref.cancelMinionVotesAndAbstain(acting.id(), "Forced to abstain by Gravitnir");
                    });
                }));
    }
}
