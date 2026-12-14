package net.vekn.vtes.cards.crypt;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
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
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isMerged;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.pollingDiscardForVote;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.wilhelmContestedTitleSurchargeTrigger;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsWtoZ, 60 cards).
 */
public final class CryptCardsWtoZ {

    private CryptCardsWtoZ() {
    }

    /**
     * Registers part 1 of CryptCardsWtoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201461")
                        .name("Wah Chun-Yuen (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom pre POT")
                        .blackHand());

        add(cards, CardBuilder.create("201462")
                        .name("Walker Grimes (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani")
                        .costModifier(walkerGrimesMasterSurcharge()));

        add(cards, CardBuilder.create("201463")
                        .name("Wamukota (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus ANI CHI FOR PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201594")
                        .name("Warmaksan (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Algiers")
                        .disciplines("cel obf THA"));

        add(cards, CardBuilder.create("201464")
                        .name("Watenda (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf")
                        .providedGameAction(watendaCancelCombatCard()));

        add(cards, CardBuilder.create("201573")
                        .name("Wauneka (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani aus obf POT"));

        add(cards, CardBuilder.create("201465")
                        .name("Weirich Waldburg (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel DOM FOR PRE")
                        .actionModifier(weirichControlledPrimogenStealthAura()));

        add(cards, CardBuilder.create("201466")
                        .name("Wendy Wade (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus"));

        add(cards, CardBuilder.create("201690")
                        .name("Whisper (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pro ANI DOM"));

        add(cards, CardBuilder.create("201467")
                        .name("White Lily (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom for DEM OBF")
                        .blackHand());

        add(cards, CardBuilder.create("201468")
                        .name("Wilhelm Waldburg (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Berlin")
                        .disciplines("aus cel DOM FOR PRE")
                        .trigger(wilhelmContestedTitleSurchargeTrigger()));

        add(cards, CardBuilder.create("201469")
                        .name("William Biltmore (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom AUS DEM OBF THA")
                        .bleed(2)
                        .providedGameAction(williamBurnBloodForStealth()));

        add(cards, CardBuilder.create("201470")
                        .name("William Thorbecke (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("AUS DOM PRE PRO THA")
                        .providedGameAction(williamDiscardUnlockMinion()));

        add(cards, CardBuilder.create("201471")
                        .name("Winterlich (G6)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom for MYT OBT")
                        .costModifier(winterlichChangelingDiscount()));

        add(cards, CardBuilder.create("201472")
                        .name("Wise Frog (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel qui OBF")
                        .bloodCursed()
                        .combatModifier(firstStrikeVsYoungerVampire())
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "wiseFrogFirstStrikeYounger", "Strikes with first strike in combat with a younger vampire")));

        add(cards, CardBuilder.create("201473")
                        .name("Wolf Valentine (G2)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for VAL")
                        .providedGameAction(wolfValentineTremerePress()));

        add(cards, CardBuilder.create("201474")
                        .name("Wolfgang (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for obf pot"));

        add(cards, CardBuilder.create("201475")
                        .name("Wren (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf pro"));

        add(cards, CardBuilder.create("201476")
                        .name("Wynn (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("obf pot ANI FOR PRO")
                        .gameAction(wynnRush()));

        add(cards, CardBuilder.create("201477")
                        .name("Xaviar (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus cel pot ANI FOR PRO")
                        .combatEffect(CombatEffectDefinition.builder("201477:prevent")
                                .duration(CombatEffectDuration.COMBAT)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create("201477:strength")
                                .name("Xaviar: Burn 2 Blood for +2 Strength")
                                .combat(CombatEffectDefinition.builder("201477:strength")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 2, "+2 strength from Xaviar")
                                        .onAttach((game, combat, effect) -> effect.subject()
                                                .ifPresent(s -> StandardGameActions.payBlood(s, 2))))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(2),
                                        (game, subject) -> game != null
                                                && subject != null
                                                && !subject.isContested()
                                                && game.view().currentCombat()
                                                        .map(c -> c.attachedEffects().stream().noneMatch(e ->
                                                                "201477:strength".equals(e.definitionId())
                                                                        && Optional.of(subject.id()).equals(e.subjectId())))
                                                        .orElse(false)))));

        add(cards, CardBuilder.create("201478")
                        .name("Xaviar (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("aus cel pot ABO ANI FOR PRO")
                        .advanced()
                        .providedGameAction(xaviarPostReferendumUnlock()));

        add(cards, CardBuilder.create("201479")
                        .name("Xendil Charmer (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("obf CEL PRO SER"));

        add(cards, CardBuilder.create("201480")
                        .name("Xeper, Sultan of Lepers (G6)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani dai pro OBF PRE")
                        .infernal());

        add(cards, CardBuilder.create("201481")
                        .name("Xian \"DziDzat155\" Quan (G4)")
                        .type("Imbued")
                        .clan("Defender")
                        .capacity(4)
                        .group(4)
                        .disciplines("def inn"));

        add(cards, CardBuilder.create("201778")
                        .name("Ximena (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pre")
                        .path("Cathari"));

        add(cards, CardBuilder.create("201482")
                        .name("Xipe Totec (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Guatemala City")
                        .disciplines("ANI AUS PRO VIC")
                        .strength(2)
                        .gameAction(xipeStealAllyOrRetainer()));

        add(cards, CardBuilder.create("201691")
                        .name("Yael (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom for"));

        add(cards, CardBuilder.create("201483")
                        .name("Yasmin the Black (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pre AUS THA")
                        .blackHand());

        add(cards, CardBuilder.create("201484")
                        .name("Yavu Matebo (G4)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("abo AUS DOM NEC")
                        .scarce());

        add(cards, CardBuilder.create("201485")
                        .name("Yazid Tamari (G3)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom obf CEL QUI")
                        .blackHand()
                        .seraph()
                        .bleed(2));

        add(cards, CardBuilder.create("201486")
                        .name("Yazid Tamari (G3 ADV)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom obf CEL QUI")
                        .advanced()
                        .blackHand()
                        .attributeEffect(yazidMergedAnarchSect())
                        .actionModifier(stealthOnDirected(1)));

        add(cards, CardBuilder.create("201716")
                        .name("Yewon Ong (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Singapore")
                        .disciplines("for DOM OBL POT")
                        .providedGameAction(pollingDiscardForVote(
                                "201716:vote",
                                "Yewon Ong: Discard [obl] for +1 Vote",
                                card -> card.get(Disciplines.OBLIVION) != null)));

        add(cards, CardBuilder.create("201487")
                        .name("Yitzak (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pre AUS CEL THA")
                        .gameAction(yitzakLockYoungerAction()));

        add(cards, CardBuilder.create("201488")
                        .name("Yong-Sun, Harmonist (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("aus ANI OBF POT THA")
                        .providedGameAction(yongSunBurnPreyCrypt()));

        add(cards, CardBuilder.create("201489")
                        .name("Yong-Sun, Harmonist (G2 ADV)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("aus ANI OBF POT THA")
                        .advanced()
                        .actionModifier(yongSunAdvAshHeapVampiresBleed()));
    }

    /**
     * Registers part 2 of CryptCardsWtoZ (25 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201490")
                        .name("Yorik (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dem obf"));

        add(cards, CardBuilder.create("201491")
                        .name("Ysador the Foul (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("obt ANI DEM FOR OBF POT"));

        add(cards, CardBuilder.create("201492")
                        .name("Yseult (G3)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("FOR MEL PRE")
                        .actionModifier(cannotBlockCapacityAtLeast(5))
                        .trigger(CryptCardHelpers.yseultMelReplaceTrigger())
                        .providedGameAction(yseultMelExtraDraw()));

        add(cards, CardBuilder.create("201779")
                        .name("Yurena, The Boor (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("tha")
                        .path("Death and the Soul"));

        add(cards, CardBuilder.create("201494")
                        .name("Yuri Kerezenski (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus for vic ANI"));

        add(cards, CardBuilder.create("201493")
                        .name("Yuri, The Talon (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot pre"));

        add(cards, CardBuilder.create("201495")
                        .name("Yusuf, Scribe of Alamut (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus obf qui CEL")
                        .bloodCursed()
                        .trigger(yusufBanuEquipUnlockTrigger())
                        .providedGameAction(yusufDiscardUnlock()));

        add(cards, CardBuilder.create("201496")
                        .name("Yvette, The Hopeless (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel"));

        add(cards, CardBuilder.create("201497")
                        .name("Zachary (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for pre CEL OBF PRO"));

        add(cards, CardBuilder.create("201498")
                        .name("Zack North (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pot pro")
                        .strength(2));

        add(cards, CardBuilder.create("201499")
                        .name("Zack North (G1 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.ANARCH)
                        .disciplines("for pot ANI PRO")
                        .advanced()
                        .gameAction(zackNorthAdvMergedAggHand()));

        add(cards, CardBuilder.create("201692")
                        .name("Zafira (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("obf PRE"));

        add(cards, CardBuilder.create("201500")
                        .name("Zahir, Hand of the Silsila (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("qui tha CEL OBF")
                        .bloodCursed()
                        .providedGameAction(zahirSearchContract()));

        add(cards, CardBuilder.create("201501")
                        .name("Zane (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus dom THA")
                        .gameAction(GameActionDefinitionBuilder.create("201501:contest_prince_title")
                                .name("Zane: Contest Prince Title")
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .political())
                                .political(ReferendumDefinition.builder()
                                        .term(net.vekn.vtes.effects.arguments.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                .regions(Region.READY)
                                                .candidates(av -> av.game().views()
                                                        .filter(target -> target.optionalEnum(Attributes.REGION, Region.class, null)
                                                                        == Region.READY
                                                                && !target.isContested()
                                                                && isVampire().test(av.game(), target)
                                                                && target.enumValue(Attributes.TITLE, Title.class, null).value()
                                                                        == Title.PRINCE)
                                                        .filter(target -> {
                                                            String city = target.optionalString(Attributes.CITY)
                                                                    .or(() -> target.optionalCard().map(c -> c.get(Card.CITY)))
                                                                    .orElse(null);
                                                            return city != null && !city.isBlank();
                                                        })
                                                        .map(View::id)
                                                        .toList())
                                                .build())
                                        .resolvePassed((game, referendum) -> {
                                            View targetPrince = referendum.targetMinion().orElse(null);
                                            View zane = game.view().currentAction()
                                                    .map(ActionView::actingMinion)
                                                    .orElse(null);
                                            if (targetPrince == null || zane == null) {
                                                return;
                                            }
                                            String city = targetPrince.optionalString(Attributes.CITY)
                                                    .or(() -> targetPrince.optionalCard().map(c -> c.get(Card.CITY)))
                                                    .orElse(null);
                                            if (city == null || city.isBlank()) {
                                                return;
                                            }
                                            zane.set(Attributes.TITLE, Title.PRINCE);
                                            zane.set(Attributes.CITY, city);
                                            game.checkTitleContest(Title.PRINCE, city);
                                        }))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject.enumValue(Attributes.TITLE, Title.class, null).value() != Title.PRINCE
                                                && game.views().anyMatch(v ->
                                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                && !v.isContested()
                                                                && isVampire().test(game, v)
                                                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE
                                                                && v.optionalString(Attributes.CITY)
                                                                        .or(() -> v.optionalCard().map(c -> c.get(Card.CITY)))
                                                                        .filter(c -> !c.isBlank())
                                                                        .isPresent())))));

        add(cards, CardBuilder.create("201502")
                        .name("Zayyat, The Sandstorm (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus qui tha ANI FOR PRO")
                        .gameAction(zayyatTransferToUncontrolled())
                        .providedGameAction(zayyatBurn2For2Stealth()));

        add(cards, CardBuilder.create("201780")
                        .name("Zbigniew, Hunter of Mekhet (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom tha OBL")
                        .path("Death and the Soul"));

        add(cards, CardBuilder.create("201503")
                        .name("Zebulon (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pro OBF"));

        add(cards, CardBuilder.create("201504")
                        .name("Zelios (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pro ANI OBF POT")
                        .strength(2)
                        .alternateCostSource(zeliosAlternateCostSource())
                        .providedGameAction(zeliosPayLocationPool()));

        add(cards, CardBuilder.create("201505")
                        .name("Zhara (G3)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .disciplines("ani for pre")
                        .selfRescueCostDelta(-1));

        add(cards, CardBuilder.create("201506")
                        .name("Zhenga (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obf pre SER"));

        add(cards, CardBuilder.create("201507")
                        .name("Zip (G3)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani"));

        add(cards, CardBuilder.create("201508")
                        .name("Zizi (G6)")
                        .type("Vampire")
                        .subtype("Budapest")
                        .clan("Blood Brother")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("san vic")
                        .sterile());

        add(cards, CardBuilder.create("201509")
                        .name("Z\u00f6e (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS")
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.HUNT, -1)));

        add(cards, CardBuilder.create("201510")
                        .name("Zubeida (G5)")
                        .type("Vampire")
                        .clan("Abomination")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("for ser OBF PRE PRO")
                        .scarce()
                        .blackHand()
                        .sterile()
                        .actionModifier(zubeidaNoBigVampireBleed()));

        add(cards, CardBuilder.create("201511")
                        .name("Zygodat (G4)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot AUS NEC"));
    }

private static final String WILLIAM_USED_ACTION = "williamStealthAction";

/** Serialized vampire flag set after controller replaces a {@code [mel]} card played by {@code Yseult} ({@code 201492}). */
    public static final String YSEULT_EXTRA_DRAW_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("yseultExtraDrawReady");

/** Boolean flag on {@code Yusuf, Scribe of Alamut} ({@code 201495}) arming discard-phase unlock. */
    public static final String YUSUF_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("yusufUnlockReady");

private static ActionModifier cannotBlockCapacityAtLeast(int minCap) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value() >= minCap;
            }
        };
    }

