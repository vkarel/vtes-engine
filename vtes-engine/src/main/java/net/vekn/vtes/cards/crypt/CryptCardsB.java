package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.Collections;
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
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.CostModifier.CostDelta;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.bartholomewUnlockPoolTrigger;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.intDeltaEffect;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsB, 87 cards).
 */
public final class CryptCardsB {

    private CryptCardsB() {
    }

    /**
     * Registers part 1 of CryptCardsB (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200157")
                        .name("Baba Yaga, the Iron Hag (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(11)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI AUS FOR OBF POT THA")
                        .bleed(2)
                        .strength(2)
                        .trigger(babaYagaRecruitEmployUnlockTrigger())
                        .providedGameAction(babaYagaRecruitEmployUnlock())
                        .providedGameAction(babaYagaAggHandStrike()));

        add(cards, CardBuilder.create("200158")
                        .name("Babalawo Alafin (G4)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani AUS FOR NEC")
                        .providedGameAction(babalawoAlafinDiscardTwo()));

        add(cards, CardBuilder.create("200159")
                        .name("Badger (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot FOR PRO"));

        add(cards, CardBuilder.create("200161")
                        .name("Badr al-Budur (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel dom qui OBF")
                        .bloodCursed());

        add(cards, CardBuilder.create("200160")
                        .name("Badr, Shadow of Granada (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("DOM OBT POT")
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("200160", "obt", false)));

        add(cards, CardBuilder.create("201536")
                        .name("Baixinho (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf"));

        add(cards, CardBuilder.create("200162")
                        .name("Bajazet al-Nasir (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel for pre OBF QUI")
                        .bloodCursed()
                        .providedGameAction(bajazetAggHandStrike()));

        add(cards, CardBuilder.create("200163")
                        .name("Bakr (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dem pro CEL OBF QUI")
                        .bloodCursed()
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200163", "Bakr: Enter Combat (+1 Stealth, Cost 1 Blood)", 1, 1,
                                (actor, target) -> isMinion().test(actor.game(), target))));

        add(cards, CardBuilder.create("200164")
                        .name("Baldesar Rossellini (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for nec DOM POT")
                        .strength(2)
                        .costModifier(baldesarCostModifier()));

        add(cards, CardBuilder.create("200165")
                        .name("Banjoko (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pot DOM")
                        .blackHand()
                        .seraph());

        add(cards, CardBuilder.create("201781")
                        .name("Barachiel (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani AUS DOM FOR")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "201781", "Barachiel: Enter Combat with Minion", 0, 0,
                                (actor, target) -> isMinion().test(actor.game(), target))));

        add(cards, CardBuilder.create("200166")
                        .name("Barbaro Lucchese (G3)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dai obf pre tha")
                        .infernal()
                        .gameAction(barbaroChangeClanAction())
                        .gameAction(barbaroTaintAction()));

        add(cards, CardBuilder.create("200167")
                        .name("The Baron (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dom FOR NEC OBF THN")
                        .bleed(2)
                        .providedGameAction(theBaronLookAtGiovanniHands()));

        add(cards, CardBuilder.create("200168")
                        .name("Baron Dieudonne (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Brussels")
                        .disciplines("ANI OBF POT PRO")
                        .providedGameAction(baronDieudonneUnlock()));

        add(cards, CardBuilder.create("200169")
                        .name("Baroque (G5)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for obf NEC THN")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200169", "Baroque: Enter Combat with Younger Non-Giovanni/Nosferatu", 0, 0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && target.integerValue(Attributes.CAPACITY, 0).value()
                                                < actor.integerValue(Attributes.CAPACITY, 0).value()
                                        && !hasClan("Giovanni").test(actor.game(), target)
                                        && !hasClan("Nosferatu").test(actor.game(), target))));

        add(cards, CardBuilder.create("200170")
                        .name("Barry (G2)")
                        .type("Vampire")
                        .subtype("Chicago")
                        .clan("Blood Brother")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for pot san vic")
                        .sterile()
                        .attributeEffect(strengthVsAllyOrYoungerVampire("Barry")));

        add(cards, CardBuilder.create("200171")
                        .name("Barth (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel PRE")
                        .actionModifier(barthNeighborSmallVampireStealthPenalty()));

        add(cards, CardBuilder.create("200172")
                        .name("Bartholomew (G2)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt AUS MYT NEC")
                        .trigger(bartholomewUnlockPoolTrigger()));

        add(cards, CardBuilder.create("200173")
                        .name("Basil (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf")
                        .attributeEffect(basilOlderOpponentStrengthAura()));

        add(cards, CardBuilder.create("200174")
                        .name("Basilia (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("obf pot ANI FOR PRO")
                        .attributeEffect(CryptCardHelpers.aggravatedHandDamage()));

        add(cards, CardBuilder.create("200175")
                        .name("Basir (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("qui")
                        .bloodCursed()
                        .cannotPlayReactionCards()
                        .actionModifier(CryptCardHelpers.cannotBlock())
                        .trigger(basirDisciplineMasterBloodTrigger()));

        add(cards, CardBuilder.create("200176")
                        .name("Batsheva (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obt pot ANI PRE")
                        .attributeEffect(CryptCardHelpers.conditionalOpponentClanStrength(
                                "Batsheva", "Tzimisce")));

        add(cards, CardBuilder.create("200177")
                        .name("Batsheva (G4 ADV)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obt pot ANI PRE")
                        .advanced()
                        .attributeEffect(batshevaAdvStrength()));

        add(cards, CardBuilder.create("200178")
                        .name("Bear Paw (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre pro ANI"));

        add(cards, CardBuilder.create("200179")
                        .name("Beast, The Leatherface of Detroit (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani cel OBF POT")
                        .strength(2)
                        .cannotHaveEquipmentOrRetainers()
                        .actionModifier(beastRestrictions())
                        .gameAction(beastEnterCombatAny()));

        add(cards, CardBuilder.create("200181")
                        .name("B\u00e9atrice \"Oracle171\" Tremblay (G4)")
                        .type("Imbued")
                        .clan("Innocent")
                        .capacity(3)
                        .group(4)
                        .disciplines("inn ven")
                        .bleed(2)
                        .providedGameAction(beatriceUnlockDamage()));

        add(cards, CardBuilder.create("200180")
                        .name("B\u00e9atrice L'Angou (G2)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom nec MYT"));

        add(cards, CardBuilder.create("200182")
                        .name("Beauregard Krueller (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dem obf"));

        add(cards, CardBuilder.create("200183")
                        .name("Beckett (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel ANI FOR PRO")
                        .gameAction(GameActionDefinitionBuilder.create("200183:draw_three")
                                .name("Beckett: Draw 3 Cards and Discard Down to Hand Size")
                                .action(ActionDefinition.builder("200183:draw_three")
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            action.actingMinion().markUsedThisTurn("200183:draw_three");
                                            PlayerView player = action.actingPlayer();
                                            int toDraw = Math.min(3, player.library().size());
                                            if (toDraw > 0) {
                                                player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                                net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(
                                                        game, player.id(), toDraw);
                                            } else if (player.hand().size() > player.effectiveHandSize()) {
                                                player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                            }
                                        }))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null
                                                && !subject.isUsedThisTurn("200183:draw_three")))));

        add(cards, CardBuilder.create("200184")
                        .name("Beckett (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel tha ANI FOR PRO")
                        .advanced()
                        .trigger(beckettAdvLeaveReadyTrigger())
                        .attributeEffect(CryptCardHelpers.beckettAdvGehennaHandSizeEffect()));

        add(cards, CardBuilder.create("200185")
                        .name("Beetleman (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf ANI"));

        add(cards, CardBuilder.create("200186")
                        .name("Bela (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani obf pro DEM")
                        .stealth(-1)
                        .cannotPerformPoliticalActions());

        add(cards, CardBuilder.create("200187")
                        .name("Bela Kardoza (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom CEL POT PRE VIC")
                        .gameAction(belaKardozaBurnXVotes()));

        add(cards, CardBuilder.create("201537")
                        .name("Belinde (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Copenhagen")
                        .disciplines("ani aus pot OBF"));

        add(cards, CardBuilder.create("200188")
                        .name("Belle Equitone (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ser"));
    }

    /**
     * Registers part 2 of CryptCardsB (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200189")
                        .name("Benedict Giovanni, Agent (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel dom nec FOR POT")
                        .actionModifier(benedictCannotBlockUndirected())
                        .providedGameAction(benedictUnlockSteal()));

        add(cards, CardBuilder.create("201524")
                        .name("Benedito, a Lanterna (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Fortaleza")
                        .disciplines("ani aus obf POT"));

        add(cards, CardBuilder.create("200190")
                        .name("Benjamin Rose (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Washington, D.C.")
                        .disciplines("ani pot AUS OBF")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("200190:political")
                                .name("Benjamin Rose: +1 Hand Size Referendum")
                                .action(ActionDefinition.builder("200190:political")
                                        .actionKind(net.vekn.vtes.enums.ActionKind.POLITICAL)
                                        .baseStealth(1))
                                .political(ReferendumDefinition.builder("200190:ref")
                                        .onStart((game, ref) -> ref.action()
                                                .ifPresent(a -> a.actingMinion().markUsedThisTurn("200190:political")))
                                        .resolvePassed((game, ref) -> {
                                            PlayerView p = ref.callingPlayer();
                                            p.set(Attributes.HAND_SIZE, p.optionalInteger(Attributes.HAND_SIZE, 7) + 1);
                                            net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, p.id());
                                        }))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null
                                                && !subject.isUsedThisTurn("200190:political")))));

        add(cards, CardBuilder.create("201742")
                        .name("Berenguela, The Vicious (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI OBF POT")
                        .path("Caine"));

        add(cards, CardBuilder.create("200191")
                        .name("Bernard, the Scourge (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pre pro")
                        .gameAction(bernardCallBloodHuntSmall()));

        add(cards, CardBuilder.create("200192")
                        .name("Bertrand d'Anjou (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus cel qui")
                        .bloodCursed());

        add(cards, CardBuilder.create("200193")
                        .name("Beth Malcolm (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani FOR PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("200194")
                        .name("Bethany Ray (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus PRE")
                        .actionModifier(CryptCardHelpers.defensiveClanBleedAura(1, "Toreador", "Toreador antitribu")));

        add(cards, CardBuilder.create("200195")
                        .name("Bez Dunsirn (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("POT")
                        .trigger(bezLeaveReadyDiscardTrigger()));

        add(cards, CardBuilder.create("200196")
                        .name("Bianca (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre CEL")
                        .strength(2));

        add(cards, CardBuilder.create("201580")
                        .name("Bijou (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel tha"));

        add(cards, CardBuilder.create("200197")
                        .name("Bill Butler (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pro"));

        add(cards, CardBuilder.create("200198")
                        .name("Billy (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for AUS"));

        add(cards, CardBuilder.create("200199")
                        .name("Bindusara, Historian of the Kindred (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha AUS DOM FOR PRE")
                        .bleed(2)
                        .gameAction(bindusaraSearchLibraryMaster()));

        add(cards, CardBuilder.create("201525")
                        .name("Bituin (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Manila")
                        .disciplines("ani cel dom THA"));

        add(cards, CardBuilder.create("200200")
                        .name("Black Annis (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pro OBF POT")
                        .stealth(1)
                        .strength(2)
                        .actionModifier(blackAnnisNonHuntExtraBloodCheck())
                        .costModifier(blackAnnisNonHuntExtraBloodCostModifier())
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200200", "Black Annis: Enter Combat with Predator/Prey Minion", 0, 0,
                                (actor, cand) -> {
                                    PlayerView ctrl = actor.game().view().player(actor.controllerId());
                                    if (ctrl == null) {
                                        return false;
                                    }
                                    UUID candCtrl = cand.optionalId(Attributes.CONTROLLER).orElse(null);
                                    if (candCtrl == null) {
                                        return false;
                                    }
                                    boolean isPrey = ctrl.prey() != null && candCtrl.equals(ctrl.prey().id());
                                    boolean isPred = ctrl.predator() != null && candCtrl.equals(ctrl.predator().id());
                                    return (isPrey || isPred)
                                            && net.vekn.vtes.cards.CardRequirements.isMinion().test(actor.game(), cand);
                                })));

        add(cards, CardBuilder.create("200201")
                        .name("Black Cat (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre CEL")
                        .costModifier(blackCatEquipmentDiscount()));

        add(cards, CardBuilder.create("200202")
                        .name("Black Lotus (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus obf ser DOM"));

        add(cards, CardBuilder.create("200203")
                        .name("Black Wallace (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obt tha DOM POT"));

        add(cards, CardBuilder.create("200204")
                        .name("Blackhorse Tanner (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS DOM FOR")
                        .blackHand()
                        .trigger(CryptCardHelpers.blackhorseCardPutInHandTrigger())
                        .providedGameAction(blackhorseBottomRedraw()));

        add(cards, CardBuilder.create("200205")
                        .name("Blaise (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf vic ANI CEL")
                        .strength(2));

        add(cards, CardBuilder.create("200206")
                        .name("Blanche Hill (G2)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus FOR OBE")
                        .scarce()
                        .providedGameAction(blancheHuntUnlock()));

        add(cards, CardBuilder.create("200207")
                        .name("Blister (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pot"));

        add(cards, CardBuilder.create("200208")
                        .name("Bloodfeud (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf"));

        add(cards, CardBuilder.create("200209")
                        .name("Bloody Mary (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pre AUS DEM OBF")
                        .bleed(2));

        add(cards, CardBuilder.create("200210")
                        .name("Blythe Candeleria (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus THA")
                        .attributeEffect(CryptCardHelpers.strengthVsClan(-1, "Blythe Candeleria", "Malkavian")));

        add(cards, CardBuilder.create("200211")
                        .name("Bobby Lemon (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pro ANI"));

        add(cards, CardBuilder.create("201528")
                        .name("Boles\u0142aw Gutowski (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani aus cel dom obf pre")
                        .gameAction(boleslawRevealCryptAbility())
                        .attributeEffect(boleslawStrengthBonusEffect()));

        add(cards, CardBuilder.create("200212")
                        .name("Boss Callihan (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for pro PRE")
                        .actionModifier(bossCallihanCannotRescueOthers()));

        add(cards, CardBuilder.create("200213")
                        .name("Boss Callihan (G3 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("dom for pro PRE")
                        .advanced()
                        .actionModifier(CryptCardHelpers.interceptVsSect(Sect.SABBAT, -1))
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.BARON, "Boss Callihan (MERGED: Baron of New York)"))
                        .attributeEffect(CryptCardHelpers.mergedCityEffect(
                                "New York", "Boss Callihan (MERGED: Baron of New York)")));

        add(cards, CardBuilder.create("200214")
                        .name("Bothwell (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani for"));

        add(cards, CardBuilder.create("200215")
                        .name("Boy Toy (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dem"));

        add(cards, CardBuilder.create("200216")
                        .name("Brachah (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for CEL PRE"));

        add(cards, CardBuilder.create("201711")
                        .name("Braden White (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obl pot"));

        add(cards, CardBuilder.create("201581")
                        .name("Brandon Grime (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pot pre tha CEL"));
    }

    /**
     * Registers part 3 of CryptCardsB (17 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201667")
                        .name("Branimira (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Sofia")
                        .disciplines("dom pre pro ANI")
                        .attributeEffect(intDeltaEffect(Attributes.INTERCEPT, 1, "Branimira",
                                host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !host.isContested()
                                        && host.controller() instanceof PlayerView p && p.pool() <= 9)));

        add(cards, CardBuilder.create("200217")
                        .name("Brazil (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus"));

        add(cards, CardBuilder.create("201538")
                        .name("Bret Stryker (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("CEL PRE")
                        .actionModifier(interceptVsTitledVampire(-1)));

        add(cards, CardBuilder.create("200218")
                        .name("Brian Thompson (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi for"));

        add(cards, CardBuilder.create("200219")
                        .name("Brigitte Mandisa (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for obf thn NEC"));

        add(cards, CardBuilder.create("201539")
                        .name("Brock Sterling (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("FOR"));

        add(cards, CardBuilder.create("200220")
                        .name("Bronwen (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("dom obt CEL POT PRE")
                        .combatEffect(bronwenDodgeCombatEffect()));

        add(cards, CardBuilder.create("200221")
                        .name("Brooke (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom tha"));

        add(cards, CardBuilder.create("200222")
                        .name("Bruce de Guy (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("AUS DOM FOR OBT")
                        .bleed(2)
                        .providedGameAction(bruceDeGuyBlockCamarillaVotes()));

        add(cards, CardBuilder.create("200223")
                        .name("Brunhilde (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre ANI FOR PRO")
                        .strength(2)
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Ventrue", 1)));

        add(cards, CardBuilder.create("200224")
                        .name("Brunhilde (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Stockholm")
                        .disciplines("pre ANI FOR PRO")
                        .advanced()
                        .freeGoAnarch()
                        .costModifier(brunhildeGoAnarchCostModifier())
                        .gameAction(brunhildeMergedEnterCombat()));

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
                                .allowOutOfTurn()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().currentGameAction().isPresent()
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.BRUXA_INTERCEPT_ROUND, -1) == round) {
                                        return false;
                                    }
                                    return game.view().currentAction()
                                            .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                            .filter(a -> Optional.of(provider.id()).equals(a.blockingMinionId()))
                                            .filter(a -> Optional.of(subject.id()).equals(a.impulsePlayerId()))
                                            .filter(a -> a.stealth() > a.intercept())
                                            .isPresent();
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(bruxa -> {
                                    ActionView action = game.view().mandatoryCurrentAction();
                                    action.set(Attributes.INTERCEPT,
                                            action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                                    bruxa.set(Attributes.BRUXA_INTERCEPT_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                }))));

        add(cards, CardBuilder.create("200225")
                        .name("Bryan Van Duesen (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pre DOM THA")
                        .bleed(2));

        add(cards, CardBuilder.create("200226")
                        .name("Bulscu (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pot pre AUS FOR")
                        .gameAction(bulscuStealAction()));

        add(cards, CardBuilder.create("200227")
                        .name("Bulscu (G5 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre AUS DOM FOR")
                        .advanced()
                        .strength(2)
                        .actionModifier(bulscuAdvStealthVsLocationOrEquipment())
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.PRINCE, "Bulscu (ADV) [MERGED: Prince of Budapest]"))
                        .attributeEffect(CryptCardHelpers.mergedCityEffect(
                                "Budapest", "Bulscu (ADV) [MERGED: Prince of Budapest]")));

        add(cards, CardBuilder.create("200228")
                        .name("Bupe Kuila (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pre OBF POT SER")
                        .intercept(1));

        add(cards, CardBuilder.create("200229")
                        .name("Byzar (G6)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pre AUS FOR NEC OBF")
                        .stealth(1)
                        .burnReplacesWithTorporAndCounters());
    }

/** Serialized boolean marker on {@code Baba Yaga} when eligible to unlock after recruiting/employing. */
    public static final String BABA_YAGA_UNLOCK_READY =
            MarkerLifetime.ACTION_END.key("babaYagaUnlockReady");

private static final String BAJAZET_USED_COMBAT = "bajazetUsedCombat";

/** Serialized minion attribute counting Barbaro Lucchese's taint counters. */
    public static final String BARBARO_TAINT_COUNTERS = Attributes.BARBARO_TAINT_COUNTERS;

/** String attribute on {@code The Baron} ({@code 200167}) recording last revealed Giovanni controllers. */
    public static final String BARON_REVEALED_PLAYERS = "baronRevealedPlayers";

private static final Set<String> BINDUSARA_LIBRARY_IDS = Set.of("100081", "100620", "100785");

/** Serialized vampire attribute storing the UUID of the last card drawn by {@code Blackhorse Tanner}'s controller. */
    public static final String BLACKHORSE_LAST_DRAWN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("blackhorseLastDrawn");

/**
     * Builds the once-per-round aggravated hand strike activation of {@code Baba Yaga, the Iron Hag}
     * ({@code 200157}): burn 1 blood to make damage from her hand strikes aggravated this round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder babaYagaAggHandStrike() {
        return GameActionDefinitionBuilder.create("200157:agg_hand_strike")
                .name("Baba Yaga: Burn 1 Blood for Aggravated Hand Strikes This Round")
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
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || !combat.isCombatant(provider.id())
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    boolean validStep = combat.step() == CombatStep.BEFORE_STRIKES
                            || combat.step() == CombatStep.CHOOSE_STRIKES
                            || (combat.step() == CombatStep.RESOLVE_STRIKES
                                    && combat.actingDeclaredStrike().isPresent()
                                    && combat.defendingDeclaredStrike().isPresent());
                    if (!validStep) {
                        return false;
                    }
                    boolean usedThisRound = combat.id().toString()
                            .equals(provider.optionalString("babaYagaAggCombat").orElse(null))
                            && provider.optionalInteger("babaYagaAggRound", -1) == combat.round();
                    return !usedThisRound;
                })
                .evaluate((game, av) -> av.provider().ifPresent(baba -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    if (baba.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(baba, 1);
                        baba.set("babaYagaAggCombat", combat.id().toString());
                        baba.set("babaYagaAggRound", combat.round());
                        combat.attachEffect(
                                StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE,
                                baba.id(),
                                baba.id(),
                                baba.optionalString(Attributes.CARD_ID).orElse(null));
                    }
                }));
    }

/**
     * Builds the optional once-per-turn unlock ability of {@code Baba Yaga, the Iron Hag}
     * ({@code 200157}): unlock when she successfully recruits an ally or employs a retainer.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder babaYagaRecruitEmployUnlock() {
        String actionId = "200157:recruit_employ_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Baba Yaga: Unlock After Successful Recruit/Employ")
                .use()
                .allowOutOfTurn()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    if (provider.optionalBoolean(BABA_YAGA_UNLOCK_READY, false)) {
                        return true;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.outcome().orElse(null) == ActionOutcome.SUCCESSFUL
                            && !action.optionalBoolean(Attributes.COST_FIZZLED, false)
                            && (action.state() == ActionState.POST_ACTION
                                    || game.view().currentWindow() == GameWindow.POST_ACTION)
                            && Optional.of(subject.id()).equals(action.impulsePlayerId())
                            && ActionModifier.isRecruitOrEmployAction(game, action);
                })
                .evaluate((game, av) -> av.provider().ifPresent(baba -> {
                    baba.set(Attributes.LOCKED, false);
                    baba.set(BABA_YAGA_UNLOCK_READY, (String) null);
                    baba.markUsedThisTurn(actionId);
                    game.reconcile();
                }));
    }

private static TriggerDefinitionBuilder babaYagaRecruitEmployUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200157:arm_recruit_employ_unlock")
                .name("Baba Yaga: Clear Recruit/Employ Unlock Marker After Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .ifPresent(baba -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action != null && baba.id().equals(action.actingMinionId())) {
                                baba.set(BABA_YAGA_UNLOCK_READY, (String) null);
                            }
                        }));
    }

/**
     * Builds the unlock-phase discard-two ability of {@code Babalawo Alafin} ({@code 200158}):
     * if ready during controller's unlock phase, discard 2 cards (draw afterward); if the two
     * cards are the same, each other Methuselah's hand size is -1 until their next unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder babalawoAlafinDiscardTwo() {
        String actionId = "200158:unlock_discard_two";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Babalawo Alafin: Discard 2 Cards (Same Card: Other Methuselahs -1 Hand Size)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isUsedThisTurn(actionId)
                        && game.view().currentGameAction().isEmpty()
                        && subject != null && subject.id().equals(provider.controllerId())
                        && game.view().player(subject.id()).hand().size() >= 2)
                .argument(EntityChoiceArgument.builder(Attributes.SOURCE_CARD)
                        .description("Choose the first card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a second card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            UUID first = av.optionalId(Attributes.SOURCE_CARD).orElse(null);
                            return av.game().view().player(av.controllerId()).hand().stream()
                                    .filter(c -> !c.id().equals(first))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(alafin -> {
                    UUID firstId = av.mandatoryId(Attributes.SOURCE_CARD);
                    UUID secondId = av.mandatoryId(Attributes.TARGET_CARD);
                    String firstCardId = game.getView(firstId).optionalString(Attributes.CARD_ID).orElse(null);
                    String secondCardId = game.getView(secondId).optionalString(Attributes.CARD_ID).orElse(null);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), firstId);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), secondId);
                    GameEventHandler.enqueueDrawToHandSize(game, av.controllerId());
                    if (firstCardId != null && firstCardId.equals(secondCardId)) {
                        for (PlayerView p : game.view().players()) {
                            if (!p.isOusted() && !p.id().equals(av.controllerId())) {
                                p.set(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK,
                                        p.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0) - 1);
                            }
                        }
                    }
                    alafin.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the once-per-combat aggravated-hand-strike ability of {@code Bajazet al-Nasir}
     * ({@code 200162}): burn 1 blood to make his hand strikes aggravated for the current round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder bajazetAggHandStrike() {
        return GameActionDefinitionBuilder.create("200162:agg_hand_strike")
                .name("Bajazet: Burn 1 Blood for Aggravated Hand Strikes This Round")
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
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || !combat.isCombatant(provider.id())
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    boolean validStep = combat.step() == CombatStep.BEFORE_STRIKES
                            || combat.step() == CombatStep.CHOOSE_STRIKES
                            || (combat.step() == CombatStep.RESOLVE_STRIKES
                                    && combat.actingDeclaredStrike().isPresent()
                                    && combat.defendingDeclaredStrike().isPresent());
                    return validStep
                            && !combat.id().toString().equals(
                                    provider.optionalString(BAJAZET_USED_COMBAT).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(bajazet -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    if (bajazet.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(bajazet, 1);
                        bajazet.set(BAJAZET_USED_COMBAT, combat.id().toString());
                        combat.attachEffect(
                                StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE,
                                bajazet.id(),
                                bajazet.id(),
                                bajazet.optionalString(Attributes.CARD_ID).orElse(null));
                    }
                }));
    }

/**
     * Builds the clan-change action of {@code Barbaro Lucchese} ({@code 200166}): +1 stealth
     * undirected action changing Barbaro's clan to {@code Tremere antitribu}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder barbaroChangeClanAction() {
        String actionId = "200166:change_clan";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Barbaro Lucchese: Change Clan to Tremere antitribu (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View barbaro = action.actingMinion();
                            barbaro.markUsedThisTurn(actionId);
                            barbaro.set(Attributes.CLAN, "Tremere antitribu");
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(actionId)));
    }

/**
     * Builds the taint-counter action of {@code Barbaro Lucchese} ({@code 200166}): +1 stealth
     * directed action putting 1 taint counter on a minion; at 2 taint counters, burn them and the
     * minion becomes infernal.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder barbaroTaintAction() {
        String actionId = "200166:taint_minion";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Barbaro Lucchese: Put 1 Taint Counter on a Minion (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.targetMinion().ifPresent(target -> {
                                int counters = target.optionalInteger(Attributes.BARBARO_TAINT_COUNTERS, 0) + 1;
                                if (counters >= 2) {
                                    target.set(Attributes.BARBARO_TAINT_COUNTERS, (String) null);
                                    target.set(Card.INFERNAL, true);
                                    game.reconcile();
                                } else {
                                    target.set(Attributes.BARBARO_TAINT_COUNTERS, counters);
                                }
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> CardRequirements.isMinion().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(actionId)));
    }

/**
     * Builds the post-action unlock ability of {@code Baron Dieudonne} ({@code 200168}): during
     * controller's minion phase, in the resolve-action ({@link ActionState#POST_ACTION}) step of
     * a successful action Dieudonne performed, burn 1 blood to unlock him.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder baronDieudonneUnlock() {
        return GameActionDefinitionBuilder.create("200168:unlock")
                .name("Baron Dieudonne: Burn 1 Blood to Unlock After Successful Action")
                .use()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MINION
                            || !isActivePlayer().test(game, subject)
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || action.optionalBoolean(Attributes.COST_FIZZLED, false)
                            || !provider.id().equals(action.actingMinionId())
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    return action.state() == ActionState.POST_ACTION
                            || game.view().currentWindow() == GameWindow.POST_ACTION;
                })
                .evaluate((game, av) -> av.provider().ifPresent(baron -> {
                    if (baron.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(baron, 1);
                    baron.set(Attributes.LOCKED, false);
                    game.reconcile();
                }));
    }

private static ActionModifier barthNeighborSmallVampireStealthPenalty() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.optionalBoolean(Attributes.LOCKED, false)) {
                    return 0;
                }
                if (!CardRequirements.isVampire().test(game, actingMinion)
                        || actingMinion.integerValue(Attributes.CAPACITY, 0).value() > 3) {
                    return 0;
                }
                UUID actorCtrl = actingMinion.optionalId(Attributes.CONTROLLER).orElse(null);
                UUID barthCtrl = source.optionalId(Attributes.CONTROLLER).orElse(null);
                if (actorCtrl == null || barthCtrl == null || barthCtrl.equals(actorCtrl)) {
                    return 0;
                }
                PlayerView bp = game.view().player(barthCtrl);
                if (bp == null || bp.isOusted()) {
                    return 0;
                }
                boolean isPrey = bp.prey() != null && actorCtrl.equals(bp.prey().id());
                boolean isPred = bp.predator() != null && actorCtrl.equals(bp.predator().id());
                return (isPrey || isPred) ? -1 : 0;
            }
        };
    }

private static AttributeEffect basilOlderOpponentStrengthAura() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null || host == null || provider.isContested() || host.isContested()
                        || provider.id().equals(host.id())) {
                    return current;
                }
                Game game = host.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())
                        || !provider.id().equals(combat.opposingMinionId(host.id()))) {
                    return current;
                }
                if (!CardRequirements.isVampire().test(game, host)
                        || host.integerValue(Attributes.CAPACITY, 0).value()
                                <= provider.integerValue(Attributes.CAPACITY, 0).value()) {
                    return current;
                }
                int cur = CryptCardHelpers.parseIntSafe(current != null ? current.value() : null, 1);
                return (current != null ? current : Value.of(Integer.toString(cur)))
                        .alter(String.valueOf(cur + 1), "+1 strength vs Basil");
            }
        };
    }

private static TriggerDefinitionBuilder basirDisciplineMasterBloodTrigger() {
        return TriggerDefinitionBuilder.create("200175:discipline_master_gain_blood")
                .name("Basir: Gain 1 Blood When Master Discipline Card Played on Him")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(basir -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            if (playedCard == null
                                    || context.gameActionType().orElse(null) != GameActionType.MASTER
                                    || game.view().phase() != Phase.MASTER
                                    || !basir.controllerId().equals(game.view().activePlayerId())
                                    || !basir.controllerId().equals(context.actingPlayerId().orElse(null))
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

/**
     * Builds the strength modifier of {@code Batsheva (ADV)} ({@code 200177}): {@code +1} strength
     * in combat with a Malkavian; when {@code [MERGED]}, also {@code +1} innate strength (base
     * Batsheva's {@code +1} vs Tzimisce is contributed automatically via {@code optionalMergedCard}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect batshevaAdvStrength() {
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
                if (host == null || host.isContested() || host.game() == null) {
                    return value;
                }
                Game game = host.game();
                boolean merged = host.optionalBoolean(Attributes.MERGED, false);
                int bonus = merged ? 1 : 0;
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat != null && combat.isCombatant(host.id())) {
                    UUID oppId = combat.opposingMinionId(host.id());
                    if (oppId != null && game.hasView(oppId)) {
                        View opp = game.getView(oppId);
                        if (CardRequirements.isVampire().test(game, opp)
                                && (hasClan("Malkavian").test(game, opp)
                                        || (merged && host.optionalMergedCard().isEmpty()
                                                && hasClan("Tzimisce").test(game, opp)))) {
                            bonus += 1;
                        }
                    }
                }
                if (bonus == 0) {
                    return value;
                }
                int base = CryptCardHelpers.parseIntSafe(value != null ? value.value() : null, 1);
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + bonus), "Batsheva (ADV) strength bonus");
            }
        };
    }

/**
     * Builds the directed enter-combat action of {@code Beast, The Leatherface of Detroit}
     * ({@code 200179}): enter combat with any ready minion controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder beastEnterCombatAny() {
        String actionId = "200179:enter_combat_any";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Beast: Enter Combat with Any Ready Minion Controlled by Another Methuselah")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            StandardGameActions.resolveEnterCombatAction(game, action);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> findOtherPlayerReadyMinions(av.game(), actor))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && !findOtherPlayerReadyMinions(game, actor).isEmpty()));
    }

private static ActionModifier beastRestrictions() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id())) {
                    return Optional.empty();
                }
                if (ActionModifier.isEmployRetainerAction(game, action)
                        || action.actionKind() == ActionKind.EQUIP
                        || action.sourceCard().flatMap(View::optionalCard)
                                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false)) {
                    return Optional.of("Beast cannot have or use equipment or retainers");
                }
                if (action.sourceCard().flatMap(View::optionalCard)
                        .map(c -> {
                            String rawType = c.get(Card.TYPE);
                            if (rawType == null) {
                                return false;
                            }
                            for (String part : rawType.split("/")) {
                                if ("Action".equalsIgnoreCase(part.trim())) {
                                    return true;
                                }
                            }
                            return false;
                        })
                        .orElse(false)) {
                    return Optional.of("Beast cannot play action cards");
                }
                return Optional.empty();
            }
        };
    }

/**
     * Builds the leave-ready trigger of {@code Beckett (ADV)} ({@code 200184}): when Beckett
     * leaves the ready region, discard your hand.
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition beckettAdvLeaveReadyTrigger() {
        return TriggerDefinitionBuilder.create("200184:leave_ready_discard_hand")
                .onMinionLeaveReady()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, ctx) -> trigger.source(game)
                        .filter(beckett -> !beckett.isContested())
                        .ifPresent(beckett -> {
                            UUID ctrlId = ctx.previousControllerId().orElse(beckett.controllerId());
                            PlayerView ctrl = ctrlId != null ? game.view().player(ctrlId) : null;
                            if (ctrl == null || ctrl.isOusted()) {
                                return;
                            }
                            for (CardView card : List.copyOf(ctrl.hand())) {
                                StandardGameActions.discardCardFromHandWithoutDraw(game, ctrl.id(), card.id());
                            }
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                        }))
                .build();
    }

/**
     * Builds the polling-step X-blood vote boost of {@code Bela Kardoza} ({@code 200187}): burn
     * {@code X} blood to get {@code +X} votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder belaKardozaBurnXVotes() {
        return GameActionDefinitionBuilder.create("200187:burn_x_votes")
                .name("Bela Kardoza: Burn X Blood for +X Votes")
                .use()
                .allowOutOfTurn()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(av -> 1)
                        .max(av -> av.subject()
                                .map(b -> Math.max(1, b.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentReferendum()
                                        .filter(r -> r.state() == ReferendumState.POLLING)
                                        .filter(r -> !r.optionalBoolean(Attributes.AUTO_PASSED, false))
                                        .filter(r -> Optional.of(subject.controllerId()).equals(r.impulsePlayerId()))
                                        .filter(r -> !r.optionalBoolean("belaKardozaUsed:" + subject.id(), false))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(bela -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    int x = av.optionalInteger(Attributes.AMOUNT, 0);
                    if (ref == null || x < 1 || bela.optionalInteger(Attributes.BLOOD, 0) < x
                            || ref.optionalBoolean("belaKardozaUsed:" + bela.id(), false)) {
                        return;
                    }
                    ref.set("belaKardozaUsed:" + bela.id(), true);
                    StandardGameActions.payBlood(bela, x);
                    ref.addMinionBonusVotes(bela.id(), x);
                }));
    }

/**
     * Builds the {@code +1} stealth political blood-hunt action of {@code Bernard, the Scourge}
     * ({@code 200191}): call a blood hunt on a ready vampire with capacity 4 or less.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder bernardCallBloodHuntSmall() {
        String actionId = "200191:blood_hunt_small";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Bernard, the Scourge: Call Blood Hunt on Cap <= 4 Vampire (+1 Stealth Political)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("200191:ref")
                        .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> findSmallReadyVampires(av.game()))
                                .build())
                        .onStart((game, ref) -> {
                            ref.set(Attributes.BLOOD_HUNT, true);
                            ref.action().ifPresent(a -> a.actingMinion().markUsedThisTurn(actionId));
                        })
                        .resolvePassed((game, ref) -> ref.targetMinion()
                                .ifPresent(target -> net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                                        .resolveBloodHuntTargetBurn(game, ref, target))))
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && !subject.booleanValue(Attributes.CANNOT_CALL_BLOOD_HUNT, false).value()
                                && !findSmallReadyVampires(game).isEmpty()));
    }

/**
     * Builds the leave-ready trigger of {@code Bez Dunsirn} ({@code 200195}): after Bez leaves the
     * ready region, controller discards 2 cards at random.
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition bezLeaveReadyDiscardTrigger() {
        return TriggerDefinitionBuilder.create("200195:leave_ready_discard")
                .onMinionLeaveReady()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, ctx) -> trigger.source(game)
                        .filter(bez -> !bez.isContested())
                        .ifPresent(bez -> {
                            UUID ctrlId = ctx.previousControllerId().orElse(bez.controllerId());
                            PlayerView ctrl = ctrlId != null ? game.view().player(ctrlId) : null;
                            if (ctrl == null || ctrl.isOusted()) {
                                return;
                            }
                            for (int i = 0; i < 2; i++) {
                                List<CardView> hand = ctrl.hand();
                                if (hand.isEmpty()) {
                                    break;
                                }
                                CardView victim = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                                StandardGameActions.discardCardFromHandWithoutDraw(game, ctrl.id(), victim.id());
                            }
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                        }))
                .build();
    }

/**
     * Builds the library-search action of {@code Bindusara, Historian of the Kindred}
     * ({@code 200199}): search controller's library for {@code Arcane Library}, {@code Elder
     * Library}, or {@code Fragment of the Book of Nod}, put it in play paying its normal pool
     * cost, and shuffle the library afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder bindusaraSearchLibraryMaster() {
        String actionId = "200199:search_library_master";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Bindusara: Search Library for Arcane Library / Elder Library / Fragment of the Book of Nod")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            actor.markUsedThisTurn(actionId);
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            action.targetCard()
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                                    .ifPresent(found -> {
                                        Card def = found.optionalCard().orElse(null);
                                        if (def != null && def.isUnique()) {
                                            boolean alreadyControlled = ctrl.controlledPermanents().stream()
                                                    .anyMatch(v -> v.isInPlay()
                                                            && !v.isContested()
                                                            && def.id().equals(v.optionalString(Attributes.CARD_ID)
                                                                    .orElse(null)));
                                            if (alreadyControlled) {
                                                return;
                                            }
                                        }
                                        int poolCost = def != null
                                                ? CardCostCalculator.parsePrintedCost(def, Card.POOL_COST)
                                                : 0;
                                        if (ctrl.pool() >= poolCost) {
                                            if (poolCost > 0) {
                                                StandardGameActions.payPool(game, ctrl, poolCost);
                                            }
                                            found.moveTo(Region.IN_PLAY);
                                            ctrl.attachView(found);
                                            game.checkContest(found);
                                            found.syncProvidedGameActions();
                                            ctrl.reconcile();
                                        }
                                    });
                            if (!ctrl.library().isEmpty()) {
                                ctrl.shuffle(ctrl.library());
                                ctrl.reconcile();
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> findAffordableBindusaraTargets(av.game(), av.controllerId()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && !findAffordableBindusaraTargets(game, actor.controllerId()).isEmpty()));
    }

private static CostModifier blackAnnisNonHuntExtraBloodCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return evaluate(null, ctx);
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                return evaluate(source, ctx);
            }

            private CostDelta evaluate(View source, CostContext ctx) {
                if (ctx == null || ctx.payingMinion() == null || ctx.actionType() != GameActionType.ACTION) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isContested()
                            || !source.isInPlay()
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isContested()
                        || !"200200".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                if (ctx.game() != null && ctx.game().view().currentAction().isPresent()) {
                    ActionView action = ctx.game().view().currentAction().get();
                    if (ctx.payingMinion().id().equals(action.actingMinionId())) {
                        if (action.actionKind() == net.vekn.vtes.enums.ActionKind.HUNT
                                || "200200:enter_combat".equals(action.actionDefinitionId())) {
                            return CostDelta.ZERO;
                        }
                        return CostDelta.blood(1);
                    }
                }
                if (ctx.card() != null && ctx.game() != null) {
                    boolean isHuntCard = ctx.card().gameActions(ctx.game())
                            .anyMatch(ga -> ctx.game().actionDefinitions().findById(ga.id())
                                    .map(ad -> ad.actionKind() == net.vekn.vtes.enums.ActionKind.HUNT)
                                    .orElse(false));
                    if (!isHuntCard) {
                        return CostDelta.blood(1);
                    }
                }
                return CostDelta.ZERO;
            }
        };
    }

private static ActionModifier blackAnnisNonHuntExtraBloodCheck() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id())
                        || action.actionKind() == net.vekn.vtes.enums.ActionKind.HUNT
                        || "200200:enter_combat".equals(action.definition().id())) {
                    return Optional.empty();
                }
                int baseBlood = action.sourceCard()
                        .filter(sc -> !sc.isInPlay())
                        .flatMap(View::optionalCard)
                        .map(c -> CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST))
                        .orElse(0)
                        + action.definition().variableBloodCost(game, action);
                return actingMinion.optionalInteger(Attributes.BLOOD, 0) < baseBlood + 1
                        ? Optional.of("Non-hunt actions cost Black Annis 1 additional blood")
                        : Optional.empty();
            }
        };
    }

/**
     * Builds the equipment pool-cost reduction of {@code Black Cat} ({@code 200201}): equipment
     * costs Black Cat 1 less pool (min 0).
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier blackCatEquipmentDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return evaluate(null, ctx);
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                return evaluate(source, ctx);
            }

            private CostDelta evaluate(View source, CostContext ctx) {
                if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                    return CostDelta.ZERO;
                }
                if (ctx.actionType() == GameActionType.USE) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isContested()
                        || ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !"200201".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                return "Equipment".equalsIgnoreCase(ctx.card().get(Card.TYPE))
                        ? CostDelta.pool(-1)
                        : CostDelta.ZERO;
            }
        };
    }

/**
     * Builds the once-per-turn redraw ability of {@code Blackhorse Tanner} ({@code 200204}): once
     * each turn when controller draws a card from their library, place that card on the bottom of
     * their library and draw a new card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder blackhorseBottomRedraw() {
        String actionId = "200204:bottom_redraw";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Blackhorse Tanner: Place Drawn Card on Bottom of Library and Draw a New Card")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    UUID drawnId = provider.optionalId(BLACKHORSE_LAST_DRAWN).orElse(null);
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    if (drawnId == null || ctrl == null || !game.hasView(drawnId)) {
                        return false;
                    }
                    View drawn = game.getView(drawnId);
                    return drawn.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && ctrl.id().equals(drawn.optionalId(Attributes.CONTROLLER).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(bh -> {
                    UUID drawnId = bh.optionalId(BLACKHORSE_LAST_DRAWN).orElse(null);
                    PlayerView ctrl = game.view().player(bh.controllerId());
                    if (drawnId == null || ctrl == null || !game.hasView(drawnId)) {
                        return;
                    }
                    View drawn = game.getView(drawnId);
                    if (drawn.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
                        return;
                    }
                    bh.markUsedThisTurn(actionId);
                    bh.set(BLACKHORSE_LAST_DRAWN, (UUID) null);
                    int bottomIndex = ctrl.library().stream()
                            .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                            .max()
                            .orElse(-1) + 1;
                    drawn.set(Attributes.INDEX, bottomIndex);
                    drawn.moveTo(Region.LIBRARY);
                    ctrl.reconcile();
                    net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                }));
    }

/**
     * Builds the once-per-turn post-hunt unlock ability of {@code Blanche Hill} ({@code 200206}):
     * during the resolve-action ({@link ActionState#POST_ACTION}) step of a successful hunt action
     * performed by Blanche, her controller may unlock her.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder blancheHuntUnlock() {
        String actionId = "200206:hunt_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Blanche Hill: Unlock After Successfully Hunting (Once/Turn)")
                .use()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.HUNT
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || !provider.id().equals(action.actingMinionId())
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    return action.state() == ActionState.POST_ACTION
                            || game.view().currentWindow() == GameWindow.POST_ACTION;
                })
                .evaluate((game, av) -> av.provider().ifPresent(blanche -> {
                    blanche.set(Attributes.LOCKED, false);
                    blanche.markUsedThisTurn(actionId);
                    game.reconcile();
                }));
    }

/**
     * Builds the crypt-reveal ability of {@code Bolesław Gutowski} ({@code 201528}): during an
     * action he performs, burn 1 blood to reveal top card of crypt and shuffle crypt; if it is a
     * copy of Bolesław he gets +1 stealth (only if stealth is needed per {@code [ANK 20231031]}),
     * otherwise +1 strength for the duration of the action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder boleslawRevealCryptAbility() {
        String actionId = "201528:reveal_crypt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Boles\u0142aw Gutowski: Burn 1 Blood to Reveal Top Crypt Card")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && subject.isInPlay()
                                && !subject.isContested()
                                && !subject.optionalBoolean(Attributes.BOLESLAW_REVEAL_USED, false)
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .filter(a -> Optional.of(subject.controllerId()).equals(a.impulsePlayerId()))
                                        .filter(a -> a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                                || a.state() == ActionState.MODIFY_ACTION
                                                || a.state() == ActionState.SELECT_BLOCKERS
                                                || a.state() == ActionState.BLOCK_ATTEMPT
                                                || a.state() == ActionState.ACTION_BLOCKED
                                                || a.state() == ActionState.BLOCKS_DECLINED
                                                || a.state() == ActionState.REFERENDUM)
                                        .isPresent()
                                && !game.view().player(subject.controllerId()).crypt().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(boleslaw -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    PlayerView ctrl = game.view().player(boleslaw.controllerId());
                    if (action == null || ctrl.crypt().isEmpty()) {
                        return;
                    }
                    StandardGameActions.payBlood(boleslaw, 1);
                    CardView top = ctrl.crypt().getFirst();
                    game.view().set(Attributes.LAST_REVEALED_CARD, top.id());
                    boolean isBoleslaw = "201528".equals(top.optionalString(Attributes.CARD_ID).orElse(null));
                    ctrl.shuffle(ctrl.crypt());
                    ctrl.reconcile();
                    boleslaw.set(Attributes.BOLESLAW_REVEAL_USED, true);
                    if (isBoleslaw) {
                        // [ANK 20231031]: stealth is only gained when stealth is needed
                        if (action.state() == ActionState.BLOCK_ATTEMPT
                                && action.blockingMinionId().isPresent()
                                && action.intercept() >= action.stealth()) {
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                        }
                    } else {
                        boleslaw.set(Attributes.BOLESLAW_STRENGTH_BONUS, true);
                    }
                }));
    }

/**
     * Builds the temporary +1 strength effect paired with {@link #boleslawRevealCryptAbility()}.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect boleslawStrengthBonusEffect() {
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
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested()
                        || !host.optionalBoolean(Attributes.BOLESLAW_STRENGTH_BONUS, false)) {
                    return value;
                }
                int cur = CryptCardHelpers.parseIntSafe(value != null ? value.value() : null, 1);
                return (value != null ? value : Value.of(Integer.toString(cur)))
                        .alter(String.valueOf(cur + 1), "+1 strength (Boles\u0142aw)");
            }
        };
    }

    private static ActionModifier bossCallihanCannotRescueOthers() {
        String reason = "Boss Callihan cannot rescue other vampires from torpor";
        return new ActionModifier() {
            @Override
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String requestedActionDefId) {
                if (!source.id().equals(actingMinion.id()) || source.isContested()
                        || requestedActionDefId == null
                        || StandardGameActions.RESCUE_SELF.equals(requestedActionDefId)) {
                    return Optional.empty();
                }
                if (StandardGameActions.RESCUE.equals(requestedActionDefId)) {
                    return Optional.of(reason);
                }
                boolean isRescueDef = game.actionDefinitions().findById(requestedActionDefId)
                        .map(ad -> ad.actionKind() == ActionKind.RESCUE)
                        .orElse(false);
                return isRescueDef ? Optional.of(reason) : Optional.empty();
            }

            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id()) || source.isContested()) {
                    return Optional.empty();
                }
                if (action.actionKind() == ActionKind.RESCUE
                        && !StandardGameActions.RESCUE_SELF.equals(action.definition().id())) {
                    return Optional.of(reason);
                }
                return Optional.empty();
            }
        };
    }

/**
     * Builds the once-per-combat innate dodge strike of {@code Bronwen} ({@code 200220}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder bronwenDodgeCombatEffect() {
        return CombatEffectDefinition.builder("200220:combat")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder("200220:dodge", StrikeKind.DODGE)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build());
    }

/**
     * Builds the Go Anarch cost discount of {@code Brunhilde (ADV)} ({@code 200224}): the action
     * to become Anarch costs vampires you control 0 blood while Brunhilde is ready.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier brunhildeGoAnarchCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (source == null
                        || context == null
                        || context.game() == null
                        || context.actionType() != GameActionType.ACTION
                        || context.payingMinion() == null
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()) {
                    return CostDelta.ZERO;
                }
                UUID sourceCtrl = source.optionalId(Attributes.CONTROLLER).orElse(null);
                UUID actorCtrl = context.payingMinion().optionalId(Attributes.CONTROLLER).orElse(null);
                if (sourceCtrl == null || !sourceCtrl.equals(actorCtrl)) {
                    return CostDelta.ZERO;
                }
                ActionView action = context.game().view().currentAction().orElse(null);
                if (action == null || !StandardGameActions.GO_ANARCH.equals(action.actionDefinitionId())) {
                    return CostDelta.ZERO;
                }
                return CostDelta.blood(-(context.baseBloodCost() + context.variableBloodCost()));
            }
        };
    }

/**
     * Builds the {@code [MERGED]} enter-combat action of {@code Brunhilde (ADV)} ({@code 200224}):
     * enter combat with a non-Anarch vampire as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder brunhildeMergedEnterCombat() {
        String actionId = "200224:merged_enter_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Brunhilde (MERGED): Enter Combat with a Non-Anarch Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            StandardGameActions.resolveEnterCombatAction(game, action);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !v.id().equals(actor.id()))
                                .filter(v -> CardRequirements.isVampire().test(av.game(), v))
                                .filter(v -> !CardRequirements.hasSect(Sect.ANARCH).test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && actor.optionalBoolean(Attributes.MERGED, false)
                                && !actor.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && !v.id().equals(actor.id())
                                                && CardRequirements.isVampire().test(game, v)
                                                && !CardRequirements.hasSect(Sect.ANARCH).test(game, v))));
    }

/**
     * Builds the directed steal action of {@code Bulscu} ({@code 200226}): if you control the
     * Edge, steal a location or an equipment costing 3 or fewer blood or pool as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder bulscuStealAction() {
        String actionId = "200226:steal_loc_or_equip";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Bulscu: Steal Location or Equipment (Cost \u2264 3)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            PlayerView ctrl = action.actingPlayer();
                            actor.markUsedThisTurn(actionId);
                            View target = action.targetCard().orElse(null);
                            if (target == null || !target.isInPlay() || target.isContested()) {
                                return;
                            }
                            if (target.optionalCard().map(CryptCardHelpers::isEquipmentCard).orElse(false)) {
                                net.vekn.vtes.cards.library.LibraryCardSupport
                                        .transferEquipmentOrRetainer(game, target, actor);
                            } else {
                                StandardGameActions.transferPermanentControl(game, target, ctrl);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> isBulscuStealTarget(av.game(), actor.controllerId(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && actor.controllerId().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                                && game.views().anyMatch(v -> isBulscuStealTarget(game, actor.controllerId(), v))));
    }

    private static CostModifier baldesarCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null || ctx.payingPlayer() == null) {
                    return CostDelta.ZERO;
                }
                if (source.isContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isUsedThisTurn("200164:cost_reduction")
                        || !source.controllerId().equals(ctx.payingPlayer().id())) {
                    return CostDelta.ZERO;
                }
                if (!ctx.card().isLocation() && !CryptCardHelpers.isEquipmentCard(ctx.card())) {
                    return CostDelta.ZERO;
                }
                if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                    return CostDelta.pool(-1);
                }
                if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                    return CostDelta.blood(-1);
                }
                return CostDelta.ZERO;
            }
        };
    }

    private static GameActionDefinitionBuilder beatriceUnlockDamage() {
        String actionId = "200181:unlock_damage";
        return GameActionDefinitionBuilder.create(actionId)
                .name("B\u00e9atrice \"Oracle171\" Tremblay: Deal 1 Unpreventable Damage to Another Ready Imbued")
                .use()
                .assignable(isPlayer())
                .mandatory(true)
                .usable((game, provider, subject) -> isBeatriceUnlockDamageUsable(game, provider, subject))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(beatrice -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && !v.id().equals(beatrice.id())
                                        && beatrice.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && CardRequirements.isImbued().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(beatrice -> {
                    beatrice.markUsedThisTurn(actionId);
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !t.isContested())
                            .ifPresent(target -> {
                                int life = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - 1);
                                target.set(Attributes.LIFE, life);
                                if (life <= 0) {
                                    game.queue().push(net.vekn.vtes.events.Events.changeMinionRegion(
                                            target.id(), Region.INCAPACITATED,
                                            net.vekn.vtes.enums.RegionChangeCause.ZERO_LIFE));
                                }
                            });
                }));
    }

    private static boolean isBeatriceUnlockDamageUsable(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null || provider.isContested()) {
            return false;
        }
        if (provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || provider.isUsedThisTurn("200181:unlock_damage")) {
            return false;
        }
        if (game.view().phase() != Phase.UNLOCK
                || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                || game.view().currentGameAction().isPresent()) {
            return false;
        }
        UUID ctrlId = provider.controllerId();
        if (!ctrlId.equals(subject.id()) || !ctrlId.equals(game.view().activePlayerId())) {
            return false;
        }
        return game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested()
                && !v.id().equals(provider.id())
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && CardRequirements.isImbued().test(game, v));
    }

    private static ActionModifier benedictCannotBlockUndirected() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actingMinion, View blocker) {
                return source.id().equals(blocker.id()) && !source.isContested() && !action.isDirected();
            }
        };
    }

    private static GameActionDefinitionBuilder benedictUnlockSteal() {
        return GameActionDefinitionBuilder.create("200189:steal_benedict")
                .name("Benedict Giovanni, Agent: Older Giovanni Burn 1 Blood to Steal")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || provider.isContested() || subject.isContested()
                            || provider.id().equals(subject.id())) {
                        return false;
                    }
                    if (provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                        return false;
                    }
                    if (game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    UUID benedictCtrlId = provider.controllerId();
                    if (!benedictCtrlId.equals(game.view().activePlayerId())) {
                        return false;
                    }
                    if (!isVampire().test(game, subject) || !hasClan("Giovanni").test(game, subject)
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return false;
                    }
                    int oldestControlledGiovanniCap = game.views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested()
                                    && benedictCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && isVampire().test(game, v)
                                    && hasClan("Giovanni").test(game, v))
                            .mapToInt(v -> v.integerValue(Attributes.CAPACITY, 0).value())
                            .max()
                            .orElse(0);
                    return subject.integerValue(Attributes.CAPACITY, 0).value() > oldestControlledGiovanniCap;
                })
                .evaluate((game, av) -> av.provider().ifPresent(benedict -> av.subject().ifPresent(stealer -> {
                    if (stealer.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(stealer, 1);
                    PlayerView newCtrl = game.view().player(stealer.controllerId());
                    if (newCtrl != null) {
                        StandardGameActions.transferPermanentControl(game, benedict, newCtrl);
                    }
                })));
    }

    private static GameActionDefinitionBuilder bruceDeGuyBlockCamarillaVotes() {
        return GameActionDefinitionBuilder.create("200222:block_camarilla_votes")
                .name("Bruce de Guy: Burn 1 Blood to Prevent Camarilla Votes & Ballots")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null || provider.isContested()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !subject.id().equals(provider.controllerId())
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    return game.view().currentAction()
                            .filter(a -> provider.id().equals(a.actingMinionId()))
                            .filter(a -> a.actionKind() == net.vekn.vtes.enums.ActionKind.POLITICAL)
                            .filter(a -> a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                    || a.state() == ActionState.MODIFY_ACTION)
                            .filter(a -> Optional.of(subject.id()).equals(a.impulsePlayerId()))
                            .filter(a -> !a.optionalBoolean(Attributes.BRUCE_DE_GUY_BLOCK_CAMARILLA_VOTES, false))
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(bruce -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (bruce.optionalInteger(Attributes.BLOOD, 0) < 1
                            || action.optionalBoolean(Attributes.BRUCE_DE_GUY_BLOCK_CAMARILLA_VOTES, false)) {
                        return;
                    }
                    StandardGameActions.payBlood(bruce, 1);
                    action.set(Attributes.BRUCE_DE_GUY_BLOCK_CAMARILLA_VOTES, true);
                }));
    }

    private static ActionModifier bulscuAdvStealthVsLocationOrEquipment() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || source.isContested() || !action.isDirected()) {
                    return 0;
                }
                return action.targetCard()
                        .flatMap(View::optionalCard)
                        .map(c -> c.isLocation() || CryptCardHelpers.isEquipmentCard(c))
                        .orElse(false) ? 1 : 0;
            }
        };
    }

private static List<UUID> findAffordableBindusaraTargets(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        int pool = ctrl.pool();
        return ctrl.library().stream()
                .filter(c -> c.optionalString(Attributes.CARD_ID)
                        .map(BINDUSARA_LIBRARY_IDS::contains)
                        .orElse(false))
                .filter(c -> CardCostCalculator.parsePrintedCost(c.card(), Card.POOL_COST) <= pool)
                .map(CardView::id)
                .toList();
    }

private static List<PlayerView> findGiovanniControllers(Game game) {
        if (game.view().players() == null) {
            return List.of();
        }
        return game.view().players().stream()
                .filter(p -> !p.isOusted())
                .filter(p -> p.controlledPermanents().stream().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && isVampire().test(game, v)
                                && hasClan("Giovanni").test(game, v)))
                .toList();
    }

private static List<UUID> findOtherPlayerReadyMinions(Game game, View actor) {
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(actor.id()))
                .filter(v -> ctrlId == null || !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findSmallReadyVampires(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() <= 4)
                .map(View::id)
                .toList();
    }

private static ActionModifier interceptVsTitledVampire(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.hasAnyActualTitle().test(game, actor)
                        ? delta
                        : 0;
            }
        };
    }

private static boolean isBulscuStealTarget(Game game, UUID actorCtrlId, View v) {
        if (v == null || !v.isInPlay() || v.isContested()) {
            return false;
        }
        if (actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        Card card = v.optionalCard().orElse(null);
        if (card == null || (!card.isLocation() && !CryptCardHelpers.isEquipmentCard(card))) {
            return false;
        }
        int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int poolCost = CryptCardHelpers.isEquipmentCard(card)
                ? CardCostCalculator.effectiveEquipmentPoolCost(game, v)
                : CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        return bloodCost + poolCost <= 3;
    }

private static AttributeEffect strengthVsAllyOrYoungerVampire(String cardName) {
        return CryptCardHelpers.combatStrengthDelta(1, "+1 strength vs ally or younger vampire (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && (CardRequirements.isAlly().test(game, opp)
                                || (CardRequirements.isVampire().test(game, opp)
                                        && opp.integerValue(Attributes.CAPACITY, 0).value()
                                                < self.integerValue(Attributes.CAPACITY, 0).value())));
    }

/**
     * Builds the unlock-phase hand-reveal ability of {@code The Baron} ({@code 200167}): during
     * controller's unlock phase while ready, look at the hand of each Methuselah controlling a
     * ready Giovanni.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder theBaronLookAtGiovanniHands() {
        String actionId = "200167:look_at_giovanni_hands";
        return GameActionDefinitionBuilder.create(actionId)
                .name("The Baron: Look at Hand of Each Methuselah Controlling a Ready Giovanni")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && !findGiovanniControllers(game).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(baron -> {
                    List<PlayerView> targets = findGiovanniControllers(game);
                    StringBuilder ids = new StringBuilder();
                    for (PlayerView p : targets) {
                        if (!ids.isEmpty()) {
                            ids.append(',');
                        }
                        ids.append(p.id());
                        String handSummary = p.hand().size() + " card(s)";
                        game.view().recordActionStatusLog(
                                baron.controllerId(),
                                baron.id(),
                                "200167:hand_reveal",
                                "The Baron: looked at Giovanni controller's hand",
                                handSummary);
                    }
                    baron.set(BARON_REVEALED_PLAYERS, ids.toString());
                    baron.markUsedThisTurn(actionId);
                }));
    }
}
