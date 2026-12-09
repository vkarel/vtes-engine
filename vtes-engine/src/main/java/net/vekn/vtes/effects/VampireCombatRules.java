package net.vekn.vtes.effects;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;

/**
 * Combat strike, damage, immunity, and post-combat special-text rules delegated from {@link VampireSpecialRules}.
 */
final class VampireCombatRules {

    private VampireCombatRules() {
    }

    // =========================================================================
    // Combat Hooks (CombatView)
    // =========================================================================

    /**
     * Returns any temporary hand-size bonus granted to {@code combatant}'s controller while
     * {@code combatant} is in combat.
     *
     * @param game      current game instance
     * @param combatant acting or defending combatant view
     * @return hand-size bonus during combat ({@code >= 0})
     */
    static int combatHandSizeBonus(Game game, View combatant) {
        if (game == null || combatant == null || combatant.isContested()) {
            return 0;
        }
        // Dancin' Dana (200314 ADV) [MERGED] & Henri Lavenant (200589): +1 hand size while in combat
        String cardId = combatant.optionalString(Attributes.CARD_ID).orElse(null);
        if ("200589".equals(cardId)
                || (combatant.optionalBoolean(Attributes.MERGED, false) && "200314".equals(cardId))) {
            return 1;
        }
        return 0;
    }

    /**
     * Tests whether {@code striker} has an innate conditional first-strike ability against
     * {@code opposing}.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking minion view, may be null
     * @param opposing opposing minion view, may be null
     * @return {@code true} if innate first strike applies
     */
    static boolean hasInnateFirstStrike(Game game, CombatView combat, View striker, View opposing) {
        if (game == null || striker == null || opposing == null || striker.isContested()) {
            return false;
        }
        String strikerCardId = striker.optionalString(Attributes.CARD_ID).orElse(null);
        // Wise Frog (201472): strikes with first strike in combat with a younger vampire
        if ("201472".equals(strikerCardId)) {
            return CardRequirements.isVampire().test(game, opposing)
                    && opposing.integerValue(Attributes.CAPACITY, 0).value()
                            < striker.integerValue(Attributes.CAPACITY, 0).value();
        }
        // Elimelech the Twice-Damned (200410): strikes with first strike
        if ("200410".equals(strikerCardId)) {
            return true;
        }
        // Jack Dawson (ADV) (200654): first strike in combat with a werewolf
        if ("200654".equals(strikerCardId)) {
            return isWerewolf(opposing);
        }
        return false;
    }

