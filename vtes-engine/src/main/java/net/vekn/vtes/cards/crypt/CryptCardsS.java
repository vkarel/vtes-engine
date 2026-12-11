package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
import net.vekn.vtes.effects.combat.CombatCondition;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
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
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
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
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsS, 135 cards).
 */
public final class CryptCardsS {

    private CryptCardsS() {
    }

    /**
     * Registers part 1 of CryptCardsS (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201786")
                        .name("Saankal\u00e1xt (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus ANI DOM PRO")
                        .gameAction(saankalaxtStealEquipment()));

        add(cards, CardBuilder.create("201217")
                        .name("Sabine Lafitte (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pot tha")
                        .providedGameAction(sabineUnlockBloodAbility()));

        add(cards, CardBuilder.create("201218")
                        .name("Sabrina (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel pre"));

        add(cards, CardBuilder.create("201219")
                        .name("Sadie (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pro"));

        add(cards, CardBuilder.create("201220")
                        .name("Sahana (G4)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pre pro spi ANI")
                        .sterile());

        add(cards, CardBuilder.create("201221")
                        .name("Sahira Siraj (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ser tha"));

        add(cards, CardBuilder.create("201222")
                        .name("Saiz (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom"));

        add(cards, CardBuilder.create("201223")
                        .name("Sajid al Misbah (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("QUI")
                        .bloodCursed()
                        .actionModifier(CryptCardHelpers.cannotBlockOlderVampires())
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("201223", "qui", false)));

        add(cards, CardBuilder.create("201685")
                        .name("Sakhar (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom AUS FOR")
                        .gameAction(GameActionDefinitionBuilder.create("201685:search_equipment")
                                .name("Sakhar: Search Library for Equipment")
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            PlayerView actorPlayer = action.actingPlayer().orElse(null);
                                            if (actorPlayer == null) {
                                                return;
                                            }
                                            action.optionalId(Attributes.TARGET_CARD)
                                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                                                    .filter(v -> actorPlayer.id().equals(v.ownerId()))
                                                    .ifPresent(eq -> {
                                                        eq.moveTo(Region.HAND);
                                                        actorPlayer.reconcile();
                                                        actorPlayer.shuffle(actorPlayer.library());
                                                        game.reconcile();
                                                    });
                                        }))
                                .assignable(CardRequirements.isVampire())
                                .usable(CardRequirements.allOf(
                                        CardRequirements.inPhase(Phase.MINION),
                                        CardRequirements.isReadyAndUnlocked(),
                                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                && subject.controllerId().equals(v.ownerId())
                                                && v.optionalCard().map(c -> "Equipment".equals(c.get(Card.TYPE))).orElse(false))))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.LIBRARY)
                                        .candidates(actionView -> {
                                            UUID ctrlId = actionView.controllerId();
                                            return actionView.game().views()
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                            && ctrlId.equals(v.ownerId())
                                                            && v.optionalCard().map(c -> "Equipment".equals(c.get(Card.TYPE))).orElse(false))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())));

        add(cards, CardBuilder.create("201658")
                        .name("Saku Pihlajam\u00e4ki (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Helsinki")
                        .disciplines("for pro CEL POT PRE")
                        .combatEffect(CombatEffectDefinition.builder("201658:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .maneuverGrant(ManeuverGrant.builder("201658:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())));

        add(cards, CardBuilder.create("201771")
                        .name("Sakura, The Merciless (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot DOM OBL THA")
                        .path("Death and the Soul")
                        .providedGameAction(GameActionDefinitionBuilder.create("201771:unlock")
                                .name("Sakura: Burn 1 Blood to Unlock")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                                            || subject == null
                                            || !subject.id().equals(provider.controllerId())
                                            || !subject.id().equals(game.view().activePlayerId())) {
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
                                    return action.optionalCardId()
                                            .map(id -> game.cards().byId(id))
                                            .map(c -> "Death and the Soul".equalsIgnoreCase(c.get(Card.PATH)))
                                            .orElse(false);
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(sakura -> {
                                    StandardGameActions.payBlood(sakura, 1);
                                    sakura.set(Attributes.LOCKED, false);
                                    game.reconcile();
                                }))));

        add(cards, CardBuilder.create("201224")
                        .name("Salbatore Bokkengro (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pro CHI"));

        add(cards, CardBuilder.create("201225")
                        .name("Salinger (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Philadelphia")
                        .disciplines("tha CEL POT PRE")
                        .bleed(2)
                        .providedGameAction(CryptCardHelpers.enterCombatAction(
                                "201225", "Salinger: Enter Combat with a Lasombra or Tzimisce", 0, 0,
                                (actor, cand) -> isVampire().test(actor.game(), cand)
                                        && (hasClan("Lasombra").test(actor.game(), cand)
                                                || hasClan("Tzimisce").test(actor.game(), cand)))));

        add(cards, CardBuilder.create("201226")
                        .name("Salvador Garcia (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("pot pro CEL PRE"));

        add(cards, CardBuilder.create("201227")
                        .name("Salvatore Giovanni (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom NEC POT"));

        add(cards, CardBuilder.create("201228")
                        .name("Samantha (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ani tha CEL OBF PRO")
                        .actionModifier(CryptCardHelpers.interceptVsClan(1, false, false, "Lasombra"))
                        .attributeEffect(CryptCardHelpers.aggravatedHandDamage()));

        add(cards, CardBuilder.create("201229")
                        .name("Samat Ramal-Ra, Archon (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre ser tha OBF")
                        .cannotCallBloodHunt());

        add(cards, CardBuilder.create("201815")
                        .name("Samira (G7)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel pre tha OBF")
                        .referendumModifier(samiraForbidAgainstPrince()));

        add(cards, CardBuilder.create("201230")
                        .name("Sammy (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf pot"));

        add(cards, CardBuilder.create("201231")
                        .name("Samson (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom"));

        add(cards, CardBuilder.create("201232")
                        .name("Sandra White (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .trigger(sandraWhiteDiablerieTrigger()));

        add(cards, CardBuilder.create("201233")
                        .name("Sanjay Chakrabarti (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani CHI"));

        add(cards, CardBuilder.create("201234")
                        .name("Sanjo (G3)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .disciplines("abo chi ANI FOR"));

        add(cards, CardBuilder.create("201235")
                        .name("Santaleous (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS CEL DEM OBF")
                        .attributeEffect(santaleousHuntingGroundBleedEffect())
                        .providedGameAction(santaleousCancelMaster()));

        add(cards, CardBuilder.create("201236")
                        .name("Saqqaf, Keeper of the Grand Temple of Set (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel for OBF PRE SER")
                        .trigger(saqqafSerpentisPoolTrigger()));

        add(cards, CardBuilder.create("201237")
                        .name("Sarah Brando (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("CEL")
                        .actionModifier(directedTargetTitleStealth(
                                -1, Title.BISHOP, Title.ARCHBISHOP)));

        add(cards, CardBuilder.create("201238")
                        .name("Sarah Cobbler (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom THA"));

        add(cards, CardBuilder.create("201239")
                        .name("Sarah Raines (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for")
                        .combatEffect(sarahVsMageAllyCombat()));

        add(cards, CardBuilder.create("201240")
                        .name("Sargon (G2)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel dai obf pre")
                        .infernal()
                        .strength(2)
                        .trigger(sargonGainEdgeTrigger()));

        add(cards, CardBuilder.create("201241")
                        .name("Sarisha Veliku (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi dom ANI FOR"));

        add(cards, CardBuilder.create("201242")
                        .name("Sarrasine (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus nec ser OBF PRE")
                        .providedGameAction(sarrasineBurnEdgeMasterAction()));

        add(cards, CardBuilder.create("201243")
                        .name("Sarrasine (G2 ADV)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Sydney")
                        .disciplines("aus nec OBF PRE SER")
                        .advanced()
                        .providedGameAction(sarrasineAdvMergedCorruption()));

        add(cards, CardBuilder.create("201244")
                        .name("Sascha Vykos, The Angel of Caine (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ani dom AUS THA VIC")
                        .trigger(saschaTorporHandSizeTrigger())
                        .providedGameAction(saschaTorporHandSize()));

        add(cards, CardBuilder.create("201245")
                        .name("Sascha Vykos, The Angel of Caine (G2 ADV)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Washington")
                        .disciplines("ani dom AUS THA VIC")
                        .advanced()
                        .referendumModifier(CryptCardHelpers.mergedVoteBonus(1, true))
                        .trigger(saschaAdvOtherMasterDrawTrigger())
                        .providedGameAction(saschaAdvDrawAfterMaster()));

        add(cards, CardBuilder.create("201246")
                        .name("Sasha Miklos (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi"));
    }

    /**
     * Registers part 2 of CryptCardsS (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201247")
                        .name("Saul Meira (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("CHI DOM OBT POT")
                        .blackHand()
                        .providedGameAction(saulMeiraDiscardUnlock()));

        add(cards, CardBuilder.create("201248")
                        .name("Saulot, The Wanderer (G4)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dai AUS FOR OBE THA VAL")
                        .scarce()
                        .bleed(2)
                        .strength(2));

        add(cards, CardBuilder.create("201249")
                        .name("Saxum, Master of Slaves (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre FOR VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere"));

        add(cards, CardBuilder.create("201250")
                        .name("Sayshila (G4)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dem FOR MEL PRE"));

        add(cards, CardBuilder.create("201251")
                        .name("Scarlet Carson O'Toole (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pro CEL"));

        add(cards, CardBuilder.create("201252")
                        .name("Schuyler (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("tha"));

        add(cards, CardBuilder.create("201253")
                        .name("Scout Youngwood (G6)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("for qui MEL OBF PRE")
                        .providedGameAction(scoutUnlockLockPreyMinion())
                        .costModifier(scoutReactionCostSurcharge()));

        add(cards, CardBuilder.create("201254")
                        .name("Sean Andrews (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel"));

        add(cards, CardBuilder.create("201255")
                        .name("Sean Rycek (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dem"));

        add(cards, CardBuilder.create("201256")
                        .name("Sebastian Marley (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf pot ANI")
                        .strength(2));

        add(cards, CardBuilder.create("201257")
                        .name("S\u00e9bastien Goulet (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pre pro DOM OBF")
                        .costModifier(sebastienAllyRetainerDiscount())
                        .providedGameAction(sebastienBurnBloodForBleed()));

        add(cards, CardBuilder.create("201258")
                        .name("S\u00e9bastien Goulet (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pre pro DOM OBF")
                        .advanced()
                        .gameAction(sebastienAdvMergedStealAllyOrRetainer())
                        .actionModifier(CryptCardHelpers.stealthOnRecruitOrEmploy(1, false)));

        add(cards, CardBuilder.create("201259")
                        .name("Sela (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel obt POT PRE")
                        .bleed(2)
                        .trigger(selaArchbishopTrigger()));

        add(cards, CardBuilder.create("201260")
                        .name("Sela (G2 ADV)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Rome")
                        .disciplines("cel obt POT PRE")
                        .advanced()
                        .actionModifier(directedTargetTitleStealth(1, Title.BISHOP)));

        add(cards, CardBuilder.create("201261")
                        .name("Selena (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS DOM THA")
                        .blackHand()
                        .combatModifier(werewolfDamageAggravated()));

        add(cards, CardBuilder.create("201262")
                        .name("Selma the Repugnant (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cleveland")
                        .disciplines("ani for OBF POT")
                        .actionModifier(CryptCardHelpers.interceptVsClan(1, true, false, "Nosferatu"))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "selmaNosferatuIntercept", "+1 intercept blocking Nosferatu vampires")));

        add(cards, CardBuilder.create("201263")
                        .name("Sennadurek (G4)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom AUS NEC")
                        .scarce()
                        .blackHand());

        add(cards, CardBuilder.create("201264")
                        .name("Sennuwy, The Promoter (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi for"));

        add(cards, CardBuilder.create("201686")
                        .name("Seraphina (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(8)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel tha AUS DOM FOR")
                        .gameAction(GameActionDefinitionBuilder.create("201686:add_blood_or_life")
                                .name("Seraphina: Add 2 Blood or Life")
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                .filter(v -> v.isInPlay() && !v.isContested())
                                                .ifPresent(target -> {
                                                    if (CardRequirements.isVampire().test(game, target)) {
                                                        StandardGameActions.gainBlood(target, 2);
                                                    } else {
                                                        int startingLife = CryptCardHelpers.parseStartingLife(
                                                                target.optionalCard().orElse(null));
                                                        int curLife = target.optionalInteger(Attributes.LIFE, 0);
                                                        if (curLife < startingLife) {
                                                            target.set(Attributes.LIFE, Math.min(startingLife, curLife + 2));
                                                        }
                                                    }
                                                })))
                                .assignable(CardRequirements.isVampire())
                                .usable(CardRequirements.allOf(
                                        CardRequirements.inPhase(Phase.MINION),
                                        CardRequirements.isReadyAndUnlocked()))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(actionView -> {
                                            UUID ctrlId = actionView.controllerId();
                                            return actionView.game().views()
                                                    .filter(v -> v.isInPlay() && !v.isContested()
                                                            && ctrlId.equals(v.controllerId())
                                                            && CardRequirements.isMinion().test(actionView.game(), v))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())));

        add(cards, CardBuilder.create("201265")
                        .name("Seren Sukardi (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre OBF SER THA"));

        add(cards, CardBuilder.create("201266")
                        .name("Serenna the White (G6)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani dem AUS FOR OBE")
                        .scarce()
                        .providedGameAction(serennaReduceBleed()));

        add(cards, CardBuilder.create("201267")
                        .name("Sergei Voshkov, The Eye (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pro ANI AUS OBF POT")
                        .intercept(1)
                        .providedGameAction(sergeiBlockDiscardAction()));

        add(cards, CardBuilder.create("201662")
                        .name("Sergio Bueno (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Santo Domingo")
                        .disciplines("aus pot OBF PRE PRO")
                        .actionModifier(corruptedBlockerBloodOrLifeCost(1)));

        add(cards, CardBuilder.create("201772")
                        .name("Serhat Gunde, Combat Junkie (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for tha ANI OBF POT")
                        .path("Caine")
                        .combatEffect(CombatEffectDefinition.builder("201772:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .pressGrant(PressGrant.builder("201772:press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())));

        add(cards, CardBuilder.create("201268")
                        .name("Servius Marius Pustula (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf ANI CHI DOM OBT POT"));

        add(cards, CardBuilder.create("201269")
                        .name("Seterpenre (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS NEC OBF PRE SER")
                        .attributeEffect(seterpenreIgnoreDisciplineCapacityEffect())
                        .trigger(seterpenreEnterPlayTrigger())
                        .providedGameAction(seterpenreEnterPlayDisciplines()));

        add(cards, CardBuilder.create("201270")
                        .name("Sha-Ennu (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.REGENT)
                        .disciplines("obf tha ANI AUS CHI VIC")
                        .bleed(3));

        add(cards, CardBuilder.create("201271")
                        .name("Shaggydog (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani obf qui FOR PRO")
                        .blackHand()
                        .combatEffect(shaggydogFirstRoundPress()));

        add(cards, CardBuilder.create("201272")
                        .name("Shahara al-Rashwa (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre OBF SER"));

        add(cards, CardBuilder.create("201273")
                        .name("Shahid (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pro OBF POT"));

        add(cards, CardBuilder.create("201274")
                        .name("Shalmath (G6)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("POT PRE TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .gameAction(shalmathUnlockOncePerTurn()));

        add(cards, CardBuilder.create("201275")
                        .name("Shane Grimald (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom pot"));

        add(cards, CardBuilder.create("201276")
                        .name("Shannon Price, the Whisperer (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani obf"));

        add(cards, CardBuilder.create("201277")
                        .name("Shasa Abu Badr (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel for PRE"));

        add(cards, CardBuilder.create("201278")
                        .name("Shawnda Dorrit (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("obt pot pre CEL"));
    }

    /**
     * Registers part 3 of CryptCardsS (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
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
                        .providedGameAction(sheelaLockForBleed()));

        add(cards, CardBuilder.create("201280")
                        .name("Sheila Mezarin (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for AUS PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201281")
                        .name("Sheldon, Lord of the Clog (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("for ANI AUS OBF POT"));

        add(cards, CardBuilder.create("201282")
                        .name("Shemti (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("vic OBF POT PRE SER")
                        .trigger(shemtiDirectedDamageTrigger()));

        add(cards, CardBuilder.create("201283")
                        .name("Sheva Carr (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom")
                        .attributeEffect(shevaCarrStrengthEffect()));

        add(cards, CardBuilder.create("201284")
                        .name("Shiloh Marie, Vengeance (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI FOR PRO")
                        .providedGameAction(shilohRushYounger())
                        .providedGameAction(shilohUnlockDamage()));

        add(cards, CardBuilder.create("201285")
                        .name("The Siamese (G2)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pro PRE SPI")
                        .sterile()
                        .bleed(2));

        add(cards, CardBuilder.create("201612")
                        .name("Siarhei Levchenko (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pot CEL PRE"));

        add(cards, CardBuilder.create("201286")
                        .name("Sigrid Bekker (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot pre AUS")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Nosferatu", 1)));

        add(cards, CardBuilder.create("201287")
                        .name("Silas (G6)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom val FOR")
                        .providedGameAction(silasExtraDiscardAction()));

        add(cards, CardBuilder.create("201288")
                        .name("Silvia Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for vic ANI DOM NEC POT")
                        .strength(2)
                        .combatEffect(silviaPressCombatEffect()));

        add(cards, CardBuilder.create("201706")
                        .name("Silvian Popescu (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel PRE")
                        .providedGameAction(silvianUnlockBloodAbility()));

        add(cards, CardBuilder.create("201289")
                        .name("Sir Henry Johnson (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot pre"));

        add(cards, CardBuilder.create("201290")
                        .name("Sir Marriot D'Urban (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus obf ser PRE"));

        add(cards, CardBuilder.create("201291")
                        .name("Sir Ralph Hamilton (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel ser POT PRE")
                        .attributeEffect(ralphYoungerCamarillaStrength())
                        .actionModifier(CryptCardHelpers.defensiveClanBleedAura(1, "Ministry")));

        add(cards, CardBuilder.create("201292")
                        .name("Sir Walter Nash (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Chicago")
                        .disciplines("DOM FOR PRE"));

        add(cards, CardBuilder.create("201293")
                        .name("Sisocharis (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel obf pre"));

        add(cards, CardBuilder.create("201294")
                        .name("Sister Evelyn (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom"));

        add(cards, CardBuilder.create("201295")
                        .name("Skidmark (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot FOR OBF")
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "skidmarkDelayedReplacement",
                                "When Skidmark is acting, do not replace played cards until the end of the action")));

        add(cards, CardBuilder.create("201296")
                        .name("Skryta Zyleta (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pot pro CEL")
                        .blackHand());

        add(cards, CardBuilder.create("201297")
                        .name("Skulk (G5)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani OBF"));

        add(cards, CardBuilder.create("201298")
                        .name("Slag (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf pot")
                        .trigger(CryptCardHelpers.slagReferendumRevealTrigger()));

        add(cards, CardBuilder.create("201299")
                        .name("Smallpox Griet (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("thn ANI CEL OBF POT")
                        .providedGameAction(smallpoxUnlockDamage())
                        .trigger(smallpoxGrietCombatDamageTrigger())
                        .trigger(smallpoxPoxCleanupOnStateCheckTrigger())
                        .trigger(smallpoxPoxCleanupOnLeaveReadyTrigger()));

        add(cards, CardBuilder.create("201300")
                        .name("Smash (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pre"));

        add(cards, CardBuilder.create("201301")
                        .name("Smudge the Ignored (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .attributeEffect(smudgeDiablerieStrengthEffect())
                        .trigger(smudgeDiablerieTrigger()));

        add(cards, CardBuilder.create("201302")
                        .name("Sobayifa (G3)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("aus pot pro spi ANI PRE"));

        add(cards, CardBuilder.create("201303")
                        .name("Socrate Cidibe (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani ABO FOR"));

        add(cards, CardBuilder.create("201304")
                        .name("Soldat (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom obf POT PRO")
                        .blackHand()
                        .combatEffect(soldatManeuverEffect())
                        .providedGameAction(soldatBurnEdgeForManeuver()));

        add(cards, CardBuilder.create("201305")
                        .name("Solomon Batanea (G4)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("nec AUS FOR"));

        add(cards, CardBuilder.create("201306")
                        .name("Sonja Blue (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom pot CEL FOR PRE"));

        add(cards, CardBuilder.create("201307")
                        .name("Sophia Watson (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf pro ANI FOR"));

        add(cards, CardBuilder.create("201308")
                        .name("Spider (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for CEL PRO"));

        add(cards, CardBuilder.create("201309")
                        .name("Spider-Killer (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus cel ANI CHI FOR OBF")
                        .stealth(1));

        add(cards, CardBuilder.create("201310")
                        .name("Spiridonas (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Athens")
                        .disciplines("pot pre DOM THA")
                        .providedGameAction(spiridonasBurnForBleed()));

        add(cards, CardBuilder.create("201311")
                        .name("Spleen, Georgio Gutterpunk (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi")
                        .trigger(spleenBlockedByOlderTrigger()));
    }

    /**
     * Registers part 4 of CryptCardsS (30 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201687")
                        .name("Sreelekha (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("ANI FOR OBF PRE")
                        .bleed(2)
                        .attributeEffect(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 1));

        add(cards, CardBuilder.create("201652")
                        .name("Sri Sansa (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus tha DOM")
                        .providedGameAction(sriSansaUnlockTransfer()));

        add(cards, CardBuilder.create("201312")
                        .name("Stanislava (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("ANI CEL DOM FOR PRO")
                        .bleed(3)
                        .actionModifier(CryptCardHelpers.cannotBeBlockedByAllies())
                        .combatModifier(suppressOpposingRetainersInCombat()));

        add(cards, CardBuilder.create("201313")
                        .name("Stavros (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("dem AUS OBF PRE"));

        add(cards, CardBuilder.create("201314")
                        .name("Stefano Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec pot pre DOM")
                        .gameAction(burnBloodForVote(
                                "201314", "Stefano Giovanni", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201315")
                        .name("Stephen Bateson (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus tha vic")
                        .stealth(1)
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Tremere", 1)));

        add(cards, CardBuilder.create("201316")
                        .name("Stephen Milliner (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec pre"));

        add(cards, CardBuilder.create("201317")
                        .name("Steve Booth (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre pro CEL"));

        add(cards, CardBuilder.create("201318")
                        .name("Stick (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI"));

        add(cards, CardBuilder.create("201319")
                        .name("Stravinsky (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Mexico City")
                        .disciplines("pot ANI AUS VIC")
                        .bleed(2)
                        .actionModifier(stravinskyBleedVsYoungerTzimisce()));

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
                        .bleed(2)
                        .costModifier(strohmannAuspexReactionTax()));

        add(cards, CardBuilder.create("201321")
                        .name("Styles Margs (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani CEL PRO")
                        .trigger(stylesMargsBloodHuntVotesForTrigger()));

        add(cards, CardBuilder.create("201322")
                        .name("Suhailah (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cairo")
                        .disciplines("pot ser FOR OBF")
                        .bleed(2)
                        .actionModifier(suhailahPreyPrinceOrJusticarStealth()));

        add(cards, CardBuilder.create("201323")
                        .name("Sukainah (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus qui")
                        .bloodCursed());

        add(cards, CardBuilder.create("201569")
                        .name("Sully (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom obf"));

        add(cards, CardBuilder.create("201324")
                        .name("Sundervere, The Devil Brahmin (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf AUS PRE SER THA")
                        .redList()
                        .bleed(2));

        add(cards, CardBuilder.create("201325")
                        .name("Sundown (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pre ANI POT")
                        .providedGameAction(sundownPollingVote()));

        add(cards, CardBuilder.create("201326")
                        .name("Sundown (G3 ADV)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("obf pre ANI POT")
                        .advanced()
                        .providedGameAction(sundownAdvMergedAbstain()));

        add(cards, CardBuilder.create("201773")
                        .name("Surapong (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ani")
                        .path("Caine"));

        add(cards, CardBuilder.create("201688")
                        .name("Susie Kano (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani dom"));

        add(cards, CardBuilder.create("201327")
                        .name("Sutekh, The Dark God (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("cel pot NEC OBF PRE SER")
                        .bleed(2)
                        .trigger(sutekhMummyRecruitPoolTrigger())
                        .providedGameAction(sutekhUnlockMoveBlood()));

        add(cards, CardBuilder.create("201774")
                        .name("Suwira (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("pre")
                        .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201328")
                        .name("Suzanne Kadim (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom obf CEL PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201570")
                        .name("Sybren van Oosten (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Rotterdam")
                        .disciplines("dom tha FOR PRE"));

        add(cards, CardBuilder.create("201816")
                        .name("Sydnelson (G7)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("S\u00e3o Jo\u00e3o de Meriti")
                        .disciplines("dom FOR PRE")
                        .providedGameAction(GameActionDefinitionBuilder.create("201816:end_combat")
                                .name("Sydnelson: Lock to End Combat Between Other Methuselahs' Vampires")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || provider.optionalBoolean(Attributes.LOCKED, false)
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (combat == null || combat.step() != CombatStep.BEFORE_RANGE) {
                                        return false;
                                    }
                                    View acting = combat.actingMinion();
                                    View defending = combat.defendingMinion();
                                    return acting != null && defending != null
                                            && isVampire().test(game, acting)
                                            && isVampire().test(game, defending)
                                            && !subject.id().equals(acting.controllerId())
                                            && !subject.id().equals(defending.controllerId());
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(sydnelson ->
                                        game.view().currentCombat().ifPresent(combat -> {
                                            sydnelson.set(Attributes.LOCKED, true);
                                            combat.enterEndOfCombat();
                                            game.reconcile();
                                        })))));

        add(cards, CardBuilder.create("201329")
                        .name("Sylvester Simms (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani dom pre AUS OBF")
                        .trigger(sylvesterEnterTorporTrigger()));

        add(cards, CardBuilder.create("201330")
                        .name("Sylvie Helgon (G6)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus vic ANI PRE PRO SPI")
                        .sterile());

        add(cards, CardBuilder.create("201331")
                        .name("Synesios (G2)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("obf ser POT PRE TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .trigger(synesiosOutOfTurnMasterTrigger())
                        .providedGameAction(synesiosOotBonusMasterAction()));

        add(cards, CardBuilder.create("201332")
                        .name("Synner-G (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pro CEL OBF")
                        .providedGameAction(synnerGUnlock()));

        add(cards, CardBuilder.create("201333")
                        .name("Szechenyi Jol\u00e1n, Mother of Horrors (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel for pro ANI AUS VIC")
                        .trigger(jolanRecruitEmployUnlockTrigger())
                        .providedGameAction(jolanDiscardUnlock()));
    }

/** Serialized vampire attribute flag granting {@code Szechenyi Jolán} ({@code 201333}) a discard-phase unlock. */
    private static final String JOLAN_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jolanUnlockReady");

/** Boolean flag on {@code Saqqaf} ({@code 201236}) tracking once-per-turn Serpentis pool gain. */
    public static final String SAQQAF_POOL_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("saqqafPoolUsed");

/** Integer counter on {@code Sascha Vykos (ADV)} ({@code 201245}) tracking pending optional draws after opposing masters. */
    public static final String SASCHA_ADV_DRAW_COUNT = "saschaAdvDrawCount";

/** Boolean flag on {@code Sascha Vykos} ({@code 201244}) arming the +2 hand size EOT bonus after combat torpor. */
    public static final String SASCHA_HAND_SIZE_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("saschaHandSizeReady");

/** Boolean flag on {@code Sascha Vykos} ({@code 201244}) tracking once-per-turn hand size bonus usage. */
    private static final String SASCHA_HAND_SIZE_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("saschaHandSizeUsed");

private static final String SEBASTIEN_BLEED_ACTION = "sebastienBleedAction";

/** Boolean flag marking that {@code Sela} ({@code 201259}) already fired her becoming-archbishop trigger. */
    public static final String SELA_ARCHBISHOP_FIRED = "selaArchbishopFired";

/** Serialized comma-separated card IDs on {@code Sergei Voshkov} recording the acting player's revealed hand. */
    public static final String SERGEI_REVEALED_HAND =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("sergeiRevealedHand");

/** Serialized action+attempt marker on {@code Sergei Voshkov} enforcing once-per-block-attempt discard. */
    private static final String SERGEI_USED_BLOCK =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("sergeiUsedBlock");

/** Serialized boolean attribute marking {@code Seterpenre}'s enter-play discipline search pending. */
    private static final String SETERPENRE_ENTER_PENDING = "seterpenreEnterPending";

/** Serialized boolean attribute marking {@code Seterpenre}'s enter-play ability triggered once. */
    private static final String SETERPENRE_ENTER_SEEN = "seterpenreEnterSeen";

/** Serialized combat attribute tracking the last round in which {@code Smallpox Griet} ({@code 201299}) inflicted hand damage. */
    private static final String SMALLPOX_LAST_HAND_ROUND = "smallpoxLastHandRound";

/** Serialized minion attribute counting pox counters placed by {@code Smallpox Griet} ({@code 201299}). */
    public static final String SMALLPOX_POX_COUNTERS = "smallpoxPoxCounters";

private static final String SUNDOWN_USED_REF = "usedRef:201325";

/** Choice argument key for {@code Sutekh} ({@code 201327}) unlock-phase blood movement direction. */
    public static final String SUTEKH_DIRECTION = "sutekhDirection";

/** Boolean flag on {@code Synesios} ({@code 201331}) arming the OOT master 1-pool bonus master-action prompt. */
    public static final String SYNESIOS_OOT_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("synesiosOotReady");

/**
     * Builds an innate vampire polling-step ability that burns {@code bloodCost} blood to gain
     * {@code +voteBonus} votes during the current referendum.
     *
     * @param cardId    vampire KRCG card ID
     * @param vampName  vampire display name
     * @param bloodCost blood burned per activation
     * @param voteBonus votes granted
     * @param limit     usage cadence ({@link UsageLimit})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder burnBloodForVote(
            String cardId, String vampName, int bloodCost, int voteBonus, CryptCardHelpers.UsageLimit limit) {
        String actionId = cardId + ":burn_vote";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for +" + voteBonus + " Vote")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(bloodCost),
                        hasActiveReferendum(),
                        inReferendumState(ReferendumState.POLLING),
                        CryptCardHelpers.withinUsageLimit(actionId, limit)))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, bloodCost);
                    game.view().currentReferendum()
                            .ifPresent(ref -> ref.addMinionBonusVotes(vamp.id(), voteBonus));
                    CryptCardHelpers.recordUsage(game, vamp, actionId, limit);
                }));
    }

private static void clearPoxCountersIfNoReadySmallpox(Game game) {
        boolean smallpoxReady = game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && "201299".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!smallpoxReady) {
            game.views()
                    .filter(v -> v.optionalInteger(SMALLPOX_POX_COUNTERS, 0) > 0)
                    .toList()
                    .forEach(v -> v.set(SMALLPOX_POX_COUNTERS, (String) null));
        }
    }

private static ActionModifier corruptedBlockerBloodOrLifeCost(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodOrLifeCost(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (actor == null || action == null || !source.id().equals(actor.id())) {
                    return 0;
                }
                return StandardGameActions.corruptionCounters(candidateBlocker, action.actingPlayerId()) >= 1
                        ? cost
                        : 0;
            }
        };
    }

private static ActionModifier directedTargetTitleStealth(int delta, Title... titles) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || !action.isDirected()) {
                    return 0;
                }
                UUID targetPid = ActionModifier.resolveDirectedTargetPlayerId(action);
                if (targetPid == null) {
                    return 0;
                }
                boolean hasTitle = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasAnyTitle(titles).test(game, v));
                return hasTitle ? delta : 0;
            }
        };
    }

private static List<UUID> findCombatBlackHandVampires(Game game) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return List.of();
        }
        return Stream.of(combat.actingMinionId(), combat.defendingMinionId())
                .filter(id -> id != null && game.hasView(id))
                .map(game::getView)
                .filter(v -> CardRequirements.isVampire().test(game, v)
                        && CardRequirements.isBlackHand().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findEligibleDisciplineCards(Game game, View seter) {
        PlayerView ctrl = game.view().player(seter.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> out = new ArrayList<>();
        for (CardView c : ctrl.hand()) {
            if (StandardGameActions.isDisciplineCard(c)) {
                out.add(c.id());
            }
        }
        for (CardView c : ctrl.ashHeap()) {
            if (StandardGameActions.isDisciplineCard(c)) {
                out.add(c.id());
            }
        }
        for (CardView c : ctrl.library()) {
            if (StandardGameActions.isDisciplineCard(c)) {
                out.add(c.id());
            }
        }
        return out;
    }

private static List<UUID> findNonAbstainingReadyVampires(Game game) {
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> ref == null || !ref.isMinionAbstaining(v.id()))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOpponentAlliesOrRetainers(Game game, View seb) {
        UUID ctrlId = seb.controllerId();
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard()
                        .map(c -> c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherControlledMinistry(Game game, View sutekh, String dir) {
        UUID ctrlId = sutekh.controllerId();
        boolean fromSutekh = !"to_sutekh".equals(dir);
        if (fromSutekh && sutekh.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(sutekh.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Ministry").test(game, v))
                .filter(v -> fromSutekh || v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

private static List<UUID> findPoliticalActionCardsInHand(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Political Action".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

private static List<UUID> findPreyReadyMinions(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

private static boolean isActionCard(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        if (type == null) {
            return false;
        }
        for (String part : type.split("/")) {
            if ("Action".equalsIgnoreCase(part.trim())) {
                return true;
            }
        }
        return false;
    }

private static boolean isLockedOtherBlackHandVampire(Game game, View saul, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && !v.id().equals(saul.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && v.optionalBoolean(Attributes.LOCKED, false)
                && isVampire().test(game, v)
                && CardRequirements.isBlackHand().test(game, v);
    }

private static boolean isMortalOrMageAlly(View v) {
        if (!v.optionalCard().map(Card::isAlly).orElse(false)) {
            return false;
        }
        String sub = v.optionalString(Card.SUBTYPE)
                .or(() -> v.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                .orElse("");
        return sub.equalsIgnoreCase("Mortal") || sub.equalsIgnoreCase("Mage");
    }

private static boolean isOtherReadyControlledVampire(Game game, View self, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && !v.id().equals(self.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && self.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v);
    }

/**
     * Builds the discard-phase unlock ability of {@code Szechenyi Jolán, Mother of Horrors}
     * ({@code 201333}) after performing a successful recruit or employ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jolanDiscardUnlock() {
        return GameActionDefinitionBuilder.create("201333:discard_unlock")
                .name("Szechenyi Jolán: Unlock During Discard Phase")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(JOLAN_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD)
                .evaluate((game, av) -> av.provider().ifPresent(jolan -> {
                    jolan.set(JOLAN_UNLOCK_READY, (String) null);
                    jolan.set(Attributes.LOCKED, false);
                }));
    }

private static TriggerDefinitionBuilder jolanRecruitEmployUnlockTrigger() {
        return TriggerDefinitionBuilder.create("201333:recruit_employ_unlock")
                .name("Szechenyi Jolán: Arm Discard-Phase Unlock After Successful Recruit or Employ")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(jolan -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context) && action != null
                                    && jolan.id().equals(action.actingMinionId())
                                    && ActionModifier.isRecruitOrEmployAction(game, action)) {
                                jolan.set(JOLAN_UNLOCK_READY, true);
                            }
                        }));
    }

/**
     * Builds the conditional {@code +1} strength bonus of {@code Sir Ralph Hamilton}
     * ({@code 201291}) in combat with a younger Camarilla vampire.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect ralphYoungerCamarillaStrength() {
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
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return value;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !game.hasView(oppId)) {
                    return value;
                }
                View opp = game.getView(oppId);
                if (!CardRequirements.isVampire().test(game, opp)
                        || !CardRequirements.hasSect(Sect.CAMARILLA).test(game, opp)
                        || opp.integerValue(Attributes.CAPACITY, 0).value()
                                >= host.integerValue(Attributes.CAPACITY, 0).value()) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Sir Ralph Hamilton (+1 strength vs younger Camarilla)");
            }
        };
    }

/**
     * Builds the steal-equipment action of {@code Saankaláxt} ({@code 201786}): Ⓓ action costing
     * 1 blood to steal an equipment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder saankalaxtStealEquipment() {
        return GameActionDefinitionBuilder.create("201786:steal_equipment")
                .name("Saankal\u00e1xt: Steal an Equipment (1 Blood)")
                .action(ActionDefinition.builder("201786:steal_equipment")
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            View equip = action.targetCard().orElse(null);
                            if (actor == null || equip == null) {
                                return;
                            }
                            StandardGameActions.payBlood(actor, 1);
                            equip.attachedToId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(prevHost -> prevHost.detachView(equip));
                            equip.set(Attributes.CONTROLLER, actor.controllerId());
                            actor.attachView(equip);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(View::isInPlay)
                                .filter(v -> v.optionalCard()
                                        .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false))
                                .filter(v -> !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.isInPlay()
                                        && v.optionalCard()
                                                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                                .orElse(false)
                                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

/**
     * Builds the unlock-phase blood-transfer ability of {@code Sabine Lafitte} ({@code 201217}):
     * during controller's unlock phase (even in torpor), move 1 blood from Sabine to any controlled
     * Tremere.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sabineUnlockBloodAbility() {
        String actionId = "201217:unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sabine Lafitte: Move 1 Blood to Controlled Tremere")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(sabine -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> !v.id().equals(sabine.id()))
                                .filter(v -> sabine.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> hasClan("Tremere").test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && hasClan("Tremere").test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(sabine -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(ignored -> sabine.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(sabine, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            sabine.markUsedThisTurn(actionId);
                        })));
    }

private static ReferendumModifier samiraForbidAgainstPrince() {
        return new ReferendumModifier() {
            @Override
            public boolean isMinionForbiddenFromVotingAgainst(
                    Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())) {
                    return false;
                }
                return referendum.callingMinionId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(caller -> CardRequirements.isVampire().test(game, caller)
                                && !caller.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && caller.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE)
                        .isPresent();
            }
        };
    }

private static TriggerDefinitionBuilder sandraWhiteDiablerieTrigger() {
        return TriggerDefinitionBuilder.create("201232:diablerie_older_burn_pool")
                .name("Sandra White: Victim's Controller Burns 1 Pool on Older Diablerie")
                .onDiablerieCompleted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(sandra -> {
                            if (context.victimCapacity() <= sandra.integerValue(Attributes.CAPACITY, 0).value()) {
                                return;
                            }
                            context.victimId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .flatMap(victim -> victim.optionalId(Attributes.CONTROLLER)
                                            .or(() -> victim.optionalId(Attributes.OWNER)))
                                    .map(game.view()::player)
                                    .ifPresent(victimCtrl -> StandardGameActions.payPool(game, victimCtrl, 1));
                        }));
    }

/**
     * Builds the cancel-master ability of {@code Santaleous} ({@code 201235}): burn 3 blood in
     * {@link GameWindow#CANCEL_WINDOW} to cancel a master card as it is played.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder santaleousCancelMaster() {
        String actionId = "201235:cancel_master";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Santaleous: Burn 3 Blood to Cancel Master Card")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 3
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)) {
                        return false;
                    }
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    return pending != null && pending.definition().type() == GameActionType.MASTER;
                })
                .evaluate((game, av) -> av.provider().ifPresent(sant -> {
                    StandardGameActions.payBlood(sant, 3);
                    av.cancelParent();
                }));
    }

/**
     * Builds the dynamic {@code +1 bleed per unique hunting ground in play} {@link AttributeEffect}
     * of {@code Santaleous} ({@code 201235}).
     *
     * @return dynamic {@link AttributeEffect} on {@link Attributes#BLEED_AMOUNT}
     */
    private static AttributeEffect santaleousHuntingGroundBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested() || host.game() == null) {
                    return current;
                }
                int uniqueHgs = (int) host.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> v.optionalCard()
                                .map(c -> c.isUnique() && c.isHuntingGround())
                                .orElse(false))
                        .count();
                if (uniqueHgs <= 0) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 1;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + uniqueHgs),
                                "+" + uniqueHgs + " bleed from Santaleous (unique hunting grounds)");
            }
        };
    }

