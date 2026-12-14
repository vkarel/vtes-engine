package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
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
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinition;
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
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.arikaPreyLocationsTaxTrigger;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.hasAnielBurnableTarget;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.intDeltaEffect;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsAmToAz, 114 cards).
 */
public final class CryptCardsAmToAz {

    private CryptCardsAmToAz() {
    }

    /**
     * Registers part 1 of CryptCardsAmToAz (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200064")
                        .name("Amadeo (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani aus pre OBF POT")
                        .attributeEffect(Attributes.HUNT_AMOUNT, 1));

        add(cards, CardBuilder.create("200065")
                        .name("Amaravati (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi DOM OBF QUI")
                        .bloodCursed()
                        .gameAction(amaravatiBanuHaqimVotes()));

        add(cards, CardBuilder.create("200066")
                        .name("Amavi (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pre pro ABO ANI FOR")
                        .bleed(2));

        add(cards, CardBuilder.create("200067")
                        .name("Amber (G5)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel AUS PRE"));

        add(cards, CardBuilder.create("200068")
                        .name("Ambrogino Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("aus DOM NEC POT THA")
                        .bleed(2));

        add(cards, CardBuilder.create("200069")
                        .name("Ambrogino Giovanni (G2 ADV)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus DOM NEC POT THA")
                        .advanced()
                        .redList()
                        .bleed(2)
                        .providedGameAction(ambroginoAdvUnlockRemoveAsh())
                        .actionModifier(mergedFlatStealth(1)));

        add(cards, CardBuilder.create("200070")
                        .name("Ambrosio Luis Mon\u00e7ada, Plenipotentiary (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("aus for DOM OBT POT PRE")
                        .actionModifier(CryptCardHelpers.cannotBlock())
                        .actionModifier(directedTargetExtraPoolCheck(
                                "Actions directed at Ambrosio Luis Monçada cost 1 additional pool"))
                        .trigger(directedTargetExtraPoolCostTrigger(
                                "200070", "Ambrosio Luis Monçada"))
                        .providedGameAction(moncadaDiscardUnlockLasombra()));

        add(cards, CardBuilder.create("200071")
                        .name("Amelia (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("CEL POT PRE")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200071", "Amelia: Enter Combat with Cap <= 3 Vampire (+1 Stealth)", 1, 0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && target.integerValue(Attributes.CAPACITY, 0).value() <= 3)));

        add(cards, CardBuilder.create("201624")
                        .name("Amelia Locke (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel dom FOR PRE"));

        add(cards, CardBuilder.create("200072")
                        .name("Amelia, The Blood Red Tears (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf POT")
                        .trigger(ameliaPostCombatBurnTrigger()));

        add(cards, CardBuilder.create("200073")
                        .name("Amenophobis (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom pre OBF SER")
                        .trigger(amenophobisSerpentisDrawTrigger())
                        .providedGameAction(amenophobisSerpentisDraw())
                        .actionModifier(bleedVsEdgeHolder(1)));

        add(cards, CardBuilder.create("201512")
                        .name("America Johnson (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("vic AUS"));

        add(cards, CardBuilder.create("200074")
                        .name("Amisa (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("pre pro OBF SER")
                        .gameAction(amisaLockCap8()));

        add(cards, CardBuilder.create("200075")
                        .name("Ana Rita Monta\u00f1a (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom obf VIC"));

        add(cards, CardBuilder.create("200076")
                        .name("Anarch Convert (ANY)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group("ANY")
                        .sect(Sect.ANARCH)
                        .providedGameAction(anarchConvertAbility())
                        .providedGameAction(anarchConvertKeepInPlay())
                        .trigger(anarchConvertClearEnterPlayTrigger()));

        add(cards, CardBuilder.create("200077")
                        .name("Anastasia Grey (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pro"));

        add(cards, CardBuilder.create("200078")
                        .name("Anastasz di Zagreb (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("ani cel dom AUS THA")
                        .referendumModifier(anastaszOtherJusticarPenalty())
                        .combatEffect(anastaszRangedStealStrike()));

        add(cards, CardBuilder.create("200079")
                        .name("Anatole, Prophet of Gehenna (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for AUS DEM OBF")
                        .intercept(1)
                        .providedGameAction(anatoleMasterShuffleTop5()));

        add(cards, CardBuilder.create("201532")
                        .name("Andi Liu (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Taipei")
                        .disciplines("aus obf pre DOM"));

        add(cards, CardBuilder.create("200080")
                        .name("Andre LeRoux (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus")
                        .attributeEffect(andreLeRouxBleedEffect())
                        .providedGameAction(andreLeRouxReduceForBonus()));

        add(cards, CardBuilder.create("200081")
                        .name("Andr\u00e9 the Manipulator (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("FOR PRO")
                        .attributeEffect(Attributes.HAND_SIZE, 2));

        add(cards, CardBuilder.create("200082")
                        .name("Andrea Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot vic DOM NEC")
                        .actionModifier(CryptCardHelpers.stealthOnDiscipline(Disciplines.NECROMANCY, 1)));

        add(cards, CardBuilder.create("200083")
                        .name("Andreas, The Bard of Crete (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom pro AUS CEL PRE")
                        .gameAction(CryptCardHelpers.burnBloodForIntercept(
                                "200083", "Andreas", 1, 1, UsageLimit.ONCE_PER_TURN)));

        add(cards, CardBuilder.create("200084")
                        .name("Andrei Puxon (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani cel chi for"));

        add(cards, CardBuilder.create("200085")
                        .name("Andrew Emory (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus dom pot OBT"));

        add(cards, CardBuilder.create("200086")
                        .name("Andrew Stuart (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DOM THA")
                        .trigger(andrewStuartAsPlayedCancelTrigger()));

        add(cards, CardBuilder.create("200087")
                        .name("Andy (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for")
                        .providedGameAction(andyOlderOpponentPress()));

        add(cards, CardBuilder.create("200088")
                        .name("Angel (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel"));

        add(cards, CardBuilder.create("200089")
                        .name("Angel Chavarria (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("THN"));

        add(cards, CardBuilder.create("201665")
                        .name("\u00c1ngel Guerrero (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Ciudad Ju\u00e1rez")
                        .disciplines("ANI DOM PRO"));

        add(cards, CardBuilder.create("200090")
                        .name("Angela Decker (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pre")
                        .trigger(CryptCardHelpers.angelaDeckerBurnedTrigger()));

        add(cards, CardBuilder.create("200091")
                        .name("Angela Preston (G2)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for MEL PRE")
                        .actionModifier(selfBlockAttemptBloodCostVsOlder(1))
                        .providedGameAction(angelaPrestonInfluenceUnlock()));

        add(cards, CardBuilder.create("200092")
                        .name("Angelica, The Canonicus (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("cel obf DOM OBT POT")
                        .providedGameAction(angelicaDiscardMasterIntercept()));

        add(cards, CardBuilder.create("200093")
                        .name("Angelique (G6)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS FOR NEC SER THA")
                        .costModifier(clanAuraDisciplineCostMinusOne(
                                "200093", "Harbinger of Skulls", "nec")));

        add(cards, CardBuilder.create("200094")
                        .name("Angelo (G3)")
                        .type("Vampire")
                        .clan("Blood Brother")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot vic CEL FOR SAN")
                        .redList()
                        .sterile()
                        .wildcardBloodBrotherCircle()
                        .actionModifier(cannotEmployRetainers(
                                "Angelo cannot have or use retainers"))
                        .combatEffect(angeloForbidStealRetainerCombatEffect())
                        .gameAction(angeloBurnLocationAction()));
    }

    /**
     * Registers part 2 of CryptCardsAmToAz (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200095")
                        .name("Angus the Unruled (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("cel for pot ANI PRO")
                        .strength(2));

        add(cards, CardBuilder.create("201666")
                        .name("Aniel (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for AUS DOM")
                        .gameAction(GameActionDefinitionBuilder.create("201666:burn_corruption_or_discipline_card")
                                .name("Aniel: Burn Corruption Counter or Discipline Card")
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(true)
                                        .resolveAction((game, action) -> {
                                            View actor = action.actingMinion();
                                            if (actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                                return;
                                            }
                                            StandardGameActions.payActingMinionBlood(action, 1);
                                            View targetMinion = action.optionalId(Attributes.TARGET_MINION)
                                                    .map(game::getView)
                                                    .orElse(null);
                                            if (targetMinion == null
                                                    || targetMinion.optionalEnum(Attributes.REGION, Region.class, null)
                                                            != Region.READY) {
                                                return;
                                            }
                                            String choice = action.optionalString(Attributes.TARGET).orElse("");
                                            if ("CORRUPTION".equalsIgnoreCase(choice)) {
                                                StandardGameActions.removeOneCorruptionCounter(targetMinion);
                                            } else {
                                                try {
                                                    UUID cardId = UUID.fromString(choice.trim());
                                                    targetMinion.attachedViews().stream()
                                                            .filter(v -> cardId.equals(v.id()) && v.isInPlay())
                                                            .findFirst()
                                                            .ifPresent(card -> {
                                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                                                game.reconcile();
                                                            });
                                                } catch (IllegalArgumentException ignored) {
                                                    // ignore invalid target
                                                }
                                            }
                                        }))
                                .evaluate((game, av) -> av.subject().ifPresent(
                                        s -> s.markUsedThisTurn("201666:burn_corruption_or_discipline_card")))
                                .assignable(CardRequirements.isVampire())
                                .usable(CardRequirements.allOf(
                                        CardRequirements.inPhase(Phase.MINION),
                                        CardRequirements.isReadyAndUnlocked(),
                                        CardRequirements.canPayBlood(1),
                                        (game, subject) -> subject != null
                                                && !subject.isUsedThisTurn("201666:burn_corruption_or_discipline_card")
                                                && game.views().anyMatch(v ->
                                                !v.id().equals(subject.id())
                                                && !v.isContested()
                                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && CardRequirements.isMinion().test(game, v)
                                                && hasAnielBurnableTarget(v))))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(actionView -> {
                                            UUID actorId = actionView.subjectId().orElse(null);
                                            return actionView.game().views()
                                                    .filter(v -> !v.id().equals(actorId)
                                                            && !v.isContested()
                                                            && v.optionalEnum(Attributes.REGION, Region.class, null)
                                                                    == Region.READY
                                                            && CardRequirements.isMinion().test(actionView.game(), v)
                                                            && hasAnielBurnableTarget(v))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build()
                                        .withDescription("Choose another ready minion with a corruption counter or discipline card"))
                                .argument(OptionChoiceArgument.builder(
                                                Attributes.TARGET, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                        .options(actionView -> {
                                            View targetMinion = actionView.optionalId(Attributes.TARGET_MINION)
                                                    .flatMap(id -> actionView.game().views()
                                                            .filter(v -> id.equals(v.id())).findFirst())
                                                    .orElse(null);
                                            if (targetMinion == null) {
                                                return List.of();
                                            }
                                            List<ArgumentPromptSpec.OptionItem> items = new java.util.ArrayList<>();
                                            if (StandardGameActions.totalCorruptionCounters(targetMinion) >= 1) {
                                                items.add(new ArgumentPromptSpec.OptionItem(
                                                        "CORRUPTION", "Burn 1 corruption counter"));
                                            }
                                            targetMinion.attachedViews().stream()
                                                    .filter(att -> att.isInPlay()
                                                            && att.optionalCard()
                                                                    .map(CryptCardHelpers::requiresAnyDiscipline)
                                                                    .orElse(false))
                                                    .forEach(att -> items.add(new ArgumentPromptSpec.OptionItem(
                                                            att.id().toString(),
                                                            "Burn " + att.optionalCard()
                                                                    .map(Card::name)
                                                                    .orElse("attached card"))));
                                            return items;
                                        })
                                        .build()
                                        .withDescription("Choose a corruption counter or attached discipline card to burn"))));

        add(cards, CardBuilder.create("200096")
                        .name("Anisa Marianna Lopez (G2)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus FOR NEC QUI")
                        .gameAction(anisaBurnSmallVamp()));

        add(cards, CardBuilder.create("201657")
                        .name("Anita Wainwright (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("200097")
                        .name("Anjalika Underwood (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus chi for ANI"));

        add(cards, CardBuilder.create("200098")
                        .name("Anka, Priestess of Thorns (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani chi pro")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200098", "Anka: Enter Combat with Lasombra", 0, 0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && hasClan("Lasombra").test(actor.game(), target))));

        add(cards, CardBuilder.create("200099")
                        .name("Ankh-sen-Sutekh (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf PRE SER")
                        .bleed(2));

        add(cards, CardBuilder.create("200100")
                        .name("Ankla Hotep (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pro CHI FOR OBF PRE")
                        .beingRescuedCostDelta(-2)
                        .combatEffect(anklaOptionalPressCombatEffect()));

        add(cards, CardBuilder.create("200101")
                        .name("The Ankou (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DEM OBF")
                        .trigger(ankouRecordHunterTrigger())
                        .gameAction(theAnkouBurnHunterAction()));

        add(cards, CardBuilder.create("200102")
                        .name("Anna \"Dictatrix11\" Suljic (G4)")
                        .type("Imbued")
                        .clan("Martyr")
                        .capacity(6)
                        .group(4)
                        .disciplines("mar red viz")
                        .gameAction(annaMoveBloodAction())
                        .providedGameAction(annaUnlockPeekTop3()));

        add(cards, CardBuilder.create("200103")
                        .name("Annabelle Triabell (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom for AUS CEL PRE")
                        .gameAction(annabelleToreadorBleedAction()));

        add(cards, CardBuilder.create("201693")
                        .name("Annabelle Triabell (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom for AUS CEL PRE")
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "annabelleLockedToreadorStealth", "While locked, other controlled Toreador get +1 stealth"))
                        .actionModifier(annabelleG6LockedToreadorStealthAura()));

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
                        .bleed(2)
                        .gameAction(annazirBurnLocationOrStealEquipment()));

        add(cards, CardBuilder.create("200105")
                        .name("Anne-Marie Bourgeois, Inconnu Recruiter (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre AUS")
                        .costModifier(anneMarieEquipmentDiscount()));

        add(cards, CardBuilder.create("200106")
                        .name("Anneke (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("dom AUS CEL PRE")
                        .bleed(2)
                        .allowsCrossTableBlock((game, action, minion) ->
                                !minion.optionalId(Attributes.CONTROLLER).map(action.actingPlayerId()::equals).orElse(true)
                                        && CardRequirements.isVampire().test(game, action.actingMinion())));

        add(cards, CardBuilder.create("201739")
                        .name("Anousha, The Maniac (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dom ANI PRO THA")
                        .path("Caine")
                        .strength(2));

        add(cards, CardBuilder.create("200107")
                        .name("Anson (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Seattle")
                        .disciplines("aus dom CEL PRE")
                        .trigger(ansonExtraMasterActionTrigger()));

        add(cards, CardBuilder.create("200108")
                        .name("Antara (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus obf pre CEL FOR QUI")
                        .bloodCursed()
                        .actionModifier(CryptCardHelpers.interceptVsSect(Sect.SABBAT, 1))
                        .trigger(antaraGehennaBurnBloodTrigger()));

        add(cards, CardBuilder.create("200109")
                        .name("Antoine, The Lost (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dem OBF"));

        add(cards, CardBuilder.create("200111")
                        .name("Antoinette Dubois (G4)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for mel PRE")
                        .intercept(-1)
                        .actionModifier(cannotBeBlockedByClans(
                                "Toreador", "Toreador antitribu")));

        add(cards, CardBuilder.create("200112")
                        .name("Antoinette DuChamp (G2)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre")
                        .costModifier(antoinetteCelExtraBlood()));

        add(cards, CardBuilder.create("200110")
                        .name("Antoinette, She Who Watches (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel obf AUS PRE"));

        add(cards, CardBuilder.create("200113")
                        .name("Anton (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf vic ANI AUS")
                        .intercept(1));

        add(cards, CardBuilder.create("200114")
                        .name("Ant\u00f3n de Concepci\u00f3n (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Chicago")
                        .disciplines("aus ANI DOM OBT POT")
                        .gameAction(antonRound1Maneuver()));

        add(cards, CardBuilder.create("200115")
                        .name("Antonino (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pre pro FOR")
                        .actionModifier(CryptCardHelpers.stealthOnUndirected(1)));

        add(cards, CardBuilder.create("200116")
                        .name("Antonio d'Erlette (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for pot THA")
                        .providedGameAction(antonioSearchMageAlly()));

        add(cards, CardBuilder.create("200117")
                        .name("Antonio Delgado (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Atlanta")
                        .disciplines("tha DOM OBT POT")
                        .trigger(antonioDelgadoPassedTrigger())
                        .providedGameAction(antonioDiscardUnlock_Wave11A()));

        add(cards, CardBuilder.create("200118")
                        .name("Antonio Veradas (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obf CEL POT PRE")
                        .providedGameAction(antonioDiscardUnlock())
                        .actionModifier(antonioWeaponEquipStealth()));

        add(cards, CardBuilder.create("200119")
                        .name("Anu Diptinatpa (G6)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus vic DOM NEC")
                        .scarce()
                        .providedGameAction(anuBleedBoost()));

        add(cards, CardBuilder.create("200120")
                        .name("Anvil (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom pre tha CEL POT"));

        add(cards, CardBuilder.create("200121")
                        .name("Anwar (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel obf qui")
                        .bloodCursed());

        add(cards, CardBuilder.create("201740")
                        .name("Anxo Vilela (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obl AUS THA")
                        .path("Death and the Soul")
                        .attributeEffect(intDeltaEffect(Attributes.STRENGTH, 1, "Anxo Vilela",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.controller() instanceof PlayerView p
                                        && p.game() != null
                                        && p.id().equals(p.game().view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))));

        add(cards, CardBuilder.create("200122")
                        .name("Apache Jones (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for obf DEM"));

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
                                            View actor = action.actingMinion();
                                            View target = action.optionalId(Attributes.TARGET_MINION)
                                                    .map(game::getView)
                                                    .orElse(null);
                                            if (actor != null && target != null
                                                    && target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(target, 1);
                                                StandardGameActions.gainBloodCapped(actor, 1);
                                            }
                                        }))
                                .evaluate((game, av) -> av.subject().ifPresent(
                                        s -> s.markUsedThisTurn("200123:steal_blood")))
                                .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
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
                                                                && !target.isContested()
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
                                            if (subject == null || subject.isUsedThisTurn("200123:steal_blood")) {
                                                return false;
                                            }
                                            int actorCap = subject.integerValue(Attributes.CAPACITY, 0).value();
                                            return game.views()
                                                    .filter(v -> {
                                                        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                                                        return (r == Region.READY || r == Region.TORPOR) && !v.isContested();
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
    }

    /**
     * Registers part 3 of CryptCardsAmToAz (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200125")
                        .name("Appolonius (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for pot CEL PRE")
                        .bleed(2)
                        .combatEffect(CryptCardHelpers.optionalPressEachCombat("200125")));

        add(cards, CardBuilder.create("200126")
                        .name("Appolonius (G1 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.ANARCH)
                        .disciplines("dom CEL FOR POT PRE")
                        .advanced()
                        .attributeEffect(appoloniusBleedEffect())
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(Title.BARON, "Baron of London (Merged)"))
                        .attributeEffect(CryptCardHelpers.mergedCityEffect("London", "Baron of London (Merged)"))
                        .gameAction(appoloniusMergedRush()));

        add(cards, CardBuilder.create("201709")
                        .name("Araceli \"Celia\" Rivera (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obl"));

        add(cards, CardBuilder.create("200127")
                        .name("The Arcadian (G5)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("chi for DOM MYT OBT")
                        .gameAction(theArcadianBleedAction()));

        add(cards, CardBuilder.create("200128")
                        .name("Ardan Lane (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom obf pre AUS THA")
                        .combatModifier(bloodSorceryStealBloodBonus(1)));

        add(cards, CardBuilder.create("200129")
                        .name("Aredhel (G4)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus FOR VAL")
                        .blackHand());

        add(cards, CardBuilder.create("200130")
                        .name("Aren, Priest of Eshu (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani obf POT PRE")
                        .trigger(CryptCardHelpers.punishOpposingVotersTrigger("200130", "Aren, Priest of Eshu"))
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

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
                        .attributeEffect(CryptCardHelpers.intDeltaEffect(
                                Attributes.STEALTH, -1, "Ariane",
                                host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .filter(a -> host.id().equals(a.actingMinionId()) && !a.isDirected())
                                                .isPresent())));

        add(cards, CardBuilder.create("200133")
                        .name("Arianne, The Conqueror (G5)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus CEL DOM PRE")
                        .trigger(ariannePostCombatDamageTrigger())
                        .gameAction(arianneCombatEndsStrike()));

        add(cards, CardBuilder.create("200134")
                        .name("Ariel (G6)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS FOR VAL"));

        add(cards, CardBuilder.create("201789")
                        .name("Ar\u00edete (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .path("Caine")
                        .disciplines("ANI CEL PRO THA")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201789:enter_combat")
                                .name("Ar\u00edete: Enter Combat with Non-Sabbat Vampire")
                                .action(ActionDefinition.builder()
                                        .directed(true)
                                        .enterCombat()
                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                .evaluate((game, av) -> av.subject().ifPresent(
                                        s -> s.markUsedThisTurn("201789:enter_combat")))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            UUID actorId = av.subjectId().orElse(null);
                                            return av.game().views()
                                                    .filter(target -> !target.id().equals(actorId)
                                                            && !target.isContested()
                                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && isVampire().test(av.game(), target)
                                                            && !hasSect(Sect.SABBAT).test(av.game(), target))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null
                                                && !subject.isUsedThisTurn("201789:enter_combat")
                                                && game.views().anyMatch(v ->
                                                !v.id().equals(subject.id())
                                                        && !v.isContested()
                                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        && isVampire().test(game, v)
                                                        && !hasSect(Sect.SABBAT).test(game, v))))));

        add(cards, CardBuilder.create("200135")
                        .name("Arika (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("aus cel DOM FOR OBF PRE")
                        .bleed(3)
                        .trigger(arikaPreyLocationsTaxTrigger())
                        .providedGameAction(CryptCardHelpers.arikaResolvePreyLocationTax()));

        add(cards, CardBuilder.create("200136")
                        .name("Arishat (G6)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("DAI OBF PRE")
                        .infernal()
                        .gameAction(arishatForceAbstain()));

        add(cards, CardBuilder.create("200137")
                        .name("Aristotle de Laurent (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pot AUS DEM OBF PRE")
                        .stealth(1)
                        .attributeEffect(CryptCardHelpers.globalHandSizeEffect(1, "Aristotle de Laurent")));

        add(cards, CardBuilder.create("201655")
                        .name("Arjun Shah (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf THA"));

        add(cards, CardBuilder.create("200138")
                        .name("Armin Brenner (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Washington, D.C.")
                        .disciplines("ani obf CEL FOR POT PRE")
                        .trigger(arminBrennerPassedPoolTrigger()));

        add(cards, CardBuilder.create("200139")
                        .name("Arnold Simpson (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("200140")
                        .name("Arnulf Jormungandrsson (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel OBF PRE SER")
                        .trigger(arnulfBlockAttemptTrigger()));

        add(cards, CardBuilder.create("200141")
                        .name("Arriette Sylla (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("POT")
                        .actionModifier(arrietteNoOrunPenalty()));

        add(cards, CardBuilder.create("200142")
                        .name("Art Morgan (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ANI FOR POT PRO")
                        .providedGameAction(artMorganUnlockWerewolf()));

        add(cards, CardBuilder.create("200143")
                        .name("Artemis (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel for DEM OBF"));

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
                        .providedGameAction(asgureshCancelCombatCard()));

        add(cards, CardBuilder.create("200146")
                        .name("Ash Harrison (G5)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom AUS THA")
                        .blackHand()
                        .combatEffect(ashHarrisonLongAggravatedStrike()));

        add(cards, CardBuilder.create("201620")
                        .name("Ashlesha (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus chi"));

        add(cards, CardBuilder.create("201533")
                        .name("Ashley (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obf"));

        add(cards, CardBuilder.create("201741")
                        .name("Ashur-uballit, Son of the Abyss (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("AUS DOM FOR OBL THA")
                        .path("Death and the Soul")
                        .bleed(2));

        add(cards, CardBuilder.create("201578")
                        .name("Asmin Kobane (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obf tha CEL"));

        add(cards, CardBuilder.create("200147")
                        .name("Assad Salhoum (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dem dom obf")
                        .trigger(assadBlockGainBloodTrigger()));

        add(cards, CardBuilder.create("200148")
                        .name("Astrid Thomas (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus pot DOM THA")
                        .alignsTremereVotes()
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "astridTremereVoteAlign", "Non-abstaining Tremere cast votes and ballots with Astrid at tally")));

        add(cards, CardBuilder.create("201579")
                        .name("Atiena (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Mombasa")
                        .disciplines("obf pot pre CEL"));

        add(cards, CardBuilder.create("200149")
                        .name("Augustus Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("cel pre AUS DOM NEC POT")
                        .bleed(2)
                        .trigger(CryptCardHelpers.augustusRecordBurnedVampireTrigger())
                        .gameAction(augustusReviveAction()));

        add(cards, CardBuilder.create("201534")
                        .name("Aunt Linda (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf POT"));

        add(cards, CardBuilder.create("200150")
                        .name("Aurora Van Brande, Paladin (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for pot OBT")
                        .combatEffect(auroraRangedStrike()));
    }

    /**
     * Registers part 4 of CryptCardsAmToAz (9 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200151")
                        .name("Axel Von Anders (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf pot PRE"));

        add(cards, CardBuilder.create("200152")
                        .name("Ayelea, The Manipulator (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("pre AUS DOM OBT THA")
                        .gameAction(ayeleaStealTremereAntiAction()));

        add(cards, CardBuilder.create("201535")
                        .name("Ayelech (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Addis Ababa")
                        .disciplines("AUS DOM THA"));

        add(cards, CardBuilder.create("200153")
                        .name("Ayo Igoli (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obf tha AUS CEL FOR PRE")
                        .referendumModifier(ayoIgoliControllerTitledVotes())
                        .providedGameAction(ayoDiscardMoveBlood()));

        add(cards, CardBuilder.create("201637")
                        .name("Ayse Dhanial (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom tha")
                        .providedGameAction(ayseDiscardForBlood()));

        add(cards, CardBuilder.create("200154")
                        .name("Azaneal (G4)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre tha DAI OBF OBT")
                        .infernal()
                        .costModifier(azanealPutVampireDiscount()));

        add(cards, CardBuilder.create("200155")
                        .name("Aziz, Dammar of Istanbul (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("ser CEL OBF PRE QUI")
                        .bloodCursed()
                        .strength(2)
                        .referendumModifier(azizStatusCounterVotes())
                        .trigger(CryptCardHelpers.azizCombatBurnCounterTrigger()));

        add(cards, CardBuilder.create("200156")
                        .name("Azrael (G6)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS VAL")
                        .trigger(azraelHuntBloodRedirectTrigger())
                        .combatEffect(azraelNoPressToEnd())
                        .providedGameAction(azraelHuntRedirect()));

        add(cards, CardBuilder.create("201710")
                        .name("Azucena (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot DOM OBL")
                        .actionModifier(azucenaLasombraCapacityIntercept()));
    }

/** Integer counter on {@code Amenophobis} ({@code 200073}) tracking pending draws after successful [ser] actions. */
    public static final String AMENOPHOBIS_SER_DRAW_COUNT = "amenophobisSerDrawCount";

/** Serialized flag armed on {@code Anarch Convert} ({@code 200076}) while its "as enters play" removal option is open. */
    public static final String ANARCH_CONVERT_ENTER_PLAY_PENDING = "anarchConvertEnterPlayPending";

/** Private serialized card-name list of the top 3 library cards peeked by {@code Anna "Dictatrix11" Suljic} ({@code 200102}). */
    public static final String ANNA_PEEKED_TOP3 = "annaPeekedTop3";

/** Private serialized card-name list of the top 5 library cards peeked by {@code Anatole} ({@code 200079}). */
    public static final String ANATOLE_PEEKED_TOP5 = "anatolePeekedTop5";

/** Serialized card ID attribute recording the top library card revealed by {@code Andrew Stuart} ({@code 200086}). */
    public static final String ANDREW_LAST_REVEALED_CARD = "andrewLastRevealedCard";

/** Serialized integer attribute key on {@code Andre LeRoux} for his EOT bleed bonus. */
    private static final String ANDRE_LEROUX_BLEED_BONUS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("andreLeRouxBleedBonus");

/** Serialized comma-separated UUID list of vampires who hunted this turn for {@code The Ankou}. */
    private static final String ANKOU_HUNTED_TARGETS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("ankouHuntedTargets");

/** Serialized game attribute counting Annabelle Triabell's (+1) Toreador bleed bonuses this turn. */
    public static final String ANNABELLE_TOREADOR_BLEED_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("annabelleToreadorBleedTurn");

/** Serialized flag set on {@code Antonio Delgado} ({@code 200117}) after his political action passes. */
    private static final String ANTONIO_DISCARD_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("antonioDiscardUnlockReady");

/** Serialized combat attribute storing opposing minion UUID for Arianne's post-combat 1 damage. */
    public static final String ARIANNE_POST_COMBAT_TARGET = "ariannePostCombatTarget";

/** Serialized combat attribute storing the round number in which Arianne's S:CE resolved. */
    public static final String ARIANNE_STRIKE_ROUND = "arianneStrikeRound";

/** Player CSV attribute recording controlled vampire entity UUIDs burned since controller's last turn ({@code Augustus Giovanni} {@code 200149}). */
    public static final String AUGUSTUS_BURNED_VAMPIRES = MarkerLifetime.DISCARD_PHASE_END_ACTIVE.key("augustusBurnedVampires");

/** Argument key storing the ash-heap vampire UUID revived by {@code Augustus Giovanni} ({@code 200149}). */
    public static final String AUGUSTUS_TARGET_VAMPIRE = "augustusTargetVampire";

/** Minion attribute storing the original controller UUID before {@code Ayelea, The Manipulator} ({@code 200152}) stole it. */
    public static final String AYELEA_ORIGINAL_CONTROLLER = "ayeleaOriginalController";

/** Minion integer attribute counting remaining end-of-turn steps before returning control stolen by {@code Ayelea} ({@code 200152}). */
    public static final String AYELEA_RETURN_TURNS = "ayeleaReturnTurns";

/** Serialized integer counting status counters placed on {@code Aziz} ({@code 200155}). */
    public static final String AZIZ_STATUS_COUNTERS = "azizStatusCounters";

/** KRCG card ID for {@code Orun} ({@code Arriette Sylla} {@code 200141}). */
    private static final String CARD_ORUN = "101331";

/**
     * Builds the polling-step vote boost of {@code Amaravati} ({@code 200065}): burn 2 blood to
     * give each ready Banu Haqim you control {@code +1} vote.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder amaravatiBanuHaqimVotes() {
        String usedRefAttr = "usedReferendum:200065:banu_votes";
        return GameActionDefinitionBuilder.create("200065:banu_votes")
                .name("Amaravati: Burn 2 Blood to Give Each Controlled Ready Banu Haqim +1 Vote")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (subject == null
                            || !subject.isInPlay()
                            || subject.isContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 2
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)) {
                        return false;
                    }
                    return !ref.id().toString().equals(subject.optionalString(usedRefAttr).orElse(null));
                })
                .evaluate((game, av) -> av.subject().ifPresent(amar -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    if (ref == null || amar.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    amar.set(usedRefAttr, ref.id().toString());
                    StandardGameActions.payBlood(amar, 2);
                    UUID ctrlId = amar.controllerId();
                    game.views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                            .filter(v -> !v.isContested())
                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .filter(v -> isVampire().test(game, v) && hasClan("Banu Haqim").test(game, v))
                            .toList()
                            .forEach(bh -> ref.addMinionBonusVotes(bh.id(), 1));
                }));
    }

/**
     * Builds the unlock-phase ash-heap removal ability of {@code Ambrogino Giovanni (ADV)}
     * ({@code 200069}): during controller's unlock phase, remove 7 cards in controller's ash heap
     * from the game to gain 2 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ambroginoAdvUnlockRemoveAsh() {
        String actionId = "200069:unlock_remove_ash";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ambrogino Giovanni (ADV): Remove 7 Cards from Ash Heap to Gain 2 Blood")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose 7 cards in your ash heap to remove from the game")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .minSelections(av -> 7)
                        .maxSelections(av -> 7)
                        .candidates(av -> av.provider()
                                .map(a -> av.game().view().player(a.controllerId()))
                                .filter(Objects::nonNull)
                                .map(ctrl -> ctrl.ashHeap().stream().map(View::id).toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.ashHeap().size() >= 7;
                })
                .evaluate((game, av) -> av.provider().ifPresent(ambrogino -> {
                    PlayerView ctrl = game.view().player(ambrogino.controllerId());
                    if (ctrl == null || ctrl.ashHeap().size() < 7) {
                        return;
                    }
                    List<UUID> chosenIds = CryptCardHelpers.parseUuidCsv(
                            av.optionalString(Attributes.TARGET_CARD).orElse(""));
                    List<View> toRemove = chosenIds.stream()
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                    && ambrogino.controllerId().equals(v.optionalId(Attributes.OWNER).orElse(null)))
                            .toList();
                    if (toRemove.size() < 7) {
                        return;
                    }
                    for (View card : toRemove) {
                        card.moveTo(Region.REMOVED);
                    }
                    ctrl.reconcile();
                    ambrogino.markUsedThisTurn(actionId);
                    StandardGameActions.gainBloodCapped(ambrogino, 2);
                }));
    }

private static TriggerDefinitionBuilder ameliaPostCombatBurnTrigger() {
        return TriggerDefinitionBuilder.create("200072:post_combat_opposing_burn")
                .name("Amelia, The Blood Red Tears: Opposing Minion Burns 1 Blood/Life After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(amelia -> {
                            View opp = CryptCardHelpers.opposingCombatant(game, amelia, context);
                            if (opp == null || !opp.isInPlay()) {
                                return;
                            }
                            CryptCardHelpers.burnOneBloodOrLife(game, opp);
                        }));
    }

/**
     * Builds the optional draw ability of {@code Amenophobis} ({@code 200073}): draw 1 card
     * (discard down afterward) after resolution of any successful action requiring {@code [ser]}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder amenophobisSerpentisDraw() {
        String usedActionAttr = "usedAction:200073:ser_draw";
        return GameActionDefinitionBuilder.create("200073:ser_draw")
                .name("Amenophobis: Draw 1 Card (Discard Down) After [ser] Action")
                .use()
                .postActionUse()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.POST_ACTION
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView currentAction = game.view().currentAction().orElse(null);
                    if (currentAction == null
                            || currentAction.state() != ActionState.POST_ACTION
                            || currentAction.outcome().orElse(null) != net.vekn.vtes.enums.ActionOutcome.SUCCESSFUL
                            || currentAction.optionalBoolean("canceledBeforeResolution", false)
                            || !currentAction.impulsePlayerId().map(subject.id()::equals).orElse(false)
                            || currentAction.id().toString().equals(provider.optionalString(usedActionAttr).orElse(null))
                            || !ActionModifier.actionRequiresDiscipline(game, currentAction, Disciplines.SERPENTIS)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(am -> {
                    PlayerView ctrl = game.view().player(am.controllerId());
                    ActionView currentAction = game.view().currentAction().orElse(null);
                    if (ctrl == null || currentAction == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    am.set(usedActionAttr, currentAction.id().toString());
                    drawTopLibraryCard(ctrl);
                    if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                        ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                    }
                }));
    }

private static TriggerDefinitionBuilder amenophobisSerpentisDrawTrigger() {
        return TriggerDefinitionBuilder.create("200073:serpentis_action_draw")
                .name("Amenophobis: Arm Card Draw After Any Successful [ser] Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(am -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context) && action != null
                                    && ActionModifier.actionRequiresDiscipline(game, action, Disciplines.SERPENTIS)) {
                                am.set(AMENOPHOBIS_SER_DRAW_COUNT,
                                        am.optionalInteger(AMENOPHOBIS_SER_DRAW_COUNT, 0) + 1);
                            }
                        }));
    }

/**
     * Builds the directed vampire-locking action of {@code Amisa} ({@code 200074}): lock a ready
     * vampire with capacity 8 or more.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder amisaLockCap8() {
        String actionId = "200074:lock_cap8";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Amisa: Lock a Vampire with Capacity 8 or More")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .ifPresent(target -> target.set(Attributes.LOCKED, true))))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyCap8PlusVampires(av.game(), av.subjectId().orElse(null)))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && !findReadyCap8PlusVampires(game, actor.id()).isEmpty()));
    }

/**
     * Builds the ability of {@code Anarch Convert} ({@code 200076}): remove Anarch Convert from
     * the game to make a non-titled vampire you control Anarch and either gain 1 pool or draw 1
     * card from your crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder anarchConvertAbility() {
        return GameActionDefinitionBuilder.create("200076:convert")
                .name("Anarch Convert: Remove to Make Non-Titled Vampire Anarch")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .candidates(av -> av.provider().map(conv -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> !v.id().equals(conv.id()))
                                .filter(v -> conv.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(av.game(), v))
                                .filter(v -> !CardRequirements.hasAnyActualTitle().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(av -> List.of(
                                new ArgumentPromptSpec.OptionItem("POOL", "Gain 1 pool"),
                                new ArgumentPromptSpec.OptionItem("CRYPT", "Draw 1 crypt card")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && provider.optionalBoolean(ANARCH_CONVERT_ENTER_PLAY_PENDING, false)
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isVampire().test(game, v)
                                && !CardRequirements.hasAnyActualTitle().test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(convert -> {
                    PlayerView ctrl = game.view().player(convert.controllerId());
                    convert.set(ANARCH_CONVERT_ENTER_PLAY_PENDING, (String) null);
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(target -> target.set(Attributes.SECT, Sect.ANARCH));
                    String opt = av.optionalString(Attributes.OPTION).orElse("POOL");
                    if ("CRYPT".equalsIgnoreCase(opt)) {
                        ctrl.drawCryptCard();
                    } else {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                    convert.burn(Region.REMOVED);
                    game.reconcile();
                }));
    }

    private static GameActionDefinitionBuilder anarchConvertKeepInPlay() {
        return GameActionDefinitionBuilder.create("200076:keep_in_play")
                .name("Anarch Convert: Decline Removal and Keep in Play")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && provider.optionalBoolean(ANARCH_CONVERT_ENTER_PLAY_PENDING, false)
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(convert -> {
                    convert.set(ANARCH_CONVERT_ENTER_PLAY_PENDING, (String) null);
                    game.checkContest(convert);
                }));
    }

    private static TriggerDefinitionBuilder anarchConvertClearEnterPlayTrigger() {
        return TriggerDefinitionBuilder.create("200076:clear_enter_play")
                .name("Anarch Convert: Close Enter-Play Window at Phase End")
                .onPhaseEnd(Phase.INFLUENCE)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay()
                                && v.optionalBoolean(ANARCH_CONVERT_ENTER_PLAY_PENDING, false))
                        .ifPresent(convert -> {
                            convert.set(ANARCH_CONVERT_ENTER_PLAY_PENDING, (String) null);
                            game.checkContest(convert);
                        }));
    }

private static ReferendumModifier anastaszOtherJusticarPenalty() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())
                        || minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        || minion.enumValue(Attributes.TITLE, Title.class, null).value() != Title.JUSTICAR) {
                    return 0;
                }
                boolean otherJusticarReady = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.id().equals(minion.id())
                                && CardRequirements.isVampire().test(game, v)
                                && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.JUSTICAR);
                return otherJusticarReady ? -1 : 0;
            }
        };
    }

/**
     * Builds the innate ranged blood-stealing strike of {@code Anastasz di Zagreb} ({@code 200078}):
     * strike, ranged: steal 1 blood.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder anastaszRangedStealStrike() {
        return CombatEffectDefinition.builder("200078:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("200078:steal_1", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            if (CardRequirements.isVampire().test(game, opp)) {
                                int effectiveAmount = 1 + net.vekn.vtes.effects.CombatModifier.stealBloodStrikeBonus(
                                        game, striker, source, "200078:steal_1");
                                int stolen = Math.min(effectiveAmount, opp.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    StandardGameActions.payBlood(opp, stolen);
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            }
                        })
                        .build());
    }

/**
     * Builds the master-phase library-inspection ability of {@code Anatole, Prophet of Gehenna}
     * ({@code 200079}): if ready during controller's master phase, look at and shuffle the top 5
     * cards of controller's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder anatoleMasterShuffleTop5() {
        String actionId = "200079:master_shuffle_top5";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Anatole: Look at and Shuffle Top 5 Cards of Your Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.MASTER
                            || game.view().currentWindow() != GameWindow.MASTER_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(anatole -> {
                    PlayerView ctrl = game.view().player(anatole.controllerId());
                    if (ctrl == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    List<CardView> lib = ctrl.library();
                    int count = Math.min(5, lib.size());
                    List<CardView> top = new ArrayList<>(lib.subList(0, count));
                    String peeked = String.join(", ", top.stream()
                            .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                            .toList());
                    anatole.set(ANATOLE_PEEKED_TOP5, peeked);
                    List<Integer> slots = top.stream()
                            .map(c -> c.optionalInteger(Attributes.INDEX, 0))
                            .toList();
                    Collections.shuffle(top);
                    for (int i = 0; i < count; i++) {
                        top.get(i).set(Attributes.INDEX, slots.get(i));
                    }
                    anatole.markUsedThisTurn(actionId);
                    ctrl.reconcile();
                }));
    }

/**
     * Builds the dynamic EOT bleed-bonus {@link AttributeEffect} of {@code Andre LeRoux}
     * ({@code 200080}).
     *
     * @return dynamic {@link AttributeEffect} on {@link Attributes#BLEED_AMOUNT}
     */
    private static AttributeEffect andreLeRouxBleedEffect() {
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
                if (host == null || host.isContested()) {
                    return current;
                }
                int bonus = host.optionalInteger(ANDRE_LEROUX_BLEED_BONUS, 0);
                if (bonus <= 0) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 1;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + bonus), "+" + bonus + " bleed from Andre LeRoux");
            }
        };
    }

