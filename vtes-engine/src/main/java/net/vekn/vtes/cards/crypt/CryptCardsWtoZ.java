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
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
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
import net.vekn.vtes.enums.TitleUniqueness;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.pollingDiscardForVote;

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
                        .bleed(2)
                        .providedGameAction(wamukotaInterceptBlock()));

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
                        .gameAction(watendaCancelCombatCard()));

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
                        .blackHand()
                        .gameAction(whiteLilyBeforeRangeWeaponEquip()));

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
                        .titleContestCostModifier(wilhelmTitleContestSurcharge()));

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
                        .gameAction(wolfValentineTremerePress()));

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
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(s -> {
                                            StandardGameActions.payBlood(s, 2);
                                            s.markUsedInCombat("201477:strength");
                                        })))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(2),
                                        (game, subject) -> game != null
                                                && subject != null
                                                && !subject.isAnyContested()
                                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                                && !subject.isUsedInCombat("201477:strength")))));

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
                        .infernal()
                        .referendumModifier(xeperInfernalVotes())
                        .gameAction(xeperStealAlly()));

        add(cards, CardBuilder.create("201481")
                        .name("Xian \"DziDzat155\" Quan (G4)")
                        .type("Imbued")
                        .clan("Defender")
                        .capacity(4)
                        .group(4)
                        .disciplines("def inn")
                        .trigger(xianBlockMonsterTrigger())
                        .providedGameAction(xianGainConvictionPostBlock()));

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
                        .scarce()
                        .providedGameAction(yavuFailActionAsAnnounced()));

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
                        .gameAction(yongSunBurnPreyCrypt()));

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
                        .disciplines("obt ANI DEM FOR OBF POT")
                        .combatModifier(ysadorForbidCloseManeuver()));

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
                        .providedGameAction(zackNorthAdvMergedAggHand()));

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
                        .gameAction(zahirSearchContract()));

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
                                .action(ActionDefinition.builder("201501:contest_prince_title")
                                        .baseStealth(1)
                                        .directed(false)
                                        .political())
                                .political(ReferendumDefinition.builder("201501:ref")
                                        .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                .description("Choose a ready Prince whose title to contest")
                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                .regions(Region.READY)
                                                .candidates(av -> av.game().views()
                                                        .filter(target -> target.optionalEnum(Attributes.REGION, Region.class, null)
                                                                        == Region.READY
                                                                && !target.isAnyContested()
                                                                && isVampire().test(av.game(), target)
                                                                && CardRequirements.hasActualTitle(Title.PRINCE)
                                                                        .test(av.game(), target))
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
                                            if (targetPrince == null || zane == null
                                                    || !targetPrince.isInPlay()
                                                    || targetPrince.isAnyContested()
                                                    || !CardRequirements.hasActualTitle(Title.PRINCE)
                                                            .test(game, targetPrince)) {
                                                return;
                                            }
                                            String city = targetPrince.optionalString(Attributes.CITY)
                                                    .or(() -> targetPrince.optionalCard().map(c -> c.get(Card.CITY)))
                                                    .orElse(null);
                                            if (city == null || city.isBlank()) {
                                                return;
                                            }
                                            zane.set(Attributes.CONTESTED_TITLE, false);
                                            zane.set(Attributes.TITLE, Title.PRINCE);
                                            zane.set(Attributes.CITY, city);
                                            game.checkTitleContest(Title.PRINCE, city);
                                        }))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null
                                                && !subject.isAnyContested()
                                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                                && subject.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.CAMARILLA
                                                && !CardRequirements.hasActualTitle(Title.PRINCE).test(game, subject)
                                                && game.views().anyMatch(v ->
                                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                && !v.isAnyContested()
                                                                && isVampire().test(game, v)
                                                                && CardRequirements.hasActualTitle(Title.PRINCE)
                                                                        .test(game, v)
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
                        .disciplines("obf pre SER")
                        .providedGameAction(zhengaAnnounceBurnBlood())
                        .providedGameAction(zhengaDeployExtraAllyOrRetainer()));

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
                        .sterile()
                        .providedGameAction(ziziUnlockBrother()));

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
                        .disciplines("pot AUS NEC")
                        .trigger(zygodatBleedSuccessTrigger())
                        .providedGameAction(zygodatBurnBledLibrary()));
    }

    private static final String WILLIAM_USED_ACTION = "williamStealthAction";
    private static final String ZHENGA_ANNOUNCED = "zhengaAnnounced";
    private static final String ZHENGA_NEEDS_HAND_REPLACE = "zhengaNeedsHandReplace";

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
        UUID refCtrl = ref.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(ref.id()))
                .filter(v -> !Objects.equals(refCtrl, v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .map(View::id)
                .toList();
    }

    private static List<UUID> findStealableAlliesOrRetainers(Game game, UUID controllerId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isAnyContested())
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
                && !v.isAnyContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && v.optionalBoolean(Attributes.LOCKED, false)
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && CardRequirements.isMinion().test(game, v);
    }

    private static ActionModifier stealthOnDirected(int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) && action.isDirected() ? delta : 0;
            }
        };
    }

    private static boolean isBlockingWindowOrPrompt(Game game) {
        GameWindow window = game.view().currentWindow();
        if (window == GameWindow.CANCEL_WINDOW || window == GameWindow.PAY_COST) {
            return true;
        }
        return game.view().currentGameAction()
                .filter(ga -> ga.state() == GameActionState.INITIALIZING
                        || ga.state() == GameActionState.GATHERING_ARGUMENTS)
                .isPresent();
    }

    private static boolean gameActionTargetsEntity(GameActionView ga, UUID targetId) {
        if (ga == null || targetId == null) {
            return false;
        }
        String targetStr = targetId.toString();
        if (ga.optionalId(Attributes.TARGET_MINION).map(targetId::equals).orElse(false)
                || ga.optionalId(Attributes.TARGET_MINION_2).map(targetId::equals).orElse(false)
                || ga.optionalId(Attributes.TARGET).map(targetId::equals).orElse(false)
                || ga.optionalId(Attributes.TARGET_CARD).map(targetId::equals).orElse(false)) {
            return true;
        }
        String multi = ga.optionalString(Attributes.TARGET_MINIONS).orElse(null);
        if (multi != null && !multi.isBlank()) {
            for (String token : multi.split(",")) {
                if (targetStr.equals(token.trim())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Builds the master-card pool surcharge {@link CostModifier} of {@code Walker Grimes}
     * ({@code 201462}): master cards played by Walker's controller targeting Walker cost +1 pool
     * while Walker is ready, uncontested, and unsuppressed.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier walkerGrimesMasterSurcharge() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.game() == null
                        || ctx.actionType() != GameActionType.MASTER
                        || ctx.payingPlayer() == null
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(ctx.game(), source)
                        || !ctx.payingPlayer().id().equals(source.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return CostDelta.ZERO;
                }
                GameActionView ga = ctx.game().view().currentGameAction().orElse(null);
                if (ga == null) {
                    return CostDelta.ZERO;
                }
                boolean targetsWalker = gameActionTargetsEntity(ga, source.id())
                        || gameActionTargetsEntity(ga.parent(), source.id());
                return targetsWalker ? CostDelta.pool(1) : CostDelta.ZERO;
            }
        };
    }

    /**
     * Builds the block-interception ability of {@code Wamukota} ({@code 201463}): if another
     * Laibon you control is blocked while equipping, recruiting, or employing, lock ready
     * Wamukota before block resolution to lock the blocking minion and have that Laibon continue
     * the action as if unblocked ({@code [LSJ 20070808-1]}, {@code [ANK 20190116]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder wamukotaInterceptBlock() {
        return GameActionDefinitionBuilder.create("201463:intercept_block")
                .name("Wamukota: Lock to Lock Blocker & Continue Laibon Action Unblocked")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || isBlockingWindowOrPrompt(game)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.ACTION_BLOCKED
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                            || action.blockingMinionId().isEmpty()) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    if (actor == null
                            || actor.id().equals(provider.id())
                            || !subject.id().equals(actor.controllerId())
                            || actor.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.LAIBON) {
                        return false;
                    }
                    if (!ActionModifier.isEquipAction(game, action)
                            && !ActionModifier.isRecruitOrEmployAction(game, action)) {
                        return false;
                    }
                    Optional<View> sourceCard = action.sourceCard();
                    if (sourceCard.isPresent()) {
                        Region cardReg = sourceCard.get().optionalEnum(Attributes.REGION, Region.class, null);
                        if (cardReg == Region.REMOVED) {
                            return false;
                        }
                    }
                    return true;
                })
                .evaluate((game, av) -> av.provider().ifPresent(wamukota -> {
                    if (wamukota.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || wamukota.optionalBoolean(Attributes.LOCKED, false)
                            || wamukota.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, wamukota)) {
                        return;
                    }
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (action.state() != ActionState.ACTION_BLOCKED) {
                        return;
                    }
                    wamukota.set(Attributes.LOCKED, true);
                    action.blockingMinion().ifPresent(blocker -> blocker.set(Attributes.LOCKED, true));
                    action.sourceCard().ifPresent(card -> {
                        if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                            card.moveTo(Region.AS_IS_PLAYED);
                        }
                    });
                    action.continueAfterBlock();
                    game.reconcile();
                }));
    }

    private static boolean isCombatCardType(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        if (type == null || type.isBlank()) {
            return false;
        }
        for (String part : type.split("/")) {
            if ("Combat".equalsIgnoreCase(part.trim())) {
                return true;
            }
        }
        return false;
    }

    private static int computeWatendaCancelCost(Game game, View oppMinion, GameActionView pending) {
        View provider = pending.provider().orElse(null);
        Card played = provider != null ? provider.optionalCard().orElse(null) : null;
        if (played == null) {
            return 0;
        }
        int baseBlood = CardCostCalculator.parsePrintedCost(played, Card.BLOOD_COST);
        int basePool = CardCostCalculator.parsePrintedCost(played, Card.POOL_COST);
        int varBlood = pending.definition().variableBloodCost(game, pending);
        int varPool = pending.definition().variablePoolCost(game, pending);
        PlayerView oppPlayer = oppMinion != null ? game.view().player(oppMinion.controllerId()) : null;
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                game,
                played,
                provider,
                pending.definition().type(),
                oppMinion,
                oppPlayer,
                pending.optionalString(Attributes.EFFECT_LEVEL).orElse(null),
                baseBlood,
                basePool,
                varBlood,
                varPool);
        CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(ctx);
        return eff.bloodCost() + eff.poolCost();
    }

    /**
     * Builds the once-per-combat combat-card cancellation ability of {@code Watenda}
     * ({@code 201464}): cancel the effect of a combat card played by the opposing minion by
     * burning blood equal to its effective blood or pool cost ({@code [LSJ 20091124]}).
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
                        hasPriority(),
                        (game, subject) -> {
                            if (subject == null
                                    || subject.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, subject)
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
                                    || pending.state() == GameActionState.CANCELLED
                                    || pending.definition().type() != GameActionType.COMBAT
                                    || !pending.subjectId().map(oppId::equals).orElse(false)) {
                                return false;
                            }
                            View provider = pending.provider().orElse(null);
                            if (provider == null || provider.isInPlay()) {
                                return false;
                            }
                            Card played = provider.optionalCard().orElse(null);
                            if (played == null || !isCombatCardType(played)) {
                                return false;
                            }
                            View oppMinion = game.hasView(oppId) ? game.getView(oppId) : null;
                            int cost = computeWatendaCancelCost(game, oppMinion, pending);
                            return subject.optionalInteger(Attributes.BLOOD, 0) >= cost;
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(watenda -> {
                    GameActionView pending = av.parent();
                    if (pending == null || pending.state() == GameActionState.CANCELLED) {
                        return;
                    }
                    View oppMinion = pending.subject().orElse(null);
                    int cost = computeWatendaCancelCost(game, oppMinion, pending);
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

    private static boolean meetsDirectEquipOrDeployRequirements(Game game, View minion, Card card) {
        if (game == null || minion == null || card == null) {
            return false;
        }
        return CardRequirements.evaluateWithoutPlayAsAliases(() -> {
            List<GameActionDefinition> cardActions = card.gameActionIds().stream()
                    .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                    .filter(Objects::nonNull)
                    .filter(d -> d.type() == GameActionType.ACTION)
                    .toList();
            if (!cardActions.isEmpty()) {
                return cardActions.stream().anyMatch(d -> d.isAssignable(game, minion));
            }
            String clan = card.get(Card.CLAN);
            if (clan != null && !clan.isBlank()
                    && !CardRequirements.meetsClanRequirement(clan).test(game, minion)) {
                return false;
            }
            String sect = card.get(Card.SECT);
            if (sect != null && !sect.isBlank()) {
                try {
                    Sect requiredSect = Sect.valueOf(sect.trim().toUpperCase(java.util.Locale.ROOT));
                    if (!CardRequirements.hasSect(requiredSect).test(game, minion)) {
                        return false;
                    }
                } catch (IllegalArgumentException ignored) {
                    // non-enum sect label
                }
            }
            return true;
        });
    }

    private static CardCostCalculator.EffectiveCost directDeployCost(Game game, View minion, View cardView, Card card) {
        PlayerView ctrl = game.view().player(minion.controllerId());
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                game,
                card,
                cardView,
                GameActionType.USE,
                minion,
                ctrl,
                null,
                CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST),
                CardCostCalculator.parsePrintedCost(card, Card.POOL_COST),
                0,
                0);
        return CardCostCalculator.effectiveCost(ctx);
    }

    private static boolean canAffordDirectDeploy(Game game, View minion, View cardView, Card card) {
        PlayerView ctrl = game.view().player(minion.controllerId());
        if (ctrl == null) {
            return false;
        }
        CardCostCalculator.EffectiveCost cost = directDeployCost(game, minion, cardView, card);
        return minion.optionalInteger(Attributes.BLOOD, 0) >= cost.bloodCost()
                && ctrl.pool() >= cost.poolCost();
    }

    private static List<UUID> findWhiteLilyEligibleWeapons(Game game, View whiteLily) {
        if (whiteLily == null
                || whiteLily.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                || whiteLily.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(whiteLily.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.region() == Region.HAND)
                .filter(c -> c.optionalCard()
                        .filter(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)))
                        .filter(card -> card.weaponDefinition().isPresent() || card.hasSubtype("Weapon"))
                        .filter(card -> meetsDirectEquipOrDeployRequirements(game, whiteLily, card))
                        .filter(card -> canAffordDirectDeploy(game, whiteLily, c, card))
                        .isPresent())
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-combat before-range weapon equip ability of {@code White Lily}
     * ({@code 201467}): equip with a weapon from your hand before range is determined
     * (requirements and non-action cost apply as normal; {@code [LSJ 20050913]},
     * {@code [LSJ 20080815]}, {@code [ANK 20201229]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder whiteLilyBeforeRangeWeaponEquip() {
        String actionId = "201467:before_range_weapon_equip";
        return GameActionDefinitionBuilder.create(actionId)
                .name("White Lily: Equip Weapon from Hand Before Range (Once Per Combat)")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a weapon card from your hand to equip")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.subject()
                                .map(w -> findWhiteLilyEligibleWeapons(av.game(), w))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        (game, subject) -> {
                            if (subject == null
                                    || subject.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, subject)
                                    || subject.isUsedInCombat(actionId)
                                    || isBlockingWindowOrPrompt(game)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            return combat != null
                                    && combat.step() == CombatStep.BEFORE_RANGE
                                    && !findWhiteLilyEligibleWeapons(game, subject).isEmpty();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(whiteLily -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                        .ifPresent(weapon -> {
                            Card card = weapon.optionalCard().orElse(null);
                            if (card == null
                                    || whiteLily.isUsedInCombat(actionId)
                                    || !meetsDirectEquipOrDeployRequirements(game, whiteLily, card)
                                    || !canAffordDirectDeploy(game, whiteLily, weapon, card)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(whiteLily.controllerId());
                            CardCostCalculator.EffectiveCost cost = directDeployCost(game, whiteLily, weapon, card);
                            if (cost.bloodCost() > 0) {
                                StandardGameActions.payBlood(whiteLily, cost.bloodCost());
                            }
                            if (cost.poolCost() > 0) {
                                StandardGameActions.payPool(game, ctrl, cost.poolCost());
                            }
                            weapon.moveTo(Region.IN_PLAY);
                            weapon.set(Attributes.CONTROLLER, whiteLily.controllerId());
                            whiteLily.attachView(weapon);
                            whiteLily.markUsedInCombat(actionId);
                            game.checkContest(weapon);
                            game.reconcile();
                            game.queue().push(Events.drawToHandsize(ctrl.id()));
                        })));
    }

    /**
     * Builds the title-contest blood surcharge modifier of {@code Wilhelm Waldburg}
     * ({@code 201468}): any vampire contesting a title with ready Wilhelm pays 1 extra blood
     * to contest it during its controller's unlock phase.
     *
     * @return configured {@link CostModifier.TitleContestCostModifier}
     */
    private static CostModifier.TitleContestCostModifier wilhelmTitleContestSurcharge() {
        return (game, source, contestingVampire) -> {
            if (game == null || source == null || contestingVampire == null
                    || source.id().equals(contestingVampire.id())
                    || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                    || source.isContested()
                    || CombatModifier.isPermanentSuppressed(game, source)
                    || !source.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                    || !contestingVampire.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
                return 0;
            }
            Title wTitle = source.enumValue(Attributes.TITLE, Title.class, null).value();
            Title cTitle = contestingVampire.enumValue(Attributes.TITLE, Title.class, null).value();
            if (wTitle == null || wTitle != cTitle || wTitle.uniqueness() == TitleUniqueness.NON_UNIQUE) {
                return 0;
            }
            if (wTitle.uniqueness() == TitleUniqueness.PER_CITY) {
                String wCity = source.optionalString(Attributes.CITY)
                        .or(() -> source.optionalCard().map(c -> c.get(Card.CITY)))
                        .orElse("");
                String cCity = contestingVampire.optionalString(Attributes.CITY)
                        .or(() -> contestingVampire.optionalCard().map(c -> c.get(Card.CITY)))
                        .orElse("");
                return (!wCity.isBlank() && wCity.equalsIgnoreCase(cCity)) ? 1 : 0;
            }
            if (wTitle.uniqueness() == TitleUniqueness.PER_CLAN) {
                String wClan = source.optionalString(Attributes.CLAN)
                        .or(() -> source.optionalCard().map(c -> c.get(Card.CLAN)))
                        .orElse("");
                String cClan = contestingVampire.optionalString(Attributes.CLAN)
                        .or(() -> contestingVampire.optionalCard().map(c -> c.get(Card.CLAN)))
                        .orElse("");
                return (!wClan.isBlank() && CardRequirements.clansMatch(wClan, cClan)) ? 1 : 0;
            }
            return 1;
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
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || isBlockingWindowOrPrompt(game)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && Optional.of(subject.id()).equals(action.impulsePlayerId())
                            && action.intercept() >= action.stealth()
                            && !action.id().toString().equals(provider.optionalString(WILLIAM_USED_ACTION).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(william -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (william.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !william.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, william)
                            && william.optionalInteger(Attributes.BLOOD, 0) >= 1
                            && !action.id().toString().equals(william.optionalString(WILLIAM_USED_ACTION).orElse(null))) {
                        StandardGameActions.payBlood(william, 1);
                        william.set(WILLIAM_USED_ACTION, action.id().toString());
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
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
                        .description("Choose a locked minion you control to unlock")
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
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !isBlockingWindowOrPrompt(game)
                        && game.views().anyMatch(v -> isLockedControlledMinion(game, subject.id(), v)))
                .evaluate((game, av) -> av.provider().ifPresent(william -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(target -> isLockedControlledMinion(game, william.controllerId(), target))
                        .ifPresent(target -> {
                            if (william.optionalInteger(Attributes.BLOOD, 0) < 2) {
                                return;
                            }
                            StandardGameActions.payBlood(william, 2);
                            target.set(Attributes.LOCKED, false);
                        })));
    }

    /**
     * Builds the Changeling pool discount of {@code Winterlich} ({@code 201471}): while ready,
     * uncontested, and unsuppressed, changelings cost controller 1 fewer pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier winterlichChangelingDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null
                        || ctx.payingPlayer() == null || ctx.game() == null
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(ctx.game(), source)
                        || !ctx.payingPlayer().id().equals(source.optionalId(Attributes.CONTROLLER).orElse(null))
                        || !ctx.card().hasSubtype("Changeling")) {
                    return CostDelta.ZERO;
                }
                return CostDelta.pool(-1);
            }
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
                            if (subject == null
                                    || subject.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, subject)
                                    || subject.isUsedInCombat(actionId)) {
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
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.REFERENDUM_POST
                            || isBlockingWindowOrPrompt(game)) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POST_REFERENDUM
                            || ref.outcome().orElse(null) != ReferendumOutcome.PASSED
                            || !Optional.of(subject.id()).equals(ref.impulsePlayerId())) {
                        return false;
                    }
                    return ref.callingMinionId()
                            .map(provider.id()::equals)
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(xaviar -> {
                    if (xaviar.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || xaviar.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, xaviar)) {
                        return;
                    }
                    xaviar.set(Attributes.LOCKED, false);
                    game.view().currentReferendum().ifPresent(ref -> ref.set(Attributes.CONSECUTIVE_PASSES, 0));
                    game.reconcile();
                }));
    }

    /**
     * Builds the referendum vote bonus of {@code Xeper, Sultan of Lepers} ({@code 201480}):
     * +1 vote for each ready unique infernal vampire his controller controls ({@code [LSJ 20100601]}).
     *
     * @return configured {@link ReferendumModifier}
     */
    private static ReferendumModifier xeperInfernalVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (game == null || source == null || minion == null
                        || !source.id().equals(minion.id())
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(game, source)) {
                    return 0;
                }
                UUID ctrlId = source.controllerId();
                return (int) game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isAnyContested())
                        .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> CardRequirements.isVampire().test(game, v))
                        .filter(v -> v.booleanValue(Card.INFERNAL, false).value())
                        .filter(v -> v.optionalCard().map(Card::isUnique).orElse(true))
                        .count();
            }
        };
    }

    /**
     * Builds the directed steal-ally action of {@code Xeper, Sultan of Lepers} ({@code 201480}):
     * 0-stealth directed action to steal an ally controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder xeperStealAlly() {
        String actionId = "201480:steal_ally";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Xeper: Steal an Ally Controlled by Another Methuselah (D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(0)
                        .resolveAction((game, action) -> {
                            View xeper = action.actingMinion();
                            action.targetMinion()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> !xeper.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isAlly().test(game, v))
                                    .ifPresent(ally -> StandardGameActions.transferAllyControl(
                                            game, ally, action.actingPlayer()));
                        }))
                .argument(StandardGameActions.stealAllyTargetArgument())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && game.view().currentAction().isEmpty()
                                && game.view().currentCombat().isEmpty()
                                && game.view().currentReferendum().isEmpty()
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isAnyContested()
                                                && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && CardRequirements.isAlly().test(game, v))));
    }

    private static List<UUID> findConvictionCardsInHandOrAshHeap(Game game, UUID playerId) {
        PlayerView player = game.view().player(playerId);
        if (player == null) {
            return List.of();
        }
        java.util.List<UUID> result = new java.util.ArrayList<>();
        for (CardView c : player.hand()) {
            if (c.optionalCard().map(card -> "Conviction".equalsIgnoreCase(card.get(Card.TYPE))).orElse(false)) {
                result.add(c.id());
            }
        }
        for (CardView c : player.ashHeap()) {
            if (c.optionalCard().map(card -> "Conviction".equalsIgnoreCase(card.get(Card.TYPE))).orElse(false)) {
                result.add(c.id());
            }
        }
        return result;
    }

    /**
     * Builds the block-monster trigger of {@code Xian "DziDzat155" Quan} ({@code 201481}):
     * records when Xian successfully blocks a monster so he may gain a Conviction card at the end
     * of the action if he is still ready.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder xianBlockMonsterTrigger() {
        return TriggerDefinitionBuilder.create("201481:block_monster_flag")
                .name("Xian Quan: Record Blocking a Monster")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(xian -> xian.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !xian.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, xian))
                        .ifPresent(xian -> {
                            if (!context.blockerId().map(xian.id()::equals).orElse(false)) {
                                return;
                            }
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action == null) {
                                return;
                            }
                            View actor = action.actingMinion();
                            if (actor != null && CardRequirements.isMonster().test(game, actor)) {
                                action.set(Attributes.XIAN_BLOCKED_MONSTER, true);
                            }
                        }));
    }

    /**
     * Builds the end-of-action Conviction gain ability of {@code Xian "DziDzat155" Quan}
     * ({@code 201481}): if Xian successfully blocked a monster and is still ready at the end of
     * the action, gain 1 Conviction card from controller's hand or ash heap.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder xianGainConvictionPostBlock() {
        return GameActionDefinitionBuilder.create("201481:gain_conviction_post_block")
                .name("Xian Quan: Gain 1 Conviction from Hand or Ash Heap After Blocking Monster")
                .use()
                .postActionUse()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Conviction card from your hand or ash heap")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.ASH_HEAP)
                        .candidates(av -> av.provider()
                                .map(xian -> findConvictionCardsInHandOrAshHeap(av.game(), xian.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || isBlockingWindowOrPrompt(game)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.optionalBoolean(Attributes.XIAN_BLOCKED_MONSTER, false)
                            && (action.state() == ActionState.POST_ACTION
                                    || game.view().currentWindow() == GameWindow.POST_ACTION)
                            && Optional.of(subject.id()).equals(action.impulsePlayerId())
                            && !findConvictionCardsInHandOrAshHeap(game, subject.id()).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(xian -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (!action.optionalBoolean(Attributes.XIAN_BLOCKED_MONSTER, false)
                            || xian.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                        return;
                    }
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(conv -> {
                                Region origin = conv.optionalEnum(Attributes.REGION, Region.class, null);
                                if (origin != Region.HAND && origin != Region.ASH_HEAP) {
                                    return;
                                }
                                if (!conv.optionalCard()
                                        .map(c -> "Conviction".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false)) {
                                    return;
                                }
                                action.set(Attributes.XIAN_BLOCKED_MONSTER, false);
                                conv.moveTo(Region.IN_PLAY);
                                conv.set(Attributes.CONTROLLER, xian.controllerId());
                                xian.attachView(conv);
                                game.reconcile();
                                if (origin == Region.HAND) {
                                    game.queue().push(Events.drawToHandsize(xian.controllerId()));
                                }
                            });
                }));
    }

    /**
     * Builds the steal-ally-or-retainer directed action of {@code Xipe Totec} ({@code 201482}):
     * +1 stealth directed action costing 1 blood to steal an in-play ally or retainer controlled
     * by another Methuselah, enforcing uniqueness contesting via standard transfer helpers.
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
                        .variableBloodCost((game, av) -> 1)
                        .resolveAction((game, action) -> {
                            View xipe = action.actingMinion();
                            PlayerView ctrl = action.actingPlayer();
                            action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> !xipe.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .ifPresent(target -> {
                                        if (CardRequirements.isAlly().test(game, target)) {
                                            StandardGameActions.transferAllyControl(game, target, ctrl);
                                        } else {
                                            StandardGameActions.transferRetainerControl(game, target, xipe, ctrl);
                                        }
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
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && game.view().currentAction().isEmpty()
                                && game.view().currentCombat().isEmpty()
                                && game.view().currentReferendum().isEmpty()
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && !findStealableAlliesOrRetainers(game, subject.controllerId()).isEmpty()));
    }

    /**
     * Builds the announce-time action-failing ability of {@code Yavu Matebo} ({@code 201484}):
     * while ready (even if locked), burn 2 blood to cause an ally or younger vampire's action to
     * fail as it is announced, then break any temporary control effects on Yavu and move him to
     * his owner's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder yavuFailActionAsAnnounced() {
        return GameActionDefinitionBuilder.create("201484:fail_action_as_announced")
                .name("Yavu Matebo: Burn 2 Blood to Fail Ally/Younger Action & Move to Uncontrolled")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || isBlockingWindowOrPrompt(game)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !(action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                    || (action.state() == ActionState.SELECT_BLOCKERS
                                            && action.blockingMinionId().isEmpty()))
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    if (actor == null) {
                        return false;
                    }
                    if (CardRequirements.isAlly().test(game, actor)) {
                        return true;
                    }
                    return CardRequirements.isVampire().test(game, actor)
                            && actor.integerValue(Attributes.CAPACITY, 0).value()
                                    < provider.integerValue(Attributes.CAPACITY, 0).value();
                })
                .evaluate((game, av) -> av.provider().ifPresent(yavu -> {
                    if (yavu.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || yavu.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, yavu)
                            || yavu.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            && !(action.state() == ActionState.SELECT_BLOCKERS
                                    && action.blockingMinionId().isEmpty())) {
                        return;
                    }
                    StandardGameActions.payBlood(yavu, 2);
                    action.failFromEffect();
                    UUID ownerId = yavu.ownerId();
                    if (ownerId != null) {
                        yavu.set(Attributes.CONTROLLER, ownerId);
                    }
                    yavu.set(Attributes.LOCKED, false);
                    yavu.moveTo(Region.UNCONTROLLED);
                    game.reconcile();
                }));
    }

    /**
     * Builds the locking directed action of {@code Yitzak} ({@code 201487}): lock a younger
     * opposing vampire and prevent it from unlocking as normal during its next unlock phase.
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
                                .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .ifPresent(target -> {
                                    target.set(Attributes.LOCKED, true);
                                    target.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose an opposing younger ready vampire to lock")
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
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && game.view().currentAction().isEmpty()
                                && game.view().currentCombat().isEmpty()
                                && game.view().currentReferendum().isEmpty()
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && !findReadyYoungerVampires(game, actor).isEmpty()));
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
        String actionId = "201488:burn_prey_crypt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Yong-Sun: Burn Top Card of Prey's Crypt (D)")
                .action(ActionDefinition.builder(actionId)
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
                        .description("Choose your prey whose top crypt card to burn")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(y -> findPreyWithNonEmptyCrypt(av.game(), y))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && game.view().currentAction().isEmpty()
                                && game.view().currentCombat().isEmpty()
                                && game.view().currentReferendum().isEmpty()
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && !findPreyWithNonEmptyCrypt(game, subject).isEmpty()));
    }

    /**
     * Builds the close-maneuver prohibition of {@code Ysador the Foul} ({@code 201491}):
     * non-infernal, non-demon minions opposing Ysador in combat cannot maneuver to close range.
     *
     * @return configured {@link CombatModifier}
     */
    private static CombatModifier ysadorForbidCloseManeuver() {
        return new CombatModifier() {
            @Override
            public boolean isManeuverToCloseForbidden(
                    Game game, CombatView combat, View source, View minion, View opponent) {
                if (game == null || source == null || minion == null || opponent == null
                        || !source.id().equals(opponent.id())
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(game, source)) {
                    return false;
                }
                boolean isInfernal = minion.booleanValue(Card.INFERNAL, false).value();
                boolean isDemon = minion.optionalCard().map(c -> c.hasSubtype("Demon")).orElse(false);
                return !isInfernal && !isDemon;
            }
        };
    }

    /**
     * Builds the Melpominee replacement extra-draw ability of {@code Yseult} ({@code 201492}):
     * after controller replaces a card requiring Melpominee {@code [mel]} that Yseult played
     * (using {@code [mel]}, per {@code [LSJ 20011204-3]}), draw 1 additional card.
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
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.YSEULT_EXTRA_DRAWS_PENDING, 0) <= 0
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || isBlockingWindowOrPrompt(game)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(yseult -> {
                    int pending = yseult.optionalInteger(Attributes.YSEULT_EXTRA_DRAWS_PENDING, 0);
                    if (pending <= 0) {
                        return;
                    }
                    if (pending <= 1) {
                        yseult.set(Attributes.YSEULT_EXTRA_DRAWS_PENDING, (String) null);
                    } else {
                        yseult.set(Attributes.YSEULT_EXTRA_DRAWS_PENDING, pending - 1);
                    }
                    PlayerView ctrl = game.view().player(yseult.controllerId());
                    if (ctrl != null && !ctrl.library().isEmpty()) {
                        net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                    }
                }));
    }

    private static boolean isBanuHaqimEquipmentCard(Card card) {
        if (card == null || !"Equipment".equalsIgnoreCase(card.get(Card.TYPE))) {
            return false;
        }
        String clan = card.get(Card.CLAN);
        return clan != null && !clan.isBlank() && CardRequirements.clansMatch("Banu Haqim", clan);
    }

    private static TriggerDefinitionBuilder yusufBanuEquipUnlockTrigger() {
        return TriggerDefinitionBuilder.create("201495:banu_equip_unlock")
                .name("Yusuf: Arm Discard-Phase Unlock After Equipping Banu Haqim Equipment")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(yusuf -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !yusuf.id().equals(action.actingMinionId())) {
                                return;
                            }
                            Card directEq = action.sourceCard().flatMap(View::optionalCard)
                                    .or(() -> action.optionalCardId().map(game.cards()::byId))
                                    .orElse(null);
                            Card indirectEq = action.targetCard()
                                    .filter(tc -> ActionModifier.isEquipAction(game, action)
                                            || tc.attachedToId().map(yusuf.id()::equals).orElse(false))
                                    .flatMap(View::optionalCard)
                                    .orElse(null);
                            if (isBanuHaqimEquipmentCard(directEq) || isBanuHaqimEquipmentCard(indirectEq)) {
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
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(YUSUF_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && isActivePlayer().test(game, subject)
                        && !isBlockingWindowOrPrompt(game))
                .evaluate((game, av) -> av.provider().ifPresent(yusuf -> {
                    yusuf.set(Attributes.LOCKED, false);
                    yusuf.set(YUSUF_UNLOCK_READY, (String) null);
                    game.reconcile();
                }));
    }

    /**
     * Builds the {@code [MERGED]} combat ability of {@code Zack North (ADV)} ({@code 201499}):
     * once each round of combat (including before strike resolution per {@code [RTR 19960112]}),
     * burn 1 blood to make the damage from Zack's hand strikes aggravated for that round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zackNorthAdvMergedAggHand() {
        String actionId = "201499:merged_agg_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Zack North (Merged): Burn 1 Blood for Aggravated Hand Strikes This Round")
                .use()
                .allowOutOfTurn()
                .preStrikeResolutionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !provider.optionalBoolean(Attributes.MERGED, false)
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || isBlockingWindowOrPrompt(game)) {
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
                    return validStep && !provider.isUsedInCombatRound(actionId);
                })
                .evaluate((game, av) -> av.provider().ifPresent(zack -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    if (zack.optionalBoolean(Attributes.MERGED, false)
                            && zack.optionalInteger(Attributes.BLOOD, 0) >= 1
                            && !zack.isUsedInCombatRound(actionId)) {
                        StandardGameActions.payBlood(zack, 1);
                        zack.markUsedInCombatRound(actionId);
                        combat.attachEffect(
                                StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE,
                                zack.id(),
                                zack.id(),
                                zack.optionalString(Attributes.CARD_ID).orElse(null));
                    }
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
     * burn 2 blood to get {@code +2} stealth for the current action ({@code [ANK 20180719-4]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zayyatBurn2For2Stealth() {
        String actionId = "201502:burn_2_stealth_2";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Zayyat: Burn 2 Blood for +2 Stealth (Once Per Turn)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || isBlockingWindowOrPrompt(game)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && Optional.of(subject.id()).equals(action.impulsePlayerId())
                            && action.intercept() >= action.stealth();
                })
                .evaluate((game, av) -> av.provider().ifPresent(zayyat -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (zayyat.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !zayyat.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, zayyat)
                            && !zayyat.isUsedThisTurn(actionId)
                            && zayyat.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                        StandardGameActions.payBlood(zayyat, 2);
                        zayyat.markUsedThisTurn(actionId);
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 2);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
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
                            int requested = Math.max(1, Math.min(3, action.optionalInteger(Attributes.AMOUNT, 1)));
                            action.targetMinion()
                                    .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                    .ifPresent(target -> {
                                        int moved = Math.min(requested, zayyat.optionalInteger(Attributes.BLOOD, 0));
                                        if (moved > 0) {
                                            zayyat.set(Attributes.BLOOD, zayyat.optionalInteger(Attributes.BLOOD, 0) - moved);
                                            target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + moved);
                                        }
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a younger vampire in your uncontrolled region")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject().map(z -> findYoungerUncontrolledVampires(av.game(), z))
                                .orElse(List.of()))
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how much blood to move")
                        .min(1)
                        .max(av -> av.subject().map(z -> Math.min(3, Math.max(1, z.optionalInteger(Attributes.BLOOD, 0))))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && game.view().currentAction().isEmpty()
                                && game.view().currentCombat().isEmpty()
                                && game.view().currentReferendum().isEmpty()
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && actor.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && !findYoungerUncontrolledVampires(game, actor).isEmpty()));
    }

    /**
     * Builds the {@link CostModifier.AlternateCostSource} for {@code Zelios} ({@code 201504}):
     * if Zelios is ready, unlocked, uncontested, and unsuppressed, controller can lock him to pay
     * the entire pool cost of playing a location card with Zelios's blood instead.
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
                if (context.sourceCardView() != null && context.sourceCardView().isInPlay()) {
                    return 0;
                }
                UUID payerId = context.payingPlayer().id();
                return context.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isAnyContested())
                        .filter(v -> !CombatModifier.isPermanentSuppressed(context.game(), v))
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
     * ready unlocked Zelios to pay the remaining pool cost of playing a location using Zelios's
     * blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zeliosPayLocationPool() {
        return GameActionDefinitionBuilder.create("201504:pay_location_pool")
                .name("Zelios: Lock to Pay Location Pool Cost with Blood")
                .use()
                .allowOutOfTurn()
                .usableInPayCost()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    int bloodAvail = provider.optionalInteger(Attributes.BLOOD, 0);
                    return CardCostCalculator.findActivePayCostView(game)
                            .filter(pay -> subject.id().equals(
                                    pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                            .filter(pay -> {
                                int remainingPool = pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
                                return remainingPool > 0 && bloodAvail >= remainingPool;
                            })
                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(src -> !src.isInPlay())
                            .flatMap(View::optionalCard)
                            .filter(Card::isLocation)
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(zelios -> CardCostCalculator
                        .findActivePayCostView(game)
                        .ifPresent(pay -> {
                            int remainingPool = pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
                            int bloodAvail = zelios.optionalInteger(Attributes.BLOOD, 0);
                            if (remainingPool > 0 && bloodAvail >= remainingPool) {
                                StandardGameActions.payBlood(zelios, remainingPool);
                                zelios.set(Attributes.LOCKED, true);
                                CardCostCalculator.reduceRemainingCost(game, 0, remainingPool);
                            }
                        })));
    }

    private static List<UUID> findEligibleZhengaAlliesOrRetainers(Game game, View zhenga) {
        if (zhenga == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(zhenga.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        boolean noRetainers = zhenga.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value();
        return ctrl.hand().stream()
                .filter(c -> c.region() == Region.HAND)
                .filter(c -> c.optionalCard()
                        .filter(card -> {
                            String type = card.get(Card.TYPE);
                            boolean isAlly = "Ally".equalsIgnoreCase(type);
                            boolean isRetainer = "Retainer".equalsIgnoreCase(type) && !noRetainers;
                            return isAlly || isRetainer;
                        })
                        .filter(card -> meetsDirectEquipOrDeployRequirements(game, zhenga, card))
                        .filter(card -> canAffordDirectDeploy(game, zhenga, c, card))
                        .isPresent())
                .map(View::id)
                .toList();
    }

    /**
     * Builds the announce-time blood-burn ability of {@code Zhenga} ({@code 201506}): as Zhenga
     * announces a recruit or employ action, burn {@code X} blood so that on success she may put
     * up to {@code X} additional allies or retainers from hand into play ({@code [LSJ 20090115-1]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zhengaAnnounceBurnBlood() {
        return GameActionDefinitionBuilder.create("201506:announce_burn_blood")
                .name("Zhenga: Burn X Blood on Recruit/Employ Announcement")
                .use()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how much blood to burn from Zhenga")
                        .min(1)
                        .max(av -> av.provider()
                                .map(z -> Math.max(1, z.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || isBlockingWindowOrPrompt(game)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            && provider.id().equals(action.actingMinionId())
                            && Optional.of(subject.id()).equals(action.impulsePlayerId())
                            && !action.optionalBoolean(ZHENGA_ANNOUNCED, false)
                            && ActionModifier.isRecruitOrEmployAction(game, action);
                })
                .evaluate((game, av) -> av.provider().ifPresent(zhenga -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            || action.optionalBoolean(ZHENGA_ANNOUNCED, false)) {
                        return;
                    }
                    int avail = zhenga.optionalInteger(Attributes.BLOOD, 0);
                    int x = Math.max(1, Math.min(avail, av.optionalInteger(Attributes.AMOUNT, 1)));
                    if (x <= 0 || avail < x) {
                        return;
                    }
                    StandardGameActions.payBlood(zhenga, x);
                    action.set(ZHENGA_ANNOUNCED, true);
                    action.set(Attributes.ZHENGA_EXTRA_DEPLOYS, x);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    /**
     * Builds the post-action additional ally/retainer deployment ability of {@code Zhenga}
     * ({@code 201506}): put up to {@code X} additional allies or retainers from hand directly
     * into play without mid-sequence hand replacement ({@code [LSJ 20060530-1]}) and without
     * opening normal card-play cancellation ({@code [LSJ 20060530-2]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zhengaDeployExtraAllyOrRetainer() {
        return GameActionDefinitionBuilder.create("201506:deploy_extra_ally_or_retainer")
                .name("Zhenga: Put Additional Ally or Retainer from Hand into Play")
                .use()
                .postActionUse()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an additional ally or retainer from your hand to put into play")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(z -> findEligibleZhengaAlliesOrRetainers(av.game(), z))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || isBlockingWindowOrPrompt(game)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.outcome().orElse(null) == ActionOutcome.SUCCESSFUL
                            && (action.state() == ActionState.POST_ACTION
                                    || game.view().currentWindow() == GameWindow.POST_ACTION)
                            && Optional.of(subject.id()).equals(action.impulsePlayerId())
                            && action.optionalInteger(Attributes.ZHENGA_EXTRA_DEPLOYS, 0) > 0
                            && !findEligibleZhengaAlliesOrRetainers(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(zhenga -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    int remaining = action.optionalInteger(Attributes.ZHENGA_EXTRA_DEPLOYS, 0);
                    if (remaining <= 0) {
                        return;
                    }
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                            .ifPresent(cardView -> {
                                Card card = cardView.optionalCard().orElse(null);
                                if (card == null
                                        || !meetsDirectEquipOrDeployRequirements(game, zhenga, card)
                                        || !canAffordDirectDeploy(game, zhenga, cardView, card)) {
                                    return;
                                }
                                PlayerView ctrl = game.view().player(zhenga.controllerId());
                                CardCostCalculator.EffectiveCost cost = directDeployCost(game, zhenga, cardView, card);
                                if (cost.bloodCost() > 0) {
                                    StandardGameActions.payBlood(zhenga, cost.bloodCost());
                                }
                                if (cost.poolCost() > 0) {
                                    StandardGameActions.payPool(game, ctrl, cost.poolCost());
                                }
                                if ("Ally".equalsIgnoreCase(card.get(Card.TYPE))) {
                                    int life = CryptCardHelpers.parseIntSafe(card.get(Card.LIFE), 1);
                                    life += StandardCardFollowUpActions.ashurUballitZombieStartingLifeBonus(game, ctrl.id(), card);
                                    life += StandardCardFollowUpActions.carmineGiovanniWraithStartingLifeBonus(game, card);
                                    cardView.set(Attributes.LIFE, life);
                                    cardView.set(Attributes.STRENGTH, CryptCardHelpers.parseIntSafe(card.get(Card.STRENGTH), 0));
                                    cardView.set(Attributes.BLEED_AMOUNT, CryptCardHelpers.parseIntSafe(card.get(Card.BLEED), 0));
                                    int stealth = CryptCardHelpers.parseIntSafe(card.get(Card.STEALTH), 0);
                                    if (stealth != 0) {
                                        cardView.set(Attributes.STEALTH, stealth);
                                    }
                                    int intercept = CryptCardHelpers.parseIntSafe(card.get(Card.INTERCEPT), 0);
                                    if (intercept != 0) {
                                        cardView.set(Attributes.INTERCEPT, intercept);
                                    }
                                    cardView.set(Attributes.CONTROLLER, ctrl.id());
                                    cardView.set(Attributes.INDEX, ctrl.uncontrolled().size());
                                    cardView.moveTo(Region.UNCONTROLLED);
                                } else {
                                    int life = CryptCardHelpers.parseIntSafe(card.get(Card.LIFE), 1);
                                    if (life > 0) {
                                        life += StandardCardFollowUpActions.ashurUballitZombieStartingLifeBonus(game, ctrl.id(), card);
                                        life += StandardCardFollowUpActions.carmineGiovanniWraithStartingLifeBonus(game, card);
                                        cardView.set(Attributes.LIFE, life);
                                    }
                                    cardView.set(Attributes.CONTROLLER, ctrl.id());
                                    cardView.moveTo(Region.IN_PLAY);
                                    zhenga.attachView(cardView);
                                }
                                game.checkContest(cardView);
                                int nextRemaining = remaining - 1;
                                action.set(Attributes.ZHENGA_EXTRA_DEPLOYS, nextRemaining);
                                action.set(ZHENGA_NEEDS_HAND_REPLACE, true);
                                action.set(Attributes.CONSECUTIVE_PASSES, 0);
                                game.reconcile();
                                if (nextRemaining <= 0 || findEligibleZhengaAlliesOrRetainers(game, zhenga).isEmpty()) {
                                    action.set(ZHENGA_NEEDS_HAND_REPLACE, (String) null);
                                    game.queue().push(Events.drawToHandsize(ctrl.id()));
                                }
                            });
                }));
    }

    private static boolean hasReadyUncontestedViri(Game game, UUID controllerId) {
        return game.views().anyMatch(v ->
                "201453".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
    }

    private static List<UUID> findLockedSameCircleBloodBrothers(Game game, View zizi) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(zizi.id()))
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> hasClan("Blood Brother").test(game, v))
                .filter(v -> ActionModifier.sameBloodBrotherCircleForSanguinus(zizi, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the lock-to-unlock ability of {@code Zizi} ({@code 201508}): while {@code Viri}
     * ({@code 201453}) is in controller's ready region, Zizi can lock to unlock another Blood
     * Brother of the same circle. If Zizi is attempting to block without being awake, locking
     * causes the block attempt to fail ({@code [LSJ 20010702]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ziziUnlockBrother() {
        return GameActionDefinitionBuilder.create("201508:unlock_brother")
                .name("Zizi: Lock to Unlock Another Blood Brother of the Same Circle")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a locked Blood Brother of the same circle to unlock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(zizi -> findLockedSameCircleBloodBrothers(av.game(), zizi))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !isBlockingWindowOrPrompt(game)
                        && hasReadyUncontestedViri(game, subject.id())
                        && !findLockedSameCircleBloodBrothers(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(zizi -> {
                    if (zizi.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || zizi.optionalBoolean(Attributes.LOCKED, false)
                            || zizi.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, zizi)
                            || !hasReadyUncontestedViri(game, zizi.controllerId())) {
                        return;
                    }
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !t.isAnyContested()
                                    && !t.id().equals(zizi.id())
                                    && t.optionalBoolean(Attributes.LOCKED, false)
                                    && hasClan("Blood Brother").test(game, t)
                                    && ActionModifier.sameBloodBrotherCircleForSanguinus(zizi, t))
                            .ifPresent(brother -> {
                                zizi.set(Attributes.LOCKED, true);
                                brother.set(Attributes.LOCKED, false);
                                game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                        .filter(a -> a.blockingMinionId().map(zizi.id()::equals).orElse(false))
                                        .filter(a -> !a.isAwakeForAction(zizi.id()))
                                        .ifPresent(ActionView::failCurrentBlock);
                                game.reconcile();
                            });
                }));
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
                                && !v.isAnyContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() > 6);
                return hasBig ? 0 : 1;
            }
        };
    }

    /**
     * Builds the bleed-resolution trigger of {@code Zygodat} ({@code 201511}): records the bled
     * Methuselah when Zygodat successfully bleeds for positive pool loss.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder zygodatBleedSuccessTrigger() {
        return TriggerDefinitionBuilder.create("201511:bleed_success_flag")
                .name("Zygodat: Record Bled Methuselah for Library Burn")
                .onBleedResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(z -> z.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !z.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, z))
                        .ifPresent(zygodat -> {
                            if (context.bleedPoolLost() <= 0) {
                                return;
                            }
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action != null && zygodat.id().equals(action.actingMinionId())) {
                                UUID bledPlayerId = action.targetPlayerId()
                                        .or(() -> Optional.ofNullable(action.actingPlayer().prey()).map(PlayerView::id))
                                        .orElse(null);
                                if (bledPlayerId != null) {
                                    action.set(Attributes.ZYGODAT_BLED_PLAYER, bledPlayerId);
                                }
                            }
                        }));
    }

    /**
     * Builds the optional post-bleed library-burn ability of {@code Zygodat} ({@code 201511}):
     * after Zygodat successfully bleeds a Methuselah, optionally burn the top 2 cards of that
     * Methuselah's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder zygodatBurnBledLibrary() {
        return GameActionDefinitionBuilder.create("201511:burn_bled_library")
                .name("Zygodat: Burn Top 2 Cards of Bled Methuselah's Library")
                .use()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || isBlockingWindowOrPrompt(game)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !provider.id().equals(action.actingMinionId())
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || (action.state() != ActionState.POST_ACTION
                                    && game.view().currentWindow() != GameWindow.POST_ACTION)
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    return action.optionalId(Attributes.ZYGODAT_BLED_PLAYER)
                            .map(game.view()::player)
                            .filter(p -> !p.isOusted() && !p.library().isEmpty())
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(zygodat -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    UUID targetId = action.optionalId(Attributes.ZYGODAT_BLED_PLAYER).orElse(null);
                    if (targetId == null) {
                        return;
                    }
                    action.set(Attributes.ZYGODAT_BLED_PLAYER, (UUID) null);
                    PlayerView bled = game.view().player(targetId);
                    if (bled == null || bled.isOusted() || bled.library().isEmpty()) {
                        return;
                    }
                    List<CardView> topTwo = bled.library().stream()
                            .sorted(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                            .limit(2)
                            .toList();
                    for (CardView card : topTwo) {
                        card.moveTo(Region.ASH_HEAP);
                    }
                    bled.reconcile();
                }));
    }
}