private static TriggerDefinitionBuilder saqqafSerpentisPoolTrigger() {
        return TriggerDefinitionBuilder.create("201236:serpentis_gain_pool")
                .name("Saqqaf: Gain 1 Pool Once per Turn After Successful [ser] Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(saqqaf -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !saqqaf.id().equals(action.actingMinionId())
                                    || saqqaf.optionalBoolean(SAQQAF_POOL_USED, false)
                                    || !ActionModifier.actionRequiresDiscipline(game, action, Disciplines.SERPENTIS)) {
                                return;
                            }
                            PlayerView saqCtrl = saqqaf.optionalId(Attributes.CONTROLLER)
                                    .map(game.view()::player)
                                    .orElse(null);
                            if (saqCtrl != null && !saqCtrl.isOusted()) {
                                saqCtrl.set(Attributes.POOL, saqCtrl.pool() + 1);
                                saqqaf.set(SAQQAF_POOL_USED, true);
                            }
                        }));
    }

/**
     * Builds the mage-ally combat effect of {@code Sarah Raines} ({@code 201239}): 1 optional
     * maneuver and 1 optional press when in combat with a mage ally.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder sarahVsMageAllyCombat() {
        CombatCondition vsMageAlly = (game, combat, minion, source) -> {
            if (!(combat instanceof CombatView cv) || minion == null) {
                return false;
            }
            UUID oppId = cv.opposingMinionId(minion.id());
            if (oppId == null || !game.hasView(oppId)) {
                return false;
            }
            View opp = game.getView(oppId);
            if (!CardRequirements.isAlly().test(game, opp)) {
                return false;
            }
            return opp.optionalCard().map(c -> {
                String sub = c.get(Card.SUBTYPE);
                if (sub != null && sub.toLowerCase(Locale.ROOT).contains("mage")) {
                    return true;
                }
                String name = c.name();
                return name != null && name.toLowerCase(Locale.ROOT).contains("mage");
            }).orElse(false);
        };
        return CombatEffectDefinition.builder("201239:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("201239:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen(vsMageAlly)
                        .build())
                .pressGrant(PressGrant.builder("201239:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen(vsMageAlly)
                        .build());
    }

private static TriggerDefinitionBuilder sargonGainEdgeTrigger() {
        return TriggerDefinitionBuilder.create("201240:successful_action_edge")
                .name("Sargon: Controller Gains The Edge After Successful Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(sargon -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context) && action != null
                                    && sargon.id().equals(action.actingMinionId())
                                    && sargon.controllerId() != null) {
                                game.view().set(Attributes.EDGE_HOLDER, sargon.controllerId());
                            }
                        }));
    }

/**
     * Builds the {@code [MERGED]} unlock-phase corruption-counter ability of
     * {@code Sarrasine (ADV)} ({@code 201243}): if ready during controller's unlock phase, put 1
     * corruption counter on a minion controlled by prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sarrasineAdvMergedCorruption() {
        String actionId = "201243:merged_unlock_corruption";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sarrasine (ADV MERGED): Put 1 Corruption Counter on Prey's Minion")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(s -> findPreyReadyMinions(av.game(), s))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !findPreyReadyMinions(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(sar -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.addCorruptionCounter(target, sar.controllerId(), 1);
                            sar.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the master-phase Edge-burning ability of {@code Sarrasine} ({@code 201242}): if
     * Sarrasine is ready during controller's master phase, burn the Edge for {@code +1} master
     * phase action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sarrasineBurnEdgeMasterAction() {
        return GameActionDefinitionBuilder.create("201242:burn_edge_master_action")
                .name("Sarrasine: Burn the Edge for +1 Master Phase Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && isActivePlayer().test(game, subject)
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(sarrasine -> {
                    PlayerView ctrl = game.view().player(sarrasine.controllerId());
                    if (ctrl != null
                            && ctrl.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.optionalInteger(Attributes.MASTER_ACTIONS, 0) + 1);
                    }
                }));
    }

/**
     * Builds the optional card-draw ability of {@code Sascha Vykos, The Angel of Caine (ADV)}
     * ({@code 201245}): if Sascha is ready, controller can draw 1 card after another Methuselah
     * plays a master card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder saschaAdvDrawAfterMaster() {
        return GameActionDefinitionBuilder.create("201245:draw_after_master")
                .name("Sascha Vykos (ADV): Draw 1 Card After Opposing Master")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(SASCHA_ADV_DRAW_COUNT, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(sascha -> {
                    PlayerView ctrl = game.view().player(sascha.controllerId());
                    int count = sascha.optionalInteger(SASCHA_ADV_DRAW_COUNT, 0);
                    if (ctrl == null || count < 1 || ctrl.library().isEmpty()) {
                        return;
                    }
                    CryptCardHelpers.drawTopLibraryCard(ctrl);
                    if (count > 1) {
                        sascha.set(SASCHA_ADV_DRAW_COUNT, count - 1);
                    } else {
                        sascha.set(SASCHA_ADV_DRAW_COUNT, (String) null);
                    }
                }));
    }

private static TriggerDefinitionBuilder saschaAdvOtherMasterDrawTrigger() {
        return TriggerDefinitionBuilder.create("201245:other_master_draw")
                .name("Sascha Vykos (ADV): Draw 1 Card After Another Methuselah Plays Master")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(sascha -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            UUID actingPlayerId = context.actingPlayerId().orElse(null);
                            if (playedCard == null || actingPlayerId == null
                                    || !"Master".equalsIgnoreCase(playedCard.get(Card.TYPE))
                                    || actingPlayerId.equals(sascha.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            sascha.set(SASCHA_ADV_DRAW_COUNT,
                                    sascha.optionalInteger(SASCHA_ADV_DRAW_COUNT, 0) + 1);
                        }));
    }

/**
     * Builds the once-per-turn hand-size bonus of {@code Sascha Vykos, The Angel of Caine}
     * ({@code 201244}): after a vampire in combat with Sascha goes to torpor, controller can get
     * {@code +2} hand size until end of turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder saschaTorporHandSize() {
        return GameActionDefinitionBuilder.create("201244:torpor_hand_size")
                .name("Sascha Vykos: +2 Hand Size Until End of Turn")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(SASCHA_HAND_SIZE_READY, false)
                        && !provider.optionalBoolean(SASCHA_HAND_SIZE_USED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(sascha -> {
                    PlayerView ctrl = game.view().player(sascha.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    ctrl.set(Attributes.TEMP_HAND_SIZE_EOT,
                            ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0) + 2);
                    sascha.set(SASCHA_HAND_SIZE_READY, (String) null);
                    sascha.set(SASCHA_HAND_SIZE_USED, true);
                }));
    }

private static TriggerDefinitionBuilder saschaTorporHandSizeTrigger() {
        return TriggerDefinitionBuilder.create("201244:post_combat_torpor_hand_size")
                .name("Sascha Vykos: Arm +2 Hand Size After Sending Opposing Vampire to Torpor")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(sascha -> {
                            View opp = CryptCardHelpers.opposingCombatant(game, sascha, context);
                            if (opp != null
                                    && !sascha.optionalBoolean(SASCHA_HAND_SIZE_USED, false)
                                    && opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                    && CardRequirements.isVampire().test(game, opp)) {
                                sascha.set(SASCHA_HAND_SIZE_READY, true);
                            }
                        }));
    }

/**
     * Builds the discard-phase unlock ability of {@code Saul Meira} ({@code 201247}): during your
     * discard phase, burn 1 blood to unlock another ready Black Hand vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder saulMeiraDiscardUnlock() {
        String actionId = "201247:discard_unlock_bh";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Saul Meira: Burn 1 Blood to Unlock Another Ready Black Hand Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(saul -> av.game().views()
                                .filter(v -> isLockedOtherBlackHandVampire(av.game(), saul, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.views().anyMatch(v -> isLockedOtherBlackHandVampire(game, provider, v)))
                .evaluate((game, av) -> av.provider().ifPresent(saul -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(saul, 1);
                            target.set(Attributes.LOCKED, false);
                        })));
    }

/**
     * Builds the reaction-card cost surcharge of {@code Scout Youngwood} ({@code 201253}): reaction
     * cards cost her +1 blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier scoutReactionCostSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"201253".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            return ctx.actionType() == GameActionType.REACTION
                    ? CostModifier.CostDelta.blood(1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the unlock-phase lock ability of {@code Scout Youngwood} ({@code 201253}): burn 2
     * blood during controller's unlock phase to lock an ally or younger vampire controlled by prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder scoutUnlockLockPreyMinion() {
        String actionId = "201253:unlock_lock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Scout Youngwood: Burn 2 Blood to Lock Prey's Ally or Younger Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(scout -> {
                            UUID preyId = av.game().view().player(scout.controllerId()).prey().id();
                            int scoutCap = scout.integerValue(Attributes.CAPACITY, 0).value();
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                    .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isAlly().test(av.game(), v)
                                            || (isVampire().test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < scoutCap))
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !inPhase(Phase.UNLOCK).test(game, subject)
                            || !isActivePlayer().test(game, subject)
                            || provider.isUsedThisTurn(actionId)) {
                        return false;
                    }
                    UUID preyId = game.view().player(subject.id()).prey().id();
                    int scoutCap = provider.integerValue(Attributes.CAPACITY, 0).value();
                    return game.views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested()
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && (isAlly().test(game, v)
                                            || (isVampire().test(game, v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < scoutCap)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(scout -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(scout, 2);
                            target.set(Attributes.LOCKED, true);
                            scout.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the {@code [MERGED]} steal action of {@code Sébastien Goulet (ADV)} ({@code 201258}):
     * steal an ally or retainer as a +1 stealth directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sebastienAdvMergedStealAllyOrRetainer() {
        String actionId = "201258:merged_steal_ally_retainer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sébastien Goulet (MERGED): Steal an Ally or Retainer (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(seb -> {
                            View target = action.targetCard().or(action::targetMinion).orElse(null);
                            if (target == null || !target.isInPlay()) {
                                return;
                            }
                            if (target.optionalCard().map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false)) {
                                target.attachedTo().ifPresent(oldHost -> oldHost.detachView(target));
                                target.set(Attributes.CONTROLLER, seb.controllerId());
                                seb.attachView(target);
                            } else {
                                target.set(Attributes.CONTROLLER, seb.controllerId());
                            }
                            game.reconcile();
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .candidates(av -> av.subject().map(seb -> findOpponentAlliesOrRetainers(av.game(), seb))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && actor.optionalBoolean(Attributes.MERGED, false)
                                && !findOpponentAlliesOrRetainers(game, actor).isEmpty()));
    }

/**
     * Builds the ally/retainer cost discount of {@code Sébastien Goulet} ({@code 201257}): allies
     * and retainers cost Sébastien 1 less blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier sebastienAllyRetainerDiscount() {
        return context -> {
            if (context == null || context.card() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !"201257".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card card = context.card();
            if (!card.isAlly() && !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.basePoolCost() + context.variablePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (context.baseBloodCost() + context.variableBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the once-per-action bleed boost of {@code Sébastien Goulet} ({@code 201257}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sebastienBurnBloodForBleed() {
        return CryptCardHelpers.oncePerActionBurnBloodForBleed(
                "201257:burn_for_bleed",
                "Sébastien Goulet: Burn 1 Blood for +1 Bleed (Once Per Action)",
                SEBASTIEN_BLEED_ACTION,
                false);
    }

private static TriggerDefinitionBuilder selaArchbishopTrigger() {
        return TriggerDefinitionBuilder.create("201259:archbishop_prey_bishops_burn")
                .name("Sela: Prey's Ready Bishops Burn 1 Blood on Becoming Archbishop")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> !v.optionalBoolean(SELA_ARCHBISHOP_FIRED, false))
                        .filter(v -> CardRequirements.hasTitle(Title.ARCHBISHOP).test(game, v))
                        .ifPresent(sela -> {
                            sela.set(SELA_ARCHBISHOP_FIRED, true);
                            PlayerView ctrl = sela.optionalId(Attributes.CONTROLLER)
                                    .map(game.view()::player)
                                    .orElse(null);
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            if (prey != null && !prey.isOusted()) {
                                game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> CardRequirements.isVampire().test(game, v))
                                        .filter(v -> CardRequirements.hasTitle(Title.BISHOP).test(game, v))
                                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .toList()
                                        .forEach(b -> StandardGameActions.payBlood(b, 1));
                            }
                        }));
    }

/**
     * Builds the bleed-reduction ability of {@code Serenna the White} ({@code 201266}): once each
     * turn while ready, burn 1 blood to reduce a bleed against controller by 2.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder serennaReduceBleed() {
        String actionId = "201266:reduce_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Serenna the White: Burn 1 Blood to Reduce Bleed by 2")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .filter(a -> a.targetPlayerId().map(subject.id()::equals).orElse(false))
                                .filter(a -> a.state() != ActionState.RESOLVED && a.state() != ActionState.IN_COMBAT)
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(serenna -> game.view().currentAction()
                        .ifPresent(action -> {
                            StandardGameActions.payBlood(serenna, 1);
                            int cur = action.optionalInteger(Attributes.BLEED_AMOUNT, 0);
                            action.set(Attributes.BLEED_AMOUNT, cur - 2);
                            serenna.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the block-inspection and discard ability of {@code Sergei Voshkov, The Eye}
     * ({@code 201267}): when Sergei is blocking, look at the acting Methuselah's hand and burn 1
     * blood to discard 1 action card from it before block resolution.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sergeiBlockDiscardAction() {
        return GameActionDefinitionBuilder.create("201267:block_discard_action")
                .name("Sergei Voshkov: Inspect Acting Methuselah's Hand & Burn 1 Blood to Discard 1 Action Card")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an Action card from the acting Methuselah's hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().currentAction()
                                .map(a -> av.game().view().player(a.actingPlayerId()))
                                .map(p -> p.hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(CryptCardsS::isActionCard)
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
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
                    if (action == null
                            || (action.state() != ActionState.BLOCK_ATTEMPT
                                    && action.state() != ActionState.ACTION_BLOCKED)
                            || !action.blockingMinionId().map(provider.id()::equals).orElse(false)) {
                        return false;
                    }
                    String blockToken = action.id() + ":" + action.blockAttempt();
                    if (blockToken.equals(provider.optionalString(SERGEI_USED_BLOCK).orElse(null))) {
                        return false;
                    }
                    PlayerView actingPlayer = game.view().player(action.actingPlayerId());
                    return actingPlayer != null && actingPlayer.hand().stream()
                            .anyMatch(c -> c.optionalCard()
                                    .map(CryptCardsS::isActionCard)
                                    .orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(sergei -> game.view().currentAction()
                        .ifPresent(action -> {
                            PlayerView actingPlayer = game.view().player(action.actingPlayerId());
                            if (actingPlayer == null) {
                                return;
                            }
                            String revealed = actingPlayer.hand().stream()
                                    .map(c -> c.optionalString(Attributes.CARD_ID).orElse(""))
                                    .filter(s -> !s.isBlank())
                                    .collect(Collectors.joining(","));
                            sergei.set(SERGEI_REVEALED_HAND, revealed);
                            StandardGameActions.payBlood(sergei, 1);
                            UUID cardId = av.mandatoryId(Attributes.TARGET_CARD);
                            StandardGameActions.discardCardFromHandWithoutDraw(game, actingPlayer.id(), cardId);
                            sergei.set(SERGEI_USED_BLOCK, action.id() + ":" + action.blockAttempt());
                        })));
    }

/**
     * Builds the enter-play discipline-attachment ability of {@code Seterpenre} ({@code 201269}):
     * put up to 4 master Discipline cards on him from hand, ash heap, and/or library (shuffle
     * afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder seterpenreEnterPlayDisciplines() {
        String actionId = "201269:enter_play_disciplines";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Seterpenre: Attach Up to 4 Master Discipline Cards from Hand, Ash Heap, or Library")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.ASH_HEAP, Region.LIBRARY)
                        .selections(1, 4)
                        .candidates(av -> av.provider().map(seter -> findEligibleDisciplineCards(av.game(), seter))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && provider.optionalBoolean(SETERPENRE_ENTER_PENDING, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !findEligibleDisciplineCards(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(seter -> {
                    seter.set(SETERPENRE_ENTER_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(seter.controllerId());
                    List<UUID> ids = CryptCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse(""));
                    boolean touchedLibrary = false;
                    for (UUID cid : ids) {
                        if (!game.hasView(cid)) {
                            continue;
                        }
                        CardView card = game.getView(cid, CardView.class);
                        if (!StandardGameActions.isDisciplineCard(card)) {
                            continue;
                        }
                        if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY) {
                            touchedLibrary = true;
                        }
                        card.moveTo(Region.IN_PLAY);
                        seter.attachView(card);
                    }
                    if (touchedLibrary && ctrl != null) {
                        ctrl.shuffle(ctrl.library());
                    }
                    if (ctrl != null) {
                        ctrl.reconcile();
                    }
                    game.reconcile();
                }));
    }

private static TriggerDefinitionBuilder seterpenreEnterPlayTrigger() {
        return TriggerDefinitionBuilder.create("201269:enter_play_disciplines")
                .name("Seterpenre: Arm Master Discipline Search on Entering Play")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .filter(v -> !v.optionalBoolean(SETERPENRE_ENTER_SEEN, false))
                        .ifPresent(seter -> {
                            seter.set(SETERPENRE_ENTER_SEEN, true);
                            seter.set(SETERPENRE_ENTER_PENDING, true);
                        }));
    }

/**
     * Builds the capacity-neutralization {@link AttributeEffect} of {@code Seterpenre}
     * ({@code 201269}): discipline cards attached to Seterpenre do not increase his capacity.
     *
     * @return dynamic {@link AttributeEffect} on {@link Attributes#CAPACITY}
     */
    private static AttributeEffect seterpenreIgnoreDisciplineCapacityEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.CAPACITY;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested()) {
                    return current;
                }
                int discCount = (int) host.attachedViews().stream()
                        .filter(View::isInPlay)
                        .filter(StandardGameActions::isDisciplineCard)
                        .count();
                if (discCount <= 0) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 10;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base - discCount),
                                "Seterpenre ignores capacity bonus from " + discCount + " discipline card(s)");
            }
        };
    }

