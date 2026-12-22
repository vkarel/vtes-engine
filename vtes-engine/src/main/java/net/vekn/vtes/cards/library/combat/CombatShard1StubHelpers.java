package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.CombatContinuationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Helper implementations for complex cards and stubs in Combat Shard 1 ({@link CombatCardsAtoB}).
 */
public final class CombatShard1StubHelpers {

    private CombatShard1StubHelpers() {
    }

    /**
     * Cleanly removes a vampire from the game (for {@code Abandoning the Flesh} {@code 100005}):
     * burns attached cards to their owners' Ash Heaps, clears transient in-play counters and
     * provided game actions, moves the vampire to {@link Region#REMOVED}, and reconciles.
     *
     * @param game the current game instance
     * @param vamp the vampire view being removed from the game
     */
    public static void removeVampireFromGame(Game game, View vamp) {
        if (game == null || vamp == null) {
            return;
        }
        UUID controllerId = vamp.optionalId(Attributes.CONTROLLER).orElse(null);
        for (View attached : List.copyOf(vamp.attachedViews())) {
            StandardGameActions.burnPermanentToAshHeap(game, attached);
        }
        vamp.set(Attributes.BLOOD, 0);
        vamp.set(Attributes.LOCKED, false);
        vamp.set(Attributes.CONTESTED, false);
        vamp.set(Attributes.CONTESTED_IN_PLAY, false);
        vamp.set(Attributes.ATTACHED_TO, (UUID) null);
        vamp.moveTo(Region.REMOVED);
        vamp.syncProvidedGameActions();
        if (controllerId != null && game.hasView(controllerId)) {
            game.view().player(controllerId).reconcile();
        }
        game.reconcile();
    }

