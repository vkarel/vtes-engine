package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.PendingRegionChange;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireWave10CFactories;
import net.vekn.vtes.effects.VampireWave10IFactories;
import net.vekn.vtes.effects.VampireWave11AFactories;
import net.vekn.vtes.effects.VampireWave11FFactories;
import net.vekn.vtes.effects.VampireWave11GFactories;
import net.vekn.vtes.effects.VampireWave12DFactories;
import net.vekn.vtes.effects.VampireWave12EFactories;
import net.vekn.vtes.effects.VampireWave13AFactories;
import net.vekn.vtes.effects.VampireWave13DFactories;
import net.vekn.vtes.effects.VampireWave13EFactories;
import net.vekn.vtes.effects.VampireWave9BFactories;
import net.vekn.vtes.effects.VampireWave9DFactories;
import net.vekn.vtes.effects.VampireWave9FFactories;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;

/**
 * Card-specific {@link net.vekn.vtes.triggers.TriggerType#COMBAT_END} and
 * {@link net.vekn.vtes.triggers.TriggerType#COMBAT_DAMAGE_INFLICTED} trigger factories attached
 * directly to crypt card definitions.
 */
final class CryptCombatTriggers {

    private CryptCombatTriggers() {
    }

    private static View opposingCombatant(Game game, View self, TriggerContext context) {
        UUID actingId = context.actingMinionId().orElse(null);
        UUID defendingId = context.defendingMinionId().orElse(null);
        if (actingId == null || defendingId == null) {
            return null;
        }
        UUID oppId;
        if (self.id().equals(actingId)) {
            oppId = defendingId;
        } else if (self.id().equals(defendingId)) {
            oppId = actingId;
        } else {
            return null;
        }
        return game.hasView(oppId) ? game.getView(oppId) : null;
    }

