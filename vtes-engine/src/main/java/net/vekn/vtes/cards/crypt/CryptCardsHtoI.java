package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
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
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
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
import static net.vekn.vtes.cards.CardRequirements.controlsEdge;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAwakeForCurrentAction;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.countUniqueAttachedEquipment;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.isHopeBleedUsable;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.parseIntOrZero;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.parseStartingLife;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsHtoI, 110 cards).
 */
public final class CryptCardsHtoI {

    private CryptCardsHtoI() {
    }

    /**
     * Registers part 1 of CryptCardsHtoI (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200557")
                        .name("Haakon Mortensen (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI FOR PRO")
                        .providedGameAction(haakonUnlockMoveBlood())
                        .gameAction(haakonGrantBloodUnlockedAction()));

        add(cards, CardBuilder.create("200558")
                        .name("Hadrian Garrick (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf pre")
                        .strength(2));

        add(cards, CardBuilder.create("200559")
                        .name("Hafsa, The Watcher (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel OBF QUI")
                        .bloodCursed()
                        .actionModifier(blockAttemptBloodCostFromSect(Sect.CAMARILLA, 1))
                        .actionModifier(CryptCardHelpers.defensiveClanBleedAura(1, "Banu Haqim")));

        add(cards, CardBuilder.create("201783")
                        .name("Hafthor Thorsteinsson (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("pot ANI OBF PRE")
                        .intercept(1));

        add(cards, CardBuilder.create("200560")
                        .name("Hagar Stone (G5)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("obf AUS DEM")
                        .blackHand()
                        .attributeEffect(Attributes.HAND_SIZE, 1)
                        .trigger(CryptCardHelpers.hagarStoneTurnEndReleaseTrigger())
                        .trigger(CryptCardHelpers.hagarStoneLeaveReadyReleaseTrigger())
                        .trigger(hagarStoneStateCheckReleaseTrigger()));

        add(cards, CardBuilder.create("200561")
                        .name("Halim Bey (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf tha DOM SER")
                        .actionModifier(halimMummyStealthModifier()));

        add(cards, CardBuilder.create("200562")
                        .name("Hamid Mansour (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for pre"));

        add(cards, CardBuilder.create("200563")
                        .name("Handsome Dan (G6)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus cel for pot vis")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR));

        add(cards, CardBuilder.create("201590")
                        .name("Hanna Nokelainen (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani for pro"));

        add(cards, CardBuilder.create("200564")
                        .name("Hanna Redmonds (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf tha")
                        .combatEffect(hannaOpponentRound1Grant()));

        add(cards, CardBuilder.create("200565")
                        .name("Hannibal (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("cel dom AUS DEM OBF")
                        .gameAction(hannibalStealBloodSabbatAction()));

        add(cards, CardBuilder.create("200566")
                        .name("Hannibal (G2 ADV)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("cel dom AUS DEM OBF")
                        .advanced()
                        .providedGameAction(hannibalAdvBurnToUnlock()));

        add(cards, CardBuilder.create("200567")
                        .name("Hannigan (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom AUS THA"));

        add(cards, CardBuilder.create("200568")
                        .name("Hardestadt (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("cel pro DOM FOR POT PRE")
                        .bleed(2)
                        .strength(3)
                        .titleContestForceYield());

        add(cards, CardBuilder.create("200569")
                        .name("Harika Guljan (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("200570")
                        .name("Harlan Graves (G6)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("mel pre FOR")
                        .actionModifier(interceptOnNonActionKind(ActionKind.BLEED, -1))
                        .trigger(CryptCardHelpers.forbidBloodHuntWhenDiablerized("200570", "Harlan Graves"))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "harlanNoBloodHuntAndIntercept", "No blood hunt if diablerized; -1 intercept on non-bleed actions")));

        add(cards, CardBuilder.create("200571")
                        .name("Harold Tanner (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani dom obf POT")
                        .openOpponentHandInCombat());

        add(cards, CardBuilder.create("200572")
                        .name("Harold Zettler, Pentex Director (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("vic AUS DEM OBF POT")
                        .stealth(1)
                        .actionModifier(CryptCardHelpers.defensiveClanBleedAura(1, "Giovanni")));

        add(cards, CardBuilder.create("200573")
                        .name("Harrod (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("aus pre ANI CEL OBF POT")
                        .bleed(3)
                        .providedGameAction(harrodPeekPreyUncontrolled()));

        add(cards, CardBuilder.create("200574")
                        .name("Harry Reese (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf FOR PRO")
                        .combatModifier(damageVsNonMortalAlly(1)));

        add(cards, CardBuilder.create("200575")
                        .name("Hartmut Stover (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Berlin")
                        .disciplines("dom for CEL OBF PRO")
                        .trigger(CryptCardHelpers.punishOpposingVotersTrigger("200575", "Hartmut Stover"))
                        .providedGameAction(hartmutDiscardEdgeForPool()));

        add(cards, CardBuilder.create("200576")
                        .name("Hasani (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("for ABO"));

        add(cards, CardBuilder.create("200577")
                        .name("Hasina Kesi (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot")
                        .trigger(hasinaEnterTorporTrigger()));

        add(cards, CardBuilder.create("200578")
                        .name("Hazimel (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dem ANI AUS CHI FOR POT")
                        .bleed(2)
                        .actionModifier(hazimelAnnouncementBloodCostModifier()));

        add(cards, CardBuilder.create("200579")
                        .name("Heather Florent, The Opportunist (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom FOR PRE")
                        .providedGameAction(heatherEdgeBloodAbility()));

        add(cards, CardBuilder.create("200580")
                        .name("Hecate (G5)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS FOR NEC")
                        .trigger(CryptCardHelpers.recordBleedTargetPlayerTrigger(
                                "200580", "Hecate", HECATE_BLEED_TARGET))
                        .providedGameAction(hecateBurnTopLibrary()));

        add(cards, CardBuilder.create("200581")
                        .name("Hector Sosa (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre POT"));

        add(cards, CardBuilder.create("200582")
                        .name("Hector Trelane (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec AUS THA")
                        .allowsFirstRoundBloodSorceryStrike());

        add(cards, CardBuilder.create("200583")
                        .name("Heinrick Schlempt (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("tha"));

        add(cards, CardBuilder.create("201756")
                        .name("Hekla \"Bonecrusher\" J\u00f3nasd\u00f3ttir (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("cel POT THA")
                        .path("Caine"));

        add(cards, CardBuilder.create("200584")
                        .name("Hektor (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("for CEL POT PRE QUI")
                        .combatEffect(CombatEffectDefinition.builder("200584:agg_hand")
                                .duration(CombatEffectDuration.COMBAT)
                                .aggravatedHandDamage(true))
                        .actionModifier(CryptCardHelpers.defensiveClanBleedAura(1, "Baali")));

        add(cards, CardBuilder.create("201731")
                        .name("Hel-Bl\u00e1 (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf AUS FOR OBL POT")
                        .gameAction(GameActionDefinitionBuilder.create("201731:reanimate_ally")
                                .name("Hel-Bl\u00e1: Move Hecata/Oblivion Ally from Ash Heap")
                                .action(ActionDefinition.builder("201731:reanimate_ally")
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            action.actingMinion().markUsedThisTurn("201731:reanimate_ally");
                                            StandardGameActions.payActingMinionBlood(action, 1);
                                            UUID actingPlayerId = action.actingPlayerId();
                                            action.optionalId(Attributes.TARGET_CARD)
                                                    .map(game::getView)
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                                                    .filter(v -> actingPlayerId.equals(v.ownerId()))
                                                    .filter(v -> v.optionalCard().map(CryptCardHelpers::isHecataOrOblivionAlly).orElse(false))
                                                    .ifPresent(ally -> {
                                                        Card allyCard = ally.optionalCard().orElse(null);
                                                        int startingLife = parseStartingLife(allyCard);
                                                        ally.set(Attributes.CONTROLLER, actingPlayerId);
                                                        if (allyCard != null && allyCard.get(Disciplines.OBLIVION) != null) {
                                                            ally.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR);
                                                        } else {
                                                            ally.set(Attributes.EFFECT_LEVEL, (String) null);
                                                        }
                                                        ally.moveTo(Region.READY);
                                                        ally.set(Attributes.LOCKED, true);
                                                        ally.set(Attributes.LIFE, startingLife);
                                                        game.checkContest(ally);
                                                        game.reconcile();
                                                    });
                                        })
                                        .onBlocked((game, action, blocker) ->
                                                action.actingMinion().markUsedThisTurn("201731:reanimate_ally")))
                                .assignable(CardRequirements.isVampire())
                                .usable(CardRequirements.allOf(
                                        CardRequirements.inPhase(Phase.MINION),
                                        CardRequirements.isReadyAndUnlocked(),
                                        CardRequirements.canPayBlood(1),
                                        (game, subject) -> subject != null
                                                && !subject.isUsedThisTurn("201731:reanimate_ally")
                                                && game.views().anyMatch(v ->
                                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                && subject.controllerId().equals(v.ownerId())
                                                && v.optionalCard().map(CryptCardHelpers::isHecataOrOblivionAlly).orElse(false))))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.ASH_HEAP)
                                        .candidates(actionView -> {
                                            UUID ctrlId = actionView.controllerId();
                                            return actionView.game().views()
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                            && ctrlId.equals(v.ownerId())
                                                            && v.optionalCard().map(CryptCardHelpers::isHecataOrOblivionAlly).orElse(false))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())));

        add(cards, CardBuilder.create("200585")
                        .name("Helen Fairchild (G6)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf pre spi")
                        .sterile()
                        .cannotHaveOrUseEquipment()
                        .combatEffect(helenFairchildNoEquipmentCombatEffect()));

        add(cards, CardBuilder.create("200586")
                        .name("Helena (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pre tha AUS CEL DOM")
                        .bleed(2)
                        .gameAction(helenaWakeForAus()));

        add(cards, CardBuilder.create("200587")
                        .name("Helena (G3 ADV)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dai obf pre tha AUS CEL DOM")
                        .advanced()
                        .infernal()
                        .combatModifier(mergedImmuneToDemonDamage())
                        .costModifier(helenaAdvFreeAusDomReactions())
                        .attributeEffect(helenaAdvMergedDisciplinePlusOne(
                                Disciplines.DAIMOINON, "Helena (ADV) [MERGED: +1 Daimoinon]"))
                        .attributeEffect(helenaAdvMergedDisciplinePlusOne(
                                Disciplines.OBTENEBRATION, "Helena (ADV) [MERGED: +1 Obtenebration]")));
    }

    /**
     * Registers part 2 of CryptCardsHtoI (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200588")
                        .name("Helena Casimir (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel for DOM POT PRE")
                        .bleed(2));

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

        add(cards, CardBuilder.create("200589")
                        .name("Henri Lavenant (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pot qui DOM OBT")
                        .blackHand()
                        .combatHandSizeBonus(1));

        add(cards, CardBuilder.create("200590")
                        .name("Henry Taylor (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pre pro POT")
                        .trigger(henryTaylorCombatCardTrigger())
                        .providedGameAction(henryRecoverCombatCard()));

        add(cards, CardBuilder.create("200591")
                        .name("Herbert Westin (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot OBF PRE")
                        .trigger(herbertEquipDrawTrigger())
                        .providedGameAction(herbertDrawAfterEquipAction()));

        add(cards, CardBuilder.create("200592")
                        .name("Hermana Hambrienta Mayor (G4)")
                        .type("Vampire")
                        .subtype("Mexico City")
                        .clan("Blood Brother")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for pot san")
                        .nonUnique()
                        .trigger(hermanaInfluenceEnterPlayTrigger("200592", "Hermana Hambrienta Mayor")));

        add(cards, CardBuilder.create("200593")
                        .name("Hermana Hambrienta Menor (G4)")
                        .type("Vampire")
                        .subtype("Mexico City")
                        .clan("Blood Brother")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot san")
                        .nonUnique()
                        .trigger(hermanaInfluenceEnterPlayTrigger("200593", "Hermana Hambrienta Menor")));

        add(cards, CardBuilder.create("200594")
                        .name("Hesha Ruhadze (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani obf pre SER")
                        .actionModifier(heshaG2HuntModifier()));

        add(cards, CardBuilder.create("201591")
                        .name("Hesha Ruhadze (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani aus obf PRE PRO")
                        .attributeEffect(new AttributeEffect() {
                            @Override
                            public String attribute() {
                                return Attributes.BLEED_AMOUNT;
                            }

                            @Override
                            public boolean test(View host) {
                                return countUniqueAttachedEquipment(host) > 0;
                            }

                            @Override
                            public Value<String> alter(Value<String> current) {
                                return current;
                            }

                            @Override
                            public Value<String> alter(View host, Value<String> current) {
                                int bonus = countUniqueAttachedEquipment(host);
                                return bonus > 0
                                        ? current.alter(
                                                Integer.toString(parseIntOrZero(current.value()) + bonus),
                                                "Hesha Ruhadze")
                                        : current;
                            }
                        }));

        add(cards, CardBuilder.create("200595")
                        .name("Hester Reed (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pot"));

        add(cards, CardBuilder.create("200596")
                        .name("Hezekiah Rutledge (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani cel pot PRE"));

        add(cards, CardBuilder.create("200597")
                        .name("High Priest Angra Mainyu (G2)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dem ser DAI OBF PRE")
                        .infernal()
                        .providedGameAction(angraBurnEdgeForStealth())
                        .attributeEffect(CryptCardHelpers.preyHandSizeEffect(-1, "High Priest Angra Mainyu")));

        add(cards, CardBuilder.create("200598")
                        .name("Hillanvale (G6)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf FOR MEL")
                        .actionModifier(interceptVsNonIndependentNonAnarch(-1))
                        .providedGameAction(hillanvaleDiscardMelForBleed()));

        add(cards, CardBuilder.create("200599")
                        .name("Hiram \"Hide\" DeVries (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre")
                        .costModifier(hiramBurnLocationCostModifier()));

        add(cards, CardBuilder.create("201719")
                        .name("Hiromitsu Asano (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for obl"));

        add(cards, CardBuilder.create("201720")
                        .name("Holliday \"Burgundy\" Hall (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus FOR OBL"));

        add(cards, CardBuilder.create("200600")
                        .name("Homa (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("AUS CEL POT"));

        add(cards, CardBuilder.create("200601")
                        .name("Honest Abe (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200602")
                        .name("Honorine Ateba (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel nec FOR PRE"));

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
                                        {
                                            ActionView action = game.view().mandatoryCurrentAction();
                                            StandardGameActions.payBlood(hope, 1);
                                            hope.set("usedAction:201800:bleed_ability", action.id().toString());
                                            action.set(Attributes.STEALTH,
                                                    action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                                        })))
                        .providedGameAction(GameActionDefinitionBuilder.create("201800:bleed")
                                .name("Hope: Burn 1 Blood for +1 Bleed")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> isHopeBleedUsable(provider, subject, game))
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(hope ->
                                        {
                                            ActionView action = game.view().mandatoryCurrentAction();
                                            StandardGameActions.payBlood(hope, 1);
                                            hope.set("usedAction:201800:bleed_ability", action.id().toString());
                                            action.set(Attributes.BLEED_AMOUNT,
                                                    action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                                        }))));

        add(cards, CardBuilder.create("201549")
                        .name("Horace Radcliffe (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf ANI POT"));

        add(cards, CardBuilder.create("200603")
                        .name("Horatio (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("vic"));

        add(cards, CardBuilder.create("200604")
                        .name("Horatio Ballard (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus DOM FOR PRE")
                        .gameAction(horatioBecomePrinceOfChicago()));

        add(cards, CardBuilder.create("200605")
                        .name("The Horde (G6)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dai obf pre")
                        .infernal()
                        .nonUnique()
                        .gameAction(theHordeBoostInfernalBleed()));

        add(cards, CardBuilder.create("200606")
                        .name("Horrock (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("vic ANI PRO")
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("200606", "pro", false)));

        add(cards, CardBuilder.create("201550")
                        .name("Horst von Br\u00fchl (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Mannheim")
                        .disciplines("aus dom pre FOR"));

        add(cards, CardBuilder.create("200607")
                        .name("Howler (G2)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf ANI PRE SPI")
                        .sterile()
                        .strength(2)
                        .combatEffect(howlerCombatEffect()));

        add(cards, CardBuilder.create("200608")
                        .name("Hrothulf (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pot pro CEL FOR PRE")
                        .gameAction(GameActionDefinitionBuilder.create("200608:enter_combat")
                                .name("Hrothulf: Burn the Edge to Enter Combat")
                                .action(ActionDefinition.builder("200608:enter_combat")
                                        .directed(true)
                                        .enterCombat()
                                        .resolveAction((game, action) -> {
                                            action.actingMinion().markUsedThisTurn("200608:enter_combat");
                                            PlayerView actorPlayer = action.actingPlayer();
                                            if (!controlsEdge().test(game, actorPlayer)) {
                                                game.view().appendCurrentActionLogDetail(
                                                        "Hrothulf's action fizzles (controller no longer has the Edge)");
                                                return;
                                            }
                                            View target = action.targetMinion().orElse(null);
                                            if (target == null
                                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                                    || target.isContested()
                                                    || !isMinion().test(game, target)
                                                    || Objects.equals(action.actingPlayerId(), target.controllerId())) {
                                                return;
                                            }
                                            game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                                            StandardGameActions.resolveEnterCombatAction(game, action);
                                        })
                                        .onBlocked((game, action, blocker) ->
                                                action.actingMinion().markUsedThisTurn("200608:enter_combat")))
                                .assignable(isVampire())
                                .usable((game, subject) -> game != null
                                        && subject != null
                                        && !subject.isContested()
                                        && !subject.isUsedThisTurn("200608:enter_combat")
                                        && isReadyAndUnlocked().test(game, subject)
                                        && controlsEdge().test(game, game.view().player(subject.controllerId()))
                                        && game.views().anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && isMinion().test(game, v)
                                                && isReady().test(game, v)
                                                && !subject.controllerId().equals(v.controllerId())))
                                .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))));

        add(cards, CardBuilder.create("200609")
                        .name("Huang, Blood Cultist (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pro")
                        .providedGameAction(CryptCardHelpers.othersCanEnterCombatAction(
                                "200609", "Huang, Blood Cultist", "Gangrel antitribu")));

        add(cards, CardBuilder.create("200610")
                        .name("Hugo (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pre vic POT")
                        .actionModifier(CryptCardHelpers.interceptVsClan(
                                -1, false, false, "Lasombra", "Tzimisce")));

        add(cards, CardBuilder.create("200611")
                        .name("Huitzilopochtli (G2)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS DAI DOM OBF POT PRE")
                        .infernal()
                        .bleed(2)
                        .providedGameAction(huitzilopochtliBurnPoolMasterAction()));

        add(cards, CardBuilder.create("200612")
                        .name("Hukros (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("abo cel ANI OBF PRO VIC")
                        .providedGameAction(hukrosUnlockStashCard()));

        add(cards, CardBuilder.create("201757")
                        .name("Huldu, The Desecrator (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("obf tha AUS FOR OBL")
                        .path("Death and the Soul")
                        .bleed(2)
                        .gameAction(hulduPreventOtherMinionDamage()));

        add(cards, CardBuilder.create("200613")
                        .name("Humo (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf obt ANI POT")
                        .gameAction(humoBoostGreensleevesStealth()));

        add(cards, CardBuilder.create("200614")
                        .name("Husamettin (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot pre CEL OBF QUI")
                        .bloodCursed()
                        .trigger(CryptCardHelpers.husamettinContractBurnTrigger())
                        .providedGameAction(husamettinSearchDiscipline()));
    }

    /**
     * Registers part 3 of CryptCardsHtoI (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200615")
                        .name("Iago Castille (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI CHI FOR OBT")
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
                        .intercept(1)
                        .trigger(ianCarfaxUnlockTrigger())
                        .providedGameAction(ianCarfaxPostCombatUnlock()));

        add(cards, CardBuilder.create("200616")
                        .name("Ian Forestal (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS DOM THA"));

        add(cards, CardBuilder.create("200617")
                        .name("Ian Wallingford (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus CEL PRE"));

        add(cards, CardBuilder.create("200618")
                        .name("Ibn Khaldun, Scholar (G4)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for POT PRE TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .providedGameAction(ibnKhaldunDiscardUnlock()));

        add(cards, CardBuilder.create("200619")
                        .name("Icarus, The Manchurian (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for pro OBF POT")
                        .trigger(CryptCardHelpers.recordBleedTargetPlayerTrigger(
                                "200619", "Icarus, The Manchurian", Attributes.ICARUS_BLEED_PEEK_TARGET))
                        .providedGameAction(icarusBleedPeekHand()));

        add(cards, CardBuilder.create("200620")
                        .name("Idalia, Prophet of Guadalajara (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dem AUS")
                        .trigger(idaliaEquipUnlockTrigger())
                        .providedGameAction(idaliaDiscardUnlock()));

        add(cards, CardBuilder.create("200621")
                        .name("Idrissa (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus CEL"));

        add(cards, CardBuilder.create("200622")
                        .name("Ignacio, The Black Priest (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt pot"));

        add(cards, CardBuilder.create("200623")
                        .name("Ignatius (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("200624")
                        .name("Ignazio Giovanni (G3)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf DOM FOR NEC POT")
                        .strength(2)
                        .gameAction(ignazioEnterCombatAction()));

        add(cards, CardBuilder.create("200625")
                        .name("Igo the Hungry (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre pro")
                        .attributeEffect(igoNoHuntStealthEffect()));

        add(cards, CardBuilder.create("200626")
                        .name("Iliana (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha DOM FOR PRO")
                        .attributeEffect(Attributes.CONTRACTS_FORBIDDEN, 1));

        add(cards, CardBuilder.create("200627")
                        .name("Ilias cel Frumos (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus vic"));

        add(cards, CardBuilder.create("201673")
                        .name("Ilonka (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("tha AUS DOM FOR"));

        add(cards, CardBuilder.create("200628")
                        .name("Ilse (G2)")
                        .type("Vampire")
                        .subtype("Torrance")
                        .clan("Blood Brother")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for pro POT SAN")
                        .sterile());

        add(cards, CardBuilder.create("200629")
                        .name("Ilyana Ravidovich (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom for pre")
                        .trigger(CryptCardHelpers.controllerBloodHuntBonusVotesTrigger(
                                "200629", "Ilyana Ravidovich", 2))
                        .gameAction(CryptCardHelpers.burnBloodForIntercept(
                                "200629", "Ilyana Ravidovich", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200630")
                        .name("Imanna (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("cel for pre OBF QUI")
                        .bloodCursed()
                        .referendumModifier(callerVoteBonus(1))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "imannaCallerVote", "+1 vote in referendums she calls")));

        add(cards, CardBuilder.create("200631")
                        .name("Imogen (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Miami")
                        .disciplines("obf pro vic AUS DEM")
                        .gameAction(imogenExchangeHandAshAction()));

        add(cards, CardBuilder.create("201592")
                        .name("Indira (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("PRO"));

        add(cards, CardBuilder.create("201551")
                        .name("In\u00eas Trist\u00e3o (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Rio de Janeiro")
                        .disciplines("aus dom pre THA"));

        add(cards, CardBuilder.create("200632")
                        .name("Inez \"Nurse216\" Villagrande (G4)")
                        .type("Imbued")
                        .clan("Innocent")
                        .capacity(3)
                        .group(4)
                        .disciplines("inn")
                        .trigger(inezEnterPlayPowerTrigger())
                        .providedGameAction(inezSearchInnocencePower()));

        add(cards, CardBuilder.create("200633")
                        .name("Ingram Frizer (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pot AUS OBF")
                        .blackHand());

        add(cards, CardBuilder.create("200634")
                        .name("Ingrid Rossler (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Geneva")
                        .disciplines("dom ANI FOR PRO")
                        .attributeEffect(Attributes.INFLUENCE_BONUS_TRANSFERS, 2));

        add(cards, CardBuilder.create("200635")
                        .name("Ingrid Russo (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for DOM"));

        add(cards, CardBuilder.create("200636")
                        .name("Iniko, The Black Lion (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel ANI OBT POT PRE")
                        .stealth(1));

        add(cards, CardBuilder.create("200637")
                        .name("Intisar (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pot OBF PRE SER")
                        .providedGameAction(intisarUnlockPayLock()));

        add(cards, CardBuilder.create("200638")
                        .name("Inyanga (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom nec ANI AUS FOR PRO")
                        .intercept(1)
                        .costModifier(inyangaGangrelAllyDiscount()));

        add(cards, CardBuilder.create("200639")
                        .name("Ira Rivers (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Dallas")
                        .disciplines("ani pre AUS CEL")
                        .actionModifier(CryptCardHelpers.interceptOnActionKind(ActionKind.POLITICAL, 1))
                        .trigger(iraRiversAuspexExtraDrawTrigger())
                        .providedGameAction(iraAusExtraDraw()));

        add(cards, CardBuilder.create("200640")
                        .name("Irena (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("ani for pre CHI"));

        add(cards, CardBuilder.create("200641")
                        .name("Iris Bennett (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pro")
                        .trigger(irisBlockedRevealHandTrigger()));

        add(cards, CardBuilder.create("200642")
                        .name("Isabel de Leon (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS"));

        add(cards, CardBuilder.create("200643")
                        .name("Isabel Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot DOM NEC"));

        add(cards, CardBuilder.create("200644")
                        .name("Isanwayen (G4)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("DOM MYT OBT")
                        .beingRescuedCostDelta(1)
                        .providedGameAction(isanwayenLockForMasterAction()));

        add(cards, CardBuilder.create("200645")
                        .name("Ismitta (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus cel pot"));
    }

    /**
     * Registers part 4 of CryptCardsHtoI (5 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200646")
                        .name("Isouda de Blaise (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus CEL OBF PRE")
                        .providedGameAction(isoudaDiscardEdgeUnlock()));

        add(cards, CardBuilder.create("200647")
                        .name("Itzahk Levine (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("200648")
                        .name("Ivan Krenyenko (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ANI CHI FOR POT")
                        .strength(2)
                        .providedGameAction(ivanUnlockSearchEquipment()));

        add(cards, CardBuilder.create("200649")
                        .name("Ivan Krenyenko (G2 ADV)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ANI CHI FOR POT")
                        .advanced()
                        .bleed(2)
                        .costModifier(ivanAdvEquipmentDiscount())
                        .attributeEffect(ivanAdvMergedStrength()));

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
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("200650", "qui", false))
                        .costModifier(izhimWeaponDiscount()));
    }

/** Serialized vampire attribute marking that Hagar Stone delayed card replacement this turn. */
    public static final String HAGAR_DELAYED_DRAW = "hagarDelayedDraw";

/** Serialized UUID recording the last uncontrolled card peeked by {@code Harrod} ({@code 200573}). */
    public static final String HARROD_LAST_PEEKED = "harrodLastPeeked";

/** Serialized UUID attribute on {@code Hecate} naming the Methuselah she just bled. */
    private static final String HECATE_BLEED_TARGET = Attributes.HECATE_BLEED_TARGET;

/** Serialized CSV of combat card entity UUIDs played by {@code Henry Taylor} ({@code 200590}) during the action. */
    private static final String HENRY_COMBAT_CARDS = Attributes.HENRY_COMBAT_CARDS;

/** Argument key storing the library Master: Discipline card UUID chosen by {@code Husamettin} ({@code 200614}). */
    public static final String HUSAMETTIN_DISCIPLINE_CARD = "husamettinDisciplineCard";

/** Minion integer attribute counting pending library Master: Discipline searches earned by {@code Husamettin} ({@code 200614}). */
    public static final String HUSAMETTIN_DISCIPLINE_SEARCH_COUNT = Attributes.HUSAMETTIN_DISCIPLINE_SEARCH_COUNT;

/** Serialized boolean marker on {@code Ian Carfax} when eligible to unlock after combat. */
    private static final String IAN_CARFAX_UNLOCK_READY = Attributes.IAN_CARFAX_UNLOCK_READY;

/** Serialized flag set on {@code Idalia} ({@code 200620}) after a successful equip action. */
    public static final String IDALIA_DISCARD_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("idaliaDiscardUnlockReady");

/** Argument key storing the ash-heap library card UUID chosen by {@code Imogen} ({@code 200631}). */
    public static final String IMOGEN_ASH_CARD = "imogenAshCard";

/** Optional serialized card UUID on {@code Imogen} ({@code 200631}) for deterministic hand-card selection in tests. */
    public static final String IMOGEN_FORCED_HAND_CARD = "imogenForcedHandCard";

/** Serialized vampire attribute flag granting {@code Ira Rivers} ({@code 200639}) an optional draw/discard. */
    public static final String IRA_EXTRA_DRAW_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("iraExtraDrawReady");

/** Serialized action attribute storing the blocker controller UUID who looked at Iris's controller's hand. */
    public static final String IRIS_HAND_REVEALED_TO = "irisHandRevealedTo";

/** Directed location-targeting action cards that do NOT burn the location (steal/other). */
    private static final Set<String> NON_BURN_LOCATION_ACTION_IDS = Set.of(
            "100573", // Dominate Kine (steal location)
            "101632"  // Rewilding (steal location)
    );

/**
     * Builds the Edge-burning stealth ability of {@code High Priest Angra Mainyu} ({@code 200597}):
     * during a non-bleed action, burn The Edge to get {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder angraBurnEdgeForStealth() {
        String actionId = "200597:burn_edge_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("High Priest Angra Mainyu: Burn The Edge for +1 Stealth")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || game == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()
                            || !provider.controllerId().equals(
                                    game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.actionKind() != ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && action.intercept() >= action.stealth()
                            && action.impulsePlayerId().filter(subject.id()::equals).isPresent()
                            && !action.id().toString().equals(
                                    provider.optionalString("usedAction:" + actionId).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(angra -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (!angra.controllerId().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return;
                    }
                    game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                    angra.set("usedAction:" + actionId, action.id().toString());
                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

private static ActionModifier blockAttemptBloodCostFromSect(Sect sect, int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.hasSect(sect).test(game, blocker)
                        ? cost
                        : 0;
            }
        };
    }

private static ReferendumModifier callerVoteBonus(int delta) {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return source.id().equals(minion.id())
                        && !referendum.isBloodHunt()
                        && referendum.callingMinionId().filter(minion.id()::equals).isPresent()
                        ? delta
                        : 0;
            }
        };
    }

private static CombatModifier damageVsNonMortalAlly(int delta) {
        return new CombatModifier() {
            @Override
            public int handStrikeDamageDelta(Game game, CombatView combat, View source, View striker) {
                return source.id().equals(striker.id()) && isOpposingNonMortalAlly(game, combat, striker.id())
                        ? delta
                        : 0;
            }

            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id()) && isOpposingNonMortalAlly(game, combat, striker.id())
                        ? delta
                        : 0;
            }

            @Override
            public int effectStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
                return source.id().equals(striker.id()) && isOpposingNonMortalAlly(game, combat, striker.id())
                        ? delta
                        : 0;
            }
        };
    }

private static List<UUID> findEligibleLibraryDisciplineCards(Game game, View husamettin) {
        PlayerView ctrl = game.view().player(husamettin.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.library().stream()
                .filter(c -> {
                    Card card = c.optionalCard().orElse(null);
                    if (card == null || (!card.isDisciplineMaster() && !StandardGameActions.isDisciplineCard(c))) {
                        return false;
                    }
                    String granted = card.get(Card.DISCIPLINE_GRANTED);
                    return granted == null || granted.isBlank()
                            || CardRequirements.canReceiveDisciplineMaster(granted).test(game, husamettin);
                })
                .map(View::id)
                .toList();
    }

private static List<UUID> findHaakonUncontrolledGangrel(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Gangrel").test(game, v)
                        || CardRequirements.hasClan("Gangrel antitribu").test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findImogenEligibleNeighbors(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        List<PlayerView> neighbors = new ArrayList<>();
        if (ctrl.prey() != null && !ctrl.prey().isOusted() && !ctrl.prey().id().equals(ctrlId)) {
            neighbors.add(ctrl.prey());
        }
        if (ctrl.predator() != null && !ctrl.predator().isOusted()
                && !ctrl.predator().id().equals(ctrlId)
                && neighbors.stream().noneMatch(p -> p.id().equals(ctrl.predator().id()))) {
            neighbors.add(ctrl.predator());
        }
        List<UUID> out = new ArrayList<>();
        for (PlayerView neighbor : neighbors) {
            if (!neighbor.hand().isEmpty() && !findLibraryCardsInAshHeap(neighbor).isEmpty()) {
                out.add(neighbor.id());
            }
        }
        return out;
    }

private static List<UUID> findLibraryCardsInAshHeap(PlayerView player) {
        return player.ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findNonLocationEquipmentInLibrary(PlayerView ctrl) {
        return ctrl.library().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)) && !card.isLocation())
                        .orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findPredatorOrPreyCap6Vampires(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null || ctrl.isOusted()) {
            return List.of();
        }
        UUID preyId = ctrl.prey() != null ? ctrl.prey().id() : null;
        UUID predId = ctrl.predator() != null ? ctrl.predator().id() : null;
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> {
                    UUID vCtrl = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    return vCtrl != null && !vCtrl.equals(ctrl.id())
                            && (vCtrl.equals(preyId) || vCtrl.equals(predId));
                })
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() <= 6)
                .map(View::id)
                .toList();
    }

private static List<UUID> findPreyUncontrolledCards(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted() || prey.id().equals(ctrlId)) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .map(View::id)
                .toList();
    }

/**
     * Builds the undirected action of {@code Haakon Mortensen} ({@code 200557}): move 1 blood from
     * the blood bank to any unlocked vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder haakonGrantBloodUnlockedAction() {
        String actionId = "200557:grant_blood_unlocked";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Haakon Mortensen: Move 1 Blood from Blood Bank to an Unlocked Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed((game, action) -> action != null
                                && action.targetMinion()
                                        .map(t -> !Objects.equals(action.actingPlayerId(),
                                                t.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .orElse(false))
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.targetMinion()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                    .filter(v -> CardRequirements.isVampire().test(game, v))
                                    .ifPresent(target -> StandardGameActions.gainBloodCapped(target, 1));
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                .filter(v -> CardRequirements.isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(actionId),
                        (game, subject) -> game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && !v.optionalBoolean(Attributes.LOCKED, false)
                                        && CardRequirements.isVampire().test(game, v))));
    }

/**
     * Builds the unlock-phase blood-transfer ability of {@code Haakon Mortensen} ({@code 200557}):
     * move 1 blood from Haakon to any Gangrel or Gangrel antitribu in controller's uncontrolled
     * region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder haakonUnlockMoveBlood() {
        String actionId = "200557:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Haakon Mortensen: Move 1 Blood to Uncontrolled Gangrel / Gangrel antitribu")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> {
                            View haakon = av.provider().orElse(null);
                            if (haakon == null) {
                                return List.of();
                            }
                            return findHaakonUncontrolledGangrel(av.game(), haakon.controllerId());
                        })
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && Objects.equals(subject.id(), game.view().activePlayerId())
                        && !findHaakonUncontrolledGangrel(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(haakon -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || !game.hasView(targetId)
                            || haakon.isUsedThisTurn(actionId)
                            || haakon.optionalInteger(Attributes.BLOOD, 0) < 1
                            || !findHaakonUncontrolledGangrel(game, haakon.controllerId()).contains(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    haakon.markUsedThisTurn(actionId);
                    StandardGameActions.payBlood(haakon, 1);
                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 1);
                }));
    }

private static TriggerDefinitionBuilder hagarStoneStateCheckReleaseTrigger() {
        return TriggerDefinitionBuilder.create("200560:state_check_release_delayed")
                .name("Hagar Stone: Release Delayed Replacements When Locked, Contested, Not Ready, or Control Changed")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> {
                    trigger.source(game)
                            .filter(v -> v.optionalBoolean(HAGAR_DELAYED_DRAW, false))
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || v.isContested()
                                    || v.optionalBoolean(Attributes.LOCKED, false))
                            .ifPresent(hagar -> {
                                hagar.set(HAGAR_DELAYED_DRAW, (String) null);
                                hagar.optionalId(Attributes.CONTROLLER).ifPresent(ctrlId -> {
                                    PlayerView ctrl = game.view().player(ctrlId);
                                    if (ctrl != null) {
                                        ctrl.releaseDelayedHagarReplacements();
                                    }
                                    GameEventHandler.enqueueDrawToHandSize(game, ctrlId);
                                });
                            });
                    for (PlayerView pv : game.view().players()) {
                        if (pv.isOusted() || pv.optionalInteger(Attributes.DELAYED_HAGAR_REPLACEMENTS, 0) <= 0) {
                            continue;
                        }
                        boolean stillControlsUnlockedHagar = game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && !v.optionalBoolean(Attributes.LOCKED, false)
                                        && pv.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && "200560".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                        if (!stillControlsUnlockedHagar) {
                            pv.releaseDelayedHagarReplacements();
                            GameEventHandler.enqueueDrawToHandSize(game, pv.id());
                        }
                    }
                });
    }

/**
     * Builds the round-1 opposing-vampire grant of {@code Hanna Redmonds} ({@code 200564}): an
     * older vampire opposing Hanna gets one optional maneuver OR press on the first round of
     * combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder hannaOpponentRound1Grant() {
        return CombatEffectDefinition.builder("200564:combat")
                .duration(CombatEffectDuration.ROUND)
                .initialUses(1)
                .onAttach((game, combat, effect) -> {
                    UUID hannaId = effect.subjectId().orElse(null);
                    if (hannaId == null || !game.hasView(hannaId)) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(hannaId);
                    if (oppId == null || !game.hasView(oppId)) {
                        return;
                    }
                    View hanna = game.getView(hannaId);
                    View opp = game.getView(oppId);
                    if (CardRequirements.isVampire().test(game, opp)
                            && opp.integerValue(Attributes.CAPACITY, 0).value()
                                    > hanna.integerValue(Attributes.CAPACITY, 0).value()) {
                        effect.set(Attributes.SUBJECT, oppId);
                        combat.reconcile();
                    } else {
                        effect.set(Attributes.USES_REMAINING, 0);
                    }
                })
                .maneuverGrant(ManeuverGrant.builder("200564:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && cv.round() == 1
                                && source != null
                                && source.optionalInteger(Attributes.USES_REMAINING, 0) > 0)
                        .build())
                .pressGrant(PressGrant.builder("200564:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && cv.round() == 1
                                && source != null
                                && source.optionalInteger(Attributes.USES_REMAINING, 0) > 0)
                        .build());
    }

/**
     * Builds the minion-phase self-unlock ability of {@code Hannibal (ADV)} ({@code 200566}):
     * during any Methuselah's minion phase, burn 2 blood to unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder hannibalAdvBurnToUnlock() {
        String actionId = "200566:burn_to_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Hannibal (ADV): Burn 2 Blood to Unlock")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || game == null || subject == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || provider.isUsedThisTurn(actionId)
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MINION
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref != null) {
                        return ref.impulsePlayerId().filter(subject.id()::equals).isPresent();
                    }
                    ActionView act = game.view().currentAction().orElse(null);
                    if (act != null) {
                        return act.impulsePlayerId().filter(subject.id()::equals).isPresent();
                    }
                    return true;
                })
                .evaluate((game, av) -> av.provider().ifPresent(hannibal -> {
                    if (!hannibal.optionalBoolean(Attributes.LOCKED, false)
                            || hannibal.isUsedThisTurn(actionId)
                            || hannibal.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    hannibal.markUsedThisTurn(actionId);
                    StandardGameActions.payBlood(hannibal, 2);
                    hannibal.set(Attributes.LOCKED, false);
                    game.view().currentAction().ifPresent(a -> a.set(Attributes.CONSECUTIVE_PASSES, 0));
                    game.view().currentReferendum().ifPresent(r -> r.set(Attributes.CONSECUTIVE_PASSES, 0));
                }));
    }

/**
     * Builds the directed blood-stealing action of {@code Hannibal} ({@code 200565}): steal up to
     * 2 blood from a ready Sabbat vampire controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder hannibalStealBloodSabbatAction() {
        String actionId = "200565:steal_blood_sabbat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Hannibal: Steal up to 2 Blood from a Sabbat Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View hannibal = action.actingMinion();
                            hannibal.markUsedThisTurn(actionId);
                            View target = action.targetMinion().orElse(null);
                            if (target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || target.isContested()
                                    || !CardRequirements.isVampire().test(game, target)
                                    || !CardRequirements.hasSect(Sect.SABBAT).test(game, target)) {
                                return;
                            }
                            int stolen = Math.min(2, target.optionalInteger(Attributes.BLOOD, 0));
                            if (stolen > 0) {
                                StandardGameActions.payBlood(target, stolen);
                                StandardGameActions.gainBloodCapped(hannibal, stolen);
                            }
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View hannibal = av.subject().orElse(null);
                            if (hannibal == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !hannibal.controllerId().equals(
                                            v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(av.game(), v))
                                    .filter(v -> CardRequirements.hasSect(Sect.SABBAT).test(av.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(actionId),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && !subject.controllerId().equals(
                                                v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && CardRequirements.isVampire().test(game, v)
                                        && CardRequirements.hasSect(Sect.SABBAT).test(game, v))));
    }

/**
     * Builds the unlock-phase uncontrolled-peek ability of {@code Harrod} ({@code 200573}): during
     * controller's unlock phase, look at a card in prey's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder harrodPeekPreyUncontrolled() {
        String actionId = "200573:peek_prey_uncontrolled";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Harrod: Look at a Card in Prey's Uncontrolled Region")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> {
                            View harrod = av.provider().orElse(null);
                            if (harrod == null) {
                                return List.of();
                            }
                            return findPreyUncontrolledCards(av.game(), harrod.controllerId());
                        })
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && Objects.equals(subject.id(), game.view().activePlayerId())
                        && !findPreyUncontrolledCards(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(harrod -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || !game.hasView(targetId)
                            || !findPreyUncontrolledCards(game, harrod.controllerId()).contains(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    harrod.set(HARROD_LAST_PEEKED, target.id());
                    target.set(Attributes.PRIVATE_PEEK_VIEWER, harrod.controllerId());
                    harrod.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the discard-phase Edge-burning ability of {@code Hartmut Stover} ({@code 200575}):
     * during your discard phase, burn The Edge to gain 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder hartmutDiscardEdgeForPool() {
        return GameActionDefinitionBuilder.create("200575:discard_edge_pool")
                .name("Hartmut Stover: Burn The Edge During Discard Phase to Gain 1 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                        && game.view().phase() == Phase.DISCARD)
                .evaluate((game, av) -> av.provider().ifPresent(hartmut -> {
                    PlayerView ctrl = game.view().player(hartmut.controllerId());
                    if (ctrl != null && ctrl.id().equals(
                            game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                }));
    }

/**
     * Builds the torpor trigger of {@code Hasina Kesi} ({@code 200577}): burn 1 pool each time
     * Hasina enters torpor.
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition hasinaEnterTorporTrigger() {
        return TriggerDefinitionBuilder.create("200577:torpor_burn")
                .onMinionEnterTorpor()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(hasina -> {
                    PlayerView ctrl = game.view().player(hasina.controllerId());
                    if (ctrl != null) {
                        StandardGameActions.payPool(game, ctrl, 1);
                    }
                }))
                .build();
    }

/**
     * Builds the unlock-phase ability of {@code Heather Florent} ({@code 200579}): instead of
     * gaining 1 pool from The Edge during unlock phase, put 1 blood on Heather (usable in torpor).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder heatherEdgeBloodAbility() {
        return GameActionDefinitionBuilder.create("200579:edge_blood")
                .name("Heather Florent: Move Edge Pool to Heather as Blood")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && controlsEdge().test(game, subject)
                        && !game.view().isEdgeUnlockUsed())
                .evaluate((game, av) -> av.provider().ifPresent(heather -> {
                    if (!game.view().hasEdge(heather.controllerId()) || game.view().isEdgeUnlockUsed()) {
                        return;
                    }
                    game.view().set(Attributes.EDGE_UNLOCK_USED, true);
                    StandardGameActions.gainBloodCapped(heather, 1);
                }));
    }

/**
     * Builds the post-bleed mill ability of {@code Hecate} ({@code 200580}): burn the top card of
     * the target Methuselah's library after Hecate bleeds successfully.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder hecateBurnTopLibrary() {
        String actionId = "200580:burn_top_library";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Hecate: Burn Top Card of Bled Methuselah's Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || game == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MINION
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentAction().isPresent()
                            || game.view().currentCombat().isPresent()
                            || game.view().currentReferendum().isPresent()) {
                        return false;
                    }
                    UUID targetPid = provider.optionalId(HECATE_BLEED_TARGET).orElse(null);
                    if (targetPid == null) {
                        return false;
                    }
                    PlayerView target = game.view().player(targetPid);
                    return target != null && !target.isOusted() && !target.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(hecate -> {
                    UUID targetPid = hecate.optionalId(HECATE_BLEED_TARGET).orElse(null);
                    hecate.set(HECATE_BLEED_TARGET, (UUID) null);
                    if (targetPid != null) {
                        PlayerView target = game.view().player(targetPid);
                        if (target != null && !target.isOusted() && !target.library().isEmpty()) {
                            CardView top = target.library().getFirst();
                            top.set(Attributes.INDEX, target.ashHeap().size());
                            top.moveTo(Region.ASH_HEAP);
                            target.reconcile();
                        }
                    }
                }));
    }

/**
     * Builds the zero-blood reaction cost modifier of {@code Helena (ADV)} ({@code 200587}): pays
     * no blood costs for reaction cards requiring Auspex {@code [aus]} or Dominate {@code [dom]}.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier helenaAdvFreeAusDomReactions() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return evaluate(null, context);
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                return evaluate(source, context);
            }

            private CostDelta evaluate(View source, CostContext context) {
                if (context == null || context.card() == null || context.payingMinion() == null
                        || context.actionType() != GameActionType.REACTION) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !source.id().equals(context.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (context.payingMinion().isContested()
                        || context.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !"200587".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                Card card = context.card();
                boolean hasAus = card.get(Disciplines.AUSPEX) != null && !card.get(Disciplines.AUSPEX).isBlank();
                boolean hasDom = card.get(Disciplines.DOMINATE) != null && !card.get(Disciplines.DOMINATE).isBlank();
                if (!hasAus && !hasDom) {
                    return CostDelta.ZERO;
                }
                if (context.game() != null && context.game().view().currentGameAction().isPresent()) {
                    List<String> reqDiscs = context.game().view().currentGameAction().get()
                            .definition().requiredDisciplines();
                    if (!reqDiscs.isEmpty() && reqDiscs.stream().noneMatch(d ->
                            Disciplines.AUSPEX.equalsIgnoreCase(d) || "aus".equalsIgnoreCase(d)
                                    || Disciplines.DOMINATE.equalsIgnoreCase(d) || "dom".equalsIgnoreCase(d))) {
                        return CostDelta.ZERO;
                    }
                }
                int totalBlood = context.baseBloodCost() + context.variableBloodCost();
                if (totalBlood > 0) {
                    return CostDelta.blood(-totalBlood);
                }
                return CostDelta.ZERO;
            }
        };
    }

/**
     * Builds a {@code [MERGED]} +1 discipline level {@link AttributeEffect} for {@code Helena
     * (ADV)} ({@code 200587}) on {@code disciplineKey} ({@code NONE -> INFERIOR -> SUPERIOR}).
     *
     * @param disciplineKey full discipline key from {@link Disciplines}
     * @param description   human-readable effect description
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect helenaAdvMergedDisciplinePlusOne(String disciplineKey, String description) {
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
                DisciplineLevel currentLevel = cur == null || cur.isBlank()
                        ? DisciplineLevel.NONE
                        : DisciplineLevel.valueOf(cur);
                DisciplineLevel upgraded = switch (currentLevel) {
                    case NONE -> DisciplineLevel.INFERIOR;
                    case INFERIOR, SUPERIOR -> DisciplineLevel.SUPERIOR;
                };
                return (value != null ? value : Value.of(currentLevel.toString()))
                        .alter(upgraded.toString(), description);
            }
        };
    }

/**
     * Builds the wake ability of {@code Helena} ({@code 200586}): if locked and ready, burn 1 blood
     * to attempt to block and/or play reaction cards requiring Auspex {@code [aus]} as if unlocked
     * for the remainder of the action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder helenaWakeForAus() {
        return GameActionDefinitionBuilder.create("200586:wake_aus")
                .name("Helena: Burn 1 Blood to Block / Play [aus] Reactions as if Unlocked")
                .reaction(ActionEffectDefinition.reaction()
                        .wakeReactionDisciplines(Disciplines.AUSPEX)
                        .onAttach((game, action, eff) -> eff.subject().ifPresent(helena -> {
                            if (helena.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(helena, 1);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isLocked(),
                        canPayBlood(1),
                        not(isAwakeForCurrentAction()),
                        not(inReferendumState(ReferendumState.POST_REFERENDUM))));
    }

/**
     * Builds the post-action combat-card recovery ability of {@code Henry Taylor} ({@code 200590}):
     * after resolution of an action, move a combat card Henry played during that action from
     * controller's ash heap to the top of controller's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder henryRecoverCombatCard() {
        return GameActionDefinitionBuilder.create("200590:recover_combat_card")
                .name("Henry Taylor: Move a Combat Card Played During the Action from Ash Heap to Top of Library")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.provider()
                                .map(h -> CryptCardHelpers.findRecoverableCardsInAshHeap(av.game(), h, HENRY_COMBAT_CARDS))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MINION
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentCombat().isEmpty()
                        && game.view().currentAction().isEmpty()
                        && !CryptCardHelpers.findRecoverableCardsInAshHeap(game, provider, HENRY_COMBAT_CARDS).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(henry -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .filter(id -> CryptCardHelpers.findRecoverableCardsInAshHeap(game, henry, HENRY_COMBAT_CARDS)
                                .contains(id))
                        .map(game::getView)
                        .ifPresent(card -> {
                            PlayerView ctrl = game.view().player(henry.controllerId());
                            if (ctrl == null
                                    || !Objects.equals(ctrl.id(), card.ownerId())
                                    || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            for (CardView libCard : ctrl.library()) {
                                libCard.set(Attributes.INDEX, libCard.optionalInteger(Attributes.INDEX, 0) + 1);
                            }
                            card.set(Attributes.INDEX, 0);
                            card.moveTo(Region.LIBRARY);
                            henry.set(HENRY_COMBAT_CARDS, (String) null);
                            ctrl.reconcile();
                        })));
    }

private static TriggerDefinitionBuilder henryTaylorCombatCardTrigger() {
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
                            CryptCardHelpers.appendCardId(
                                    henry, HENRY_COMBAT_CARDS, playedCardEntityId);
                        }));
    }

/**
     * Builds the bleed-boost ability of {@code Hillanvale} ({@code 200598}): during her bleed
     * action, burn 1 blood and discard a card requiring Melpominee for +1 bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder hillanvaleDiscardMelForBleed() {
        String actionId = "200598:discard_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Hillanvale: Burn 1 Blood and Discard [mel] Card for +1 Bleed")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(h -> av.game().view()
                                .player(h.controllerId()).hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> card.get(Disciplines.MELPOMINEE) != null
                                                && !card.get(Disciplines.MELPOMINEE).isBlank())
                                        .orElse(false))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentCombat().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .filter(a -> provider.id().equals(a.actingMinionId()))
                                .filter(a -> a.outcome().isEmpty())
                                .filter(a -> a.state() != ActionState.RESOLVED
                                        && a.state() != ActionState.RESOLVING
                                        && a.state() != ActionState.IN_COMBAT
                                        && a.state() != ActionState.POST_BLOCK
                                        && a.state() != ActionState.POST_ACTION)
                                .filter(a -> a.impulsePlayerId().filter(subject.id()::equals).isPresent())
                                .filter(a -> !a.id().toString().equals(
                                        provider.optionalString("usedAction:" + actionId).orElse(null)))
                                .isPresent()
                        && game.view().player(subject.id()).hand().stream()
                                .anyMatch(c -> c.optionalCard()
                                        .map(card -> card.get(Disciplines.MELPOMINEE) != null
                                                && !card.get(Disciplines.MELPOMINEE).isBlank())
                                        .orElse(false)))
                .evaluate((game, av) -> av.provider().ifPresent(h -> {
                    PlayerView ctrl = game.view().player(h.controllerId());
                    View card = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                    && Objects.equals(c.controllerId(), h.controllerId())
                                    && c.optionalCard()
                                            .map(cd -> cd.get(Disciplines.MELPOMINEE) != null
                                                    && !cd.get(Disciplines.MELPOMINEE).isBlank())
                                            .orElse(false))
                            .orElse(null);
                    if (card == null || ctrl == null || h.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    card.set(Attributes.INDEX, ctrl.ashHeap().size());
                    card.moveTo(Region.ASH_HEAP);
                    ctrl.reconcile();
                    StandardGameActions.payBlood(h, 1);
                    ActionView action = game.view().mandatoryCurrentAction();
                    action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    h.set("usedAction:" + actionId, action.id().toString());
                }));
    }

/**
     * Builds the passive blood-cost surcharge of {@code Hiram "Hide" DeVries} ({@code 200599}):
     * while Hiram is ready, actions to burn a location you control cost 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier hiramBurnLocationCostModifier() {
        return context -> {
            if (context == null || context.game() == null || context.actionType() != GameActionType.ACTION) {
                return CostModifier.CostDelta.ZERO;
            }
            Game game = context.game();
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null || !action.isDirected()) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean explicitBurnLocation = action.definition().burnsLocation();
            View targetLocation = action.targetCard().orElse(null);
            if (targetLocation == null && explicitBurnLocation) {
                targetLocation = action.sourceCard().orElse(null);
            }
            if (targetLocation == null || !CardRequirements.isLocationPermanent().test(game, targetLocation)) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!explicitBurnLocation) {
                String actionCardId = action.optionalCardId().orElse(null);
                if (actionCardId != null
                        && (NON_BURN_LOCATION_ACTION_IDS.contains(actionCardId) || "101280".equals(actionCardId))) {
                    return CostModifier.CostDelta.ZERO;
                }
                String defId = action.actionDefinitionId();
                if (defId != null && (defId.toLowerCase(Locale.ROOT).contains("steal")
                        || defId.toLowerCase(Locale.ROOT).contains("take_control"))) {
                    return CostModifier.CostDelta.ZERO;
                }
            }
            UUID locController = targetLocation.optionalId(Attributes.CONTROLLER).orElse(null);
            if (locController == null) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean hiramReady = game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && locController.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && "200599".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            return hiramReady ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the Prince-claiming political action of {@code Horatio Ballard} ({@code 200604}): if
     * Horatio is an untitled Camarilla vampire, call a referendum to become Prince of Chicago as a
     * +1 stealth political action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder horatioBecomePrinceOfChicago() {
        String actionId = "200604:become_prince_chicago";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Horatio Ballard: Call Referendum to Become Prince of Chicago (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .political()
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().markUsedThisTurn(actionId))
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .political(ReferendumDefinition.builder("200604:ref")
                        .resolvePassed((game, ref) -> ref.callingMinionId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> v.isInPlay()
                                        && !v.isContested()
                                        && CardRequirements.hasSect(Sect.CAMARILLA).test(game, v))
                                .ifPresent(horatio -> {
                                    horatio.set(Attributes.TITLE, Title.PRINCE);
                                    horatio.set(Attributes.CITY, "Chicago");
                                    game.checkTitleContest(horatio);
                                })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(actionId),
                        CardRequirements.hasSect(Sect.CAMARILLA),
                        CardRequirements.isNonTitled()));
    }

/**
     * Builds the innate combat effect of {@code Howler} ({@code 200607}): 1 optional maneuver each
     * combat, and she cannot use weapons.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder howlerCombatEffect() {
        return CombatEffectDefinition.builder("200607:combat")
                .duration(CombatEffectDuration.COMBAT)
                .selfWeaponsForbidden(true)
                .maneuverGrant(ManeuverGrant.builder("200607:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build())
                .forbidsStrike((game, combat, effectView, striker, candidate) -> {
                    if (striker != null
                            && effectView.subjectId().map(striker.id()::equals).orElse(false)
                            && candidate != null
                            && candidate.kind() == StrikeKind.WEAPON_STRIKE) {
                        return Optional.of("Howler cannot use weapons");
                    }
                    return Optional.empty();
                });
    }

/**
     * Builds the master-phase extra-master-action ability of {@code Huitzilopochtli}
     * ({@code 200611}): if ready during controller's master phase, burn 1 pool to gain {@code +1}
     * master phase action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder huitzilopochtliBurnPoolMasterAction() {
        String actionId = "200611:burn_pool_master_action";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Huitzilopochtli: Burn 1 Pool for +1 Master Phase Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || game == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || !Objects.equals(subject.id(), game.view().activePlayerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.pool() >= 1;
                })
                .evaluate((game, av) -> av.provider().ifPresent(huitz -> {
                    PlayerView ctrl = game.view().player(huitz.controllerId());
                    if (ctrl != null && ctrl.pool() >= 1 && !huitz.isUsedThisTurn(actionId)) {
                        huitz.markUsedThisTurn(actionId);
                        StandardGameActions.payPool(game, ctrl, 1);
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() + 1);
                    }
                }));
    }

/**
     * Builds the library-search ability of {@code Husamettin} ({@code 200614}): after Husamettin
     * burns a vampire with a contract on them, search controller's library for a Master: Discipline
     * card and put it on him (shuffling afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder husamettinSearchDiscipline() {
        return GameActionDefinitionBuilder.create("200614:search_discipline")
                .name("Husamettin: Search Library for Master Discipline Card")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(HUSAMETTIN_DISCIPLINE_CARD)
                        .description("Choose a Master: Discipline card from your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.provider()
                                .map(h -> findEligibleLibraryDisciplineCards(av.game(), h))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, 0) > 0
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !findEligibleLibraryDisciplineCards(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(husamettin -> {
                    if (husamettin.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || husamettin.isContested()) {
                        return;
                    }
                    int remaining = husamettin.optionalInteger(HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, 0);
                    if (remaining <= 0) {
                        return;
                    }
                    View chosen = av.optionalId(HUSAMETTIN_DISCIPLINE_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    PlayerView ctrl = game.view().player(husamettin.controllerId());
                    if (chosen == null || ctrl == null
                            || chosen.optionalEnum(Attributes.REGION, Region.class, null) != Region.LIBRARY
                            || !Objects.equals(ctrl.id(), chosen.ownerId())) {
                        return;
                    }
                    String granted = chosen.optionalCard()
                            .map(c -> c.get(Card.DISCIPLINE_GRANTED))
                            .orElse(null);
                    if (granted != null && !granted.isBlank()) {
                        if (!StandardGameActions.applyDisciplineMaster(game, husamettin, chosen, granted)) {
                            return;
                        }
                    } else {
                        chosen.moveTo(Region.IN_PLAY);
                        husamettin.attachView(chosen);
                    }
                    game.checkContest(chosen);
                    int next = remaining - 1;
                    husamettin.set(HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, next > 0 ? String.valueOf(next) : null);
                    shuffleLibrary(ctrl);
                    husamettin.reconcile();
                    ctrl.reconcile();
                }));
    }

/**
     * Builds the post-combat unlock ability of {@code Ian Carfax} ({@code 201697}): once each turn
     * after a combat involving Ian ends, he can unlock if the opposing minion is not ready.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ianCarfaxPostCombatUnlock() {
        String actionId = "201697:post_combat_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ian Carfax: Unlock After Combat (Opposing Minion Not Ready)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentCombat().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(IAN_CARFAX_UNLOCK_READY, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(ian -> {
                    if (!ian.optionalBoolean(Attributes.LOCKED, false)
                            || !ian.optionalBoolean(IAN_CARFAX_UNLOCK_READY, false)
                            || ian.isUsedThisTurn(actionId)) {
                        return;
                    }
                    ian.set(Attributes.LOCKED, false);
                    ian.set(IAN_CARFAX_UNLOCK_READY, (String) null);
                    ian.markUsedThisTurn(actionId);
                }));
    }

private static TriggerDefinitionBuilder ianCarfaxUnlockTrigger() {
        return CryptCardHelpers.readyOpponentNotReadyFlagTrigger(
                "201697", "Ian Carfax", IAN_CARFAX_UNLOCK_READY, true, true);
    }

/**
     * Builds the discard-phase self-unlock ability of {@code Idalia, Prophet of Guadalajara}
     * ({@code 200620}): if Idalia performed a successful equip action this turn, she may unlock
     * during controller's next discard phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder idaliaDiscardUnlock() {
        return GameActionDefinitionBuilder.create("200620:discard_unlock")
                .name("Idalia: Unlock in Discard Phase After Successful Equip Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(IDALIA_DISCARD_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && Objects.equals(subject.id(), game.view().activePlayerId()))
                .evaluate((game, av) -> av.provider().ifPresent(idalia -> {
                    idalia.set(Attributes.LOCKED, false);
                    idalia.set(IDALIA_DISCARD_UNLOCK_READY, (String) null);
                }));
    }

private static TriggerDefinitionBuilder idaliaEquipUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200620:equip_discard_unlock")
                .name("Idalia: Arm Discard-Phase Unlock After Successful Equip Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(idalia -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !idalia.id().equals(action.actingMinionId())) {
                                return;
                            }
                            boolean isEquipAction = action.actionKind() == ActionKind.EQUIP
                                    || action.sourceCard().flatMap(View::optionalCard)
                                            .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                            .orElse(false);
                            if (isEquipAction) {
                                idalia.set(IDALIA_DISCARD_UNLOCK_READY, true);
                            }
                        }));
    }

/**
     * Builds the enter-combat directed action of {@code Ignazio Giovanni} ({@code 200624}): enter
     * combat with a vampire of capacity 6 or less controlled by your predator or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ignazioEnterCombatAction() {
        String actionId = "200624:enter_combat_cap6";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ignazio Giovanni: Enter Combat with Predator/Prey Vampire (Cap <= 6)")
                .action(ActionDefinition.builder(actionId)
                        .enterCombat()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            actor.markUsedThisTurn(actionId);
                            UUID targetId = action.targetMinionId().orElse(null);
                            if (targetId == null || !findPredatorOrPreyCap6Vampires(game, actor).contains(targetId)) {
                                return;
                            }
                            StandardGameActions.resolveEnterCombatAction(game, action);
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(ig -> findPredatorOrPreyCap6Vampires(av.game(), ig))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && !findPredatorOrPreyCap6Vampires(game, actor).isEmpty()));
    }

/**
     * Builds the hunt stealth penalty of {@code Igo the Hungry} ({@code 200625}): does not get
     * the usual +1 stealth on the standard hunt action.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect igoNoHuntStealthEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STEALTH;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested()) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null
                        || !StandardGameActions.HUNT.equals(action.actionDefinitionId())
                        || !host.id().equals(action.actingMinionId())) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur - 1), "-1 hunt stealth (Igo the Hungry)");
            }
        };
    }

/**
     * Builds the {@code +1} stealth directed hand/ash-heap exchange action of {@code Imogen}
     * ({@code 200631}): exchange 1 random card from prey's or predator's hand with 1 library card
     * from that Methuselah's ash heap.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder imogenExchangeHandAshAction() {
        String actionId = "200631:exchange_hand_ash";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Imogen: Exchange Prey's or Predator's Hand Card with Ash Heap Library Card (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View imogen = action.actingMinion();
                            imogen.markUsedThisTurn(actionId);
                            UUID targetPlayerId = action.targetPlayerId().orElse(null);
                            UUID ashCardId = action.optionalId(IMOGEN_ASH_CARD).orElse(null);
                            if (targetPlayerId == null || ashCardId == null || !game.hasView(ashCardId)) {
                                return;
                            }
                            View ashCard = game.getView(ashCardId);
                            if (ashCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                                    || !Objects.equals(targetPlayerId, ashCard.ownerId())
                                    || ashCard.optionalCard().map(Card::isCrypt).orElse(true)) {
                                return;
                            }
                            PlayerView targetPlayer = game.view().player(targetPlayerId);
                            if (targetPlayer == null || targetPlayer.isOusted() || targetPlayer.hand().isEmpty()) {
                                return;
                            }
                            List<CardView> hand = targetPlayer.hand();
                            CardView handCard = imogen.optionalId(IMOGEN_FORCED_HAND_CARD)
                                    .flatMap(fid -> hand.stream().filter(c -> fid.equals(c.id())).findFirst())
                                    .orElseGet(() -> hand.get(ThreadLocalRandom.current().nextInt(hand.size())));
                            imogen.set(IMOGEN_FORCED_HAND_CARD, (UUID) null);
                            handCard.set(Attributes.INDEX, targetPlayer.ashHeap().size());
                            handCard.moveTo(Region.ASH_HEAP);
                            ashCard.set(Attributes.INDEX, targetPlayer.hand().size());
                            ashCard.moveTo(Region.HAND);
                            targetPlayer.reconcile();
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose your predator or prey")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> {
                            View imogen = av.subject().orElse(null);
                            if (imogen == null) {
                                return List.of();
                            }
                            return findImogenEligibleNeighbors(av.game(), imogen.controllerId());
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(IMOGEN_ASH_CARD)
                        .description("Choose a library card from that Methuselah's ash heap to return to their hand")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> {
                            UUID targetPid = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            if (targetPid != null) {
                                PlayerView tp = av.game().view().player(targetPid);
                                return tp == null ? List.of() : findLibraryCardsInAshHeap(tp);
                            }
                            View imogen = av.subject().orElse(null);
                            if (imogen == null) {
                                return List.of();
                            }
                            List<UUID> all = new ArrayList<>();
                            for (UUID neighborId : findImogenEligibleNeighbors(av.game(), imogen.controllerId())) {
                                PlayerView np = av.game().view().player(neighborId);
                                if (np != null) {
                                    all.addAll(findLibraryCardsInAshHeap(np));
                                }
                            }
                            return all;
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isUsedThisTurn(actionId)
                                && !findImogenEligibleNeighbors(game, subject.controllerId()).isEmpty()));
    }

private static ActionModifier interceptOnNonActionKind(ActionKind excludedKind, int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id()) && action.definition().actionKind() != excludedKind
                        ? delta
                        : 0;
            }
        };
    }

private static ActionModifier interceptVsNonIndependentNonAnarch(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && !CardRequirements.hasSect(Sect.INDEPENDENT).test(game, actor)
                        && !CardRequirements.hasSect(Sect.ANARCH).test(game, actor)
                        ? delta
                        : 0;
            }
        };
    }

/**
     * Builds the unlock-phase lock ability of {@code Intisar} ({@code 200637}): if ready and
     * controller holds The Edge during controller's unlock phase, give another Methuselah 1 pool
     * to lock a minion they control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder intisarUnlockPayLock() {
        String actionId = "200637:unlock_pay_lock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Intisar: Give 1 Pool to Lock Another Methuselah's Minion")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View intisar = av.provider().orElse(null);
                            if (intisar == null) {
                                return List.of();
                            }
                            UUID ctrlId = intisar.controllerId();
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                    .filter(v -> CardRequirements.isMinion().test(av.game(), v))
                                    .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null || game == null
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK
                            || !Objects.equals(subject.id(), game.view().activePlayerId())
                            || !provider.controllerId().equals(
                                    game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    if (ctrl == null || ctrl.pool() < 1) {
                        return false;
                    }
                    UUID ctrlId = provider.controllerId();
                    return game.views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested()
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && CardRequirements.isMinion().test(game, v)
                                    && !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(intisar -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    PlayerView ctrl = game.view().player(intisar.controllerId());
                    if (targetId == null || !game.hasView(targetId) || ctrl == null || ctrl.pool() < 1
                            || intisar.isUsedThisTurn(actionId)
                            || intisar.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || intisar.isContested()
                            || !game.view().hasEdge(ctrl.id())) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || target.isContested()
                            || target.optionalBoolean(Attributes.LOCKED, false)
                            || !CardRequirements.isMinion().test(game, target)
                            || Objects.equals(ctrl.id(), target.controllerId())) {
                        return;
                    }
                    intisar.markUsedThisTurn(actionId);
                    PlayerView targetCtrl = game.view().player(target.controllerId());
                    StandardGameActions.payPool(game, ctrl, 1);
                    if (targetCtrl != null && !targetCtrl.isOusted()) {
                        targetCtrl.set(Attributes.POOL, targetCtrl.pool() + 1);
                    }
                    target.set(Attributes.LOCKED, true);
                }));
    }

/**
     * Builds the extra-draw ability of {@code Ira Rivers} ({@code 200639}): after Ira plays a card
     * requiring Auspex {@code [aus]}, draw 1 additional card from your library and discard down to
     * hand size.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder iraAusExtraDraw() {
        return GameActionDefinitionBuilder.create("200639:aus_extra_draw")
                .name("Ira Rivers: Draw 1 Additional Card and Discard Down to Hand Size")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || game == null
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    int pending = provider.optionalInteger(Attributes.IRA_EXTRA_DRAW_COUNT, 0);
                    if (pending <= 0 && !provider.optionalBoolean(IRA_EXTRA_DRAW_READY, false)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(ira -> {
                    int pending = ira.optionalInteger(Attributes.IRA_EXTRA_DRAW_COUNT, 0);
                    if (pending > 1) {
                        ira.set(Attributes.IRA_EXTRA_DRAW_COUNT, pending - 1);
                    } else {
                        ira.set(Attributes.IRA_EXTRA_DRAW_COUNT, (String) null);
                        ira.set(IRA_EXTRA_DRAW_READY, (String) null);
                    }
                    PlayerView ctrl = game.view().player(ira.controllerId());
                    if (ctrl == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                    GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                }));
    }

private static TriggerDefinitionBuilder iraRiversAuspexExtraDrawTrigger() {
        return TriggerDefinitionBuilder.create("200639:auspex_extra_draw")
                .name("Ira Rivers: Arm Extra Draw When Playing [aus] Card")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(ira -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            if (playedCard == null
                                    || playedCard.get(Disciplines.AUSPEX) == null
                                    || playedCard.get(Disciplines.AUSPEX).isBlank()
                                    || context.playingMinionId().filter(ira.id()::equals).isEmpty()) {
                                return;
                            }
                            if (game.view().currentGameAction().isPresent()) {
                                List<String> reqDiscs = game.view().currentGameAction().get()
                                        .definition().requiredDisciplines();
                                if (!reqDiscs.isEmpty() && reqDiscs.stream().noneMatch(d ->
                                        Disciplines.AUSPEX.equalsIgnoreCase(d) || "aus".equalsIgnoreCase(d))) {
                                    return;
                                }
                            }
                            int count = ira.optionalInteger(Attributes.IRA_EXTRA_DRAW_COUNT, 0) + 1;
                            ira.set(Attributes.IRA_EXTRA_DRAW_COUNT, count);
                            ira.set(IRA_EXTRA_DRAW_READY, true);
                        }));
    }

private static TriggerDefinitionBuilder irisBlockedRevealHandTrigger() {
        return TriggerDefinitionBuilder.create("200641:blocked_reveal_hand")
                .name("Iris Bennett: Older Vampire Blocking Reveals Controller's Hand")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(iris -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (action == null || blocker == null
                                    || action.optionalId(IRIS_HAND_REVEALED_TO).isPresent()
                                    || !iris.id().equals(action.actingMinionId())
                                    || !CardRequirements.isVampire().test(game, blocker)
                                    || blocker.integerValue(Attributes.CAPACITY, 0).value()
                                            <= iris.integerValue(Attributes.CAPACITY, 0).value()) {
                                return;
                            }
                            UUID blockerCtrl = blocker.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (blockerCtrl != null) {
                                action.set(IRIS_HAND_REVEALED_TO, blockerCtrl);
                                iris.set(Attributes.PRIVATE_PEEK_VIEWER, blockerCtrl);
                                iris.set(Attributes.PRIVATE_PEEK_HAND_TARGET, iris.controllerId());
                            }
                        }));
    }

private static boolean isOpposingNonMortalAlly(Game game, CombatView combat, UUID strikerId) {
        if (combat == null) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(strikerId);
        if (oppId == null || !game.hasView(oppId)) {
            return false;
        }
        View opp = game.getView(oppId);
        if (!CardRequirements.isAlly().test(game, opp)) {
            return false;
        }
        String subtype = opp.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse("");
        return subtype == null || !subtype.toLowerCase(Locale.ROOT).contains("mortal");
    }

/**
     * Builds the equipment-cost discount {@link CostModifier} of {@code Ivan Krenyenko (ADV)}
     * ({@code 200649}): equipment costs Ivan 2 fewer blood or pool to equip.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier ivanAdvEquipmentDiscount() {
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
                if (source != null) {
                    if (source.isContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isContested()
                        || ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !"200649".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                if (ctx.actionType() != GameActionType.ACTION) {
                    return CostDelta.ZERO;
                }
                if (!"Equipment".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                    return CostDelta.ZERO;
                }
                int totalBlood = ctx.baseBloodCost() + ctx.variableBloodCost();
                int totalPool = ctx.basePoolCost() + ctx.variablePoolCost();
                int bloodDiscount = Math.min(2, totalBlood);
                int remaining = 2 - bloodDiscount;
                int poolDiscount = Math.min(remaining, totalPool);
                return new CostDelta(-bloodDiscount, -poolDiscount);
            }
        };
    }

/**
     * Builds the {@code [MERGED]} {@code +1} strength {@link AttributeEffect} of
     * {@code Ivan Krenyenko (ADV)} ({@code 200649}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect ivanAdvMergedStrength() {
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
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                int base = 1;
                if (value != null && value.value() != null && !value.value().isBlank()) {
                    try {
                        base = Integer.parseInt(value.value().trim());
                    } catch (NumberFormatException ignored) {
                        base = 1;
                    }
                }
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Ivan Krenyenko (ADV) [MERGED: +1 strength]");
            }
        };
    }

/**
     * Builds the unlock-phase library search ability of {@code Ivan Krenyenko} ({@code 200648}):
     * search library for a non-location equipment card, reveal it, move it to hand, and shuffle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ivanUnlockSearchEquipment() {
        String actionId = "200648:unlock_search_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ivan Krenyenko: Search Library for a Non-Location Equipment Card")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> {
                            View ivan = av.provider().orElse(null);
                            if (ivan == null) {
                                return List.of();
                            }
                            PlayerView ctrl = av.game().view().player(ivan.controllerId());
                            return ctrl == null ? List.of() : findNonLocationEquipmentInLibrary(ctrl);
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null || game == null
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK
                            || !Objects.equals(subject.id(), game.view().activePlayerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !findNonLocationEquipmentInLibrary(ctrl).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(ivan -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    PlayerView ctrl = game.view().player(ivan.controllerId());
                    if (cardId == null || !game.hasView(cardId) || ctrl == null || ivan.isUsedThisTurn(actionId)) {
                        return;
                    }
                    View equip = game.getView(cardId);
                    if (equip.optionalEnum(Attributes.REGION, Region.class, null) != Region.LIBRARY
                            || !Objects.equals(ctrl.id(), equip.ownerId())) {
                        return;
                    }
                    equip.set(Attributes.INDEX, ctrl.hand().size());
                    equip.moveTo(Region.HAND);
                    ivan.markUsedThisTurn(actionId);
                    shuffleLibrary(ctrl);
                }));
    }

/**
     * Builds the weapon cost discount {@link CostModifier} of {@code Izhim abd Azrael}
     * ({@code 200650}): weapons cost Izhim 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier izhimWeaponDiscount() {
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
                if (source != null) {
                    if (source.isContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isContested()
                        || ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !"200650".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                if (ctx.card().weaponDefinition().isEmpty()) {
                    return CostDelta.ZERO;
                }
                if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                    return CostDelta.blood(-1);
                }
                if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                    return CostDelta.pool(-1);
                }
                return CostDelta.ZERO;
            }
        };
    }

    private static CombatModifier mergedImmuneToDemonDamage() {
        return new CombatModifier() {
            private boolean isDemonView(View v) {
                return v != null && v.optionalCard().map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    if (sub != null && sub.toLowerCase(Locale.ROOT).contains("demon")) {
                        return true;
                    }
                    String name = c.name();
                    return name != null && name.toLowerCase(Locale.ROOT).contains("demon");
                }).orElse(false);
            }

            @Override
            public boolean isImmuneToDamage(
                    Game game, CombatView combat, View source, DamagePacket packet, View target) {
                if (!source.id().equals(target.id())
                        || !target.optionalBoolean(Attributes.MERGED, false)) {
                    return false;
                }
                UUID dmgSrcId = packet.sourceEntityId();
                return dmgSrcId != null && game.hasView(dmgSrcId) && isDemonView(game.getView(dmgSrcId));
            }

            @Override
            public boolean isImmuneToSourceDamage(Game game, View source, View target, View damageSource) {
                return source.id().equals(target.id())
                        && target.optionalBoolean(Attributes.MERGED, false)
                        && isDemonView(damageSource);
            }
        };
    }

    private static ActionModifier halimMummyStealthModifier() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (source == null || actingMinion == null || source.isContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !Objects.equals(source.controllerId(), actingMinion.controllerId())) {
                    return 0;
                }
                return CryptCardHelpers.isSubtype(actingMinion, "Mummy") ? 1 : 0;
            }
        };
    }

    private static ActionModifier hazimelAnnouncementBloodCostModifier() {
        return new ActionModifier() {
            @Override
            public int announcementBloodCost(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (source == null || action == null || actingMinion == null
                        || source.isContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !action.optionalBoolean(Attributes.DIRECTED, false)) {
                    return 0;
                }
                if (!CardRequirements.isVampire().test(game, actingMinion)
                        || CardRequirements.hasClan("Ravnos").test(game, actingMinion)) {
                    return 0;
                }
                boolean targetsHazimel = action.targetMinionId().map(source.id()::equals).orElse(false);
                boolean targetsAttachedOnHazimel = action.targetCard()
                        .flatMap(View::attachedToId)
                        .map(source.id()::equals)
                        .orElse(false);
                return (targetsHazimel || targetsAttachedOnHazimel) ? 2 : 0;
            }
        };
    }

    private static CombatEffectDefinition.Builder helenFairchildNoEquipmentCombatEffect() {
        return CombatEffectDefinition.builder("200585:no_equipment")
                .duration(CombatEffectDuration.COMBAT)
                .equipmentForbidden(true)
                .forbidsStrike((game, combat, effectView, striker, candidate) -> {
                    if (striker == null
                            || !effectView.subjectId().map(striker.id()::equals).orElse(false)
                            || candidate == null) {
                        return Optional.empty();
                    }
                    String strikeId = candidate.strikeDefinitionId();
                    boolean stealsEquipment = strikeId != null
                            && strikeId.toLowerCase(Locale.ROOT).contains("steal")
                            && strikeId.toLowerCase(Locale.ROOT).contains("equip");
                    return stealsEquipment
                            ? Optional.of("Helen Fairchild cannot steal equipment")
                            : Optional.empty();
                });
    }

    private static TriggerDefinitionBuilder herbertEquipDrawTrigger() {
        return TriggerDefinitionBuilder.create("200591:equip_draw_trigger")
                .name("Herbert Westin: Arm Draw After Successful Equip")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(herbert -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action == null
                                    || !CryptCardHelpers.isSuccessful(context)
                                    || !herbert.id().equals(action.actingMinionId())) {
                                return;
                            }
                            boolean isEquip = action.actionKind() == ActionKind.EQUIP
                                    || action.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .flatMap(View::optionalCard)
                                            .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                            .orElse(false);
                            if (isEquip) {
                                herbert.set(Attributes.HERBERT_EQUIP_DRAW_READY, true);
                            }
                        }));
    }

    private static GameActionDefinitionBuilder herbertDrawAfterEquipAction() {
        return GameActionDefinitionBuilder.create("200591:draw_after_equip")
                .name("Herbert Westin: Draw 1 Card After Equip (Discard Down)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.HERBERT_EQUIP_DRAW_READY, false)
                        && subject instanceof PlayerView p
                        && p.id().equals(provider.controllerId())
                        && !p.library().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentCombat().isEmpty()
                        && game.view().currentAction().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(herbert -> {
                    if (!herbert.optionalBoolean(Attributes.HERBERT_EQUIP_DRAW_READY, false)) {
                        return;
                    }
                    herbert.set(Attributes.HERBERT_EQUIP_DRAW_READY, (String) null);
                    PlayerView ctrl = game.view().player(herbert.controllerId());
                    if (ctrl != null && !ctrl.isOusted() && !ctrl.library().isEmpty()) {
                        ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                        GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                    }
                }));
    }

    private static TriggerDefinitionBuilder hermanaInfluenceEnterPlayTrigger(String cardId, String name) {
        return TriggerDefinitionBuilder.create(cardId + ":influence_blood_tax")
                .name(name + ": Burn 2 Blood or Be Burned on Influence Entry")
                .onCardEnterPlay()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(hermana -> {
                            if (game.view().phase() != Phase.INFLUENCE
                                    || !Objects.equals(hermana.controllerId(),
                                            game.view().activePlayerId())) {
                                return;
                            }
                            int cap = hermana.integerValue(Attributes.CAPACITY, 0).value();
                            int blood = hermana.optionalInteger(Attributes.BLOOD, 0);
                            if (cap > 0 && blood > cap) {
                                blood = cap;
                                hermana.set(Attributes.BLOOD, blood);
                            }
                            if (blood >= 2) {
                                StandardGameActions.payBlood(hermana, 2);
                            } else {
                                game.queue().push(Events.changeMinionRegion(
                                        hermana.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            }
                        }));
    }

    private static ActionModifier heshaG2HuntModifier() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (action == null || source == null || actingMinion == null
                        || source.isContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !source.id().equals(actingMinion.id())) {
                    return 0;
                }
                return action.actionKind() == ActionKind.HUNT ? 1 : 0;
            }

            @Override
            public int huntDelta(Game game, ActionView action, View source, View actingMinion) {
                if (action == null || source == null || actingMinion == null
                        || source.isContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !source.id().equals(actingMinion.id())) {
                    return 0;
                }
                return action.actionKind() == ActionKind.HUNT ? 1 : 0;
            }
        };
    }

    private static GameActionDefinitionBuilder theHordeBoostInfernalBleed() {
        return GameActionDefinitionBuilder.create("200605:boost_infernal_bleed")
                .name("The Horde: Lock to Give Another Acting Infernal Minion +1 Bleed")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (game == null || subject == null
                            || !subject.isInPlay()
                            || subject.isContested()
                            || subject.optionalBoolean(Attributes.LOCKED, false)
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.outcome().isPresent()
                            || action.actingMinionId().equals(subject.id())) {
                        return false;
                    }
                    ActionState st = action.state();
                    boolean preResolution = st == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            || st == ActionState.MODIFY_ACTION
                            || st == ActionState.SELECT_BLOCKERS
                            || st == ActionState.BLOCK_ATTEMPT
                            || st == ActionState.BLOCKS_DECLINED;
                    if (!preResolution) {
                        return false;
                    }
                    if (!Optional.of(subject.controllerId()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    return CardRequirements.isInfernal().test(game, action.actingMinion());
                })
                .evaluate((game, av) -> av.subject().ifPresent(horde -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || horde.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    horde.set(Attributes.LOCKED, true);
                    action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    private static GameActionDefinitionBuilder hukrosUnlockStashCard() {
        String actionId = "200612:stash_card";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Hukros: Move Hand Card Face Down Under Hukros")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(p -> av.game().view().player(p.controllerId()))
                                .map(ctrl -> ctrl.hand().stream().map(CardView::id).toList())
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject instanceof PlayerView p
                        && p.id().equals(provider.controllerId())
                        && Objects.equals(p.id(), game.view().activePlayerId())
                        && !p.hand().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(hukros -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                && Objects.equals(c.controllerId(), hukros.controllerId()))
                        .ifPresent(card -> {
                            hukros.markUsedThisTurn(actionId);
                            card.moveTo(Region.REMOVED);
                            card.set(Attributes.HUKROS_STASHED_CARD, true);
                            hukros.attachView(card);
                            PlayerView ctrl = game.view().player(hukros.controllerId());
                            if (ctrl != null) {
                                ctrl.reconcile();
                                if (ctrl.hand().size() < ctrl.effectiveHandSize() && !ctrl.library().isEmpty()) {
                                    game.queue().push(Events.drawToHandsize(ctrl.id()));
                                }
                            }
                            hukros.reconcile();
                        })));
    }

    private static GameActionDefinitionBuilder hulduPreventOtherMinionDamage() {
        return GameActionDefinitionBuilder.create("201757:prevent_damage")
                .name("Huldu: Burn 1 Blood to Prevent 1 Damage to Another Controlled Minion")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (game == null || subject == null
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.isContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject.optionalBoolean(Attributes.HULDU_COMBAT_PREVENT_USED, false)
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || combat.isCombatant(subject.id())
                            || combat.step() != CombatStep.DAMAGE_RESOLUTION
                            || !Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    return findHulduPreventablePacket(game, combat, subject) != null;
                })
                .evaluate((game, av) -> av.subject().ifPresent(huldu -> {
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || huldu.optionalInteger(Attributes.BLOOD, 0) < 1
                            || huldu.optionalBoolean(Attributes.HULDU_COMBAT_PREVENT_USED, false)) {
                        return;
                    }
                    DamagePacket packet = findHulduPreventablePacket(game, combat, huldu);
                    if (packet == null) {
                        return;
                    }
                    StandardGameActions.payBlood(huldu, 1);
                    huldu.set(Attributes.HULDU_COMBAT_PREVENT_USED, true);
                    combat.applyExternalPrevention(packet.packetId(), 1);
                }));
    }

    private static DamagePacket findHulduPreventablePacket(Game game, CombatView combat, View huldu) {
        UUID ctrlId = huldu.controllerId();
        for (DamagePacket packet : combat.pendingDamagePackets()) {
            if (packet.remaining() <= 0 || packet.unpreventable()) {
                continue;
            }
            UUID targetId = packet.targetMinionId();
            if (targetId != null && !targetId.equals(huldu.id()) && game.hasView(targetId)) {
                View target = game.getView(targetId);
                if (Objects.equals(ctrlId, target.controllerId()) && combat.isCombatant(targetId)) {
                    return packet;
                }
            }
        }
        return null;
    }

    private static GameActionDefinitionBuilder humoBoostGreensleevesStealth() {
        return GameActionDefinitionBuilder.create("200613:boost_greensleeves_stealth")
                .name("Humo: Burn 1 Blood to Give Greensleeves +1 Stealth")
                .use()
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (game == null || subject == null
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.isContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.BLOCK_ATTEMPT
                            || action.blockingMinionId().isEmpty()
                            || action.intercept() < action.stealth()
                            || !Optional.of(subject.controllerId()).equals(action.impulsePlayerId())
                            || action.id().toString().equals(subject.optionalString("usedAction:200613:stealth").orElse(null))) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return actor != null
                            && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !actor.isContested()
                            && Objects.equals(subject.controllerId(), actor.controllerId())
                            && "200536".equals(actor.optionalString(Attributes.CARD_ID).orElse(null));
                })
                .evaluate((game, av) -> av.subject().ifPresent(humo -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || humo.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(humo, 1);
                    humo.set("usedAction:200613:stealth", action.id().toString());
                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    private static GameActionDefinitionBuilder ibnKhaldunDiscardUnlock() {
        String actionId = "200618:discard_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ibn Khaldun: Burn 1 Blood to Unlock")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().phase() == Phase.DISCARD
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && Objects.equals(subject.id(), game.view().activePlayerId()))
                .evaluate((game, av) -> av.provider().ifPresent(ibn -> {
                    if (!ibn.optionalBoolean(Attributes.LOCKED, false)
                            || ibn.optionalInteger(Attributes.BLOOD, 0) < 1
                            || ibn.isUsedThisTurn(actionId)) {
                        return;
                    }
                    ibn.markUsedThisTurn(actionId);
                    StandardGameActions.payBlood(ibn, 1);
                    ibn.set(Attributes.LOCKED, false);
                }));
    }

    private static GameActionDefinitionBuilder icarusBleedPeekHand() {
        return GameActionDefinitionBuilder.create("200619:peek_bled_hand")
                .name("Icarus: Look at Target Methuselah's Hand")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || game == null || subject == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MINION
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentAction().isPresent()
                            || game.view().currentCombat().isPresent()
                            || game.view().currentReferendum().isPresent()) {
                        return false;
                    }
                    UUID targetPid = provider.optionalId(Attributes.ICARUS_BLEED_PEEK_TARGET).orElse(null);
                    if (targetPid == null) {
                        return false;
                    }
                    PlayerView target = game.view().player(targetPid);
                    return target != null && !target.isOusted();
                })
                .evaluate((game, av) -> av.provider().ifPresent(icarus -> {
                    UUID targetPid = icarus.optionalId(Attributes.ICARUS_BLEED_PEEK_TARGET).orElse(null);
                    icarus.set(Attributes.ICARUS_BLEED_PEEK_TARGET, (UUID) null);
                    if (targetPid == null) {
                        return;
                    }
                    PlayerView target = game.view().player(targetPid);
                    if (target != null && !target.isOusted()) {
                        icarus.set(Attributes.PRIVATE_PEEK_VIEWER, icarus.controllerId());
                        icarus.set(Attributes.PRIVATE_PEEK_HAND_TARGET, targetPid);
                    }
                }));
    }

    private static TriggerDefinitionBuilder inezEnterPlayPowerTrigger() {
        return TriggerDefinitionBuilder.create("200632:enter_play_power")
                .name("Inez: Arm Pre-Contest Innocence Power Search")
                .onCardEnterPlay()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .ifPresent(inez -> inez.set(Attributes.INEZ_ENTER_PLAY_PENDING, true)));
    }

    private static boolean isInnocencePowerCard(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        if (type == null || !type.toLowerCase(Locale.ROOT).contains("power")) {
            return false;
        }
        return card.get(Disciplines.INNOCENCE) != null
                || card.get("inn") != null;
    }

    private static List<UUID> findInezInnocencePowerCandidates(Game game, UUID playerId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        for (CardView c : ctrl.hand()) {
            if (c.optionalCard().map(CryptCardsHtoI::isInnocencePowerCard).orElse(false)) {
                result.add(c.id());
            }
        }
        for (CardView c : ctrl.library()) {
            if (c.optionalCard().map(CryptCardsHtoI::isInnocencePowerCard).orElse(false)) {
                result.add(c.id());
            }
        }
        return result;
    }

    private static GameActionDefinitionBuilder inezSearchInnocencePower() {
        return GameActionDefinitionBuilder.create("200632:search_innocence_power")
                .name("Inez: Search Library or Hand for Innocence Power")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.LIBRARY)
                        .candidates(av -> av.provider()
                                .map(p -> findInezInnocencePowerCandidates(av.game(), p.controllerId()))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && provider.optionalBoolean(Attributes.INEZ_ENTER_PLAY_PENDING, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && !findInezInnocencePowerCandidates(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(inez -> {
                    inez.set(Attributes.INEZ_ENTER_PLAY_PENDING, (String) null);
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(c -> {
                                Region r = c.optionalEnum(Attributes.REGION, Region.class, null);
                                return (r == Region.HAND || r == Region.LIBRARY)
                                        && Objects.equals(c.controllerId(), inez.controllerId())
                                        && c.optionalCard().map(CryptCardsHtoI::isInnocencePowerCard).orElse(false);
                            })
                            .ifPresent(power -> {
                                boolean fromLibrary = power.optionalEnum(Attributes.REGION, Region.class, null)
                                        == Region.LIBRARY;
                                power.moveTo(Region.IN_PLAY);
                                inez.attachView(power);
                                PlayerView ctrl = game.view().player(inez.controllerId());
                                if (ctrl != null) {
                                    if (fromLibrary) {
                                        shuffleLibrary(ctrl);
                                    } else {
                                        ctrl.reconcile();
                                    }
                                }
                                inez.reconcile();
                            });
                }));
    }

    private static CostModifier inyangaGangrelAllyDiscount() {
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
                if (source != null) {
                    if (source.isContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isContested()
                        || ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !"200638".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                if (!"Ally".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                    return CostDelta.ZERO;
                }
                String clanReq = ctx.card().get(Card.CLAN);
                if (clanReq == null || !clanReq.equalsIgnoreCase("Gangrel")) {
                    return CostDelta.ZERO;
                }
                int totalBlood = ctx.baseBloodCost() + ctx.variableBloodCost();
                if (totalBlood > 0) {
                    return CostDelta.blood(-1);
                }
                int totalPool = ctx.basePoolCost() + ctx.variablePoolCost();
                if (totalPool > 0) {
                    return CostDelta.pool(-1);
                }
                return CostDelta.ZERO;
            }
        };
    }

    private static GameActionDefinitionBuilder isanwayenLockForMasterAction() {
        return GameActionDefinitionBuilder.create("200644:lock_master_action")
                .name("Isanwayen: Lock for +1 Master Phase Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().phase() == Phase.MASTER
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && Objects.equals(subject.id(), game.view().activePlayerId()))
                .evaluate((game, av) -> av.provider().ifPresent(isanwayen -> {
                    if (isanwayen.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    isanwayen.set(Attributes.LOCKED, true);
                    PlayerView ctrl = game.view().player(isanwayen.controllerId());
                    if (ctrl != null && !ctrl.isOusted()) {
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() + 1);
                    }
                }));
    }

    private static GameActionDefinitionBuilder isoudaDiscardEdgeUnlock() {
        return GameActionDefinitionBuilder.create("200646:discard_edge_unlock")
                .name("Isouda de Blaise: Burn the Edge to Unlock")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && game != null
                        && game.view().phase() == Phase.DISCARD
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView p
                        && p.id().equals(provider.controllerId())
                        && Objects.equals(p.id(), game.view().activePlayerId())
                        && game.view().hasEdge(p.id()))
                .evaluate((game, av) -> av.provider().ifPresent(isouda -> {
                    if (!isouda.optionalBoolean(Attributes.LOCKED, false)
                            || !game.view().hasEdge(isouda.controllerId())) {
                        return;
                    }
                    game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                    isouda.set(Attributes.LOCKED, false);
                }));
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
