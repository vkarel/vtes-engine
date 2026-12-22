package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.notPlayedCombatCardByAnyoneInCombat;
import static net.vekn.vtes.cards.CardRequirements.notPlayedCombatCardInStrikePass;

/**
 * Helper implementations for complex cards in Combat Shard 5 ({@link CombatCardsS}).
 */
public final class CombatShard5StubHelpers {

    /**
     * All standard combat steps in progression order.
     */
    public static final CombatStep[] ALL_COMBAT_STEPS = {
            CombatStep.BEFORE_RANGE,
            CombatStep.DETERMINE_RANGE,
            CombatStep.BEFORE_STRIKES,
            CombatStep.CHOOSE_STRIKES,
            CombatStep.RESOLVE_STRIKES,
            CombatStep.DAMAGE_RESOLUTION,
            CombatStep.GAIN_ADDITIONAL_STRIKE,
            CombatStep.PRESS,
            CombatStep.END_OF_ROUND,
            CombatStep.END_OF_COMBAT
    };

    /**
     * Canonical KRCG card identifier for {@code Orun} ({@code 101331}).
     */
    public static final String ORUN_CARD_ID = "101331";

    /**
     * All 31 vampire/imbued discipline keys recognized for discipline-requirement checks.
     */
    public static final Set<String> ALL_DISCIPLINE_KEYS = Set.of(
            "abo", "ani", "aus", "cel", "chi", "dai", "dem", "dom", "for", "mal",
            "mel", "myt", "nec", "obe", "obf", "obl", "obt", "pot", "pre", "pro",
            "qui", "san", "ser", "spi", "str", "tem", "tha", "thn", "val", "vic", "vis");

    private static final Set<String> SHAPE_MASTERY_DISCIPLINES = Set.of("obt", "pro", "vic");
    private static final Set<String> SUPERNATURAL_EXCLUDED_DISCIPLINES = Set.of("cel", "pot");
    private static final Set<String> SUPERNATURAL_ACTION_TYPES = Set.of(
            "Action", "Political Action", "Ally", "Retainer");
    private static final String SHARED_STRENGTH_ORIG_PREFIX = "ORIG:";
    private static final String SHARED_STRENGTH_NOOP = "NOOP";

    private CombatShard5StubHelpers() {
    }

    // -------------------------------------------------------------------------
    // Shared Shard 5 Utilities
    // -------------------------------------------------------------------------