/**
     * Builds the bleed-reduction ability of {@code Andre LeRoux} ({@code 200080}): if a vampire
     * you control would successfully bleed, reduce the bleed amount by 1 (once per bleed) to give
     * Andre +2 bleed this turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder andreLeRouxReduceForBonus() {
        String actionId = "200080:bleed_boost";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Andre LeRoux: Reduce Bleed by 1 for +2 Bleed This Turn")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || provider.isUsedInAction(actionId)
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.state() != ActionState.BLOCKS_DECLINED
                            || action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)
                            || !action.impulsePlayerId().map(subject.id()::equals).orElse(false)
                            || action.bleedAmount() <= 0) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return isVampire().test(game, actor)
                            && provider.controllerId()
                                    .equals(actor.optionalId(Attributes.CONTROLLER).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(andre -> {
    ActionView action = game.view().mandatoryCurrentAction();
                            andre.markUsedInAction(actionId);
                            action.set(Attributes.BLEED_AMOUNT,
                                    action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - 1);
                            andre.set(ANDRE_LEROUX_BLEED_BONUS,
                                    andre.optionalInteger(ANDRE_LEROUX_BLEED_BONUS, 0) + 2);
                        }));
    }

private static TriggerDefinitionBuilder andrewStuartAsPlayedCancelTrigger() {
        return TriggerDefinitionBuilder.create("200086:as_played_tha_cancel")
                .name("Andrew Stuart: Reveal Top Library Card on [tha] Card Play")
                .onGameActionAsPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(andrew -> {
                            UUID gaId = context.gameActionId().orElse(null);
                            if (gaId == null || !game.hasView(gaId)) {
                                return;
                            }
                            GameActionView actionView = game.getView(gaId).as(GameActionView.class);
                            if (!andrew.id().equals(actionView.subjectId().orElse(null))) {
                                return;
                            }
                            if (actionView.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()) {
                                return;
                            }
                            View provider = actionView.provider().orElse(null);
                            if (provider == null || andrew.id().equals(provider.id())) {
                                return;
                            }
                            Card playedCard = provider.optionalCard().orElse(null);
                            if (playedCard == null) {
                                return;
                            }
                            List<String> requiredDiscs = actionView.definition().requiredDisciplines();
                            boolean explicitNoneMode = actionView.effectLevel()
                                    .map("none"::equalsIgnoreCase)
                                    .orElse(false);
                            boolean requiresTha = requiredDiscs.stream().anyMatch("tha"::equalsIgnoreCase)
                                    || (requiredDiscs.isEmpty()
                                            && !explicitNoneMode
                                            && playedCard.get(Disciplines.BLOOD_SORCERY) != null
                                            && !playedCard.get(Disciplines.BLOOD_SORCERY).isBlank());
                            if (!requiresTha) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(andrew.controllerId());
                            if (ctrl == null || ctrl.library().isEmpty()) {
                                return;
                            }
                            CardView top = ctrl.library().stream()
                                    .min(java.util.Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                                    .orElse(ctrl.library().getFirst());
                            Card topCard = top.optionalCard().orElse(null);
                            if (topCard == null) {
                                return;
                            }
                            andrew.set(ANDREW_LAST_REVEALED_CARD, topCard.id());
                            game.view().appendActionLogDetail(
                                    actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "Andrew Stuart revealed " + topCard.name());
                            if (topCard.get(Disciplines.BLOOD_SORCERY) != null
                                    && !topCard.get(Disciplines.BLOOD_SORCERY).isBlank()) {
                                if (andrew.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(andrew, 1);
                                }
                                actionView.cancel();
                            }
                        }));
    }

/**
     * Builds the opponent-press ability provided by {@code Andy} ({@code 200087}): an older
     * vampire opposing Andy gets 1 optional press each combat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder andyOlderOpponentPress() {
        String actionId = "200087:older_opponent_press";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Andy: Older Opposing Vampire Gets 1 Optional Press")
                .combat(CombatEffectDefinition.builder("200087:press_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("200087:press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(isReady(), isCombatant(), hasCombatImpulse(), inCombatStep(CombatStep.PRESS)))
                .usable((game, provider, subject) -> {
                    if (provider == null || provider.isContested() || subject == null || subject.isContested()
                            || subject.isUsedInCombat(actionId)) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || !combat.isCombatant(provider.id())
                            || !provider.id().equals(combat.opposingMinionId(subject.id()))) {
                        return false;
                    }
                    return subject.integerValue(Attributes.CAPACITY, 0).value()
                            > provider.integerValue(Attributes.CAPACITY, 0).value();
                })
                .evaluate((game, av) -> av.subject().ifPresent(opp -> opp.markUsedInCombat(actionId)));
    }

/**
     * Builds the influence-phase unlock ability of {@code Angela Preston} ({@code 200091}): during
     * controller's influence phase, lock Angela to unlock another ready vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder angelaPrestonInfluenceUnlock() {
        return GameActionDefinitionBuilder.create("200091:influence_unlock")
                .name("Angela Preston: Lock During Influence Phase to Unlock Another Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.provider()
                                .map(a -> findOtherLockedReadyVampires(av.game(), a.id()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.INFLUENCE
                        && game.view().currentWindow() == GameWindow.INFLUENCE_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && !findOtherLockedReadyVampires(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(angela -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            angela.set(Attributes.LOCKED, true);
                            target.set(Attributes.LOCKED, false);
                        })));
    }

/**
     * Builds the Master-discarding intercept reaction of {@code Angelica, The Canonicus}
     * ({@code 200092}): during an action, discard a Master card from hand to gain {@code +1}
     * intercept (repeatable for {@code +X} intercept).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder angelicaDiscardMasterIntercept() {
        return GameActionDefinitionBuilder.create("200092:discard_master_intercept")
                .name("Angelica: Discard X Master Cards for +X Intercept")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .minSelections(av -> 1)
                        .maxSelections(av -> Math.max(1, findMasterCardsInHand(av.game(), av.controllerId()).size()))
                        .candidates(av -> findMasterCardsInHand(av.game(), av.controllerId()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    net.vekn.vtes.views.ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().map(provider.id()::equals).orElse(false)
                            && action.impulsePlayerId().map(subject.id()::equals).orElse(false)
                            && action.stealth() > action.intercept()
                            && !action.optionalBoolean("angelicaDiscardUsed", false)
                            && !findMasterCardsInHand(game, provider.controllerId()).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(angelica -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    PlayerView ctrl = game.view().player(angelica.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    List<UUID> chosenIds = CryptCardHelpers.parseUuidCsv(
                            av.optionalString(Attributes.TARGET_CARD).orElse(""));
                    List<CardView> toDiscard = new ArrayList<>();
                    for (UUID id : chosenIds) {
                        if (game.hasView(id)) {
                            View v = game.getView(id);
                            if (v instanceof CardView cv
                                    && cv.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                    && angelica.controllerId().equals(cv.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && cv.optionalCard()
                                            .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains("Master"))
                                            .orElse(false)) {
                                toDiscard.add(cv);
                            }
                        }
                    }
                    if (toDiscard.isEmpty()) {
                        return;
                    }
                    // [LSJ 19981005]: all X Master cards are discarded at once, then replaced
                    action.set("angelicaDiscardUsed", true);
                    for (CardView masterCard : toDiscard) {
                        ctrl.discardCard(masterCard);
                    }
                    action.set(Attributes.INTERCEPT,
                            action.optionalInteger(Attributes.INTERCEPT, 0) + toDiscard.size());
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    action.set(Attributes.IMPULSE_PLAYER, action.actingPlayerId());
                }));
    }

/**
     * Builds the location-burning directed action of {@code Angelo} ({@code 200094}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder angeloBurnLocationAction() {
        String actionId = "200094:burn_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Angelo: Burn a Location")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetCard()
                                .filter(View::isInPlay)
                                .ifPresent(loc -> loc.burn(Region.ASH_HEAP))))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findInPlayLocations(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && !findInPlayLocations(game).isEmpty()));
    }

    private static CombatEffectDefinition.Builder angeloForbidStealRetainerCombatEffect() {
        return CombatEffectDefinition.builder("200094:forbid_steal_retainer")
                .duration(CombatEffectDuration.COMBAT)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    String defId = candidate.strikeDefinitionId();
                    if (defId != null && defId.toLowerCase(java.util.Locale.ROOT).contains("steal_retainer")) {
                        return Optional.of("Angelo cannot strike to steal a retainer");
                    }
                    if (candidate.sourceCardId() != null && game.hasView(candidate.sourceCardId())) {
                        String cardName = game.getView(candidate.sourceCardId())
                                .optionalCard()
                                .map(Card::name)
                                .orElse("");
                        if (cardName.toLowerCase(java.util.Locale.ROOT).contains("steal")
                                && cardName.toLowerCase(java.util.Locale.ROOT).contains("retainer")) {
                            return Optional.of("Angelo cannot strike to steal a retainer");
                        }
                    }
                    return Optional.empty();
                });
    }

/**
     * Builds the directed vampire-burning action of {@code Anisa Marianna Lopez} ({@code 200096}):
     * costs 1 pool to burn a vampire with capacity less than 4 controlled by controller's predator
     * or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder anisaBurnSmallVamp() {
        String actionId = "200096:burn_small_vamp";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Anisa: Burn Predator or Prey Vampire with Capacity < 4 (1 Pool)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            if (ctrl != null && ctrl.pool() >= 1) {
                                StandardGameActions.payPool(game, ctrl, 1);
                                action.targetMinion()
                                        .filter(View::isInPlay)
                                        .ifPresent(vamp -> vamp.burn(Region.ASH_HEAP));
                            }
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> findPredPreySmallVampires(av.game(), av.controllerId()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayPool(1),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && !findPredPreySmallVampires(game, actor.controllerId()).isEmpty()));
    }

/**
     * Builds the once-per-combat optional press effect of {@code Ankla Hotep} ({@code 200100}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder anklaOptionalPressCombatEffect() {
        return CombatEffectDefinition.builder("200100:combat")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(1)
                .pressGrant(PressGrant.builder("200100:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

private static List<UUID> ankouEligibleTargets(Game game, View ankou) {
        List<UUID> tracked = CryptCardHelpers.parseUuidList(ankou.optionalString(ANKOU_HUNTED_TARGETS).orElse(""));
        return tracked.stream()
                .filter(game::hasView)
                .filter(id -> {
                    View v = game.getView(id);
                    return v.isInPlay()
                            && !v.isContested()
                            && !v.id().equals(ankou.id());
                })
                .toList();
    }

private static TriggerDefinitionBuilder ankouRecordHunterTrigger() {
        return TriggerDefinitionBuilder.create("200101:record_hunting_vampire")
                .name("The Ankou: Record Hunting Vampire for Burn Action")
                .onHuntResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(ankou -> {
                            UUID hunterId = context.subjectId();
                            if (hunterId == null
                                    || hunterId.equals(ankou.id())
                                    || !game.hasView(hunterId)) {
                                return;
                            }
                            View hunter = game.getView(hunterId);
                            if (hunter.isContested() || !CardRequirements.isVampire().test(game, hunter)) {
                                return;
                            }
                            String idToken = hunterId.toString();
                            String cur = ankou.optionalString(ANKOU_HUNTED_TARGETS).orElse("");
                            if (!cur.contains(idToken)) {
                                ankou.set(ANKOU_HUNTED_TARGETS,
                                        cur.isEmpty() ? idToken : cur + "," + idToken);
                            }
                        }));
    }

private static ActionModifier annabelleG6LockedToreadorStealthAura() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return !source.id().equals(actingMinion.id())
                        && source.optionalBoolean(Attributes.LOCKED, false)
                        && Objects.equals(actingMinion.controllerId(), source.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.hasClan("Toreador").test(game, actingMinion)
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the +1 bleed action of {@code Annabelle Triabell} ({@code 200103}): +1 stealth action
     * costing 1 blood that gives all Toreador vampires +1 bleed for the remainder of the turn and
     * unlocks Annabelle on success.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder annaMoveBloodAction() {
        String actionId = "200102:move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Anna \"Dictatrix11\" Suljic: Move 2 Blood from Bank to Any Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(v -> v.isInPlay() && !v.isContested() && isVampire().test(game, v))
                                .ifPresent(vamp -> StandardGameActions.gainBloodCapped(vamp, 2))))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested() && isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(CardRequirements.isMinion())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && isVampire().test(game, v))));
    }

    private static GameActionDefinitionBuilder annaUnlockPeekTop3() {
        String actionId = "200102:unlock_peek_top3";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Anna \"Dictatrix11\" Suljic: Look at Top 3 Cards of Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(anna -> {
                    PlayerView ctrl = game.view().player(anna.controllerId());
                    if (ctrl == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    anna.markUsedThisTurn(actionId);
                    List<CardView> top3 = ctrl.library().stream()
                            .sorted(java.util.Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                            .limit(3)
                            .toList();
                    String peeked = String.join(", ", top3.stream()
                            .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                            .toList());
                    anna.set(ANNA_PEEKED_TOP3, peeked);
                }));
    }

    private static GameActionDefinitionBuilder arishatForceAbstain() {
        String usedRefAttr = "usedReferendum:200136:force_abstain";
        return GameActionDefinitionBuilder.create("200136:force_abstain")
                .name("Arishat: Burn 1 Blood to Force a Vampire to Abstain")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            ReferendumView ref = av.game().view().currentReferendum().orElse(null);
                            if (ref == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isContested()
                                            && isVampire().test(av.game(), v)
                                            && !ref.isMinionAbstaining(v.id()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (subject == null
                            || !subject.isInPlay()
                            || subject.isContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || ref.id().toString().equals(subject.optionalString(usedRefAttr).orElse(null))) {
                        return false;
                    }
                    return game.views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested()
                                    && isVampire().test(game, v)
                                    && !ref.isMinionAbstaining(v.id()));
                })
                .evaluate((game, av) -> av.subject().ifPresent(arishat -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (ref == null || targetId == null || !game.hasView(targetId)
                            || arishat.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    arishat.set(usedRefAttr, ref.id().toString());
                    StandardGameActions.payBlood(arishat, 1);
                    ref.cancelMinionVotesAndAbstain(targetId, "Arishat");
                }));
    }

    private static GameActionDefinitionBuilder annabelleToreadorBleedAction() {
        String actionId = "200103:toreador_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Annabelle Triabell: Give Toreador +1 Bleed This Turn (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View annabelle = action.actingMinion();
                            if (annabelle.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(annabelle, 1);
                                int cur = game.view().optionalInteger(ANNABELLE_TOREADOR_BLEED_TURN, 0);
                                game.view().set(ANNABELLE_TOREADOR_BLEED_TURN, cur + 1);
                                annabelle.set(Attributes.LOCKED, false);
                            }
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> actor != null && !actor.isUsedThisTurn(actionId)));
    }

/**
     * Builds the directed action of {@code Annazir} ({@code 200104}): burn a location or steal an
     * equipment (cannot be performed twice in the same turn per ANK 20220615; directed against the
     * Methuselah controlling the location or equipment per LSJ 20090324).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder annazirBurnLocationOrStealEquipment() {
        String actionId = "200104:burn_loc_or_steal_equip";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Annazir: Burn a Location or Steal an Equipment (D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(target -> {
                                    boolean isLoc = target.optionalCard().map(Card::isLocation).orElse(false);
                                    if (isLoc) {
                                        target.burn();
                                    } else {
                                        View annazir = action.actingMinion();
                                            target.attachedToId()
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(oldHost -> oldHost.detachView(target));
                                            target.set(Attributes.CONTROLLER, annazir.controllerId());
                                            annazir.attachView(target);
                                    }
                                    game.reconcile();
                                })))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an in-play location to burn or an equipment to steal")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findAnnazirTargets(av.game(), av.subject().map(View::id).orElse(null)))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && !findAnnazirTargets(game, subject.id()).isEmpty()));
    }

/**
     * Builds the equipment pool discount {@link CostModifier} of {@code Anne-Marie Bourgeois,
     * Inconnu Recruiter} ({@code 200105}): equipment cost Anne-Marie -1 pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier anneMarieEquipmentDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || ctx.payingMinion().isAnyContested()
                        || !"200105".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostModifier.CostDelta.ZERO;
                }
                return CryptCardHelpers.isEquipmentCard(ctx.card())
                        ? CostModifier.CostDelta.pool(-1)
                        : CostModifier.CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || source.isAnyContested() || ctx == null || ctx.card() == null
                        || ctx.payingMinion() == null || !source.id().equals(ctx.payingMinion().id())) {
                    return CostModifier.CostDelta.ZERO;
                }
                return CryptCardHelpers.isEquipmentCard(ctx.card())
                        ? CostModifier.CostDelta.pool(-1)
                        : CostModifier.CostDelta.ZERO;
            }
        };
    }

/**
     * Builds the master-phase trigger of {@code Anson} ({@code 200107}): if Anson is ready during
     * controller's master phase, controller gets +1 master phase action (2 instead of 1).
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition ansonExtraMasterActionTrigger() {
        return TriggerDefinitionBuilder.create("200107:master_action")
                .onPhaseBegin(Phase.MASTER)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(anson -> {
                    if (anson.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || anson.isContested()
                            || !anson.controllerId().equals(
                                    game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(anson.controllerId());
                    if (ctrl != null) {
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.optionalInteger(Attributes.MASTER_ACTIONS, 1) + 1);
                    }
                }))
                .build();
    }

private static TriggerDefinitionBuilder antaraGehennaBurnBloodTrigger() {
        return TriggerDefinitionBuilder.create("200108:gehenna_burn_blood")
                .name("Antara: Burn 1 Blood When Any Methuselah Plays Gehenna Card")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .ifPresent(antara -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            if (playedCard != null
                                    && playedCard.isGehenna()
                                    && "Event".equalsIgnoreCase(playedCard.get(Card.TYPE))) {
                                StandardGameActions.payBlood(antara, 1);
                            }
                        }));
    }

/**
     * Builds the Celerity cost penalty of {@code Antoinette DuChamp} ({@code 200112}): action
     * cards and strike cards requiring Celerity {@code [cel]} cost Antoinette 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier antoinetteCelExtraBlood() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                if (context == null || context.card() == null || context.payingMinion() == null
                        || context.payingMinion().isAnyContested()
                        || !"200112".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostModifier.CostDelta.ZERO;
                }
                return evaluateAntoinettePenalty(context);
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (source == null || source.isAnyContested() || context == null || context.card() == null
                        || context.payingMinion() == null || !source.id().equals(context.payingMinion().id())) {
                    return CostModifier.CostDelta.ZERO;
                }
                return evaluateAntoinettePenalty(context);
            }
        };
    }

    private static CostModifier.CostDelta evaluateAntoinettePenalty(CostModifier.CostContext context) {
        Card card = context.card();
        if (card.get(Disciplines.CELERITY) == null || card.get(Disciplines.CELERITY).isBlank()) {
            return CostModifier.CostDelta.ZERO;
        }
        String cardType = card.get(Card.TYPE);
        boolean isPrintedActionCard = cardType != null
                && !cardType.toLowerCase(java.util.Locale.ROOT).contains("political")
                && cardType.toLowerCase(java.util.Locale.ROOT).contains("action")
                && !cardType.toLowerCase(java.util.Locale.ROOT).contains("modifier");
        net.vekn.vtes.effects.definitions.GameActionDefinition activeDef = context.game() != null
                ? context.game().view().currentGameAction()
                        .filter(ga -> ga.provider()
                                .flatMap(View::optionalCard)
                                .map(c -> card.id().equals(c.id()))
                                .orElse(false))
                        .map(GameActionView::definition)
                        .orElse(null)
                : null;
        if (activeDef != null) {
            List<String> reqDiscs = activeDef.requiredDisciplines();
            boolean modeRequiresCel = reqDiscs.stream().anyMatch("cel"::equalsIgnoreCase);
            if (!reqDiscs.isEmpty() && !modeRequiresCel) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.actionType() == GameActionType.ACTION && isPrintedActionCard) {
                return CostModifier.CostDelta.blood(1);
            }
            if (context.actionType() == GameActionType.COMBAT
                    && activeDef.combatEffectDefinition().flatMap(CombatEffectDefinition::strikeDefinition).isPresent()) {
                return CostModifier.CostDelta.blood(1);
            }
            return CostModifier.CostDelta.ZERO;
        }
        boolean isActionCard = context.actionType() == GameActionType.ACTION && isPrintedActionCard;
        boolean isStrikeCard = context.actionType() == GameActionType.COMBAT
                && card.gameActions(context.game())
                        .filter(ga -> ga.requiredDisciplines().isEmpty()
                                || ga.requiredDisciplines().stream().anyMatch("cel"::equalsIgnoreCase))
                        .flatMap(ga -> ga.combatEffectDefinition().stream())
                        .anyMatch(ced -> ced.strikeDefinition().isPresent());
        return (isActionCard || isStrikeCard)
                ? CostModifier.CostDelta.blood(1)
                : CostModifier.CostDelta.ZERO;
    }

/**
     * Builds the first-round optional maneuver of {@code Antón de Concepción} ({@code 200114}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder antonRound1Maneuver() {
        String actionId = "200114:round1_maneuver";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Antón de Concepción: 1 Optional Maneuver (Round 1)")
                .combat(CombatEffectDefinition.builder("200114:maneuver_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.DETERMINE_RANGE)
                        .maneuverGrant(ManeuverGrant.builder("200114:maneuver")
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.DETERMINE_RANGE),
                        (game, subject) -> {
                            if (subject == null || subject.isContested() || subject.isUsedInCombat(actionId)) {
                                return false;
                            }
                            return game.view().currentCombat()
                                    .map(c -> c.round() == 1)
                                    .orElse(false);
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(a -> a.markUsedInCombat(actionId)));
    }

private static TriggerDefinitionBuilder antonioDelgadoPassedTrigger() {
        return TriggerDefinitionBuilder.create("200117:passed_referendum_unlock")
                .name("Antonio Delgado: Arm Discard-Phase Unlock After Calling Passing Referendum")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(antonio -> {
                            ReferendumView ref = CryptCardHelpers.resolveReferendum(game, context);
                            if (ref != null
                                    && context.referendumOutcome().orElse(null) == ReferendumOutcome.PASSED
                                    && ref.callingMinionId().filter(antonio.id()::equals).isPresent()) {
                                antonio.set(ANTONIO_DISCARD_UNLOCK_READY, true);
                            }
                        }));
    }

/**
     * Builds the discard-phase unlock ability of {@code Antonio Veradas} ({@code 200118}): during
     * your discard phase, burn 1 blood to unlock Antonio.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder antonioDiscardUnlock() {
        return GameActionDefinitionBuilder.create("200118:discard_unlock")
                .name("Antonio Veradas: Burn 1 Blood to Unlock During Discard Phase")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD
                        && game.view().currentWindow() == GameWindow.DISCARD_PHASE
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(antonio -> {
                    if (antonio.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(antonio, 1);
                        antonio.set(Attributes.LOCKED, false);
                    }
                }));
    }

/**
     * Builds the discard-phase unlock ability of {@code Antonio Delgado} ({@code 200117}): if
     * Antonio performed a political action whose referendum passed this turn, unlock during
     * controller's discard phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder antonioDiscardUnlock_Wave11A() {
        return GameActionDefinitionBuilder.create("200117:discard_unlock")
                .name("Antonio Delgado: Unlock During Discard Phase After Passed Political Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(ANTONIO_DISCARD_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD
                        && game.view().currentWindow() == GameWindow.DISCARD_PHASE
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(antonio -> {
                    antonio.set(ANTONIO_DISCARD_UNLOCK_READY, (String) null);
                    antonio.set(Attributes.LOCKED, false);
                }));
    }

/**
     * Builds the influence-phase mage search of {@code Antonio d'Erlette} ({@code 200116}):
     * while Antonio is ready, spend 4 transfers to search your library (shuffle afterward) and/or
     * hand for a Mage ally he could play and put it into play paying its normal cost.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder antonioSearchMageAlly() {
        return GameActionDefinitionBuilder.create("200116:search_mage_ally")
                .name("Antonio d'Erlette: Spend 4 Transfers to Put Mage Ally Into Play")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || game.view().currentWindow() != GameWindow.INFLUENCE_PHASE
                            || game.view().currentGameAction().isPresent()
                            || subject == null || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl.transfers() >= 4 && !playableMageAllies(game, ctrl, provider).isEmpty();
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Mage ally from your library or hand to put into play")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.HAND)
                        .candidates(av -> av.provider()
                                .map(p -> playableMageAllies(av.game(), av.game().view().player(av.controllerId()), p)
                                        .stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(antonio -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    ctrl.set(Attributes.TRANSFERS, ctrl.transfers() - 4);
                    CardView allyCard = game.getView(av.mandatoryId(Attributes.TARGET_CARD), CardView.class);
                    boolean fromLibrary = allyCard.region() == Region.LIBRARY;
                    Card card = allyCard.optionalCard().orElseThrow();
                    CardCostCalculator.EffectiveCost effCost = antonioEffectiveMageCost(game, ctrl, antonio, card);
                    if (effCost.poolCost() > 0) {
                        StandardGameActions.payPool(game, ctrl, effCost.poolCost());
                    }
                    if (effCost.bloodCost() > 0) {
                        StandardGameActions.payBlood(antonio, effCost.bloodCost());
                    }
                    int startingLife = Math.max(1, CardCostCalculator.parsePrintedCost(card, Card.LIFE));
                    int strength = parseOptionalCardInt(card, Card.STRENGTH, 0);
                    int bleed = parseOptionalCardInt(card, Card.BLEED, 0);
                    int stealth = parseOptionalCardInt(card, Card.STEALTH, 0);
                    int intercept = parseOptionalCardInt(card, Card.INTERCEPT, 0);
                    allyCard.set(Attributes.LIFE, startingLife);
                    allyCard.set(Attributes.STRENGTH, strength);
                    allyCard.set(Attributes.BLEED_AMOUNT, bleed);
                    if (stealth != 0) {
                        allyCard.set(Attributes.STEALTH, stealth);
                    }
                    if (intercept != 0) {
                        allyCard.set(Attributes.INTERCEPT, intercept);
                    }
                    allyCard.set(Attributes.CONTROLLER, ctrl.id());
                    allyCard.moveTo(Region.READY);
                    ctrl.reconcile();
                    if (fromLibrary) {
                        List<CardView> lib = new ArrayList<>(ctrl.library());
                        Collections.shuffle(lib);
                        for (int i = 0; i < lib.size(); i++) {
                            lib.get(i).set(Attributes.INDEX, i);
                        }
                    }
                    game.checkContest(allyCard);
                    game.reconcile();
                }));
    }

private static ActionModifier antonioWeaponEquipStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && action.actionKind() == ActionKind.EQUIP
                        && action.sourceCard().flatMap(View::optionalCard)
                                .or(() -> action.optionalCardId().map(game.cards()::byId))
                                .flatMap(Card::weaponDefinition)
                                .isPresent()
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the bleed-boost ability of {@code Anu Diptinatpa} ({@code 200119}): during any bleed
     * action (before resolution), Anu can burn 1 blood to give the acting minion +1 bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder anuBleedBoost() {
        String actionId = "200119:bleed_boost";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Anu Diptinatpa: Burn 1 Blood to Give Acting Minion +1 Bleed")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .filter(a -> a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                        || a.state() == ActionState.MODIFY_ACTION
                                        || a.state() == ActionState.SELECT_BLOCKERS
                                        || a.state() == ActionState.BLOCK_ATTEMPT
                                        || a.state() == ActionState.ACTION_BLOCKED
                                        || a.state() == ActionState.BLOCKS_DECLINED)
                                .filter(a -> !a.id().toString().equals(
                                        provider.optionalString("usedAction:" + actionId).orElse(null)))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(anu -> {
    ActionView action = game.view().mandatoryCurrentAction();
                            StandardGameActions.payBlood(anu, 1);
                            action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            anu.set("usedAction:" + actionId, action.id().toString());
                        }));
    }

/**
     * Builds the dynamic bleed effect of {@code Appolonius} ({@code 200126}): +1 bleed for each
     * titled vampire controlled by the target Methuselah.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect appoloniusBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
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
                        || action.actionKind() != ActionKind.BLEED
                        || !host.id().equals(action.actingMinionId())) {
                    return value;
                }
                UUID targetPlayerId = action.effectiveTargetPlayerId().orElse(null);
                if (targetPlayerId == null) {
                    return value;
                }
                int titledCount = (int) host.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> isVampire().test(host.game(), v))
                        .filter(v -> CardRequirements.hasAnyActualTitle().test(host.game(), v))
                        .count();
                if (titledCount <= 0) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + titledCount),
                        "+" + titledCount + " bleed from Appolonius");
            }
        };
    }

/**
     * Builds the {@code [MERGED]} enter-combat action for {@code Appolonius} ({@code 200126}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder appoloniusMergedRush() {
        return CryptCardHelpers.enterCombatAction(
                "200126", "Appolonius (Merged): Enter Combat with a Minion", 0, 0,
                (actor, cand) -> actor.optionalBoolean(Attributes.MERGED, false));
    }

/**
     * Builds the round &gt; 1 strike ability of {@code Arianne, The Conqueror} ({@code 200133}):
     * on any round after the first, strike to end combat and inflict 1 damage on the opposing
     * minion after combat ends (skipped if combat continues or another combat is queued).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder arianneCombatEndsStrike() {
        String actionId = "200133:strike_ce";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Arianne, The Conqueror: Strike to End Combat and Inflict 1 Post-Combat Damage")
                .combat(CombatEffectDefinition.builder("200133:strike_ce_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200133:strike_ce", StrikeKind.COMBAT_ENDS)
                                .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    UUID oppId = combat.opposingMinionId(striker.id());
                                    if (oppId != null) {
                                        combat.set(ARIANNE_POST_COMBAT_TARGET, oppId);
                                        combat.set(ARIANNE_STRIKE_ROUND, combat.round());
                                    }
                                })
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && game.view().currentCombat()
                                        .map(c -> c.round() > 1)
                                        .orElse(false)))
                .evaluate((game, av) -> {
                    // Strike resolution sets ARIANNE_POST_COMBAT_TARGET via StrikeResolver
                });
    }

private static TriggerDefinitionBuilder ariannePostCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("200133:post_combat_damage")
                .name("Arianne, The Conqueror: Inflict 1 Post-Combat Damage After Strike: Combat Ends")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(arianne -> {
                            if (CryptCardHelpers.opposingCombatant(game, arianne, context) == null
                                    || game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent()) {
                                return;
                            }
                            context.ariannePostCombatTarget()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(View::isInPlay)
                                    .ifPresent(target -> CryptCardHelpers.applyOneDamageToMinion(game, target));
                        }));
    }

private static TriggerDefinitionBuilder arminBrennerPassedPoolTrigger() {
        return TriggerDefinitionBuilder.create("200138:passed_referendum_gain_pool")
                .name("Armin Brenner: Controller Gains 1 Pool After Calling Passing Referendum")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(armin -> {
                            ReferendumView ref = CryptCardHelpers.resolveReferendum(game, context);
                            if (ref != null
                                    && context.referendumOutcome().orElse(null) == ReferendumOutcome.PASSED
                                    && ref.callingMinionId().filter(armin.id()::equals).isPresent()) {
                                armin.optionalId(Attributes.CONTROLLER)
                                        .map(game.view()::player)
                                        .filter(p -> !p.isOusted() && p.pool() > 0)
                                        .ifPresent(p -> p.set(Attributes.POOL, p.pool() + 1));
                            }
                        }));
    }

private static TriggerDefinitionBuilder arnulfBlockAttemptTrigger() {
        return TriggerDefinitionBuilder.create("200140:block_attempt_forbid_mods")
                .name("Arnulf Jormungandrsson: Forbid Acting Minion's dem/dom/nec/pre Modifiers")
                .onBlockAttempted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(arnulf -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action != null && context.blockerId().filter(arnulf.id()::equals).isPresent()) {
                                String banned = String.join(",",
                                        Disciplines.DEMENTATION,
                                        Disciplines.DOMINATE,
                                        Disciplines.NECROMANCY,
                                        Disciplines.PRESENCE);
                                String existing = action.optionalString(Attributes.FORBIDDEN_ACTION_DISCIPLINES).orElse("");
                                action.set(Attributes.FORBIDDEN_ACTION_DISCIPLINES,
                                        existing.isBlank() ? banned : existing + "," + banned);
                            }
                        }));
    }

private static ActionModifier arrietteNoOrunPenalty() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                boolean hasOrun = actingMinion.attachedViews().stream()
                        .anyMatch(att -> att.isInPlay()
                                && CARD_ORUN.equals(
                                        att.optionalString(Attributes.CARD_ID).orElse(null)));
                return hasOrun ? 0 : -1;
            }
        };
    }

/**
     * Builds the unlock-werewolf minion-phase ability of {@code Art Morgan} ({@code 200142}):
     * once per turn during your minion phase while Art is ready, unlock a werewolf you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder artMorganUnlockWerewolf() {
        String actionId = "200142:unlock_werewolf";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Art Morgan: Unlock a Werewolf You Control")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(art -> av.game().views()
                                .filter(v -> isLockedControlledWerewolf(art.controllerId(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.MINION).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> isLockedControlledWerewolf(provider.controllerId(), v)))
                .evaluate((game, av) -> av.provider().ifPresent(art -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(ww -> {
                            ww.set(Attributes.LOCKED, false);
                            art.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the cancel-combat-card ability of {@code Asguresh} ({@code 200145}): once per combat,
     * cancel a combat card played by the opposing minion as it is played, and its cost is not paid.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder asgureshCancelCombatCard() {
        String actionId = "200145:cancel_combat_card";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Asguresh: Cancel Opposing Combat Card")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)
                            || provider.isUsedInCombat(actionId)) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || !combat.isCombatant(provider.id())) {
                        return false;
                    }
                    UUID opposingId = combat.opposingMinionId(provider.id());
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    if (pending == null
                            || pending.definition().type() != GameActionType.COMBAT
                            || pending.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()) {
                        return false;
                    }
                    boolean byOpposing = pending.subject().map(s -> opposingId.equals(s.id())).orElse(false);
                    boolean isCombatCard = pending.provider()
                            .flatMap(View::optionalCard)
                            .map(c -> {
                                String t = c.get(Card.TYPE);
                                return t != null && t.contains("Combat");
                            })
                            .orElse(false);
                    return byOpposing && isCombatCard;
                })
                .evaluate((game, av) -> av.provider().ifPresent(asguresh -> {
                    asguresh.markUsedInCombat(actionId);
                    av.cancelParent();
                }));
    }

/**
     * Builds the innate combat effect of {@code Ash Harrison} ({@code 200146}): once each round,
     * if the range is long, Ash may strike for 1R aggravated damage.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder ashHarrisonLongAggravatedStrike() {
        String strikeId = "200146:1r_agg";
        String effectDefId = "200146:combat";
        StrikeDefinition base = StrikeDefinition.fixedDamage(
                strikeId, StrikeKind.SPECIAL, 1, DamageType.AGGRAVATED, EnumSet.of(CombatRange.LONG), false);
        StrikeDefinition oncePerRound = StrikeDefinition.builder(strikeId, StrikeKind.SPECIAL)
                .allowedRanges(CombatRange.LONG)
                .fixedDamage(1)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    striker.markUsedInCombatRound(strikeId);
                    striker.markUsedInCombatRound(effectDefId);
                    base.resolver().resolve(game, combat, striker, source, declared, opposing);
                })
                .build();
        return CombatEffectDefinition.builder(effectDefId)
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(oncePerRound)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    boolean matchesAsh = strikeId.equals(candidate.strikeDefinitionId())
                            || effectDefId.equals(candidate.strikeDefinitionId());
                    if (matchesAsh
                            && (striker.isUsedInCombatRound(strikeId) || striker.isUsedInCombatRound(effectDefId))) {
                        return Optional.of("Ash Harrison's 1R aggravated strike is usable only once each round");
                    }
                    return Optional.empty();
                });
    }

private static TriggerDefinitionBuilder assadBlockGainBloodTrigger() {
        return TriggerDefinitionBuilder.create("200147:block_gain_blood")
                .name("Assad Salhoum: Gain 1 Blood on Successful Block")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(assad -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action != null
                                    && context.blockerId().filter(assad.id()::equals).isPresent()) {
                                StandardGameActions.gainBloodCapped(assad, 1);
                            }
                        }));
    }

/**
     * Builds the undirected vampire-revival action of {@code Augustus Giovanni} ({@code 200149}):
     * if a controlled vampire has been burned since controller's last turn, move it from
     * controller's ash heap to the ready region (with 0 blood) as an action costing 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder augustusReviveAction() {
        String actionId = "200149:revive_vampire";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Augustus Giovanni: Move Recently Burned Vampire from Ash Heap to Ready (1 Pool)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .putsVampireInPlay()
                        .resolveAction((game, action) -> {
                            View aug = action.actingMinion();
                            UUID targetId = action.optionalId(AUGUSTUS_TARGET_VAMPIRE).orElse(null);
                            if (aug == null || targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(aug.controllerId());
                            if (ctrl == null || ctrl.pool() < 1) {
                                return;
                            }
                            View target = game.getView(targetId);
                            if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            target.set(Attributes.BLOOD, 0);
                            target.set(Attributes.LOCKED, false);
                            target.set(Attributes.CONTESTED, false);
                            target.set(Attributes.CONTESTED_TITLE, false);
                            target.set(Attributes.CONTROLLER, ctrl.id());
                            target.moveTo(Region.READY);
                            removeUuidFromCsv(ctrl, AUGUSTUS_BURNED_VAMPIRES, targetId);
                            game.checkContest(target);
                            game.checkTitleContest(target);
                            game.reconcile();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(AUGUSTUS_TARGET_VAMPIRE)
                        .description("Choose a burned vampire from ash heap to return to play")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject()
                                .map(s -> findAugustusRevivableVampires(av.game(), s.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayPool(1),
                        (game, subject) -> subject != null
                                && !subject.isUsedThisTurn(actionId)
                                && !findAugustusRevivableVampires(game, subject.controllerId()).isEmpty()));
    }

/**
     * Builds the innate 1R strike of {@code Aurora Van Brande, Paladin} ({@code 200150}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder auroraRangedStrike() {
        return CombatEffectDefinition.builder("200150:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.fixedDamage(
                        "200150:strike",
                        StrikeKind.SPECIAL,
                        1,
                        DamageType.NORMAL,
                        EnumSet.of(CombatRange.CLOSE, CombatRange.LONG),
                        false,
                        false));
    }

/**
     * Builds the directed control-stealing action of {@code Ayelea, The Manipulator}
     * ({@code 200152}): give controller control of a {@code Tremere antitribu} until the end of
     * controller's next turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ayeleaStealTremereAntiAction() {
        String actionId = "200152:steal_tremere_anti";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ayelea: Take Control of a Tremere antitribu Until End of Next Turn")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View ayelea = action.actingMinion();
                            View target = action.targetMinion().orElse(null);
                            if (ayelea == null || target == null || !target.isInPlay() || target.isContested()) {
                                return;
                            }
                            UUID newCtrl = ayelea.controllerId();
                            UUID oldCtrl = target.controllerId();
                            if (newCtrl == null || newCtrl.equals(oldCtrl)) {
                                return;
                            }
                            if (target.optionalId(AYELEA_ORIGINAL_CONTROLLER).isEmpty()) {
                                target.set(AYELEA_ORIGINAL_CONTROLLER, oldCtrl);
                            }
                            target.set(
                                    net.vekn.vtes.effects.standard.PoliticalReferendumActions.AYELEA_STEALING_CONTROLLER,
                                    newCtrl);
                            target.set(AYELEA_RETURN_TURNS, 2);
                            target.set(Attributes.CONTROLLER, newCtrl);
                            game.checkContest(target);
                            game.checkTitleContest(target);
                            game.reconcile();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.subject()
                                .map(s -> findStealableTremereAntitribu(av.game(), s.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isUsedThisTurn(actionId)
                                && !findStealableTremereAntitribu(game, subject.controllerId()).isEmpty()));
    }

/**
     * Builds the discard-phase blood transfer ability of {@code Ayo Igoli} ({@code 200153}): use a
     * discard phase action to move 2 blood from Ayo to a Laibon in controller's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ayoDiscardMoveBlood() {
        String actionId = "200153:discard_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ayo Igoli: Discard Phase Action Move 2 Blood to Uncontrolled Laibon")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider()
                                .map(a -> findUncontrolledLaibon(av.game(), a.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && subject instanceof PlayerView p
                        && p.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && game.view().currentWindow() == GameWindow.DISCARD_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, p)
                        && p.optionalInteger(Attributes.DISCARD_ACTIONS, 0) >= 1
                        && !findUncontrolledLaibon(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(ayo -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            PlayerView ctrl = game.view().player(ayo.controllerId());
                            if (ctrl == null || ayo.optionalInteger(Attributes.BLOOD, 0) < 2) {
                                return;
                            }
                            StandardGameActions.payBlood(ayo, 2);
                            target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 2);
                            ctrl.set(Attributes.DISCARD_ACTIONS,
                                    Math.max(0, ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0) - 1));
                        })));
    }

private static ReferendumModifier ayoIgoliControllerTitledVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id()) || minion.controllerId() == null) {
                    return 0;
                }
                UUID ctrlId = minion.controllerId();
                return (int) game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> CardRequirements.isVampire().test(game, v))
                        .filter(v -> CardRequirements.hasAnyActualTitle().test(game, v))
                        .count();
            }
        };
    }

/**
     * Builds the discard-phase blood-gain ability of {@code Ayse Dhanial} ({@code 201637}): while
     * Ayse is ready, spend 1 discard phase action to add 1 blood to Ayse.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ayseDiscardForBlood() {
        return GameActionDefinitionBuilder.create("201637:discard_blood")
                .name("Ayse Dhanial: Spend Discard Phase Action to Gain 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && game.view().currentWindow() == GameWindow.DISCARD_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && game.view().player(subject.id()).optionalInteger(Attributes.DISCARD_ACTIONS, 0) >= 1)
                .evaluate((game, av) -> av.provider().ifPresent(ayse -> {
                    PlayerView ctrl = game.view().player(ayse.controllerId());
                    int remaining = ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0);
                    if (remaining >= 1) {
                        ctrl.set(Attributes.DISCARD_ACTIONS, remaining - 1);
                        StandardGameActions.gainBloodCapped(ayse, 1);
                    }
                }));
    }

/**
     * Cost modifier for {@code Azaneal} ({@code 200154}): actions to put vampires in play cost
     * Azaneal 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier azanealPutVampireDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null
                        || ctx.payingMinion().isAnyContested()
                        || !"200154".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostModifier.CostDelta.ZERO;
                }
                return evaluateAzanealDiscount(ctx);
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || source.isAnyContested() || ctx == null || ctx.game() == null
                        || ctx.card() == null || ctx.payingMinion() == null
                        || !source.id().equals(ctx.payingMinion().id())) {
                    return CostModifier.CostDelta.ZERO;
                }
                return evaluateAzanealDiscount(ctx);
            }
        };
    }

    private static CostModifier.CostDelta evaluateAzanealDiscount(CostModifier.CostContext ctx) {
        boolean putsVamp = ctx.card().gameActions(ctx.game()).anyMatch(ga ->
                ctx.game().actionDefinitions().findById(ga.id())
                        .map(ActionDefinition::putsVampireInPlay)
                        .orElse(false));
        if (!putsVamp) {
            return CostModifier.CostDelta.ZERO;
        }
        if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
            return CostModifier.CostDelta.blood(-1);
        }
        if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
            return CostModifier.CostDelta.pool(-1);
        }
        return CostModifier.CostDelta.ZERO;
    }

private static ReferendumModifier azizStatusCounterVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())) {
                    return 0;
                }
                return minion.optionalInteger(AZIZ_STATUS_COUNTERS, 0);
            }
        };
    }

private static TriggerDefinitionBuilder azraelHuntBloodRedirectTrigger() {
        return TriggerDefinitionBuilder.create("200156:hunt_blood_redirect_ready")
                .name("Azrael: Arm Hunt Blood Redirect")
                .onHuntBloodGained()
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(azrael -> {
                            if (context.huntBloodGained() > 0) {
                                azrael.set(Attributes.AZRAEL_HUNT_REDIRECT_READY, true);
                            }
                        }));
    }

/**
     * Builds the post-hunt blood-redirect ability of {@code Azrael} ({@code 200156}): after Azrael
     * hunts, move 1 of the blood he gained to another vampire you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder azraelHuntRedirect() {
        return GameActionDefinitionBuilder.create("200156:hunt_redirect")
                .name("Azrael: Move 1 Hunt Blood to Another Controlled Vampire")
                .use()
                .postActionUse()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.provider().map(az -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> !v.id().equals(az.id()))
                                .filter(v -> az.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.AZRAEL_HUNT_REDIRECT_READY, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && game.view().currentWindow() == GameWindow.POST_ACTION
                        && game.view().currentGameAction().isEmpty()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.POST_ACTION
                                        && a.impulsePlayerId().map(subject.id()::equals).orElse(false))
                                .isPresent()
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isVampire().test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(az -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            az.set(Attributes.AZRAEL_HUNT_REDIRECT_READY, (String) null);
                            StandardGameActions.payBlood(az, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                        })));
    }

/**
     * Builds the innate press-to-end restriction of {@code Azrael} ({@code 200156}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder azraelNoPressToEnd() {
        return CombatEffectDefinition.builder("200156:no_end_press")
                .duration(CombatEffectDuration.COMBAT)
                .pressToEndForbidden(true);
    }

private static ActionModifier azucenaLasombraCapacityIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id())
                        || actor == null
                        || !CardRequirements.isVampire().test(game, actor)
                        || !CardRequirements.hasClan("Lasombra").test(game, actor)) {
                    return 0;
                }
                int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                int blockerCap = blocker.integerValue(Attributes.CAPACITY, 0).value();
                if (actorCap < blockerCap) {
                    return 1;
                }
                return actorCap > blockerCap ? -1 : 0;
            }
        };
    }

private static ActionModifier bleedVsEdgeHolder(int delta) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.id().equals(actingMinion.id())
                        && game.view().optionalId(Attributes.EDGE_HOLDER)
                                .map(targetPlayer.id()::equals)
                                .orElse(false)
                        ? delta
                        : 0;
            }
        };
    }

private static CombatModifier bloodSorceryStealBloodBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int stealBloodStrikeBonus(
                    Game game, View source, View striker, View strikeSource, String strikeId) {
                if (!source.id().equals(striker.id())) {
                    return 0;
                }
                Card card = CryptCardHelpers.resolveStrikeCard(game, strikeSource, strikeId);
                return card != null && card.get(Disciplines.BLOOD_SORCERY) != null
                        && !card.get(Disciplines.BLOOD_SORCERY).isBlank()
                        ? delta
                        : 0;
            }
        };
    }

private static boolean canAntonioPlayMageAlly(Game game, PlayerView ctrl, View antonio, Card card) {
        // Check full minion playability requirements (clan, infernal, sect, etc.)
        boolean assignable = card.gameActions(game)
                .filter(def -> def.type() == GameActionType.ACTION)
                .anyMatch(def -> def.isAssignable(game, antonio));
        if (!assignable) {
            return false;
        }
        CardCostCalculator.EffectiveCost effCost = antonioEffectiveMageCost(game, ctrl, antonio, card);
        return ctrl.pool() >= effCost.poolCost()
                && antonio.optionalInteger(Attributes.BLOOD, 0) >= effCost.bloodCost();
    }

    private static CardCostCalculator.EffectiveCost antonioEffectiveMageCost(
            Game game, PlayerView ctrl, View antonio, Card card) {
        int printedBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int printedPool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        // [LSJ 20090920-2] [RTR 20070707]: Passive cost reductions (e.g. Powerbase: Tshwane) apply,
        // while action-only reducers (e.g. Charisma, which checks GameActionType.ACTION) do not because
        // Antonio's ability is not a recruit action.
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                game, card, null, GameActionType.USE, antonio, ctrl, null, printedBlood, printedPool, 0, 0);
        return CardCostCalculator.effectiveCost(ctx);
    }

    private static int parseOptionalCardInt(Card card, String attr, int fallback) {
        if (card == null) {
            return fallback;
        }
        String raw = card.get(attr);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

private static ActionModifier cannotBeBlockedByClans(String... clans) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, candidateBlocker)
                        && CardRequirements.hasAnyClan(clans).test(game, candidateBlocker);
            }
        };
    }

private static ActionModifier cannotEmployRetainers(String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String actionDefinitionId) {
                if (actingMinion == null || !source.id().equals(actingMinion.id()) || actionDefinitionId == null) {
                    return Optional.empty();
                }
                boolean isEmploy = game.actionDefinitions().findById(actionDefinitionId)
                        .map(def -> def.actionKind() == ActionKind.EMPLOY)
                        .orElse(false);
                if (isEmploy) {
                    return Optional.of(message);
                }
                boolean isRetainerCard = game.gameActionDefinitions().findById(actionDefinitionId)
                        .flatMap(def -> def.cardId())
                        .map(game.cards()::byId)
                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false);
                if (isRetainerCard) {
                    return Optional.of(message);
                }
                return Optional.empty();
            }

            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id())
                        && ActionModifier.isEmployRetainerAction(game, action)
                        ? Optional.of(message)
                        : Optional.empty();
            }
        };
    }

/**
     * Builds a {@link CostModifier} reducing the blood cost of cards requiring {@code disciplineCode}
     * by 1 for vampires of {@code targetClan} controlled by the same Methuselah while {@code cardId}
     * is ready (e.g. {@code Angelique}).
     *
     * @param cardId         aura vampire KRCG card ID
     * @param targetClan     discounted clan controlled by the same Methuselah
     * @param disciplineCode 3-letter discipline code
     * @return configured {@link CostModifier}
     */
    private static CostModifier clanAuraDisciplineCostMinusOne(
            String cardId, String targetClan, String disciplineCode) {
        String discName = DisciplineHelper.toDiscipline(disciplineCode);
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                    return CostModifier.CostDelta.ZERO;
                }
                if (ctx.card().get(discName) == null || !hasClan(targetClan).test(ctx.game(), ctx.payingMinion())) {
                    return CostModifier.CostDelta.ZERO;
                }
                UUID ctrlId = ctx.payingMinion().optionalId(Attributes.CONTROLLER).orElse(null);
                if (ctrlId == null) {
                    return CostModifier.CostDelta.ZERO;
                }
                boolean auraReady = ctx.game().views().anyMatch(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                return auraReady ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || source.isAnyContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                    return CostModifier.CostDelta.ZERO;
                }
                if (ctx.card().get(discName) == null || !hasClan(targetClan).test(ctx.game(), ctx.payingMinion())) {
                    return CostModifier.CostDelta.ZERO;
                }
                UUID ctrlId = ctx.payingMinion().optionalId(Attributes.CONTROLLER).orElse(null);
                if (ctrlId == null || !ctrlId.equals(source.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return CostModifier.CostDelta.ZERO;
                }
                return CostModifier.CostDelta.blood(-1);
            }
        };
    }

