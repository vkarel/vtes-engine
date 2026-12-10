package net.vekn.vtes.cards.crypt;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireWave10DFactories;
import net.vekn.vtes.effects.VampireWave10EFactories;
import net.vekn.vtes.effects.VampireWave10GFactories;
import net.vekn.vtes.effects.VampireWave10IFactories;
import net.vekn.vtes.effects.VampireWave12BFactories;
import net.vekn.vtes.effects.VampireWave12CFactories;
import net.vekn.vtes.effects.VampireWave12DFactories;
import net.vekn.vtes.effects.VampireWave12EFactories;
import net.vekn.vtes.effects.VampireWave13DFactories;
import net.vekn.vtes.effects.VampireWave13FFactories;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave8BFactories;
import net.vekn.vtes.effects.VampireWave8DFactories;
import net.vekn.vtes.effects.VampireWave8EFactories;
import net.vekn.vtes.effects.VampireWave9CFactories;
import net.vekn.vtes.effects.VampireWave9DFactories;
import net.vekn.vtes.effects.VampireWave9EFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActivePoliticalReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.*;

/**
 * Crypt cards (Vampires & Imbued) sorted S–Z (ignoring leading "The ").
 */
public final class CryptCardsStoZ {

    private CryptCardsStoZ() {
    }

