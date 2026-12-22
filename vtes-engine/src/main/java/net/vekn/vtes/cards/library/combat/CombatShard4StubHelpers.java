package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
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
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerType;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notPlayedCombatCardInRound;

/**
 * Helper implementations for complex cards in Combat Shard 4 ({@link CombatCardsMtoR}).
 */
public final class CombatShard4StubHelpers {

    private static final String UNLOCKED_NORMALLY_THIS_TURN = "unlockedNormallyThisTurn";

    private CombatShard4StubHelpers() {
    }

    // -------------------------------------------------------------------------
    // Shared Shard 4 Utilities
    // -------------------------------------------------------------------------

    /**
     * Appends {@code token} to a comma-separated string attribute on {@code target}.
     *
     * @param target    view owning the attribute
     * @param attribute attribute key
     * @param token     non-blank token to append
     */
    public static void appendCsvToken(View target, String attribute, String token) {
        if (target == null || attribute == null || token == null || token.isBlank()) {
            return;
        }
        String existing = target.optionalString(attribute).orElse("");
        target.set(attribute, existing.isBlank() ? token : existing + "," + token);
    }

    /**
     * Returns a predicate testing whether {@code subject} has at least {@code amount} raw blood
     * (unaffected by card-cost reductions, per {@code [ANK 20210226]}).
     *
     * @param amount required raw blood amount
     * @return usability predicate checking raw blood
     */
    public static BiPredicate<Game, View> hasRawBlood(int amount) {
        return (game, subject) -> subject != null
                && subject.optionalInteger(Attributes.BLOOD, 0) >= amount;
    }

    /**
     * Returns a predicate testing whether {@code subject} is an unlocked, uncontested vampire in
     * either {@link Region#READY} or {@link Region#TORPOR} (used by {@code Martyr's Resilience}
     * per {@code [LSJ 20020416]}).
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> isReadyOrTorporUnlocked() {
        return (game, subject) -> {
            if (game == null || subject == null || subject.isContested()) {
                return false;
            }
            Region region = subject.optionalEnum(Attributes.REGION, Region.class, null);
            return (region == Region.READY || region == Region.TORPOR)
                    && !subject.optionalBoolean(Attributes.LOCKED, false);
        };
    }

    /**
     * Tests whether {@code subject} has at least one pending preventable opposing minion strike
     * damage packet that allows prevention by {@code disciplineCode}.
     *
     * @param game           current game instance
     * @param subject        target combatant view
     * @param disciplineCode lowercase 3-letter discipline code (e.g. {@code "vis"}, {@code "for"})
     * @return {@code true} when a matching preventable strike packet exists
     */
    public static boolean hasPreventableStrikeDamageForDiscipline(
            Game game, View subject, String disciplineCode) {
        if (game == null || subject == null) {
            return false;
        }
        Set<String> discs = disciplineCode == null || disciplineCode.isBlank()
                ? Set.of() : Set.of(disciplineCode);
        boolean usesFort = discs.contains("for");
        return game.view().currentCombat()
                .map(c -> c.pendingDamagePackets().stream()
                        .anyMatch(p -> p.remaining() > 0
                                && !p.unpreventable()
                                && (!usesFort || !p.fortitudeUnpreventable())
                                && subject.id().equals(p.targetMinionId())
                                && p.sourceKind() == DamageSourceKind.MINION
                                && p.allowsPreventionByDisciplines(discs)))
                .orElse(false);
    }

    /**
     * Tests whether playing {@code cardEntityId} was canceled for {@code player}
     * (recorded in {@link Attributes#CANCELED_PLAYED_CARDS} per {@code [LSJ 20080630]}).
     *
     * @param player       the player view
     * @param cardEntityId the played card entity UUID
     * @return {@code true} when the card's play was canceled
     */
    public static boolean wasCardPlayCanceled(PlayerView player, UUID cardEntityId) {
        if (player == null || cardEntityId == null) {
            return false;
        }
        String raw = player.optionalString(Attributes.CANCELED_PLAYED_CARDS).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        String target = cardEntityId.toString();
        for (String token : raw.split(",")) {
            if (target.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Inflicts {@code amount} unpreventable non-combat environmental damage on {@code target}
     * during {@code Mercy for Seth}'s ({@code 101203}) unlock phase, properly handling Imbued
     * ({@link Region#INCAPACITATED}), mortal/ally minions ({@link Region#ASH_HEAP}), and vampires
     * already in torpor (without re-triggering torpor entry).
     *
     * @param game   current game instance
     * @param target damaged minion view
     * @param amount positive damage amount
     */
    public static void inflictMercyForSethUnlockDamage(Game game, View target, int amount) {
        if (game == null || target == null || amount <= 0 || !target.isInPlay()) {
            return;
        }
        if (target.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
            int remaining = Math.max(0, target.optionalInteger(Attributes.BLOOD, 0) - amount);
            target.set(Attributes.BLOOD, remaining);
            if (remaining <= 0) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
            return;
        }
        if (isImbued().test(game, target)) {
            int remaining = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, remaining);
            if (remaining <= 0) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
            }
            return;
        }
        if (isAlly().test(game, target)) {
            int remaining = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, remaining);
            if (remaining <= 0) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
            return;
        }
        int blood = target.optionalInteger(Attributes.BLOOD, 0);
        if (blood >= amount) {
            StandardGameActions.payBlood(target, amount);
        } else {
            target.set(Attributes.BLOOD, 0);
            if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        }
    }

    // -------------------------------------------------------------------------
    // Machine Blitz (101137)
    // -------------------------------------------------------------------------

    /**
     * Computes the "current damage" that {@code weaponView} would inflict if used as a strike by
     * {@code bearer} against a generic opponent at the appropriate range ({@code [RTR 19980623]}).
     *
     * @param game       current game instance
     * @param combat     active combat view
     * @param bearer     opposing minion possessing the weapon
     * @param weaponView in-play uncontested weapon view
     * @return non-negative strike damage value
     */
    public static int computeWeaponCurrentDamage(
            Game game, CombatView combat, View bearer, View weaponView) {
        if (game == null || combat == null || bearer == null || weaponView == null) {
            return 0;
        }
        WeaponDefinition wd = weaponView.optionalCard()
                .flatMap(Card::weaponDefinition)
                .orElse(null);
        if (wd == null) {
            return 0;
        }
        StrikeDefinition sd = wd.strike();
        int base;
        if (sd.fixedDamage().isPresent()) {
            base = sd.fixedDamage().getAsInt();
        } else if (sd.bonusDamage().isPresent()) {
            base = Math.max(0, combat.effectiveStrength(bearer.id()) + sd.bonusDamage().getAsInt());
        } else {
            return 0;
        }
        if (base <= 0) {
            return 0;
        }
        int bonus = CombatModifier.weaponStrikeDamageBonus(game, combat, bearer, weaponView, wd);
        return Math.max(0, base + bonus);
    }

    /**
     * Snapshots {@code X} when {@code Machine Blitz} ({@code 101137}) is announced
     * ({@code [LSJ 19970224]}) and stores it in {@link Attributes#AMOUNT} on {@code eff}.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code Machine Blitz} combat effect view
     */
    public static void attachMachineBlitz(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> {
            UUID oppId = combat.opposingMinionId(sid);
            if (oppId == null || !game.hasView(oppId)) {
                return;
            }
            View opp = game.getView(oppId);
            UUID chosenId = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
            View weapon = chosenId != null && game.hasView(chosenId)
                    ? game.getView(chosenId)
                    : CombatCardHelpers.weaponsOn(opp).stream().findFirst().orElse(null);
            int x = (weapon != null && weapon.isInPlay() && !weapon.isContested()
                    && oppId.equals(weapon.attachedToId().orElse(null)))
                    ? computeWeaponCurrentDamage(game, combat, opp, weapon)
                    : 0;
            eff.set(Attributes.AMOUNT, x);
        });
    }

    /**
     * Resolves {@code Machine Blitz} ({@code 101137}): inflicts {@code X + bonus} normal ranged
     * strike damage ({@link DamageSourceKind#MINION}) without counting as using the weapon or
     * inheriting aggravated damage ({@code [LSJ 20010806-1]}).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking vampire view
     * @param source   strike effect view holding snapshotted {@link Attributes#AMOUNT}
     * @param opposing opposing declared strike
     * @param bonus    {@code 0} for {@code [tha]}, {@code 1} for {@code [THA]}
     */
    public static void resolveMachineBlitzStrike(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike opposing,
            int bonus) {
        if (opposing.kind() == StrikeKind.DODGE) {
            return;
        }
        int x = source != null ? source.optionalInteger(Attributes.AMOUNT, 0) : 0;
        int total = Math.max(0, x + bonus);
        if (total <= 0) {
            return;
        }
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(combat.opposingMinionId(striker.id()))
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(striker.id())
                .sourceCardId("101137")
                .damageType(DamageType.NORMAL)
                .initialAmount(total)
                .build());
    }

    // -------------------------------------------------------------------------
    // Magazine (101142)
    // -------------------------------------------------------------------------

    /**
     * Lists all in-play, uncontested gun weapons attached to {@code subject} (excluding
     * {@link Attributes#NOT_GUN} ranged weapons).
     *
     * @param subject minion view
     * @return list of gun weapon views
     */
    public static List<View> gunsOn(View subject) {
        if (subject == null) {
            return List.of();
        }
        return CombatCardHelpers.weaponsOn(subject).stream()
                .filter(CombatCardHelpers::isGunWeaponView)
                .toList();
    }