private static ActionModifier directedTargetExtraPoolCheck(String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!action.isDirected()
                        || Objects.equals(actingMinion.controllerId(), source.controllerId())
                        || action.targetMinion().filter(t -> t.id().equals(source.id())).isEmpty()) {
                    return Optional.empty();
                }
                PlayerView actingCtrl = actingMinion.controllerId() != null
                        ? game.view().player(actingMinion.controllerId())
                        : null;
                int basePoolCost = action.sourceCard().flatMap(View::optionalCard)
                        .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST))
                        .orElse(0);
                return actingCtrl == null || actingCtrl.pool() < basePoolCost + 1
                        ? Optional.of(message)
                        : Optional.empty();
            }
        };
    }

private static TriggerDefinitionBuilder directedTargetExtraPoolCostTrigger(String cardId, String cardName) {
        return TriggerDefinitionBuilder.create(cardId + ":directed_target_extra_pool")
                .name(cardName + ": Directed Actions Cost Acting Methuselah +1 Pool")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(target -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null || !action.isDirected()
                                    || Objects.equals(action.actingMinion().controllerId(), target.controllerId())
                                    || action.targetMinion().filter(t -> t.id().equals(target.id())).isEmpty()) {
                                return;
                            }
                            PlayerView actorCtrl = game.view().player(action.actingMinion().controllerId());
                            if (actorCtrl.pool() >= 1) {
                                StandardGameActions.payPool(game, actorCtrl, 1);
                            }
                        }));
    }

