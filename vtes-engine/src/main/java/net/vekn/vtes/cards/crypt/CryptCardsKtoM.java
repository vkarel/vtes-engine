package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireWave10CFactories;
import net.vekn.vtes.effects.VampireWave10DFactories;
import net.vekn.vtes.effects.VampireWave10FFactories;
import net.vekn.vtes.effects.VampireWave10GFactories;
import net.vekn.vtes.effects.VampireWave10HFactories;
import net.vekn.vtes.effects.VampireWave10IFactories;
import net.vekn.vtes.effects.VampireWave11EFactories;
import net.vekn.vtes.effects.VampireWave11GFactories;
import net.vekn.vtes.effects.VampireWave12AFactories;
import net.vekn.vtes.effects.VampireWave12CFactories;
import net.vekn.vtes.effects.VampireWave12DFactories;
import net.vekn.vtes.effects.VampireWave12EFactories;
import net.vekn.vtes.effects.VampireWave13DFactories;
import net.vekn.vtes.effects.VampireWave13EFactories;
import net.vekn.vtes.effects.VampireWave13CFactories;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave8CFactories;
import net.vekn.vtes.effects.VampireWave8DFactories;
import net.vekn.vtes.effects.VampireWave8EFactories;
import net.vekn.vtes.effects.VampireWave9CFactories;
import net.vekn.vtes.effects.VampireWave9DFactories;
import net.vekn.vtes.effects.VampireWave9EFactories;
import net.vekn.vtes.effects.VampireWave9FFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActivePoliticalReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.*;

/**
 * Crypt cards (Vampires & Imbued) sorted K–M (ignoring leading "The ").
 */
public final class CryptCardsKtoM {

    private CryptCardsKtoM() {
    }

