package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 vampire special-text abilities introduced in Wave 11A.
 * <p>
 * Covers 20 Group 2 vampires:
 * <ul>
 *   <li>{@code 200014} Adonai (D action enter combat with another Methuselah's Camarilla vampire; +1 strength vs Tremere via card modifiers and triggers)</li>
 *   <li>{@code 200031} Aisling Sturbridge (younger Tremere cannot block — via card modifiers and triggers)</li>
 *   <li>{@code 200033} Akram (once/turn after combat, if both ready, burn 1 blood to start another combat with opposing minion)</li>
 *   <li>{@code 200035} Al-Ashrad, Amr of Alamut (D action costing 2 blood to burn a location requiring a clan)</li>
 *   <li>{@code 200049} Alexandra (once during your turn lock or unlock another ready Toreador)</li>
 *   <li>{@code 200063} Alvaro, The Scion of Angelica (after political action resolution, if abstained even in torpor, gain 2 blood)</li>
 *   <li>{@code 200064} Amadeo (+1 hunt via {@code Attributes.HUNT_AMOUNT})</li>
 *   <li>{@code 200069} Ambrogino Giovanni (ADV) (unlock phase remove 7 cards from ash heap to gain 2 blood; MERGED +1 stealth via card modifiers and triggers)</li>
 *   <li>{@code 200070} Ambrosio Luis Monçada, Plenipotentiary (cannot block &amp; actions directed at him cost +1 pool via card modifiers and triggers; discard phase unlock another Lasombra)</li>
 *   <li>{@code 200074} Amisa (D action lock a vampire with capacity 8 or more)</li>
 *   <li>{@code 200079} Anatole, Prophet of Gehenna (master phase look at &amp; shuffle top 5 cards of library)</li>
 *   <li>{@code 200082} Andrea Giovanni (+1 stealth on [nec] actions — via card modifiers and triggers)</li>
 *   <li>{@code 200090} Angela Decker (after burned in combat, controller burns 2 pool — via card modifiers and triggers)</li>
 *   <li>{@code 200091} Angela Preston (influence phase lock to unlock another vampire; +1 blood to attempt to block older vampire via card modifiers and triggers)</li>
 *   <li>{@code 200092} Angelica, The Canonicus (during an action discard Master card(s) for +1 intercept each)</li>
 *   <li>{@code 200096} Anisa Marianna Lopez (D action costing 1 pool to burn a cap &lt; 4 vampire controlled by predator or prey)</li>
 *   <li>{@code 200100} Ankla Hotep (rescuing from torpor costs -2 blood via card modifiers and triggers; 1 optional press each combat)</li>
 *   <li>{@code 200112} Antoinette DuChamp ([cel] action and strike cards cost +1 blood)</li>
 *   <li>{@code 200117} Antonio Delgado (after his political action passes, may unlock during discard phase)</li>
 *   <li>{@code 200150} Aurora Van Brande, Paladin (innate strike: 1R damage)</li>
 * </ul>
 */
public final class VampireWave11AFactories {

    /** Serialized UUID of the opposing minion eligible for {@code Akram} ({@code 200033}) rematch combat. */
    public static final String AKRAM_REMATCH_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("akramRematchTarget");

    /** Serialized flag set on {@code Alvaro} ({@code 200063}) after abstaining in a resolved political action. */
    public static final String ALVARO_ABSTAIN_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("alvaroAbstainReady");

    /** Serialized flag set on {@code Antonio Delgado} ({@code 200117}) after his political action passes. */
    public static final String ANTONIO_DISCARD_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("antonioDiscardUnlockReady");

    private VampireWave11AFactories() {
    }

    /**
     * Builds the innate 1R strike of {@code Aurora Van Brande, Paladin} ({@code 200150}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder auroraRangedStrike() {
        return CombatEffectDefinition.builder("200150:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.fixedDamage(
                        "200150:strike",
                        StrikeKind.SPECIAL,
                        1,
                        DamageType.NORMAL,
                        EnumSet.of(CombatRange.CLOSE, CombatRange.LONG),
                        false,
                        false));
    }

    /**
     * Builds the directed enter-combat action of {@code Adonai} ({@code 200014}): enter combat
     * with any ready Camarilla vampire controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder adonaiEnterCombatCamarilla() {
        String actionId = "200014:enter_combat_camarilla";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Adonai: Enter Combat with Another Methuselah's Camarilla Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> findOtherPlayerCamarillaVampires(av.game(), actor))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findOtherPlayerCamarillaVampires(game, actor).isEmpty()));
    }

    private static List<UUID> findOtherPlayerCamarillaVampires(Game game, View actor) {
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(actor.id()))
                .filter(v -> ctrlId == null || !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.CAMARILLA)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-turn rematch combat ability of {@code Akram} ({@code 200033}): after
     * completing combat, if Akram and the opposing minion are still ready, burn 1 blood to begin
     * another combat with the opposing minion.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder akramRematchCombat() {
        String actionId = "200033:rematch_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Akram: Burn 1 Blood to Begin Another Combat with Opposing Minion")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    UUID oppId = provider.optionalId(AKRAM_REMATCH_TARGET).orElse(null);
                    if (oppId == null || !game.hasView(oppId)) {
                        return false;
                    }
                    View opp = game.getView(oppId);
                    return opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !opp.isContested();
                })
                .evaluate((game, av) -> av.provider().ifPresent(akram -> {
                    UUID oppId = akram.optionalId(AKRAM_REMATCH_TARGET).orElse(null);
                    if (oppId == null || !game.hasView(oppId) || akram.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    if (opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || opp.isContested()) {
                        return;
                    }
                    StandardGameActions.payBlood(akram, 1);
                    akram.markUsedThisTurn(actionId);
                    akram.set(AKRAM_REMATCH_TARGET, (UUID) null);
                    CombatView.createStandalone(game, akram.id(), opp.id());
                }));
    }

    /**
     * Builds the clan-location-burning directed action of {@code Al-Ashrad, Amr of Alamut}
     * ({@code 200035}): costs 2 blood to burn a location requiring a clan.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alAshradBurnClanLocation() {
        String actionId = "200035:burn_clan_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Al-Ashrad: Burn a Location Requiring a Clan (2 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            if (actor.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                StandardGameActions.payBlood(actor, 2);
                                action.targetCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(loc -> loc.burn(Region.ASH_HEAP));
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findClanLocations(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(2),
                        (game, actor) -> !findClanLocations(game).isEmpty()));
    }

    private static List<UUID> findClanLocations(Game game) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalCard()
                        .filter(Card::isLocation)
                        .map(c -> c.get(Card.CLAN) != null && !c.get(Card.CLAN).isBlank())
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-turn lock/unlock ability of {@code Alexandra} ({@code 200049}): once
     * during controller's turn, lock or unlock another ready Toreador.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alexandraLockOrUnlockToreador() {
        String actionId = "200049:lock_or_unlock_toreador";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alexandra: Lock or Unlock Another Ready Toreador (Once/Turn)")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(a -> findOtherReadyToreador(av.game(), a.id()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && !findOtherReadyToreador(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(alex -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            boolean currentlyLocked = target.optionalBoolean(Attributes.LOCKED, false);
                            target.set(Attributes.LOCKED, !currentlyLocked);
                            alex.markUsedThisTurn(actionId);
                        })));
    }

    private static List<UUID> findOtherReadyToreador(Game game, UUID alexId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(alexId))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Toreador").test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the post-political-action blood-gain ability of {@code Alvaro, The Scion of Angelica}
     * ({@code 200063}): after resolution of any political action, if Alvaro abstained (even in
     * torpor), gain 2 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alvaroAbstainGainBlood() {
        return GameActionDefinitionBuilder.create("200063:abstain_gain_blood")
                .name("Alvaro: Gain 2 Blood After Abstaining in Political Action")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(ALVARO_ABSTAIN_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(alvaro -> {
                    alvaro.set(ALVARO_ABSTAIN_READY, (String) null);
                    StandardGameActions.gainBloodCapped(alvaro, 2);
                }));
    }

    /**
     * Builds the unlock-phase ash-heap removal ability of {@code Ambrogino Giovanni (ADV)}
     * ({@code 200069}): during controller's unlock phase, remove 7 cards in controller's ash heap
     * from the game to gain 2 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ambroginoAdvUnlockRemoveAsh() {
        String actionId = "200069:unlock_remove_ash";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ambrogino Giovanni (ADV): Remove 7 Cards from Ash Heap to Gain 2 Blood")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.UNLOCK) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.ashHeap().size() >= 7;
                })
                .evaluate((game, av) -> av.provider().ifPresent(ambrogino -> {
                    PlayerView ctrl = game.view().player(ambrogino.controllerId());
                    if (ctrl == null || ctrl.ashHeap().size() < 7) {
                        return;
                    }
                    List<CardView> toRemove = new ArrayList<>(ctrl.ashHeap().subList(0, 7));
                    for (CardView card : toRemove) {
                        card.moveTo(Region.REMOVED);
                    }
                    ctrl.reconcile();
                    ambrogino.markUsedThisTurn(actionId);
                    StandardGameActions.gainBloodCapped(ambrogino, 2);
                }));
    }

    /**
     * Builds the discard-phase Lasombra-unlocking ability of {@code Ambrosio Luis Monçada,
     * Plenipotentiary} ({@code 200070}): if ready during controller's discard phase, unlock
     * another ready Lasombra.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder moncadaDiscardUnlockLasombra() {
        String actionId = "200070:discard_unlock_lasombra";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ambrosio Luis Monçada: Unlock Another Ready Lasombra During Discard Phase")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(m -> findOtherLockedReadyLasombra(av.game(), m.id()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD
                        && !findOtherLockedReadyLasombra(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(moncada -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            target.set(Attributes.LOCKED, false);
                            moncada.markUsedThisTurn(actionId);
                        })));
    }

    private static List<UUID> findOtherLockedReadyLasombra(Game game, UUID moncadaId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(moncadaId))
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Lasombra").test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the directed vampire-locking action of {@code Amisa} ({@code 200074}): lock a ready
     * vampire with capacity 8 or more.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder amisaLockCap8() {
        String actionId = "200074:lock_cap8";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Amisa: Lock a Vampire with Capacity 8 or More")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .ifPresent(target -> target.set(Attributes.LOCKED, true))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyCap8PlusVampires(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> !findReadyCap8PlusVampires(game).isEmpty()));
    }

    private static List<UUID> findReadyCap8PlusVampires(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() >= 8)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the master-phase library-inspection ability of {@code Anatole, Prophet of Gehenna}
     * ({@code 200079}): if ready during controller's master phase, look at and shuffle the top 5
     * cards of controller's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder anatoleMasterShuffleTop5() {
        String actionId = "200079:master_shuffle_top5";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Anatole: Look at and Shuffle Top 5 Cards of Your Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.MASTER) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(anatole -> {
                    PlayerView ctrl = game.view().player(anatole.controllerId());
                    if (ctrl == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    List<CardView> lib = ctrl.library();
                    int count = Math.min(5, lib.size());
                    List<CardView> top = new ArrayList<>(lib.subList(0, count));
                    List<Integer> slots = top.stream()
                            .map(c -> c.optionalInteger(Attributes.INDEX, 0))
                            .toList();
                    Collections.shuffle(top);
                    for (int i = 0; i < count; i++) {
                        top.get(i).set(Attributes.INDEX, slots.get(i));
                    }
                    anatole.markUsedThisTurn(actionId);
                    ctrl.reconcile();
                }));
    }

    /**
     * Builds the influence-phase unlock ability of {@code Angela Preston} ({@code 200091}): during
     * controller's influence phase, lock Angela to unlock another ready vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder angelaPrestonInfluenceUnlock() {
        return GameActionDefinitionBuilder.create("200091:influence_unlock")
                .name("Angela Preston: Lock During Influence Phase to Unlock Another Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(a -> findOtherLockedReadyVampires(av.game(), a.id()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.INFLUENCE
                        && !findOtherLockedReadyVampires(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(angela -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            angela.set(Attributes.LOCKED, true);
                            target.set(Attributes.LOCKED, false);
                        })));
    }

    private static List<UUID> findOtherLockedReadyVampires(Game game, UUID angelaId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(angelaId))
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the Master-discarding intercept reaction of {@code Angelica, The Canonicus}
     * ({@code 200092}): during an action, discard a Master card from hand to gain {@code +1}
     * intercept (repeatable for {@code +X} intercept).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder angelicaDiscardMasterIntercept() {
        return GameActionDefinitionBuilder.create("200092:discard_master_intercept")
                .name("Angelica: Discard a Master Card for +1 Intercept")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> findMasterCardsInHand(av.game(), av.controllerId()))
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
                    net.vekn.vtes.views.ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.blockingMinionId().map(provider.id()::equals).orElse(false)
                            && action.stealth() > action.intercept()
                            && !findMasterCardsInHand(game, provider.controllerId()).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(angelica -> game.view().currentAction()
                        .ifPresent(action -> av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(masterCard -> {
                                    PlayerView ctrl = game.view().player(angelica.controllerId());
                                    if (ctrl == null
                                            || masterCard.optionalEnum(Attributes.REGION, Region.class, null)
                                                    != Region.HAND) {
                                        return;
                                    }
                                    masterCard.moveTo(Region.ASH_HEAP);
                                    ctrl.reconcile();
                                    action.set(Attributes.INTERCEPT,
                                            action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                }))));
    }

    private static List<UUID> findMasterCardsInHand(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    /**
     * Builds the directed vampire-burning action of {@code Anisa Marianna Lopez} ({@code 200096}):
     * costs 1 pool to burn a vampire with capacity less than 4 controlled by controller's predator
     * or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder anisaBurnSmallVamp() {
        String actionId = "200096:burn_small_vamp";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Anisa: Burn Predator or Prey Vampire with Capacity < 4 (1 Pool)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            if (ctrl != null && ctrl.pool() >= 1) {
                                StandardGameActions.payPool(game, ctrl, 1);
                                action.targetMinion()
                                        .filter(View::isInPlay)
                                        .ifPresent(vamp -> vamp.burn(Region.ASH_HEAP));
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findPredPreySmallVampires(av.game(), av.controllerId()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayPool(1),
                        (game, actor) -> actor != null
                                && !findPredPreySmallVampires(game, actor.controllerId()).isEmpty()));
    }

    private static List<UUID> findPredPreySmallVampires(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        UUID predId = ctrl.predator() != null ? ctrl.predator().id() : null;
        UUID preyId = ctrl.prey() != null ? ctrl.prey().id() : null;
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < 4)
                .filter(v -> {
                    UUID ownerCtrl = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    return ownerCtrl != null && !ownerCtrl.equals(ctrlId)
                            && (ownerCtrl.equals(predId) || ownerCtrl.equals(preyId));
                })
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-combat optional press effect of {@code Ankla Hotep} ({@code 200100}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder anklaOptionalPressCombatEffect() {
        return CombatEffectDefinition.builder("200100:combat")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(1)
                .pressGrant(PressGrant.builder("200100:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the Celerity cost penalty of {@code Antoinette DuChamp} ({@code 200112}): action
     * cards and strike cards requiring Celerity {@code [cel]} cost Antoinette 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier antoinetteCelExtraBlood() {
        return context -> {
            if (context == null || context.card() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !"200112".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card card = context.card();
            if (card.get(Disciplines.CELERITY) == null || card.get(Disciplines.CELERITY).isBlank()) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean isActionCard = context.actionType() == GameActionType.ACTION;
            boolean isStrikeCard = context.actionType() == GameActionType.COMBAT
                    && card.gameActions(context.game())
                            .flatMap(ga -> ga.combatEffectDefinition().stream())
                            .anyMatch(ced -> ced.strikeDefinition().isPresent());
            if (isActionCard || isStrikeCard) {
                return CostModifier.CostDelta.blood(1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the discard-phase unlock ability of {@code Antonio Delgado} ({@code 200117}): if
     * Antonio performed a political action whose referendum passed this turn, unlock during
     * controller's discard phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder antonioDiscardUnlock() {
        return GameActionDefinitionBuilder.create("200117:discard_unlock")
                .name("Antonio Delgado: Unlock During Discard Phase After Passed Political Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(ANTONIO_DISCARD_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD)
                .evaluate((game, av) -> av.provider().ifPresent(antonio -> {
                    antonio.set(ANTONIO_DISCARD_UNLOCK_READY, (String) null);
                    antonio.set(Attributes.LOCKED, false);
                }));
    }
}