    /**
     * Lists all ammo cards currently in {@code player}'s hand.
     *
     * @param player controller player view
     * @return list of ammo {@link CardView}s in hand
     */
    public static List<CardView> handAmmoCards(PlayerView player) {
        if (player == null) {
            return List.of();
        }
        return player.hand().stream()
                .filter(cv -> cv.optionalCard().map(Card::isAmmo).orElse(false))
                .toList();
    }

    /**
     * Builds the required gun selection argument for {@code Magazine} ({@code 101142}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument subjectGunArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a gun on this minion")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject()
                        .map(s -> gunsOn(s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Builds the optional ammo-from-hand selection argument for {@code Magazine} ({@code 101142})
     * when played.
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument optionalHandAmmoArgument() {
        return EntityChoiceArgument.builder(Attributes.MAGAZINE_STORED_AMMO)
                .description("Choose an ammo card from your hand to put on Magazine (optional)")
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .selections(0, 1)
                .candidates(av -> av.subject()
                        .map(s -> handAmmoCards(av.game().view().player(s.controllerId())).stream()
                                .map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Builds the required ammo-from-hand selection argument for storing an ammo card onto an
     * in-play {@code Magazine} ({@code 101142}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument requiredHandAmmoArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an ammo card from your hand to put on Magazine")
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .candidates(av -> av.subject()
                        .map(s -> handAmmoCards(av.game().view().player(s.controllerId())).stream()
                                .map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Attaches {@code Magazine} ({@code 101142}) to the chosen gun on the acting minion and
     * optionally stores the chosen ammo card from hand under it.
     *
     * @param game current game instance
     * @param av   resolving {@link GameActionView} for {@code Magazine}
     */
    public static void evaluateAttachMagazine(Game game, GameActionView av) {
        av.subject().ifPresent(subject -> {
            UUID sid = subject.id();
            UUID gunId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
            View gun = (gunId != null && game.hasView(gunId))
                    ? game.getView(gunId)
                    : gunsOn(subject).stream().findFirst().orElse(null);
            if (gun == null || !CombatCardHelpers.isGunWeaponView(gun)
                    || !sid.equals(gun.attachedToId().orElse(null))) {
                return;
            }
            View magCard = av.provider().orElse(null);
            if (magCard == null) {
                return;
            }
            magCard.moveTo(Region.IN_PLAY);
            magCard.set(Attributes.CONTROLLER, subject.controllerId());
            gun.attachView(magCard);
            magCard.syncProvidedGameActions();
            PlayerView ctrl = game.view().player(subject.controllerId());
            av.optionalId(Attributes.MAGAZINE_STORED_AMMO)
                    .filter(game::hasView)
                    .map(game::getView)
                    .ifPresent(ammo -> storeAmmoOnMagazine(game, magCard, ammo, ctrl));
            gun.reconcile();
            subject.reconcile();
            if (ctrl != null) {
                ctrl.reconcile();
            }
            game.reconcile();
        });
    }

    /**
     * Stores {@code ammoCard} from {@code ctrl}'s hand under {@code magazine}
     * ({@link Attributes#MAGAZINE_STORED_AMMO}) and enqueues replacement draw.
     *
     * @param game     current game instance
     * @param magazine in-play {@code Magazine} card view
     * @param ammoCard hand ammo card view
     * @param ctrl     controller player view
     */
    public static void storeAmmoOnMagazine(Game game, View magazine, View ammoCard, PlayerView ctrl) {
        if (game == null || magazine == null || ammoCard == null
                || !magazine.isInPlay()
                || ammoCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                || !ammoCard.optionalCard().map(Card::isAmmo).orElse(false)) {
            return;
        }
        ammoCard.moveTo(Region.IN_PLAY);
        if (ctrl != null) {
            ammoCard.set(Attributes.CONTROLLER, ctrl.id());
        }
        magazine.attachView(ammoCard);
        magazine.set(Attributes.MAGAZINE_STORED_AMMO, ammoCard.id());
        magazine.reconcile();
        if (ctrl != null) {
            ctrl.reconcile();
            List<CardView> remainingHand = ctrl.hand();
            for (int i = 0; i < remainingHand.size(); i++) {
                remainingHand.get(i).set(Attributes.INDEX, i);
            }
            ctrl.reconcile();
            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
        }
    }

