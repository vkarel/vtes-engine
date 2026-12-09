package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Vampire crypt cards of Group 7.
 */
final class StandardCardsVampiresGroup7 {

    private StandardCardsVampiresGroup7() {
    }

    static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201663")
                .name("Abaddon (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(8)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pot AUS DOM FOR")
                .combatEffect(CombatEffectDefinition.builder("201663:combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("201663:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .pressGrant(PressGrant.builder("201663:press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())));

        add(cards, CardBuilder.create("200076")
                .name("Anarch Convert (ANY)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group("ANY")
                .sect(Sect.ANARCH)
                .providedGameAction(VampireWave8AFactories.anarchConvertAbility()));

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
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(actionView -> {
                                    UUID actorId = actionView.subjectId().orElse(null);
                                    return actionView.game().views()
                                            .filter(v -> !v.id().equals(actorId)
                                                    && !v.isContested()
                                                    && v.optionalEnum(Attributes.REGION, Region.class, null)
                                                            == Region.READY
                                                    && CardRequirements.isMinion().test(actionView.game(), v)
                                                    && hasAnielBurnableTarget(v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build()
                                .withDescription("Choose another ready minion with a corruption counter or discipline card"))
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.TARGET, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(actionView -> {
                                    View targetMinion = actionView.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(id -> actionView.game().views()
                                                    .filter(v -> id.equals(v.id())).findFirst())
                                            .orElse(null);
                                    if (targetMinion == null) {
                                        return List.of();
                                    }
                                    List<ArgumentPromptSpec.OptionItem> items = new java.util.ArrayList<>();
                                    if (StandardGameActions.totalCorruptionCounters(targetMinion) >= 1) {
                                        items.add(new ArgumentPromptSpec.OptionItem(
                                                "CORRUPTION", "Burn 1 corruption counter"));
                                    }
                                    targetMinion.attachedViews().stream()
                                            .filter(att -> att.isInPlay()
                                                    && att.optionalCard()
                                                            .map(StandardCardsVampiresGroup7::requiresAnyDiscipline)
                                                            .orElse(false))
                                            .forEach(att -> items.add(new ArgumentPromptSpec.OptionItem(
                                                    att.id().toString(),
                                                    "Burn " + att.optionalCard()
                                                            .map(Card::name)
                                                            .orElse("attached card"))));
                                    return items;
                                })
                                .build()
                                .withDescription("Choose a corruption counter or attached discipline card to burn"))));

        add(cards, CardBuilder.create("201781")
                .name("Barachiel (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(7)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani AUS DOM FOR")
                .gameAction(VampireAbilityFactories.enterCombatAction(
                        "201781", "Barachiel: Enter Combat with Minion", 0, 0,
                        (actor, target) -> isMinion().test(actor.game(), target))));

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
                .disciplines("cel dom AUS FOR")
                .attributeEffect(StandardCardsVampiresGroup6.intDeltaEffect(
                        Attributes.INTERCEPT, 1, "Castellan (+1 directed)",
                        host -> host.isInPlay() && !host.isContested()
                                && host.game() != null
                                && host.game().view().currentAction()
                                        .filter(ActionView::isDirected)
                                        .isPresent()))
                .attributeEffect(StandardCardsVampiresGroup6.intDeltaEffect(
                        Attributes.INTERCEPT, -1, "Castellan (-1 undirected)",
                        host -> host.isInPlay() && !host.isContested()
                                && host.game() != null
                                && host.game().view().currentAction()
                                        .filter(a -> !a.isDirected())
                                        .isPresent())));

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
                .disciplines("aus for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .id("201671:search_archetype")
                        .name("Dominica: Search Library for Master Archetype Card")
                        .action(ActionDefinition.builder("201671:search_archetype")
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
                                            .ifPresent(card -> {
                                                card.set(Attributes.INDEX, actorPlayer.hand().size());
                                                card.moveTo(Region.HAND);
                                                actorPlayer.reconcile();
                                                actorPlayer.shuffle(actorPlayer.library());
                                                game.reconcile();
                                                String name = card.optionalCard()
                                                        .map(c -> c.get(Card.NAME))
                                                        .orElse("archetype");
                                                game.view().appendCurrentActionLogDetail(
                                                        "Dominica reveals " + name + " and moves it to hand");
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> {
                                    UUID ctrlId = av.controllerId();
                                    return av.game().views()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                    && ctrlId.equals(v.ownerId())
                                                    && v.optionalCard()
                                                            .filter(c -> "Master".equals(c.get(Card.TYPE))
                                                                    && c.isArchetype())
                                                            .isPresent())
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                && subject.controllerId().equals(v.ownerId())
                                                && v.optionalCard()
                                                        .filter(c -> "Master".equals(c.get(Card.TYPE))
                                                                && c.isArchetype())
                                                        .isPresent())))));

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
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || action.blockingMinionId().isEmpty()
                                    || action.intercept() < action.stealth()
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
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(actionView -> {
                                    UUID ctrlId = actionView.subject().map(View::id).orElse(null);
                                    if (ctrlId == null) {
                                        return List.of();
                                    }
                                    return actionView.game().views()
                                            .filter(v -> isControlledAnimalRetainerOnVampire(actionView.game(), ctrlId, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(actionView -> {
                                    UUID ctrlId = actionView.subject().map(View::id).orElse(null);
                                    if (ctrlId == null) {
                                        return List.of();
                                    }
                                    UUID currentHostId = actionView.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                                            .flatMap(v -> v.optionalId(Attributes.ATTACHED_TO))
                                            .orElse(null);
                                    return actionView.game().views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && ctrlId.equals(v.controllerId())
                                                    && CardRequirements.isVampire().test(actionView.game(), v)
                                                    && !v.id().equals(currentHostId))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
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
                .disciplines("ani pot OBF")
                .gameAction(VampireWave8AFactories.okulosDrawAbility()));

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
                .disciplines("ani OBF PRE")
                .gameAction(GameActionDefinitionBuilder.create()
                        .id("201681:dodge")
                        .name("Phaibun: Discard 1 Card at Random to Strike: Dodge")
                        .combat(CombatEffectDefinition.builder("201681:dodge")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("201681:dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && subject != null
                                        && !subject.isContested()
                                        && !subject.isUsedInCombat("201681:dodge")
                                        && !game.view().player(subject.controllerId()).hand().isEmpty()))
                        .evaluate((game, av) -> av.subject().ifPresent(phaibun -> {
                            phaibun.markUsedInCombat("201681:dodge");
                            PlayerView ctrl = game.view().player(phaibun.controllerId());
                            List<CardView> hand = ctrl.hand();
                            if (!hand.isEmpty()) {
                                CardView discarded = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                                discarded.set(Attributes.INDEX, ctrl.ashHeap().size());
                                discarded.moveTo(Region.ASH_HEAP);
                                ctrl.reconcile();
                            }
                        }))));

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
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(actionView -> {
                                    UUID ctrlId = actionView.controllerId();
                                    return actionView.game().views()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                    && ctrlId.equals(v.ownerId())
                                                    && v.optionalCard().map(c -> "Equipment".equals(c.get(Card.TYPE))).orElse(false))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())));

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
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(actionView -> {
                                    UUID ctrlId = actionView.controllerId();
                                    return actionView.game().views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && ctrlId.equals(v.controllerId())
                                                    && CardRequirements.isMinion().test(actionView.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())));

        add(cards, CardBuilder.create("201706")
                .name("Silvian Popescu (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("cel PRE")
                .providedGameAction(VampireWave8AFactories.silvianUnlockBloodAbility()));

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
                .disciplines("AUS FOR")
                .providedGameAction(GameActionDefinitionBuilder.create("201790:intercept")
                        .name("Bruxa Branca: +1 Intercept")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            int round = game.view().optionalInteger(Attributes.ROUND, 0);
                            if (provider.optionalInteger(Attributes.BRUXA_INTERCEPT_ROUND, -1) == round) {
                                return false;
                            }
                            return game.view().currentAction()
                                    .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                    .filter(a -> Optional.of(provider.id()).equals(a.blockingMinionId()))
                                    .filter(a -> a.stealth() > a.intercept())
                                    .isPresent();
                        })
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(bruxa ->
                                game.view().currentAction().ifPresent(action -> {
                                    action.set(Attributes.INTERCEPT,
                                            action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                    bruxa.set(Attributes.BRUXA_INTERCEPT_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                })))));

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
                .disciplines("ANI OBF THA"));

        add(cards, CardBuilder.create("201794")
                .name("Dorinha, a Confusa (G7)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obl")
                .costModifier(ctx -> {
                    if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                            || ctx.payingMinion().isContested()) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    if (!"201794".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    return "Action".equals(ctx.card().get(Card.TYPE))
                            ? CostModifier.CostDelta.blood(1)
                            : CostModifier.CostDelta.ZERO;
                }));

        add(cards, CardBuilder.create("201796")
                .name("Eduardo, o Or\u00e1culo Mascarado (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("AUS DOM FOR OBF")
                .providedGameAction(GameActionDefinitionBuilder.create("201796:polling_votes")
                        .name("Eduardo: Discard Random Card for +2 Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum()
                                    .filter(r -> r.state() == ReferendumState.POLLING)
                                    .orElse(null);
                            if (ref == null || ref.hasUsedPollingAbility(provider.id(), "201796:polling_votes")) {
                                return false;
                            }
                            return !game.view().player(subject.id()).hand().isEmpty();
                        })
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(eduardo -> {
                            UUID playerId = actionView.subject().map(View::id).orElse(null);
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (playerId == null || ref == null) {
                                return;
                            }
                            List<CardView> hand = game.view().player(playerId).hand();
                            if (hand.isEmpty()) {
                                return;
                            }
                            CardView chosen = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                            chosen.moveTo(Region.ASH_HEAP);
                            ref.addPlayerBonusVotes(playerId, 2);
                            ref.markPollingAbilityUsed(eduardo.id(), "201796:polling_votes");
                        }))));

        add(cards, CardBuilder.create("201798")
                .name("Gianni D'Angelo (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("dom obf pot ANI")
                .providedGameAction(GameActionDefinitionBuilder.create("201798:intercept")
                        .name("Gianni D'Angelo: Burn 1 Blood for +1 Intercept to Another Camarilla Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            int round = game.view().optionalInteger(Attributes.ROUND, 0);
                            if (provider.optionalInteger(Attributes.GIANNI_INTERCEPT_ROUND, -1) == round) {
                                return false;
                            }
                            return game.view().currentAction()
                                    .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                    .filter(a -> a.stealth() > a.intercept())
                                    .flatMap(ActionView::blockingMinion)
                                    .filter(b -> !b.id().equals(provider.id()))
                                    .filter(b -> subject.id().equals(b.controllerId()))
                                    .filter(b -> isVampire().test(game, b)
                                            && hasSect(Sect.CAMARILLA).test(game, b))
                                    .isPresent();
                        })
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(gianni ->
                                game.view().currentAction().ifPresent(action -> {
                                    StandardGameActions.payBlood(gianni, 1);
                                    action.set(Attributes.INTERCEPT,
                                            action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                    gianni.set(Attributes.GIANNI_INTERCEPT_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                })))));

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
                .disciplines("aus dom")
                .providedGameAction(GameActionDefinitionBuilder.create("201800:stealth")
                        .name("Hope: Burn 1 Blood for +1 Stealth")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isHopeBleedUsable(provider, subject, game)
                                && game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                        .filter(a -> a.blockingMinionId().isPresent())
                                        .filter(a -> a.intercept() >= a.stealth())
                                        .isPresent())
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(hope ->
                                game.view().currentAction().ifPresent(action -> {
                                    StandardGameActions.payBlood(hope, 1);
                                    action.set(Attributes.STEALTH,
                                            action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                }))))
                .providedGameAction(GameActionDefinitionBuilder.create("201800:bleed")
                        .name("Hope: Burn 1 Blood for +1 Bleed")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isHopeBleedUsable(provider, subject, game))
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(hope ->
                                game.view().currentAction().ifPresent(action -> {
                                    StandardGameActions.payBlood(hope, 1);
                                    action.set(Attributes.BLEED_AMOUNT,
                                            action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                })))));

        add(cards, CardBuilder.create("201804")
                .name("Katherine Wiese (G7)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("CEL FOR POT PRE")
                .bleed(2)
                .providedGameAction(GameActionDefinitionBuilder.create("201804:lock_younger")
                        .name("Katherine Wiese: Burn 2 Blood on Announcement to Lock Younger Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            int round = game.view().optionalInteger(Attributes.ROUND, 0);
                            if (provider.optionalInteger(Attributes.KATHERINE_LOCK_ROUND, -1) == round) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                    || !action.isDirected()
                                    || !provider.id().equals(action.actingMinionId())) {
                                return false;
                            }
                            UUID targetPlayerId = resolveDirectedTargetPlayer(action);
                            if (targetPlayerId == null) {
                                return false;
                            }
                            int katherineCap = provider.integerValue(Attributes.CAPACITY, 0).value();
                            return game.views().anyMatch(v -> !v.isContested()
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && isVampire().test(game, v)
                                    && v.integerValue(Attributes.CAPACITY, 0).value() < katherineCap);
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View katherine = av.provider().orElse(null);
                                    ActionView action = av.game().view().currentAction().orElse(null);
                                    UUID targetPlayerId = action != null ? resolveDirectedTargetPlayer(action) : null;
                                    if (katherine == null || targetPlayerId == null) {
                                        return List.of();
                                    }
                                    int katherineCap = katherine.integerValue(Attributes.CAPACITY, 0).value();
                                    return av.game().views()
                                            .filter(target -> !target.isContested()
                                                    && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    && !target.optionalBoolean(Attributes.LOCKED, false)
                                                    && targetPlayerId.equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && isVampire().test(av.game(), target)
                                                    && target.integerValue(Attributes.CAPACITY, 0).value() < katherineCap)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(katherine -> {
                            StandardGameActions.payBlood(katherine, 2);
                            actionView.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .ifPresent(target -> target.set(Attributes.LOCKED, true));
                            katherine.set(Attributes.KATHERINE_LOCK_ROUND,
                                    game.view().optionalInteger(Attributes.ROUND, 0));
                        }))));

        add(cards, CardBuilder.create("201805")
                .name("Luana do Lago (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Bras\u00edlia")
                .disciplines("pot ANI OBF")
                .attributeEffect(Attributes.HAND_SIZE, 1));

        add(cards, CardBuilder.create("201810")
                .name("O Encourado (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for ANI OBF POT")
                .providedGameAction(GameActionDefinitionBuilder.create("201810:prevent_aggravated")
                        .name("O Encourado: Prevent 1 Aggravated Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || subject == null || !provider.controllerId().equals(subject.id())) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
                                return false;
                            }
                            String roundKey = combat.id() + ":" + combat.round();
                            if (roundKey.equals(provider.optionalString(Attributes.ENCOURADO_PREVENT_ROUND).orElse(null))) {
                                return false;
                            }
                            return findEncouradoAggravatedPacket(combat, provider.id()) != null;
                        })
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(encourado ->
                                game.view().currentCombat().ifPresent(combat -> {
                                    DamagePacket packet = findEncouradoAggravatedPacket(combat, encourado.id());
                                    if (packet != null) {
                                        encourado.set(Attributes.ENCOURADO_PREVENT_ROUND,
                                                combat.id() + ":" + combat.round());
                                        combat.applyExternalPrevention(packet.packetId(), 1);
                                    }
                                })))));

        add(cards, CardBuilder.create("201811")
                .name("O Grande Arquiteto (G7)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(7)
                .sect(Sect.SABBAT)
                .path("Cathari")
                .disciplines("CEL FOR PRE PRO")
                .providedGameAction(GameActionDefinitionBuilder.create("201811:corruption")
                        .name("O Grande Arquiteto: Place 1 Corruption Counter")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            int round = game.view().optionalInteger(Attributes.ROUND, 0);
                            if (provider.optionalInteger(Attributes.ARQUITETO_CORRUPTION_ROUND, -1) == round) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                                    || !action.isDirected()
                                    || !provider.id().equals(action.actingMinionId())) {
                                return false;
                            }
                            if (action.state() != ActionState.POST_ACTION
                                    && game.view().currentWindow() != GameWindow.POST_ACTION) {
                                return false;
                            }
                            UUID targetPlayerId = resolveDirectedTargetPlayer(action);
                            if (targetPlayerId == null) {
                                return false;
                            }
                            return game.views().anyMatch(v -> !v.isContested()
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && isMinion().test(game, v));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    ActionView action = av.game().view().currentAction().orElse(null);
                                    UUID targetPlayerId = action != null ? resolveDirectedTargetPlayer(action) : null;
                                    if (targetPlayerId == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(target -> !target.isContested()
                                                    && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    && targetPlayerId.equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && isMinion().test(av.game(), target))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(arquiteto -> {
                            actionView.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .ifPresent(target -> StandardGameActions.addCorruptionCounter(
                                            target, arquiteto.controllerId(), 1));
                            arquiteto.set(Attributes.ARQUITETO_CORRUPTION_ROUND,
                                    game.view().optionalInteger(Attributes.ROUND, 0));
                        }))));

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
                .disciplines("aus pot CEL PRE")
                .providedGameAction(GameActionDefinitionBuilder.create("201813:equip_weapon")
                        .name("Qadir al-Asmai: Equip Weapon from Hand (Once Per Game)")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || provider.optionalBoolean(Attributes.QADIR_EQUIP_USED, false)
                                    || subject == null || !subject.id().equals(provider.controllerId())
                                    || game.view().phase() != Phase.UNLOCK
                                    || !isActivePlayer().test(game, subject)) {
                                return false;
                            }
                            return game.view().player(subject.id()).hand().stream()
                                    .anyMatch(c -> c.optionalCard()
                                            .flatMap(Card::weaponDefinition)
                                            .isPresent());
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> {
                                    UUID ctrlId = av.subject().map(View::id).orElse(null);
                                    if (ctrlId == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                    && ctrlId.equals(v.controllerId())
                                                    && v.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(qadir ->
                                actionView.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                        .ifPresent(weapon -> {
                                            weapon.moveTo(Region.IN_PLAY);
                                            qadir.attachView(weapon);
                                            qadir.set(Attributes.QADIR_EQUIP_USED, true);
                                            game.reconcile();
                                        })))));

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
                .disciplines("dom FOR PRE")
                .providedGameAction(GameActionDefinitionBuilder.create("201816:end_combat")
                        .name("Sydnelson: Lock to End Combat Between Other Methuselahs' Vampires")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || provider.optionalBoolean(Attributes.LOCKED, false)
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.BEFORE_RANGE) {
                                return false;
                            }
                            View acting = combat.actingMinion();
                            View defending = combat.defendingMinion();
                            return acting != null && defending != null
                                    && isVampire().test(game, acting)
                                    && isVampire().test(game, defending)
                                    && !subject.id().equals(acting.controllerId())
                                    && !subject.id().equals(defending.controllerId());
                        })
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(sydnelson ->
                                game.view().currentCombat().ifPresent(combat -> {
                                    sydnelson.set(Attributes.LOCKED, true);
                                    combat.enterEndOfCombat();
                                    game.reconcile();
                                })))));

        add(cards, CardBuilder.create("201820")
                .name("Torque (G7)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(7)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("New York")
                .disciplines("pre CEL POT")
                .gameAction(GameActionDefinitionBuilder.create("201820:additional_strike")
                        .name("Torque: Gain 1 Limited Additional Strike")
                        .combat(CombatEffectDefinition.builder("201820:additional_strike_effect")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .initialUses(1)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                        combat.addLimitedAdditionalStrike(subject.id());
                                        subject.set(Attributes.TORQUE_ADDITIONAL_STRIKE_COMBAT_ID,
                                                combat.id().toString());
                                    }
                                })))
                        .assignable(isVampire())
                        .usable((game, subject) -> subject != null
                                && !subject.isContested()
                                && isReady().test(game, subject)
                                && canGainLimitedAdditionalStrike().test(game, subject)
                                && game.view().currentCombat()
                                        .map(c -> !c.id().toString().equals(
                                                subject.optionalString(Attributes.TORQUE_ADDITIONAL_STRIKE_COMBAT_ID)
                                                        .orElse(null)))
                                        .orElse(false)))
                .providedGameAction(GameActionDefinitionBuilder.create("201820:enter_combat")
                        .name("Torque: Enter Combat (Titled Vampire)")
                        .action(ActionDefinition.builder("201820:enter_combat")
                                .enterCombat()
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .ifPresent(torque -> CombatView.createFromAction(
                                                game, action, torque.id(), false)))
                                .build())
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && subject != null
                                && !subject.id().equals(provider.id())
                                && isReadyAndUnlocked().test(game, subject)
                                && inPhase(Phase.MINION).test(game, subject))));

        add(cards, CardBuilder.create("201821")
                .name("Tubar\u00e3o (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(7)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Recife")
                .disciplines("dom AUS OBF")
                .providedGameAction(GameActionDefinitionBuilder.create("201821:polling_crypt")
                        .name("Tubar\u00e3o: Reveal Top Crypt Card for +1 Vote if Older")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum()
                                    .filter(r -> r.state() == ReferendumState.POLLING)
                                    .orElse(null);
                            if (ref == null || ref.hasUsedPollingAbility(provider.id(), "201821:polling_crypt")) {
                                return false;
                            }
                            return !game.view().player(subject.id()).crypt().isEmpty();
                        })
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(tubarao -> {
                            UUID playerId = actionView.subject().map(View::id).orElse(null);
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (playerId == null || ref == null) {
                                return;
                            }
                            List<CardView> crypt = game.view().player(playerId).crypt();
                            if (crypt.isEmpty()) {
                                return;
                            }
                            CardView top = crypt.stream()
                                    .min(java.util.Comparator.comparingInt(
                                            c -> c.optionalInteger(Attributes.INDEX, 0)))
                                    .orElse(null);
                            if (top == null) {
                                return;
                            }
                            int maxIdx = crypt.stream()
                                    .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                                    .max()
                                    .orElse(0);
                            top.set(Attributes.INDEX, maxIdx + 1);
                            int topCap = 0;
                            String rawCap = top.card().get(Card.CAPACITY);
                            if (rawCap != null && !rawCap.isBlank()) {
                                try {
                                    topCap = Integer.parseInt(rawCap.trim());
                                } catch (NumberFormatException ignored) {
                                    topCap = 0;
                                }
                            }
                            int tubaraoCap = tubarao.integerValue(Attributes.CAPACITY, 0).value();
                            if (topCap > tubaraoCap) {
                                ref.addPlayerBonusVotes(playerId, 1);
                            }
                            ref.markPollingAbilityUsed(tubarao.id(), "201821:polling_crypt");
                            game.reconcile();
                        }))));

        add(cards, CardBuilder.create("201822")
                .name("Valerie Duval (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("DOM FOR POT PRE")
                .gameAction(GameActionDefinitionBuilder.create()
                        .id("201822:enter_combat")
                        .name("Valerie Duval: Enter Combat with Younger Non-Camarilla Vampire")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                    return av.game().views()
                                            .filter(target -> !target.id().equals(actor.id())
                                                    && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    && isVampire().test(av.game(), target)
                                                    && !hasSect(Sect.CAMARILLA).test(av.game(), target)
                                                    && target.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && game.views().anyMatch(v ->
                                        !v.id().equals(subject.id())
                                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && isVampire().test(game, v)
                                                && !hasSect(Sect.CAMARILLA).test(game, v)
                                                && v.integerValue(Attributes.CAPACITY, 0).value()
                                                        < subject.integerValue(Attributes.CAPACITY, 0).value())))));
    }

    private static boolean isHopeBleedUsable(View provider, View subject, net.vekn.vtes.Game game) {
        if (provider == null || !provider.isInPlay() || provider.isContested()
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                || subject == null || !subject.id().equals(provider.controllerId())) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        return action != null
                && action.actionKind() == ActionKind.BLEED
                && provider.id().equals(action.actingMinionId())
                && action.outcome().isEmpty()
                && action.state() != ActionState.IN_COMBAT
                && action.state() != ActionState.POST_BLOCK
                && action.state() != ActionState.POST_ACTION;
    }

    private static UUID resolveDirectedTargetPlayer(ActionView action) {
        return action.targetPlayerId()
                .or(() -> action.targetMinion().map(View::controllerId))
                .or(() -> action.targetCard().map(View::controllerId))
                .orElse(null);
    }

    private static DamagePacket findEncouradoAggravatedPacket(CombatView combat, UUID minionId) {
        for (DamagePacket packet : combat.pendingDamagePackets()) {
            if (minionId.equals(packet.targetMinionId())
                    && packet.damageType() == DamageType.AGGRAVATED
                    && packet.remaining() > 0) {
                return packet;
            }
        }
        return null;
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
