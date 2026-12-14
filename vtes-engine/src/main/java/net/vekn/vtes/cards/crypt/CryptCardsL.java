package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.cards.library.LibraryCardSupport;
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
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMerged;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.hasMatchingHandCard;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.isControlledAnimalRetainerOnVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.leandroOtherUnlockChoiceTrigger;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.lucinaUnlockEdgeBloodTrigger;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.matchingHandCardArgument;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsL, 112 cards).
 */
public final class CryptCardsL {

    private CryptCardsL() {
    }

    /**
     * Registers part 1 of CryptCardsL (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200800")
                        .name("L'\u00c9puisette (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel pro")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Toreador", 1)));

        add(cards, CardBuilder.create("200801")
                        .name("La Viuda Blanca (G6)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for obf AUS NEC")
                        .gameAction(laViudaDrawTwoAction()));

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
                        .disciplines("AUS DOM FOR NEC POT")
                        .providedGameAction(ladyConstanciaDiscardReplaceFromAshHeap()));

        add(cards, CardBuilder.create("201643")
                        .name("Lady Scarlett Churchill (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for PRE")
                        .playAsClan("Toreador")
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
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
                        .providedGameAction(CryptCardHelpers.preStrikeAggravatedHandAction(
                                "201516:agg_hand",
                                "Lady Vadislava: Burn 1 Blood for Aggravated Hand Strikes This Round")));

        add(cards, CardBuilder.create("200805")
                        .name("Lady Zara Slatikov (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ANI AUS OBF VIC")
                        .combatEffect(CryptCardHelpers.optionalPressEachCombat("200805"))
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200805",
                                "Lady Zara Slatikov: Enter Combat with a Baali (D)",
                                0,
                                0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && hasClan("Baali").test(actor.game(), target))));

        add(cards, CardBuilder.create("200806")
                        .name("Laecanus (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obt pre CEL")
                        .frenzyImmune()
                        .combatEffect(CombatEffectDefinition.builder("200806:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .pressGrant(PressGrant.builder("200806:press_end")
                                        .direction(PressDirection.END)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())));

        add(cards, CardBuilder.create("200807")
                        .name("Laika (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("chi obf vic ANI AUS")
                        .gameAction(laikaRangedStrike()));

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
                        .providedGameAction(lambachAggHandStrike()));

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
                        .gameAction(lambachAdvSearchEyeOfHazimel())
                        .providedGameAction(lambachAdvMergedPostActionUnlock()));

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
                        .disciplines("for VAL")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200813",
                                "Langa: Enter Combat with Another Methuselah's Vampire (D)",
                                0,
                                0,
                                (actor, target) -> isVampire().test(actor.game(), target))));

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
                                            || subject == null || !provider.controllerId().equals(subject.id())
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                            || game.view().currentWindow() == GameWindow.PAY_COST
                                            || game.view().currentGameAction().isPresent()
                                            || game.view().currentCombat().isPresent()) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null
                                            || action.actionKind() != ActionKind.BLEED
                                            || !provider.id().equals(action.actingMinionId())
                                            || !isPreResolutionBleedState(action.state())
                                            || !action.impulsePlayerId().map(subject.id()::equals).orElse(true)
                                            || action.id().equals(provider.optionalId(Attributes.LARISSA_BLEED_ACTION_ID).orElse(null))) {
                                        return false;
                                    }
                                    return hasMatchingHandCard(game, subject.id(),
                                            card -> card.get(Disciplines.ANIMALISM) != null);
                                })
                                .argument(matchingHandCardArgument(card -> card.get(Disciplines.ANIMALISM) != null))
                                .evaluate((game, actionView) -> {
                                    View provider = actionView.provider().orElse(null);
                                    ActionView action = game.view().mandatoryCurrentAction();
                                    if (provider == null || action == null) {
                                        return;
                                    }
                                    PlayerView ctrl = game.view().player(provider.controllerId());
                                    actionView.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                                            .ifPresent(card -> {
                                                if (ctrl != null) {
                                                    ctrl.discardCard(card.as(CardView.class));
                                                    GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                                                } else {
                                                    card.moveTo(Region.ASH_HEAP);
                                                }
                                            });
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
                        .gameAction(CryptCardHelpers.burnBloodForIntercept(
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
                        .bleed(2)
                        .providedGameAction(laszloSilenceYoungerVampire())
                        .referendumModifier(laszloSilencedVampireModifier()));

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

        add(cards, CardBuilder.create("200819")
                        .name("L\u00e1z\u00e1r Dobrescu (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for")
                        .gameAction(lazarMoveUncontrolledBlood()));

        add(cards, CardBuilder.create("200820")
                        .name("Lazarus (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel pot AUS DOM THA")
                        .combatEffect(lazarusRangedStrike()));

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
                        .combatEffect(lazarusAdvManeuver())
                        .gameAction(lazarusAdvMergedPress()));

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

        add(cards, CardBuilder.create("200824")
                        .name("Le Dinh Tho (G2)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom NEC")
                        .scarce()
                        .gameAction(leDinhThoDiscardHandCard())
                        .providedGameAction(leDinhThoChooseHandDiscard())
                        .actionModifier(CryptCardHelpers.standardHuntStealth(-1)));

        add(cards, CardBuilder.create("200825")
                        .name("Leaf \"Potter116\" Pankowski (G4)")
                        .type("Imbued")
                        .clan("Redeemer")
                        .capacity(4)
                        .group(4)
                        .disciplines("inn red viz")
                        .gameAction(leafDiscardGainConviction()));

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
                        .providedGameAction(leandroUnlockChoice())
                        .trigger(leandroOtherUnlockChoiceTrigger()));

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
                        .referendumModifier(legbaForbidOtherMinistries())
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "legbaBlockOtherMinistries", "Other Methuselahs' Ministries cannot vote/ballot in Legba's referendums")));

        add(cards, CardBuilder.create("200829")
                        .name("Leila Monroe (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt pre")
                        .gameAction(leilaConvertAnarch()));
    }

    /**
     * Registers part 2 of CryptCardsL (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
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

        add(cards, CardBuilder.create("200830")
                        .name("Lena Rowe (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus obf pre")
                        .cannotReceiveTitle()
                        .trigger(lenaRoweNoTitleTrigger()));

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
                                        .variableBloodCost((game, action) -> 1)
                                        .resolveAction((game, action) -> {
                                            View actor = action.actingMinion();
                                            PlayerView ctrl = action.actingPlayer();
                                            if (actor == null || ctrl == null) {
                                                return;
                                            }
                                            View handCard = action.optionalId(Attributes.TARGET_CARD)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                            && ctrl.id().equals(c.ownerId()))
                                                    .orElse(null);
                                            View ashCard = action.optionalId(Attributes.TARGET_CARD_2)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                            && ctrl.id().equals(c.ownerId())
                                                            && c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                                    .orElse(null);
                                            if (handCard == null || ashCard == null) {
                                                return;
                                            }
                                            ctrl.discardCard(handCard.as(CardView.class));
                                            ashCard.set(Attributes.INDEX, ctrl.hand().size());
                                            ashCard.moveTo(Region.HAND);
                                            ctrl.reconcile();
                                            game.reconcile();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        inPhase(Phase.MINION),
                                        isActivePlayer(),
                                        readyWithBlood(1),
                                        (game, subject) -> subject != null
                                                && !subject.isContested()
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
                        .disciplines("cel pro")
                        .trigger(leoWashingtonOpposingManeuverTrigger()));

        add(cards, CardBuilder.create("200832")
                        .name("Leon (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for")
                        .actionModifier(CryptCardHelpers.blockerClanInterceptDelta("Gangrel antitribu", -1, false)));

        add(cards, CardBuilder.create("200833")
                        .name("Lernean (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("for pro AUS CEL DOM THA")
                        .gameAction(lerneanAdditionalStrike()));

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

        add(cards, CardBuilder.create("201762")
                        .name("Lika, The Purger (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pot")
                        .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("200835")
                        .name("Lille Haake (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("nec pre AUS DOM THA")
                        .providedGameAction(lilleMasterDiscardCard())
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadySect(Sect.SABBAT, 1)));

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
                        .disciplines("aus cel pre tha")
                        .actionModifier(linJunTorporPredatorThaBleed()));

        add(cards, CardBuilder.create("200838")
                        .name("Lindsay Yates (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus for pre CEL"));

        add(cards, CardBuilder.create("200839")
                        .name("Lisa Noble (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani")
                        .attributeEffect(lisaNobleRound1StrengthPenalty()));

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

        add(cards, CardBuilder.create("200842")
                        .name("Lisette Vizquel (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pro DOM POT")
                        .actionModifier(CryptCardHelpers.interceptOnActionKind(ActionKind.DIABLERIE, 1)));

        add(cards, CardBuilder.create("200843")
                        .name("Lithrac (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for thn OBF")
                        .trigger(CryptCardHelpers.controllerBloodHuntBonusVotesTrigger("200843", "Lithrac", 2))
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.ENTER_COMBAT, 1)));

        add(cards, CardBuilder.create("200844")
                        .name("Little Tailor of Prague (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dem ANI AUS VIC")
                        .bleed(2)
                        .costModifier(littleTailorCostModifier()));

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
                        .disciplines("inn red")
                        .noEnterPlayConviction());

        add(cards, CardBuilder.create("200847")
                        .name("Lizette (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot ANI CEL CHI FOR PRO")
                        .combatEffect(CryptCardHelpers.preventOneDamageEachCombat("200847"))
                        .gameAction(lizetteBleedBurnBlood()));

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
                        .blackHand()
                        .costModifier(lordAaronFrenzyCostModifier()));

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
                                        .requiredClan("Gangrel")
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            View actor = action.actingMinion();
                                            PlayerView actorPlayer = action.actingPlayer();
                                            View chosen = action.targetCard().orElse(null);
                                            if (actor == null || actorPlayer == null) {
                                                return;
                                            }
                                            if (chosen != null
                                                    && chosen.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                    && actorPlayer.id().equals(chosen.ownerId())
                                                    && isLordAshtonEligibleDiscipline(actor, chosen)) {
                                                chosen.moveTo(Region.IN_PLAY);
                                                actor.attachView(chosen);
                                                actor.reconcile();
                                            }
                                            actorPlayer.reconcile();
                                            actorPlayer.shuffle(actorPlayer.library());
                                            game.reconcile();
                                        }))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.LIBRARY)
                                        .candidates(av -> av.subject().map(actor -> {
                                            PlayerView ctrl = av.game().view().player(actor.controllerId());
                                            if (ctrl == null) {
                                                return List.<UUID>of();
                                            }
                                            return ctrl.library().stream()
                                                    .filter(c -> isLordAshtonEligibleDiscipline(actor, c))
                                                    .map(View::id)
                                                    .toList();
                                        }).orElse(List.of()))
                                        .build())
                                .assignable(vampireOfClan("Gangrel"))
                                .usable((game, provider, subject) -> {
                                    if (game == null
                                            || provider == null
                                            || subject == null
                                            || provider.id().equals(subject.id())
                                            || !isReady().test(game, provider)
                                            || provider.isContested()
                                            || !inPhase(Phase.MINION).test(game, subject)
                                            || !isActivePlayer().test(game, subject)
                                            || !isReadyAndUnlocked().test(game, subject)) {
                                        return false;
                                    }
                                    PlayerView ctrl = game.view().player(subject.controllerId());
                                    return ctrl != null && ctrl.library().stream()
                                            .anyMatch(c -> isLordAshtonEligibleDiscipline(subject, c));
                                })));

        add(cards, CardBuilder.create("200854")
                        .name("Lord Ephraim Wainwright (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre AUS THA")
                        .trigger(ephraimRetrieveStashedCopyTrigger())
                        .providedGameAction(ephraimSearchActionCopy()));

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
                        .actionModifier(CryptCardHelpers.cannotBeBlockedByAllies()));

        add(cards, CardBuilder.create("201517")
                        .name("Lord Leopold Valdemar (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("cel dom obf OBT POT")
                        .combatEffect(leopoldRangedStealStrike()));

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
                        .costModifier(lordTremereThaDiscount())
                        .providedGameAction(lordTremereLockOrUnlock()));

        add(cards, CardBuilder.create("200857")
                        .name("Lord Vauxhall (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("DOM OBT POT THA"));
    }

    /**
     * Registers part 3 of CryptCardsL (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200858")
                        .name("Lorenzo Detuono (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dem DOM NEC POT")
                        .redList()
                        .trigger(lorenzoStealTargetTrigger())
                        .providedGameAction(lorenzoStealOpposingMinion()));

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
                        .strength(2)
                        .cannotPlayReactionCards()
                        .cannotHaveEquipmentOrRetainers()
                        .cannotManeuverToLong()
                        .cannotPressToEnd()
                        .combatEffect(CombatEffectDefinition.builder("200859:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .additionalStrikes(1)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    if (combat.canGainLimitedAdditionalStrike(s)) {
                                        combat.addLimitedAdditionalStrikes(s, 1);
                                    }
                                }))
                                .pressGrant(PressGrant.builder("200859:press")
                                        .mandatory()
                                        .direction(PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .actionModifier(lorrieNonHuntExtraPoolCheck())
                        .trigger(lorrieNonHuntExtraPoolPayTrigger()));

        add(cards, CardBuilder.create("200860")
                        .name("Louhi (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("pro ANI AUS DEM OBF THA")
                        .providedGameAction(louhiCancelPredatorAction()));

        add(cards, CardBuilder.create("200861")
                        .name("Louis de Maisonneuve (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom obf FOR"));

        add(cards, CardBuilder.create("200862")
                        .name("Louis Fortier (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom for obf pre"));

        add(cards, CardBuilder.create("200863")
                        .name("Louis Fortier (G4 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("aus dom for obf pre")
                        .advanced()
                        .attributeEffect(mergedDisciplineLevelUpEffect(
                                Disciplines.DOMINATE, "Louis Fortier (ADV) [MERGED: +1 dom]"))
                        .attributeEffect(mergedDisciplineLevelUpEffect(
                                Disciplines.PRESENCE, "Louis Fortier (ADV) [MERGED: +1 pre]")));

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
                        .disciplines("for CEL PRE PRO")
                        .attributeEffect(luandaOrunStrengthBonus()));

        add(cards, CardBuilder.create("200865")
                        .name("Lubomira Hradok (G5)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("OBF")
                        .blackHand()
                        .trigger(lubomiraTitledTargetSkipUnlockTrigger()));

        add(cards, CardBuilder.create("200866")
                        .name("Luc (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dem vic OBF")
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.DIABLERIE, 1))
                        .gameAction(lucHandSizeAction()));

        add(cards, CardBuilder.create("200867")
                        .name("Luca Italicus (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Philadelphia")
                        .disciplines("tha DOM FOR NEC OBT POT")
                        .gameAction(lucaRound2Strike()));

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
                        .actionModifier(lucasSkipBlockLock())
                        .trigger(lucasBlockUnlockReadyTrigger())
                        .providedGameAction(lucasBurnBloodStayUnlocked()));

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
                        .combatEffect(lucianStealEquipmentStrike())
                        .gameAction(lucianChooseStealEquipmentStrike()));

        add(cards, CardBuilder.create("200871")
                        .name("Lucian, the Perfect (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ANI AUS DOM OBF POT PRE")
                        .bleed(4)
                        .combatModifier(lucianThePerfectCombatModifier()));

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
                                            || game.view().phase() != Phase.DISCARD
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                            || game.view().currentWindow() == GameWindow.PAY_COST
                                            || game.view().currentGameAction().isPresent()) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.LUCIANO_MOVE_ROUND, -1) == round) {
                                        return false;
                                    }
                                    return game.views()
                                            .filter(v -> isControlledAnimalRetainerOnVampire(game, subject.id(), v))
                                            .anyMatch(ret -> {
                                                UUID hostId = ret.optionalId(Attributes.ATTACHED_TO).orElse(null);
                                                return game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                                        && subject.id().equals(v.controllerId())
                                                        && CardRequirements.isVampire().test(game, v)
                                                        && !v.id().equals(hostId)
                                                        && !v.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value());
                                            });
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
                                                            && !v.id().equals(currentHostId)
                                                            && !v.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value())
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
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    View destVampire = actionView.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (retainer != null && destVampire != null
                                            && !destVampire.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                                        LibraryCardSupport.transferEquipmentOrRetainer(game, retainer, destVampire);
                                        int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                        provider.set(Attributes.LUCIANO_MOVE_ROUND, round);
                                        game.reconcile();
                                    }
                                })));

        add(cards, CardBuilder.create("200872")
                        .name("Lucina (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel pro AUS PRE")
                        .attributeEffect(lucinaYoungerVampStrengthBonus())
                        .trigger(lucinaUnlockEdgeBloodTrigger()));

        add(cards, CardBuilder.create("200873")
                        .name("Lucinde, Alastor (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("obf pot tha DOM FOR PRE")
                        .gameAction(lucindeEnterCombatAction())
                        .providedGameAction(lucindeUnlockBurnEdgeForBlood()));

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
                        .providedGameAction(lucindeMarkVampire())
                        .providedGameAction(lucindeEnterCombatMarked("201700:enter_combat_marked"))
                        .gameAction(lucindeEnterCombatMarked("201700:self_enter_combat_marked")));

        add(cards, CardBuilder.create("200874")
                        .name("Lucita (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pot DOM FOR OBT")
                        .actionModifier(CryptCardHelpers.youngerSectBlockerInterceptDelta(Sect.SABBAT, -1)));

        add(cards, CardBuilder.create("200875")
                        .name("Lucita (G2 ADV)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pot DOM FOR OBT")
                        .advanced()
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.ARCHBISHOP, "Lucita (ADV) [MERGED: Archbishop of Aragon]"))
                        .attributeEffect(CryptCardHelpers.mergedCityEffect(
                                "Aragon", "Lucita (ADV) [MERGED: Archbishop of Aragon]"))
                        .gameAction(lucitaAdvCancelReaction()));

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
                        .disciplines("AUS DOM POT PRE THA")
                        .trigger(lucubratioBlockUnlockReadyTrigger())
                        .providedGameAction(lucubratioDiscardAusStayUnlocked()));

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
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("200879", "ani", false)));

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
                        .disciplines("CEL OBF PRO")
                        .trigger(lukeFellowsUnlockAfterBleedTrigger()));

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
                        .providedGameAction(lunaRemovePoliticalForVotes()));

        add(cards, CardBuilder.create("200886")
                        .name("Lupe \"Cabbie22\" Droin (G4)")
                        .type("Imbued")
                        .clan("Defender")
                        .capacity(4)
                        .group(4)
                        .disciplines("def ven")
                        .gameAction(lupeVehicleStealthOrIntercept()));

        add(cards, CardBuilder.create("200887")
                        .name("Lupo (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot"));
    }

    /**
     * Registers part 4 of CryptCardsL (7 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200888")
                        .name("Lupo Giovanni (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom pot pre NEC")
                        .providedGameAction(lupoUnlockGiovanniBlood()));

        add(cards, CardBuilder.create("200889")
                        .name("Luther (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for obt pro ANI")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Pander", 1)));

        add(cards, CardBuilder.create("200890")
                        .name("Lutz von Hohenzollern (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("pot AUS DEM OBF PRE")
                        .bleed(3)
                        .trigger(lutzReferendumPreyBurnPoolTrigger()));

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
                        .gameAction(CryptCardHelpers.burnBloodForStealth(
                                "200891", "Lydia, Grand Praetor", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200893")
                        .name("Lynn Thompson (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot")
                        .trigger(lynnThompsonNoHavenTrigger()));

        add(cards, CardBuilder.create("201764")
                        .name("Lyyli Y\u00f6syd\u00e4n (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for obl POT")
                        .path("Power and the Inner Voice"));
    }

private static final Set<CombatRange> BOTH_RANGES = EnumSet.of(CombatRange.CLOSE, CombatRange.LONG);

/** KRCG card ID for {@code Eye of Hazimel} ({@code Lambach (ADV)} {@code 200811}). */
    private static final String CARD_EYE_OF_HAZIMEL = "100678";

/** Serialized action attribute storing the library copy moved to ash heap by Lord Ephraim Wainwright. */
    private static final String EPHRAIM_STASHED_CARD = "ephraimStashedCard";

/** Combat UUID marker tracking once-per-combat use of {@code Lambach} ({@code 200810}) aggravated hand strikes. */
    private static final String LAMBACH_USED_COMBAT = "lambachUsedCombat";

/** Argument key for controller's uncontrolled vampire receiving blood from {@code Lázár Dobrescu} ({@code 200819}). */
    public static final String LAZAR_DEST_UNCONTROLLED = "lazarDestUncontrolled";

/** Argument key for prey's uncontrolled crypt card targeted by {@code Lázár Dobrescu} ({@code 200819}). */
    public static final String LAZAR_SOURCE_UNCONTROLLED = "lazarSourceUncontrolled";

/** Choice argument key for {@code Leandro} ({@code 200826}) unlock-phase penalty choice. */
    public static final String LEANDRO_CHOICE = "leandroChoice";

/** Player boolean flag indicating {@code Leandro} ({@code 200826}) unlock-phase choice is pending. */
    public static final String LEANDRO_CHOICE_PENDING = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("leandroChoicePending");

/** Player boolean flag causing loss of all transfers in next influence phase ({@code Leandro} {@code 200826}). */
    public static final String LEANDRO_LOSE_TRANSFERS = "leandroLoseTransfers";

/** Serialized vampire attribute storing the opposing minion UUID eligible for Lorenzo Detuono's steal. */
    private static final String LORENZO_STEAL_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lorenzoStealTarget");

/** Serialized vampire attribute flag marking {@code Lucas Halton} ({@code 200868}) eligible to burn 1 blood to unlock after blocking. */
    private static final String LUCAS_BLOCK_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lucasBlockUnlockReady");

/** Serialized vampire attribute flag marking {@code Lucas Halton} ({@code 200868}) pre-paid block unlock skip. */
    private static final String LUCAS_SKIP_BLOCK_LOCK = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lucasSkipBlockLock");

private static final String LUCAS_USED_TURN = "200868:block_stay_unlocked";

/** Serialized vampire attribute storing chosen equipment UUID for {@code Lucian} ({@code 200870}). */
    private static final String LUCIAN_STEAL_CHOICE = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lucianStealChoice");

/** Serialized vampire attribute flag marking {@code Lucubratio} ({@code 200877}) eligible to discard [aus] to unlock after blocking. */
    private static final String LUCUBRATIO_BLOCK_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lucubratioBlockUnlockReady");

private static final String LUCUBRATIO_USED_TURN = "200877:block_stay_unlocked";

/** Serialized action UUID marker tracking once-per-action use of {@code Lupe "Cabbie22" Droin} ({@code 200886}). */
    private static final String LUPE_USED_ACTION = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lupeUsedAction");

/** Serialized comma-separated UUID marker on {@code Lucinde, Alastor} storing vampires marked this turn. */
    private static final String LUCINDE_MARKED_TARGETS =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lucindeMarkedTargets");

private static final String LUNA_USED_REF_KEY = "usedRef:200885";

private static List<UUID> eligibleLucindeTargets(Game game, View lucinde, UUID actingId) {
        Set<String> marked = parseMarkedTargetIds(lucinde);
        if (marked.isEmpty()) {
            return List.of();
        }
        UUID ctrlId = lucinde.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(actingId))
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> marked.contains(v.id().toString()))
                .map(View::id)
                .toList();
    }