    /**
     * Registers part 1 of CryptCardsStoZ (60 cards).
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
                        .gameAction(VampireWave8EFactories.saankalaxtStealEquipment()));

        add(cards, CardBuilder.create("201217")
                        .name("Sabine Lafitte (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pot tha")
                        .providedGameAction(VampireWave8BFactories.sabineUnlockBloodAbility()));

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

        // Sajid al Misbah (201223): cannot block older vampires
                add(cards, CardBuilder.create("201223")
                        .name("Sajid al Misbah (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("QUI")
                        .bloodCursed()
                        .actionModifier(CryptActionModifiers.cannotBlockOlderVampires())
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201223", "qui", false)));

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

        // Salinger (201225): D action enter combat with a Lasombra or Tzimisce; +1 bleed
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
                        .providedGameAction(VampireAbilityFactories.enterCombatAction(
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

        // Samantha (201228): hand strikes aggravated; +1 intercept against Lasombra
                add(cards, CardBuilder.create("201228")
                        .name("Samantha (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ani tha CEL OBF PRO")
                        .actionModifier(CryptInterceptModifiers.interceptVsClan(1, false, false, "Lasombra"))
                        .attributeEffect(VampireAbilityFactories.aggravatedHandDamage()));

        // Samat Ramal-Ra, Archon (201229): no Blood Hunt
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
                        .referendumModifier(CryptReferendumModifiers.samiraForbidAgainstPrince()));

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
                        .trigger(CryptBloodHuntTriggers.sandraWhiteDiablerieTrigger()));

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
                        .attributeEffect(VampireWave9DFactories.santaleousHuntingGroundBleedEffect())
                        .providedGameAction(VampireWave9DFactories.santaleousCancelMaster()));

        // Saqqaf (201236): once/turn gain 1 pool after successful [ser] action
                add(cards, CardBuilder.create("201236")
                        .name("Saqqaf, Keeper of the Grand Temple of Set (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel for OBF PRE SER")
                        .trigger(CryptActionTriggers.saqqafSerpentisPoolTrigger()));

        // Sarah Brando (201237): -1 stealth on actions directed at controller of ready bishop or archbishop (VampireActionRules)
                add(cards, CardBuilder.create("201237")
                        .name("Sarah Brando (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("CEL")
                        .actionModifier(CryptBleedStealthModifiers.directedTargetTitleStealth(
                                -1, Title.BISHOP, Title.ARCHBISHOP)));

        add(cards, CardBuilder.create("201238")
                        .name("Sarah Cobbler (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom THA"));

        // Sarah Raines (201239): optional maneuver and optional press vs mage ally
                add(cards, CardBuilder.create("201239")
                        .name("Sarah Raines (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for")
                        .combatEffect(VampireWave10GFactories.sarahVsMageAllyCombat()));

        // Sargon (201240): controller gains the Edge after successful action; Infernal; +1 strength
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
                        .trigger(CryptActionTriggers.sargonGainEdgeTrigger()));

        add(cards, CardBuilder.create("201241")
                        .name("Sarisha Veliku (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi dom ANI FOR"));

        // Sarrasine (ADV) (201243): [MERGED] unlock phase put 1 corruption counter on prey's minion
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
                        .providedGameAction(VampireWave12DFactories.sarrasineAdvMergedCorruption()));

        // Sarrasine (201242): master phase burn the Edge for +1 master phase action
                add(cards, CardBuilder.create("201242")
                        .name("Sarrasine (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus nec ser OBF PRE")
                        .providedGameAction(VampireWave12BFactories.sarrasineBurnEdgeMasterAction()));

        // Sascha Vykos (ADV) (201245): draw 1 card after another Methuselah plays a master; [MERGED] Sabbat Cardinal (+1 vote over Archbishop)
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
                        .referendumModifier(CryptReferendumModifiers.mergedVoteBonus(1, true))
                        .trigger(CryptCardPlayedTriggers.saschaAdvOtherMasterDrawTrigger())
                        .providedGameAction(VampireWave12DFactories.saschaAdvDrawAfterMaster()));

                add(cards, CardBuilder.create("201244")
                        .name("Sascha Vykos, The Angel of Caine (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ani dom AUS THA VIC")
                        .trigger(CryptCombatTriggers.saschaTorporHandSizeTrigger())
                        .providedGameAction(VampireWave12DFactories.saschaTorporHandSize()));

        add(cards, CardBuilder.create("201246")
                        .name("Sasha Miklos (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi"));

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
                        .providedGameAction(VampireWave8DFactories.scoutUnlockLockPreyMinion())
                        .costModifier(VampireWave8DFactories.scoutReactionCostSurcharge()));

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

        // Sébastien Goulet (ADV) (201258): +1 stealth on recruit/employ (via VampireSpecialRules); MERGED +1 stealth D steal ally/retainer
                add(cards, CardBuilder.create("201258")
                        .name("S\u00e9bastien Goulet (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pre pro DOM OBF")
                        .advanced()
                        .gameAction(VampireWave10DFactories.sebastienAdvMergedStealAllyOrRetainer())
                        .actionModifier(CryptBleedStealthModifiers.stealthOnRecruitOrEmploy(1, false)));

        // Sébastien Goulet (201257): allies & retainers cost -1 blood/pool; once/action burn 1 blood for +1 bleed
                add(cards, CardBuilder.create("201257")
                        .name("S\u00e9bastien Goulet (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pre pro DOM OBF")
                        .costModifier(VampireWave10DFactories.sebastienAllyRetainerDiscount())
                        .providedGameAction(VampireWave10DFactories.sebastienBurnBloodForBleed()));

        // Sela (ADV) (201260): +1 stealth during actions directed at controller of a ready bishop (VampireActionRules)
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
                        .actionModifier(CryptBleedStealthModifiers.directedTargetTitleStealth(1, Title.BISHOP)));

        // Sela (201259): after becoming an archbishop, each ready bishop controlled by prey burns 1 blood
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
                        .trigger(CryptStateCheckTriggers.selaArchbishopTrigger()));

                add(cards, CardBuilder.create("201261")
                        .name("Selena (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS DOM THA")
                        .blackHand()
                        .combatModifier(CryptCombatEffects.werewolfDamageAggravated()));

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
                        .actionModifier(CryptInterceptModifiers.interceptVsClan(1, true, false, "Nosferatu"))
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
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
                        .providedGameAction(VampireWave8DFactories.serennaReduceBleed()));

        // Sergei Voshkov, The Eye (201267): when blocking, look at acting player's hand & burn 1 blood to discard 1 action card; +1 intercept
        add(cards, CardBuilder.create("201267")
                        .name("Sergei Voshkov, The Eye (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pro ANI AUS OBF POT")
                        .intercept(1)
                        .providedGameAction(VampireWave13FFactories.sergeiBlockDiscardAction()));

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
                        .actionModifier(CryptActionModifiers.corruptedBlockerBloodOrLifeCost(1)));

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
    }

    /**
     * Registers part 2 of CryptCardsStoZ (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201269")
                        .name("Seterpenre (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS NEC OBF PRE SER")
                        .attributeEffect(VampireWave9EFactories.seterpenreIgnoreDisciplineCapacityEffect())
                        .trigger(CryptStateCheckTriggers.seterpenreEnterPlayTrigger())
                        .providedGameAction(VampireWave9EFactories.seterpenreEnterPlayDisciplines()));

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
                        .combatEffect(VampireWave9CFactories.shaggydogFirstRoundPress()));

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
                        .gameAction(VampireWave8DFactories.shalmathUnlockOncePerTurn()));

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

        // Shemti (201282): 1 environmental damage after successful directed action against controller
                add(cards, CardBuilder.create("201282")
                        .name("Shemti (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("vic OBF POT PRE SER")
                        .trigger(CryptActionTriggers.shemtiDirectedDamageTrigger()));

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

        // Sigrid Bekker (201286): +1 bleed vs controller of ready Nosferatu (VampireActionRules)
                add(cards, CardBuilder.create("201286")
                        .name("Sigrid Bekker (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot pre AUS")
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Nosferatu", 1)));

        add(cards, CardBuilder.create("201287")
                        .name("Silas (G6)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom val FOR")
                        .providedGameAction(VampireWave8DFactories.silasExtraDiscardAction()));

        // Silvia Giovanni (201288): 1 optional press each combat; +1 strength
                add(cards, CardBuilder.create("201288")
                        .name("Silvia Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for vic ANI DOM NEC POT")
                        .strength(2)
                        .combatEffect(VampireWave12BFactories.silviaPressCombatEffect()));

        add(cards, CardBuilder.create("201706")
                        .name("Silvian Popescu (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel PRE")
                        .providedGameAction(VampireWave8AFactories.silvianUnlockBloodAbility()));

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

        // Sir Ralph Hamilton (201291): +1 strength vs younger Camarilla vampire; Ministries +1 bleed vs controller (via VampireSpecialRules)
                add(cards, CardBuilder.create("201291")
                        .name("Sir Ralph Hamilton (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel ser POT PRE")
                        .attributeEffect(VampireWave10DFactories.ralphYoungerCamarillaStrength())
                        .actionModifier(CryptBleedStealthModifiers.defensiveClanBleedAura(1, "Ministry")));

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
                        .attributeEffect(net.vekn.vtes.effects.VampireWave8AFactories.passiveAbilityMarker(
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

        // Slag (201298): referendum card replacements revealed to Slag's controller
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
                        .providedGameAction(VampireWave10IFactories.smallpoxUnlockDamage())
                        .trigger(CryptCombatTriggers.smallpoxGrietCombatDamageTrigger())
                        .trigger(CryptStateCheckTriggers.smallpoxPoxCleanupOnStateCheckTrigger())
                        .trigger(CryptStateCheckTriggers.smallpoxPoxCleanupOnLeaveReadyTrigger()));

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
                        .attributeEffect(VampireWave8BFactories.smudgeDiablerieStrengthEffect())
                        .trigger(CryptBloodHuntTriggers.smudgeDiablerieTrigger()));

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

        // Soldat (201304): burn The Edge to give any Black Hand vampire an optional maneuver
                add(cards, CardBuilder.create("201304")
                        .name("Soldat (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom obf POT PRO")
                        .blackHand()
                        .combatEffect(VampireWave10EFactories.soldatManeuverEffect())
                        .providedGameAction(VampireWave10EFactories.soldatBurnEdgeForManeuver()));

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

        // Spiridonas (201310): once/turn burn X+2 blood for +X bleed on current action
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
                        .providedGameAction(VampireWave12CFactories.spiridonasBurnForBleed()));

        // Spleen, Georgio Gutterpunk (201311): if blocked by an older vampire, burns 1 blood before block resolution
                add(cards, CardBuilder.create("201311")
                        .name("Spleen, Georgio Gutterpunk (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi")
                        .trigger(CryptActionTriggers.spleenBlockedByOlderTrigger()));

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
                        .providedGameAction(VampireWave8EFactories.sriSansaUnlockTransfer()));

        // Stanislava (201312): allies cannot block her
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
                        .actionModifier(CryptActionModifiers.cannotBeBlockedByAllies())
                        .combatModifier(CryptCombatEffects.suppressOpposingRetainersInCombat()));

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
                        .gameAction(VampireAbilityFactories.burnBloodForVote(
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
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Tremere", 1)));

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

        // Stravinsky (201319): +1 additional bleed vs controller of a younger ready Tzimisce (VampireActionRules)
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
                        .actionModifier(CryptBleedStealthModifiers.stravinskyBleedVsYoungerTzimisce()));

        // Strohmann (201320): while acting, reaction cards requiring [aus] cost +1 blood; +1 bleed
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
                        .costModifier(VampireWave13FFactories.strohmannAuspexReactionTax()));

        // Styles Margs (201321): Blood Hunts called on Styles get +2 votes in favor
                add(cards, CardBuilder.create("201321")
                        .name("Styles Margs (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani CEL PRO")
                        .trigger(CryptBloodHuntTriggers.stylesMargsBloodHuntVotesForTrigger()));

        // Suhailah (201322): +1 stealth on each action if prey controls a ready prince or justicar (VampireActionRules)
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
                        .actionModifier(CryptBleedStealthModifiers.suhailahPreyPrinceOrJusticarStealth()));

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
    }

    /**
     * Registers part 3 of CryptCardsStoZ (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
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

        // Sundown (ADV) (201326): [MERGED] polling step discard a political action card to force any vampire to abstain
                add(cards, CardBuilder.create("201326")
                        .name("Sundown (G3 ADV)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("obf pre ANI POT")
                        .advanced()
                        .providedGameAction(VampireWave10IFactories.sundownAdvMergedAbstain()));

        // Sundown (201325): polling step burn 1 blood for +1 vote (once/referendum)
                add(cards, CardBuilder.create("201325")
                        .name("Sundown (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pre ANI POT")
                        .providedGameAction(VampireWave10DFactories.sundownPollingVote()));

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

        // Sutekh, The Dark God (201327): +1 pool after any successful mummy ally recruit; unlock phase move 1 blood between Sutekh & another Ministry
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
                        .trigger(CryptActionTriggers.sutekhMummyRecruitPoolTrigger())
                        .providedGameAction(VampireWave12DFactories.sutekhUnlockMoveBlood()));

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
                        .trigger(VampireWave8BFactories.sylvesterEnterTorporTrigger()));

        add(cards, CardBuilder.create("201330")
                        .name("Sylvie Helgon (G6)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus vic ANI PRE PRO SPI")
                        .sterile());

        // Synesios (201331): burn 1 pool after playing an OOT master for +1 master action next turn; cannot use [cel] cards (VampireLifecycleRules)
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
                        .trigger(CryptCardPlayedTriggers.synesiosOutOfTurnMasterTrigger())
                        .providedGameAction(VampireWave12CFactories.synesiosOotBonusMasterAction()));

        add(cards, CardBuilder.create("201332")
                        .name("Synner-G (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pro CEL OBF")
                        .providedGameAction(VampireWave9DFactories.synnerGUnlock()));

        // Szechenyi Jolán, Mother of Horrors (201333): after successful recruit/employ, can unlock during discard phase
                add(cards, CardBuilder.create("201333")
                        .name("Szechenyi Jol\u00e1n, Mother of Horrors (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel for pro ANI AUS VIC")
                        .trigger(CryptActionTriggers.jolanRecruitEmployUnlockTrigger())
                        .providedGameAction(VampireWave10EFactories.jolanDiscardUnlock()));

        add(cards, CardBuilder.create("201334")
                        .name("T.J. (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel for"));

        // Tabitha Fisk (201335): unlock phase: controlled archbishop may move 1 blood to Tabitha
                add(cards, CardBuilder.create("201335")
                        .name("Tabitha Fisk (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pot pro")
                        .providedGameAction(VampireWave10DFactories.tabithaArchbishopBloodTransfer()));

        add(cards, CardBuilder.create("201336")
                        .name("Talbot (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for ANI NEC PRO")
                        .providedGameAction(VampireWave9DFactories.talbotDiscardMasterRush()));

        // Talley, The Hound (201337): +1 intercept during actions directed at another controlled minion
                add(cards, CardBuilder.create("201337")
                        .name("Talley, The Hound (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom OBT POT")
                        .actionModifier(CryptInterceptModifiers.interceptDirectedAtOtherControlledMinion(1)));

        // Tammy Walenski (201338): 1 optional maneuver each combat
                add(cards, CardBuilder.create("201338")
                        .name("Tammy Walenski (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("nec tha ANI OBF POT")
                        .combatEffect(VampireWave10DFactories.tammyOptionalManeuver()));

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

        // Tarbaby Jack (201343): +1 transfer if ready at start of influence phase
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

        // Tariq, The Silent (ADV) (201345): -4 capacity while controlled unless MERGED; ranged strike steal 1 blood/life; [MERGED] Independent (CardRequirements)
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
                        .attributeEffect(VampireWave12EFactories.tariqCapacityReduction(true))
                        .combatEffect(VampireWave12EFactories.tariqAdvRangedStealStrike()));

        // Tariq, The Silent (201344): -4 capacity while controlled; D enter combat with a vampire; no blood hunts
                add(cards, CardBuilder.create("201344")
                        .name("Tariq, The Silent (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel AUS FOR OBF QUI")
                        .cannotCallBloodHunt()
                        .attributeEffect(VampireWave12EFactories.tariqCapacityReduction(false))
                        .providedGameAction(VampireAbilityFactories.enterCombatAction(
                                "201344", "Tariq: Enter Combat with a Vampire", 0, 0,
                                (actor, cand) -> !actor.id().equals(cand.id())
                                        && isVampire().test(actor.game(), cand))));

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

        // Tegyrius, Vizier (ADV) (201353): Camarilla Banu Haqim burn 1 blood for +1 vote in polling; [MERGED] Banu Haqim Justicar (3 votes)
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
                        .referendumModifier(CryptReferendumModifiers.mergedVoteBonus(Title.JUSTICAR.votes(), true))
                        .providedGameAction(VampireWave12EFactories.tegyriusAdvCamarillaBanuVote()));

        // Tegyrius, Vizier (201352): any Banu Haqim +1 stealth action put 1 allegiance counter -> Camarilla (CardRequirements)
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
                        .providedGameAction(VampireWave12EFactories.tegyriusPutAllegianceCounter()));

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

        // Teresita, The Godmother (201354): Sabbat Black Hand Seraph; +1 intercept vs Camarilla vampires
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
                        .actionModifier(CryptInterceptModifiers.interceptVsSect(Sect.CAMARILLA, 1)));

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

        // Tereza Rostas (201355): D action (2 blood): steal the Edge
                add(cards, CardBuilder.create("201355")
                        .name("Tereza Rostas (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus pot CHI FOR")
                        .providedGameAction(VampireWave12CFactories.terezaStealEdge()));

        // Terrell Harding (201356): +1 stealth D action: steal 1 blood from a younger vampire
                add(cards, CardBuilder.create("201356")
                        .name("Terrell Harding (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom obf AUS THA")
                        .gameAction(VampireWave10DFactories.terrellStealBloodAction()));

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

        // Terry (201359): once/combat burn 1 blood for a press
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
                        .providedGameAction(VampireWave12DFactories.terryCombatPress()));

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
                        .providedGameAction(VampireWave9DFactories.themistoclesBurnLocationAction()));

        // Theo Bell (ADV) (201363): if Gehenna in play, Justicar/Inner Circle +1 stealth political action to burn Theo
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
                        .providedGameAction(VampireWave12EFactories.theoBellAdvGehennaBurnReferendum()));

        // Theo Bell (201362): D action enter combat with any ready minion controlled by another Methuselah; no Blood Hunt while controlling a ready prince or justicar
                add(cards, CardBuilder.create("201362")
                        .name("Theo Bell (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel dom pre POT")
                        .trigger(CryptBloodHuntTriggers.theoBellForbidBloodHuntTrigger())
                        .providedGameAction(VampireAbilityFactories.enterCombatAction(
                                "201362", "Theo Bell: Enter Combat with Any Ready Minion", 0, 0,
                                (actor, cand) -> !actor.controllerId().equals(cand.controllerId())
                                        && isMinion().test(actor.game(), cand))));

        add(cards, CardBuilder.create("201613")
                        .name("Theo Bell (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus dom CEL POT PRE")
                        .strength(2));

        // Theron (201364): D put 1 derangement counter on vampire; counters >= capacity -> Malkavian antitribu (CardRequirements)
                add(cards, CardBuilder.create("201364")
                        .name("Theron (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for obt AUS DEM OBF")
                        .providedGameAction(VampireWave12EFactories.theronPutDerangementCounter()));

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
                        .attributeEffect(VampireAbilityFactories.aggravatedHandDamage()));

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
                                            View actor = action.actingMinion().orElse(null);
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

        // Thomas Steed, The Angry (201367): +1 stealth action search library for melee weapon to hand
                add(cards, CardBuilder.create("201367")
                        .name("Thomas Steed, The Angry (G2)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus val")
                        .providedGameAction(VampireWave12CFactories.thomasSteedSearchMeleeWeapon()));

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
                        .providedGameAction(VampireWave8BFactories.tiberiusUnlockPeekPreyLibrary()));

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
    }

    /**
     * Registers part 4 of CryptCardsStoZ (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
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

        // Tobias Smith (201375): action to give another non-titled controlled Sabbat vampire (cap >= 6) the title of Bishop
                add(cards, CardBuilder.create("201375")
                        .name("Tobias Smith (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pot DOM OBT PRE")
                        .gameAction(VampireWave10EFactories.tobiasGrantBishopAction()));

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

        // Tom (201378): cards requiring [san] cost +1 blood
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
                        .costModifier(VampireWave12DFactories.tomSanguinusSurcharge()));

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
                                        game.view().currentCombat().ifPresent(combat -> {
                                            StandardGameActions.payBlood(tommaso, 1);
                                            tommaso.set(Attributes.TOMMASO_END_COMBAT_ROUND,
                                                    game.view().optionalInteger(Attributes.ROUND, 0));
                                            combat.enterEndOfCombat();
                                            game.reconcile();
                                        })))));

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

        // Tori Longwood (201383): lock after controller's minion phase if she did not act this turn
                add(cards, CardBuilder.create("201383")
                        .name("Tori Longwood (G2)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("cel pot pre pro")
                        .trigger(CryptActionTriggers.toriLongwoodActedTrigger())
                        .trigger(CryptStateCheckTriggers.toriLongwoodPostMinionLockTrigger()));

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
                                        && isReadyAndUnlocked().test(game, subject)
                                        && inPhase(Phase.MINION).test(game, subject))));

        // Torvus Bloodbeard (201384): during any Methuselah's minion phase, burn The Edge to unlock Torvus; +1 strength
                add(cards, CardBuilder.create("201384")
                        .name("Torvus Bloodbeard (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot ANI FOR OBF PRO")
                        .strength(2)
                        .providedGameAction(VampireWave10EFactories.torvusBurnEdgeUnlock()));

        // Toy (201385): cannot act or block
                add(cards, CardBuilder.create("201385")
                        .name("Toy (G5)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("for obf DEM POT THN")
                        .slave("Malkavian antitribu")
                        .actionModifier(CryptActionModifiers.cannotPerformActions("Toy cannot perform actions"))
                        .actionModifier(CryptActionModifiers.cannotBlock()));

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
                                    ReferendumView ref = game.view().currentReferendum().orElse(null);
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

        // Tupdog (201393): [vis] -1 blood; D enter combat with any minion; non-unique; Flight; end of minion phase burns & replaces from crypt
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
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201393", "vis", false))
                        .gameAction(VampireWave10GFactories.tupdogEnterCombatAnyMinion())
                        .trigger(VampireWave10GFactories.tupdogEndMinionPhaseTrigger()));

        add(cards, CardBuilder.create("201394")
                        .name("Tura Vaughn (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom CEL POT PRE")
                        .actionModifier(CryptInterceptModifiers.interceptVsClan(1, true, true, "Brujah"))
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "turaBrujahIntercept", "+1 intercept blocking other Brujah")));

        add(cards, CardBuilder.create("201396")
                        .name("Tusk, The Talebearer (G1 ADV)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot OBF")
                        .advanced()
                        .gameAction(VampireWave8BFactories.tuskAdvBurnTopForStealth()));

        add(cards, CardBuilder.create("201395")
                        .name("Tusk, The Talebearer (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot OBF")
                        .providedGameAction(VampireWave8BFactories.tuskPeekLibrary()));

                add(cards, CardBuilder.create("201397")
                        .name("Tyler (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom for obt CEL POT PRE")
                        .trigger(CryptBloodHuntTriggers.tylerDiablerieTrigger())
                        .providedGameAction(VampireWave10EFactories.tylerBurnBloodForBleed())
                        .providedGameAction(VampireWave10EFactories.tylerBurnBloodForVote()));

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

        add(cards, CardBuilder.create("201399")
                        .name("Ubende (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("for obf qui CEL PRE"));

        // Ublo-Satha (201400): prevent 1 damage each combat; Brujah get +1 bleed vs controller (VampireActionRules); Flight
                add(cards, CardBuilder.create("201400")
                        .name("Ublo-Satha (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel FOR POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere")
                        .combatEffect(VampireWave12BFactories.preventOneDamageEachCombat("201400"))
                        .actionModifier(CryptBleedStealthModifiers.defensiveClanBleedAura(1, "Brujah")));

        add(cards, CardBuilder.create("201401")
                        .name("Uchenna (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ABO ANI FOR"));

        add(cards, CardBuilder.create("201402")
                        .name("Ugadja (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("dom for ABO ANI POT PRE"));

        add(cards, CardBuilder.create("201403")
                        .name("Ulrike Rothbart (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for"));

        add(cards, CardBuilder.create("201404")
                        .name("Ulugh Beg, The Watcher (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("cel for pot AUS DOM THA")
                        .attributeEffect(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 1)
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "ulughExtraDiscardAction", "Grants +1 discard phase action while ready")));

        add(cards, CardBuilder.create("201405")
                        .name("Uma Hatch (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("201406")
                        .name("Umdava (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("vic ABO ANI FOR PRE"));

        add(cards, CardBuilder.create("201407")
                        .name("Una (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Dublin")
                        .disciplines("dem ANI FOR PRE PRO")
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201407", "for", true)));

        add(cards, CardBuilder.create("201408")
                        .name("Uncle George (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom obf DEM"));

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
                        .disciplines("cel for AUS DEM OBF VIC")
                        .attributeEffect(Attributes.HAND_SIZE, 1)
                        .attributeEffect(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 1));

        add(cards, CardBuilder.create("201411")
                        .name("The unnamed (G6)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("CEL DAI OBF PRE PRO")
                        .infernal());

        // Unre, Keeper of Golgotha (201412): +1 trap counter when opposing minion burned in combat; +1 intercept per trap counter
                add(cards, CardBuilder.create("201412")
                        .name("Unre, Keeper of Golgotha (G2)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dom ser thn AUS FOR NEC")
                        .bleed(2)
                        .actionModifier(CryptInterceptModifiers.unreTrapCounterIntercept())
                        .trigger(CryptCardHelpers.unreCombatBurnCounterTrigger()));

        // Ur-Shulgi, The Shepherd (201413): unlock phase search library for Tajdid to hand
                add(cards, CardBuilder.create("201413")
                        .name("Ur-Shulgi, The Shepherd (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus CEL DOM OBF QUI THA")
                        .bloodCursed()
                        .bleed(2)
                        .providedGameAction(VampireWave12CFactories.urShulgiSearchTajdid()));

        add(cards, CardBuilder.create("201414")
                        .name("Urenna Bunu (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani pot pre"));

        add(cards, CardBuilder.create("201775")
                        .name("\u00dcress\u00e9g (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Budapest")
                        .disciplines("dom for CEL POT PRE")
                        .path("Power and the Inner Voice")
                        .attributeEffect(intDeltaEffect(Attributes.VOTES, 1, "\u00dcress\u00e9g",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.controller() instanceof PlayerView p
                                        && p.prey() != null && p.prey().pool() <= 10))
                        .attributeEffect(intDeltaEffect(Attributes.BLEED_AMOUNT, 1, "\u00dcress\u00e9g",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.controller() instanceof PlayerView p
                                        && p.prey() != null && p.prey().pool() <= 10)));

        add(cards, CardBuilder.create("201415")
                        .name("Uriah Winter (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pot")
                        .trigger(VampireWave8BFactories.uriahUnlockDefectTrigger()));

        add(cards, CardBuilder.create("201416")
                        .name("Uriel (G4)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ani obe AUS FOR VAL"));

        add(cards, CardBuilder.create("201417")
                        .name("Urraca (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pre ANI CEL POT"));

        add(cards, CardBuilder.create("201418")
                        .name("Uta Kovacs (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ser AUS DOM THA"));

        add(cards, CardBuilder.create("201419")
                        .name("Uzoma (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus cel vic POT"));

        // Vaclav Petalengro (201420): +1 intercept against Gangrel
                add(cards, CardBuilder.create("201420")
                        .name("Vaclav Petalengro (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pot ANI CHI")
                        .actionModifier(CryptInterceptModifiers.interceptVsClan(1, false, false, "Gangrel")));

        add(cards, CardBuilder.create("201707")
                        .name("Valentina Osako (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("PRE"));

        add(cards, CardBuilder.create("201822")
                        .name("Valerie Duval (G7)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("DOM FOR POT PRE")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201822:enter_combat")
                                .name("Valerie Duval: Enter Combat with Younger Non-Camarilla Vampire")
                                .action(ActionDefinition.builder()
                                        .directed(true)
                                        .enterCombat()
                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            View actor = av.subject().orElse(null);
                                            if (actor == null) {
                                                return List.of();
                                            }
                                            int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                            return av.game().views()
                                                    .filter(target -> !target.id().equals(actor.id())
                                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && isVampire().test(av.game(), target)
                                                            && !hasSect(Sect.CAMARILLA).test(av.game(), target)
                                                            && target.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                                !v.id().equals(subject.id())
                                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        && isVampire().test(game, v)
                                                        && !hasSect(Sect.CAMARILLA).test(game, v)
                                                        && v.integerValue(Attributes.CAPACITY, 0).value()
                                                                < subject.integerValue(Attributes.CAPACITY, 0).value())))));

        add(cards, CardBuilder.create("201653")
                        .name("Valerius (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pot DOM FOR PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201422")
                        .name("Valerius Maior, Hell's Fool (G4 ADV)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("nec pre AUS DAI DOM THA")
                        .advanced()
                        .infernal()
                        .redList());

        add(cards, CardBuilder.create("201421")
                        .name("Valerius Maior, Hell's Fool (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("nec pre AUS DAI DOM THA")
                        .infernal()
                        .redList());

        add(cards, CardBuilder.create("201614")
                        .name("Valeriya Zinovieva (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Moscow")
                        .disciplines("cel pre pro POT")
                        .strength(2));
    }

    /**
     * Registers part 5 of CryptCardsStoZ (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        // Valkyrie (201423): cannot perform directed actions unless Brunhilde is ready; non-unique; +1 strength
                add(cards, CardBuilder.create("201423")
                        .name("Valkyrie (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pre pro")
                        .nonUnique()
                        .strength(2)
                        .actionModifier(CryptActionModifiers.valkyrieDirectedRequiresBrunhilde()));

        add(cards, CardBuilder.create("201424")
                        .name("Valois Sang, The Watcher (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("nec tha AUS DOM"));

        add(cards, CardBuilder.create("201425")
                        .name("Vanessa (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pre DOM FOR"));

        add(cards, CardBuilder.create("201426")
                        .name("Vardar Vardarian (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pre OBF QUI")
                        .bloodCursed());

        // Vasantasena (201427): +1 stealth bleeding a Methuselah controlling no ready titled vampire (VampireActionRules)
                add(cards, CardBuilder.create("201427")
                        .name("Vasantasena (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pot AUS DEM OBF")
                        .bleed(2)
                        .actionModifier(CryptBleedStealthModifiers.vasantasenaBleedNoTitledStealth()));

        // Vasilis, The Traitor of Don Cruez (201428): while ready, all Giovanni get +1 bleed vs controller of ready Brujah (VampireActionRules)
                add(cards, CardBuilder.create("201428")
                        .name("Vasilis, The Traitor of Don Cruez (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre")
                        .actionModifier(CryptBleedStealthModifiers.vasilisGiovanniBleedAura()));

        // Vasiliy Vasilevich (201429): optional unlock after successfully bleeding prey; +1 bleed
        add(cards, CardBuilder.create("201429")
                        .name("Vasiliy Vasilevich (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pro ANI CHI")
                        .bleed(2)
                        .trigger(CryptActionTriggers.vasiliyBleedPreyUnlockTrigger())
                        .providedGameAction(VampireWave13FFactories.vasiliyPostBleedUnlock()));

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

        add(cards, CardBuilder.create("201431")
                        .name("Vassily Taltos (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus cel chi dom for obf"));

        add(cards, CardBuilder.create("201432")
                        .name("Vedel Esbreno (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi for"));

        add(cards, CardBuilder.create("201433")
                        .name("Veejay Vinod (G6)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS")
                        .scarce()
                        .gameAction(VampireAbilityFactories.burnBloodForStealth(
                                "201433", "Veejay Vinod", 2, 1, UsageLimit.ONCE_PER_ACTION)));

        // Velya, The Flayer (201434): once/combat press step discard [aus] card for 1 press
                add(cards, CardBuilder.create("201434")
                        .name("Velya, The Flayer (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("for ANI AUS PRE VIC")
                        .combatEffect(VampireWave10EFactories.velyaPressEffect())
                        .providedGameAction(VampireWave10EFactories.velyaDiscardAusForPress()));

        add(cards, CardBuilder.create("201776")
                        .name("V\u011bnceslava, The Implacable (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Ostrava")
                        .disciplines("cel DOM FOR POT PRE")
                        .path("Power and the Inner Voice"));

        // Venere Carboni (201435): if in torpor during unlock phase, burn 1 blood to move to ready region
                add(cards, CardBuilder.create("201435")
                        .name("Venere Carboni (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ani AUS CEL PRE")
                        .providedGameAction(VampireWave10EFactories.venereTorporUnlock()));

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
                        .trigger(CryptStateCheckTriggers.verbruchEnterPlayTrigger())
                        .providedGameAction(VampireWave9EFactories.verbruchSearchTremereCrypt()));

        add(cards, CardBuilder.create("201777")
                        .name("Verrix, Naughty Boy (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel obf pro AUS PRE")
                        .path("Cathari")
                        .attributeEffect(intDeltaEffect(Attributes.STEALTH, 1, "Verrix, Naughty Boy",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .filter(a -> host.id().equals(a.actingMinionId())
                                                        && a.actionKind() == ActionKind.BLEED)
                                                .isPresent())));

        add(cards, CardBuilder.create("201437")
                        .name("Vestgeir (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ANI CHI FOR PRE THA")
                        .bleed(2));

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

        // Victor Gerard (201439): Anarch; plays cards requiring Camarilla (and while Baron, Prince) (CardRequirements)
                add(cards, CardBuilder.create("201439")
                        .name("Victor Gerard (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("cel dom for obf AUS PRE"));

        add(cards, CardBuilder.create("201440")
                        .name("Victor Pelletier (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel dom for PRE"));

        add(cards, CardBuilder.create("201441")
                        .name("Victor Revell, Loyalist (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dem pre CEL"));

        add(cards, CardBuilder.create("201442")
                        .name("Victor Tolliver (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot CEL"));

        // Victoria (201443): master phase burn the Edge to gain 2 pool
                add(cards, CardBuilder.create("201443")
                        .name("Victoria (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS")
                        .providedGameAction(VampireWave12BFactories.victoriaBurnEdgeGainPool()));

        // Victoria Ash (201444): +1 stealth D action to lock a younger ready vampire
                add(cards, CardBuilder.create("201444")
                        .name("Victoria Ash (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus cel dom PRE")
                        .providedGameAction(VampireWave12BFactories.victoriaAshLockYoungerVampire()));

        // Victoria Ash (201619): while ready, discard 1 card during bleed action to give acting Banu Haqim +1 bleed; +1 bleed
        add(cards, CardBuilder.create("201619")
                        .name("Victoria Ash (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom PRE")
                        .bleed(2)
                        .providedGameAction(VampireWave13DFactories.victoriaAshDiscardForBleed()));

        // Victorine Lafourcade (201445): burn The Edge to fail bleed by cap <= 4 vampire; 1 optional press each combat
                add(cards, CardBuilder.create("201445")
                        .name("Victorine Lafourcade (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Atlanta")
                        .disciplines("tha DOM FOR PRE")
                        .providedGameAction(VampireWave10EFactories.victorineBurnEdgeFailBleed())
                        .combatEffect(VampireWave10EFactories.victorineOptionalPress()));

        // Vidal Jarbeaux (201446): once per requirement per game, meet clan/sect/non-infernal trait requirement; +1 bleed
        add(cards, CardBuilder.create("201446")
                        .name("Vidal Jarbeaux (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel obf pot PRE")
                        .bleed(2)
                        .trigger(CryptCardPlayedTriggers.vidalClearClaimedRequirementTrigger())
                        .providedGameAction(VampireWave13FFactories.vidalClaimRequirement()));

        add(cards, CardBuilder.create("201447")
                        .name("Viktor, The Night General (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ANI CEL PRE PRO")
                        .stealth(1));

        // Vincent Day, Paladin and Paragon (201448): burning The Edge for a vote grants +1 additional vote (ReferendumView)
                add(cards, CardBuilder.create("201448")
                        .name("Vincent Day, Paladin and Paragon (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom for pot tha"));

                add(cards, CardBuilder.create("201449")
                        .name("Violet Tremain (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dom pre tha vic")
                        .trigger(CryptCombatTriggers.violetTremainCombatDamageTrigger())
                        .trigger(CryptCombatTriggers.violetTremainPostCombatCapacityTrigger()));

        add(cards, CardBuilder.create("201450")
                        .name("Violette Prentiss (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom PRE"));

        // Virgil (201451): D steal a retainer; +1 stealth steal all life from attached retainer as blood
                add(cards, CardBuilder.create("201451")
                        .name("Virgil (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel AUS DEM OBF")
                        .providedGameAction(VampireWave12EFactories.virgilStealRetainer())
                        .providedGameAction(VampireWave12EFactories.virgilDrainRetainer()));

        add(cards, CardBuilder.create("201452")
                        .name("Virginie, Prodigy (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obt DOM POT")
                        .gameAction(VampireAbilityFactories.burnBloodForBleed(
                                "201452", "Virginie, Prodigy", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201453")
                        .name("Viri (G6)")
                        .type("Vampire")
                        .subtype("Budapest")
                        .clan("Blood Brother")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("san vic")
                        .sterile());

        // Virstania, The Great Mother (201454): slave Gargoyle +1 stealth remove slave & become Independent; non-slave Gargoyle +1 bleed costing 1 blood
                add(cards, CardBuilder.create("201454")
                        .name("Virstania, The Great Mother (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pre vic AUS THA")
                        .providedGameAction(VampireWave10GFactories.virstaniaFreeSlaveGargoyleAction())
                        .providedGameAction(VampireWave10GFactories.virstaniaNonSlaveGargoyleBleed())
                        .actionModifier(CryptBleedStealthModifiers.virstaniaGargoyleBleedBonus()));

        add(cards, CardBuilder.create("201455")
                        .name("Vittorio Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom for nec pot"));

        add(cards, CardBuilder.create("201615")
                        .name("Vivian VI (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Johannesburg")
                        .disciplines("obf tha PRE PRO"));

        // Vlad Tepes (201456): plays/uses cards requiring a title or sect as if meeting that requirement (via CardRequirements); +1 bleed
                add(cards, CardBuilder.create("201456")
                        .name("Vlad Tepes (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus ANI DOM PRO THA VIC")
                        .bleed(2)
                        .meetsAllSectAndTitleRequirements());

        add(cards, CardBuilder.create("201457")
                        .name("Vliam Andor (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani"));

        // Volker, The Puppet Prince (201458): cannot attempt to block primogen
                add(cards, CardBuilder.create("201458")
                        .name("Volker, The Puppet Prince (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Frankfurt")
                        .disciplines("pot CEL")
                        .actionModifier(CryptActionModifiers.cannotBlockTitle(Title.PRIMOGEN)));

        // Volo (201459): -1 stealth when hunting via VampireSpecialRules
                add(cards, CardBuilder.create("201459")
                        .name("Volo (G5)")
                        .type("Vampire")
                        .subtype("Kiev")
                        .clan("Blood Brother")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pro san POT")
                        .sterile()
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.HUNT, -1)));

        add(cards, CardBuilder.create("201823")
                        .name("Vritra (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus ANI DOM PRO")
                        .strength(2)
                        .gameAction(GameActionDefinitionBuilder.create("201823:steal_location")
                                .name("Vritra: Steal a Location (1 Blood)")
                                .action(ActionDefinition.builder("201823:steal_location")
                                        .directed(true)
                                        .resolveAction((game, action) -> {
                                            View actor = action.actingMinion().orElse(null);
                                            if (actor == null) {
                                                return;
                                            }
                                            StandardGameActions.payBlood(actor, 1);
                                            action.targetCard().ifPresent(loc ->
                                                    loc.set(Attributes.CONTROLLER, actor.controllerId()));
                                        })
                                        .build())
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.IN_PLAY)
                                        .candidates(av -> {
                                            UUID actorCtrlId = av.controllerId();
                                            if (actorCtrlId == null) {
                                                return List.of();
                                            }
                                            long actorLocs = av.game().views()
                                                    .filter(v -> actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                            && isLocationPermanent().test(av.game(), v))
                                                    .count();
                                            return av.game().views()
                                                    .filter(target -> isLocationPermanent().test(av.game(), target))
                                                    .filter(target -> {
                                                        UUID targetCtrlId = target.controllerId();
                                                        if (actorCtrlId.equals(targetCtrlId)) {
                                                            return false;
                                                        }
                                                        long targetLocs = av.game().views()
                                                                .filter(v -> targetCtrlId.equals(
                                                                        v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                                        && isLocationPermanent().test(av.game(), v))
                                                                .count();
                                                        return targetLocs > actorLocs;
                                                    })
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        readyWithBlood(1),
                                        (game, subject) -> {
                                            if (subject == null) {
                                                return false;
                                            }
                                            UUID ctrlId = subject.controllerId();
                                            long ownLocs = game.views()
                                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                            && isLocationPermanent().test(game, v))
                                                    .count();
                                            return game.views()
                                                    .filter(v -> isLocationPermanent().test(game, v)
                                                            && !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                                    .map(View::controllerId)
                                                    .distinct()
                                                    .anyMatch(oppId -> game.views()
                                                            .filter(v -> oppId.equals(
                                                                    v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                                    && isLocationPermanent().test(game, v))
                                                            .count() > ownLocs);
                                        }))));

        // Vulture (201460): once/turn optional POST_ACTION unlock for controlled Anarch after equipping a vehicle from hand
                add(cards, CardBuilder.create("201460")
                        .name("Vulture (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("for pre ANI POT PRO")
                        .providedGameAction(VampireWave12EFactories.vulturePostEquipVehicleUnlock()));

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
                        .costModifier(VampireWave9DFactories.walkerGrimesMasterSurcharge()));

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

        // Watenda (201464): once/combat cancel opposing combat card by burning blood equal to its blood/pool cost
                add(cards, CardBuilder.create("201464")
                        .name("Watenda (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf")
                        .providedGameAction(VampireWave12EFactories.watendaCancelCombatCard()));

        add(cards, CardBuilder.create("201573")
                        .name("Wauneka (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani aus obf POT"));

        // Weirich Waldburg (201465): while ready, primogen you control get +1 stealth (via VampireSpecialRules)
                add(cards, CardBuilder.create("201465")
                        .name("Weirich Waldburg (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel DOM FOR PRE")
                        .actionModifier(CryptBleedStealthModifiers.weirichControlledPrimogenStealthAura()));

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

        // Wilhelm Waldburg (201468): if title is contested, contesting cost is +1 blood for other vampires (VampireLifecycleRules)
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

        // William Biltmore (201469): once/action burn 1 blood for +1 stealth; +1 bleed
                add(cards, CardBuilder.create("201469")
                        .name("William Biltmore (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom AUS DEM OBF THA")
                        .bleed(2)
                        .providedGameAction(VampireWave10EFactories.williamBurnBloodForStealth()));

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

        add(cards, CardBuilder.create("201471")
                        .name("Winterlich (G6)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom for MYT OBT")
                        .costModifier(VampireWave8DFactories.winterlichChangelingDiscount()));

        add(cards, CardBuilder.create("201472")
                        .name("Wise Frog (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel qui OBF")
                        .bloodCursed()
                        .combatModifier(CryptCombatEffects.firstStrikeVsYoungerVampire())
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "wiseFrogFirstStrikeYounger", "Strikes with first strike in combat with a younger vampire")));

        // Wolf Valentine (201473): 1 optional press to continue combat vs Tremere
                add(cards, CardBuilder.create("201473")
                        .name("Wolf Valentine (G2)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for VAL")
                        .providedGameAction(VampireWave12CFactories.wolfValentineTremerePress()));

        add(cards, CardBuilder.create("201474")
                        .name("Wolfgang (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for obf pot"));
    }

    /**
     * Registers part 6 of CryptCardsStoZ (43 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart6(Map<String, Card> cards) {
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
                        .gameAction(VampireWave8BFactories.wynnRush()));

        // Xaviar (ADV) (201478): can unlock after a referendum called by him passes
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
                        .providedGameAction(VampireWave10EFactories.xaviarPostReferendumUnlock()));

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

        // Xipe Totec (201482): +1 stealth D action costing 1 blood to steal an ally or retainer; +1 strength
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
                        .gameAction(VampireWave13FFactories.xipeStealAllyOrRetainer()));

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

        // Yazid Tamari (ADV) (201486): +1 stealth during directed actions (via VampireSpecialRules); MERGED Anarch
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
                        .attributeEffect(VampireWave10EFactories.yazidMergedAnarchSect())
                        .actionModifier(CryptBleedStealthModifiers.stealthOnDirected(1)));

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

        // Yitzak (201487): D action to lock a younger vampire (skips its next unlock)
                add(cards, CardBuilder.create("201487")
                        .name("Yitzak (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pre AUS CEL THA")
                        .gameAction(VampireWave10EFactories.yitzakLockYoungerAction()));

        // Yong-Sun, Harmonist (ADV) (201489): +X bleed where X = vampires in target Methuselah's ash heap (VampireActionRules)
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
                        .actionModifier(CryptBleedStealthModifiers.yongSunAdvAshHeapVampiresBleed()));

        // Yong-Sun, Harmonist (201488): D action burn top card of prey's crypt
                add(cards, CardBuilder.create("201488")
                        .name("Yong-Sun, Harmonist (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("aus ANI OBF POT THA")
                        .providedGameAction(VampireWave12CFactories.yongSunBurnPreyCrypt()));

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

        // Yseult (201492): after replacing a [mel] card Yseult played, draw 1 extra card; cannot block vampires capacity 5+
                add(cards, CardBuilder.create("201492")
                        .name("Yseult (G3)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("FOR MEL PRE")
                        .actionModifier(CryptActionModifiers.cannotBlockCapacityAtLeast(5))
                        .trigger(CryptCardHelpers.yseultMelReplaceTrigger())
                        .providedGameAction(VampireWave10IFactories.yseultMelExtraDraw()));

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

        // Yusuf, Scribe of Alamut (201495): after successful equip of Banu Haqim equipment, unlock during discard phase
                add(cards, CardBuilder.create("201495")
                        .name("Yusuf, Scribe of Alamut (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus obf qui CEL")
                        .bloodCursed()
                        .trigger(CryptActionTriggers.yusufBanuEquipUnlockTrigger())
                        .providedGameAction(VampireWave12CFactories.yusufDiscardUnlock()));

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

        add(cards, CardBuilder.create("201499")
                        .name("Zack North (G1 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.ANARCH)
                        .disciplines("for pot ANI PRO")
                        .advanced()
                        .gameAction(VampireWave8BFactories.zackNorthAdvMergedAggHand()));

        add(cards, CardBuilder.create("201498")
                        .name("Zack North (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pot pro")
                        .strength(2));

        add(cards, CardBuilder.create("201692")
                        .name("Zafira (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("obf PRE"));

        // Zahir, Hand of the Silsila (201500): +1 stealth action search library for a contract card to hand
                add(cards, CardBuilder.create("201500")
                        .name("Zahir, Hand of the Silsila (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("qui tha CEL OBF")
                        .bloodCursed()
                        .providedGameAction(VampireWave12CFactories.zahirSearchContract()));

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

        // Zayyat, The Sandstorm (201502): +1 stealth action move up to 3 blood to younger uncontrolled vampire; once/turn burn 2 blood for +2 stealth
                add(cards, CardBuilder.create("201502")
                        .name("Zayyat, The Sandstorm (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus qui tha ANI FOR PRO")
                        .gameAction(VampireWave10EFactories.zayyatTransferToUncontrolled())
                        .providedGameAction(VampireWave10EFactories.zayyatBurn2For2Stealth()));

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

        // Zelios (201504): while ready, lock Zelios to pay location pool cost with his blood instead; +1 strength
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
                        .alternateCostSource(VampireWave13FFactories.zeliosAlternateCostSource())
                        .providedGameAction(VampireWave13FFactories.zeliosPayLocationPool()));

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

        // Zöe (201509): does not get +1 stealth when hunting (VampireActionRules)
                add(cards, CardBuilder.create("201509")
                        .name("Z\u00f6e (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS")
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.HUNT, -1)));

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
                        .sterile()
                        .actionModifier(CryptBleedStealthModifiers.zubeidaNoBigVampireBleed()));

        add(cards, CardBuilder.create("201511")
                        .name("Zygodat (G4)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot AUS NEC"));
    }
}
