package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 Part 2 vampire special-text abilities introduced in Wave 12B.
 * <p>
 * Covers 33 Group 2 Part 2 vampires:
 * <ul>
 *   <li>{@code 201017} Muaziz, Archon of Ulugh Beg (no Blood Hunt via {@link VampireLifecycleRules}; +1 stealth)</li>
 *   <li>{@code 201067} Nu, The Pillar (minion phase burn 1 blood to unlock; cannot use [cel] cards via {@link VampireLifecycleRules})</li>
 *   <li>{@code 201079} Omaya (prevent 1 damage each combat)</li>
 *   <li>{@code 201114} Peter Blaine (+1 bleed vs controller of ready Ventrue via {@link VampireActionRules})</li>
 *   <li>{@code 201117} Petru Sipos (D action: steal 1 blood from a vampire in torpor)</li>
 *   <li>{@code 201139} Queen Anne (+1 additional bleed vs controller of ready Tremere via {@link VampireActionRules})</li>
 *   <li>{@code 201149} Radeyah (D action: enter combat with any Ministry controlled by another Methuselah)</li>
 *   <li>{@code 201153} Raful al-Zarqa (once/action burn 1 blood for +1 stealth)</li>
 *   <li>{@code 201159} Ramona (ADV) (unlock phase move 1 blood to ready controlled Gangrel; [MERGED] master phase move 1 blood to pool)</li>
 *   <li>{@code 201162} Ranjan Rishi, Camarilla Scholar (+1 bleed vs controller of ready Brujah via {@link VampireActionRules})</li>
 *   <li>{@code 201171} Rebekka, Chantry Elder of Munich (+1 stealth; +1 bleed vs controller of ready Malkavian via {@link VampireActionRules})</li>
 *   <li>{@code 201186} Richard Tauber, Ayelea's Puppet (-1 intercept vs Lasombra and Tzimisce via {@link VampireActionRules})</li>
 *   <li>{@code 201208} Royce (-1 stealth when bleeding via {@link VampireActionRules})</li>
 *   <li>{@code 201225} Salinger (D action: enter combat with a Lasombra or Tzimisce)</li>
 *   <li>{@code 201228} Samantha (aggravated hand strikes; +1 intercept vs Lasombra via {@link VampireActionRules})</li>
 *   <li>{@code 201229} Samat Ramal-Ra, Archon (no Blood Hunt via {@link VampireLifecycleRules})</li>
 *   <li>{@code 201240} Sargon (controller gains the Edge after successful action via {@link VampireActionRules})</li>
 *   <li>{@code 201242} Sarrasine (master phase burn the Edge for +1 master phase action)</li>
 *   <li>{@code 201260} Sela (ADV) (+1 stealth during actions directed at controller of a ready bishop via {@link VampireActionRules})</li>
 *   <li>{@code 201286} Sigrid Bekker (+1 bleed vs controller of ready Nosferatu via {@link VampireActionRules})</li>
 *   <li>{@code 201288} Silvia Giovanni (1 optional press each combat)</li>
 *   <li>{@code 201319} Stravinsky (+1 additional bleed vs controller of a younger ready Tzimisce via {@link VampireActionRules})</li>
 *   <li>{@code 201322} Suhailah (+1 stealth on each action if prey controls a ready prince or justicar via {@link VampireActionRules})</li>
 *   <li>{@code 201337} Talley, The Hound (+1 intercept during actions directed at another controlled minion via {@link VampireActionRules})</li>
 *   <li>{@code 201362} Theo Bell (D action enter combat with any ready minion; no Blood Hunt while controlling a ready prince or justicar via {@link VampireLifecycleRules})</li>
 *   <li>{@code 201400} Ublo-Satha (prevent 1 damage each combat; Brujah get +1 bleed vs controller via {@link VampireActionRules}; Flight)</li>
 *   <li>{@code 201420} Vaclav Petalengro (+1 intercept vs Gangrel via {@link VampireActionRules})</li>
 *   <li>{@code 201427} Vasantasena (+1 stealth bleeding a Methuselah controlling no ready titled vampire via {@link VampireActionRules})</li>
 *   <li>{@code 201428} Vasilis, The Traitor of Don Cruez (while ready, all Giovanni get +1 bleed vs controller of a ready Brujah via {@link VampireActionRules})</li>
 *   <li>{@code 201443} Victoria (master phase burn the Edge to gain 2 pool)</li>
 *   <li>{@code 201444} Victoria Ash (+1 stealth D action to lock a younger ready vampire)</li>
 *   <li>{@code 201458} Volker, The Puppet Prince (cannot attempt to block primogen via {@link VampireActionRules})</li>
 *   <li>{@code 201509} Zöe (does not get +1 stealth when hunting via {@link VampireActionRules})</li>
 * </ul>
 */
public final class VampireWave12BFactories {

    private VampireWave12BFactories() {
    }