    /**
     * Parses a comma-separated string of UUIDs into a list of valid {@link UUID}s.
     *
     * @param raw comma-separated UUID string, may be null or blank
     * @return immutable list of parsed UUIDs
     */
    public static List<UUID> parseUuidList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    ids.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed token
                }
            }
        }
        return List.copyOf(ids);
    }

    /**
     * Burns 1 blood (for vampires and {@link Attributes#TREATED_AS_MORTAL_ALLY} minions) or 1 life
     * (for allies and imbued) from {@code host} during its unlock phase, routing 0-life allies to
     * {@link Region#ASH_HEAP} and 0-life imbued to {@link Region#INCAPACITATED}.
     *
     * @param game current game instance
     * @param host attached in-play minion view
     * @return log summary phrase describing what was burned, or empty if nothing burned
     */
    public static Optional<String> burnOneBloodOrLifeDuringUnlock(Game game, View host) {
        if (game == null || host == null || !host.isInPlay()) {
            return Optional.empty();
        }
        String hostName = host.optionalCard().map(Card::name).orElse("minion");
        if (host.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
            int blood = host.optionalInteger(Attributes.BLOOD, 0);
            if (blood > 1) {
                host.set(Attributes.BLOOD, blood - 1);
            } else {
                host.set(Attributes.BLOOD, 0);
                game.queue().pushFirst(Events.changeMinionRegion(
                        host.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
            return Optional.of(hostName + " burned 1 blood");
        }
        if (isImbued().test(game, host)) {
            int life = host.optionalInteger(Attributes.LIFE, 0);
            if (life > 1) {
                host.set(Attributes.LIFE, life - 1);
            } else {
                host.set(Attributes.LIFE, 0);
                game.queue().pushFirst(Events.changeMinionRegion(
                        host.id(), Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
            }
            return Optional.of(hostName + " burned 1 life");
        }
        if (isAlly().test(game, host)) {
            int life = host.optionalInteger(Attributes.LIFE, 0);
            if (life > 1) {
                host.set(Attributes.LIFE, life - 1);
            } else {
                host.set(Attributes.LIFE, 0);
                game.queue().pushFirst(Events.changeMinionRegion(
                        host.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
            return Optional.of(hostName + " burned 1 life");
        }
        if (isVampire().test(game, host) && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
            StandardGameActions.payBlood(host, 1);
            return Optional.of(hostName + " burned 1 blood");
        }
        return Optional.empty();
    }

    /**
     * Tests whether {@code v} is an animal retainer card view.
     *
     * @param v candidate card view
     * @return {@code true} when {@code v} is a {@code Retainer} with subtype {@code Animal}
     */
    public static boolean isAnimalRetainer(View v) {
        return v != null && v.optionalCard()
                .map(c -> LibraryCardSupport.hasCardType(c, "Retainer") && c.hasSubtype("Animal"))
                .orElse(false);
    }

    /**
     * Lists all in-play, uncontested melee weapons attached to {@code subject}.
     *
     * @param subject minion view
     * @return list of melee weapon views
     */
    public static List<View> meleeWeaponsOn(View subject) {
        if (subject == null) {
            return List.of();
        }
        return CombatCardHelpers.weaponsOn(subject).stream()
                .filter(v -> v.optionalCard().flatMap(Card::weaponDefinition)
                        .map(wd -> wd.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false))
                .toList();
    }

    private static String effectiveClanOf(View minion) {
        if (minion == null) {
            return "";
        }
        String eval = minion.value(Attributes.CLAN, null).value();
        if (eval != null && !eval.isBlank()) {
            return eval.trim();
        }
        return minion.optionalString(Attributes.CLAN)
                .or(() -> minion.optionalCard().map(c -> c.get(Card.CLAN)))
                .orElse("");
    }

    // -------------------------------------------------------------------------
    // Save Face (101684)
    // -------------------------------------------------------------------------

    /**
     * Lists all combatant vampires in the active combat who are younger than {@code subject} and
     * share {@code subject}'s evaluated clan for {@code Save Face} ({@code 101684}).
     *
     * @param game    current game instance
     * @param subject non-combatant unlocked vampire view (ready or torpor)
     * @return list of eligible younger same-clan combatant views
     */
    public static List<View> youngerSameClanCombatants(Game game, View subject) {
        if (game == null || subject == null || !isVampire().test(game, subject)) {
            return List.of();
        }
        Clan clan = Clan.fromName(effectiveClanOf(subject)).orElse(null);
        if (clan == null) {
            return List.of();
        }
        int cap = LibraryCardSupport.capacityOf(subject);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || combat.isCombatant(subject.id())) {
            return List.of();
        }
        List<View> result = new ArrayList<>();
        for (View m : List.of(combat.actingMinion(), combat.defendingMinion())) {
            if (isVampire().test(game, m)
                    && hasClan(clan).test(game, m)
                    && LibraryCardSupport.capacityOf(m) < cap) {
                result.add(m);
            }
        }
        return List.copyOf(result);
    }

    /**
     * Tests whether {@code subject} may play {@code Save Face} ({@code 101684}): unlocked vampire
     * in ready region or torpor ({@code [LSJ 20020416]}), not involved in the current combat,
     * both combatants still ready, cancel-safe once per combat globally, and at least one younger
     * same-clan combatant exists.
     *
     * @param game    current game instance
     * @param subject candidate playing vampire view
     * @return {@code true} when usable
     */
    public static boolean canPlaySaveFace(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        if (!CombatShard4StubHelpers.isReadyOrTorporUnlocked().test(game, subject)) {
            return false;
        }
        if (!notPlayedCombatCardByAnyoneInCombat("101684").test(game, subject)) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null
                || combat.isCombatant(subject.id())
                || !combat.areBothCombatantsReadyAndStaying()
                || combat.hasCombatUsedAction("global:101684")) {
            return false;
        }
        return !youngerSameClanCombatants(game, subject).isEmpty();
    }

    /**
     * Builds the target selection argument for {@code Save Face} ({@code 101684}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument saveFaceTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a younger vampire of the same clan in combat")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.subject()
                        .map(s -> youngerSameClanCombatants(av.game(), s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Attaches {@code Save Face}'s ({@code 101684}) mandatory press-to-continue sub-effect to the
     * chosen younger same-clan combatant and records the deferred post-combat blood gain in
     * {@link Attributes#SAVE_FACE_PENDING}.
     *
     * @param game           current game instance
     * @param combat         active combat view
     * @param eff            attached {@code Save Face} combat effect view
     * @param mandPressDefId mandatory press sub-effect definition ID
     */
    public static void attachSaveFace(
            Game game, CombatView combat, CombatEffectView eff, String mandPressDefId) {
        View subject = eff.subject().orElse(null);
        if (subject == null) {
            return;
        }
        List<View> eligible = youngerSameClanCombatants(game, subject);
        UUID chosenId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
        View target = eligible.stream()
                .filter(v -> chosenId != null && chosenId.equals(v.id()))
                .findFirst()
                .orElseGet(() -> eligible.stream().findFirst().orElse(null));
        if (target == null) {
            return;
        }
        combat.markCombatUsedAction("global:101684");
        eff.set(Attributes.TARGET_MINION, target.id());
        CombatShard4StubHelpers.appendCsvToken(combat, Attributes.SAVE_FACE_PENDING, target.id().toString());
        CombatCardHelpers.attachCombatSubEffect(
                game, combat, mandPressDefId, CombatEffectDuration.ROUND, target.id(), 1);
    }

    /**
     * Verifies at combat end that the chosen {@code Save Face} ({@code 101684}) combatant is still
     * ready (and not pending torpor/burn); removes them from {@link Attributes#SAVE_FACE_PENDING}
     * if they are no longer ready.
     *
     * @param game   current game instance
     * @param combat ending combat view
     * @param eff    attached {@code Save Face} combat effect view
     */
    public static void onSaveFaceCombatEnd(Game game, CombatView combat, CombatEffectView eff) {
        UUID tid = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (tid == null) {
            return;
        }
        boolean stillReady = game.hasView(tid)
                && isReady().test(game, game.getView(tid))
                && combat.pendingRegionChange(tid).isEmpty();
        if (!stillReady) {
            removeCsvToken(combat, Attributes.SAVE_FACE_PENDING, tid.toString());
        }
    }

    private static void removeCsvToken(View target, String attribute, String tokenToRemove) {
        String raw = target.optionalString(attribute).orElse("");
        if (raw.isBlank()) {
            return;
        }
        List<String> kept = new ArrayList<>();
        boolean removedOnce = false;
        for (String tok : raw.split(",")) {
            String trimmed = tok.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (!removedOnce && tokenToRemove.equals(trimmed)) {
                removedOnce = true;
            } else {
                kept.add(trimmed);
            }
        }
        target.set(attribute, kept.isEmpty() ? null : String.join(",", kept));
    }

    // -------------------------------------------------------------------------
    // Scattershot (101689)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} has a declared gun strike in {@link CombatStep#RESOLVE_STRIKES}
     * eligible for {@code Scattershot} ({@code 101689}) with no prior ammo card used on that gun
     * this combat (cancel-safe).
     *
     * @param game    current game instance
     * @param subject striking minion view
     * @return {@code true} when usable
     */
    public static boolean hasUnusedAmmoGunForScattershot(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .flatMap(c -> CombatCardHelpers.findSubjectGun(game, c, subject.id())
                        .filter(g -> !c.hasCombatUsedAction("ammo:" + g.id())
                                && !c.hasPlayedCombatModeInCombat(subject.id(), "101689:ammo:" + g.id())))
                .isPresent();
    }

    /**
     * Attaches {@code Scattershot} ({@code 101689}) to the declared gun, marks the 1-ammo limit on
     * that gun, and adjusts any already-queued packets for that gun.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code Scattershot} combat effect view
     */
    public static void attachScattershot(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> CombatCardHelpers.findSubjectGun(game, combat, sid).ifPresent(gun -> {
            combat.markCombatUsedAction("ammo:" + gun.id());
            combat.recordPlayedCombatMode(sid, "101689:ammo:" + gun.id());
            eff.set(Attributes.TARGET_CARD, gun.id());
            applyScattershotOnDamageQueued(combat, eff);
        }));
    }

    /**
     * Applies {@code Scattershot}'s ({@code 101689}) {@code +2} at close range / {@code -2} at long
     * range modifier to every unadjusted pending damage packet queued by the target gun across
     * First Strikes, normal strikes, and additional strikes, removing packets reduced to
     * {@code <= 0} and skipping 0-damage strikes ({@code [TOM 19960225]}).
     *
     * @param combat active combat view
     * @param eff    attached {@code Scattershot} combat effect view
     */
    public static void applyScattershotOnDamageQueued(CombatView combat, CombatEffectView eff) {
        UUID wid = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (wid == null) {
            return;
        }
        int delta = combat.range() == CombatRange.CLOSE ? 2 : -2;
        List<DamagePacket> existing = combat.pendingDamagePackets();
        List<DamagePacket> rebuilt = new ArrayList<>(existing.size());
        boolean changed = false;
        for (DamagePacket p : existing) {
            if ((wid.equals(p.weaponEntityId()) || wid.equals(p.sourceEntityId()))
                    && p.initialAmount() > 0) {
                String pktKey = "scatter_pkt_" + p.packetId();
                if (!eff.isUsedInCombatRound(pktKey)) {
                    eff.markUsedInCombatRound(pktKey);
                    int nextAmt = Math.max(0, p.initialAmount() + delta);
                    changed = true;
                    if (nextAmt > 0) {
                        rebuilt.add(p.withInitialAmount(nextAmt));
                    }
                    continue;
                }
            }
            rebuilt.add(p);
        }
        if (changed) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(rebuilt));
        }
    }

    // -------------------------------------------------------------------------
    // Scorpion's Touch (101694)
    // -------------------------------------------------------------------------

    /**
     * Builds the {@code Scorpion's Touch} ({@code 101694}) strike combat effect supporting either a
     * hand strike or a melee weapon strike and deferring card attachment via
     * {@link Attributes#SCORPIONS_TOUCH_PENDING_ATTACH} so simultaneous normal-speed strikes are
     * unaffected while First Strike reduces normal strikes ({@code [PIB 20110830]}).
     *
     * @param defId    combat effect definition ID
     * @param cardId   source card definition ID ({@code "101694"})
     * @param superior {@code true} for {@code [QUI]}, {@code false} for {@code [qui]}
     * @return configured {@link CombatEffectDefinition}
     */
    public static CombatEffectDefinition scorpionsTouchEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.HAND_STRIKE)
                        .allowedRanges(LibraryCardSupport.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID oppId = combat.opposingMinionId(striker.id());
                            boolean strikeDodged = resolveHandOrMeleeStrikePayload(
                                    game, combat, striker, source, declared, opposing, cardId);
                            if (strikeDodged || source == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            if (!notHasAttachedCard(cardId).test(game, opp)) {
                                return;
                            }
                            String existingPending = combat.optionalString(Attributes.SCORPIONS_TOUCH_PENDING_ATTACH)
                                    .orElse("");
                            if (existingPending.contains(":" + oppId + ":")) {
                                return;
                            }
                            UUID cardEntityId = source.optionalId(Attributes.SOURCE_CARD).orElse(null);
                            if (cardEntityId != null && game.hasView(cardEntityId)) {
                                String level = superior
                                        ? DisciplineLevel.SUPERIOR.name()
                                        : DisciplineLevel.INFERIOR.name();
                                CombatShard4StubHelpers.appendCsvToken(
                                        combat,
                                        Attributes.SCORPIONS_TOUCH_PENDING_ATTACH,
                                        cardEntityId + ":" + oppId + ":" + level);
                            }
                        })
                        .build())
                .build();
    }

    /**
     * Resolves a hand-or-melee-weapon strike payload (with 0 bonus damage) and returns {@code true}
     * if the strike was effectively dodged.
     */
    private static boolean resolveHandOrMeleeStrikePayload(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike declared,
            DeclaredStrike opposing,
            String cardId) {
        UUID weaponId = source != null ? source.optionalId(Attributes.TARGET_CARD).orElse(null) : null;
        if (weaponId != null && !combat.isWeaponForbidden(striker.id()) && game.hasView(weaponId)) {
            View weaponView = game.getView(weaponId);
            if (weaponView.isInPlay() && !weaponView.isContested()
                    && !weaponView.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                    && striker.id().equals(weaponView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                WeaponDefinition weaponDef = weaponView.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .orElse(null);
                if (weaponDef != null
                        && weaponDef.weaponType() == WeaponDefinition.WeaponType.MELEE
                        && (!weaponDef.oncePerRound() || !combat.hasUsedWeaponThisRound(weaponId))
                        && (!weaponDef.oncePerCombat() || !combat.hasUsedWeaponThisCombat(weaponId))
                        && combat.round() >= weaponDef.minRound()) {
                    if (weaponDef.oncePerRound()) {
                        combat.markWeaponUsedThisRound(weaponId);
                    }
                    if (weaponDef.oncePerCombat()) {
                        combat.markWeaponUsedThisCombat(weaponId);
                    }
                    if (combat.strikePass() == 0 && weaponDef.additionalStrikes() > 0
                            && combat.canGainAdditionalStrike(striker.id())) {
                        combat.addAdditionalStrikes(striker.id(), weaponDef.additionalStrikes());
                    }
                    if (combat.strikePass() == 0 && weaponDef.limitedAdditionalStrikes() > 0
                            && combat.canGainLimitedAdditionalStrike(striker.id())) {
                        combat.addLimitedAdditionalStrikes(striker.id(), weaponDef.limitedAdditionalStrikes());
                    }
                    List<DamagePacket> snapshot = combat.pendingDamagePackets();
                    DeclaredStrike weaponOpp = (opposing.kind() == StrikeKind.DODGE
                            && CombatModifier.isWeaponStrikeUndodgeable(game, combat, striker, weaponDef))
                            ? DeclaredStrike.none()
                            : opposing;
                    weaponDef.strike().resolve(game, combat, striker, weaponView, declared, weaponOpp);
                    boolean suppressed = combat.isWeaponDamageSuppressedThisRound(striker.id())
                            || combat.isWeaponIdSuppressedThisRound(weaponId);
                    if (suppressed) {
                        List<DamagePacket> after = combat.pendingDamagePackets();
                        List<DamagePacket> kept = new ArrayList<>(snapshot);
                        for (int i = snapshot.size(); i < after.size(); i++) {
                            DamagePacket p = after.get(i);
                            if (striker.id().equals(p.targetMinionId())) {
                                kept.add(p.weaponEntityId() == null ? p.withWeaponEntityId(weaponId) : p);
                            }
                        }
                        combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(kept));
                    } else {
                        boolean meleeAgg = combat.hasAggravatedMeleeWeapon(striker.id(), weaponId);
                        boolean cleaveEnhanced = weaponView.optionalBoolean(Attributes.CLEAVE_ENHANCED_WEAPON, false);
                        int totalMeleeBonus = CombatModifier.weaponStrikeDamageBonus(
                                game, combat, striker, weaponView, weaponDef)
                                + combat.aggravatedMeleeWeaponBonus(striker.id(), weaponId)
                                + (cleaveEnhanced ? 1 : 0);
                        List<DamagePacket> after = new ArrayList<>(combat.pendingDamagePackets());
                        boolean changed = false;
                        for (int i = snapshot.size(); i < after.size(); i++) {
                            DamagePacket p = after.get(i);
                            DamagePacket upd = p.weaponEntityId() == null ? p.withWeaponEntityId(weaponId) : p;
                            if (cleaveEnhanced && !striker.id().equals(upd.targetMinionId())
                                    && upd.sourceKind() == DamageSourceKind.MINION) {
                                upd = upd.withIgnoresNonAggravatedImmunity(true);
                            }
                            if (meleeAgg && !striker.id().equals(upd.targetMinionId())
                                    && upd.sourceKind() == DamageSourceKind.MINION
                                    && upd.damageType() != DamageType.AGGRAVATED) {
                                upd = upd.withDamageType(DamageType.AGGRAVATED);
                            }
                            if (upd != p) {
                                after.set(i, upd);
                                changed = true;
                            }
                        }
                        if (changed) {
                            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
                        }
                        CombatCardHelpers.adjustNewMinionPackets(combat, snapshot.size(), striker.id(), totalMeleeBonus);
                    }
                    combat.consumeFiniteAggravatedStrikeEffects(striker.id(), false, weaponId);
                    return weaponOpp.kind() == StrikeKind.DODGE;
                }
            }
        }
        if (opposing.kind() == StrikeKind.DODGE) {
            return true;
        }
        int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                + combat.handStrikeDamageBonus(striker.id()));
        if (dmg > 0) {
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(combat.opposingMinionId(striker.id()))
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(striker.id())
                    .sourceCardId(cardId)
                    .damageType(combat.handStrikeDamageType(striker.id()))
                    .initialAmount(dmg)
                    .fromHandStrike(true)
                    .build());
        }
        return false;
    }

    /**
     * Tests whether an attached superior {@code Scorpion's Touch} ({@code 101694}) must trigger its
     * unlock-phase blood/life burn for {@code subject} (the active Methuselah controlling the host).
     *
     * @param game     current game instance
     * @param provider attached {@code Scorpion's Touch} card view
     * @param subject  active player view
     * @return {@code true} when usable
     */
    public static boolean canBurnScorpionsTouchUnlock(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay() || provider.isContested()) {
            return false;
        }
        boolean isSuperior = DisciplineLevel.SUPERIOR.name().equals(
                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                || provider.optionalInteger(Attributes.COUNTERS, 0) > 0;
        if (!isSuperior || provider.isUsedThisTurn("101694:unlock_burn_blood")) {
            return false;
        }
        return provider.attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(host -> host.isInPlay() && Objects.equals(subject.id(), host.controllerId()))
                .isPresent();
    }

    /**
     * Resolves {@code Scorpion's Touch [QUI]}'s ({@code 101694}) unlock-phase burn of 1 blood or life.
     *
     * @param game current game instance
     * @param av   resolving {@link GameActionView}
     */
    public static void resolveScorpionsTouchUnlockBurn(Game game, GameActionView av) {
        av.provider().ifPresent(src -> {
            src.markUsedThisTurn("101694:unlock_burn_blood");
            src.attachedToId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .ifPresent(host -> burnOneBloodOrLifeDuringUnlock(game, host)
                            .ifPresent(detail -> game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null), detail)));
            game.reconcile();
        });
    }

    // -------------------------------------------------------------------------
    // Sculpt the Flesh (102260)
    // -------------------------------------------------------------------------

    /**
     * Resolves {@code Sculpt the Flesh [PRO]} ({@code 102260}): if not dodged, inflicts hand-strike
     * damage at {@code +1} (honoring hand-strike bonuses, damage type, and {@code fromHandStrike})
     * and attaches {@code Sculpt the Flesh} to the opposing minion with synced provided actions.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking Tzimisce vampire view
     * @param source   strike effect view
     * @param declared declared strike
     * @param opposing opposing declared strike
     */
    public static void resolveSculptTheFleshSuperiorStrike(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike declared,
            DeclaredStrike opposing) {
        if (opposing.kind() == StrikeKind.DODGE) {
            return;
        }
        UUID opposingId = combat.opposingMinionId(striker.id());
        int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                + combat.handStrikeDamageBonus(striker.id()) + 1);
        if (dmg > 0) {
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(opposingId)
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(striker.id())
                    .sourceCardId("102260")
                    .damageType(combat.handStrikeDamageType(striker.id()))
                    .initialAmount(dmg)
                    .fromHandStrike(true)
                    .build());
        }
        if (source != null && game.hasView(opposingId)) {
            View opposingMinion = game.getView(opposingId);
            View cardToAttach = source.optionalId(Attributes.SOURCE_CARD)
                    .filter(game::hasView)
                    .map(game::getView)
                    .orElse(source);
            if (cardToAttach.optionalCard().isPresent()) {
                cardToAttach.moveTo(Region.IN_PLAY);
                cardToAttach.set(Attributes.CONTROLLER, opposingMinion.controllerId());
                opposingMinion.attachView(cardToAttach);
                cardToAttach.syncProvidedGameActions();
                opposingMinion.reconcile();
                game.reconcile();
            }
        }
    }

    /**
     * Resolves {@code Sculpt the Flesh [PRO]}'s ({@code 102260}) mandatory unlock-phase burn of 1
     * blood or life.
     *
     * @param game current game instance
     * @param av   resolving {@link GameActionView}
     */
    public static void resolveSculptTheFleshUnlockBurn(Game game, GameActionView av) {
        av.provider().ifPresent(provider -> {
            provider.markUsedThisTurn();
            provider.attachedTo().ifPresent(host -> burnOneBloodOrLifeDuringUnlock(game, host)
                    .ifPresent(detail -> game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null), detail)));
            game.reconcile();
        });
    }

    // -------------------------------------------------------------------------
    // Serpent's Numbing Kiss (101727)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} can play {@code Serpent's Numbing Kiss [PRE][SER]}
     * ({@code 101727}): at close range the vampire must have at least 1 raw blood
     * ({@code [ANK 20210226]}); at long range 0 blood is sufficient because the close-range
     * blood-burn clause does not occur.
     *
     * @param game    current game instance
     * @param subject playing vampire view
     * @return {@code true} when usable
     */
    public static boolean canPlaySerpentsNumbingKissSuperior(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .map(c -> c.range() != CombatRange.CLOSE
                        || subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .orElse(false);
    }

    /**
     * Resolves {@code Serpent's Numbing Kiss [PRE][SER]} ({@code 101727}): when not dodged
     * ({@code [RTR 20041202]}) and at close range, records {@code cardId:strikerId:oppId} in
     * {@link Attributes#SERPENTS_NUMBING_KISS_PENDING} so the mandatory 1-blood burn, lock,
     * skip-unlock, and in-play attachment resolve after combat ends (and are canceled if combat
     * continues or another combat is queued per {@code [RTR 20020501]}).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking vampire view
     * @param source   strike effect view
     * @param declared declared strike
     * @param opposing opposing declared strike
     */
    public static void resolveSerpentsNumbingKissSuperiorStrike(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike declared,
            DeclaredStrike opposing) {
        if (opposing.kind() == StrikeKind.DODGE || combat.range() != CombatRange.CLOSE || source == null) {
            return;
        }
        UUID cardId = source.optionalId(Attributes.SOURCE_CARD).orElse(null);
        UUID oppId = combat.opposingMinionId(striker.id());
        if (cardId != null && oppId != null) {
            CombatShard4StubHelpers.appendCsvToken(
                    combat,
                    Attributes.SERPENTS_NUMBING_KISS_PENDING,
                    cardId + ":" + striker.id() + ":" + oppId);
        }
    }

    /**
     * Burns an attached {@code Serpent's Numbing Kiss} ({@code 101727}) during its host minion's
     * controller's unlock phase.
     *
     * @param game    current game instance
     * @param trigger firing trigger view
     * @param context unlock-phase trigger context
     */
    public static void handleSerpentsNumbingKissUnlockBurn(
            Game game, Trigger trigger, TriggerContext context) {
        trigger.source(game)
                .filter(src -> src.isInPlay() && !src.isContested())
                .filter(src -> {
                    UUID hostCtrl = src.attachedTo()
                            .map(View::controllerId)
                            .orElse(src.controllerId());
                    return Objects.equals(context.subjectId(), hostCtrl);
                })
                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src));
    }

    // -------------------------------------------------------------------------
    // Shadow Body (101735)
    // -------------------------------------------------------------------------

    /**
     * Resolves {@code Shadow Body [OBT]} ({@code 101735}): sets the blocked non-bleed,
     * non-political action to continue as if unblocked when
     * {@link CombatShard3StubHelpers#canContinueBlockedAction} holds ({@code [LSJ 20070808-1]}).
     *
     * @param game    current game instance
     * @param combat  active combat view
     * @param striker striking vampire view
     */
    public static void resolveShadowBodySuperiorStrike(Game game, CombatView combat, View striker) {
        if (!CombatShard3StubHelpers.canContinueBlockedAction(game, combat, striker)) {
            return;
        }
        ActionView parentAction = combat.parentAction().orElse(null);
        if (parentAction != null
                && parentAction.actionKind() != ActionKind.BLEED
                && parentAction.actionKind() != ActionKind.POLITICAL
                && parentAction.definition().referendumDefinitionId().isEmpty()) {
            combat.setContinueActionAfterCombat(true);
        }
    }

    // -------------------------------------------------------------------------
    // Shadow of the Wolf (101741)
    // -------------------------------------------------------------------------

    /**
     * Returns the conditional {@link AttributeEffect} for {@code Shadow of the Wolf}
     * ({@code 101741}): grants {@code +1} strength ONLY during additional strike passes
     * ({@code combat.strikePass() > 0}), never on the initial strike ({@code [LSJ 19970331]}).
     *
     * @return conditional strength {@link AttributeEffect}
     */
    public static AttributeEffect additionalStrikeStrengthEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public boolean test(View host) {
                return host != null && host.game().view().currentCombat()
                        .map(c -> c.strikePass() > 0)
                        .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + 1), "Shadow of the Wolf (+1 additional strike strength)");
            }
        };
    }

    // -------------------------------------------------------------------------
    // Shape Mastery (101754)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} may play {@code Shape Mastery [pro]} ({@code 101754}) to
     * cancel the opposing combatant's combat card requiring {@code [obt]}, {@code [pro]}, or
     * {@code [vic]}.
     *
     * @param game    current game instance
     * @param subject ready Protean vampire in combat
     * @return {@code true} when usable
     */
    public static boolean canCancelCombatCardForShapeMastery(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return CombatCardHelpers.currentOpposingGameAction(game, subject).isPresent()
                && LibraryCardSupport.cancelWindowCardMatches(
                game, subject, false, Set.of("Combat"), SHAPE_MASTERY_DISCIPLINES);
    }

    /**
     * Resolves {@code Shape Mastery [pro]} ({@code 101754}): prohibits the opposing minion from
     * playing the canceled combat card again during this action and cancels the parent game action.
     *
     * @param game current game instance
     * @param av   resolving cancel-window {@link GameActionView}
     */
    public static void resolveShapeMasteryCombatCancel(Game game, GameActionView av) {
        GameActionView parent = av.parent();
        if (parent != null) {
            UUID oppId = parent.subjectId().orElse(null);
            String canceledCardId = LibraryCardSupport.cancelWindowCard(parent)
                    .map(Card::id)
                    .orElse(null);
            if (oppId != null && canceledCardId != null) {
                game.view().currentCombat()
                        .ifPresent(c -> c.prohibitCombatCardForAction(oppId, canceledCardId));
            }
        }
        av.cancelParent();
    }

    /**
     * Tests whether {@code subject} may play {@code Shape Mastery [PRO]} ({@code 101754}) as a
     * reaction to cancel an action modifier card requiring {@code [obt]}, {@code [pro]}, or
     * {@code [vic]} played by the acting Methuselah.
     *
     * @param game    current game instance
     * @param subject ready-to-react superior Protean vampire
     * @return {@code true} when usable
     */
    public static boolean canCancelModifierForShapeMastery(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        boolean nonActingPlayer = game.view().currentAction()
                .map(a -> !Objects.equals(a.actingPlayerId(), subject.controllerId()))
                .orElse(false);
        if (!nonActingPlayer) {
            return false;
        }
        return LibraryCardSupport.cancelWindowCardMatches(
                game, subject, false, Set.of("Action Modifier"), SHAPE_MASTERY_DISCIPLINES);
    }

    // -------------------------------------------------------------------------
    // Shared Strength (101756)
    // -------------------------------------------------------------------------

    /**
     * Builds the target vampire selection argument for {@code Shared Strength} ({@code 101756}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument vampireCombatantArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a vampire in combat")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().view().currentCombat()
                        .map(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                                .filter(m -> isVampire().test(av.game(), m))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Attaches {@code Shared Strength} ({@code 101756}), granting {@code level} Fortitude to the
     * chosen vampire in combat without ever downgrading existing {@link DisciplineLevel#SUPERIOR}
     * Fortitude or corrupting restoration when multiple copies are played in the same combat.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code Shared Strength} combat effect view
     * @param level  granted Fortitude level ({@link DisciplineLevel#INFERIOR} or {@link DisciplineLevel#SUPERIOR})
     */
    public static void attachSharedStrength(
            Game game, CombatView combat, CombatEffectView eff, DisciplineLevel level) {
        UUID tid = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (tid == null || !game.hasView(tid)) {
            return;
        }
        View target = game.getView(tid);
        DisciplineLevel current = target.enumValue(Disciplines.FORTITUDE, DisciplineLevel.class, DisciplineLevel.NONE)
                .value();
        if (current == null) {
            current = DisciplineLevel.NONE;
        }
        if (current.ordinal() >= level.ordinal()) {
            eff.set(Attributes.OPTION, SHARED_STRENGTH_NOOP);
            return;
        }
        String existingOrig = combat.attachedEffects().stream()
                .filter(e -> !e.id().equals(eff.id())
                        && "101756".equals(e.optionalCardId().orElse(null))
                        && tid.equals(e.optionalId(Attributes.TARGET_CARD).orElse(null)))
                .map(e -> e.optionalString(Attributes.OPTION).orElse(""))
                .filter(opt -> opt.startsWith(SHARED_STRENGTH_ORIG_PREFIX))
                .findFirst()
                .orElse(null);
        if (existingOrig != null) {
            eff.set(Attributes.OPTION, existingOrig);
        } else {
            String prevRaw = target.get(Disciplines.FORTITUDE);
            eff.set(Attributes.OPTION, SHARED_STRENGTH_ORIG_PREFIX + (prevRaw == null ? "" : prevRaw));
        }
        target.set(Disciplines.FORTITUDE, level);
        game.reconcile();
    }

    /**
     * Restores the chosen combatant's pre-combat Fortitude when {@code Shared Strength}
     * ({@code 101756}) ends at combat end.
     *
     * @param game   current game instance
     * @param combat ending combat view
     * @param eff    attached {@code Shared Strength} combat effect view
     */
    public static void detachSharedStrength(Game game, CombatView combat, CombatEffectView eff) {
        String opt = eff.optionalString(Attributes.OPTION).orElse("");
        if (!opt.startsWith(SHARED_STRENGTH_ORIG_PREFIX)) {
            return;
        }
        UUID tid = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (tid == null || !game.hasView(tid)) {
            return;
        }
        String origRaw = opt.substring(SHARED_STRENGTH_ORIG_PREFIX.length());
        View target = game.getView(tid);
        target.set(Disciplines.FORTITUDE, origRaw.isEmpty() ? null : origRaw);
        game.reconcile();
    }

    // -------------------------------------------------------------------------
    // Shoulder Drop (101771)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} may play {@code Shoulder Drop} ({@code 101771}) during
     * {@link CombatStep#GAIN_ADDITIONAL_STRIKE} ({@code [ANK 20171225]}): still ready, has
     * inflicted unprevented hand-strike damage in the current strike pass, and has not already
     * played {@code Shoulder Drop} this strike pass (cancel-safe).
     *
     * @param game    current game instance
     * @param subject ready combatant minion view
     * @return {@code true} when usable
     */
    public static boolean canPlayShoulderDrop(Game game, View subject) {
        if (game == null || subject == null || !isReady().test(game, subject)) {
            return false;
        }
        if (!notPlayedCombatCardInStrikePass("101771").test(game, subject)) {
            return false;
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()) && c.hasInflictedHandDamageThisPass(subject.id()))
                .isPresent();
    }

    /**
     * Attaches {@code Shoulder Drop} ({@code 101771}): prevents the opposing minion from pressing
     * this round, queues 1 preventable {@link DamageSourceKind#MINION} normal damage packet on the
     * opposing minion, and enters {@link CombatStep#DAMAGE_RESOLUTION} returning to
     * {@link CombatStep#GAIN_ADDITIONAL_STRIKE}.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code Shoulder Drop} combat effect view
     */
    public static void attachShoulderDrop(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> {
            UUID oppId = combat.opposingMinionId(sid);
            if (oppId == null) {
                return;
            }
            if (combat.isActingMinion(oppId)) {
                combat.set(Attributes.ACTING_CANNOT_PRESS_ROUND, true);
            } else {
                combat.set(Attributes.DEFENDING_CANNOT_PRESS_ROUND, true);
            }
            CombatStep prevStep = combat.step();
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(oppId)
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(sid)
                    .sourceCardId("101771")
                    .damageType(DamageType.NORMAL)
                    .initialAmount(1)
                    .build());
            if (combat.hasUnpreventedDamage()) {
                combat.set(Attributes.RETURN_COMBAT_STEP, prevStep);
                combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                combat.setImpulsePlayer(combat.actingPlayerId());
                combat.setStep(CombatStep.DAMAGE_RESOLUTION);
            }
        });
    }

    // -------------------------------------------------------------------------
    // Skin Trap (101795)
    // -------------------------------------------------------------------------

    /**
     * Builds the card-owned follow-up prompt action {@code 101795:burn_choice} allowing the
     * opposing Methuselah to choose whether to burn 1 blood immediately so their vampire may
     * strike this round under {@code Skin Trap [VIC]} ({@code 101795}).
     *
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder skinTrapBurnChoiceAction() {
        return GameActionDefinitionBuilder.create("101795:burn_choice")
                .name("Skin Trap: Burn 1 Blood to Strike")
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 1 blood to be able to strike this round")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("BURN", "Burn 1 blood (may strike this round)"),
                                new ArgumentPromptSpec.OptionItem("DECLINE", "Do not burn blood (cannot strike this round)")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION).orElse("DECLINE");
                    View opp = av.subject().orElse(null);
                    View effView = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if ("BURN".equals(choice)
                            && opp != null
                            && isVampire().test(game, opp)
                            && opp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(opp, 1);
                        if (effView != null) {
                            effView.set(Attributes.COUNTERS, 0);
                        }
                    } else if (effView != null) {
                        effView.set(Attributes.COUNTERS, 1);
                    }
                    game.reconcile();
                });
    }

    /**
     * Attaches {@code Skin Trap} ({@code 101795}): records the round marker and, at superior
     * {@code [VIC]}, either immediately locks out opposing strikes (for allies or 0-blood vampires)
     * or opens {@code 101795:burn_choice} for the opposing Methuselah.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param eff      attached {@code Skin Trap} combat effect view
     * @param superior {@code true} for {@code [VIC]}, {@code false} for {@code [vic]}
     */
    public static void attachSkinTrap(Game game, CombatView combat, CombatEffectView eff, boolean superior) {
        eff.subjectId().ifPresent(sid -> {
            combat.markRoundUsedAction(sid + ":101795");
            if (!superior) {
                return;
            }
            UUID oppId = combat.opposingMinionId(sid);
            if (oppId == null || !game.hasView(oppId)) {
                return;
            }
            View opp = game.getView(oppId);
            eff.set(Attributes.COUNTERS, 1);
            if (isVampire().test(game, opp) && opp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.openFollowUpPrompt(
                        game,
                        "101795:burn_choice",
                        opp.controllerId(),
                        opp.id(),
                        null,
                        Map.of(Attributes.TARGET_CARD, eff.id().toString()));
            }
        });
    }

    /**
     * Evaluates strike restrictions imposed by {@code Skin Trap} ({@code 101795}), always exempting
     * {@link StrikeKind#NONE} so a trapped minion does not soft-lock strike declaration.
     *
     * @param eff       attached {@code Skin Trap} combat effect view
     * @param striker   minion attempting to declare a strike
     * @param candidate strike candidate being validated
     * @param superior  {@code true} for {@code [VIC]}, {@code false} for {@code [vic]}
     * @return optional prohibition reason
     */
    public static Optional<String> forbidsStrikeForSkinTrap(
            CombatEffectView eff, View striker, StrikeCandidate candidate, boolean superior) {
        if (eff.subjectId().map(striker.id()::equals).orElse(true)) {
            return Optional.empty();
        }
        if (candidate.kind() == StrikeKind.NONE) {
            return Optional.empty();
        }
        if (candidate.kind() == StrikeKind.DODGE) {
            return Optional.of("Skin Trap forbids dodge");
        }
        return (superior && eff.optionalInteger(Attributes.COUNTERS, 0) > 0)
                ? Optional.of("Skin Trap forbids striking without burning 1 blood")
                : Optional.empty();
    }

    // -------------------------------------------------------------------------
    // Soul Burn (101829)
    // -------------------------------------------------------------------------

    /**
     * Builds the {@code Soul Burn} ({@code 101829}) strike definition: inflicts {@code damage}R
     * Fortitude-unpreventable damage and suppresses the opposing vampire's weapon strike damage
     * for this round only when not dodged ({@code [LSJ 20040928]}), retroactively clearing
     * simultaneous normal-speed non-self weapon packets while preserving First Strike weapon
     * packets and self-inflicted weapon damage ({@code [LSJ 19980216]}).
     *
     * @param defId  strike definition ID
     * @param damage {@code 1} for {@code [tha]}, {@code 2} for {@code [THA]}
     * @return configured {@link StrikeDefinition}
     */
    public static StrikeDefinition soulBurnStrike(String defId, int damage) {
        return StrikeDefinition.builder(defId, StrikeKind.SPECIAL)
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .fixedDamage(damage)
                .damageType(DamageType.NORMAL)
                .fortitudeUnpreventable(true)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    LibraryCombatHelpers.suppressOpposingWeaponDamageForStriker(game, combat, striker.id());
                    if (oppId != null && game.hasView(oppId) && isVampire().test(game, game.getView(oppId))
                            && (!opposing.firstStrike() || declared.firstStrike())) {
                        List<DamagePacket> existing = combat.pendingDamagePackets();
                        List<DamagePacket> kept = new ArrayList<>(existing.size());
                        boolean changed = false;
                        for (DamagePacket p : existing) {
                            boolean oppNonSelfWeapon = oppId.equals(p.sourceEntityId())
                                    && p.weaponEntityId() != null
                                    && !oppId.equals(p.targetMinionId());
                            if (oppNonSelfWeapon) {
                                changed = true;
                            } else {
                                kept.add(p);
                            }
                        }
                        if (changed) {
                            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(kept));
                        }
                    }
                    if (damage > 0 && oppId != null) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(oppId)
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId("101829")
                                .damageType(DamageType.NORMAL)
                                .initialAmount(damage)
                                .fortitudeUnpreventable(true)
                                .build());
                    }
                })
                .build();
    }

    // -------------------------------------------------------------------------
    // Spiritual Guidance (101851)
    // -------------------------------------------------------------------------

    /**
     * Lists all combat cards in {@code subject}'s controller's ash heap currently playable by
     * {@code subject} via {@code Spiritual Guidance} ({@code 101851}).
     *
     * @param game    current game instance
     * @param subject Giovanni combatant vampire view
     * @return list of playable ash-heap combat {@link CardView}s
     */
    public static List<CardView> eligibleSpiritualGuidanceAshCards(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(subject.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        List<CardView> eligible = new ArrayList<>();
        for (CardView cv : CombatCardHelpers.combatCardsInAshHeap(ctrl)) {
            if ("101851".equals(cv.optionalString(Attributes.CARD_ID).orElse(null))) {
                continue;
            }
            if (findDirectlyPlayableCombatAction(game, combat, subject, cv).isPresent()) {
                eligible.add(cv);
            }
        }
        return eligible;
    }

    /**
     * Builds the ash-heap combat card selection argument for {@code Spiritual Guidance}
     * ({@code 101851}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument spiritualGuidanceTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a combat card from your ash heap")
                .entityTypes(EntityType.CARD)
                .regions(Region.ASH_HEAP)
                .candidates(av -> av.subject()
                        .map(s -> eligibleSpiritualGuidanceAshCards(av.game(), s).stream()
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Resolves {@code Spiritual Guidance} ({@code 101851}): plays the chosen combat card from the
     * controller's ash heap as if from hand, tagging it with
     * {@link Attributes#REMOVE_FROM_GAME_WHEN_BURNED} so it is removed from the game when burned.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code Spiritual Guidance} combat effect view
     */
    public static void resolveSpiritualGuidance(Game game, CombatView combat, CombatEffectView eff) {
        View subject = eff.subject().orElse(null);
        UUID chosenId = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (subject == null || chosenId == null || !game.hasView(chosenId)) {
            return;
        }
        combat.markCombatUsedAction(subject.id() + ":101851");
        View chosen = game.getView(chosenId);
        if (!(chosen instanceof CardView cv) || cv.region() != Region.ASH_HEAP) {
            return;
        }
        findDirectlyPlayableCombatAction(game, combat, subject, cv).ifPresent(ga -> {
            cv.set(Attributes.REMOVE_FROM_GAME_WHEN_BURNED, true);
            cv.moveTo(Region.AS_IS_PLAYED);
            executeAshCombatCard(game, combat, subject, cv, ga);
            if (cv.region() != Region.IN_PLAY && cv.region() != Region.REMOVED) {
                cv.moveTo(Region.REMOVED);
            }
            game.reconcile();
        });
    }

    private static Optional<GameActionDefinition> findDirectlyPlayableCombatAction(
            Game game, CombatView combat, View subject, CardView cardView) {
        Card card = cardView.optionalCard().orElse(null);
        if (card == null) {
            return Optional.empty();
        }
        List<GameActionDefinition> actions = card.gameActions(game)
                .filter(ga -> ga.type() == GameActionType.COMBAT)
                .toList();
        for (GameActionDefinition ga : actions) {
            if (!ga.isAssignable(game, subject)) {
                continue;
            }
            CombatEffectDefinition ced = ga.combatEffectDefinition().orElse(null);
            if (ced != null && !ced.usableSteps().isEmpty() && !ced.usableSteps().contains(combat.step())) {
                continue;
            }
            int printedBlood = LibraryCombatHelpers.cardInt(card, Card.BLOOD_COST);
            int printedPool = LibraryCombatHelpers.cardInt(card, Card.POOL_COST);
            PlayerView ctrl = game.view().player(subject.controllerId());
            CardCostCalculator.EffectiveCost effCost = CardCostCalculator.effectiveCost(new CostContext(
                    game, card, cardView, GameActionType.COMBAT, subject, ctrl,
                    ga.effectLevel(), printedBlood, printedPool, 0, 0));
            if (subject.optionalInteger(Attributes.BLOOD, 0) < effCost.bloodCost()) {
                continue;
            }
            if (ctrl != null && ctrl.pool() < effCost.poolCost()) {
                continue;
            }
            if (ga.isUsable(game, subject)) {
                return Optional.of(ga);
            }
        }
        return Optional.empty();
    }

    private static void executeAshCombatCard(
            Game game, CombatView combat, View subject, CardView cardView, GameActionDefinition ga) {
        Card card = cardView.optionalCard().orElse(null);
        if (card != null) {
            int printedBlood = LibraryCombatHelpers.cardInt(card, Card.BLOOD_COST);
            int printedPool = LibraryCombatHelpers.cardInt(card, Card.POOL_COST);
            PlayerView ctrl = game.view().player(subject.controllerId());
            CardCostCalculator.EffectiveCost effCost = CardCostCalculator.effectiveCost(new CostContext(
                    game, card, cardView, GameActionType.COMBAT, subject, ctrl,
                    ga.effectLevel(), printedBlood, printedPool, 0, 0));
            if (effCost.bloodCost() > 0) {
                StandardGameActions.payBlood(subject, effCost.bloodCost());
            }
            if (effCost.poolCost() > 0 && ctrl != null) {
                StandardGameActions.payPool(game, ctrl, effCost.poolCost());
            }
            combat.recordPlayedCombatCard(subject.id(), card.id());
        }
        CombatEffectDefinition ced = ga.combatEffectDefinition().orElse(null);
        if (ced != null) {
            combat.recordPlayedCombatMode(subject.id(), ced.id());
            CombatEffectView.Builder eb = CombatEffectView.builder(game)
                    .combatId(combat.id())
                    .definitionId(ced.id())
                    .duration(ced.duration())
                    .usesRemaining(ced.initialUses())
                    .index(combat.nextEffectSequence())
                    .subjectId(subject.id())
                    .sourceCardId(cardView.id());
            if (card != null) {
                eb.cardId(card.id());
            }
            CombatEffectView created = eb.build();
            created.set(Attributes.PLAYED_ROUND, combat.round());
            if (!ga.requiredDisciplines().isEmpty()) {
                created.set(Attributes.EFFECT_USED_DISCIPLINES, String.join(",", ga.requiredDisciplines()));
            }
            combat.reconcile();
            ced.onAttach(game, combat, created);
            if (ced.strikeDefinition().isPresent()
                    && combat.step() == CombatStep.CHOOSE_STRIKES
                    && combat.declaredStrike(subject.id()).isEmpty()) {
                StrikeDefinition sd = ced.strikeDefinition().get();
                combat.chooseStrike(
                        subject.controllerId(),
                        sd.kind(),
                        null,
                        created.id(),
                        sd.id(),
                        sd.firstStrike(),
                        sd.continueActionAfterCombat());
            } else if (!ced.maneuverGrants().isEmpty()
                    && combat.step() == CombatStep.DETERMINE_RANGE
                    && !subject.id().equals(combat.lastManeuverMinionId().orElse(null))) {
                CombatRange curRange = combat.range();
                ced.maneuverGrants().stream()
                        .filter(g -> g.appliesTo(curRange) && g.isUsable(game, combat, subject, created))
                        .findFirst()
                        .ifPresent(g -> combat.declareManeuver(
                                subject.controllerId(),
                                created.id(),
                                g.grantId(),
                                g.direction().targetRange(curRange)));
            } else if (!ced.pressGrants().isEmpty()
                    && combat.step() == CombatStep.PRESS
                    && !subject.id().equals(combat.lastPressMinionId().orElse(null))
                    && !combat.isCannotPressThisRound(subject.id())) {
                boolean continuing = combat.pressContinues();
                ced.pressGrants().stream()
                        .filter(g -> g.appliesTo(continuing) && g.isUsable(game, combat, subject, created))
                        .findFirst()
                        .ifPresent(g -> combat.declarePress(
                                subject.controllerId(),
                                created.id(),
                                g.grantId(),
                                continuing ? PressDirection.END : PressDirection.CONTINUE));
            }
        }
    }

    // -------------------------------------------------------------------------
    // Street Cred (101882)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} successfully inflicted strictly more unprevented damage on the
     * opposing minion this round than the opposing minion inflicted on {@code subject}
     * ({@code Street Cred} {@code 101882}).
     *
     * @param game    current game instance
     * @param subject playing vampire view
     * @return {@code true} when {@code subject} inflicted more damage this round
     */
    public static boolean inflictedMoreDamageThanOpponent(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .filter(c -> c.damageInflictedThisRound(c.opposingMinionId(subject.id()))
                        > c.damageInflictedThisRound(subject.id()))
                .isPresent();
    }

    /**
     * Lists uncontrolled younger vampire entity UUIDs owned by {@code actor}'s controller for
     * {@code Street Cred} ({@code 101882}).
     *
     * @param game  current game instance
     * @param actor playing vampire view
     * @return list of younger uncontrolled vampire UUIDs
     */
    public static List<UUID> youngerUncontrolledIds(Game game, View actor) {
        if (game == null || actor == null) {
            return List.of();
        }
        int actorCap = LibraryCardSupport.capacityOf(actor);
        return game.view().player(actor.controllerId()).uncontrolled().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .filter(c -> LibraryCardSupport.capacityOf(c) < actorCap)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the target selection argument for {@code Street Cred} ({@code 101882}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument streetCredTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a younger vampire in your uncontrolled region")
                .entityTypes(EntityType.CARD)
                .regions(Region.UNCONTROLLED)
                .candidates(av -> youngerUncontrolledIds(av.game(), av.subject().orElse(null)))
                .build();
    }

    /**
     * Resolves {@code Street Cred} ({@code 101882}): moves {@code amount} blood from the blood
     * bank to the chosen younger vampire in the controller's uncontrolled region.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code Street Cred} combat effect view
     * @param amount blood amount ({@code 1} for {@code [pot]}, {@code 2} for {@code [POT]})
     */
    public static void attachStreetCred(Game game, CombatView combat, CombatEffectView eff, int amount) {
        eff.subject().ifPresent(s -> {
            s.markUsedThisTurn("101882");
            Optional<UUID> targetId = eff.optionalId(Attributes.TARGET_CARD)
                    .or(() -> game.view().currentGameAction()
                            .flatMap(ga -> ga.optionalId(Attributes.TARGET_CARD)));
            targetId.filter(game::hasView)
                    .map(game::getView)
                    .ifPresent(unc -> unc.set(
                            Attributes.BLOOD,
                            unc.optionalInteger(Attributes.BLOOD, 0) + amount));
        });
    }

    // -------------------------------------------------------------------------
    // Strike at the True Flesh (101885)
    // -------------------------------------------------------------------------

    /**
     * Attaches {@code Strike at the True Flesh} ({@code 101885}) to the declared melee weapon and
     * applies its modifier to any already-queued packets from that weapon.
     *
     * @param game        current game instance
     * @param combat      active combat view
     * @param eff         attached {@code Strike at the True Flesh} combat effect view
     * @param bonusDamage {@code 0} for {@code [qui]}, {@code 1} for {@code [QUI]}
     */
    public static void attachStrikeAtTheTrueFlesh(
            Game game, CombatView combat, CombatEffectView eff, int bonusDamage) {
        eff.subjectId().ifPresent(sid -> combat.declaredStrike(sid)
                .filter(ds -> ds.kind() == StrikeKind.WEAPON_STRIKE)
                .flatMap(DeclaredStrike::optionalWeaponCardId)
                .ifPresent(wid -> {
                    eff.set(Attributes.TARGET_CARD, wid);
                    applyStrikeAtTheTrueFleshOnDamageQueued(combat, eff, bonusDamage);
                }));
    }

    /**
     * Applies {@code Strike at the True Flesh} ({@code 101885}) to pending packets queued by the
     * targeted melee weapon across First Strikes, normal strikes, and additional strikes: adds
     * {@code bonusDamage} to non-self packets with {@code initialAmount > 0} ({@code [RTR 19960221]})
     * and marks {@link DamageType#NORMAL} packets {@code onlyEquipmentOrStrikePreventable},
     * preserving all packet metadata.
     *
     * @param combat      active combat view
     * @param eff         attached {@code Strike at the True Flesh} combat effect view
     * @param bonusDamage {@code 0} for {@code [qui]}, {@code 1} for {@code [QUI]}
     */
    public static void applyStrikeAtTheTrueFleshOnDamageQueued(
            CombatView combat, CombatEffectView eff, int bonusDamage) {
        UUID wid = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        UUID sid = eff.subjectId().orElse(null);
        if (wid == null || sid == null) {
            return;
        }
        for (DamagePacket p : List.copyOf(combat.pendingDamagePackets())) {
            if ((wid.equals(p.weaponEntityId()) || wid.equals(p.sourceEntityId()))
                    && !sid.equals(p.targetMinionId())
                    && p.initialAmount() > 0) {
                String pktKey = "satf_pkt_" + p.packetId();
                if (!eff.isUsedInCombatRound(pktKey)) {
                    eff.markUsedInCombatRound(pktKey);
                    DamagePacket updated = p;
                    if (bonusDamage > 0) {
                        updated = updated.withInitialAmount(updated.initialAmount() + bonusDamage);
                    }
                    if (updated.damageType() == DamageType.NORMAL) {
                        updated = updated.withOnlyEquipmentOrStrikePreventable(true);
                    }
                    if (updated != p) {
                        combat.updateDamagePacket(updated);
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Stunt Cycle (101888)
    // -------------------------------------------------------------------------

    /**
     * Builds the {@code Stunt Cycle} ({@code 101888}) strike combat effect: long-range
     * {@link DamageSourceKind#MINION} strike dealing {@code dmg}R normal damage, attaching a
     * {@link CombatEffectDuration#STRIKE} self-prevention sub-effect during strike resolution
     * (never preventing opposing First Strikes or leaking across passes), and granting an opposing
     * minion with Celerity an optional 1-blood prevent-all {@link CombatEffectDuration#STRIKE}
     * grant ({@code [ANK 20210226]}).
     *
     * @param defId          strike combat effect definition ID
     * @param dmg            strike damage ({@code 3} for {@code [pot]}, {@code 4} for {@code [POT]})
     * @param selfPrevDefId  self-prevention sub-effect definition ID ({@code "101888:self_prev_1"} / {@code _2})
     * @param celPrevDefId   opposing Celerity prevention sub-effect definition ID ({@code "101888:cel_prevent"})
     * @return configured {@link CombatEffectDefinition}
     */
    public static CombatEffectDefinition stuntCycleEffect(
            String defId, int dmg, String selfPrevDefId, String celPrevDefId) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(CombatRange.LONG)
                        .fixedDamage(dmg)
                        .damageType(DamageType.NORMAL)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            CombatCardHelpers.attachCombatSubEffect(
                                    game, combat, selfPrevDefId, CombatEffectDuration.STRIKE, striker.id(), 1);
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null) {
                                return;
                            }
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(oppId)
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId("101888")
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(dmg)
                                    .build());
                            if (game.hasView(oppId)) {
                                View opp = game.getView(oppId);
                                DisciplineLevel cel = opp.enumValue(
                                        Disciplines.CELERITY, DisciplineLevel.class, DisciplineLevel.NONE).value();
                                if (cel != null && cel != DisciplineLevel.NONE
                                        && opp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    CombatCardHelpers.attachCombatSubEffect(
                                            game, combat, celPrevDefId, CombatEffectDuration.STRIKE, oppId, 1);
                                }
                            }
                        })
                        .build())
                .build();
    }

    // -------------------------------------------------------------------------
    // Stutter-Step (101889)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} may play {@code Stutter-Step [CEL]} ({@code 101889}): close
     * range, initial strike pass only ({@code strikePass() == 0}), and both
     * {@link StrikeKind#HAND_STRIKE} and {@link StrikeKind#DODGE} are individually legal
     * ({@code [LSJ 20010919]}).
     *
     * @param game    current game instance
     * @param subject ready superior Celerity vampire view
     * @return {@code true} when usable
     */
    public static boolean canPlayStutterStepSuperior(Game game, View subject) {
        if (game == null || subject == null || !isReady().test(game, subject)) {
            return false;
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id())
                        && c.range() == CombatRange.CLOSE
                        && c.strikePass() == 0)
                .filter(c -> c.strikeRestrictionReason(
                        subject.id(),
                        StrikeCandidate.builder(StrikeKind.HAND_STRIKE)
                                .allowedRanges(CombatRange.CLOSE)
                                .build()).isEmpty())
                .filter(c -> c.strikeRestrictionReason(
                        subject.id(),
                        StrikeCandidate.builder(StrikeKind.DODGE)
                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                .build()).isEmpty())
                .isPresent();
    }

    /**
     * Marks the playing vampire as having dodged in the current strike pass for
     * {@code Stutter-Step [CEL]} ({@code 101889}) so {@link CombatView} genuinely dodges opposing
     * First Strikes, normal strikes, steal-blood, and non-damage strikes ({@code [ANK 20180913-1]})
     * while simultaneously resolving its hand strike.
     *
     * @param combat active combat view
     * @param eff    attached {@code Stutter-Step [CEL]} combat effect view
     */
    public static void attachStutterStepSuperior(CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> combat.set(
                combat.isActingMinion(sid) ? Attributes.ACTING_DODGED : Attributes.DEFENDING_DODGED,
                true));
    }

    // -------------------------------------------------------------------------
    // Summon Spirit Beast (101899)
    // -------------------------------------------------------------------------

    /**
     * Computes the variable blood cost {@code X} for {@code Summon Spirit Beast} ({@code 101899})
     * from the selected card UUIDs stored in {@link Attributes#TARGET_CARD} (supports {@code X = 0}
     * per {@code [LSJ 20030502]}).
     *
     * @param av resolving {@link GameActionView}
     * @return non-negative count {@code X}
     */
    public static int summonSpiritBeastVariableCost(GameActionView av) {
        if (av == null) {
            return 0;
        }
        Optional<String> raw = av.optionalString(Attributes.TARGET_CARD);
        if (raw.isPresent()) {
            return parseUuidList(raw.get()).size();
        }
        return Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0));
    }

    /**
     * Computes the maximum affordable {@code X} up to {@code maxCandidates} for
     * {@code Summon Spirit Beast} ({@code 101899}), honoring blood-cost modifiers.
     */
    private static int maxAffordableSummonSpiritBeastX(GameActionView av, int maxCandidates) {
        if (av == null || maxCandidates <= 0) {
            return 0;
        }
        View subject = av.subject().orElse(null);
        if (subject == null) {
            return 0;
        }
        int availBlood = subject.optionalInteger(Attributes.BLOOD, 0);
        View provider = av.provider().orElse(null);
        Card card = provider != null ? provider.optionalCard().orElse(null) : null;
        if (card == null) {
            return Math.min(maxCandidates, availBlood);
        }
        PlayerView ctrl = av.game().view().player(subject.controllerId());
        GameActionType type = av.definition().type();
        String level = av.definition().effectLevel();
        for (int x = maxCandidates; x >= 1; x--) {
            CardCostCalculator.EffectiveCost cost = CardCostCalculator.effectiveCost(new CostContext(
                    av.game(), card, provider, type, subject, ctrl, level, 0, 0, x, 0));
            if (availBlood >= cost.bloodCost()) {
                return x;
            }
        }
        return 0;
    }

    /**
     * Builds the multi-select hand-discard argument for {@code Summon Spirit Beast [ani]}
     * ({@code 101899}), allowing {@code X = 0} ({@code [LSJ 20030502]}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument summonSpiritBeastDiscardArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose cards from your hand to discard")
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .selections(0, 20)
                .maxSelections(av -> {
                    UUID provId = av.providerId().orElse(null);
                    PlayerView ctrl = av.game().view().player(av.controllerId());
                    int count = ctrl == null ? 0 : (int) ctrl.hand().stream()
                            .filter(c -> !c.id().equals(provId))
                            .count();
                    return maxAffordableSummonSpiritBeastX(av, count);
                })
                .candidates(av -> {
                    UUID provId = av.providerId().orElse(null);
                    PlayerView ctrl = av.game().view().player(av.controllerId());
                    if (ctrl == null) {
                        return List.of();
                    }
                    return ctrl.hand().stream()
                            .filter(c -> !c.id().equals(provId))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Builds the multi-select ash-heap animal retainer argument for
     * {@code Summon Spirit Beast [spi]/[SPI]} ({@code 101899}), allowing {@code X = 0}
     * ({@code [LSJ 20030502]}) and enforcing {@link Attributes#CANNOT_HAVE_EQUIPMENT_OR_RETAINERS}.
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument summonSpiritBeastRetainerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose animal retainers from your ash heap to move to this vampire")
                .entityTypes(EntityType.CARD)
                .regions(Region.ASH_HEAP)
                .selections(0, 20)
                .maxSelections(av -> {
                    View subject = av.subject().orElse(null);
                    if (subject == null
                            || subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                        return 0;
                    }
                    PlayerView ctrl = av.game().view().player(subject.controllerId());
                    int count = ctrl == null ? 0 : (int) ctrl.ashHeap().stream()
                            .filter(CombatShard5StubHelpers::isAnimalRetainer)
                            .count();
                    return maxAffordableSummonSpiritBeastX(av, count);
                })
                .candidates(av -> {
                    View subject = av.subject().orElse(null);
                    if (subject == null
                            || subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                        return List.of();
                    }
                    PlayerView ctrl = av.game().view().player(subject.controllerId());
                    if (ctrl == null) {
                        return List.of();
                    }
                    return ctrl.ashHeap().stream()
                            .filter(CombatShard5StubHelpers::isAnimalRetainer)
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Resolves {@code Summon Spirit Beast [ani]} ({@code 101899}): discards the chosen cards from
     * the controller's hand to the ash heap.
     *
     * @param game current game instance
     * @param eff  attached {@code Summon Spirit Beast [ani]} combat effect view
     */
    public static void resolveSummonSpiritBeastDiscard(Game game, CombatEffectView eff) {
        PlayerView ctrl = game.view().player(eff.controllerId());
        if (ctrl == null) {
            return;
        }
        List<UUID> selected = parseUuidList(eff.optionalString(Attributes.TARGET_CARD).orElse(""));
        for (UUID cid : selected) {
            if (game.hasView(cid)) {
                View card = game.getView(cid);
                if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND) {
                    card.moveTo(Region.ASH_HEAP);
                }
            }
        }
        ctrl.reconcile();
        game.reconcile();
    }

    /**
     * Resolves {@code Summon Spirit Beast [spi]/[SPI]} ({@code 101899}) in either Combat or
     * Reaction: moves the chosen animal retainers from the controller's ash heap onto
     * {@code subject} at inferior level (if discipline-requiring), sets starting life, syncs
     * provided actions, checks contestation, burns 0-life retainers immediately, and tags
     * {@link Attributes#SUMMON_SPIRIT_BEAST_EXPIRY} for delayed end-of-minion-phase burn.
     *
     * @param game           current game instance
     * @param subject        receiving vampire view
     * @param rawSelectedIds comma-separated chosen retainer UUIDs
     * @param superior       {@code true} for {@code [SPI]}, {@code false} for {@code [spi]}
     */
    public static void resolveSummonSpiritBeastRetainers(
            Game game, View subject, String rawSelectedIds, boolean superior) {
        if (game == null || subject == null
                || subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return;
        }
        UUID ctrlId = subject.controllerId();
        String expiry;
        if (!superior) {
            expiry = "CURRENT";
        } else if (game.view().phase() == Phase.MINION
                && Objects.equals(game.view().activePlayerId(), ctrlId)) {
            expiry = "NEXT_AFTER:" + ctrlId;
        } else {
            expiry = "NEXT:" + ctrlId;
        }
        List<UUID> selected = parseUuidList(rawSelectedIds);
        for (UUID rid : selected) {
            if (!game.hasView(rid)) {
                continue;
            }
            View r = game.getView(rid);
            if (!isAnimalRetainer(r)
                    || r.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                continue;
            }
            r.moveTo(Region.IN_PLAY);
            r.set(Attributes.CONTROLLER, ctrlId);
            Card card = r.optionalCard().orElse(null);
            if (card != null && cardRequiresAnyDiscipline(card)) {
                r.set(Attributes.EFFECT_LEVEL, DisciplineLevel.INFERIOR.name());
            }
            int startingLife = LibraryCardSupport.startingLifeOf(r);
            r.set(Attributes.LIFE, startingLife);
            r.set(Attributes.SUMMON_SPIRIT_BEAST_EXPIRY, expiry);
            subject.attachView(r);
            r.syncProvidedGameActions();
            game.checkContest(r);
            if (startingLife <= 0 && r.isInPlay()) {
                StandardGameActions.burnPermanentToAshHeap(game, r);
            }
        }
        subject.reconcile();
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl != null) {
            ctrl.reconcile();
        }
        game.reconcile();
    }

    private static boolean cardRequiresAnyDiscipline(Card card) {
        if (card == null) {
            return false;
        }
        for (String key : ALL_DISCIPLINE_KEYS) {
            String raw = card.get(key);
            if (raw != null && !raw.isBlank() && !"NONE".equalsIgnoreCase(raw.trim())) {
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Supernatural Resistance (101906)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} has at least 3 in-play, uncontested {@code Orun}
     * ({@code 101331}) cards attached, with at least one unlocked.
     *
     * @param subject Laibon vampire view
     * @return {@code true} when Orun requirement and lock cost can be paid
     */
    public static boolean hasThreeOrunAndUnlocked(View subject) {
        if (subject == null) {
            return false;
        }
        long inPlayUncontested = subject.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && ORUN_CARD_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        return inPlayUncontested >= 3
                && LibraryCardSupport.findUnlockedAttachedByCardId(subject, ORUN_CARD_ID).isPresent();
    }

    /**
     * Tests whether the cancel-window parent action is an action card (including Political Action,
     * Ally, and Retainer per {@code [ANK 20200813-2]}) targeting {@code subject} that requires a
     * discipline other than {@code [cel]} or {@code [pot]}.
     *
     * @param game    current game instance
     * @param subject ready-to-react Laibon vampire view
     * @return {@code true} when cancelable as a reaction
     */
    public static boolean isSupernaturalResistanceActionTarget(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null || parent.definition().type() != GameActionType.ACTION) {
            return false;
        }
        Card card = LibraryCardSupport.cancelWindowCard(parent).orElse(null);
        if (card == null
                || !CardRequirements.gameActionUsesAnyDiscipline(parent, ALL_DISCIPLINE_KEYS)
                || CardRequirements.gameActionUsesAnyDiscipline(parent, SUPERNATURAL_EXCLUDED_DISCIPLINES)) {
            return false;
        }
        boolean isActionType = SUPERNATURAL_ACTION_TYPES.stream()
                .anyMatch(t -> LibraryCardSupport.hasCardType(card, t));
        if (!isActionType) {
            return false;
        }
        return subject.id().equals(parent.optionalId(Attributes.TARGET_MINION).orElse(null))
                || subject.id().equals(parent.optionalId(Attributes.TARGET_CARD).orElse(null));
    }

    /**
     * Tests whether the cancel-window parent action is an opposing combat strike card requiring a
     * discipline other than {@code [cel]} or {@code [pot]}.
     *
     * @param game    current game instance
     * @param subject ready Laibon vampire in combat
     * @return {@code true} when cancelable in combat
     */
    public static boolean isSupernaturalResistanceStrikeTarget(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        if (!CombatCardHelpers.opposingPlayingStrikeCard().test(game, subject)) {
            return false;
        }
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null || LibraryCardSupport.cancelWindowCard(parent).isEmpty()) {
            return false;
        }
        return CardRequirements.gameActionUsesAnyDiscipline(parent, ALL_DISCIPLINE_KEYS)
                && !CardRequirements.gameActionUsesAnyDiscipline(parent, SUPERNATURAL_EXCLUDED_DISCIPLINES);
    }

    /**
     * Resolves {@code Supernatural Resistance} ({@code 101906}): locks an unlocked uncontested
     * {@code Orun} ({@code 101331}) on {@code subject} and cancels the parent action.
     *
     * @param game current game instance
     * @param av   resolving cancel-window {@link GameActionView}
     */
    public static void resolveSupernaturalResistanceCancel(Game game, GameActionView av) {
        av.subject()
                .flatMap(s -> LibraryCardSupport.findUnlockedAttachedByCardId(s, ORUN_CARD_ID))
                .ifPresent(orun -> orun.set(Attributes.LOCKED, true));
        av.cancelParent();
    }

    // -------------------------------------------------------------------------
    // Sword of the Righteous (101921)
    // -------------------------------------------------------------------------

    /**
     * Builds the melee-weapon selection argument for {@code Sword of the Righteous}
     * ({@code 101921}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument swordOfTheRighteousWeaponArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose one of this vampire's melee weapons")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject()
                        .map(s -> meleeWeaponsOn(s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Attaches {@code Sword of the Righteous} ({@code 101921}): ensures {@link Attributes#TARGET_CARD}
     * is bound to the chosen melee weapon and marks the once-per-combat usage token.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code Sword of the Righteous} combat effect view
     */
    public static void attachSwordOfTheRighteous(Game game, CombatView combat, CombatEffectView eff) {
        eff.subject().ifPresent(subject -> {
            combat.markCombatUsedAction(subject.id() + ":101921");
            if (eff.optionalId(Attributes.TARGET_CARD).isEmpty()) {
                meleeWeaponsOn(subject).stream()
                        .findFirst()
                        .ifPresent(w -> eff.set(Attributes.TARGET_CARD, w.id()));
            }
            applySwordOfTheRighteousOnDamageQueued(combat, eff);
        });
    }

    /**
     * Adds {@code +1} damage to every unbuffed non-self pending damage packet queued by the chosen
     * {@code Sword of the Righteous} ({@code 101921}) melee weapon across First Strikes, normal
     * strikes, and additional strikes, skipping 0-damage strikes ({@code [RTR 19960221]}) and
     * preserving all packet metadata ({@code [TOM 19960225]}).
     *
     * @param combat active combat view
     * @param eff    attached {@code Sword of the Righteous} combat effect view
     */
    public static void applySwordOfTheRighteousOnDamageQueued(CombatView combat, CombatEffectView eff) {
        UUID wid = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        UUID sid = eff.subjectId().orElse(null);
        if (wid == null || sid == null) {
            return;
        }
        for (DamagePacket p : List.copyOf(combat.pendingDamagePackets())) {
            if ((wid.equals(p.weaponEntityId()) || wid.equals(p.sourceEntityId()))
                    && !sid.equals(p.targetMinionId())
                    && p.initialAmount() > 0) {
                String pktKey = "sotr_pkt_" + p.packetId();
                if (!eff.isUsedInCombatRound(pktKey)) {
                    eff.markUsedInCombatRound(pktKey);
                    combat.updateDamagePacket(p.withInitialAmount(p.initialAmount() + 1));
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Sympathetic Agony (101923)
    // -------------------------------------------------------------------------

    /**
     * Applies {@code Sympathetic Agony}'s ({@code 101923}) round lockouts against the opposing
     * minion whenever this vampire has taken unprevented damage this round: forbids opposing press
     * this round and, at superior {@code [CHI][FOR]}, attaches the {@code 101923:opp_no_add}
     * round sub-effect targeting the opposing minion so the opponent cannot use additional strikes
     * this round ({@code [LSJ 20011214-5]}).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param eff      attached {@code Sympathetic Agony} combat effect view
     * @param superior {@code true} for {@code [CHI][FOR]}, {@code false} for {@code [chi][for]}
     */
    public static void applySympatheticAgonyLockout(
            Game game, CombatView combat, CombatEffectView eff, boolean superior) {
        eff.subjectId().ifPresent(sid -> {
            if (combat.damageInflictedThisRound(sid) <= 0) {
                return;
            }
            UUID oppId = combat.opposingMinionId(sid);
            if (oppId == null) {
                return;
            }
            if (combat.isActingMinion(oppId)) {
                combat.set(Attributes.ACTING_CANNOT_PRESS_ROUND, true);
            } else {
                combat.set(Attributes.DEFENDING_CANNOT_PRESS_ROUND, true);
            }
            if (superior) {
                boolean alreadyAttached = combat.attachedEffects().stream()
                        .anyMatch(e -> "101923:opp_no_add".equals(e.definitionId())
                                && oppId.equals(e.subjectId().orElse(null)));
                if (!alreadyAttached) {
                    CombatCardHelpers.attachCombatSubEffect(
                            game, combat, "101923:opp_no_add", CombatEffectDuration.ROUND, oppId, -1);
                }
            }
        });
    }
}
