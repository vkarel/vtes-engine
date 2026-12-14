package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.intDeltaEffect;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsUtoV, 72 cards).
 */
public final class CryptCardsUtoV {

    private CryptCardsUtoV() {
    }

    /**
     * Registers part 1 of CryptCardsUtoV (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201399")
                        .name("Ubende (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("for obf qui CEL PRE"));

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
                        .combatEffect(CryptCardHelpers.preventOneDamageEachCombat("201400"))
                        .actionModifier(CryptCardHelpers.defensiveClanBleedAura(1, "Brujah")));

        add(cards, CardBuilder.create("201401")
                        .name("Uchenna (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ABO ANI FOR")
                        .providedGameAction(uchennaMasterBurnCardDraw()));

        add(cards, CardBuilder.create("201402")
                        .name("Ugadja (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("dom for ABO ANI POT PRE")
                        .gameAction(ugadjaTransferBloodToLaibon()));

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
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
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
                        .disciplines("vic ABO ANI FOR PRE")
                        .providedGameAction(umdavaSearchAyeOrOrun()));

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
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("201407", "for", true)));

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
                        .gameAction(undeleRetrieveTwoMinionCardsPolitical()));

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
                        .infernal()
                        .gameAction(unnamedAggravatedStrike())
                        .trigger(unnamedBleedSuccessTrigger())
                        .providedGameAction(unnamedPostBleedGainPool()));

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
                        .actionModifier(unreTrapCounterIntercept())
                        .trigger(CryptCardHelpers.unreCombatBurnCounterTrigger()));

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
                        .providedGameAction(urShulgiSearchTajdid()));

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
                                host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !host.isAnyContested()
                                        && (host.game() == null
                                                || !CombatModifier.isPermanentSuppressed(host.game(), host))
                                        && host.controller() instanceof PlayerView p
                                        && p.prey() != null && !p.prey().isOusted() && p.prey().pool() <= 10))
                        .attributeEffect(intDeltaEffect(Attributes.BLEED_AMOUNT, 1, "\u00dcress\u00e9g",
                                host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !host.isAnyContested()
                                        && (host.game() == null
                                                || !CombatModifier.isPermanentSuppressed(host.game(), host))
                                        && host.controller() instanceof PlayerView p
                                        && p.prey() != null && !p.prey().isOusted() && p.prey().pool() <= 10)));

        add(cards, CardBuilder.create("201415")
                        .name("Uriah Winter (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pot")
                        .trigger(uriahUnlockDefectTrigger()));

        add(cards, CardBuilder.create("201416")
                        .name("Uriel (G4)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ani obe AUS FOR VAL")
                        .openOpponentHandInCombat());

        add(cards, CardBuilder.create("201417")
                        .name("Urraca (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pre ANI CEL POT")
                        .actionModifier(urracaEdgeBleedBonus()));

        add(cards, CardBuilder.create("201418")
                        .name("Uta Kovacs (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ser AUS DOM THA")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "201418",
                                "Uta Kovacs: Enter Combat with Opposing Minion (D)",
                                0,
                                0,
                                (actor, target) -> !actor.controllerId().equals(target.controllerId())))
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("201418", "tha", false)));

        add(cards, CardBuilder.create("201419")
                        .name("Uzoma (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus cel vic POT"));

        add(cards, CardBuilder.create("201420")
                        .name("Vaclav Petalengro (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pot ANI CHI")
                        .actionModifier(CryptCardHelpers.interceptVsClan(1, false, false, "Gangrel")));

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
                                        .description("Choose a younger non-Camarilla ready vampire controlled by another Methuselah")
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            View actor = av.subject().orElse(null);
                                            if (actor == null) {
                                                return List.of();
                                            }
                                            int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                            UUID actorCtrlId = actor.controllerId();
                                            return av.game().views()
                                                    .filter(target -> !target.id().equals(actor.id())
                                                            && !actorCtrlId.equals(target.controllerId())
                                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && !target.isAnyContested()
                                                            && isVampire().test(av.game(), target)
                                                            && hasNotSect(Sect.CAMARILLA).test(av.game(), target)
                                                            && target.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null
                                                && !subject.isAnyContested()
                                                && game.views().anyMatch(v ->
                                                        !v.id().equals(subject.id())
                                                                && !subject.controllerId().equals(v.controllerId())
                                                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                && !v.isAnyContested()
                                                                && isVampire().test(game, v)
                                                                && hasNotSect(Sect.CAMARILLA).test(game, v)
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
                        .bleed(2)
                        .gameAction(valeriusStealPrinceTitle()));

        add(cards, CardBuilder.create("201421")
                        .name("Valerius Maior, Hell's Fool (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("nec pre AUS DAI DOM THA")
                        .infernal()
                        .redList()
                        .gameAction(valeriusMaiorThaAdditionalStrike()));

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
                        .redList()
                        .trigger(valeriusAdvBlockForbidChiObfTrigger())
                        .attributeEffect(intDeltaEffect(Attributes.CAPACITY, -2, "Valerius Maior (Merged)",
                                host -> host.optionalBoolean(Attributes.MERGED, false)
                                        && host.isInPlay()
                                        && !host.isAnyContested()
                                        && (host.game() == null
                                                || !CombatModifier.isPermanentSuppressed(host.game(), host)),
                                true)));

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
                        .actionModifier(valkyrieDirectedRequiresBrunhilde()));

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
                        .bloodCursed()
                        .combatModifier(vardarMinistryStrengthPenalty()));

        add(cards, CardBuilder.create("201427")
                        .name("Vasantasena (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pot AUS DEM OBF")
                        .bleed(2)
                        .actionModifier(vasantasenaBleedNoTitledStealth()));

        add(cards, CardBuilder.create("201428")
                        .name("Vasilis, The Traitor of Don Cruez (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre")
                        .actionModifier(vasilisGiovanniBleedAura()));
    }

    /**
     * Registers part 2 of CryptCardsUtoV (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201429")
                        .name("Vasiliy Vasilevich (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pro ANI CHI")
                        .bleed(2)
                        .trigger(vasiliyBleedPreyUnlockTrigger())
                        .providedGameAction(vasiliyPostBleedUnlock()));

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
                        .disciplines("aus cel chi dom for obf")
                        .gameAction(vassilyBurnHuntingGroundOrBloodDoll()));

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
                        .gameAction(CryptCardHelpers.burnBloodForStealth(
                                "201433", "Veejay Vinod", 2, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201434")
                        .name("Velya, The Flayer (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("for ANI AUS PRE VIC")
                        .combatEffect(velyaPressEffect())
                        .providedGameAction(velyaDiscardAusForPress()));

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

        add(cards, CardBuilder.create("201435")
                        .name("Venere Carboni (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ani AUS CEL PRE")
                        .providedGameAction(venereTorporUnlock()));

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
                        .trigger(verbruchEnterPlayTrigger())
                        .providedGameAction(verbruchSearchTremereCrypt()));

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
                        .actionModifier(verrixBleedStealth()));

        add(cards, CardBuilder.create("201437")
                        .name("Vestgeir (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ANI CHI FOR PRE THA")
                        .bleed(2)
                        .gameAction(vestgeirPlayOtherAshPolitical()));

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
                                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !provider.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, provider)
                                        && subject != null
                                        && provider.controllerId().equals(subject.id())
                                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                        && game.view().currentWindow() != GameWindow.PAY_COST
                                        && game.view().currentGameAction().isEmpty()
                                        && provider.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD)
                                                .map(game::getView)
                                                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                                                .filter(c -> subject.id().equals(c.ownerId()))
                                                .isPresent())
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                    UUID cardId = provider.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD).orElse(null);
                                    provider.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, (UUID) null);
                                    if (cardId == null) {
                                        return;
                                    }
                                    View card = game.getView(cardId);
                                    if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                                        PlayerView owner = game.view().player(card.ownerId());
                                        card.moveTo(Region.LIBRARY);
                                        owner.reconcile();
                                        owner.shuffle(owner.library());
                                    }
                                }))));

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
                        .disciplines("cel dom for PRE")
                        .providedGameAction(victorPelletierBuyTitle()));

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

        add(cards, CardBuilder.create("201443")
                        .name("Victoria (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS")
                        .providedGameAction(victoriaBurnEdgeGainPool()));

        add(cards, CardBuilder.create("201444")
                        .name("Victoria Ash (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus cel dom PRE")
                        .gameAction(victoriaAshLockYoungerVampire()));

        add(cards, CardBuilder.create("201619")
                        .name("Victoria Ash (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom PRE")
                        .bleed(2)
                        .providedGameAction(victoriaAshDiscardForBleed()));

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
                        .providedGameAction(victorineBurnEdgeFailBleed())
                        .combatEffect(victorineOptionalPress()));

        add(cards, CardBuilder.create("201446")
                        .name("Vidal Jarbeaux (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel obf pot PRE")
                        .bleed(2)
                        .trigger(vidalClearClaimedRequirementTrigger())
                        .providedGameAction(vidalClaimRequirement()));

        add(cards, CardBuilder.create("201447")
                        .name("Viktor, The Night General (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ANI CEL PRE PRO")
                        .stealth(1));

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
                        .trigger(violetTremainCombatDamageTrigger())
                        .trigger(violetTremainPostCombatCapacityTrigger()));

        add(cards, CardBuilder.create("201450")
                        .name("Violette Prentiss (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom PRE"));

        add(cards, CardBuilder.create("201451")
                        .name("Virgil (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel AUS DEM OBF")
                        .gameAction(virgilStealRetainer())
                        .gameAction(virgilDrainRetainer()));

        add(cards, CardBuilder.create("201452")
                        .name("Virginie, Prodigy (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obt DOM POT")
                        .gameAction(CryptCardHelpers.burnBloodForBleed(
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
                        .sterile()
                        .attributeEffect(intDeltaEffect(Attributes.STRENGTH, 1, "Viri (Zizi)",
                                host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !host.isAnyContested()
                                        && (host.game() == null
                                                || !CombatModifier.isPermanentSuppressed(host.game(), host))
                                        && host.game() != null
                                        && host.game().views().anyMatch(v ->
                                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        && !v.isAnyContested()
                                                        && host.controllerId().equals(
                                                                v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                        && "201508".equals(
                                                                v.optionalString(Attributes.CARD_ID).orElse(null))))));

        add(cards, CardBuilder.create("201454")
                        .name("Virstania, The Great Mother (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pre vic AUS THA")
                        .providedGameAction(virstaniaFreeSlaveGargoyleAction())
                        .providedGameAction(virstaniaNonSlaveGargoyleBleed()));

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
                        .actionModifier(cannotBlockTitle(Title.PRIMOGEN)));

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
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.HUNT, -1)));
    }

    /**
     * Registers part 3 of CryptCardsUtoV (2 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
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
                                            View actor = action.actingMinion();
                                            if (actor == null || actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                                return;
                                            }
                                            View loc = action.targetCard().orElse(null);
                                            if (loc == null || !loc.isInPlay() || loc.isAnyContested()) {
                                                return;
                                            }
                                            StandardGameActions.payBlood(actor, 1);
                                            loc.set(Attributes.CONTROLLER, actor.controllerId());
                                            game.reconcile();
                                        })
                                        .build())
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .description("Choose an opposing location to steal")
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.IN_PLAY)
                                        .candidates(av -> {
                                            UUID actorCtrlId = av.controllerId();
                                            if (actorCtrlId == null) {
                                                return List.of();
                                            }
                                            long actorLocs = av.game().views()
                                                    .filter(v -> actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                            && !v.isAnyContested()
                                                            && isLocationPermanent().test(av.game(), v))
                                                    .count();
                                            return av.game().views()
                                                    .filter(target -> !target.isAnyContested()
                                                            && isLocationPermanent().test(av.game(), target))
                                                    .filter(target -> {
                                                        UUID targetCtrlId = target.controllerId();
                                                        if (actorCtrlId.equals(targetCtrlId)) {
                                                            return false;
                                                        }
                                                        long targetLocs = av.game().views()
                                                                .filter(v -> targetCtrlId.equals(
                                                                        v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                                        && !v.isAnyContested()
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
                                            if (subject == null || subject.isAnyContested()) {
                                                return false;
                                            }
                                            UUID ctrlId = subject.controllerId();
                                            long ownLocs = game.views()
                                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                            && !v.isAnyContested()
                                                            && isLocationPermanent().test(game, v))
                                                    .count();
                                            return game.views()
                                                    .filter(v -> !v.isAnyContested()
                                                            && isLocationPermanent().test(game, v)
                                                            && !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                                    .map(View::controllerId)
                                                    .distinct()
                                                    .anyMatch(oppId -> game.views()
                                                            .filter(v -> oppId.equals(
                                                                    v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                                    && !v.isAnyContested()
                                                                    && isLocationPermanent().test(game, v))
                                                            .count() > ownLocs);
                                        }))));

        add(cards, CardBuilder.create("201460")
                        .name("Vulture (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("for pre ANI POT PRO")
                        .providedGameAction(vulturePostEquipVehicleUnlock()));
    }

    /** KRCG card ID for {@code Aye} ({@code Umdava} {@code 201406}). */
    private static final String CARD_AYE = "100120";

