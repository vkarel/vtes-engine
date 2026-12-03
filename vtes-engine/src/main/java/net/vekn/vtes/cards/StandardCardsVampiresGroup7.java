package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Registry helper for standard Vampire crypt cards of Group 7.
 */
final class StandardCardsVampiresGroup7 {

    private StandardCardsVampiresGroup7() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201663")
                .name("Abaddon (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(8)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pot AUS DOM FOR"));

        add(cards, CardBuilder.create("200076")
                .name("Anarch Convert (ANY)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group("ANY")
                .sect(Sect.ANARCH));

        add(cards, CardBuilder.create("201666")
                .name("Aniel (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("for AUS DOM")
                .gameAction(GameActionDefinitionBuilder.create("201666:burn_corruption_or_discipline_card")
                        .name("Aniel: Burn Corruption Counter or Discipline Card")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.payActingMinionBlood(action, 1);
                                    View targetMinion = action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .orElse(null);
                                    if (targetMinion == null || !targetMinion.isInPlay()) {
                                        return;
                                    }
                                    String choice = action.optionalString(Attributes.TARGET).orElse("");
                                    if ("CORRUPTION".equalsIgnoreCase(choice)) {
                                        StandardGameActions.removeOneCorruptionCounter(targetMinion);
                                    } else {
                                        try {
                                            UUID cardId = UUID.fromString(choice.trim());
                                            targetMinion.attachedViews().stream()
                                                    .filter(v -> cardId.equals(v.id()) && v.isInPlay())
                                                    .findFirst()
                                                    .ifPresent(card -> {
                                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                                        game.reconcile();
                                                    });
                                        } catch (IllegalArgumentException ignored) {
                                            // ignore invalid target
                                        }
                                    }
                                }))
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.allOf(
                                CardRequirements.inPhase(Phase.MINION),
                                CardRequirements.isReadyAndUnlocked(),
                                CardRequirements.canPayBlood(1),
                                (game, subject) -> subject != null && game.views().anyMatch(v ->
                                        !v.id().equals(subject.id())
                                        && !v.isContested()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && CardRequirements.isMinion().test(game, v)
                                        && hasAnielBurnableTarget(v))))
                        .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            try {
                                UUID targetId = UUID.fromString(valueStr.trim());
                                UUID actorId = actionView.subjectId().orElse(null);
                                return actionView.game().views()
                                        .filter(v -> targetId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> !v.id().equals(actorId)
                                                && !v.isContested()
                                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && CardRequirements.isMinion().test(actionView.game(), v)
                                                && hasAnielBurnableTarget(v))
                                        .isPresent();
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })
                        .argumentValidator(Attributes.TARGET, (actionView, valueStr) -> {
                            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            View targetMinion = actionView.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                                    .orElse(null);
                            if (targetMinion == null) {
                                return false;
                            }
                            if ("CORRUPTION".equalsIgnoreCase(valueStr.trim())) {
                                return StandardGameActions.totalCorruptionCounters(targetMinion) >= 1;
                            }
                            try {
                                UUID cardId = UUID.fromString(valueStr.trim());
                                return targetMinion.attachedViews().stream()
                                        .anyMatch(att -> cardId.equals(att.id())
                                                && att.isInPlay()
                                                && att.optionalCard()
                                                        .map(StandardCardsVampiresGroup7::requiresAnyDiscipline)
                                                        .orElse(false));
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })));

        add(cards, CardBuilder.create("201781")
                .name("Barachiel (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(7)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani AUS DOM FOR"));

        add(cards, CardBuilder.create("201625")
                .name("Carmelita Neillson (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre AUS")
                .attributeEffect(Attributes.HAND_SIZE, 1));

        add(cards, CardBuilder.create("201668")
                .name("Castellan (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel dom AUS FOR"));

        add(cards, CardBuilder.create("201694")
                .name("Diana Iadanza (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(9)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("AUS CEL FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201782")
                .name("Djeneba (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(9)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf ANI AUS DOM FOR")
                .stealth(1));

        add(cards, CardBuilder.create("201670")
                .name("Doc Martina (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("for pre ANI OBF")
                .attributeEffect(Attributes.RESCUE_COST_MODIFIER, -1));

        add(cards, CardBuilder.create("201671")
                .name("Dominica (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(3)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for"));

        add(cards, CardBuilder.create("201672")
                .name("Gathii (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obf ANI PRE")
                .providedGameAction(GameActionDefinitionBuilder.create("201672:reveal_top")
                        .name("Gathii: Reveal Top of Library")
                        .use()
                        .assignable(CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || subject == null || !provider.controllerId().equals(subject.id())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || !provider.id().equals(action.actingMinionId())
                                    || action.state() == ActionState.RESOLVING
                                    || action.state() == ActionState.RESOLVED
                                    || action.id().equals(provider.optionalId(Attributes.GATHII_REVEAL_ACTION_ID).orElse(null))) {
                                return false;
                            }
                            PlayerView ctrl = game.getView(subject.id(), PlayerView.class);
                            return !ctrl.library().isEmpty();
                        })
                        .evaluate((game, actionView) -> {
                            View provider = actionView.provider().orElse(null);
                            UUID playerId = actionView.subject().map(View::id).orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider == null || playerId == null || action == null) {
                                return;
                            }
                            PlayerView ctrl = game.getView(playerId, PlayerView.class);
                            List<CardView> lib = ctrl.library();
                            if (lib.isEmpty()) {
                                return;
                            }
                            CardView top = lib.getFirst();
                            if ("Master".equals(top.card().get(Card.TYPE))) {
                                StandardGameActions.payBlood(provider, 1);
                            } else {
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            }
                            provider.set(Attributes.GATHII_REVEAL_ACTION_ID, action.id());
                        })));

        add(cards, CardBuilder.create("201783")
                .name("Hafthor Thorsteinsson (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(7)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("pot ANI OBF PRE")
                .intercept(1));

        add(cards, CardBuilder.create("201697")
                .name("Ian Carfax (G7)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("for pro AUS DOM THA")
                .intercept(1));

        add(cards, CardBuilder.create("201673")
                .name("Ilonka (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(7)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("tha AUS DOM FOR"));

        add(cards, CardBuilder.create("201674")
                .name("Jean-Fran\u00e7ois (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("ani obf pre"));

        add(cards, CardBuilder.create("201698")
                .name("Juliet Parr (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(9)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("cel pot AUS DOM OBF")
                .combatEffect(CombatEffectDefinition.builder("201698:combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("201698:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())));

        add(cards, CardBuilder.create("201699")
                .name("Kazuki Hanabira (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(2)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("aus"));

        add(cards, CardBuilder.create("201629")
                .name("Kevin Jackson (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Chicago")
                .disciplines("DOM FOR PRE"));

        add(cards, CardBuilder.create("201675")
                .name("Luciano Carvalho (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("pre ANI OBF")
                .providedGameAction(GameActionDefinitionBuilder.create("201675:move_animal_retainer")
                        .name("Luciano Carvalho: Move Animal Retainer")
                        .use()
                        .assignable(CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || subject == null || !provider.controllerId().equals(subject.id())
                                    || !subject.id().equals(game.view().activePlayerId())
                                    || game.view().phase() != Phase.DISCARD) {
                                return false;
                            }
                            int round = game.view().optionalInteger(Attributes.ROUND, 0);
                            if (provider.optionalInteger(Attributes.LUCIANO_MOVE_ROUND, -1) == round) {
                                return false;
                            }
                            long vampireCount = game.views()
                                    .filter(v -> v.isInPlay() && !v.isContested()
                                            && subject.id().equals(v.controllerId())
                                            && CardRequirements.isVampire().test(game, v))
                                    .count();
                            if (vampireCount < 2) {
                                return false;
                            }
                            return game.views().anyMatch(v -> isControlledAnimalRetainerOnVampire(game, subject.id(), v));
                        })
                        .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            try {
                                UUID targetId = UUID.fromString(valueStr.trim());
                                UUID ctrlId = actionView.subject().map(View::id).orElse(null);
                                if (ctrlId == null) {
                                    return false;
                                }
                                return actionView.game().views()
                                        .filter(v -> targetId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> isControlledAnimalRetainerOnVampire(actionView.game(), ctrlId, v))
                                        .isPresent();
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })
                        .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            try {
                                UUID destId = UUID.fromString(valueStr.trim());
                                UUID ctrlId = actionView.subject().map(View::id).orElse(null);
                                if (ctrlId == null) {
                                    return false;
                                }
                                UUID currentHostId = actionView.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                                        .flatMap(v -> v.optionalId(Attributes.ATTACHED_TO))
                                        .orElse(null);
                                return actionView.game().views()
                                        .filter(v -> destId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && ctrlId.equals(v.controllerId())
                                                && CardRequirements.isVampire().test(actionView.game(), v)
                                                && !destId.equals(currentHostId))
                                        .isPresent();
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })
                        .evaluate((game, actionView) -> {
                            View provider = actionView.provider().orElse(null);
                            if (provider == null) {
                                return;
                            }
                            View retainer = actionView.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .orElse(null);
                            View destVampire = actionView.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .orElse(null);
                            if (retainer != null && destVampire != null) {
                                destVampire.attachView(retainer);
                                int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                provider.set(Attributes.LUCIANO_MOVE_ROUND, round);
                                game.reconcile();
                            }
                        })));

        add(cards, CardBuilder.create("201700")
                .name("Lucinde, Alastor (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(10)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("obf pot tha DOM FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201676")
                .name("Malachi (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS DOM FOR"));

        add(cards, CardBuilder.create("201702")
                .name("Marcos Belegrad (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Bogota")
                .disciplines("ani AUS CEL PRE"));

        add(cards, CardBuilder.create("201703")
                .name("Modius (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Gary")
                .disciplines("obf AUS CEL PRE")
                .providedGameAction(StandardCardsVampiresGroup6.pollingDiscardForVote(
                        "201703:vote",
                        "Modius: Discard Master for +1 Vote",
                        card -> "Master".equals(card.get(Card.TYPE)))));

        add(cards, CardBuilder.create("201704")
                .name("Molly MacDonald (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(10)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("ANI OBF POT PRO")
                .strength(2));

        add(cards, CardBuilder.create("201052")
                .name("New Blood (ANY)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(2)
                .group("ANY")
                .sect(Sect.SABBAT)
                .disciplines("san")
                .sterile());

        add(cards, CardBuilder.create("201785")
                .name("Noluthando (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("aus cel ANI OBF PRE"));

        add(cards, CardBuilder.create("201618")
                .name("Okulos (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani pot OBF"));

        add(cards, CardBuilder.create("201679")
                .name("Oleg Kaprizov (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obf pre"));

        add(cards, CardBuilder.create("201680")
                .name("Opikun (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(5)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom FOR")
                .providedGameAction(GameActionDefinitionBuilder.create("201680:prevent_damage")
                        .name("Opikun: Burn 1 Blood to Prevent up to 2 Non-Aggravated Damage")
                        .use()
                        .assignable(CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || subject == null || !provider.controllerId().equals(subject.id())) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION
                                    || combat.id().equals(provider.optionalId(Attributes.OPIKUN_PREVENT_COMBAT_ID).orElse(null))) {
                                return false;
                            }
                            return findOpikunTargetPacket(game, combat, subject.id()) != null;
                        })
                        .evaluate((game, actionView) -> {
                            View provider = actionView.provider().orElse(null);
                            UUID playerId = actionView.subject().map(View::id).orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (provider == null || playerId == null || combat == null
                                    || provider.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            DamagePacket packet = findOpikunTargetPacket(game, combat, playerId);
                            if (packet != null) {
                                StandardGameActions.payBlood(provider, 1);
                                provider.set(Attributes.OPIKUN_PREVENT_COMBAT_ID, combat.id());
                                combat.applyExternalPrevention(packet.packetId(), 2);
                            }
                        })));

        add(cards, CardBuilder.create("201681")
                .name("Phaibun (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("ani OBF PRE"));

        add(cards, CardBuilder.create("201683")
                .name("Roberto Rivamonte (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("ANI OBF PRE"));

        add(cards, CardBuilder.create("201684")
                .name("Roy (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(2)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obf"));

        add(cards, CardBuilder.create("201685")
                .name("Sakhar (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom AUS FOR")
                .gameAction(GameActionDefinitionBuilder.create("201685:search_equipment")
                        .name("Sakhar: Search Library for Equipment")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView actorPlayer = action.actingPlayer().orElse(null);
                                    if (actorPlayer == null) {
                                        return;
                                    }
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                                            .filter(v -> actorPlayer.id().equals(v.ownerId()))
                                            .ifPresent(eq -> {
                                                eq.moveTo(Region.HAND);
                                                actorPlayer.reconcile();
                                                actorPlayer.shuffle(actorPlayer.library());
                                                game.reconcile();
                                            });
                                }))
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.allOf(
                                CardRequirements.inPhase(Phase.MINION),
                                CardRequirements.isReadyAndUnlocked(),
                                (game, subject) -> subject != null && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                        && subject.controllerId().equals(v.ownerId())
                                        && v.optionalCard().map(c -> "Equipment".equals(c.get(Card.TYPE))).orElse(false))))
                        .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            try {
                                UUID targetId = UUID.fromString(valueStr.trim());
                                UUID ctrlId = actionView.controllerId();
                                return actionView.game().views()
                                        .filter(v -> targetId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                && ctrlId.equals(v.ownerId())
                                                && v.optionalCard().map(c -> "Equipment".equals(c.get(Card.TYPE))).orElse(false))
                                        .isPresent();
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })));

        add(cards, CardBuilder.create("201686")
                .name("Seraphina (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(8)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel tha AUS DOM FOR")
                .gameAction(GameActionDefinitionBuilder.create("201686:add_blood_or_life")
                        .name("Seraphina: Add 2 Blood or Life")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                        .filter(v -> v.isInPlay() && !v.isContested())
                                        .ifPresent(target -> {
                                            if (CardRequirements.isVampire().test(game, target)) {
                                                StandardGameActions.gainBlood(target, 2);
                                            } else {
                                                int startingLife = StandardCardsVampiresGroup6.parseStartingLife(
                                                        target.optionalCard().orElse(null));
                                                int curLife = target.optionalInteger(Attributes.LIFE, 0);
                                                if (curLife < startingLife) {
                                                    target.set(Attributes.LIFE, Math.min(startingLife, curLife + 2));
                                                }
                                            }
                                        })))
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.allOf(
                                CardRequirements.inPhase(Phase.MINION),
                                CardRequirements.isReadyAndUnlocked()))
                        .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            try {
                                UUID targetId = UUID.fromString(valueStr.trim());
                                UUID ctrlId = actionView.controllerId();
                                return actionView.game().views()
                                        .filter(v -> targetId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && ctrlId.equals(v.controllerId())
                                                && CardRequirements.isMinion().test(actionView.game(), v))
                                        .isPresent();
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })));

        add(cards, CardBuilder.create("201706")
                .name("Silvian Popescu (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("cel PRE"));

        add(cards, CardBuilder.create("201687")
                .name("Sreelekha (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("ANI FOR OBF PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201689")
                .name("Trung Chau Pham (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("ANI"));

        add(cards, CardBuilder.create("201707")
                .name("Valentina Osako (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(3)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("PRE"));

        add(cards, CardBuilder.create("201619")
                .name("Victoria Ash (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel dom PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201691")
                .name("Yael (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(4)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom for"));

        add(cards, CardBuilder.create("201692")
                .name("Zafira (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obf PRE"));

        add(cards, CardBuilder.create("201790")
                .name("Bruxa Branca (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(5)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS FOR"));

        add(cards, CardBuilder.create("201792")
                .name("Caique (G7)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("dom"));

        add(cards, CardBuilder.create("201791")
                .name("Ca\u00e7ador de Raposas (G7)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(7)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Belo Horizonte")
                .path("Caine")
                .disciplines("ANI OBF THA")
                .path("Caine"));

        add(cards, CardBuilder.create("201794")
                .name("Dorinha, a Confusa (G7)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obl"));

        add(cards, CardBuilder.create("201796")
                .name("Eduardo, o Or\u00e1culo Mascarado (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("AUS DOM FOR OBF"));

        add(cards, CardBuilder.create("201798")
                .name("Gianni D'Angelo (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("dom obf pot ANI"));

        add(cards, CardBuilder.create("201799")
                .name("Hellene Panhard (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("New York")
                .disciplines("AUS DOM FOR PRE"));

        add(cards, CardBuilder.create("201800")
                .name("Hope (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom"));

        add(cards, CardBuilder.create("201804")
                .name("Katherine Wiese (G7)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("CEL FOR POT PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201805")
                .name("Luana do Lago (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Bras\u00edlia")
                .disciplines("pot ANI OBF"));

        add(cards, CardBuilder.create("201810")
                .name("O Encourado (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for ANI OBF POT"));

        add(cards, CardBuilder.create("201811")
                .name("O Grande Arquiteto (G7)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(7)
                .sect(Sect.SABBAT)
                .path("Cathari")
                .disciplines("CEL FOR PRE PRO")
                .path("Cathari"));

        add(cards, CardBuilder.create("201812")
                .name("Padraic Conroy (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("dom obf AUS"));

        add(cards, CardBuilder.create("201813")
                .name("Qadir al-Asmai (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("aus pot CEL PRE"));

        add(cards, CardBuilder.create("201815")
                .name("Samira (G7)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel pre tha OBF"));

        add(cards, CardBuilder.create("201816")
                .name("Sydnelson (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("S\u00e3o Jo\u00e3o de Meriti")
                .disciplines("dom FOR PRE"));

        add(cards, CardBuilder.create("201820")
                .name("Torque (G7)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(7)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("New York")
                .disciplines("pre CEL POT"));

        add(cards, CardBuilder.create("201821")
                .name("Tubar\u00e3o (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(7)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Recife")
                .disciplines("dom AUS OBF"));

        add(cards, CardBuilder.create("201822")
                .name("Valerie Duval (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("DOM FOR POT PRE"));
    }

    private static boolean hasAnielBurnableTarget(View minion) {
        if (StandardGameActions.totalCorruptionCounters(minion) >= 1) {
            return true;
        }
        return minion.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && att.optionalCard().map(StandardCardsVampiresGroup7::requiresAnyDiscipline).orElse(false));
    }

    private static boolean requiresAnyDiscipline(Card card) {
        return card != null && Disciplines.ALL.stream().anyMatch(d -> card.get(d) != null);
    }

    private static DamagePacket findOpikunTargetPacket(net.vekn.vtes.Game game, CombatView combat, UUID playerId) {
        return combat.pendingDamagePackets().stream()
                .filter(p -> p.remaining() > 0
                        && !p.unpreventable()
                        && p.damageType() == DamageType.NORMAL
                        && p.sourceKind() == DamageSourceKind.MINION)
                .filter(p -> game.views()
                        .filter(v -> p.targetMinionId().equals(v.id()))
                        .findFirst()
                        .filter(v -> playerId.equals(v.controllerId()) && CardRequirements.isVampire().test(game, v))
                        .isPresent())
                .findFirst()
                .orElse(null);
    }

    private static boolean isControlledAnimalRetainerOnVampire(net.vekn.vtes.Game game, UUID ctrlId, View view) {
        if (view == null || !view.isInPlay() || view.isContested() || !ctrlId.equals(view.controllerId())) {
            return false;
        }
        boolean isAnimalRetainer = view.optionalCard()
                .map(c -> "Retainer".equals(c.get(Card.TYPE)) && "Animal".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
        if (!isAnimalRetainer) {
            return false;
        }
        return view.optionalId(Attributes.ATTACHED_TO)
                .flatMap(hostId -> game.views().filter(h -> hostId.equals(h.id())).findFirst())
                .filter(host -> host.isInPlay() && !host.isContested()
                        && ctrlId.equals(host.controllerId())
                        && CardRequirements.isVampire().test(game, host))
                .isPresent();
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