    /**
     * Registers part 1 of CryptCardsKtoM (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        // Kabede Maru (200741): +1 intercept during political actions
                add(cards, CardBuilder.create("200741")
                        .name("Kabede Maru (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("abo pot AUS CEL OBF QUI")
                        .actionModifier(CryptInterceptModifiers.interceptOnActionKind(ActionKind.POLITICAL, 1)));

        // Kahina the Sorceress (200742): +1 stealth political action inflicting 1 damage on corrupted minions
                add(cards, CardBuilder.create("200742")
                        .name("Kahina the Sorceress (G3)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("nec pre AUS DOM OBF SER")
                        .gameAction(VampireWave10CFactories.kahinaCorruptionReferendum()));

        add(cards, CardBuilder.create("200743")
                        .name("Kai Simmons (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel"));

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
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null || action.actionKind() != ActionKind.BLEED
                                            || !Optional.of(subject.id()).equals(action.targetPlayerId())
                                            || action.bleedAmount() <= 0
                                            || action.outcome().isPresent()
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
                                            c -> Disciplines.ALL.stream().anyMatch(d -> c.get(d) != null));
                                })
                                .argument(matchingHandCardArgument(c -> Disciplines.ALL.stream().anyMatch(d -> c.get(d) != null)))
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(kaiser ->
                                        game.view().currentAction().ifPresent(action -> {
                                            actionView.optionalId(Attributes.TARGET_CARD)
                                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                    .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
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
                        .providedGameAction(GameActionDefinitionBuilder.create("201803:reduce_cost")
                                .name("Kali: Discard Random Card to Reduce Location/Equipment Pool Cost by 1")
                                .use()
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
                                    if (sourceCardId == null) {
                                        return false;
                                    }
                                    boolean isLocationOrEquipment = game.views()
                                            .filter(v -> sourceCardId.equals(v.id()))
                                            .findFirst()
                                            .flatMap(View::optionalCard)
                                            .map(c -> c.isLocation() || "Equipment".equals(c.get(Card.TYPE)))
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
                                    UUID sourceCardId = CardCostCalculator.findActivePayCostView(game)
                                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                                            .orElse(null);
                                    List<CardView> candidates = game.view().player(playerId).hand().stream()
                                            .filter(c -> !c.id().equals(sourceCardId))
                                            .toList();
                                    if (candidates.isEmpty()) {
                                        return;
                                    }
                                    CardView chosen = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
                                    chosen.moveTo(Region.ASH_HEAP);
                                    kali.set(Attributes.KALI_DISCOUNT_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                    CardCostCalculator.reduceRemainingCost(game, 0, 1);
                                }))));

        // Kalila (200744): +1 stealth during actions directed at a location via VampireSpecialRules
                add(cards, CardBuilder.create("200744")
                        .name("Kalila (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf")
                        .actionModifier(CryptBleedStealthModifiers.kalilaLocationDirectedStealth()));

        // Kalinda (200745): +1 bleed delta in VampireActionRules
                add(cards, CardBuilder.create("200745")
                        .name("Kalinda (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("tha CEL OBF")
                        .bloodCursed()
                        .gameAction(VampireWave11EFactories.kalindaBleedPlusOneAction())
                        .actionModifier(CryptBleedStealthModifiers.kalindaBleedBonus()));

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
                                        && game.view().hasEdge(subject.id()))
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
                        .strength(2));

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

        add(cards, CardBuilder.create("200750")
                        .name("Kamiri wa Itherero (G4 ADV)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pot qui ABO ANI FOR OBF")
                        .advanced());

        add(cards, CardBuilder.create("200749")
                        .name("Kamiri wa Itherero (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pot qui ABO ANI FOR OBF"));

        // Kanimana Belghazi (200751): +X hand size while ready in VampireLifecycleRules
                add(cards, CardBuilder.create("200751")
                        .name("Kanimana Belghazi (G2)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pro AUS DOM NEC")
                        .scarce()
                        .gameAction(VampireWave11EFactories.kanimanaAddResearchCounterAction())
                        .attributeEffect(CryptCardHelpers.controllerCounterHandSizeEffect(
                                VampireWave11EFactories.KANIMANA_RESEARCH_COUNTERS, false, "Kanimana Belghazi")));

        add(cards, CardBuilder.create("200752")
                        .name("Kanya Akhtar (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel")
                        .bloodCursed());

        // Karen Suadela (200753): +1 stealth on undirected actions via VampireSpecialRules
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
                        .actionModifier(CryptBleedStealthModifiers.stealthOnUndirected(1)));

        // Karif al Numair (200754): during your turn (even in torpor), lock or unlock another ready Black Hand vampire; Black Hand; +1 bleed; +1 strength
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
                        .providedGameAction(VampireWave13EFactories.karifLockOrUnlockBlackHand()));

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
                        .intercept(1));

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
                        .gameAction(VampireWave8CFactories.karmenitaBurnEquipmentOrLocation()));

        // Karsh (ADV) (200758): play Blood Hunt from hand/ash heap as prince; +3 votes in blood hunts; cannot block infernal; MERGED Imperator (3 votes) +1 intercept
                add(cards, CardBuilder.create("200758")
                        .name("Karsh (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ANI CEL FOR POT PRO")
                        .advanced()
                        .actionModifier(CryptActionModifiers.cannotBlockInfernalVampires())
                        .actionModifier(CryptInterceptModifiers.mergedFlatIntercept(1))
                        .referendumModifier(CryptReferendumModifiers.karshAdvVoteBonus())
                        .gameAction(VampireWave10IFactories.karshAdvPlayBloodHunt()));

        // Karsh (200757): D enter combat with locked opponent non-Camarilla vampire; once/round burn 1 blood to treat agg as normal
                add(cards, CardBuilder.create("200757")
                        .name("Karsh (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ANI CEL FOR POT PRO")
                        .gameAction(VampireWave10GFactories.karshEnterCombatLockedNonCamarilla())
                        .providedGameAction(VampireWave10GFactories.roundTreatAggravatedAsNormal(
                                "200757:agg_as_normal",
                                "Karsh: Burn 1 Blood to Treat Aggravated Damage as Normal This Round")));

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
                        .bleed(2));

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
                        .providedGameAction(VampireWave11EFactories.kassiymUnlockMoveBloodToPander()));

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

        // Katarina Kornfeld (200762): +1 stealth if controller controls another ready prince via VampireSpecialRules
                add(cards, CardBuilder.create("200762")
                        .name("Katarina Kornfeld (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani DOM FOR PRE")
                        .actionModifier(CryptBleedStealthModifiers.katarinaOtherReadyPrinceStealth()));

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
                                        isReady(),
                                        canPayBlood(1),
                                        hasActivePoliticalReferendum(),
                                        inReferendumState(ReferendumState.POLLING),
                                        (game, subject) -> game.view().currentReferendum()
                                                .map(ref -> !ref.hasUsedPollingAbility(subject.id(), "200763:force_abstain")
                                                        && game.views()
                                                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                        && isVampire().test(game, v))
                                                                .filter(v -> game.view().currentAction()
                                                                        .map(ActionView::actingMinionId)
                                                                        .map(actingId -> !actingId.equals(v.id()))
                                                                        .orElse(true))
                                                                .anyMatch(v -> !ref.isForcedToAbstain(v.id())
                                                                        && !ref.hasVampireVoted(v.id())))
                                                .orElse(false)))
                                .argument(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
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
                                                    .filter(target -> target.optionalEnum(Attributes.REGION, Region.class, null)
                                                                    == Region.READY
                                                            && isVampire().test(av.game(), target)
                                                            && !target.id().equals(actingMinionId)
                                                            && !ref.isForcedToAbstain(target.id())
                                                            && !ref.hasVampireVoted(target.id()))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .evaluate((game, av) -> {
                                    StandardGameActions.paySubjectBlood(av, 1);
                                    UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                    UUID katelineId = av.subjectId().orElseThrow();
                                    game.view().currentReferendum().ifPresent(ref -> {
                                        ref.forceAbstain(targetId, "Kateline Nadasdy");
                                        ref.markPollingAbilityUsed(katelineId, "200763:force_abstain");
                                    });
                                })));

        // Katherine Stoddard (200764): once/turn discard [aus] card from hand and draw back up
                add(cards, CardBuilder.create("200764")
                        .name("Katherine Stoddard (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for")
                        .blackHand()
                        .providedGameAction(VampireWave10CFactories.katherineDiscardAusToDraw()));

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

        add(cards, CardBuilder.create("201552")
                        .name("Kathy Glens (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel tha PRE"));

        add(cards, CardBuilder.create("200765")
                        .name("Kay Polerno (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec pro"));

        // Kazimir Savostin (200766): if Kazimir blocks, 1 optional press in resulting combat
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
                        .combatEffect(VampireWave10CFactories.kazimirBlockerPress()));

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
                        .providedGameAction(VampireWave8EFactories.keeganUnlockAfterGangrelAction()));

        add(cards, CardBuilder.create("200767")
                        .name("Keith Moody (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("DOM"));

        // Keller Thiel (200768): bleeding minion burns 1 blood/life
                add(cards, CardBuilder.create("200768")
                        .name("Keller Thiel (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dem")
                        .trigger(CryptActionTriggers.kellerThielBleedPunishTrigger()));

        // Kemintiri (ADV) (200770): Red List, +1 stealth; [MERGED] 3 votes titled & meets Camarilla/Ventrue/Justicar requirements (CardRequirements)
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
                        .referendumModifier(CryptReferendumModifiers.mergedVoteBonus(3, false)));

        // Kemintiri (200769): +1 bleed & +1 stealth vs controller of a Ventrue (VampireActionRules)
                add(cards, CardBuilder.create("200769")
                        .name("Kemintiri (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom OBF PRE SER THA")
                        .gameAction(VampireWave11EFactories.kemintiriEnterCombatVentrueAction())
                        .providedGameAction(VampireAbilityFactories.othersCanEnterCombatAction(
                                "200769", "Kemintiri", "Ventrue"))
                        .actionModifier(CryptBleedStealthModifiers.kemintiriBleedAndStealthVsVentrue()));

        add(cards, CardBuilder.create("200771")
                        .name("Kendrick (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("aus obf ANI POT")
                        .providedGameAction(VampireWave11EFactories.kendrickMasterPeekDiscardPol()));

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

        // Kestrelle Hayes (200775): +1 stealth vs Methuselah without ready Sabbat via VampireSpecialRules
                add(cards, CardBuilder.create("200775")
                        .name("Kestrelle Hayes (G5)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for obt AUS")
                        .blackHand()
                        .actionModifier(CryptBleedStealthModifiers.kestrelleNoSabbatDirectedStealth()));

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
                        .combatModifier(CryptCombatEffects.kevinJacksonVsBrujahStrength()));

        add(cards, CardBuilder.create("201599")
                        .name("Khadija Al-Kindi (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("CEL OBF THA"));

        // Khalid (200776): master phase spend master action + discard [obf] card from hand for +1 pool
                add(cards, CardBuilder.create("200776")
                        .name("Khalid (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("tha ANI AUS OBF POT")
                        .providedGameAction(VampireWave10FFactories.khalidMasterDiscardObfForPool()));

        add(cards, CardBuilder.create("200777")
                        .name("Khalil Anvari (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre ser"));

        // Khalil Ravana (200778): +1 stealth during diablerie actions (VampireActionRules)
                add(cards, CardBuilder.create("200778")
                        .name("Khalil Ravana (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani for pre CHI")
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.DIABLERIE, 1)));

        // Khalu (200779): burn 5 blood reflex to cancel a minion card played by predator or prey (no cost paid)
                add(cards, CardBuilder.create("200779")
                        .name("Khalu (G3)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .disciplines("ani pro AUS CEL POT")
                        .providedGameAction(VampireWave10IFactories.khaluCancelPredPreyCard()));

        // Khay'tall, Snake of Eden (200780): +1 stealth on political actions (VampireActionRules); corrupted vampires cannot vote/ballot against his referendums
                add(cards, CardBuilder.create("200780")
                        .name("Khay'tall, Snake of Eden (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus DOM OBF PRE SER")
                        .referendumModifier(CryptReferendumModifiers.khaytallForbidCorruptedAgainst())
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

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
                                        && readyMinionCount(p.predator()) > readyMinionCount(p))));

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
                        .disciplines("abo ani FOR"));

        add(cards, CardBuilder.create("200784")
                        .name("Kiradin (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pot CHI DEM FOR"));
    }

    /**
     * Registers part 2 of CryptCardsKtoM (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        // Kisha Bhimji (200785): -1 stealth on non-hunt actions (via VampireSpecialRules)
                add(cards, CardBuilder.create("200785")
                        .name("Kisha Bhimji (G3)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("cel obf pot AUS")
                        .actionModifier(CryptBleedStealthModifiers.stealthOnNonActionKind(ActionKind.HUNT, -1)));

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

        // Klaus van der Veken (200788): cancel the effects of one of your prey's hunting grounds during prey's unlock phase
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
                        .providedGameAction(VampireWave11GFactories.klausCancelPreyHuntingGround()));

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
                        .disciplines("tha ANI AUS DOM FOR"));

        add(cards, CardBuilder.create("200791")
                        .name("Korah (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ani AUS DEM OBF"));

        // Kostantin, Baro of the Caravan (200792): +1 stealth D action to steal an equipment
                add(cards, CardBuilder.create("200792")
                        .name("Kostantin, Baro of the Caravan (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel dom ANI CHI FOR")
                        .providedGameAction(VampireWave12AFactories.kostantinStealEquipment()));

        // Krassimir (200793): once/turn unlock & end blocked action; cannot use [cel] cards (VampireLifecycleRules)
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
                        .providedGameAction(VampireWave12DFactories.krassimirEscapeBlock()));

        add(cards, CardBuilder.create("200794")
                        .name("Krid (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf"));

        // Kurt Densch (200795): unlock phase burn 1 blood to move top card of library to bottom; +1 intercept
                add(cards, CardBuilder.create("200795")
                        .name("Kurt Densch (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani aus cel OBF POT")
                        .intercept(1)
                        .providedGameAction(VampireWave10FFactories.kurtUnlockScryBottom()));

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
                                card -> "Animal".equalsIgnoreCase(card.get(Card.SUBTYPE)))));

        // Kyle Strathcona, Cardinal of Canada (200797): unlock phase move 1 blood to another controlled Sabbat vampire
                add(cards, CardBuilder.create("200797")
                        .name("Kyle Strathcona, Cardinal of Canada (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("for AUS DOM POT PRE")
                        .providedGameAction(VampireWave12AFactories.kyleUnlockMoveBlood()));

        // Kyoko Shinsegawa (200798): cannot hunt normally; +1 stealth D special hunt stealing 1 blood from another ready vampire
                add(cards, CardBuilder.create("200798")
                        .name("Kyoko Shinsegawa (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom for")
                        .actionModifier(CryptActionModifiers.cannotPerformActionDefinition(
                                StandardGameActions.HUNT, "Kyoko Shinsegawa cannot hunt as normal"))
                        .gameAction(VampireWave10GFactories.kyokoSpecialHuntAction()));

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

        add(cards, CardBuilder.create("200800")
                        .name("L'\u00c9puisette (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel pro"));

        add(cards, CardBuilder.create("200801")
                        .name("La Viuda Blanca (G6)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for obf AUS NEC")
                        .gameAction(VampireWave8CFactories.laViudaDrawTwoAction()));

        add(cards, CardBuilder.create("200802")
                        .name("Lachlan, Noddist (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Chicago")
                        .disciplines("dom AUS CEL PRE"));

        add(cards, CardBuilder.create("200803")
                        .name("Ladislas Toth, The Torch (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Frankfurt")
                        .disciplines("for AUS DOM THA"));

        add(cards, CardBuilder.create("200804")
                        .name("Lady Constancia (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("AUS DOM FOR NEC POT"));

        add(cards, CardBuilder.create("201643")
                        .name("Lady Scarlett Churchill (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for PRE")
                        .playAsClan("Toreador")
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "scarlettPlayAsToreador", "Can play cards requiring a Toreador as if she were Toreador")));

        add(cards, CardBuilder.create("201516")
                        .name("Lady Vadislava (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("nec ANI AUS DOM VIC")
                        .providedGameAction(VampireWave9DFactories.ladyVadislavaAggravatedHand()));

        add(cards, CardBuilder.create("200805")
                        .name("Lady Zara Slatikov (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ANI AUS OBF VIC"));

        add(cards, CardBuilder.create("200806")
                        .name("Laecanus (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obt pre CEL")
                        .frenzyImmune());

        add(cards, CardBuilder.create("200807")
                        .name("Laika (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("chi obf vic ANI AUS"));

        add(cards, CardBuilder.create("200808")
                        .name("Lailah (G6)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus VAL"));

        add(cards, CardBuilder.create("200809")
                        .name("Lalitha (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ser"));

        // Lambach (ADV) (200811): +1 stealth search library for Eye of Hazimel & equip free; [MERGED] optional POST_ACTION unlock after putting vampire in play
                add(cards, CardBuilder.create("200811")
                        .name("Lambach (G2 ADV)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("pre ANI AUS DOM VIC")
                        .advanced()
                        .providedGameAction(VampireWave12DFactories.lambachAdvSearchEyeOfHazimel())
                        .providedGameAction(VampireWave12DFactories.lambachAdvMergedPostActionUnlock()));

        // Lambach (200810): once/combat burn 1 blood for aggravated hand strikes this round (VampireCombatRules); +1 strength
                add(cards, CardBuilder.create("200810")
                        .name("Lambach (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("pre ANI AUS DOM VIC")
                        .strength(2)
                        .providedGameAction(VampireWave12AFactories.lambachAggHandStrike()));

        add(cards, CardBuilder.create("200812")
                        .name("Lana Butcher (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for"));

        add(cards, CardBuilder.create("200813")
                        .name("Langa (G4)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("for VAL"));

        add(cards, CardBuilder.create("201553")
                        .name("Larissa Moreira (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pot ANI OBF")
                        .providedGameAction(GameActionDefinitionBuilder.create("201553:bleed_boost")
                                .name("Larissa Moreira: Discard [ani] for +1 Bleed")
                                .use()
                                .assignable(CardRequirements.isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !provider.controllerId().equals(subject.id())) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null
                                            || action.actionKind() != ActionKind.BLEED
                                            || !provider.id().equals(action.actingMinionId())
                                            || action.state() == ActionState.RESOLVING
                                            || action.state() == ActionState.RESOLVED
                                            || action.id().equals(provider.optionalId(Attributes.LARISSA_BLEED_ACTION_ID).orElse(null))) {
                                        return false;
                                    }
                                    return hasMatchingHandCard(game, subject.id(),
                                            card -> card.get(Disciplines.ANIMALISM) != null);
                                })
                                .argument(matchingHandCardArgument(card -> card.get(Disciplines.ANIMALISM) != null))
                                .evaluate((game, actionView) -> {
                                    View provider = actionView.provider().orElse(null);
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (provider == null || action == null) {
                                        return;
                                    }
                                    actionView.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
                                    action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                    provider.set(Attributes.LARISSA_BLEED_ACTION_ID, action.id());
                                    game.reconcile();
                                })));

        add(cards, CardBuilder.create("200814")
                        .name("Larry (G2)")
                        .type("Vampire")
                        .subtype("Chicago")
                        .clan("Blood Brother")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dem for pot SAN")
                        .sterile()
                        .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                                "200814", "Larry", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200815")
                        .name("Laszlo Mirac (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel obf vic AUS DOM FOR")
                        .bleed(2));

        add(cards, CardBuilder.create("200816")
                        .name("Laura Goldman (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("201554")
                        .name("Lauren (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("200817")
                        .name("Laurent de Valois (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani dom obf"));

        add(cards, CardBuilder.create("201761")
                        .name("Lawbringer (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pro")
                        .path("Caine"));

        add(cards, CardBuilder.create("200818")
                        .name("Layla bint-Nadr (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("qui CEL OBF")
                        .bloodCursed());

        // Lázár Dobrescu (200819): D action move 1 blood from prey's uncontrolled crypt card to own uncontrolled vampire
                add(cards, CardBuilder.create("200819")
                        .name("L\u00e1z\u00e1r Dobrescu (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for")
                        .providedGameAction(VampireWave12AFactories.lazarMoveUncontrolledBlood()));

        add(cards, CardBuilder.create("200821")
                        .name("Lazarus (G1 ADV)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel pot AUS DOM THA")
                        .advanced()
                        .combatEffect(VampireWave8AFactories.lazarusAdvManeuver())
                        .gameAction(VampireWave8AFactories.lazarusAdvMergedPress()));

        add(cards, CardBuilder.create("200820")
                        .name("Lazarus (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel pot AUS DOM THA")
                        .combatEffect(VampireWave8AFactories.lazarusRangedStrike()));

        add(cards, CardBuilder.create("200822")
                        .name("Lazarus James (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf tha AUS DEM PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("200823")
                        .name("Lazverinus, Thrall of Lambach (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Houston")
                        .disciplines("pro AUS DOM FOR POT")
                        .strength(3));

        // Le Dinh Tho (200824): +1 stealth D discard 1 card from another Methuselah's hand; -1 stealth hunting (VampireActionRules)
                add(cards, CardBuilder.create("200824")
                        .name("Le Dinh Tho (G2)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom NEC")
                        .scarce()
                        .providedGameAction(VampireWave12DFactories.leDinhThoDiscardHandCard())
                        .actionModifier(CryptBleedStealthModifiers.standardHuntStealth(-1)));

        add(cards, CardBuilder.create("200825")
                        .name("Leaf \"Potter116\" Pankowski (G4)")
                        .type("Imbued")
                        .clan("Redeemer")
                        .capacity(4)
                        .group(4)
                        .disciplines("inn red viz"));

        // Leandro (200826): other Methuselah's unlock phase burn 1 pool or lose transfers next influence phase
                add(cards, CardBuilder.create("200826")
                        .name("Leandro (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("cel dom AUS OBF PRE")
                        .bleed(3)
                        .providedGameAction(VampireWave12DFactories.leandroUnlockChoice())
                        .trigger(leandroOtherUnlockChoiceTrigger())
                        .trigger(CryptStateCheckTriggers.leandroLoseTransfersTrigger()));

        add(cards, CardBuilder.create("200827")
                        .name("Lectora (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus tha"));

        add(cards, CardBuilder.create("200828")
                        .name("Legba (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Port-au-Prince")
                        .disciplines("obf PRE SER THA")
                        .referendumModifier(CryptReferendumModifiers.legbaForbidOtherMinistries())
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "legbaBlockOtherMinistries", "Other Methuselahs' Ministries cannot vote/ballot in Legba's referendums")));

        add(cards, CardBuilder.create("200829")
                        .name("Leila Monroe (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt pre"));

        // Len Konopka (201622): +1 transfer if ready at start of influence phase
                add(cards, CardBuilder.create("201622")
                        .name("Len Konopka (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom ser ANI OBF POT")
                        .blackHand()
                        .attributeEffect(Attributes.INFLUENCE_BONUS_TRANSFERS, 1));

        // Lena Rowe (200830): cannot receive any title
                add(cards, CardBuilder.create("200830")
                        .name("Lena Rowe (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus obf pre")
                        .trigger(CryptStateCheckTriggers.lenaRoweNoTitleTrigger()));

        add(cards, CardBuilder.create("201721")
                        .name("Lenelle, Mambo of Birmingham (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus FOR OBL")
                        .gameAction(GameActionDefinitionBuilder.create("201721:exchange")
                                .name("Lenelle: Exchange Hand Card for Ash Heap Library Card (+1 Stealth, 1 Blood)")
                                .action(ActionDefinition.builder("201721:exchange")
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            View actor = action.actingMinion().orElse(null);
                                            if (actor == null) {
                                                return;
                                            }
                                            StandardGameActions.payBlood(actor, 1);
                                            action.optionalId(Attributes.TARGET_CARD)
                                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                    .ifPresent(handCard -> handCard.moveTo(Region.ASH_HEAP));
                                            action.optionalId(Attributes.TARGET_CARD_2)
                                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                    .ifPresent(ashCard -> ashCard.moveTo(Region.HAND));
                                            game.reconcile();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        readyWithBlood(1),
                                        (game, subject) -> subject != null
                                                && game.views().anyMatch(v ->
                                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                                && subject.controllerId().equals(v.controllerId()))
                                                && game.views().anyMatch(v ->
                                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                                && subject.controllerId().equals(v.controllerId())
                                                                && v.optionalCard().map(c -> !c.isCrypt()).orElse(false))))
                                .argument(StandardGameActions.handCardArgument(Attributes.TARGET_CARD))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.ASH_HEAP)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                        && av.controllerId().equals(v.controllerId())
                                                        && v.optionalCard().map(c -> !c.isCrypt()).orElse(false))
                                                .map(View::id)
                                                .toList())
                                        .build())));

        add(cards, CardBuilder.create("201555")
                        .name("Lenny Burkhead (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("obf pot pre ANI")
                        .bleed(2));

        add(cards, CardBuilder.create("200831")
                        .name("Leo Washington (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pro"));

        // Leon (200832): Gangrel antitribu get -1 intercept against Leon
                add(cards, CardBuilder.create("200832")
                        .name("Leon (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for")
                        .actionModifier(CryptInterceptModifiers.blockerClanInterceptDelta("Gangrel antitribu", -1, false)));

        add(cards, CardBuilder.create("200833")
                        .name("Lernean (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("for pro AUS CEL DOM THA"));

        add(cards, CardBuilder.create("201526")
                        .name("Leumeah (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Canberra")
                        .disciplines("cel for pot PRE"));

        add(cards, CardBuilder.create("200834")
                        .name("Lia Milliner (G3)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec"));
    }

    /**
     * Registers part 3 of CryptCardsKtoM (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201762")
                        .name("Lika, The Purger (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pot")
                        .path("Power and the Inner Voice"));

        // Lille Haake (200835): +1 bleed vs Methuselah with ready Sabbat (via VampireSpecialRules); master phase discard a hand card
                add(cards, CardBuilder.create("200835")
                        .name("Lille Haake (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("nec pre AUS DOM THA")
                        .providedGameAction(VampireWave10FFactories.lilleMasterDiscardCard())
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadySect(Sect.SABBAT, 1)));

        add(cards, CardBuilder.create("200836")
                        .name("Lillian (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pro"));

        add(cards, CardBuilder.create("200837")
                        .name("Lin Jun (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pre tha"));

        add(cards, CardBuilder.create("200838")
                        .name("Lindsay Yates (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus for pre CEL"));

        // Lisa Noble (200839): -1 strength on round 1 of combat
                add(cards, CardBuilder.create("200839")
                        .name("Lisa Noble (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani")
                        .attributeEffect(VampireWave10CFactories.lisaNobleRound1StrengthPenalty()));

        // Lisandro Giovanni (200840): play cards requiring Samedi or Ventrue antitribu; +1 stealth
                add(cards, CardBuilder.create("200840")
                        .name("Lisandro Giovanni (G3)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("DOM FOR NEC POT THN")
                        .stealth(1)
                        .playAsClan("Samedi")
                        .playAsClan("Ventrue antitribu"));

        add(cards, CardBuilder.create("200841")
                        .name("Lis\u00e9 (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot pro ANI FOR"));

        // Lisette Vizquel (200842): +1 intercept during diablerie actions
                add(cards, CardBuilder.create("200842")
                        .name("Lisette Vizquel (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pro DOM POT")
                        .actionModifier(CryptInterceptModifiers.interceptOnActionKind(ActionKind.DIABLERIE, 1)));

        // Lithrac (200843): +2 controller votes in Blood Hunt against Lithrac (BLOOD_HUNT_START trigger); +1 stealth entering combat (VampireActionRules)
                add(cards, CardBuilder.create("200843")
                        .name("Lithrac (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for thn OBF")
                        .trigger(CryptBloodHuntTriggers.controllerBloodHuntBonusVotesTrigger("200843", "Lithrac", 2))
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.ENTER_COMBAT, 1)));

        // Little Tailor of Prague (200844): allies and retainers requiring Tzimisce or [vic] cost -1 blood or pool
                add(cards, CardBuilder.create("200844")
                        .name("Little Tailor of Prague (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dem ANI AUS VIC")
                        .bleed(2)
                        .costModifier(VampireWave12CFactories.littleTailorCostModifier()));

        add(cards, CardBuilder.create("200845")
                        .name("Little Willie (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for obf pro"));

        add(cards, CardBuilder.create("200846")
                        .name("Liz \"Ticket312\" Thornton (G4)")
                        .type("Imbued")
                        .clan("Innocent")
                        .capacity(2)
                        .group(4)
                        .disciplines("inn red"));

        add(cards, CardBuilder.create("200847")
                        .name("Lizette (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot ANI CEL CHI FOR PRO"));

        add(cards, CardBuilder.create("201556")
                        .name("Lloyd Brooks (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus pot DOM THA"));

        add(cards, CardBuilder.create("200848")
                        .name("Lodin (Olaf Holte) (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Chicago")
                        .disciplines("aus pro DOM FOR PRE")
                        .combatEffect(CombatEffectDefinition.builder("200848:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .preventionSpec(DamagePreventionSpec.builder("200848:prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())));

        add(cards, CardBuilder.create("200849")
                        .name("Lolita (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for pre"));

        add(cards, CardBuilder.create("200850")
                        .name("Lolita Houston (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus VIC"));

        add(cards, CardBuilder.create("200851")
                        .name("Loonar (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel PRE"));

        add(cards, CardBuilder.create("200852")
                        .name("Lord Aaron Wesley Wilkshire (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani obf CEL POT PRE")
                        .blackHand());

        add(cards, CardBuilder.create("200853")
                        .name("Lord Ashton (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pro ANI")
                        .providedGameAction(GameActionDefinitionBuilder.create("200853:discipline_search")
                                .name("Lord Ashton: Search Library for Animalism, Fortitude, or Protean Discipline Master")
                                .action(ActionDefinition.builder("200853:discipline_search")
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            View actor = action.actingMinion().orElse(null);
                                            PlayerView actorPlayer = action.actingPlayer().orElse(null);
                                            View chosen = action.targetCard().orElse(null);
                                            if (actor == null || actorPlayer == null || chosen == null) {
                                                return;
                                            }
                                            if (chosen.optionalEnum(Attributes.REGION, Region.class, null) != Region.LIBRARY
                                                    || !actorPlayer.id().equals(chosen.ownerId())) {
                                                return;
                                            }
                                            chosen.moveTo(Region.IN_PLAY);
                                            actor.attachView(chosen);
                                            actor.reconcile();
                                            actorPlayer.reconcile();
                                            actorPlayer.shuffle(actorPlayer.library());
                                            game.reconcile();
                                        }))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.LIBRARY)
                                        .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                                .filter(c -> Set.of("100070", "100774", "101498")
                                                        .contains(c.optionalString(Attributes.CARD_ID).orElse("")))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .assignable(vampireOfClan("Gangrel"))
                                .usable((game, provider, subject) -> game != null
                                        && provider != null
                                        && subject != null
                                        && !provider.id().equals(subject.id())
                                        && isReady().test(game, provider)
                                        && !provider.isContested()
                                        && isReadyAndUnlocked().test(game, subject)
                                        && game.view().player(subject.controllerId()).library().stream()
                                                .anyMatch(c -> Set.of("100070", "100774", "101498")
                                                        .contains(c.optionalString(Attributes.CARD_ID).orElse(""))))));

        // Lord Ephraim Wainwright (200854): search library for duplicate of played action card
                add(cards, CardBuilder.create("200854")
                        .name("Lord Ephraim Wainwright (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre AUS THA")
                        .trigger(CryptActionTriggers.ephraimRetrieveStashedCopyTrigger())
                        .providedGameAction(VampireWave9FFactories.ephraimSearchActionCopy()));

        add(cards, CardBuilder.create("200855")
                        .name("Lord Fianna (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pro AUS DEM OBF")
                        .redList()
                        .stealth(1)
                        .actionModifier(CryptActionModifiers.cannotBeBlockedByAllies()));

        add(cards, CardBuilder.create("201517")
                        .name("Lord Leopold Valdemar (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("cel dom obf OBT POT")
                        .combatEffect(VampireWave9CFactories.leopoldRangedStealStrike()));

        // Lord Tremere (200856): [tha] cards cost -1 blood; minion phase lock/unlock another ready Tremere/Tremere antitribu; +2 bleed; +1 intercept
        add(cards, CardBuilder.create("200856")
                        .name("Lord Tremere (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(11)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obe ANI AUS DOM THA VIC")
                        .bleed(3)
                        .intercept(1)
                        .costModifier(VampireWave13EFactories.lordTremereThaDiscount())
                        .providedGameAction(VampireWave13EFactories.lordTremereLockOrUnlock()));

        add(cards, CardBuilder.create("200857")
                        .name("Lord Vauxhall (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("DOM OBT POT THA"));

                add(cards, CardBuilder.create("200858")
                        .name("Lorenzo Detuono (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dem DOM NEC POT")
                        .redList()
                        .trigger(CryptCombatTriggers.lorenzoStealTargetTrigger())
                        .providedGameAction(VampireWave9FFactories.lorenzoStealOpposingMinion()));

        add(cards, CardBuilder.create("200859")
                        .name("Lorrie Dunsirn (G4)")
                        .type("Vampire")
                        .clan("Abomination")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for nec POT")
                        .scarce()
                        .sterile()
                        .strength(2));

        add(cards, CardBuilder.create("200860")
                        .name("Louhi (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("pro ANI AUS DEM OBF THA"));

        add(cards, CardBuilder.create("200861")
                        .name("Louis de Maisonneuve (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom obf FOR"));

        add(cards, CardBuilder.create("200863")
                        .name("Louis Fortier (G4 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("aus dom for obf pre")
                        .advanced());

        add(cards, CardBuilder.create("200862")
                        .name("Louis Fortier (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom for obf pre"));

        add(cards, CardBuilder.create("201763")
                        .name("Loyiso, The Ruthless (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ani POT")
                        .path("Caine"));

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

        add(cards, CardBuilder.create("200864")
                        .name("Luanda Magere (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("for CEL PRE PRO"));

        // Lubomira Hradok (200865): skips next unlock after bleeding Methuselah with titled vampire
                add(cards, CardBuilder.create("200865")
                        .name("Lubomira Hradok (G5)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("OBF")
                        .blackHand()
                        .trigger(CryptActionTriggers.lubomiraTitledTargetSkipUnlockTrigger()));

        add(cards, CardBuilder.create("200866")
                        .name("Luc (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dem vic OBF"));

        add(cards, CardBuilder.create("200867")
                        .name("Luca Italicus (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Philadelphia")
                        .disciplines("tha DOM FOR NEC OBT POT"));

        // Lucas Halton (200868): once/turn burn 1 blood instead of locking for a successful block
                add(cards, CardBuilder.create("200868")
                        .name("Lucas Halton (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Houston")
                        .disciplines("qui AUS CEL DOM THA")
                        .actionModifier(CryptActionModifiers.lucasSkipBlockLock())
                        .trigger(CryptActionTriggers.lucasBlockUnlockReadyTrigger())
                        .providedGameAction(VampireWave10GFactories.lucasBurnBloodStayUnlocked()));

        add(cards, CardBuilder.create("200869")
                        .name("Luccia Paciola (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre DOM")
                        .strength(2));

        add(cards, CardBuilder.create("200870")
                        .name("Lucian (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("cel tha AUS DOM OBF")
                        .combatEffect(VampireWave8AFactories.lucianStealEquipmentStrike()));

        add(cards, CardBuilder.create("200871")
                        .name("Lucian, the Perfect (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ANI AUS DOM OBF POT PRE")
                        .bleed(4));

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

        // Lucina (200872): +1 strength vs cap <= 4 vampire; unlock with Edge -> +1 blood via VampireSpecialRules
                add(cards, CardBuilder.create("200872")
                        .name("Lucina (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel pro AUS PRE")
                        .attributeEffect(VampireWave10CFactories.lucinaYoungerVampStrengthBonus())
                        .trigger(lucinaUnlockEdgeBloodTrigger()));

        // Lucinde, Alastor (200873): D enter combat with opponent non-Camarilla vampire; unlock burn Edge -> +1 blood
                add(cards, CardBuilder.create("200873")
                        .name("Lucinde, Alastor (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("obf pot tha DOM FOR PRE")
                        .gameAction(VampireWave10CFactories.lucindeEnterCombatAction())
                        .providedGameAction(VampireWave10CFactories.lucindeUnlockBurnEdgeForBlood()));

        // Lucinde, Alastor (201700): master phase burn 1 blood to mark a vampire; controlled Camarilla vampires can enter combat (D); +1 bleed
        add(cards, CardBuilder.create("201700")
                        .name("Lucinde, Alastor (G7)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("obf pot tha DOM FOR PRE")
                        .bleed(2)
                        .providedGameAction(VampireWave13DFactories.lucindeMarkVampire())
                        .providedGameAction(VampireWave13DFactories.lucindeEnterCombatMarked("201700:enter_combat_marked"))
                        .gameAction(VampireWave13DFactories.lucindeEnterCombatMarked("201700:self_enter_combat_marked")));

        // Lucita (ADV) (200875): burn 2 blood during her action to cancel reaction by cap <= 5 vampire; [MERGED] Archbishop of Aragon
                add(cards, CardBuilder.create("200875")
                        .name("Lucita (G2 ADV)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pot DOM FOR OBT")
                        .advanced()
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.ARCHBISHOP, "Lucita (ADV) [MERGED: Archbishop of Aragon]"))
                        .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                                "Aragon", "Lucita (ADV) [MERGED: Archbishop of Aragon]"))
                        .providedGameAction(VampireWave12EFactories.lucitaAdvCancelReaction()));

        // Lucita (200874): younger Sabbat vampires get -1 intercept against Lucita
                add(cards, CardBuilder.create("200874")
                        .name("Lucita (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pot DOM FOR OBT")
                        .actionModifier(CryptInterceptModifiers.youngerSectBlockerInterceptDelta(Sect.SABBAT, -1)));

        add(cards, CardBuilder.create("200876")
                        .name("Lucretia, Cess Queen (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus cel for pot ANI OBF")
                        .stealth(1));

        add(cards, CardBuilder.create("200877")
                        .name("Lucubratio (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Brussels")
                        .disciplines("AUS DOM POT PRE THA"));

        add(cards, CardBuilder.create("200878")
                        .name("Lucy Markowitz (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt"));

        add(cards, CardBuilder.create("200879")
                        .name("Ludmijla Rakoczy (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ANI AUS VIC")
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200879", "ani", false)));

        add(cards, CardBuilder.create("201806")
                        .name("Lu\u00edza (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obl AUS"));

        add(cards, CardBuilder.create("200880")
                        .name("Lukas (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Toronto")
                        .disciplines("pre ser ANI OBF POT"));

        add(cards, CardBuilder.create("200881")
                        .name("Luke Fellows (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("CEL OBF PRO"));

        add(cards, CardBuilder.create("200882")
                        .name("Lula Burch (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for pro"));

        add(cards, CardBuilder.create("200883")
                        .name("Luma, Stone Beauty (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot vis FOR")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere"));

        add(cards, CardBuilder.create("200884")
                        .name("Lumumba (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani PRE"));

        add(cards, CardBuilder.create("200885")
                        .name("Luna Giovanni (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("cel DOM NEC OBF OBT POT")
                        .providedGameAction(VampireWave9CFactories.lunaRemovePoliticalForVotes()));

        add(cards, CardBuilder.create("200886")
                        .name("Lupe \"Cabbie22\" Droin (G4)")
                        .type("Imbued")
                        .clan("Defender")
                        .capacity(4)
                        .group(4)
                        .disciplines("def ven"));
    }

    /**
     * Registers part 4 of CryptCardsKtoM (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200887")
                        .name("Lupo (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("200888")
                        .name("Lupo Giovanni (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom pot pre NEC")
                        .providedGameAction(VampireWave8CFactories.lupoUnlockGiovanniBlood()));

        // Luther (200889): +1 bleed vs controller of a ready Pander (VampireActionRules)
                add(cards, CardBuilder.create("200889")
                        .name("Luther (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for obt pro ANI")
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Pander", 1)));

        add(cards, CardBuilder.create("200890")
                        .name("Lutz von Hohenzollern (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("pot AUS DEM OBF PRE")
                        .bleed(3));

        add(cards, CardBuilder.create("200892")
                        .name("Lydia Van Cuelen (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pre tha")
                        .bleed(2));

        add(cards, CardBuilder.create("200891")
                        .name("Lydia, Grand Praetor (G6)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("dom pre AUS FOR POT TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .gameAction(VampireAbilityFactories.burnBloodForStealth(
                                "200891", "Lydia, Grand Praetor", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        // Lynn Thompson (200893): cannot have a haven
                add(cards, CardBuilder.create("200893")
                        .name("Lynn Thompson (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot")
                        .trigger(CryptStateCheckTriggers.lynnThompsonNoHavenTrigger()));

        add(cards, CardBuilder.create("201764")
                        .name("Lyyli Y\u00f6syd\u00e4n (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for obl POT")
                        .path("Power and the Inner Voice"));

        // MacAlister Marshall (200894): other Tremere +1 intercept on actions directed at MacAlister
                add(cards, CardBuilder.create("200894")
                        .name("MacAlister Marshall (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom obf pre THA")
                        .actionModifier(CryptInterceptModifiers.macAlisterOtherTremereAura()));

        add(cards, CardBuilder.create("200895")
                        .name("Macoute (G4)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf thn FOR NEC"));

        add(cards, CardBuilder.create("200896")
                        .name("Madame Guil (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("for pot ser AUS CEL PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201784")
                        .name("M\u00e1ddji, Mistress of Szlachtas (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("for ANI DOM PRO")
                        .costModifier(allyOrRetainerDiscount("201784",
                                card -> "Tzimisce".equalsIgnoreCase(card.get(Card.CLAN)))));

        add(cards, CardBuilder.create("200897")
                        .name("Madeleine Giovanni (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("CEL DOM NEC POT PRO")
                        .trigger(VampireWave8DFactories.madeleineLeaveReadyBurnTrigger()));

        add(cards, CardBuilder.create("201557")
                        .name("Madison (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("DOM FOR PRE"));

        // Magdelena Schaefer (200898): strike cards requiring [tha] cost +1 blood
                add(cards, CardBuilder.create("200898")
                        .name("Magdelena Schaefer (G2)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("THA")
                        .costModifier(VampireWave12CFactories.magdelenaThaStrikeSurcharge()));

        add(cards, CardBuilder.create("201633")
                        .name("Maila (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel AUS PRE")
                        .providedGameAction(GameActionDefinitionBuilder.create("201633:stealth_boost")
                                .name("Maila: Discard Political Action for +1 Stealth")
                                .use()
                                .assignable(CardRequirements.isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !provider.controllerId().equals(subject.id())
                                            || !subject.id().equals(game.view().activePlayerId())) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.MAILA_STEALTH_ROUND, -1) == round) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null
                                            || !subject.id().equals(action.actingPlayerId())
                                            || action.state() != ActionState.BLOCK_ATTEMPT
                                            || action.blockingMinionId().isEmpty()
                                            || action.intercept() < action.stealth()) {
                                        return false;
                                    }
                                    return hasMatchingHandCard(game, subject.id(),
                                            card -> "Political Action".equals(card.get(Card.TYPE)));
                                })
                                .argument(matchingHandCardArgument(card -> "Political Action".equals(card.get(Card.TYPE))))
                                .evaluate((game, actionView) -> {
                                    View provider = actionView.provider().orElse(null);
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (provider == null || action == null) {
                                        return;
                                    }
                                    actionView.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
                                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    provider.set(Attributes.MAILA_STEALTH_ROUND, round);
                                    game.reconcile();
                                })));

        // Makarios, The Seducer (200899): D put seduction counter on prey's Ventrue/Brujah; burn as action; seduced cannot block
                add(cards, CardBuilder.create("200899")
                        .name("Makarios, The Seducer (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom AUS PRE SER")
                        .bleed(2)
                        .actionModifier(CryptActionModifiers.cannotBeBlockedBySeducedVampires())
                        .providedGameAction(VampireWave12DFactories.makariosPutSeductionCounter())
                        .providedGameAction(VampireWave12DFactories.makariosBurnSeductionCounter()));

        add(cards, CardBuilder.create("200900")
                        .name("Malabranca (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Rome")
                        .disciplines("obf AUS CEL PRE PRO"));

        add(cards, CardBuilder.create("200901")
                        .name("Malachai (G6)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pot pre VIS"));

        add(cards, CardBuilder.create("201676")
                        .name("Malachi (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS DOM FOR"));

        add(cards, CardBuilder.create("200902")
                        .name("Malcolm (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani"));

        // Maldavis (ADV) (200904): Primogen +1 vote in her referendums; MERGED Baron of Chicago
                add(cards, CardBuilder.create("200904")
                        .name("Maldavis (G3 ADV)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("for pre AUS")
                        .advanced()
                        .referendumModifier(CryptReferendumModifiers.maldavisAdvPrimogenCallerBonus())
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.BARON, "Maldavis (MERGED: Baron of Chicago)"))
                        .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                                "Chicago", "Maldavis (MERGED: Baron of Chicago)")));

        // Maldavis (200903): any ready primogen may burn 1 blood from Maldavis (+1 stealth D); -1 bleed vs ready primogen
                add(cards, CardBuilder.create("200903")
                        .name("Maldavis (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre AUS")
                        .providedGameAction(VampireWave10CFactories.maldavisPrimogenBurnBlood())
                        .actionModifier(CryptBleedStealthModifiers.maldavisTargetPrimogenPenalty()));

        add(cards, CardBuilder.create("200905")
                        .name("Malgorzata (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("pre AUS DOM THA VIC"));

        add(cards, CardBuilder.create("200906")
                        .name("Mamadou Keita (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("aus pot pre vic CEL"));

        add(cards, CardBuilder.create("200907")
                        .name("Maman Boumba (G4)")
                        .type("Imbued")
                        .clan("Martyr")
                        .capacity(4)
                        .group(4)
                        .disciplines("inn mar"));

        add(cards, CardBuilder.create("200908")
                        .name("Mambo Jeanne (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("FOR NEC OBF THN")
                        .bleed(2));

        add(cards, CardBuilder.create("201600")
                        .name("Marcel (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("obf pre pro"));

        // Marcel de Breau (200909): after Gehenna event played, if controller has The Edge, gain 1 pool; +1 bleed
                add(cards, CardBuilder.create("200909")
                        .name("Marcel de Breau (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Paris")
                        .disciplines("ani pro CEL POT PRE")
                        .bleed(2)
                        .trigger(CryptCardPlayedTriggers.marcelDeBreauGehennaEdgeTrigger())
                        .providedGameAction(VampireWave10HFactories.marcelGehennaPool()));

        add(cards, CardBuilder.create("201807")
                        .name("Marcela (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("S\u00e3o Jos\u00e9")
                        .path("Caine")
                        .disciplines("ANI CEL PRO")
                        .path("Caine"));

        // Marcellus (200910): while ready, political actions cost Nosferatu +1 blood
                add(cards, CardBuilder.create("200910")
                        .name("Marcellus (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Monaco")
                        .disciplines("pro AUS CEL")
                        .bleed(2)
                        .costModifier(VampireWave12CFactories.marcellusNosferatuPoliticalSurcharge()));

        // March Halcyon (200911): no Blood Hunt if diablerized
                add(cards, CardBuilder.create("200911")
                        .name("March Halcyon (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for")
                        .trigger(CryptBloodHuntTriggers.forbidBloodHuntWhenDiablerized("200911", "March Halcyon")));

        add(cards, CardBuilder.create("201722")
                        .name("Marchesa Liliana (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom ANI AUS FOR OBL")
                        .bleed(2)
                        .gameAction(GameActionDefinitionBuilder.create("201722:bleed_bonus")
                                .name("Marchesa Liliana: Remove 7 Ash Heap Cards for +1 Bleed")
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Marchesa Liliana")
                                        .onAttach((game, action, effect) -> {
                                            String raw = effect.optionalString(Attributes.TARGET_CARD).orElse("");
                                            for (String part : raw.split(",")) {
                                                if (!part.isBlank()) {
                                                    UUID cardId = UUID.fromString(part.trim());
                                                    game.views().filter(v -> cardId.equals(v.id())).findFirst()
                                                            .ifPresent(v -> v.moveTo(Region.REMOVED));
                                                }
                                            }
                                            game.reconcile();
                                        }))
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> {
                                    if (subject == null || subject.isContested()) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null || action.actionKind() != ActionKind.BLEED
                                            || !subject.id().equals(action.actingMinionId())) {
                                        return false;
                                    }
                                    return game.views()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.ASH_HEAP)
                                            .filter(v -> subject.controllerId().equals(v.controllerId()))
                                            .count() >= 7;
                                })
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.ASH_HEAP)
                                        .selections(7, 7)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                        == Region.ASH_HEAP)
                                                .filter(v -> av.controllerId().equals(v.controllerId()))
                                                .map(View::id)
                                                .toList())
                                        .build()
                                        .withDescription("Choose 7 cards in your ash heap to remove from the game"))));

        add(cards, CardBuilder.create("200912")
                        .name("Marcia Felicia Licinia (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dom ANI CHI FOR THA")
                        .providedGameAction(VampireWave9DFactories.marciaBurnForDodge()));

        // Marciana Giovanni, Investigator (200913): Independent; bleed costs +1 blood; lock to allow non-Sabbat vampire burn 1 blood for +1 intercept
                add(cards, CardBuilder.create("200913")
                        .name("Marciana Giovanni, Investigator (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom")
                        .actionModifier(CryptActionModifiers.marcianaBleedExtraBloodCheck())
                        .trigger(CryptActionTriggers.marcianaBleedExtraBloodPayTrigger())
                        .providedGameAction(VampireWave12DFactories.marcianaGrantIntercept())
                        .providedGameAction(VampireWave12DFactories.marcianaUseIntercept()));

        // Marconius (200914): [myt] cards cost -1 blood; +1 strength
                add(cards, CardBuilder.create("200914")
                        .name("Marconius (G2)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Strasbourg")
                        .disciplines("pot DOM MYT OBT")
                        .strength(2)
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200914", "myt", false)));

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

        // Marcus Vitel (ADV) (200916): Sabbat; any Brujah D enter combat with Marcus; MERGED ready Sabbat -> controlled Sabbat +1 bleed vs Camarilla
                add(cards, CardBuilder.create("200916")
                        .name("Marcus Vitel (G3 ADV)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("DOM FOR OBF OBT POT PRE")
                        .advanced()
                        .providedGameAction(VampireWave10CFactories.marcusAdvBrujahEnterCombat())
                        .actionModifier(CryptBleedStealthModifiers.marcusVitelSabbatBleedAura(true)));

        // Marcus Vitel (200915): +1 stealth D burn retainer; ready prince -> controlled Sabbat +1 bleed vs Camarilla
                add(cards, CardBuilder.create("200915")
                        .name("Marcus Vitel (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Washington")
                        .disciplines("DOM FOR OBF OBT PRE")
                        .gameAction(VampireWave10CFactories.marcusVitelBurnRetainerAction())
                        .actionModifier(CryptBleedStealthModifiers.marcusVitelSabbatBleedAura(false)));

        add(cards, CardBuilder.create("200917")
                        .name("Margaret Milliner (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom for nec pot pre"));

        add(cards, CardBuilder.create("200918")
                        .name("Margarite (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obt")
                        .providedGameAction(VampireAbilityFactories.othersCanEnterCombatAction(
                                "200918", "Margarite", "Tzimisce")));

        add(cards, CardBuilder.create("200919")
                        .name("Marge Khan (G5)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for DEM OBF POT")
                        .blackHand());

        add(cards, CardBuilder.create("200921")
                        .name("Marguerite Foccart (G4 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("aus pot CEL PRE")
                        .advanced());

        add(cards, CardBuilder.create("200920")
                        .name("Marguerite Foccart (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot CEL PRE"));

        add(cards, CardBuilder.create("201714")
                        .name("Mar\u00eda del Toro (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Barcelona")
                        .disciplines("DOM OBL POT"));

        add(cards, CardBuilder.create("201808")
                        .name("Maria Quit\u00e9ria (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .path("Cathari")
                        .disciplines("AUS CEL POT PRE")
                        .gameAction(GameActionDefinitionBuilder.create("201808:additional_strike")
                                .name("Maria Quit\u00e9ria: Gain 1 Limited Additional Strike")
                                .combat(CombatEffectDefinition.builder("201808:additional_strike_effect")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                        .initialUses(1)
                                        .limitedAdditionalStrike(true)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                                combat.addLimitedAdditionalStrike(subject.id());
                                                subject.set(Attributes.MARIA_ADDITIONAL_STRIKE_COMBAT_ID,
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
                                                        subject.optionalString(Attributes.MARIA_ADDITIONAL_STRIKE_COMBAT_ID)
                                                                .orElse(null)))
                                                .orElse(false))));

        // Maria Stone (ADV) (200923): -1 strength, sterile; MERGED: negates -1 strength & superior Spiritus [SPI]
                add(cards, CardBuilder.create("200923")
                        .name("Maria Stone (G3 ADV)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf pre pro spi FOR")
                        .advanced()
                        .sterile()
                        .strength(0)
                        .attributeEffect(VampireWave10FFactories.mariaAdvMergedStrength())
                        .attributeEffect(VampireWave10FFactories.mariaAdvMergedSpiritus()));

        add(cards, CardBuilder.create("200922")
                        .name("Maria Stone (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf pro FOR"));

        add(cards, CardBuilder.create("201677")
                        .name("Marialena (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani DOM PRO")
                        .trigger(CryptActionTriggers.marialenaBlockedBurnTrigger()));

        add(cards, CardBuilder.create("200924")
                        .name("Mariana Gilbert (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel PRE"));

                add(cards, CardBuilder.create("200925")
                        .name("Marianna (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus nec DOM POT THA")
                        .attributeEffect(CryptCombatEffects.strengthVsClan(1, "Marianna", "Giovanni"))
                        .trigger(mariannaGiovanniPoolBurnTrigger()));

        add(cards, CardBuilder.create("200926")
                        .name("Mariano Pomposo (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel pot")
                        .blackHand());

        // Marie Faucigny (200927): once/combat burn 1 blood to strike: dodge; non-weapon equipment cost -1 blood/pool
                add(cards, CardBuilder.create("200927")
                        .name("Marie Faucigny (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Geneva")
                        .disciplines("dem tha AUS OBF")
                        .costModifier(VampireWave10CFactories.marieFaucignyNonWeaponEquipDiscount())
                        .gameAction(VampireWave10CFactories.marieFaucignyBurnForDodge()));

        add(cards, CardBuilder.create("200928")
                        .name("Marie-Pierre (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for nec THN")
                        .actionModifier(CryptActionModifiers.cannotBlockOlderVampires())
                        .trigger(CryptCombatTriggers.mariePierreFollowupTrigger())
                        .providedGameAction(VampireWave8DFactories.mariePierreFollowupCombat()));

        add(cards, CardBuilder.create("200930")
                        .name("Mariel St. John (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pro AUS FOR"));

        add(cards, CardBuilder.create("200929")
                        .name("Mariel, Lady Thunder (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus tha DOM OBF")
                        .trigger(CryptCombatTriggers.marielPostCombatDamageTrigger())
                        .providedGameAction(VampireWave8AFactories.marielEndCombatAbility()));

        add(cards, CardBuilder.create("200931")
                        .name("Marino Reymundo V\u00e1squez (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Barcelona")
                        .disciplines("ani AUS DOM NEC THA")
                        .bleed(2));

        add(cards, CardBuilder.create("200932")
                        .name("Mario Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec pot"));

        add(cards, CardBuilder.create("200934")
                        .name("Marion \"Teacher193\" Perks (G4)")
                        .type("Imbued")
                        .clan("Redeemer")
                        .capacity(4)
                        .group(4)
                        .disciplines("red jud"));

        add(cards, CardBuilder.create("200933")
                        .name("Marion French (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi"));
    }

    /**
     * Registers part 5 of CryptCardsKtoM (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        // Maris Streck (200935): burn 1 blood for +1 intercept on blocking minion; +1 stealth action peek/rearrange top 5 library cards
                add(cards, CardBuilder.create("200935")
                        .name("Maris Streck (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("ani dem dom AUS OBF")
                        .providedGameAction(VampireWave10GFactories.marisBurnBloodForIntercept())
                        .gameAction(VampireWave10GFactories.marisRearrangeTop5Action()));

        // Mark (200936): +1 intercept attempting to block bleed actions; Sterile
                add(cards, CardBuilder.create("200936")
                        .name("Mark (G2)")
                        .type("Vampire")
                        .subtype("Torrance")
                        .clan("Blood Brother")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("for obf pot SAN")
                        .sterile()
                        .actionModifier(CryptInterceptModifiers.interceptOnActionKind(ActionKind.BLEED, 1)));

        // Mark Decker (200937): additional +1 strength in combat with a werewolf; +1 strength
                add(cards, CardBuilder.create("200937")
                        .name("Mark Decker (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Milwaukee")
                        .disciplines("ani for obf pot CEL PRO")
                        .strength(2)
                        .attributeEffect(VampireWave10FFactories.markDeckerWerewolfStrength()));

        add(cards, CardBuilder.create("200938")
                        .name("Marla Kenyon (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ser PRE"));

        // Marlena (200939): does not lock on recruit ally action; max 1 recruit ally action/turn
                add(cards, CardBuilder.create("200939")
                        .name("Marlena (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre POT")
                        .actionModifier(CryptActionModifiers.marlenaRecruitRule())
                        .trigger(CryptActionTriggers.marlenaRecruitUsedTrigger()));

        add(cards, CardBuilder.create("200940")
                        .name("Marlene, The Infernalist (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dem for tha AUS DOM"));

        add(cards, CardBuilder.create("200941")
                        .name("Marta (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dem"));

                add(cards, CardBuilder.create("200942")
                        .name("Marthe Dizier (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pro AUS CEL OBF PRE")
                        .blackHand()
                        .bleed(2)
                        .trigger(CryptCardPlayedTriggers.martheCombatCardTrigger())
                        .trigger(CryptCombatTriggers.marthePromoteCombatCardsTrigger())
                        .providedGameAction(VampireWave10IFactories.martheRecoverCombatCard()));

        // Martin Franckel (200943): -1 bleed vs Methuselah controlling neither ready Tremere nor ready Tremere antitribu (via VampireSpecialRules)
                add(cards, CardBuilder.create("200943")
                        .name("Martin Franckel (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha AUS")
                        .actionModifier(CryptBleedStealthModifiers.martinFranckelNoTremerePenalty()));

        add(cards, CardBuilder.create("201601")
                        .name("Martina Srnankova (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani FOR PRO")
                        .attributeEffect(intDeltaEffect(Attributes.INTERCEPT, 1, "Martina Srnankova",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                                .isPresent())));

        add(cards, CardBuilder.create("200944")
                        .name("Martino della Passaglia (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf DOM NEC POT")
                        .costModifier(VampireWave8DFactories.martinoEquipmentDiscount()));

        add(cards, CardBuilder.create("200945")
                        .name("Marty Lechtansi (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani for DOM OBF POT")
                        .gameAction(VampireAbilityFactories.oncePerCombatBloodPress("200945", "Marty Lechtansi", 1)));

        // Mary Anne Blaire (200946): Inner Circle -2 bleed while ready via VampireSpecialRules
                add(cards, CardBuilder.create("200946")
                        .name("Mary Anne Blaire (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("ani pot AUS DOM FOR PRE")
                        .providedGameAction(VampireWave9EFactories.maryAnneAddUncontrolledBlood())
                        .actionModifier(CryptBleedStealthModifiers.maryAnneInnerCircleBleedAura()));

        add(cards, CardBuilder.create("200947")
                        .name("Mary Johnson (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for pre"));

        // Mary the Black (200948): once/round burn 1 blood for aggravated hand strikes that round (VampireCombatRules); Infernal
                add(cards, CardBuilder.create("200948")
                        .name("Mary the Black (G2)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel obf pot DAI PRE")
                        .infernal()
                        .providedGameAction(VampireWave12AFactories.maryTheBlackAggHandStrike()));

        add(cards, CardBuilder.create("200949")
                        .name("Masdela (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pre POT"));

        add(cards, CardBuilder.create("200951")
                        .name("Masika (G1 ADV)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("AUS CEL PRE")
                        .advanced()
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(Title.PRINCE, "Prince of Lisbon (Merged)"))
                        .attributeEffect(VampireWave8AFactories.mergedCityEffect("Lisbon", "Prince of Lisbon (Merged)"))
                        .providedGameAction(VampireWave8AFactories.masikaDiscardForIntercept()));

        // Masika (200950): during any Methuselah's discard phase, may unlock (even in torpor); +1 bleed
        add(cards, CardBuilder.create("200950")
                        .name("Masika (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("AUS CEL PRE")
                        .bleed(2)
                        .providedGameAction(VampireWave13DFactories.masikaDiscardUnlock()));

        add(cards, CardBuilder.create("200952")
                        .name("Masika St. John (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("THA"));

        add(cards, CardBuilder.create("200953")
                        .name("Maskini (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("abo ANI POT PRE SER"));

        add(cards, CardBuilder.create("201630")
                        .name("Mason Ha (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom THA"));

        add(cards, CardBuilder.create("200954")
                        .name("Massassi (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obf AUS CEL POT QUI"));

        add(cards, CardBuilder.create("201602")
                        .name("Massimiliano (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Belo Horizonte")
                        .disciplines("pro ANI FOR")
                        .strength(2));

        add(cards, CardBuilder.create("201558")
                        .name("Massimo Falconi (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pre"));

        add(cards, CardBuilder.create("200955")
                        .name("Mata Hari (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus for qui CHI OBF")
                        .redList());

        add(cards, CardBuilder.create("200956")
                        .name("Matasuntha (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI AUS CEL FOR PRO")
                        .strength(3)
                        .trigger(CryptCombatTriggers.matasunthaPoolTrigger())
                        .providedGameAction(VampireWave13EFactories.matasunthaGainPool()));

        // Matata (200957): 1 optional press each combat; +1 strength
                add(cards, CardBuilder.create("200957")
                        .name("Matata (G3)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .disciplines("aus cel obf ABO ANI FOR")
                        .strength(2)
                        .combatEffect(VampireWave10FFactories.matataOptionalPress()));

        add(cards, CardBuilder.create("201631")
                        .name("Mateo Garc\u00eda (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre"));

                add(cards, CardBuilder.create("200958")
                        .name("Mateusz Gryzbowsky (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI OBF POT")
                        .strength(3)
                        .combatModifier(CryptCombatEffects.longRangeStrikeDamageDelta(-1)));

        add(cards, CardBuilder.create("200959")
                        .name("Mateusz Kazimirski, Biker of Blood (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("qui CEL")
                        .gameAction(VampireWave8DFactories.mateuszBecomeBlackHand()));

        // Matteus, Flesh Sculptor (200960): burn +1 blood to play action cards requiring archbishop/cardinal (CardRequirements); burn 1 blood for +1 intercept vs archbishop/cardinal/regent political action
                add(cards, CardBuilder.create("200960")
                        .name("Matteus, Flesh Sculptor (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("AUS CEL PRE VIC")
                        .actionModifier(CryptInterceptModifiers.matteusActionInterceptBonus())
                        .costModifier(VampireWave12EFactories.matteusArchbishopCardinalActionSurcharge())
                        .providedGameAction(VampireWave12EFactories.matteusBurnBloodForIntercept()));

        add(cards, CardBuilder.create("200961")
                        .name("Matthew (G6)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel AUS FOR OBE")
                        .scarce()
                        .providedGameAction(VampireWave8DFactories.matthewActivateMasterDiscount())
                        .costModifier(VampireWave8DFactories.matthewMasterCostModifier()));

        add(cards, CardBuilder.create("200962")
                        .name("Matthew Romans (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot AUS OBF OBT"));

        // Matthias (200963): while ready, Baali and Ministries get -1 bleed against controller (VampireActionRules); Scarce; +1 intercept
                add(cards, CardBuilder.create("200963")
                        .name("Matthias (G2)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec AUS FOR OBE")
                        .scarce()
                        .intercept(1)
                        .actionModifier(CryptBleedStealthModifiers.defensiveClanBleedAura(-1, "Baali", "Ministry")));

        add(cards, CardBuilder.create("200964")
                        .name("Maureen, Dark Priestess (G4)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("dom obf DAI PRE")
                        .infernal());

        add(cards, CardBuilder.create("200965")
                        .name("Max Lowell (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf"));

        // Maxwell (200966): once/turn burn 1 blood for +1 stealth on [pre] action; untitled Camarilla +1 stealth Prince of Chicago referendum
                add(cards, CardBuilder.create("200966")
                        .name("Maxwell (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("CEL FOR POT PRE PRO")
                        .providedGameAction(VampireWave10DFactories.maxwellPreStealth())
                        .gameAction(VampireWave10DFactories.maxwellBecomePrinceOfChicago()));

        add(cards, CardBuilder.create("200967")
                        .name("Mazz (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("201559")
                        .name("Meaghan (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf"));

        add(cards, CardBuilder.create("200968")
                        .name("The Medic (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("dem for OBF POT")
                        .providedGameAction(VampireWave9DFactories.theMedicBurnEdgeForBlood()));

        add(cards, CardBuilder.create("201809")
                        .name("Mel, a Guerreira Vibrante (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Campina Grande")
                        .disciplines("CEL DOM POT PRE")
                        .actionModifier(CryptActionModifiers.cannotBlockCityTitleVampires()));

        add(cards, CardBuilder.create("201603")
                        .name("Melech (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pro OBF"));

        // Melek (200969): once/combat Strike: dodge; blood cursed
                add(cards, CardBuilder.create("200969")
                        .name("Melek (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pre OBF QUI")
                        .bloodCursed()
                        .combatEffect(VampireWave12AFactories.melekDodgeCombatEffect()));

        add(cards, CardBuilder.create("200971")
                        .name("Melinda Galbraith (G4 ADV)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obt AUS CEL DOM POT PRE")
                        .advanced());

        add(cards, CardBuilder.create("200970")
                        .name("Melinda Galbraith (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("obt AUS CEL DOM POT PRE"));

        // Melisande (200972): round 1 optional limited additional strike
                add(cards, CardBuilder.create("200972")
                        .name("Melisande (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("tha AUS CEL DOM PRE")
                        .providedGameAction(VampireWave12AFactories.melisandeRound1AdditionalStrike()));

        add(cards, CardBuilder.create("200973")
                        .name("Melissa Barton (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel dom for pre")
                        .trigger(CryptReferendumTriggers.melissaBartonEdgeBurnTrigger())
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "melissaEdgeBurnBlood", "Gains 1 blood whenever any Methuselah burns The Edge for a vote")));

        // Mélusine d'Anjou (200974): during her action, burn 1 blood for -2 intercept on younger blocking vampire
        add(cards, CardBuilder.create("200974")
                        .name("M\u00e9lusine d'Anjou (G5)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("London")
                        .disciplines("dem AUS CEL PRE")
                        .gameAction(VampireWave13CFactories.melusineReduceIntercept()));

        // Menele (ADV) (200976): while Helena ready, minion cards cost -1 blood; MERGED strike: steal 2 blood/life
                add(cards, CardBuilder.create("200976")
                        .name("Menele (G3 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom CEL POT PRE THA")
                        .advanced()
                        .costModifier(VampireWave10DFactories.meneleHelenaBloodDiscount())
                        .combatEffect(VampireWave10DFactories.meneleMergedStealStrike()));

        // Menele (200975): unlock phase move 2 blood to a younger uncontrolled vampire; +1 bleed
                add(cards, CardBuilder.create("200975")
                        .name("Menele (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom CEL POT PRE THA")
                        .bleed(2)
                        .providedGameAction(VampireWave10FFactories.meneleUnlockMoveBloodToUncontrolled()));

        add(cards, CardBuilder.create("200977")
                        .name("Meno Ngari (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("abo"));

        add(cards, CardBuilder.create("200978")
                        .name("Mercy, Knight Inquisitor (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom pre AUS"));

        add(cards, CardBuilder.create("200979")
                        .name("Merrill Molitor (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom THA")
                        .combatModifier(CryptCombatEffects.oncePerCombatTreatAggravatedAsNormal(1))
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "merrillTreatAggAsNormal", "Once each combat, treat 1 aggravated damage as normal")));

        // Meshenka (200980): [vic] cards cost -1 blood
                add(cards, CardBuilder.create("200980")
                        .name("Meshenka (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ANI AUS VIC")
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200980", "vic", false)));

        add(cards, CardBuilder.create("200981")
                        .name("Michael diCarlo (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf qui CEL"));

        // Michael Luther (200982): lock during referendum to force a Camarilla vampire's votes/ballots; draw 1 & discard down when entering combat
                add(cards, CardBuilder.create("200982")
                        .name("Michael Luther (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pre")
                        .providedGameAction(VampireWave10IFactories.michaelLockForceCamarillaVotes())
                        .providedGameAction(VampireWave10IFactories.michaelCombatDraw()));

        add(cards, CardBuilder.create("200983")
                        .name("Michaela (G5)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS FOR PRE VAL")
                        .providedGameAction(VampireWave9EFactories.michaelaCancelGrappleOrAim()));

        add(cards, CardBuilder.create("201644")
                        .name("Mickey Wheeler (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani cel for pro")
                        .attributeEffect(VampireWave8EFactories.mickeyStrengthVsOlder()));

        add(cards, CardBuilder.create("200984")
                        .name("Mictlantecuhtli (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre pro ANI FOR POT THA")
                        .strength(2)
                        .combatModifier(CryptCombatEffects.immuneToWeaponDamage())
                        .trigger(CryptBloodHuntTriggers.mictlantecuhtliDiablerieTrigger()));

                add(cards, CardBuilder.create("200985")
                        .name("Midget (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pre DEM")
                        .infernal()
                        .combatModifier(CryptCombatEffects.suppressAnimalRetainersWhileActingOrInCombat()));
    }

    /**
     * Registers part 6 of CryptCardsKtoM (51 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart6(Map<String, Card> cards) {
        // Miguel Cordovera (200986): during predator's minion phase, predator can burn 1 pool to unlock and take control until end of minion phase; +1 bleed
        add(cards, CardBuilder.create("200986")
                        .name("Miguel Cordovera (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DOM POT THA")
                        .bleed(2)
                        .providedGameAction(VampireWave13EFactories.miguelPredatorBorrow())
                        .trigger(VampireWave13EFactories.miguelReturnControlTrigger()));

        // Miguel Santo Domingo (200987): during bleed, burn 1 blood to give another controlled acting Sabbat vampire +1 bleed
                add(cards, CardBuilder.create("200987")
                        .name("Miguel Santo Domingo (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for POT PRE")
                        .providedGameAction(VampireWave10DFactories.miguelBoostSabbatBleed()));

        add(cards, CardBuilder.create("200988")
                        .name("Mikael Birkholm (G6)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for pot PRE TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .attributeEffect(Attributes.HAND_SIZE, 1)
                        .providedGameAction(VampireWave8DFactories.mikaelSearchAimAbility()));

        // Miller Delmardigan, Teacher of Bahari (200989): [cel] cards cost -1 blood; +1 strength
                add(cards, CardBuilder.create("200989")
                        .name("Miller Delmardigan, Teacher of Bahari (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus pro CEL PRE")
                        .strength(2)
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200989", "cel", false)));

        add(cards, CardBuilder.create("200990")
                        .name("Milo, The Invisible Horror (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf"));

        add(cards, CardBuilder.create("201605")
                        .name("Milton Fox (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pre pro"));

        add(cards, CardBuilder.create("200991")
                        .name("Mimir (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("dom ANI FOR PRO THA")
                        .bleed(2)
                        .immuneToOtherPlayerMasters());

        add(cards, CardBuilder.create("201560")
                        .name("Min-seo (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel"));

        // Mina Grotius (200992): predator/prey vampire burned -> +3 blood; once/action burn 1 blood for +1 bleed
                add(cards, CardBuilder.create("200992")
                        .name("Mina Grotius (G3)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .disciplines("cel FOR NEC")
                        .trigger(CryptCardHelpers.minaGrotiusBurnGainBloodTrigger())
                        .providedGameAction(VampireWave10DFactories.minaBurnBloodForBleed()));

        add(cards, CardBuilder.create("200993")
                        .name("Miranda Sanova (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus obf pot CEL PRE")
                        .actionModifier(CryptInterceptModifiers.blockerClanInterceptDelta("Brujah", -1, true))
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "mirandaBrujahInterceptPenalty", "Other Brujah get -1 intercept blocking Miranda")));

        add(cards, CardBuilder.create("200994")
                        .name("Mirembe Kabbada (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani PRO SER"));

                add(cards, CardBuilder.create("200995")
                        .name("Miriam Benyona (G2)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for obe AUS")
                        .scarce()
                        .rescueOtherCostDelta(-1)
                        .providedGameAction(VampireWave12AFactories.miriamUnlockMoveBlood()));

        add(cards, CardBuilder.create("200996")
                        .name("Misrak (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("200997")
                        .name("Missy Shillingford (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Pittsburgh")
                        .disciplines("obf pre AUS SER"));

        add(cards, CardBuilder.create("200998")
                        .name("Mister Schwartz (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for obf NEC THN"));

        add(cards, CardBuilder.create("200999")
                        .name("Mistress Fanchon (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("AUS CEL DOM OBF THA VIC")
                        .bleed(3));

                add(cards, CardBuilder.create("201000")
                        .name("Mitchell, The Headhunter (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pot")
                        .beingRescuedCostDelta(1));

        // Mithras (201001): +2 votes; once/action burn 2 blood reflex to cancel younger vampire's reaction card; +2 bleed; +1 strength
                add(cards, CardBuilder.create("201001")
                        .name("Mithras (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(11)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("DOM FOR POT PRE QUI")
                        .bleed(3)
                        .strength(2)
                        .referendumModifier(CryptReferendumModifiers.flatVoteBonus(2))
                        .providedGameAction(VampireWave10IFactories.mithrasCancelYoungerReaction()));

        add(cards, CardBuilder.create("201645")
                        .name("Mithras (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(11)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("DOM FOR POT PRE THA")
                        .bleed(3)
                        .strength(2));

        add(cards, CardBuilder.create("201002")
                        .name("Mitru the Hunter (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for CEL OBF PRO")
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201002", "cel", false)));

        add(cards, CardBuilder.create("201561")
                        .name("Mkhokheli (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cape Town")
                        .disciplines("aus cel for PRE"));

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
                        .providedGameAction(CryptCardHelpers.pollingDiscardForVote(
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
                        .strength(2)
                        .referendumModifier(CryptReferendumModifiers.mollyPreyNonCamarillaBonus())
                        .actionModifier(CryptBleedStealthModifiers.mollyPreyNonCamarillaBleed()));

        add(cards, CardBuilder.create("201003")
                        .name("Monica Chang (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("dom tha"));

        add(cards, CardBuilder.create("201723")
                        .name("Monica Giovanni (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS FOR OBL"));

        add(cards, CardBuilder.create("201004")
                        .name("Monique (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus for pro"));

        add(cards, CardBuilder.create("201005")
                        .name("Monique Kim (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel"));

        // Montano (201006): [obt] cards cost -1 blood; burn 1 blood to give controlled acting minion +1 stealth (even locked/torpor); +1 bleed
                add(cards, CardBuilder.create("201006")
                        .name("Montano (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(11)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("ANI DOM FOR OBT POT")
                        .bleed(2)
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201006", "obt", false))
                        .providedGameAction(VampireWave10FFactories.montanoBurnBloodForStealth()));

        add(cards, CardBuilder.create("201007")
                        .name("Montecalme (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("obt AUS CEL DOM PRE")
                        .providedGameAction(VampireWave9CFactories.montecalmeBurnLocationPolitical()));

        // Monty Coven (201008): after burning a titled vampire, become Bishop (or Priscus if >= 3 votes)
                add(cards, CardBuilder.create("201008")
                        .name("Monty Coven (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for pre CEL OBF QUI")
                        .trigger(CryptCardHelpers.montyCovenTitledBurnTrigger())
                        .providedGameAction(VampireWave9FFactories.montyBecomeBishop())
                        .providedGameAction(VampireWave9FFactories.montyBecomePriscus()));

        add(cards, CardBuilder.create("201724")
                        .name("Mora, the Death Seer (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani AUS FOR OBL")
                        .bleed(2)
                        .providedGameAction(GameActionDefinitionBuilder.create("201724:recycle")
                                .name("Mora: Move Ash Heap Library Card to Bottom of Library")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().phase() != Phase.DISCARD
                                            || !isActivePlayer().test(game, subject)) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.MORA_RECYCLE_ROUND, -1) == round) {
                                        return false;
                                    }
                                    return game.views().anyMatch(v ->
                                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                    && subject.id().equals(v.controllerId())
                                                    && v.optionalCard().map(c -> !c.isCrypt()).orElse(false));
                                })
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.ASH_HEAP)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                        && av.controllerId().equals(v.controllerId())
                                                        && v.optionalCard().map(c -> !c.isCrypt()).orElse(false))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(mora ->
                                        actionView.optionalId(Attributes.TARGET_CARD)
                                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                .ifPresent(card -> {
                                                    PlayerView ctrl = game.view().player(mora.controllerId());
                                                    int bottomIdx = ctrl.library().stream()
                                                            .mapToInt(v -> v.optionalInteger(Attributes.INDEX, 0))
                                                            .max()
                                                            .orElse(-1) + 1;
                                                    card.set(Attributes.INDEX, bottomIdx);
                                                    card.moveTo(Region.LIBRARY);
                                                    mora.set(Attributes.MORA_RECYCLE_ROUND,
                                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                                    game.reconcile();
                                                })))));

        add(cards, CardBuilder.create("201009")
                        .name("Mordechai Ben-Nun (G5)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI AUS FOR NEC")
                        .intercept(1));

        add(cards, CardBuilder.create("201010")
                        .name("Morel (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DEM OBF"));

        add(cards, CardBuilder.create("201011")
                        .name("Morlock (G4)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf FOR NEC THN")
                        .blackHand()
                        .bleed(2));

        add(cards, CardBuilder.create("201012")
                        .name("Morrow the Sage (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel vic OBF PRO")
                        .gameAction(VampireAbilityFactories.burnBloodForStealth(
                                "201012", "Morrow the Sage", 2, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201013")
                        .name("Mosfair (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom tha")
                        .blackHand());

        add(cards, CardBuilder.create("201014")
                        .name("Mouse (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani"));

        add(cards, CardBuilder.create("201015")
                        .name("Mowgli (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani cel FOR PRO"));

        add(cards, CardBuilder.create("201016")
                        .name("Mr. Noir (G4)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for obe")
                        .scarce());

        // Muaziz, Archon of Ulugh Beg (201017): no Blood Hunt; +1 stealth on each action (VampireActionRules)
                add(cards, CardBuilder.create("201017")
                        .name("Muaziz, Archon of Ulugh Beg (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom for THA")
                        .cannotCallBloodHunt()
                        .actionModifier(CryptBleedStealthModifiers.flatStealth(1)));

        add(cards, CardBuilder.create("201018")
                        .name("Mugur Sabau (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Pittsburgh")
                        .disciplines("vic CEL NEC OBF PRO"));

        add(cards, CardBuilder.create("201019")
                        .name("Muhandis (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for qui AUS CEL PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201020")
                        .name("Muhsin Samir (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot DOM THA"));

        add(cards, CardBuilder.create("201021")
                        .name("Mukhtar Bey (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cairo")
                        .disciplines("obf pot FOR PRE QUI"));

        // Murat (201022): combat cards requiring [ser] cost Ministries +1 blood when in combat with Murat
                add(cards, CardBuilder.create("201022")
                        .name("Murat (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Istanbul")
                        .disciplines("ser OBF POT")
                        .costModifier(VampireWave12CFactories.muratSerpentisCombatSurcharge()));

        add(cards, CardBuilder.create("201023")
                        .name("Muricia (G4)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI PRE SPI")
                        .sterile()
                        .strength(2));

        add(cards, CardBuilder.create("201024")
                        .name("Muriel Foucade (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus DEM")
                        .strength(2));

        add(cards, CardBuilder.create("201025")
                        .name("Muse (G2)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for mel")
                        .intercept(-1));

        add(cards, CardBuilder.create("201027")
                        .name("Mustafa Rahman (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom"));

        add(cards, CardBuilder.create("201026")
                        .name("Mustafa, The Heir (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Istanbul")
                        .disciplines("cel dom FOR PRE")
                        .providedGameAction(GameActionDefinitionBuilder.create("201026:force_vote")
                                .name("Mustafa, The Heir: Force Vote")
                                .use()
                                .assignable(vampireOfClan("Toreador"))
                                .usable((game, provider, subject) -> {
                                    if (provider == null
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || provider.isContested()
                                            || subject == null
                                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject.isContested()
                                            || !isVampire().test(game, subject)
                                            || !hasClan("Toreador").test(game, subject)
                                            || provider.controllerId().equals(subject.controllerId())
                                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return false;
                                    }
                                    int mustafaCap = provider instanceof CardView cv ? cv.capacity()
                                            : provider instanceof MinionView mv ? mv.capacity() : 0;
                                    int toreadorCap = subject instanceof CardView cv ? cv.capacity()
                                            : subject instanceof MinionView mv ? mv.capacity() : 0;
                                    if (toreadorCap <= mustafaCap) {
                                        return false;
                                    }
                                    return game.view().currentReferendum()
                                            .filter(ref -> ref.state() == ReferendumState.POLLING)
                                            .filter(ref -> !ref.hasUsedPollingAbility(subject.id(), "201026:force_vote"))
                                            .filter(ref -> ref.availableVotesForMinion(provider) > 0
                                                    || ref.availableBallotsForMinion(provider) > 0)
                                            .isPresent();
                                })
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(subject -> {
                                    StandardGameActions.paySubjectBlood(av, 1);
                                    if (provider instanceof CardView cv) {
                                        cv.gainBlood(1);
                                    } else if (provider instanceof MinionView mv) {
                                        mv.gainBlood(1);
                                    }
                                    game.view().currentReferendum().ifPresent(ref -> {
                                        ref.setForcedVoteController(provider.id(), subject.controllerId(), "Mustafa, The Heir");
                                        ref.markPollingAbilityUsed(subject.id(), "201026:force_vote");
                                    });
                                })))));

        add(cards, CardBuilder.create("201028")
                        .name("Myrna Goldman (G6)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI DOM MYT OBT")
                        .bleed(2));
    }
}