private static TriggerDefinitionBuilder ephraimRetrieveStashedCopyTrigger() {
        return TriggerDefinitionBuilder.create("200854:retrieve_stashed_copy")
                .name("Lord Ephraim Wainwright: Move Stashed Ash-Heap Copy to Hand on Success")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(ephraim -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null) {
                                return;
                            }
                            View actor = action.actingMinion();
                            if (actor == null || !ephraim.id().equals(actor.id())) {
                                return;
                            }
                            action.optionalId(EPHRAIM_STASHED_CARD)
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

/**
     * Builds the library-search ability of {@code Lord Ephraim Wainwright} ({@code 200854}):
     * after Ephraim plays an action card, search your library for another copy of that action card,
     * move it to your ash heap, and shuffle your library; if the action succeeds,
     * Lord Ephraim's {@code ACTION_RESOLVED} trigger moves it to your hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ephraimSearchActionCopy() {
        String actionId = "200854:search_action_copy";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lord Ephraim Wainwright: Search Library for Copy of Action Card")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.provider()
                                .map(ephraim -> findMatchingLibraryCopies(av.game(), ephraim))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentCombat().isEmpty()
                        && !findMatchingLibraryCopies(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(ephraim -> {
                    ActionView activeAction = game.view().currentAction().orElse(null);
                    UUID copyId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (activeAction == null || copyId == null || !game.hasView(copyId)) {
                        return;
                    }
                    View copy = game.getView(copyId);
                    if (copy.optionalEnum(Attributes.REGION, Region.class, null) != Region.LIBRARY) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(ephraim.controllerId());
                    copy.moveTo(Region.ASH_HEAP);
                    ctrl.reconcile();
                    ctrl.shuffle(ctrl.library());
                    activeAction.set(EPHRAIM_STASHED_CARD, copy.id());
                }));
    }

private static List<UUID> findLibraryCardsById(Game game, UUID playerId, String cardId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.library().stream()
                .filter(c -> cardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .toList();
    }

private static List<UUID> findMatchingLibraryCopies(Game game, View ephraim) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || !ephraim.id().equals(action.actingMinionId())
                || !isPreResolutionBleedState(action.state())
                || action.optionalId(EPHRAIM_STASHED_CARD).isPresent()) {
            return List.of();
        }
        String actionCardId = action.optionalCardId().orElse(null);
        UUID sourceCardId = action.sourceCardId().orElse(null);
        if (actionCardId == null || sourceCardId == null || !game.hasView(sourceCardId)) {
            return List.of();
        }
        View sourceCard = game.getView(sourceCardId);
        if (sourceCard.optionalEnum(Attributes.REGION, Region.class, null) == Region.IN_PLAY
                || !isActionCategoryLibraryCard(sourceCard)) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ephraim.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.library().stream()
                .filter(c -> actionCardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(c -> !sourceCardId.equals(c.id()))
                .map(CardView::id)
                .toList();
    }

    private static boolean isActionCategoryLibraryCard(View cardView) {
        return cardView != null && cardView.optionalCard().map(card -> {
            if (card.isCrypt()) {
                return false;
            }
            String type = card.get(Card.TYPE);
            if (type == null) {
                return false;
            }
            return Arrays.stream(type.split("/"))
                    .map(String::trim)
                    .anyMatch(t -> "Action".equalsIgnoreCase(t)
                            || "Political Action".equalsIgnoreCase(t)
                            || "Ally".equalsIgnoreCase(t)
                            || "Equipment".equalsIgnoreCase(t)
                            || "Retainer".equalsIgnoreCase(t));
        }).orElse(false);
    }

private static List<UUID> findOpponentNonCamarilla(Game game, View lucinde) {
        UUID ctrlId = lucinde.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> !CardRequirements.hasSect(Sect.CAMARILLA).test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherPlayersWithHand(Game game, UUID actorCtrl) {
        if (game.view().players() == null) {
            return List.of();
        }
        return game.view().players().stream()
                .filter(p -> !p.isOusted() && !p.id().equals(actorCtrl) && !p.hand().isEmpty())
                .map(View::id)
                .toList();
    }

private static List<UUID> findOwnUncontrolledVampires(Game game, View lazar) {
        UUID ctrlId = lazar.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findPreyIfEligibleForLazar(Game game, View lazar) {
        PlayerView ctrl = game.view().player(lazar.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        if (findPreyUncontrolledWithBlood(game, lazar).isEmpty()
                || findOwnUncontrolledVampires(game, lazar).isEmpty()) {
            return List.of();
        }
        return List.of(prey.id());
    }

private static List<UUID> findPreyUncontrolledWithBlood(Game game, View lazar) {
        PlayerView ctrl = game.view().player(lazar.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard().map(Card::isCrypt).orElse(true))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

private static boolean isPoliticalActionCard(View v) {
        return v.optionalCard()
                .map(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

/**
     * Builds the draw-cards action of {@code La Viuda Blanca} ({@code 200801}): +1 stealth action
     * to draw up to 2 cards (discarding down afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder laViudaDrawTwoAction() {
        return GameActionDefinitionBuilder.create("200801:draw_cards")
                .name("La Viuda Blanca: Draw Up to 2 Cards (+1 Stealth)")
                .action(ActionDefinition.builder("200801:draw_cards")
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            PlayerView player = action.actingPlayer();
                            String opt = action.optionalString(Attributes.OPTION).orElse("2");
                            int count = "0".equals(opt) ? 0 : ("1".equals(opt) ? 1 : 2);
                            if (count > 0 && player != null) {
                                player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                GameEventHandler.enqueueLibraryDraw(game, player.id(), count);
                            }
                        }))
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(av -> List.of(
                                new ArgumentPromptSpec.OptionItem("2", "Draw 2 cards"),
                                new ArgumentPromptSpec.OptionItem("1", "Draw 1 card"),
                                new ArgumentPromptSpec.OptionItem("0", "Draw 0 cards")))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, s) -> s != null && !game.view().player(s.controllerId()).library().isEmpty()));
    }

/**
     * Builds the discard-phase replacement ability of {@code Lady Constancia} ({@code 200804}):
     * burn The Edge and spend 1 discard phase action to discard 1 card at random from hand and
     * draw its replacement from the other library cards already in your ash heap.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ladyConstanciaDiscardReplaceFromAshHeap() {
        return GameActionDefinitionBuilder.create("200804:discard_replace_ash")
                .name("Lady Constancia: Burn Edge & Discard Action to Replace Random Card from Ash Heap")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a library card in your ash heap to draw as replacement")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.provider().map(constancia -> {
                            PlayerView ctrl = av.game().view().player(constancia.controllerId());
                            if (ctrl == null) {
                                return List.<UUID>of();
                            }
                            return ctrl.ashHeap().stream()
                                    .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                    .map(CardView::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !(subject instanceof PlayerView ctrl)
                            || !ctrl.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.DISCARD
                            || !ctrl.id().equals(game.view().activePlayerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || !ctrl.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                            || ctrl.discardActions() < 1
                            || ctrl.hand().isEmpty()) {
                        return false;
                    }
                    return ctrl.ashHeap().stream()
                            .anyMatch(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(constancia -> {
                    PlayerView ctrl = game.view().player(constancia.controllerId());
                    UUID ashId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (ctrl == null || ashId == null || !game.hasView(ashId)
                            || !ctrl.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                            || ctrl.discardActions() < 1
                            || ctrl.hand().isEmpty()) {
                        return;
                    }
                    View ashCard = game.getView(ashId);
                    if (ashCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                            || !ctrl.id().equals(ashCard.ownerId())
                            || !ashCard.optionalCard().map(c -> !c.isCrypt()).orElse(false)) {
                        return;
                    }
                    game.view().clearEdge();
                    ctrl.set(Attributes.DISCARD_ACTIONS, ctrl.discardActions() - 1);
                    List<CardView> hand = ctrl.hand();
                    CardView randomDiscard = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                    ctrl.discardCard(randomDiscard);
                    ashCard.set(Attributes.INDEX, ctrl.hand().size());
                    ashCard.moveTo(Region.HAND);
                    ctrl.reconcile();
                    game.reconcile();
                }));
    }

/**
     * Builds the innate ranged strike ability of {@code Laika} ({@code 200807}): burn 1 blood to
     * strike for 2R normal damage.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder laikaRangedStrike() {
        return GameActionDefinitionBuilder.create("200807:strike_2r")
                .name("Laika: Burn 1 Blood to Strike 2R")
                .combat(CombatEffectDefinition.builder("200807:strike_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                "200807:strike",
                                StrikeKind.SPECIAL,
                                2,
                                DamageType.NORMAL,
                                BOTH_RANGES,
                                false,
                                false)))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(laika -> {
                    if (laika.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(laika, 1);
                    }
                }));
    }

/**
     * Builds the referendum-call younger-vampire silence ability of {@code Laszlo Mirac}
     * ({@code 200815}): when Laszlo calls a referendum, choose a younger vampire that cannot cast
     * votes or ballots in that referendum.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder laszloSilenceYoungerVampire() {
        return GameActionDefinitionBuilder.create("200815:silence_younger")
                .name("Laszlo Mirac: Choose Younger Vampire Unable to Vote in This Referendum")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a younger vampire that cannot cast votes or ballots in this referendum")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(laszlo -> {
                            int cap = laszlo.integerValue(Attributes.CAPACITY, 0).value();
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isContested()
                                            && isVampire().test(av.game(), v)
                                            && v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || ref.isBloodHunt()
                            || ref.state() != ReferendumState.PRE_POLLING
                            || ref.callingMinionId().filter(provider.id()::equals).isEmpty()
                            || ref.optionalId(Attributes.LASZLO_SILENCED_VAMPIRE).isPresent()) {
                        return false;
                    }
                    int cap = provider.integerValue(Attributes.CAPACITY, 0).value();
                    return game.views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested()
                                    && isVampire().test(game, v)
                                    && v.integerValue(Attributes.CAPACITY, 0).value() < cap);
                })
                .evaluate((game, av) -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (ref != null && targetId != null && game.hasView(targetId)) {
                        ref.set(Attributes.LASZLO_SILENCED_VAMPIRE, targetId);
                    }
                });
    }

    private static ReferendumModifier laszloSilencedVampireModifier() {
        return new ReferendumModifier() {
            @Override
            public boolean isMinionForbiddenFromVoting(
                    Game game, ReferendumView referendum, View source, View minion) {
                return referendum != null
                        && !referendum.isBloodHunt()
                        && referendum.callingMinionId().filter(source.id()::equals).isPresent()
                        && referendum.optionalId(Attributes.LASZLO_SILENCED_VAMPIRE)
                                .filter(minion.id()::equals)
                                .isPresent();
            }
        };
    }

/**
     * Builds the discard-phase conviction gain ability of {@code Leaf "Potter116" Pankowski}
     * ({@code 200825}): during your discard phase, lock Leaf to gain 1 conviction from your
     * library (shuffle afterward), hand, or ash heap.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder leafDiscardGainConviction() {
        return GameActionDefinitionBuilder.create("200825:discard_gain_conviction")
                .name("Leaf \"Potter116\" Pankowski: Lock to Gain 1 Conviction")
                .use()
                .assignable(isImbued())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Conviction card from your library, hand, or ash heap")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.HAND, Region.ASH_HEAP)
                        .candidates(av -> av.subject().map(leaf -> findConvictionCards(av.game(), leaf.controllerId()))
                                .orElse(List.of()))
                        .build())
                .usable(allOf(
                        inPhase(Phase.DISCARD),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty()
                                && !findConvictionCards(game, subject.controllerId()).isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(leaf -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (cardId == null || !game.hasView(cardId)) {
                        return;
                    }
                    View conv = game.getView(cardId);
                    Region prevReg = conv.optionalEnum(Attributes.REGION, Region.class, null);
                    if ((prevReg != Region.LIBRARY && prevReg != Region.HAND && prevReg != Region.ASH_HEAP)
                            || !leaf.controllerId().equals(conv.ownerId())
                            || !conv.optionalCard()
                                    .map(c -> "Conviction".equalsIgnoreCase(c.get(Card.TYPE)))
                                    .orElse(false)) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(leaf.controllerId());
                    leaf.set(Attributes.LOCKED, true);
                    conv.set(Attributes.CONTROLLER, leaf.controllerId());
                    conv.moveTo(Region.IN_PLAY);
                    leaf.attachView(conv);
                    if (ctrl != null) {
                        ctrl.reconcile();
                        if (prevReg == Region.LIBRARY) {
                            shuffleLibrary(ctrl);
                        } else if (prevReg == Region.HAND) {
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                        }
                    }
                    game.reconcile();
                }));
    }

    private static List<UUID> findConvictionCards(Game game, UUID playerId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        for (CardView c : ctrl.library()) {
            if (c.optionalCard().map(card -> "Conviction".equalsIgnoreCase(card.get(Card.TYPE))).orElse(false)) {
                ids.add(c.id());
            }
        }
        for (CardView c : ctrl.hand()) {
            if (c.optionalCard().map(card -> "Conviction".equalsIgnoreCase(card.get(Card.TYPE))).orElse(false)) {
                ids.add(c.id());
            }
        }
        for (CardView c : ctrl.ashHeap()) {
            if (c.optionalCard().map(card -> "Conviction".equalsIgnoreCase(card.get(Card.TYPE))).orElse(false)) {
                ids.add(c.id());
            }
        }
        return ids;
    }

/**
     * Builds the sect-conversion action of {@code Leila Monroe} ({@code 200829}): {@code +1}
     * stealth directed action to change the sect of a ready Anarch vampire with 0 blood to Sabbat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder leilaConvertAnarch() {
        String actionId = "200829:convert_anarch";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Leila Monroe: Change Bloodless Anarch to Sabbat (+1 Stealth D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View target = action.targetMinion().orElse(null);
                            if (target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || target.isContested()
                                    || !isVampire().test(game, target)
                                    || !hasSect(Sect.ANARCH).test(game, target)
                                    || target.optionalInteger(Attributes.BLOOD, 0) != 0) {
                                return;
                            }
                            target.set(Attributes.SECT, Sect.SABBAT.name());
                            if (target.enumValue(Attributes.TITLE, Title.class, null).value() == Title.BARON) {
                                target.set(Attributes.TITLE, "");
                                target.set(Attributes.CITY, "");
                            }
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready Anarch vampire with 0 blood to convert to Sabbat")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(leila -> findBloodlessAnarchs(av.game(), leila.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findBloodlessAnarchs(game, subject.controllerId()).isEmpty()));
    }

    private static List<UUID> findBloodlessAnarchs(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && !ctrlId.equals(v.controllerId())
                        && isVampire().test(game, v)
                        && hasSect(Sect.ANARCH).test(game, v)
                        && v.optionalInteger(Attributes.BLOOD, 0) == 0)
                .map(View::id)
                .toList();
    }

    private static TriggerDefinitionBuilder leoWashingtonOpposingManeuverTrigger() {
        return TriggerDefinitionBuilder.create("200831:opposing_older_maneuver")
                .name("Leo Washington: Opposing Older Vampire Gets Optional Maneuver Round 1")
                .onCombatStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(leo -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.round() != 1 || !combat.isCombatant(leo.id())) {
                                return;
                            }
                            View opp = CryptCardHelpers.opposingCombatant(game, leo, context);
                            if (opp != null
                                    && isVampire().test(game, opp)
                                    && opp.integerValue(Attributes.CAPACITY, 0).value()
                                            > leo.integerValue(Attributes.CAPACITY, 0).value()) {
                                combat.attachEffect(
                                        StandardGameActions.ROUND_OPTIONAL_MANEUVER,
                                        opp.id(),
                                        leo.id(),
                                        "200831");
                            }
                        }));
    }

/**
     * Builds the once-per-round additional-strike ability of {@code Lernean} ({@code 200833}):
     * burn 1 blood during {@link CombatStep#GAIN_ADDITIONAL_STRIKE} for 1 limited additional strike.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lerneanAdditionalStrike() {
        String actionId = "200833:additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lernean: Burn 1 Blood for 1 Additional Strike (Limited)")
                .combat(CombatEffectDefinition.builder("200833:add_strike_eff")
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
                .evaluate((game, av) -> av.subject().ifPresent(lernean -> {
                    StandardGameActions.payBlood(lernean, 1);
                    lernean.markUsedInCombatRound(actionId);
                }));
    }

    private static ActionModifier linJunTorporPredatorThaBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (source == null || actingMinion == null
                        || source.isContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
                    return 0;
                }
                PlayerView ctrl = game.view().player(source.controllerId());
                PlayerView pred = ctrl != null ? ctrl.predator() : null;
                if (pred == null || pred.isOusted() || !pred.id().equals(actingMinion.controllerId())) {
                    return 0;
                }
                return CardRequirements.vampireWith("tha").test(game, actingMinion) ? 1 : 0;
            }
        };
    }

/**
     * Builds the pre-resolution bleed-boost ability of {@code Lizette} ({@code 200847}): during a
     * bleed action before resolution (per {@code [ANK 20231124]}), burn 1 blood for {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lizetteBleedBurnBlood() {
        return GameActionDefinitionBuilder.create("200847:bleed_burn_blood")
                .name("Lizette: Burn 1 Blood for +1 Bleed")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentCombat().isPresent()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.actionKind() != ActionKind.BLEED
                                    || !subject.id().equals(action.actingMinionId())
                                    || !isPreResolutionBleedState(action.state())) {
                                return false;
                            }
                            return action.impulsePlayerId()
                                    .map(subject.controllerId()::equals)
                                    .orElse(true);
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(lizette -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (lizette.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(lizette, 1);
                        action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                    }
                }));
    }

    private static boolean isPreResolutionBleedState(ActionState state) {
        return state == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || state == ActionState.MODIFY_ACTION
                || state == ActionState.SELECT_BLOCKERS
                || state == ActionState.BLOCK_ATTEMPT
                || state == ActionState.BLOCKS_DECLINED;
    }

/**
     * Builds the optional {@code [MERGED]} post-action unlock ability of {@code Lambach (ADV)}
     * ({@code 200811}): in the {@link ActionState#POST_ACTION} step after Lambach successfully
     * performs an action to put a vampire in play, Lambach can unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lambachAdvMergedPostActionUnlock() {
        String actionId = "200811:merged_post_action_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lambach (ADV) [MERGED]: Unlock After Putting Vampire in Play")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.MERGED, false)
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                        return false;
                    }
                    if (action.state() != ActionState.POST_ACTION
                            && game.view().currentWindow() != GameWindow.POST_ACTION) {
                        return false;
                    }
                    if (!action.impulsePlayerId().map(subject.id()::equals).orElse(true)) {
                        return false;
                    }
                    return provider.id().equals(action.actingMinionId())
                            && action.definition().putsVampireInPlay();
                })
                .evaluate((game, av) -> av.provider().ifPresent(lambach -> {
                    lambach.set(Attributes.LOCKED, false);
                    game.reconcile();
                }));
    }

/**
     * Builds the {@code +1} stealth search-and-equip action of {@code Lambach (ADV)}
     * ({@code 200811}): search library for {@code Eye of Hazimel} ({@code 100678}) and equip it
     * at no cost (shuffle afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lambachAdvSearchEyeOfHazimel() {
        String actionId = "200811:search_eye_of_hazimel";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lambach (ADV): Search Library for Eye of Hazimel and Equip Free (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .actionKind(ActionKind.EQUIP)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View lambach = action.actingMinion();
                            View eye = action.optionalId(CryptCardHelpers.SEARCH_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (lambach == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(lambach.controllerId());
                            if (eye != null
                                    && eye.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                    && lambach.controllerId().equals(eye.ownerId())
                                    && !lambach.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                                eye.set(Attributes.CONTROLLER, lambach.controllerId());
                                eye.moveTo(Region.IN_PLAY);
                                lambach.attachView(eye);
                                game.checkContest(eye);
                            }
                            if (ctrl != null) {
                                shuffleLibrary(ctrl);
                            }
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(CryptCardHelpers.SEARCH_CARD)
                        .description("Choose Eye of Hazimel from your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.subject()
                                .map(l -> findLibraryCardsById(av.game(), l.controllerId(), CARD_EYE_OF_HAZIMEL))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                                && !findLibraryCardsById(game, subject.controllerId(), CARD_EYE_OF_HAZIMEL).isEmpty()));
    }

/**
     * Builds the once-per-combat aggravated-hand-strike ability of {@code Lambach} ({@code 200810}):
     * burn 1 blood to make his hand strikes aggravated for the current round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lambachAggHandStrike() {
        return GameActionDefinitionBuilder.create("200810:agg_hand_strike")
                .name("Lambach: Burn 1 Blood for Aggravated Hand Strikes This Round")
                .use()
                .allowOutOfTurn()
                .preStrikeResolutionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || !combat.isCombatant(provider.id())
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    boolean validStep = combat.step() == CombatStep.BEFORE_RANGE
                            || combat.step() == CombatStep.DETERMINE_RANGE
                            || combat.step() == CombatStep.BEFORE_STRIKES
                            || combat.step() == CombatStep.CHOOSE_STRIKES
                            || (combat.step() == CombatStep.RESOLVE_STRIKES
                                    && combat.actingDeclaredStrike().isPresent()
                                    && combat.defendingDeclaredStrike().isPresent());
                    return validStep
                            && !combat.id().toString().equals(
                                    provider.optionalString(LAMBACH_USED_COMBAT).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(lambach -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    if (lambach.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(lambach, 1);
                        lambach.set(LAMBACH_USED_COMBAT, combat.id().toString());
                        combat.attachEffect(
                                StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE,
                                lambach.id(),
                                lambach.id(),
                                lambach.optionalString(Attributes.CARD_ID).orElse(null));
                    }
                }));
    }

/**
     * Builds the directed action of {@code Lázár Dobrescu} ({@code 200819}): move 1 blood from a
     * crypt card in prey's uncontrolled region to a vampire in controller's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lazarMoveUncontrolledBlood() {
        String actionId = "200819:move_uncontrolled_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lázár Dobrescu: Move 1 Blood from Prey's Uncontrolled Crypt to Own Uncontrolled")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View src = action.optionalId(LAZAR_SOURCE_UNCONTROLLED)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            View dst = action.optionalId(LAZAR_DEST_UNCONTROLLED)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (src == null || dst == null
                                    || src.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || dst.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || src.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            src.set(Attributes.BLOOD, src.optionalInteger(Attributes.BLOOD, 0) - 1);
                            dst.set(Attributes.BLOOD, dst.optionalInteger(Attributes.BLOOD, 0) + 1);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose your prey")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(lazar -> findPreyIfEligibleForLazar(av.game(), lazar))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(LAZAR_SOURCE_UNCONTROLLED)
                        .description("Choose an uncontrolled vampire controlled by your prey to take 1 blood from")
                        .entityTypes(EntityType.MINION, EntityType.UNCONTROLLED, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject()
                                .map(lazar -> findPreyUncontrolledWithBlood(av.game(), lazar))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(LAZAR_DEST_UNCONTROLLED)
                        .description("Choose an uncontrolled vampire you control to receive 1 blood")
                        .entityTypes(EntityType.MINION, EntityType.UNCONTROLLED, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject()
                                .map(lazar -> findOwnUncontrolledVampires(av.game(), lazar))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findPreyIfEligibleForLazar(game, subject).isEmpty()));
    }

/**
     * Builds the innate maneuver of {@code Lazarus (ADV)} ({@code 200821}): 1 optional maneuver
     * each combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder lazarusAdvManeuver() {
        return CombatEffectDefinition.builder("200821:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("200821:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the {@code [MERGED]} press ability of {@code Lazarus (ADV)} ({@code 200821}): once
     * each combat during press step, burn 1 blood for a press to continue combat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lazarusAdvMergedPress() {
        String actionId = "200821:merged_press";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lazarus (Merged): Burn 1 Blood for Press to Continue")
                .combat(CombatEffectDefinition.builder(actionId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("200821:press")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .variableBloodCost((game, av) -> 1)
                .assignable(allOf(isVampire(), isMerged()))
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .filter(c -> c.isCombatant(subject.id()))
                                        .filter(c -> c.step() == CombatStep.PRESS)
                                        .filter(c -> !c.id().toString().equals(
                                                subject.optionalString("usedCombat:" + actionId).orElse(null)))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
    CombatView c = game.view().mandatoryCurrentCombat();
    vamp.set("usedCombat:" + actionId, c.id().toString());
}));
    }

/**
     * Builds the innate 1R strike of {@code Lazarus} ({@code 200820}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder lazarusRangedStrike() {
        return CombatEffectDefinition.builder("200820:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.fixedDamage(
                        "200820:strike", StrikeKind.SPECIAL, 1, DamageType.NORMAL, BOTH_RANGES, false, false));
    }

/**
     * Builds the {@code +1} stealth directed hand-discard action of {@code Le Dinh Tho}
     * ({@code 200824}): look at another Methuselah's hand and discard 1 card from it (that
     * Methuselah draws back up to hand size).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder leDinhThoDiscardHandCard() {
        String actionId = "200824:discard_hand_card";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Le Dinh Tho: Discard a Card from Another Methuselah's Hand (+1 Stealth D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View tho = action.actingMinion();
                            PlayerView target = action.targetPlayerId()
                                    .map(game.view()::player)
                                    .filter(p -> !p.isOusted())
                                    .orElse(null);
                            if (tho == null || target == null || target.hand().isEmpty()) {
                                return;
                            }
                            tho.set(Attributes.LE_DINH_THO_PENDING_TARGET, target.id());
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(tho -> findOtherPlayersWithHand(av.game(), tho.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findOtherPlayersWithHand(game, subject.controllerId()).isEmpty()));
    }

    private static GameActionDefinitionBuilder leDinhThoChooseHandDiscard() {
        return GameActionDefinitionBuilder.create("200824:choose_hand_discard")
                .name("Le Dinh Tho: Choose Card to Discard from Target Methuselah's Hand")
                .use()
                .mandatory()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose 1 card from the target Methuselah's hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .flatMap(tho -> tho.optionalId(Attributes.LE_DINH_THO_PENDING_TARGET))
                                .map(av.game().view()::player)
                                .filter(p -> !p.isOusted())
                                .map(p -> p.hand().stream().map(View::id).toList())
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || subject == null || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    UUID targetPid = provider.optionalId(Attributes.LE_DINH_THO_PENDING_TARGET).orElse(null);
                    if (targetPid == null) {
                        return false;
                    }
                    PlayerView target = game.view().player(targetPid);
                    return target != null && !target.isOusted() && !target.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(tho -> {
                    UUID targetPid = tho.optionalId(Attributes.LE_DINH_THO_PENDING_TARGET).orElse(null);
                    tho.set(Attributes.LE_DINH_THO_PENDING_TARGET, (String) null);
                    if (targetPid == null) {
                        return;
                    }
                    PlayerView target = game.view().player(targetPid);
                    View card = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (target == null || target.isOusted() || card == null
                            || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                            || !target.id().equals(card.ownerId())) {
                        return;
                    }
                    target.discardCard(card.as(CardView.class));
                    GameEventHandler.enqueueDrawToHandSize(game, target.id());
                }));
    }

/**
     * Builds the unlock-phase penalty choice of {@code Leandro} ({@code 200826}): during each
     * other Methuselah's unlock phase while Leandro is ready, that Methuselah chooses either to
     * burn 1 pool or to lose all transfers during their next influence phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder leandroUnlockChoice() {
        return GameActionDefinitionBuilder.create("200826:unlock_choice")
                .name("Leandro: Burn 1 Pool or Lose All Transfers")
                .use()
                .mandatory()
                .argument(OptionChoiceArgument.builder(LEANDRO_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 1 pool or lose all transfers")
                        .options(av -> av.subject()
                                .filter(PlayerView.class::isInstance)
                                .map(PlayerView.class::cast)
                                .map(p -> p.pool() >= 1
                                        ? List.of(
                                                new ArgumentPromptSpec.OptionItem("burn_pool", "Burn 1 pool"),
                                                new ArgumentPromptSpec.OptionItem("lose_transfers", "Lose all transfers"))
                                        : List.of(
                                                new ArgumentPromptSpec.OptionItem("lose_transfers", "Lose all transfers")))
                                .orElse(List.of(new ArgumentPromptSpec.OptionItem("lose_transfers", "Lose all transfers"))))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject instanceof PlayerView p
                        && !p.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, p)
                        && p.optionalBoolean(LEANDRO_CHOICE_PENDING, false))
                .evaluate((game, av) -> av.subject()
                        .filter(PlayerView.class::isInstance)
                        .map(PlayerView.class::cast)
                        .ifPresent(p -> {
                            String choice = av.optionalString(LEANDRO_CHOICE).orElse("lose_transfers");
                            if ("burn_pool".equals(choice) && p.pool() >= 1) {
                                StandardGameActions.payPool(game, p, 1);
                            } else {
                                p.set(LEANDRO_LOSE_TRANSFERS, true);
                            }
                            p.set(LEANDRO_CHOICE_PENDING, (String) null);
                        }));
    }

private static ReferendumModifier legbaForbidOtherMinistries() {
        return new ReferendumModifier() {
            @Override
            public boolean isMinionForbiddenFromVoting(
                    Game game, ReferendumView referendum, View source, View minion) {
                return referendum != null
                        && !referendum.isBloodHunt()
                        && referendum.callingMinionId().filter(source.id()::equals).isPresent()
                        && CardRequirements.hasClan("Ministry").test(game, minion)
                        && !referendum.callingPlayerId()
                                .equals(minion.optionalId(Attributes.CONTROLLER).orElse(null));
            }
        };
    }

private static TriggerDefinitionBuilder lenaRoweNoTitleTrigger() {
        return TriggerDefinitionBuilder.create("200830:cannot_receive_title")
                .name("Lena Rowe: Cannot Receive Any Title")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .ifPresent(lena -> {
                            if (lena.optionalString(Attributes.TITLE).isPresent()) {
                                lena.set(Attributes.TITLE, (String) null);
                                lena.set(Attributes.CITY, (String) null);
                            }
                            for (View att : List.copyOf(lena.attachedViews())) {
                                boolean grantsTitle = att.optionalCard()
                                        .map(c -> c.attributeEffects().stream()
                                                .anyMatch(eff -> Attributes.TITLE.equals(eff.attribute())))
                                        .orElse(false);
                                if (grantsTitle) {
                                    lena.detachView(att);
                                    att.burn(Region.ASH_HEAP);
                                }
                            }
                        }));
    }

/**
     * Builds the innate ranged steal strike of {@code Lord Leopold Valdemar} ({@code 201517}):
     * strike, ranged: steal 2 blood or life (becoming blood).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder leopoldRangedStealStrike() {
        return CombatEffectDefinition.builder("201517:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("201517:steal_2", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            int maxSteal = 2 + CombatModifier.stealBloodStrikeBonus(
                                    game, striker, source, "201517:steal_2");
                            if (isVampire().test(game, opp)) {
                                int stolen = Math.min(maxSteal, opp.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    opp.set(Attributes.BLOOD, opp.optionalInteger(Attributes.BLOOD, 0) - stolen);
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            } else {
                                int currentLife = opp.optionalInteger(Attributes.LIFE, 0);
                                int stolen = Math.min(maxSteal, currentLife);
                                if (stolen > 0) {
                                    int remaining = currentLife - stolen;
                                    opp.set(Attributes.LIFE, Math.max(0, remaining));
                                    if (remaining <= 0) {
                                        boolean imbued = opp.optionalCard().map(Card::isImbued).orElse(false);
                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                opp.id(),
                                                imbued ? Region.INCAPACITATED : Region.ASH_HEAP,
                                                RegionChangeCause.ZERO_LIFE));
                                    }
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            }
                        })
                        .build());
    }

/**
     * Builds the master-phase discard ability of {@code Lille Haake} ({@code 200835}): spend a
     * master phase action to discard a card from your hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lilleMasterDiscardCard() {
        return GameActionDefinitionBuilder.create("200835:master_discard_hand")
                .name("Lille Haake: Master Phase Action to Discard a Card from Hand")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider().map(lille -> {
                            PlayerView ctrl = av.game().view().player(lille.controllerId());
                            return ctrl != null ? ctrl.hand().stream().map(CardView::id).toList() : List.<UUID>of();
                        }).orElse(List.of()))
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
                    return ctrl != null && ctrl.masterActions() >= 1 && !ctrl.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(lille -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .ifPresent(cardId -> {
                            PlayerView ctrl = game.view().player(lille.controllerId());
                            if (ctrl == null || ctrl.masterActions() < 1) {
                                return;
                            }
                            View card = game.getView(cardId);
                            if (card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
                                return;
                            }
                            ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                            ctrl.discardCard(card.as(CardView.class));
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                        })));
    }

/**
     * Builds the conditional {@code -1} strength penalty of {@code Lisa Noble} ({@code 200839})
     * on the first round of combat.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect lisaNobleRound1StrengthPenalty() {
        return CryptCardHelpers.conditionalCombatStrength(
                -1,
                "Lisa Noble (-1 strength round 1)",
                (game, combat, host, opp) -> combat.round() == 1);
    }

/**
     * Cost modifier for {@code Little Tailor of Prague} ({@code 200844}): allies and retainers
     * requiring a Tzimisce or Vicissitude ({@code [vic]}) cost the Tailor 1 less blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier littleTailorCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return delta(null, ctx);
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || ctx.payingMinion().isContested()) {
                    return CostDelta.ZERO;
                }
                if (source != null && !source.id().equals(ctx.payingMinion().id())) {
                    return CostDelta.ZERO;
                }
                if (source == null
                        && !"200844".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                Card c = ctx.card();
                String type = c.get(Card.TYPE);
                if (!"Ally".equalsIgnoreCase(type) && !"Retainer".equalsIgnoreCase(type)) {
                    return CostDelta.ZERO;
                }
                boolean reqTzim = "Tzimisce".equalsIgnoreCase(c.get(Card.CLAN));
                boolean reqVic = c.get(Disciplines.VICISSITUDE) != null && !c.get(Disciplines.VICISSITUDE).isBlank();
                if (!reqTzim && !reqVic) {
                    return CostDelta.ZERO;
                }
                return CryptCardHelpers.minusOneBloodOrPool(ctx);
            }
        };
    }

    private static boolean isLordAshtonEligibleDiscipline(View actor, View libraryCard) {
        if (actor == null || libraryCard == null) {
            return false;
        }
        String cid = libraryCard.optionalString(Attributes.CARD_ID).orElse("");
        String discKey = switch (cid) {
            case "100070" -> Disciplines.ANIMALISM;
            case "100774" -> Disciplines.FORTITUDE;
            case "101498" -> Disciplines.PROTEAN;
            default -> null;
        };
        if (discKey == null) {
            return false;
        }
        DisciplineLevel level = actor.enumValue(discKey, DisciplineLevel.class, DisciplineLevel.NONE).value();
        return level != DisciplineLevel.SUPERIOR;
    }

    private static CostModifier lordAaronFrenzyCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || !source.isInPlay() || source.isContested()
                        || ctx == null || ctx.card() == null || !ctx.card().isFrenzy()) {
                    return CostDelta.ZERO;
                }
                boolean playedOnAaron = false;
                GameActionView curGa = ctx.game() != null ? ctx.game().view().currentGameAction().orElse(null) : null;
                if (curGa != null && curGa.optionalId(Attributes.TARGET_MINION).filter(source.id()::equals).isPresent()) {
                    playedOnAaron = true;
                }
                if (!playedOnAaron && ctx.game() != null) {
                    CombatView combat = ctx.game().view().currentCombat().orElse(null);
                    if (combat != null && combat.isCombatant(source.id()) && ctx.payingMinion() != null) {
                        UUID oppId = combat.opposingMinionId(source.id());
                        if (source.id().equals(ctx.payingMinion().id())
                                || (oppId != null && oppId.equals(ctx.payingMinion().id()))) {
                            playedOnAaron = true;
                        }
                    }
                }
                if (!playedOnAaron) {
                    return CostDelta.ZERO;
                }
                int totalBaseBlood = ctx.baseBloodCost() + ctx.variableBloodCost();
                int totalBasePool = ctx.basePoolCost() + ctx.variablePoolCost();
                if (ctx.payingMinion() == null || (totalBasePool > 0 && totalBaseBlood == 0)) {
                    return CostDelta.pool(1);
                }
                int minionBlood = ctx.payingMinion().optionalInteger(Attributes.BLOOD, 0);
                if (minionBlood >= totalBaseBlood + 1) {
                    return CostDelta.blood(1);
                }
                if (ctx.payingPlayer() != null && ctx.payingPlayer().pool() >= totalBasePool + 1) {
                    return CostDelta.pool(1);
                }
                return CostDelta.blood(1);
            }
        };
    }

/**
     * Builds the minion-phase lock/unlock ability of {@code Lord Tremere} ({@code 200856}): once
     * during controller's minion phase (even while in torpor per LSJ 20011022), lock or unlock
     * another ready Tremere or Tremere antitribu.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lordTremereLockOrUnlock() {
        String actionId = "200856:toggle_tremere";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lord Tremere: Lock or Unlock Another Ready Tremere or Tremere Antitribu")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready Tremere or Tremere antitribu to lock or unlock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(lt -> otherReadyTremereVampires(av.game(), lt.id()))
                                .orElse(List.of()))
                        .build())
                .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer()))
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
                        && !otherReadyTremereVampires(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(lt -> {
                    UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                    if (game.hasView(targetId)) {
                        View target = game.getView(targetId);
                        boolean locked = target.optionalBoolean(Attributes.LOCKED, false);
                        target.set(Attributes.LOCKED, !locked);
                        if (!locked) {
                            game.view().currentAction().ifPresent(ActionView::enforceBlockRestrictions);
                        }
                    }
                    lt.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the Blood Sorcery {@code [tha]} blood-cost discount of {@code Lord Tremere}
     * ({@code 200856}): cards requiring {@code [tha]} cost Lord Tremere 1 fewer blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier lordTremereThaDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return delta(null, context);
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (context == null || context.payingMinion() == null
                        || context.card() == null
                        || context.payingMinion().isContested()
                        || context.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    return CostDelta.ZERO;
                }
                if (source != null && !source.id().equals(context.payingMinion().id())) {
                    return CostDelta.ZERO;
                }
                if (source == null
                        && !"200856".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                if (context.card().get(Disciplines.THAUMATURGY) != null) {
                    return CostDelta.blood(-1);
                }
                return CostDelta.ZERO;
            }
        };
    }

/**
     * Builds the post-combat minion-steal ability of {@code Lorenzo Detuono} ({@code 200858}):
     * if Lorenzo is ready at the end of combat and the opposing minion is not (excluding Amaranth
     * resolution), burn 5 blood to move the opposing minion to your ready region (with 1 life for
     * an ally with no life).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lorenzoStealOpposingMinion() {
        String actionId = "200858:steal_minion";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lorenzo Detuono: Burn 5 Blood to Move Non-Ready Opposing Minion to Your Ready Region")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 5
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    UUID targetId = provider.optionalId(LORENZO_STEAL_TARGET).orElse(null);
                    if (targetId == null || !game.hasView(targetId)) {
                        return false;
                    }
                    View target = game.getView(targetId);
                    Region targetRegion = target.optionalEnum(Attributes.REGION, Region.class, null);
                    return (targetRegion == Region.TORPOR
                            || targetRegion == Region.ASH_HEAP
                            || targetRegion == Region.INCAPACITATED)
                            && !target.isContested();
                })
                .evaluate((game, av) -> av.provider().ifPresent(lorenzo -> {
                    UUID targetId = lorenzo.optionalId(LORENZO_STEAL_TARGET).orElse(null);
                    lorenzo.set(LORENZO_STEAL_TARGET, (String) null);
                    if (targetId == null || !game.hasView(targetId)
                            || lorenzo.optionalInteger(Attributes.BLOOD, 0) < 5) {
                        return;
                    }
                    View target = game.getView(targetId);
                    Region targetRegion = target.optionalEnum(Attributes.REGION, Region.class, null);
                    if (targetRegion != Region.TORPOR
                            && targetRegion != Region.ASH_HEAP
                            && targetRegion != Region.INCAPACITATED) {
                        return;
                    }
                    StandardGameActions.payBlood(lorenzo, 5);
                    UUID newCtrl = lorenzo.controllerId();
                    target.set(Attributes.CONTROLLER, newCtrl);
                    for (View att : List.copyOf(target.attachedViews())) {
                        att.set(Attributes.CONTROLLER, newCtrl);
                    }
                    target.set(Attributes.LOCKED, false);
                    target.moveTo(Region.READY);
                    if (CardRequirements.isAlly().test(game, target)
                            && target.optionalInteger(Attributes.LIFE, 0) <= 0) {
                        target.set(Attributes.LIFE, 1);
                    }
                    game.checkContest(target);
                    game.reconcile();
                }));
    }

private static TriggerDefinitionBuilder lorenzoStealTargetTrigger() {
        return TriggerDefinitionBuilder.create("200858:post_combat_steal_target")
                .name("Lorenzo Detuono: Arm Steal Target After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .ifPresent(lorenzo -> {
                            lorenzo.set(LORENZO_STEAL_TARGET, (String) null);
                            if (lorenzo.isContested()
                                    || lorenzo.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || context.amaranthResolved()) {
                                return;
                            }
                            View opp = CryptCardHelpers.opposingCombatant(game, lorenzo, context);
                            if (opp == null) {
                                return;
                            }
                            Region oppRegion = opp.optionalEnum(Attributes.REGION, Region.class, null);
                            if (oppRegion == Region.TORPOR
                                    || oppRegion == Region.ASH_HEAP
                                    || oppRegion == Region.INCAPACITATED) {
                                lorenzo.set(LORENZO_STEAL_TARGET, opp.id());
                            }
                        }));
    }

    private static ActionModifier lorrieNonHuntExtraPoolCheck() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (source == null || actingMinion == null || !source.id().equals(actingMinion.id())
                        || action.actionKind() == ActionKind.HUNT) {
                    return Optional.empty();
                }
                PlayerView ctrl = game.view().player(actingPlayerId);
                return ctrl != null && ctrl.pool() < 1
                        ? Optional.of("Non-hunt actions cost Lorrie Dunsirn 1 additional pool")
                        : Optional.empty();
            }
        };
    }

    private static TriggerDefinitionBuilder lorrieNonHuntExtraPoolPayTrigger() {
        return TriggerDefinitionBuilder.create("200859:non_hunt_extra_pool")
                .name("Lorrie Dunsirn: Pay 1 Additional Pool on Successful Non-Hunt Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(lorrie -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context)
                                    && action != null
                                    && lorrie.id().equals(action.actingMinionId())
                                    && action.actionKind() != ActionKind.HUNT) {
                                PlayerView ctrl = game.view().player(lorrie.controllerId());
                                if (ctrl != null && ctrl.pool() >= 1) {
                                    StandardGameActions.payPool(game, ctrl, 1);
                                }
                            }
                        }));
    }

    private static GameActionDefinitionBuilder louhiCancelPredatorAction() {
        String actionId = "200860:cancel_predator_action";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Louhi: Burn 1 Blood to Cancel Predator Vampire's Action Card")
                .use()
                .cancelWindow()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView predator = ctrl != null ? ctrl.predator() : null;
                    if (predator == null || predator.isOusted()) {
                        return false;
                    }
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    if (pending == null) {
                        return false;
                    }
                    GameActionType pendingType = pending.definition().type();
                    if (pendingType != GameActionType.ACTION) {
                        return false;
                    }
                    View pendingSubject = pending.subject().orElse(null);
                    View pendingProvider = pending.provider().orElse(null);
                    if (pendingSubject == null || pendingProvider == null
                            || pendingProvider.id().equals(pendingSubject.id())
                            || !predator.id().equals(pendingSubject.controllerId())
                            || !isVampire().test(game, pendingSubject)) {
                        return false;
                    }
                    return pendingProvider.optionalEnum(Attributes.REGION, Region.class, null) != Region.IN_PLAY
                            && isActionCategoryLibraryCard(pendingProvider);
                })
                .evaluate((game, av) -> av.provider().ifPresent(louhi -> {
                    if (louhi.optionalInteger(Attributes.BLOOD, 0) < 1 || louhi.isUsedThisTurn(actionId)) {
                        return;
                    }
                    StandardGameActions.payBlood(louhi, 1);
                    louhi.markUsedThisTurn(actionId);
                    av.cancelParent();
                }));
    }

    private static AttributeEffect mergedDisciplineLevelUpEffect(String disciplineKey, String desc) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return disciplineKey;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                String cur = value != null ? value.value() : null;
                DisciplineLevel next;
                if (cur == null || cur.isBlank() || DisciplineLevel.NONE.name().equalsIgnoreCase(cur)) {
                    next = DisciplineLevel.INFERIOR;
                } else if (DisciplineLevel.INFERIOR.name().equalsIgnoreCase(cur)) {
                    next = DisciplineLevel.SUPERIOR;
                } else {
                    return value;
                }
                return (value != null ? value : Value.of(DisciplineLevel.NONE.name()))
                        .alter(next.name(), desc);
            }
        };
    }

    private static AttributeEffect luandaOrunStrengthBonus() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || !host.isInPlay() || host.isContested()) {
                    return value;
                }
                long orunCount = host.attachedViews().stream()
                        .filter(att -> att.isInPlay() && !att.isContested())
                        .filter(att -> "101331".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                        .count();
                if (orunCount <= 0) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of("1"))
                        .alter(Integer.toString(base + (int) orunCount), "Luanda Magere (+1 strength per Orun)");
            }
        };
    }

    private static GameActionDefinitionBuilder lucHandSizeAction() {
        String actionId = "200866:hand_size_plus_3";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Luc: +3 Hand Size Until Next Unlock Phase (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            PlayerView ctrl = action.actingPlayer();
                            if (ctrl == null || ctrl.isOusted()) {
                                return;
                            }
                            ctrl.set(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK,
                                    ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0) + 3);
                            ctrl.reconcile();
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && !subject.isContested()));
    }

    private static GameActionDefinitionBuilder lucaRound2Strike() {
        String actionId = "200867:strike_2r";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Luca Italicus: Strike 2R (Round 2+, Once Per Round)")
                .combat(CombatEffectDefinition.builder("200867:strike_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                "200867:strike",
                                StrikeKind.SPECIAL,
                                2,
                                DamageType.NORMAL,
                                BOTH_RANGES,
                                false,
                                false)))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombatRound(actionId)
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentCombat()
                                        .filter(c -> c.round() >= 2)
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(luca -> luca.markUsedInCombatRound(actionId)));
    }

private static TriggerDefinitionBuilder lubomiraTitledTargetSkipUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200865:bleed_titled_skip_unlock")
                .name("Lubomira Hradok: Skip Next Unlock After Bleeding Controller of Ready Titled Vampire")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(lubomira -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !lubomira.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED
                                    || action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) <= 0) {
                                return;
                            }
                            action.effectiveTargetPlayerId().ifPresent(targetPid -> {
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

private static TriggerDefinitionBuilder lucasBlockUnlockReadyTrigger() {
        return TriggerDefinitionBuilder.create("200868:arm_block_unlock")
                .name("Lucas Halton: Arm Pre-Combat Block Unlock")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(lucas -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action != null
                                    && !action.actingMinion().isContested()
                                    && context.blockerId().filter(lucas.id()::equals).isPresent()
                                    && action.optionalBoolean(Attributes.BLOCKER_LOCKED_BY_BLOCK, false)
                                    && lucas.optionalBoolean(Attributes.LOCKED, false)
                                    && !lucas.isUsedThisTurn(LUCAS_USED_TURN)) {
                                lucas.set(LUCAS_BLOCK_UNLOCK_READY, true);
                            } else {
                                lucas.set(LUCAS_BLOCK_UNLOCK_READY, (String) null);
                            }
                        }));
    }

/**
     * Builds the once-per-turn block-unlock ability of {@code Lucas Halton} ({@code 200868}): burn
     * 1 blood instead of locking for a successful block (usable after the block succeeds or in
     * round-1 {@link CombatStep#BEFORE_RANGE}, never unlocking a pre-locked waker).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lucasBurnBloodStayUnlocked() {
        return GameActionDefinitionBuilder.create(LUCAS_USED_TURN)
                .name("Lucas Halton: Burn 1 Blood Instead of Locking for Successful Block (Once Per Turn)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(LUCAS_USED_TURN)
                            || !provider.optionalBoolean(LUCAS_BLOCK_UNLOCK_READY, false)
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    boolean postBlockWindow = action != null
                            && (action.state() == ActionState.ACTION_BLOCKED
                                    || action.state() == ActionState.POST_BLOCK)
                            && action.blockingMinionId().map(provider.id()::equals).orElse(false);
                    CombatView combat = game.view().currentCombat().orElse(null);
                    boolean preCombatUnlock = combat != null
                            && combat.round() == 1
                            && combat.step() == CombatStep.BEFORE_RANGE
                            && combat.isCombatant(provider.id());
                    return postBlockWindow || preCombatUnlock;
                })
                .evaluate((game, av) -> av.provider().ifPresent(lucas -> {
                    if (lucas.optionalInteger(Attributes.BLOOD, 0) < 1
                            || !lucas.optionalBoolean(LUCAS_BLOCK_UNLOCK_READY, false)) {
                        return;
                    }
                    StandardGameActions.payBlood(lucas, 1);
                    lucas.markUsedThisTurn(LUCAS_USED_TURN);
                    lucas.set(LUCAS_BLOCK_UNLOCK_READY, (String) null);
                    lucas.set(Attributes.LOCKED, false);
                }));
    }

private static ActionModifier lucasSkipBlockLock() {
        return new ActionModifier() {
            @Override
            public boolean shouldSkipBlockerLock(Game game, ActionView action, View source, View blocker) {
                if (source.id().equals(blocker.id())
                        && blocker.optionalBoolean(LUCAS_SKIP_BLOCK_LOCK, false)) {
                    blocker.set(LUCAS_SKIP_BLOCK_LOCK, (String) null);
                    return true;
                }
                return false;
            }
        };
    }

/**
     * Builds the innate steal-equipment strike of {@code Lucian} ({@code 200870}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder lucianStealEquipmentStrike() {
        return CombatEffectDefinition.builder("200870:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("200870:steal_equipment", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID chosenId = striker.optionalId(LUCIAN_STEAL_CHOICE).orElse(null);
                            striker.set(LUCIAN_STEAL_CHOICE, (String) null);
                            if (opposing != null && opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            if (striker.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            List<View> eligible = eligibleStealableEquipment(striker, opp);
                            Optional<View> equip = chosenId != null
                                    ? eligible.stream().filter(e -> chosenId.equals(e.id())).findFirst()
                                            .or(() -> eligible.stream().findFirst())
                                    : eligible.stream().findFirst();
                            equip.ifPresent(item -> {
                                LibraryCardSupport.transferEquipmentOrRetainer(game, item, striker);
                                item.set(Attributes.STOLEN_EQUIPMENT_ROUND, combat.id() + ":" + combat.round());
                                game.reconcile();
                            });
                        })
                        .build());
    }

    private static List<View> eligibleStealableEquipment(View striker, View opp) {
        if (striker == null || opp == null
                || striker.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return List.of();
        }
        boolean strikerHasVehicle = striker.attachedViews().stream()
                .filter(att -> att.isInPlay() && !att.isContested())
                .anyMatch(att -> att.optionalCard().map(Card::isVehicle).orElse(false));
        return opp.attachedViews().stream()
                .filter(att -> att.isInPlay() && !att.isContested())
                .filter(att -> att.optionalCard()
                        .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE))
                                && (!strikerHasVehicle || !c.isVehicle()))
                        .orElse(false))
                .toList();
    }

    private static GameActionDefinitionBuilder lucianChooseStealEquipmentStrike() {
        return GameActionDefinitionBuilder.create("200870:choose_steal_equipment")
                .name("Lucian: Choose Equipment to Steal (Close Range Strike)")
                .combat(CombatEffectDefinition.builder("200870:choose_steal_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200870:steal_equipment", StrikeKind.SPECIAL)
                                .allowedRanges(EnumSet.of(CombatRange.CLOSE))
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    UUID chosenId = striker.optionalId(LUCIAN_STEAL_CHOICE).orElse(null);
                                    striker.set(LUCIAN_STEAL_CHOICE, (String) null);
                                    if (opposing != null && opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    if (striker.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                                        return;
                                    }
                                    UUID oppId = combat.opposingMinionId(striker.id());
                                    if (oppId == null || !game.hasView(oppId)) {
                                        return;
                                    }
                                    View opp = game.getView(oppId);
                                    List<View> eligible = eligibleStealableEquipment(striker, opp);
                                    Optional<View> equip = chosenId != null
                                            ? eligible.stream().filter(e -> chosenId.equals(e.id())).findFirst()
                                                    .or(() -> eligible.stream().findFirst())
                                            : eligible.stream().findFirst();
                                    equip.ifPresent(item -> {
                                        LibraryCardSupport.transferEquipmentOrRetainer(game, item, striker);
                                        item.set(Attributes.STOLEN_EQUIPMENT_ROUND, combat.id() + ":" + combat.round());
                                        game.reconcile();
                                    });
                                })
                                .build()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an equipment on the opposing minion to steal")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.subject().map(lucian -> {
                            CombatView combat = av.game().view().currentCombat().orElse(null);
                            if (combat == null || !combat.isCombatant(lucian.id())) {
                                return List.<UUID>of();
                            }
                            UUID oppId = combat.opposingMinionId(lucian.id());
                            if (oppId == null || !av.game().hasView(oppId)) {
                                return List.<UUID>of();
                            }
                            return eligibleStealableEquipment(lucian, av.game().getView(oppId)).stream()
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.range() != CombatRange.CLOSE) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            return oppId != null && game.hasView(oppId)
                                    && !eligibleStealableEquipment(subject, game.getView(oppId)).isEmpty();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(lucian ->
                        av.optionalId(Attributes.TARGET_CARD)
                                .ifPresent(id -> lucian.set(LUCIAN_STEAL_CHOICE, id))));
    }

    private static CombatModifier lucianThePerfectCombatModifier() {
        return new CombatModifier() {
            @Override
            public int strikeDeclarationExtraCost(
                    Game game,
                    CombatView combat,
                    View source,
                    View striker,
                    View opponent,
                    StrikeCandidate candidate) {
                if (source == null || !source.isInPlay() || source.isContested()
                        || opponent == null || !source.id().equals(opponent.id())
                        || candidate == null || candidate.kind() == StrikeKind.NONE) {
                    return 0;
                }
                String sid = candidate.strikeDefinitionId() != null ? candidate.strikeDefinitionId().toLowerCase() : "";
                if (sid.contains("steal_equipment") || sid.contains("burn_equipment")
                        || sid.contains("destroy_equipment") || sid.contains("burn_retainer")
                        || sid.contains("destroy_retainer")) {
                    return 0;
                }
                return 1;
            }

            @Override
            public boolean allowsOptionalNoStrike(
                    Game game, CombatView combat, View source, View striker, View opponent) {
                return source != null && source.isInPlay() && !source.isContested()
                        && opponent != null && source.id().equals(opponent.id());
            }
        };
    }

    private static TriggerDefinitionBuilder lucubratioBlockUnlockReadyTrigger() {
        return TriggerDefinitionBuilder.create("200877:arm_block_unlock")
                .name("Lucubratio: Arm Pre-Combat Block Unlock")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(luc -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action != null
                                    && !action.actingMinion().isContested()
                                    && context.blockerId().filter(luc.id()::equals).isPresent()
                                    && action.optionalBoolean(Attributes.BLOCKER_LOCKED_BY_BLOCK, false)
                                    && luc.optionalBoolean(Attributes.LOCKED, false)
                                    && !luc.isUsedThisTurn(LUCUBRATIO_USED_TURN)) {
                                luc.set(LUCUBRATIO_BLOCK_UNLOCK_READY, true);
                            } else {
                                luc.set(LUCUBRATIO_BLOCK_UNLOCK_READY, (String) null);
                            }
                        }));
    }

    private static GameActionDefinitionBuilder lucubratioDiscardAusStayUnlocked() {
        return GameActionDefinitionBuilder.create(LUCUBRATIO_USED_TURN)
                .name("Lucubratio: Discard [aus] Card Instead of Locking for Successful Block (Once Per Turn)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(matchingHandCardArgument(card -> card.get(Disciplines.AUSPEX) != null))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(LUCUBRATIO_USED_TURN)
                            || !provider.optionalBoolean(LUCUBRATIO_BLOCK_UNLOCK_READY, false)
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || !hasMatchingHandCard(game, subject.id(),
                                    card -> card.get(Disciplines.AUSPEX) != null)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    boolean postBlockWindow = action != null
                            && (action.state() == ActionState.ACTION_BLOCKED
                                    || action.state() == ActionState.POST_BLOCK)
                            && action.blockingMinionId().map(provider.id()::equals).orElse(false);
                    CombatView combat = game.view().currentCombat().orElse(null);
                    boolean preCombatUnlock = combat != null
                            && combat.round() == 1
                            && combat.step() == CombatStep.BEFORE_RANGE
                            && combat.isCombatant(provider.id());
                    return postBlockWindow || preCombatUnlock;
                })
                .evaluate((game, av) -> av.provider().ifPresent(luc -> {
                    if (!luc.optionalBoolean(LUCUBRATIO_BLOCK_UNLOCK_READY, false)) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(luc.controllerId());
                    View card = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                            .orElse(null);
                    if (ctrl == null || card == null) {
                        return;
                    }
                    luc.markUsedThisTurn(LUCUBRATIO_USED_TURN);
                    luc.set(LUCUBRATIO_BLOCK_UNLOCK_READY, (String) null);
                    luc.set(Attributes.LOCKED, false);
                    ctrl.discardCard(card.as(CardView.class));
                    GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                    game.reconcile();
                }));
    }

    private static TriggerDefinitionBuilder lukeFellowsUnlockAfterBleedTrigger() {
        return TriggerDefinitionBuilder.create("200881:unlock_after_bleed")
                .name("Luke Fellows: Unlock After Successful Bleed")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(luke -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context)
                                    && action != null
                                    && luke.id().equals(action.actingMinionId())
                                    && action.actionKind() == ActionKind.BLEED
                                    && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) > 0) {
                                luke.set(Attributes.LOCKED, false);
                            }
                        }));
    }

    private static GameActionDefinitionBuilder lupeVehicleStealthOrIntercept() {
        return GameActionDefinitionBuilder.create("200886:vehicle_stealth_intercept")
                .name("Lupe \"Cabbie22\" Droin: Burn 1 Conviction for +1 Stealth or +1 Intercept (With Vehicle)")
                .use()
                .allowOutOfTurn()
                .assignable(isImbued())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || StandardGameActions.convictionCount(subject) < 1
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentCombat().isPresent()) {
                                return false;
                            }
                            boolean hasVehicle = subject.attachedViews().stream()
                                    .filter(att -> att.isInPlay() && !att.isContested())
                                    .anyMatch(att -> att.optionalCard().map(Card::isVehicle).orElse(false));
                            if (!hasVehicle) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.id().toString().equals(subject.optionalString(LUPE_USED_ACTION).orElse(null))
                                    || !action.impulsePlayerId().map(subject.controllerId()::equals).orElse(true)) {
                                return false;
                            }
                            boolean actingStealth = subject.id().equals(action.actingMinionId())
                                    && CardRequirements.canGainStealth().test(game, subject);
                            boolean blockingIntercept = action.blockingMinionId().filter(subject.id()::equals).isPresent()
                                    && CardRequirements.canGainIntercept().test(game, subject);
                            return actingStealth || blockingIntercept;
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(lupe -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || StandardGameActions.convictionCount(lupe) < 1) {
                        return;
                    }
                    StandardGameActions.payConviction(lupe, 1);
                    lupe.set(LUPE_USED_ACTION, action.id().toString());
                    if (lupe.id().equals(action.actingMinionId())) {
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    } else if (action.blockingMinionId().filter(lupe.id()::equals).isPresent()) {
                        action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                    }
                }));
    }

    private static TriggerDefinitionBuilder lutzReferendumPreyBurnPoolTrigger() {
        return TriggerDefinitionBuilder.create("200890:referendum_prey_burn_pool")
                .name("Lutz von Hohenzollern: Prey Burns 1 Pool After Political Action Referendum Passes")
                .onReferendumResolved()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(lutz -> {
                            ReferendumView ref = CryptCardHelpers.resolveReferendum(game, context);
                            if (ref == null || ref.isBloodHunt()
                                    || ref.outcome().orElse(null) != net.vekn.vtes.enums.ReferendumOutcome.PASSED) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(lutz.controllerId());
                            if (ctrl == null || ctrl.isOusted()) {
                                return;
                            }
                            PlayerView prey = ctrl.prey();
                            if (prey == null || prey.isOusted()) {
                                return;
                            }
                            StandardGameActions.payPool(game, prey, 1);
                        }));
    }

/**
     * Builds the conditional {@code +1} strength bonus of {@code Lucina} ({@code 200872}) in
     * combat with a vampire of capacity 4 or less.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect lucinaYoungerVampStrengthBonus() {
        return CryptCardHelpers.conditionalCombatStrength(
                1,
                "Lucina (+1 strength vs capacity <= 4 vampire)",
                (game, combat, host, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && opp.integerValue(Attributes.CAPACITY, 0).value() <= 4);
    }

/**
     * Builds the enter-combat action of {@code Lucinde, Alastor} ({@code 200873}): enter combat
     * with any ready non-Camarilla vampire controlled by another Methuselah as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lucindeEnterCombatAction() {
        String actionId = "200873:enter_combat_non_cam";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lucinde, Alastor: Enter Combat with an Opponent's Non-Camarilla Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(l -> findOpponentNonCamarilla(av.game(), l))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findOpponentNonCamarilla(game, actor).isEmpty()));
    }

/**
     * Builds the directed enter-combat action granted by {@code Lucinde, Alastor} ({@code 201700})
     * to Camarilla vampires controlled by Lucinde's controller against vampires marked this turn.
     *
     * @param actionId unique game action definition identifier
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lucindeEnterCombatMarked(String actionId) {
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lucinde, Alastor: Enter Combat with Marked Vampire (D)")
                .action(ActionDefinition.builder(actionId)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire marked by Lucinde, Alastor to enter combat with")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(lucinde -> eligibleLucindeTargets(av.game(), lucinde,
                                        av.subject().map(View::id).orElse(null)))
                                .orElse(List.of()))
                        .build())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(), hasSect(Sect.CAMARILLA)))
                .usable((game, provider, subject) -> provider != null
                        && !provider.isContested()
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId())
                        && !eligibleLucindeTargets(game, provider, subject.id()).isEmpty());
    }

/**
     * Builds the master-phase marking ability of {@code Lucinde, Alastor} ({@code 201700}): during
     * controller's master phase, Lucinde (ready or in torpor per LSJ 20011022) can burn 1 blood to
     * choose an in-play vampire; this turn, Camarilla vampires controlled by Lucinde's controller
     * can enter combat with that vampire as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lucindeMarkVampire() {
        return GameActionDefinitionBuilder.create("201700:mark_vampire")
                .name("Lucinde, Alastor: Burn 1 Blood to Mark a Vampire for Camarilla Enter-Combat")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire to mark for Camarilla enter-combat this turn")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .filter(v -> !v.isContested())
                                .filter(v -> isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && game.views().anyMatch(v ->
                                (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                        && !v.isContested()
                                        && isVampire().test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(lucinde -> {
                    UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                    StandardGameActions.payBlood(lucinde, 1);
                    Set<String> existing = parseMarkedTargetIds(lucinde);
                    existing.add(targetId.toString());
                    lucinde.set(LUCINDE_MARKED_TARGETS, String.join(",", existing));
                }));
    }

/**
     * Builds the unlock-phase Edge-burning ability of {@code Lucinde, Alastor} ({@code 200873}):
     * during your unlock phase, burn The Edge to give Lucinde 1 blood from the blood bank.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lucindeUnlockBurnEdgeForBlood() {
        return GameActionDefinitionBuilder.create("200873:unlock_burn_edge")
                .name("Lucinde, Alastor: Burn The Edge for +1 Blood")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(lucinde -> {
                    if (!lucinde.controllerId().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return;
                    }
                    game.view().clearEdge();
                    StandardGameActions.gainBloodCapped(lucinde, 1);
                }));
    }

/**
     * Builds the reaction-cancellation ability of {@code Lucita (ADV)} ({@code 200875}): during
     * an action Lucita performs, burn 2 blood to cancel a reaction card played by a vampire with
     * capacity 5 or less (its cost is not paid).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lucitaAdvCancelReaction() {
        return GameActionDefinitionBuilder.create("200875:cancel_reaction")
                .name("Lucita (ADV): Burn 2 Blood to Cancel Reaction by Cap <= 5 Vampire")
                .use()
                .cancelWindow()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        anyOf(isReady(), isInTorpor()),
                        hasPriority(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 2
                                    || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null || !subject.id().equals(act.actingMinionId())) {
                                return false;
                            }
                            GameActionView pending = game.view().currentGameAction().orElse(null);
                            if (pending == null || pending.definition().type() != GameActionType.REACTION) {
                                return false;
                            }
                            boolean isReactionCard = pending.provider()
                                    .flatMap(View::optionalCard)
                                    .map(c -> {
                                        String t = c.get(Card.TYPE);
                                        return t != null && Arrays.stream(t.split("/"))
                                                .map(String::trim)
                                                .anyMatch("Reaction"::equalsIgnoreCase);
                                    })
                                    .orElse(false);
                            if (!isReactionCard) {
                                return false;
                            }
                            return pending.subject()
                                    .filter(s -> isVampire().test(game, s)
                                            && s.integerValue(Attributes.CAPACITY, 0).value() <= 5)
                                    .isPresent();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(lucita -> {
                    if (lucita.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    StandardGameActions.payBlood(lucita, 2);
                    av.cancelParent();
                }));
    }

/**
     * Builds the polling-step vote-boost ability of {@code Luna Giovanni} ({@code 200885}):
     * once per referendum during polling (even while locked), remove X political action cards
     * from any ash heaps from the game to gain +X votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lunaRemovePoliticalForVotes() {
        String actionId = "200885:remove_pol_votes";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Luna Giovanni: Remove Political Cards from Ash Heaps for +X Votes")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(1, 99)
                        .candidates(av -> politicalCardsInAnyAshHeap(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || !hasActiveReferendum().test(game, provider)
                            || !inReferendumState(ReferendumState.POLLING).test(game, provider)) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || !ref.impulsePlayerId().map(subject.id()::equals).orElse(true)
                            || ref.id().toString().equals(provider.optionalString(LUNA_USED_REF_KEY).orElse(null))) {
                        return false;
                    }
                    return !politicalCardsInAnyAshHeap(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(luna -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    List<UUID> chosenIds = CryptCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse(""));
                    int removed = 0;
                    for (UUID cid : chosenIds) {
                        if (game.hasView(cid)) {
                            View card = game.getView(cid);
                            if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                    && isPoliticalActionCard(card)) {
                                card.moveTo(Region.REMOVED);
                                removed++;
                            }
                        }
                    }
                    if (removed > 0) {
                        luna.set(LUNA_USED_REF_KEY, ref.id().toString());
                        ref.addMinionBonusVotes(luna.id(), removed);
                        ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                        game.reconcile();
                    }
                }));
    }

/**
     * Builds the unlock-phase blood-gain ability of {@code Lupo Giovanni} ({@code 200888}): if
     * Lupo is ready during controller's unlock phase, another ready Giovanni you control gains
     * 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder lupoUnlockGiovanniBlood() {
        String actionId = "200888:unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lupo Giovanni: Another Ready Controlled Giovanni Gains 1 Blood")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(lupo -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !v.id().equals(lupo.id()))
                                .filter(v -> lupo.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> vampireOfClan("Giovanni").test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && vampireOfClan("Giovanni").test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(lupo -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.gainBloodCapped(target, 1);
                            lupo.markUsedThisTurn(actionId);
                        })));
    }

private static TriggerDefinitionBuilder lynnThompsonNoHavenTrigger() {
        return TriggerDefinitionBuilder.create("200893:no_haven")
                .name("Lynn Thompson: Burn Attached Havens")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(lynn -> {
                            for (View att : List.copyOf(lynn.attachedViews())) {
                                if (att.isInPlay() && att.optionalCard()
                                        .map(c -> c.hasSubtype("Haven"))
                                        .orElse(false)) {
                                    lynn.detachView(att);
                                    att.burn(Region.ASH_HEAP);
                                }
                            }
                        }));
    }

private static List<UUID> otherReadyTremereVampires(Game game, UUID selfId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(selfId))
                .filter(v -> isVampire().test(game, v)
                        && (hasClan("Tremere").test(game, v) || hasClan("Tremere antitribu").test(game, v)))
                .map(View::id)
                .toList();
    }

private static Set<String> parseMarkedTargetIds(View lucinde) {
        String raw = lucinde.optionalString(LUCINDE_MARKED_TARGETS).orElse("");
        Set<String> result = new LinkedHashSet<>();
        if (!raw.isBlank()) {
            Arrays.stream(raw.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .forEach(result::add);
        }
        return result;
    }

private static List<UUID> politicalCardsInAnyAshHeap(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                .filter(CryptCardsL::isPoliticalActionCard)
                .map(View::id)
                .toList();
    }

private static void shuffleLibrary(PlayerView player) {
        player.reconcile();
        List<CardView> cards = new ArrayList<>(player.library());
        if (cards.size() > 1) {
            Collections.shuffle(cards);
            for (int i = 0; i < cards.size(); i++) {
                cards.get(i).set(Attributes.INDEX, i);
            }
            player.reconcile();
        }
    }
}