    /**
     * Tests whether {@code subject} can store an ammo card from hand under an in-play
     * {@code Magazine} ({@code 101142}) that currently holds no ammo card.
     *
     * @param game     current game instance
     * @param provider in-play {@code Magazine} card view
     * @param subject  combatant minion view
     * @return {@code true} when an ammo card may be stored
     */
    public static boolean canStoreAmmoOnMagazine(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay() || provider.isContested()) {
            return false;
        }
        if (provider.optionalId(Attributes.MAGAZINE_STORED_AMMO)
                .filter(game::hasView)
                .map(game::getView)
                .filter(View::isInPlay)
                .isPresent()) {
            return false;
        }
        View gun = provider.attachedToId().filter(game::hasView).map(game::getView).orElse(null);
        if (gun == null || !CombatCardHelpers.isGunWeaponView(gun)
                || !subject.id().equals(gun.attachedToId().orElse(null))) {
            return false;
        }
        PlayerView ctrl = game.view().player(subject.controllerId());
        return ctrl != null && !handAmmoCards(ctrl).isEmpty();
    }

    /**
     * Tests whether {@code subject} can use the stored ammo card's effect on {@code provider}
     * ({@code Magazine} {@code 101142}) while striking with the attached gun.
     *
     * @param game     current game instance
     * @param provider in-play {@code Magazine} card view
     * @param subject  combatant minion view
     * @return {@code true} when the stored ammo card is usable right now
     */
    public static boolean canUseMagazineAmmo(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay() || provider.isContested()) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return false;
        }
        View gun = provider.attachedToId().filter(game::hasView).map(game::getView).orElse(null);
        if (gun == null || !CombatCardHelpers.isGunWeaponView(gun)
                || !subject.id().equals(gun.attachedToId().orElse(null))) {
            return false;
        }
        View activeGun = CombatCardHelpers.findSubjectGun(game, combat, subject.id()).orElse(null);
        if (activeGun == null || !gun.id().equals(activeGun.id())) {
            return false;
        }
        View ammoCard = provider.optionalId(Attributes.MAGAZINE_STORED_AMMO)
                .filter(game::hasView)
                .map(game::getView)
                .filter(View::isInPlay)
                .orElse(null);
        if (ammoCard == null || ammoCard.optionalCard().isEmpty()) {
            return false;
        }
        return findPlayableCombatAction(game, combat, subject, ammoCard, false).isPresent();
    }

    /**
     * Executes the stored ammo card's combat effect on {@code Magazine} ({@code 101142}) as if
     * played from hand (paying requirements and costs as normal while keeping the ammo card stored
     * on Magazine for future combats).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    invoked {@code 101142:use_ammo} combat effect view
     */
    public static void resolveUseMagazineAmmo(Game game, CombatView combat, CombatEffectView eff) {
        View subject = eff.subject().orElse(null);
        View mag = eff.sourceCardId().filter(game::hasView).map(game::getView).orElse(null);
        if (subject == null || mag == null) {
            return;
        }
        View ammoCard = mag.optionalId(Attributes.MAGAZINE_STORED_AMMO)
                .filter(game::hasView)
                .map(game::getView)
                .filter(View::isInPlay)
                .orElse(null);
        if (ammoCard == null) {
            return;
        }
        findPlayableCombatAction(game, combat, subject, ammoCard, false).ifPresent(match ->
                executeCombatCardAsIfFromHand(game, combat, subject, ammoCard, match, true));
    }

    /**
     * Handles {@link TriggerType#CARD_LEAVE_PLAY} for {@code Magazine} ({@code 101142}):
     * burns the stored ammo card if Magazine or its host gun leaves play ({@code [LSJ 20021128]}).
     *
     * @param game         current game instance
     * @param magazine     {@code Magazine} card view
     * @param leftEntityId entity UUID that just left play
     */
    public static void handleMagazineLeavePlay(Game game, View magazine, UUID leftEntityId) {
        if (game == null || magazine == null || leftEntityId == null) {
            return;
        }
        boolean magLeft = magazine.id().equals(leftEntityId);
        boolean gunLeft = magazine.attachedToId().map(leftEntityId::equals).orElse(false);
        if (!magLeft && !gunLeft) {
            return;
        }
        magazine.optionalId(Attributes.MAGAZINE_STORED_AMMO)
                .filter(game::hasView)
                .map(game::getView)
                .ifPresent(ammo -> {
                    magazine.set(Attributes.MAGAZINE_STORED_AMMO, (UUID) null);
                    if (ammo.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                        StandardGameActions.burnPermanentToAshHeap(game, ammo);
                    }
                });
        if (gunLeft && magazine.isInPlay()) {
            StandardGameActions.burnPermanentToAshHeap(game, magazine);
        }
    }

    // -------------------------------------------------------------------------
    // Manstopper Rounds (101160)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} has a declared gun strike in {@link CombatStep#RESOLVE_STRIKES}
     * eligible for {@code Manstopper Rounds} ({@code 101160}) with no prior ammo card used on that
     * gun this combat.
     *
     * @param game    current game instance
     * @param subject striking minion view
     * @return {@code true} when usable
     */
    public static boolean hasUnusedAmmoGunForManstopper(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .flatMap(c -> CombatCardHelpers.findSubjectGun(game, c, subject.id())
                        .filter(g -> !c.hasCombatUsedAction("ammo:" + g.id())
                                && !c.hasPlayedCombatModeInCombat(subject.id(), "101160:ammo:" + g.id())))
                .isPresent();
    }

    /**
     * Attaches {@code Manstopper Rounds} ({@code 101160}) to the declared gun, marks the 1-ammo
     * limit on that gun, and upgrades any already-queued packets for that gun.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code Manstopper Rounds} effect view
     */
    public static void attachManstopperRounds(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> CombatCardHelpers.findSubjectGun(game, combat, sid).ifPresent(gun -> {
            combat.markCombatUsedAction("ammo:" + gun.id());
            combat.recordPlayedCombatMode(sid, "101160:ammo:" + gun.id());
            eff.set(Attributes.TARGET_CARD, gun.id());
            applyManstopperRoundsOnDamageQueued(combat, eff);
        }));
    }

    /**
     * Adds {@code +1} damage to every unbuffed pending damage packet queued by the
     * {@code Manstopper Rounds} ({@code 101160}) gun across First Strikes, normal strikes, and
     * additional strikes, preserving all base damage properties ({@code [TOM 19960225]}).
     *
     * @param combat active combat view
     * @param eff    attached {@code Manstopper Rounds} effect view
     */
    public static void applyManstopperRoundsOnDamageQueued(CombatView combat, CombatEffectView eff) {
        UUID wid = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (wid == null) {
            return;
        }
        for (DamagePacket p : List.copyOf(combat.pendingDamagePackets())) {
            if ((wid.equals(p.weaponEntityId()) || wid.equals(p.sourceEntityId()))
                    && p.initialAmount() > 0) {
                String pktKey = "msr_pkt_" + p.packetId();
                if (!eff.isUsedInCombatRound(pktKey)) {
                    eff.markUsedInCombatRound(pktKey);
                    combat.updateDamagePacket(p.withInitialAmount(p.initialAmount() + 1));
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Martyr's Resilience (101175)
    // -------------------------------------------------------------------------

    /**
     * Builds the optional target selection argument for {@code Martyr's Resilience} ({@code 101175})
     * choosing which damaged minion or retainer in combat receives the prevention.
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument martyrsResilienceTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a damaged minion or retainer in combat to prevent damage to")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> av.game().view().currentCombat()
                        .map(combat -> {
                            Set<String> discs = Set.of("aus", "for");
                            Set<UUID> targets = new LinkedHashSet<>();
                            for (DamagePacket p : combat.pendingDamagePackets()) {
                                if (p.remaining() > 0
                                        && !p.unpreventable()
                                        && !p.fortitudeUnpreventable()
                                        && p.allowsPreventionByDisciplines(discs)
                                        && p.targetMinionId() != null) {
                                    targets.add(p.targetMinionId());
                                }
                            }
                            return List.copyOf(targets);
                        })
                        .orElse(List.of()))
                .build();
    }

    // -------------------------------------------------------------------------
    // Mask Empathy (101178)
    // -------------------------------------------------------------------------

    /**
     * Builds the opposing-retainer selection argument for {@code Mask Empathy} ({@code 101178}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument opposingRetainerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a retainer employed by the opposing minion to burn")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> CombatCardHelpers.retainersOf(opp).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Burns the chosen (or first) retainer employed by the opposing combatant for
     * {@code Mask Empathy} ({@code 101178}).
     *
     * @param game             current game instance
     * @param combat           active combat view
     * @param strikerId        playing vampire UUID
     * @param chosenRetainerId chosen retainer UUID, may be null
     */
    public static void burnChosenOrFirstOpposingRetainer(
            Game game, CombatView combat, UUID strikerId, UUID chosenRetainerId) {
        UUID oppId = combat.opposingMinionId(strikerId);
        if (oppId == null || !game.hasView(oppId)) {
            return;
        }
        View opp = game.getView(oppId);
        List<View> retainers = CombatCardHelpers.retainersOf(opp);
        View target = retainers.stream()
                .filter(r -> chosenRetainerId != null && chosenRetainerId.equals(r.id()))
                .findFirst()
                .orElseGet(() -> retainers.stream().findFirst().orElse(null));
        if (target != null) {
            StandardGameActions.burnPermanentToAshHeap(game, target);
            opp.reconcile();
            game.reconcile();
        }
    }

    // -------------------------------------------------------------------------
    // Masque of Judas (101181)
    // -------------------------------------------------------------------------

    /**
     * Resolves {@code Masque of Judas [AUS][OBF]} ({@code 101181}): discards up to 2 cards at
     * random from the opposing minion's controller's hand without replacing them until after combat.
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param subjectId playing vampire UUID
     */
    public static void resolveMasqueOfJudasRandomDiscard(Game game, CombatView combat, UUID subjectId) {
        UUID oppId = combat.opposingMinionId(subjectId);
        if (oppId == null || !game.hasView(oppId)) {
            return;
        }
        PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
        if (oppCtrl == null) {
            return;
        }
        List<CardView> handCopy = new ArrayList<>(oppCtrl.hand());
        if (handCopy.isEmpty()) {
            return;
        }
        Collections.shuffle(handCopy, ThreadLocalRandom.current());
        int count = Math.min(2, handCopy.size());
        int ashIndex = oppCtrl.ashHeap().size();
        for (int i = 0; i < count; i++) {
            CardView victim = handCopy.get(i);
            victim.set(Attributes.INDEX, ashIndex++);
            victim.moveTo(Region.ASH_HEAP);
            oppCtrl.addDelayedCombatReplacement();
        }
        oppCtrl.reconcile();
        List<CardView> remaining = oppCtrl.hand();
        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).set(Attributes.INDEX, i);
        }
        oppCtrl.reconcile();
        game.reconcile();
    }

    // -------------------------------------------------------------------------
    // Meia Lua (102385)
    // -------------------------------------------------------------------------

    /**
     * Enforces {@code Meia Lua [CEL][POT]}'s ({@code 102385}) hand-strike restriction on the
     * limited additional strike granted by this card.
     *
     * @param combat    active combat view
     * @param eff       attached {@code Meia Lua [CEL][POT]} combat effect view
     * @param striker   striking vampire view
     * @param candidate candidate strike being validated
     * @return optional denial reason
     */
    public static Optional<String> forbidMeiaLuaNonHandAdditionalStrike(
            CombatView combat, CombatEffectView eff, View striker, StrikeCandidate candidate) {
        if (combat.strikePass() <= 0
                || eff.isUsedInCombatRound("meia_lua_add_used")
                || !eff.subjectId().map(striker.id()::equals).orElse(false)) {
            return Optional.empty();
        }
        if (candidate.kind() != StrikeKind.HAND_STRIKE && candidate.kind() != StrikeKind.NONE) {
            return Optional.of("Meia Lua [CEL][POT] additional strike must be a hand strike");
        }
        return Optional.empty();
    }

    /**
     * Applies {@code Meia Lua [CEL][POT]}'s ({@code 102385}) {@code +2} hand-strike damage bonus
     * on the additional strike pass during {@code onDamageQueued} (working for both First Strike
     * and normal additional strikes).
     *
     * @param combat active combat view
     * @param eff    attached {@code Meia Lua [CEL][POT]} combat effect view
     */
    public static void applyMeiaLuaAdditionalStrikeBonus(CombatView combat, CombatEffectView eff) {
        if (combat.strikePass() <= 0 || eff.isUsedInCombatRound("meia_lua_add_used")) {
            return;
        }
        UUID selfId = eff.subjectId().orElse(null);
        if (selfId == null) {
            return;
        }
        boolean boosted = false;
        for (DamagePacket pkt : List.copyOf(combat.pendingDamagePackets())) {
            if (selfId.equals(pkt.sourceEntityId())
                    && pkt.sourceKind() == DamageSourceKind.MINION
                    && pkt.fromHandStrike()
                    && pkt.initialAmount() > 0) {
                combat.updateDamagePacket(pkt.withInitialAmount(pkt.initialAmount() + 2));
                boosted = true;
            }
        }
        if (boosted) {
            eff.markUsedInCombatRound("meia_lua_add_used");
        }
    }

    // -------------------------------------------------------------------------
    // Morphean Blow (101244)
    // -------------------------------------------------------------------------

    /**
     * Resolves {@code Morphean Blow [val]/[VAL]} ({@code 101244}): ignores attachment if dodged
     * ({@code [RTR 20041202]}), defers card attachment to after combat ends via
     * {@link Attributes#MORPHEAN_BLOW_PENDING} ({@code [RTR 20020501]}), and at {@code [VAL]}
     * marks the blocked non-bleed parent action to continue only when
     * {@link CombatShard3StubHelpers#canContinueBlockedAction} holds ({@code [RTR 19970630]}).
     *
     * @param game             current game instance
     * @param combat           active combat view
     * @param striker          striking vampire view
     * @param source           strike source view
     * @param opposing         opposing declared strike
     * @param continueNonBleed {@code true} for {@code [VAL]}, {@code false} for {@code [val]}
     */
    public static void resolveMorpheanBlowVal(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike opposing,
            boolean continueNonBleed) {
        if (opposing.kind() != StrikeKind.DODGE) {
            UUID oppId = combat.opposingMinionId(striker.id());
            View cardView = CombatCardHelpers.resolveCardFromStrikeSource(game, source);
            if (oppId != null && cardView != null) {
                appendCsvToken(combat, Attributes.MORPHEAN_BLOW_PENDING, cardView.id() + ":" + oppId);
            }
        }
        if (continueNonBleed && CombatShard3StubHelpers.canContinueBlockedAction(game, combat, striker)) {
            boolean isBleed = combat.parentAction()
                    .map(a -> a.definition().actionKind() == ActionKind.BLEED)
                    .orElse(false);
            if (!isBleed) {
                combat.setContinueActionAfterCombat(true);
            }
        }
    }

    /**
     * Burns {@code Morphean Blow} ({@code 101244}) at the end of the turn (end of
     * {@link Phase#DISCARD}) and clears the wildcard action prohibition placed on its host.
     *
     * @param game current game instance
     * @param src  in-play {@code Morphean Blow} card view
     */
    public static void burnMorpheanBlowEndOfTurn(Game game, View src) {
        if (game == null || src == null || !src.isInPlay()) {
            return;
        }
        src.attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .ifPresent(host -> {
                    if ("*".equals(host.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse(""))) {
                        host.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
                    }
                });
        StandardGameActions.burnPermanentToAshHeap(game, src);
    }

    // -------------------------------------------------------------------------
    // Mummify (101251)
    // -------------------------------------------------------------------------

    /**
     * Resolves {@code Mummify [ser]/[SER]} ({@code 101251}): unlocks {@code striker} immediately
     * during strike resolution ({@code [RTR 19970630]}) and defers torpor + card attachment to
     * after combat ends via {@link Attributes#MUMMIFY_PENDING_ATTACH} ({@code [RTR 20020501]}).
     *
     * @param game        current game instance
     * @param combat      active combat view
     * @param striker     striking vampire view
     * @param source      strike source view
     * @param effectLevel {@link Attributes#EFFECT_LEVEL_INFERIOR} or {@link Attributes#EFFECT_LEVEL_SUPERIOR}
     */
    public static void resolveMummifyStrike(
            Game game, CombatView combat, View striker, View source, String effectLevel) {
        striker.set(Attributes.LOCKED, false);
        View cardView = CombatCardHelpers.resolveCardFromStrikeSource(game, source);
        if (cardView != null) {
            appendCsvToken(combat, Attributes.MUMMIFY_PENDING_ATTACH,
                    cardView.id() + ":" + striker.id() + ":" + effectLevel);
        }
    }

    // -------------------------------------------------------------------------
    // Nosferatu Putrescence (101302)
    // -------------------------------------------------------------------------

    /**
     * Builds the combat-scoped {@code -1} strength {@link AttributeEffect} for
     * {@code Nosferatu Putrescence} ({@code 101302}).
     *
     * @return combat-scoped strength modifier
     */
    public static AttributeEffect nosferatuInCombatStrengthEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.game() == null) {
                    return current;
                }
                boolean inCombat = host.game().view().currentCombat()
                        .map(c -> c.isCombatant(host.id()))
                        .orElse(false);
                if (!inCombat) {
                    return current;
                }
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur - 1), "Nosferatu Putrescence (-1 strength)");
            }
        };
    }

    /**
     * Builds the target selection argument choosing an uncontested in-play Nosferatu in the
     * current combat for {@code Nosferatu Putrescence} ({@code 101302}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument nosferatuInCombatArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a Nosferatu in combat")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().view().currentCombat()
                        .map(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                                .filter(v -> v != null && v.isInPlay() && !v.isContested()
                                        && hasClan(Clan.NOSFERATU).test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Returns {@code true} if at least one uncontested Nosferatu is a combatant in the active combat.
     *
     * @param game current game instance
     * @return {@code true} when a legal Nosferatu target exists
     */
    public static boolean hasNosferatuInCombat(Game game) {
        return game != null && game.view().currentCombat()
                .map(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                        .anyMatch(v -> v != null && v.isInPlay() && !v.isContested()
                                && hasClan(Clan.NOSFERATU).test(game, v)))
                .orElse(false);
    }

    // -------------------------------------------------------------------------
    // The Oath (101307)
    // -------------------------------------------------------------------------

    /**
     * Adds {@code delta} oath counters from {@code sourceVampireId} onto {@code target}.
     *
     * @param target          vampire view receiving oath counters
     * @param sourceVampireId UUID of the vampire placing the oath counters
     * @param delta           positive number of oath counters to add
     */
    public static void addOathCounter(View target, UUID sourceVampireId, int delta) {
        if (target == null || sourceVampireId == null || delta <= 0) {
            return;
        }
        var map = LibraryCardSupport.parseOathCounters(
                target.optionalString(Attributes.OATH_COUNTERS).orElse(""));
        map.merge(sourceVampireId, delta, Integer::sum);
        String encoded = map.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .map(e -> e.getKey() + ":" + e.getValue())
                .reduce((a, b) -> a + "," + b)
                .orElse(null);
        target.set(Attributes.OATH_COUNTERS, encoded);
    }

    /**
     * Tests whether {@code subject} may play {@code The Oath} ({@code 101307}) in combat:
     * cancel-safe once per round and requires that the opposing vampire gained blood from
     * {@code Taste of Vitae} or stole blood from {@code subject} in this combat.
     *
     * @param game    current game instance
     * @param subject playing vampire view
     * @return {@code true} when {@code The Oath} is playable in combat
     */
    public static boolean isOathCombatUsable(Game game, View subject) {
        if (game == null || subject == null || !notPlayedCombatCardInRound("101307").test(game, subject)) {
            return false;
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> {
                    UUID oppId = c.opposingMinionId(subject.id());
                    return oppId != null && game.hasView(oppId)
                            && isVampire().test(game, game.getView(oppId))
                            && c.hasOathEligiblePair(oppId, subject.id());
                })
                .orElse(false);
    }

    /**
     * Tests whether {@code subject} may play {@code The Oath} ({@code 101307}) as a reaction:
     * once per round when the acting vampire stole blood from {@code subject} (recorded in
     * {@link Attributes#OATH_ELIGIBLE_PAIRS} on the active action).
     *
     * @param game    current game instance
     * @param subject reacting vampire view
     * @return {@code true} when {@code The Oath} is playable as a reaction
     */
    public static boolean isOathReactionUsable(Game game, View subject) {
        if (game == null || subject == null
                || !isReadyToReact().test(game, subject)
                || subject.isUsedInRound("101307")) {
            return false;
        }
        return game.view().currentAction()
                .map(action -> {
                    View actor = action.actingMinion();
                    if (actor == null || !isVampire().test(game, actor)) {
                        return false;
                    }
                    String raw = action.optionalString(Attributes.OATH_ELIGIBLE_PAIRS).orElse("");
                    String token = actor.id() + ":" + subject.id();
                    for (String entry : raw.split(",")) {
                        if (token.equals(entry.trim())) {
                            return true;
                        }
                    }
                    return false;
                })
                .orElse(false);
    }

    /**
     * Puts 1 oath counter from {@code subject} onto {@code target}, attaches {@code The Oath}
     * ({@code 101307}) to {@code subject} in play storing {@code target}'s UUID, and syncs its
     * provided directed action.
     *
     * @param game    current game instance
     * @param subject playing vampire view
     * @param target  opposing/acting vampire view receiving the oath counter
     * @param card    {@code The Oath} card view
     */
    public static void attachOathAndAddCounter(Game game, View subject, View target, View card) {
        if (game == null || subject == null || target == null) {
            return;
        }
        addOathCounter(target, subject.id(), 1);
        if (card != null) {
            card.moveTo(Region.IN_PLAY);
            card.set(Attributes.CONTROLLER, subject.controllerId());
            card.set(Attributes.TARGET_MINION, target.id());
            subject.attachView(card);
            card.syncProvidedGameActions();
            subject.reconcile();
            game.view().player(subject.controllerId()).reconcile();
            game.reconcile();
        }
    }

    // -------------------------------------------------------------------------
    // Octopod (101314)
    // -------------------------------------------------------------------------

    /**
     * Finds any ready, uncontested Blood Brother in the active combat sharing a circle with
     * {@code subject} (controlled by any Methuselah).
     *
     * @param game    current game instance
     * @param subject non-combatant Blood Brother playing {@code Octopod}
     * @return matching same-circle Blood Brother combatant, if any
     */
    public static Optional<View> findAnySameCircleCombatant(Game game, View subject) {
        if (game == null || subject == null) {
            return Optional.empty();
        }
        return game.view().currentCombat().flatMap(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                .filter(m -> m != null && !m.id().equals(subject.id())
                        && m.isInPlay() && !m.isContested()
                        && hasClan(Clan.BLOOD_BROTHER).test(game, m)
                        && ActionModifier.sameBloodBrotherCircleForSanguinus(subject, m))
                .findFirst());
    }

    /**
     * Grants {@code count} limited additional strikes to {@code bbId} for the current round when
     * {@link CombatView#canGainLimitedAdditionalStrike(UUID)} permits.
     *
     * @param combat active combat view
     * @param bbId   target Blood Brother combatant UUID
     * @param count  number of limited additional strikes ({@code 1} or {@code 2})
     */
    public static void grantOctopodAdditionalStrikes(CombatView combat, UUID bbId, int count) {
        if (combat != null && bbId != null && count > 0 && combat.canGainLimitedAdditionalStrike(bbId)) {
            combat.addLimitedAdditionalStrikes(bbId, count);
        }
    }

    // -------------------------------------------------------------------------
    // Personal Scourge (101395)
    // -------------------------------------------------------------------------

    /**
     * Suppresses {@code oppId}'s weapon strike damage for the remainder of the round and removes
     * any already-queued non-self weapon strike packets from simultaneous strike resolution
     * (preserving self-inflicted weapon damage per {@code [LSJ 19980216]}).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param oppId  opposing combatant UUID
     */
    public static void suppressAndClearOpposingWeaponDamage(Game game, CombatView combat, UUID oppId) {
        if (game == null || combat == null || oppId == null || !game.hasView(oppId)) {
            return;
        }
        View opp = game.getView(oppId);
        if (!isVampire().test(game, opp)) {
            return;
        }
        combat.suppressWeaponDamageThisRound(oppId);
        List<DamagePacket> existing = combat.pendingDamagePackets();
        List<DamagePacket> kept = new ArrayList<>(existing.size());
        boolean removed = false;
        for (DamagePacket p : existing) {
            boolean oppWeaponHit = oppId.equals(p.sourceEntityId())
                    && !oppId.equals(p.targetMinionId())
                    && p.sourceKind() == DamageSourceKind.MINION
                    && p.weaponEntityId() != null;
            if (oppWeaponHit) {
                removed = true;
            } else {
                kept.add(p);
            }
        }
        if (removed) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(kept));
        }
    }

    // -------------------------------------------------------------------------
    // Pounce (101426)
    // -------------------------------------------------------------------------

    /**
     * Resolves {@code Pounce} ({@code 101426}): on dodge, inflicts 1 environmental damage on
     * {@code striker} ({@code [LSJ 19970801]}) and grants the opponent a single-use press; on hit,
     * deals {@code strength + handStrikeDamageBonus + 2} hand-strike damage, marks the effect as
     * landed on the current strike pass so opposing future strikes are forbidden, and when used
     * with First Strike cancels the opponent's normal non-dodge non-S:CE strike
     * ({@code [LSJ 20011214]}).
     *
     * @param game       current game instance
     * @param combat     active combat view
     * @param striker    striking minion view
     * @param source     attached {@code Pounce} combat effect view
     * @param declared   striker's declared strike
     * @param opposing   opposing declared strike
     * @param oppPressId sub-effect ID granting the opponent an optional press on dodge
     */
    public static void resolvePounceStrike(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike declared,
            DeclaredStrike opposing,
            String oppPressId) {
        UUID oppId = combat.opposingMinionId(striker.id());
        if (opposing.kind() == StrikeKind.DODGE) {
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(striker.id())
                    .sourceKind(DamageSourceKind.CARD)
                    .sourceEntityId(striker.id())
                    .sourceCardId("101426")
                    .damageType(DamageType.NORMAL)
                    .initialAmount(1)
                    .build());
            CombatCardHelpers.attachCombatSubEffect(
                    game, combat, oppPressId, CombatEffectDuration.ROUND, oppId, 1);
            return;
        }
        if (source != null) {
            source.set(Attributes.OPTION, "landed");
            source.set(Attributes.COUNTERS, combat.strikePass());
        }
        if (declared != null && declared.firstStrike()
                && opposing.kind() != StrikeKind.DODGE
                && opposing.kind() != StrikeKind.COMBAT_ENDS
                && opposing.kind() != StrikeKind.NONE
                && !opposing.firstStrike()) {
            combat.set(Attributes.POUNCE_FIRST_STRIKE_CANCELED_MINION, oppId);
        }
        int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                + combat.handStrikeDamageBonus(striker.id()) + 2);
        if (dmg > 0) {
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(oppId)
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(striker.id())
                    .sourceCardId("101426")
                    .damageType(combat.handStrikeDamageType(striker.id()))
                    .initialAmount(dmg)
                    .fromHandStrike(true)
                    .build());
        }
    }

    // -------------------------------------------------------------------------
    // Projectile (101493)
    // -------------------------------------------------------------------------

    /**
     * Builds the optional ranged-weapon selection argument for {@code Projectile} ({@code 101493})
     * with full legality validation (weapon prohibitions, usage limits, min round, Molotov round
     * restriction, and strike restrictions).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument optionalRangedWeaponArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a ranged weapon to strike with (optional)")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> {
                    View subject = av.subject().orElse(null);
                    CombatView combat = av.game().view().currentCombat().orElse(null);
                    if (subject == null || combat == null || combat.isWeaponForbidden(subject.id())) {
                        return List.of();
                    }
                    return subject.attachedViews().stream()
                            .filter(v -> isValidProjectileWeapon(combat, subject.id(), v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static boolean isValidProjectileWeapon(CombatView combat, UUID subjectId, View v) {
        if (v == null || !v.isInPlay() || v.isContested()
                || v.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                || !subjectId.equals(v.attachedToId().orElse(null))) {
            return false;
        }
        if ("101235".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                && v.optionalInteger(Attributes.MOLOTOV_EQUIPPED_ROUND, -1) == combat.round()) {
            return false;
        }
        return v.optionalCard()
                .flatMap(Card::weaponDefinition)
                .filter(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                .filter(w -> !w.oncePerRound() || !combat.hasUsedWeaponThisRound(v.id()))
                .filter(w -> !w.oncePerCombat() || !combat.hasUsedWeaponThisCombat(v.id()))
                .filter(w -> combat.round() >= w.minRound())
                .filter(w -> combat.strikeRestrictionReason(subjectId,
                        StrikeCandidate.builder(StrikeKind.WEAPON_STRIKE)
                                .weaponCardId(v.id())
                                .strikeDefinitionId(w.strike().id())
                                .allowedRanges(w.strike().allowedRanges())
                                .build()).isEmpty())
                .isPresent();
    }

    /**
     * Resolves {@code Projectile} ({@code 101493}): executes a chosen ranged weapon strike with
     * full usage tracking, weapon modifiers, suppression, and ammo handling, or falls back to an
     * undodgeable 1R strike with {@code sourceCardId = "101493"}.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking vampire view
     * @param source   strike effect view
     * @param declared declared strike
     */
    public static void resolveProjectileStrike(
            Game game, CombatView combat, View striker, View source, DeclaredStrike declared) {
        UUID weaponId = source != null ? source.optionalId(Attributes.TARGET_CARD).orElse(null) : null;
        if (weaponId != null && !combat.isWeaponForbidden(striker.id()) && game.hasView(weaponId)) {
            View weaponView = game.getView(weaponId);
            if (isValidProjectileWeapon(combat, striker.id(), weaponView)) {
                WeaponDefinition weaponDef = weaponView.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .orElse(null);
                if (weaponDef != null) {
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
                        combat.addLimitedAdditionalStrikes(
                                striker.id(), weaponDef.limitedAdditionalStrikes());
                    }
                    List<DamagePacket> snapshot = combat.pendingDamagePackets();
                    weaponDef.strike().resolve(
                            game, combat, striker, weaponView, declared, DeclaredStrike.none());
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
                        int bonus = CombatModifier.weaponStrikeDamageBonus(
                                game, combat, striker, weaponView, weaponDef);
                        List<DamagePacket> after = new ArrayList<>(combat.pendingDamagePackets());
                        List<DamagePacket> rebuilt = new ArrayList<>(after.size());
                        boolean changed = false;
                        for (int i = 0; i < after.size(); i++) {
                            DamagePacket p = after.get(i);
                            if (i < snapshot.size()) {
                                rebuilt.add(p);
                                continue;
                            }
                            DamagePacket upd = p.weaponEntityId() == null
                                    ? p.withWeaponEntityId(weaponId) : p;
                            if (bonus != 0
                                    && upd.sourceKind() == DamageSourceKind.MINION
                                    && striker.id().equals(upd.sourceEntityId())
                                    && !striker.id().equals(upd.targetMinionId())
                                    && upd.initialAmount() > 0) {
                                int adjusted = Math.max(0, upd.initialAmount() + bonus);
                                if (adjusted <= 0) {
                                    changed = true;
                                    continue;
                                }
                                upd = upd.withInitialAmount(adjusted);
                            }
                            if (upd != p) {
                                changed = true;
                            }
                            rebuilt.add(upd);
                        }
                        if (changed) {
                            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(rebuilt));
                        }
                    }
                    return;
                }
            }
        }
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(combat.opposingMinionId(striker.id()))
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(striker.id())
                .sourceCardId("101493")
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build());
    }

    // -------------------------------------------------------------------------
    // Pulled Fangs (101515)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} may play {@code Pulled Fangs} ({@code 101515}): close range,
     * opposing vampire without {@code Pulled Fangs}, {@code subject} not leaving ready region,
     * {@code subject} inflicted strictly more unprevented minion strike damage than the opponent
     * this round (excluding retainer/environmental damage per {@code [TOM 19950304]}), and when
     * played in {@link CombatStep#END_OF_COMBAT} only if the round ended prematurely
     * ({@code [RTR 20030519]}).
     *
     * @param game    current game instance
     * @param subject playing minion view
     * @return {@code true} when {@code Pulled Fangs} is playable
     */
    public static boolean canPlayPulledFangs(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .filter(c -> c.range() == CombatRange.CLOSE)
                .filter(c -> c.step() == CombatStep.END_OF_ROUND
                        || (c.step() == CombatStep.END_OF_COMBAT && c.combatEndedByStrike()))
                .filter(c -> !c.isLeavingReadyRegion(subject.id()))
                .map(c -> {
                    UUID oppId = c.opposingMinionId(subject.id());
                    if (oppId == null || !game.hasView(oppId)) {
                        return false;
                    }
                    View opp = game.getView(oppId);
                    if (!isVampire().test(game, opp)) {
                        return false;
                    }
                    boolean moreDamage = c.opposingStrikeDamageThisRound(oppId)
                            > c.opposingStrikeDamageThisRound(subject.id());
                    boolean oppHasPulledFangs = opp.attachedViews().stream()
                            .anyMatch(v -> v.isInPlay()
                                    && "101515".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    return moreDamage && !oppHasPulledFangs;
                })
                .orElse(false);
    }

    /**
     * Attaches {@code Pulled Fangs} ({@code 101515}) to the opposing vampire, syncs its provided
     * actions, queues 1 preventable {@link DamageSourceKind#MINION} damage packet on the opposing
     * vampire, and enters {@link CombatStep#DAMAGE_RESOLUTION} returning to the current step.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code Pulled Fangs} combat effect view
     */
    public static void attachPulledFangs(Game game, CombatView combat, CombatEffectView eff) {
        eff.subject().ifPresent(subject -> {
            UUID oppId = combat.opposingMinionId(subject.id());
            if (oppId == null || !game.hasView(oppId)) {
                return;
            }
            View opp = game.getView(oppId);
            eff.sourceCardId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .ifPresent(card -> {
                        card.moveTo(Region.IN_PLAY);
                        card.set(Attributes.CONTROLLER, opp.controllerId());
                        opp.attachView(card);
                        card.syncProvidedGameActions();
                        opp.reconcile();
                        game.view().player(subject.controllerId()).reconcile();
                        if (!Objects.equals(subject.controllerId(), opp.controllerId())) {
                            game.view().player(opp.controllerId()).reconcile();
                        }
                        game.reconcile();
                    });
            CombatStep prevStep = combat.step();
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(oppId)
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(subject.id())
                    .sourceCardId("101515")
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

    /**
     * Resolves one of the two {@code +1} stealth actions required to burn a specific attached
     * {@code Pulled Fangs} ({@code 101515}) ({@code [ANK 20170202-2]}).
     *
     * @param game   current game instance
     * @param action resolving {@link ActionView}
     */
    public static void resolvePulledFangsBurnAction(Game game, ActionView action) {
        View card = action.sourceCard()
                .filter(v -> v.isInPlay()
                        && "101515".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .orElseGet(() -> action.targetMinion()
                        .flatMap(host -> host.attachedViews().stream()
                                .filter(v -> v.isInPlay()
                                        && "101515".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .findFirst())
                        .orElse(null));
        if (card == null) {
            return;
        }
        int next = card.optionalInteger(Attributes.COUNTERS, 0) + 1;
        card.set(Attributes.COUNTERS, next);
        if (next >= 2) {
            StandardGameActions.burnPermanentToAshHeap(game, card);
            game.reconcile();
        }
    }

    // -------------------------------------------------------------------------
    // Putrefaction (101525)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} may choose not to unlock as normal and burn an attached
     * {@code Putrefaction} ({@code 101525}) during its own controller's unlock phase (allowed
     * even if prevented from unlocking by another effect per {@code [RTR 20070707]}).
     *
     * @param game     current game instance
     * @param provider in-play {@code Putrefaction} card view
     * @param subject  attached host minion view
     * @return {@code true} when usable
     */
    public static boolean canBurnPutrefactionOnUnlock(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay() || provider.isContested()) {
            return false;
        }
        if (game.view().phase() != Phase.UNLOCK
                || game.view().currentWindow() != GameWindow.UNLOCK_PHASE) {
            return false;
        }
        if (!Objects.equals(subject.controllerId(), game.view().activePlayerId())) {
            return false;
        }
        return provider.attachedToId().map(subject.id()::equals).orElse(false);
    }

    /**
     * Resolves {@code Putrefaction}'s ({@code 101525}) unlock-phase burn: keeps the host locked
     * if it was locked (or unlocked normally this turn), without locking a minion that was already
     * unlocked entering the unlock phase, and burns {@code Putrefaction} via
     * {@link StandardGameActions#burnPermanentToAshHeap}.
     *
     * @param game current game instance
     * @param av   resolving {@link GameActionView}
     */
    public static void resolvePutrefactionUnlockBurn(Game game, GameActionView av) {
        av.subject().ifPresent(host -> {
            boolean unlockedNormally = host.optionalBoolean(UNLOCKED_NORMALLY_THIS_TURN, false);
            boolean currentlyLocked = host.optionalBoolean(Attributes.LOCKED, false);
            if (unlockedNormally || currentlyLocked) {
                host.set(Attributes.LOCKED, true);
                host.set(UNLOCKED_NORMALLY_THIS_TURN, (String) null);
            }
        });
        av.provider().ifPresent(p -> {
            StandardGameActions.burnPermanentToAshHeap(game, p);
            game.reconcile();
        });
    }

    // -------------------------------------------------------------------------
    // Reality Mirror (101561)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code Reality Mirror} ({@code 101561}) has already been played (including
     * canceled plays per {@code [ANK 20190104]}) during this game.
     *
     * @param game current game instance
     * @return {@code true} when already played this game
     */
    public static boolean isRealityMirrorPlayedThisGame(Game game) {
        if (game == null) {
            return false;
        }
        String raw = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .anyMatch("101561"::equals);
    }

    /**
     * Lists all combat cards in the opposing combatant's controller's ash heap that are currently
     * playable by {@code subject} via {@code Reality Mirror} ({@code 101561}), allowing a temporary
     * basic-level grant of at most 1 required discipline while still enforcing all clan/sect/other
     * restrictions ({@code [LSJ 20020426]}).
     *
     * @param game    current game instance
     * @param subject Malkavian antitribu vampire view
     * @return list of playable ash-heap combat {@link CardView}s
     */
    public static List<CardView> eligibleRealityMirrorAshCards(Game game, View subject) {
        if (game == null || subject == null || isRealityMirrorPlayedThisGame(game)) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return List.of();
        }
        UUID oppId = combat.opposingMinionId(subject.id());
        if (oppId == null || !game.hasView(oppId)) {
            return List.of();
        }
        PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
        if (oppCtrl == null) {
            return List.of();
        }
        List<CardView> eligible = new ArrayList<>();
        for (CardView cv : CombatCardHelpers.combatCardsInAshHeap(oppCtrl)) {
            if ("101561".equals(cv.optionalString(Attributes.CARD_ID).orElse(null))) {
                continue;
            }
            if (findPlayableCombatAction(game, combat, subject, cv, true).isPresent()) {
                eligible.add(cv);
            }
        }
        return eligible;
    }

    /**
     * Resolves {@code Reality Mirror} ({@code 101561}): records the once-per-game play marker and
     * plays the chosen combat card from the opposing Methuselah's ash heap as if from hand
     * (temporarily granting basic level of 1 missing required discipline if needed), returning the
     * card to its owner's ash heap rather than stealing it to hand.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code Reality Mirror} combat effect view
     */
    public static void resolveRealityMirror(Game game, CombatView combat, CombatEffectView eff) {
        if (!isRealityMirrorPlayedThisGame(game)) {
            appendCsvToken(game.view(), Attributes.PLAYED_ONCE_PER_GAME_CARDS, "101561");
        }
        View subject = eff.subject().orElse(null);
        UUID chosenId = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (subject == null || chosenId == null || !game.hasView(chosenId)) {
            return;
        }
        View chosen = game.getView(chosenId);
        if (!(chosen instanceof CardView cv) || cv.region() != Region.ASH_HEAP) {
            return;
        }
        findPlayableCombatAction(game, combat, subject, cv, true).ifPresent(match ->
                executeCombatCardAsIfFromHand(game, combat, subject, cv, match, false));
    }

    private record PlayableActionMatch(GameActionDefinition definition, String grantedBasicDiscipline) {
    }

    private static Optional<PlayableActionMatch> findPlayableCombatAction(
            Game game, CombatView combat, View subject, View cardView, boolean allowOneBasicDiscipline) {
        Card card = cardView.optionalCard().orElse(null);
        if (card == null) {
            return Optional.empty();
        }
        List<GameActionDefinition> actions = card.gameActions(game)
                .filter(ga -> ga.type() == GameActionType.COMBAT)
                .toList();
        // First pass: check if directly playable without temporary discipline grant.
        for (GameActionDefinition ga : actions) {
            if (isCombatActionCurrentlyPlayable(game, combat, subject, cardView, ga)) {
                return Optional.of(new PlayableActionMatch(ga, null));
            }
        }
        if (!allowOneBasicDiscipline) {
            return Optional.empty();
        }
        // Second pass: try granting basic level of 1 required discipline the vampire lacks.
        for (GameActionDefinition ga : actions) {
            for (String disc : ga.requiredDisciplines()) {
                if (disc == null || disc.isBlank()) {
                    continue;
                }
                String attr = net.vekn.vtes.cards.DisciplineHelper.toDiscipline(disc);
                if (attr == null) {
                    continue;
                }
                DisciplineLevel current = subject.enumValue(attr, DisciplineLevel.class).value();
                if (current != null && current != DisciplineLevel.NONE) {
                    continue;
                }
                String prevRaw = subject.get(attr);
                try {
                    subject.set(attr, DisciplineLevel.INFERIOR);
                    if (isCombatActionCurrentlyPlayable(game, combat, subject, cardView, ga)) {
                        return Optional.of(new PlayableActionMatch(ga, attr));
                    }
                } finally {
                    subject.set(attr, prevRaw);
                }
            }
        }
        return Optional.empty();
    }

    private static boolean isCombatActionCurrentlyPlayable(
            Game game, CombatView combat, View subject, View cardView, GameActionDefinition ga) {
        if (!ga.isAssignable(game, subject)) {
            return false;
        }
        CombatEffectDefinition ced = ga.combatEffectDefinition().orElse(null);
        if (ced != null && !ced.usableSteps().isEmpty() && !ced.usableSteps().contains(combat.step())) {
            return false;
        }
        Card card = cardView.optionalCard().orElse(null);
        if (card != null) {
            int printedBlood = LibraryCombatHelpers.cardInt(card, Card.BLOOD_COST);
            int printedPool = LibraryCombatHelpers.cardInt(card, Card.POOL_COST);
            PlayerView ctrl = game.view().player(subject.controllerId());
            CardCostCalculator.EffectiveCost effCost = CardCostCalculator.effectiveCost(new CostContext(
                    game, card, cardView, GameActionType.COMBAT, subject, ctrl,
                    ga.effectLevel(), printedBlood, printedPool, 0, 0));
            if (subject.optionalInteger(Attributes.BLOOD, 0) < effCost.bloodCost()) {
                return false;
            }
            if (ctrl != null && ctrl.pool() < effCost.poolCost()) {
                return false;
            }
        }
        return ga.isUsable(game, subject);
    }

    private static void executeCombatCardAsIfFromHand(
            Game game,
            CombatView combat,
            View subject,
            View cardView,
            PlayableActionMatch match,
            boolean keepInPlay) {
        GameActionDefinition ga = match.definition();
        String grantedAttr = match.grantedBasicDiscipline();
        String prevRaw = grantedAttr != null ? subject.get(grantedAttr) : null;
        Card card = cardView.optionalCard().orElse(null);
        try {
            if (grantedAttr != null) {
                subject.set(grantedAttr, DisciplineLevel.INFERIOR);
            }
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
                            false,
                            false);
                }
            }
        } finally {
            if (grantedAttr != null) {
                subject.set(grantedAttr, prevRaw);
            }
        }
        // Keep ash-heap cards in their owner's ash heap unless explicitly kept in play (Magazine)
        // or placed into play by the played card's own onAttach effect.
        if (!keepInPlay && cardView instanceof CardView cv && cv.region() == Region.HAND) {
            cv.moveTo(Region.ASH_HEAP);
        }
        game.reconcile();
    }

    // -------------------------------------------------------------------------
    // Reform Body (101581)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} is a controlled vampire currently being burned in combat
     * (excluding Blood Hunt referendums per {@code [LSJ 20010814-4]}).
     *
     * @param game    current game instance
     * @param subject vampire view
     * @return {@code true} when {@code Reform Body} is playable in combat
     */
    public static boolean isBeingBurnedInCombat(Game game, View subject) {
        if (game == null || subject == null || !subject.isInPlay() || subject.isContested()) {
            return false;
        }
        if (game.view().currentReferendum().isPresent()) {
            return false;
        }
        return game.view().currentCombat()
                .map(c -> c.isBeingBurned(subject.id()))
                .orElse(false);
    }

    /**
     * Tests whether {@code subject} is a controlled vampire being burned by an unblocked diablerie
     * action during resolution ({@link ActionState#BLOCKS_DECLINED} or {@link ActionState#POST_ACTION}),
     * preventing premature play during {@link ActionState#SELECT_BLOCKERS}.
     *
     * @param game    current game instance
     * @param subject vampire view
     * @return {@code true} when {@code Reform Body} is playable as a diablerie reaction
     */
    public static boolean isBeingBurnedInActionResolution(Game game, View subject) {
        if (!CombatCardHelpers.isBeingDiablerizedInAction(game, subject)) {
            return false;
        }
        return game.view().currentAction()
                .map(a -> a.state() == ActionState.BLOCKS_DECLINED
                        || a.state() == ActionState.POST_ACTION)
                .orElse(false);
    }

    /**
     * Tests whether {@code subject} is a controlled vampire targeted by a burn-causing card/effect
     * (such as {@code Amaranth}) currently in {@link GameWindow#CANCEL_WINDOW}, excluding Blood
     * Hunt referendums ({@code [LSJ 20010814-4]}).
     *
     * @param game    current game instance
     * @param subject vampire view
     * @return {@code true} when {@code Reform Body} can intercept the pending burn
     */
    public static boolean isBeingBurnedInCancelWindow(Game game, View subject) {
        if (game == null || subject == null || !subject.isInPlay() || subject.isContested()) {
            return false;
        }
        if (game.view().currentReferendum().isPresent()
                || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            return false;
        }
        if (CombatShard1StubHelpers.isBeingAmaranthanedInCancelWindow(game, subject)) {
            return true;
        }
        return game.view().currentCombat()
                .map(c -> c.isBeingBurned(subject.id()))
                .orElse(false);
    }

    /**
     * Resolves {@code Reform Body}'s ({@code 101581}) cancel-window burn interception: cancels the
     * parent burn/Amaranth action, sends {@code subject} to torpor instead, and optionally grants
     * {@code bonusBlood} capped at capacity.
     *
     * @param game       current game instance
     * @param av         resolving cancel-window {@link GameActionView}
     * @param bonusBlood {@code 0} for {@code [vic]}, {@code 2} for {@code [VIC]}
     */
    public static void resolveReformBodyCancelBurn(Game game, GameActionView av, int bonusBlood) {
        av.subject().ifPresent(vamp -> {
            av.cancelParent();
            game.view().currentCombat().ifPresent(c -> c.removePendingRegionChange(vamp.id()));
            if (vamp.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
                game.queue().push(Events.changeMinionRegion(
                        vamp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
            }
            if (bonusBlood > 0) {
                StandardGameActions.gainBloodCapped(vamp, bonusBlood);
            }
            game.reconcile();
        });
    }

    // -------------------------------------------------------------------------
    // Revelation of Wrath (101626)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} may play {@code Revelation of Wrath} ({@code 101626}):
     * cancel-safe once per round, at {@link CombatStep#END_OF_ROUND} (or {@link CombatStep#END_OF_COMBAT}
     * if ended prematurely via S:CE per {@code [RTR 20030519]}), when the opposing minion's
     * non-environmental strikes inflicted {@code >= 2} total damage or {@code >= 1} aggravated
     * damage (including prevented and immune damage per {@code [ANK 20200925]}
     * {@code [ANK 20210324-2]}). Usable even if {@code subject} is going to torpor or burning
     * ({@code [ANK 20201122]}).
     *
     * @param game    current game instance
     * @param subject playing vampire view
     * @return {@code true} when usable
     */
    public static boolean canPlayRevelationOfWrath(Game game, View subject) {
        if (game == null || subject == null || !notPlayedCombatCardInRound("101626").test(game, subject)) {
            return false;
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .filter(c -> c.step() == CombatStep.END_OF_ROUND
                        || (c.step() == CombatStep.END_OF_COMBAT && c.combatEndedByStrike()))
                .map(c -> {
                    UUID oppId = c.opposingMinionId(subject.id());
                    int oppNormal = c.rawStrikeNormalDamageDealtThisRound(oppId);
                    int oppAgg = c.rawStrikeAggDamageDealtThisRound(oppId);
                    return (oppNormal + oppAgg) >= 2 || oppAgg >= 1;
                })
                .orElse(false);
    }

    /**
     * Resolves {@code Revelation of Wrath} ({@code 101626}): places 1 corruption counter
     * (or 2 at {@code [SER]} if opposing minion inflicted {@code >= 3} total or {@code >= 2}
     * aggravated strike damage this round) using the canonical {@code playerId:count} CSV format.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param eff      attached {@code Revelation of Wrath} effect view
     * @param superior {@code true} for {@code [SER]}, {@code false} for {@code [ser]}
     */
    public static void resolveRevelationOfWrath(
            Game game, CombatView combat, CombatEffectView eff, boolean superior) {
        eff.subject().ifPresent(subject -> {
            UUID oppId = combat.opposingMinionId(subject.id());
            if (oppId == null || !game.hasView(oppId)) {
                return;
            }
            View opp = game.getView(oppId);
            int oppNormal = combat.rawStrikeNormalDamageDealtThisRound(oppId);
            int oppAgg = combat.rawStrikeAggDamageDealtThisRound(oppId);
            int oppTotal = oppNormal + oppAgg;
            int counters = (superior && (oppTotal >= 3 || oppAgg >= 2)) ? 2 : 1;
            MinionActionResolvers.addCorruptionCounter(opp, subject.controllerId(), counters);
        });
    }

    // -------------------------------------------------------------------------
    // Rigor Mortis (101636)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} may use {@code Rigor Mortis [THN]}'s ({@code 101636})
     * once-per-round maneuver cancel during {@link CombatStep#DETERMINE_RANGE}.
     *
     * @param game     current game instance
     * @param provider in-play {@code Rigor Mortis} card view
     * @param subject  combatant vampire view
     * @return {@code true} when an opposing maneuver can be canceled this round
     */
    public static boolean canUseRigorMortisCancelManeuver(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay() || provider.isContested()) {
            return false;
        }
        if (!provider.attachedToId().map(subject.id()::equals).orElse(false)) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())
                || combat.step() != CombatStep.DETERMINE_RANGE) {
            return false;
        }
        if (combat.hasRoundUsedAction("101636:cancel_maneuver:" + subject.id())) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(subject.id());
        return oppId != null && oppId.equals(combat.lastManeuverMinionId().orElse(null));
    }

    /**
     * Resolves {@code Rigor Mortis [THN]}'s ({@code 101636}) optional once-per-round maneuver
     * cancel: reverts the range change, clears {@link Attributes#LAST_MANEUVER_MINION} and
     * {@link Attributes#LAST_MANEUVER_SOURCE}, preserves {@code COMMITTED_STRIKE_SOURCE}
     * ({@code [LSJ 20050228-3]} {@code [ANK 20230111]}), and removes any non-strike maneuver+press
     * effect so its press is also canceled ({@code [ANK 20230114]}).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    invoked cancel-maneuver combat effect view
     */
    public static void resolveRigorMortisCancelManeuver(
            Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> {
            combat.markRoundUsedAction("101636:cancel_maneuver:" + sid);
            CombatRange prevRange = combat.range() == CombatRange.LONG
                    ? CombatRange.CLOSE : CombatRange.LONG;
            combat.setRange(prevRange);
            UUID maneuverSourceId = combat.optionalId(Attributes.LAST_MANEUVER_SOURCE).orElse(null);
            combat.set(Attributes.LAST_MANEUVER_MINION, (UUID) null);
            combat.set(Attributes.LAST_MANEUVER_SOURCE, (UUID) null);
            if (maneuverSourceId != null && game.hasView(maneuverSourceId)) {
                View src = game.getView(maneuverSourceId);
                if (src instanceof CombatEffectView ce
                        && ce.definition().strikeDefinition().isEmpty()
                        && !ce.definition().pressGrants().isEmpty()) {
                    game.removeEntity(ce.id());
                    combat.reconcile();
                }
            }
            combat.recordCombatLog("RANGE_CHANGE", sid,
                    "Rigor Mortis cancels opposing maneuver; range reverts to " + prevRange.name());
        });
    }

    // -------------------------------------------------------------------------
    // Riposte (101637)
    // -------------------------------------------------------------------------

    /**
     * Builds the {@code Riposte} ({@code 101637}) S:CE combat effect with deferred post-combat
     * unpreventable damage at close range ({@code [LSJ 19970915]} {@code [RTR 20041202]}
     * {@code [RTR 20020501]} {@code [ANK 20170111]} {@code [LSJ 20031123]}).
     *
     * @param defId            combat effect definition ID
     * @param postCombatDamage {@code 1} for {@code [cel]}, {@code 2} for {@code [CEL]}
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder riposteEffect(String defId, int postCombatDamage) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId, StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            boolean dealDmg = opposing.kind() != StrikeKind.DODGE
                                    && combat.range() == CombatRange.CLOSE;
                            if (source != null) {
                                source.set(Attributes.COUNTERS, dealDmg ? postCombatDamage : 0);
                            }
                        })
                        .build())
                .onCombatEnd((game, combat, eff) -> {
                    int dmg = eff.optionalInteger(Attributes.COUNTERS, 0);
                    if (dmg > 0
                            && game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isEmpty()
                            && game.view().optionalId(Attributes.QUEUED_COMBAT_PARENT_ACTION).isEmpty()) {
                        eff.subjectId().ifPresent(subId ->
                                applyRipostePostCombatDamage(game, combat, combat.opposingMinionId(subId), dmg));
                    }
                });
    }

    /**
     * Applies {@code Riposte}'s ({@code 101637}) post-combat unpreventable damage honoring
     * {@code Target Vitals} ({@code [ANK 20170111]}) and {@code incomingDamageBonus}, while
     * executing any resulting torpor transition outside the active combat context so
     * {@code Anathema} does not trigger ({@code [LSJ 20031123]}).
     *
     * @param game     current game instance
     * @param combat   ending combat view
     * @param targetId opposing minion UUID
     * @param amount   base damage amount ({@code 1} or {@code 2})
     */
    public static void applyRipostePostCombatDamage(
            Game game, CombatView combat, UUID targetId, int amount) {
        if (game == null || combat == null || targetId == null || amount <= 0 || !game.hasView(targetId)) {
            return;
        }
        View target = game.getView(targetId);
        if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            return;
        }
        int effectiveAmount = amount;
        for (CombatEffectView eff : combat.attachedEffects()) {
            UUID subject = eff.subjectId().orElse(null);
            if ((subject == null || targetId.equals(subject))
                    && eff.hasRemainingUses()
                    && eff.definition().incomingDamageBonus() > 0) {
                effectiveAmount += eff.definition().incomingDamageBonus();
            }
        }
        UUID oppStrikerId = combat.isCombatant(targetId) ? combat.opposingMinionId(targetId) : null;
        if (oppStrikerId != null) {
            for (CombatEffectView effect : List.copyOf(combat.attachedEffects())) {
                if ("101942:aim".equals(effect.definition().id())
                        && oppStrikerId.equals(effect.subjectId().orElse(null))) {
                    effectiveAmount += 2;
                    game.removeEntity(effect.id());
                }
            }
        }
        if (target.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
            int nextBlood = Math.max(0, target.optionalInteger(Attributes.BLOOD, 0) - effectiveAmount);
            target.set(Attributes.BLOOD, nextBlood);
            if (nextBlood <= 0) {
                StandardGameActions.burnPermanentToAshHeap(game, target);
            }
            return;
        }
        if (isImbued().test(game, target)) {
            int nextLife = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - effectiveAmount);
            target.set(Attributes.LIFE, nextLife);
            if (nextLife <= 0) {
                target.moveTo(Region.INCAPACITATED);
                game.reconcile();
            }
            return;
        }
        if (isAlly().test(game, target)) {
            int nextLife = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - effectiveAmount);
            target.set(Attributes.LIFE, nextLife);
            if (nextLife <= 0) {
                StandardGameActions.burnPermanentToAshHeap(game, target);
            }
            return;
        }
        int blood = target.optionalInteger(Attributes.BLOOD, 0);
        if (blood >= effectiveAmount) {
            StandardGameActions.payBlood(target, effectiveAmount);
            return;
        }
        target.set(Attributes.BLOOD, 0);
        UUID savedCombat = game.view().optionalId(Attributes.CURRENT_COMBAT).orElse(null);
        try {
            game.view().set(Attributes.CURRENT_COMBAT, (UUID) null);
            GameEventHandler.dispatchTriggersNow(
                    game, TriggerContext.minionLeaveReady(targetId, Region.TORPOR, target.controllerId()));
            target.set(Attributes.LOCKED, true);
            target.moveTo(Region.TORPOR);
            GameEventHandler.dispatchTriggersNow(
                    game, TriggerContext.of(TriggerType.MINION_ENTER_TORPOR, targetId));
        } finally {
            if (savedCombat != null) {
                game.view().set(Attributes.CURRENT_COMBAT, savedCombat);
            }
        }
        target.optionalId(Attributes.CONTROLLER)
                .map(game.view()::player)
                .ifPresent(PlayerView::reconcile);
        game.reconcile();
    }

    // -------------------------------------------------------------------------
    // Rockheart (101646)
    // -------------------------------------------------------------------------

    /**
     * Prevents half (rounded up, computed from {@link DamagePacket#initialAmount()} so two copies
     * prevent all damage) of each matching preventable opposing strike damage packet targeting
     * {@code targetId} that allows Visceratika ({@code vis}) prevention. When {@code trackEffect}
     * is non-null, each prevented packet ID is recorded so {@code [VIS]} never double-prevents the
     * current strike ({@code [PIB 20120116]}).
     *
     * @param combat      active combat view
     * @param targetId    defending/preventing vampire UUID
     * @param trackEffect optional {@code Rockheart [VIS]} combat effect for packet deduplication
     * @param external    {@code true} when invoked in {@link CombatStep#DAMAGE_RESOLUTION}
     *                    ({@code applyExternalPrevention}), {@code false} when invoked in
     *                    {@code onDamageQueued} ({@code applyPreDamagePrevention})
     */
    public static void preventHalfStrikeDamage(
            CombatView combat, UUID targetId, CombatEffectView trackEffect, boolean external) {
        if (combat == null || targetId == null) {
            return;
        }
        Set<String> visDisc = Set.of("vis");
        for (DamagePacket pkt : List.copyOf(combat.pendingDamagePackets())) {
            if (pkt.remaining() <= 0
                    || pkt.unpreventable()
                    || !targetId.equals(pkt.targetMinionId())
                    || pkt.sourceKind() != DamageSourceKind.MINION
                    || !pkt.allowsPreventionByDisciplines(visDisc)) {
                continue;
            }
            if (trackEffect != null) {
                String pktKey = "rockheart_pkt_" + pkt.packetId();
                if (trackEffect.isUsedInCombatRound(pktKey)) {
                    continue;
                }
                trackEffect.markUsedInCombatRound(pktKey);
            }
            int halfUp = Math.min((pkt.initialAmount() + 1) / 2, pkt.remaining());
            if (halfUp <= 0) {
                continue;
            }
            if (external) {
                combat.applyExternalPrevention(pkt.packetId(), halfUp);
            } else {
                combat.applyPreDamagePrevention(pkt.packetId(), halfUp);
            }
        }
    }
}