private static void drawTopLibraryCard(PlayerView player) {
        player.reconcile();
        if (player.library().isEmpty()) {
            return;
        }
        CardView top = player.library().stream()
                .min(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                .orElse(player.library().getFirst());
        int nextHandIdx = player.hand().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, -1))
                .max()
                .orElse(-1) + 1;
        top.moveTo(Region.HAND);
        top.set(Attributes.INDEX, nextHandIdx);
        player.reconcile();
    }

private static List<UUID> findAnnazirTargets(Game game, UUID annazirId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalCard().map(c -> {
                    if (c.isLocation()) {
                        return true;
                    }
                    if ("Equipment".equalsIgnoreCase(c.get(Card.TYPE))) {
                        UUID hostId = v.attachedToId().orElse(null);
                        return hostId != null && !hostId.equals(annazirId);
                    }
                    return false;
                }).orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findAugustusRevivableVampires(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> recorded = CryptCardHelpers.parseUuidCsv(ctrl.optionalString(AUGUSTUS_BURNED_VAMPIRES).orElse(""));
        List<UUID> out = new ArrayList<>();
        for (UUID id : recorded) {
            if (!game.hasView(id)) {
                continue;
            }
            View v = game.getView(id);
            if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                    && ctrlId.equals(v.optionalId(Attributes.OWNER).orElse(null))
                    && v.optionalCard().map(Card::isVampire).orElse(false)) {
                out.add(id);
            }
        }
        return out;
    }

