package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActivePoliticalReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.allyOrRetainerDiscount;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.hasMatchingHandCard;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.intDeltaEffect;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.matchingHandCardArgument;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.readyMinionCount;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.resolveDirectedTargetPlayer;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsK, 76 cards).
 */
public final class CryptCardsK {

    private CryptCardsK() {
    }

    /**
     * Registers part 1 of CryptCardsK (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200741")
                        .name("Kabede Maru (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("abo pot AUS CEL OBF QUI")
                        .actionModifier(CryptCardHelpers.interceptOnActionKind(ActionKind.POLITICAL, 1)));

        add(cards, CardBuilder.create("200742")
                        .name("Kahina the Sorceress (G3)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("nec pre AUS DOM OBF SER")
                        .gameAction(kahinaCorruptionReferendum()));

        add(cards, CardBuilder.create("200743")
                        .name("Kai Simmons (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel")
                        .providedGameAction(kaiSimmonsStealReferendum()));

        add(cards, CardBuilder.create("201802")
                        .name("Kaiser (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro ANI OBF POT")
                        .providedGameAction(GameActionDefinitionBuilder.create("201802:reduce_bleed")
                                .name("Kaiser: Discard Discipline Card to Reduce Bleed by 1")
                                .use()
                                .allowOutOfTurn()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                            || game.view().currentWindow() == GameWindow.PAY_COST
                                            || game.view().currentGameAction().isPresent()
                                            || game.view().currentCombat().isPresent()) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null || action.actionKind() != ActionKind.BLEED
                                            || !Optional.of(subject.id()).equals(action.effectiveTargetPlayerId())
                                            || action.impulsePlayerId().filter(subject.id()::equals).isEmpty()
                                            || action.bleedAmount() <= 0
                                            || action.outcome().isPresent()
                                            || action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                            || action.state() == ActionState.ACTION_BLOCKED
                                            || action.state() == ActionState.RESOLVING
                                            || action.state() == ActionState.IN_COMBAT
                                            || action.state() == ActionState.POST_BLOCK
                                            || action.state() == ActionState.POST_ACTION
                                            || action.state() == ActionState.REFERENDUM) {
                                        return false;
                                    }
                                    if (action.id().toString().equals(
                                            provider.optionalString(Attributes.KAISER_REDUCE_ACTION_ID).orElse(null))) {
                                        return false;
                                    }
                                    return hasMatchingHandCard(game, subject.id(),
                                            CryptCardHelpers::requiresAnyDiscipline);
                                })
                                .argument(matchingHandCardArgument(CryptCardHelpers::requiresAnyDiscipline))
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(kaiser ->
                                        game.view().currentAction().ifPresent(action -> {
                                            PlayerView ctrl = game.view().player(kaiser.controllerId());
                                            actionView.optionalId(Attributes.TARGET_CARD)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(card -> {
                                                        if (ctrl != null && card instanceof CardView cv) {
                                                            ctrl.discardCard(cv);
                                                        } else {
                                                            card.moveTo(Region.ASH_HEAP);
                                                        }
                                                    });
                                            action.set(Attributes.BLEED_AMOUNT,
                                                    action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - 1);
                                            kaiser.set(Attributes.KAISER_REDUCE_ACTION_ID, action.id().toString());
                                        })))));

        add(cards, CardBuilder.create("201803")
                        .name("Kali (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani obf PRE")
                        .alternateCostSource(kaliAlternateCostSource())
                        .providedGameAction(GameActionDefinitionBuilder.create("201803:reduce_cost")
                                .name("Kali: Discard Random Card to Reduce Location/Equipment Pool Cost by 1")
                                .use()
                                .usableInPayCost()
                                .assignable(isPlayer())
                                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.KALI_DISCOUNT_ROUND, -1) == round) {
                                        return false;
                                    }
                                    Optional<GameActionView> payOpt = CardCostCalculator.findActivePayCostView(game)
                                            .filter(pay -> subject.id()
                                                    .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                                            .filter(pay -> pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0);
                                    if (payOpt.isEmpty()) {
                                        return false;
                                    }
                                    UUID sourceCardId = payOpt.get().optionalId(Attributes.COST_SOURCE_CARD).orElse(null);
                                    if (sourceCardId == null || !game.hasView(sourceCardId)) {
                                        return false;
                                    }
                                    View sourceView = game.getView(sourceCardId);
                                    if (sourceView.isInPlay()) {
                                        return false;
                                    }
                                    boolean isLocationOrEquipment = sourceView
                                            .optionalCard()
                                            .map(c -> c.isLocation() || CryptCardHelpers.isEquipmentCard(c))
                                            .orElse(false);
                                    if (!isLocationOrEquipment) {
                                        return false;
                                    }
                                    return game.view().player(subject.id()).hand().stream()
                                            .anyMatch(c -> !sourceCardId.equals(c.id()));
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(kali -> {
                                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                                    if (playerId == null) {
                                        return;
                                    }
                                    PlayerView player = game.view().player(playerId);
                                    if (player == null) {
                                        return;
                                    }
                                    UUID sourceCardId = CardCostCalculator.findActivePayCostView(game)
                                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                                            .orElse(null);
                                    List<CardView> candidates = player.hand().stream()
                                            .filter(c -> !c.id().equals(sourceCardId))
                                            .toList();
                                    if (candidates.isEmpty()) {
                                        return;
                                    }
                                    CardView chosen = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
                                    player.discardCard(chosen);
                                    kali.set(Attributes.KALI_DISCOUNT_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                    CardCostCalculator.reduceRemainingCost(game, 0, 1);
                                }))));

        add(cards, CardBuilder.create("200744")
                        .name("Kalila (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf")
                        .actionModifier(kalilaLocationDirectedStealth()));

        add(cards, CardBuilder.create("200745")
                        .name("Kalinda (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("tha CEL OBF")
                        .bloodCursed()
                        .gameAction(kalindaBleedPlusOneAction())
                        .actionModifier(kalindaBleedBonus()));

        add(cards, CardBuilder.create("201596")
                        .name("Kalinda (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("tha CEL OBF")
                        .providedGameAction(GameActionDefinitionBuilder.create("201596:burn_edge_unlock")
                                .name("Kalinda: Burn Edge to Unlock")
                                .use()
                                .assignable(CardRequirements.isPlayer())
                                .usable((game, provider, subject) -> provider != null
                                        && !provider.isContested()
                                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && provider.optionalBoolean(Attributes.LOCKED, false)
                                        && subject != null
                                        && provider.controllerId().equals(subject.id())
                                        && subject.id().equals(game.view().activePlayerId())
                                        && game.view().hasEdge(subject.id())
                                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                        && game.view().currentWindow() != GameWindow.PAY_COST
                                        && game.view().currentGameAction().isEmpty())
                                .evaluate((game, actionView) -> {
                                    View provider = actionView.provider().orElse(null);
                                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                                    if (provider == null || playerId == null || !game.view().hasEdge(playerId)) {
                                        return;
                                    }
                                    game.view().clearEdge();
                                    provider.set(Attributes.LOCKED, false);
                                })));

        add(cards, CardBuilder.create("200746")
                        .name("Kallista, Master Sculptor (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre pro AUS CEL"));

        add(cards, CardBuilder.create("201759")
                        .name("Kalyani, Agent of Doom (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obf pot ANI CEL THA")
                        .path("Caine")
                        .strength(2)
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.HUNT, -1)));

        add(cards, CardBuilder.create("201713")
                        .name("Kamaluddin (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for pot DOM OBL"));

        add(cards, CardBuilder.create("200747")
                        .name("Kamaria (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus pot"));

        add(cards, CardBuilder.create("200748")
                        .name("Kamau Jafari (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obf QUI"));

        add(cards, CardBuilder.create("201597")
                        .name("Kamile Paukstys (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani for PRO")
                        .bleed(2));

        add(cards, CardBuilder.create("200749")
                        .name("Kamiri wa Itherero (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pot qui ABO ANI FOR OBF")
                        .actionModifier(kamiriYoungerBlockerCost()));

        add(cards, CardBuilder.create("200750")
                        .name("Kamiri wa Itherero (G4 ADV)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pot qui ABO ANI FOR OBF")
                        .advanced()
                        .gameAction(kamiriAdvInflictUnpreventableDamage())
                        .providedGameAction(kamiriAdvMergedLaibonStealth()));

        add(cards, CardBuilder.create("200751")
                        .name("Kanimana Belghazi (G2)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pro AUS DOM NEC")
                        .scarce()
                        .gameAction(kanimanaAddResearchCounterAction())
                        .attributeEffect(CryptCardHelpers.controllerCounterHandSizeEffect(
                                KANIMANA_RESEARCH_COUNTERS, false, "Kanimana Belghazi")));

        add(cards, CardBuilder.create("200752")
                        .name("Kanya Akhtar (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel")
                        .bloodCursed());

        add(cards, CardBuilder.create("200753")
                        .name("Karen Suadela (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Houston")
                        .disciplines("obf pre CEL POT")
                        .actionModifier(CryptCardHelpers.stealthOnUndirected(1)));

        add(cards, CardBuilder.create("200754")
                        .name("Karif al Numair (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS CEL OBF QUI")
                        .blackHand()
                        .bleed(2)
                        .strength(2)
                        .providedGameAction(karifLockOrUnlockBlackHand()));

        add(cards, CardBuilder.create("200755")
                        .name("Karl (G2)")
                        .type("Vampire")
                        .subtype("Torrance")
                        .clan("Blood Brother")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pre san FOR POT")
                        .sterile());

        add(cards, CardBuilder.create("201621")
                        .name("Karl Schrekt (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.VOTES_2)
                        .disciplines("AUS DOM FOR PRE THA")
                        .intercept(1)
                        .countsAsTitleForRequirements(Title.JUSTICAR));

        add(cards, CardBuilder.create("200756")
                        .name("Karmenita Yoryari (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Lisbon")
                        .disciplines("ANI CHI DEM FOR")
                        .gameAction(karmenitaBurnEquipmentOrLocation()));

        add(cards, CardBuilder.create("200757")
                        .name("Karsh (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ANI CEL FOR POT PRO")
                        .gameAction(karshEnterCombatLockedNonCamarilla())
                        .providedGameAction(CryptCardHelpers.roundTreatAggravatedAsNormal(
                                "200757:agg_as_normal",
                                "Karsh: Burn 1 Blood to Treat Aggravated Damage as Normal This Round")));

        add(cards, CardBuilder.create("200758")
                        .name("Karsh (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ANI CEL FOR POT PRO")
                        .advanced()
                        .attributeEffect(karshAdvMergedImperatorTitle())
                        .actionModifier(cannotBlockInfernalVampires())
                        .actionModifier(mergedFlatIntercept(1))
                        .referendumModifier(karshAdvVoteBonus())
                        .gameAction(karshAdvPlayBloodHunt()));

        add(cards, CardBuilder.create("200759")
                        .name("Kashan (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("obt pre CEL OBF QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("201598")
                        .name("Kasim Bayar (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("aus pot CEL OBF THA")
                        .bleed(2)
                        .combatModifier(kasimBayarCombatStrengthBonus())
                        .providedGameAction(kasimBayarBeforeRangeDiscardPol()));

        add(cards, CardBuilder.create("201604")
                        .name("Kassandra Tassaki (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Thessaloniki")
                        .disciplines("obf CEL THA"));

        add(cards, CardBuilder.create("200760")
                        .name("Kassiym Malikhair (G2)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for MYT OBT")
                        .providedGameAction(kassiymUnlockMoveBloodToPander()));

        add(cards, CardBuilder.create("200761")
                        .name("Katarina (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Glasgow")
                        .disciplines("pot pro ANI FOR")
                        .attributeEffect(CryptCardHelpers.intDeltaEffect(
                                Attributes.BLEED_AMOUNT,
                                1,
                                "Katarina",
                                host -> host.isInPlay()
                                        && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .filter(a -> a.actionKind() == ActionKind.BLEED
                                                        && host.id().equals(a.actingMinionId()))
                                                .flatMap(ActionView::effectiveTargetPlayerId)
                                                .filter(targetPlayerId -> host.game().views().anyMatch(v -> v.isInPlay()
                                                        && !v.isContested()
                                                        && isReady().test(host.game(), v)
                                                        && targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                        && hasClan("Ravnos").test(host.game(), v)))
                                                .isPresent())));

        add(cards, CardBuilder.create("200762")
                        .name("Katarina Kornfeld (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani DOM FOR PRE")
                        .actionModifier(katarinaOtherReadyPrinceStealth()));

        add(cards, CardBuilder.create("200763")
                        .name("Kateline Nadasdy (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS CEL PRE")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("200763:force_abstain")
                                .name("Kateline Nadasdy: Force Abstain")
                                .type(GameActionType.USE)
                                .assignable(isVampire())
                                .usable(allOf(
                                        anyOf(isReady(), isInTorpor()),
                                        (game, subject) -> subject != null && !subject.isContested(),
                                        canPayBlood(1),
                                        hasActivePoliticalReferendum(),
                                        inReferendumState(ReferendumState.POLLING),
                                        (game, subject) -> game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                                && game.view().currentWindow() != GameWindow.PAY_COST
                                                && game.view().currentGameAction().isEmpty()
                                                && game.view().currentReferendum()
                                                .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                                .map(ref -> !ref.hasUsedPollingAbility(subject.id(), "200763:force_abstain")
                                                        && game.views()
                                                                .filter(v -> !v.isContested()
                                                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                        && isVampire().test(game, v))
                                                                .filter(v -> game.view().currentAction()
                                                                        .map(ActionView::actingMinionId)
                                                                        .map(actingId -> !actingId.equals(v.id()))
                                                                        .orElse(true))
                                                                .anyMatch(v -> !ref.isForcedToAbstain(v.id())))
                                                .orElse(false)))
                                .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                net.vekn.vtes.enums.EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            UUID actingMinionId = av.game().view().currentAction()
                                                    .map(ActionView::actingMinionId)
                                                    .orElse(null);
                                            var refOpt = av.game().view().currentReferendum();
                                            if (refOpt.isEmpty()) {
                                                return java.util.List.of();
                                            }
                                            var ref = refOpt.get();
                                            return av.game().views()
                                                    .filter(target -> !target.isContested()
                                                            && target.optionalEnum(Attributes.REGION, Region.class, null)
                                                                    == Region.READY
                                                            && isVampire().test(av.game(), target)
                                                            && !target.id().equals(actingMinionId)
                                                            && !ref.isForcedToAbstain(target.id()))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .evaluate((game, av) -> {
                                    StandardGameActions.paySubjectBlood(av, 1);
                                    UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                    UUID katelineId = av.subjectId().orElseThrow();
                                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                                        ref.forceAbstain(targetId, "Kateline Nadasdy");
                                        ref.markPollingAbilityUsed(katelineId, "200763:force_abstain");
                                })));

        add(cards, CardBuilder.create("200764")
                        .name("Katherine Stoddard (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for")
                        .blackHand()
                        .providedGameAction(katherineDiscardAusToDraw()));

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
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                            || game.view().currentWindow() == GameWindow.PAY_COST
                                            || game.view().currentGameAction().isPresent()) {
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
                                    UUID targetPlayerId = action.effectiveTargetPlayerId()
                                            .orElseGet(() -> resolveDirectedTargetPlayer(action));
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
                                            UUID targetPlayerId = action != null
                                                    ? action.effectiveTargetPlayerId()
                                                            .orElseGet(() -> resolveDirectedTargetPlayer(action))
                                                    : null;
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
                                    if (katherine.optionalInteger(Attributes.BLOOD, 0) < 2) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(katherine, 2);
                                    actionView.optionalId(Attributes.TARGET_MINION)
                                            .map(game::getView)
                                            .ifPresent(target -> target.set(Attributes.LOCKED, true));
                                    katherine.set(Attributes.KATHERINE_LOCK_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                }))));

        add(cards, CardBuilder.create("201552")
                        .name("Kathy Glens (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel tha PRE"));
    }

    /**
     * Registers part 2 of CryptCardsK (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200765")
                        .name("Kay Polerno (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec pro"));

        add(cards, CardBuilder.create("200766")
                        .name("Kazimir Savostin (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pot AUS VIC")
                        .blackHand()
                        .seraph()
                        .combatEffect(kazimirBlockerPress()));

        add(cards, CardBuilder.create("201699")
                        .name("Kazuki Hanabira (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(2)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus"));

        add(cards, CardBuilder.create("201659")
                        .name("Keegan (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus cel ANI FOR PRO")
                        .providedGameAction(keeganUnlockAfterGangrelAction()));

        add(cards, CardBuilder.create("200767")
                        .name("Keith Moody (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("DOM")
                        .providedGameAction(keithMoodyPreyBurnEdge()));

        add(cards, CardBuilder.create("200768")
                        .name("Keller Thiel (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dem")
                        .trigger(kellerThielBleedPunishTrigger()));

        add(cards, CardBuilder.create("200769")
                        .name("Kemintiri (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom OBF PRE SER THA")
                        .gameAction(kemintiriEnterCombatVentrueAction())
                        .providedGameAction(CryptCardHelpers.othersCanEnterCombatAction(
                                "200769", "Kemintiri", "Ventrue"))
                        .actionModifier(kemintiriBleedAndStealthVsVentrue()));

        add(cards, CardBuilder.create("200770")
                        .name("Kemintiri (G2 ADV)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom OBF PRE SER THA")
                        .advanced()
                        .redList()
                        .stealth(1)
                        .referendumModifier(CryptCardHelpers.mergedVoteBonus(3, false)));

        add(cards, CardBuilder.create("200771")
                        .name("Kendrick (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("aus obf ANI POT")
                        .providedGameAction(kendrickMasterPeekDiscardPol()));

        add(cards, CardBuilder.create("200772")
                        .name("Kenyatta (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel for pre"));

        add(cards, CardBuilder.create("200773")
                        .name("Kephamos, High Priest of Marrakech (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dom obf pre SER")
                        .bleed(2));

        add(cards, CardBuilder.create("200774")
                        .name("Kervos, The Lieutenant (G2)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus val"));

        add(cards, CardBuilder.create("200775")
                        .name("Kestrelle Hayes (G5)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for obt AUS")
                        .blackHand()
                        .actionModifier(kestrelleNoSabbatDirectedStealth()));

        add(cards, CardBuilder.create("201629")
                        .name("Kevin Jackson (G7)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Chicago")
                        .disciplines("DOM FOR PRE")
                        .combatModifier(kevinJacksonVsBrujahStrength()));

        add(cards, CardBuilder.create("201599")
                        .name("Khadija Al-Kindi (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("CEL OBF THA"));

        add(cards, CardBuilder.create("200776")
                        .name("Khalid (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("tha ANI AUS OBF POT")
                        .providedGameAction(khalidMasterDiscardObfForPool()));

        add(cards, CardBuilder.create("200777")
                        .name("Khalil Anvari (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre ser"));

        add(cards, CardBuilder.create("200778")
                        .name("Khalil Ravana (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani for pre CHI")
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.DIABLERIE, 1)));

        add(cards, CardBuilder.create("200779")
                        .name("Khalu (G3)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .disciplines("ani pro AUS CEL POT")
                        .providedGameAction(khaluCancelPredPreyCard()));

        add(cards, CardBuilder.create("200780")
                        .name("Khay'tall, Snake of Eden (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus DOM OBF PRE SER")
                        .referendumModifier(khaytallForbidCorruptedAgainst())
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

        add(cards, CardBuilder.create("201760")
                        .name("Khin Aye (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("dom for POT PRE")
                        .path("Power and the Inner Voice")
                        .attributeEffect(intDeltaEffect(Attributes.HAND_SIZE, 1, "Khin Aye",
                                host -> host instanceof PlayerView p
                                        && p.predator() != null
                                        && readyMinionCount(p.predator()) > readyMinionCount(p),
                                true)));

        add(cards, CardBuilder.create("200781")
                        .name("Khurshid (G6)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS FOR NEC POT")
                        .strength(3));

        add(cards, CardBuilder.create("200782")
                        .name("Kij Dansky (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("obt AUS DOM THA"));

        add(cards, CardBuilder.create("200783")
                        .name("The Kikiyaon (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("abo ani FOR")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .combatEffect(CombatEffectDefinition.builder("200783:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .maneuverGrant(ManeuverGrant.builder("200783:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .bloodCost(1)
                                        .build())));

        add(cards, CardBuilder.create("200784")
                        .name("Kiradin (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pot CHI DEM FOR")
                        .gameAction(kiradinAdditionalStrike()));

        add(cards, CardBuilder.create("200785")
                        .name("Kisha Bhimji (G3)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("cel obf pot AUS")
                        .actionModifier(stealthOnNonActionKind(ActionKind.HUNT, -1)));

        add(cards, CardBuilder.create("200786")
                        .name("Kite (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obf pre AUS DEM")
                        .intercept(1));

        add(cards, CardBuilder.create("200787")
                        .name("Klaus Konrecht (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("for pot AUS CEL PRE"));

        add(cards, CardBuilder.create("200788")
                        .name("Klaus van der Veken (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Amsterdam")
                        .disciplines("aus obf tha CEL PRE")
                        .providedGameAction(klausCancelPreyHuntingGround()));

        add(cards, CardBuilder.create("200789")
                        .name("KoKo (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("200790")
                        .name("Konrad Fleischer (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("tha ANI AUS DOM FOR")
                        .combatEffect(CryptCardHelpers.optionalPressEachCombat("200790"))
                        .combatModifier(konradOncePerRoundAggAsNormal()));

        add(cards, CardBuilder.create("200791")
                        .name("Korah (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ani AUS DEM OBF"));

        add(cards, CardBuilder.create("200792")
                        .name("Kostantin, Baro of the Caravan (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel dom ANI CHI FOR")
                        .gameAction(kostantinStealEquipment()));

        add(cards, CardBuilder.create("200793")
                        .name("Krassimir (G2)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec pre POT TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .gameAction(krassimirEscapeBlock()));

        add(cards, CardBuilder.create("200794")
                        .name("Krid (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf"));
    }

    /**
     * Registers part 3 of CryptCardsK (6 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200795")
                        .name("Kurt Densch (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani aus cel OBF POT")
                        .intercept(1)
                        .providedGameAction(kurtUnlockPeekLibrary())
                        .providedGameAction(kurtUnlockScryBottom()));

        add(cards, CardBuilder.create("200796")
                        .name("Kurt Strauss (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus tha DOM"));

        add(cards, CardBuilder.create("201574")
                        .name("Kuy\u00e9n (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Santiago")
                        .disciplines("ANI PRO")
                        .costModifier(allyOrRetainerDiscount("201574",
                                card -> card.hasSubtype("Animal"))));

        add(cards, CardBuilder.create("200797")
                        .name("Kyle Strathcona, Cardinal of Canada (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("for AUS DOM POT PRE")
                        .providedGameAction(kyleUnlockMoveBlood()));

        add(cards, CardBuilder.create("200798")
                        .name("Kyoko Shinsegawa (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom for")
                        .actionModifier(CryptCardHelpers.cannotPerformActionDefinition(
                                StandardGameActions.HUNT, "Kyoko Shinsegawa cannot hunt as normal"))
                        .gameAction(kyokoSpecialHuntAction()));

        add(cards, CardBuilder.create("200799")
                        .name("Kyrylo (G5)")
                        .type("Vampire")
                        .subtype("Kiev")
                        .clan("Blood Brother")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("for SAN")
                        .sterile());
    }

private static final String BLOOD_HUNT_CARD_ID = "100202";

/** Action ID for {@code Kalinda}'s ({@code 200745}) +1 bleed, +1 stealth directed bleed action. */
    public static final String KALINDA_BLEED_ACTION = "200745:bleed_plus_one";

/** Serialized integer counting research counters placed on {@code Kanimana Belghazi} ({@code 200751}). */
    public static final String KANIMANA_RESEARCH_COUNTERS = "kanimanaResearchCounters";

/** Optional serialized card UUID on {@code Kendrick} ({@code 200771}) for deterministic hand-card selection in tests. */
    public static final String KENDRICK_FORCED_CARD = "kendrickForcedCard";

/** Minion boolean attribute recording that {@code Klaus van der Veken} ({@code 200788}) already cancelled one of his prey's hunting grounds this turn. */
    private static final String KLAUS_CANCELLED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("klausCancelledThisTurn");

private static ActionModifier cannotBlockInfernalVampires() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.isInfernal().test(game, actor);
            }
        };
    }

