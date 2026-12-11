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
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsMaToMe, 106 cards).
 */
public final class CryptCardsMaToMe {

    private CryptCardsMaToMe() {
    }

    /**
     * Registers part 1 of CryptCardsMaToMe (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200894")
                        .name("MacAlister Marshall (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom obf pre THA")
                        .actionModifier(macAlisterOtherTremereAura()));

        add(cards, CardBuilder.create("200895")
                        .name("Macoute (G4)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf thn FOR NEC"));

        add(cards, CardBuilder.create("200896")
                        .name("Madame Guil (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("for pot ser AUS CEL PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201784")
                        .name("M\u00e1ddji, Mistress of Szlachtas (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("for ANI DOM PRO")
                        .costModifier(allyOrRetainerDiscount("201784",
                                card -> "Tzimisce".equalsIgnoreCase(card.get(Card.CLAN)))));

        add(cards, CardBuilder.create("200897")
                        .name("Madeleine Giovanni (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("CEL DOM NEC POT PRO")
                        .trigger(madeleineLeaveReadyBurnTrigger()));

        add(cards, CardBuilder.create("201557")
                        .name("Madison (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("DOM FOR PRE"));

        add(cards, CardBuilder.create("200898")
                        .name("Magdelena Schaefer (G2)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("THA")
                        .costModifier(magdelenaThaStrikeSurcharge()));

        add(cards, CardBuilder.create("201633")
                        .name("Maila (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel AUS PRE")
                        .providedGameAction(GameActionDefinitionBuilder.create("201633:stealth_boost")
                                .name("Maila: Discard Political Action for +1 Stealth")
                                .use()
                                .assignable(CardRequirements.isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !provider.controllerId().equals(subject.id())
                                            || !subject.id().equals(game.view().activePlayerId())) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.MAILA_STEALTH_ROUND, -1) == round) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null
                                            || !subject.id().equals(action.actingPlayerId())
                                            || action.state() != ActionState.BLOCK_ATTEMPT
                                            || action.blockingMinionId().isEmpty()
                                            || action.intercept() < action.stealth()) {
                                        return false;
                                    }
                                    return hasMatchingHandCard(game, subject.id(),
                                            card -> "Political Action".equals(card.get(Card.TYPE)));
                                })
                                .argument(matchingHandCardArgument(card -> "Political Action".equals(card.get(Card.TYPE))))
                                .evaluate((game, actionView) -> {
                                    View provider = actionView.provider().orElse(null);
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (provider == null || action == null) {
                                        return;
                                    }
                                    actionView.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
                                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    provider.set(Attributes.MAILA_STEALTH_ROUND, round);
                                    game.reconcile();
                                })));

        add(cards, CardBuilder.create("200899")
                        .name("Makarios, The Seducer (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom AUS PRE SER")
                        .bleed(2)
                        .actionModifier(cannotBeBlockedBySeducedVampires())
                        .providedGameAction(makariosPutSeductionCounter())
                        .providedGameAction(makariosBurnSeductionCounter()));

        add(cards, CardBuilder.create("200900")
                        .name("Malabranca (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Rome")
                        .disciplines("obf AUS CEL PRE PRO"));

        add(cards, CardBuilder.create("200901")
                        .name("Malachai (G6)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pot pre VIS"));

        add(cards, CardBuilder.create("201676")
                        .name("Malachi (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS DOM FOR"));

        add(cards, CardBuilder.create("200902")
                        .name("Malcolm (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani"));

        add(cards, CardBuilder.create("200903")
                        .name("Maldavis (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre AUS")
                        .providedGameAction(maldavisPrimogenBurnBlood())
                        .actionModifier(maldavisTargetPrimogenPenalty()));

        add(cards, CardBuilder.create("200904")
                        .name("Maldavis (G3 ADV)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("for pre AUS")
                        .advanced()
                        .referendumModifier(maldavisAdvPrimogenCallerBonus())
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.BARON, "Maldavis (MERGED: Baron of Chicago)"))
                        .attributeEffect(CryptCardHelpers.mergedCityEffect(
                                "Chicago", "Maldavis (MERGED: Baron of Chicago)")));

        add(cards, CardBuilder.create("200905")
                        .name("Malgorzata (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("pre AUS DOM THA VIC"));

        add(cards, CardBuilder.create("200906")
                        .name("Mamadou Keita (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("aus pot pre vic CEL"));

        add(cards, CardBuilder.create("200907")
                        .name("Maman Boumba (G4)")
                        .type("Imbued")
                        .clan("Martyr")
                        .capacity(4)
                        .group(4)
                        .disciplines("inn mar"));

        add(cards, CardBuilder.create("200908")
                        .name("Mambo Jeanne (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("FOR NEC OBF THN")
                        .bleed(2));

        add(cards, CardBuilder.create("201600")
                        .name("Marcel (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("obf pre pro"));

        add(cards, CardBuilder.create("200909")
                        .name("Marcel de Breau (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Paris")
                        .disciplines("ani pro CEL POT PRE")
                        .bleed(2)
                        .trigger(marcelDeBreauGehennaEdgeTrigger())
                        .providedGameAction(marcelGehennaPool()));

        add(cards, CardBuilder.create("201807")
                        .name("Marcela (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("S\u00e3o Jos\u00e9")
                        .path("Caine")
                        .disciplines("ANI CEL PRO")
                        .path("Caine"));

        add(cards, CardBuilder.create("200910")
                        .name("Marcellus (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Monaco")
                        .disciplines("pro AUS CEL")
                        .bleed(2)
                        .costModifier(marcellusNosferatuPoliticalSurcharge()));

        add(cards, CardBuilder.create("200911")
                        .name("March Halcyon (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for")
                        .trigger(CryptCardHelpers.forbidBloodHuntWhenDiablerized("200911", "March Halcyon")));

        add(cards, CardBuilder.create("201722")
                        .name("Marchesa Liliana (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom ANI AUS FOR OBL")
                        .bleed(2)
                        .gameAction(GameActionDefinitionBuilder.create("201722:bleed_bonus")
                                .name("Marchesa Liliana: Remove 7 Ash Heap Cards for +1 Bleed")
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Marchesa Liliana")
                                        .onAttach((game, action, effect) -> {
                                            String raw = effect.optionalString(Attributes.TARGET_CARD).orElse("");
                                            for (String part : raw.split(",")) {
                                                if (!part.isBlank()) {
                                                    UUID cardId = UUID.fromString(part.trim());
                                                    game.views().filter(v -> cardId.equals(v.id())).findFirst()
                                                            .ifPresent(v -> v.moveTo(Region.REMOVED));
                                                }
                                            }
                                            game.reconcile();
                                        }))
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> {
                                    if (subject == null || subject.isContested()) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null || action.actionKind() != ActionKind.BLEED
                                            || !subject.id().equals(action.actingMinionId())) {
                                        return false;
                                    }
                                    return game.views()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.ASH_HEAP)
                                            .filter(v -> subject.controllerId().equals(v.controllerId()))
                                            .count() >= 7;
                                })
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.ASH_HEAP)
                                        .selections(7, 7)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                        == Region.ASH_HEAP)
                                                .filter(v -> av.controllerId().equals(v.controllerId()))
                                                .map(View::id)
                                                .toList())
                                        .build()
                                        .withDescription("Choose 7 cards in your ash heap to remove from the game"))));

        add(cards, CardBuilder.create("200912")
                        .name("Marcia Felicia Licinia (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dom ANI CHI FOR THA")
                        .providedGameAction(marciaBurnForDodge()));

        add(cards, CardBuilder.create("200913")
                        .name("Marciana Giovanni, Investigator (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom")
                        .actionModifier(marcianaBleedExtraBloodCheck())
                        .trigger(marcianaBleedExtraBloodPayTrigger())
                        .providedGameAction(marcianaGrantIntercept())
                        .providedGameAction(marcianaUseIntercept()));

        add(cards, CardBuilder.create("200914")
                        .name("Marconius (G2)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Strasbourg")
                        .disciplines("pot DOM MYT OBT")
                        .strength(2)
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("200914", "myt", false)));

        add(cards, CardBuilder.create("201702")
                        .name("Marcos Belegrad (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Bogota")
                        .disciplines("ani AUS CEL PRE"));

        add(cards, CardBuilder.create("200915")
                        .name("Marcus Vitel (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Washington")
                        .disciplines("DOM FOR OBF OBT PRE")
                        .gameAction(marcusVitelBurnRetainerAction())
                        .actionModifier(marcusVitelSabbatBleedAura(false)));

        add(cards, CardBuilder.create("200916")
                        .name("Marcus Vitel (G3 ADV)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("DOM FOR OBF OBT POT PRE")
                        .advanced()
                        .providedGameAction(marcusAdvBrujahEnterCombat())
                        .actionModifier(marcusVitelSabbatBleedAura(true)));

        add(cards, CardBuilder.create("200917")
                        .name("Margaret Milliner (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom for nec pot pre"));

        add(cards, CardBuilder.create("200918")
                        .name("Margarite (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obt")
                        .providedGameAction(CryptCardHelpers.othersCanEnterCombatAction(
                                "200918", "Margarite", "Tzimisce")));

        add(cards, CardBuilder.create("200919")
                        .name("Marge Khan (G5)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for DEM OBF POT")
                        .blackHand());

        add(cards, CardBuilder.create("200920")
                        .name("Marguerite Foccart (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot CEL PRE"));
    }

    /**
     * Registers part 2 of CryptCardsMaToMe (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200921")
                        .name("Marguerite Foccart (G4 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("aus pot CEL PRE")
                        .advanced());

        add(cards, CardBuilder.create("201714")
                        .name("Mar\u00eda del Toro (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Barcelona")
                        .disciplines("DOM OBL POT"));

        add(cards, CardBuilder.create("201808")
                        .name("Maria Quit\u00e9ria (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .path("Cathari")
                        .disciplines("AUS CEL POT PRE")
                        .gameAction(GameActionDefinitionBuilder.create("201808:additional_strike")
                                .name("Maria Quit\u00e9ria: Gain 1 Limited Additional Strike")
                                .combat(CombatEffectDefinition.builder("201808:additional_strike_effect")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                        .initialUses(1)
                                        .limitedAdditionalStrike(true)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                                combat.addLimitedAdditionalStrike(subject.id());
                                                subject.set(Attributes.MARIA_ADDITIONAL_STRIKE_COMBAT_ID,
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
                                                        subject.optionalString(Attributes.MARIA_ADDITIONAL_STRIKE_COMBAT_ID)
                                                                .orElse(null)))
                                                .orElse(false))));

        add(cards, CardBuilder.create("200922")
                        .name("Maria Stone (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf pro FOR"));

        add(cards, CardBuilder.create("200923")
                        .name("Maria Stone (G3 ADV)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf pre pro spi FOR")
                        .advanced()
                        .sterile()
                        .strength(0)
                        .attributeEffect(mariaAdvMergedStrength())
                        .attributeEffect(mariaAdvMergedSpiritus()));

        add(cards, CardBuilder.create("201677")
                        .name("Marialena (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani DOM PRO")
                        .trigger(marialenaBlockedBurnTrigger()));

        add(cards, CardBuilder.create("200924")
                        .name("Mariana Gilbert (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel PRE"));

        add(cards, CardBuilder.create("200925")
                        .name("Marianna (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus nec DOM POT THA")
                        .attributeEffect(CryptCardHelpers.strengthVsClan(1, "Marianna", "Giovanni"))
                        .trigger(mariannaGiovanniPoolBurnTrigger()));

        add(cards, CardBuilder.create("200926")
                        .name("Mariano Pomposo (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel pot")
                        .blackHand());

        add(cards, CardBuilder.create("200927")
                        .name("Marie Faucigny (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Geneva")
                        .disciplines("dem tha AUS OBF")
                        .costModifier(marieFaucignyNonWeaponEquipDiscount())
                        .gameAction(marieFaucignyBurnForDodge()));

        add(cards, CardBuilder.create("200928")
                        .name("Marie-Pierre (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for nec THN")
                        .actionModifier(CryptCardHelpers.cannotBlockOlderVampires())
                        .trigger(mariePierreFollowupTrigger())
                        .providedGameAction(mariePierreFollowupCombat()));

        add(cards, CardBuilder.create("200930")
                        .name("Mariel St. John (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pro AUS FOR"));

        add(cards, CardBuilder.create("200929")
                        .name("Mariel, Lady Thunder (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus tha DOM OBF")
                        .trigger(marielPostCombatDamageTrigger())
                        .providedGameAction(marielEndCombatAbility()));

        add(cards, CardBuilder.create("200931")
                        .name("Marino Reymundo V\u00e1squez (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Barcelona")
                        .disciplines("ani AUS DOM NEC THA")
                        .bleed(2));

        add(cards, CardBuilder.create("200932")
                        .name("Mario Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec pot"));

        add(cards, CardBuilder.create("200934")
                        .name("Marion \"Teacher193\" Perks (G4)")
                        .type("Imbued")
                        .clan("Redeemer")
                        .capacity(4)
                        .group(4)
                        .disciplines("red jud"));

        add(cards, CardBuilder.create("200933")
                        .name("Marion French (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi"));

        add(cards, CardBuilder.create("200935")
                        .name("Maris Streck (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("ani dem dom AUS OBF")
                        .providedGameAction(marisBurnBloodForIntercept())
                        .gameAction(marisRearrangeTop5Action()));

        add(cards, CardBuilder.create("200936")
                        .name("Mark (G2)")
                        .type("Vampire")
                        .subtype("Torrance")
                        .clan("Blood Brother")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("for obf pot SAN")
                        .sterile()
                        .actionModifier(CryptCardHelpers.interceptOnActionKind(ActionKind.BLEED, 1)));

        add(cards, CardBuilder.create("200937")
                        .name("Mark Decker (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Milwaukee")
                        .disciplines("ani for obf pot CEL PRO")
                        .strength(2)
                        .attributeEffect(markDeckerWerewolfStrength()));

        add(cards, CardBuilder.create("200938")
                        .name("Marla Kenyon (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ser PRE"));

        add(cards, CardBuilder.create("200939")
                        .name("Marlena (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre POT")
                        .actionModifier(marlenaRecruitRule())
                        .trigger(marlenaRecruitUsedTrigger()));

        add(cards, CardBuilder.create("200940")
                        .name("Marlene, The Infernalist (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dem for tha AUS DOM"));

        add(cards, CardBuilder.create("200941")
                        .name("Marta (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dem"));

        add(cards, CardBuilder.create("200942")
                        .name("Marthe Dizier (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pro AUS CEL OBF PRE")
                        .blackHand()
                        .bleed(2)
                        .trigger(martheCombatCardTrigger())
                        .trigger(marthePromoteCombatCardsTrigger())
                        .providedGameAction(martheRecoverCombatCard()));

        add(cards, CardBuilder.create("200943")
                        .name("Martin Franckel (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha AUS")
                        .actionModifier(martinFranckelNoTremerePenalty()));

        add(cards, CardBuilder.create("201601")
                        .name("Martina Srnankova (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani FOR PRO")
                        .attributeEffect(intDeltaEffect(Attributes.INTERCEPT, 1, "Martina Srnankova",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                                .isPresent())));

        add(cards, CardBuilder.create("200944")
                        .name("Martino della Passaglia (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf DOM NEC POT")
                        .costModifier(martinoEquipmentDiscount()));

        add(cards, CardBuilder.create("200945")
                        .name("Marty Lechtansi (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani for DOM OBF POT")
                        .gameAction(oncePerCombatBloodPress("200945", "Marty Lechtansi", 1)));

        add(cards, CardBuilder.create("200946")
                        .name("Mary Anne Blaire (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("ani pot AUS DOM FOR PRE")
                        .providedGameAction(maryAnneAddUncontrolledBlood())
                        .actionModifier(maryAnneInnerCircleBleedAura()));

        add(cards, CardBuilder.create("200947")
                        .name("Mary Johnson (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for pre"));

        add(cards, CardBuilder.create("200948")
                        .name("Mary the Black (G2)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel obf pot DAI PRE")
                        .infernal()
                        .providedGameAction(maryTheBlackAggHandStrike()));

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
     * Registers part 3 of CryptCardsMaToMe (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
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
                        .disciplines("abo ANI POT PRE SER"));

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
                        .disciplines("obf AUS CEL POT QUI"));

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
                        .redList());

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
                        .providedGameAction(matteusBurnBloodForIntercept()));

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
                        .disciplines("pot AUS OBF OBT"));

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
                        .infernal());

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
                        .advanced());

        add(cards, CardBuilder.create("200972")
                        .name("Melisande (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("tha AUS CEL DOM PRE")
                        .providedGameAction(melisandeRound1AdditionalStrike()));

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
                        .combatModifier(oncePerCombatTreatAggravatedAsNormal(1))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "merrillTreatAggAsNormal", "Once each combat, treat 1 aggravated damage as normal")));
    }

    /**
     * Registers part 4 of CryptCardsMaToMe (1 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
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

/** Minion integer counter tracking seduction counters from {@code Makarios, The Seducer} ({@code 200899}). */
    public static final String MAKARIOS_SEDUCTION_COUNTERS = "makariosSeductionCounters";

/** Serialized vampire attribute flag granting {@code Marcel de Breau} ({@code 200909}) a +1 pool trigger after a Gehenna event. */
    private static final String MARCEL_POOL_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("marcelPoolReady");

/** Action integer bonus intercept granted by {@code Marciana Giovanni} ({@code 200913}) to {@link #MARCIANA_INTERCEPT_RECIPIENT}. */
    public static final String MARCIANA_INTERCEPT_BONUS = "marcianaInterceptBonus";

/** Action UUID attribute storing vampire who burned 1 blood via {@code Marciana Giovanni} ({@code 200913}). */
    public static final String MARCIANA_INTERCEPT_RECIPIENT = "marcianaInterceptRecipient";

/** Action UUID attribute storing vampire chosen by {@code Marciana Giovanni} ({@code 200913}) for +1 intercept. */
    private static final String MARCIANA_INTERCEPT_TARGET = "marcianaInterceptTarget";

/** Serialized vampire attribute storing comma-separated top-5 library card IDs peeked by {@code Maris Streck} ({@code 200935}). */
    public static final String MARIS_PEEKED_TOP5 = "marisPeekedTop5";

/** Serialized vampire attribute flag marking {@code Marlena} ({@code 200939}) used her 1 recruit ally action this turn. */
    private static final String MARLENA_RECRUIT_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("marlenaRecruitUsed");

/** Serialized CSV of combat card entity UUIDs played by {@code Marthe Dizier} ({@code 200942}) during the active combat. */
    private static final String MARTHE_COMBAT_CARDS = "martheCombatCards";

/** Serialized CSV of combat card entity UUIDs recoverable by {@code Marthe Dizier} after combat ends. */
    private static final String MARTHE_RECOVERABLE_CARDS = "martheRecoverableCards";

/** Serialized boolean marker on {@code Masika} tracking once-per-discard-phase unlock usage. */
    private static final String MASIKA_UNLOCKED_THIS_DISCARD =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("masikaUnlockedThisDiscard");

/** Serialized boolean marker on {@code Matasuntha} when eligible to gain 1 pool after combat. */
    private static final String MATASUNTHA_POOL_READY =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("matasunthaPoolReady");

/** Action attribute storing extra intercept gained by {@code Matteus} ({@code 200960}) for the current action. */
    private static final String MATTEUS_INTERCEPT_BONUS = "matteusInterceptBonus";

private static void armMariePierreIfSamediPair(Game game, View mp, View samediCand, View opposing) {
        UUID ctrlId = mp.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId != null
                && !mp.id().equals(samediCand.id())
                && ctrlId.equals(samediCand.optionalId(Attributes.CONTROLLER).orElse(null))
                && opposing.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && CardRequirements.hasClan("Samedi").test(game, samediCand)) {
            mp.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, opposing.id());
        }
    }

