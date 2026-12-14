package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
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
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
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
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainLimitedAdditionalStrike;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.allyOrRetainerDiscount;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.hasMatchingHandCard;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.intDeltaEffect;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.mariannaGiovanniPoolBurnTrigger;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.matchingHandCardArgument;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsMasToMe, 39 cards).
 */
public final class CryptCardsMasToMe {

    private CryptCardsMasToMe() {
    }

    /**
     * Registers part 1 of CryptCardsMasToMe (20 cards).
     *
     * @param cards destination card map
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200949")
                        .name("Masdela (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pre POT"));

        add(cards, CardBuilder.create("200950")
                        .name("Masika (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("AUS CEL PRE")
                        .bleed(2)
                        .providedGameAction(masikaDiscardUnlock()));

        add(cards, CardBuilder.create("200951")
                        .name("Masika (G1 ADV)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("AUS CEL PRE")
                        .advanced()
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(Title.PRINCE, "Prince of Lisbon (Merged)"))
                        .attributeEffect(CryptCardHelpers.mergedCityEffect("Lisbon", "Prince of Lisbon (Merged)"))
                        .providedGameAction(masikaDiscardForIntercept()));
    }

    /**
     * Registers part 2 of CryptCardsMasToMe (36 cards).
     *
     * @param cards destination card map
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200952")
                        .name("Masika St. John (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("THA"));

        add(cards, CardBuilder.create("200953")
                        .name("Maskini (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("abo ANI POT PRE SER")
                        .trigger(maskiniFailedBlockTrackTrigger())
                        .trigger(maskiniEndOfActionBurnTrigger()));

        add(cards, CardBuilder.create("201630")
                        .name("Mason Ha (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom THA"));

        add(cards, CardBuilder.create("200954")
                        .name("Massassi (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obf AUS CEL POT QUI")
                        .gameAction(massassiEnterCombatAction()));

        add(cards, CardBuilder.create("201602")
                        .name("Massimiliano (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Belo Horizonte")
                        .disciplines("pro ANI FOR")
                        .strength(2));

        add(cards, CardBuilder.create("201558")
                        .name("Massimo Falconi (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pre"));

        add(cards, CardBuilder.create("200955")
                        .name("Mata Hari (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus for qui CHI OBF")
                        .redList()
                        .playAsAnyClanAndSect());

        add(cards, CardBuilder.create("200956")
                        .name("Matasuntha (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI AUS CEL FOR PRO")
                        .strength(3)
                        .trigger(matasunthaPoolTrigger())
                        .providedGameAction(matasunthaGainPool()));

        add(cards, CardBuilder.create("200957")
                        .name("Matata (G3)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .disciplines("aus cel obf ABO ANI FOR")
                        .strength(2)
                        .combatEffect(matataOptionalPress()));

        add(cards, CardBuilder.create("201631")
                        .name("Mateo Garc\u00eda (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200958")
                        .name("Mateusz Gryzbowsky (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI OBF POT")
                        .strength(3)
                        .combatModifier(longRangeStrikeDamageDelta(-1)));

        add(cards, CardBuilder.create("200959")
                        .name("Mateusz Kazimirski, Biker of Blood (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("qui CEL")
                        .gameAction(mateuszBecomeBlackHand()));

        add(cards, CardBuilder.create("200960")
                        .name("Matteus, Flesh Sculptor (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("AUS CEL PRE VIC")
                        .actionModifier(matteusActionInterceptBonus())
                        .costModifier(matteusArchbishopCardinalActionSurcharge())
                        .gameAction(matteusBurnBloodForIntercept()));

        add(cards, CardBuilder.create("200961")
                        .name("Matthew (G6)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel AUS FOR OBE")
                        .scarce()
                        .providedGameAction(matthewActivateMasterDiscount())
                        .costModifier(matthewMasterCostModifier()));

        add(cards, CardBuilder.create("200962")
                        .name("Matthew Romans (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot AUS OBF OBT")
                        .providedGameAction(matthewRomansUnlockLockPreyVamp()));

        add(cards, CardBuilder.create("200963")
                        .name("Matthias (G2)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec AUS FOR OBE")
                        .scarce()
                        .intercept(1)
                        .actionModifier(CryptCardHelpers.defensiveClanBleedAura(-1, "Baali", "Ministry")));

        add(cards, CardBuilder.create("200964")
                        .name("Maureen, Dark Priestess (G4)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("dom obf DAI PRE")
                        .infernal()
                        .trigger(maureenActionResolvedTrigger())
                        .providedGameAction(maureenGainPool()));

        add(cards, CardBuilder.create("200965")
                        .name("Max Lowell (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf"));

        add(cards, CardBuilder.create("200966")
                        .name("Maxwell (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("CEL FOR POT PRE PRO")
                        .providedGameAction(maxwellPreStealth())
                        .gameAction(maxwellBecomePrinceOfChicago()));

        add(cards, CardBuilder.create("200967")
                        .name("Mazz (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("201559")
                        .name("Meaghan (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf"));

        add(cards, CardBuilder.create("200968")
                        .name("The Medic (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("dem for OBF POT")
                        .providedGameAction(theMedicBurnEdgeForBlood()));

        add(cards, CardBuilder.create("201809")
                        .name("Mel, a Guerreira Vibrante (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Campina Grande")
                        .disciplines("CEL DOM POT PRE")
                        .actionModifier(cannotBlockCityTitleVampires()));

        add(cards, CardBuilder.create("201603")
                        .name("Melech (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pro OBF"));

        add(cards, CardBuilder.create("200969")
                        .name("Melek (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pre OBF QUI")
                        .bloodCursed()
                        .combatEffect(melekDodgeCombatEffect()));

        add(cards, CardBuilder.create("200970")
                        .name("Melinda Galbraith (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("obt AUS CEL DOM POT PRE"));

        add(cards, CardBuilder.create("200971")
                        .name("Melinda Galbraith (G4 ADV)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obt AUS CEL DOM POT PRE")
                        .advanced()
                        .providedGameAction(melindaAdvUnlockLockSabbat())
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.REGENT, "Melinda Galbraith (ADV) [MERGED: Regent]"))
                        .attributeEffect(intDeltaEffect(
                                Attributes.BLEED_AMOUNT,
                                2,
                                "Melinda Galbraith (ADV) [MERGED: +2 bleed]",
                                host -> host.isInPlay()
                                        && !host.isAnyContested()
                                        && host.optionalBoolean(Attributes.MERGED, false))));

        add(cards, CardBuilder.create("200972")
                        .name("Melisande (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("tha AUS CEL DOM PRE")
                        .gameAction(melisandeRound1AdditionalStrike()));

        add(cards, CardBuilder.create("200973")
                        .name("Melissa Barton (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel dom for pre")
                        .trigger(melissaBartonEdgeBurnTrigger())
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "melissaEdgeBurnBlood", "Gains 1 blood whenever any Methuselah burns The Edge for a vote")));

        add(cards, CardBuilder.create("200974")
                        .name("M\u00e9lusine d'Anjou (G5)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("London")
                        .disciplines("dem AUS CEL PRE")
                        .gameAction(melusineReduceIntercept()));

        add(cards, CardBuilder.create("200975")
                        .name("Menele (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom CEL POT PRE THA")
                        .bleed(2)
                        .providedGameAction(meneleUnlockMoveBloodToUncontrolled()));

        add(cards, CardBuilder.create("200976")
                        .name("Menele (G3 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom CEL POT PRE THA")
                        .advanced()
                        .costModifier(meneleHelenaBloodDiscount())
                        .combatEffect(meneleMergedStealStrike()));

        add(cards, CardBuilder.create("200977")
                        .name("Meno Ngari (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("abo"));

        add(cards, CardBuilder.create("200978")
                        .name("Mercy, Knight Inquisitor (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom pre AUS"));

        add(cards, CardBuilder.create("200979")
                        .name("Merrill Molitor (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom THA")
                        .gameAction(merrillArmTreatAggAsNormal())
                        .combatModifier(oncePerCombatTreatAggravatedAsNormal(1))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "merrillTreatAggAsNormal", "Once each combat, may treat 1 aggravated damage as normal")));

        add(cards, CardBuilder.create("200980")
                        .name("Meshenka (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ANI AUS VIC")
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("200980", "vic", false)));
    }

/** Serialized boolean marker on {@code Masika} tracking once-per-discard-phase unlock usage. */
    private static final String MASIKA_UNLOCKED_THIS_DISCARD =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("masikaUnlockedThisDiscard");

/** Action attribute storing extra intercept gained by {@code Matteus} ({@code 200960}) for the current action. */
    private static final String MATTEUS_INTERCEPT_BONUS = "matteusInterceptBonus";

private static ActionModifier cannotBlockCityTitleVampires() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (!source.id().equals(candidateBlocker.id()) || actor == null
                        || !CardRequirements.isVampire().test(game, actor)
                        || actor.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
                    return false;
                }
                Title title = actor.enumValue(Attributes.TITLE, Title.class, null).value();
                return title == Title.PRINCE || title == Title.ARCHBISHOP || title == Title.BARON;
            }
        };
    }

