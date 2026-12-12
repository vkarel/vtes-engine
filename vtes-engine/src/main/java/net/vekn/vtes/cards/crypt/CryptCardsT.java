package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Map;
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
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainLimitedAdditionalStrike;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.isControlledWraithOrZombie;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsT, 76 cards).
 */
public final class CryptCardsT {

    private CryptCardsT() {
    }

    /**
     * Registers part 1 of CryptCardsT (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201334")
                        .name("T.J. (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel for"));

        add(cards, CardBuilder.create("201335")
                        .name("Tabitha Fisk (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pot pro")
                        .providedGameAction(tabithaArchbishopBloodTransfer()));

        add(cards, CardBuilder.create("201336")
                        .name("Talbot (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for ANI NEC PRO")
                        .providedGameAction(talbotDiscardMasterRush()));

        add(cards, CardBuilder.create("201337")
                        .name("Talley, The Hound (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom OBT POT")
                        .actionModifier(interceptDirectedAtOtherControlledMinion(1)));

        add(cards, CardBuilder.create("201338")
                        .name("Tammy Walenski (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("nec tha ANI OBF POT")
                        .combatEffect(tammyOptionalManeuver()));

        add(cards, CardBuilder.create("201571")
                        .name("Tamoszius (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus CEL PRE"));

        add(cards, CardBuilder.create("201339")
                        .name("Tangin\u00e9 (G4)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani nec pot OBF THN"));

        add(cards, CardBuilder.create("201340")
                        .name("Tansu Bekir (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel OBF")
                        .bloodCursed());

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

        add(cards, CardBuilder.create("201342")
                        .name("Tarautas (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus nec tha"));

        add(cards, CardBuilder.create("201343")
                        .name("Tarbaby Jack (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom ser ANI OBF POT")
                        .banned()
                        .blackHand()
                        .attributeEffect(Attributes.INFLUENCE_BONUS_TRANSFERS, 1));

        add(cards, CardBuilder.create("201344")
                        .name("Tariq, The Silent (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel AUS FOR OBF QUI")
                        .cannotCallBloodHunt()
                        .attributeEffect(tariqCapacityReduction(false))
                        .providedGameAction(CryptCardHelpers.enterCombatAction(
                                "201344", "Tariq: Enter Combat with a Vampire", 0, 0,
                                (actor, cand) -> !actor.id().equals(cand.id())
                                        && isVampire().test(actor.game(), cand))));

        add(cards, CardBuilder.create("201345")
                        .name("Tariq, The Silent (G2 ADV)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel AUS FOR OBF QUI")
                        .advanced()
                        .blackHand()
                        .redList()
                        .attributeEffect(tariqCapacityReduction(true))
                        .combatEffect(tariqAdvRangedStealStrike()));

        add(cards, CardBuilder.create("201346")
                        .name("Tarrence Moore (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("201347")
                        .name("Tatiana Romanov (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Houston")
                        .disciplines("cel pre AUS")
                        .bleed(2));

        add(cards, CardBuilder.create("201348")
                        .name("Tatiana Stepanova, Alastor (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for obf CHI PRE"));

        add(cards, CardBuilder.create("201349")
                        .name("Tatu Sawosa (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani cel AUS OBF POT")
                        .strength(2));

        add(cards, CardBuilder.create("201350")
                        .name("Tayshawn Kearns (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf pot"));

        add(cards, CardBuilder.create("201351")
                        .name("Tears, The Dark Pierrot (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel AUS DEM PRE"));

        add(cards, CardBuilder.create("201352")
                        .name("Tegyrius, Vizier (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre AUS CEL FOR QUI")
                        .bloodCursed()
                        .strength(2)
                        .providedGameAction(tegyriusPutAllegianceCounter()));

        add(cards, CardBuilder.create("201353")
                        .name("Tegyrius, Vizier (G2 ADV)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS CEL FOR PRE QUI")
                        .bloodCursed()
                        .advanced()
                        .referendumModifier(CryptCardHelpers.mergedVoteBonus(Title.JUSTICAR.votes(), true))
                        .providedGameAction(tegyriusAdvCamarillaBanuVote()));

        add(cards, CardBuilder.create("201654")
                        .name("Tegyrius, Vizier (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.VOTES_2)
                        .disciplines("AUS CEL FOR PRE THA")
                        .strength(2));

        add(cards, CardBuilder.create("201354")
                        .name("Teresita, The Godmother (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("for ANI OBF POT")
                        .blackHand()
                        .seraph()
                        .actionModifier(CryptCardHelpers.interceptVsSect(Sect.CAMARILLA, 1)));

        add(cards, CardBuilder.create("201817")
                        .name("Tereza Rossi (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Curitiba")
                        .path("Power and the Inner Voice")
                        .disciplines("for DOM POT PRE")
                        .path("Power and the Inner Voice")
                        .strength(2));

        add(cards, CardBuilder.create("201355")
                        .name("Tereza Rostas (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus pot CHI FOR")
                        .providedGameAction(terezaStealEdge()));

        add(cards, CardBuilder.create("201356")
                        .name("Terrell Harding (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom obf AUS THA")
                        .gameAction(terrellStealBloodAction()));

        add(cards, CardBuilder.create("201357")
                        .name("Terrence (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus vic"));

        add(cards, CardBuilder.create("201358")
                        .name("Terrifisto (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Detroit")
                        .disciplines("cel obt ANI AUS FOR VIC"));

        add(cards, CardBuilder.create("201359")
                        .name("Terry (G2)")
                        .type("Vampire")
                        .subtype("Chicago")
                        .clan("Blood Brother")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom san POT")
                        .sterile()
                        .providedGameAction(terryCombatPress()));

        add(cards, CardBuilder.create("201818")
                        .name("Tharmas (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani dom OBL POT")
                        .combatEffect(CombatEffectDefinition.builder("201818:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .maneuverGrant(ManeuverGrant.builder("201818:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .bloodCost(1)
                                        .build())));

        add(cards, CardBuilder.create("201360")
                        .name("Thelonius (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("201361")
                        .name("Themistocles (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre AUS CEL FOR POT")
                        .providedGameAction(themistoclesBurnLocationAction()));

        add(cards, CardBuilder.create("201362")
                        .name("Theo Bell (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel dom pre POT")
                        .trigger(theoBellForbidBloodHuntTrigger())
                        .providedGameAction(CryptCardHelpers.enterCombatAction(
                                "201362", "Theo Bell: Enter Combat with Any Ready Minion", 0, 0,
                                (actor, cand) -> !actor.controllerId().equals(cand.controllerId())
                                        && isMinion().test(actor.game(), cand))));

        add(cards, CardBuilder.create("201363")
                        .name("Theo Bell (G2 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom CEL POT PRE")
                        .advanced()
                        .strength(2)
                        .providedGameAction(theoBellAdvGehennaBurnReferendum()));

        add(cards, CardBuilder.create("201613")
                        .name("Theo Bell (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus dom CEL POT PRE")
                        .strength(2));
    }

    /**
     * Registers part 2 of CryptCardsT (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201364")
                        .name("Theron (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for obt AUS DEM OBF")
                        .providedGameAction(theronPutDerangementCounter()));

        add(cards, CardBuilder.create("201365")
                        .name("Thetmes, Caliph of Alamut (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dom pot CEL OBF QUI")
                        .bloodCursed()
                        .attributeEffect(CryptCardHelpers.aggravatedHandDamage()));

        add(cards, CardBuilder.create("201819")
                        .name("Thomas Arturo (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel AUS PRE")
                        .gameAction(GameActionDefinitionBuilder.create("201819:lock_titled")
                                .name("Thomas Arturo: Lock a Titled Vampire (+1 Stealth, 1 Blood)")
                                .action(ActionDefinition.builder("201819:lock_titled")
                                        .baseStealth(1)
                                        .directed(true)
                                        .resolveAction((game, action) -> {
                                            View actor = action.actingMinion();
                                            if (actor == null) {
                                                return;
                                            }
                                            StandardGameActions.payBlood(actor, 1);
                                            action.targetMinion().ifPresent(target -> target.set(Attributes.LOCKED, true));
                                        })
                                        .build())
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            UUID ctrlId = av.controllerId();
                                            return av.game().views()
                                                    .filter(target -> !target.isContested()
                                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && !target.optionalBoolean(Attributes.LOCKED, false)
                                                            && isVampire().test(av.game(), target)
                                                            && isTitled().test(av.game(), target)
                                                            && ctrlId != null
                                                            && !ctrlId.equals(target.controllerId()))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        readyWithBlood(1),
                                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                                !v.isContested()
                                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        && !v.optionalBoolean(Attributes.LOCKED, false)
                                                        && isVampire().test(game, v)
                                                        && isTitled().test(game, v)
                                                        && !subject.controllerId().equals(v.controllerId()))))));

        add(cards, CardBuilder.create("201366")
                        .name("Thomas De Lutrius (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus cel pre")
                        .trigger(TriggerDefinitionBuilder.create("201366:torpor_burn")
                                .name("Thomas De Lutrius: Torpor Pool Burn")
                                .type(TriggerType.MINION_ENTER_TORPOR)
                                .subjectScope(net.vekn.vtes.triggers.TriggerSubjectScope.SELF)
                                .matchSubject(true)
                                .effect((game, trigger, source) -> trigger.subject(game)
                                        .map(View::controller)
                                        .filter(PlayerView.class::isInstance)
                                        .map(PlayerView.class::cast)
                                        .ifPresent(ctrl -> StandardGameActions.payPool(game, ctrl, 1)))));

        add(cards, CardBuilder.create("201367")
                        .name("Thomas Steed, The Angry (G2)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus val")
                        .providedGameAction(thomasSteedSearchMeleeWeapon()));

        add(cards, CardBuilder.create("201368")
                        .name("Thomas Thorne (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani aus cel tha DOM"));

        add(cards, CardBuilder.create("201369")
                        .name("Thomasso Ghiberti (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pot NEC"));

        add(cards, CardBuilder.create("201370")
                        .name("Thucimia (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("for pro CEL DEM OBF QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("201371")
                        .name("Tiberius, The Scandalmonger (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani cel obf pot")
                        .providedGameAction(tiberiusUnlockPeekPreyLibrary()));

        add(cards, CardBuilder.create("201372")
                        .name("Timothy Crowley (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Dallas")
                        .disciplines("ani dom FOR PRE"));

        add(cards, CardBuilder.create("201373")
                        .name("Titi Camara (G5)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.LAIBON)
                        .disciplines("pot AUS CEL"));

        add(cards, CardBuilder.create("201374")
                        .name("Titus Camille (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS DOM OBF")
                        .strength(2));

        add(cards, CardBuilder.create("201375")
                        .name("Tobias Smith (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pot DOM OBT PRE")
                        .gameAction(tobiasGrantBishopAction()));

        add(cards, CardBuilder.create("201376")
                        .name("Toby (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf pre"));

        add(cards, CardBuilder.create("201377")
                        .name("Tock (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pot pre"));

        add(cards, CardBuilder.create("201378")
                        .name("Tom (G2)")
                        .type("Vampire")
                        .subtype("Chicago")
                        .clan("Blood Brother")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for pot san")
                        .sterile()
                        .costModifier(tomSanguinusSurcharge()));

        add(cards, CardBuilder.create("201379")
                        .name("Tomaine (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("CEL POT PRE"));

        add(cards, CardBuilder.create("201728")
                        .name("Tommaso Sforza (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom for AUS OBL THA")
                        .providedGameAction(GameActionDefinitionBuilder.create("201728:end_combat")
                                .name("Tommaso Sforza: Burn 1 Blood to End Wraith/Zombie Combat")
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
                                    if (provider.optionalInteger(Attributes.TOMMASO_END_COMBAT_ROUND, -1) == round) {
                                        return false;
                                    }
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (combat == null || combat.step() != CombatStep.BEFORE_RANGE) {
                                        return false;
                                    }
                                    return isControlledWraithOrZombie(game, combat.actingMinion(), subject.id())
                                            || isControlledWraithOrZombie(game, combat.defendingMinion(), subject.id());
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(tommaso ->
                                        {
                                            CombatView combat = game.view().mandatoryCurrentCombat();
                                            StandardGameActions.payBlood(tommaso, 1);
                                            tommaso.set(Attributes.TOMMASO_END_COMBAT_ROUND,
                                                    game.view().optionalInteger(Attributes.ROUND, 0));
                                            combat.enterEndOfCombat();
                                            game.reconcile();
                                        }))));

        add(cards, CardBuilder.create("201380")
                        .name("Tommy (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pot"));

        add(cards, CardBuilder.create("201381")
                        .name("Tony (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obf AUS DEM"));

        add(cards, CardBuilder.create("201382")
                        .name("Topaz (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for qui OBF POT"));

        add(cards, CardBuilder.create("201383")
                        .name("Tori Longwood (G2)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("cel pot pre pro")
                        .trigger(toriLongwoodActedTrigger())
                        .trigger(toriLongwoodPostMinionLockTrigger()));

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
                                        && provider.optionalId(Attributes.CONTROLLER).isPresent()
                                        && !provider.optionalId(Attributes.CONTROLLER)
                                                .equals(subject.optionalId(Attributes.CONTROLLER))
                                        && isReadyAndUnlocked().test(game, subject)
                                        && inPhase(Phase.MINION).test(game, subject))));

        add(cards, CardBuilder.create("201384")
                        .name("Torvus Bloodbeard (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot ANI FOR OBF PRO")
                        .strength(2)
                        .providedGameAction(torvusBurnEdgeUnlock()));

        add(cards, CardBuilder.create("201385")
                        .name("Toy (G5)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("for obf DEM POT THN")
                        .slave("Malkavian antitribu")
                        .actionModifier(cannotPerformActions("Toy cannot perform actions"))
                        .actionModifier(CryptCardHelpers.cannotBlock()));

        add(cards, CardBuilder.create("201386")
                        .name("Travis \"Traveler72\" Miller (G4)")
                        .type("Imbued")
                        .clan("Martyr")
                        .capacity(5)
                        .group(4)
                        .disciplines("mar def"));

        add(cards, CardBuilder.create("201572")
                        .name("Trevon Parker (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DOM THA"));

        add(cards, CardBuilder.create("201387")
                        .name("Troglodytia (G4)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf pot AUS FOR NEC THN")
                        .strength(2));

        add(cards, CardBuilder.create("201388")
                        .name("Troius (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Geneva")
                        .disciplines("cel AUS DOM THA")
                        .strength(2)
                        .cannotVoteAgainstBloodHunt());

        add(cards, CardBuilder.create("201389")
                        .name("Truman (G2)")
                        .type("Vampire")
                        .subtype("Torrance")
                        .clan("Blood Brother")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pot FOR SAN")
                        .sterile());

        add(cards, CardBuilder.create("201689")
                        .name("Trung Chau Pham (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("ANI"));

        add(cards, CardBuilder.create("201390")
                        .name("Tryphosa (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Rome")
                        .disciplines("AUS DEM DOM OBF POT"));

        add(cards, CardBuilder.create("201391")
                        .name("Tsigane (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus chi")
                        .banned());

        add(cards, CardBuilder.create("201392")
                        .name("Tsunda (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("abo ani dem CHI"));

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
                                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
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
    }

    /**
     * Registers part 3 of CryptCardsT (6 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201393")
                        .name("Tupdog (G3)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("POT VIS")
                        .slave("Tremere antitribu")
                        .nonUnique()
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("201393", "vis", false))
                        .gameAction(tupdogEnterCombatAnyMinion())
                        .trigger(tupdogEndMinionPhaseTrigger()));

        add(cards, CardBuilder.create("201394")
                        .name("Tura Vaughn (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom CEL POT PRE")
                        .actionModifier(CryptCardHelpers.interceptVsClan(1, true, true, "Brujah"))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "turaBrujahIntercept", "+1 intercept blocking other Brujah")));

        add(cards, CardBuilder.create("201395")
                        .name("Tusk, The Talebearer (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot OBF")
                        .providedGameAction(tuskPeekLibrary()));

        add(cards, CardBuilder.create("201396")
                        .name("Tusk, The Talebearer (G1 ADV)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot OBF")
                        .advanced()
                        .gameAction(tuskAdvBurnTopForStealth()));

        add(cards, CardBuilder.create("201397")
                        .name("Tyler (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom for obt CEL POT PRE")
                        .trigger(tylerDiablerieTrigger())
                        .providedGameAction(tylerBurnBloodForBleed())
                        .providedGameAction(tylerBurnBloodForVote()));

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
    }

/** Minion integer counter tracking allegiance counters placed via {@code Tegyrius} ({@code 201352}). */
    public static final String TEGYRIUS_ALLEGIANCE_COUNTERS = "tegyriusAllegianceCounters";

/** Minion integer counter tracking derangement counters placed by {@code Theron} ({@code 201364}). */
    public static final String THERON_DERANGEMENT_COUNTERS = "theronDerangementCounters";

/** Boolean flag on {@code Tori Longwood} ({@code 201383}) recording whether she acted this turn. */
    private static final String TORI_ACTED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("toriActedThisTurn");

/** Boolean flag on {@code Tori Longwood} ({@code 201383}) recording whether post-minion lock check already ran. */
    private static final String TORI_POST_MINION_CHECKED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("toriPostMinionChecked");

private static final String TYLER_ONCE_PER_TURN = "201397:once_per_turn";

private static ActionModifier cannotPerformActions(String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id()) ? Optional.of(message) : Optional.empty();
            }
        };
    }

