package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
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
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 vampire special-text abilities introduced in Wave 11D.
 * <p>
 * Covers 20 Group 2 vampires:
 * <ul>
 *   <li>{@code 200465} Ferox, The Rock Lord (ADV) (opposing combatant cannot play [nec]/[tha] cards via {@link VampireLifecycleRules}; cannot diablerize &amp; MERGED +1 intercept on directed actions via {@link VampireActionRules}; Flight)</li>
 *   <li>{@code 200490} Gabrin ([chi] cards cost 1 fewer blood; +1 stealth D action lock an ally or younger vampire)</li>
 *   <li>{@code 200495} Gaspare Giovanni (master phase: burn 2 blood to move a vampire from ash heap to top of crypt)</li>
 *   <li>{@code 200501} Genevieve (+1 vote during each political action — via {@link VampireReferendumRules})</li>
 *   <li>{@code 200518} Gillespi Giovanni (Independent; +1 bleed vs Methuselah controlling a ready Camarilla vampire — via {@link VampireActionRules})</li>
 *   <li>{@code 200519} Gillian Krader (cannot perform political actions — via {@link VampireActionRules})</li>
 *   <li>{@code 200520} Giotto Verducci (another Methuselah's discard phase: discard 1 card and draw up; vampires burn 1 blood to block — via {@link VampireActionRules})</li>
 *   <li>{@code 200522} Gisela Harden, The Winnower (D action costing X blood to burn uncontrolled minion with X blood in prey's uncontrolled region, returning X blood to prey's pool)</li>
 *   <li>{@code 200528} Goratrix (ranged strike: steal 2 blood)</li>
 *   <li>{@code 200529} Goratrix (ADV) (D action burn a Tremere antitribu; MERGED once/action burn 1 blood for +1 bleed)</li>
 *   <li>{@code 200540} Greta Kircher (once/action burn 1 blood to reduce bleed by an ally or younger vampire by 1)</li>
 *   <li>{@code 200551} Gustav Mallenhous (D action remove a bishop's or archbishop's title)</li>
 *   <li>{@code 200557} Haakon Mortensen (unlock phase: move 1 blood to uncontrolled Gangrel/Gangrel antitribu; action: move 1 blood from blood bank to any unlocked vampire)</li>
 *   <li>{@code 200565} Hannibal (D action steal up to 2 blood from a Sabbat vampire)</li>
 *   <li>{@code 200566} Hannibal (ADV) (during any Methuselah's minion phase: burn 2 blood to unlock)</li>
 *   <li>{@code 200573} Harrod (unlock phase: look at a card in prey's uncontrolled region)</li>
 *   <li>{@code 200597} High Priest Angra Mainyu (prey -1 hand size while ready via {@link VampireLifecycleRules}; burn Edge on non-bleed action for +1 stealth)</li>
 *   <li>{@code 200610} Hugo (-1 intercept vs Lasombra and Tzimisce — via {@link VampireActionRules})</li>
 *   <li>{@code 200611} Huitzilopochtli (master phase: burn 1 pool for +1 master phase action)</li>
 *   <li>{@code 200620} Idalia, Prophet of Guadalajara (after successful equip action, may unlock during next discard phase)</li>
 * </ul>
 */
public final class VampireWave11DFactories {

    /** Serialized flag set on {@code Idalia} ({@code 200620}) after a successful equip action. */
    public static final String IDALIA_DISCARD_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("idaliaDiscardUnlockReady");

    /** Serialized UUID recording the last uncontrolled card peeked by {@code Harrod} ({@code 200573}). */
    public static final String HARROD_LAST_PEEKED = "harrodLastPeeked";

    private static final String GORATRIX_ADV_USED_ACTION = "goratrixAdvUsedAction";
    private static final String GRETA_USED_ACTION = "gretaUsedAction";

    private VampireWave11DFactories() {
    }

    /**
     * Builds the {@code +1} stealth directed locking action of {@code Gabrin} ({@code 200490}):
     * lock a ready unlocked ally or younger vampire controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder gabrinLockAllyOrYoungerAction() {
        String actionId = "200490:lock_ally_or_younger";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gabrin: Lock an Ally or Younger Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> target.set(Attributes.LOCKED, true))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View gabrin = av.subject().orElse(null);
                            if (gabrin == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> isGabrinLockTarget(av.game(), gabrin, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && game.views().anyMatch(v -> isGabrinLockTarget(game, subject, v))));
    }

    private static boolean isGabrinLockTarget(Game game, View gabrin, View candidate) {
        if (candidate == null || candidate.isContested() || candidate.id().equals(gabrin.id())
                || candidate.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || candidate.optionalBoolean(Attributes.LOCKED, false)) {
            return false;
        }
        if (gabrin.controllerId().equals(candidate.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        if (CardRequirements.isAlly().test(game, candidate)) {
            return true;
        }
        return CardRequirements.isVampire().test(game, candidate)
                && candidate.integerValue(Attributes.CAPACITY, 0).value()
                        < gabrin.integerValue(Attributes.CAPACITY, 0).value();
    }

    /**
     * Builds the master-phase crypt-return ability of {@code Gaspare Giovanni} ({@code 200495}):
     * burn 2 blood to move a vampire from controller's ash heap to the top of controller's crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder gaspareReturnVampireToCrypt() {
        return GameActionDefinitionBuilder.create("200495:crypt_return")
                .name("Gaspare Giovanni: Burn 2 Blood to Move Vampire from Ash Heap to Top of Crypt")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> {
                            View gaspare = av.provider().orElse(null);
                            if (gaspare == null) {
                                return List.of();
                            }
                            PlayerView ctrl = av.game().view().player(gaspare.controllerId());
                            if (ctrl == null) {
                                return List.of();
                            }
                            return ctrl.ashHeap().stream()
                                    .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || !subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.ashHeap().stream()
                            .anyMatch(c -> c.optionalCard().map(Card::isVampire).orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(gaspare -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (cardId == null || !game.hasView(cardId)
                            || gaspare.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    View vamp = game.getView(cardId);
                    PlayerView ctrl = game.view().player(gaspare.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    StandardGameActions.payBlood(gaspare, 2);
                    int minCryptIndex = ctrl.crypt().stream()
                            .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                            .min()
                            .orElse(0);
                    vamp.set(Attributes.INDEX, minCryptIndex - 1);
                    vamp.moveTo(Region.CRYPT);
                    ctrl.reconcile();
                }));
    }

    /**
     * Builds the out-of-turn discard-phase cycling ability of {@code Giotto Verducci}
     * ({@code 200520}): during another Methuselah's discard phase, discard 1 card from hand and
     * draw up afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder giottoOtherDiscardCycle() {
        String actionId = "200520:other_discard_cycle";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Giotto Verducci: Discard 1 Card During Another Methuselah's Discard Phase")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            View giotto = av.provider().orElse(null);
                            if (giotto == null) {
                                return List.of();
                            }
                            PlayerView ctrl = av.game().view().player(giotto.controllerId());
                            return ctrl == null ? List.of() : ctrl.hand().stream().map(View::id).toList();
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.DISCARD
                            || subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(giotto -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    PlayerView ctrl = game.view().player(giotto.controllerId());
                    if (cardId == null || !game.hasView(cardId) || ctrl == null) {
                        return;
                    }
                    View card = game.getView(cardId);
                    card.moveTo(Region.ASH_HEAP);
                    giotto.markUsedThisTurn(actionId);
                    ctrl.reconcile();
                    GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                }));
    }

    /**
     * Builds the directed uncontrolled-burning action of {@code Gisela Harden, The Winnower}
     * ({@code 200522}): burn an uncontrolled minion in prey's uncontrolled region costing X blood
     * (where X is the blood on that minion), returning X blood to prey's pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder giselaBurnUncontrolledAction() {
        String actionId = "200522:burn_uncontrolled";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gisela Harden: Burn an Uncontrolled Minion in Prey's Uncontrolled Region")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View gisela = action.actingMinion().orElse(null);
                            UUID targetId = action.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (gisela == null || targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            View target = game.getView(targetId);
                            if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED) {
                                return;
                            }
                            int x = target.optionalInteger(Attributes.BLOOD, 0);
                            if (gisela.optionalInteger(Attributes.BLOOD, 0) < x) {
                                return;
                            }
                            if (x > 0) {
                                StandardGameActions.payBlood(gisela, x);
                            }
                            PlayerView prey = game.view().player(target.controllerId());
                            if (prey != null && x > 0) {
                                prey.set(Attributes.POOL, prey.pool() + x);
                            }
                            target.set(Attributes.BLOOD, 0);
                            target.moveTo(Region.ASH_HEAP);
                            if (prey != null) {
                                prey.reconcile();
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> {
                            View gisela = av.subject().orElse(null);
                            if (gisela == null) {
                                return List.of();
                            }
                            return findGiselaUncontrolledTargets(av.game(), gisela);
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !findGiselaUncontrolledTargets(game, subject).isEmpty()));
    }

    private static List<UUID> findGiselaUncontrolledTargets(Game game, View gisela) {
        PlayerView ctrl = game.view().player(gisela.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted() || prey.id().equals(ctrl.id())) {
            return List.of();
        }
        int giselaBlood = gisela.optionalInteger(Attributes.BLOOD, 0);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) <= giselaBlood)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the innate ranged blood-stealing strike of {@code Goratrix} ({@code 200528}): steal
     * 2 blood as a ranged strike.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder goratrixRangedStealBloodEffect() {
        StrikeDefinition strike = StrikeDefinition.builder("200528:steal_blood", StrikeKind.SPECIAL)
                .allowedRanges(Set.of(CombatRange.CLOSE, CombatRange.LONG))
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    if (oppId == null || !game.hasView(oppId)) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    if (!CardRequirements.isVampire().test(game, opp)) {
                        return;
                    }
                    int stolen = Math.min(2, opp.optionalInteger(Attributes.BLOOD, 0));
                    if (stolen > 0) {
                        StandardGameActions.payBlood(opp, stolen);
                        StandardGameActions.gainBloodCapped(striker, stolen);
                    }
                })
                .build();
        return CombatEffectDefinition.builder("200528:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(strike);
    }

    /**
     * Builds the directed action of {@code Goratrix (ADV)} ({@code 200529}): burn a ready Tremere
     * antitribu controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder goratrixAdvBurnTremereAntiAction() {
        String actionId = "200529:burn_tremere_antitribu";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Goratrix (ADV): Burn a Tremere antitribu")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> StandardGameActions.burnPermanentToAshHeap(game, target))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !actor.controllerId().equals(
                                            v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(av.game(), v))
                                    .filter(v -> CardRequirements.hasClan("Tremere antitribu").test(av.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && !subject.controllerId().equals(
                                                v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && CardRequirements.isVampire().test(game, v)
                                        && CardRequirements.hasClan("Tremere antitribu").test(game, v))));
    }

    /**
     * Builds the {@code [MERGED]} once-per-action bleed boost of {@code Goratrix (ADV)}
     * ({@code 200529}): burn 1 blood for {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder goratrixAdvMergedBurnBleed() {
        return GameActionDefinitionBuilder.create("200529:merged_burn_bleed")
                .name("Goratrix (ADV) [MERGED]: Burn 1 Blood for +1 Bleed")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.MERGED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.actionKind() == ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && !action.id().toString().equals(
                                    provider.optionalString(GORATRIX_ADV_USED_ACTION).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(gor -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (gor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(gor, 1);
                                action.set(Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                gor.set(GORATRIX_ADV_USED_ACTION, action.id().toString());
                            }
                        })));
    }

    /**
     * Builds the once-per-action bleed reduction of {@code Greta Kircher} ({@code 200540}): if
     * Greta is ready and controller is being bled by an ally or younger vampire, burn 1 blood to
     * reduce the bleed amount by 1.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder gretaReduceBleed() {
        return GameActionDefinitionBuilder.create("200540:reduce_bleed")
                .name("Greta Kircher: Burn 1 Blood to Reduce Bleed by 1")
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
                            || action.actionKind() != ActionKind.BLEED
                            || action.bleedAmount() <= 0
                            || !provider.controllerId().equals(action.targetPlayerId().orElse(null))
                            || action.id().toString().equals(
                                    provider.optionalString(GRETA_USED_ACTION).orElse(null))) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    if (actor == null) {
                        return false;
                    }
                    return CardRequirements.isAlly().test(game, actor)
                            || (CardRequirements.isVampire().test(game, actor)
                                    && actor.integerValue(Attributes.CAPACITY, 0).value()
                                            < provider.integerValue(Attributes.CAPACITY, 0).value());
                })
                .evaluate((game, av) -> av.provider().ifPresent(greta -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (greta.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(greta, 1);
                                action.set(Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - 1);
                                greta.set(GRETA_USED_ACTION, action.id().toString());
                            }
                        })));
    }

    /**
     * Builds the directed title-removal action of {@code Gustav Mallenhous} ({@code 200551}):
     * remove a bishop's or archbishop's title.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder gustavRemoveTitleAction() {
        String actionId = "200551:remove_title";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gustav Mallenhous: Remove a Bishop's or Archbishop's Title")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> {
                                    target.set(Attributes.TITLE, "");
                                    target.set(Attributes.CITY, "");
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View gustav = av.subject().orElse(null);
                            if (gustav == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> isGustavTitleTarget(av.game(), gustav, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && game.views().anyMatch(v -> isGustavTitleTarget(game, subject, v))));
    }

    private static boolean isGustavTitleTarget(Game game, View gustav, View v) {
        if (v == null || v.isContested() || v.id().equals(gustav.id())
                || v.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || gustav.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                || !CardRequirements.isVampire().test(game, v)
                || v.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            return false;
        }
        Title title = v.enumValue(Attributes.TITLE, Title.class, null).value();
        return title == Title.BISHOP || title == Title.ARCHBISHOP;
    }

    /**
     * Builds the unlock-phase blood-transfer ability of {@code Haakon Mortensen} ({@code 200557}):
     * move 1 blood from Haakon to any Gangrel or Gangrel antitribu in controller's uncontrolled
     * region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder haakonUnlockMoveBlood() {
        return GameActionDefinitionBuilder.create("200557:unlock_move_blood")
                .name("Haakon Mortensen: Move 1 Blood to Uncontrolled Gangrel / Gangrel antitribu")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> {
                            View haakon = av.provider().orElse(null);
                            if (haakon == null) {
                                return List.of();
                            }
                            return findHaakonUncontrolledGangrel(av.game(), haakon.controllerId());
                        })
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && subject.id().equals(game.view().activePlayerId())
                        && !findHaakonUncontrolledGangrel(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(haakon -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || !game.hasView(targetId)
                            || haakon.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    View target = game.getView(targetId);
                    StandardGameActions.payBlood(haakon, 1);
                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 1);
                }));
    }

    private static List<UUID> findHaakonUncontrolledGangrel(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Gangrel").test(game, v)
                        || CardRequirements.hasClan("Gangrel antitribu").test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the undirected action of {@code Haakon Mortensen} ({@code 200557}): move 1 blood from
     * the blood bank to any unlocked vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder haakonGrantBloodUnlockedAction() {
        String actionId = "200557:grant_blood_unlocked";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Haakon Mortensen: Move 1 Blood from Blood Bank to an Unlocked Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(target -> StandardGameActions.gainBloodCapped(target, 1))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                .filter(v -> CardRequirements.isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && !v.optionalBoolean(Attributes.LOCKED, false)
                                        && CardRequirements.isVampire().test(game, v))));
    }

    /**
     * Builds the directed blood-stealing action of {@code Hannibal} ({@code 200565}): steal up to
     * 2 blood from a ready Sabbat vampire controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder hannibalStealBloodSabbatAction() {
        String actionId = "200565:steal_blood_sabbat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Hannibal: Steal up to 2 Blood from a Sabbat Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View hannibal = action.actingMinion().orElse(null);
                            View target = action.targetMinion().orElse(null);
                            if (hannibal == null || target == null || !target.isInPlay()) {
                                return;
                            }
                            int stolen = Math.min(2, target.optionalInteger(Attributes.BLOOD, 0));
                            if (stolen > 0) {
                                StandardGameActions.payBlood(target, stolen);
                                StandardGameActions.gainBloodCapped(hannibal, stolen);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View hannibal = av.subject().orElse(null);
                            if (hannibal == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !hannibal.controllerId().equals(
                                            v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(av.game(), v))
                                    .filter(v -> CardRequirements.hasSect(Sect.SABBAT).test(av.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && !subject.controllerId().equals(
                                                v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && CardRequirements.isVampire().test(game, v)
                                        && CardRequirements.hasSect(Sect.SABBAT).test(game, v))));
    }

    /**
     * Builds the minion-phase self-unlock ability of {@code Hannibal (ADV)} ({@code 200566}):
     * during any Methuselah's minion phase, burn 2 blood to unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder hannibalAdvBurnToUnlock() {
        return GameActionDefinitionBuilder.create("200566:burn_to_unlock")
                .name("Hannibal (ADV): Burn 2 Blood to Unlock")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MINION)
                .evaluate((game, av) -> av.provider().ifPresent(hannibal -> {
                    if (hannibal.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                        StandardGameActions.payBlood(hannibal, 2);
                        hannibal.set(Attributes.LOCKED, false);
                    }
                }));
    }

    /**
     * Builds the unlock-phase uncontrolled-peek ability of {@code Harrod} ({@code 200573}): during
     * controller's unlock phase, look at a card in prey's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder harrodPeekPreyUncontrolled() {
        String actionId = "200573:peek_prey_uncontrolled";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Harrod: Look at a Card in Prey's Uncontrolled Region")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> {
                            View harrod = av.provider().orElse(null);
                            if (harrod == null) {
                                return List.of();
                            }
                            return findPreyUncontrolledCards(av.game(), harrod.controllerId());
                        })
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && subject.id().equals(game.view().activePlayerId())
                        && !findPreyUncontrolledCards(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(harrod -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || !game.hasView(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    harrod.set(HARROD_LAST_PEEKED, target.id());
                    harrod.markUsedThisTurn(actionId);
                    String cardName = target.optionalCard().map(Card::name).orElse(target.id().toString());
                    game.view().recordActionStatusLog(
                            harrod.controllerId(),
                            harrod.id(),
                            "harrod_peek_uncontrolled",
                            "Harrod: looked at prey's uncontrolled card",
                            cardName);
                }));
    }

    private static List<UUID> findPreyUncontrolledCards(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted() || prey.id().equals(ctrlId)) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the Edge-burning stealth ability of {@code High Priest Angra Mainyu} ({@code 200597}):
     * during a non-bleed action, burn The Edge to get {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder angraBurnEdgeForStealth() {
        return GameActionDefinitionBuilder.create("200597:burn_edge_stealth")
                .name("High Priest Angra Mainyu: Burn The Edge for +1 Stealth")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !provider.controllerId().equals(
                                    game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.actionKind() != ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && action.intercept() >= action.stealth();
                })
                .evaluate((game, av) -> av.provider().ifPresent(angra -> game.view().currentAction()
                        .ifPresent(action -> {
                            game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                        })));
    }

    /**
     * Builds the master-phase extra-master-action ability of {@code Huitzilopochtli}
     * ({@code 200611}): if ready during controller's master phase, burn 1 pool to gain {@code +1}
     * master phase action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder huitzilopochtliBurnPoolMasterAction() {
        return GameActionDefinitionBuilder.create("200611:burn_pool_master_action")
                .name("Huitzilopochtli: Burn 1 Pool for +1 Master Phase Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || !subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.pool() >= 1;
                })
                .evaluate((game, av) -> av.provider().ifPresent(huitz -> {
                    PlayerView ctrl = game.view().player(huitz.controllerId());
                    if (ctrl != null && ctrl.pool() >= 1) {
                        StandardGameActions.payPool(game, ctrl, 1);
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() + 1);
                    }
                }));
    }

    /**
     * Builds the discard-phase self-unlock ability of {@code Idalia, Prophet of Guadalajara}
     * ({@code 200620}): if Idalia performed a successful equip action this turn, she may unlock
     * during controller's next discard phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder idaliaDiscardUnlock() {
        return GameActionDefinitionBuilder.create("200620:discard_unlock")
                .name("Idalia: Unlock in Discard Phase After Successful Equip Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(IDALIA_DISCARD_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && subject.id().equals(game.view().activePlayerId()))
                .evaluate((game, av) -> av.provider().ifPresent(idalia -> {
                    idalia.set(Attributes.LOCKED, false);
                    idalia.set(IDALIA_DISCARD_UNLOCK_READY, (String) null);
                }));
    }
}
