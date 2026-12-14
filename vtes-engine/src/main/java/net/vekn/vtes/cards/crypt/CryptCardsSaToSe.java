package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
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
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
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
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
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
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsSaToSe, 61 cards).
 */
public final class CryptCardsSaToSe {

    private CryptCardsSaToSe() {
    }

    /**
     * Registers part 1 of CryptCardsSaToSe (35 cards: Saankaláxt through Sasha Miklos).
     *
     * @param cards destination card map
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
                                            PlayerView actorPlayer = action.actingPlayer();
                                            action.optionalId(Attributes.TARGET_CARD)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                                                    .filter(v -> actorPlayer.id().equals(v.ownerId()))
                                                    .filter(v -> v.optionalCard()
                                                            .map(CryptCardHelpers::isEquipmentCard)
                                                            .orElse(false))
                                                    .ifPresent(eq -> {
                                                        eq.set(Attributes.INDEX, actorPlayer.hand().size());
                                                        eq.moveTo(Region.HAND);
                                                        game.view().appendCurrentActionLogDetail(
                                                                "Sakhar revealed "
                                                                        + eq.optionalCard().map(Card::name).orElse("equipment")
                                                                        + " and put it in hand");
                                                    });
                                            actorPlayer.reconcile();
                                            actorPlayer.shuffle(actorPlayer.library());
                                            game.reconcile();
                                        }))
                                .assignable(CardRequirements.isVampire())
                                .usable(CardRequirements.allOf(
                                        CardRequirements.inPhase(Phase.MINION),
                                        CardRequirements.isActivePlayer(),
                                        CardRequirements.isReadyAndUnlocked(),
                                        (game, subject) -> subject != null
                                                && !subject.isAnyContested()
                                                && !CombatModifier.isPermanentSuppressed(game, subject)))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .selections(0, 1)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.LIBRARY)
                                        .candidates(actionView -> {
                                            UUID ctrlId = actionView.controllerId();
                                            return actionView.game().views()
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                            && ctrlId.equals(v.ownerId())
                                                            && v.optionalCard()
                                                                    .map(CryptCardHelpers::isEquipmentCard)
                                                                    .orElse(false))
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
                                .postActionUse()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay()
                                            || provider.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, provider)
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                                            || subject == null
                                            || !subject.id().equals(provider.controllerId())
                                            || !subject.id().equals(game.view().activePlayerId())
                                            || game.view().currentGameAction().isPresent()
                                            || game.view().currentWindow() != GameWindow.POST_ACTION) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null
                                            || action.state() != ActionState.POST_ACTION
                                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                                            || !provider.id().equals(action.actingMinionId())
                                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                                        return false;
                                    }
                                    return action.optionalCardId()
                                            .map(id -> game.cards().byId(id))
                                            .or(() -> action.sourceCard().flatMap(View::optionalCard))
                                            .map(c -> "Death and the Soul".equalsIgnoreCase(c.get(Card.PATH)))
                                            .orElse(false);
                                })
                                .evaluate((game, actionView) -> actionView.provider()
                                        .filter(sakura -> sakura.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !sakura.isAnyContested()
                                                && !CombatModifier.isPermanentSuppressed(game, sakura)
                                                && sakura.optionalBoolean(Attributes.LOCKED, false)
                                                && sakura.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .ifPresent(sakura -> {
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
                        .gameAction(CryptCardHelpers.enterCombatAction(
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
                        .disciplines("pot pro CEL PRE")
                        .costModifier(salvadorGarciaCostDiscount()));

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
                        .actionModifier(CryptCardHelpers.interceptVsClan(1, true, false, "Lasombra"))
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
                        .trigger(saschaCombatEndTorporFallbackTrigger())
                        .providedGameAction(saschaTorporHandSize()));

        add(cards, CardBuilder.create("201245")
                        .name("Sascha Vykos, The Angel of Caine (G2 ADV)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Washington, D.C.")
                        .disciplines("ani dom AUS THA VIC")
                        .advanced()
                        .attributeEffect(saschaAdvMergedCardinalEffect())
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
     * Registers part 2 of CryptCardsSaToSe (26 cards: Saul Meira through Seterpenre).
     *
     * @param cards destination card map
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
                        .strength(2)
                        .combatModifier(saulotBaaliImmunity())
                        .providedGameAction(saulotUnlockMoveBlood()));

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
                        .disciplines("dem FOR MEL PRE")
                        .combatModifier(sayshilaForbidOpposingPressContinue())
                        .providedGameAction(sayshilaPollingLockForVotes()));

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
                        .disciplines("tha")
                        .providedGameAction(schuylerPreyReturnCard()));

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
                        .disciplines("aus dem")
                        .gameAction(seanRycekBurnBoonAction())
                        .providedGameAction(seanRycekPollingVotes()));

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
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                                .filter(v -> action.actingPlayerId().equals(v.controllerId()))
                                                .filter(v -> CardRequirements.isMinion().test(game, v))
                                                .ifPresent(target -> {
                                                    if (CardRequirements.isVampire().test(game, target)) {
                                                        StandardGameActions.gainBloodCapped(target, 2);
                                                    } else {
                                                        int startingLife = target.optionalInteger(Attributes.STARTING_LIFE)
                                                                .orElseGet(() -> CryptCardHelpers.parseStartingLife(
                                                                        target.optionalCard().orElse(null)));
                                                        int curLife = target.optionalInteger(Attributes.LIFE, 0);
                                                        if (curLife < startingLife) {
                                                            target.set(Attributes.LIFE, Math.min(startingLife, curLife + 2));
                                                        }
                                                    }
                                                })))
                                .assignable(CardRequirements.isVampire())
                                .usable(CardRequirements.allOf(
                                        CardRequirements.inPhase(Phase.MINION),
                                        CardRequirements.isActivePlayer(),
                                        CardRequirements.isReadyAndUnlocked()))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(actionView -> {
                                            UUID ctrlId = actionView.controllerId();
                                            return actionView.game().views()
                                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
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
                        .disciplines("pre OBF SER THA")
                        .combatEffect(serenSukardiTorporStrike())
                        .combatModifier(serenSukardiStrikeGate()));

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
                        .disciplines("obf ANI CHI DOM OBT POT")
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "serviusHandSizeBonus",
                                "Each Methuselah gets +1 hand size per ready vampire with capacity above 7 they control")));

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

    }

    /** Turn-scoped marker recording {@code Saqqaf} ({@code 201236}) pool gain. */
    public static final String SAQQAF_POOL_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("saqqafPoolUsed");
    /** Counter on {@code Sascha Vykos (ADV)} ({@code 201245}) tracking pending post-master draws. */
    public static final String SASCHA_ADV_DRAW_COUNT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("saschaAdvDrawCount");
    /** Flag on {@code Sascha Vykos} ({@code 201244}) awaiting optional hand-size increase. */
    public static final String SASCHA_HAND_SIZE_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("saschaHandSizeReady");
    private static final String SASCHA_HAND_SIZE_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("saschaHandSizeUsed");
    private static final String SEBASTIEN_BLEED_ACTION = "sebastienBleedAction";
    /** Persistent marker on {@code Sela} ({@code 201259}) recording whether she currently held Archbishop. */
    public static final String SELA_ARCHBISHOP_FIRED = "selaArchbishopFired";
    /** CSV of acting Methuselah hand card UUIDs revealed to {@code Sergei Voshkov} ({@code 201267}). */
    public static final String SERGEI_REVEALED_HAND = MarkerLifetime.ACTION_END.key("sergeiRevealedHand");
    private static final String SERGEI_USED_BLOCK = MarkerLifetime.ACTION_END.key("sergeiUsedBlock");
    private static final String SETERPENRE_ENTER_PENDING = Attributes.SETERPENRE_ENTER_PENDING;
    private static final String SETERPENRE_ENTER_SEEN = Attributes.SETERPENRE_ENTER_SEEN;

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
                                && !v.isAnyContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasActualTitle(titles).test(game, v));
                return hasTitle ? delta : 0;
            }
        };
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