private static List<UUID> findYoungerUncontrolledVampires(Game game, View ref) {
        UUID ctrlId = ref.controllerId();
        int cap = ref.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        || ctrlId.equals(v.optionalId(Attributes.OWNER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .map(View::id)
                .toList();
    }

private static boolean isReadyControlledAnarch(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v)
                && hasSect(Sect.ANARCH).test(game, v);
    }

private static CombatModifier longRangeStrikeDamageDelta(int delta) {
        return new CombatModifier() {
            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id())
                        && combat != null
                        && combat.range() == CombatRange.LONG
                        ? delta
                        : 0;
            }

            @Override
            public int effectStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
                return source.id().equals(striker.id())
                        && combat != null
                        && combat.range() == CombatRange.LONG
                        ? delta
                        : 0;
            }
        };
    }

/**
     * Builds the intercept ability of {@code Masika} ({@code 200951}): once each action, discard
     * a political action card from hand to give a controlled minion +1 intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder masikaDiscardForIntercept() {
        String actionId = "200951:discard_intercept";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Masika: Discard Political Action Card for +1 Intercept")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider().map(masika -> av.game().view()
                                .player(masika.controllerId()).hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> card.get(Card.TYPE) != null
                                                && card.get(Card.TYPE).contains("Political Action"))
                                        .orElse(false))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.BLOCK_ATTEMPT
                            || action.stealth() <= action.intercept()
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                            || action.id().toString().equals(
                                    provider.optionalString("usedAction:" + actionId).orElse(null))) {
                        return false;
                    }
                    View blocker = action.blockingMinion().orElse(null);
                    if (blocker == null
                            || !subject.id().equals(blocker.controllerId())
                            || !canGainIntercept().test(game, blocker)) {
                        return false;
                    }
                    return game.view().player(subject.id()).hand().stream()
                            .anyMatch(c -> c.optionalCard()
                                    .map(card -> card.get(Card.TYPE) != null
                                            && card.get(Card.TYPE).contains("Political Action"))
                                    .orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(masika -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (cardId == null || !game.hasView(cardId)) {
                        return;
                    }
                    View card = game.getView(cardId);
                    PlayerView ctrl = game.view().player(masika.controllerId());
                    boolean validPolitical = ctrl != null
                            && card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && ctrl.id().equals(card.controllerId())
                            && card.optionalCard()
                                    .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains("Political Action"))
                                    .orElse(false);
                    if (!validPolitical) {
                        return;
                    }
                    ctrl.discardCard(cardId);
                    if (ctrl.hand().size() < ctrl.effectiveHandSize() && !ctrl.library().isEmpty()) {
                        game.queue().push(Events.drawToHandsize(ctrl.id()));
                    }
                    ActionView action = game.view().mandatoryCurrentAction();
                    action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    masika.set("usedAction:" + actionId, action.id().toString());
                }));
    }

/**
     * Builds the discard-phase unlock ability of {@code Masika} ({@code 200950}): during any
     * Methuselah's discard phase, Masika may unlock (usable even while in torpor per LSJ 20011022).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder masikaDiscardUnlock() {
        return GameActionDefinitionBuilder.create("200950:discard_unlock")
                .name("Masika: Unlock During Discard Phase")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && !provider.optionalBoolean(MASIKA_UNLOCKED_THIS_DISCARD, false)
                        && game.view().phase() == Phase.DISCARD
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(masika -> {
                    masika.set(Attributes.LOCKED, false);
                    masika.set(MASIKA_UNLOCKED_THIS_DISCARD, true);
                }));
    }

    private static TriggerDefinitionBuilder maskiniFailedBlockTrackTrigger() {
        return TriggerDefinitionBuilder.create("200953:track_failed_block")
                .name("Maskini: Track Failed Block Attempt")
                .onBlockFailed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested())
                        .ifPresent(maskini -> {
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (blocker != null && maskini.id().equals(blocker.id())) {
                                maskini.set(Attributes.MASKINI_FAILED_BLOCK, true);
                            }
                        }));
    }

    private static TriggerDefinitionBuilder maskiniEndOfActionBurnTrigger() {
        return TriggerDefinitionBuilder.create("200953:end_action_burn")
                .name("Maskini: Burn 1 Blood After Unsuccessful Action or Failed Block")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested())
                        .ifPresent(maskini -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            boolean failedBlock = maskini.optionalBoolean(Attributes.MASKINI_FAILED_BLOCK, false);
                            maskini.set(Attributes.MASKINI_FAILED_BLOCK, (String) null);
                            boolean unsuccessfulSelfAction = action != null
                                    && maskini.id().equals(action.actingMinionId())
                                    && !CryptCardHelpers.isSuccessful(context);
                            if ((failedBlock || unsuccessfulSelfAction)
                                    && maskini.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(maskini, 1);
                            }
                        }));
    }

    private static GameActionDefinitionBuilder massassiEnterCombatAction() {
        String actionId = "200954:enter_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Massassi: Enter Combat with a Ready Vampire (+1 Optional Maneuver Round 1)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction((game, action) -> {
                            StandardGameActions.resolveEnterCombatAction(game, action);
                            View massassi = action.actingMinion();
                            game.view().currentCombat()
                                    .filter(c -> c.isCombatant(massassi.id()))
                                    .ifPresent(combat -> combat.attachEffect(
                                            StandardGameActions.ROUND_OPTIONAL_MANEUVER,
                                            massassi.id(),
                                            massassi.id(),
                                            massassi.optionalString(Attributes.CARD_ID).orElse(null)));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> {
                            UUID actorCtrl = actor.controllerId();
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> isVampire().test(av.game(), v))
                                    .filter(v -> !actorCtrl.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isAnyContested()
                                                && isVampire().test(game, v)
                                                && !actor.controllerId().equals(v.controllerId()))));
    }

/**
     * Builds the optional pool-gain ability of {@code Matasuntha} ({@code 200956}): after a minion
     * in combat with Matasuntha leaves the ready region, controller may gain 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder matasunthaGainPool() {
        return GameActionDefinitionBuilder.create("200956:combat_gain_pool")
                .name("Matasuntha: Gain 1 Pool (Opposing Minion Left Ready Region)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.MATASUNTHA_POOL_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentCombat().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(matasuntha -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl != null && !ctrl.isOusted()) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                    matasuntha.set(Attributes.MATASUNTHA_POOL_READY, (String) null);
                }));
    }

private static TriggerDefinitionBuilder matasunthaPoolTrigger() {
        return CryptCardHelpers.readyOpponentNotReadyFlagTrigger(
                "200956", "Matasuntha", Attributes.MATASUNTHA_POOL_READY, true);
    }

/**
     * Builds the once-per-combat optional press combat effect of {@code Matata} ({@code 200957}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder matataOptionalPress() {
        return CombatEffectDefinition.builder("200957:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200957:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the Black Hand action of {@code Mateusz Kazimirski, Biker of Blood} ({@code 200959}):
     * if Sabbat and not Black Hand, become Black Hand as a +1 stealth action costing 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder mateuszBecomeBlackHand() {
        return GameActionDefinitionBuilder.create("200959:become_black_hand")
                .name("Mateusz Kazimirski: Become Black Hand (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder("200959:become_black_hand")
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (actor.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !hasSect(Sect.SABBAT).test(game, actor)
                                    || actor.booleanValue(Card.BLACK_HAND, false).value()) {
                                return;
                            }
                            StandardGameActions.payBlood(actor, 1);
                            actor.set(Card.BLACK_HAND, "true");
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        hasSect(Sect.SABBAT),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !subject.booleanValue(Card.BLACK_HAND, false).value()));
    }

private static ActionModifier matteusActionInterceptBonus() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        ? action.optionalInteger(MATTEUS_INTERCEPT_BONUS, 0)
                        : 0;
            }
        };
    }

/**
     * Cost modifier for {@code Matteus, Flesh Sculptor} ({@code 200960}): playing an action card
     * requiring an archbishop or cardinal costs Matteus 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier matteusArchbishopCardinalActionSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isAnyContested()
                    || ctx.actionType() != GameActionType.ACTION
                    || !"200960".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Action".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (CardRequirements.hasActualTitle(Title.ARCHBISHOP, Title.CARDINAL)
                    .test(ctx.game(), ctx.payingMinion())) {
                return CostModifier.CostDelta.ZERO;
            }
            String reqTitle = ctx.card().get(Card.TITLE);
            boolean reqArchOrCard = reqTitle != null
                    && (reqTitle.toLowerCase(java.util.Locale.ROOT).contains("archbishop")
                            || reqTitle.toLowerCase(java.util.Locale.ROOT).contains("cardinal"));
            return reqArchOrCard ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the conditional intercept ability of {@code Matteus, Flesh Sculptor} ({@code 200960}):
     * burn 1 blood to get {@code +1} intercept against an archbishop, cardinal, or regent attempting
     * a political action (repeatable per {@code [ANK 20180307-2]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder matteusBurnBloodForIntercept() {
        return GameActionDefinitionBuilder.create("200960:burn_intercept")
                .name("Matteus: Burn 1 Blood for +1 Intercept vs Archbishop/Cardinal/Regent Political Action")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canGainIntercept(),
                        (game, subject) -> {
                            if (subject == null || subject.isAnyContested()
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentCombat().isPresent()) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null
                                    || act.state() != ActionState.BLOCK_ATTEMPT
                                    || act.actionKind() != net.vekn.vtes.enums.ActionKind.POLITICAL
                                    || !act.blockingMinionId().filter(subject.id()::equals).isPresent()
                                    || !Optional.of(subject.controllerId()).equals(act.impulsePlayerId())
                                    || act.stealth() <= act.intercept()) {
                                return false;
                            }
                            return hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT)
                                    .test(game, act.actingMinion());
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(matteus -> {
                    ActionView act = game.view().mandatoryCurrentAction();
                    if (act == null || matteus.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(matteus, 1);
                    act.set(MATTEUS_INTERCEPT_BONUS,
                            act.optionalInteger(MATTEUS_INTERCEPT_BONUS, 0) + 1);
                }));
    }

/**
     * Builds the master-phase discount activation of {@code Matthew} ({@code 200961}): once during
     * controller's master phase while ready, reduce the cost of a master card played by 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder matthewActivateMasterDiscount() {
        String actionId = "200961:master_discount";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Matthew: Reduce Next Master Card Cost by 1 Pool")
                .use()
                .usableInPayCost()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.MASTER).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && (game.view().currentWindow() == GameWindow.PAY_COST
                                || game.view().currentGameAction().isEmpty())
                        && !provider.isUsedThisTurn(actionId))
                .evaluate((game, av) -> av.provider().ifPresent(matthew -> {
                    PlayerView ctrl = game.view().player(matthew.controllerId());
                    ctrl.set(Attributes.MATTHEW_MASTER_DISCOUNT_READY, true);
                    matthew.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the master-card {@link CostModifier} paired with {@link #matthewActivateMasterDiscount()}.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier matthewMasterCostModifier() {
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
                if (ctx == null || ctx.card() == null || ctx.payingPlayer() == null
                        || (ctx.actionType() != null && ctx.actionType() != GameActionType.MASTER)) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || source.isAnyContested()
                            || !ctx.payingPlayer().id().equals(source.controllerId())) {
                        return CostDelta.ZERO;
                    }
                }
                if (ctx.game() != null && ctx.game().view().phase() != Phase.MASTER) {
                    return CostDelta.ZERO;
                }
                if (!"Master".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                    return CostDelta.ZERO;
                }
                if (!ctx.payingPlayer().optionalBoolean(Attributes.MATTHEW_MASTER_DISCOUNT_READY, false)) {
                    return CostDelta.ZERO;
                }
                return (ctx.basePoolCost() + ctx.variablePoolCost()) > 0
                        ? CostDelta.pool(-1)
                        : CostDelta.ZERO;
            }
        };
    }

    private static List<UUID> findMatthewRomansTargets(Game game, View matthew) {
        PlayerView ctrl = game.view().player(matthew.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        int cap = matthew.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> preyId.equals(v.controllerId()))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .filter(v -> !hasSect(Sect.INDEPENDENT).test(game, v) && !hasSect(Sect.ANARCH).test(game, v))
                .map(View::id)
                .toList();
    }

    private static GameActionDefinitionBuilder matthewRomansUnlockLockPreyVamp() {
        String actionId = "200962:unlock_lock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Matthew Romans: Burn 1 Blood to Lock Prey's Younger Non-Independent/Non-Anarch Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(m -> findMatthewRomansTargets(av.game(), m))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || subject == null
                            || provider.isAnyContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || !subject.id().equals(provider.controllerId())
                            || !isActivePlayer().test(game, subject)
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    Region r = provider.optionalEnum(Attributes.REGION, Region.class, null);
                    return (r == Region.READY || r == Region.TORPOR)
                            && !findMatthewRomansTargets(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(matthew -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .ifPresent(targetId -> {
                            if (matthew.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !findMatthewRomansTargets(game, matthew).contains(targetId)) {
                                return;
                            }
                            StandardGameActions.payBlood(matthew, 1);
                            matthew.markUsedThisTurn(actionId);
                            game.getView(targetId).set(Attributes.LOCKED, true);
                        })));
    }

    private static TriggerDefinitionBuilder maureenActionResolvedTrigger() {
        return TriggerDefinitionBuilder.create("200964:baali_dai_action_pool")
                .name("Maureen: Arm +1 Pool After Successful Baali or [dai] Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested())
                        .ifPresent(maureen -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action == null
                                    || !maureen.id().equals(action.actingMinionId())
                                    || !CryptCardHelpers.isSuccessful(context)
                                    || maureen.isUsedThisTurn("200964:pool_gain")) {
                                return;
                            }
                            boolean reqDai = ActionModifier.actionRequiresDiscipline(
                                    game, action, Disciplines.DAIMOINON);
                            boolean reqBaali = action.sourceCard()
                                    .flatMap(View::optionalCard)
                                    .map(c -> c.get(Card.CLAN))
                                    .map(clan -> clan != null && clan.toLowerCase(Locale.ROOT).contains("baali"))
                                    .orElse(false);
                            if (reqDai || reqBaali) {
                                maureen.set(Attributes.MAUREEN_POOL_READY, true);
                            }
                        }));
    }

    private static GameActionDefinitionBuilder maureenGainPool() {
        String actionId = "200964:pool_gain";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Maureen, Dark Priestess: Gain 1 Pool After Successful Baali/[dai] Action")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.MAUREEN_POOL_READY, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(maureen -> {
                    maureen.set(Attributes.MAUREEN_POOL_READY, (String) null);
                    if (maureen.isUsedThisTurn(actionId)) {
                        return;
                    }
                    maureen.markUsedThisTurn(actionId);
                    PlayerView ctrl = game.view().player(maureen.controllerId());
                    if (ctrl != null && !ctrl.isOusted()) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                }));
    }

/**
     * Builds the Prince-claiming political action of {@code Maxwell} ({@code 200966}): if untitled
     * Camarilla, call a referendum to become Prince of Chicago as a +1 stealth political action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder maxwellBecomePrinceOfChicago() {
        String actionId = "200966:become_prince_chicago";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Maxwell: Call Referendum to Become Prince of Chicago (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("200966:ref")
                        .resolvePassed((game, ref) -> ref.callingMinionId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .filter(v -> CardRequirements.hasSect(Sect.CAMARILLA).test(game, v))
                                .ifPresent(maxwell -> {
                                    maxwell.set(Attributes.TITLE, Title.PRINCE);
                                    maxwell.set(Attributes.CITY, "Chicago");
                                    game.checkTitleContest(maxwell);
                                })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        CardRequirements.hasSect(Sect.CAMARILLA),
                        CardRequirements.isNonTitled()));
    }

/**
     * Builds the once-per-turn stealth ability of {@code Maxwell} ({@code 200966}): burn 1 blood
     * to get {@code +1} stealth on an action requiring Presence {@code [pre]}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder maxwellPreStealth() {
        String actionId = "200966:pre_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Maxwell: Burn 1 Blood for +1 Stealth on [pre] Action (Once Per Turn)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && Optional.of(subject.id()).equals(action.impulsePlayerId())
                            && action.intercept() >= action.stealth()
                            && canGainStealth().test(game, provider)
                            && ActionModifier.actionRequiresDiscipline(game, action, Disciplines.PRESENCE);
                })
                .evaluate((game, av) -> av.provider().ifPresent(maxwell -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (maxwell.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(maxwell, 1);
                        maxwell.markUsedThisTurn(actionId);
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    }
                }));
    }

    private static List<UUID> findMelindaAdvTargets(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasSect(Sect.SABBAT).test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() <= 6)
                .map(View::id)
                .toList();
    }

    private static GameActionDefinitionBuilder melindaAdvUnlockLockSabbat() {
        String actionId = "200971:unlock_lock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Melinda Galbraith (ADV): Lock a Sabbat Vampire with Capacity 6 or Less")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findMelindaAdvTargets(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || subject == null
                            || provider.isAnyContested()
                            || provider.isUsedThisTurn(actionId)
                            || !subject.id().equals(provider.controllerId())
                            || !isActivePlayer().test(game, subject)
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    Region r = provider.optionalEnum(Attributes.REGION, Region.class, null);
                    return (r == Region.READY || r == Region.TORPOR)
                            && !findMelindaAdvTargets(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(melinda -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .ifPresent(targetId -> {
                            if (!findMelindaAdvTargets(game).contains(targetId)) {
                                return;
                            }
                            melinda.markUsedThisTurn(actionId);
                            game.getView(targetId).set(Attributes.LOCKED, true);
                        })));
    }

/**
     * Builds the once-per-combat dodge strike of {@code Melek} ({@code 200969}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder melekDodgeCombatEffect() {
        return CombatEffectDefinition.builder("200969:combat")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder("200969:dodge", StrikeKind.DODGE)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build());
    }

/**
     * Builds the round-1 limited additional-strike ability of {@code Melisande} ({@code 200972}):
     * optional limited additional strike on the first round of combat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder melisandeRound1AdditionalStrike() {
        String actionId = "200972:round1_additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Melisande: Gain 1 Optional Limited Additional Strike in Round 1")
                .combat(CombatEffectDefinition.builder("200972:add_strike_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                            if (combat.canGainLimitedAdditionalStrike(s)) {
                                combat.addLimitedAdditionalStrike(s);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.GAIN_ADDITIONAL_STRIKE),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !subject.isUsedInCombat(actionId)
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentCombat()
                                        .filter(c -> c.round() == 1)
                                        .filter(c -> c.canGainLimitedAdditionalStrike(subject.id()))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(m -> m.markUsedInCombat(actionId)));
    }

private static TriggerDefinitionBuilder melissaBartonEdgeBurnTrigger() {
        return TriggerDefinitionBuilder.create("200973:edge_burn_gain_blood")
                .name("Melissa Barton: Gain 1 Blood When Any Methuselah Burns The Edge for a Vote")
                .onEdgeBurnedForVote()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(melissa -> StandardGameActions.gainBloodCapped(melissa, 1)));
    }

/**
     * Builds the in-action intercept reduction of {@code Mélusine d'Anjou} ({@code 200974}):
     * during an action she performs, burn 1 blood to give a younger blocking vampire -2 intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder melusineReduceIntercept() {
        return GameActionDefinitionBuilder.create("200974:reduce_intercept")
                .name("M\u00e9lusine d'Anjou: Burn 1 Blood for -2 Intercept on Younger Blocking Vampire")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> {
                            if (subject == null || subject.isAnyContested()
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentCombat().isPresent()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || !subject.id().equals(action.actingMinionId())
                                    || !Optional.of(subject.controllerId()).equals(action.impulsePlayerId())
                                    || action.intercept() < action.stealth()
                                    || action.intercept() <= 0) {
                                return false;
                            }
                            View blocker = action.blockingMinion().orElse(null);
                            if (blocker == null || !isVampire().test(game, blocker)) {
                                return false;
                            }
                            return blocker.integerValue(Attributes.CAPACITY, 0).value()
                                    < subject.integerValue(Attributes.CAPACITY, 0).value();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(melusine -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (melusine.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(melusine, 1);
                    int reduction = Math.min(2, Math.max(0, action.intercept()));
                    if (reduction > 0) {
                        action.set(Attributes.INTERCEPT,
                                action.optionalInteger(Attributes.INTERCEPT, 0) - reduction);
                    }
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

/**
     * Builds the Helena blood discount of {@code Menele (ADV)} ({@code 200976}): while
     * {@code Helena} ({@code 200586} or {@code 200587}) is ready, minion cards cost Menele 1 fewer
     * blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier meneleHelenaBloodDiscount() {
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
                if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null
                        || ctx.card().isCrypt()
                        || ctx.actionType() == GameActionType.MASTER
                        || ctx.actionType() == GameActionType.EVENT
                        || ctx.actionType() == GameActionType.USE
                        || "Master".equalsIgnoreCase(ctx.card().get(Card.TYPE))
                        || "Event".equalsIgnoreCase(ctx.card().get(Card.TYPE))
                        || (ctx.baseBloodCost() + ctx.variableBloodCost()) <= 0) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || source.isAnyContested()
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || ctx.payingMinion().isAnyContested()
                        || !"200976".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                boolean helenaReady = ctx.game().views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && ("200586".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                        || "200587".equals(v.optionalString(Attributes.CARD_ID).orElse(null))));
                return helenaReady ? CostDelta.blood(-1) : CostDelta.ZERO;
            }
        };
    }

/**
     * Builds the {@code [MERGED]} close-range blood-stealing strike of {@code Menele (ADV)}
     * ({@code 200976}): strike: steal 2 blood or life (becoming blood).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder meneleMergedStealStrike() {
        return CombatEffectDefinition.builder("200976:combat")
                .duration(CombatEffectDuration.COMBAT)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (("200976:combat".equals(candidate.strikeDefinitionId())
                            || "200976:steal_2".equals(candidate.strikeDefinitionId()))
                            && striker != null
                            && !striker.optionalBoolean(Attributes.MERGED, false)) {
                        return Optional.of("Menele (ADV) must be merged to use steal 2 blood/life strike");
                    }
                    return Optional.empty();
                })
                .strikeDefinition(StrikeDefinition.builder("200976:steal_2", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (!striker.optionalBoolean(Attributes.MERGED, false)
                                    || opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            int effectiveAmount = Math.max(0, 2 + CombatModifier.stealBloodStrikeBonus(
                                    game, striker, source, "200976:steal_2"));
                            if (CardRequirements.isVampire().test(game, opp)) {
                                int stolen = Math.min(effectiveAmount, opp.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    StandardGameActions.payBlood(opp, stolen);
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            } else {
                                int curLife = opp.optionalInteger(Attributes.LIFE, 0);
                                int stolen = Math.min(effectiveAmount, curLife);
                                if (stolen > 0) {
                                    int rem = curLife - stolen;
                                    opp.set(Attributes.LIFE, Math.max(0, rem));
                                    if (rem <= 0) {
                                        Region dest = CardRequirements.isImbued().test(game, opp)
                                                ? Region.INCAPACITATED
                                                : Region.ASH_HEAP;
                                        combat.recordPendingRegionChange(
                                                new net.vekn.vtes.effects.combat.PendingRegionChange(
                                                        opp.id(), dest, RegionChangeCause.ZERO_LIFE));
                                    }
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            }
                        })
                        .build());
    }

/**
     * Builds the unlock-phase uncontrolled blood transfer ability of {@code Menele}
     * ({@code 200975}): during your unlock phase, move 2 blood from Menele to a younger vampire in
     * your uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder meneleUnlockMoveBloodToUncontrolled() {
        String actionId = "200975:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Menele: Move 2 Blood to a Younger Uncontrolled Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider().map(m -> findYoungerUncontrolledVampires(av.game(), m))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !findYoungerUncontrolledVampires(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(menele -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .ifPresent(targetId -> {
                            if (menele.optionalInteger(Attributes.BLOOD, 0) < 2
                                    || !findYoungerUncontrolledVampires(game, menele).contains(targetId)) {
                                return;
                            }
                            View target = game.getView(targetId);
                            StandardGameActions.payBlood(menele, 2);
                            menele.markUsedThisTurn(actionId);
                            target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 2);
                        })));
    }

    private static GameActionDefinitionBuilder merrillArmTreatAggAsNormal() {
        return GameActionDefinitionBuilder.create("200979:treat_agg_as_normal")
                .name("Merrill Molitor: Treat 1 Aggravated Damage as Normal (Once Per Combat)")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (game == null || subject == null
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.isAnyContested()
                            || subject.isUsedInCombat("200979:agg_as_normal")
                            || subject.optionalBoolean(Attributes.MERRILL_AGG_ARMED, false)
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || !combat.isCombatant(subject.id())
                            || combat.step() != CombatStep.DAMAGE_RESOLUTION
                            || !Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    return combat.pendingDamagePackets().stream().anyMatch(p ->
                            subject.id().equals(p.targetMinionId())
                                    && p.damageType() == net.vekn.vtes.enums.DamageType.AGGRAVATED
                                    && p.remaining() > 0);
                })
                .evaluate((game, av) -> av.subject().ifPresent(merrill -> {
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || merrill.isUsedInCombat("200979:agg_as_normal")) {
                        return;
                    }
                    merrill.set(Attributes.MERRILL_AGG_ARMED, true);
                    combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

private static CombatModifier oncePerCombatTreatAggravatedAsNormal(int amount) {
        return new CombatModifier() {
            @Override
            public int aggravatedConvertedToNormal(
                    Game game, CombatView combat, View source, View target, int remainingAgg) {
                if (!source.id().equals(target.id())
                        || remainingAgg <= 0
                        || source.isUsedInCombat("200979:agg_as_normal")
                        || !source.optionalBoolean(Attributes.MERRILL_AGG_ARMED, false)) {
                    return 0;
                }
                source.set(Attributes.MERRILL_AGG_ARMED, (String) null);
                source.markUsedInCombat("200979:agg_as_normal");
                return Math.min(amount, remainingAgg);
            }
        };
    }

/**
     * Builds the Edge-burn blood-gain ability of {@code The Medic} ({@code 200968}): during your
     * turn, burn The Edge to add 1 blood to an Anarch you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder theMedicBurnEdgeForBlood() {
        String actionId = "200968:burn_edge_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("The Medic: Burn The Edge to Add 1 Blood to an Anarch You Control")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(medic -> av.game().views()
                                .filter(v -> isReadyControlledAnarch(av.game(), medic.controllerId(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !isActivePlayer().test(game, subject)
                            || !subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    if (game.view().currentCombat().isPresent()
                            && !Optional.of(subject.id()).equals(game.view().currentCombat().get().impulsePlayerId())) {
                        return false;
                    }
                    if (game.view().currentReferendum().isPresent()
                            && !Optional.of(subject.id()).equals(game.view().currentReferendum().get().impulsePlayerId())) {
                        return false;
                    }
                    if (game.view().currentCombat().isEmpty()
                            && game.view().currentReferendum().isEmpty()
                            && game.view().currentAction().isPresent()
                            && !Optional.of(subject.id()).equals(game.view().currentAction().get().impulsePlayerId())) {
                        return false;
                    }
                    return game.views().anyMatch(v -> isReadyControlledAnarch(game, subject.id(), v));
                })
                .evaluate((game, av) -> av.provider().ifPresent(medic -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(anarch -> {
                            UUID ctrlId = medic.controllerId();
                            if (!ctrlId.equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                                    || !isReadyControlledAnarch(game, ctrlId, anarch)) {
                                return;
                            }
                            game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                            StandardGameActions.gainBloodCapped(anarch, 1);
                        })));
    }
}