    /** KRCG card ID for {@code Blood Doll} ({@code Vassily Taltos} {@code 201431}). */
    private static final String CARD_BLOOD_DOLL = "100199";

    /** KRCG card ID for {@code Orun} ({@code Umdava} {@code 201406}). */
    private static final String CARD_ORUN = "101331";

    /** KRCG card ID for {@code Tajdid} ({@code Ur-Shulgi} {@code 201413}). */
    private static final String CARD_TAJDID = "101927";

    /** Both close and long combat ranges (for ranged strikes). */
    private static final Set<CombatRange> BOTH_RANGES = EnumSet.of(CombatRange.CLOSE, CombatRange.LONG);

    /** Option argument key for {@code Ugadja} ({@code 201402}) blood transfer amount. */
    public static final String UGADJA_BLOOD_AMOUNT = "ugadjaBloodAmount";

    /** Option argument key for {@code Victor Pelletier} ({@code 201440}) enter-play title purchase. */
    public static final String VICTOR_PELLETIER_TITLE_OPTION = "victorPelletierTitleOption";

    /** Serialized vampire attribute flag marking a slave Gargoyle freed by {@code Virstania} ({@code 201454}). */
    private static final String SLAVE_FREED = "slaveFreed";

    /** Minion integer counter storing trap counters on {@code Unre, Keeper of Golgotha} ({@code 201412}). */
    public static final String UNRE_TRAP_COUNTERS = "unreTrapCounters";

    /** Combat UUID tracking once-per-combat press use on {@code Velya, The Flayer} ({@code 201434}). */
    private static final String VELYA_USED_COMBAT = "velyaUsedCombat";

    /** Serialized boolean attribute marking {@code Verbruch}'s enter-play Tremere crypt search pending. */
    private static final String VERBRUCH_ENTER_PENDING =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("verbruchEnterPending");

    /** Serialized boolean attribute marking {@code Verbruch}'s enter-play ability triggered once. */
    private static final String VERBRUCH_ENTER_SEEN = "verbruchEnterSeen";

    /** Option argument key for {@code Vidal Jarbeaux}'s requirement claim action. */
    public static final String VIDAL_CLAIM_OPTION = "vidalClaimOption";