private static List<UUID> findBishopCandidates(Game game, View tobias) {
        UUID ctrlId = tobias.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(tobias.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasSect(Sect.SABBAT).test(game, v))
                .filter(v -> CardRequirements.isNonTitled().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() >= 6)
                .map(View::id)
                .toList();
    }

private static List<UUID> findControlledArchbishopsWithBlood(Game game, View tabitha) {
        UUID ctrlId = tabitha.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(tabitha.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> !v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.ARCHBISHOP)
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherEdgeHolder(Game game, View tereza) {
        UUID holder = game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null);
        if (holder == null || holder.equals(tereza.controllerId())) {
            return List.of();
        }
        return List.of(holder);
    }

private static List<UUID> findOtherReadyMinions(Game game, View self) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(self.id()))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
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

private static ActionModifier interceptDirectedAtOtherControlledMinion(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id()) || !action.isDirected()) {
                    return 0;
                }
                UUID ctrlId = blocker.controllerId();
                boolean matches = action.targetMinion()
                        .filter(t -> !t.id().equals(blocker.id()) && ctrlId.equals(t.controllerId()))
                        .isPresent();
                return matches ? delta : 0;
            }
        };
    }

private static boolean isMasterCard(View v) {
        return v.optionalCard()
                .map(c -> "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

/**
     * Builds the unlock-phase blood-transfer ability of {@code Tabitha Fisk} ({@code 201335}):
     * during your unlock phase, an archbishop you control can move 1 blood to Tabitha.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tabithaArchbishopBloodTransfer() {
        String actionId = "201335:unlock_archbishop_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Tabitha Fisk: Move 1 Blood from Controlled Archbishop to Tabitha")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(tab -> findControlledArchbishopsWithBlood(av.game(), tab))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !provider.isUsedThisTurn(actionId)
                        && !findControlledArchbishopsWithBlood(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(tabitha -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(ab -> {
                            if (ab.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(ab, 1);
                                StandardGameActions.gainBloodCapped(tabitha, 1);
                                tabitha.markUsedThisTurn(actionId);
                            }
                        })));
    }

/**
     * Builds the discard-master-to-rush action of {@code Talbot} ({@code 201336}): discard a
     * master card from hand to attempt to enter combat with a ready minion as a +1 stealth Ⓓ
     * action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder talbotDiscardMasterRush() {
        String actionId = "201336:discard_master_rush";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Talbot: Discard Master Card to Enter Combat (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .hand().stream()
                                .filter(CryptCardsT::isMasterCard)
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.id().equals(actor.id()))
                                .filter(v -> isVampire().test(av.game(), v) || isAlly().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && game.view().player(actor.controllerId()).hand().stream()
                                        .anyMatch(CryptCardsT::isMasterCard)
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.id().equals(actor.id())
                                        && (isVampire().test(game, v) || isAlly().test(game, v)))))
                .evaluate((game, av) -> av.subject().ifPresent(actor -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(id -> game.getView(id, CardView.class))
                        .ifPresent(masterCard -> {
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            ctrl.discardCard(masterCard);
                            if (!ctrl.library().isEmpty()) {
                                net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                            }
                        })));
    }

/**
     * Builds the once-per-combat optional maneuver combat effect of {@code Tammy Walenski}
     * ({@code 201338}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder tammyOptionalManeuver() {
        return CombatEffectDefinition.builder("201338:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("201338:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the innate ranged steal-1-blood-or-life combat strike of {@code Tariq, The Silent
     * (ADV)} ({@code 201345}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder tariqAdvRangedStealStrike() {
        return CombatEffectDefinition.builder("201345:combat")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder("201345:steal", StrikeKind.SPECIAL)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opponent = game.getView(oppId);
                            boolean oppAlly = isAlly().test(game, opponent);
                            int available = oppAlly
                                    ? opponent.optionalInteger(Attributes.LIFE, 0)
                                    : opponent.optionalInteger(Attributes.BLOOD, 0);
                            if (available >= 1) {
                                if (oppAlly) {
                                    opponent.set(Attributes.LIFE, available - 1);
                                } else {
                                    StandardGameActions.payBlood(opponent, 1);
                                }
                                StandardGameActions.gainBloodCapped(striker, 1);
                            }
                        })
                        .build());
    }

/**
     * Builds the {@code -4} capacity modifier for {@code Tariq, The Silent} ({@code 201344} base
     * and {@code 201345} ADV when not merged): while Tariq is controlled, he gets {@code -4}
     * capacity.
     *
     * @param skipWhenMerged {@code true} for {@code Tariq (ADV)} ({@code 201345}) whose merged text
     *                       removes the capacity penalty
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect tariqCapacityReduction(boolean skipWhenMerged) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.CAPACITY;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || !host.isInPlay()) {
                    return value;
                }
                if (skipWhenMerged && host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                int current = CryptCardHelpers.parseIntSafe(value != null ? value.value() : null, 0);
                return (value != null ? value : Value.of(Integer.toString(current)))
                        .alter(Integer.toString(Math.max(1, current - 4)),
                                "Tariq, The Silent (-4 capacity while controlled)");
            }
        };
    }

/**
     * Builds the polling-step vote ability provided by ready {@code Tegyrius, Vizier (ADV)}
     * ({@code 201353}): each Camarilla Banu Haqim can burn 1 blood to get {@code +1} vote during
     * the polling step of any referendum.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tegyriusAdvCamarillaBanuVote() {
        return GameActionDefinitionBuilder.create("201353:camarilla_banu_vote")
                .name("Tegyrius (ADV): Camarilla Banu Haqim Burn 1 Blood for +1 Vote")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !isReady().test(game, subject)
                            || subject.isContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                            || !hasClan("Banu Haqim").test(game, subject)
                            || !hasSect(Sect.CAMARILLA).test(game, subject)) {
                        return false;
                    }
                    return game.view().currentReferendum()
                            .filter(ref -> ref.state() == ReferendumState.POLLING)
                            .isPresent();
                })
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    if (ref == null || vamp.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(vamp, 1);
                    ref.addMinionBonusVotes(vamp.id(), 1);
                }));
    }

/**
     * Builds the global Banu Haqim allegiance action provided by ready {@code Tegyrius, Vizier}
     * ({@code 201352}): any Banu Haqim can put 1 allegiance counter on themselves as a {@code +1}
     * stealth action (making them considered Camarilla).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tegyriusPutAllegianceCounter() {
        return GameActionDefinitionBuilder.create("201352:put_allegiance")
                .name("Tegyrius, Vizier: Put 1 Allegiance Counter on Self (+1 Stealth)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            actor.set(
                                TEGYRIUS_ALLEGIANCE_COUNTERS,
                                actor.optionalInteger(TEGYRIUS_ALLEGIANCE_COUNTERS, 0) + 1);
                        }))
                .assignable(isVampire())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && isReadyAndUnlocked().test(game, subject)
                        && hasClan("Banu Haqim").test(game, subject));
    }

/**
     * Builds the directed action of {@code Tereza Rostas} ({@code 201355}): cost 2 blood; steal
     * the Edge from another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder terezaStealEdge() {
        return GameActionDefinitionBuilder.create("201355:steal_edge")
                .name("Tereza Rostas: Steal the Edge (D, 2 Blood)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View tereza = action.actingMinion();
                            if (tereza == null || tereza.optionalInteger(Attributes.BLOOD, 0) < 2) {
                                return;
                            }
                            StandardGameActions.payBlood(tereza, 2);
                            game.view().set(Attributes.EDGE_HOLDER, tereza.controllerId());
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(t -> findOtherEdgeHolder(av.game(), t))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 2
                                && !findOtherEdgeHolder(game, subject).isEmpty()));
    }

/**
     * Builds the blood-stealing action of {@code Terrell Harding} ({@code 201356}): steal 1 blood
     * from a younger vampire as a +1 stealth directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder terrellStealBloodAction() {
        String actionId = "201356:steal_blood_younger";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Terrell Harding: Steal 1 Blood from a Younger Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View terrell = action.actingMinion();
                            action.targetMinion().ifPresent(target -> {
                                    if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(target, 1);
                                        StandardGameActions.gainBloodCapped(terrell, 1);
                                    }
                                });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(t -> findReadyYoungerVampires(av.game(), t))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findReadyYoungerVampires(game, actor).isEmpty()));
    }

/**
     * Builds the once-per-combat press ability of {@code Terry} ({@code 201359}): burn 1 blood
     * to get a press.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder terryCombatPress() {
        String actionId = "201359:combat_press";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Terry: Burn 1 Blood for a Press")
                .combat(CombatEffectDefinition.builder("201359:press_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("201359:press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.PRESS),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombat(actionId)
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .evaluate((game, av) -> av.subject().ifPresent(terry -> {
                    StandardGameActions.payBlood(terry, 1);
                    terry.markUsedInCombat(actionId);
                }));
    }

/**
     * Builds the burn-location action of {@code Themistocles} ({@code 201361}): burn a location
     * as a Ⓓ action that costs 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder themistoclesBurnLocationAction() {
        String actionId = "201361:burn_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Themistocles: Burn a Location (1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            StandardGameActions.payBlood(action.actingMinion(), 1);
                            action.targetCard().ifPresent(target -> {
                                target.burn(Region.ASH_HEAP);
                                game.reconcile();
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(View::isInPlay)
                                .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                .filter(v -> !actor.controllerId()
                                        .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> actor != null && game.views().anyMatch(v ->
                                v.isInPlay()
                                        && v.optionalCard().map(Card::isLocation).orElse(false)
                                        && !actor.controllerId()
                                                .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

/**
     * Builds the Gehenna referendum action provided on {@code Theo Bell (ADV)} ({@code 201363}):
     * while any Gehenna card is in play, any justicar or Inner Circle member can call a referendum
     * to burn Theo as a {@code +1} stealth political action; if it fails or is canceled, the acting
     * vampire goes to torpor.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder theoBellAdvGehennaBurnReferendum() {
        return GameActionDefinitionBuilder.create("201363:gehenna_burn_referendum")
                .name("Call Referendum to Burn Theo Bell (ADV) (+1 Stealth Political)")
                .action(ActionDefinition.builder().political().baseStealth(1))
                .political(ReferendumDefinition.builder("201363:ref")
                        .resolvePassed((game, ref) -> game.views()
                                .filter(View::isInPlay)
                                .filter(v -> "201363".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .toList()
                                .forEach(View::burn))
                        .resolveFailed((game, ref) -> ref.callingMinionId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(caller -> {
                                    caller.moveTo(Region.TORPOR);
                                    caller.set(Attributes.LOCKED, true);
                                    game.reconcile();
                                })))
                .assignable(isVampire())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && isReadyAndUnlocked().test(game, subject)
                        && hasAnyTitle(Title.JUSTICAR, Title.INNER_CIRCLE).test(game, subject)
                        && game.views().anyMatch(v -> v.isInPlay()
                                && v.optionalCard().map(Card::isGehenna).orElse(false)));
    }

private static TriggerDefinitionBuilder theoBellForbidBloodHuntTrigger() {
        return TriggerDefinitionBuilder.create("201362:no_blood_hunt_with_prince_or_justicar")
                .name("Theo Bell: No Blood Hunt While Controlling Ready Prince or Justicar")
                .onBloodHuntStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(theo -> {
                            if (!context.diableristId().filter(theo.id()::equals).isPresent()) {
                                return;
                            }
                            UUID ctrlId = theo.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId == null) {
                                return;
                            }
                            boolean hasPrinceOrJusticar = game.views().anyMatch(v ->
                                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isContested()
                                            && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && CardRequirements.isVampire().test(game, v)
                                            && CardRequirements.hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(game, v));
                            if (hasPrinceOrJusticar) {
                                ReferendumView ref = CryptCardHelpers.resolveCandidateReferendum(game, context);
                                if (ref != null) {
                                    ref.cancelBloodHuntStart();
                                }
                            }
                        }));
    }

/**
     * Builds the directed derangement-counter action of {@code Theron} ({@code 201364}): put 1
     * derangement counter on a vampire as a {@code Ⓓ} action (when counters {@code >=} capacity,
     * that vampire is considered Malkavian antitribu).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder theronPutDerangementCounter() {
        return GameActionDefinitionBuilder.create("201364:put_derangement")
                .name("Theron: Put 1 Derangement Counter on a Vampire (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> target.set(
                                        THERON_DERANGEMENT_COUNTERS,
                                        target.optionalInteger(THERON_DERANGEMENT_COUNTERS, 0) + 1))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && !subject.isContested()));
    }

/**
     * Builds the {@code +1} stealth library-search action of {@code Thomas Steed, The Angry}
     * ({@code 201367}): search library for a melee weapon, move to hand, discard down, shuffle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder thomasSteedSearchMeleeWeapon() {
        return CryptCardHelpers.librarySearchToHandAction(
                "201367:search_melee_weapon",
                "Thomas Steed: Search Library for Melee Weapon (+1 Stealth)",
                c -> c.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false));
    }

/**
     * Builds the unlock-phase library-peek ability of {@code Tiberius, The Scandalmonger}
     * ({@code 201371}): if Tiberius is ready during controller's unlock phase, look at the top card
     * in controller's prey's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tiberiusUnlockPeekPreyLibrary() {
        return GameActionDefinitionBuilder.create("201371:peek_prey_library")
                .name("Tiberius: Look at Top Card of Prey's Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !game.view().player(subject.id()).prey().library().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(tiberius -> {
                    List<CardView> preyLib = game.view().player(tiberius.controllerId()).prey().library();
                    if (!preyLib.isEmpty()) {
                        game.view().set(Attributes.LAST_REVEALED_CARD, preyLib.getFirst().id());
                    }
                }));
    }

/**
     * Builds the Bishop-granting action of {@code Tobias Smith} ({@code 201375}): give another
     * non-titled Sabbat vampire you control with capacity 6 or more the title of Bishop.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tobiasGrantBishopAction() {
        String actionId = "201375:grant_bishop";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Tobias Smith: Give Another Non-Titled Sabbat Vampire (Cap >= 6) Title of Bishop")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> {
                                    target.set(Attributes.TITLE, Title.BISHOP);
                                    game.checkTitleContest(target);
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(tobias -> findBishopCandidates(av.game(), tobias))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findBishopCandidates(game, actor).isEmpty()));
    }

/**
     * Cost modifier for {@code Tom} ({@code 201378}): cards that require Sanguinus ({@code [san]})
     * cost Tom 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier tomSanguinusSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"201378".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            String san = ctx.card().get(Disciplines.SANGUINUS);
            return (san != null && !san.isBlank())
                    ? CostModifier.CostDelta.blood(1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

private static TriggerDefinitionBuilder toriLongwoodActedTrigger() {
        return TriggerDefinitionBuilder.create("201383:record_acted")
                .name("Tori Longwood: Record Action Performed This Turn")
                .onActionDeclared()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(tori -> tori.set(TORI_ACTED_THIS_TURN, true)));
    }

private static TriggerDefinitionBuilder toriLongwoodPostMinionLockTrigger() {
        return TriggerDefinitionBuilder.create("201383:post_minion_lock")
                .name("Tori Longwood: Lock After Minion Phase If Did Not Act")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(tori -> {
                            Phase curPhase = game.view().phase();
                            if (curPhase != Phase.INFLUENCE && curPhase != Phase.DISCARD) {
                                return;
                            }
                            UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                            if (activeId == null
                                    || !activeId.equals(tori.optionalId(Attributes.CONTROLLER).orElse(null))
                                    || tori.optionalBoolean(TORI_ACTED_THIS_TURN, false)
                                    || tori.optionalBoolean(TORI_POST_MINION_CHECKED, false)) {
                                return;
                            }
                            tori.set(Attributes.LOCKED, true);
                            tori.set(TORI_POST_MINION_CHECKED, true);
                        }));
    }

/**
     * Builds the Edge-burning unlock ability of {@code Torvus Bloodbeard} ({@code 201384}): during
     * any Methuselah's minion phase, burn The Edge to unlock Torvus.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder torvusBurnEdgeUnlock() {
        return GameActionDefinitionBuilder.create("201384:edge_unlock")
                .name("Torvus Bloodbeard: Burn The Edge to Unlock")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                        && game.view().phase() == Phase.MINION)
                .evaluate((game, av) -> av.provider().ifPresent(torvus -> {
                    if (torvus.controllerId().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                        torvus.set(Attributes.LOCKED, false);
                    }
                }));
    }

/**
     * Builds the end-of-minion-phase burn trigger of {@code Tupdog} ({@code 201393}): after the
     * end of your minion phase, burn Tupdog and move the top card of your crypt to your
     * uncontrolled region.
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition tupdogEndMinionPhaseTrigger() {
        return TriggerDefinitionBuilder.create("201393:end_minion_phase")
                .name("Tupdog: Burn at End of Minion Phase & Replace from Crypt")
                .onPhaseEnd(Phase.MINION)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .ifPresent(tupdog -> {
                            UUID ctrlId = tupdog.optionalId(Attributes.CONTROLLER).orElse(null);
                            UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                            if (ctrlId == null || !ctrlId.equals(activeId)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(ctrlId);
                            tupdog.burn(Region.ASH_HEAP);
                            if (ctrl != null && !ctrl.crypt().isEmpty()) {
                                CardView topCrypt = ctrl.crypt().getFirst();
                                topCrypt.set(Attributes.BLOOD, 0);
                                topCrypt.moveTo(Region.UNCONTROLLED);
                                ctrl.reconcile();
                            }
                        }))
                .build();
    }

/**
     * Builds the enter-combat directed action of {@code Tupdog} ({@code 201393}): enter combat
     * with any ready minion as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tupdogEnterCombatAnyMinion() {
        String actionId = "201393:enter_combat_any";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Tupdog: Enter Combat with Any Ready Minion")
                .action(ActionDefinition.builder(actionId)
                        .enterCombat()
                        .directed(true)
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(td -> findOtherReadyMinions(av.game(), td))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findOtherReadyMinions(game, actor).isEmpty()));
    }

/**
     * Builds the action-declaration stealth ability of {@code Tusk, The Talebearer (ADV)}
     * ({@code 201396}): during the declaration of Tusk's action, burn the top card of controller's
     * library; if it requires Obfuscate ({@code obf}), Tusk gets +1 stealth for the current action;
     * otherwise Tusk burns 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tuskAdvBurnTopForStealth() {
        String actionId = "201396:burn_top_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Tusk (ADV): Burn Top Library Card for +1 Stealth (if [obf])")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> subject != null
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .filter(a -> a.state() == ActionState.DECLARED
                                                || a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED)
                                        .filter(a -> !a.id().toString().equals(
                                                subject.optionalString("usedAction:" + actionId).orElse(null)))
                                        .isPresent()
                                && !game.view().player(subject.controllerId()).library().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(tusk -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    PlayerView ctrl = game.view().player(tusk.controllerId());
                    if (action == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    CardView top = ctrl.library().getFirst();
                    boolean requiresObf = top.optionalCard()
                            .map(c -> c.get(Disciplines.OBFUSCATE))
                            .filter(v -> !v.isBlank())
                            .isPresent();
                    top.moveTo(Region.ASH_HEAP);
                    ctrl.reconcile();
                    tusk.set("usedAction:" + actionId, action.id().toString());
                    if (requiresObf) {
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    } else if (tusk.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(tusk, 1);
                    }
                }));
    }

/**
     * Builds the library-peek ability of {@code Tusk, The Talebearer} ({@code 201395}): while Tusk
     * is ready, look at the top card of controller's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tuskPeekLibrary() {
        return GameActionDefinitionBuilder.create("201395:peek_library")
                .name("Tusk: Look at Top Card of Your Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !game.view().player(subject.id()).library().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(tusk -> {
                    List<CardView> lib = game.view().player(tusk.controllerId()).library();
                    if (!lib.isEmpty()) {
                        game.view().set(Attributes.LAST_REVEALED_CARD, lib.getFirst().id());
                    }
                }));
    }

/**
     * Builds the once-per-turn bleed boost of {@code Tyler} ({@code 201397}): burn 1 blood for
     * {@code +1} bleed (shares once-per-turn limit with {@link #tylerBurnBloodForVote()}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tylerBurnBloodForBleed() {
        return GameActionDefinitionBuilder.create("201397:burn_for_bleed")
                .name("Tyler: Burn 1 Blood for +1 Bleed (Once Per Turn)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(TYLER_ONCE_PER_TURN)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.actionKind() == ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && action.state() != ActionState.RESOLVING
                            && action.state() != ActionState.RESOLVED;
                })
                .evaluate((game, av) -> av.provider().ifPresent(tyler -> {
    ActionView action = game.view().mandatoryCurrentAction();
                            if (tyler.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(tyler, 1);
                                tyler.markUsedThisTurn(TYLER_ONCE_PER_TURN);
                                action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            }
                        }));
    }

/**
     * Builds the once-per-turn vote boost of {@code Tyler} ({@code 201397}): burn 1 blood for
     * {@code +1} vote during the polling step of a referendum (shares once-per-turn limit with
     * {@link #tylerBurnBloodForBleed()}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tylerBurnBloodForVote() {
        return GameActionDefinitionBuilder.create("201397:burn_for_vote")
                .name("Tyler: Burn 1 Blood for +1 Vote (Once Per Turn)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(TYLER_ONCE_PER_TURN)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(tyler -> {
    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                            if (tyler.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(tyler, 1);
                                tyler.markUsedThisTurn(TYLER_ONCE_PER_TURN);
                                ref.addMinionBonusVotes(tyler.id(), 1);
                            }
                        }));
    }

private static TriggerDefinitionBuilder tylerDiablerieTrigger() {
        return TriggerDefinitionBuilder.create("201397:diablerie_unlock_and_blood")
                .name("Tyler: Unlock and Gain 1 Blood on Diablerie")
                .onDiablerieCompleted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(tyler -> {
                            tyler.set(Attributes.LOCKED, false);
                            StandardGameActions.gainBloodCapped(tyler, 1);
                        }));
    }
}