private static List<UUID> findInPlayLocations(Game game) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findMasterCardsInHand(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

private static List<UUID> findOtherLockedReadyLasombra(Game game, UUID moncadaId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(moncadaId))
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Lasombra").test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherLockedReadyVampires(Game game, UUID angelaId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(angelaId))
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findPredPreySmallVampires(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        UUID predId = ctrl.predator() != null ? ctrl.predator().id() : null;
        UUID preyId = ctrl.prey() != null ? ctrl.prey().id() : null;
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < 4)
                .filter(v -> {
                    UUID ownerCtrl = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    return ownerCtrl != null && !ownerCtrl.equals(ctrlId)
                            && (ownerCtrl.equals(predId) || ownerCtrl.equals(preyId));
                })
                .map(View::id)
                .toList();
    }

private static List<UUID> findReadyCap8PlusVampires(Game game, UUID actorId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(actorId))
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() >= 8)
                .map(View::id)
                .toList();
    }

private static List<UUID> findStealableTremereAntitribu(Game game, UUID ctrlId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Tremere antitribu").test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findUncontrolledLaibon(Game game, UUID playerId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        || playerId.equals(v.ownerId()))
                .filter(v -> v.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.LAIBON)
                .map(View::id)
                .toList();
    }

private static boolean isLockedControlledWerewolf(UUID controllerId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && v.optionalBoolean(Attributes.LOCKED, false)
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && CryptCardHelpers.isWerewolf(v);
    }