private static ActionModifier cannotBeBlockedBySeducedVampires() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, candidateBlocker)
                        && candidateBlocker.optionalInteger(MAKARIOS_SEDUCTION_COUNTERS, 0) > 0;
            }
        };
    }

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

private static List<UUID> findPreyVentrueOrBrujah(Game game, View makarios) {
        PlayerView ctrl = game.view().player(makarios.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Ventrue").test(game, v) || hasClan("Brujah").test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findReadyNonSabbatVampires(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> !CardRequirements.hasSect(Sect.SABBAT).test(game, v))
                .map(View::id)
                .toList();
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

private static boolean isWerewolf(View minion) {
        return minion.optionalCard()
                .map(card -> {
                    String subtype = card.get(Card.SUBTYPE);
                    if (subtype != null && subtype.toLowerCase(Locale.ROOT).contains("werewolf")) {
                        return true;
                    }
                    String name = card.name();
                    return name != null && name.toLowerCase(Locale.ROOT).contains("werewolf");
                })
                .orElse(false);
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

private static ActionModifier macAlisterOtherTremereAura() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return action.isDirected()
                        && !source.id().equals(blocker.id())
                        && CardRequirements.hasClan("Tremere").test(game, blocker)
                        && action.targetMinion().filter(t -> t.id().equals(source.id())).isPresent()
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the combat leave-ready trigger of {@code Madeleine Giovanni} ({@code 200897}): after
     * a minion in combat with Madeleine leaves the ready region, their controller burns 1 pool.
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition madeleineLeaveReadyBurnTrigger() {
        return TriggerDefinitionBuilder.create("200897:leave_ready_burn")
                .onMinionLeaveReady()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(madeleine -> {
                    if (madeleine.isContested()) {
                        return;
                    }
                    UUID leavingId = ctx.subjectId();
                    if (leavingId == null || leavingId.equals(madeleine.id())) {
                        return;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || !combat.isCombatant(madeleine.id()) || !combat.isCombatant(leavingId)) {
                        return;
                    }
                    UUID ctrlId = ctx.previousControllerId().orElse(null);
                    if (ctrlId == null && game.hasView(leavingId)) {
                        ctrlId = game.getView(leavingId).optionalId(Attributes.CONTROLLER).orElse(null);
                    }
                    if (ctrlId != null) {
                        PlayerView ctrl = game.view().player(ctrlId);
                        if (ctrl != null) {
                            StandardGameActions.payPool(game, ctrl, 1);
                        }
                    }
                }))
                .build();
    }

/**
     * Cost modifier for {@code Magdelena Schaefer} ({@code 200898}): strike cards requiring Blood
     * Sorcery ({@code [tha]}) cost Magdalena 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier magdelenaThaStrikeSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"200898".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card c = ctx.card();
            if (!"Combat".equalsIgnoreCase(c.get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (c.get(Disciplines.BLOOD_SORCERY) == null || c.get(Disciplines.BLOOD_SORCERY).isBlank()) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean isStrikeCard = ctx.game() != null && c.gameActions(ctx.game())
                    .anyMatch(ga -> ga.combatEffectDefinition()
                            .flatMap(CombatEffectDefinition::strikeDefinition)
                            .isPresent());
            return isStrikeCard ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the undirected action allowing a seduced vampire to burn a seduction counter placed
     * by {@code Makarios, The Seducer} ({@code 200899}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder makariosBurnSeductionCounter() {
        return GameActionDefinitionBuilder.create("200899:burn_seduction")
                .name("Burn Seduction Counter")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            int cur = actor.optionalInteger(MAKARIOS_SEDUCTION_COUNTERS, 0);
                            if (cur > 1) {
                                actor.set(MAKARIOS_SEDUCTION_COUNTERS, cur - 1);
                            } else {
                                actor.set(MAKARIOS_SEDUCTION_COUNTERS, (String) null);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && subject.optionalInteger(MAKARIOS_SEDUCTION_COUNTERS, 0) > 0));
    }

/**
     * Builds the directed seduction-counter action of {@code Makarios, The Seducer}
     * ({@code 200899}): put a seduction counter on a Ventrue or Brujah controlled by prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder makariosPutSeductionCounter() {
        return GameActionDefinitionBuilder.create("200899:put_seduction")
                .name("Makarios: Put Seduction Counter on Prey's Ventrue or Brujah (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> target.set(
                                        MAKARIOS_SEDUCTION_COUNTERS,
                                        target.optionalInteger(MAKARIOS_SEDUCTION_COUNTERS, 0) + 1))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(m -> findPreyVentrueOrBrujah(av.game(), m))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findPreyVentrueOrBrujah(game, subject).isEmpty()));
    }

private static ReferendumModifier maldavisAdvPrimogenCallerBonus() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return referendum.callingMinionId().filter(source.id()::equals).isPresent()
                        && !minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && minion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the vulnerability action provided by {@code Maldavis} ({@code 200903}): any ready
     * primogen can burn 1 blood from Maldavis as a +1 stealth directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder maldavisPrimogenBurnBlood() {
        String actionId = "200903:primogen_burn_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Maldavis: Burn 1 Blood from Maldavis (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(maldavis -> {
                            if (maldavis.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(maldavis, 1);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> "200903".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(allOf(
                        isVampire(),
                        (game, v) -> v != null && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN))
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && "200903".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))));
    }

private static ActionModifier maldavisTargetPrimogenPenalty() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasPrimogen = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN);
                return hasPrimogen ? -1 : 0;
            }
        };
    }

private static TriggerDefinitionBuilder marcelDeBreauGehennaEdgeTrigger() {
        return TriggerDefinitionBuilder.create("200909:gehenna_edge_pool")
                .name("Marcel de Breau: Arm Pool Gain on Gehenna Event With The Edge")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(marcel -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            if (playedCard == null || !playedCard.isGehenna()
                                    || context.gameActionType().orElse(null) != GameActionType.EVENT) {
                                return;
                            }
                            UUID edgeHolder = game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null);
                            if (edgeHolder != null
                                    && edgeHolder.equals(marcel.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                marcel.set(MARCEL_POOL_READY, true);
                            }
                        }));
    }

/**
     * Builds the Gehenna-event pool-gain ability of {@code Marcel de Breau} ({@code 200909}):
     * after a Gehenna event is played, if you hold The Edge, gain 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marcelGehennaPool() {
        return GameActionDefinitionBuilder.create("200909:gehenna_edge_pool")
                .name("Marcel de Breau: Gain 1 Pool After Gehenna Event (Requires The Edge)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(MARCEL_POOL_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(marcel -> {
                    marcel.set(MARCEL_POOL_READY, (String) null);
                    PlayerView ctrl = game.view().player(marcel.controllerId());
                    if (ctrl != null && ctrl.id().equals(
                            game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                }));
    }

/**
     * Cost modifier for {@code Marcellus} ({@code 200910}): while Marcellus is ready, political
     * actions cost Nosferatu 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier marcellusNosferatuPoliticalSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Political Action".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!CardRequirements.hasClan("Nosferatu").test(ctx.game(), ctx.payingMinion())) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean marcellusReady = ctx.game().views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && "200910".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            return marcellusReady ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the once-per-combat dodge ability of {@code Marcia Felicia Licinia}
     * ({@code 200912}): burn 1 blood to strike: dodge.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marciaBurnForDodge() {
        String actionId = "200912:dodge_ability";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Marcia Felicia Licinia: Burn 1 Blood to Strike: Dodge")
                .combat(CombatEffectDefinition.builder("200912:dodge_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200912:dodge", StrikeKind.DODGE)
                                .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isUsedInCombat(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(marcia -> {
                    StandardGameActions.payBlood(marcia, 1);
                    marcia.markUsedInCombat(actionId);
                }));
    }

private static ActionModifier marcianaBleedExtraBloodCheck() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id())
                        && action.actionKind() == ActionKind.BLEED
                        && actingMinion.optionalInteger(Attributes.BLOOD, 0) < 1
                        ? Optional.of("Bleed actions cost Marciana Giovanni 1 additional blood")
                        : Optional.empty();
            }
        };
    }

private static TriggerDefinitionBuilder marcianaBleedExtraBloodPayTrigger() {
        return TriggerDefinitionBuilder.create("200913:bleed_extra_blood")
                .name("Marciana Giovanni: Pay 1 Additional Blood on Successful Bleed")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(marciana -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context) && action != null
                                    && marciana.id().equals(action.actingMinionId())
                                    && action.actionKind() == ActionKind.BLEED
                                    && marciana.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(marciana, 1);
                            }
                        }));
    }

/**
     * Builds the action-window intercept-grant ability of {@code Marciana Giovanni, Investigator}
     * ({@code 200913}): during an action, lock Marciana and choose a non-Sabbat vampire to allow
     * that vampire to burn 1 blood to get {@code +1} intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marcianaGrantIntercept() {
        return GameActionDefinitionBuilder.create("200913:grant_intercept")
                .name("Marciana Giovanni: Lock to Allow Non-Sabbat Vampire +1 Intercept")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyNonSabbatVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction().isPresent()
                        && !findReadyNonSabbatVampires(game).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(marciana -> {
                    ActionView act = game.view().currentAction().orElse(null);
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (act == null || targetId == null) {
                        return;
                    }
                    marciana.set(Attributes.LOCKED, true);
                    act.set(MARCIANA_INTERCEPT_TARGET, targetId);
                }));
    }

/**
     * Builds the burn-1-blood-for-+1-intercept follow-up usable by the vampire chosen by
     * {@code Marciana Giovanni, Investigator} ({@code 200913}) during the current action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marcianaUseIntercept() {
        return GameActionDefinitionBuilder.create("200913:use_intercept")
                .name("Marciana Giovanni Grant: Burn 1 Blood for +1 Intercept")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            return act != null
                                    && act.optionalId(MARCIANA_INTERCEPT_TARGET)
                                            .map(subject.id()::equals)
                                            .orElse(false);
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    ActionView act = game.view().currentAction().orElse(null);
                    if (act == null || vamp.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(vamp, 1);
                    act.set(MARCIANA_INTERCEPT_RECIPIENT, vamp.id());
                    act.set(MARCIANA_INTERCEPT_BONUS,
                            act.optionalInteger(MARCIANA_INTERCEPT_BONUS, 0) + 1);
                    act.set(MARCIANA_INTERCEPT_TARGET, (UUID) null);
                }));
    }

/**
     * Builds the vulnerability action provided by {@code Marcus Vitel (ADV)} ({@code 200916}): any
     * Brujah can enter combat with Marcus as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marcusAdvBrujahEnterCombat() {
        String actionId = "200916:brujah_enter_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Marcus Vitel (ADV): Brujah Enter Combat with Marcus")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> "200916".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(allOf(isVampire(), CardRequirements.hasClan("Brujah")))
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && "200916".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))));
    }

/**
     * Builds the retainer-burning action of {@code Marcus Vitel} ({@code 200915}): burn a retainer
     * as a +1 stealth directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marcusVitelBurnRetainerAction() {
        String actionId = "200915:burn_retainer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Marcus Vitel: Burn a Retainer (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetCard()
                                .filter(View::isInPlay)
                                .ifPresent(retainer -> retainer.burn(Region.ASH_HEAP))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.game().views()
                                .filter(View::isInPlay)
                                .filter(v -> !v.isContested())
                                .filter(v -> v.optionalCard()
                                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> game.views().anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && v.optionalCard()
                                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false))));
    }

private static ActionModifier marcusVitelSabbatBleedAura(boolean advancedMerged) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    return 0;
                }
                if (advancedMerged) {
                    if (!source.optionalBoolean(Attributes.MERGED, false)
                            || !CardRequirements.hasSect(Sect.SABBAT).test(game, source)) {
                        return 0;
                    }
                } else {
                    if (source.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                            || source.enumValue(Attributes.TITLE, Title.class, null).value() != Title.PRINCE) {
                        return 0;
                    }
                }
                UUID actorCtrl = actingMinion.controllerId();
                if (actorCtrl == null || !actorCtrl.equals(source.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return 0;
                }
                if (!CardRequirements.isVampire().test(game, actingMinion)
                        || !CardRequirements.hasSect(Sect.SABBAT).test(game, actingMinion)) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean targetHasCamarilla = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, v));
                return targetHasCamarilla ? 1 : 0;
            }
        };
    }

/**
     * Builds the {@code [MERGED]} superior Spiritus {@code [SPI]} effect of {@code Maria Stone
     * (ADV)} ({@code 200923}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect mariaAdvMergedSpiritus() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Disciplines.SPIRITUS;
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
                return (value != null ? value : Value.of(DisciplineLevel.INFERIOR.toString()))
                        .alter(DisciplineLevel.SUPERIOR.toString(), "Maria Stone (ADV) [MERGED: superior SPI]");
            }
        };
    }

/**
     * Builds the {@code [MERGED]} strength restoration effect of {@code Maria Stone (ADV)}
     * ({@code 200923}): removes the {@code -1} strength penalty from her special text.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect mariaAdvMergedStrength() {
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
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 0;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Maria Stone (ADV) [MERGED: no -1 strength]");
            }
        };
    }

private static TriggerDefinitionBuilder marialenaBlockedBurnTrigger() {
        return TriggerDefinitionBuilder.create("201677:blocked_burn")
                .name("Marialena: Burn 1 Blood When Blocked")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(marialena -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action != null && marialena.id().equals(action.actingMinionId())) {
                                int blood = marialena.optionalInteger(Attributes.BLOOD, 0);
                                if (blood > 0) {
                                    marialena.set(Attributes.BLOOD, blood - 1);
                                    game.view().appendCurrentActionLogDetail(
                                            "Marialena burns 1 blood before block resolution");
                                }
                            }
                        }));
    }

/**
     * Builds the once-per-combat dodge ability of {@code Marie Faucigny} ({@code 200927}): burn 1
     * blood to strike: dodge.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marieFaucignyBurnForDodge() {
        String actionId = "200927:dodge_ability";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Marie Faucigny: Burn 1 Blood to Strike: Dodge")
                .combat(CombatEffectDefinition.builder("200927:dodge_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200927:dodge", StrikeKind.DODGE)
                                .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isUsedInCombat(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(marie -> {
                    StandardGameActions.payBlood(marie, 1);
                    marie.markUsedInCombat(actionId);
                }));
    }

/**
     * Builds the non-weapon equipment discount of {@code Marie Faucigny} ({@code 200927}):
     * non-weapon equipment (including equipment locations per LSJ 20080109) cost her 1 less blood
     * or pool to equip.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier marieFaucignyNonWeaponEquipDiscount() {
        return context -> {
            if (context == null || context.card() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !"200927".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card card = context.card();
            String type = card.get(Card.TYPE);
            boolean isEquipment = type != null && type.toLowerCase(java.util.Locale.ROOT).contains("equipment");
            if (!isEquipment || card.weaponDefinition().isPresent()) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (context.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the post-combat follow-up ability of {@code Marie-Pierre} ({@code 200928}): lock
     * Marie-Pierre after a combat involving another controlled Samedi to enter combat with the
     * opposing minion.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder mariePierreFollowupCombat() {
        return GameActionDefinitionBuilder.create("200928:followup_combat")
                .name("Marie-Pierre: Lock to Enter Combat with Opposing Minion")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat().isEmpty()
                        && provider.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(opp -> opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(mp -> {
                    UUID oppId = mp.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET).orElse(null);
                    mp.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, (UUID) null);
                    if (oppId != null && game.hasView(oppId)) {
                        mp.set(Attributes.LOCKED, true);
                        CombatView.createStandalone(game, mp.id(), oppId);
                    }
                }));
    }

private static TriggerDefinitionBuilder mariePierreFollowupTrigger() {
        return TriggerDefinitionBuilder.create("200928:post_combat_samedi_followup")
                .name("Marie-Pierre: Arm Follow-Up Combat After Friendly Samedi Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(mp -> {
                            UUID actingId = context.actingMinionId().orElse(null);
                            UUID defendingId = context.defendingMinionId().orElse(null);
                            if (actingId == null || defendingId == null
                                    || !game.hasView(actingId) || !game.hasView(defendingId)) {
                                return;
                            }
                            View m1 = game.getView(actingId);
                            View m2 = game.getView(defendingId);
                            armMariePierreIfSamediPair(game, mp, m1, m2);
                            armMariePierreIfSamediPair(game, mp, m2, m1);
                        }));
    }

/**
     * Builds the combat-ending ability of {@code Mariel, Lady Thunder} ({@code 200929}): before
     * range in a combat not involving Mariel, lock Mariel (even in torpor) to end that combat and
     * inflict 1 unpreventable damage on each combatant and their retainers after combat ends.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marielEndCombatAbility() {
        return GameActionDefinitionBuilder.create("200929:end_combat")
                .name("Mariel, Lady Thunder: Lock to End Combat and Inflict 1 Post-Combat Damage")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE)
                                .filter(c -> !c.isCombatant(provider.id()))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(mariel -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            mariel.set(Attributes.LOCKED, true);
                            combat.set(Attributes.MARIEL_DAMAGE_AFTER_COMBAT, true);
                            combat.enterEndOfCombat();
                        })));
    }

private static TriggerDefinitionBuilder marielPostCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("200929:post_combat_damage")
                .name("Mariel, Lady Thunder: 1 Damage to Each Combatant and Retainer After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(mariel -> {
                            if (!context.marielPostCombatDamage()) {
                                return;
                            }
                            UUID actingId = context.actingMinionId().orElse(null);
                            UUID defendingId = context.defendingMinionId().orElse(null);
                            for (UUID cid : List.of(actingId, defendingId)) {
                                if (cid == null || !game.hasView(cid)) {
                                    continue;
                                }
                                View combatant = game.getView(cid);
                                if (!combatant.isInPlay()) {
                                    continue;
                                }
                                for (View att : List.copyOf(combatant.attachedViews())) {
                                    if (att.isInPlay() && att.optionalCard()
                                            .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                            .orElse(false)) {
                                        int life = att.optionalInteger(Attributes.LIFE, 0) - 1;
                                        if (life <= 0) {
                                            att.burn(Region.ASH_HEAP);
                                        } else {
                                            att.set(Attributes.LIFE, life);
                                        }
                                    }
                                }
                                if (CardRequirements.isVampire().test(game, combatant)) {
                                    int blood = combatant.optionalInteger(Attributes.BLOOD, 0);
                                    if (blood >= 1) {
                                        combatant.set(Attributes.BLOOD, blood - 1);
                                    } else if (combatant.optionalEnum(Attributes.REGION, Region.class, null)
                                            == Region.READY) {
                                        game.queue().push(Events.changeMinionRegion(
                                                combatant.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                                    }
                                } else {
                                    int life = combatant.optionalInteger(Attributes.LIFE, 0) - 1;
                                    if (life <= 0) {
                                        combatant.burn(Region.ASH_HEAP);
                                    } else {
                                        combatant.set(Attributes.LIFE, life);
                                    }
                                }
                            }
                        }));
    }

/**
     * Builds the repeatable intercept-granting ability of {@code Maris Streck} ({@code 200935}):
     * burn 1 blood (even while locked) to give a blocking minion {@code +1} intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marisBurnBloodForIntercept() {
        return GameActionDefinitionBuilder.create("200935:burn_for_intercept")
                .name("Maris Streck: Burn 1 Blood to Give Blocking Minion +1 Intercept")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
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
                    return action != null
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && action.stealth() > action.intercept();
                })
                .evaluate((game, av) -> av.provider().ifPresent(maris -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (maris.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(maris, 1);
                                action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            }
                        })));
    }

/**
     * Builds the library-rearranging action of {@code Maris Streck} ({@code 200935}): +1 stealth
     * undirected action to look at and rearrange the top 5 cards of your library (placing the
     * selected card from the top 5 on top of the library).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marisRearrangeTop5Action() {
        String actionId = "200935:rearrange_top5";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Maris Streck: Look at and Rearrange Top 5 Cards of Library (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(maris -> {
                            PlayerView ctrl = game.view().player(maris.controllerId());
                            if (ctrl == null || ctrl.library().isEmpty()) {
                                return;
                            }
                            List<CardView> lib = new ArrayList<>(ctrl.library());
                            int topCount = Math.min(5, lib.size());
                            List<CardView> topCards = new ArrayList<>(lib.subList(0, topCount));
                            String peeked = topCards.stream()
                                    .map(c -> c.id().toString())
                                    .reduce((a, b) -> a + "," + b)
                                    .orElse("");
                            maris.set(MARIS_PEEKED_TOP5, peeked);
                            UUID chosenTop = action.targetCard().map(View::id).orElse(null);
                            if (chosenTop != null) {
                                int foundIdx = -1;
                                for (int i = 0; i < topCards.size(); i++) {
                                    if (chosenTop.equals(topCards.get(i).id())) {
                                        foundIdx = i;
                                        break;
                                    }
                                }
                                if (foundIdx > 0) {
                                    CardView chosen = topCards.remove(foundIdx);
                                    topCards.addFirst(chosen);
                                    for (int i = 0; i < topCards.size(); i++) {
                                        topCards.get(i).set(Attributes.INDEX, i);
                                    }
                                    ctrl.reconcile();
                                }
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.subject().map(maris -> {
                            PlayerView ctrl = av.game().view().player(maris.controllerId());
                            if (ctrl == null) {
                                return List.<UUID>of();
                            }
                            return ctrl.library().stream().limit(5).map(CardView::id).toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null && !ctrl.library().isEmpty();
                        }));
    }

/**
     * Builds the conditional {@code +1} strength bonus of {@code Mark Decker} ({@code 200937}) in
     * combat with a werewolf.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect markDeckerWerewolfStrength() {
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
                if (!isWerewolf(opp)) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Mark Decker (+1 strength vs werewolf)");
            }
        };
    }

private static ActionModifier marlenaRecruitRule() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (source.id().equals(actingMinion.id())
                        && ActionModifier.isRecruitAllyAction(game, action)
                        && actingMinion.optionalBoolean(MARLENA_RECRUIT_USED, false)) {
                    return Optional.of("Marlena can perform only 1 recruit ally action each turn");
                }
                return Optional.empty();
            }

            @Override
            public boolean shouldSkipActorLock(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && ActionModifier.isRecruitAllyAction(game, action);
            }
        };
    }

private static TriggerDefinitionBuilder marlenaRecruitUsedTrigger() {
        return TriggerDefinitionBuilder.create("200939:record_recruit_used")
                .name("Marlena: Record Recruit Ally Action Used This Turn")
                .onActionDeclared()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(marlena -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action != null && ActionModifier.isRecruitAllyAction(game, action)) {
                                marlena.set(MARLENA_RECRUIT_USED, true);
                            }
                        }));
    }

private static TriggerDefinitionBuilder martheCombatCardTrigger() {
        return TriggerDefinitionBuilder.create("200942:track_combat_cards")
                .name("Marthe Dizier: Track Cards Played During Combat")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(marthe -> {
                            UUID playedCardEntityId = context.subjectId();
                            if (playedCardEntityId == null
                                    || game.view().currentCombat().isEmpty()
                                    || !context.playingMinionId().filter(marthe.id()::equals).isPresent()) {
                                return;
                            }
                            CryptCardHelpers.appendCardId(
                                    marthe, MARTHE_COMBAT_CARDS, playedCardEntityId);
                        }));
    }

private static TriggerDefinitionBuilder marthePromoteCombatCardsTrigger() {
        return TriggerDefinitionBuilder.create("200942:promote_combat_cards")
                .name("Marthe Dizier: Make Played Combat Cards Recoverable After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(marthe -> {
                    if (CryptCardHelpers.opposingCombatant(game, marthe, context) == null) {
                        return;
                    }
                    String played = marthe.optionalString(MARTHE_COMBAT_CARDS).orElse("");
                    marthe.set(MARTHE_COMBAT_CARDS, (String) null);
                    if (!played.isBlank()) {
                        marthe.set(MARTHE_RECOVERABLE_CARDS, played);
                    }
                }));
    }

/**
     * Builds the post-combat card recovery ability of {@code Marthe Dizier} ({@code 200942}): when
     * a combat involving Marthe ends, burn 1 blood to move a card she played during that combat
     * from controller's ash heap to controller's hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder martheRecoverCombatCard() {
        return GameActionDefinitionBuilder.create("200942:recover_combat_card")
                .name("Marthe Dizier: Burn 1 Blood to Move a Combat Card She Played from Ash Heap to Hand")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.provider()
                                .map(m -> CryptCardHelpers.findRecoverableCardsInAshHeap(av.game(), m, MARTHE_RECOVERABLE_CARDS))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat().isEmpty()
                        && !CryptCardHelpers.findRecoverableCardsInAshHeap(game, provider, MARTHE_RECOVERABLE_CARDS).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(marthe -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(card -> {
                            PlayerView ctrl = game.view().player(marthe.controllerId());
                            if (ctrl == null
                                    || marthe.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            StandardGameActions.payBlood(marthe, 1);
                            card.set(Attributes.INDEX, ctrl.hand().size());
                            card.moveTo(Region.HAND);
                            marthe.set(MARTHE_RECOVERABLE_CARDS, (String) null);
                            ctrl.reconcile();
                        })));
    }

private static ActionModifier martinFranckelNoTremerePenalty() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasTremere = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasAnyClan("Tremere", "Tremere antitribu").test(game, v));
                return hasTremere ? 0 : -1;
            }
        };
    }

/**
     * Builds the equipment discount of {@code Martino della Passaglia} ({@code 200944}): equipment
     * costs Martino 1 fewer blood or pool to equip.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier martinoEquipmentDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"200944".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Equipment".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the uncontrolled blood-addition action of {@code Mary Anne Blaire} ({@code 200946}):
     * add 2 blood to a vampire in your uncontrolled region as a +1 stealth action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder maryAnneAddUncontrolledBlood() {
        String actionId = "200946:add_uncontrolled_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Mary Anne Blaire: Add 2 Blood to Uncontrolled Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetCard().ifPresent(uncontrolled -> {
                            if (uncontrolled.optionalEnum(Attributes.REGION, Region.class, null)
                                    == Region.UNCONTROLLED) {
                                uncontrolled.set(Attributes.BLOOD,
                                        uncontrolled.optionalInteger(Attributes.BLOOD, 0) + 2);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .uncontrolled().stream()
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !game.view().player(actor.controllerId()).uncontrolled().isEmpty()));
    }

private static ActionModifier maryAnneInnerCircleBleedAura() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && CardRequirements.isVampire().test(game, actingMinion)
                        && !actingMinion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && actingMinion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.INNER_CIRCLE
                        ? -2
                        : 0;
            }
        };
    }

/**
     * Builds the once-per-round aggravated-hand-strike ability of {@code Mary the Black}
     * ({@code 200948}): once each round, burn 1 blood to make the damage from her hand strikes
     * aggravated that round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder maryTheBlackAggHandStrike() {
        return GameActionDefinitionBuilder.create("200948:agg_hand_strike")
                .name("Mary the Black: Burn 1 Blood for Aggravated Hand Strikes This Round")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || !combat.isCombatant(provider.id())
                            || (combat.step() != CombatStep.BEFORE_STRIKES
                                    && combat.step() != CombatStep.CHOOSE_STRIKES)) {
                        return false;
                    }
                    return combat.attachedEffects().stream().noneMatch(e ->
                            StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE.equals(e.definition().id())
                                    && provider.id().equals(e.subjectId().orElse(null)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(mary -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            if (mary.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(mary, 1);
                                combat.attachEffect(
                                        StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE,
                                        mary.id(),
                                        mary.id(),
                                        mary.optionalString(Attributes.CARD_ID).orElse(null));
                            }
                        })));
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
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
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
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                .filter(a -> a.stealth() > a.intercept())
                                .filter(a -> a.blockingMinion()
                                        .map(b -> subject.id().equals(b.controllerId()))
                                        .orElse(false))
                                .filter(a -> !a.id().toString().equals(
                                        provider.optionalString("usedAction:" + actionId).orElse(null)))
                                .isPresent()
                        && game.view().player(subject.id()).hand().stream()
                                .anyMatch(c -> c.optionalCard()
                                        .map(card -> card.get(Card.TYPE) != null
                                                && card.get(Card.TYPE).contains("Political Action"))
                                        .orElse(false)))
                .evaluate((game, av) -> av.provider().ifPresent(masika -> {
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(card -> {
                                card.moveTo(Region.ASH_HEAP);
                                game.view().player(masika.controllerId()).reconcile();
                            });
                    game.view().currentAction().ifPresent(action -> {
                        action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                        masika.set("usedAction:" + actionId, action.id().toString());
                    });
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
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && !provider.optionalBoolean(MASIKA_UNLOCKED_THIS_DISCARD, false)
                        && game.view().phase() == Phase.DISCARD
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(masika -> {
                    masika.set(Attributes.LOCKED, false);
                    masika.set(MASIKA_UNLOCKED_THIS_DISCARD, true);
                }));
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
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(MATASUNTHA_POOL_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(matasuntha -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl != null && !ctrl.isOusted()) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                    matasuntha.set(MATASUNTHA_POOL_READY, (String) null);
                }));
    }

private static TriggerDefinitionBuilder matasunthaPoolTrigger() {
        return CryptCardHelpers.readyOpponentNotReadyFlagTrigger(
                "200956", "Matasuntha", MATASUNTHA_POOL_READY, false);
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
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            StandardGameActions.payBlood(actor, 1);
                            actor.set(Card.BLACK_HAND, "true");
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        hasSect(Sect.SABBAT),
                        (game, subject) -> subject != null
                                && !Boolean.parseBoolean(subject.get(Card.BLACK_HAND))));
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
                    || ctx.payingMinion().isContested()
                    || !"200960".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Action".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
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
     * a political action.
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
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null
                                    || act.actionKind() != net.vekn.vtes.enums.ActionKind.POLITICAL) {
                                return false;
                            }
                            return act.actingMinion()
                                    .filter(actor -> hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT)
                                            .test(game, actor))
                                    .isPresent();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(matteus -> {
                    ActionView act = game.view().currentAction().orElse(null);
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
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.MASTER).test(game, subject)
                        && isActivePlayer().test(game, subject)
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
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingPlayer() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Master".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!ctx.payingPlayer().optionalBoolean(Attributes.MATTHEW_MASTER_DISCOUNT_READY, false)) {
                return CostModifier.CostDelta.ZERO;
            }
            return ctx.basePoolCost() > 0 ? CostModifier.CostDelta.pool(-1) : CostModifier.CostDelta.ZERO;
        };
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
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && action.intercept() >= action.stealth()
                            && ActionModifier.actionRequiresDiscipline(game, action, Disciplines.PRESENCE);
                })
                .evaluate((game, av) -> av.provider().ifPresent(maxwell -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (maxwell.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(maxwell, 1);
                                maxwell.markUsedThisTurn(actionId);
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            }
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
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES,
                                CombatStep.GAIN_ADDITIONAL_STRIKE)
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
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombat(actionId)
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
                .modifier(ActionEffectDefinition.modifier()
                        .delta(Attributes.INTERCEPT, -2, "M\u00e9lusine d'Anjou (-2 intercept)"))
                .assignable(isVampire())
                .usable(allOf(isReady(), canPayBlood(1), canGainStealth()))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || subject == null || !provider.id().equals(subject.id())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || !provider.id().equals(action.actingMinionId())) {
                        return false;
                    }
                    View blocker = action.blockingMinion().orElse(null);
                    if (blocker == null || !isVampire().test(game, blocker)) {
                        return false;
                    }
                    return blocker.integerValue(Attributes.CAPACITY, 0).value()
                            < provider.integerValue(Attributes.CAPACITY, 0).value();
                })
                .evaluate((game, av) -> av.provider().ifPresent(melusine -> StandardGameActions.payBlood(melusine, 1)));
    }

/**
     * Builds the Helena blood discount of {@code Menele (ADV)} ({@code 200976}): while
     * {@code Helena} ({@code 200586} or {@code 200587}) is ready, minion cards cost Menele 1 fewer
     * blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier meneleHelenaBloodDiscount() {
        return context -> {
            if (context == null || context.game() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !"200976".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))
                    || context.actionType() == GameActionType.MASTER
                    || (context.baseBloodCost() + context.variableBloodCost()) <= 0) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean helenaReady = context.game().views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && ("200586".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                    || "200587".equals(v.optionalString(Attributes.CARD_ID).orElse(null))));
            return helenaReady ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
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
                            if (CardRequirements.isVampire().test(game, opp)) {
                                int stolen = Math.min(2, opp.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    StandardGameActions.payBlood(opp, stolen);
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            } else {
                                int curLife = opp.optionalInteger(Attributes.LIFE, 0);
                                int stolen = Math.min(2, curLife);
                                if (stolen > 0) {
                                    int rem = curLife - stolen;
                                    if (rem <= 0) {
                                        opp.burn(Region.ASH_HEAP);
                                    } else {
                                        opp.set(Attributes.LIFE, rem);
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
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !findYoungerUncontrolledVampires(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(menele -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (menele.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                StandardGameActions.payBlood(menele, 2);
                                menele.markUsedThisTurn(actionId);
                                target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 2);
                            }
                        })));
    }

/**
     * Builds an innate combat ability burning {@code bloodCost} blood once per combat to gain
     * 1 optional press (e.g. {@code Marty Lechtansi}).
     *
     * @param cardId    vampire KRCG card ID
     * @param vampName  vampire display name
     * @param bloodCost blood burned to gain the press
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder oncePerCombatBloodPress(
            String cardId, String vampName, int bloodCost) {
        String actionId = cardId + ":press_ability";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for 1 Press")
                .combat(CombatEffectDefinition.builder(actionId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder(cardId + ":press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .variableBloodCost((game, av) -> bloodCost)
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.PRESS),
                        canPayBlood(bloodCost),
                        (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .map(c -> !c.id().toString().equals(
                                                subject.optionalString("usedCombat:" + actionId).orElse(null)))
                                        .orElse(false)))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> game.view().currentCombat()
                        .ifPresent(c -> vamp.set("usedCombat:" + actionId, c.id().toString()))));
    }

private static CombatModifier oncePerCombatTreatAggravatedAsNormal(int amount) {
        return new CombatModifier() {
            @Override
            public int aggravatedConvertedToNormal(
                    Game game, CombatView combat, View source, View target, int remainingAgg) {
                if (!source.id().equals(target.id())
                        || combat.optionalBoolean(Attributes.MERRILL_AGG_TREATED_NORMAL, false)) {
                    return 0;
                }
                combat.set(Attributes.MERRILL_AGG_TREATED_NORMAL, true);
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
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && isActivePlayer().test(game, subject)
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                        && game.views().anyMatch(v -> isReadyControlledAnarch(game, subject.id(), v)))
                .evaluate((game, av) -> av.provider().ifPresent(medic -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(anarch -> {
                            game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                            StandardGameActions.gainBloodCapped(anarch, 1);
                        })));
    }
}
