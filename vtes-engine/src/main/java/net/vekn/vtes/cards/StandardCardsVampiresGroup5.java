package net.vekn.vtes.cards;

import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave9AFactories;
import net.vekn.vtes.effects.VampireWave9BFactories;
import net.vekn.vtes.effects.VampireWave9CFactories;
import net.vekn.vtes.effects.VampireWave9DFactories;
import net.vekn.vtes.effects.VampireWave9EFactories;
import net.vekn.vtes.effects.VampireWave9FFactories;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Registry helper for standard Vampire crypt cards of Group 5.
 */
final class StandardCardsVampiresGroup5 {

    private StandardCardsVampiresGroup5() {
    }

    static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200005")
                .name("Abdelsobek (G5)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("for nec obf pre ser")
                .providedGameAction(VampireWave9AFactories.abdelsobekUnlockAction()));

        add(cards, CardBuilder.create("200010")
                .name("Accorri Giovanni (G5)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani nec DOM POT"));

        add(cards, CardBuilder.create("200024")
                .name("Ahmose Chambers (G5)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf ser"));

        add(cards, CardBuilder.create("200025")
                .name("Aidan Lyle (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("dom AUS CHI THA")
                .combatEffect(CombatEffectDefinition.builder("200025:combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("200025:press")
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())));

        // Aimery Methuin (200027): younger Camarilla -1 intercept via VampireSpecialRules
        add(cards, CardBuilder.create("200027")
                .name("Aimery Methuin (G5)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(7)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("ani pot AUS DOM FOR"));

        add(cards, CardBuilder.create("200028")
                .name("Aisata Swanou (G5)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(7)
                .group(5)
                .sect(Sect.LAIBON)
                .disciplines("abo ANI FOR VIC")
                .providedGameAction(VampireWave9AFactories.aisataMasterDraw())
                .providedGameAction(VampireWave9AFactories.aisataMasterReturn()));

        add(cards, CardBuilder.create("200030")
                .name("Aisha az-Zahra (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(9)
                .group(5)
                .sect(Sect.ANARCH)
                .disciplines("obf qui AUS CEL PRE")
                .bleed(2));

        // Al-Muntathir (200038): 4+ True Brujah burn & [cel] restriction via VampireSpecialRules
        add(cards, CardBuilder.create("200038")
                .name("Al-Muntathir, God's Witness (G5)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(8)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("obf qui AUS FOR PRE TEM")
                .scarce()
                .blackHand());

        add(cards, CardBuilder.create("200043")
                .name("Aleister Crowley (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf DEM PRE THA")
                .frenzyImmune());

        add(cards, CardBuilder.create("200047")
                .name("Alex Camille (G5)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(5)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("cel for obf PRO")
                .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                        "200047", "Alex Camille", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200048")
                .name("Alex Wilkins (G5)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("cel")
                .providedGameAction(VampireWave9BFactories.alexWilkinsStealOption()));

        add(cards, CardBuilder.create("200055")
                .name("Allanyan Serata (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(9)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("ani AUS CEL OBT PRE")
                .strength(2));

        add(cards, CardBuilder.create("200060")
                .name("Alonso Petrodon (G5)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(10)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("for tha ANI DOM OBF POT")
                .bleed(2));

        add(cards, CardBuilder.create("200062")
                .name("Alu (G5)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(2)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf")
                .bloodCursed());

        add(cards, CardBuilder.create("200067")
                .name("Amber (G5)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(5)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("cel AUS PRE"));

        add(cards, CardBuilder.create("201512")
                .name("America Johnson (G5)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(4)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("vic AUS"));

        add(cards, CardBuilder.create("200080")
                .name("Andre LeRoux (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(3)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus")
                .attributeEffect(VampireWave9AFactories.andreLeRouxBleedEffect())
                .providedGameAction(VampireWave9AFactories.andreLeRouxReduceForBonus()));

        add(cards, CardBuilder.create("200081")
                .name("Andr\u00e9 the Manipulator (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("FOR PRO")
                .attributeEffect(Attributes.HAND_SIZE, 2));

        add(cards, CardBuilder.create("200097")
                .name("Anjalika Underwood (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus chi for ANI"));

        add(cards, CardBuilder.create("200104")
                .name("Annazir (G5)")
                .type("Vampire")
                .clan("Baali")
                .capacity(9)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("DAI OBF POT PRE")
                .infernal()
                .bleed(2));

        add(cards, CardBuilder.create("200105")
                .name("Anne-Marie Bourgeois, Inconnu Recruiter (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre AUS")
                .costModifier(VampireWave9AFactories.anneMarieEquipmentDiscount()));

        add(cards, CardBuilder.create("200123")
                .name("Apolonia Czarnecki (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pre AUS DEM OBF")
                .gameAction(GameActionDefinitionBuilder.create()
                        .id("200123:steal_blood")
                        .name("Apolonia Czarnecki: Steal Blood")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View target = action.optionalId(Attributes.TARGET_MINION)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (actor != null && target != null
                                            && target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(target, 1);
                                        StandardGameActions.gainBloodCapped(actor, 1);
                                    }
                                }))
                        .argument(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                        net.vekn.vtes.enums.EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    if (av.subject().isEmpty()) {
                                        return java.util.List.of();
                                    }
                                    int actorCap = av.subject().get().integerValue(Attributes.CAPACITY, 0).value();
                                    return av.game().views()
                                            .filter(target -> {
                                                Region region = target.optionalEnum(Attributes.REGION, Region.class, null);
                                                return (region == Region.READY || region == Region.TORPOR)
                                                        && isVampire().test(av.game(), target)
                                                        && target.integerValue(Attributes.CAPACITY, 0).value() < actorCap
                                                        && target.optionalInteger(Attributes.BLOOD, 0) >= 1;
                                            })
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> {
                                    int actorCap = subject.integerValue(Attributes.CAPACITY, 0).value();
                                    return game.views()
                                            .filter(v -> {
                                                Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                                                return r == Region.READY || r == Region.TORPOR;
                                            })
                                            .filter(v -> isVampire().test(game, v))
                                            .anyMatch(v -> v.integerValue(Attributes.CAPACITY, 0).value() < actorCap
                                                    && v.optionalInteger(Attributes.BLOOD, 0) >= 1);
                                }))));

        add(cards, CardBuilder.create("200124")
                .name("Appius Claudius Corvus (G5)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(10)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("cel nec DOM OBT POT")
                .blackHand()
                .seraph()
                .stealth(1));

        add(cards, CardBuilder.create("200131")
                .name("Ariadne (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("chi ANI FOR PRO")
                .cannotCallBloodHunt()
                .attributeEffect(Attributes.HUNT_AMOUNT, 1));

        add(cards, CardBuilder.create("200132")
                .name("Ariane (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(5)
                .sect(Sect.ANARCH)
                .disciplines("cel pot pre")
                .attributeEffect(StandardCardsVampiresGroup6.intDeltaEffect(
                        Attributes.STEALTH, -1, "Ariane",
                        host -> host.isInPlay() && !host.isContested()
                                && host.game() != null
                                && host.game().view().currentAction()
                                        .filter(a -> host.id().equals(a.actingMinionId()) && !a.isDirected())
                                        .isPresent())));

        // Arianne, The Conqueror (200133): round > 1 strike: combat ends + 1 post-combat damage
        add(cards, CardBuilder.create("200133")
                .name("Arianne, The Conqueror (G5)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(7)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("aus CEL DOM PRE")
                .gameAction(VampireWave9FFactories.arianneCombatEndsStrike()));

        // Arnulf Jormungandrsson (200140): block attempt forbids acting minion's dem/dom/nec/pre action modifiers via VampireSpecialRules
        add(cards, CardBuilder.create("200140")
                .name("Arnulf Jormungandrsson (G5)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel OBF PRE SER"));

        add(cards, CardBuilder.create("200142")
                .name("Art Morgan (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("ANI FOR POT PRO")
                .providedGameAction(VampireWave9AFactories.artMorganUnlockWerewolf()));

        add(cards, CardBuilder.create("200144")
                .name("Arthur Denholm (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("obf AUS DEM"));

        add(cards, CardBuilder.create("200145")
                .name("Asguresh (G5)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(6)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus CEL NEC")
                .scarce()
                .providedGameAction(VampireWave9AFactories.asgureshCancelCombatCard()));

        add(cards, CardBuilder.create("200146")
                .name("Ash Harrison (G5)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(7)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("cel dom AUS THA")
                .blackHand()
                .combatEffect(VampireWave9AFactories.ashHarrisonLongAggravatedStrike()));

        add(cards, CardBuilder.create("200157")
                .name("Baba Yaga, the Iron Hag (G5)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(11)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ANI AUS FOR OBF POT THA")
                .bleed(2)
                .strength(2));

        add(cards, CardBuilder.create("200160")
                .name("Badr, Shadow of Granada (G5)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(7)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("DOM OBT POT")
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200160", "obt", false)));

        add(cards, CardBuilder.create("200163")
                .name("Bakr (G5)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("dem pro CEL OBF QUI")
                .bloodCursed()
                .gameAction(VampireAbilityFactories.enterCombatAction(
                        "200163", "Bakr: Enter Combat (+1 Stealth, Cost 1 Blood)", 1, 1,
                        (actor, target) -> isMinion().test(actor.game(), target))));

        add(cards, CardBuilder.create("200169")
                .name("Baroque (G5)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(7)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for obf NEC THN")
                .gameAction(VampireAbilityFactories.enterCombatAction(
                        "200169", "Baroque: Enter Combat with Younger Non-Giovanni/Nosferatu", 0, 0,
                        (actor, target) -> isVampire().test(actor.game(), target)
                                && target.integerValue(Attributes.CAPACITY, 0).value()
                                        < actor.integerValue(Attributes.CAPACITY, 0).value()
                                && !hasClan("Giovanni").test(actor.game(), target)
                                && !hasClan("Nosferatu").test(actor.game(), target))));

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

        add(cards, CardBuilder.create("200190")
                .name("Benjamin Rose (G5)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Washington")
                .disciplines("ani pot AUS OBF")
                .gameAction(GameActionDefinitionBuilder.create()
                        .id("200190:political")
                        .name("Benjamin Rose: +1 Hand Size Referendum")
                        .action(ActionDefinition.builder()
                                .actionKind(net.vekn.vtes.enums.ActionKind.POLITICAL)
                                .baseStealth(1))
                        .political(ReferendumDefinition.builder("200190:ref")
                                .resolvePassed((game, ref) -> ref.callingPlayer()
                                        .ifPresent(p -> p.set(Attributes.HAND_SIZE, p.handSize() + 1))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("200193")
                .name("Beth Malcolm (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("ani FOR PRE")
                .bleed(2));

        // Bethany Ray (200194): Toreador / Toreador antitribu +1 bleed against controller via VampireSpecialRules
        add(cards, CardBuilder.create("200194")
                .name("Bethany Ray (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus PRE"));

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
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.PRINCE, "Bulscu (ADV) [MERGED: Prince of Budapest]"))
                .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                        "Budapest", "Bulscu (ADV) [MERGED: Prince of Budapest]")));

        add(cards, CardBuilder.create("200226")
                .name("Bulscu (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("dom pot pre AUS FOR")
                .providedGameAction(VampireWave9AFactories.bulscuStealAction()));

        add(cards, CardBuilder.create("200230")
                .name("C.J. (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(4)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("pro FOR"));

        // Carlak (200244): referendum blood gain via VampireSpecialRules + 1 optional press each combat
        add(cards, CardBuilder.create("200244")
                .name("Carlak (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Prague")
                .disciplines("dom pot CEL PRE")
                .combatEffect(VampireWave9FFactories.carlakOptionalPress()));

        // Carmen (200246): non-Camarilla controlled vampires +1 stealth on equip actions via VampireSpecialRules
        add(cards, CardBuilder.create("200246")
                .name("Carmen (G5)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(5)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("aus dom THA")
                .blackHand());

        add(cards, CardBuilder.create("200249")
                .name("Carolina V\u00e1lez (G5)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(9)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Montreal")
                .disciplines("aus DOM OBT POT PRE"));

        add(cards, CardBuilder.create("201513")
                .name("Charles Delmare (G5)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("cel DOM OBT POT")
                .combatEffect(VampireWave9AFactories.optionalPressEachCombat("201513")));

        // Chavi Oraczko (200270): +1 hand size while ready via VampireSpecialRules
        add(cards, CardBuilder.create("200270")
                .name("Chavi Oraczko (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(7)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec ANI CHI FOR")
                .redList()
                .providedGameAction(VampireAbilityFactories.burnBloodForStealth(
                        "200270", "Chavi Oraczko", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200277")
                .name("Claudia (G5)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(2)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("obt")
                .blackHand());

        add(cards, CardBuilder.create("200279")
                .name("Claudio Severino (G5 ADV)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf AUS DOM THA")
                .advanced()
                .providedGameAction(VampireWave9AFactories.claudioAdvDiscardThaForPool())
                .providedGameAction(VampireWave9AFactories.claudioAdvMergedStealth()));

        add(cards, CardBuilder.create("200278")
                .name("Claudio Severino (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf AUS DOM THA")
                .costModifier(VampireWave9AFactories.claudioOpposingCombatSurcharge())
                .providedGameAction(VampireWave9AFactories.claudioUnlockBurnPool()));

        add(cards, CardBuilder.create("200280")
                .name("Claus Wegener (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus for tha DOM"));

        add(cards, CardBuilder.create("200282")
                .name("Clea Auguste d'Holford (G5)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(6)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre ser OBF POT"));

        add(cards, CardBuilder.create("201514")
                .name("Conchita Morales (G5)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(5)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("aus CEL PRE"));

        add(cards, CardBuilder.create("200297")
                .name("Count Zaroff (G5)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf")
                .providedGameAction(VampireWave9EFactories.countZaroffCancelBloodHunt()));

        add(cards, CardBuilder.create("200303")
                .name("Crow (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(5)
                .sect(Sect.ANARCH)
                .disciplines("for pro tha ANI"));

        add(cards, CardBuilder.create("200319")
                .name("Danylo (G5)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(4)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("for pro san")
                .sterile()
                .providedGameAction(VampireWave9BFactories.danyloSearchLocationAction()));

        add(cards, CardBuilder.create("201640")
                .name("Darius Shirazi (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("obf AUS DOM")
                .providedGameAction(VampireWave9BFactories.dariusStealEquipmentAction()));

        // Dark Selina (200321): +1 stealth during political actions via VampireSpecialRules
        add(cards, CardBuilder.create("200321")
                .name("Dark Selina (G5)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(9)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("dom for CEL POT PRE"));

        add(cards, CardBuilder.create("200322")
                .name("Darlene Killian (G5)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(2)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("ani spi")
                .sterile()
                .costModifier(VampireWave9AFactories.darleneAllyRetainerSurcharge()));

        add(cards, CardBuilder.create("200327")
                .name("De Sade (G5)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(9)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Paris")
                .disciplines("AUS DOM FOR PRE"));

        add(cards, CardBuilder.create("200344")
                .name("Diego Giovanni (G5)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(8)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani CHI DOM NEC POT")
                .providedGameAction(VampireWave9AFactories.diegoBurnLocationAction()));

        add(cards, CardBuilder.create("200348")
                .name("Djuhah, The Bronze Bow (G5)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("aus cel pre OBF QUI")
                .blackHand()
                .seraph());

        add(cards, CardBuilder.create("200349")
                .name("Dmitra Ilyanova (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(9)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("obf CEL FOR POT PRE")
                .providedGameAction(VampireWave9BFactories.dmitraDistributeBloodPolitical()));

        add(cards, CardBuilder.create("200360")
                .name("Don Caravelli (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom CEL POT PRE")
                .providedGameAction(VampireWave9BFactories.donCaravelliGivePress()));

        add(cards, CardBuilder.create("200361")
                .name("Don Cerro (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom for pre pro CEL POT"));

        // Donald Cargill (200365): burns 1 blood after predator's referendum passes via VampireSpecialRules
        add(cards, CardBuilder.create("200365")
                .name("Donald Cargill (G5)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus"));

        add(cards, CardBuilder.create("200380")
                .name("Dr. Lawrence Mayhew (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani for AUS CHI"));

        // Dr. Morrow (200381): graft counter -1 stealth via VampireSpecialRules
        add(cards, CardBuilder.create("200381")
                .name("Dr. Morrow, The Skindoctor (G5)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("for AUS VIC")
                .blackHand()
                .providedGameAction(VampireWave9BFactories.drMorrowGraftAction()));

        // Dr. Solomon Grey (200383): burn 1 pool on entering play via VampireSpecialRules
        add(cards, CardBuilder.create("200383")
                .name("Dr. Solomon Grey (G5)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(2)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("dom pre"));
    }

    static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200389")
                .name("Drozodny (G5)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(7)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("pre AUS DEM OBF")
                .providedGameAction(VampireWave9BFactories.drozodnyRetrievePoliticalAction()));

        add(cards, CardBuilder.create("200410")
                .name("Elimelech the Twice-Damned (G5)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(11)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("pro AUS DEM DOM FOR OBF")
                .blackHand()
                .seraph()
                .bleed(2)
                .strength(2));

        add(cards, CardBuilder.create("200421")
                .name("Emily Carson (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for pre DOM")
                .gameAction(GameActionDefinitionBuilder.create()
                        .id("200421:unlock")
                        .name("Emily Carson: Burn Edge to Unlock")
                        .type(GameActionType.USE)
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                isLocked(),
                                inPhase(Phase.DISCARD),
                                inWindow(GameWindow.DISCARD_PHASE),
                                (game, subject) -> subject.optionalId(Attributes.CONTROLLER)
                                        .filter(ctrlId -> ctrlId.equals(game.view().activePlayerId()))
                                        .filter(ctrlId -> game.view().edgeHolderId().map(ctrlId::equals).orElse(false))
                                        .isPresent()))
                        .evaluate((game, av) -> {
                            game.view().clearEdge();
                            av.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                        })));

        add(cards, CardBuilder.create("200430")
                .name("Eric Milliner (G5)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(2)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot"));

        // Fairuza (200454): -1 bleed vs Methuselah with ready minion via VampireSpecialRules
        add(cards, CardBuilder.create("200454")
                .name("Fairuza (G5)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(4)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("pre CEL")
                .providedGameAction(VampireWave9EFactories.fairuzaBurnPreyMinionAction()));

        add(cards, CardBuilder.create("200460")
                .name("Federico di Padua (G5)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("ani AUS OBF POT")
                .combatEffect(VampireWave9AFactories.federicoFirstRoundManeuver()));

        add(cards, CardBuilder.create("200463")
                .name("Fergus Alexander (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pot pro")
                .gameAction(VampireAbilityFactories.enterCombatAction(
                        "200463", "Fergus Alexander: Enter Combat with Locked Sabbat Vampire", 0, 0,
                        (actor, target) -> isVampire().test(actor.game(), target)
                                && isLocked().test(actor.game(), target)
                                && hasSect(Sect.SABBAT).test(actor.game(), target))));

        // Freddy Gage (200482): Titled vampires +1 bleed against controller via VampireSpecialRules
        add(cards, CardBuilder.create("200482")
                .name("Freddy Gage (G5)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pot"));

        add(cards, CardBuilder.create("200486")
                .name("Fustuk (G5)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(6)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("obt pot FOR VIS")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                .slave("Tremere antitribu")
                .providedGameAction(VampireWave9BFactories.fustukLockToUnlockTremereAntitribu()));

        add(cards, CardBuilder.create("200489")
                .name("Gabrielle di Righetti (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(10)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("obf pot ANI AUS DOM THA")
                .providedGameAction(VampireWave9BFactories.gabrielleStealBloodOrLifeAction()));

        // Ganesh (200492): +1 bleed vs Methuselah with ready Giovanni via VampireSpecialRules
        add(cards, CardBuilder.create("200492")
                .name("Ganesh (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("CHI DEM FOR"));

        add(cards, CardBuilder.create("200496")
                .name("Gatjil Munyarryun (G5)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(5)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("cel obt pre POT")
                .blackHand());

        // Gavrylo (200497): allies and younger vampires -1 intercept via VampireSpecialRules
        add(cards, CardBuilder.create("200497")
                .name("Gavrylo (G5)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(4)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("pot pro san")
                .sterile());

        add(cards, CardBuilder.create("200498")
                .name("Gem Ghastly (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus DEM OBF")
                .playAsClan("Ventrue"));

        add(cards, CardBuilder.create("200507")
                .name("Gerald FitzGerald (G5)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(7)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("AUS DOM THA")
                .blackHand()
                .seraph()
                .providedGameAction(VampireWave9BFactories.geraldMakeBlackHand()));

        add(cards, CardBuilder.create("200508")
                .name("Gerald Windham (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS DOM FOR THA")
                .stealth(1));

        add(cards, CardBuilder.create("200515")
                .name("Gianmaria Giovanni (G5)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(5)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom nec obt POT"));

        add(cards, CardBuilder.create("200521")
                .name("Giovanni del Georgio (G5)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(8)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("DOM NEC POT PRO")
                .providedGameAction(VampireWave9BFactories.giovanniAshHeapHuntAction()));

        add(cards, CardBuilder.create("200527")
                .name("Gold Pan Dan (G5)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(6)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("cel POT PRE")
                .providedGameAction(VampireWave9BFactories.goldPanDanUnlock()));

        add(cards, CardBuilder.create("200531")
                .name("Gracetius (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(10)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("ANI CEL POT PRE QUI")
                .strength(2));

        add(cards, CardBuilder.create("200533")
                .name("Graham Gottesman (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Miami")
                .disciplines("obf pre tha DOM FOR"));

        add(cards, CardBuilder.create("201515")
                .name("Guggenheim (G5)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(6)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("AUS CEL PRE"));

        add(cards, CardBuilder.create("200553")
                .name("Gwen Brand (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus chi")
                .providedGameAction(VampireWave9EFactories.gwenBrandUnlockCounter())
                .attributeEffect(VampireWave9EFactories.gwenNumericBonusEffect(Attributes.BLEED_AMOUNT, 1))
                .attributeEffect(VampireWave9EFactories.gwenNumericBonusEffect(Attributes.CAPACITY, 3))
                .attributeEffect(VampireWave9EFactories.gwenDisciplineBonusEffect(Disciplines.ANIMALISM))
                .attributeEffect(VampireWave9EFactories.gwenDisciplineBonusEffect(Disciplines.AUSPEX))
                .attributeEffect(VampireWave9EFactories.gwenDisciplineBonusEffect(Disciplines.CHIMERSTRY))
                .attributeEffect(VampireWave9EFactories.gwenDisciplineBonusEffect(Disciplines.FORTITUDE)));

        add(cards, CardBuilder.create("200555")
                .name("Gwendolyn Fleming (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pro AUS PRE"));

        // Hafsa, The Watcher (200559): Camarilla blockers burn 1 blood; Banu Haqim +1 bleed against controller via VampireSpecialRules
        add(cards, CardBuilder.create("200559")
                .name("Hafsa, The Watcher (G5)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel OBF QUI")
                .bloodCursed());

        // Hagar Stone (200560): +1 hand size while ready; unlocked delays card replacement during turn via VampireSpecialRules
        add(cards, CardBuilder.create("200560")
                .name("Hagar Stone (G5)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(6)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("obf AUS DEM")
                .blackHand());

        add(cards, CardBuilder.create("200562")
                .name("Hamid Mansour (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for pre"));

        add(cards, CardBuilder.create("200580")
                .name("Hecate (G5)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(6)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("AUS FOR NEC")
                .providedGameAction(VampireWave9BFactories.hecateBurnTopLibrary()));

        // Hiram "Hide" DeVries (200599): actions burning a controlled location cost +1 blood while ready
        add(cards, CardBuilder.create("200599")
                .name("Hiram \"Hide\" DeVries (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(3)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre")
                .costModifier(VampireWave9FFactories.hiramBurnLocationCostModifier()));

        add(cards, CardBuilder.create("200601")
                .name("Honest Abe (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(2)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pre"));

        add(cards, CardBuilder.create("200640")
                .name("Irena (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(5)
                .sect(Sect.ANARCH)
                .disciplines("ani for pre CHI"));

        // Iris Bennett (200641): older vampire blocking Iris looks at controller's hand via VampireSpecialRules
        add(cards, CardBuilder.create("200641")
                .name("Iris Bennett (G5)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pro"));

        add(cards, CardBuilder.create("200650")
                .name("Izhim abd Azrael (G5)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("pot CEL OBF QUI THA")
                .blackHand()
                .seraph()
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200650", "qui", false))
                .costModifier(VampireWave9BFactories.izhimWeaponDiscount()));

        add(cards, CardBuilder.create("200657")
                .name("Jack Tredegar (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(2)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pre"));

        add(cards, CardBuilder.create("200668")
                .name("Jamal (G5)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(10)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.VOTES_2)
                .disciplines("pot CEL OBF PRE PRO QUI")
                .bloodCursed()
                .redList()
                .bleed(2));

        // Janet Langer (200672): must burn 1 blood to attempt to block via VampireSpecialRules
        add(cards, CardBuilder.create("200672")
                .name("Janet Langer (G5)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(3)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre MEL"));

        add(cards, CardBuilder.create("200682")
                .name("Jayakumar (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("chi tha ANI FOR")
                .providedGameAction(VampireWave9BFactories.jayakumarStealEquipmentAction()));

        // Johann Matheson (200712): immune to Ecstasy, The Jones, XTC-Laced Blood via VampireSpecialRules
        add(cards, CardBuilder.create("200712")
                .name("Johann Matheson (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus chi"));

        add(cards, CardBuilder.create("200714")
                .name("Johannes Worringen (G5)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(6)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Amsterdam")
                .disciplines("dom AUS THA"));

        // Joseph DiGiaccomo (200722): unlocks when any master location enters play via VampireSpecialRules
        add(cards, CardBuilder.create("200722")
                .name("Joseph DiGiaccomo (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom for PRE"));

        add(cards, CardBuilder.create("200723")
                .name("Joseph Fischer (G5)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(3)
                .group(5)
                .sect(Sect.ANARCH)
                .disciplines("PRO"));

        // Kabede Maru (200741): +1 intercept during political actions via VampireSpecialRules
        add(cards, CardBuilder.create("200741")
                .name("Kabede Maru (G5)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(5)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("abo pot AUS CEL OBF QUI"));

        // Kalila (200744): +1 stealth during actions directed at a location via VampireSpecialRules
        add(cards, CardBuilder.create("200744")
                .name("Kalila (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(3)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf"));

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
                .disciplines("obf pre CEL POT"));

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
                .strength(2));

        add(cards, CardBuilder.create("200765")
                .name("Kay Polerno (G5)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(4)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom nec pro"));

        // Keller Thiel (200768): bleeding minion burns 1 blood/life via VampireSpecialRules
        add(cards, CardBuilder.create("200768")
                .name("Keller Thiel (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dem"));

        // Kestrelle Hayes (200775): +1 stealth vs Methuselah without ready Sabbat via VampireSpecialRules
        add(cards, CardBuilder.create("200775")
                .name("Kestrelle Hayes (G5)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(6)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("dom for obt AUS")
                .blackHand());

        add(cards, CardBuilder.create("200799")
                .name("Kyrylo (G5)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(4)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("for SAN")
                .sterile());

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

        add(cards, CardBuilder.create("200816")
                .name("Laura Goldman (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(5)
                .sect(Sect.ANARCH)
                .disciplines("cel pre"));

        add(cards, CardBuilder.create("200836")
                .name("Lillian (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani pro"));

        add(cards, CardBuilder.create("200838")
                .name("Lindsay Yates (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus for pre CEL"));

        add(cards, CardBuilder.create("200841")
                .name("Lis\u00e9 (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot pro ANI FOR"));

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

        // Lord Ephraim Wainwright (200854): search library for duplicate of played action card
        add(cards, CardBuilder.create("200854")
                .name("Lord Ephraim Wainwright (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("for pre AUS THA")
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
                .stealth(1));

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

        add(cards, CardBuilder.create("200856")
                .name("Lord Tremere (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(11)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("obe ANI AUS DOM THA VIC")
                .bleed(3)
                .intercept(1));

        // Lorenzo Detuono (200858): burn 5 blood after combat to move non-ready opposing minion to ready region
        add(cards, CardBuilder.create("200858")
                .name("Lorenzo Detuono (G5)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(9)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dem DOM NEC POT")
                .redList()
                .providedGameAction(VampireWave9FFactories.lorenzoStealOpposingMinion()));

        // Lubomira Hradok (200865): skips next unlock after bleeding Methuselah with titled vampire via VampireSpecialRules
        add(cards, CardBuilder.create("200865")
                .name("Lubomira Hradok (G5)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(3)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("OBF")
                .blackHand());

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

        // Lynn Thompson (200893): cannot have a haven (burned on checkGameState) via VampireSpecialRules
        add(cards, CardBuilder.create("200893")
                .name("Lynn Thompson (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot"));

        // MacAlister Marshall (200894): other Tremere +1 intercept on actions directed at MacAlister via VampireSpecialRules
        add(cards, CardBuilder.create("200894")
                .name("MacAlister Marshall (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom obf pre THA"));

        add(cards, CardBuilder.create("200902")
                .name("Malcolm (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(2)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani"));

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

        add(cards, CardBuilder.create("200919")
                .name("Marge Khan (G5)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(7)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("aus for DEM OBF POT")
                .blackHand());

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
                .providedGameAction(VampireWave9EFactories.maryAnneAddUncontrolledBlood()));

        add(cards, CardBuilder.create("200949")
                .name("Masdela (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel pre POT"));
    }

    static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200956")
                .name("Matasuntha (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ANI AUS CEL FOR PRO")
                .strength(3));

        add(cards, CardBuilder.create("200983")
                .name("Michaela (G5)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(7)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("AUS FOR PRE VAL")
                .providedGameAction(VampireWave9EFactories.michaelaCancelGrappleOrAim()));

        add(cards, CardBuilder.create("200984")
                .name("Mictlantecuhtli (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre pro ANI FOR POT THA")
                .strength(2));

        add(cards, CardBuilder.create("200986")
                .name("Miguel Cordovera (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS DOM POT THA")
                .bleed(2));

        add(cards, CardBuilder.create("200991")
                .name("Mimir (G5)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(10)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("dom ANI FOR PRO THA")
                .bleed(2));

        add(cards, CardBuilder.create("201003")
                .name("Monica Chang (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(3)
                .group(5)
                .sect(Sect.ANARCH)
                .disciplines("dom tha"));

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
                .providedGameAction(VampireWave9FFactories.montyBecomeBishop())
                .providedGameAction(VampireWave9FFactories.montyBecomePriscus()));

        add(cards, CardBuilder.create("201009")
                .name("Mordechai Ben-Nun (G5)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(8)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("ANI AUS FOR NEC")
                .intercept(1));

        add(cards, CardBuilder.create("200974")
                .name("M\u00e9lusine d'Anjou (G5)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(8)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("London")
                .disciplines("dem AUS CEL PRE"));

        add(cards, CardBuilder.create("201049")
                .name("Nergal (G5 ADV)")
                .type("Vampire")
                .clan("Baali")
                .capacity(10)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS DAI FOR OBF PRE THA")
                .advanced()
                .infernal()
                .costModifier(VampireWave9CFactories.nergalReactionSurcharge())
                .providedGameAction(VampireAbilityFactories.burnBloodForStealth(
                        "201049", "Nergal (ADV)", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201048")
                .name("Nergal (G5)")
                .type("Vampire")
                .clan("Baali")
                .capacity(10)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS DAI FOR OBF PRE THA")
                .infernal()
                .bleed(3));

        add(cards, CardBuilder.create("201053")
                .name("Ngozi Ekwensu (G5)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(9)
                .group(5)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("cel ANI POT PRE VIC")
                .providedGameAction(VampireWave9EFactories.ngoziLockOrunAggravated()));

        add(cards, CardBuilder.create("201054")
                .name("Nichodemus (G5)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(2)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pot"));

        add(cards, CardBuilder.create("201062")
                .name("Nizzam al-Latif (G5)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("dem ANI CEL OBF QUI")
                .blackHand()
                .attributeEffect(VampireAbilityFactories.aggravatedHandDamage()));

        // Obaluaye (201070): +1 hunt stealth & 4+ Salubri burn via VampireSpecialRules
        add(cards, CardBuilder.create("201070")
                .name("Obaluaye (G5)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(5)
                .group(5)
                .sect(Sect.LAIBON)
                .disciplines("abo aus obe FOR")
                .scarce());

        // Ogwon (201072): failing ally or younger vampire blockers burn 1 blood/life via VampireSpecialRules
        add(cards, CardBuilder.create("201072")
                .name("Ogwon (G5)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("for OBF PRE SER"));

        add(cards, CardBuilder.create("201083")
                .name("Ondine \"Boudicca\" Sinclair (G5)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(9)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("obt AUS CEL PRE PRO")
                .blackHand()
                .strength(2));

        add(cards, CardBuilder.create("201085")
                .name("Osric Vladislav (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("cel AUS DEM OBF")
                .gameAction(GameActionDefinitionBuilder.create()
                        .id("201085:burn_location")
                        .name("Osric Vladislav: Burn Location (+1 Stealth)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Osric Vladislav"))
                        .argument(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(CardView.class::isInstance)
                                        .map(CardView.class::cast)
                                        .filter(cv -> cv.region() == Region.IN_PLAY
                                                && av.controllerId().equals(cv.controllerId())
                                                && cv.optionalCard()
                                                        .map(c -> Boolean.parseBoolean(c.get(Card.LOCATION)))
                                                        .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game.view().currentAction()
                                        .map(ActionView::actingMinionId)
                                        .map(subject.id()::equals)
                                        .orElse(false),
                                (game, subject) -> subject.optionalId(Attributes.CONTROLLER)
                                        .map(ctrlId -> game.views().anyMatch(v ->
                                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.IN_PLAY
                                                && ctrlId.equals(v.controllerId())
                                                && v.optionalCard()
                                                        .map(c -> Boolean.parseBoolean(c.get(Card.LOCATION)))
                                                        .orElse(false)))
                                        .orElse(false)))
                        .evaluate((game, av) -> {
                            UUID targetId = av.mandatoryId(Attributes.TARGET_CARD);
                            CardView loc = game.getView(targetId, CardView.class);
                            loc.moveTo(Region.ASH_HEAP);
                            if (av.controller() instanceof PlayerView pv) {
                                pv.reconcile();
                            }
                        })));

        // Paolo Sardenzo (201092): +1 blood on wraith entering play & Giovanni +1 intercept via VampireSpecialRules
        add(cards, CardBuilder.create("201092")
                .name("Paolo Sardenzo (G5)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(7)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom pro NEC POT THA"));

        add(cards, CardBuilder.create("201093")
                .name("Papa Legba (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani chi for obt")
                .gameAction(VampireAbilityFactories.burnBloodForBleed(
                        "201093", "Papa Legba", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201099")
                .name("Paul Calderone (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot pre"));

        add(cards, CardBuilder.create("201105")
                .name("Pavlo (G5)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(4)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("pro SAN")
                .sterile()
                .providedGameAction(VampireWave9DFactories.pavloUnlockBloodTransfer()));

        add(cards, CardBuilder.create("201106")
                .name("Pearl (G5)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(4)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("obf AUS"));

        // Pedrag Hasek (201107): cannot commit diablerie via VampireSpecialRules
        add(cards, CardBuilder.create("201107")
                .name("Pedrag Hasek (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus val DOM FOR PRE"));

        add(cards, CardBuilder.create("201109")
                .name("Pentweret (G5)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(9)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for obe OBF PRE SER")
                .providedGameAction(VampireWave9DFactories.pentweretStealStrike()));

        add(cards, CardBuilder.create("201518")
                .name("Percival (G5)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Guadalajara")
                .disciplines("aus dom FOR OBT POT"));

        add(cards, CardBuilder.create("201118")
                .name("Phaedyme (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(10)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pre tha ANI CHI DEM FOR")
                .strength(2));

        add(cards, CardBuilder.create("201122")
                .name("Philippe de Marseilles (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dem pre AUS CEL")
                .providedGameAction(VampireWave9CFactories.philippeRemoveForPool()));

        add(cards, CardBuilder.create("201129")
                .name("Porphyrion (G5)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(9)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("for CHI OBF PRE SER")
                .stealth(1));

        // Portia (201131): +1 hunt stealth via VampireSpecialRules
        add(cards, CardBuilder.create("201131")
                .name("Portia (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("for pre pro")
                .combatEffect(VampireWave9EFactories.portiaBlockedHuntDamage()));

        add(cards, CardBuilder.create("201138")
                .name("Qawiyya el-Ghaduba (G5)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(9)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("aus pre FOR POT VAL")
                .redList()
                .strength(3));

        add(cards, CardBuilder.create("201166")
                .name("Rashid Stockton (G5)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(4)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("cel obf vic")
                .blackHand());

        add(cards, CardBuilder.create("201168")
                .name("Rathmere (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani pro FOR")
                .attributeEffect(VampireWave9CFactories.rathmereStrengthEffect()));

        // Reiner Stoschka (201177): master discipline cards treated as trifles while ready via VampireSpecialRules
        add(cards, CardBuilder.create("201177")
                .name("Reiner Stoschka (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("obf AUS DEM THA"));

        // Righteous Endeavor (201191): +1 intercept vs infernal minions via VampireSpecialRules
        add(cards, CardBuilder.create("201191")
                .name("Righteous Endeavor (G5)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("ANI AUS THA VIC")
                .attributeEffect(VampireWave9CFactories.righteousEndeavorStrengthEffect()));

        add(cards, CardBuilder.create("201519")
                .name("Rurik Rakoczy (G5)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("aus ANI VIC")
                .combatEffect(VampireWave9AFactories.optionalPressEachCombat("201519"))
                .attributeEffect(VampireWave9DFactories.rurikLudmijlaBleedEffect()));

        add(cards, CardBuilder.create("201211")
                .name("Rusticus (G5)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("for VIS")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                .slave("Tremere"));

        add(cards, CardBuilder.create("201213")
                .name("Rutor (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pro vic AUS DOM THA"));

        // Ruxandra (201214): Ventrue -1 intercept via VampireSpecialRules
        add(cards, CardBuilder.create("201214")
                .name("Ruxandra (G5)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("ani aus OBF")
                .providedGameAction(VampireWave9CFactories.ruxandraMultiDiscard()));

        // Sajid al Misbah (201223): cannot block older vampires via VampireSpecialRules
        add(cards, CardBuilder.create("201223")
                .name("Sajid al Misbah (G5)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("QUI")
                .bloodCursed()
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201223", "qui", false)));

        add(cards, CardBuilder.create("201235")
                .name("Santaleous (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(9)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS CEL DEM OBF")
                .attributeEffect(VampireWave9DFactories.santaleousHuntingGroundBleedEffect())
                .providedGameAction(VampireWave9DFactories.santaleousCancelMaster()));

        add(cards, CardBuilder.create("201247")
                .name("Saul Meira (G5)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("CHI DOM OBT POT")
                .blackHand()
                .providedGameAction(VampireWave9CFactories.saulMeiraDiscardUnlock()));

        add(cards, CardBuilder.create("201267")
                .name("Sergei Voshkov, The Eye (G5)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(10)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("dom pro ANI AUS OBF POT")
                .intercept(1));

        add(cards, CardBuilder.create("201269")
                .name("Seterpenre (G5)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS NEC OBF PRE SER")
                .attributeEffect(VampireWave9EFactories.seterpenreIgnoreDisciplineCapacityEffect())
                .providedGameAction(VampireWave9EFactories.seterpenreEnterPlayDisciplines()));

        add(cards, CardBuilder.create("201271")
                .name("Shaggydog (G5)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("ani obf qui FOR PRO")
                .blackHand()
                .combatEffect(VampireWave9CFactories.shaggydogFirstRoundPress()));

        add(cards, CardBuilder.create("201279")
                .name("Sheela Na Gig (G5)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(2)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("vis")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                .slave("Tremere antitribu")
                .providedGameAction(VampireWave9CFactories.sheelaLockForBleed()));

        // Shemti (201282): 1 environmental damage after successful directed action against controller via VampireSpecialRules
        add(cards, CardBuilder.create("201282")
                .name("Shemti (G5)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(9)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("vic OBF POT PRE SER"));

        add(cards, CardBuilder.create("201283")
                .name("Sheva Carr (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel dom")
                .attributeEffect(VampireWave9CFactories.shevaCarrStrengthEffect()));

        add(cards, CardBuilder.create("201284")
                .name("Shiloh Marie, Vengeance (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ANI FOR PRO")
                .providedGameAction(VampireWave9DFactories.shilohRushYounger())
                .providedGameAction(VampireWave9DFactories.shilohUnlockDamage()));

        add(cards, CardBuilder.create("201293")
                .name("Sisocharis (G5)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel obf pre"));

        add(cards, CardBuilder.create("201297")
                .name("Skulk (G5)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(4)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("ani OBF"));

        // Slag (201298): referendum card replacements revealed to Slag's controller via VampireSpecialRules
        add(cards, CardBuilder.create("201298")
                .name("Slag (G5)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obf pot"));

        add(cards, CardBuilder.create("201315")
                .name("Stephen Bateson (G5)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("ani aus tha vic")
                .stealth(1));

        add(cards, CardBuilder.create("201316")
                .name("Stephen Milliner (G5)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(3)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec pre"));

        add(cards, CardBuilder.create("201320")
                .name("Strohmann (G5)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(9)
                .group(5)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Berlin")
                .disciplines("dom ANI OBF POT THA")
                .bleed(2));

        // Styles Margs (201321): Blood Hunts called on Styles get +2 votes in favor via VampireSpecialRules
        add(cards, CardBuilder.create("201321")
                .name("Styles Margs (G5)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(5)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("ani CEL PRO"));

        add(cards, CardBuilder.create("201323")
                .name("Sukainah (G5)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(3)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus qui")
                .bloodCursed());

        add(cards, CardBuilder.create("201332")
                .name("Synner-G (G5)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(5)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("pro CEL OBF")
                .providedGameAction(VampireWave9DFactories.synnerGUnlock()));

        add(cards, CardBuilder.create("201336")
                .name("Talbot (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("for ANI NEC PRO")
                .providedGameAction(VampireWave9DFactories.talbotDiscardMasterRush()));

        add(cards, CardBuilder.create("201341")
                .name("Tara (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("San Diego")
                .disciplines("cel POT PRE"));

        add(cards, CardBuilder.create("201346")
                .name("Tarrence Moore (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("200101")
                .name("The Ankou (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(10)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS DEM OBF")
                .providedGameAction(VampireWave9EFactories.theAnkouBurnHunterAction()));

        add(cards, CardBuilder.create("200127")
                .name("The Arcadian (G5)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(8)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("chi for DOM MYT OBT")
                .providedGameAction(VampireWave9DFactories.theArcadianBleedAction()));

        add(cards, CardBuilder.create("200242")
                .name("The Capuchin (G5)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(11)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS DOM FOR NEC THA THN")
                .bleed(2)
                .intercept(1));

        add(cards, CardBuilder.create("200385")
                .name("The Dracon (G5)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(11)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("ANI AUS POT THA VIC")
                .bleed(2)
                .strength(3));

        add(cards, CardBuilder.create("200968")
                .name("The Medic (G5)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(5)
                .sect(Sect.ANARCH)
                .disciplines("dem for OBF POT")
                .providedGameAction(VampireWave9DFactories.theMedicBurnEdgeForBlood()));

        add(cards, CardBuilder.create("201361")
                .name("Themistocles (G5)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pre AUS CEL FOR POT")
                .providedGameAction(VampireWave9DFactories.themistoclesBurnLocationAction()));

        add(cards, CardBuilder.create("201373")
                .name("Titi Camara (G5)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(5)
                .group(5)
                .sect(Sect.LAIBON)
                .disciplines("pot AUS CEL"));

        // Toy (201385): cannot act or block via VampireSpecialRules
        add(cards, CardBuilder.create("201385")
                .name("Toy (G5)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(2)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("for obf DEM POT THN")
                .slave("Malkavian antitribu"));
    }

    static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201398")
                .name("Tyler McGill (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("pre AUS")
                .cannotBlockClan("Nosferatu")
                .bonusVotesAfterEdgeBurned(1));

        add(cards, CardBuilder.create("201409")
                .name("Undele (G5)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(9)
                .group(5)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("obf pre ser CEL FOR")
                .providedGameAction(VampireWave9DFactories.undeleRetrieveTwoMinionCardsPolitical()));

        // Unmada (201410): +1 discard phase action & +1 hand size while ready via VampireSpecialRules
        add(cards, CardBuilder.create("201410")
                .name("Unmada (G5)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(10)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("cel for AUS DEM OBF VIC"));

        add(cards, CardBuilder.create("201429")
                .name("Vasiliy Vasilevich (G5)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pro ANI CHI")
                .bleed(2));

        add(cards, CardBuilder.create("201430")
                .name("Vasily (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Prague")
                .disciplines("aus pre ser CEL")
                .titleContestCostModifier((game, source, contestingVampire) -> {
                    if (!source.id().equals(contestingVampire.id())) {
                        return 0;
                    }
                    UUID edgeHolder = game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null);
                    return source.controllerId().equals(edgeHolder) ? 0 : 1;
                }));

        add(cards, CardBuilder.create("201436")
                .name("Verbruch (G5)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(5)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("for POT VIS")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                .slave("Tremere")
                .providedGameAction(VampireWave9EFactories.verbruchSearchTremereCrypt()));

        add(cards, CardBuilder.create("201438")
                .name("Victor Donaldson (G5)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Atlanta")
                .disciplines("for pre DOM")
                .recycleCancelledCardName("Golconda: Inner Peace")
                .providedGameAction(GameActionDefinitionBuilder.create("201438:recycle_golconda")
                        .name("Victor Donaldson: Move Golconda to Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.controllerId().equals(subject.id())
                                && provider.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD)
                                        .flatMap(cardId -> game.views().filter(v -> cardId.equals(v.id())).findFirst())
                                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                                        .filter(c -> subject.id().equals(c.ownerId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID cardId = provider.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD).orElse(null);
                            provider.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, (UUID) null);
                            if (cardId == null) {
                                return;
                            }
                            game.views().filter(v -> cardId.equals(v.id())).findFirst().ifPresent(card -> {
                                if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                                    PlayerView owner = game.getView(card.ownerId(), PlayerView.class);
                                    card.moveTo(Region.LIBRARY);
                                    owner.reconcile();
                                    owner.shuffle(owner.library());
                                }
                            });
                        }))));

        add(cards, CardBuilder.create("201446")
                .name("Vidal Jarbeaux (G5)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel obf pot PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201447")
                .name("Viktor, The Night General (G5)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(9)
                .group(5)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf ANI CEL PRE PRO")
                .stealth(1));

        // Volo (201459): -1 stealth when hunting via VampireSpecialRules
        add(cards, CardBuilder.create("201459")
                .name("Volo (G5)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(4)
                .group(5)
                .sect(Sect.SABBAT)
                .disciplines("pro san POT")
                .sterile());

        add(cards, CardBuilder.create("201462")
                .name("Walker Grimes (G5)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(5)
                .sect(Sect.CAMARILLA)
                .disciplines("ani")
                .costModifier(VampireWave9DFactories.walkerGrimesMasterSurcharge()));

        add(cards, CardBuilder.create("201470")
                .name("William Thorbecke (G5)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(10)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("AUS DOM PRE PRO THA")
                .providedGameAction(VampireWave9DFactories.williamDiscardUnlockMinion()));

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
                .strength(2));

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
                                .term(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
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
                                            .flatMap(ActionView::actingMinion)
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

        add(cards, CardBuilder.create("201504")
                .name("Zelios (G5)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(5)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pro ANI OBF POT")
                .strength(2));

        // Zubeida (201510): +1 bleed vs Methuselah without ready vampire of cap > 6 via VampireSpecialRules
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
                .sterile());
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