    /**
     * Builds the minion-phase unlock ability of {@code Nu, The Pillar} ({@code 201067}): during
     * controller's minion phase, burn 1 blood to unlock Nu.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder nuMinionPhaseUnlock() {
        return GameActionDefinitionBuilder.create("201067:minion_phase_unlock")
                .name("Nu, The Pillar: Burn 1 Blood to Unlock")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MINION
                        && isActivePlayer().test(game, subject)
                        && game.view().currentAction().isEmpty()
                        && game.view().currentCombat().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(nu -> {
                    if (nu.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(nu, 1);
                        nu.set(Attributes.LOCKED, false);
                    }
                }));
    }

    /**
     * Builds a once-per-combat prevent-1-damage innate combat effect (used by {@code Omaya}
     * {@code 201079} and {@code Ublo-Satha} {@code 201400}).
     *
     * @param cardId KRCG vampire card ID
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder preventOneDamageEachCombat(String cardId) {
        return CombatEffectDefinition.builder(cardId + ":combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder(cardId + ":prevent")
                        .amount(1)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(
                                DamageSourceKind.MINION,
                                DamageSourceKind.RETAINER,
                                DamageSourceKind.CARD)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the directed action of {@code Petru Sipos} ({@code 201117}): steal 1 blood from a
     * vampire in torpor.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder petruStealTorporBlood() {
        return GameActionDefinitionBuilder.create("201117:steal_torpor_blood")
                .name("Petru Sipos: Steal 1 Blood from a Vampire in Torpor (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View petru = action.actingMinion().orElse(null);
                            View target = action.targetMinion().orElse(null);
                            if (petru == null || target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                                    || target.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(target, 1);
                            StandardGameActions.gainBloodCapped(petru, 1);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.TORPOR)
                        .candidates(av -> findTorporVampiresWithBlood(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findTorporVampiresWithBlood(game).isEmpty()));
    }

    private static List<UUID> findTorporVampiresWithBlood(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                .filter(v -> !v.isContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the unlock-phase ability of {@code Ramona (ADV)} ({@code 201159}): move 1 blood from
     * Ramona to any ready Gangrel controlled by her controller.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ramonaAdvUnlockMoveBlood() {
        String actionId = "201159:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ramona (ADV): Move 1 Blood to a Ready Controlled Gangrel")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(r -> findOtherReadyControlledGangrel(av.game(), r))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !findOtherReadyControlledGangrel(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(ramona -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (ramona.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(ramona, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            ramona.markUsedThisTurn(actionId);
                        })));
    }

    private static List<UUID> findOtherReadyControlledGangrel(Game game, View ramona) {
        UUID ctrlId = ramona.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(ramona.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Gangrel").test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@code [MERGED]} master-phase ability of {@code Ramona (ADV)} ({@code 201159}):
     * move 1 blood from Ramona to controller's pool during controller's master phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ramonaAdvMergedMasterBloodToPool() {
        String actionId = "201159:merged_master_blood_to_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ramona (ADV) [MERGED]: Move 1 Blood to Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(ramona -> {
                    PlayerView ctrl = game.view().player(ramona.controllerId());
                    if (ctrl != null && ramona.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(ramona, 1);
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                        ramona.markUsedThisTurn(actionId);
                    }
                }));
    }

    /**
     * Builds the master-phase Edge-burning ability of {@code Sarrasine} ({@code 201242}): if
     * Sarrasine is ready during controller's master phase, burn the Edge for {@code +1} master
     * phase action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sarrasineBurnEdgeMasterAction() {
        return GameActionDefinitionBuilder.create("201242:burn_edge_master_action")
                .name("Sarrasine: Burn the Edge for +1 Master Phase Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && isActivePlayer().test(game, subject)
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(sarrasine -> {
                    PlayerView ctrl = game.view().player(sarrasine.controllerId());
                    if (ctrl != null
                            && ctrl.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.optionalInteger(Attributes.MASTER_ACTIONS, 0) + 1);
                    }
                }));
    }

    /**
     * Builds the once-per-combat optional press of {@code Silvia Giovanni} ({@code 201288}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder silviaPressCombatEffect() {
        return CombatEffectDefinition.builder("201288:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201288:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the master-phase Edge-burning ability of {@code Victoria} ({@code 201443}): during
     * controller's master phase, burn the Edge to gain 2 pool if Victoria is ready.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder victoriaBurnEdgeGainPool() {
        return GameActionDefinitionBuilder.create("201443:burn_edge_gain_pool")
                .name("Victoria: Burn the Edge to Gain 2 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && isActivePlayer().test(game, subject)
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(victoria -> {
                    PlayerView ctrl = game.view().player(victoria.controllerId());
                    if (ctrl != null
                            && ctrl.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                        ctrl.set(Attributes.POOL, ctrl.pool() + 2);
                    }
                }));
    }

    /**
     * Builds the {@code +1} stealth directed action of {@code Victoria Ash} ({@code 201444}): lock
     * a younger ready vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder victoriaAshLockYoungerVampire() {
        return GameActionDefinitionBuilder.create("201444:lock_younger_vampire")
                .name("Victoria Ash: Lock a Younger Ready Vampire (+1 Stealth D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(v -> findYoungerReadyVampires(av.game(), v))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findYoungerReadyVampires(game, subject).isEmpty()));
    }

    private static List<UUID> findYoungerReadyVampires(Game game, View victoria) {
        int myCap = victoria.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(victoria.id()))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < myCap)
                .map(View::id)
                .toList();
    }
}