private static List<UUID> findAusHandCards(Game game, UUID playerId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(Disciplines.AUSPEX) != null
                                && !card.get(Disciplines.AUSPEX).isBlank())
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

private static List<UUID> findBloodHuntCards(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        ctrl.hand().stream()
                .filter(c -> BLOOD_HUNT_CARD_ID.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(CardView::id)
                .forEach(result::add);
        ctrl.ashHeap().stream()
                .filter(c -> BLOOD_HUNT_CARD_ID.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(CardView::id)
                .forEach(result::add);
        return result;
    }

private static List<UUID> findBloodHuntTargets(Game game, List<Title> excludedTitles) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> {
                    Title title = v.enumValue(Attributes.TITLE, Title.class, null).value();
                    return title == null || !excludedTitles.contains(title);
                })
                .map(View::id)
                .toList();
    }

private static List<UUID> findCancellablePreyHuntingGrounds(Game game, View klaus) {
        PlayerView ctrl = game.view().player(klaus.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard().map(Card::isHuntingGround).orElse(false))
                .filter(v -> !v.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findHandCardsWithDiscipline(Game game, UUID playerId, String disciplineKey) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(disciplineKey) != null && !card.get(disciplineKey).isBlank())
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

private static List<UUID> findLockedOpponentNonCamarilla(Game game, View karsh) {
        UUID ctrlId = karsh.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> !CardRequirements.hasSect(Sect.CAMARILLA).test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherControlledSabbatVampires(Game game, View kyle) {
        return game.views()
                .filter(v -> {
                    Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return (r == Region.READY || r == Region.TORPOR) && !v.isContested();
                })
                .filter(v -> !v.id().equals(kyle.id()))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasSect(Sect.SABBAT).test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherReadyVampires(Game game, View self) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(self.id()))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findReadyPanders(Game game, UUID excludeId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(excludeId))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Pander").test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findStealableEquipment(Game game, View kostantin) {
        UUID ctrlId = kostantin.controllerId();
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalCard()
                        .map(CryptCardHelpers::isEquipmentCard)
                        .orElse(false))
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.attachedToId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(host -> !host.isContested()
                                && host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .isPresent())
                .map(View::id)
                .toList();
    }