private static List<UUID> findOpponentAlliesOrRetainers(Game game, View seb) {
        UUID ctrlId = seb.controllerId();
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard()
                        .map(c -> c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findPreyInPlayMinions(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isAnyContested())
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
                && !v.isAnyContested()
                && !v.id().equals(saul.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && v.optionalBoolean(Attributes.LOCKED, false)
                && isVampire().test(game, v)
                && CardRequirements.isBlackHand().test(game, v);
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
                        .variableBloodCost((game, action) -> 1)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View equip = action.targetCard().orElse(null);
                            if (actor == null || equip == null
                                    || !equip.isInPlay()
                                    || equip.isAnyContested()
                                    || actor.controllerId().equals(equip.optionalId(Attributes.CONTROLLER).orElse(null))
                                    || Boolean.parseBoolean(actor.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                                    || !equip.optionalCard().map(CryptCardHelpers::isEquipmentCard).orElse(false)) {
                                return;
                            }
                            net.vekn.vtes.cards.library.LibraryCardSupport.transferEquipmentOrRetainer(
                                    game, equip, actor);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> v.optionalCard()
                                        .map(CryptCardHelpers::isEquipmentCard)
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
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && !Boolean.parseBoolean(subject.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                                && game.views().anyMatch(v ->
                                        v.isInPlay()
                                                && !v.isAnyContested()
                                                && v.optionalCard()
                                                        .map(CryptCardHelpers::isEquipmentCard)
                                                        .orElse(false)
                                                && !subject.controllerId().equals(
                                                        v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

/**
     * Builds the unlock-phase blood-transfer ability of {@code Sabine Lafitte} ({@code 201217}):
     * during controller's unlock phase (even in torpor), move 1 blood from Sabine to any controlled
     * Tremere vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sabineUnlockBloodAbility() {
        String actionId = "201217:unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sabine Lafitte: Move 1 Blood to Controlled Tremere")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .candidates(av -> av.provider().map(sabine -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> !v.id().equals(sabine.id()))
                                .filter(v -> sabine.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(av.game(), v))
                                .filter(v -> hasClan("Tremere").test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isVampire().test(game, v)
                                && hasClan("Tremere").test(game, v)))
                .evaluate((game, av) -> av.provider()
                        .filter(sabine -> sabine.isInPlay()
                                && !sabine.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sabine)
                                && !sabine.isUsedThisTurn(actionId)
                                && sabine.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .ifPresent(sabine -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(target -> target.isInPlay()
                                        && !target.isAnyContested()
                                        && !target.id().equals(sabine.id())
                                        && sabine.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && isVampire().test(game, target)
                                        && hasClan("Tremere").test(game, target))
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
                if (!source.id().equals(minion.id()) || referendum.isBloodHunt()) {
                    return false;
                }
                return referendum.callingMinionId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(caller -> !caller.isAnyContested()
                                && CardRequirements.isVampire().test(game, caller)
                                && CardRequirements.hasTitle(Title.PRINCE).test(game, caller))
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
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 3
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)) {
                        return false;
                    }
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    return pending != null
                            && pending.definition().type() == GameActionType.MASTER
                            && pending.state() != GameActionState.CANCELLED;
                })
                .evaluate((game, av) -> av.provider()
                        .filter(sant -> sant.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sant.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sant)
                                && sant.optionalInteger(Attributes.BLOOD, 0) >= 3)
                        .ifPresent(sant -> {
                            StandardGameActions.payBlood(sant, 3);
                            // [LSJ 20090601-2] / [RBK cancel-a-card]: canceled master card's cost is still paid.
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                parent.set(Attributes.COST_STILL_PAID, true);
                            }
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
                if (host == null || host.isAnyContested() || host.game() == null
                        || CombatModifier.isPermanentSuppressed(host.game(), host)) {
                    return current;
                }
                int uniqueHgs = (int) host.game().views()
                        .filter(v -> v.isInPlay() && !v.isAnyContested())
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
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(saqqaf -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !saqqaf.id().equals(action.actingMinionId())
                                    || saqqaf.optionalBoolean(SAQQAF_POOL_USED, false)
                                    || !ActionModifier.actionCardRequiresDiscipline(
                                            game, action, Disciplines.SERPENTIS)) {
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
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(sargon -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context) && action != null
                                    && sargon.id().equals(action.actingMinionId())
                                    && sargon.controllerId() != null) {
                                PlayerView ctrl = game.view().player(sargon.controllerId());
                                if (ctrl != null && !ctrl.isOusted()) {
                                    game.view().setEdgeHolder(sargon.controllerId());
                                }
                            }
                        }));
    }

/**
     * Builds the {@code [MERGED]} unlock-phase corruption-counter ability of
     * {@code Sarrasine (ADV)} ({@code 201243}): if ready during controller's unlock phase, put 1
     * corruption counter on a minion controlled by prey (ready or torpor).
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
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.provider()
                                .map(s -> findPreyInPlayMinions(av.game(), s))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && !findPreyInPlayMinions(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider()
                        .filter(sar -> sar.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sar.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sar)
                                && sar.optionalBoolean(Attributes.MERGED, false)
                                && !sar.isUsedThisTurn(actionId))
                        .ifPresent(sar -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(target -> findPreyInPlayMinions(game, sar).contains(target.id()))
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
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                .evaluate((game, av) -> av.provider()
                        .filter(sarrasine -> sarrasine.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sarrasine.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sarrasine))
                        .ifPresent(sarrasine -> {
                            PlayerView ctrl = game.view().player(sarrasine.controllerId());
                            if (ctrl != null
                                    && ctrl.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                                game.view().clearEdge();
                                ctrl.set(Attributes.MASTER_ACTIONS,
                                        ctrl.optionalInteger(Attributes.MASTER_ACTIONS, 0) + 1);
                            }
                        }));
    }

/**
     * Builds the optional card-draw ability of {@code Sascha Vykos, The Angel of Caine (ADV)}
     * ({@code 201245}): if Sascha is ready, controller can draw 1 card after another Methuselah
     * plays a master card (and must discard down to hand size afterward per {@code [ANK 20190606-2]}).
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
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(SASCHA_ADV_DRAW_COUNT, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider()
                        .filter(sascha -> sascha.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sascha.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sascha))
                        .ifPresent(sascha -> {
                            PlayerView ctrl = game.view().player(sascha.controllerId());
                            int count = sascha.optionalInteger(SASCHA_ADV_DRAW_COUNT, 0);
                            if (ctrl == null || count < 1 || ctrl.library().isEmpty()) {
                                return;
                            }
                            CryptCardHelpers.drawTopLibraryCard(ctrl);
                            if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                                ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING,
                                        ctrl.optionalInteger(Attributes.FRAGMENT_DISCARD_PENDING, 0) + 1);
                            }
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
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(sascha -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            UUID actingPlayerId = context.actingPlayerId().orElse(null);
                            if (playedCard == null || actingPlayerId == null
                                    || context.gameActionType().orElse(null) != GameActionType.MASTER
                                    || !"Master".equalsIgnoreCase(playedCard.get(Card.TYPE))
                                    || actingPlayerId.equals(sascha.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            sascha.set(SASCHA_ADV_DRAW_COUNT,
                                    sascha.optionalInteger(SASCHA_ADV_DRAW_COUNT, 0) + 1);
                        }));
    }

/**
     * Builds the {@code [MERGED]} Sabbat Cardinal title replacement of
     * {@code Sascha Vykos, The Angel of Caine (ADV)} ({@code 201245}).
     *
     * @return dynamic {@link AttributeEffect} replacing Archbishop with {@link Title#CARDINAL} when merged &amp; Sabbat
     */
    private static AttributeEffect saschaAdvMergedCardinalEffect() {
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
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null
                        || host.isAnyContested()
                        || (host.game() != null && CombatModifier.isPermanentSuppressed(host.game(), host))
                        || !host.optionalBoolean(Attributes.MERGED, false)
                        || host.enumValue(Attributes.SECT, Sect.class).value() != Sect.SABBAT) {
                    return value;
                }
                return value.alter(Title.CARDINAL.name(), "Sabbat Cardinal (Merged)");
            }
        };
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
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalBoolean(SASCHA_HAND_SIZE_READY, false)
                        && !provider.optionalBoolean(SASCHA_HAND_SIZE_USED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider()
                        .filter(sascha -> sascha.isInPlay()
                                && !sascha.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sascha)
                                && sascha.optionalBoolean(SASCHA_HAND_SIZE_READY, false)
                                && !sascha.optionalBoolean(SASCHA_HAND_SIZE_USED, false))
                        .ifPresent(sascha -> {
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
                .onMinionEnterTorpor()
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(sascha -> {
                            UUID enteringId = context.subjectId();
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (enteringId == null || combat == null
                                    || !combat.isCombatant(sascha.id())
                                    || !enteringId.equals(combat.opposingMinionId(sascha.id()))
                                    || sascha.optionalBoolean(SASCHA_HAND_SIZE_USED, false)
                                    || !game.hasView(enteringId)
                                    || !CardRequirements.isVampire().test(game, game.getView(enteringId))) {
                                return;
                            }
                            sascha.set(SASCHA_HAND_SIZE_READY, true);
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
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && game.view().currentWindow() == GameWindow.DISCARD_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && game.views().anyMatch(v -> isLockedOtherBlackHandVampire(game, provider, v)))
                .evaluate((game, av) -> av.provider()
                        .filter(saul -> saul.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !saul.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, saul)
                                && saul.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .ifPresent(saul -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(target -> isLockedOtherBlackHandVampire(game, saul, target))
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
                if (ctx == null || ctx.payingMinion() == null || ctx.actionType() != GameActionType.REACTION) {
                    return CostDelta.ZERO;
                }
                if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isAnyContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || (ctx.game() != null && CombatModifier.isPermanentSuppressed(ctx.game(), source))
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isAnyContested()
                        || ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || (ctx.game() != null && CombatModifier.isPermanentSuppressed(ctx.game(), ctx.payingMinion()))
                        || !"201253".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                return CostDelta.blood(1);
            }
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
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(scout -> {
                            PlayerView ctrl = av.game().view().player(scout.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            if (prey == null || prey.isOusted()) {
                                return List.<UUID>of();
                            }
                            UUID preyId = prey.id();
                            int scoutCap = scout.integerValue(Attributes.CAPACITY, 0).value();
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isAnyContested())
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
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !inPhase(Phase.UNLOCK).test(game, subject)
                            || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                            || game.view().currentGameAction().isPresent()
                            || !isActivePlayer().test(game, subject)
                            || provider.isUsedThisTurn(actionId)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    if (prey == null || prey.isOusted()) {
                        return false;
                    }
                    UUID preyId = prey.id();
                    int scoutCap = provider.integerValue(Attributes.CAPACITY, 0).value();
                    return game.views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isAnyContested()
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && (isAlly().test(game, v)
                                            || (isVampire().test(game, v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < scoutCap)));
                })
                .evaluate((game, av) -> av.provider()
                        .filter(scout -> scout.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !scout.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, scout)
                                && !scout.isUsedThisTurn(actionId)
                                && scout.optionalInteger(Attributes.BLOOD, 0) >= 2)
                        .ifPresent(scout -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(target -> {
                                    PlayerView ctrl = game.view().player(scout.controllerId());
                                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                                    int scoutCap = scout.integerValue(Attributes.CAPACITY, 0).value();
                                    return prey != null && !prey.isOusted()
                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !target.isAnyContested()
                                            && !target.optionalBoolean(Attributes.LOCKED, false)
                                            && prey.id().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && (isAlly().test(game, target)
                                                    || (isVampire().test(game, target)
                                                            && target.integerValue(Attributes.CAPACITY, 0).value() < scoutCap));
                                })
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
                        .resolveAction((game, action) -> {
                            View seb = action.actingMinion();
                            View target = action.targetCard().or(action::targetMinion).orElse(null);
                            if (target == null || !target.isInPlay() || target.isAnyContested()
                                    || seb.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            UUID prevCtrl = target.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (target.optionalCard().map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false)) {
                                if (Boolean.parseBoolean(seb.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
                                    return;
                                }
                                net.vekn.vtes.cards.library.LibraryCardSupport.transferEquipmentOrRetainer(
                                        game, target, seb);
                            } else {
                                target.set(Attributes.CONTROLLER, seb.controllerId());
                                target.syncProvidedGameActions();
                                game.checkContest(target);
                                for (View att : List.copyOf(target.attachedViews())) {
                                    if (att.isInPlay()
                                            && prevCtrl != null
                                            && prevCtrl.equals(att.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                        att.set(Attributes.CONTROLLER, seb.controllerId());
                                        att.syncProvidedGameActions();
                                        game.checkContest(att);
                                    }
                                }
                            }
                            game.reconcile();
                        }))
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
                                && !actor.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, actor)
                                && actor.optionalBoolean(Attributes.MERGED, false)
                                && !findOpponentAlliesOrRetainers(game, actor).isEmpty()));
    }

/**
     * Builds the ally/retainer cost discount of {@code Sébastien Goulet} ({@code 201257}): allies
     * and retainers cost Sébastien 1 less blood or pool (works both base and merged with ADV {@code 201258}).
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier sebastienAllyRetainerDiscount() {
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
                        || context.actionType() == GameActionType.USE
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isAnyContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || (context.game() != null && CombatModifier.isPermanentSuppressed(context.game(), source))
                            || !source.id().equals(context.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else {
                    String cid = context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null);
                    boolean isSeb = "201257".equals(cid)
                            || ("201258".equals(cid) && context.payingMinion().optionalBoolean(Attributes.MERGED, false));
                    if (!isSeb
                            || context.payingMinion().isAnyContested()
                            || context.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || (context.game() != null
                                    && CombatModifier.isPermanentSuppressed(context.game(), context.payingMinion()))) {
                        return CostDelta.ZERO;
                    }
                }
                Card card = context.card();
                if (!card.isAlly() && !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                    return CostDelta.ZERO;
                }
                if (context.basePoolCost() + context.variablePoolCost() > 0) {
                    return CostDelta.pool(-1);
                }
                if (context.baseBloodCost() + context.variableBloodCost() > 0) {
                    return CostDelta.blood(-1);
                }
                return CostDelta.ZERO;
            }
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
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(sela -> {
                            boolean isArchbishop = CardRequirements.hasActualTitle(Title.ARCHBISHOP).test(game, sela);
                            if (!isArchbishop) {
                                if (sela.optionalBoolean(SELA_ARCHBISHOP_FIRED, false)) {
                                    sela.set(SELA_ARCHBISHOP_FIRED, (String) null);
                                }
                                return;
                            }
                            if (sela.optionalBoolean(SELA_ARCHBISHOP_FIRED, false)) {
                                return;
                            }
                            sela.set(SELA_ARCHBISHOP_FIRED, true);
                            // If Sela (ADV, printed Archbishop) already held Archbishop before merging, do not fire on merge.
                            if ("201260".equals(sela.optionalString(Attributes.CARD_ID).orElse(null))
                                    && sela.optionalBoolean(Attributes.MERGED, false)) {
                                return;
                            }
                            PlayerView ctrl = sela.optionalId(Attributes.CONTROLLER)
                                    .map(game.view()::player)
                                    .orElse(null);
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            if (prey != null && !prey.isOusted()) {
                                game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isAnyContested())
                                        .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> CardRequirements.isVampire().test(game, v))
                                        .filter(v -> CardRequirements.hasActualTitle(Title.BISHOP).test(game, v))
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
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .filter(a -> a.effectiveTargetPlayerId().map(subject.id()::equals).orElse(false))
                                .filter(a -> isPreResolutionBleedState(a.state()))
                                .filter(a -> Optional.of(subject.id()).equals(a.impulsePlayerId()))
                                .isPresent())
                .evaluate((game, av) -> av.provider()
                        .filter(serenna -> serenna.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !serenna.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, serenna)
                                && !serenna.isUsedThisTurn(actionId)
                                && serenna.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .ifPresent(serenna -> game.view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED
                                        && isPreResolutionBleedState(a.state()))
                                .ifPresent(action -> {
                                    StandardGameActions.payBlood(serenna, 1);
                                    int cur = action.optionalInteger(Attributes.BLEED_AMOUNT, 0);
                                    action.set(Attributes.BLEED_AMOUNT, cur - 2);
                                    serenna.markUsedThisTurn(actionId);
                                })));
    }

    private static boolean isPreResolutionBleedState(ActionState state) {
        return state == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || state == ActionState.MODIFY_ACTION
                || state == ActionState.SELECT_BLOCKERS
                || state == ActionState.BLOCK_ATTEMPT
                || state == ActionState.BLOCKS_DECLINED;
    }

/**
     * Builds the block-inspection and optional discard ability of {@code Sergei Voshkov, The Eye}
     * ({@code 201267}): when Sergei blocks, look at the acting Methuselah's hand and optionally
     * burn 1 blood to discard 1 action card from it (with replacement draw per {@code [ANK 20211020]}
     * / {@code [PIB 20121031]}) before block resolution.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sergeiBlockDiscardAction() {
        return GameActionDefinitionBuilder.create("201267:block_discard_action")
                .name("Sergei Voshkov: Inspect Acting Methuselah's Hand & Optionally Burn 1 Blood to Discard 1 Action Card")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .selections(0, 1)
                        .description("Choose an Action card from the acting Methuselah's hand to discard (optional, costs 1 blood)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .filter(sergei -> sergei.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .flatMap(ignored -> av.game().view().currentAction())
                                .map(a -> av.game().view().player(a.actingPlayerId()))
                                .map(p -> p.hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(CryptCardsSaToSe::isActionCard)
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.ACTION_BLOCKED
                            || !action.blockingMinionId().map(provider.id()::equals).orElse(false)
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    String blockToken = action.id() + ":" + action.blockAttempt();
                    return !blockToken.equals(provider.optionalString(SERGEI_USED_BLOCK).orElse(null));
                })
                .evaluate((game, av) -> av.provider()
                        .filter(sergei -> sergei.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sergei.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sergei))
                        .ifPresent(sergei -> game.view().currentAction()
                                .filter(action -> action.state() == ActionState.ACTION_BLOCKED
                                        && action.blockingMinionId().map(sergei.id()::equals).orElse(false))
                                .ifPresent(action -> {
                                    PlayerView actingPlayer = game.view().player(action.actingPlayerId());
                                    if (actingPlayer == null) {
                                        return;
                                    }
                                    // Reveal hand BEFORE any replacement draw ([ANK 20211020] / [PIB 20121031]).
                                    String revealed = actingPlayer.hand().stream()
                                            .map(c -> c.optionalString(Attributes.CARD_ID).orElse(""))
                                            .filter(s -> !s.isBlank())
                                            .collect(Collectors.joining(","));
                                    sergei.set(SERGEI_REVEALED_HAND, revealed);
                                    sergei.set(Attributes.PRIVATE_PEEK_VIEWER, sergei.controllerId());
                                    sergei.set(Attributes.PRIVATE_PEEK_HAND_TARGET, actingPlayer.id());
                                    av.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .filter(ignored -> sergei.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                            .map(game::getView)
                                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                    && actingPlayer.id().equals(c.ownerId())
                                                    && c.optionalCard().map(CryptCardsSaToSe::isActionCard).orElse(false))
                                            .ifPresent(targetCard -> {
                                                String defId = targetCard.optionalString(Attributes.CARD_ID).orElse(null);
                                                StandardGameActions.payBlood(sergei, 1);
                                                StandardGameActions.discardCardFromHandWithoutDraw(
                                                        game, actingPlayer.id(), targetCard.id());
                                                game.queue().push(new net.vekn.vtes.events.TriggerEvent(
                                                        TriggerContext.cardDiscarded(targetCard.id(), actingPlayer.id())));
                                                actingPlayer.enqueueDrawContext(
                                                        net.vekn.vtes.effects.DrawContext.discardReplacement(
                                                                targetCard.id(), defId));
                                                net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(
                                                        game, actingPlayer.id());
                                            });
                                    sergei.set(SERGEI_USED_BLOCK, action.id() + ":" + action.blockAttempt());
                                })));
    }

/**
     * Builds the enter-play discipline-attachment ability of {@code Seterpenre} ({@code 201269}):
     * put up to 4 master Discipline cards on him from hand, ash heap, and/or library (shuffle
     * afterward; works even if contested on entry per {@code [LSJ 20080526]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder seterpenreEnterPlayDisciplines() {
        String actionId = "201269:enter_play_disciplines";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Seterpenre: Attach Up to 4 Master Discipline Cards from Hand, Ash Heap, or Library")
                .use()
                .allowOutOfPlayProvider()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.ASH_HEAP, Region.LIBRARY)
                        .selections(1, 4)
                        .candidates(av -> av.provider().map(seter -> findEligibleDisciplineCards(av.game(), seter))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && (provider.isInPlay()
                                || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.CONTESTED)
                        && provider.optionalBoolean(SETERPENRE_ENTER_PENDING, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !findEligibleDisciplineCards(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider()
                        .filter(seter -> seter.optionalBoolean(SETERPENRE_ENTER_PENDING, false))
                        .ifPresent(seter -> {
                            seter.set(SETERPENRE_ENTER_PENDING, (String) null);
                            PlayerView ctrl = game.view().player(seter.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            List<UUID> ids = CryptCardHelpers.parseUuidList(
                                    av.optionalString(Attributes.TARGET_CARD).orElse(""));
                            boolean touchedLibrary = false;
                            boolean touchedHand = false;
                            int attachedCount = 0;
                            for (UUID cid : ids) {
                                if (attachedCount >= 4 || !game.hasView(cid)) {
                                    continue;
                                }
                                CardView card = game.getView(cid, CardView.class);
                                Region reg = card.optionalEnum(Attributes.REGION, Region.class, null);
                                if (!StandardGameActions.isDisciplineCard(card)
                                        || !ctrl.id().equals(card.ownerId())
                                        || (reg != Region.HAND && reg != Region.ASH_HEAP && reg != Region.LIBRARY)) {
                                    continue;
                                }
                                if (reg == Region.LIBRARY) {
                                    touchedLibrary = true;
                                } else if (reg == Region.HAND) {
                                    touchedHand = true;
                                }
                                card.moveTo(Region.IN_PLAY);
                                seter.attachView(card);
                                attachedCount++;
                            }
                            ctrl.reconcile();
                            if (touchedLibrary) {
                                ctrl.shuffle(ctrl.library());
                            }
                            if (touchedHand) {
                                net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                            }
                            ctrl.reconcile();
                            game.reconcile();
                        }));
    }

private static TriggerDefinitionBuilder seterpenreEnterPlayTrigger() {
        return TriggerDefinitionBuilder.create("201269:enter_play_disciplines")
                .name("Seterpenre: Arm Master Discipline Search on Entering Play")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay()
                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.CONTESTED)
                        .filter(v -> !v.optionalBoolean(SETERPENRE_ENTER_SEEN, false))
                        .ifPresent(seter -> {
                            seter.set(SETERPENRE_ENTER_SEEN, true);
                            seter.set(SETERPENRE_ENTER_PENDING, true);
                        }));
    }

/**
     * Builds the capacity-neutralization {@link AttributeEffect} of {@code Seterpenre}
     * ({@code 201269}): discipline cards attached to Seterpenre do not increase his capacity
     * (offsetting only active non-suppressed attached discipline cards that actually grant capacity,
     * excluding {@code Maleficia}/{@code Striga}).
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
                if (host == null || host.isAnyContested()
                        || (host.game() != null && CombatModifier.isPermanentSuppressed(host.game(), host))) {
                    return current;
                }
                int capGrantingDiscCount = (int) host.attachedViews().stream()
                        .filter(att -> att.isInPlay()
                                && !att.isAnyContested()
                                && (host.game() == null || !CombatModifier.isPermanentSuppressed(host.game(), att)))
                        .filter(StandardGameActions::isDisciplineCard)
                        .filter(att -> att.optionalCard()
                                .map(c -> c.attributeEffects().stream()
                                        .anyMatch(eff -> Attributes.CAPACITY.equals(eff.attribute())))
                                .orElse(false))
                        .count();
                if (capGrantingDiscCount <= 0) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 10;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base - capGrantingDiscCount),
                                "Seterpenre ignores capacity bonus from " + capGrantingDiscCount + " discipline card(s)");
            }
        };
    }

private static TriggerDefinitionBuilder saschaCombatEndTorporFallbackTrigger() {
        return TriggerDefinitionBuilder.create("201244:combat_end_torpor_fallback")
                .name("Sascha Vykos: Fallback Hand Size Arm if Opposing Vampire Ended Combat in Torpor")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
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
     * Builds the Anarch/Baron card cost reduction of {@code Salvador Garcia} ({@code 201226}):
     * while Salvador is ready, cards requiring an Anarch (or Baron per {@code [LSJ 20050128]} /
     * {@code [LSJ 20080603]}) cost controller and controlled Anarchs 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier salvadorGarciaCostDiscount() {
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
                if (ctx == null || ctx.card() == null || ctx.actionType() == GameActionType.USE
                        || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                if (source == null
                        || source.isAnyContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || (ctx.game() != null && CombatModifier.isPermanentSuppressed(ctx.game(), source))) {
                    return CostDelta.ZERO;
                }
                Card card = ctx.card();
                boolean requiresAnarchOrBaron = Sect.ANARCH.name().equalsIgnoreCase(card.get(Card.SECT))
                        || Title.BARON.name().equalsIgnoreCase(card.get(Card.TITLE));
                if (!requiresAnarchOrBaron) {
                    return CostDelta.ZERO;
                }
                UUID salvCtrl = source.optionalId(Attributes.CONTROLLER).orElse(null);
                if (salvCtrl == null) {
                    return CostDelta.ZERO;
                }
                boolean eligiblePayer = false;
                if (ctx.payingMinion() != null) {
                    eligiblePayer = salvCtrl.equals(ctx.payingMinion().optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.hasSect(Sect.ANARCH).test(ctx.game(), ctx.payingMinion());
                } else if (ctx.payingPlayer() != null) {
                    eligiblePayer = salvCtrl.equals(ctx.payingPlayer().id());
                }
                if (!eligiblePayer) {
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

/**
     * Builds the Baali damage-immunity modifier of {@code Saulot, The Wanderer} ({@code 201248}):
     * all damage inflicted on Saulot by Baali is reduced to 0.
     *
     * @return configured {@link CombatModifier}
     */
    private static CombatModifier saulotBaaliImmunity() {
        return new CombatModifier() {
            @Override
            public boolean isImmuneToDamage(
                    Game game, CombatView combat, View source, DamagePacket packet, View target) {
                if (!source.id().equals(target.id())) {
                    return false;
                }
                UUID srcId = packet.sourceEntityId();
                return srcId != null && game.hasView(srcId) && isBaaliSource(game, game.getView(srcId));
            }

            @Override
            public boolean isImmuneToSourceDamage(Game game, View source, View target, View damageSource) {
                return source.id().equals(target.id()) && isBaaliSource(game, damageSource);
            }

            private boolean isBaaliSource(Game game, View src) {
                if (src == null) {
                    return false;
                }
                if (CardRequirements.isVampire().test(game, src)
                        && CardRequirements.hasClan("Baali").test(game, src)) {
                    return true;
                }
                if (src instanceof CombatEffectView eff) {
                    return eff.subject().map(s -> isBaaliSource(game, s)).orElse(false);
                }
                return src.attachedTo().map(host -> isBaaliSource(game, host)).orElse(false);
            }
        };
    }

/**
     * Builds the unlock-phase blood-transfer ability of {@code Saulot, The Wanderer} ({@code 201248}):
     * during controller's unlock phase while ready, move 2 blood from Saulot to any vampire in play
     * or in controller's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder saulotUnlockMoveBlood() {
        String actionId = "201248:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Saulot: Move 2 Blood to a Vampire in Play or Your Uncontrolled Region")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR, Region.UNCONTROLLED)
                        .candidates(av -> av.provider().map(saulot -> av.game().views()
                                .filter(v -> isSaulotBloodTarget(av.game(), saulot, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && game.views().anyMatch(v -> isSaulotBloodTarget(game, provider, v)))
                .evaluate((game, av) -> av.provider()
                        .filter(saulot -> saulot.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !saulot.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, saulot)
                                && !saulot.isUsedThisTurn(actionId)
                                && saulot.optionalInteger(Attributes.BLOOD, 0) >= 2)
                        .ifPresent(saulot -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(target -> isSaulotBloodTarget(game, saulot, target))
                                .ifPresent(target -> {
                                    StandardGameActions.payBlood(saulot, 2);
                                    if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED) {
                                        target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 2);
                                    } else {
                                        StandardGameActions.gainBloodCapped(target, 2);
                                    }
                                    saulot.markUsedThisTurn(actionId);
                                })));
    }

    private static boolean isSaulotBloodTarget(Game game, View saulot, View v) {
        if (v == null || v.id().equals(saulot.id()) || !isVampire().test(game, v)) {
            return false;
        }
        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
        if (r == Region.READY || r == Region.TORPOR) {
            return !v.isAnyContested();
        }
        return r == Region.UNCONTROLLED
                && saulot.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null));
    }

/**
     * Builds the press-prohibition modifier of {@code Sayshila} ({@code 201250}): opposing minions
     * cannot press to continue combat with Sayshila.
     *
     * @return configured {@link CombatModifier}
     */
    private static CombatModifier sayshilaForbidOpposingPressContinue() {
        return new CombatModifier() {
            @Override
            public boolean forbidsOpposingPressToContinue(
                    Game game, CombatView combat, View source, View pressingMinion) {
                return combat.isCombatant(source.id())
                        && pressingMinion.id().equals(combat.opposingMinionId(source.id()));
            }
        };
    }

/**
     * Builds the polling-step vote-boost ability of {@code Sayshila} ({@code 201250}): lock Sayshila
     * during polling of a non-auto-passing referendum to give another controlled titled vampire
     * {@code +2} votes ({@code [PIB 20150105]} / {@code [LSJ 19980107]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sayshilaPollingLockForVotes() {
        return GameActionDefinitionBuilder.create("201250:polling_lock_votes")
                .name("Sayshila: Lock to Give Another Controlled Titled Vampire +2 Votes")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(sayshila -> av.game().views()
                                .filter(v -> isOtherControlledReadyTitled(av.game(), sayshila, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || !Optional.of(subject.id()).equals(ref.impulsePlayerId())) {
                        return false;
                    }
                    return game.views().anyMatch(v -> isOtherControlledReadyTitled(game, provider, v));
                })
                .evaluate((game, av) -> av.provider()
                        .filter(sayshila -> sayshila.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sayshila.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sayshila)
                                && !sayshila.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(sayshila -> game.view().currentReferendum()
                                .filter(ref -> ref.state() == ReferendumState.POLLING
                                        && !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                .ifPresent(ref -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(target -> isOtherControlledReadyTitled(game, sayshila, target))
                                        .ifPresent(target -> {
                                            sayshila.set(Attributes.LOCKED, true);
                                            ref.addMinionBonusVotes(target.id(), 2);
                                            ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                                        }))));
    }

    private static boolean isOtherControlledReadyTitled(Game game, View self, View v) {
        return v != null
                && !v.id().equals(self.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isAnyContested()
                && self.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v)
                && CardRequirements.hasAnyActualTitle().test(game, v);
    }

/**
     * Builds the pre-block-resolution ability of {@code Schuyler} ({@code 201252}): when Schuyler
     * is blocked, controller's prey may move a library card from prey's ash heap to the top of
     * prey's library before block resolution.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder schuylerPreyReturnCard() {
        return GameActionDefinitionBuilder.create("201252:prey_return_card")
                .name("Schuyler: Prey Moves Library Card from Ash Heap to Top of Library")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject().map(preyView -> {
                            PlayerView prey = av.game().view().player(preyView.id());
                            if (prey == null || prey.isOusted()) {
                                return List.<UUID>of();
                            }
                            return prey.ashHeap().stream()
                                    .filter(c -> c.optionalCard()
                                            .map(card -> !card.isVampire() && !card.isImbued())
                                            .orElse(false))
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.ACTION_BLOCKED
                            || !provider.id().equals(action.actingMinionId())
                            || action.optionalBoolean(Attributes.SCHUYLER_PREY_RETURN_USED, false)
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    PlayerView schuylerCtrl = game.view().player(provider.controllerId());
                    PlayerView prey = schuylerCtrl != null ? schuylerCtrl.prey() : null;
                    if (prey == null || prey.isOusted() || !prey.id().equals(subject.id())) {
                        return false;
                    }
                    return prey.ashHeap().stream()
                            .anyMatch(c -> c.optionalCard()
                                    .map(card -> !card.isVampire() && !card.isImbued())
                                    .orElse(false));
                })
                .evaluate((game, av) -> av.provider()
                        .filter(schuyler -> schuyler.isInPlay()
                                && !schuyler.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, schuyler))
                        .ifPresent(schuyler -> game.view().currentAction()
                                .filter(action -> action.state() == ActionState.ACTION_BLOCKED
                                        && schuyler.id().equals(action.actingMinionId())
                                        && !action.optionalBoolean(Attributes.SCHUYLER_PREY_RETURN_USED, false))
                                .ifPresent(action -> {
                                    PlayerView ctrl = game.view().player(schuyler.controllerId());
                                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                                    if (prey == null || prey.isOusted()) {
                                        return;
                                    }
                                    av.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                    && prey.id().equals(c.ownerId())
                                                    && c.optionalCard()
                                                            .map(card -> !card.isVampire() && !card.isImbued())
                                                            .orElse(false))
                                            .ifPresent(card -> {
                                                for (CardView libCard : prey.library()) {
                                                    libCard.set(Attributes.INDEX,
                                                            libCard.optionalInteger(Attributes.INDEX, 0) + 1);
                                                }
                                                card.set(Attributes.INDEX, 0);
                                                card.moveTo(Region.LIBRARY);
                                                action.set(Attributes.SCHUYLER_PREY_RETURN_USED, true);
                                                prey.reconcile();
                                                game.reconcile();
                                            });
                                })));
    }

/**
     * Builds the polling-step vote ability of {@code Sean Rycek} ({@code 201255}): once per
     * referendum during polling of a non-auto-passing referendum, lock Sean or burn 1 blood to
     * give Sean {@code +2} votes ({@code [PIB 20150105]} / {@code [LSJ 19980107]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder seanRycekPollingVotes() {
        String usedRefAttr = "usedRef:201255";
        return GameActionDefinitionBuilder.create("201255:polling_votes")
                .name("Sean Rycek: Lock or Burn 1 Blood for +2 Votes")
                .use()
                .allowOutOfTurn()
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose how to pay for Sean Rycek's +2 votes")
                        .options(av -> av.provider().map(sean -> {
                            List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                            if (!sean.optionalBoolean(Attributes.LOCKED, false)) {
                                opts.add(new ArgumentPromptSpec.OptionItem("lock", "Lock Sean Rycek"));
                            }
                            if (sean.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                opts.add(new ArgumentPromptSpec.OptionItem("burn_blood", "Burn 1 blood"));
                            }
                            return opts;
                        }).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || (provider.optionalBoolean(Attributes.LOCKED, false)
                                    && provider.optionalInteger(Attributes.BLOOD, 0) < 1)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || !Optional.of(subject.id()).equals(ref.impulsePlayerId())) {
                        return false;
                    }
                    return !ref.id().toString().equals(provider.optionalString(usedRefAttr).orElse(null));
                })
                .evaluate((game, av) -> av.provider()
                        .filter(sean -> sean.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sean.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sean))
                        .ifPresent(sean -> game.view().currentReferendum()
                                .filter(ref -> ref.state() == ReferendumState.POLLING
                                        && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                        && !ref.id().toString().equals(sean.optionalString(usedRefAttr).orElse(null)))
                                .ifPresent(ref -> {
                                    String choice = av.optionalString(Attributes.OPTION).orElse("");
                                    if ("lock".equals(choice) && !sean.optionalBoolean(Attributes.LOCKED, false)) {
                                        sean.set(Attributes.LOCKED, true);
                                    } else if ("burn_blood".equals(choice)
                                            && sean.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(sean, 1);
                                    } else {
                                        return;
                                    }
                                    sean.set(usedRefAttr, ref.id().toString());
                                    ref.addMinionBonusVotes(sean.id(), 2);
                                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                                })));
    }

/**
     * Builds the {@code +1} stealth directed burn-boon action of {@code Sean Rycek} ({@code 201255}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder seanRycekBurnBoonAction() {
        String actionId = "201255:burn_boon";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sean Rycek: Burn a Boon (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetCard()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> v.optionalCard().map(Card::isBoon).orElse(false))
                                .ifPresent(boon -> {
                                    boon.burn(Region.ASH_HEAP);
                                    game.reconcile();
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> v.optionalCard().map(Card::isBoon).orElse(false))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && v.optionalCard().map(Card::isBoon).orElse(false))));
    }

/**
     * Builds the conditional torpor strike of {@code Seren Sukardi} ({@code 201265}): if in the
     * previous round the range was long and no damage was successfully inflicted on Seren, he can
     * strike to send the opposing vampire to torpor (wounded per {@code [LSJ 20090622-2]}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder serenSukardiTorporStrike() {
        return CombatEffectDefinition.builder("201265:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("201265:torpor_strike", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing != null && opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            if (!opp.isInPlay() || !CardRequirements.isVampire().test(game, opp)) {
                                return;
                            }
                            // [LSJ 20090622-2]: Sending a vampire to torpor as a strike marks it wounded.
                            opp.set(Attributes.LOCKED, true);
                            game.queue().push(Events.changeMinionRegion(
                                    opp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                        })
                        .build());
    }

/**
     * Gates {@code Seren Sukardi}'s ({@code 201265}) torpor strike to round 2+ when the previous
     * round ended at long range and 0 unprevented damage was inflicted on Seren.
     *
     * @return configured {@link CombatModifier}
     */
    private static CombatModifier serenSukardiStrikeGate() {
        return new CombatModifier() {
            @Override
            public Optional<String> strikeDeclarationProhibitionReason(
                    Game game,
                    CombatView combat,
                    View source,
                    View striker,
                    net.vekn.vtes.effects.combat.StrikeCandidate candidate) {
                if (!source.id().equals(striker.id())) {
                    return Optional.empty();
                }
                String defId = candidate.strikeDefinitionId();
                if (!"201265:combat".equals(defId) && !"201265:torpor_strike".equals(defId)) {
                    return Optional.empty();
                }
                UUID oppId = combat.opposingMinionId(striker.id());
                View opponent = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                boolean eligible = combat.round() >= 2
                        && combat.prevRoundRange().orElse(null) == CombatRange.LONG
                        && combat.damageInflictedPrevRound(striker.id()) == 0
                        && opponent != null
                        && CardRequirements.isVampire().test(game, opponent);
                return eligible
                        ? Optional.empty()
                        : Optional.of("Seren Sukardi's torpor strike requires long range and 0 damage taken in the previous round");
            }
        };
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
