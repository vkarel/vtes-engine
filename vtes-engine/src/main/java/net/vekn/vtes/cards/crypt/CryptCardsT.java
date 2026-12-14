package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeCandidate;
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
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainLimitedAdditionalStrike;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActualTitle;
import static net.vekn.vtes.cards.CardRequirements.hasAnyActualTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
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
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel for")
                        .providedGameAction(tjCancelReferendum()));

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
                        .gameAction(talbotDiscardMasterRush()));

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
                        .disciplines("ani nec pot OBF THN")
                        .combatModifier(tangineSalubriStrikeRestriction())
                        .gameAction(tangineInflictDamageAction()));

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
                        .disciplines("aus nec tha")
                        .costModifier(tarautasBloodDollMinionTapSurcharge()));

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
                        .attributeEffect(tariqCapacityReduction())
                        .gameAction(CryptCardHelpers.enterCombatAction(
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
                        .attributeEffect(tariqCapacityReduction())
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
                        .disciplines("ani for obf CHI PRE")
                        .playAsClan("Brujah")
                        .playAsClan("Gangrel"));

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
                        .providedGameAction(tegyriusPutAllegianceCounter())
                        .gameAction("201352:put_allegiance"));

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
                        .attributeEffect(tegyriusAdvMergedJusticarEffect())
                        .providedGameAction(tegyriusAdvCamarillaBanuVote())
                        .gameAction("201353:camarilla_banu_vote"));

        add(cards, CardBuilder.create("201654")
                        .name("Tegyrius, Vizier (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.VOTES_2)
                        .disciplines("AUS CEL FOR PRE THA")
                        .strength(2)
                        .referendumModifier(tegyriusG6VictoriaAshVotes()));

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
                        .strength(2));

        add(cards, CardBuilder.create("201355")
                        .name("Tereza Rostas (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus pot CHI FOR")
                        .gameAction(terezaStealEdge()));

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
                        .disciplines("cel obt ANI AUS FOR VIC")
                        .gameAction(terrifistoPostTallyDamage()));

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
                        .combatEffect(CombatEffectDefinition.builder("201359:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .pressGrant(PressGrant.builder("201359:press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .bloodCost(1)
                                        .build())));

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
                        .gameAction(themistoclesBurnLocationAction()));

        add(cards, CardBuilder.create("201362")
                        .name("Theo Bell (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel dom pre POT")
                        .trigger(theoBellForbidBloodHuntTrigger())
                        .gameAction(CryptCardHelpers.enterCombatAction(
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
                        .strength(2)
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "201613", "Theo Bell: Enter Combat with a Minion", 0, 0,
                                (actor, cand) -> isMinion().test(actor.game(), cand))));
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
                        .gameAction(theronPutDerangementCounter()));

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
                                            if (actor == null || actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                                return;
                                            }
                                            StandardGameActions.payBlood(actor, 1);
                                            action.targetMinion()
                                                    .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && !t.isAnyContested())
                                                    .ifPresent(target -> target.set(Attributes.LOCKED, true));
                                        })
                                        .build())
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            UUID ctrlId = av.controllerId();
                                            return av.game().views()
                                                    .filter(target -> !target.isAnyContested()
                                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && !target.optionalBoolean(Attributes.LOCKED, false)
                                                            && isVampire().test(av.game(), target)
                                                            && hasAnyActualTitle().test(av.game(), target)
                                                            && ctrlId != null
                                                            && !ctrlId.equals(target.controllerId()))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        readyWithBlood(1),
                                        (game, subject) -> subject != null
                                                && !subject.isAnyContested()
                                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                                && game.views().anyMatch(v ->
                                                        !v.isAnyContested()
                                                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                && !v.optionalBoolean(Attributes.LOCKED, false)
                                                                && isVampire().test(game, v)
                                                                && hasAnyActualTitle().test(game, v)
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
                                .subjectScope(TriggerSubjectScope.SELF)
                                .matchSubject(true)
                                .effect((game, trigger, source) -> trigger.subject(game)
                                        .filter(v -> !v.isAnyContested()
                                                && !CombatModifier.isPermanentSuppressed(game, v))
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
                        .gameAction(thomasSteedSearchMeleeWeapon()));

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
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot NEC")
                        .providedGameAction(thomassoUnlockLaibonBlood()));

        add(cards, CardBuilder.create("201370")
                        .name("Thucimia (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("for pro CEL DEM OBF QUI")
                        .bloodCursed()
                        .attributeEffect(thucimiaPlusOneHandSize())
                        .providedGameAction(thucimiaBleedHandSizeBoost()));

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
                        .strength(2)
                        .gameAction(titusStealEquipmentAction()));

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
                        .disciplines("ani obf pre")
                        .providedGameAction(tobyAnarchBleedBoost()));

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
                                .allowOutOfTurn()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, provider)
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                            || game.view().currentWindow() == GameWindow.PAY_COST
                                            || game.view().currentGameAction().isPresent()) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.TOMMASO_END_COMBAT_ROUND, -1) == round) {
                                        return false;
                                    }
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (combat == null || combat.step() != CombatStep.BEFORE_RANGE
                                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())) {
                                        return false;
                                    }
                                    return isControlledWraithOrZombie(game, combat.actingMinion(), subject.id())
                                            || isControlledWraithOrZombie(game, combat.defendingMinion(), subject.id());
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(tommaso -> {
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
                        .disciplines("ani for qui OBF POT")
                        .providedGameAction(topazPreyEquipSwap()));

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
                                        && !subject.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, subject)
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
                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                        .build())
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, provider)
                                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && subject != null
                                        && !subject.id().equals(provider.id())
                                        && hasAnyActualTitle().test(game, subject)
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
                        .disciplines("mar def")
                        .gameAction(travisTransferBloodToImbued()));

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
                        .strength(2)
                        .trigger(troglodytiaMasterPlayedTrigger())
                        .providedGameAction(troglodytiaPeekHand()));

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
                        .disciplines("AUS DEM DOM OBF POT")
                        .actionModifier(tryphosaMalkavianBleedStealth())
                        .costModifier(tryphosaMalkavianBleedBloodCost()));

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
                                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, provider)
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    ReferendumView ref = game.view().currentReferendum()
                                            .filter(r -> r.state() == ReferendumState.POLLING)
                                            .filter(r -> !r.optionalBoolean(Attributes.AUTO_PASSED, false))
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
                                    game.view().set(Attributes.LAST_REVEALED_CARD, top.id());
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
                                    if (top.card().isVampire() && topCap > tubaraoCap) {
                                        ref.addMinionBonusVotes(tubarao.id(), 1);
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

private static final String TYLER_ONCE_PER_TURN = "201397:once_per_turn";

    private static ActionModifier cannotPerformActions(String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String actionDefId) {
                return source.id().equals(actingMinion.id()) ? Optional.of(message) : Optional.empty();
            }

            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id()) ? Optional.of(message) : Optional.empty();
            }
        };
    }

    private static boolean isPreResolutionBleedAction(Game game, ActionView action) {
        if (action == null || action.actionKind() != ActionKind.BLEED
                || game.view().currentCombat().isPresent()) {
            return false;
        }
        ActionState st = action.state();
        return st == ActionState.DECLARED
                || st == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || st == ActionState.MODIFY_ACTION
                || st == ActionState.SELECT_BLOCKERS
                || st == ActionState.BLOCK_ATTEMPT
                || st == ActionState.BLOCKS_DECLINED;
    }

    private static boolean isNotInCancelOrPayCostWindow(Game game) {
        GameWindow w = game.view().currentWindow();
        return w != GameWindow.CANCEL_WINDOW
                && w != GameWindow.PAY_COST
                && game.view().currentGameAction().isEmpty();
    }

    private static List<UUID> findBishopCandidates(Game game, View tobias) {
        UUID ctrlId = tobias.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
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
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(tabitha.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> hasActualTitle(Title.ARCHBISHOP).test(game, v))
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
        UUID ctrlId = self.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(self.id()))
                .filter(v -> !Objects.equals(ctrlId, v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findReadyYoungerVampires(Game game, View ref) {
        int cap = ref.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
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
                List<Optional<UUID>> targetIds = List.of(
                        action.optionalId(Attributes.TARGET_MINION),
                        action.optionalId(Attributes.TARGET_MINION_2),
                        action.optionalId(Attributes.TARGET),
                        action.optionalId(Attributes.TARGET_CARD));
                boolean matches = targetIds.stream()
                        .flatMap(Optional::stream)
                        .filter(game::hasView)
                        .map(game::getView)
                        .anyMatch(t -> isMinion().test(game, t)
                                && !t.id().equals(blocker.id())
                                && ctrlId.equals(t.optionalId(Attributes.CONTROLLER).orElse(null)));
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
     * Builds the referendum-cancel ability of {@code T.J.} ({@code 201334}): lock and burn 2 blood
     * to cancel a referendum called by a titled Camarilla vampire (usable while in torpor per
     * {@code [LSJ 20011022]}, requires unlocked and at least 2 blood per {@code [ANK 20200508-2]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tjCancelReferendum() {
        return GameActionDefinitionBuilder.create("201334:cancel_referendum")
                .name("T.J.: Lock and Burn 2 Blood to Cancel Camarilla Titled Referendum")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || !isNotInCancelOrPayCostWindow(game)) {
                        return false;
                    }
                    Region reg = provider.optionalEnum(Attributes.REGION, Region.class, null);
                    if (reg != Region.READY && reg != Region.TORPOR) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || ref.optionalBoolean(Attributes.AUTO_PASSED, false)) {
                        return false;
                    }
                    ReferendumState st = ref.state();
                    if (st != ReferendumState.PRE_POLLING && st != ReferendumState.POLLING) {
                        return false;
                    }
                    View caller = ref.callingMinion().orElse(null);
                    return caller != null
                            && isVampire().test(game, caller)
                            && hasSect(Sect.CAMARILLA).test(game, caller)
                            && hasAnyActualTitle().test(game, caller);
                })
                .evaluate((game, av) -> av.provider().ifPresent(tj -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || tj.optionalBoolean(Attributes.LOCKED, false)
                            || tj.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    tj.set(Attributes.LOCKED, true);
                    StandardGameActions.payBlood(tj, 2);
                    ref.cancel(tj.controllerId());
                }));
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
                        .description("Choose a ready archbishop you control with at least 1 blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(tab -> findControlledArchbishopsWithBlood(av.game(), tab))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && isNotInCancelOrPayCostWindow(game)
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
                        .description("Choose a master card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .hand().stream()
                                .filter(CryptCardsT::isMasterCard)
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose an opposing ready minion to enter combat with")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.id().equals(actor.id()))
                                .filter(v -> !Objects.equals(actor.controllerId(),
                                        v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isMinion().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && game.view().currentGameAction().isEmpty()
                                && game.view().player(actor.controllerId()).hand().stream()
                                        .anyMatch(CryptCardsT::isMasterCard)
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.id().equals(actor.id())
                                        && !Objects.equals(actor.controllerId(),
                                                v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && isMinion().test(game, v))))
                .evaluate((game, av) -> av.subject().ifPresent(actor -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(id -> game.getView(id, CardView.class))
                        .ifPresent(masterCard -> {
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            String defId = masterCard.optionalString(Attributes.CARD_ID).orElse(null);
                            ctrl.discardCard(masterCard);
                            ctrl.enqueueDrawContext(DrawContext.discardReplacement(masterCard.id(), defId));
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                        })));
    }

    /**
     * Builds the Salubri combat strike restriction of {@code Tanginé} ({@code 201339}): when in
     * combat with a Salubri, Tanginé cannot strike except to dodge or end combat.
     *
     * @return configured {@link CombatModifier}
     */
    private static CombatModifier tangineSalubriStrikeRestriction() {
        return new CombatModifier() {
            @Override
            public Optional<String> strikeDeclarationProhibitionReason(
                    Game game, CombatView combat, View source, View striker, StrikeCandidate candidate) {
                if (!source.id().equals(striker.id()) || candidate == null) {
                    return Optional.empty();
                }
                if (candidate.kind() == StrikeKind.DODGE
                        || candidate.kind() == StrikeKind.COMBAT_ENDS
                        || candidate.kind() == StrikeKind.NONE) {
                    return Optional.empty();
                }
                UUID oppId = combat.opposingMinionId(striker.id());
                if (oppId == null || !game.hasView(oppId)) {
                    return Optional.empty();
                }
                View opp = game.getView(oppId);
                if (isVampire().test(game, opp) && hasClan("Salubri").test(game, opp)) {
                    return Optional.of("Tangin\u00e9 cannot strike a Salubri except to dodge or end combat");
                }
                return Optional.empty();
            }
        };
    }

    private static List<UUID> findTangineDamageTargets(Game game, View tangine) {
        UUID ctrlId = tangine.controllerId();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> !v.id().equals(tangine.id()))
                .filter(v -> !Objects.equals(ctrlId, v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> {
                    if (isMinion().test(game, v)) {
                        return v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && (!isVampire().test(game, v) || !hasClan("Salubri").test(game, v));
                    }
                    return v.optionalCard()
                            .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                            .orElse(false);
                })
                .map(View::id)
                .toList();
    }

    /**
     * Builds the directed 1-damage action of {@code Tanginé} ({@code 201339}): inflict 1 damage
     * on any non-Salubri minion or retainer as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tangineInflictDamageAction() {
        String actionId = "201339:inflict_damage";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Tangin\u00e9: Inflict 1 Damage on Non-Salubri Minion or Retainer (D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .ifPresent(target -> {
                                    if (isMinion().test(game, target)) {
                                        CryptCardHelpers.applyOneDamageToMinion(game, target);
                                    } else {
                                        int life = target.optionalInteger(Attributes.LIFE, 0);
                                        if (life <= 1) {
                                            target.set(Attributes.LIFE, 0);
                                            target.burn(Region.ASH_HEAP);
                                        } else {
                                            target.set(Attributes.LIFE, life - 1);
                                        }
                                        game.reconcile();
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a non-Salubri minion or retainer to inflict 1 damage")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.IN_PLAY)
                        .candidates(av -> av.subject()
                                .map(t -> findTangineDamageTargets(av.game(), t))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && game.view().currentGameAction().isEmpty()
                                && !findTangineDamageTargets(game, actor).isEmpty()));
    }

    /**
     * Builds the global cost surcharge of {@code Tarautas} ({@code 201342}): while Tarautas is
     * ready, {@code Blood Doll} ({@code 100199}) and {@code Minion Tap} ({@code 101217}) cost an
     * additional pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier tarautasBloodDollMinionTapSurcharge() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null
                        || ctx.actionType() == GameActionType.USE
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(ctx.game(), source)) {
                    return CostDelta.ZERO;
                }
                String cid = ctx.card().id();
                return ("100199".equals(cid) || "101217".equals(cid))
                        ? CostDelta.pool(1)
                        : CostDelta.ZERO;
            }
        };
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
                            boolean oppVampire = isVampire().test(game, opponent);
                            int available = oppVampire
                                    ? opponent.optionalInteger(Attributes.BLOOD, 0)
                                    : opponent.optionalInteger(Attributes.LIFE, 0);
                            if (available >= 1) {
                                if (oppVampire) {
                                    StandardGameActions.payBlood(opponent, 1);
                                } else {
                                    int remaining = available - 1;
                                    opponent.set(Attributes.LIFE, remaining);
                                    if (remaining <= 0) {
                                        if (isImbued().test(game, opponent)) {
                                            game.queue().push(Events.changeMinionRegion(
                                                    opponent.id(), Region.INCAPACITATED,
                                                    RegionChangeCause.ZERO_LIFE));
                                        } else {
                                            opponent.burn(Region.ASH_HEAP);
                                        }
                                    }
                                }
                                StandardGameActions.gainBloodCapped(striker, 1);
                            }
                        })
                        .build());
    }

    /**
     * Builds the {@code -4} capacity modifier for {@code Tariq, The Silent} ({@code 201344} base
     * and {@code 201345} ADV when not merged): while Tariq is controlled and not merged, he gets
     * {@code -4} capacity.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect tariqCapacityReduction() {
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
                if (host == null || !host.isInPlay()
                        || host.isAnyContested()
                        || (host.game() != null && CombatModifier.isPermanentSuppressed(host.game(), host))) {
                    return value;
                }
                if (host.optionalBoolean(Attributes.MERGED, false)) {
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
     * Builds the merged Justicar title effect of {@code Tegyrius, Vizier (ADV)} ({@code 201353}):
     * grants {@link Title#JUSTICAR} while merged, uncontested, unsuppressed, and Camarilla.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect tegyriusAdvMergedJusticarEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.TITLE;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || !host.isInPlay()
                        || host.isAnyContested()
                        || !host.optionalBoolean(Attributes.MERGED, false)
                        || (host.game() != null && CombatModifier.isPermanentSuppressed(host.game(), host))
                        || host.enumValue(Attributes.SECT, Sect.class).value() != Sect.CAMARILLA) {
                    return value;
                }
                return (value != null ? value : Value.of((String) null))
                        .alter(Title.JUSTICAR.name(), "Tegyrius, Vizier (ADV) [MERGED]: Banu Haqim Justicar");
            }
        };
    }

    /**
     * Builds the polling-step vote ability provided by ready {@code Tegyrius, Vizier (ADV)}
     * ({@code 201353}): each Camarilla Banu Haqim can burn 1 blood (once per referendum) to get
     * {@code +1} vote during the polling step of any referendum.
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
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !isReady().test(game, subject)
                            || subject.isAnyContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                            || !hasClan("Banu Haqim").test(game, subject)
                            || !hasSect(Sect.CAMARILLA).test(game, subject)
                            || !isNotInCancelOrPayCostWindow(game)) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum()
                            .filter(r -> r.state() == ReferendumState.POLLING)
                            .filter(r -> !r.optionalBoolean(Attributes.AUTO_PASSED, false))
                            .orElse(null);
                    if (ref == null) {
                        return false;
                    }
                    UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (ctrlId == null || !Optional.of(ctrlId).equals(ref.impulsePlayerId())) {
                        return false;
                    }
                    return !ref.id().toString().equals(
                            subject.optionalString(Attributes.TEGYRIUS_ADV_VOTE_USED_REF).orElse(null));
                })
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    if (vamp.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(vamp, 1);
                    vamp.set(Attributes.TEGYRIUS_ADV_VOTE_USED_REF, ref.id().toString());
                    ref.addMinionBonusVotes(vamp.id(), 1);
                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    /**
     * Builds the referendum vote bonus of {@code Tegyrius, Vizier (G6)} ({@code 201654}): while
     * {@code Victoria Ash} is in controller's ready region, Tegyrius gets {@code +2} votes.
     *
     * @return configured {@link ReferendumModifier}
     */
    private static ReferendumModifier tegyriusG6VictoriaAshVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(game, source)) {
                    return 0;
                }
                UUID ctrlId = source.optionalId(Attributes.CONTROLLER).orElse(null);
                if (ctrlId == null) {
                    return 0;
                }
                boolean hasVictoria = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isVampire().test(game, v)
                                && v.optionalCard()
                                        .map(c -> "201444".equals(c.id()) || "201619".equals(c.id())
                                                || (c.name() != null && c.name().startsWith("Victoria Ash")))
                                        .orElse(false));
                return hasVictoria ? 2 : 0;
            }
        };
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
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && !subject.isAnyContested()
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
                            game.view().setEdgeHolder(tereza.controllerId());
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose the Methuselah controlling the Edge")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(t -> findOtherEdgeHolder(av.game(), t))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && game.view().currentGameAction().isEmpty()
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
                            action.targetMinion()
                                    .filter(t -> t.isInPlay()
                                            && !t.isAnyContested()
                                            && t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .ifPresent(target -> {
                                        if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                            StandardGameActions.payBlood(target, 1);
                                            StandardGameActions.gainBloodCapped(terrell, 1);
                                        }
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready younger vampire to steal 1 blood from")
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
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && !findReadyYoungerVampires(game, actor).isEmpty()));
    }

    private static List<UUID> findTerrifistoAgainstVampires(Game game, ReferendumView ref) {
        if (ref == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> ref.hasMinionVotedOrCastBallotAgainst(v.id()))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the post-tally damage ability of {@code Terrifisto} ({@code 201358}): during a
     * referendum he called, once results are tallied, burn 1 blood to inflict 2 damage on a ready
     * vampire who cast votes or ballots against the referendum.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder terrifistoPostTallyDamage() {
        return GameActionDefinitionBuilder.create("201358:post_tally_damage")
                .name("Terrifisto: Burn 1 Blood to Inflict 2 Damage on Against Voter")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire who voted or cast ballots against the referendum")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().view().currentReferendum()
                                .map(ref -> findTerrifistoAgainstVampires(av.game(), ref))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (subject == null
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, subject)
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                            || !isNotInCancelOrPayCostWindow(game)) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POST_REFERENDUM
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || ref.optionalBoolean(Attributes.TERRIFISTO_POST_TALLY_USED, false)
                            || !Optional.of(subject.id()).equals(ref.callingMinionId())) {
                        return false;
                    }
                    UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (ctrlId == null || !Optional.of(ctrlId).equals(ref.impulsePlayerId())) {
                        return false;
                    }
                    return !findTerrifistoAgainstVampires(game, ref).isEmpty();
                })
                .evaluate((game, av) -> av.subject().ifPresent(terrifisto -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || terrifisto.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !t.isAnyContested()
                                    && ref.hasMinionVotedOrCastBallotAgainst(t.id()))
                            .ifPresent(target -> {
                                StandardGameActions.payBlood(terrifisto, 1);
                                ref.set(Attributes.TERRIFISTO_POST_TALLY_USED, true);
                                ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                                CryptCardHelpers.applyOneDamageToMinion(game, target);
                                if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                    CryptCardHelpers.applyOneDamageToMinion(game, target);
                                }
                            });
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
                            View actor = action.actingMinion();
                            if (actor == null || actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(actor, 1);
                            action.targetCard()
                                    .filter(t -> t.isInPlay() && !t.isAnyContested())
                                    .ifPresent(target -> {
                                        target.burn(Region.ASH_HEAP);
                                        game.reconcile();
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a location to burn")
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && game.view().currentGameAction().isEmpty()
                                && game.views().anyMatch(v ->
                                        v.isInPlay()
                                                && !v.isAnyContested()
                                                && v.optionalCard().map(Card::isLocation).orElse(false))));
    }

    private static void sendTheoAdvReferendumCallerToTorpor(Game game, ReferendumView ref) {
        ref.callingMinionId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(View::isInPlay)
                .ifPresent(caller -> game.queue().push(Events.changeMinionRegion(
                        caller.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT)));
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
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> "201363".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .toList()
                                .forEach(View::burn))
                        .resolveFailed(CryptCardsT::sendTheoAdvReferendumCallerToTorpor)
                        .resolveCancelled(CryptCardsT::sendTheoAdvReferendumCallerToTorpor))
                .assignable(isVampire())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && !subject.isAnyContested()
                        && isReadyAndUnlocked().test(game, subject)
                        && hasActualTitle(Title.JUSTICAR, Title.INNER_CIRCLE).test(game, subject)
                        && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && v.optionalCard().map(Card::isGehenna).orElse(false)));
    }

    private static TriggerDefinitionBuilder theoBellForbidBloodHuntTrigger() {
        return TriggerDefinitionBuilder.create("201362:no_blood_hunt_with_prince_or_justicar")
                .name("Theo Bell: No Blood Hunt While Controlling Ready Prince or Justicar")
                .onBloodHuntStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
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
                                            && !v.isAnyContested()
                                            && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && CardRequirements.isVampire().test(game, v)
                                            && hasActualTitle(Title.PRINCE, Title.JUSTICAR).test(game, v));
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
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .ifPresent(target -> target.set(
                                        THERON_DERANGEMENT_COUNTERS,
                                        target.optionalInteger(THERON_DERANGEMENT_COUNTERS, 0) + 1))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire to put a derangement counter on")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isAnyContested())
                                .filter(v -> isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && game.view().currentGameAction().isEmpty()));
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

    private static List<UUID> findControlledLaibonWithBlood(Game game, View thomasso) {
        UUID ctrlId = thomasso.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(thomasso.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasSect(Sect.LAIBON).test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the unlock-phase blood-move ability of {@code Thomasso Ghiberti} ({@code 201369}):
     * during controller's unlock phase, move 1 blood from a controlled Laibon to Thomasso.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder thomassoUnlockLaibonBlood() {
        String actionId = "201369:unlock_laibon_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Thomasso Ghiberti: Move 1 Blood from Controlled Laibon to Thomasso")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready Laibon you control with at least 1 blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(t -> findControlledLaibonWithBlood(av.game(), t))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && isNotInCancelOrPayCostWindow(game)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !provider.isUsedThisTurn(actionId)
                        && !findControlledLaibonWithBlood(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(thomasso -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(laibon -> {
                            if (laibon.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(laibon, 1);
                                StandardGameActions.gainBloodCapped(thomasso, 1);
                                thomasso.markUsedThisTurn(actionId);
                            }
                        })));
    }

    /**
     * Builds the passive {@code +1} hand size effect of {@code Thucimia} ({@code 201370}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect thucimiaPlusOneHandSize() {
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.HAND_SIZE;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (provider == null || host == null
                        || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || provider.isAnyContested()
                        || (provider.game() != null && CombatModifier.isPermanentSuppressed(provider.game(), provider))
                        || !host.id().equals(provider.controllerId())) {
                    return value;
                }
                int base = CryptCardHelpers.parseIntSafe(value != null ? value.value() : null, 7);
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "+1 hand size from Thucimia");
            }
        };
    }

    /**
     * Builds the bleed-action ability of {@code Thucimia} ({@code 201370}): during a bleed action
     * before Action Resolution ({@code [ANK 20231124]}), give controller {@code -2} hand size until
     * their next unlock phase to get {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder thucimiaBleedHandSizeBoost() {
        return GameActionDefinitionBuilder.create("201370:bleed_hand_size_boost")
                .name("Thucimia: -2 Hand Size Until Next Unlock for +1 Bleed")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || subject == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || !subject.id().equals(provider.controllerId())
                            || !isNotInCancelOrPayCostWindow(game)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && isPreResolutionBleedAction(game, action);
                })
                .evaluate((game, av) -> av.provider().ifPresent(thucimia -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    PlayerView ctrl = game.view().player(thucimia.controllerId());
                    ctrl.set(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK,
                            ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0) - 2);
                    action.set(Attributes.BLEED_AMOUNT,
                            action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                }));
    }

    /**
     * Builds the unlock-phase library-peek ability of {@code Tiberius, The Scandalmonger}
     * ({@code 201371}): if Tiberius is ready during controller's unlock phase, look at the top card
     * in controller's prey's library (once per unlock phase).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tiberiusUnlockPeekPreyLibrary() {
        return GameActionDefinitionBuilder.create("201371:peek_prey_library")
                .name("Tiberius: Look at Top Card of Prey's Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || subject == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.TIBERIUS_PEEKED_UNLOCK, false)
                            || !isNotInCancelOrPayCostWindow(game)
                            || !subject.id().equals(provider.controllerId())
                            || !inPhase(Phase.UNLOCK).test(game, subject)
                            || !isActivePlayer().test(game, subject)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    PlayerView prey = ctrl != null && !ctrl.isOusted() ? ctrl.prey() : null;
                    return prey != null && !prey.isOusted() && !prey.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(tiberius -> {
                    PlayerView ctrl = game.view().player(tiberius.controllerId());
                    PlayerView prey = ctrl != null && !ctrl.isOusted() ? ctrl.prey() : null;
                    if (prey != null && !prey.isOusted() && !prey.library().isEmpty()) {
                        UUID topId = prey.library().getFirst().id();
                        tiberius.set(Attributes.TIBERIUS_PEEKED_UNLOCK, true);
                        tiberius.set(Attributes.TIBERIUS_PEEKED_CARD, topId);
                        tiberius.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                        game.view().set(Attributes.LAST_REVEALED_CARD, topId);
                    }
                }));
    }

    private static List<UUID> findTitusStealableEquipment(Game game, View titus) {
        PlayerView ctrl = game.view().player(titus.controllerId());
        if (ctrl == null || ctrl.isOusted()) {
            return List.of();
        }
        PlayerView pred = ctrl.predator();
        PlayerView prey = ctrl.prey();
        UUID predId = pred != null && !pred.isOusted() ? pred.id() : null;
        UUID preyId = prey != null && !prey.isOusted() ? prey.id() : null;
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> v.optionalCard()
                        .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .filter(v -> v.attachedTo()
                        .filter(host -> host.isInPlay() && isMinion().test(game, host))
                        .map(host -> {
                            UUID hostCtrl = host.optionalId(Attributes.CONTROLLER).orElse(null);
                            return hostCtrl != null && (hostCtrl.equals(predId) || hostCtrl.equals(preyId));
                        })
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the directed equipment-steal action of {@code Titus Camille} ({@code 201374}): steal
     * equipment from a minion controlled by controller's predator or prey as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder titusStealEquipmentAction() {
        String actionId = "201374:steal_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Titus Camille: Steal Equipment from Predator or Prey Minion (D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View titus = action.actingMinion();
                            action.targetCard()
                                    .filter(eq -> eq.isInPlay() && !eq.isAnyContested())
                                    .filter(eq -> findTitusStealableEquipment(game, titus).contains(eq.id()))
                                    .ifPresent(eq -> {
                                        eq.attachedTo().ifPresent(oldHost -> oldHost.detachView(eq));
                                        eq.set(Attributes.CONTROLLER, titus.controllerId());
                                        titus.attachView(eq);
                                        game.reconcile();
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an equipment on a predator or prey minion to steal")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.subject()
                                .map(t -> findTitusStealableEquipment(av.game(), t))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && game.view().currentGameAction().isEmpty()
                                && !findTitusStealableEquipment(game, actor).isEmpty()));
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
                        .resolveAction((game, action) -> {
                            View tobias = action.actingMinion();
                            action.targetMinion()
                                    .filter(t -> findBishopCandidates(game, tobias).contains(t.id()))
                                    .ifPresent(target -> {
                                        target.set(Attributes.TITLE, Title.BISHOP);
                                        game.checkTitleContest(target);
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another non-titled Sabbat vampire you control with capacity 6 or more")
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
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && !findBishopCandidates(game, actor).isEmpty()));
    }

    /**
     * Builds the bleed-boost ability of {@code Toby} ({@code 201376}): during a bleed action before
     * Action Resolution ({@code [ANK 20231124]}), burn 1 blood (usable locked or in torpor per
     * {@code [ANK 20220705] [LSJ 20100705]}) to give an acting anarch {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder tobyAnarchBleedBoost() {
        return GameActionDefinitionBuilder.create("201376:anarch_bleed_boost")
                .name("Toby: Burn 1 Blood to Give Acting Anarch +1 Bleed")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || !isNotInCancelOrPayCostWindow(game)) {
                        return false;
                    }
                    Region reg = provider.optionalEnum(Attributes.REGION, Region.class, null);
                    if (reg != Region.READY && reg != Region.TORPOR) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (!isPreResolutionBleedAction(game, action)) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return actor != null && hasSect(Sect.ANARCH).test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(toby -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (toby.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(toby, 1);
                        action.set(Attributes.BLEED_AMOUNT,
                                action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                    }
                }));
    }

    /**
     * Cost modifier for {@code Tom} ({@code 201378}): cards that require Sanguinus ({@code [san]})
     * cost Tom 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier tomSanguinusSurcharge() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || !source.id().equals(ctx.payingMinion().id())
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(ctx.game(), source)) {
                    return CostDelta.ZERO;
                }
                String san = ctx.card().get(Disciplines.SANGUINUS);
                return (san != null && !san.isBlank())
                        ? CostDelta.blood(1)
                        : CostDelta.ZERO;
            }
        };
    }

    private static List<UUID> findPreyHandEquipment(Game game, View topaz) {
        PlayerView ctrl = game.view().player(topaz.controllerId());
        PlayerView prey = ctrl != null && !ctrl.isOusted() ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return prey.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    /**
     * Builds the equip-replacement ability of {@code Topaz} ({@code 201382}): after successfully
     * equipping from controller's hand (including non-normal equips such as Concealed Weapon per
     * {@code [PIB 20150105-2]}), look at prey's hand and optionally take an equipment from it
     * instead without paying its costs or requirements ({@code [LSJ 20080702-4]}), discarding the
     * original equipment card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder topazPreyEquipSwap() {
        return GameActionDefinitionBuilder.create("201382:prey_equip_swap")
                .name("Topaz: Look at Prey's Hand and Optionally Swap Equipment")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an equipment card from your prey's hand to take instead (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(0, 1)
                        .candidates(av -> av.provider()
                                .map(t -> findPreyHandEquipment(av.game(), t))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || !isNotInCancelOrPayCostWindow(game)) {
                        return false;
                    }
                    UUID origId = provider.optionalId(Attributes.TOPAZ_EQUIP_ORIGINAL_CARD).orElse(null);
                    if (origId == null || !game.hasView(origId)) {
                        return false;
                    }
                    View orig = game.getView(origId);
                    if (!orig.isInPlay() || !Optional.of(provider.id()).equals(orig.attachedToId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    PlayerView prey = ctrl != null && !ctrl.isOusted() ? ctrl.prey() : null;
                    return prey != null && !prey.isOusted();
                })
                .evaluate((game, av) -> av.provider().ifPresent(topaz -> {
                    UUID origId = topaz.optionalId(Attributes.TOPAZ_EQUIP_ORIGINAL_CARD).orElse(null);
                    topaz.set(Attributes.TOPAZ_EQUIP_ORIGINAL_CARD, (String) null);
                    PlayerView ctrl = game.view().player(topaz.controllerId());
                    PlayerView prey = ctrl != null && !ctrl.isOusted() ? ctrl.prey() : null;
                    if (prey == null || prey.isOusted()) {
                        return;
                    }
                    String peekCsv = prey.hand().stream()
                            .map(c -> c.id().toString())
                            .collect(Collectors.joining(","));
                    topaz.set(Attributes.TOPAZ_PEEKED_HAND, peekCsv);
                    topaz.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                    topaz.set(Attributes.PRIVATE_PEEK_HAND_TARGET, prey.id());

                    UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (chosenId != null && game.hasView(chosenId) && origId != null && game.hasView(origId)) {
                        View chosen = game.getView(chosenId);
                        View orig = game.getView(origId);
                        boolean isPreyHandEquipment = chosen.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                && prey.id().equals(chosen.ownerId())
                                && chosen.optionalCard()
                                        .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false);
                        if (isPreyHandEquipment && orig.isInPlay()
                                && Optional.of(topaz.id()).equals(orig.attachedToId())) {
                            topaz.detachView(orig);
                            orig.moveTo(Region.ASH_HEAP);
                            chosen.set("topazSwappedIn", true);
                            chosen.moveTo(Region.IN_PLAY);
                            chosen.set("topazSwappedIn", (String) null);
                            chosen.set(Attributes.CONTROLLER, ctrl.id());
                            topaz.attachView(chosen);
                            ctrl.reconcile();
                            prey.reconcile();
                            game.reconcile();
                            GameEventHandler.enqueueDrawToHandSize(game, prey.id());
                        }
                    }
                }));
    }

    private static TriggerDefinitionBuilder toriLongwoodActedTrigger() {
        return TriggerDefinitionBuilder.create("201383:record_acted")
                .name("Tori Longwood: Record Action Performed This Turn")
                .onActionDeclared()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                        .ifPresent(tori -> tori.set(TORI_ACTED_THIS_TURN, true)));
    }

    private static TriggerDefinitionBuilder toriLongwoodPostMinionLockTrigger() {
        return TriggerDefinitionBuilder.create("201383:post_minion_lock")
                .name("Tori Longwood: Lock After Minion Phase If Did Not Act")
                .onPhaseEnd(Phase.MINION)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(tori -> {
                            UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                            if (activeId == null
                                    || !activeId.equals(tori.optionalId(Attributes.CONTROLLER).orElse(null))
                                    || tori.optionalBoolean(TORI_ACTED_THIS_TURN, false)) {
                                return;
                            }
                            tori.set(Attributes.LOCKED, true);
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
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                        && game.view().phase() == Phase.MINION)
                .evaluate((game, av) -> av.provider().ifPresent(torvus -> {
                    if (torvus.controllerId().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        game.view().clearEdge();
                        torvus.set(Attributes.LOCKED, false);
                    }
                }));
    }

    private static List<UUID> findAttachedConvictions(View imbued) {
        return imbued.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && v.optionalCard()
                                .map(c -> "Conviction".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findControlledUncontrolledImbued(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.uncontrolled().stream()
                .filter(c -> c.optionalCard().map(Card::isImbued).orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the conviction-powered blood-transfer action of {@code Travis "Traveler72" Miller}
     * ({@code 201386}): {@code +1} stealth action costing 1 announced conviction
     * ({@code [RTR 20111202]}) to move 2 blood from the blood bank to an uncontrolled imbued you
     * control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder travisTransferBloodToImbued() {
        String actionId = "201386:transfer_blood_uncontrolled_imbued";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Travis: Burn 1 Conviction to Move 2 Blood to Uncontrolled Imbued (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View travis = action.actingMinion();
                            View conv = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> c.isInPlay()
                                            && Optional.of(travis.id()).equals(c.attachedToId()))
                                    .orElse(null);
                            View target = action.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(u -> u.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                            && travis.controllerId().equals(u.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && u.optionalCard().map(Card::isImbued).orElse(false))
                                    .orElse(null);
                            if (conv == null || target == null) {
                                return;
                            }
                            travis.detachView(conv);
                            conv.burn(Region.ASH_HEAP);
                            target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 2);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a conviction on Travis to burn as the cost of this action")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.subject()
                                .map(CryptCardsT::findAttachedConvictions)
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose an imbued in your uncontrolled region to receive 2 blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject()
                                .map(t -> findControlledUncontrolledImbued(av.game(), t.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isImbued())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && game.view().currentGameAction().isEmpty()
                                && !findAttachedConvictions(actor).isEmpty()
                                && !findControlledUncontrolledImbued(game, actor.controllerId()).isEmpty()));
    }

    /**
     * Builds the master-play trigger of {@code Troglodytia} ({@code 201387}): arms optional hand
     * peek on the Methuselah who played a master card (after immediate replacement draw, or without
     * replacement if delayed per {@code [ANK 20180512]}).
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder troglodytiaMasterPlayedTrigger() {
        return TriggerDefinitionBuilder.create("201387:master_played_arm")
                .name("Troglodytia: Arm Hand Peek After Master Card Played")
                .onCardPlayed()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(trog -> {
                            if (context.gameActionType().orElse(null) != GameActionType.MASTER) {
                                return;
                            }
                            context.actingPlayerId().ifPresent(pid ->
                                    trog.set(Attributes.TROGLODYTIA_MASTER_PEEK_TARGET, pid));
                        }));
    }

    /**
     * Builds the optional hand-peek ability of {@code Troglodytia} ({@code 201387}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder troglodytiaPeekHand() {
        return GameActionDefinitionBuilder.create("201387:peek_master_hand")
                .name("Troglodytia: Look at Master Player's Hand")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || !isNotInCancelOrPayCostWindow(game)) {
                        return false;
                    }
                    UUID targetId = provider.optionalId(Attributes.TROGLODYTIA_MASTER_PEEK_TARGET).orElse(null);
                    if (targetId == null) {
                        return false;
                    }
                    PlayerView target = game.view().player(targetId);
                    return target != null && !target.isOusted();
                })
                .evaluate((game, av) -> av.provider().ifPresent(trog -> {
                    UUID targetId = trog.optionalId(Attributes.TROGLODYTIA_MASTER_PEEK_TARGET).orElse(null);
                    trog.set(Attributes.TROGLODYTIA_MASTER_PEEK_TARGET, (String) null);
                    if (targetId == null) {
                        return;
                    }
                    PlayerView target = game.view().player(targetId);
                    if (target == null || target.isOusted()) {
                        return;
                    }
                    String csv = target.hand().stream()
                            .map(c -> c.id().toString())
                            .collect(Collectors.joining(","));
                    trog.set(Attributes.TROGLODYTIA_PEEKED_HAND, csv);
                    trog.set(Attributes.PRIVATE_PEEK_VIEWER, trog.controllerId());
                    trog.set(Attributes.PRIVATE_PEEK_HAND_TARGET, target.id());
                }));
    }

    /**
     * Builds the global Malkavian bleed stealth aura of {@code Tryphosa} ({@code 201390}): while
     * Tryphosa is ready, any Malkavian's bleed actions get {@code +1} stealth.
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier tryphosaMalkavianBleedStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || action == null
                        || action.actionKind() != ActionKind.BLEED
                        || actingMinion == null
                        || !isVampire().test(game, actingMinion)
                        || !hasClan("Malkavian").test(game, actingMinion)) {
                    return 0;
                }
                return 1;
            }
        };
    }

    /**
     * Builds the global Malkavian bleed blood-cost aura of {@code Tryphosa} ({@code 201390}): while
     * Tryphosa is ready, any Malkavian's bleed actions cost 1 additional blood (not paid if the
     * action does not succeed per {@code [PIB 20121031]}).
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier tryphosaMalkavianBleedBloodCost() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.game() == null
                        || ctx.actionType() != GameActionType.ACTION
                        || ctx.payingMinion() == null
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(ctx.game(), source)) {
                    return CostDelta.ZERO;
                }
                boolean isActiveMalkavianBleed = ctx.game().view().currentAction()
                        .filter(a -> a.actionKind() == ActionKind.BLEED
                                && ctx.payingMinion().id().equals(a.actingMinionId()))
                        .isPresent();
                if (!isActiveMalkavianBleed
                        || !isVampire().test(ctx.game(), ctx.payingMinion())
                        || !hasClan("Malkavian").test(ctx.game(), ctx.payingMinion())) {
                    return CostDelta.ZERO;
                }
                return CostDelta.blood(1);
            }
        };
    }

    /**
     * Builds the end-of-minion-phase burn trigger of {@code Tupdog} ({@code 201393}): after the
     * end of your minion phase, burn ready Tupdog and move the top card of your crypt to your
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
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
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
                        .description("Choose an opposing ready minion to enter combat with")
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
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && !findOtherReadyMinions(game, actor).isEmpty()));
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
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && isNotInCancelOrPayCostWindow(game)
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
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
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
     * {@code +1} bleed during a bleed action before Action Resolution ({@code [ANK 20231124]})
     * (shares once-per-turn limit with {@link #tylerBurnBloodForVote()}).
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
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(TYLER_ONCE_PER_TURN)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !isNotInCancelOrPayCostWindow(game)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && isPreResolutionBleedAction(game, action);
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
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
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
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(tyler -> {
                            tyler.set(Attributes.LOCKED, false);
                            StandardGameActions.gainBloodCapped(tyler, 1);
                        }));
    }
}
