package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireWave10BFactories;
import net.vekn.vtes.effects.VampireWave10CFactories;
import net.vekn.vtes.effects.VampireWave10EFactories;
import net.vekn.vtes.effects.VampireWave10FFactories;
import net.vekn.vtes.effects.VampireWave10GFactories;
import net.vekn.vtes.effects.VampireWave11DFactories;
import net.vekn.vtes.effects.VampireWave11FFactories;
import net.vekn.vtes.effects.VampireWave12CFactories;
import net.vekn.vtes.effects.VampireWave12DFactories;
import net.vekn.vtes.effects.VampireWave12EFactories;
import net.vekn.vtes.effects.VampireWave13AFactories;
import net.vekn.vtes.effects.VampireWave13CFactories;
import net.vekn.vtes.effects.VampireWave13EFactories;
import net.vekn.vtes.effects.VampireWave13FFactories;
import net.vekn.vtes.effects.VampireWave9BFactories;
import net.vekn.vtes.effects.VampireWave9DFactories;
import net.vekn.vtes.effects.VampireWave9EFactories;
import net.vekn.vtes.effects.VampireWave9FFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Card-specific action and block lifecycle trigger factories attached directly to crypt card
 * definitions.
 */
final class CryptActionTriggers {

    private CryptActionTriggers() {
    }

    private static ActionView resolveAction(Game game, TriggerContext context) {
        return context.actionViewId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(ActionView.class::isInstance)
                .map(ActionView.class::cast)
                .orElse(null);
    }

    private static View resolveBlocker(Game game, TriggerContext context) {
        return context.blockerId()
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
    }

    private static boolean isSuccessful(TriggerContext context) {
        return context.actionOutcome().orElse(null) == ActionOutcome.SUCCESSFUL;
    }

    private static void burnOneBloodOrLife(Game game, View minion) {
        if (CardRequirements.isVampire().test(game, minion)) {
            if (minion.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(minion, 1);
            }
        } else {
            int life = minion.optionalInteger(Attributes.LIFE, 0) - 1;
            if (life <= 0) {
                minion.burn(Region.ASH_HEAP);
            } else {
                minion.set(Attributes.LIFE, life);
            }
        }
    }

    private static void lockGracisFailedBlockers(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        String raw = action.optionalString(VampireWave10FFactories.GRACIS_FAILED_BLOCKERS).orElse("");
        if (raw.isBlank()) {
            return;
        }
        action.set(VampireWave10FFactories.GRACIS_FAILED_BLOCKERS, (String) null);
        for (String idStr : raw.split(",")) {
            if (idStr.isBlank()) {
                continue;
            }
            UUID id = UUID.fromString(idStr.trim());
            if (game.hasView(id)) {
                View v = game.getView(id);
                if (v.isInPlay()) {
                    v.set(Attributes.LOCKED, true);
                }
            }
        }
    }

    // =========================================================================
    // ACTION_DECLARED Triggers
    // =========================================================================