    /**
     * Returns {@code true} if {@code controllerId} already controls an in-play copy of
     * {@code Abandoning the Flesh} ({@code 100005}).
     *
     * @param game         the current game instance
     * @param controllerId Methuselah UUID to check
     * @return {@code true} when an in-play copy is already controlled
     */
    public static boolean controlsAbandoningTheFlesh(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> "100005".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .anyMatch(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
    }

    /**
     * Puts {@code Abandoning the Flesh} ({@code 100005}) into play under {@code controllerId}
     * (if not already controlling one) and syncs its provided bleed-bonus action.
     *
     * @param game         the current game instance
     * @param controllerId Methuselah UUID putting the card in play
     * @param card         card view to move into play
     */
    public static void putAbandoningTheFleshInPlay(Game game, UUID controllerId, View card) {
        if (game == null || controllerId == null || card == null) {
            return;
        }
        if (!controlsAbandoningTheFlesh(game, controllerId)) {
            card.set(Attributes.CONTROLLER, controllerId);
            card.moveTo(Region.IN_PLAY);
            card.syncProvidedGameActions();
            if (game.hasView(controllerId)) {
                game.view().player(controllerId).reconcile();
            }
            game.reconcile();
        }
    }

    /**
     * Returns {@code true} if the opposing combatant is currently playing {@code Amaranth}
     * ({@code 100043}) in {@link GameWindow#CANCEL_WINDOW} targeting {@code subject}
     * ({@code [LSJ 19970224]} burn-replacement window).
     *
     * @param game    the current game instance
     * @param subject candidate victim vampire view
     * @return {@code true} when {@code subject} is the target of a resolving {@code Amaranth}
     */
    public static boolean isBeingAmaranthanedInCancelWindow(Game game, View subject) {
        if (game == null || subject == null || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            return false;
        }
        if (game.view().currentReferendum().isPresent()) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(subject.id());
        GameActionView currentGa = game.view().currentGameAction().orElse(null);
        if (currentGa == null || !oppId.equals(currentGa.subjectId().orElse(null))) {
            return false;
        }
        String playedCardId = currentGa.provider()
                .flatMap(v -> v.optionalString(Attributes.CARD_ID))
                .orElse(null);
        return "100043".equals(playedCardId);
    }

    /**
     * Returns {@code true} if {@code striker} can legally receive the Discipline master card
     * {@code discCard} (e.g., does not already have superior in that Discipline per
     * {@code [LSJ 20011205-2]}).
     *
     * @param game     the current game instance
     * @param striker  the stealing vampire view
     * @param discCard the attached Discipline master card view
     * @return {@code true} when {@code striker} can legally receive {@code discCard}
     */
    public static boolean canStealDisciplineMaster(Game game, View striker, View discCard) {
        if (game == null || striker == null || discCard == null) {
            return false;
        }
        Card card = discCard.optionalCard().orElse(null);
        if (card == null || !card.isDisciplineMaster()) {
            return false;
        }
        String granted = card.get(Card.DISCIPLINE_GRANTED);
        return granted == null || granted.isBlank()
                || canReceiveDisciplineMaster(granted).test(game, striker);
    }

    /**
     * Builds the optional Discipline master card choice argument for {@code Absorb the Mind [MYT]}
     * ({@code 100013}), enforcing {@code [LSJ 20011205-2]} ({@code canReceiveDisciplineMaster}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument absorbTheMindDisciplineArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a Discipline master card to steal from the opposing vampire (optional)")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> {
                    Game game = av.game();
                    View striker = av.subject().orElse(null);
                    if (striker == null) {
                        return List.of();
                    }
                    return CombatCardHelpers.opposingCombatant(game, striker)
                            .filter(opp -> isVampire().test(game, opp))
                            .map(opp -> opp.attachedViews().stream()
                                    .filter(a -> a.isInPlay() && !a.isContested())
                                    .filter(a -> canStealDisciplineMaster(game, striker, a))
                                    .map(View::id)
                                    .toList())
                            .orElse(List.of());
                })
                .build();
    }

    /**
     * Lists eligible melee weapon cards in {@code subject}'s controller's hand for
     * {@code Angel's Gift} ({@code 102349}), respecting equipment prohibitions, unique rules,
     * assignability, and {@link CardCostCalculator} effective cost.
     *
     * @param game       the current game instance
     * @param subject    the Salubri vampire playing {@code Angel's Gift}
     * @param excludeId  optional card entity UUID of {@code Angel's Gift} itself to exclude
     * @return list of eligible melee weapon {@link CardView}s in hand
     */
    public static List<CardView> eligibleAngelsGiftHandMeleeWeapons(Game game, View subject, UUID excludeId) {
        if (game == null || subject == null
                || subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return List.of();
        }
        UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView player = game.view().player(ctrlId);
        if (player == null) {
            return List.of();
        }
        return player.hand().stream()
                .filter(c -> !c.id().equals(excludeId))
                .filter(c -> isEligibleAngelsGiftWeapon(game, subject, player, c))
                .toList();
    }

    private static boolean isEligibleAngelsGiftWeapon(Game game, View subject, PlayerView player, CardView cardView) {
        Card card = cardView.optionalCard().orElse(null);
        if (card == null || !"Equipment".equals(card.get(Card.TYPE))) {
            return false;
        }
        boolean isMelee = card.weaponDefinition()
                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                .orElse(false);
        if (!isMelee) {
            return false;
        }
        if (card.isUnique() && game.views()
                .anyMatch(v -> v.isInPlay() && card.id().equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
            return false;
        }
        if (card.gameActions(game).noneMatch(ga -> ga.isAssignable(game, subject))) {
            return false;
        }
        int poolCost = LibraryCombatHelpers.cardInt(card, Card.POOL_COST);
        int bloodCost = LibraryCombatHelpers.cardInt(card, Card.BLOOD_COST);
        CostContext ctx = new CostContext(
                game, card, cardView, GameActionType.ACTION, subject, player, null,
                bloodCost, poolCost, 0, 0);
        return CardCostCalculator.canPayEffectiveCost(ctx);
    }

    /**
     * Resolves {@code Angel's Gift} ({@code 102349}) equip mode using {@link CardCostCalculator},
     * syncing provided game actions and reconciling after attachment.
     *
     * @param game the current game instance
     * @param av   the resolving {@link GameActionView}
     */
    public static void resolveAngelsGiftEquip(Game game, GameActionView av) {
        View subject = av.subject().orElse(null);
        if (subject == null || subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return;
        }
        UUID weaponId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (weaponId == null || !game.hasView(weaponId)) {
            return;
        }
        View weapon = game.getView(weaponId);
        Card staticCard = weapon.optionalCard().orElse(null);
        PlayerView player = av.controller() instanceof PlayerView p ? p : game.view().player(subject.controllerId());
        if (staticCard != null && player != null) {
            int poolCost = LibraryCombatHelpers.cardInt(staticCard, Card.POOL_COST);
            int bloodCost = LibraryCombatHelpers.cardInt(staticCard, Card.BLOOD_COST);
            CostContext ctx = new CostContext(
                    game, staticCard, weapon, GameActionType.ACTION, subject, player, null,
                    bloodCost, poolCost, 0, 0);
            var effective = CardCostCalculator.effectiveCost(ctx);
            if (effective.bloodCost() > 0) {
                StandardGameActions.payBlood(subject, effective.bloodCost());
            }
            if (effective.poolCost() > 0) {
                StandardGameActions.payPool(game, player, effective.poolCost());
            }
        }
        weapon.moveTo(Region.IN_PLAY);
        subject.attachView(weapon);
        game.checkContest(weapon);
        weapon.syncProvidedGameActions();
        subject.reconcile();
        if (player != null) {
            player.reconcile();
        }
        game.reconcile();
        String weaponName = staticCard != null ? staticCard.name() : "weapon";
        game.view().appendActionLogDetail(
                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                "equipped " + weaponName);
    }

    /**
     * Handles {@code Armor of Vitality [FOR]} ({@code 100089}) weapon destruction when damage
     * from an opposing melee weapon is actually prevented.
     *
     * @param game            the current game instance
     * @param combat          the active combat view
     * @param effect          the attached prevention combat effect view
     * @param packet          the damage packet before prevention
     * @param preventedAmount positive amount prevented
     */
    public static void burnPreventedMeleeWeapon(
            Game game, CombatView combat, CombatEffectView effect, DamagePacket packet, int preventedAmount) {
        if (preventedAmount <= 0 || packet.sourceKind() != DamageSourceKind.MINION) {
            return;
        }
        UUID subjectId = effect.subjectId().orElse(null);
        if (subjectId == null) {
            return;
        }
        UUID oppId = combat.opposingMinionId(subjectId);
        if (!game.hasView(oppId)) {
            return;
        }
        View opp = game.getView(oppId);
        View weapon = null;
        if (packet.weaponEntityId() != null && game.hasView(packet.weaponEntityId())) {
            View candidate = game.getView(packet.weaponEntityId());
            if (candidate.isInPlay() && !candidate.isContested()
                    && oppId.equals(candidate.optionalId(Attributes.ATTACHED_TO).orElse(null))
                    && isMeleeWeaponView(candidate)) {
                weapon = candidate;
            }
        }
        if (weapon == null && packet.sourceCardId() != null) {
            weapon = opp.attachedViews().stream()
                    .filter(att -> att.isInPlay() && !att.isContested()
                            && packet.sourceCardId().equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                            && isMeleeWeaponView(att))
                    .findFirst()
                    .orElse(null);
        }
        if (weapon != null) {
            StandardGameActions.burnPermanentToAshHeap(game, weapon);
        }
    }

    /**
     * Returns {@code true} if {@code view} is backed by a {@link WeaponDefinition} of type
     * {@link WeaponDefinition.WeaponType#MELEE}.
     *
     * @param view candidate equipment view
     * @return {@code true} when {@code view} is a melee weapon
     */
    public static boolean isMeleeWeaponView(View view) {
        return view != null && view.optionalCard()
                .flatMap(Card::weaponDefinition)
                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                .orElse(false);
    }

    /**
     * Builds the target-choice argument for {@code Autonomic Mastery [dom]} ({@code 100117}):
     * chooses the opposing non-wraith ally or a non-wraith retainer on the opposing minion.
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument autonomicMasteryTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an opposing non-wraith ally or non-wraith retainer to burn")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.IN_PLAY)
                .candidates(av -> {
                    Game game = av.game();
                    View subject = av.subject().orElse(null);
                    if (subject == null) {
                        return List.of();
                    }
                    View opp = CombatCardHelpers.opposingCombatant(game, subject).orElse(null);
                    if (opp == null) {
                        return List.of();
                    }
                    List<UUID> targets = new ArrayList<>();
                    if (isAlly().test(game, opp) && !CombatCardHelpers.isSubtype(opp, "Wraith")) {
                        targets.add(opp.id());
                    }
                    for (View ret : CombatCardHelpers.retainersOf(opp)) {
                        if (!CombatCardHelpers.isSubtype(ret, "Wraith")) {
                            targets.add(ret.id());
                        }
                    }
                    return targets;
                })
                .build();
    }

    /**
     * Builds a melee weapon strike bonus action (used by {@code Blessed Blade} {@code 100180}),
     * honoring committed maneuver weapons ({@code [ANK 20180704]}), weapon restrictions/caps/
     * suppression, and {@code [RTR 19960221]} (never fabricates damage on 0-damage weapons).
     *
     * @param defId      combat effect definition identifier
     * @param bonus      positive damage bonus added to weapon strike damage packets
     * @param assignable assignability predicate
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder blessedBladeMeleeStrikeAction(
            String defId, int bonus, BiPredicate<Game, View> assignable) {
        BiPredicate<Game, View> hasLegalMelee = (game, subject) -> !eligibleMeleeWeaponsForStrike(game, subject).isEmpty();
        return GameActionDefinitionBuilder.create()
                .combat(CombatEffectDefinition.builder(defId)
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .initialUses(1)
                        .allowsCommittedMeleeWeapon(true)
                        .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                                .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    UUID weaponId = source != null
                                            ? source.optionalId(Attributes.TARGET_CARD).orElse(null)
                                            : null;
                                    if (weaponId == null) {
                                        List<UUID> eligible = eligibleMeleeWeaponsForStrike(game, striker);
                                        if (!eligible.isEmpty()) {
                                            weaponId = eligible.getFirst();
                                        }
                                    }
                                    if (weaponId == null || !game.hasView(weaponId)
                                            || combat.isWeaponForbidden(striker.id())) {
                                        return;
                                    }
                                    View weapon = game.getView(weaponId);
                                    if (!weapon.isInPlay() || weapon.isContested()
                                            || weapon.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                                            || !striker.id().equals(weapon.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                        return;
                                    }
                                    WeaponDefinition weaponDef = weapon.optionalCard()
                                            .flatMap(Card::weaponDefinition)
                                            .orElse(null);
                                    if (weaponDef == null
                                            || weaponDef.weaponType() != WeaponDefinition.WeaponType.MELEE) {
                                        return;
                                    }
                                    if (weaponDef.oncePerRound()) {
                                        combat.markWeaponUsedThisRound(weaponId);
                                    }
                                    if (weaponDef.oncePerCombat()) {
                                        combat.markWeaponUsedThisCombat(weaponId);
                                    }
                                    List<DamagePacket> snapshot = combat.pendingDamagePackets();
                                    DeclaredStrike effectiveOpp = (opposing.kind() == StrikeKind.DODGE
                                            && net.vekn.vtes.effects.CombatModifier.isWeaponStrikeUndodgeable(
                                            game, combat, striker, weaponDef))
                                            ? DeclaredStrike.none()
                                            : opposing;
                                    weaponDef.strike().resolve(game, combat, striker, weapon, declared, effectiveOpp);
                                    if (combat.isWeaponDamageSuppressedThisRound(striker.id())) {
                                        List<DamagePacket> after = combat.pendingDamagePackets();
                                        List<DamagePacket> kept = new ArrayList<>(snapshot);
                                        for (int i = snapshot.size(); i < after.size(); i++) {
                                            DamagePacket p = after.get(i);
                                            if (striker.id().equals(p.targetMinionId())) {
                                                kept.add(p.weaponEntityId() == null ? p.withWeaponEntityId(weaponId) : p);
                                            }
                                        }
                                        combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(kept));
                                        return;
                                    }
                                    boolean meleeAgg = combat.hasAggravatedMeleeWeapon(striker.id(), weaponId);
                                    int weaponModBonus = net.vekn.vtes.effects.CombatModifier.weaponStrikeDamageBonus(
                                            game, combat, striker, weapon, weaponDef);
                                    List<DamagePacket> after = new ArrayList<>(combat.pendingDamagePackets());
                                    boolean changed = false;
                                    for (int i = snapshot.size(); i < after.size(); i++) {
                                        DamagePacket p = after.get(i);
                                        DamagePacket upd = p.weaponEntityId() == null
                                                ? p.withWeaponEntityId(weaponId)
                                                : p;
                                        if (meleeAgg && !striker.id().equals(upd.targetMinionId())
                                                && upd.sourceKind() == DamageSourceKind.MINION
                                                && upd.damageType() != DamageType.AGGRAVATED) {
                                            upd = upd.withDamageType(DamageType.AGGRAVATED);
                                        }
                                        // [RTR 19960221]: Only add bonus to existing damage-dealing weapon packets.
                                        if (upd.sourceKind() == DamageSourceKind.MINION
                                                && striker.id().equals(upd.sourceEntityId())
                                                && !striker.id().equals(upd.targetMinionId())
                                                && upd.initialAmount() > 0) {
                                            int nextAmt = Math.max(1, upd.initialAmount() + bonus + weaponModBonus);
                                            upd = upd.withInitialAmount(nextAmt);
                                        }
                                        if (upd != p) {
                                            after.set(i, upd);
                                            changed = true;
                                        }
                                    }
                                    if (changed) {
                                        combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
                                    }
                                })
                                .build()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a melee weapon to strike with")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.subject()
                                .map(s -> eligibleMeleeWeaponsForStrike(av.game(), s))
                                .orElse(List.of()))
                        .build())
                .assignable(assignable)
                .usable(allOf(CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE), hasLegalMelee));
    }

    /**
     * Lists eligible equipped melee weapons for {@code subject} in the current combat, respecting
     * weapon prohibitions, {@code COAGULANT_PENALTY}, per-round/per-combat caps, {@code minRound},
     * committed maneuver source ({@code [ANK 20180704]}), and strike restrictions.
     *
     * @param game    the current game instance
     * @param subject the striking minion view
     * @return list of legal melee weapon entity UUIDs
     */
    public static List<UUID> eligibleMeleeWeaponsForStrike(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id()) || combat.isWeaponForbidden(subject.id())) {
            return List.of();
        }
        UUID committed = combat.strikePass() == 0
                ? combat.committedStrikeSource(subject.id()).orElse(null)
                : null;
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !v.optionalBoolean(Attributes.COAGULANT_PENALTY, false))
                .filter(v -> committed == null || committed.equals(v.id()))
                .filter(v -> v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .filter(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .filter(w -> !w.oncePerRound() || !combat.hasUsedWeaponThisRound(v.id()))
                        .filter(w -> !w.oncePerCombat() || !combat.hasUsedWeaponThisCombat(v.id()))
                        .filter(w -> combat.round() >= w.minRound())
                        .filter(w -> combat.strikeRestrictionReason(subject.id(),
                                StrikeCandidate.builder(StrikeKind.WEAPON_STRIKE)
                                        .weaponCardId(v.id())
                                        .strikeDefinitionId(w.strike().id())
                                        .allowedRanges(w.strike().allowedRanges())
                                        .build()).isEmpty())
                        .isPresent())
                .map(View::id)
                .toList();
    }