private static List<UUID> findPreyWithNonEmptyCrypt(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        return (prey != null && !prey.isOusted() && !prey.crypt().isEmpty())
                ? List.of(prey.id())
                : List.of();
    }

private static List<UUID> findReadyYoungerVampires(Game game, View ref) {
        int cap = ref.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(ref.id()))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .map(View::id)
                .toList();
    }

private static List<UUID> findStealableAlliesOrRetainers(Game game, UUID controllerId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> !controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> (CardRequirements.isAlly().test(game, v)
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        || v.optionalCard()
                                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findYoungerUncontrolledVampires(Game game, View zayyat) {
        UUID ctrlId = zayyat.controllerId();
        int cap = zayyat.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        || ctrlId.equals(v.optionalId(Attributes.OWNER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .map(View::id)
                .toList();
    }

private static CombatModifier firstStrikeVsYoungerVampire() {
        return new CombatModifier() {
            @Override
            public boolean hasFirstStrike(Game game, CombatView combat, View source, View striker, View opposing) {
                return source.id().equals(striker.id())
                        && CardRequirements.isVampire().test(game, opposing)
                        && opposing.integerValue(Attributes.CAPACITY, 0).value()
                                < striker.integerValue(Attributes.CAPACITY, 0).value();
            }
        };
    }

private static boolean isContractLibraryCard(CardView c) {
        return c.optionalCard()
                .map(card -> card.hasSubtype("Contract"))
                .orElse(false);
    }

private static boolean isLockedControlledMinion(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && v.optionalBoolean(Attributes.LOCKED, false)
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && (isVampire().test(game, v) || isAlly().test(game, v));
    }

private static ActionModifier stealthOnDirected(int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) && action.isDirected() ? delta : 0;
            }
        };
    }

/**
     * Builds the master-card pool surcharge {@link CostModifier} of {@code Walker Grimes}
     * ({@code 201462}): master cards played by Walker's controller targeting Walker cost +1 pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier walkerGrimesMasterSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.actionType() != GameActionType.MASTER
                    || ctx.payingPlayer() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            GameActionView ga = ctx.game().view().currentGameAction().orElse(null);
            if (ga == null) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID targetMinionId = ga.optionalId(Attributes.TARGET_MINION)
                    .or(() -> Optional.ofNullable(ga.parent()).flatMap(p -> p.optionalId(Attributes.TARGET_MINION)))
                    .orElse(null);
            if (targetMinionId == null || !ctx.game().hasView(targetMinionId)) {
                return CostModifier.CostDelta.ZERO;
            }
            View target = ctx.game().getView(targetMinionId);
            boolean isControllersWalker = !target.isContested()
                    && "201462".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                    && ctx.payingPlayer().id().equals(target.optionalId(Attributes.CONTROLLER).orElse(null));
            return isControllersWalker ? CostModifier.CostDelta.pool(1) : CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the once-per-combat combat-card cancellation ability of {@code Watenda}
     * ({@code 201464}): cancel the effect of a combat card played by the opposing minion by
     * burning blood equal to its blood or pool cost.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder watendaCancelCombatCard() {
        String actionId = "201464:cancel_combat_card";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Watenda: Burn Blood Equal to Cost to Cancel Opposing Combat Card")
                .use()
                .cancelWindow()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.isUsedInCombat(actionId)
                                    || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || !combat.isCombatant(subject.id())) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            GameActionView pending = game.view().currentGameAction().orElse(null);
                            if (pending == null || oppId == null
                                    || !pending.subjectId().map(oppId::equals).orElse(false)) {
                                return false;
                            }
                            Card played = pending.provider().flatMap(View::optionalCard).orElse(null);
                            if (played == null || !"Combat".equalsIgnoreCase(played.get(Card.TYPE))) {
                                return false;
                            }
                            int cost = CryptCardHelpers.parseIntSafe(played.get(Card.BLOOD_COST), 0)
                                    + CryptCardHelpers.parseIntSafe(played.get(Card.POOL_COST), 0);
                            return subject.optionalInteger(Attributes.BLOOD, 0) >= cost;
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(watenda -> {
                    GameActionView pending = av.parent();
                    Card played = pending != null
                            ? pending.provider().flatMap(View::optionalCard).orElse(null)
                            : null;
                    int cost = played != null
                            ? CryptCardHelpers.parseIntSafe(played.get(Card.BLOOD_COST), 0)
                                    + CryptCardHelpers.parseIntSafe(played.get(Card.POOL_COST), 0)
                            : 0;
                    if (cost > 0) {
                        if (watenda.optionalInteger(Attributes.BLOOD, 0) < cost) {
                            return;
                        }
                        StandardGameActions.payBlood(watenda, cost);
                    }
                    watenda.markUsedInCombat(actionId);
                    av.cancelParent();
                }));
    }

private static ActionModifier weirichControlledPrimogenStealthAura() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && Objects.equals(actingMinion.controllerId(), source.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, actingMinion)
                        && !actingMinion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && actingMinion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the once-per-action stealth boost of {@code William Biltmore} ({@code 201469}): burn
     * 1 blood to get {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder williamBurnBloodForStealth() {
        return GameActionDefinitionBuilder.create("201469:burn_for_stealth")
                .name("William Biltmore: Burn 1 Blood for +1 Stealth (Once Per Action)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && action.intercept() >= action.stealth()
                            && !action.id().toString().equals(provider.optionalString(WILLIAM_USED_ACTION).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(william -> {
    ActionView action = game.view().mandatoryCurrentAction();
                            if (william.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(william, 1);
                                william.set(WILLIAM_USED_ACTION, action.id().toString());
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            }
                        }));
    }

/**
     * Builds the discard-phase unlock ability of {@code William Thorbecke} ({@code 201470}):
     * during your discard phase, burn 2 blood to unlock a minion you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder williamDiscardUnlockMinion() {
        String actionId = "201470:discard_unlock_minion";
        return GameActionDefinitionBuilder.create(actionId)
                .name("William Thorbecke: Burn 2 Blood to Unlock a Minion You Control")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(william -> av.game().views()
                                .filter(v -> isLockedControlledMinion(av.game(), william.controllerId(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.views().anyMatch(v -> isLockedControlledMinion(game, subject.id(), v)))
                .evaluate((game, av) -> av.provider().ifPresent(william -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(william, 2);
                            target.set(Attributes.LOCKED, false);
                        })));
    }

/**
     * Builds the Changeling ally pool discount of {@code Winterlich} ({@code 201471}): while ready,
     * changelings cost controller 1 fewer pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier winterlichChangelingDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingPlayer() == null || ctx.game() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Changeling".equalsIgnoreCase(ctx.card().get(Card.SUBTYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID playerId = ctx.payingPlayer().id();
            boolean winterlichReady = ctx.game().views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && "201471".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            return (winterlichReady && ctx.basePoolCost() > 0)
                    ? CostModifier.CostDelta.pool(-1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the conditional press-to-continue ability of {@code Wolf Valentine} ({@code 201473}):
     * 1 optional press per combat, only usable to continue combat, when in combat with a Tremere.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder wolfValentineTremerePress() {
        String actionId = "201473:tremere_press";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Wolf Valentine: 1 Optional Press to Continue vs Tremere")
                .combat(CombatEffectDefinition.builder("201473:press_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("201473:press")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested() || subject.isUsedInCombat(actionId)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.PRESS) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            return oppId != null && game.hasView(oppId)
                                    && hasClan("Tremere").test(game, game.getView(oppId));
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(w -> w.markUsedInCombat(actionId)));
    }

/**
     * Builds the enter-combat action of {@code Wynn} ({@code 201476}): +1 stealth Ⓓ enter combat
     * with a vampire controlled by predator or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder wynnRush() {
        return CryptCardHelpers.enterCombatAction(
                "201476", "Wynn: Enter Combat with Predator/Prey Vampire (+1 Stealth)", 1, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && CryptCardHelpers.isControlledByPredatorOrPrey(actor, cand));
    }

/**
     * Builds the post-referendum unlock ability of {@code Xaviar (ADV)} ({@code 201478}): during
     * the {@link ReferendumState#POST_REFERENDUM} window after a referendum called by Xaviar
     * passes, his controller may unlock him.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder xaviarPostReferendumUnlock() {
        return GameActionDefinitionBuilder.create("201478:post_ref_unlock")
                .name("Xaviar (ADV): Unlock After Passing Referendum")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || ref.outcome().orElse(null) != ReferendumOutcome.PASSED) {
                        return false;
                    }
                    if (ref.state() != ReferendumState.POST_REFERENDUM
                            && game.view().currentWindow() != GameWindow.REFERENDUM_POST) {
                        return false;
                    }
                    return ref.callingMinionId()
                            .map(provider.id()::equals)
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(xaviar -> {
                    xaviar.set(Attributes.LOCKED, false);
                    game.reconcile();
                }));
    }

/**
     * Builds the steal-ally-or-retainer directed action of {@code Xipe Totec} ({@code 201482}):
     * +1 stealth directed action costing 1 blood to steal an in-play ally or retainer controlled
     * by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder xipeStealAllyOrRetainer() {
        String actionId = "201482:steal_ally_or_retainer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Xipe Totec: Steal an Ally or Retainer (+1 Stealth, Cost 1 Blood, D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View xipe = action.actingMinion();
                            StandardGameActions.payBlood(xipe, 1);
                            action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(View::isInPlay)
                                    .ifPresent(target -> {
                                        if (CardRequirements.isAlly().test(game, target)) {
                                            target.set(Attributes.CONTROLLER, xipe.controllerId());
                                        } else {
                                            target.attachedToId()
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(oldHost -> oldHost.detachView(target));
                                            target.set(Attributes.CONTROLLER, xipe.controllerId());
                                            xipe.attachView(target);
                                        }
                                        game.reconcile();
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an in-play ally or retainer controlled by another Methuselah to steal")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findStealableAlliesOrRetainers(av.game(), av.controllerId()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findStealableAlliesOrRetainers(game, subject.controllerId()).isEmpty()));
    }

/**
     * Builds the {@code [MERGED]} Anarch sect attribute effect of {@code Yazid Tamari (ADV)}
     * ({@code 201486}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect yazidMergedAnarchSect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.SECT;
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
                return (value != null ? value : Value.of(Sect.SABBAT.name()))
                        .alter(Sect.ANARCH.name(), "Yazid Tamari (ADV) [MERGED: Anarch]");
            }
        };
    }

/**
     * Builds the locking directed action of {@code Yitzak} ({@code 201487}): lock a younger
     * vampire and prevent it from unlocking as normal during its next unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder yitzakLockYoungerAction() {
        String actionId = "201487:lock_younger";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Yitzak: Lock a Younger Vampire (Skips Next Unlock)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> {
                                    target.set(Attributes.LOCKED, true);
                                    target.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(y -> findReadyYoungerVampires(av.game(), y))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findReadyYoungerVampires(game, actor).isEmpty()));
    }

private static ActionModifier yongSunAdvAshHeapVampiresBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                return (int) targetPlayer.ashHeap().stream()
                        .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                        .count();
            }
        };
    }

/**
     * Builds the directed action of {@code Yong-Sun, Harmonist} ({@code 201488}): burn the top
     * card of your prey's crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder yongSunBurnPreyCrypt() {
        return GameActionDefinitionBuilder.create("201488:burn_prey_crypt")
                .name("Yong-Sun: Burn Top Card of Prey's Crypt (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetPlayerId()
                                .map(game.view()::player)
                                .filter(p -> !p.isOusted() && !p.crypt().isEmpty())
                                .ifPresent(prey -> {
                                    CardView top = prey.crypt().stream()
                                            .min(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                                            .orElse(prey.crypt().getFirst());
                                    top.moveTo(Region.ASH_HEAP);
                                    prey.reconcile();
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(y -> findPreyWithNonEmptyCrypt(av.game(), y))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findPreyWithNonEmptyCrypt(game, subject).isEmpty()));
    }

/**
     * Builds the Melpominee replacement extra-draw ability of {@code Yseult} ({@code 201492}):
     * after controller replaces a card requiring Melpominee {@code [mel]} that Yseult played, draw
     * 1 additional card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder yseultMelExtraDraw() {
        return GameActionDefinitionBuilder.create("201492:mel_extra_draw")
                .name("Yseult: Draw 1 Additional Card After Replacing a [mel] Card Yseult Played")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(YSEULT_EXTRA_DRAW_READY, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(yseult -> {
                    yseult.set(YSEULT_EXTRA_DRAW_READY, (String) null);
                    PlayerView ctrl = game.view().player(yseult.controllerId());
                    if (ctrl != null && !ctrl.library().isEmpty()) {
                        net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                    }
                }));
    }

private static TriggerDefinitionBuilder yusufBanuEquipUnlockTrigger() {
        return TriggerDefinitionBuilder.create("201495:banu_equip_unlock")
                .name("Yusuf: Arm Discard-Phase Unlock After Equipping Banu Haqim Equipment")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(yusuf -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !yusuf.id().equals(action.actingMinionId())) {
                                return;
                            }
                            Card eqCard = action.sourceCard().flatMap(View::optionalCard)
                                    .or(() -> action.optionalCardId().map(game.cards()::byId))
                                    .orElse(null);
                            if (eqCard != null
                                    && "Equipment".equalsIgnoreCase(eqCard.get(Card.TYPE))
                                    && "Banu Haqim".equalsIgnoreCase(eqCard.get(Card.CLAN))) {
                                yusuf.set(YUSUF_UNLOCK_READY, true);
                            }
                        }));
    }

/**
     * Builds the discard-phase unlock ability of {@code Yusuf, Scribe of Alamut} ({@code 201495}):
     * if Yusuf performed a successful action to equip an equipment requiring a Banu Haqim this
     * turn, he can unlock during controller's discard phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder yusufDiscardUnlock() {
        return GameActionDefinitionBuilder.create("201495:discard_unlock")
                .name("Yusuf: Unlock During Discard Phase")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(YUSUF_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(yusuf -> {
                    yusuf.set(Attributes.LOCKED, false);
                    yusuf.set(YUSUF_UNLOCK_READY, (String) null);
                }));
    }

/**
     * Builds the {@code [MERGED]} combat ability of {@code Zack North (ADV)} ({@code 201499}):
     * once each round of combat, burn 1 blood to make the damage from Zack's hand strikes
     * aggravated for that round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zackNorthAdvMergedAggHand() {
        String actionId = "201499:merged_agg_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Zack North (Merged): Burn 1 Blood for Aggravated Hand Strikes This Round")
                .combat(CombatEffectDefinition.builder(actionId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES,
                                CombatStep.RESOLVE_STRIKES)
                        .aggravatedHandDamage(true))
                .variableBloodCost((game, av) -> 1)
                .assignable(allOf(isVampire(), isMerged()))
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .filter(c -> c.isCombatant(subject.id()))
                                        .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                || c.step() == CombatStep.DETERMINE_RANGE
                                                || c.step() == CombatStep.BEFORE_STRIKES
                                                || c.step() == CombatStep.CHOOSE_STRIKES
                                                || c.step() == CombatStep.RESOLVE_STRIKES)
                                        .filter(c -> !(c.id() + ":" + c.round()).equals(
                                                subject.optionalString("usedRound:" + actionId).orElse(null)))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
    CombatView c = game.view().mandatoryCurrentCombat();
    vamp.set("usedRound:" + actionId, c.id() + ":" + c.round());
}));
    }

/**
     * Builds the {@code +1} stealth library-search action of {@code Zahir, Hand of the Silsila}
     * ({@code 201500}): search library for a contract card, reveal it, move to hand, discard down,
     * and shuffle afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zahirSearchContract() {
        return CryptCardHelpers.librarySearchToHandAction(
                "201500:search_contract",
                "Zahir: Search Library for Contract Card (+1 Stealth)",
                CryptCardsWtoZ::isContractLibraryCard);
    }

/**
     * Builds the once-per-turn stealth boost of {@code Zayyat, The Sandstorm} ({@code 201502}):
     * burn 2 blood to get {@code +2} stealth for the current action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zayyatBurn2For2Stealth() {
        String actionId = "201502:burn_2_stealth_2";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Zayyat: Burn 2 Blood for +2 Stealth (Once Per Turn)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && action.intercept() >= action.stealth();
                })
                .evaluate((game, av) -> av.provider().ifPresent(zayyat -> {
    ActionView action = game.view().mandatoryCurrentAction();
                            if (zayyat.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                StandardGameActions.payBlood(zayyat, 2);
                                zayyat.markUsedThisTurn(actionId);
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 2);
                            }
                        }));
    }

/**
     * Builds the uncontrolled blood-transfer action of {@code Zayyat, The Sandstorm}
     * ({@code 201502}): move up to 3 blood from Zayyat to a younger vampire in your uncontrolled
     * region as a +1 stealth action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zayyatTransferToUncontrolled() {
        String actionId = "201502:transfer_uncontrolled";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Zayyat: Move Up to 3 Blood to a Younger Uncontrolled Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View zayyat = action.actingMinion();
                            action.targetMinion().ifPresent(target -> {
                                    int requested = action.optionalString(Attributes.AMOUNT)
                                            .map(Integer::parseInt)
                                            .orElse(1);
                                    int moved = Math.min(Math.min(3, Math.max(0, requested)),
                                            zayyat.optionalInteger(Attributes.BLOOD, 0));
                                    if (moved > 0) {
                                        StandardGameActions.payBlood(zayyat, moved);
                                        target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + moved);
                                    }
                                });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject().map(z -> findYoungerUncontrolledVampires(av.game(), z))
                                .orElse(List.of()))
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(av -> av.subject().map(z -> Math.min(3, z.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && actor.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && !findYoungerUncontrolledVampires(game, actor).isEmpty()));
    }

/**
     * Builds the {@link CostModifier.AlternateCostSource} for {@code Zelios} ({@code 201504}):
     * if Zelios is ready and unlocked, controller can lock him to pay the pool cost of a location
     * with Zelios's blood instead.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource zeliosAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                if (context == null || context.game() == null || context.payingPlayer() == null
                        || context.card() == null || !context.card().isLocation()) {
                    return 0;
                }
                UUID payerId = context.payingPlayer().id();
                return context.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                        .filter(v -> payerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> "201504".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .mapToInt(v -> v.optionalInteger(Attributes.BLOOD, 0))
                        .sum();
            }
        };
    }

/**
     * Builds the {@code PAY_COST} pool-payment action for {@code Zelios} ({@code 201504}): lock
     * ready unlocked Zelios to pay the remaining pool cost of a location using Zelios's blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zeliosPayLocationPool() {
        return GameActionDefinitionBuilder.create("201504:pay_location_pool")
                .name("Zelios: Lock to Pay Location Pool Cost with Blood")
                .use()
                .usableInPayCost()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    return CardCostCalculator.findActivePayCostView(game)
                            .filter(pay -> subject.id().equals(
                                    pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                            .filter(pay -> pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0)
                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                            .filter(game::hasView)
                            .map(game::getView)
                            .flatMap(View::optionalCard)
                            .filter(Card::isLocation)
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(zelios -> CardCostCalculator
                        .findActivePayCostView(game)
                        .ifPresent(pay -> {
                            int remainingPool = pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
                            int bloodAvail = zelios.optionalInteger(Attributes.BLOOD, 0);
                            int paid = Math.min(remainingPool, bloodAvail);
                            if (paid > 0) {
                                StandardGameActions.payBlood(zelios, paid);
                                zelios.set(Attributes.LOCKED, true);
                                CardCostCalculator.reduceRemainingCost(game, 0, paid);
                            }
                        })));
    }

private static ActionModifier zubeidaNoBigVampireBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasBig = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() > 6);
                return hasBig ? 0 : 1;
            }
        };
    }
}