private static boolean isEquipmentOrLocation(View v) {
        return v.optionalCard()
                .map(c -> {
                    String type = c.get(Card.TYPE);
                    return (type != null && type.contains("Equipment")) || c.isLocation();
                })
                .orElse(false);
    }

/**
     * Builds the political action of {@code Kahina the Sorceress} ({@code 200742}): +1 stealth
     * political action calling a referendum to inflict 1 damage on each minion who has any of her
     * controller's corruption counters.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder kahinaCorruptionReferendum() {
        String actionId = "200742:corruption_ref";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kahina the Sorceress: Call Referendum to Inflict 1 Damage on Corrupted Minions (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .political()
                        .baseStealth(1)
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .political(ReferendumDefinition.builder("200742:ref")
                        .resolvePassed((game, ref) -> {
                            ref.action().ifPresent(a -> a.actingMinion().markUsedThisTurn(actionId));
                            UUID callerCtrl = ref.callingPlayerId();
                            game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> CardRequirements.isMinion().test(game, v))
                                    .filter(v -> StandardGameActions.corruptionCounters(v, callerCtrl) >= 1)
                                    .toList()
                                    .forEach(m -> CryptCardHelpers.applyOneDamageToMinion(game, m));
                        })
                        .resolveFailed((game, ref) -> ref.action()
                                .ifPresent(a -> a.actingMinion().markUsedThisTurn(actionId))))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(actionId)));
    }

    private static CostModifier.AlternateCostSource kaliAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                if (context == null || context.game() == null || context.payingPlayer() == null
                        || context.card() == null) {
                    return 0;
                }
                if (context.sourceCardView() != null && context.sourceCardView().isInPlay()) {
                    return 0;
                }
                if (!context.card().isLocation() && !CryptCardHelpers.isEquipmentCard(context.card())) {
                    return 0;
                }
                Game game = context.game();
                PlayerView player = context.payingPlayer();
                UUID sourceCardId = context.sourceCardView() != null ? context.sourceCardView().id() : null;
                boolean hasOtherHandCard = player.hand().stream().anyMatch(c -> !c.id().equals(sourceCardId));
                if (!hasOtherHandCard) {
                    return 0;
                }
                int round = game.view().optionalInteger(Attributes.ROUND, 0);
                boolean hasReadyUnusedKali = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && player.id().equals(v.controllerId())
                                && "201803".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                && v.optionalInteger(Attributes.KALI_DISCOUNT_ROUND, -1) != round);
                return hasReadyUnusedKali ? 1 : 0;
            }
        };
    }

    private static ActionModifier kalilaLocationDirectedStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || !action.isDirected()) {
                    return 0;
                }
                boolean targetsLocationCard = action.targetCard()
                        .flatMap(View::optionalCard)
                        .map(Card::isLocation)
                        .orElse(false);
                boolean targetsLocationViaAttr = action.optionalId(Attributes.TARGET)
                        .filter(game::hasView)
                        .map(game::getView)
                        .flatMap(View::optionalCard)
                        .map(Card::isLocation)
                        .orElse(false);
                boolean stealsOpponentInPlayLocation = action.sourceCard()
                        .filter(src -> src.isInPlay()
                                && !actingMinion.controllerId().equals(src.controllerId())
                                && src.optionalCard().map(Card::isLocation).orElse(false))
                        .isPresent();
                return (targetsLocationCard || targetsLocationViaAttr || stealsOpponentInPlayLocation) ? 1 : 0;
            }
        };
    }

private static ActionModifier kalindaBleedBonus() {
        return CryptCardHelpers.actionDefBleedBonus(KALINDA_BLEED_ACTION, 1, true);
    }

/**
     * Builds the {@code +1} stealth, {@code +1} bleed directed action costing 2 blood of
     * {@code Kalinda} ({@code 200745}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder kalindaBleedPlusOneAction() {
        return GameActionDefinitionBuilder.create(KALINDA_BLEED_ACTION)
                .name("Kalinda: Bleed with +1 Bleed and +1 Stealth (2 Blood)")
                .action(ActionDefinition.builder(KALINDA_BLEED_ACTION)
                        .bleed()
                        .directed(true)
                        .baseStealth(1)
                        .variableBloodCost((game, action) -> 2)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(KALINDA_BLEED_ACTION);
                            StandardGameActions.resolveBleedAction(game, action);
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion()
                                .markUsedThisTurn(KALINDA_BLEED_ACTION)))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(2),
                        (game, subject) -> {
                            if (subject == null
                                    || subject.isUsedThisTurn("bleed_action")
                                    || subject.isUsedThisTurn(KALINDA_BLEED_ACTION)) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            return ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted();
                        }));
    }

/**
     * Builds the {@code +1} stealth research-counter action of {@code Kanimana Belghazi}
     * ({@code 200751}): costs 1 blood to place a research counter on herself.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder kanimanaAddResearchCounterAction() {
        String actionId = "200751:add_research";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kanimana Belghazi: Put a Research Counter on Herself (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .variableBloodCost((game, action) -> 1)
                        .resolveAction((game, action) -> {
                            View kan = action.actingMinion();
                            kan.markUsedThisTurn(actionId);
                            kan.set(KANIMANA_RESEARCH_COUNTERS,
                                    kan.optionalInteger(KANIMANA_RESEARCH_COUNTERS, 0) + 1);
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(actionId)));
    }

/**
     * Builds the turn-phase lock/unlock ability of {@code Karif al Numair} ({@code 200754}): once
     * during controller's turn (even while Karif is in torpor per LSJ 20011022), lock or unlock
     * another ready Black Hand vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder karifLockOrUnlockBlackHand() {
        String actionId = "200754:toggle_black_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Karif al Numair: Lock or Unlock Another Ready Black Hand Vampire")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready Black Hand vampire to lock or unlock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(karif -> otherReadyBlackHandVampires(av.game(), karif.id()))
                                .orElse(List.of()))
                        .build())
                .usable(allOf(isPlayer(), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !otherReadyBlackHandVampires(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(karif -> {
                    UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                    if (game.hasView(targetId)) {
                        View target = game.getView(targetId);
                        boolean wasLocked = target.optionalBoolean(Attributes.LOCKED, false);
                        target.set(Attributes.LOCKED, !wasLocked);
                        if (!wasLocked) {
                            game.view().currentAction().ifPresent(ActionView::enforceBlockRestrictions);
                        }
                    }
                    karif.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the burn-equipment-or-location action of {@code Karmenita Yoryari} ({@code 200756}):
     * Ⓓ action costing 1 blood to burn an equipment or a location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder karmenitaBurnEquipmentOrLocation() {
        String actionId = "200756:burn_equip_loc";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Karmenita Yoryari: Burn an Equipment or Location (1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .burnsLocation()
                        .variableBloodCost((game, action) -> 1)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.targetCard()
                                    .filter(t -> t.isInPlay() && !t.isContested())
                                    .ifPresent(target -> {
                                        target.burn(Region.ASH_HEAP);
                                        game.reconcile();
                                    });
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(CryptCardsK::isEquipmentOrLocation)
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v ->
                                        v.isInPlay() && !v.isContested() && isEquipmentOrLocation(v))));
    }

    private static AttributeEffect karshAdvMergedImperatorTitle() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.TITLE;
            }

            @Override
            public boolean test(View host) {
                return host != null
                        && !host.isContested()
                        && host.optionalBoolean(Attributes.MERGED, false)
                        && host.enumValue(Attributes.SECT, Sect.class).value() == Sect.CAMARILLA;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current.alter(Title.IMPERATOR.name(), "Karsh (ADV) [MERGED] Imperator");
            }
        };
    }

/**
     * Builds the Blood Hunt action of {@code Karsh (ADV)} ({@code 200758}): play a card named
     * {@code Blood Hunt} ({@code 100202}) from controller's hand or ash heap as a prince.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder karshAdvPlayBloodHunt() {
        String actionId = "200758:play_blood_hunt";
        List<Title> excludedTitles = List.of(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE);
        return GameActionDefinitionBuilder.create(actionId)
                .name("Karsh (ADV): Play Blood Hunt from Hand or Ash Heap as a Prince")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target ->
                                action.targetCard()
                                        .filter(c -> BLOOD_HUNT_CARD_ID.equals(
                                                c.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .ifPresent(bhCard -> {
                                            bhCard.moveTo(Region.IN_PLAY);
                                            target.attachView(bhCard);
                                            bhCard.syncProvidedGameActions();
                                            game.reconcile();
                                        }))))
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(c -> BLOOD_HUNT_CARD_ID.equals(
                                c.optionalString(Attributes.CARD_ID).orElse(null)))
                        .ifPresent(bhCard -> {
                            boolean fromHand = bhCard.optionalEnum(Attributes.REGION, Region.class, null)
                                    == Region.HAND;
                            UUID ownerId = bhCard.controllerId();
                            bhCard.moveTo(Region.AS_IS_PLAYED);
                            av.set(Attributes.SOURCE_CARD, bhCard.id());
                            av.set(Attributes.CARD_ID, BLOOD_HUNT_CARD_ID);
                            if (fromHand) {
                                av.set(Attributes.PLAYED_FROM_HAND_CARD, bhCard.id());
                                if (ownerId != null) {
                                    PlayerView ctrl = game.view().player(ownerId);
                                    if (ctrl != null) {
                                        ctrl.reconcile();
                                    }
                                    GameEventHandler.enqueueDrawToHandSize(game, ownerId);
                                }
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.ASH_HEAP)
                        .candidates(av -> findBloodHuntCards(av.game(), av.controllerId()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findBloodHuntTargets(av.game(), excludedTitles))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !findBloodHuntCards(game, actor.controllerId()).isEmpty()
                                && !findBloodHuntTargets(game, excludedTitles).isEmpty()));
    }

private static ReferendumModifier karshAdvVoteBonus() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())) {
                    return 0;
                }
                return referendum.isBloodHunt() ? 3 : 0;
            }
        };
    }

/**
     * Builds the enter-combat directed action of {@code Karsh} ({@code 200757}): enter combat with
     * a locked non-Camarilla vampire controlled by another Methuselah (fizzles if target unlocked
     * before resolution).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder karshEnterCombatLockedNonCamarilla() {
        String actionId = "200757:enter_combat_locked";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Karsh: Enter Combat with a Locked Non-Camarilla Vampire")
                .action(ActionDefinition.builder(actionId)
                        .enterCombat()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View target = action.targetMinion().orElse(null);
                            if (target != null
                                    && !target.isContested()
                                    && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && target.optionalBoolean(Attributes.LOCKED, false)
                                    && !CardRequirements.hasSect(Sect.CAMARILLA).test(game, target)) {
                                StandardGameActions.resolveEnterCombatAction(game, action);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(k -> findLockedOpponentNonCamarilla(av.game(), k))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findLockedOpponentNonCamarilla(game, actor).isEmpty()));
    }

/**
     * Builds the unlock-phase blood-transfer ability of {@code Kassiym Malikhair}
     * ({@code 200760}): move 1 blood from Kassiym to any ready Pander.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder kassiymUnlockMoveBloodToPander() {
        String actionId = "200760:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kassiym Malikhair: Move 1 Blood to Any Ready Pander")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View kassiym = av.provider().orElse(null);
                            if (kassiym == null) {
                                return List.of();
                            }
                            return findReadyPanders(av.game(), kassiym.id());
                        })
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && subject.id().equals(game.view().activePlayerId())
                        && !findReadyPanders(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(kassiym -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || !game.hasView(targetId)
                            || kassiym.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    View target = game.getView(targetId);
                    StandardGameActions.payBlood(kassiym, 1);
                    StandardGameActions.gainBloodCapped(target, 1);
                    kassiym.markUsedThisTurn(actionId);
                }));
    }

private static ActionModifier katarinaOtherReadyPrinceStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID ctrlId = actingMinion.controllerId();
                boolean hasOtherPrince = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.id().equals(actingMinion.id())
                                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE);
                return hasOtherPrince ? 1 : 0;
            }
        };
    }

/**
     * Builds the once-per-turn Auspex cycling ability of {@code Katherine Stoddard}
     * ({@code 200764}): once during your turn while ready, discard a card requiring Auspex
     * {@code [aus]} from hand and draw back up to hand size.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder katherineDiscardAusToDraw() {
        String actionId = "200764:discard_aus_draw";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Katherine Stoddard: Discard [aus] Card from Hand and Draw Back Up")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(k -> findAusHandCards(av.game(), k.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && !provider.isUsedThisTurn(actionId)
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !findAusHandCards(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(katherine -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (cardId == null || !game.hasView(cardId)) {
                        return;
                    }
                    katherine.markUsedThisTurn(actionId);
                    PlayerView ctrl = game.view().player(katherine.controllerId());
                    game.getView(cardId).moveTo(Region.ASH_HEAP);
                    if (ctrl != null) {
                        ctrl.reconcile();
                        GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                    }
                }));
    }

/**
     * Builds the blocker optional press combat effect of {@code Kazimir Savostin} ({@code 200766}):
     * if Kazimir blocks, he gets 1 optional press during the resulting combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder kazimirBlockerPress() {
        return CombatEffectDefinition.builder("200766:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200766:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && minion != null
                                && minion.id().equals(cv.defendingMinionId())
                                && cv.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false))
                        .build());
    }

/**
     * Builds the post-Gangrel-action unlock ability of {@code Keegan} ({@code 201659}): once each
     * turn during the resolve-action ({@link ActionState#POST_ACTION}) step of a successful action
     * performed by Keegan requiring a Gangrel, unlock Keegan.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder keeganUnlockAfterGangrelAction() {
        String actionId = "201659:unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Keegan: Unlock After Successful Gangrel Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || !provider.id().equals(action.actingMinionId())) {
                        return false;
                    }
                    if (action.state() != ActionState.POST_ACTION
                            && game.view().currentWindow() != GameWindow.POST_ACTION) {
                        return false;
                    }
                    if (action.impulsePlayerId().isPresent()
                            && action.impulsePlayerId().filter(subject.id()::equals).isEmpty()) {
                        return false;
                    }
                    if (action.definition().requiredClan()
                            .map("Gangrel"::equalsIgnoreCase)
                            .orElse(false)) {
                        return true;
                    }
                    return action.sourceCard().flatMap(View::optionalCard)
                            .or(() -> action.optionalCardId().map(game.cards()::byId))
                            .filter(c -> !c.isCrypt())
                            .map(c -> {
                                String clanAttr = c.get(Card.CLAN);
                                if (clanAttr == null || clanAttr.isBlank()) {
                                    return false;
                                }
                                for (String part : clanAttr.split("[/,]")) {
                                    if ("Gangrel".equalsIgnoreCase(part.trim())) {
                                        return true;
                                    }
                                }
                                return false;
                            })
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(keegan -> {
                    keegan.set(Attributes.LOCKED, false);
                    keegan.markUsedThisTurn(actionId);
                    game.reconcile();
                }));
    }

private static TriggerDefinitionBuilder kellerThielBleedPunishTrigger() {
        return TriggerDefinitionBuilder.create("200768:bleeder_burns_blood")
                .name("Keller Thiel: Bleeding Minion Burns 1 Blood or Life")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(keller -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            UUID kellerCtrl = keller.optionalId(Attributes.CONTROLLER).orElse(null);
                            PlayerView ctrl = kellerCtrl != null ? game.view().player(kellerCtrl) : null;
                            if (ctrl != null && !ctrl.isOusted()
                                    && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) > 0
                                    && action.actingMinion().isInPlay()
                                    && action.targetPlayerId().filter(kellerCtrl::equals).isPresent()) {
                                CryptCardHelpers.burnOneBloodOrLife(game, action.actingMinion());
                            }
                        }));
    }

private static ActionModifier kemintiriBleedAndStealthVsVentrue() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.id().equals(actingMinion.id())
                        && ActionModifier.controlsInPlayVentrue(game, targetPlayer.id())
                        ? 1
                        : 0;
            }

            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || action.actionKind() != ActionKind.BLEED) {
                    return 0;
                }
                UUID targetPid = action.effectiveTargetPlayerId()
                        .or(() -> Optional.ofNullable(actingMinion.controllerId())
                                .map(game.view()::player)
                                .map(PlayerView::prey)
                                .map(PlayerView::id))
                        .orElse(null);
                return targetPid != null && ActionModifier.controlsInPlayVentrue(game, targetPid) ? 1 : 0;
            }
        };
    }

/**
     * Builds the {@code +1} stealth directed enter-combat action of {@code Kemintiri}
     * ({@code 200769}): enter combat with a ready Ventrue controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder kemintiriEnterCombatVentrueAction() {
        return CryptCardHelpers.enterCombatAction(
                "200769",
                "Kemintiri: Enter Combat with a Ventrue (+1 Stealth)",
                1,
                0,
                (actor, target) -> actor != null
                        && target != null
                        && !actor.controllerId().equals(target.controllerId())
                        && CardRequirements.isVampire().test(actor.game(), target)
                        && CardRequirements.hasClan("Ventrue").test(actor.game(), target));
    }

/**
     * Builds the master-phase hand-peek ability of {@code Kendrick} ({@code 200771}): if ready
     * during controller's master phase, look at 1 random card from prey's hand; if it is a
     * political action card, prey discards it.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder kendrickMasterPeekDiscardPol() {
        String actionId = "200771:master_peek_discard_pol";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kendrick: Look at Random Card in Prey's Hand (Discard if Political Action)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || !subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    return prey != null && !prey.isOusted() && !prey.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(kendrick -> {
                    PlayerView ctrl = game.view().player(kendrick.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    if (prey == null || prey.isOusted() || prey.hand().isEmpty()) {
                        return;
                    }
                    List<CardView> hand = prey.hand();
                    CardView picked = kendrick.optionalId(KENDRICK_FORCED_CARD)
                            .flatMap(fid -> hand.stream().filter(c -> fid.equals(c.id())).findFirst())
                            .orElseGet(() -> hand.get(ThreadLocalRandom.current().nextInt(hand.size())));
                    kendrick.set(KENDRICK_FORCED_CARD, (UUID) null);
                    kendrick.markUsedThisTurn(actionId);
                    boolean isPolitical = picked.optionalCard()
                            .map(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)))
                            .orElse(false);
                    if (isPolitical) {
                        prey.discardCard(picked);
                    } else {
                        picked.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                    }
                }));
    }

private static ActionModifier kestrelleNoSabbatDirectedStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || !action.isDirected()) {
                    return 0;
                }
                java.util.Set<UUID> targets = new java.util.LinkedHashSet<>();
                action.targetPlayerId().ifPresent(targets::add);
                action.effectiveTargetPlayerId().ifPresent(targets::add);
                String targetPlayersCsv = action.optionalString(Attributes.TARGET_PLAYERS).orElse("");
                if (!targetPlayersCsv.isBlank()) {
                    for (String token : targetPlayersCsv.split(",")) {
                        String trimmed = token.trim();
                        if (!trimmed.isEmpty()) {
                            try {
                                targets.add(UUID.fromString(trimmed));
                            } catch (IllegalArgumentException ignored) {
                                // ignore malformed UUIDs
                            }
                        }
                    }
                }
                for (String key : List.of(Attributes.TARGET_MINION, Attributes.TARGET_CARD, Attributes.TARGET)) {
                    action.optionalId(key)
                            .filter(game::hasView)
                            .map(game::getView)
                            .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                            .ifPresent(targets::add);
                }
                if (targets.isEmpty()) {
                    UUID fallback = ActionModifier.resolveDirectedTargetPlayerId(action);
                    if (fallback != null) {
                        targets.add(fallback);
                    }
                }
                UUID actingPlayerId = action.actingPlayerId();
                return targets.stream()
                        .filter(pid -> !pid.equals(actingPlayerId))
                        .anyMatch(pid -> !ActionModifier.controlsReadySabbatVampire(game, pid)) ? 1 : 0;
            }
        };
    }

private static CombatModifier kevinJacksonVsBrujahStrength() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                if (opponent == null) {
                    return 0;
                }
                if (source.id().equals(minion.id())
                        && CardRequirements.isVampire().test(game, opponent)
                        && CardRequirements.hasClan("Brujah").test(game, opponent)) {
                    return 1;
                }
                if (source.id().equals(opponent.id())
                        && CardRequirements.isVampire().test(game, minion)
                        && CardRequirements.hasClan("Brujah").test(game, minion)) {
                    return 1;
                }
                return 0;
            }
        };
    }

/**
     * Builds the master-phase pool-gain ability of {@code Khalid} ({@code 200776}): spend a master
     * phase action and discard a card requiring Obfuscate {@code [obf]} from hand to gain 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder khalidMasterDiscardObfForPool() {
        return GameActionDefinitionBuilder.create("200776:master_discard_obf_pool")
                .name("Khalid: Master Phase Action + Discard [obf] Card to Gain 1 Pool")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(k -> findHandCardsWithDiscipline(av.game(), k.controllerId(), Disciplines.OBFUSCATE))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.MASTER
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null
                            && ctrl.masterActions() >= 1
                            && !findHandCardsWithDiscipline(game, ctrl.id(), Disciplines.OBFUSCATE).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(khalid -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .ifPresent(cardId -> {
                            PlayerView ctrl = game.view().player(khalid.controllerId());
                            if (ctrl == null || ctrl.masterActions() < 1) {
                                return;
                            }
                            ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                            game.getView(cardId).moveTo(Region.ASH_HEAP);
                            ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                            ctrl.reconcile();
                        })));
    }

/**
     * Builds the reflex cancel ability of {@code Khalu} ({@code 200779}): burn 5 blood to cancel a
     * minion card played by controller's predator or prey as it is played (no cost is paid).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder khaluCancelPredPreyCard() {
        return GameActionDefinitionBuilder.create("200779:cancel_pred_prey_card")
                .name("Khalu: Burn 5 Blood to Cancel Minion Card Played by Predator or Prey")
                .use()
                .reflex()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 5
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)) {
                        return false;
                    }
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    if (pending == null || ctrl == null) {
                        return false;
                    }
                    UUID pendingCtrlId = pending.controllerId();
                    boolean byPredOrPrey = pendingCtrlId != null
                            && ((ctrl.predator() != null && pendingCtrlId.equals(ctrl.predator().id()))
                                    || (ctrl.prey() != null && pendingCtrlId.equals(ctrl.prey().id())));
                    if (!byPredOrPrey) {
                        return false;
                    }
                    GameActionType type = pending.definition().type();
                    boolean isMinionCardType = type == GameActionType.ACTION
                            || type == GameActionType.MODIFIER
                            || type == GameActionType.REACTION
                            || type == GameActionType.COMBAT;
                    if (!isMinionCardType) {
                        return false;
                    }
                    View playedCard = pending.optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .or(() -> pending.provider()
                                    .filter(p -> p.optionalEnum(Attributes.REGION, Region.class, null)
                                            == Region.AS_IS_PLAYED))
                            .orElse(null);
                    return playedCard != null
                            && playedCard.optionalCard()
                                    .map(c -> !c.isCrypt()
                                            && !"Master".equalsIgnoreCase(c.get(Card.TYPE))
                                            && !"Event".equalsIgnoreCase(c.get(Card.TYPE)))
                                    .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(khalu -> {
                    if (khalu.optionalInteger(Attributes.BLOOD, 0) >= 5) {
                        StandardGameActions.payBlood(khalu, 5);
                        av.cancelParent();
                    }
                }));
    }

private static ReferendumModifier khaytallForbidCorruptedAgainst() {
        return new ReferendumModifier() {
            @Override
            public boolean isMinionForbiddenFromVotingAgainst(
                    Game game, ReferendumView referendum, View source, View minion) {
                return referendum.callingMinionId().filter(source.id()::equals).isPresent()
                        && CardRequirements.isVampire().test(game, minion)
                        && StandardGameActions.totalCorruptionCounters(minion) > 0;
            }
        };
    }

/**
     * Builds the hunting-ground cancellation ability of {@code Klaus van der Veken}
     * ({@code 200788}): during prey's unlock phase, cancel the effects of one of prey's hunting
     * grounds for that unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder klausCancelPreyHuntingGround() {
        return GameActionDefinitionBuilder.create("200788:cancel_prey_hunting_ground")
                .name("Klaus van der Veken: Cancel One of Your Prey's Hunting Grounds")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> av.provider()
                                .map(klaus -> findCancellablePreyHuntingGrounds(av.game(), klaus))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() == GameWindow.PAY_COST) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                    if (prey == null || prey.isOusted() || !prey.id().equals(activeId)) {
                        return false;
                    }
                    if (provider.optionalBoolean(KLAUS_CANCELLED_THIS_TURN, false)) {
                        return false;
                    }
                    return !findCancellablePreyHuntingGrounds(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(klaus -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(hg -> {
                            hg.set(Attributes.HUNTING_GROUND_CANCELLED, true);
                            hg.set(Attributes.HUNTING_GROUND_USED, 1);
                            klaus.set(KLAUS_CANCELLED_THIS_TURN, true);
                        })));
    }

/**
     * Builds the {@code +1} stealth directed action of {@code Kostantin, Baro of the Caravan}
     * ({@code 200792}): steal an equipment from a minion controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder kostantinStealEquipment() {
        String actionId = "200792:steal_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kostantin: Steal an Equipment (+1 Stealth D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View kostantin = action.actingMinion();
                            kostantin.markUsedThisTurn(actionId);
                            View equip = action.targetCard().orElse(null);
                            if (equip == null || !equip.isInPlay() || equip.isContested()) {
                                return;
                            }
                            LibraryCardSupport.transferEquipmentOrRetainer(game, equip, kostantin);
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> av.subject()
                                .map(k -> findStealableEquipment(av.game(), k))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && !findStealableEquipment(game, subject).isEmpty()));
    }

/**
     * Builds the once-per-turn block-escape ability of {@code Krassimir} ({@code 200793}):
     * if Krassimir is blocked, he can unlock and end the action before block resolution.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder krassimirEscapeBlock() {
        String actionId = "200793:escape_block";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Krassimir: Unlock and End Blocked Action")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested() || subject.isUsedThisTurn(actionId)
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null || !subject.id().equals(act.actingMinionId())
                                    || act.blockingMinionId().isEmpty()) {
                                return false;
                            }
                            return act.state() == ActionState.ACTION_BLOCKED
                                    && act.impulsePlayerId()
                                            .filter(p -> p.equals(subject.controllerId()))
                                            .isPresent();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(krassimir -> {
                    ActionView act = game.view().mandatoryCurrentAction();
                    krassimir.set(Attributes.LOCKED, false);
                    krassimir.markUsedThisTurn(actionId);
                    // Per [RTR 20180719] [ANK 20200207], action ends immediately with no post-action
                    // modifiers/reactions (while NRA is still recorded per [LSJ 20011202-2]).
                    act.set(Attributes.POST_ACTION_DONE, true);
                    act.failFromEffect();
                }));
    }

    private static GameActionDefinitionBuilder kurtUnlockPeekLibrary() {
        String actionId = "200795:unlock_peek_library";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kurt Densch: Look at Top Card of Library")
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
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(kurt -> {
                    PlayerView ctrl = game.view().player(kurt.controllerId());
                    if (ctrl == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    CardView top = ctrl.library().getFirst();
                    top.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                    kurt.set(Attributes.KURT_DENSCH_PEEKED_CARD, top.id());
                    kurt.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the unlock-phase library-bottoming ability of {@code Kurt Densch} ({@code 200795}):
     * during your unlock phase, burn 1 blood to move the top card of your library to the bottom.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder kurtUnlockScryBottom() {
        String actionId = "200795:unlock_bottom_library";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kurt Densch: Burn 1 Blood to Move Top Card of Library to Bottom")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(kurt -> {
                    PlayerView ctrl = game.view().player(kurt.controllerId());
                    if (ctrl == null || kurt.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    List<CardView> lib = ctrl.library();
                    if (lib.isEmpty()) {
                        return;
                    }
                    StandardGameActions.payBlood(kurt, 1);
                    kurt.markUsedThisTurn(actionId);
                    if (lib.size() > 1) {
                        CardView top = lib.getFirst();
                        for (int i = 1; i < lib.size(); i++) {
                            lib.get(i).set(Attributes.INDEX, i - 1);
                        }
                        top.set(Attributes.INDEX, lib.size() - 1);
                        ctrl.reconcile();
                    }
                }));
    }

/**
     * Builds the unlock-phase ability of {@code Kyle Strathcona, Cardinal of Canada}
     * ({@code 200797}): during controller's unlock phase, move 1 blood from Kyle to any other
     * controlled Sabbat vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder kyleUnlockMoveBlood() {
        String actionId = "200797:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kyle Strathcona: Move 1 Blood to Another Controlled Sabbat Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.provider()
                                .map(kyle -> findOtherControlledSabbatVampires(av.game(), kyle))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && !findOtherControlledSabbatVampires(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(kyle -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (kyle.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(kyle, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            kyle.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the special hunt directed action of {@code Kyoko Shinsegawa} ({@code 200798}): steal
     * blood (affected by hunt value) from another ready vampire as a +1 stealth directed hunt
     * action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder kyokoSpecialHuntAction() {
        String actionId = "200798:special_hunt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kyoko Shinsegawa: Special Hunt — Steal Blood from Another Ready Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .hunt()
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View kyoko = action.actingMinion();
                            kyoko.markUsedThisTurn(actionId);
                            int gained = 0;
                            View target = action.targetMinion().orElse(null);
                            if (target != null
                                    && !target.isContested()
                                    && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                int huntVal = Math.max(0, action.huntAmount());
                                int stolen = Math.min(huntVal, target.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    StandardGameActions.payBlood(target, stolen);
                                    gained = StandardGameActions.gainBloodCapped(kyoko, stolen);
                                    if (gained > 0) {
                                        game.view().fireTriggersNow(
                                                net.vekn.vtes.triggers.TriggerContext.huntBloodGained(
                                                        kyoko.id(), action.id(), gained));
                                    }
                                }
                            }
                            game.view().fireTriggersNow(
                                    net.vekn.vtes.triggers.TriggerContext.huntResolved(
                                            kyoko.id(), action.id(), gained));
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(k -> findOtherReadyVampires(av.game(), k))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && !findOtherReadyVampires(game, actor).isEmpty()))
                .mandatory((game, actor) -> actor != null && actor.optionalInteger(Attributes.BLOOD, 0) <= 0);
    }

private static ActionModifier mergedFlatIntercept(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id()) && blocker.optionalBoolean(Attributes.MERGED, false)
                        ? delta
                        : 0;
            }
        };
    }

private static List<UUID> otherReadyBlackHandVampires(Game game, UUID selfId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(selfId))
                .filter(v -> isVampire().test(game, v) && isBlackHand().test(game, v))
                .map(View::id)
                .toList();
    }

    private static GameActionDefinitionBuilder kaiSimmonsStealReferendum() {
        String actionId = "200743:steal_referendum";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kai Simmons: Call Referendum to Steal Kai (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .political()
                        .baseStealth(1)
                        .requiredSect(Sect.SABBAT)
                        .requiresTitled(true)
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .political(ReferendumDefinition.builder("200743:ref")
                        .resolvePassed((game, ref) -> {
                            ref.action().ifPresent(a -> a.actingMinion().markUsedThisTurn(actionId));
                            ref.action()
                                    .flatMap(a -> a.optionalId(Attributes.PROVIDER)
                                            .or(() -> a.optionalId(Attributes.SOURCE_CARD)))
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(kai -> kai.isInPlay() && !kai.isContested())
                                    .ifPresent(kai -> {
                                        UUID prevCtrlId = kai.controllerId();
                                        UUID newCtrlId = ref.callingPlayerId();
                                        if (newCtrlId != null && !newCtrlId.equals(prevCtrlId)) {
                                            kai.set(Attributes.CONTROLLER, newCtrlId);
                                            PlayerView prevCtrl = prevCtrlId != null ? game.view().player(prevCtrlId) : null;
                                            PlayerView newCtrl = game.view().player(newCtrlId);
                                            if (prevCtrl != null) {
                                                prevCtrl.reconcile();
                                            }
                                            if (newCtrl != null) {
                                                newCtrl.reconcile();
                                            }
                                            game.reconcile();
                                        }
                                    });
                        }))
                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT), CardRequirements.isTitled()))
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && !subject.id().equals(provider.id())
                        && !provider.controllerId().equals(subject.controllerId())
                        && !subject.isUsedThisTurn(actionId));
    }

    private static ActionModifier kamiriYoungerBlockerCost() {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                if (actor == null || blocker == null || !source.id().equals(actor.id())) {
                    return 0;
                }
                if (!CardRequirements.isVampire().test(game, blocker)) {
                    return 0;
                }
                return blocker.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value()
                        ? 1
                        : 0;
            }
        };
    }

    private static GameActionDefinitionBuilder kamiriAdvInflictUnpreventableDamage() {
        String actionId = "200750:inflict_2_unpreventable";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kamiri wa Itherero (ADV): Inflict 2 Unpreventable Damage on a Minion")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.targetMinion()
                                    .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !t.isContested())
                                    .ifPresent(target -> {
                                        CryptCardHelpers.applyOneDamageToMinion(game, target);
                                        if (target.isInPlay()) {
                                            CryptCardHelpers.applyOneDamageToMinion(game, target);
                                        }
                                    });
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && CardRequirements.isMinion().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && CardRequirements.isMinion().test(game, v))));
    }

    private static GameActionDefinitionBuilder kamiriAdvMergedLaibonStealth() {
        String actionId = "200750:laibon_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kamiri wa Itherero (ADV) [MERGED]: Burn 1 Blood for Acting Laibon +1 Stealth")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.optionalBoolean(Attributes.MERGED, false)
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedInAction(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.outcome().isPresent()
                            || action.impulsePlayerId().filter(subject.id()::equals).isEmpty()
                            || action.state() == ActionState.ACTION_BLOCKED
                            || action.state() == ActionState.RESOLVING
                            || action.state() == ActionState.IN_COMBAT
                            || action.state() == ActionState.POST_BLOCK
                            || action.state() == ActionState.POST_ACTION
                            || action.state() == ActionState.REFERENDUM) {
                        return false;
                    }
                    return hasSect(Sect.LAIBON).test(game, action.actingMinion());
                })
                .evaluate((game, av) -> av.provider().ifPresent(kamiri ->
                        game.view().currentAction().ifPresent(action -> {
                            if (kamiri.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(kamiri, 1);
                            kamiri.markUsedInAction(actionId);
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                        })));
    }

    private static final String KASIM_DISCARD_POL_ACTION = "201598:discard_pol_strength";

    private static CombatModifier kasimBayarCombatStrengthBonus() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                return source.id().equals(minion.id()) && source.isUsedInCombat(KASIM_DISCARD_POL_ACTION) ? 2 : 0;
            }
        };
    }

    private static GameActionDefinitionBuilder kasimBayarBeforeRangeDiscardPol() {
        return GameActionDefinitionBuilder.create(KASIM_DISCARD_POL_ACTION)
                .name("Kasim Bayar: Discard Political Action Before Range for +2 Strength")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedInCombat(KASIM_DISCARD_POL_ACTION)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || combat.step() != CombatStep.BEFORE_RANGE
                            || !combat.isCombatant(provider.id())
                            || combat.impulsePlayerId().filter(subject.id()::equals).isEmpty()) {
                        return false;
                    }
                    return hasMatchingHandCard(game, subject.id(),
                            c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)));
                })
                .argument(matchingHandCardArgument(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE))))
                .evaluate((game, av) -> av.provider().ifPresent(kasim -> {
                    PlayerView ctrl = game.view().player(kasim.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(card -> {
                                if (ctrl != null && card instanceof CardView cv) {
                                    ctrl.discardCard(cv);
                                } else {
                                    card.moveTo(Region.ASH_HEAP);
                                }
                                kasim.markUsedInCombat(KASIM_DISCARD_POL_ACTION);
                            });
                }));
    }

    private static GameActionDefinitionBuilder keithMoodyPreyBurnEdge() {
        String actionId = "200767:prey_burn_edge";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Keith Moody: Burn the Edge to Burn 1 Blood from Keith")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    UUID ctrlId = provider.controllerId();
                    if (ctrlId == null || !ctrlId.equals(game.view().activePlayerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(ctrlId);
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    return prey != null
                            && !prey.isOusted()
                            && prey.id().equals(subject.id())
                            && game.view().hasEdge(subject.id());
                })
                .evaluate((game, av) -> av.provider().ifPresent(keith -> {
                    UUID playerId = av.subject().map(View::id).orElse(null);
                    if (playerId == null || !game.view().hasEdge(playerId)
                            || keith.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    game.view().clearEdge();
                    StandardGameActions.payBlood(keith, 1);
                }));
    }

    private static GameActionDefinitionBuilder kiradinAdditionalStrike() {
        String actionId = "200784:additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kiradin: Burn 1 Blood for 1 Additional Strike (Limited)")
                .combat(CombatEffectDefinition.builder("200784:add_strike_eff")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                            if (combat.canGainLimitedAdditionalStrike(s)) {
                                combat.addLimitedAdditionalStrike(s);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        isCombatant(),
                        hasCombatImpulse(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombatRound(actionId)
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentCombat()
                                        .filter(c -> c.canGainLimitedAdditionalStrike(subject.id()))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(kiradin -> {
                    StandardGameActions.payBlood(kiradin, 1);
                    kiradin.markUsedInCombatRound(actionId);
                }));
    }

    private static CombatModifier konradOncePerRoundAggAsNormal() {
        String key = "200790:agg_as_normal";
        return new CombatModifier() {
            @Override
            public int aggravatedConvertedToNormal(
                    Game game, CombatView combat, View source, View target, int remainingAgg) {
                if (!source.id().equals(target.id()) || remainingAgg <= 0 || source.isUsedInCombatRound(key)) {
                    return 0;
                }
                source.markUsedInCombatRound(key);
                return 1;
            }
        };
    }

    private static ActionModifier stealthOnNonActionKind(ActionKind excludedKind, int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) && action.actionKind() != excludedKind ? delta : 0;
            }
        };
    }
}