private static ActionModifier mergedFlatStealth(int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && actingMinion.optionalBoolean(Attributes.MERGED, false)
                        ? delta
                        : 0;
            }
        };
    }

/**
     * Builds the discard-phase Lasombra-unlocking ability of {@code Ambrosio Luis Monçada,
     * Plenipotentiary} ({@code 200070}): if ready during controller's discard phase, unlock
     * another ready Lasombra.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder moncadaDiscardUnlockLasombra() {
        String actionId = "200070:discard_unlock_lasombra";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ambrosio Luis Monçada: Unlock Another Ready Lasombra During Discard Phase")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(m -> findOtherLockedReadyLasombra(av.game(), m.id()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD
                        && game.view().currentWindow() == GameWindow.DISCARD_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && !findOtherLockedReadyLasombra(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(moncada -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            target.set(Attributes.LOCKED, false);
                            moncada.markUsedThisTurn(actionId);
                        })));
    }

private static List<CardView> playableMageAllies(Game game, PlayerView ctrl, View antonio) {
        List<CardView> pool = new ArrayList<>();
        pool.addAll(ctrl.hand());
        pool.addAll(ctrl.library());
        return pool.stream()
                .filter(cv -> cv.optionalCard()
                        .map(card -> card.isAlly() && card.hasSubtype("Mage")
                                && canAntonioPlayMageAlly(game, ctrl, antonio, card))
                        .orElse(false))
                .toList();
    }

private static void removeUuidFromCsv(View target, String attribute, UUID id) {
        if (target == null || id == null) {
            return;
        }
        List<UUID> remaining = CryptCardHelpers.parseUuidCsv(target.optionalString(attribute).orElse("")).stream()
                .filter(u -> !u.equals(id))
                .toList();
        target.set(attribute, remaining.isEmpty()
                ? null
                : String.join(",", remaining.stream().map(UUID::toString).toList()));
    }

private static ActionModifier selfBlockAttemptBloodCostVsOlder(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value()
                                > blocker.integerValue(Attributes.CAPACITY, 0).value()
                        ? cost
                        : 0;
            }
        };
    }

/**
     * Builds the burn-hunting-vampire action of {@code The Ankou} ({@code 200101}): if any
     * vampire successfully hunts while The Ankou is ready and unlocked, The Ankou can burn that
     * vampire as a Ⓓ action that turn (even on another Methuselah's turn).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder theAnkouBurnHunterAction() {
        String actionId = "200101:burn_hunter";
        return GameActionDefinitionBuilder.create(actionId)
                .name("The Ankou: Burn a Vampire That Hunted This Turn")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            target.burn(Region.ASH_HEAP);
                            game.reconcile();
                        })))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)))
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.subject().map(ankou -> ankouEligibleTargets(av.game(), ankou))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isReadyAndUnlocked(),
                        (game, ankou) -> ankou != null
                                && !ankou.isUsedThisTurn(actionId)
                                && !ankouEligibleTargets(game, ankou).isEmpty()));
    }

/**
     * Builds the special bleed action of {@code The Arcadian} ({@code 200127}): bleed with
     * +1 bleed as a +1 stealth Ⓓ action that costs 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder theArcadianBleedAction() {
        String actionId = "200127:special_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("The Arcadian: Bleed with +1 Bleed and +1 Stealth (1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .actionKind(ActionKind.BLEED)
                        .baseStealth(1)
                        .baseBleed(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(actor, 1);
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> actor != null && !actor.isUsedThisTurn(actionId)));
    }
}