    /**
     * Builds the hand-strike + Fortitude-unpreventable + strike-resolution opposing weapon
     * suppression strike definition used by {@code Blood Fury} ({@code 100201}), {@code Blood Rage}
     * ({@code 100208}), and {@code Bollix [tha]} ({@code 100232}) per {@code [LSJ 20040928]}.
     *
     * @param id     strike definition identifier
     * @param cardId source KRCG card identifier
     * @param bonus  hand-strike damage bonus
     * @return configured {@link StrikeDefinition}
     */
    public static StrikeDefinition weaponSuppressingHandStrike(String id, String cardId, int bonus) {
        return StrikeDefinition.builder(id, StrikeKind.HAND_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .bonusDamage(bonus)
                .damageType(DamageType.NORMAL)
                .fortitudeUnpreventable(true)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    LibraryCombatHelpers.suppressOpposingWeaponDamageForStriker(game, combat, striker.id());
                    int amount = Math.max(0, combat.effectiveStrength(striker.id())
                            + combat.handStrikeDamageBonus(striker.id()) + bonus);
                    if (amount <= 0) {
                        return;
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(combat.opposingMinionId(striker.id()))
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(cardId)
                            .damageType(combat.handStrikeDamageType(striker.id()))
                            .initialAmount(amount)
                            .fortitudeUnpreventable(true)
                            .fromHandStrike(true)
                            .build());
                })
                .build();
    }

    /**
     * Lists eligible ready minions controlled by a Methuselah other than the opposing vampire's
     * controller for {@code Blissful Agony [VAL]} ({@code 100190}).
     *
     * @param game    the current game instance
     * @param subject the vampire playing {@code Blissful Agony [VAL]}
     * @return list of legal target minion UUIDs
     */
    public static List<UUID> blissfulAgonyTargetMinions(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return List.of();
        }
        UUID oppId = combat.opposingMinionId(subject.id());
        View opp = game.hasView(oppId) ? game.getView(oppId) : null;
        if (opp == null || !isVampire().test(game, opp)) {
            return List.of();
        }
        UUID oppCtrl = opp.controllerId();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && isMinion().test(game, v)
                        && !oppId.equals(v.id())
                        && !Objects.equals(v.controllerId(), oppCtrl))
                .map(View::id)
                .toList();
    }

    /**
     * Resolves {@code Blissful Agony [VAL]} ({@code 100190}) combat-queueing when not dodged,
     * no combat is already queued ({@code [RTR 20020501]}), and the opposing vampire is not going
     * to torpor ({@code [LSJ 20100604-1]}), with the opposing vampire acting first
     * ({@code [LSJ 20011214-3]}).
     *
     * @param game     the current game instance
     * @param combat   the active combat view
     * @param striker  the vampire playing {@code Blissful Agony [VAL]}
     * @param source   the backing combat effect view
     * @param opposing the opposing minion's declared strike
     */
    public static void resolveBlissfulAgonySuperior(
            Game game, CombatView combat, View striker, View source, DeclaredStrike opposing) {
        if (opposing.kind() == StrikeKind.DODGE || source == null) {
            return;
        }
        if (CombatContinuationActions.hasQueuedCombat(game)) {
            return;
        }
        UUID oppId = combat.opposingMinionId(striker.id());
        if (!game.hasView(oppId) || !combat.isCombatantReadyAndStaying(oppId)) {
            return;
        }
        View opp = game.getView(oppId);
        if (!isVampire().test(game, opp)) {
            return;
        }
        UUID targetId = source.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (targetId == null || !game.hasView(targetId)) {
            return;
        }
        View target = game.getView(targetId);
        if (!isReady().test(game, target) || target.isContested()
                || Objects.equals(target.controllerId(), opp.controllerId())) {
            return;
        }
        combat.set(Attributes.QUEUED_COMBAT_NOT_FROM_BLOCK, true);
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, oppId);
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, targetId);
        game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, combat.parentActionId().orElse(null));
        game.view().set(Attributes.QUEUED_COMBAT_NOT_FROM_BLOCK, true);
    }

    /**
     * Returns {@code true} if the opposing combatant is currently playing a combat card requiring
     * at least one Discipline in {@link GameWindow#CANCEL_WINDOW} (for {@code Botched Move}
     * {@code 100241}).
     *
     * @param game    the current game instance
     * @param subject the minion considering {@code Botched Move}
     * @return {@code true} when an opposing Discipline combat card is being played
     */
    public static boolean isOpposingPlayingDisciplineCombatCard(Game game, View subject) {
        return CombatCardHelpers.currentOpposingGameAction(game, subject)
                .filter(ga -> ga.definition().type() == GameActionType.COMBAT)
                .filter(ga -> !ga.definition().requiredDisciplines().isEmpty())
                .isPresent();
    }

    /**
     * Resolves {@code Botched Move} ({@code 100241}): reveals the top 2 cards of the opposing
     * controller's library; if another copy of the played combat card is revealed, cancels the
     * played card (with cost still paid per {@code [ANK 20260216]}), burns all revealed copies,
     * and inflicts 1 unpreventable environmental damage immediately ({@code [LSJ 20070214]}).
     *
     * @param game the current game instance
     * @param av   the resolving {@link GameActionView}
     */
    public static void resolveBotchedMove(Game game, GameActionView av) {
        UUID sid = av.subjectId().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (sid == null || combat == null) {
            return;
        }
        combat.markCombatUsedAction(sid + ":100241");
        UUID oppId = combat.opposingMinionId(sid);
        PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
        String playedCardId = av.parent() != null
                ? av.parent().provider()
                .flatMap(v -> v.optionalString(Attributes.CARD_ID))
                .or(() -> av.parent().optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                        .flatMap(cid -> LibraryCardSupport.findView(game, cid))
                        .flatMap(v -> v.optionalString(Attributes.CARD_ID)))
                .orElse(null)
                : null;
        List<CardView> top2 = oppCtrl.library().stream().limit(2).toList();
        List<CardView> matches = top2.stream()
                .filter(c -> playedCardId != null
                        && playedCardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        if (!matches.isEmpty()) {
            if (av.parent() != null) {
                av.parent().set(Attributes.COST_STILL_PAID, true);
            }
            av.cancelParent();
            for (CardView match : matches) {
                match.set(Attributes.INDEX, oppCtrl.ashHeap().size());
                match.moveTo(Region.ASH_HEAP);
            }
            List<CardView> remaining = oppCtrl.library().stream()
                    .filter(c -> c.region() == Region.LIBRARY)
                    .toList();
            for (int i = 0; i < remaining.size(); i++) {
                remaining.get(i).set(Attributes.INDEX, i);
            }
            oppCtrl.reconcile();
            combat.applyPostCombatUnpreventableDamage(oppId, 1);
            game.reconcile();
        }
    }

    /**
     * Returns {@code true} if {@code subject} has declared a {@link StrikeKind#WEAPON_STRIKE}
     * with an in-play uncontested melee weapon on the current strike pass (for
     * {@code Baal's Bloody Talons} {@code 100121} per {@code [RTR 19990105]}).
     *
     * @param game    the current game instance
     * @param subject the vampire considering {@code Baal's Bloody Talons}
     * @return {@code true} when {@code subject} declared a melee weapon strike
     */
    public static boolean hasDeclaredMeleeWeaponStrike(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .flatMap(c -> c.declaredStrike(subject.id()))
                .filter(ds -> ds.kind() == StrikeKind.WEAPON_STRIKE)
                .flatMap(DeclaredStrike::optionalWeaponCardId)
                .filter(game::hasView)
                .map(game::getView)
                .filter(w -> w.isInPlay() && !w.isContested()
                        && subject.id().equals(w.optionalId(Attributes.ATTACHED_TO).orElse(null))
                        && isMeleeWeaponView(w))
                .isPresent();
    }

    /**
     * Checks whether {@code cardView} is an in-play, uncontested retainer attached to {@code host}.
     *
     * @param host host minion view
     * @return list of ready uncontested retainers on {@code host}
     */
    public static List<View> uncontestedRetainersOn(View host) {
        if (host == null) {
            return List.of();
        }
        return host.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested() && CombatCardHelpers.isRetainerView(v))
                .toList();
    }

    /**
     * Returns {@code true} if {@code subject} is eligible to play {@code Bliss [dom][pre]}
     * ({@code 100189}) in {@link GameWindow#CANCEL_WINDOW} to cancel a Frenzy card as it is played
     * (usable by any vampire — ready, locked, torpor, or non-combatant — during combat per
     * {@code [LSJ 20020416]} / {@code [ANK 20181101]}, or a ready vampire outside combat).
     *
     * @param game    the current game instance
     * @param subject candidate vampire view
     * @return {@code true} when {@code Bliss [dom][pre]} may cancel the current card
     */
    public static boolean canPlayBlissCancel(Game game, View subject) {
        if (game == null || subject == null || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            return false;
        }
        if (!isVampire().test(game, subject) || subject.isContested()) {
            return false;
        }
        boolean inCombat = game.view().currentCombat().isPresent();
        Region region = subject.optionalEnum(Attributes.REGION, Region.class, null);
        boolean regionValid = inCombat
                ? (region == Region.READY || region == Region.TORPOR)
                : (region == Region.READY);
        if (!regionValid) {
            return false;
        }
        return game.view().currentGameAction()
                .flatMap(ga -> ga.provider().flatMap(View::optionalCard)
                        .or(() -> ga.subject().flatMap(View::optionalCard)))
                .map(Card::isFrenzy)
                .orElse(false);
    }

    /**
     * Returns {@code true} if the opposing combatant is playing an Aim, Frenzy, or Grapple card
     * in {@link GameWindow#CANCEL_WINDOW} (for {@code Bollix [pre]} {@code 100232}).
     *
     * @param game    the current game instance
     * @param subject the Anarch vampire considering {@code Bollix [pre]}
     * @return {@code true} when opposing combatant is playing an aim, frenzy, or grapple card
     */
    public static boolean isOpposingPlayingAimFrenzyOrGrapple(Game game, View subject) {
        return CombatCardHelpers.currentOpposingGameAction(game, subject)
                .flatMap(GameActionView::provider)
                .flatMap(View::optionalCard)
                .map(c -> c.isAim() || c.isFrenzy() || c.isGrapple())
                .orElse(false);
    }

    /**
     * Returns {@code true} if {@code subject} is playing against an opposing minion that is not
     * an ally and not an older vampire (permits Imbued and younger/equal vampires, using evaluated
     * capacity; for {@code Alpha Glint} {@code 100040}).
     *
     * @param game    the current game instance
     * @param subject the vampire playing {@code Alpha Glint}
     * @return {@code true} when opposing minion is neither an ally nor an older vampire
     */
    public static boolean notOpposingAllyOrOlderVampire(Game game, View subject) {
        return CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> !isAlly().test(game, opp)
                        && (!isVampire().test(game, opp)
                        || CombatCardHelpers.capacityOf(opp) <= CombatCardHelpers.capacityOf(subject)))
                .orElse(false);
    }

    /**
     * Checks whether the opposing minion has any hostage counters preventing combat diablerie
     * ({@code Amaranth} {@code 100043}).
     *
     * @param game    the current game instance
     * @param subject the vampire considering {@code Amaranth}
     * @return {@code true} when opposing minion does not have hostage counters
     */
    public static boolean opposingHasNoHostageCounters(Game game, View subject) {
        return CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> !StandardGameActions.hasHostageCounters(opp))
                .orElse(false);
    }

    /**
     * Checks whether {@code subject} is a vampire (not Blood Cursed) in an active combat against
     * an opposing minion eligible for {@code Blood to Water [tha]} ({@code 100214}: ally or
     * vampire, excluding Imbued).
     *
     * @param game    the current game instance
     * @param subject the vampire playing {@code Blood to Water [tha]}
     * @return {@code true} when opposing minion is an ally or vampire
     */
    public static boolean opposingIsAllyOrVampire(Game game, View subject) {
        return CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp) || isVampire().test(game, opp))
                .orElse(false);
    }

    /**
     * Enqueues environmental aggravated {@link DamagePacket}s targeting every in-play uncontested
     * retainer on {@code host} (for {@code Body of Sun} {@code 100231}), preserving simultaneous
     * resolution, prevention, immunity, and {@code HOST_TAKES_RETAINER_LOSS}.
     *
     * @param combat    the active combat view
     * @param host      the combatant whose retainers take damage
     * @param strikerId UUID of the vampire playing {@code Body of Sun}
     * @param cardId    source card ID ({@code 100231})
     * @param dmg       positive aggravated damage amount
     */
    public static void queueBodyOfSunRetainerDamage(
            CombatView combat, View host, UUID strikerId, String cardId, int dmg) {
        if (combat == null || host == null || dmg <= 0) {
            return;
        }
        for (View ret : List.copyOf(CombatCardHelpers.retainersOf(host))) {
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(ret.id())
                    .sourceKind(DamageSourceKind.CARD)
                    .sourceEntityId(strikerId)
                    .sourceCardId(cardId)
                    .damageType(DamageType.AGGRAVATED)
                    .initialAmount(dmg)
                    .build());
        }
    }

    /**
     * Finds the highest assignable non-ranged Quietus ({@code [qui]}) strike
     * {@link net.vekn.vtes.effects.definitions.GameActionDefinition} on {@code cardView} for
     * {@code subject} (for {@code Blood of the Cobra [QUI]} {@code 100205} per {@code [RTR 20010711]}).
     *
     * @param game     the current game instance
     * @param subject  the vampire playing {@code Blood of the Cobra [QUI]}
     * @param cardView candidate library card in hand
     * @return optional matching strike {@link net.vekn.vtes.effects.definitions.GameActionDefinition}
     */
    public static Optional<net.vekn.vtes.effects.definitions.GameActionDefinition> bestBloodOfTheCobraStrikeOption(
            Game game, View subject, CardView cardView) {
        if (game == null || subject == null || cardView == null) {
            return Optional.empty();
        }
        Card card = cardView.optionalCard().orElse(null);
        if (card == null) {
            return Optional.empty();
        }
        net.vekn.vtes.effects.definitions.GameActionDefinition best = null;
        for (net.vekn.vtes.effects.definitions.GameActionDefinition ga : card.gameActions(game).toList()) {
            if (ga.type() != GameActionType.COMBAT) {
                continue;
            }
            boolean requiresQuietus = ga.requiredDisciplines().stream()
                    .anyMatch(d -> "qui".equalsIgnoreCase(d) || "quietus".equalsIgnoreCase(d));
            if (!requiresQuietus || !ga.isAssignable(game, subject)) {
                continue;
            }
            Optional<StrikeDefinition> strikeOpt = ga.combatEffectDefinition()
                    .flatMap(CombatEffectDefinition::strikeDefinition);
            if (strikeOpt.isEmpty() || strikeOpt.get().allowedRanges().contains(CombatRange.LONG)) {
                continue;
            }
            best = ga;
        }
        if (best == null) {
            return Optional.empty();
        }
        UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        PlayerView player = ctrlId != null && game.hasView(ctrlId) ? game.view().player(ctrlId) : null;
        int bloodCost = LibraryCombatHelpers.cardInt(card, Card.BLOOD_COST);
        int poolCost = LibraryCombatHelpers.cardInt(card, Card.POOL_COST);
        CostContext ctx = new CostContext(
                game, card, cardView, GameActionType.COMBAT, subject, player, null,
                bloodCost, poolCost, 0, 0);
        return CardCostCalculator.canPayEffectiveCost(ctx) ? Optional.of(best) : Optional.empty();
    }

    /**
     * Lists eligible non-ranged Quietus strike cards in {@code subject}'s controller's hand
     * (excluding {@code excludeId}) for {@code Blood of the Cobra [QUI]} ({@code 100205}).
     *
     * @param game      the current game instance
     * @param subject   the vampire playing {@code Blood of the Cobra [QUI]}
     * @param excludeId optional UUID of the {@code Blood of the Cobra} card itself
     * @return list of eligible hand card UUIDs
     */
    public static List<UUID> eligibleBloodOfTheCobraHandStrikes(Game game, View subject, UUID excludeId) {
        if (game == null || subject == null) {
            return List.of();
        }
        UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView player = game.view().player(ctrlId);
        if (player == null) {
            return List.of();
        }
        return player.hand().stream()
                .filter(c -> !c.id().equals(excludeId))
                .filter(c -> bestBloodOfTheCobraStrikeOption(game, subject, c).isPresent())
                .map(View::id)
                .toList();
    }

    /**
     * Plays the chosen non-ranged Quietus strike card from hand when {@code Blood of the Cobra [QUI]}
     * ({@code 100205}) attaches: pays its effective cost, moves it to the Ash Heap, replaces it,
     * and stores its {@link CombatEffectDefinition#id()} on {@code eff} in {@link Attributes#OPTION}.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Blood of the Cobra [QUI]} combat effect view
     */
    public static void attachBloodOfTheCobraSuperior(Game game, CombatView combat, CombatEffectView eff) {
        View striker = eff.subject().orElse(null);
        UUID chosenCardId = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (striker == null || chosenCardId == null || !game.hasView(chosenCardId)) {
            return;
        }
        View view = game.getView(chosenCardId);
        if (!(view instanceof CardView chosenCard)) {
            return;
        }
        Optional<net.vekn.vtes.effects.definitions.GameActionDefinition> optGa =
                bestBloodOfTheCobraStrikeOption(game, striker, chosenCard);
        if (optGa.isEmpty()) {
            return;
        }
        net.vekn.vtes.effects.definitions.GameActionDefinition chosenGa = optGa.get();
        Card staticCard = chosenCard.optionalCard().orElse(null);
        PlayerView player = game.view().player(striker.controllerId());
        if (staticCard != null && player != null) {
            int bloodCost = LibraryCombatHelpers.cardInt(staticCard, Card.BLOOD_COST);
            int poolCost = LibraryCombatHelpers.cardInt(staticCard, Card.POOL_COST);
            CostContext ctx = new CostContext(
                    game, staticCard, chosenCard, GameActionType.COMBAT, striker, player, null,
                    bloodCost, poolCost, 0, 0);
            var effective = CardCostCalculator.effectiveCost(ctx);
            if (effective.bloodCost() > 0) {
                StandardGameActions.payBlood(striker, effective.bloodCost());
            }
            if (effective.poolCost() > 0) {
                StandardGameActions.payPool(game, player, effective.poolCost());
            }
            combat.recordPlayedCombatCard(striker.id(), staticCard.id());
        }
        chosenGa.combatEffectDefinition().ifPresent(def -> eff.set(Attributes.OPTION, def.id()));
        chosenCard.moveTo(Region.AS_IS_PLAYED);
        net.vekn.vtes.events.GameEventHandler.movePlayedCardToAshHeap(game, chosenCard);
        if (player != null) {
            player.reconcile();
            if (player.hand().size() < player.effectiveHandSize() && !player.library().isEmpty()) {
                game.queue().push(net.vekn.vtes.events.Events.drawToHandsize(player.id()));
            }
        }
    }

    /**
     * Resolves {@code Blood of the Cobra [QUI]} ({@code 100205}) by executing the chosen
     * non-ranged Quietus strike as a ranged strike while enforcing {@code [RTR 20010711]}:
     * hand/melee weapon strike portions remain effective only at close range, and this strike
     * is never treated as a hand strike.
     *
     * @param game     the current game instance
     * @param combat   the active combat view
     * @param striker  the striking vampire view
     * @param source   the {@code Blood of the Cobra [QUI]} combat effect view
     * @param declared the declared strike
     * @param opposing the opposing combatant's declared strike
     */
    public static void resolveBloodOfTheCobraSuperior(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike declared,
            DeclaredStrike opposing) {
        if (source == null) {
            return;
        }
        String chosenDefId = source.optionalString(Attributes.OPTION).orElse(null);
        if (chosenDefId == null || chosenDefId.isBlank()) {
            return;
        }
        Optional<StrikeDefinition> chosenStrikeOpt = game.combatEffectDefinitions()
                .findById(chosenDefId)
                .flatMap(CombatEffectDefinition::strikeDefinition);
        if (chosenStrikeOpt.isEmpty()) {
            return;
        }
        StrikeDefinition chosenStrike = chosenStrikeOpt.get();
        // [RTR 20010711]: If the chosen strike is a hand or melee weapon strike, the hand/melee
        // portion is still only effective at close range, and this strike is NOT a hand strike.
        boolean isHandOrMelee = chosenStrike.kind() == StrikeKind.HAND_STRIKE
                || chosenStrike.kind() == StrikeKind.WEAPON_STRIKE;
        if (isHandOrMelee && combat.range() == CombatRange.LONG) {
            return;
        }
        View chosenCardView = source.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(source);
        int beforeSize = combat.pendingDamagePackets().size();
        chosenStrike.resolve(game, combat, striker, chosenCardView, declared, opposing);
        // Strip fromHandStrike because Blood of the Cobra explicitly states this strike is not a hand strike.
        List<DamagePacket> after = new ArrayList<>(combat.pendingDamagePackets());
        boolean changed = false;
        for (int i = beforeSize; i < after.size(); i++) {
            DamagePacket pkt = after.get(i);
            if (pkt.fromHandStrike()) {
                after.set(i, pkt.withFromHandStrike(false));
                changed = true;
            }
        }
        if (changed) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
        }
    }

    /**
     * Returns {@code true} if {@code helper} is a ready Blood Brother of the same circle as a
     * combatant vampire currently holding pending unprevented damage in {@link CombatStep#DAMAGE_RESOLUTION}
     * (for {@code Brother's Blood} {@code 100257} per {@code [LSJ 20100527]}).
     *
     * @param game   the current game instance
     * @param helper the non-combatant Blood Brother view
     * @return {@code true} when a same-circle combatant has pending damage
     */
    public static boolean sameCircleCombatantHasPendingDamage(Game game, View helper) {
        if (game == null || helper == null) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
            return false;
        }
        return CombatCardHelpers.findSameCircleCombatant(game, helper)
                .map(mate -> remainingBrothersBloodNeed(combat, mate.id()) > 0)
                .orElse(false);
    }

    private static int remainingBrothersBloodNeed(CombatView combat, UUID mateId) {
        int costPerPoint = 1;
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || mateId.equals(subject)) && effect.hasRemainingUses()) {
                costPerPoint = Math.max(costPerPoint, effect.definition().mendingBloodCostPerPoint());
            }
        }
        int totalNeeded = 0;
        for (DamagePacket p : combat.pendingDamagePackets()) {
            if (mateId.equals(p.targetMinionId()) && p.remaining() > 0) {
                totalNeeded += p.damageType() == DamageType.AGGRAVATED
                        ? p.remaining()
                        : p.remaining() * costPerPoint;
            }
        }
        return Math.max(0, totalNeeded - combat.brothersBloodMendBudget(mateId));
    }

    /**
     * Computes the maximum blood {@code helper} may burn for {@code Brother's Blood} ({@code 100257})
     * during {@link CombatStep#DAMAGE_RESOLUTION} (clamped to {@code helper}'s available blood and
     * the circle-mate's remaining pending damage need).
     *
     * @param game   the current game instance
     * @param helper the non-combatant Blood Brother view
     * @return maximum burnable blood ({@code >= 1} when usable)
     */
    public static int maxBrothersBloodBurn(Game game, View helper) {
        if (game == null || helper == null) {
            return 1;
        }
        int availBlood = helper.optionalInteger(Attributes.BLOOD, 0);
        if (availBlood <= 0) {
            return 1;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return availBlood;
        }
        int remainingNeed = CombatCardHelpers.findSameCircleCombatant(game, helper)
                .map(mate -> remainingBrothersBloodNeed(combat, mate.id()))
                .orElse(0);
        return Math.max(1, Math.min(availBlood, Math.max(1, remainingNeed)));
    }

    /**
     * Resolves burning blood from a ready Blood Brother with active {@code Brother's Blood}
     * ({@code 100257}) to heal normal damage or prevent aggravated destruction for its circle-mate
     * in combat ({@code [LSJ 20100527]}).
     *
     * @param game the current game instance
     * @param av   the resolving {@link GameActionView}
     */
    public static void resolveBrothersBloodBurn(Game game, GameActionView av) {
        View helper = av.subject().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (helper == null || combat == null) {
            return;
        }
        int requested = av.optionalInteger(Attributes.BLOOD_TO_BURN, 1);
        int burn = Math.min(requested, helper.optionalInteger(Attributes.BLOOD, 0));
        if (burn <= 0) {
            return;
        }
        CombatCardHelpers.findSameCircleCombatant(game, helper).ifPresent(mate -> {
            StandardGameActions.payBlood(helper, burn);
            combat.addBrothersBloodMendBudget(mate.id(), burn);
        });
    }
}