/**
     * Builds the round-1 optional press combat effect of {@code Shaggydog} ({@code 201271}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder shaggydogFirstRoundPress() {
        return CombatEffectDefinition.builder("201271:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201271:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && cv.round() == 1)
                        .build());
    }

/**
     * Builds the once-per-turn unlock ability of {@code Shalmath} ({@code 201274}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder shalmathUnlockOncePerTurn() {
        String actionId = "201274:unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Shalmath: Unlock Once Each Turn")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> subject != null
                                && subject.optionalBoolean(Attributes.LOCKED, false)
                                && !subject.isUsedThisTurn(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(shalmath -> {
                    shalmath.set(Attributes.LOCKED, false);
                    shalmath.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the lock-for-bleed ability of {@code Sheela Na Gig} ({@code 201279}): during a bleed
     * action, lock Sheela (even in torpor) to give an acting Tremere antitribu you control
     * +1 bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sheelaLockForBleed() {
        String actionId = "201279:lock_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sheela Na Gig: Lock to Give Acting Tremere antitribu +1 Bleed")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.state() == ActionState.RESOLVED
                            || action.state() == ActionState.IN_COMBAT) {
                        return false;
                    }
                    return action.actingMinion()
                            .filter(actor -> provider.controllerId()
                                    .equals(actor.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .filter(actor -> hasClan("Tremere antitribu").test(game, actor))
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(sheela -> game.view().currentAction()
                        .ifPresent(action -> {
                            sheela.set(Attributes.LOCKED, true);
                            action.set(Attributes.BLEED_AMOUNT,
                                    action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                        })));
    }

private static TriggerDefinitionBuilder shemtiDirectedDamageTrigger() {
        return TriggerDefinitionBuilder.create("201282:directed_action_damage")
                .name("Shemti: Minion Takes 1 Environmental Damage After Directed Action Against Controller")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(shemti -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null || !action.isDirected()) {
                                return;
                            }
                            View actor = action.actingMinion().orElse(null);
                            UUID targetPid = ActionModifier.resolveDirectedTargetPlayerId(action);
                            UUID shemtiCtrl = shemti.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (actor != null && targetPid != null && shemtiCtrl != null
                                    && shemtiCtrl.equals(targetPid)
                                    && !targetPid.equals(actor.controllerId())) {
                                CryptCardHelpers.applyOneDamageToMinion(game, actor);
                            }
                        }));
    }

/**
     * Builds the {@code +1 strength} vs Lasombra effect of {@code Sheva Carr} ({@code 201283}).
     *
     * @return dynamic strength {@link AttributeEffect}
     */
    private static AttributeEffect shevaCarrStrengthEffect() {
        return CryptCardHelpers.conditionalCombatStrengthBonus(
                "+1 strength from Sheva Carr (vs Lasombra)",
                (game, opp) -> hasClan("Lasombra").test(game, opp));
    }