    private static final List<ArgumentPromptSpec.OptionItem> VIDAL_REQUIREMENT_OPTIONS = List.of(
            new ArgumentPromptSpec.OptionItem("sect:CAMARILLA", "Sect: Camarilla"),
            new ArgumentPromptSpec.OptionItem("sect:SABBAT", "Sect: Sabbat"),
            new ArgumentPromptSpec.OptionItem("sect:INDEPENDENT", "Sect: Independent"),
            new ArgumentPromptSpec.OptionItem("sect:ANARCH", "Sect: Anarch"),
            new ArgumentPromptSpec.OptionItem("sect:LAIBON", "Sect: Laibon"),
            new ArgumentPromptSpec.OptionItem("title:PRIMOGEN", "Title: Primogen"),
            new ArgumentPromptSpec.OptionItem("title:PRINCE", "Title: Prince"),
            new ArgumentPromptSpec.OptionItem("title:JUSTICAR", "Title: Justicar"),
            new ArgumentPromptSpec.OptionItem("title:IMPERATOR", "Title: Imperator"),
            new ArgumentPromptSpec.OptionItem("title:INNER_CIRCLE", "Title: Inner Circle"),
            new ArgumentPromptSpec.OptionItem("title:BISHOP", "Title: Bishop"),
            new ArgumentPromptSpec.OptionItem("title:ARCHBISHOP", "Title: Archbishop"),
            new ArgumentPromptSpec.OptionItem("title:PRISCUS", "Title: Priscus"),
            new ArgumentPromptSpec.OptionItem("title:CARDINAL", "Title: Cardinal"),
            new ArgumentPromptSpec.OptionItem("title:REGENT", "Title: Regent"),
            new ArgumentPromptSpec.OptionItem("title:BARON", "Title: Baron"),
            new ArgumentPromptSpec.OptionItem("title:MAGAJI", "Title: Magaji"),
            new ArgumentPromptSpec.OptionItem("title:KHOLO", "Title: Kholo"),
            new ArgumentPromptSpec.OptionItem("title:LIAISON", "Title: Liaison"),
            new ArgumentPromptSpec.OptionItem("title:VOTES_GENERIC", "Title: Generic Votes"),
            new ArgumentPromptSpec.OptionItem("trait:blackHand", "Trait: Black Hand"),
            new ArgumentPromptSpec.OptionItem("trait:seraph", "Trait: Seraph"),
            new ArgumentPromptSpec.OptionItem("trait:redList", "Trait: Red List"),
            new ArgumentPromptSpec.OptionItem("trait:scarce", "Trait: Scarce"),
            new ArgumentPromptSpec.OptionItem("trait:sterile", "Trait: Sterile"),
            new ArgumentPromptSpec.OptionItem("trait:flight", "Trait: Flight"),
            new ArgumentPromptSpec.OptionItem("trait:bloodCursed", "Trait: Blood Cursed"),
            new ArgumentPromptSpec.OptionItem("trait:slave", "Trait: Slave"),
            new ArgumentPromptSpec.OptionItem("clan:Abomination", "Clan: Abomination"),
            new ArgumentPromptSpec.OptionItem("clan:Ahrimane", "Clan: Ahrimane"),
            new ArgumentPromptSpec.OptionItem("clan:Akunanse", "Clan: Akunanse"),
            new ArgumentPromptSpec.OptionItem("clan:Baali", "Clan: Baali"),
            new ArgumentPromptSpec.OptionItem("clan:Banu Haqim", "Clan: Banu Haqim"),
            new ArgumentPromptSpec.OptionItem("clan:Blood Brother", "Clan: Blood Brother"),
            new ArgumentPromptSpec.OptionItem("clan:Brujah", "Clan: Brujah"),
            new ArgumentPromptSpec.OptionItem("clan:Brujah antitribu", "Clan: Brujah antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Caitiff", "Clan: Caitiff"),
            new ArgumentPromptSpec.OptionItem("clan:Daughter of Cacophony", "Clan: Daughter of Cacophony"),
            new ArgumentPromptSpec.OptionItem("clan:Gangrel", "Clan: Gangrel"),
            new ArgumentPromptSpec.OptionItem("clan:Gangrel antitribu", "Clan: Gangrel antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Gargoyle", "Clan: Gargoyle"),
            new ArgumentPromptSpec.OptionItem("clan:Giovanni", "Clan: Giovanni"),
            new ArgumentPromptSpec.OptionItem("clan:Guruhi", "Clan: Guruhi"),
            new ArgumentPromptSpec.OptionItem("clan:Harbinger of Skulls", "Clan: Harbinger of Skulls"),
            new ArgumentPromptSpec.OptionItem("clan:Hecata", "Clan: Hecata"),
            new ArgumentPromptSpec.OptionItem("clan:Ishtarri", "Clan: Ishtarri"),
            new ArgumentPromptSpec.OptionItem("clan:Kiasyd", "Clan: Kiasyd"),
            new ArgumentPromptSpec.OptionItem("clan:Lasombra", "Clan: Lasombra"),
            new ArgumentPromptSpec.OptionItem("clan:Malkavian", "Clan: Malkavian"),
            new ArgumentPromptSpec.OptionItem("clan:Malkavian antitribu", "Clan: Malkavian antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Ministry", "Clan: Ministry"),
            new ArgumentPromptSpec.OptionItem("clan:Nagaraja", "Clan: Nagaraja"),
            new ArgumentPromptSpec.OptionItem("clan:Nosferatu", "Clan: Nosferatu"),
            new ArgumentPromptSpec.OptionItem("clan:Nosferatu antitribu", "Clan: Nosferatu antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Osebo", "Clan: Osebo"),
            new ArgumentPromptSpec.OptionItem("clan:Pander", "Clan: Pander"),
            new ArgumentPromptSpec.OptionItem("clan:Ravnos", "Clan: Ravnos"),
            new ArgumentPromptSpec.OptionItem("clan:Salubri", "Clan: Salubri"),
            new ArgumentPromptSpec.OptionItem("clan:Salubri antitribu", "Clan: Salubri antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Samedi", "Clan: Samedi"),
            new ArgumentPromptSpec.OptionItem("clan:Toreador", "Clan: Toreador"),
            new ArgumentPromptSpec.OptionItem("clan:Toreador antitribu", "Clan: Toreador antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Tremere", "Clan: Tremere"),
            new ArgumentPromptSpec.OptionItem("clan:Tremere antitribu", "Clan: Tremere antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:True Brujah", "Clan: True Brujah"),
            new ArgumentPromptSpec.OptionItem("clan:Tzimisce", "Clan: Tzimisce"),
            new ArgumentPromptSpec.OptionItem("clan:Ventrue", "Clan: Ventrue"),
            new ArgumentPromptSpec.OptionItem("clan:Ventrue antitribu", "Clan: Ventrue antitribu"));

    /** Serialized comma-separated persistent list of requirements already met by {@code Vidal Jarbeaux} this game. */
    private static final String VIDAL_USED_REQUIREMENTS = "vidalUsedRequirements";

    /** Combat UUID attribute recording opposing vampire suffering -1 capacity from {@code Violet Tremain} ({@code 201449}). */
    private static final String VIOLET_CAP_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("violetCapTarget");

    /** Action ID for {@code Virstania, The Great Mother}'s ({@code 201454}) non-slave Gargoyle +1 bleed action. */
    private static final String VIRSTANIA_GARGOYLE_BLEED = "201454:gargoyle_bleed";

    /** Boolean flag on {@code Vulture} ({@code 201460}) tracking once-per-turn Anarch vehicle unlock. */
    public static final String VULTURE_UNLOCK_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("vultureUnlockUsed");

    private static boolean isPreResolutionUnblockedState(ActionState state) {
        return state == ActionState.DECLARED
                || state == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || state == ActionState.MODIFY_ACTION
                || state == ActionState.SELECT_BLOCKERS
                || state == ActionState.BLOCK_ATTEMPT
                || state == ActionState.BLOCKS_DECLINED;
    }