    static TriggerDefinitionBuilder toriLongwoodActedTrigger() {
        return TriggerDefinitionBuilder.create("201383:record_acted")
                .name("Tori Longwood: Record Action Performed This Turn")
                .onActionDeclared()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(tori -> tori.set(VampireWave12EFactories.TORI_ACTED_THIS_TURN, true)));
    }

    static TriggerDefinitionBuilder marlenaRecruitUsedTrigger() {
        return TriggerDefinitionBuilder.create("200939:record_recruit_used")
                .name("Marlena: Record Recruit Ally Action Used This Turn")
                .onActionDeclared()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(marlena -> {
                            ActionView action = resolveAction(game, context);
                            if (action != null && ActionModifier.isRecruitAllyAction(game, action)) {
                                marlena.set(VampireWave10GFactories.MARLENA_RECRUIT_USED, true);
                            }
                        }));
    }

    // =========================================================================
    // BLOCK_ATTEMPTED Triggers
    // =========================================================================

    static TriggerDefinitionBuilder arnulfBlockAttemptTrigger() {
        return TriggerDefinitionBuilder.create("200140:block_attempt_forbid_mods")
                .name("Arnulf Jormungandrsson: Forbid Acting Minion's dem/dom/nec/pre Modifiers")
                .onBlockAttempted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(arnulf -> {
                            ActionView action = resolveAction(game, context);
                            if (action != null && context.blockerId().filter(arnulf.id()::equals).isPresent()) {
                                String banned = String.join(",",
                                        Disciplines.DEMENTATION,
                                        Disciplines.DOMINATE,
                                        Disciplines.NECROMANCY,
                                        Disciplines.PRESENCE);
                                String existing = action.optionalString(Attributes.FORBIDDEN_ACTION_DISCIPLINES).orElse("");
                                action.set(Attributes.FORBIDDEN_ACTION_DISCIPLINES,
                                        existing.isBlank() ? banned : existing + "," + banned);
                            }
                        }));
    }

    // =========================================================================
    // BLOCK_FAILED Triggers
    // =========================================================================

    static TriggerDefinitionBuilder rigbyFailedBlockTrigger() {
        return TriggerDefinitionBuilder.create("201190:failed_block_sabbat_blood")
                .name("Rigby: Move 1 Blood to Predator's Bishop on Failed Block vs Sabbat")
                .onBlockFailed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(rigby -> {
                            ActionView action = resolveAction(game, context);
                            if (action == null || context.blockerId().filter(rigby.id()::equals).isEmpty()) {
                                return;
                            }
                            View actor = action.actingMinion().orElse(null);
                            if (actor == null || actor.isContested()
                                    || rigby.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !CardRequirements.isVampire().test(game, actor)
                                    || !CardRequirements.hasSect(Sect.SABBAT).test(game, actor)) {
                                return;
                            }
                            PlayerView rigbyCtrl = rigby.optionalId(Attributes.CONTROLLER)
                                    .map(game.view()::player)
                                    .orElse(null);
                            PlayerView pred = rigbyCtrl != null ? rigbyCtrl.predator() : null;
                            if (pred != null && !pred.isOusted()) {
                                game.views()
                                        .filter(v -> v.isInPlay() && !v.isContested())
                                        .filter(v -> pred.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> CardRequirements.isVampire().test(game, v))
                                        .filter(v -> CardRequirements.hasTitle(Title.BISHOP).test(game, v))
                                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0)
                                                < v.integerValue(Attributes.CAPACITY, 0).value())
                                        .findFirst()
                                        .ifPresent(bishop -> {
                                            StandardGameActions.payBlood(rigby, 1);
                                            StandardGameActions.gainBloodCapped(bishop, 1);
                                        });
                            }
                        }));
    }

    static TriggerDefinitionBuilder ogwonFailedBlockerBurnTrigger() {
        return TriggerDefinitionBuilder.create("201072:failed_blocker_burn")
                .name("Ogwon: Failing Ally or Younger Vampire Blocker Burns 1 Blood or Life")
                .onBlockFailed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(ogwon -> {
                            ActionView action = resolveAction(game, context);
                            View blocker = resolveBlocker(game, context);
                            if (action == null || blocker == null
                                    || !ogwon.id().equals(action.actingMinionId())) {
                                return;
                            }
                            boolean isAlly = CardRequirements.isAlly().test(game, blocker);
                            boolean isYoungerVamp = CardRequirements.isVampire().test(game, blocker)
                                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                            < ogwon.integerValue(Attributes.CAPACITY, 0).value();
                            if (isAlly || isYoungerVamp) {
                                burnOneBloodOrLife(game, blocker);
                            }
                        }));
    }

    static TriggerDefinitionBuilder gracisRecordFailedBlockerTrigger() {
        return TriggerDefinitionBuilder.create("200532:record_failed_blocker")
                .name("Gracis Nostinus: Record Younger Vampire Failing to Block")
                .onBlockFailed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(gracis -> {
                            ActionView action = resolveAction(game, context);
                            View blocker = resolveBlocker(game, context);
                            if (action == null || blocker == null
                                    || !gracis.id().equals(action.actingMinionId())) {
                                return;
                            }
                            if (CardRequirements.isVampire().test(game, blocker)
                                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                            < gracis.integerValue(Attributes.CAPACITY, 0).value()) {
                                String existing = action
                                        .optionalString(VampireWave10FFactories.GRACIS_FAILED_BLOCKERS).orElse("");
                                String token = blocker.id().toString();
                                if (!existing.contains(token)) {
                                    action.set(VampireWave10FFactories.GRACIS_FAILED_BLOCKERS,
                                            existing.isEmpty() ? token : existing + "," + token);
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder gracisLockFailedBlockersOnBlockTrigger() {
        return TriggerDefinitionBuilder.create("200532:lock_failed_blockers_on_block")
                .name("Gracis Nostinus: Lock Recorded Failed Blockers When Blocked")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> {
                    ActionView action = resolveAction(game, context);
                    if (action != null) {
                        lockGracisFailedBlockers(game, action);
                    }
                });
    }

    static TriggerDefinitionBuilder gracisLockFailedBlockersOnSuccessTrigger() {
        return TriggerDefinitionBuilder.create("200532:lock_failed_blockers_on_success")
                .name("Gracis Nostinus: Lock Recorded Failed Blockers After Action Succeeds")
                .onActionResolved()
                .effect((game, trigger, context) -> {
                    if (!isSuccessful(context)) {
                        return;
                    }
                    ActionView action = resolveAction(game, context);
                    if (action != null) {
                        lockGracisFailedBlockers(game, action);
                    }
                });
    }

    // =========================================================================
    // BLOCK_SUCCEEDED Triggers
    // =========================================================================

    static TriggerDefinitionBuilder spleenBlockedByOlderTrigger() {
        return TriggerDefinitionBuilder.create("201311:blocked_by_older_burn")
                .name("Spleen: Burn 1 Blood When Blocked by Older Vampire")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(spleen -> {
                            ActionView action = resolveAction(game, context);
                            View blocker = resolveBlocker(game, context);
                            if (action != null && blocker != null
                                    && spleen.id().equals(action.actingMinionId())
                                    && CardRequirements.isVampire().test(game, blocker)
                                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                            > spleen.integerValue(Attributes.CAPACITY, 0).value()
                                    && spleen.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(spleen, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder marialenaBlockedBurnTrigger() {
        return TriggerDefinitionBuilder.create("201677:blocked_burn")
                .name("Marialena: Burn 1 Blood When Blocked")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(marialena -> {
                            ActionView action = resolveAction(game, context);
                            if (action != null && marialena.id().equals(action.actingMinionId())) {
                                int blood = marialena.optionalInteger(Attributes.BLOOD, 0);
                                if (blood > 0) {
                                    marialena.set(Attributes.BLOOD, blood - 1);
                                    game.view().appendCurrentActionLogDetail(
                                            "Marialena burns 1 blood before block resolution");
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder assadBlockGainBloodTrigger() {
        return TriggerDefinitionBuilder.create("200147:block_gain_blood")
                .name("Assad Salhoum: Gain 1 Blood on Successful Block")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(assad -> {
                            ActionView action = resolveAction(game, context);
                            if (action != null
                                    && action.actingMinion().filter(a -> !a.isContested()).isPresent()
                                    && context.blockerId().filter(assad.id()::equals).isPresent()) {
                                StandardGameActions.gainBloodCapped(assad, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder cagliostroRecordBlockerTrigger() {
        return TriggerDefinitionBuilder.create("200231:record_blocker")
                .name("Cagliostro: Record Blocking Minion for Post-Combat Corruption")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(cag -> {
                            ActionView action = resolveAction(game, context);
                            View blocker = resolveBlocker(game, context);
                            if (action != null && blocker != null
                                    && cag.id().equals(action.actingMinionId())) {
                                cag.set(VampireWave13AFactories.CAGLIOSTRO_BLOCKER_ID, blocker.id());
                            }
                        }));
    }

    static TriggerDefinitionBuilder irisBlockedRevealHandTrigger() {
        return TriggerDefinitionBuilder.create("200641:blocked_reveal_hand")
                .name("Iris Bennett: Older Vampire Blocking Reveals Controller's Hand")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(iris -> {
                            ActionView action = resolveAction(game, context);
                            View blocker = resolveBlocker(game, context);
                            if (action == null || blocker == null
                                    || !iris.id().equals(action.actingMinionId())
                                    || !CardRequirements.isVampire().test(game, blocker)
                                    || blocker.integerValue(Attributes.CAPACITY, 0).value()
                                            <= iris.integerValue(Attributes.CAPACITY, 0).value()) {
                                return;
                            }
                            UUID blockerCtrl = blocker.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (blockerCtrl != null) {
                                action.set(VampireWave9FFactories.IRIS_HAND_REVEALED_TO, blockerCtrl);
                                PlayerView actorCtrl = game.view().player(iris.controllerId());
                                String handSummary = actorCtrl == null || actorCtrl.hand().isEmpty()
                                        ? "(empty hand)"
                                        : String.join(", ", actorCtrl.hand().stream()
                                                .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                                                .toList());
                                game.view().recordActionStatusLog(
                                        blockerCtrl,
                                        blocker.id(),
                                        "iris_hand_reveal",
                                        "Iris Bennett: looked at acting Methuselah's hand",
                                        handSummary);
                            }
                        }));
    }

    static TriggerDefinitionBuilder gengisAdvBlockedSkipUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200503:blocked_by_titled_skip_unlock")
                .name("Gengis (ADV): Skip Next Unlock When Blocked by Titled Vampire")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(gengis -> {
                            ActionView action = resolveAction(game, context);
                            View blocker = resolveBlocker(game, context);
                            if (action != null && blocker != null
                                    && gengis.id().equals(action.actingMinionId())
                                    && CardRequirements.isVampire().test(game, blocker)
                                    && CardRequirements.isTitled().test(game, blocker)) {
                                gengis.set(Attributes.SKIP_NEXT_UNLOCK, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder jasonRecordBlockerTrigger() {
        return TriggerDefinitionBuilder.create("200679:record_vampire_blocker")
                .name("Jason: Record Blocking Vampire for Post-Combat Blood Burn")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(jason -> {
                            ActionView action = resolveAction(game, context);
                            View blocker = resolveBlocker(game, context);
                            if (action != null && blocker != null
                                    && jason.id().equals(action.actingMinionId())
                                    && CardRequirements.isVampire().test(game, blocker)) {
                                jason.set(VampireWave10CFactories.JASON_BLOCKER_TO_BURN, blocker.id());
                            }
                        }));
    }

    static TriggerDefinitionBuilder donalBlockerBurnsBloodTrigger() {
        return TriggerDefinitionBuilder.create("200364:blocker_burns_blood")
                .name("Dónal O'Connor: Blocking Vampire Burns 1 Blood Before Combat")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(donal -> {
                            ActionView action = resolveAction(game, context);
                            View blocker = resolveBlocker(game, context);
                            if (action != null && blocker != null
                                    && donal.id().equals(action.actingMinionId())
                                    && CardRequirements.isVampire().test(game, blocker)
                                    && blocker.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(blocker, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder lucasBlockUnlockReadyTrigger() {
        return TriggerDefinitionBuilder.create("200868:arm_block_unlock")
                .name("Lucas Halton: Arm Pre-Combat Block Unlock")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(lucas -> {
                            ActionView action = resolveAction(game, context);
                            if (action != null
                                    && action.actingMinion().filter(a -> !a.isContested()).isPresent()
                                    && context.blockerId().filter(lucas.id()::equals).isPresent()
                                    && lucas.optionalBoolean(Attributes.LOCKED, false)
                                    && !lucas.isUsedThisTurn("200868:block_stay_unlocked")) {
                                lucas.set(VampireWave10GFactories.LUCAS_BLOCK_UNLOCK_READY, true);
                            }
                        }));
    }

    // =========================================================================
    // ACTION_RESOLVED (Unsuccessful) Triggers
    // =========================================================================

    static TriggerDefinitionBuilder donatienFailedBleederTrigger() {
        return TriggerDefinitionBuilder.create("200367:record_failed_bleeder")
                .name("Donatien: Record Methuselah Attempting Unsuccessful Bleed")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(donatien -> {
                            ActionOutcome outcome = context.actionOutcome().orElse(null);
                            if (outcome != ActionOutcome.BLOCKED && outcome != ActionOutcome.FAILED) {
                                return;
                            }
                            ActionView action = resolveAction(game, context);
                            if (action == null || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            UUID actingPlayerId = action.actingPlayerId();
                            if (actingPlayerId != null) {
                                VampireWave11FFactories.appendUuidToCsv(
                                        donatien, VampireWave11FFactories.DONATIEN_FAILED_BLEEDERS, actingPlayerId);
                            }
                        }));
    }

    // =========================================================================
    // ACTION_RESOLVED (Successful) Triggers
    // =========================================================================

    static TriggerDefinitionBuilder dariaDirectedBloodCostTrigger() {
        return TriggerDefinitionBuilder.create("201639:directed_extra_blood")
                .name("Daria: Directed Actions Cost +1 Blood")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(daria -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && daria.id().equals(action.actingMinionId())
                                    && action.isDirected()
                                    && daria.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(daria, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder directedTargetExtraBloodCostTrigger(String cardId, String cardName) {
        return TriggerDefinitionBuilder.create(cardId + ":directed_target_extra_blood")
                .name(cardName + ": Directed Actions Cost Acting Minion +1 Blood")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(target -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null || !action.isDirected()
                                    || action.targetMinion().filter(t -> t.id().equals(target.id())).isEmpty()) {
                                return;
                            }
                            action.actingMinion()
                                    .filter(actor -> actor.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .ifPresent(actor -> StandardGameActions.payBlood(actor, 1));
                        }));
    }

    static TriggerDefinitionBuilder directedTargetExtraPoolCostTrigger(String cardId, String cardName) {
        return TriggerDefinitionBuilder.create(cardId + ":directed_target_extra_pool")
                .name(cardName + ": Directed Actions Cost Acting Methuselah +1 Pool")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(target -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null || !action.isDirected()
                                    || action.targetMinion().filter(t -> t.id().equals(target.id())).isEmpty()) {
                                return;
                            }
                            action.actingMinion()
                                    .map(View::controllerId)
                                    .map(game.view()::player)
                                    .filter(p -> p.pool() >= 1)
                                    .ifPresent(p -> StandardGameActions.payPool(game, p, 1));
                        }));
    }

    static TriggerDefinitionBuilder sargonGainEdgeTrigger() {
        return TriggerDefinitionBuilder.create("201240:successful_action_edge")
                .name("Sargon: Controller Gains The Edge After Successful Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(sargon -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && sargon.id().equals(action.actingMinionId())
                                    && sargon.controllerId() != null) {
                                game.view().set(Attributes.EDGE_HOLDER, sargon.controllerId());
                            }
                        }));
    }

    static TriggerDefinitionBuilder alonsoBleedDamageAnarchsTrigger() {
        return TriggerDefinitionBuilder.create("200060:bleed_damage_anarchs")
                .name("Alonso Petrodon: Damage Each Anarch Controlled by Bled Methuselah")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(alonso -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || !alonso.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            UUID bleedTargetId = action.effectiveTargetPlayerId().orElse(null);
                            if (bleedTargetId != null) {
                                game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> bleedTargetId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> CardRequirements.isVampire().test(game, v)
                                                && CardRequirements.hasSect(Sect.ANARCH).test(game, v))
                                        .toList()
                                        .forEach(anarch -> VampireWave9DFactories.applyOneDamageToMinion(game, anarch));
                            }
                        }));
    }

    static TriggerDefinitionBuilder babaYagaRecruitEmployUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200157:arm_recruit_employ_unlock")
                .name("Baba Yaga: Arm Once-Per-Turn Unlock After Recruit or Employ")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(baba -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && baba.id().equals(action.actingMinionId())
                                    && !baba.isUsedThisTurn("200157:recruit_employ_unlock")
                                    && ActionModifier.isRecruitOrEmployAction(game, action)) {
                                baba.set(VampireWave13EFactories.BABA_YAGA_UNLOCK_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder vasiliyBleedPreyUnlockTrigger() {
        return TriggerDefinitionBuilder.create("201429:arm_bleed_prey_unlock")
                .name("Vasiliy Vasilevich: Arm Optional Unlock After Bleeding Prey")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(vasiliy -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || !vasiliy.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED
                                    || vasiliy.controllerId() == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(vasiliy.controllerId());
                            UUID bleedTargetId = action.effectiveTargetPlayerId().orElse(null);
                            if (ctrl != null && bleedTargetId != null && bleedTargetId.equals(ctrl.preyId())) {
                                vasiliy.set(VampireWave13FFactories.VASILIY_UNLOCK_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder saqqafSerpentisPoolTrigger() {
        return TriggerDefinitionBuilder.create("201236:serpentis_gain_pool")
                .name("Saqqaf: Gain 1 Pool Once per Turn After Successful [ser] Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(saqqaf -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || !saqqaf.id().equals(action.actingMinionId())
                                    || saqqaf.optionalBoolean(VampireWave12CFactories.SAQQAF_POOL_USED, false)
                                    || !ActionModifier.actionRequiresDiscipline(game, action, Disciplines.SERPENTIS)) {
                                return;
                            }
                            PlayerView saqCtrl = saqqaf.optionalId(Attributes.CONTROLLER)
                                    .map(game.view()::player)
                                    .orElse(null);
                            if (saqCtrl != null && !saqCtrl.isOusted()) {
                                saqCtrl.set(Attributes.POOL, saqCtrl.pool() + 1);
                                saqqaf.set(VampireWave12CFactories.SAQQAF_POOL_USED, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder yusufBanuEquipUnlockTrigger() {
        return TriggerDefinitionBuilder.create("201495:banu_equip_unlock")
                .name("Yusuf: Arm Discard-Phase Unlock After Equipping Banu Haqim Equipment")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(yusuf -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || !yusuf.id().equals(action.actingMinionId())) {
                                return;
                            }
                            Card eqCard = action.sourceCard().flatMap(View::optionalCard)
                                    .or(() -> action.optionalCardId().map(game.cards()::byId))
                                    .orElse(null);
                            if (eqCard != null
                                    && "Equipment".equalsIgnoreCase(eqCard.get(Card.TYPE))
                                    && "Banu Haqim".equalsIgnoreCase(eqCard.get(Card.CLAN))) {
                                yusuf.set(VampireWave12CFactories.YUSUF_UNLOCK_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder marcianaBleedExtraBloodPayTrigger() {
        return TriggerDefinitionBuilder.create("200913:bleed_extra_blood")
                .name("Marciana Giovanni: Pay 1 Additional Blood on Successful Bleed")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(marciana -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && marciana.id().equals(action.actingMinionId())
                                    && action.actionKind() == ActionKind.BLEED
                                    && marciana.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(marciana, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder regDriscollEquipMoveTrigger() {
        return TriggerDefinitionBuilder.create("201173:record_equipped_card")
                .name("Reg Driscoll: Record Newly Equipped Card for Optional Move")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(reg -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || !reg.id().equals(action.actingMinionId())) {
                                return;
                            }
                            View srcView = action.sourceCard().orElse(null);
                            Card srcCard = srcView != null ? srcView.optionalCard().orElse(null) : null;
                            if (srcView != null && srcCard != null
                                    && "Equipment".equalsIgnoreCase(srcCard.get(Card.TYPE))
                                    && srcView.isInPlay()
                                    && reg.id().equals(srcView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                reg.set(VampireWave12DFactories.REG_DRISCOLL_EQUIPPED_CARD, srcView.id());
                            }
                        }));
    }

    static TriggerDefinitionBuilder sutekhMummyRecruitPoolTrigger() {
        return TriggerDefinitionBuilder.create("201327:mummy_recruit_pool")
                .name("Sutekh: Gain 1 Pool After Any Successful Mummy Ally Recruit")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(sutekh -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null || action.actingMinion().isEmpty()) {
                                return;
                            }
                            Card resolvedCard = action.sourceCard().flatMap(View::optionalCard)
                                    .or(() -> action.optionalCardId().map(game.cards()::byId))
                                    .orElse(null);
                            if (resolvedCard != null && "Ally".equalsIgnoreCase(resolvedCard.get(Card.TYPE))) {
                                String sub = resolvedCard.get(Card.SUBTYPE);
                                String name = resolvedCard.name();
                                boolean isMummy = (sub != null && sub.toLowerCase(Locale.ROOT).contains("mummy"))
                                        || (name != null && name.toLowerCase(Locale.ROOT).contains("mummy"));
                                if (isMummy) {
                                    sutekh.optionalId(Attributes.CONTROLLER)
                                            .map(game.view()::player)
                                            .filter(p -> !p.isOusted())
                                            .ifPresent(p -> p.set(Attributes.POOL, p.pool() + 1));
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder amenophobisSerpentisDrawTrigger() {
        return TriggerDefinitionBuilder.create("200073:serpentis_action_draw")
                .name("Amenophobis: Arm Card Draw After Any Successful [ser] Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(am -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && action.actingMinion().isPresent()
                                    && ActionModifier.actionRequiresDiscipline(game, action, Disciplines.SERPENTIS)) {
                                am.set(VampireWave13AFactories.AMENOPHOBIS_SER_DRAW_COUNT,
                                        am.optionalInteger(VampireWave13AFactories.AMENOPHOBIS_SER_DRAW_COUNT, 0) + 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder blackAnnisExtraBloodPayTrigger() {
        return TriggerDefinitionBuilder.create("200200:non_hunt_extra_blood")
                .name("Black Annis: Pay 1 Additional Blood on Successful Non-Hunt Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(annis -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && annis.id().equals(action.actingMinionId())
                                    && !StandardGameActions.HUNT.equals(action.actionDefinitionId())
                                    && !"200200:enter_combat".equals(action.actionDefinitionId())
                                    && annis.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(annis, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder ganhuruUbendeBleedPoolTrigger() {
        return TriggerDefinitionBuilder.create("200493:ubende_bleed_pool")
                .name("Ganhuru: Gain 1 Pool When Bleeding Prey While Ubende Is Ready")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(ganhuru -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || !ganhuru.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED
                                    || ganhuru.controllerId() == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(ganhuru.controllerId());
                            UUID preyId = ctrl != null ? ctrl.preyId() : null;
                            UUID targetPid = action.effectiveTargetPlayerId().orElse(preyId);
                            boolean ubendeReady = game.views().anyMatch(v ->
                                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isContested()
                                            && "201399".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                            if (ctrl != null && !ctrl.isOusted() && preyId != null
                                    && preyId.equals(targetPid) && ubendeReady) {
                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder idaliaEquipUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200620:equip_discard_unlock")
                .name("Idalia: Arm Discard-Phase Unlock After Successful Equip Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(idalia -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || !idalia.id().equals(action.actingMinionId())) {
                                return;
                            }
                            boolean isEquipAction = action.actionKind() == ActionKind.EQUIP
                                    || action.sourceCard().flatMap(View::optionalCard)
                                            .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                            .orElse(false);
                            if (isEquipAction) {
                                idalia.set(VampireWave11DFactories.IDALIA_DISCARD_UNLOCK_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder recordBleedTargetPlayerTrigger(
            String cardId, String cardName, String targetAttrKey) {
        return TriggerDefinitionBuilder.create(cardId + ":record_bleed_target")
                .name(cardName + ": Record Bled Methuselah After Successful Bleed")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(actor -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && actor.id().equals(action.actingMinionId())
                                    && action.actionKind() == ActionKind.BLEED) {
                                action.targetPlayerId().ifPresent(targetPid -> actor.set(targetAttrKey, targetPid));
                            }
                        }));
    }

    static TriggerDefinitionBuilder doctorStreckRandomDiscardTrigger() {
        return TriggerDefinitionBuilder.create("200351:bleed_random_discard")
                .name("Doctor Streck: Bled Methuselah Discards 1 Card at Random")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(streck -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || !streck.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            action.targetPlayerId().ifPresent(targetPid -> {
                                PlayerView targetPlayer = game.view().player(targetPid);
                                if (targetPlayer != null && !targetPlayer.hand().isEmpty()) {
                                    List<CardView> targetHand = targetPlayer.hand();
                                    CardView victim = targetHand
                                            .get(ThreadLocalRandom.current().nextInt(targetHand.size()));
                                    victim.moveTo(Region.ASH_HEAP);
                                    targetPlayer.reconcile();
                                }
                            });
                        }));
    }

    static TriggerDefinitionBuilder lubomiraTitledTargetSkipUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200865:bleed_titled_skip_unlock")
                .name("Lubomira Hradok: Skip Next Unlock After Bleeding Controller of Ready Titled Vampire")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(lubomira -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || !lubomira.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            action.targetPlayerId().ifPresent(targetPid -> {
                                boolean targetHasReadyTitled = game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && CardRequirements.isVampire().test(game, v)
                                                && CardRequirements.isTitled().test(game, v));
                                if (targetHasReadyTitled) {
                                    lubomira.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                }
                            });
                        }));
    }

    static TriggerDefinitionBuilder kellerThielBleedPunishTrigger() {
        return TriggerDefinitionBuilder.create("200768:bleeder_burns_blood")
                .name("Keller Thiel: Bleeding Minion Burns 1 Blood or Life")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(keller -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            UUID kellerCtrl = keller.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (kellerCtrl != null
                                    && action.targetPlayerId().filter(kellerCtrl::equals).isPresent()) {
                                action.actingMinion().ifPresent(actor -> burnOneBloodOrLife(game, actor));
                            }
                        }));
    }

    static TriggerDefinitionBuilder guardianRecordBleederTrigger() {
        return TriggerDefinitionBuilder.create("201641:record_retaliate_target")
                .name("The Guardian: Record Minion That Successfully Bled Controller")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(guardian -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null
                                    || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            UUID ctrlId = guardian.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId != null && action.targetPlayerId().filter(ctrlId::equals).isPresent()) {
                                action.actingMinion()
                                        .ifPresent(actor -> guardian.set(Attributes.GUARDIAN_RETALIATE_TARGET, actor.id()));
                            }
                        }));
    }

    static TriggerDefinitionBuilder shemtiDirectedDamageTrigger() {
        return TriggerDefinitionBuilder.create("201282:directed_action_damage")
                .name("Shemti: Minion Takes 1 Environmental Damage After Directed Action Against Controller")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(shemti -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null || !action.isDirected()) {
                                return;
                            }
                            View actor = action.actingMinion().orElse(null);
                            UUID targetPid = ActionModifier.resolveDirectedTargetPlayerId(action);
                            UUID shemtiCtrl = shemti.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (actor != null && targetPid != null && shemtiCtrl != null
                                    && shemtiCtrl.equals(targetPid)
                                    && !targetPid.equals(actor.controllerId())) {
                                VampireWave9DFactories.applyOneDamageToMinion(game, actor);
                            }
                        }));
    }

    static TriggerDefinitionBuilder ezeNonHuntUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200448:non_hunt_unlock")
                .name("Eze: Mandatory Once-Per-Turn Unlock After Non-Hunt Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(eze -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && eze.id().equals(action.actingMinionId())
                                    && action.actionKind() != ActionKind.HUNT
                                    && !eze.optionalBoolean(VampireWave10BFactories.EZE_UNLOCK_USED_THIS_TURN, false)) {
                                eze.set(VampireWave10BFactories.EZE_UNLOCK_USED_THIS_TURN, true);
                                eze.set(Attributes.LOCKED, false);
                            }
                        }));
    }

    static TriggerDefinitionBuilder jolanRecruitEmployUnlockTrigger() {
        return TriggerDefinitionBuilder.create("201333:recruit_employ_unlock")
                .name("Szechenyi Jolán: Arm Discard-Phase Unlock After Successful Recruit or Employ")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(jolan -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && jolan.id().equals(action.actingMinionId())
                                    && ActionModifier.isRecruitOrEmployAction(game, action)) {
                                jolan.set(VampireWave10EFactories.JOLAN_UNLOCK_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder cockRobinAnimalismUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200284:animalism_unlock")
                .name("Cock Robin: Once-Per-Turn Unlock After First Successful [ani] Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(cockRobin -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && cockRobin.id().equals(action.actingMinionId())
                                    && !cockRobin.optionalBoolean(VampireWave10FFactories.COCK_ROBIN_UNLOCK_USED, false)
                                    && ActionModifier.actionCardRequiresDiscipline(game, action, Disciplines.ANIMALISM)) {
                                cockRobin.set(VampireWave10FFactories.COCK_ROBIN_UNLOCK_USED, true);
                                cockRobin.set(Attributes.LOCKED, false);
                            }
                        }));
    }

    static TriggerDefinitionBuilder ephraimRetrieveStashedCopyTrigger() {
        return TriggerDefinitionBuilder.create("200854:retrieve_stashed_copy")
                .name("Lord Ephraim Wainwright: Move Stashed Ash-Heap Copy to Hand on Success")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(ephraim -> {
                            ActionView action = resolveAction(game, context);
                            if (!isSuccessful(context) || action == null) {
                                return;
                            }
                            View actor = action.actingMinion().orElse(null);
                            if (actor == null) {
                                return;
                            }
                            action.optionalId(VampireWave9FFactories.EPHRAIM_STASHED_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                                    .ifPresent(stashed -> {
                                        PlayerView ctrl = game.view().player(actor.controllerId());
                                        if (ctrl != null) {
                                            stashed.set(Attributes.INDEX, ctrl.hand().size());
                                            stashed.moveTo(Region.HAND);
                                            ctrl.reconcile();
                                        }
                                    });
                        }));
    }

    // =========================================================================
    // HUNT_BLOOD_GAINED Triggers
    // =========================================================================

    static TriggerDefinitionBuilder azraelHuntBloodRedirectTrigger() {
        return TriggerDefinitionBuilder.create("200156:hunt_blood_redirect_ready")
                .name("Azrael: Arm Hunt Blood Redirect")
                .onHuntBloodGained()
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(azrael -> {
                            if (context.huntBloodGained() > 0) {
                                azrael.set(Attributes.AZRAEL_HUNT_REDIRECT_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder ankouRecordHunterTrigger() {
        return TriggerDefinitionBuilder.create("200101:record_hunting_vampire")
                .name("The Ankou: Record Hunting Vampire for Burn Action")
                .onHuntBloodGained()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(ankou -> {
                            UUID hunterId = context.subjectId();
                            if (context.huntBloodGained() <= 0
                                    || hunterId == null
                                    || hunterId.equals(ankou.id())
                                    || !game.hasView(hunterId)) {
                                return;
                            }
                            View hunter = game.getView(hunterId);
                            if (hunter.isContested() || !CardRequirements.isVampire().test(game, hunter)) {
                                return;
                            }
                            String idToken = hunterId.toString();
                            String cur = ankou.optionalString(VampireWave9EFactories.ANKOU_HUNTED_TARGETS).orElse("");
                            if (!cur.contains(idToken)) {
                                ankou.set(VampireWave9EFactories.ANKOU_HUNTED_TARGETS,
                                        cur.isEmpty() ? idToken : cur + "," + idToken);
                            }
                        }));
    }

    // =========================================================================
    // GAME_ACTION_AS_PLAYED Triggers
    // =========================================================================

    static TriggerDefinitionBuilder andrewStuartAsPlayedCancelTrigger() {
        return TriggerDefinitionBuilder.create("200086:as_played_tha_cancel")
                .name("Andrew Stuart: Reveal Top Library Card on [tha] Card Play")
                .onGameActionAsPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(andrew -> {
                            UUID gaId = context.gameActionId().orElse(null);
                            if (gaId == null || !game.hasView(gaId)) {
                                return;
                            }
                            GameActionView actionView = game.getView(gaId).as(GameActionView.class);
                            View provider = actionView.provider().orElse(null);
                            if (provider == null || andrew.id().equals(provider.id())) {
                                return;
                            }
                            Card playedCard = provider.optionalCard().orElse(null);
                            if (playedCard == null) {
                                return;
                            }
                            List<String> requiredDiscs = actionView.definition().requiredDisciplines();
                            boolean requiresTha = requiredDiscs.stream().anyMatch("tha"::equalsIgnoreCase)
                                    || (requiredDiscs.isEmpty()
                                            && playedCard.get(Disciplines.BLOOD_SORCERY) != null
                                            && !playedCard.get(Disciplines.BLOOD_SORCERY).isBlank());
                            if (!requiresTha) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(actionView.controllerId());
                            if (ctrl == null || ctrl.library().isEmpty()) {
                                return;
                            }
                            CardView top = ctrl.library().stream()
                                    .min(java.util.Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                                    .orElse(ctrl.library().getFirst());
                            Card topCard = top.optionalCard().orElse(null);
                            if (topCard == null) {
                                return;
                            }
                            andrew.set(VampireWave13CFactories.ANDREW_LAST_REVEALED_CARD, topCard.id());
                            if (topCard.get(Disciplines.BLOOD_SORCERY) != null
                                    && !topCard.get(Disciplines.BLOOD_SORCERY).isBlank()) {
                                if (andrew.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(andrew, 1);
                                }
                                actionView.cancel();
                            }
                        }));
    }
}