/**
     * Builds the enter-combat action of {@code Shiloh Marie, Vengeance} ({@code 201284}): enter
     * combat with a younger vampire as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder shilohRushYounger() {
        return CryptCardHelpers.enterCombatAction(
                "201284", "Shiloh Marie, Vengeance: Enter Combat with Younger Vampire", 0, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && cand.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value());
    }

/**
     * Builds the mandatory unlock-phase ability of {@code Shiloh Marie, Vengeance}
     * ({@code 201284}): if ready during your unlock phase, another ready vampire you control takes
     * 1 unpreventable damage.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder shilohUnlockDamage() {
        String actionId = "201284:unlock_damage";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Shiloh Marie, Vengeance: Deal 1 Unpreventable Damage to Another Controlled Vampire")
                .use()
                .mandatory()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(shiloh -> av.game().views()
                                .filter(v -> isOtherReadyControlledVampire(av.game(), shiloh, v))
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
                        && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.view().currentGameAction().isEmpty()
                        && game.views().anyMatch(v -> isOtherReadyControlledVampire(game, provider, v)))
                .evaluate((game, av) -> av.provider().ifPresent(shiloh -> {
                    shiloh.markUsedThisTurn(actionId);
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(target -> CryptCardHelpers.applyOneDamageToMinion(game, target));
                }));
    }

/**
     * Builds the discard-phase ability of {@code Silas} ({@code 201287}): if ready during
     * controller's discard phase, burn 1 blood to grant +1 discard phase action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder silasExtraDiscardAction() {
        String actionId = "201287:discard_action";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Silas: Burn 1 Blood for +1 Discard Phase Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId))
                .evaluate((game, av) -> av.provider().ifPresent(silas -> {
                    StandardGameActions.payBlood(silas, 1);
                    PlayerView ctrl = game.view().player(silas.controllerId());
                    ctrl.set(Attributes.DISCARD_ACTIONS, ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0) + 1);
                    silas.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the once-per-combat optional press of {@code Silvia Giovanni} ({@code 201288}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder silviaPressCombatEffect() {
        return CombatEffectDefinition.builder("201288:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201288:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the ability of {@code Silvian Popescu} ({@code 201706}): during your unlock phase
     * (even if Silvian is in torpor), move 1 blood from a Prince you control to Silvian.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder silvianUnlockBloodAbility() {
        String actionId = "201706:unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Silvian Popescu: Move 1 Blood from Controlled Prince")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(silvian -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> !v.id().equals(silvian.id()))
                                .filter(v -> silvian.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE)
                                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE
                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .evaluate((game, av) -> av.provider().ifPresent(silvian -> {
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(prince -> prince.optionalInteger(Attributes.BLOOD, 0) >= 1)
                            .ifPresent(prince -> {
                                StandardGameActions.payBlood(prince, 1);
                                StandardGameActions.gainBloodCapped(silvian, 1);
                                silvian.markUsedThisTurn(actionId);
                            });
                }));
    }

private static TriggerDefinitionBuilder smallpoxGrietCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("201299:consecutive_round_hand_damage_pox")
                .name("Smallpox Griet: Place Pox Counter on Consecutive-Round Hand Damage")
                .onCombatDamageInflicted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(smallpox -> {
                            CombatView combat = CryptCardHelpers.resolveCombat(game, context);
                            UUID targetId = context.subjectId();
                            if (combat == null || targetId == null || !game.hasView(targetId)
                                    || !context.isHandDamage()
                                    || !context.inflictorId().filter(smallpox.id()::equals).isPresent()) {
                                return;
                            }
                            View target = game.getView(targetId);
                            int round = combat.round();
                            int lastRound = combat.optionalInteger(
                                    SMALLPOX_LAST_HAND_ROUND, -1);
                            if (lastRound == round - 1) {
                                target.set(SMALLPOX_POX_COUNTERS,
                                        target.optionalInteger(SMALLPOX_POX_COUNTERS, 0) + 1);
                            }
                            combat.set(SMALLPOX_LAST_HAND_ROUND, round);
                        }));
    }

private static TriggerDefinitionBuilder smallpoxPoxCleanupOnLeaveReadyTrigger() {
        return TriggerDefinitionBuilder.create("201299:pox_cleanup_leave_ready")
                .name("Smallpox Griet: Burn Pox Counters When Leaving Ready")
                .onMinionLeaveReady()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> clearPoxCountersIfNoReadySmallpox(game));
    }

private static TriggerDefinitionBuilder smallpoxPoxCleanupOnStateCheckTrigger() {
        return TriggerDefinitionBuilder.create("201299:pox_cleanup_state_check")
                .name("Smallpox Griet: Burn Pox Counters When Not Ready")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> clearPoxCountersIfNoReadySmallpox(game));
    }

/**
     * Builds the mandatory unlock-phase environmental damage game action provided by
     * {@code Smallpox Griet} ({@code 201299}): each in-play minion with one or more pox counters
     * takes 1 environmental damage during its controller's unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder smallpoxUnlockDamage() {
        String actionId = "201299:pox_unlock_damage";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Smallpox Griet: Take 1 Damage From Pox Counter")
                .use()
                .mandatory()
                .assignable(CardRequirements.isMinion())
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.isInPlay()
                        && !subject.isContested()
                        && subject.optionalInteger(SMALLPOX_POX_COUNTERS, 0) > 0
                        && !subject.isUsedThisTurn(actionId)
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && subject.optionalId(Attributes.CONTROLLER)
                                .filter(ctrlId -> ctrlId.equals(game.view().activePlayerId()))
                                .isPresent())
                .evaluate((game, av) -> av.subject().ifPresent(infected -> {
                    infected.markUsedThisTurn(actionId);
                    if (CardRequirements.isVampire().test(game, infected)) {
                        int blood = infected.optionalInteger(Attributes.BLOOD, 0);
                        if (blood >= 1) {
                            StandardGameActions.payBlood(infected, 1);
                        } else if (infected.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                            infected.moveTo(Region.TORPOR);
                        }
                    } else if (CardRequirements.isAlly().test(game, infected)) {
                        int life = infected.optionalInteger(Attributes.LIFE, 0);
                        if (life <= 1) {
                            infected.set(Attributes.LIFE, 0);
                            infected.burn(Region.ASH_HEAP);
                        } else {
                            infected.set(Attributes.LIFE, life - 1);
                        }
                    }
                }));
    }

/**
     * Builds the permanent post-diablerie strength bonus of {@code Smudge the Ignored}
     * ({@code 201301}): +1 strength after diablerizing an older vampire for the first time.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect smudgeDiablerieStrengthEffect() {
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
                        || !host.optionalBoolean(Attributes.SMUDGE_DIABLERIE_BONUS, false)) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 strength (Smudge diablerie)");
            }
        };
    }

private static TriggerDefinitionBuilder smudgeDiablerieTrigger() {
        return TriggerDefinitionBuilder.create("201301:diablerie_older_strength")
                .name("Smudge the Ignored: +1 Strength After Diablerizing Older Vampire")
                .onDiablerieCompleted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(smudge -> {
                            if (context.victimCapacity() > smudge.integerValue(Attributes.CAPACITY, 0).value()) {
                                smudge.set(Attributes.SMUDGE_DIABLERIE_BONUS, true);
                            }
                        }));
    }

/**
     * Builds the Edge-burning maneuver-granting ability of {@code Soldat} ({@code 201304}): burn
     * The Edge to give any Black Hand vampire in combat an optional maneuver.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder soldatBurnEdgeForManeuver() {
        return GameActionDefinitionBuilder.create("201304:edge_black_hand_maneuver")
                .name("Soldat: Burn The Edge to Give a Black Hand Vampire an Optional Maneuver")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .candidates(av -> findCombatBlackHandVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && (combat.step() == CombatStep.BEFORE_RANGE || combat.step() == CombatStep.DETERMINE_RANGE)
                            && !findCombatBlackHandVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(soldat -> game.view().currentCombat()
                        .ifPresent(combat -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .ifPresent(targetId -> {
                                    if (!soldat.controllerId().equals(
                                            game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                                        return;
                                    }
                                    game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                                    CryptCardHelpers.grantTimedCombatEffectUse(game, combat, "201304:maneuver_effect",
                                            targetId, soldat.id(), "201304");
                                }))));
    }

/**
     * Builds the maneuver combat effect definition used by {@code Soldat} ({@code 201304}) when
     * burning The Edge to grant any Black Hand vampire an optional maneuver.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder soldatManeuverEffect() {
        return CombatEffectDefinition.builder("201304:maneuver_effect")
                .duration(CombatEffectDuration.ROUND)
                .initialUses(1)
                .maneuverGrant(ManeuverGrant.builder("201304:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .usableWhen((game, combat, minion, source) -> source != null
                                && source.optionalBoolean(CryptCardHelpers.GRANT_ACTIVE_ATTR, false))
                        .build());
    }

/**
     * Builds the once-per-turn bleed boost ability of {@code Spiridonas} ({@code 201310}): burn
     * {@code X+2} blood to get {@code +X} bleed for the current action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder spiridonasBurnForBleed() {
        String actionId = "201310:burn_for_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Spiridonas: Burn X+2 Blood for +X Bleed")
                .use()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(av -> 1)
                        .max(av -> av.subject()
                                .map(s -> Math.max(1, s.optionalInteger(Attributes.BLOOD, 0) - 2))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.isUsedThisTurn(actionId)
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 3) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            return act != null
                                    && subject.id().equals(act.actingMinionId())
                                    && act.actionKind() == net.vekn.vtes.enums.ActionKind.BLEED;
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(spir -> {
                    int x = av.optionalInteger(Attributes.AMOUNT, 0);
                    int cost = x + 2;
                    if (x < 1 || spir.optionalInteger(Attributes.BLOOD, 0) < cost) {
                        return;
                    }
                    StandardGameActions.payBlood(spir, cost);
                    game.view().currentAction().ifPresent(act -> act.set(
                            Attributes.BLEED_AMOUNT,
                            act.optionalInteger(Attributes.BLEED_AMOUNT, 0) + x));
                    spir.markUsedThisTurn(actionId);
                }));
    }

private static TriggerDefinitionBuilder spleenBlockedByOlderTrigger() {
        return TriggerDefinitionBuilder.create("201311:blocked_by_older_burn")
                .name("Spleen: Burn 1 Blood When Blocked by Older Vampire")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(spleen -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (action != null && blocker != null
                                    && spleen.id().equals(action.actingMinionId())
                                    && CardRequirements.isVampire().test(game, blocker)
                                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                            > spleen.integerValue(Attributes.CAPACITY, 0).value()
                                    && spleen.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(spleen, 1);
                            }
                        }));
    }

/**
     * Builds the unlock-phase transfer ability of {@code Sri Sansa} ({@code 201652}): move 1 blood
     * or life between Sri (even in torpor) and a controlled mortal or mage ally (respecting
     * capacity and starting life).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sriSansaUnlockTransfer() {
        String actionId = "201652:unlock_transfer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sri Sansa: Move 1 Blood/Life Between Sri and Controlled Mortal/Mage Ally")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(sri -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> sri.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isMortalOrMageAlly(v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(av -> List.of(
                                new ArgumentPromptSpec.OptionItem("TO_ALLY", "Move 1 blood to ally as life"),
                                new ArgumentPromptSpec.OptionItem("FROM_ALLY", "Move 1 life from ally as blood")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isMortalOrMageAlly(v)))
                .evaluate((game, av) -> av.provider().ifPresent(sri -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(ally -> {
                            String dir = av.optionalString(Attributes.OPTION).orElse("TO_ALLY");
                            if ("FROM_ALLY".equalsIgnoreCase(dir)) {
                                int life = ally.optionalInteger(Attributes.LIFE, 0);
                                if (life >= 1) {
                                    ally.set(Attributes.LIFE, life - 1);
                                    StandardGameActions.gainBloodCapped(sri, 1);
                                    sri.markUsedThisTurn(actionId);
                                }
                            } else {
                                int sriBlood = sri.optionalInteger(Attributes.BLOOD, 0);
                                int curLife = ally.optionalInteger(Attributes.LIFE, 0);
                                int startLife = ally.optionalCard()
                                        .map(c -> c.get(Card.LIFE))
                                        .map(Integer::parseInt)
                                        .orElse(curLife + 1);
                                if (sriBlood >= 1 && curLife < startLife) {
                                    StandardGameActions.payBlood(sri, 1);
                                    ally.set(Attributes.LIFE, curLife + 1);
                                    sri.markUsedThisTurn(actionId);
                                }
                            }
                        })));
    }

private static ActionModifier stravinskyBleedVsYoungerTzimisce() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                int stravCap = actingMinion.integerValue(Attributes.CAPACITY, 0).value();
                UUID targetPid = targetPlayer.id();
                boolean hasYounger = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasClan("Tzimisce").test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() < stravCap);
                return hasYounger ? 1 : 0;
            }
        };
    }

/**
     * Builds the Auspex reaction cost surcharge of {@code Strohmann} ({@code 201320}): while
     * Strohmann is acting, reaction cards requiring Auspex {@code [aus]} cost 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier strohmannAuspexReactionTax() {
        return context -> {
            Game game = context.game();
            if (game == null
                    || context.actionType() != GameActionType.REACTION
                    || context.card() == null
                    || context.card().get(Disciplines.AUSPEX) == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.sourceCardView() != null && context.sourceCardView().isInPlay()) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean strohmannActing = game.view().currentAction()
                    .flatMap(ActionView::actingMinion)
                    .filter(a -> !a.isContested()
                            && "201320".equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                    .isPresent();
            return strohmannActing ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

private static TriggerDefinitionBuilder stylesMargsBloodHuntVotesForTrigger() {
        return TriggerDefinitionBuilder.create("201321:blood_hunt_votes_for")
                .name("Styles Margs: Blood Hunt Starts With +2 Votes in Favor")
                .onBloodHuntStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(styles -> {
                            if (context.diableristId().filter(styles.id()::equals).isPresent()) {
                                ReferendumView ref = CryptCardHelpers.resolveCandidateReferendum(game, context);
                                if (ref != null) {
                                    ref.addInitialVotesFor(2);
                                }
                            }
                        }));
    }

private static ActionModifier suhailahPreyPrinceOrJusticarStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                PlayerView ctrl = actingMinion.optionalId(Attributes.CONTROLLER)
                        .map(game.view()::player)
                        .orElse(null);
                PlayerView prey = ctrl != null ? ctrl.prey() : null;
                if (prey == null || prey.isOusted()) {
                    return 0;
                }
                boolean preyHasHighTitle = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(game, v));
                return preyHasHighTitle ? 1 : 0;
            }
        };
    }

/**
     * Builds the {@code [MERGED]} referendum abstention ability of {@code Sundown (ADV)}
     * ({@code 201326}): if Sundown is ready during the polling step of any referendum, discard a
     * political action card to force any vampire to abstain.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sundownAdvMergedAbstain() {
        return GameActionDefinitionBuilder.create("201326:merged_abstain")
                .name("Sundown (MERGED): Discard a Political Action Card to Force a Vampire to Abstain")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> findPoliticalActionCardsInHand(av.game(), av.controllerId()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findNonAbstainingReadyVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.MERGED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !findPoliticalActionCardsInHand(game, provider.controllerId()).isEmpty()
                            && !findNonAbstainingReadyVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(sundown -> game.view().currentReferendum()
                        .ifPresent(ref -> av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(polCard -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .ifPresent(vampId -> {
                                            PlayerView ctrl = game.view().player(sundown.controllerId());
                                            if (ctrl == null
                                                    || polCard.optionalEnum(Attributes.REGION, Region.class, null)
                                                            != Region.HAND) {
                                                return;
                                            }
                                            polCard.moveTo(Region.ASH_HEAP);
                                            ctrl.reconcile();
                                            ref.cancelMinionVotesAndAbstain(vampId, "Sundown (ADV)");
                                        })))));
    }

/**
     * Builds the polling vote ability of {@code Sundown} ({@code 201325}): once per referendum,
     * burn 1 blood for {@code +1} vote.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sundownPollingVote() {
        return CryptCardHelpers.pollingBurnBloodForVote(
                "201325:polling_vote",
                "Sundown: Burn 1 Blood for +1 Vote (Once Per Referendum)",
                SUNDOWN_USED_REF,
                false);
    }

private static CombatModifier suppressOpposingRetainersInCombat() {
        return new CombatModifier() {
            @Override
            public boolean suppressesPermanent(Game game, View source, View permanent) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    return false;
                }
                Card card = permanent.optionalCard().orElse(null);
                if (card == null || !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                    return false;
                }
                UUID hostId = permanent.optionalId(Attributes.ATTACHED_TO).orElse(null);
                if (hostId == null) {
                    return false;
                }
                return game.view().currentCombat()
                        .filter(c -> c.isCombatant(hostId))
                        .map(c -> source.id().equals(c.opposingMinionId(hostId)))
                        .orElse(false);
            }
        };
    }

private static TriggerDefinitionBuilder sutekhMummyRecruitPoolTrigger() {
        return TriggerDefinitionBuilder.create("201327:mummy_recruit_pool")
                .name("Sutekh: Gain 1 Pool After Any Successful Mummy Ally Recruit")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(sutekh -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null || action.actingMinion().isEmpty()) {
                                return;
                            }
                            Card resolvedCard = action.sourceCard().flatMap(View::optionalCard)
                                    .or(() -> action.optionalCardId().map(game.cards()::byId))
                                    .orElse(null);
                            if (resolvedCard != null && "Ally".equalsIgnoreCase(resolvedCard.get(Card.TYPE))) {
                                String sub = resolvedCard.get(Card.SUBTYPE);
                                String name = resolvedCard.name();
                                boolean isMummy = (sub != null && sub.toLowerCase(Locale.ROOT).contains("mummy"))
                                        || (name != null && name.toLowerCase(Locale.ROOT).contains("mummy"));
                                if (isMummy) {
                                    sutekh.optionalId(Attributes.CONTROLLER)
                                            .map(game.view()::player)
                                            .filter(p -> !p.isOusted())
                                            .ifPresent(p -> p.set(Attributes.POOL, p.pool() + 1));
                                }
                            }
                        }));
    }

/**
     * Builds the unlock-phase blood-movement ability of {@code Sutekh, The Dark God}
     * ({@code 201327}): during controller's unlock phase, move 1 blood between Sutekh and another
     * ready Ministry you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sutekhUnlockMoveBlood() {
        String actionId = "201327:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sutekh: Move 1 Blood Between Sutekh and Another Ministry")
                .use()
                .argument(OptionChoiceArgument.builder(SUTEKH_DIRECTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose direction to move 1 blood")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("from_sutekh", "Move 1 blood from Sutekh"),
                                new ArgumentPromptSpec.OptionItem("to_sutekh", "Move 1 blood to Sutekh")))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready Ministry vampire you control")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(s -> findOtherControlledMinistry(
                                        av.game(), s, av.optionalString(SUTEKH_DIRECTION).orElse("from_sutekh")))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && (!findOtherControlledMinistry(game, provider, "from_sutekh").isEmpty()
                                || !findOtherControlledMinistry(game, provider, "to_sutekh").isEmpty()))
                .evaluate((game, av) -> av.provider().ifPresent(sutekh -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(other -> {
                            String dir = av.optionalString(SUTEKH_DIRECTION).orElse("from_sutekh");
                            if ("to_sutekh".equals(dir)) {
                                if (other.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(other, 1);
                                    StandardGameActions.gainBloodCapped(sutekh, 1);
                                    sutekh.markUsedThisTurn(actionId);
                                }
                            } else {
                                if (sutekh.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(sutekh, 1);
                                    StandardGameActions.gainBloodCapped(other, 1);
                                    sutekh.markUsedThisTurn(actionId);
                                }
                            }
                        })));
    }

/**
     * Builds the torpor trigger of {@code Sylvester Simms} ({@code 201329}): if Sylvester goes
     * into torpor, each Methuselah burns 1 pool.
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition sylvesterEnterTorporTrigger() {
        return TriggerDefinitionBuilder.create("201329:torpor_pool_burn")
                .onMinionEnterTorpor()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, ctx) -> {
                    if (game.view().players() == null) {
                        return;
                    }
                    for (PlayerView player : game.view().players()) {
                        if (!player.isOusted()) {
                            StandardGameActions.payPool(game, player, 1);
                        }
                    }
                })
                .build();
    }

/**
     * Builds the out-of-turn master bonus ability of {@code Synesios} ({@code 201331}): after
     * controller plays an out-of-turn master card, burn 1 pool to gain {@code +1} master phase
     * action at the start of controller's next master phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder synesiosOotBonusMasterAction() {
        return GameActionDefinitionBuilder.create("201331:oot_bonus_master_action")
                .name("Synesios: Burn 1 Pool for +1 Master Action Next Turn")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(SYNESIOS_OOT_READY, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.pool() >= 1;
                })
                .evaluate((game, av) -> av.provider().ifPresent(syn -> {
                    PlayerView ctrl = game.view().player(syn.controllerId());
                    if (ctrl == null || ctrl.pool() < 1) {
                        return;
                    }
                    StandardGameActions.payPool(game, ctrl, 1);
                    ctrl.set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN,
                            ctrl.optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0) + 1);
                    syn.set(SYNESIOS_OOT_READY, (String) null);
                }));
    }

private static TriggerDefinitionBuilder synesiosOutOfTurnMasterTrigger() {
        return TriggerDefinitionBuilder.create("201331:oot_master_bonus")
                .name("Synesios: Arm Bonus Master Action on Out-of-Turn Master Play")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(syn -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            UUID actingPlayerId = context.actingPlayerId().orElse(null);
                            if (playedCard == null || actingPlayerId == null
                                    || !"Master".equalsIgnoreCase(playedCard.get(Card.TYPE))
                                    || !actingPlayerId.equals(syn.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            boolean outOfTurn = (playedCard.get(Card.SUBTYPE) != null
                                    && playedCard.get(Card.SUBTYPE).toLowerCase(Locale.ROOT).contains("out-of-turn"))
                                    || game.view().optionalId(Attributes.ACTIVE_PLAYER)
                                            .map(activeId -> !actingPlayerId.equals(activeId))
                                            .orElse(false);
                            if (outOfTurn) {
                                syn.set(SYNESIOS_OOT_READY, true);
                            }
                        }));
    }

/**
     * Builds the post-equip unlock ability of {@code Synner-G} ({@code 201332}): during the
     * resolve-action ({@link ActionState#POST_ACTION}) step of a successful action in which
     * Synner-G equipped with an electronic equipment, unlock Synner-G.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder synnerGUnlock() {
        String actionId = "201332:equip_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Synner-G: Unlock After Equipping Electronic Equipment")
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
                    return action.sourceCard().flatMap(View::optionalCard)
                            .or(() -> action.optionalCardId().map(game.cards()::byId))
                            .map(Card::isElectronic)
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(synner -> {
                    synner.set(Attributes.LOCKED, false);
                    game.reconcile();
                }));
    }

private static CombatModifier werewolfDamageAggravated() {
        return new CombatModifier() {
            @Override
            public boolean shouldUpgradeDamageToAggravated(
                    Game game, CombatView combat, View source, DamagePacket packet, View target) {
                if (!source.id().equals(target.id())) {
                    return false;
                }
                UUID dmgSrcId = packet.sourceEntityId();
                return dmgSrcId != null && game.hasView(dmgSrcId) && CryptCardHelpers.isWerewolf(game.getView(dmgSrcId));
            }
        };
    }
}