    private static ActionModifier cannotBlockTitle(Title title) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.hasActualTitle(title).test(game, actor);
            }
        };
    }

    private static List<UUID> findAttachedRetainersWithLife(View host) {
        return host.attachedViews().stream()
                .filter(View::isInPlay)
                .filter(att -> att.optionalInteger(Attributes.LIFE, 0) > 0)
                .filter(att -> att.optionalCard()
                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findHandCardsWithDiscipline(Game game, UUID playerId, String disciplineKey) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(disciplineKey) != null && !card.get(disciplineKey).isBlank())
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    private static List<UUID> findMinionsWithRetainers(Game game, UUID excludeId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .filter(v -> !v.isAnyContested() && !excludeId.equals(v.id()))
                .filter(v -> v.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && att.optionalCard()
                                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false)))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findTremereInCrypt(Game game, View verbruch) {
        PlayerView ctrl = game.view().player(verbruch.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.crypt().stream()
                .filter(c -> hasClan("Tremere").test(game, c))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findYoungerReadyVampires(Game game, View victoria) {
        int myCap = victoria.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> !v.id().equals(victoria.id()))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < myCap)
                .map(View::id)
                .toList();
    }

    private static List<UUID> findYoungerUncontrolledLaibon(Game game, View ugadja) {
        int myCap = ugadja.integerValue(Attributes.CAPACITY, 0).value();
        PlayerView ctrl = game.view().player(ugadja.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.uncontrolled().stream()
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasSect(Sect.LAIBON).test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < myCap)
                .map(View::id)
                .toList();
    }

    private static List<UUID> findAyeOrOrunCards(Game game, UUID playerId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        ctrl.library().stream()
                .filter(c -> CARD_AYE.equals(c.optionalString(Attributes.CARD_ID).orElse(null))
                        || CARD_ORUN.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .forEach(result::add);
        ctrl.ashHeap().stream()
                .filter(c -> CARD_AYE.equals(c.optionalString(Attributes.CARD_ID).orElse(null))
                        || CARD_ORUN.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .forEach(result::add);
        return result;
    }

    private static List<UUID> findReadyLaibonVampires(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.LAIBON)
                .map(View::id)
                .toList();
    }

    private static List<UUID> findReadyUncontestedPrinces(Game game, UUID excludeId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(excludeId))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> CardRequirements.hasActualTitle(Title.PRINCE).test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findHuntingGroundsOrBloodDolls(Game game) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isAnyContested())
                .filter(v -> v.optionalCard()
                        .map(c -> c.isHuntingGround() || CARD_BLOOD_DOLL.equals(c.id()))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static Optional<GameActionDefinition> findPlayableAshPoliticalDef(
            Game game, View vestgeir, View polCard) {
        if (game == null || vestgeir == null || polCard == null
                || polCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                || vestgeir.controllerId().equals(polCard.ownerId())) {
            return Optional.empty();
        }
        Card card = polCard.optionalCard().orElse(null);
        if (card == null || !"Political Action".equalsIgnoreCase(card.get(Card.TYPE))) {
            return Optional.empty();
        }
        PlayerView ctrl = game.view().player(vestgeir.controllerId());
        if (ctrl == null) {
            return Optional.empty();
        }
        int baseBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int basePool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        for (GameActionDefinition def : card.gameActions(game).toList()) {
            if (def.type() != GameActionType.ACTION) {
                continue;
            }
            Optional<ActionDefinition> actionDef = game.actionDefinitions().findById(def.id());
            if (actionDef.isEmpty() || actionDef.get().actionKind() != ActionKind.POLITICAL) {
                continue;
            }
            if (!def.isAssignable(game, vestgeir)) {
                continue;
            }
            if (game.view().currentGameAction().isEmpty() && !def.isUsable(game, polCard, vestgeir)) {
                continue;
            }
            CostModifier.CostContext ctx = new CostModifier.CostContext(
                    game, card, polCard, GameActionType.ACTION, vestgeir, ctrl,
                    def.effectLevel(), baseBlood, basePool, 0, 0);
            if (CardCostCalculator.canPayEffectiveCost(ctx)) {
                return Optional.of(def);
            }
        }
        return Optional.empty();
    }

    private static List<UUID> findOtherAshPoliticalCards(Game game, View vestgeir) {
        if (game == null || vestgeir == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                .filter(v -> !vestgeir.controllerId().equals(v.ownerId()))
                .filter(v -> findPlayableAshPoliticalDef(game, vestgeir, v).isPresent())
                .map(View::id)
                .toList();
    }

    private static List<ArgumentPromptSpec.OptionItem> availableVidalOptions(View vidal) {
        Set<String> used = parseVidalUsed(vidal);
        return VIDAL_REQUIREMENT_OPTIONS.stream()
                .filter(opt -> !used.contains(opt.value()))
                .toList();
    }

    private static String normalizeVidalOption(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if ("clan:Assamite".equalsIgnoreCase(trimmed)) {
            return "clan:Banu Haqim";
        }
        if ("clan:Followers of Set".equalsIgnoreCase(trimmed)) {
            return "clan:Ministry";
        }
        if ("title:VOTES_1".equalsIgnoreCase(trimmed) || "title:VOTES_2".equalsIgnoreCase(trimmed)) {
            return "title:VOTES_GENERIC";
        }
        return trimmed;
    }

private static boolean isMinionLibraryCard(View v) {
        return v.optionalCard()
                .map(c -> {
                    String type = c.get(Card.TYPE);
                    return type != null
                            && !"Master".equalsIgnoreCase(type)
                            && !"Event".equalsIgnoreCase(type)
                            && !"Vampire".equalsIgnoreCase(type)
                            && !"Imbued".equalsIgnoreCase(type);
                })
                .orElse(false);
    }

private static List<UUID> parseUuidList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        for (String token : raw.split(",")) {
            UUID id = Conversions.toId(token.trim());
            if (id != null && !ids.contains(id)) {
                ids.add(id);
            }
        }
        return ids;
    }

private static Set<String> parseVidalUsed(View vidal) {
        String raw = vidal.optionalString(VIDAL_USED_REQUIREMENTS).orElse("");
        Set<String> used = new LinkedHashSet<>();
        if (!raw.isBlank()) {
            Arrays.stream(raw.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .forEach(used::add);
        }
        return used;
    }

    /**
     * Builds the master-phase burn-card-and-draw ability of {@code Uchenna} ({@code 201401}):
     * during controller's master phase, burn 1 blood from Uchenna to burn a card from hand and
     * draw up to hand size afterward (no once-per-turn cap).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder uchennaMasterBurnCardDraw() {
        return GameActionDefinitionBuilder.create("201401:master_burn_card")
                .name("Uchenna: Burn 1 Blood to Burn a Card from Hand and Draw")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a card from your hand to burn")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            return ctrl == null
                                    ? List.of()
                                    : ctrl.hand().stream().map(View::id).toList();
                        })
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || !isActivePlayer().test(game, subject)
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null && !ctrl.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(uchenna -> {
                    if (uchenna.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(uchenna.controllerId());
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (ctrl == null || cardId == null || !game.hasView(cardId)) {
                        return;
                    }
                    View card = game.getView(cardId);
                    if (card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                            || !ctrl.id().equals(card.controllerId())) {
                        return;
                    }
                    StandardGameActions.payBlood(uchenna, 1);
                    card.set(Attributes.INDEX, ctrl.ashHeap().size());
                    card.moveTo(Region.ASH_HEAP);
                    ctrl.reconcile();
                    game.queue().push(Events.drawToHandsize(ctrl.id()));
                }));
    }

    /**
     * Builds the {@code +1} stealth blood-transfer action of {@code Ugadja} ({@code 201402}):
     * move up to 2 blood from Ugadja to a younger Laibon in controller's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ugadjaTransferBloodToLaibon() {
        String actionId = "201402:move_blood_to_laibon";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ugadja: Move Up to 2 Blood to Younger Uncontrolled Laibon (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View ugadja = action.actingMinion();
                            View target = action.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (ugadja == null || target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || !ugadja.controllerId().equals(target.controllerId())) {
                                return;
                            }
                            int requested = CryptCardHelpers.parseIntSafe(
                                    action.optionalString(UGADJA_BLOOD_AMOUNT).orElse("1"), 1);
                            int amount = Math.max(1, Math.min(2, Math.min(requested,
                                    ugadja.optionalInteger(Attributes.BLOOD, 0))));
                            if (amount <= 0) {
                                return;
                            }
                            StandardGameActions.payBlood(ugadja, amount);
                            StandardGameActions.gainBlood(target, amount);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a younger Laibon in your uncontrolled region")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject()
                                .map(v -> findYoungerUncontrolledLaibon(av.game(), v))
                                .orElse(List.of()))
                        .build())
                .argument(OptionChoiceArgument.builder(UGADJA_BLOOD_AMOUNT, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose how much blood to move (1 or 2)")
                        .options(av -> {
                            int blood = av.subject()
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            if (blood >= 2) {
                                return List.of(
                                        new ArgumentPromptSpec.OptionItem("1", "Move 1 blood"),
                                        new ArgumentPromptSpec.OptionItem("2", "Move 2 blood"));
                            }
                            if (blood >= 1) {
                                return List.of(new ArgumentPromptSpec.OptionItem("1", "Move 1 blood"));
                            }
                            return List.of();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        readyWithBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !findYoungerUncontrolledLaibon(game, subject).isEmpty()));
    }

    /**
     * Builds the master-phase search ability of {@code Umdava} ({@code 201406}): spend a master
     * phase action to search controller's library or ash heap for an {@code Aye} ({@code 100120})
     * or {@code Orun} ({@code 101331}) and place it on a ready Laibon.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder umdavaSearchAyeOrOrun() {
        return GameActionDefinitionBuilder.create("201406:search_aye_or_orun")
                .name("Umdava: Spend Master Phase Action to Search for Aye or Orun")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an Aye or Orun from your library or ash heap")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.ASH_HEAP)
                        .candidates(av -> av.provider()
                                .map(u -> findAyeOrOrunCards(av.game(), u.controllerId()))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready Laibon to receive the Aye or Orun")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyLaibonVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || !isActivePlayer().test(game, subject)
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null
                            && ctrl.masterActions() >= 1
                            && !findAyeOrOrunCards(game, ctrl.id()).isEmpty()
                            && !findReadyLaibonVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(umdava -> {
                    PlayerView ctrl = game.view().player(umdava.controllerId());
                    View card = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    View target = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (ctrl == null || ctrl.masterActions() < 1 || card == null || target == null) {
                        return;
                    }
                    Region srcRegion = card.optionalEnum(Attributes.REGION, Region.class, null);
                    if ((srcRegion != Region.LIBRARY && srcRegion != Region.ASH_HEAP)
                            || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || target.isAnyContested()) {
                        return;
                    }
                    ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                    card.set(Attributes.CONTROLLER, target.controllerId());
                    card.moveTo(Region.IN_PLAY);
                    target.attachView(card);
                    ctrl.reconcile();
                    if (srcRegion == Region.LIBRARY) {
                        ctrl.shuffle(ctrl.library());
                    }
                    game.reconcile();
                }));
    }

    /**
     * Builds the political action of {@code Undele} ({@code 201409}): call a referendum to move
     * two minion cards from your ash heap to your hand as a +1 stealth political action (returns
     * cards by name per {@code [LSJ 20100917]} and requires discarding down afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder undeleRetrieveTwoMinionCardsPolitical() {
        String actionId = "201409:retrieve_two_minion_cards";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Undele: Call Referendum to Move 2 Minion Cards from Ash Heap to Hand (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("201409:ref")
                        .term(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose 2 minion cards from your ash heap to move to your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(2, 2)
                                .candidates(av -> {
                                    PlayerView caller = av.game().view().player(av.controllerId());
                                    if (caller == null) {
                                        return List.of();
                                    }
                                    return caller.ashHeap().stream()
                                            .filter(CryptCardsUtoV::isMinionLibraryCard)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .resolvePassed((game, ref) -> {
                            PlayerView ctrl = ref.callingPlayer();
                            List<UUID> ids = parseUuidList(ref.optionalString(Attributes.TARGET_CARD).orElse(""));
                            Set<UUID> moved = new LinkedHashSet<>();
                            int nextIndex = ctrl.hand().size();
                            for (UUID cid : ids) {
                                if (!game.hasView(cid)) {
                                    continue;
                                }
                                CardView chosen = game.getView(cid, CardView.class);
                                CardView toReturn = null;
                                if (chosen.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                        && ctrl.id().equals(chosen.ownerId())
                                        && !moved.contains(chosen.id())) {
                                    toReturn = chosen;
                                } else {
                                    String cardName = chosen.optionalCard()
                                            .map(c -> c.get(Card.NAME))
                                            .orElse(null);
                                    if (cardName != null && !cardName.isBlank()) {
                                        toReturn = ctrl.ashHeap().stream()
                                                .filter(c -> !moved.contains(c.id()))
                                                .filter(c -> c.optionalCard()
                                                        .map(card -> cardName.equals(card.get(Card.NAME)))
                                                        .orElse(false))
                                                .findFirst()
                                                .orElse(null);
                                    }
                                }
                                if (toReturn != null) {
                                    toReturn.set(Attributes.INDEX, nextIndex++);
                                    toReturn.moveTo(Region.HAND);
                                    moved.add(toReturn.id());
                                }
                            }
                            ctrl.reconcile();
                            if (!moved.isEmpty() && ctrl.hand().size() > ctrl.handSize()) {
                                ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            }
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && game.view().player(actor.controllerId()).ashHeap().stream()
                                        .filter(CryptCardsUtoV::isMinionLibraryCard)
                                        .count() >= 2));
    }

    /**
     * Builds the innate ranged aggravated strike ability of {@code The unnamed} ({@code 201411}):
     * burn 1 blood to strike for 2R aggravated damage.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder unnamedAggravatedStrike() {
        return GameActionDefinitionBuilder.create("201411:strike_2r_agg")
                .name("The unnamed: Burn 1 Blood to Strike 2R Aggravated")
                .combat(CombatEffectDefinition.builder("201411:strike_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                "201411:strike",
                                StrikeKind.SPECIAL,
                                2,
                                DamageType.AGGRAVATED,
                                BOTH_RANGES,
                                false,
                                false)))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(unnamed -> {
                    if (unnamed.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(unnamed, 1);
                    }
                }));
    }

    private static TriggerDefinitionBuilder unnamedBleedSuccessTrigger() {
        return TriggerDefinitionBuilder.create("201411:arm_bleed_pool_gain")
                .name("The unnamed: Arm Optional +2 Pool Gain After Successfully Bleeding")
                .onBleedResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(unnamed -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action == null
                                    || context.bleedPoolLost() <= 0
                                    || !unnamed.id().equals(action.actingMinionId())) {
                                return;
                            }
                            action.set(Attributes.UNNAMED_BLEED_POOL_READY, true);
                        }));
    }

    /**
     * Builds the optional post-bleed pool-gain ability of {@code The unnamed} ({@code 201411}):
     * after The unnamed successfully bleeds, its controller may gain 2 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder unnamedPostBleedGainPool() {
        return GameActionDefinitionBuilder.create("201411:post_bleed_gain_pool")
                .name("The unnamed: Gain 2 Pool After Successfully Bleeding")
                .use()
                .postActionUse()
                .assignable(isPlayer())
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
                            || !provider.id().equals(action.actingMinionId())
                            || action.actionKind() != ActionKind.BLEED
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || (action.state() != ActionState.POST_ACTION
                                    && game.view().currentWindow() != GameWindow.POST_ACTION)) {
                        return false;
                    }
                    return action.optionalBoolean(Attributes.UNNAMED_BLEED_POOL_READY, false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(unnamed -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (!action.optionalBoolean(Attributes.UNNAMED_BLEED_POOL_READY, false)) {
                        return;
                    }
                    action.set(Attributes.UNNAMED_BLEED_POOL_READY, false);
                    PlayerView ctrl = game.view().player(unnamed.controllerId());
                    if (ctrl != null && !ctrl.isOusted()) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 2);
                    }
                }));
    }

private static ActionModifier unreTrapCounterIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        ? blocker.optionalInteger(UNRE_TRAP_COUNTERS, 0)
                        : 0;
            }
        };
    }

/**
     * Builds the unlock-phase library-search ability of {@code Ur-Shulgi, The Shepherd}
     * ({@code 201413}): if ready during controller's unlock phase, search library for a card named
     * {@code Tajdid} ({@code 101927}), reveal it, and move it to hand (shuffle afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder urShulgiSearchTajdid() {
        String actionId = "201413:search_tajdid";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ur-Shulgi: Search Library for Tajdid")
                .use()
                .argument(EntityChoiceArgument.builder(CryptCardHelpers.SEARCH_LIBRARY_CARD)
                        .description("Choose a Tajdid card from your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.provider()
                                .map(u -> CryptCardHelpers.findLibraryCardsMatching(av.game(), u.controllerId(),
                                        c -> CARD_TAJDID.equals(c.optionalString(Attributes.CARD_ID).orElse(null))))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !CryptCardHelpers.findLibraryCardsMatching(game, provider.controllerId(),
                                c -> CARD_TAJDID.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                .isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(ur -> av.optionalId(CryptCardHelpers.SEARCH_LIBRARY_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(card -> {
                            PlayerView ctrl = game.view().player(ur.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            CryptCardHelpers.moveLibraryCardToHandAndShuffle(ctrl, card);
                            ur.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the unlock-phase defection trigger of {@code Uriah Winter} ({@code 201415}): if
     * controller's prey has more pool than controller at the beginning of controller's unlock phase
     * (even if Uriah is in torpor), prey takes control of Uriah.
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition uriahUnlockDefectTrigger() {
        return TriggerDefinitionBuilder.create("201415:unlock_defect")
                .onPhaseBegin(Phase.UNLOCK)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(uriah -> {
                    if (!uriah.isInPlay()
                            || uriah.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, uriah)) {
                        return;
                    }
                    UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                    if (activeId == null || !activeId.equals(uriah.controllerId())) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(activeId);
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    if (prey != null
                            && !prey.isOusted()
                            && !prey.id().equals(ctrl.id())
                            && prey.pool() > ctrl.pool()) {
                        CryptCardHelpers.transferMinionControl(game, uriah, prey);
                    }
                }))
                .build();
    }

    private static ActionModifier urracaEdgeBleedBonus() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(game, source)) {
                    return 0;
                }
                UUID edgeHolder = game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null);
                return source.controllerId().equals(edgeHolder) ? 1 : 0;
            }
        };
    }

    /**
     * Builds the Prince-title stealing directed action of {@code Valerius} ({@code 201653}): if
     * Valerius is Camarilla and not a prince, steal the title held by a ready prince.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder valeriusStealPrinceTitle() {
        String actionId = "201653:steal_prince_title";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Valerius: Steal Prince Title (D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View valerius = action.actingMinion();
                            View target = action.targetMinion().orElse(null);
                            if (valerius == null || target == null
                                    || valerius.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || valerius.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA
                                    || CardRequirements.hasActualTitle(Title.PRINCE).test(game, valerius)
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || target.isAnyContested()
                                    || !CardRequirements.hasActualTitle(Title.PRINCE).test(game, target)) {
                                return;
                            }
                            String stolenCity = target.optionalString(Attributes.CITY).orElse(null);
                            target.set(Attributes.TITLE, "");
                            target.set(Attributes.CITY, (String) null);
                            target.set(Attributes.CONTESTED_TITLE, false);
                            valerius.set(Attributes.TITLE, Title.PRINCE);
                            valerius.set(Attributes.CITY, stolenCity);
                            game.checkTitleContest(valerius);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready Prince whose title to steal")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(v -> findReadyUncontestedPrinces(av.game(), v.id()))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && subject.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.CAMARILLA
                                && !CardRequirements.hasActualTitle(Title.PRINCE).test(game, subject)
                                && !findReadyUncontestedPrinces(game, subject.id()).isEmpty()));
    }

    /**
     * Builds the Blood Sorcery additional-strike ability of {@code Valerius Maior, Hell's Fool}
     * ({@code 201421}): after striking with a strike requiring Blood Sorcery {@code [tha]}, gain
     * an optional limited additional strike usable only to make a strike requiring Blood Sorcery.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder valeriusMaiorThaAdditionalStrike() {
        return GameActionDefinitionBuilder.create("201421:tha_additional_strike")
                .name("Valerius Maior: Gain Optional Limited Additional Strike ([tha] Only)")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (subject == null
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, subject)
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.step() == CombatStep.GAIN_ADDITIONAL_STRIKE
                            && combat.isCombatant(subject.id())
                            && Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                            && combat.optionalBoolean(Attributes.VALERIUS_THA_STRUCK, false)
                            && combat.canGainLimitedAdditionalStrike(subject.id());
                })
                .evaluate((game, av) -> av.subject().ifPresent(valerius -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    if (!combat.optionalBoolean(Attributes.VALERIUS_THA_STRUCK, false)
                            || !combat.canGainLimitedAdditionalStrike(valerius.id())) {
                        return;
                    }
                    combat.addLimitedAdditionalStrike(valerius.id());
                    combat.set(Attributes.VALERIUS_THA_ONLY_STRIKE, valerius.id());
                    combat.set(Attributes.VALERIUS_THA_STRUCK, false);
                }));
    }

    private static TriggerDefinitionBuilder valeriusAdvBlockForbidChiObfTrigger() {
        return TriggerDefinitionBuilder.create("201422:block_forbid_chi_obf")
                .name("Valerius Maior (ADV): Forbid [chi]/[obf] Cards When Attempting to Block")
                .onBlockAttempted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(valerius -> {
                            if (!context.blockerId().filter(valerius.id()::equals).isPresent()) {
                                return;
                            }
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action != null) {
                                action.set(Attributes.VALERIUS_ADV_FORBID_CHI_OBF, true);
                            }
                        }));
    }

    private static CombatModifier vardarMinistryStrengthPenalty() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                if (combat == null || source == null || minion == null
                        || !source.isInPlay()
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(game, source)
                        || !combat.isCombatant(source.id())) {
                    return 0;
                }
                UUID oppId = combat.opposingMinionId(source.id());
                if (!minion.id().equals(oppId)) {
                    return 0;
                }
                return CardRequirements.isVampire().test(game, minion)
                        && CardRequirements.hasClan("Ministry").test(game, minion)
                        ? -1
                        : 0;
            }
        };
    }

    private static ActionModifier valkyrieDirectedRequiresBrunhilde() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id()) || !action.isDirected()) {
                    return Optional.empty();
                }
                boolean brunhildeReady = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && ("200223".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                        || "200224".equals(v.optionalString(Attributes.CARD_ID).orElse(null))));
                return brunhildeReady
                        ? Optional.empty()
                        : Optional.of("Valkyrie cannot perform directed actions unless Brunhilde is ready");
            }
        };
    }

    private static ActionModifier vasantasenaBleedNoTitledStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || action.actionKind() != ActionKind.BLEED) {
                    return 0;
                }
                UUID targetPid = ActionModifier.resolveDirectedTargetPlayerId(action);
                if (targetPid == null) {
                    return 0;
                }
                boolean hasTitled = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasAnyActualTitle().test(game, v));
                return hasTitled ? 0 : 1;
            }
        };
    }

private static ActionModifier vasilisGiovanniBleedAura() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && CardRequirements.hasClan("Giovanni").test(game, actingMinion)
                        && ActionModifier.controlsReadyClanVampire(game, targetPlayer.id(), "Brujah")
                        ? 1
                        : 0;
            }
        };
    }

    private static TriggerDefinitionBuilder vasiliyBleedPreyUnlockTrigger() {
        return TriggerDefinitionBuilder.create("201429:arm_bleed_prey_unlock")
                .name("Vasiliy Vasilevich: Arm Optional Unlock After Bleeding Prey")
                .onBleedResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(vasiliy -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action == null
                                    || context.bleedPoolLost() <= 0
                                    || !vasiliy.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED
                                    || vasiliy.controllerId() == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(vasiliy.controllerId());
                            UUID bleedTargetId = action.effectiveTargetPlayerId().orElse(null);
                            if (ctrl != null && bleedTargetId != null && bleedTargetId.equals(ctrl.preyId())) {
                                action.set(Attributes.VASILIY_BLED_PREY, true);
                            }
                        }));
    }

    /**
     * Builds the optional post-bleed unlock ability of {@code Vasiliy Vasilevich} ({@code 201429}):
     * unlock during {@link ActionState#POST_ACTION} after successfully bleeding controller's prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder vasiliyPostBleedUnlock() {
        return GameActionDefinitionBuilder.create("201429:post_bleed_unlock")
                .name("Vasiliy Vasilevich: Unlock After Successfully Bleeding Your Prey")
                .use()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !provider.id().equals(action.actingMinionId())
                            || action.actionKind() != ActionKind.BLEED
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || (action.state() != ActionState.POST_ACTION
                                    && game.view().currentWindow() != GameWindow.POST_ACTION)) {
                        return false;
                    }
                    return action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) > 0
                            && action.optionalBoolean(Attributes.VASILIY_BLED_PREY, false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(vasiliy -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    vasiliy.set(Attributes.LOCKED, false);
                    action.set(Attributes.VASILIY_BLED_PREY, false);
                }));
    }

    /**
     * Builds the directed burn action of {@code Vassily Taltos} ({@code 201431}): burn an in-play
     * hunting ground or {@code Blood Doll} ({@code 100199}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder vassilyBurnHuntingGroundOrBloodDoll() {
        String actionId = "201431:burn_hg_or_blood_doll";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Vassily Taltos: Burn a Hunting Ground or Blood Doll (D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetCard()
                                .filter(c -> c.isInPlay() && !c.isAnyContested())
                                .filter(c -> c.optionalCard()
                                        .map(card -> card.isHuntingGround() || CARD_BLOOD_DOLL.equals(card.id()))
                                        .orElse(false))
                                .ifPresent(View::burn)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an in-play hunting ground or Blood Doll to burn")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> findHuntingGroundsOrBloodDolls(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !findHuntingGroundsOrBloodDolls(game).isEmpty()));
    }

    /**
     * Builds the once-per-combat Auspex-discard press ability of {@code Velya, The Flayer}
     * ({@code 201434}): during the press step, discard a card requiring Auspex {@code [aus]} to
     * gain 1 press.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder velyaDiscardAusForPress() {
        return GameActionDefinitionBuilder.create("201434:discard_aus_press")
                .name("Velya, The Flayer: Discard [aus] Card for 1 Press (Once Per Combat)")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an Auspex card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(v -> findHandCardsWithDiscipline(av.game(), v.controllerId(), Disciplines.AUSPEX))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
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
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.step() == CombatStep.PRESS
                            && combat.isCombatant(provider.id())
                            && Optional.of(subject.id()).equals(combat.impulsePlayerId())
                            && !combat.id().toString().equals(provider.optionalString(VELYA_USED_COMBAT).orElse(null))
                            && !findHandCardsWithDiscipline(game, provider.controllerId(), Disciplines.AUSPEX)
                                    .isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(velya -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .ifPresent(cardId -> {
                                StandardGameActions.discardCardFromHandWithoutDraw(game, velya.controllerId(), cardId);
                                velya.set(VELYA_USED_COMBAT, combat.id().toString());
                                CryptCardHelpers.grantTimedCombatEffectUse(game, combat, "201434:press_effect",
                                        velya.id(), velya.id(), "201434");
                            });
                }));
    }

/**
     * Builds the press combat effect definition used by {@code Velya, The Flayer} ({@code 201434})
     * when discarding an Auspex {@code [aus]} card during the press step.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder velyaPressEffect() {
        return CombatEffectDefinition.builder("201434:press_effect")
                .duration(CombatEffectDuration.ROUND)
                .initialUses(1)
                .pressGrant(PressGrant.builder("201434:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .usableWhen((game, combat, minion, source) -> source != null
                                && source.optionalBoolean(CryptCardHelpers.GRANT_ACTIVE_ATTR, false))
                        .build());
    }

/**
     * Builds the torpor-escape unlock ability of {@code Venere Carboni} ({@code 201435}): if
     * Venere is in torpor during your unlock phase, burn 1 blood to move to your ready region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder venereTorporUnlock() {
        String actionId = "201435:unlock_leave_torpor";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Venere Carboni: Burn 1 Blood During Unlock Phase to Move from Torpor to Ready")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(venere -> {
                    if (venere.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(venere, 1);
                        venere.markUsedThisTurn(actionId);
                        venere.moveTo(Region.READY);
                        game.reconcile();
                    }
                }));
    }

    private static TriggerDefinitionBuilder verbruchEnterPlayTrigger() {
        return TriggerDefinitionBuilder.create("201436:enter_play_tremere_search")
                .name("Verbruch: Arm Tremere Crypt Search on Entering Play")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() || v.isContested())
                        .filter(v -> !v.optionalBoolean(VERBRUCH_ENTER_SEEN, false))
                        .ifPresent(verbruch -> {
                            verbruch.set(VERBRUCH_ENTER_SEEN, true);
                            verbruch.set(VERBRUCH_ENTER_PENDING, true);
                        }));
    }

    /**
     * Builds the enter-play crypt-search ability of {@code Verbruch} ({@code 201436}): as Verbruch
     * enters play (even into a contest per {@code [LSJ 20080526]}), search your crypt for a
     * Tremere, reveal them, and move them to your uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder verbruchSearchTremereCrypt() {
        String actionId = "201436:search_tremere_crypt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Verbruch: Search Crypt for a Tremere and Move to Uncontrolled")
                .use()
                .allowOutOfPlayProvider()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Tremere from your crypt to move to your uncontrolled region")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT)
                        .candidates(av -> av.provider().map(v -> findTremereInCrypt(av.game(), v)).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && (provider.isInPlay() || provider.isContested())
                        && provider.optionalBoolean(VERBRUCH_ENTER_PENDING, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !findTremereInCrypt(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(verbruch -> {
                    verbruch.set(VERBRUCH_ENTER_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(verbruch.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, CardView.class))
                            .ifPresent(trem -> {
                                if (trem.optionalEnum(Attributes.REGION, Region.class, null) == Region.CRYPT) {
                                    trem.set(Attributes.INDEX, ctrl.uncontrolled().size());
                                    trem.moveTo(Region.UNCONTROLLED);
                                    ctrl.shuffle(ctrl.crypt());
                                    ctrl.reconcile();
                                }
                            });
                }));
    }

    private static ActionModifier verrixBleedStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())
                        || action.actionKind() != ActionKind.BLEED
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(game, source)) {
                    return 0;
                }
                return 1;
            }
        };
    }

    /**
     * Builds the ash-heap political-action play ability of {@code Vestgeir} ({@code 201437}): play
     * a political action card from another Methuselah's ash heap as if it were in hand; when that
     * card would be burned, remove it from the game instead.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder vestgeirPlayOtherAshPolitical() {
        return GameActionDefinitionBuilder.create("201437:play_other_ash_political")
                .name("Vestgeir: Play Political Action from Another Methuselah's Ash Heap")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Political Action card from another Methuselah's ash heap to play")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject()
                                .map(v -> findOtherAshPoliticalCards(av.game(), v))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && game.view().currentAction().isEmpty()
                                && game.view().currentCombat().isEmpty()
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && !findOtherAshPoliticalCards(game, subject).isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(vestgeir -> {
                    View polCard = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (polCard == null) {
                        return;
                    }
                    GameActionDefinition polDef = findPlayableAshPoliticalDef(game, vestgeir, polCard).orElse(null);
                    if (polDef == null) {
                        return;
                    }
                    ActionDefinition actionDef = game.actionDefinitions().findById(polDef.id()).orElse(null);
                    Card card = polCard.optionalCard().orElse(null);
                    PlayerView ctrl = game.view().player(vestgeir.controllerId());
                    if (actionDef == null || card == null || ctrl == null) {
                        return;
                    }
                    int baseBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
                    int basePool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
                    CostModifier.CostContext ctx = new CostModifier.CostContext(
                            game, card, polCard, GameActionType.ACTION, vestgeir, ctrl,
                            polDef.effectLevel(), baseBlood, basePool, 0, 0);
                    CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(ctx);
                    if (eff.bloodCost() > 0) {
                        StandardGameActions.payBlood(vestgeir, eff.bloodCost());
                    }
                    if (eff.poolCost() > 0) {
                        StandardGameActions.payPool(game, ctrl, eff.poolCost());
                    }
                    PlayerView origOwner = polCard.ownerId() != null ? game.view().player(polCard.ownerId()) : null;
                    polCard.set(Attributes.REMOVE_FROM_GAME_WHEN_BURNED, true);
                    polCard.set(Attributes.CONTROLLER, vestgeir.controllerId());
                    polCard.moveTo(Region.AS_IS_PLAYED);
                    if (origOwner != null) {
                        origOwner.reconcile();
                    }
                    av.set(Attributes.SOURCE_CARD, polCard.id());
                    av.set(Attributes.CARD_ID, card.id());
                    av.set(Attributes.ACTING_MINION, vestgeir.id());
                    ActionView.createFrom(game, av, actionDef);
                }));
    }

    /**
     * Builds the enter-play title-purchase ability of {@code Victor Pelletier} ({@code 201440}):
     * as Victor enters play (even before contest per {@code [LSJ 20080526]}), pay 1 pool for
     * Primogen, 2 pool for Prince of Paris, or 3 pool for Ventrue Justicar.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder victorPelletierBuyTitle() {
        return GameActionDefinitionBuilder.create("201440:buy_title")
                .name("Victor Pelletier: Pay Pool for Primogen, Prince of Paris, or Justicar")
                .use()
                .allowOutOfPlayProvider()
                .argument(OptionChoiceArgument.builder(
                                VICTOR_PELLETIER_TITLE_OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose a title to purchase for Victor Pelletier")
                        .options(av -> {
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            int pool = ctrl != null ? ctrl.pool() : 0;
                            List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                            if (pool >= 1) {
                                opts.add(new ArgumentPromptSpec.OptionItem("PRIMOGEN", "Primogen (1 pool)"));
                            }
                            if (pool >= 2) {
                                opts.add(new ArgumentPromptSpec.OptionItem("PRINCE_PARIS", "Prince of Paris (2 pool)"));
                            }
                            if (pool >= 3) {
                                opts.add(new ArgumentPromptSpec.OptionItem("JUSTICAR", "Ventrue Justicar (3 pool)"));
                            }
                            return opts;
                        })
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !(provider.isInPlay() || provider.isContested())
                            || !provider.optionalBoolean(Attributes.VICTOR_PELLETIER_ENTER_PENDING, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null && ctrl.pool() >= 1;
                })
                .evaluate((game, av) -> av.provider().ifPresent(victor -> {
                    victor.set(Attributes.VICTOR_PELLETIER_ENTER_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(victor.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    String choice = av.optionalString(VICTOR_PELLETIER_TITLE_OPTION).orElse("");
                    switch (choice) {
                        case "PRIMOGEN" -> {
                            if (ctrl.pool() >= 1) {
                                StandardGameActions.payPool(game, ctrl, 1);
                                victor.set(Attributes.TITLE, Title.PRIMOGEN);
                                victor.set(Attributes.CITY, (String) null);
                                game.checkTitleContest(victor);
                                game.reconcile();
                            }
                        }
                        case "PRINCE_PARIS" -> {
                            if (ctrl.pool() >= 2) {
                                StandardGameActions.payPool(game, ctrl, 2);
                                victor.set(Attributes.TITLE, Title.PRINCE);
                                victor.set(Attributes.CITY, "Paris");
                                game.checkTitleContest(victor);
                                game.reconcile();
                            }
                        }
                        case "JUSTICAR" -> {
                            if (ctrl.pool() >= 3) {
                                StandardGameActions.payPool(game, ctrl, 3);
                                victor.set(Attributes.TITLE, Title.JUSTICAR);
                                victor.set(Attributes.CITY, (String) null);
                                game.checkTitleContest(victor);
                                game.reconcile();
                            }
                        }
                        default -> {
                            // Unrecognized choice: no-op
                        }
                    }
                }));
    }

/**
     * Builds the bleed-boost ability of {@code Victoria Ash} ({@code 201619}): while Victoria is
     * ready, discard 1 card during a bleed action (before resolution) to give an acting Banu Haqim
     * +1 bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder victoriaAshDiscardForBleed() {
        return GameActionDefinitionBuilder.create("201619:discard_for_bleed")
                .name("Victoria Ash: Discard 1 Card to Give Acting Banu Haqim +1 Bleed")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.SOURCE_CARD)
                        .description("Choose 1 card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .map(View::id)
                                .toList())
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
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    if (ctrl == null || ctrl.hand().isEmpty()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.outcome().isPresent()
                            || !isPreResolutionUnblockedState(action.state())) {
                        return false;
                    }
                    return hasClan("Banu Haqim").test(game, action.actingMinion());
                })
                .evaluate((game, av) -> av.provider().ifPresent(victoria -> {
                    UUID cardId = av.mandatoryId(Attributes.SOURCE_CARD);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), cardId);
                    ActionView action = game.view().mandatoryCurrentAction();
                    action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                }));
    }

/**
     * Builds the {@code +1} stealth directed action of {@code Victoria Ash} ({@code 201444}): lock
     * a younger ready vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder victoriaAshLockYoungerVampire() {
        return GameActionDefinitionBuilder.create("201444:lock_younger_vampire")
                .name("Victoria Ash: Lock a Younger Ready Vampire (+1 Stealth D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a younger ready unlocked vampire to lock")
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(v -> findYoungerReadyVampires(av.game(), v))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !findYoungerReadyVampires(game, subject).isEmpty()));
    }

    /**
     * Builds the master-phase Edge-burning ability of {@code Victoria} ({@code 201443}): during
     * controller's master phase, burn the Edge to gain 2 pool if Victoria is ready.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder victoriaBurnEdgeGainPool() {
        return GameActionDefinitionBuilder.create("201443:burn_edge_gain_pool")
                .name("Victoria: Burn the Edge to Gain 2 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && isActivePlayer().test(game, subject)
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(victoria -> {
                    PlayerView ctrl = game.view().player(victoria.controllerId());
                    if (ctrl != null
                            && ctrl.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                        ctrl.set(Attributes.POOL, ctrl.pool() + 2);
                    }
                }));
    }

    /**
     * Builds the Edge-burning bleed-cancelling ability of {@code Victorine Lafourcade}
     * ({@code 201445}): when a vampire of capacity 4 or less is bleeding you, burn The Edge to
     * cause the action to fail.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder victorineBurnEdgeFailBleed() {
        return GameActionDefinitionBuilder.create("201445:edge_fail_bleed")
                .name("Victorine Lafourcade: Burn The Edge to Cause Bleed by Cap <= 4 Vampire to Fail")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()
                            || !subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.outcome().isPresent()
                            || !isPreResolutionUnblockedState(action.state())
                            || !provider.controllerId().equals(action.effectiveTargetPlayerId().orElse(null))) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return actor != null
                            && CardRequirements.isVampire().test(game, actor)
                            && actor.integerValue(Attributes.CAPACITY, 0).value() <= 4;
                })
                .evaluate((game, av) -> av.provider().ifPresent(victorine -> {
    ActionView action = game.view().mandatoryCurrentAction();
                            if (victorine.controllerId().equals(
                                    game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                                game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                                action.failFromEffect();
                            }
                        }));
    }

/**
     * Builds the once-per-combat optional press combat effect of {@code Victorine Lafourcade}
     * ({@code 201445}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder victorineOptionalPress() {
        return CombatEffectDefinition.builder("201445:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201445:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the once-per-requirement-per-game requirement-meeting action of {@code Vidal Jarbeaux}
     * ({@code 201446}): choose a clan, sect, title, or non-infernal vampire trait that Vidal has
     * not yet met this game to satisfy that requirement for the next card play.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder vidalClaimRequirement() {
        return GameActionDefinitionBuilder.create("201446:claim_requirement")
                .name("Vidal Jarbeaux: Meet a Clan, Sect, or Non-Infernal Trait Requirement (Once per Game Each)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(OptionChoiceArgument.builder(VIDAL_CLAIM_OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose a clan, sect, title, or non-infernal trait for Vidal Jarbeaux to meet")
                        .options(av -> av.provider()
                                .map(CryptCardsUtoV::availableVidalOptions)
                                .orElse(VIDAL_REQUIREMENT_OPTIONS))
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !availableVidalOptions(provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(vidal -> {
                    String chosen = normalizeVidalOption(av.optionalString(VIDAL_CLAIM_OPTION).orElse(""));
                    if (chosen.isBlank() || chosen.toLowerCase(Locale.ROOT).contains("infernal")) {
                        return;
                    }
                    Set<String> used = parseVidalUsed(vidal);
                    if (used.contains(chosen)) {
                        return;
                    }
                    used.add(chosen);
                    vidal.set(VIDAL_USED_REQUIREMENTS, String.join(",", used));
                    vidal.set(CryptCardHelpers.VIDAL_ACTIVE_REQUIREMENT, chosen);
                }));
    }

    private static TriggerDefinitionBuilder vidalClearClaimedRequirementTrigger() {
        return TriggerDefinitionBuilder.create("201446:clear_claimed_requirement")
                .name("Vidal Jarbeaux: Clear Claimed Requirement After Playing Card")
                .onCardPlayed()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(vidal -> {
                    if ("201446:claim_requirement".equals(context.actionId().orElse(null))) {
                        return;
                    }
                    UUID actingPlayerId = context.actingPlayerId().orElse(null);
                    if (actingPlayerId == null
                            || !actingPlayerId.equals(vidal.optionalId(Attributes.CONTROLLER).orElse(null))
                            || vidal.optionalString(CryptCardHelpers.VIDAL_ACTIVE_REQUIREMENT).isEmpty()) {
                        return;
                    }
                    // Do not prematurely wipe Vidal's claimed requirement when a different minion plays a card.
                    if (context.playingMinionId().filter(id -> !vidal.id().equals(id)).isPresent()) {
                        return;
                    }
                    vidal.set(CryptCardHelpers.VIDAL_ACTIVE_REQUIREMENT, (String) null);
                }));
    }

    private static TriggerDefinitionBuilder violetTremainCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("201449:combat_hand_damage_track")
                .name("Violet Tremain: Track Hand Strike Damage for End-of-Combat Capacity Reduction")
                .onCombatDamageInflicted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isAnyContested() && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(violet -> {
                            CombatView combat = CryptCardHelpers.resolveCombat(game, context);
                            UUID targetId = context.subjectId();
                            if (combat == null || targetId == null || !game.hasView(targetId)
                                    || !context.inflictorId().filter(violet.id()::equals).isPresent()) {
                                return;
                            }
                            View target = game.getView(targetId);
                            if (context.isHandDamage()
                                    && context.damageAmount() >= 2
                                    && CardRequirements.isVampire().test(game, target)) {
                                violet.set(VIOLET_CAP_TARGET, target.id());
                            }
                        }));
    }

    private static TriggerDefinitionBuilder violetTremainPostCombatCapacityTrigger() {
        return TriggerDefinitionBuilder.create("201449:post_combat_capacity_reduction")
                .name("Violet Tremain: -1 Capacity After Combat on 2+ Hand Damage")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(violet -> {
                    if (CryptCardHelpers.opposingCombatant(game, violet, context) == null) {
                        return;
                    }
                    UUID targetId = violet.optionalId(VIOLET_CAP_TARGET).orElse(null);
                    violet.set(VIOLET_CAP_TARGET, (UUID) null);
                    if (targetId != null && game.hasView(targetId)) {
                        View victim = game.getView(targetId);
                        if (victim.isInPlay() && CardRequirements.isVampire().test(game, victim)) {
                            int baseCap = victim.optionalInteger(Attributes.CAPACITY,
                                    victim.integerValue(Attributes.CAPACITY, 1).value());
                            int newBaseCap = Math.max(1, baseCap - 1);
                            victim.set(Attributes.CAPACITY, newBaseCap);
                            int effectiveCap = victim.integerValue(Attributes.CAPACITY, newBaseCap).value();
                            if (victim.optionalInteger(Attributes.BLOOD, 0) > effectiveCap) {
                                victim.set(Attributes.BLOOD, Math.max(0, effectiveCap));
                            }
                        }
                    }
                }));
    }

    /**
     * Builds the {@code +1} stealth life-steal action of {@code Virgil} ({@code 201451}): steal
     * all of the life from a retainer attached to Virgil (as blood).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder virgilDrainRetainer() {
        return GameActionDefinitionBuilder.create("201451:drain_retainer")
                .name("Virgil: Steal All Life from Attached Retainer (+1 Stealth)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View virgil = action.actingMinion();
                            View ret = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (virgil == null || ret == null || !ret.isInPlay()
                                    || !virgil.id().equals(ret.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                return;
                            }
                            int life = ret.optionalInteger(Attributes.LIFE, 0);
                            if (life > 0) {
                                ret.set(Attributes.LIFE, 0);
                                StandardGameActions.gainBloodCapped(virgil, life);
                            }
                            ret.burn();
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an attached retainer with life to drain")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.subject()
                                .map(CryptCardsUtoV::findAttachedRetainersWithLife)
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !findAttachedRetainersWithLife(subject).isEmpty()));
    }

    /**
     * Builds the directed retainer-stealing action of {@code Virgil} ({@code 201451}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder virgilStealRetainer() {
        return GameActionDefinitionBuilder.create("201451:steal_retainer")
                .name("Virgil: Steal a Retainer (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View virgil = action.actingMinion();
                            View host = action.targetMinion().orElse(null);
                            View ret = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (virgil == null || host == null || ret == null
                                    || !host.isInPlay() || host.isAnyContested()
                                    || !ret.isInPlay()
                                    || !host.id().equals(ret.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                return;
                            }
                            host.detachView(ret);
                            ret.set(Attributes.CONTROLLER, virgil.controllerId());
                            virgil.attachView(ret);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a minion with an attached retainer")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.subject()
                                .map(v -> findMinionsWithRetainers(av.game(), v.id()))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a retainer to steal")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(av.game()::hasView)
                                .map(av.game()::getView)
                                .map(host -> host.attachedViews().stream()
                                        .filter(View::isInPlay)
                                        .filter(att -> att.optionalCard()
                                                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !findMinionsWithRetainers(game, subject.id()).isEmpty()));
    }

    /**
     * Builds the slave-freeing action provided by ready {@code Virstania, The Great Mother}
     * ({@code 201454}): any ready slave Gargoyle may remove its slave status and become an
     * Independent vampire as a +1 stealth undirected action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder virstaniaFreeSlaveGargoyleAction() {
        String actionId = "201454:free_slave_gargoyle";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Virstania: Slave Gargoyle Removes Slave Status and Becomes Independent (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View garg = action.actingMinion();
                            garg.set(SLAVE_FREED, true);
                            garg.set(Card.SLAVE_CLAN, (String) null);
                            garg.set(Attributes.SECT, Sect.INDEPENDENT);
                            game.reconcile();
                        }))
                .assignable(allOf(isVampire(), CardRequirements.hasClan("Gargoyle")))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && !subject.isAnyContested()
                        && inPhase(Phase.MINION).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && isReadyAndUnlocked().test(game, subject)
                        && CardRequirements.hasClan("Gargoyle").test(game, subject)
                        && CardRequirements.isSlave().test(game, subject));
    }

    /**
     * Builds the +1 bleed directed action provided by ready {@code Virstania, The Great Mother}
     * ({@code 201454}) to non-slave Gargoyles (costs 1 blood).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder virstaniaNonSlaveGargoyleBleed() {
        return GameActionDefinitionBuilder.create(VIRSTANIA_GARGOYLE_BLEED)
                .name("Virstania: Non-Slave Gargoyle Bleed at +1 Bleed (Costs 1 Blood)")
                .action(ActionDefinition.builder(VIRSTANIA_GARGOYLE_BLEED)
                        .bleed(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View garg = action.actingMinion();
                            if (garg.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(garg, 1);
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose your prey to bleed")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject().map(actor -> {
                            PlayerView ctrl = av.game().view().player(actor.controllerId());
                            if (ctrl == null || ctrl.prey() == null || ctrl.prey().isOusted()) {
                                return List.<UUID>of();
                            }
                            return List.of(ctrl.prey().id());
                        }).orElse(List.of()))
                        .build())
                .assignable(allOf(isVampire(), CardRequirements.hasClan("Gargoyle")))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || subject.isAnyContested()
                            || !inPhase(Phase.MINION).test(game, subject)
                            || !isActivePlayer().test(game, subject)
                            || !isReadyAndUnlocked().test(game, subject)
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                            || !CardRequirements.hasClan("Gargoyle").test(game, subject)
                            || CardRequirements.isSlave().test(game, subject)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.controllerId());
                    return ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted();
                });
    }

    /**
     * Builds the optional once-per-turn post-action unlock ability of {@code Vulture}
     * ({@code 201460}): in the {@link ActionState#POST_ACTION} step after a controlled Anarch
     * successfully equips with a vehicle from hand (on any player's turn per
     * {@code [ANK 20180719-4]} and including non-normal equips per {@code [PIB 20150105-2]}),
     * unlock that Anarch.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder vulturePostEquipVehicleUnlock() {
        String actionId = "201460:unlock_after_vehicle";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Vulture: Unlock Controlled Anarch After Equipping Vehicle")
                .use()
                .postActionUse()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(VULTURE_UNLOCK_USED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                        return false;
                    }
                    if (action.state() != ActionState.POST_ACTION
                            && game.view().currentWindow() != GameWindow.POST_ACTION) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    if (actor == null
                            || actor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || actor.isAnyContested()
                            || !actor.optionalBoolean(Attributes.LOCKED, false)
                            || !subject.id().equals(actor.controllerId())
                            || actor.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.ANARCH) {
                        return false;
                    }
                    return action.optionalBoolean(Attributes.VULTURE_VEHICLE_EQUIP_FROM_HAND, false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(vulture -> game.view().currentAction()
                        .map(ActionView::actingMinion)
                        .ifPresent(actor -> {
                            actor.set(Attributes.LOCKED, false);
                            vulture.set(VULTURE_UNLOCK_USED, true);
                            game.reconcile();
                        })));
    }
}