    static TriggerDefinitionBuilder cagliostroPostCombatCorruptionTrigger() {
        return TriggerDefinitionBuilder.create("200231:post_combat_corruption")
                .name("Cagliostro: +1 Corruption Counter on Blocker After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(cag -> {
                            View opp = opposingCombatant(game, cag, context);
                            if (opp == null) {
                                return;
                            }
                            UUID blockerId = cag.optionalId(VampireWave13AFactories.CAGLIOSTRO_BLOCKER_ID).orElse(null);
                            cag.set(VampireWave13AFactories.CAGLIOSTRO_BLOCKER_ID, (UUID) null);
                            if (opp.id().equals(blockerId) && opp.isInPlay() && cag.controllerId() != null) {
                                StandardGameActions.addCorruptionCounter(opp, cag.controllerId(), 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder violetTremainPostCombatCapacityTrigger() {
        return TriggerDefinitionBuilder.create("201449:post_combat_capacity_reduction")
                .name("Violet Tremain: -1 Capacity After Combat on 2+ Hand Damage")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(violet -> {
                    if (opposingCombatant(game, violet, context) == null) {
                        return;
                    }
                    UUID targetId = violet.optionalId(VampireWave12EFactories.VIOLET_CAP_TARGET).orElse(null);
                    violet.set(VampireWave12EFactories.VIOLET_CAP_TARGET, (UUID) null);
                    if (targetId != null && game.hasView(targetId)) {
                        View victim = game.getView(targetId);
                        if (victim.isInPlay() && CardRequirements.isVampire().test(game, victim)) {
                            int cap = victim.integerValue(Attributes.CAPACITY, 1).value();
                            victim.set(Attributes.CAPACITY, Math.max(1, cap - 1));
                        }
                    }
                }));
    }

    static TriggerDefinitionBuilder saschaTorporHandSizeTrigger() {
        return TriggerDefinitionBuilder.create("201244:post_combat_torpor_hand_size")
                .name("Sascha Vykos: Arm +2 Hand Size After Sending Opposing Vampire to Torpor")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(sascha -> {
                            View opp = opposingCombatant(game, sascha, context);
                            if (opp != null
                                    && !sascha.optionalBoolean(VampireWave12DFactories.SASCHA_HAND_SIZE_USED, false)
                                    && opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                    && CardRequirements.isVampire().test(game, opp)) {
                                sascha.set(VampireWave12DFactories.SASCHA_HAND_SIZE_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder readyRematchTargetTrigger(String cardId, String cardName, String targetAttr) {
        return TriggerDefinitionBuilder.create(cardId + ":post_combat_rematch")
                .name(cardName + ": Arm Rematch Target After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(self -> {
                            View opp = opposingCombatant(game, self, context);
                            if (opp != null
                                    && opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                self.set(targetAttr, opp.id());
                            }
                        }));
    }

    static TriggerDefinitionBuilder marthePromoteCombatCardsTrigger() {
        return TriggerDefinitionBuilder.create("200942:promote_combat_cards")
                .name("Marthe Dizier: Make Played Combat Cards Recoverable After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(marthe -> {
                    if (opposingCombatant(game, marthe, context) == null) {
                        return;
                    }
                    String played = marthe.optionalString(VampireWave10IFactories.MARTHE_COMBAT_CARDS).orElse("");
                    marthe.set(VampireWave10IFactories.MARTHE_COMBAT_CARDS, (String) null);
                    if (!played.isBlank()) {
                        marthe.set(VampireWave10IFactories.MARTHE_RECOVERABLE_CARDS, played);
                    }
                }));
    }

    static TriggerDefinitionBuilder jasonBlockerBurnTrigger() {
        return TriggerDefinitionBuilder.create("200679:post_combat_blocker_burn")
                .name("Jason, The World's Voice: Blocking Vampire Burns 1 Blood After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(jason -> {
                    View opp = opposingCombatant(game, jason, context);
                    if (opp == null) {
                        return;
                    }
                    UUID recordedBlocker = jason.optionalId(VampireWave10CFactories.JASON_BLOCKER_TO_BURN).orElse(null);
                    if (recordedBlocker != null && recordedBlocker.equals(opp.id())) {
                        jason.set(VampireWave10CFactories.JASON_BLOCKER_TO_BURN, (UUID) null);
                        if (opp.isInPlay()
                                && CardRequirements.isVampire().test(game, opp)
                                && opp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                            StandardGameActions.payBlood(opp, 1);
                        }
                    }
                }));
    }

    static TriggerDefinitionBuilder ameliaPostCombatBurnTrigger() {
        return TriggerDefinitionBuilder.create("200072:post_combat_opposing_burn")
                .name("Amelia, The Blood Red Tears: Opposing Minion Burns 1 Blood/Life After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(amelia -> {
                            View opp = opposingCombatant(game, amelia, context);
                            if (opp == null || !opp.isInPlay()) {
                                return;
                            }
                            if (CardRequirements.isVampire().test(game, opp)) {
                                if (opp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(opp, 1);
                                }
                            } else {
                                int life = opp.optionalInteger(Attributes.LIFE, 0) - 1;
                                if (life <= 0) {
                                    opp.burn(Region.ASH_HEAP);
                                } else {
                                    opp.set(Attributes.LIFE, life);
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder ariannePostCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("200133:post_combat_damage")
                .name("Arianne, The Conqueror: Inflict 1 Post-Combat Damage After Strike: Combat Ends")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(arianne -> {
                            if (opposingCombatant(game, arianne, context) == null
                                    || game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent()) {
                                return;
                            }
                            context.ariannePostCombatTarget()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(View::isInPlay)
                                    .ifPresent(target -> VampireWave9DFactories.applyOneDamageToMinion(game, target));
                        }));
    }

    static TriggerDefinitionBuilder lorenzoStealTargetTrigger() {
        return TriggerDefinitionBuilder.create("200858:post_combat_steal_target")
                .name("Lorenzo Detuono: Arm Steal Target After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(lorenzo -> {
                            if (context.amaranthResolved()) {
                                return;
                            }
                            View opp = opposingCombatant(game, lorenzo, context);
                            if (opp == null) {
                                return;
                            }
                            Region oppRegion = opp.optionalEnum(Attributes.REGION, Region.class, null);
                            if (oppRegion != Region.READY && oppRegion != Region.REMOVED) {
                                lorenzo.set(VampireWave9FFactories.LORENZO_STEAL_TARGET, opp.id());
                            }
                        }));
    }

    static TriggerDefinitionBuilder readyOpponentNotReadyFlagTrigger(
            String cardId, String cardName, String flagAttr, boolean requireSelfReady) {
        return TriggerDefinitionBuilder.create(cardId + ":post_combat_opponent_not_ready")
                .name(cardName + ": Arm Post-Combat Ability When Opposing Minion Leaves Ready")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && (requireSelfReady
                                        ? v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        : v.isInPlay()))
                        .ifPresent(self -> {
                            View opp = opposingCombatant(game, self, context);
                            if (opp != null
                                    && opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                                self.set(flagAttr, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder marielPostCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("200929:post_combat_damage")
                .name("Mariel, Lady Thunder: 1 Damage to Each Combatant and Retainer After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(mariel -> {
                            if (!context.marielPostCombatDamage()) {
                                return;
                            }
                            UUID actingId = context.actingMinionId().orElse(null);
                            UUID defendingId = context.defendingMinionId().orElse(null);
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
                                    } else if (combatant.optionalEnum(Attributes.REGION, Region.class, null)
                                            == Region.READY) {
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
                        }));
    }

    static TriggerDefinitionBuilder mariePierreFollowupTrigger() {
        return TriggerDefinitionBuilder.create("200928:post_combat_samedi_followup")
                .name("Marie-Pierre: Arm Follow-Up Combat After Friendly Samedi Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(mp -> {
                            UUID actingId = context.actingMinionId().orElse(null);
                            UUID defendingId = context.defendingMinionId().orElse(null);
                            if (actingId == null || defendingId == null
                                    || !game.hasView(actingId) || !game.hasView(defendingId)) {
                                return;
                            }
                            View m1 = game.getView(actingId);
                            View m2 = game.getView(defendingId);
                            armMariePierreIfSamediPair(game, mp, m1, m2);
                            armMariePierreIfSamediPair(game, mp, m2, m1);
                        }));
    }

    private static void armMariePierreIfSamediPair(Game game, View mp, View samediCand, View opposing) {
        UUID ctrlId = mp.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId != null
                && !mp.id().equals(samediCand.id())
                && ctrlId.equals(samediCand.optionalId(Attributes.CONTROLLER).orElse(null))
                && opposing.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && CardRequirements.hasClan("Samedi").test(game, samediCand)) {
            mp.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, opposing.id());
        }
    }

    static TriggerDefinitionBuilder akramRematchTrigger() {
        return readyRematchTargetTrigger("200033", "Akram", VampireWave11AFactories.AKRAM_REMATCH_TARGET);
    }

    static TriggerDefinitionBuilder jalalRematchTrigger() {
        return readyRematchTargetTrigger("200666", "Jalal Sayad", VampireWave11FFactories.JALAL_REMATCH_TARGET);
    }

    static TriggerDefinitionBuilder goldPanDanUnlockTrigger() {
        return readyOpponentNotReadyFlagTrigger(
                "200527", "Gold Pan Dan", VampireWave9BFactories.GOLD_PAN_DAN_UNLOCK_READY, true);
    }

    static TriggerDefinitionBuilder ianCarfaxUnlockTrigger() {
        return readyOpponentNotReadyFlagTrigger(
                "201697", "Ian Carfax", VampireWave13DFactories.IAN_CARFAX_UNLOCK_READY, true);
    }

    static TriggerDefinitionBuilder matasunthaPoolTrigger() {
        return readyOpponentNotReadyFlagTrigger(
                "200956", "Matasuntha", VampireWave13EFactories.MATASUNTHA_POOL_READY, false);
    }

    private static CombatView resolveCombat(Game game, TriggerContext context) {
        UUID combatId = context.combatId().orElse(null);
        if (combatId == null || !game.hasView(combatId)) {
            return null;
        }
        return game.getView(combatId) instanceof CombatView cv ? cv : null;
    }

    static TriggerDefinitionBuilder elieCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("201797:combat_damage_corruption")
                .name("Elie Sansaricq: +1 Corruption Counter Once Per Combat on Damage")
                .onCombatDamageInflicted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(elie -> {
                            CombatView combat = resolveCombat(game, context);
                            UUID targetId = context.subjectId();
                            if (combat == null || targetId == null || !game.hasView(targetId)
                                    || !context.inflictorId().filter(elie.id()::equals).isPresent()) {
                                return;
                            }
                            if (!combat.id().toString().equals(
                                    elie.optionalString(Attributes.ELIE_CORRUPTION_COMBAT_ID).orElse(null))) {
                                elie.set(Attributes.ELIE_CORRUPTION_COMBAT_ID, combat.id().toString());
                                StandardGameActions.addCorruptionCounter(
                                        game.getView(targetId), elie.controllerId(), 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder franciscusCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("200477:combat_damage_burn_threshold")
                .name("Franciscus: Burn Without Torpor If Taking > 3 Damage in One Combat")
                .onCombatDamageInflicted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(franciscus -> {
                            CombatView combat = resolveCombat(game, context);
                            if (combat == null || !franciscus.id().equals(context.subjectId())) {
                                return;
                            }
                            int total = combat.optionalInteger(VampireWave11GFactories.FRANCISCUS_COMBAT_DAMAGE, 0)
                                    + context.damageAmount();
                            combat.set(VampireWave11GFactories.FRANCISCUS_COMBAT_DAMAGE, total);
                            if (total > 3) {
                                combat.recordPendingRegionChange(new PendingRegionChange(
                                        franciscus.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            }
                        }));
    }

    static TriggerDefinitionBuilder violetTremainCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("201449:combat_hand_damage_track")
                .name("Violet Tremain: Track Hand Strike Damage for End-of-Combat Capacity Reduction")
                .onCombatDamageInflicted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(violet -> {
                            CombatView combat = resolveCombat(game, context);
                            UUID targetId = context.subjectId();
                            if (combat == null || targetId == null || !game.hasView(targetId)
                                    || !context.inflictorId().filter(violet.id()::equals).isPresent()) {
                                return;
                            }
                            View target = game.getView(targetId);
                            boolean isHandStrike = context.isHandDamage()
                                    || combat.declaredStrike(violet.id())
                                            .map(ds -> ds.kind() == StrikeKind.HAND_STRIKE)
                                            .orElse(false);
                            if (isHandStrike && CardRequirements.isVampire().test(game, target)) {
                                int total = combat.optionalInteger(VampireWave12EFactories.VIOLET_HAND_DAMAGE, 0)
                                        + context.damageAmount();
                                combat.set(VampireWave12EFactories.VIOLET_HAND_DAMAGE, total);
                                if (total >= 2) {
                                    violet.set(VampireWave12EFactories.VIOLET_CAP_TARGET, target.id());
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder smallpoxGrietCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("201299:consecutive_round_hand_damage_pox")
                .name("Smallpox Griet: Place Pox Counter on Consecutive-Round Hand Damage")
                .onCombatDamageInflicted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(smallpox -> {
                            CombatView combat = resolveCombat(game, context);
                            UUID targetId = context.subjectId();
                            if (combat == null || targetId == null || !game.hasView(targetId)
                                    || !context.isHandDamage()
                                    || !context.inflictorId().filter(smallpox.id()::equals).isPresent()) {
                                return;
                            }
                            View target = game.getView(targetId);
                            int round = combat.round();
                            int lastRound = combat.optionalInteger(
                                    VampireWave10IFactories.SMALLPOX_LAST_HAND_ROUND, -1);
                            if (lastRound == round - 1) {
                                target.set(VampireWave10IFactories.SMALLPOX_POX_COUNTERS,
                                        target.optionalInteger(VampireWave10IFactories.SMALLPOX_POX_COUNTERS, 0) + 1);
                            }
                            combat.set(VampireWave10IFactories.SMALLPOX_LAST_HAND_ROUND, round);
                        }));
    }
}