    private static boolean isWerewolf(View minion) {
        if (minion == null) {
            return false;
        }
        String sub = minion.optionalString(Card.SUBTYPE)
                .or(() -> minion.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                .orElse("");
        if (sub != null && sub.toLowerCase(Locale.ROOT).contains("werewolf")) {
            return true;
        }
        String name = minion.optionalCard().map(Card::name).orElse("");
        return name != null && name.toLowerCase(Locale.ROOT).contains("werewolf");
    }

    /**
     * Fires vampire reactions whenever unprevented combat damage is recorded against {@code target}
     * in {@code combat} ({@code Franciscus} {@code 200477}: burned without going to torpor if he
     * takes more than 3 damage during a single combat).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param target damaged combatant view
     * @param amount unprevented damage points recorded
     */
    static void onCombatDamageInflicted(Game game, CombatView combat, View target, int amount) {
        if (game == null || combat == null || target == null || amount <= 0 || target.isContested()) {
            return;
        }
        // Franciscus (200477): burned (without going into torpor) if he takes > 3 damage in a single combat
        if ("200477".equals(target.optionalString(Attributes.CARD_ID).orElse(null))) {
            int total = combat.optionalInteger(VampireWave11GFactories.FRANCISCUS_COMBAT_DAMAGE, 0) + amount;
            combat.set(VampireWave11GFactories.FRANCISCUS_COMBAT_DAMAGE, total);
            if (total > 3) {
                combat.recordPendingRegionChange(
                        new PendingRegionChange(target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
            }
        }
        // Violet Tremain (201449): if Violet inflicts >= 2 damage with a hand strike to an opposing vampire, -1 capacity at end of combat
        if (CardRequirements.isVampire().test(game, target)) {
            UUID oppId = combat.opposingMinionId(target.id());
            if (oppId != null && game.hasView(oppId)) {
                View opp = game.getView(oppId);
                boolean isHandStrike = combat.declaredStrike(oppId)
                        .map(ds -> ds.kind() == net.vekn.vtes.enums.StrikeKind.HAND_STRIKE)
                        .orElse(false);
                if (!opp.isContested()
                        && "201449".equals(opp.optionalString(Attributes.CARD_ID).orElse(null))
                        && isHandStrike) {
                    int total = combat.optionalInteger(VampireWave12EFactories.VIOLET_HAND_DAMAGE, 0) + amount;
                    combat.set(VampireWave12EFactories.VIOLET_HAND_DAMAGE, total);
                    if (total >= 2) {
                        opp.set(VampireWave12EFactories.VIOLET_CAP_TARGET, target.id());
                    }
                }
            }
        }
    }

    /**
     * Tests whether {@code subject} is allowed to use strikes requiring Blood Sorcery
     * ({@code [tha]}) during the first round of combat even when the strike card normally forbids
     * first-round use ({@code Al-Ashrad, Amr of Alamut (ADV)} {@code 200036}, {@code Hector
     * Trelane} {@code 200582}, or active {@code Shotgun Ritual} {@code 101770}).
     *
     * @param game    current game instance, may be null
     * @param subject striking minion view, may be null
     * @return {@code true} if round-1 Blood Sorcery strikes are allowed for {@code subject}
     */
    static boolean allowsFirstRoundBloodSorceryStrike(Game game, View subject) {
        if (game == null || subject == null || subject.isContested()) {
            return false;
        }
        String cardId = subject.optionalString(Attributes.CARD_ID).orElse(null);
        if ("200036".equals(cardId) || "200582".equals(cardId)) {
            return true;
        }
        String token = "shotgunRitual:" + subject.id();
        return game.view().currentCombat()
                .map(c -> token.equals(c.optionalString(Attributes.OPTION).orElse(null)))
                .orElse(false);
    }

    /**
     * Returns extra hand-strike damage granted by {@code strikerId}'s vampire special text
     * (e.g., {@code Harry Reese}'s {@code +1} damage against non-mortal allies).
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param strikerId striking minion UUID
     * @return hand-strike damage delta
     */
    static int handStrikeDamageBonus(Game game, CombatView combat, UUID strikerId) {
        if (game == null || combat == null || strikerId == null || !game.hasView(strikerId)) {
            return 0;
        }
        View striker = game.getView(strikerId);
        if (striker.isContested()) {
            return 0;
        }
        int bonus = 0;
        String strikerCardId = striker.optionalString(Attributes.CARD_ID).orElse(null);
        UUID oppId = combat.opposingMinionId(strikerId);
        View opp = (oppId != null && game.hasView(oppId)) ? game.getView(oppId) : null;
        // Harry Reese (200574): damage-dealing strikes against non-mortal allies are at +1 damage
        if ("200574".equals(strikerCardId) && isOpposingNonMortalAlly(game, combat, strikerId)) {
            bonus += 1;
        }
        // Count Vladimir Rustovitch (200296): +1 strength in combat with a werewolf
        if ("200296".equals(strikerCardId) && isWerewolf(opp)) {
            bonus += 1;
        }
        // Adonai (200014): +1 strength when in combat with a Tremere
        if ("200014".equals(strikerCardId) && opp != null
                && CardRequirements.hasClan("Tremere").test(game, opp)) {
            bonus += 1;
        }
        // Barry (200170): +1 strength when in combat with an ally or a younger vampire
        if ("200170".equals(strikerCardId) && opp != null
                && (CardRequirements.isAlly().test(game, opp)
                        || (CardRequirements.isVampire().test(game, opp)
                                && opp.integerValue(Attributes.CAPACITY, 0).value()
                                        < striker.integerValue(Attributes.CAPACITY, 0).value()))) {
            bonus += 1;
        }
        // Blythe Candeleria (200210): -1 strength when in combat with a Malkavian
        if ("200210".equals(strikerCardId) && opp != null
                && CardRequirements.hasClan("Malkavian").test(game, opp)) {
            bonus -= 1;
        }
        // Basil (200173): older vampires get +1 strength in combat with Basil
        if (opp != null && !opp.isContested()
                && "200173".equals(opp.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, striker)
                && striker.integerValue(Attributes.CAPACITY, 0).value()
                        > opp.integerValue(Attributes.CAPACITY, 0).value()) {
            bonus += 1;
        }
        // Cynthia Ingold (200306) & Dedefra (200328): +1 strength in combat with a Camarilla vampire
        if (("200306".equals(strikerCardId) || "200328".equals(strikerCardId))
                && opp != null
                && CardRequirements.isVampire().test(game, opp)
                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, opp)) {
            bonus += 1;
        }
        // Jamal (200668): +1 strength in combat with an ally or a Camarilla vampire
        if ("200668".equals(strikerCardId) && opp != null
                && (CardRequirements.isAlly().test(game, opp)
                        || (CardRequirements.isVampire().test(game, opp)
                                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, opp)))) {
            bonus += 1;
        }
        // Danny Larkshill (200318): +1 strength in combat with a younger vampire
        if ("200318".equals(strikerCardId) && opp != null
                && CardRequirements.isVampire().test(game, opp)
                && opp.integerValue(Attributes.CAPACITY, 0).value()
                        < striker.integerValue(Attributes.CAPACITY, 0).value()) {
            bonus += 1;
        }
        // Erinyi (200433): -1 strength in combat with a Gangrel antitribu
        if ("200433".equals(strikerCardId) && opp != null
                && CardRequirements.hasClan("Gangrel antitribu").test(game, opp)) {
            bonus -= 1;
        }
        // Chas Giovanni Tello (200268): +1 strength in combat with a titled vampire
        if ("200268".equals(strikerCardId) && opp != null
                && CardRequirements.isVampire().test(game, opp)
                && CardRequirements.isTitled().test(game, opp)) {
            bonus += 1;
        }
        // Marianna (200925): +1 strength in combat with a Giovanni
        if ("200925".equals(strikerCardId) && opp != null
                && CardRequirements.hasClan("Giovanni").test(game, opp)) {
            bonus += 1;
        }
        // Dominique Santo Paulo (200359): +1 strength in combat with Nosferatu or Nosferatu antitribu
        if ("200359".equals(strikerCardId) && opp != null
                && CardRequirements.hasAnyClan("Nosferatu", "Nosferatu antitribu").test(game, opp)) {
            bonus += 1;
        }
        // Don Michael Antonio Giovanni (200363): +1 strength on any round of combat after the first
        if ("200363".equals(strikerCardId) && combat.round() > 1) {
            bonus += 1;
        }
        // Echo (200399): +1 strength in combat with a Red List minion
        if ("200399".equals(strikerCardId) && opp != null
                && CardRequirements.isRedList().test(game, opp)) {
            bonus += 1;
        }
        // Francis Milliner (200475): +1 strength in combat with a Toreador or Toreador antitribu
        if ("200475".equals(strikerCardId) && opp != null
                && CardRequirements.hasAnyClan("Toreador", "Toreador antitribu").test(game, opp)) {
            bonus += 1;
        }
        return bonus;
    }

    private static boolean isOpposingNonMortalAlly(Game game, CombatView combat, UUID strikerId) {
        if (combat == null) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(strikerId);
        if (oppId == null || !game.hasView(oppId)) {
            return false;
        }
        View opp = game.getView(oppId);
        if (!CardRequirements.isAlly().test(game, opp)) {
            return false;
        }
        String subtype = opp.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse("");
        return subtype == null || !subtype.toLowerCase(Locale.ROOT).contains("mortal");
    }

    /**
     * Returns extra weapon-strike damage granted by {@code striker}'s vampire special text when
     * striking with {@code weapon}.
     *
     * @param game    current game instance
     * @param combat  active combat view
     * @param striker striking minion view
     * @param weapon  resolved weapon definition
     * @return signed damage delta to apply to positive weapon damage packets
     */
    static int weaponStrikeDamageBonus(
            Game game, CombatView combat, View striker, WeaponDefinition weapon) {
        if (game == null || striker == null || weapon == null || striker.isContested()) {
            return 0;
        }
        String strikerId = striker.optionalString(Attributes.CARD_ID).orElse(null);
        int bonus = 0;
        // Nuriel (201069): +1 damage with melee weapons
        if ("201069".equals(strikerId) && weapon.weaponType() == WeaponDefinition.WeaponType.MELEE) {
            bonus += 1;
        }
        // Jaroslav Pascek (200678) & Elihu (200409): +2 damage with melee weapons
        if (("200678".equals(strikerId) || "200409".equals(strikerId))
                && weapon.weaponType() == WeaponDefinition.WeaponType.MELEE) {
            bonus += 2;
        }
        // Casino Reeds (200252) & The Dracon (200385): +1 damage with ranged strikes (even at close range)
        if (("200252".equals(strikerId) || "200385".equals(strikerId))
                && weapon.strike().allowedRanges().contains(CombatRange.LONG)) {
            bonus += 1;
        }
        // Joaquin Murietta (200708): at long range, strikes with guns (ranged weapons) are at +1 damage
        if ("200708".equals(strikerId)
                && combat != null
                && combat.range() == CombatRange.LONG
                && weapon.weaponType() == WeaponDefinition.WeaponType.RANGED) {
            bonus += 1;
        }
        // Harry Reese (200574): +1 damage on damage-dealing strikes against non-mortal allies
        if ("200574".equals(strikerId) && isOpposingNonMortalAlly(game, combat, striker.id())) {
            bonus += 1;
        }
        // Mateusz Gryzbowsky (200958): at long range, strikes inflict 1 less damage
        if ("200958".equals(strikerId) && combat != null && combat.range() == CombatRange.LONG) {
            bonus -= 1;
        }
        return bonus;
    }

    /**
     * Returns {@code true} if {@code striker}'s vampire special text makes strikes with
     * {@code weapon} undodgeable (e.g., {@code Elihu} {@code 200409} with melee weapons).
     *
     * @param game    current game instance
     * @param combat  active combat view
     * @param striker striking minion view
     * @param weapon  resolved weapon definition
     * @return {@code true} when this weapon strike cannot be dodged
     */
    static boolean isWeaponStrikeUndodgeable(
            Game game, CombatView combat, View striker, WeaponDefinition weapon) {
        if (game == null || striker == null || weapon == null || striker.isContested()) {
            return false;
        }
        String strikerId = striker.optionalString(Attributes.CARD_ID).orElse(null);
        // Elihu (200409): strikes with melee weapons cannot be dodged
        return "200409".equals(strikerId) && weapon.weaponType() == WeaponDefinition.WeaponType.MELEE;
    }

    /**
     * Returns extra strike damage granted by {@code striker}'s vampire special text when resolving
     * a non-weapon effect {@link StrikeDefinition} that inflicts positive damage (e.g.,
     * {@code Casino Reeds}'s {@code +1} damage with ranged strikes).
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param striker   striking minion view
     * @param strikeDef resolved strike definition
     * @return signed damage delta to apply to positive strike damage packets
     */
    static int effectStrikeDamageBonus(
            Game game, CombatView combat, View striker, StrikeDefinition strikeDef) {
        if (game == null || striker == null || strikeDef == null || striker.isContested()) {
            return 0;
        }
        String strikerId = striker.optionalString(Attributes.CARD_ID).orElse(null);
        int bonus = 0;
        // Casino Reeds (200252) & The Dracon (200385): +1 damage with ranged strikes (even at close range)
        if (("200252".equals(strikerId) || "200385".equals(strikerId))
                && strikeDef.allowedRanges().contains(CombatRange.LONG)) {
            bonus += 1;
        }
        // Harry Reese (200574): +1 damage on damage-dealing strikes against non-mortal allies
        if ("200574".equals(strikerId) && isOpposingNonMortalAlly(game, combat, striker.id())) {
            bonus += 1;
        }
        // Mateusz Gryzbowsky (200958): at long range, strikes inflict 1 less damage
        if ("200958".equals(strikerId) && combat != null && combat.range() == CombatRange.LONG) {
            bonus -= 1;
        }
        // Reverend Blackwood (201182): damaging strikes requiring Blood Sorcery [tha] inflict +1 damage
        if ("201182".equals(strikerId) && isBloodSorceryStrike(game, combat, striker, strikeDef)) {
            bonus += 1;
        }
        return bonus;
    }

    private static boolean isBloodSorceryStrike(
            Game game, CombatView combat, View striker, StrikeDefinition strikeDef) {
        if (combat != null) {
            Card src = combat.declaredStrike(striker.id())
                    .flatMap(DeclaredStrike::optionalSourceCardId)
                    .filter(game::hasView)
                    .map(game::getView)
                    .flatMap(View::optionalCard)
                    .orElse(null);
            if (src != null && src.get(Disciplines.BLOOD_SORCERY) != null
                    && !src.get(Disciplines.BLOOD_SORCERY).isBlank()) {
                return true;
            }
        }
        String defId = strikeDef.id();
        int colon = defId != null ? defId.indexOf(':') : -1;
        if (colon > 0) {
            Card card = game.cards().byId(defId.substring(0, colon));
            return card != null && card.get(Disciplines.BLOOD_SORCERY) != null
                    && !card.get(Disciplines.BLOOD_SORCERY).isBlank();
        }
        return false;
    }

    /**
     * Returns the number of aggravated damage points inflicted on {@code target} in {@code combat}
     * that are converted to normal damage by {@code target}'s vampire special text (recording
     * per-combat usage state on {@code combat}).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param target   damaged minion view
     * @param aggTotal incoming aggravated damage total
     * @return points converted from aggravated to normal ({@code 0..aggTotal})
     */
    static int aggravatedConvertedToNormal(Game game, CombatView combat, View target, int aggTotal) {
        if (game == null || combat == null || target == null || aggTotal <= 0 || target.isContested()) {
            return 0;
        }
        // Merrill Molitor (200979): once each combat, treat 1 aggravated damage inflicted on him as normal damage
        if ("200979".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && !combat.optionalBoolean(Attributes.MERRILL_AGG_TREATED_NORMAL, false)) {
            combat.set(Attributes.MERRILL_AGG_TREATED_NORMAL, true);
            return 1;
        }
        // Jalan-Aajav (200667) & Karsh (200757): once/round burned 1 blood to treat aggravated damage as normal
        if (combat.id().toString().equals(target.optionalString(VampireWave10GFactories.AGG_NORMAL_COMBAT).orElse(null))
                && target.optionalInteger(VampireWave10GFactories.AGG_NORMAL_ROUND, 0) == combat.round()) {
            return aggTotal;
        }
        return 0;
    }

    /**
     * Tests whether {@code minionId}'s hand strikes deal aggravated damage due to vampire special
     * text (e.g., {@code Étienne Fauberge} in combat with a Baali or Ministry).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param minionId striking minion UUID
     * @return {@code true} if hand strikes are aggravated
     */
    static boolean isHandStrikeAggravated(Game game, CombatView combat, UUID minionId) {
        if (game == null || combat == null || minionId == null || !game.hasView(minionId)) {
            return false;
        }
        View striker = game.getView(minionId);
        if (striker.isContested()) {
            return false;
        }
        String strikerCardId = striker.optionalString(Attributes.CARD_ID).orElse(null);
        // Bajazet al-Nasir (200162), Lambach (200810), Mary the Black (200948): hand strikes aggravated for current round when activated
        String roundToken = combat.id() + ":" + combat.round();
        if ("200162".equals(strikerCardId)
                && roundToken.equals(striker.optionalString(VampireWave11BFactories.BAJAZET_AGG_ROUND).orElse(null))) {
            return true;
        }
        if ("200810".equals(strikerCardId)
                && roundToken.equals(striker.optionalString(VampireWave12AFactories.LAMBACH_AGG_ROUND).orElse(null))) {
            return true;
        }
        if ("200948".equals(strikerCardId)
                && roundToken.equals(striker.optionalString(VampireWave12AFactories.MARY_BLACK_AGG_ROUND).orElse(null))) {
            return true;
        }
        if ("200157".equals(strikerCardId)
                && roundToken.equals(striker.optionalString(VampireWave13EFactories.BABA_YAGA_AGG_ROUND).orElse(null))) {
            return true;
        }
        if (!"200439".equals(strikerCardId)) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(minionId);
        if (oppId == null || !game.hasView(oppId)) {
            return false;
        }
        View opp = game.getView(oppId);
        return CardRequirements.hasClan("Baali").test(game, opp)
                || CardRequirements.hasClan("Ministry").test(game, opp);
    }

    /**
     * Returns additional blood stolen by {@code striker} when resolving a blood-stealing strike
     * backed by {@code source} / {@code strikeId} ({@code Ardan Lane} {@code 200128}: {@code +1}
     * blood on {@code [tha]} blood-steal strikes).
     *
     * @param game     current game instance
     * @param striker  striking minion view
     * @param source   backing strike source view, may be null
     * @param strikeId strike definition identifier, may be null
     * @return non-negative extra blood stolen
     */
    static int stealBloodStrikeBonus(Game game, View striker, View source, String strikeId) {
        if (game == null || striker == null || striker.isContested()) {
            return 0;
        }
        // Ardan Lane (200128): steals +1 additional blood with a strike requiring Blood Sorcery [tha]
        if ("200128".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))) {
            Card card = null;
            if (source != null) {
                card = source.optionalCard()
                        .or(() -> source.optionalString(Attributes.CARD_ID).map(id -> safeCardById(game, id)))
                        .or(() -> source.optionalId(Attributes.SOURCE_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .flatMap(View::optionalCard))
                        .orElse(null);
            }
            if (card == null && strikeId != null && !strikeId.isBlank()) {
                int colon = strikeId.indexOf(':');
                String prefix = colon > 0 ? strikeId.substring(0, colon) : strikeId;
                card = safeCardById(game, prefix);
            }
            if (card != null && card.get(Disciplines.BLOOD_SORCERY) != null
                    && !card.get(Disciplines.BLOOD_SORCERY).isBlank()) {
                return 1;
            }
        }
        // The Dracon (200385): steals +1 additional blood/life with ranged strikes (even at close range)
        if ("200385".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))) {
            Card card = resolveStrikeCard(game, source, strikeId);
            boolean ranged = card != null && card.gameActions(game)
                    .anyMatch(d -> d.combatEffectDefinition()
                            .flatMap(CombatEffectDefinition::strikeDefinition)
                            .map(sd -> sd.allowedRanges().contains(CombatRange.LONG))
                            .orElse(false));
            if (ranged) {
                return 1;
            }
        }
        return 0;
    }

    private static Card resolveStrikeCard(Game game, View source, String strikeId) {
        Card card = null;
        if (source != null) {
            card = source.optionalCard()
                    .or(() -> source.optionalString(Attributes.CARD_ID).map(id -> safeCardById(game, id)))
                    .or(() -> source.optionalId(Attributes.SOURCE_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .flatMap(View::optionalCard))
                    .orElse(null);
        }
        if (card == null && strikeId != null && !strikeId.isBlank()) {
            int colon = strikeId.indexOf(':');
            String prefix = colon > 0 ? strikeId.substring(0, colon) : strikeId;
            card = safeCardById(game, prefix);
        }
        return card;
    }

    private static Card safeCardById(Game game, String id) {
        if (game == null || id == null || id.isBlank()) {
            return null;
        }
        try {
            return game.cards().byId(id);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /**
     * Tests whether {@code target} is immune to {@code packet} due to vampire special text
     * ({@code Helena (ADV)} {@code 200587} {@code [MERGED]} immune to damage from demons).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param packet incoming damage packet
     * @param target target minion view
     * @return {@code true} if damage is ignored completely
     */
    static boolean isImmuneToDamage(Game game, CombatView combat, DamagePacket packet, View target) {
        if (game == null || packet == null || target == null || target.isContested()) {
            return false;
        }
        String targetCardId = target.optionalString(Attributes.CARD_ID).orElse(null);
        // Carolina Vález (200249): immune to damage from allies and retainers (combat and non-combat)
        if ("200249".equals(targetCardId)) {
            UUID sourceId = packet.sourceEntityId();
            if (sourceId != null && game.hasView(sourceId)) {
                View source = game.getView(sourceId);
                if (isAllyOrRetainer(game, source)) {
                    return true;
                }
            }
        }
        // Mictlantecuhtli (200984): immune to damage from weapons (combat and non-combat)
        if ("200984".equals(targetCardId)) {
            UUID sourceId = packet.sourceEntityId();
            if (sourceId != null && game.hasView(sourceId)) {
                View source = game.getView(sourceId);
                if (source.optionalCard().map(c -> c.weaponDefinition().isPresent()).orElse(false)) {
                    return true;
                }
            }
            if (combat != null && packet.sourceKind() == DamageSourceKind.MINION) {
                UUID oppId = combat.opposingMinionId(target.id());
                boolean oppWeaponStrike = oppId != null && combat.declaredStrike(oppId)
                        .map(s -> s.kind() == StrikeKind.WEAPON_STRIKE || s.weaponCardId() != null)
                        .orElse(false);
                if (oppWeaponStrike) {
                    return true;
                }
            }
        }
        // Helena (ADV) (200587) [MERGED]: immune to damage from demons
        if ("200587".equals(targetCardId)
                && target.optionalBoolean(Attributes.MERGED, false)) {
            UUID sourceId = packet.sourceEntityId();
            if (sourceId != null && game.hasView(sourceId)) {
                View source = game.getView(sourceId);
                return source.optionalCard().map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    if (sub != null && sub.toLowerCase(Locale.ROOT).contains("demon")) {
                        return true;
                    }
                    String name = c.name();
                    return name != null && name.toLowerCase(Locale.ROOT).contains("demon");
                }).orElse(false);
            }
        }
        return false;
    }

    /**
     * Tests whether {@code target} is immune to damage from {@code source} outside combat as well
     * (e.g. {@code Carolina Vález} {@code 200249} immune to damage from allies and retainers).
     *
     * @param game   current game instance
     * @param target damaged minion view
     * @param source damage source view (ally or retainer)
     * @return {@code true} if {@code target} is immune to damage from {@code source}
     */
    static boolean isImmuneToSourceDamage(Game game, View target, View source) {
        if (game == null || target == null || source == null || target.isContested()) {
            return false;
        }
        String targetCardId = target.optionalString(Attributes.CARD_ID).orElse(null);
        if ("200249".equals(targetCardId) && isAllyOrRetainer(game, source)) {
            return true;
        }
        return "200984".equals(targetCardId)
                && source.optionalCard().map(c -> c.weaponDefinition().isPresent()).orElse(false);
    }

    private static boolean isAllyOrRetainer(Game game, View source) {
        if (CardRequirements.isAlly().test(game, source)) {
            return true;
        }
        return source.optionalCard()
                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    /**
     * Tests whether a normal damage packet inflicted on {@code target} is upgraded to aggravated
     * by vampire special text (e.g., {@code Selena} taking damage from a werewolf).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param packet incoming damage packet
     * @param target target minion view
     * @return {@code true} if damage should be upgraded to aggravated
     */
    static boolean shouldUpgradeDamageToAggravated(
            Game game, CombatView combat, DamagePacket packet, View target) {
        if (game == null || packet == null || target == null || target.isContested()) {
            return false;
        }
        // Selena (201261): damage inflicted on Selena by a werewolf is aggravated
        if (!"201261".equals(target.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        UUID sourceId = packet.sourceEntityId();
        if (sourceId == null || !game.hasView(sourceId)) {
            return false;
        }
        View source = game.getView(sourceId);
        return source.optionalCard().map(c -> {
            String sub = c.get(Card.SUBTYPE);
            if (sub != null && sub.toLowerCase(Locale.ROOT).contains("werewolf")) {
                return true;
            }
            String name = c.name();
            return name != null && name.toLowerCase(Locale.ROOT).contains("werewolf");
        }).orElse(false);
    }

    /**
     * Applies post-combat vampire triggers after a combat closes.
     *
     * @param game                   current game instance
     * @param actingMinionId         acting combatant UUID
     * @param defendingMinionId      defending combatant UUID
     * @param marielPostCombatDamage whether {@code Mariel, Lady Thunder} ended this combat
     * @param amaranthResolved       whether {@code Amaranth} resolved during this combat
     */
    static void onCombatEnded(
            Game game,
            UUID actingMinionId,
            UUID defendingMinionId,
            boolean marielPostCombatDamage,
            boolean amaranthResolved) {
        if (game == null) {
            return;
        }
        if (marielPostCombatDamage) {
            applyMarielPostCombatDamage(game, actingMinionId, defendingMinionId);
        }
        markMariePierreFollowupIfApplicable(game, actingMinionId, defendingMinionId);
        markGoldPanDanUnlockIfApplicable(game, actingMinionId, defendingMinionId);
        markIanCarfaxUnlockIfApplicable(game, actingMinionId, defendingMinionId);
        markMatasunthaPoolIfApplicable(game, actingMinionId, defendingMinionId);
        applyAmeliaPostCombatBurnIfApplicable(game, actingMinionId, defendingMinionId);
        applyJasonBlockerBurnIfApplicable(game, actingMinionId, defendingMinionId);
        if (!amaranthResolved) {
            markLorenzoStealIfApplicable(game, actingMinionId, defendingMinionId);
        }
        promoteMartheCombatCards(game, actingMinionId);
        promoteMartheCombatCards(game, defendingMinionId);
        markAkramRematchIfApplicable(game, actingMinionId, defendingMinionId);
        markSaschaTorporHandSizeIfApplicable(game, actingMinionId, defendingMinionId);
        applyVioletTremainCapacityReduction(game, actingMinionId);
        applyVioletTremainCapacityReduction(game, defendingMinionId);
        applyCagliostroPostCombatCorruption(game, actingMinionId, defendingMinionId);
        applyCagliostroPostCombatCorruption(game, defendingMinionId, actingMinionId);
    }

    private static void applyCagliostroPostCombatCorruption(Game game, UUID candidateId, UUID opposingId) {
        if (candidateId == null || opposingId == null
                || !game.hasView(candidateId) || !game.hasView(opposingId)) {
            return;
        }
        View cag = game.getView(candidateId);
        if (!cag.isContested()
                && "200231".equals(cag.optionalString(Attributes.CARD_ID).orElse(null))) {
            UUID blockerId = cag.optionalId(VampireWave13AFactories.CAGLIOSTRO_BLOCKER_ID).orElse(null);
            cag.set(VampireWave13AFactories.CAGLIOSTRO_BLOCKER_ID, (UUID) null);
            if (opposingId.equals(blockerId)) {
                View opp = game.getView(opposingId);
                if (opp.isInPlay() && cag.controllerId() != null) {
                    StandardGameActions.addCorruptionCounter(opp, cag.controllerId(), 1);
                }
            }
        }
    }

    private static void applyVioletTremainCapacityReduction(Game game, UUID minionId) {
        if (minionId == null || !game.hasView(minionId)) {
            return;
        }
        View m = game.getView(minionId);
        if ("201449".equals(m.optionalString(Attributes.CARD_ID).orElse(null))) {
            UUID targetId = m.optionalId(VampireWave12EFactories.VIOLET_CAP_TARGET).orElse(null);
            m.set(VampireWave12EFactories.VIOLET_CAP_TARGET, (UUID) null);
            if (targetId != null && game.hasView(targetId)) {
                View victim = game.getView(targetId);
                if (victim.isInPlay() && CardRequirements.isVampire().test(game, victim)) {
                    int cap = victim.integerValue(Attributes.CAPACITY, 1).value();
                    victim.set(Attributes.CAPACITY, Math.max(1, cap - 1));
                }
            }
        }
    }

    private static void markSaschaTorporHandSizeIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        armSaschaIfOpponentInTorpor(game, m1, m2);
        armSaschaIfOpponentInTorpor(game, m2, m1);
    }

    private static void armSaschaIfOpponentInTorpor(Game game, View candidate, View opponent) {
        if (!candidate.isContested()
                && candidate.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "201244".equals(candidate.optionalString(Attributes.CARD_ID).orElse(null))
                && !candidate.optionalBoolean(VampireWave12DFactories.SASCHA_HAND_SIZE_USED, false)
                && opponent.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                && CardRequirements.isVampire().test(game, opponent)) {
            candidate.set(VampireWave12DFactories.SASCHA_HAND_SIZE_READY, true);
        }
    }

    private static void markAkramRematchIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        if (m1.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && m2.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
            if (!m1.isContested() && "200033".equals(m1.optionalString(Attributes.CARD_ID).orElse(null))) {
                m1.set(VampireWave11AFactories.AKRAM_REMATCH_TARGET, m2.id());
            }
            if (!m2.isContested() && "200033".equals(m2.optionalString(Attributes.CARD_ID).orElse(null))) {
                m2.set(VampireWave11AFactories.AKRAM_REMATCH_TARGET, m1.id());
            }
            // Jalal Sayad (200666): once each turn after combat ends, burn 1 blood to start a new combat
            if (!m1.isContested() && "200666".equals(m1.optionalString(Attributes.CARD_ID).orElse(null))) {
                m1.set(VampireWave11FFactories.JALAL_REMATCH_TARGET, m2.id());
            }
            if (!m2.isContested() && "200666".equals(m2.optionalString(Attributes.CARD_ID).orElse(null))) {
                m2.set(VampireWave11FFactories.JALAL_REMATCH_TARGET, m1.id());
            }
        }
    }

    private static void promoteMartheCombatCards(Game game, UUID minionId) {
        if (minionId == null || !game.hasView(minionId)) {
            return;
        }
        View m = game.getView(minionId);
        if ("200942".equals(m.optionalString(Attributes.CARD_ID).orElse(null))) {
            String played = m.optionalString(VampireWave10IFactories.MARTHE_COMBAT_CARDS).orElse("");
            m.set(VampireWave10IFactories.MARTHE_COMBAT_CARDS, (String) null);
            if (!played.isBlank()) {
                m.set(VampireWave10IFactories.MARTHE_RECOVERABLE_CARDS, played);
            }
        }
    }

    /**
     * Tests whether an animal retainer's abilities are currently suppressed by {@code Midget}
     * ({@code 200985}) acting or being in combat.
     *
     * @param game     current game instance
     * @param retainer candidate permanent view
     * @return {@code true} if {@code retainer} is an animal retainer suppressed by Midget
     */
    static boolean isAnimalRetainerSuppressed(Game game, View retainer) {
        if (game == null || retainer == null || retainer.isContested()) {
            return false;
        }
        Card card = retainer.optionalCard().orElse(null);
        if (card == null || !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
            return false;
        }
        // Stanislava (201312): retainers employed by minions opposing Stanislava in combat lose their abilities
        UUID hostId = retainer.optionalId(Attributes.ATTACHED_TO).orElse(null);
        if (hostId != null) {
            boolean opposingStanislava = game.view().currentCombat()
                    .filter(c -> c.isCombatant(hostId))
                    .map(c -> c.opposingMinionId(hostId))
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(opp -> !opp.isContested()
                            && opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && "201312".equals(opp.optionalString(Attributes.CARD_ID).orElse(null)))
                    .isPresent();
            if (opposingStanislava) {
                return true;
            }
        }
        String sub = card.get(Card.SUBTYPE);
        if (sub == null || !sub.toLowerCase(Locale.ROOT).contains("animal")) {
            return false;
        }
        boolean midgetActing = game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .filter(a -> !a.isContested()
                        && "200985".equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                .isPresent();
        if (midgetActing) {
            return true;
        }
        return game.view().currentCombat()
                .map(c -> isReadyMidget(game, c.actingMinionId()) || isReadyMidget(game, c.defendingMinionId()))
                .orElse(false);
    }

    private static boolean isReadyMidget(Game game, UUID minionId) {
        if (minionId == null || !game.hasView(minionId)) {
            return false;
        }
        View v = game.getView(minionId);
        return !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "200985".equals(v.optionalString(Attributes.CARD_ID).orElse(null));
    }

    /**
     * Tracks consecutive-round hand damage inflicted by {@code Smallpox Griet} ({@code 201299}),
     * placing a pox counter on {@code target} whenever Smallpox inflicts hand damage in
     * consecutive rounds of a combat.
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param strikerId striking minion UUID
     * @param target    damaged opposing minion view
     */
    static void onCombatHandDamageInflicted(
            Game game, CombatView combat, UUID strikerId, View target) {
        if (game == null || combat == null || strikerId == null || target == null || !game.hasView(strikerId)) {
            return;
        }
        View striker = game.getView(strikerId);
        if (striker.isContested()
                || !"201299".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))) {
            return;
        }
        int round = combat.round();
        int lastRound = combat.optionalInteger(VampireWave10IFactories.SMALLPOX_LAST_HAND_ROUND, -1);
        if (lastRound == round - 1) {
            target.set(VampireWave10IFactories.SMALLPOX_POX_COUNTERS,
                    target.optionalInteger(VampireWave10IFactories.SMALLPOX_POX_COUNTERS, 0) + 1);
        }
        combat.set(VampireWave10IFactories.SMALLPOX_LAST_HAND_ROUND, round);
    }

    private static void applyJasonBlockerBurnIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        applyJasonBlockerBurnForPair(game, m1, m2);
        applyJasonBlockerBurnForPair(game, m2, m1);
    }

    private static void applyJasonBlockerBurnForPair(Game game, View jasonCand, View opposing) {
        UUID recordedBlocker = jasonCand.optionalId(VampireWave10CFactories.JASON_BLOCKER_TO_BURN).orElse(null);
        if (recordedBlocker != null && recordedBlocker.equals(opposing.id())) {
            jasonCand.set(VampireWave10CFactories.JASON_BLOCKER_TO_BURN, (UUID) null);
            if (opposing.isInPlay()
                    && CardRequirements.isVampire().test(game, opposing)
                    && opposing.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(opposing, 1);
            }
        }
    }

    private static void applyAmeliaPostCombatBurnIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        applyAmeliaBurnForPair(game, m1, m2);
        applyAmeliaBurnForPair(game, m2, m1);
    }

    private static void applyAmeliaBurnForPair(Game game, View ameliaCand, View opposing) {
        if (!ameliaCand.isInPlay()
                || ameliaCand.isContested()
                || !"200072".equals(ameliaCand.optionalString(Attributes.CARD_ID).orElse(null))
                || !opposing.isInPlay()) {
            return;
        }
        if (CardRequirements.isVampire().test(game, opposing)) {
            if (opposing.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(opposing, 1);
            }
        } else {
            int life = opposing.optionalInteger(Attributes.LIFE, 0) - 1;
            if (life <= 0) {
                opposing.burn(Region.ASH_HEAP);
            } else {
                opposing.set(Attributes.LIFE, life);
            }
        }
    }

    /**
     * Applies {@code Arianne, The Conqueror}'s ({@code 200133}) 1 post-combat damage after combat
     * fully ends (only when combat did not continue and no queued combat launched).
     *
     * @param game     current game instance
     * @param targetId opposing minion UUID, may be null
     */
    static void applyAriannePostCombatDamage(Game game, UUID targetId) {
        if (game == null || targetId == null || !game.hasView(targetId)) {
            return;
        }
        View target = game.getView(targetId);
        if (target.isInPlay()) {
            VampireWave9DFactories.applyOneDamageToMinion(game, target);
        }
    }

    private static void markLorenzoStealIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        markLorenzoForPair(m1, m2);
        markLorenzoForPair(m2, m1);
    }

    private static void markLorenzoForPair(View lorenzoCand, View opposing) {
        Region oppRegion = opposing.optionalEnum(Attributes.REGION, Region.class, null);
        if (!lorenzoCand.isContested()
                && lorenzoCand.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "200858".equals(lorenzoCand.optionalString(Attributes.CARD_ID).orElse(null))
                && oppRegion != Region.READY
                && oppRegion != Region.REMOVED) {
            lorenzoCand.set(VampireWave9FFactories.LORENZO_STEAL_TARGET, opposing.id());
        }
    }

    private static void markGoldPanDanUnlockIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        markGoldPanDanForPair(m1, m2);
        markGoldPanDanForPair(m2, m1);
    }

    private static void markGoldPanDanForPair(View danCand, View opposing) {
        if (!danCand.isContested()
                && danCand.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "200527".equals(danCand.optionalString(Attributes.CARD_ID).orElse(null))
                && opposing.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            danCand.set(VampireWave9BFactories.GOLD_PAN_DAN_UNLOCK_READY, true);
        }
    }

    private static void markIanCarfaxUnlockIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        markIanCarfaxForPair(m1, m2);
        markIanCarfaxForPair(m2, m1);
    }

    private static void markIanCarfaxForPair(View ianCand, View opposing) {
        if (!ianCand.isContested()
                && ianCand.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "201697".equals(ianCand.optionalString(Attributes.CARD_ID).orElse(null))
                && opposing.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            ianCand.set(VampireWave13DFactories.IAN_CARFAX_UNLOCK_READY, true);
        }
    }

    private static void markMatasunthaPoolIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        markMatasunthaForPair(m1, m2);
        markMatasunthaForPair(m2, m1);
    }

    private static void markMatasunthaForPair(View mataCand, View opposing) {
        if (!mataCand.isContested()
                && mataCand.isInPlay()
                && "200956".equals(mataCand.optionalString(Attributes.CARD_ID).orElse(null))
                && opposing.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            mataCand.set(VampireWave13EFactories.MATASUNTHA_POOL_READY, true);
        }
    }

    private static void applyMarielPostCombatDamage(Game game, UUID actingId, UUID defendingId) {
        for (UUID cid : List.of(actingId, defendingId)) {
            if (cid == null || !game.hasView(cid)) {
                continue;
            }
            View combatant = game.getView(cid);
            if (!combatant.isInPlay()) {
                continue;
            }
            for (View att : List.copyOf(combatant.attachedViews())) {
                if (att.isInPlay() && att.optionalCard()
                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false)) {
                    int life = att.optionalInteger(Attributes.LIFE, 0) - 1;
                    if (life <= 0) {
                        att.burn(Region.ASH_HEAP);
                    } else {
                        att.set(Attributes.LIFE, life);
                    }
                }
            }
            if (CardRequirements.isVampire().test(game, combatant)) {
                int blood = combatant.optionalInteger(Attributes.BLOOD, 0);
                if (blood >= 1) {
                    combatant.set(Attributes.BLOOD, blood - 1);
                } else if (combatant.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                    game.queue().push(Events.changeMinionRegion(
                            combatant.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                }
            } else {
                int life = combatant.optionalInteger(Attributes.LIFE, 0) - 1;
                if (life <= 0) {
                    combatant.burn(Region.ASH_HEAP);
                } else {
                    combatant.set(Attributes.LIFE, life);
                }
            }
        }
    }

    private static void markMariePierreFollowupIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId) {
        if (actingMinionId == null || defendingMinionId == null
                || !game.hasView(actingMinionId) || !game.hasView(defendingMinionId)) {
            return;
        }
        View m1 = game.getView(actingMinionId);
        View m2 = game.getView(defendingMinionId);
        markMariePierreForPair(game, m1, m2);
        markMariePierreForPair(game, m2, m1);
    }

    private static void markMariePierreForPair(Game game, View samediCand, View opposing) {
        if (opposing.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !CardRequirements.hasClan("Samedi").test(game, samediCand)) {
            return;
        }
        UUID ctrlId = samediCand.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null) {
            return;
        }
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(samediCand.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "200928".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(mp -> mp.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, opposing.id()));
    }
}
