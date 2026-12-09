package net.vekn.vtes.cards.crypt;

import java.util.Locale;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireWave10HFactories;
import net.vekn.vtes.effects.VampireWave10IFactories;
import net.vekn.vtes.effects.VampireWave11FFactories;
import net.vekn.vtes.effects.VampireWave11GFactories;
import net.vekn.vtes.effects.VampireWave12CFactories;
import net.vekn.vtes.effects.VampireWave12DFactories;
import net.vekn.vtes.effects.VampireWave13CFactories;
import net.vekn.vtes.effects.VampireWave13FFactories;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Card-specific {@link net.vekn.vtes.triggers.TriggerType#CARD_PLAYED},
 * {@link net.vekn.vtes.triggers.TriggerType#CARD_DISCARDED}, and
 * {@link net.vekn.vtes.triggers.TriggerType#CARD_ENTER_PLAY} trigger factories attached directly
 * to crypt card definitions.
 */
final class CryptCardPlayedTriggers {

    private CryptCardPlayedTriggers() {
    }

    private static Card resolvePlayedCard(Game game, TriggerContext context) {
        return context.sourceCardDefId()
                .map(defId -> game.cards().byId(defId))
                .orElse(null);
    }

    static TriggerDefinitionBuilder vidalClearClaimedRequirementTrigger() {
        return TriggerDefinitionBuilder.create("201446:clear_claimed_requirement")
                .name("Vidal Jarbeaux: Clear Claimed Requirement After Playing Card")
                .onCardPlayed()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(vidal -> {
                    if ("201446:claim_requirement".equals(context.actionId().orElse(null))) {
                        return;
                    }
                    UUID actingPlayerId = context.actingPlayerId().orElse(null);
                    if (actingPlayerId != null
                            && actingPlayerId.equals(vidal.optionalId(Attributes.CONTROLLER).orElse(null))
                            && vidal.optionalString(VampireWave13FFactories.VIDAL_ACTIVE_REQUIREMENT).isPresent()) {
                        vidal.set(VampireWave13FFactories.VIDAL_ACTIVE_REQUIREMENT, (String) null);
                    }
                }));
    }

    static TriggerDefinitionBuilder rachelDiscardPhaseTrackTrigger() {
        return TriggerDefinitionBuilder.create("201148:track_discard_phase_cards")
                .name("Rachel Brandywine: Track Cards Discarded During Discard Phase")
                .onCardDiscarded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(rachel -> {
                            UUID discardedId = context.subjectId();
                            UUID playerId = context.actingPlayerId().orElse(null);
                            if (discardedId == null || playerId == null
                                    || game.view().phase() != Phase.DISCARD
                                    || !playerId.equals(rachel.optionalId(Attributes.CONTROLLER).orElse(null))
                                    || !playerId.equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))) {
                                return;
                            }
                            VampireWave10IFactories.appendCardId(
                                    rachel, VampireWave10IFactories.RACHEL_DISCARDED_CARDS, discardedId);
                        }));
    }

    static TriggerDefinitionBuilder jackDawsonInfluenceOutEquipTrigger() {
        return TriggerDefinitionBuilder.create("200653:influence_out_arm_equip")
                .name("Jack Dawson: Arm Weapon Equip When Influenced Out")
                .onCardEnterPlay()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(jack -> {
                            jack.set(VampireWave11GFactories.JACK_DAWSON_EQUIP_HANDLED, true);
                            jack.set(VampireWave11GFactories.JACK_DAWSON_EQUIP_READY, true);
                        }));
    }

    static TriggerDefinitionBuilder henryTaylorCombatCardTrigger() {
        return TriggerDefinitionBuilder.create("200590:track_combat_cards")
                .name("Henry Taylor: Track Combat Cards Played")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(henry -> {
                            UUID playedCardEntityId = context.subjectId();
                            if (playedCardEntityId == null
                                    || context.gameActionType().orElse(null) != GameActionType.COMBAT
                                    || !context.playingMinionId().filter(henry.id()::equals).isPresent()) {
                                return;
                            }
                            VampireWave10IFactories.appendCardId(
                                    henry, VampireWave10IFactories.HENRY_COMBAT_CARDS, playedCardEntityId);
                        }));
    }

    static TriggerDefinitionBuilder nedalCombatCardDelayTrigger() {
        return TriggerDefinitionBuilder.create("201040:delay_combat_card_draws")
                .name("Nedal, The Careless: Delay Combat Card Replacements")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(nedal -> {
                            if (context.gameActionType().orElse(null) != GameActionType.COMBAT
                                    || !context.playingMinionId().filter(nedal.id()::equals).isPresent()) {
                                return;
                            }
                            context.actingPlayerId()
                                    .map(game.view()::player)
                                    .ifPresent(ctrl -> ctrl.set(
                                            VampireWave10IFactories.NEDAL_DELAYED_DRAWS,
                                            ctrl.optionalInteger(VampireWave10IFactories.NEDAL_DELAYED_DRAWS, 0) + 1));
                        }));
    }

    static TriggerDefinitionBuilder martheCombatCardTrigger() {
        return TriggerDefinitionBuilder.create("200942:track_combat_cards")
                .name("Marthe Dizier: Track Cards Played During Combat")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(marthe -> {
                            UUID playedCardEntityId = context.subjectId();
                            if (playedCardEntityId == null
                                    || game.view().currentCombat().isEmpty()
                                    || !context.playingMinionId().filter(marthe.id()::equals).isPresent()) {
                                return;
                            }
                            VampireWave10IFactories.appendCardId(
                                    marthe, VampireWave10IFactories.MARTHE_COMBAT_CARDS, playedCardEntityId);
                        }));
    }

    static TriggerDefinitionBuilder jesseMenksGehennaUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200698:gehenna_unlock")
                .name("Jesse Menks: Unlock When Controller Plays Gehenna Card")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(jesse -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            UUID actingPlayerId = context.actingPlayerId().orElse(null);
                            if (playedCard != null && playedCard.isGehenna()
                                    && actingPlayerId != null
                                    && actingPlayerId.equals(jesse.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                jesse.set(Attributes.LOCKED, false);
                            }
                        }));
    }

    static TriggerDefinitionBuilder marcelDeBreauGehennaEdgeTrigger() {
        return TriggerDefinitionBuilder.create("200909:gehenna_edge_pool")
                .name("Marcel de Breau: Arm Pool Gain on Gehenna Event With The Edge")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(marcel -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            if (playedCard == null || !playedCard.isGehenna()
                                    || context.gameActionType().orElse(null) != GameActionType.EVENT) {
                                return;
                            }
                            UUID edgeHolder = game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null);
                            if (edgeHolder != null
                                    && edgeHolder.equals(marcel.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                marcel.set(VampireWave10HFactories.MARCEL_POOL_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder iraRiversAuspexExtraDrawTrigger() {
        return TriggerDefinitionBuilder.create("200639:auspex_extra_draw")
                .name("Ira Rivers: Arm Extra Draw When Playing [aus] Card")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(ira -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            if (playedCard != null
                                    && playedCard.get(Disciplines.AUSPEX) != null
                                    && !playedCard.get(Disciplines.AUSPEX).isBlank()
                                    && context.playingMinionId().filter(ira.id()::equals).isPresent()) {
                                ira.set(VampireWave10HFactories.IRA_EXTRA_DRAW_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder jackConsumeLocationDiscountTrigger() {
        return TriggerDefinitionBuilder.create("200652:consume_location_discount")
                .name("Jack: Consume Master Location Discount")
                .onCardPlayed()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(jack -> {
                    Card playedCard = resolvePlayedCard(game, context);
                    UUID actingPlayerId = context.actingPlayerId().orElse(null);
                    if (playedCard == null || actingPlayerId == null
                            || !actingPlayerId.equals(jack.optionalId(Attributes.CONTROLLER).orElse(null))
                            || !playedCard.isLocation()
                            || !"Master".equalsIgnoreCase(playedCard.get(Card.TYPE))) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(actingPlayerId);
                    if (ctrl != null && ctrl.optionalBoolean(VampireWave11FFactories.JACK_LOCATION_DISCOUNT, false)) {
                        ctrl.set(VampireWave11FFactories.JACK_LOCATION_DISCOUNT, (String) null);
                    }
                }));
    }

    static TriggerDefinitionBuilder synesiosOutOfTurnMasterTrigger() {
        return TriggerDefinitionBuilder.create("201331:oot_master_bonus")
                .name("Synesios: Arm Bonus Master Action on Out-of-Turn Master Play")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(syn -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            UUID actingPlayerId = context.actingPlayerId().orElse(null);
                            if (playedCard == null || actingPlayerId == null
                                    || !"Master".equalsIgnoreCase(playedCard.get(Card.TYPE))
                                    || !actingPlayerId.equals(syn.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            boolean outOfTurn = (playedCard.get(Card.SUBTYPE) != null
                                    && playedCard.get(Card.SUBTYPE).toLowerCase(Locale.ROOT).contains("out-of-turn"))
                                    || game.view().optionalId(Attributes.ACTIVE_PLAYER)
                                            .map(activeId -> !actingPlayerId.equals(activeId))
                                            .orElse(false);
                            if (outOfTurn) {
                                syn.set(VampireWave12CFactories.SYNESIOS_OOT_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder saschaAdvOtherMasterDrawTrigger() {
        return TriggerDefinitionBuilder.create("201245:other_master_draw")
                .name("Sascha Vykos (ADV): Draw 1 Card After Another Methuselah Plays Master")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(sascha -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            UUID actingPlayerId = context.actingPlayerId().orElse(null);
                            if (playedCard == null || actingPlayerId == null
                                    || !"Master".equalsIgnoreCase(playedCard.get(Card.TYPE))
                                    || actingPlayerId.equals(sascha.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            sascha.set(VampireWave12DFactories.SASCHA_ADV_DRAW_COUNT,
                                    sascha.optionalInteger(VampireWave12DFactories.SASCHA_ADV_DRAW_COUNT, 0) + 1);
                        }));
    }

    static TriggerDefinitionBuilder antaraGehennaBurnBloodTrigger() {
        return TriggerDefinitionBuilder.create("200108:gehenna_burn_blood")
                .name("Antara: Burn 1 Blood When Any Methuselah Plays Gehenna Card")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .ifPresent(antara -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            if (playedCard != null && playedCard.isGehenna()) {
                                StandardGameActions.payBlood(antara, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder afifaGehennaPreyPoolTrigger() {
        return TriggerDefinitionBuilder.create("200018:gehenna_prey_burn_pool")
                .name("Afifa, The Herald: Prey Burns 1 Pool When Controller Plays Gehenna Card")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(afifa -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            UUID actingPlayerId = context.actingPlayerId().orElse(null);
                            if (playedCard == null || !playedCard.isGehenna()
                                    || actingPlayerId == null
                                    || !actingPlayerId.equals(afifa.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            PlayerView ctrlPlayer = game.view().player(actingPlayerId);
                            if (ctrlPlayer == null) {
                                return;
                            }
                            ctrlPlayer.set(VampireWave13CFactories.AFIFA_GEHENNA_PLAYED_THIS_TURN, true);
                            if (afifa.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                PlayerView prey = ctrlPlayer.prey();
                                if (prey != null && !prey.isOusted() && !prey.id().equals(ctrlPlayer.id())) {
                                    StandardGameActions.payPool(game, prey, 1);
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder basirDisciplineMasterBloodTrigger() {
        return TriggerDefinitionBuilder.create("200175:discipline_master_gain_blood")
                .name("Basir: Gain 1 Blood When Master Discipline Card Played on Him")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(basir -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            if (playedCard == null
                                    || context.gameActionType().orElse(null) != GameActionType.MASTER
                                    || !context.targetMinionId().filter(basir.id()::equals).isPresent()) {
                                return;
                            }
                            boolean isDiscMaster = playedCard.isDisciplineMaster()
                                    || (context.subjectId() != null && game.hasView(context.subjectId())
                                            && StandardGameActions.isDisciplineCard(game.getView(context.subjectId())));
                            if (isDiscMaster) {
                                StandardGameActions.gainBloodCapped(basir, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder alMuntaquimGehennaUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200037:gehenna_unlock")
                .name("Al-Muntaquim: Arm Unlock After Gehenna Event Played")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(al -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            if (playedCard != null && playedCard.isGehenna()
                                    && context.gameActionType().orElse(null) == GameActionType.EVENT) {
                                al.set(VampireWave13CFactories.AL_MUNTAQUIM_UNLOCK_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder cyscekGehennaEdgeTrigger() {
        return TriggerDefinitionBuilder.create("200307:gehenna_edge_and_burn_pool")
                .name("Cyscek: Gain The Edge and Caster Burns 1 Pool on Gehenna Event")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(cyscek -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            if (playedCard == null || !playedCard.isGehenna()
                                    || context.gameActionType().orElse(null) != GameActionType.EVENT) {
                                return;
                            }
                            if (cyscek.controllerId() != null) {
                                game.view().set(Attributes.EDGE_HOLDER, cyscek.controllerId());
                            }
                            context.actingPlayerId()
                                    .map(game.view()::player)
                                    .filter(caster -> !caster.isOusted())
                                    .ifPresent(caster -> StandardGameActions.payPool(game, caster, 1));
                        }));
    }

    static TriggerDefinitionBuilder alanSovereignInvestmentTrigger() {
        return TriggerDefinitionBuilder.create("200040:investment_bonus_blood")
                .name("Alan Sovereign: +1 Counter on Played Investment Card")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(alan -> {
                            Card playedCard = resolvePlayedCard(game, context);
                            String actionId = context.actionId().orElse(null);
                            UUID playedEntityId = context.subjectId();
                            if (playedCard == null
                                    || !playedCard.isInvestment()
                                    || actionId == null
                                    || !playedCard.gameActionIds().contains(actionId)
                                    || playedEntityId == null
                                    || !game.hasView(playedEntityId)) {
                                return;
                            }
                            View playedView = game.getView(playedEntityId);
                            UUID ctrlId = alan.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (playedView.isInPlay()
                                    && ctrlId != null
                                    && ctrlId.equals(playedView.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                playedView.set(Attributes.BLOOD, playedView.optionalInteger(Attributes.BLOOD, 0) + 1);
                            }
                        }));
    }
}
