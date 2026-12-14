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
import net.vekn.vtes.enums.ReferendumState;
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
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isMonster;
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
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsMaToMar, 67 cards).
 */
public final class CryptCardsMaToMar {

    private CryptCardsMaToMar() {
    }

    /**
     * Registers part 1 of CryptCardsMaToMar (35 cards).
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
                                    if (provider == null || provider.isAnyContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !provider.controllerId().equals(subject.id())
                                            || !subject.id().equals(game.view().activePlayerId())
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                            || game.view().currentWindow() == GameWindow.PAY_COST
                                            || game.view().currentGameAction().isPresent()
                                            || game.view().currentCombat().isPresent()) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.MAILA_STEALTH_ROUND, -1) == round) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null
                                            || !subject.id().equals(action.actingPlayerId())
                                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                                            || action.state() != ActionState.BLOCK_ATTEMPT
                                            || action.blockingMinionId().isEmpty()
                                            || action.intercept() < action.stealth()
                                            || !canGainStealth().test(game, action.actingMinion())) {
                                        return false;
                                    }
                                    return hasMatchingHandCard(game, subject.id(),
                                            card -> card.get(Card.TYPE) != null
                                                    && card.get(Card.TYPE).contains("Political Action"));
                                })
                                .argument(matchingHandCardArgument(
                                        card -> card.get(Card.TYPE) != null
                                                && card.get(Card.TYPE).contains("Political Action")))
                                .evaluate((game, actionView) -> {
                                    View provider = actionView.provider().orElse(null);
                                    ActionView action = game.view().mandatoryCurrentAction();
                                    if (provider == null || action == null) {
                                        return;
                                    }
                                    PlayerView ctrl = game.view().player(provider.controllerId());
                                    actionView.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .ifPresent(cardId -> {
                                                if (ctrl != null) {
                                                    ctrl.discardCard(cardId);
                                                    if (ctrl.hand().size() < ctrl.effectiveHandSize()
                                                            && !ctrl.library().isEmpty()) {
                                                        game.queue().push(Events.drawToHandsize(ctrl.id()));
                                                    }
                                                }
                                            });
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
                        .gameAction(makariosPutSeductionCounter())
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
                        .disciplines("obf AUS CEL PRE PRO")
                        .gameAction(malabrancaStealPoolAction()));

        add(cards, CardBuilder.create("200901")
                        .name("Malachai (G6)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pot pre VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR));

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
                        .disciplines("pre AUS DOM THA VIC")
                        .gameAction(malgorzataUncontrolledSacrificeAction()));

        add(cards, CardBuilder.create("200906")
                        .name("Mamadou Keita (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("aus pot pre vic CEL")
                        .gameAction(mamadouDamageReferendumAction()));

        add(cards, CardBuilder.create("200907")
                        .name("Maman Boumba (G4)")
                        .type("Imbued")
                        .clan("Martyr")
                        .capacity(4)
                        .group(4)
                        .disciplines("inn mar")
                        .gameAction(mamanBoumbaBurnConvictionForVotes())
                        .providedGameAction(mamanBoumbaLockEndMonsterCombat()));

        add(cards, CardBuilder.create("200908")
                        .name("Mambo Jeanne (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("FOR NEC OBF THN")
                        .bleed(2)
                        .combatModifier(mamboJeanneEnvironmentalDamage()));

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
                        .disciplines("ANI CEL PRO"));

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
                        .costModifier(marcellusNosferatuPoliticalSurcharge())
                        .actionModifier(marcellusNosferatuInnatePoliticalRule())
                        .trigger(marcellusNosferatuInnatePoliticalPay()));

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
                                .use()
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> {
                                    if (subject == null || subject.isAnyContested()
                                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                            || game.view().currentWindow() == GameWindow.PAY_COST
                                            || game.view().currentGameAction().isPresent()
                                            || game.view().currentCombat().isPresent()) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null || action.actionKind() != ActionKind.BLEED
                                            || !subject.id().equals(action.actingMinionId())
                                            || (action.state() != ActionState.DECLARED
                                                    && action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                                    && action.state() != ActionState.MODIFY_ACTION
                                                    && action.state() != ActionState.SELECT_BLOCKERS
                                                    && action.state() != ActionState.BLOCK_ATTEMPT
                                                    && action.state() != ActionState.BLOCKS_DECLINED)
                                            || !Optional.of(subject.controllerId()).equals(action.impulsePlayerId())
                                            || action.id().toString().equals(
                                                    subject.optionalString("usedAction:201722:bleed_bonus").orElse(null))) {
                                        return false;
                                    }
                                    UUID ctrlId = subject.controllerId();
                                    return game.views()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.ASH_HEAP)
                                            .filter(v -> ctrlId.equals(v.ownerId()))
                                            .count() >= 7;
                                })
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                        .regions(Region.ASH_HEAP)
                                        .selections(7, 7)
                                        .candidates(av -> {
                                            UUID ctrlId = av.controllerId();
                                            return av.game().views()
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                            == Region.ASH_HEAP)
                                                    .filter(v -> ctrlId.equals(v.ownerId()))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build()
                                        .withDescription("Choose 7 cards in your ash heap to remove from the game"))
                                .evaluate((game, av) -> av.subject().ifPresent(liliana -> {
                                    ActionView action = game.view().mandatoryCurrentAction();
                                    UUID ctrlId = liliana.controllerId();
                                    String raw = av.optionalString(Attributes.TARGET_CARD).orElse("");
                                    List<View> chosen = new ArrayList<>();
                                    for (String part : raw.split(",")) {
                                        if (!part.isBlank()) {
                                            UUID cardId = UUID.fromString(part.trim());
                                            if (game.hasView(cardId)) {
                                                View v = game.getView(cardId);
                                                if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                        && ctrlId.equals(v.ownerId())) {
                                                    chosen.add(v);
                                                }
                                            }
                                        }
                                    }
                                    if (chosen.size() < 7) {
                                        return;
                                    }
                                    for (View v : chosen) {
                                        v.moveTo(Region.REMOVED);
                                    }
                                    action.set(Attributes.BLEED_AMOUNT,
                                            action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                    liliana.set("usedAction:201722:bleed_bonus", action.id().toString());
                                    game.reconcile();
                                }))));

        add(cards, CardBuilder.create("200912")
                        .name("Marcia Felicia Licinia (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dom ANI CHI FOR THA")
                        .gameAction(marciaBurnForDodge()));

        add(cards, CardBuilder.create("200913")
                        .name("Marciana Giovanni, Investigator (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom")
                        .costModifier(marcianaBleedCardExtraBlood())
                        .actionModifier(marcianaBleedExtraBloodCheck())
                        .trigger(marcianaBleedExtraBloodPayTrigger())
                        .providedGameAction(marcianaGrantIntercept())
                        .gameAction(marcianaUseIntercept("200913:use_intercept_self"))
                        .providedGameAction(marcianaUseIntercept("200913:use_intercept")));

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
                        .disciplines("ani AUS CEL PRE")
                        .trigger(marcosBelegradPreResolveBurn()));

        add(cards, CardBuilder.create("200915")
                        .name("Marcus Vitel (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Washington, D.C.")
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
                        .providedGameAction(CryptCardHelpers.othersCanEnterCombatAction(
                                "200916", "Marcus Vitel (ADV)", "Brujah"))
                        .actionModifier(marcusVitelSabbatBleedAura(true)));

        add(cards, CardBuilder.create("200917")
                        .name("Margaret Milliner (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom for nec pot pre")
                        .actionModifier(margaretFrancisBleedBonus())
                        .costModifier(CryptCardHelpers.selfDisciplineBloodDelta("200917", Disciplines.FORTITUDE, 1)));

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
                        .disciplines("aus pot CEL PRE")
                        .actionModifier(CryptCardHelpers.interceptOnActionKind(ActionKind.POLITICAL, 1)));
    }

    /**
     * Registers part 2 of CryptCardsMaToMar (32 cards).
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
                        .advanced()
                        .attributeEffect(CryptCardHelpers.combatStrengthDelta(
                                1,
                                "Marguerite Foccart (ADV): +1 strength vs titled vampire",
                                (game, combat, host, opp) -> opp != null
                                        && CardRequirements.isVampire().test(game, opp)
                                        && CardRequirements.isTitled().test(game, opp)))
                        .attributeEffect(intDeltaEffect(
                                Attributes.STRENGTH,
                                1,
                                "Marguerite Foccart (ADV) [MERGED]",
                                host -> host.isInPlay()
                                        && !host.isAnyContested()
                                        && host.optionalBoolean(Attributes.MERGED, false))));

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
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "marialenaBlockedBurn", "If blocked, burns 1 blood before block resolution")));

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
                        .disciplines("red jud")
                        .combatEffect(CryptCardHelpers.optionalPressEachCombat("200934")));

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
                        .gameAction(marisRearrangeTop5Action())
                        .providedGameAction(marisCompleteRearrangeTop5()));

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
                        .disciplines("aus dem")
                        .trigger(martaDiablerieTrigger())
                        .providedGameAction(martaGainBloodAfterDiablerie()));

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
                        .combatEffect(martyLechtansiPressEffect()));

        add(cards, CardBuilder.create("200946")
                        .name("Mary Anne Blaire (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("ani pot AUS DOM FOR PRE")
                        .gameAction(maryAnneAddUncontrolledBlood())
                        .actionModifier(maryAnneInnerCircleBleedAura()));

        add(cards, CardBuilder.create("200947")
                        .name("Mary Johnson (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for pre")
                        .providedGameAction(maryJohnsonStealAction()));

        add(cards, CardBuilder.create("200948")
                        .name("Mary the Black (G2)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel obf pot DAI PRE")
                        .infernal()
                        .providedGameAction(CryptCardHelpers.preStrikeAggravatedHandAction(
                                "200948:agg_hand_strike",
                                "Mary the Black: Burn 1 Blood for Aggravated Hand Strikes This Round")));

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

private static void armMariePierreIfSamediPair(Game game, View mp, View samediCand, View opposing) {
        UUID ctrlId = mp.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId != null
                && !mp.id().equals(samediCand.id())
                && ctrlId.equals(samediCand.optionalId(Attributes.CONTROLLER).orElse(null))
                && !ctrlId.equals(opposing.optionalId(Attributes.CONTROLLER).orElse(null))
                && opposing.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !opposing.isAnyContested()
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

private static ActionModifier macAlisterOtherTremereAura() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !source.isAnyContested()
                        && action.isDirected()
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
                if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || ctx.actionType() == GameActionType.USE) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isAnyContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isAnyContested()
                        || ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !"200898".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                Card c = ctx.card();
                String type = c.get(Card.TYPE);
                boolean isCombatCard = type != null && type.toLowerCase(Locale.ROOT).contains("combat");
                if (!isCombatCard || (ctx.actionType() != null && ctx.actionType() != GameActionType.COMBAT)) {
                    return CostDelta.ZERO;
                }
                if (c.get(Disciplines.BLOOD_SORCERY) == null || c.get(Disciplines.BLOOD_SORCERY).isBlank()) {
                    return CostDelta.ZERO;
                }
                if (ctx.game() != null && ctx.game().view().currentGameAction().isPresent()) {
                    var activeGa = ctx.game().view().currentGameAction().get();
                    String activeCardId = activeGa.definition().cardId()
                            .or(() -> activeGa.provider().flatMap(p -> p.optionalString(Attributes.CARD_ID)))
                            .orElse(null);
                    if (c.id().equals(activeCardId)) {
                        var def = activeGa.definition();
                        boolean modeIsStrike = def.combatEffectDefinition()
                                .flatMap(CombatEffectDefinition::strikeDefinition)
                                .isPresent();
                        boolean modeUsesTha = def.requiredDisciplines().stream()
                                .anyMatch(d -> Disciplines.BLOOD_SORCERY.equalsIgnoreCase(
                                        net.vekn.vtes.cards.DisciplineHelper.toDiscipline(d))
                                        || Disciplines.BLOOD_SORCERY.equalsIgnoreCase(d));
                        return (modeIsStrike && modeUsesTha) ? CostDelta.blood(1) : CostDelta.ZERO;
                    }
                }
                boolean isStrikeCard = ctx.game() != null && c.gameActions(ctx.game())
                        .anyMatch(ga -> ga.combatEffectDefinition()
                                .flatMap(CombatEffectDefinition::strikeDefinition)
                                .isPresent());
                return isStrikeCard ? CostDelta.blood(1) : CostDelta.ZERO;
            }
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
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            int cur = actor.optionalInteger(MAKARIOS_SEDUCTION_COUNTERS, 0);
                            if (cur > 1) {
                                actor.set(MAKARIOS_SEDUCTION_COUNTERS, cur - 1);
                            } else {
                                actor.set(MAKARIOS_SEDUCTION_COUNTERS, (String) null);
                            }
                        }))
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
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !findPreyVentrueOrBrujah(game, subject).isEmpty()));
    }

    private static GameActionDefinitionBuilder malabrancaStealPoolAction() {
        String actionId = "200900:steal_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Malabranca: Move 1 Pool from Prey to Your Pool (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            PlayerView ctrl = game.view().player(action.actingPlayerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            if (ctrl != null && prey != null && !prey.isOusted() && prey.pool() > ctrl.pool()) {
                                StandardGameActions.payPool(game, prey, 1);
                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject().map(actor -> {
                            PlayerView ctrl = av.game().view().player(actor.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            return prey != null && !prey.isOusted() ? List.of(prey.id()) : List.<UUID>of();
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null || actor.isAnyContested()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            return ctrl != null && prey != null && !prey.isOusted() && prey.pool() > ctrl.pool();
                        }));
    }

    private static GameActionDefinitionBuilder malgorzataUncontrolledSacrificeAction() {
        String actionId = "200905:uncontrolled_sacrifice";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Malgorzata: Remove Uncontrolled Vampire to Add 4 Blood to Another (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            UUID ctrlId = action.actingPlayerId();
                            View sacrificed = action.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            View recipient = action.optionalId(Attributes.TARGET_MINION_2)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (sacrificed == null || recipient == null
                                    || sacrificed.id().equals(recipient.id())
                                    || sacrificed.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || recipient.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || !ctrlId.equals(sacrificed.controllerId())
                                    || !ctrlId.equals(recipient.controllerId())
                                    || !isVampire().test(game, sacrificed)
                                    || !isVampire().test(game, recipient)) {
                                return;
                            }
                            sacrificed.moveTo(Region.REMOVED);
                            recipient.set(Attributes.BLOOD, recipient.optionalInteger(Attributes.BLOOD, 0) + 4);
                            PlayerView ctrl = game.view().player(ctrlId);
                            if (ctrl != null) {
                                ctrl.reconcile();
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .uncontrolled().stream()
                                .filter(v -> isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build()
                        .withDescription("Choose an uncontrolled vampire to remove from the game"))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject().map(actor -> {
                            UUID firstId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            return av.game().view().player(actor.controllerId())
                                    .uncontrolled().stream()
                                    .filter(v -> isVampire().test(av.game(), v))
                                    .filter(v -> !v.id().equals(firstId))
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build()
                        .withDescription("Choose another uncontrolled vampire to gain 4 blood"))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && game.view().player(actor.controllerId()).uncontrolled().stream()
                                        .filter(v -> isVampire().test(game, v))
                                        .count() >= 2));
    }

    private static GameActionDefinitionBuilder mamadouDamageReferendumAction() {
        String actionId = "200906:damage_referendum";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Mamadou Keita: Call Referendum for 1 Unpreventable Damage to a Ready Minion (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("200906:ref")
                        .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()
                                .withDescription("Choose a ready minion to suffer 1 unpreventable damage"))
                        .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested())
                                .ifPresent(target -> CryptCardHelpers.applyOneDamageToMinion(game, target))))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !actor.isAnyContested()));
    }

    private static GameActionDefinitionBuilder mamanBoumbaBurnConvictionForVotes() {
        return GameActionDefinitionBuilder.create("200907:burn_conviction_votes")
                .name("Maman Boumba: Burn 1 Conviction for +3 Votes Against")
                .use()
                .allowOutOfTurn()
                .assignable(isImbued())
                .usable((game, subject) -> {
                    if (game == null || subject == null
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.isAnyContested()
                            || StandardGameActions.convictionCount(subject) < 1
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && Optional.of(subject.controllerId()).equals(ref.impulsePlayerId());
                })
                .evaluate((game, av) -> av.subject().ifPresent(maman -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    if (StandardGameActions.convictionCount(maman) >= 1
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)) {
                        StandardGameActions.payConviction(maman, 1);
                        ref.addInitialVotesAgainst(3);
                        ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                }));
    }

    private static GameActionDefinitionBuilder mamanBoumbaLockEndMonsterCombat() {
        return GameActionDefinitionBuilder.create("200907:end_monster_combat")
                .name("Maman Boumba: Lock Before Range to End Combat Between Two Monsters")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || combat.step() != CombatStep.BEFORE_RANGE
                            || combat.isCombatant(provider.id())
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    View m1 = combat.actingMinion();
                    View m2 = combat.defendingMinion();
                    return m1 != null && m2 != null
                            && isMonster().test(game, m1)
                            && isMonster().test(game, m2);
                })
                .evaluate((game, av) -> av.provider().ifPresent(maman -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    maman.set(Attributes.LOCKED, true);
                    combat.enterEndOfCombat();
                }));
    }

    private static CombatModifier mamboJeanneEnvironmentalDamage() {
        return new CombatModifier() {
            @Override
            public int normalStrikeEnvironmentalDamage(
                    Game game, CombatView combat, View source, View victim) {
                if (source == null || victim == null || combat == null
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || combat.range() != CombatRange.CLOSE
                        || !combat.isCombatant(source.id())) {
                    return 0;
                }
                return victim.id().equals(combat.opposingMinionId(source.id())) ? 2 : 0;
            }
        };
    }

    private static ActionModifier margaretFrancisBleedBonus() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()) {
                    return 0;
                }
                boolean francisReady = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && "200475".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                return francisReady ? 1 : 0;
            }
        };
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
                                .filter(v -> !v.isAnyContested())
                                .filter(v -> "200903".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                        || "200903".equals(v.optionalString(Attributes.MERGED_CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, v) -> v != null && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN,
                        (game, actor) -> game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isAnyContested()
                                        && ("200903".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                                || "200903".equals(v.optionalString(Attributes.MERGED_CARD_ID).orElse(null))))));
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
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(MARCEL_POOL_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty())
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
                if (ctx == null || ctx.game() == null || ctx.payingMinion() == null
                        || (ctx.actionType() != null && ctx.actionType() != GameActionType.ACTION)) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || source.isAnyContested()) {
                        return CostDelta.ZERO;
                    }
                } else {
                    boolean marcellusReady = ctx.game().views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isAnyContested()
                                    && "200910".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    if (!marcellusReady) {
                        return CostDelta.ZERO;
                    }
                }
                if (!CardRequirements.hasClan("Nosferatu").test(ctx.game(), ctx.payingMinion())) {
                    return CostDelta.ZERO;
                }
                boolean isPolitical = ctx.card() != null
                        && ctx.card().get(Card.TYPE) != null
                        && ctx.card().get(Card.TYPE).toLowerCase(Locale.ROOT).contains("political action");
                if (!isPolitical && ctx.game().view().currentGameAction().isPresent()) {
                    String gaDefId = ctx.game().view().currentGameAction().get().definition().id();
                    isPolitical = ctx.game().actionDefinitions().findById(gaDefId)
                            .map(ad -> ad.actionKind() == ActionKind.POLITICAL)
                            .orElse(false);
                }
                return isPolitical ? CostDelta.blood(1) : CostDelta.ZERO;
            }
        };
    }

    private static ActionModifier marcellusNosferatuInnatePoliticalRule() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || action.actionKind() != ActionKind.POLITICAL
                        || action.sourceCard().isPresent()
                        || !CardRequirements.hasClan("Nosferatu").test(game, actingMinion)) {
                    return Optional.empty();
                }
                return actingMinion.optionalInteger(Attributes.BLOOD, 0) < 1
                        ? Optional.of("Political actions cost Nosferatu 1 additional blood while Marcellus is ready")
                        : Optional.empty();
            }
        };
    }

    private static TriggerDefinitionBuilder marcellusNosferatuInnatePoliticalPay() {
        return TriggerDefinitionBuilder.create("200910:nosferatu_innate_political_pay")
                .name("Marcellus: Charge 1 Blood for Nosferatu Innate Political Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested())
                        .ifPresent(marcellus -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context)
                                    && action != null
                                    && action.actionKind() == ActionKind.POLITICAL
                                    && action.sourceCard().isEmpty()) {
                                View actor = action.actingMinion();
                                if (CardRequirements.hasClan("Nosferatu").test(game, actor)
                                        && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(actor, 1);
                                }
                            }
                        }));
    }

    private static TriggerDefinitionBuilder marcosBelegradPreResolveBurn() {
        return TriggerDefinitionBuilder.create("201702:referendum_against_pool_burn")
                .name("Marcos Belegrad: Methuselahs Casting Against Votes Burn 1 Pool on Tally")
                .onReferendumPreResolve()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested())
                        .ifPresent(marcos -> {
                            if (!context.wasTallied()) {
                                return;
                            }
                            ReferendumView ref = context.subjectId() != null && game.hasView(context.subjectId())
                                    && game.getView(context.subjectId()) instanceof ReferendumView r
                                    ? r
                                    : game.view().currentReferendum().orElse(null);
                            if (ref == null || !ref.callingMinionId().filter(marcos.id()::equals).isPresent()) {
                                return;
                            }
                            for (UUID pid : ref.playersWhoVotedAgainst()) {
                                PlayerView p = game.view().player(pid);
                                if (p != null && !p.isOusted()) {
                                    StandardGameActions.payPool(game, p, 1);
                                }
                            }
                        }));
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
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !subject.isUsedInCombat(actionId)
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(marcia -> {
                    StandardGameActions.payBlood(marcia, 1);
                    marcia.markUsedInCombat(actionId);
                }));
    }

    private static CostModifier marcianaBleedCardExtraBlood() {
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
                if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || ctx.actionType() != GameActionType.ACTION) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isAnyContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isAnyContested()
                        || !"200913".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                boolean isBleedActionCard = ctx.game() != null
                        && ctx.game().view().currentAction()
                                .filter(a -> ctx.payingMinion().id().equals(a.actingMinionId()))
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .isPresent();
                if (!isBleedActionCard && ctx.game() != null && ctx.game().view().currentGameAction().isPresent()) {
                    String gaDefId = ctx.game().view().currentGameAction().get().definition().id();
                    isBleedActionCard = ctx.game().actionDefinitions().findById(gaDefId)
                            .map(ad -> ad.actionKind() == ActionKind.BLEED)
                            .orElse(false);
                }
                return isBleedActionCard ? CostDelta.blood(1) : CostDelta.ZERO;
            }
        };
    }

private static ActionModifier marcianaBleedExtraBloodCheck() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id()) || action.actionKind() != ActionKind.BLEED) {
                    return Optional.empty();
                }
                int baseBlood = action.sourceCard()
                        .flatMap(View::optionalCard)
                        .map(c -> c.get(Card.BLOOD_COST))
                        .map(raw -> {
                            try {
                                return raw != null ? Integer.parseInt(raw.trim()) : 0;
                            } catch (NumberFormatException e) {
                                return 0;
                            }
                        })
                        .orElse(0);
                return actingMinion.optionalInteger(Attributes.BLOOD, 0) < baseBlood + 1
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
                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                        .ifPresent(marciana -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context) && action != null
                                    && marciana.id().equals(action.actingMinionId())
                                    && action.actionKind() == ActionKind.BLEED
                                    && action.sourceCard().isEmpty()
                                    && marciana.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(marciana, 1);
                            }
                        }));
    }

/**
     * Builds the action-window intercept-grant ability of {@code Marciana Giovanni, Investigator}
     * ({@code 200913}): during an action, lock Marciana (even in torpor per {@code [LSJ 20010813-2]})
     * and choose a non-Sabbat vampire to allow that vampire to burn 1 blood to get {@code +1} intercept.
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
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || provider.isAnyContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    Region r = provider.optionalEnum(Attributes.REGION, Region.class, null);
                    if (r != Region.READY && r != Region.TORPOR) {
                        return false;
                    }
                    ActionView act = game.view().currentAction().orElse(null);
                    if (act == null
                            || (act.state() != ActionState.SELECT_BLOCKERS && act.state() != ActionState.BLOCK_ATTEMPT)
                            || !Optional.of(subject.id()).equals(act.impulsePlayerId())) {
                        return false;
                    }
                    return !findReadyNonSabbatVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(marciana -> {
                    ActionView act = game.view().mandatoryCurrentAction();
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (act == null || targetId == null) {
                        return;
                    }
                    marciana.set(Attributes.LOCKED, true);
                    act.set(MARCIANA_INTERCEPT_TARGET, targetId);
                    act.enforceBlockRestrictions();
                }));
    }

/**
     * Builds the burn-1-blood-for-+1-intercept follow-up usable by the vampire chosen by
     * {@code Marciana Giovanni, Investigator} ({@code 200913}) during the current action.
     *
     * @param actionId unique game action ID (distinct between self and provided registrations)
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder marcianaUseIntercept(String actionId) {
        return GameActionDefinitionBuilder.create(actionId)
                .name("Marciana Giovanni Grant: Burn 1 Blood for +1 Intercept")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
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
                                    || (act.state() != ActionState.SELECT_BLOCKERS && act.state() != ActionState.BLOCK_ATTEMPT)
                                    || !Optional.of(subject.controllerId()).equals(act.impulsePlayerId())) {
                                return false;
                            }
                            return act.optionalId(MARCIANA_INTERCEPT_TARGET)
                                    .map(subject.id()::equals)
                                    .orElse(false);
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    ActionView act = game.view().mandatoryCurrentAction();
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
     * Builds the retainer-burning action of {@code Marcus Vitel} ({@code 200915}): burn a retainer
     * controlled by another Methuselah as a +1 stealth directed action.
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
                                .filter(r -> !action.actingPlayerId().equals(r.controllerId()))
                                .ifPresent(retainer -> retainer.burn(Region.ASH_HEAP))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(View::isInPlay)
                                .filter(v -> !v.isAnyContested())
                                .filter(v -> !actor.controllerId().equals(v.controllerId()))
                                .filter(v -> v.optionalCard()
                                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !actor.isAnyContested() && game.views().anyMatch(v ->
                                v.isInPlay()
                                        && !v.isAnyContested()
                                        && !actor.controllerId().equals(v.controllerId())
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
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentCombat().isEmpty()
                        && provider.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(opp -> opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !opp.isAnyContested()
                                        && !provider.controllerId().equals(opp.controllerId()))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(mp -> {
                    UUID oppId = mp.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET).orElse(null);
                    mp.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, (UUID) null);
                    if (oppId != null && game.hasView(oppId)) {
                        View opp = game.getView(oppId);
                        if (opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                || opp.isAnyContested()
                                || mp.controllerId().equals(opp.controllerId())) {
                            return;
                        }
                        // [ANK 20180928-2]: Entering follow-up combat supersedes pending action continuation
                        game.view().currentAction().ifPresent(act -> {
                            act.set(Attributes.CONTINUE_ACTION_AFTER_COMBAT, false);
                            act.set(Attributes.FORM_OF_MIST_CONTINUE_PENDING, false);
                            if (act.state() == ActionState.SELECT_BLOCKERS) {
                                act.set(Attributes.ACTION_OUTCOME, net.vekn.vtes.enums.ActionOutcome.BLOCKED);
                                act.set(Attributes.ACTION_STEP, ActionState.RESOLVED);
                                game.view().set(Attributes.CURRENT_ACTION, (UUID) null);
                            }
                        });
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
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE)
                                .filter(c -> !c.isCombatant(provider.id()))
                                .filter(c -> Optional.of(subject.id()).equals(c.impulsePlayerId()))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(mariel -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    mariel.set(Attributes.LOCKED, true);
                    combat.set(Attributes.MARIEL_DAMAGE_AFTER_COMBAT, true);
                    combat.enterEndOfCombat();
                }));
    }

private static TriggerDefinitionBuilder marielPostCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("200929:post_combat_damage")
                .name("Mariel, Lady Thunder: 1 Damage to Each Combatant and Retainer After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> {
                    if (!context.marielPostCombatDamage()) {
                        return;
                    }
                    // Applies after combat even if Mariel left play after locking; skip if contested.
                    boolean contested = trigger.source(game).map(View::isAnyContested).orElse(false);
                    if (contested) {
                        return;
                    }
                    List<UUID> combatantIds = new ArrayList<>(2);
                    context.actingMinionId().ifPresent(combatantIds::add);
                    context.defendingMinionId().ifPresent(combatantIds::add);
                    for (UUID cid : combatantIds) {
                        if (!game.hasView(cid)) {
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
                });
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
                            || provider.isAnyContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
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
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinion().isPresent()
                            && action.stealth() > action.intercept();
                })
                .evaluate((game, av) -> av.provider().ifPresent(maris -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (maris.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(maris, 1);
                        action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                    }
                }));
    }

/**
     * Builds the library-rearranging action of {@code Maris Streck} ({@code 200935}): +1 stealth
     * undirected action to look at and rearrange the top 5 cards of your library upon resolution
     * (without peeking before block resolution).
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
                        .resolveAction((game, action) -> {
                            View maris = action.actingMinion();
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
                            maris.set(Attributes.MARIS_REARRANGE_PENDING, true);
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null || actor.isAnyContested()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null && !ctrl.library().isEmpty();
                        }));
    }

    private static GameActionDefinitionBuilder marisCompleteRearrangeTop5() {
        return GameActionDefinitionBuilder.create("200935:complete_rearrange_top5")
                .name("Maris Streck: Choose Top-to-Bottom Order for Peeked Top 5 Library Cards")
                .use()
                .mandatory((game, subject) -> subject != null
                        && game.views().anyMatch(v -> "200935".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                && subject.id().equals(v.controllerId())
                                && v.optionalBoolean(Attributes.MARIS_REARRANGE_PENDING, false)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .selections(1, 5)
                        .candidates(av -> av.provider().map(maris -> {
                            PlayerView ctrl = av.game().view().player(maris.controllerId());
                            if (ctrl == null) {
                                return List.<UUID>of();
                            }
                            return ctrl.library().stream().limit(5).map(CardView::id).toList();
                        }).orElse(List.of()))
                        .build()
                        .withDescription("Choose the new top-to-bottom order for the top cards of your library"))
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalBoolean(Attributes.MARIS_REARRANGE_PENDING, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(maris -> {
                    maris.set(Attributes.MARIS_REARRANGE_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(maris.controllerId());
                    if (ctrl == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    List<CardView> lib = new ArrayList<>(ctrl.library());
                    int topCount = Math.min(5, lib.size());
                    List<CardView> topCards = new ArrayList<>(lib.subList(0, topCount));
                    String raw = av.optionalString(Attributes.TARGET_CARD).orElse("");
                    List<CardView> reordered = new ArrayList<>(topCount);
                    for (String part : raw.split(",")) {
                        if (!part.isBlank()) {
                            UUID cid = UUID.fromString(part.trim());
                            for (int i = 0; i < topCards.size(); i++) {
                                if (cid.equals(topCards.get(i).id())) {
                                    reordered.add(topCards.remove(i));
                                    break;
                                }
                            }
                        }
                    }
                    reordered.addAll(topCards);
                    for (int i = 0; i < reordered.size(); i++) {
                        reordered.get(i).set(Attributes.INDEX, i);
                    }
                    ctrl.reconcile();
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
                if (host == null || !host.isInPlay() || host.isAnyContested() || host.game() == null) {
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
                if (!CryptCardHelpers.isWerewolf(opp)) {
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
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String actionDefId) {
                if (source == null || actingMinion == null || actionDefId == null
                        || !source.id().equals(actingMinion.id())
                        || !actingMinion.optionalBoolean(MARLENA_RECRUIT_USED, false)) {
                    return Optional.empty();
                }
                boolean isRecruitDef = game.gameActionDefinitions().findById(actionDefId)
                        .flatMap(def -> def.cardId())
                        .map(cid -> {
                            try {
                                return game.cards().byId(cid).isAlly();
                            } catch (java.util.NoSuchElementException e) {
                                return false;
                            }
                        })
                        .orElse(false);
                return isRecruitDef
                        ? Optional.of("Marlena can perform only 1 recruit ally action each turn")
                        : Optional.empty();
            }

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

    private static TriggerDefinitionBuilder martaDiablerieTrigger() {
        return TriggerDefinitionBuilder.create("200941:diablerie_older_ready")
                .name("Marta: Arm Optional 1 Blood Gain After Diablerizing Older Vampire")
                .onDiablerieCompleted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested())
                        .ifPresent(marta -> {
                            if (context.diableristId().filter(marta.id()::equals).isPresent()
                                    && context.victimCapacity() > marta.integerValue(Attributes.CAPACITY, 0).value()) {
                                marta.set(Attributes.MARTA_DIABLERIE_READY, true);
                            }
                        }));
    }

    private static GameActionDefinitionBuilder martaGainBloodAfterDiablerie() {
        return GameActionDefinitionBuilder.create("200941:gain_blood_after_diablerie")
                .name("Marta: Gain 1 Blood After Diablerizing Older Vampire")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.MARTA_DIABLERIE_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(marta -> {
                    marta.set(Attributes.MARTA_DIABLERIE_READY, (String) null);
                    if (marta.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !marta.isAnyContested()) {
                        StandardGameActions.gainBloodCapped(marta, 1);
                    }
                }));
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
                                && !v.isAnyContested())
                        .ifPresent(marthe -> {
                            UUID playedCardEntityId = context.subjectId();
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (playedCardEntityId == null
                                    || combat == null
                                    || !combat.isCombatant(marthe.id())
                                    || !context.playingMinionId().filter(marthe.id()::equals).isPresent()) {
                                return;
                            }
                            CryptCardHelpers.appendCardId(
                                    marthe, Attributes.MARTHE_COMBAT_CARDS, playedCardEntityId);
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
                    String played = marthe.optionalString(Attributes.MARTHE_COMBAT_CARDS).orElse("");
                    marthe.set(Attributes.MARTHE_COMBAT_CARDS, (String) null);
                    marthe.set(Attributes.MARTHE_RECOVERABLE_CARDS, !played.isBlank() ? played : null);
                }));
    }

/**
     * Builds the post-combat card recovery ability of {@code Marthe Dizier} ({@code 200942}): when
     * a combat involving Marthe ends (including between queued combats per {@code [PIB 20111208]}),
     * burn 1 blood to move a card she played during that combat from controller's ash heap to
     * controller's hand.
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
                                .map(m -> CryptCardHelpers.findRecoverableCardsInAshHeap(
                                        av.game(), m, Attributes.MARTHE_RECOVERABLE_CARDS))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    boolean allowedWindow = combat == null
                            || (combat.round() == 1
                                    && combat.step() == CombatStep.BEFORE_RANGE
                                    && combat.isCombatant(provider.id()));
                    return allowedWindow
                            && !CryptCardHelpers.findRecoverableCardsInAshHeap(
                                    game, provider, Attributes.MARTHE_RECOVERABLE_CARDS).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(marthe -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .ifPresent(cardId -> {
                            List<UUID> recoverable = CryptCardHelpers.findRecoverableCardsInAshHeap(
                                    game, marthe, Attributes.MARTHE_RECOVERABLE_CARDS);
                            if (!recoverable.contains(cardId)) {
                                return;
                            }
                            View card = game.getView(cardId);
                            PlayerView ctrl = game.view().player(marthe.controllerId());
                            if (ctrl == null
                                    || marthe.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            StandardGameActions.payBlood(marthe, 1);
                            card.set(Attributes.INDEX, ctrl.hand().size());
                            card.moveTo(Region.HAND);
                            marthe.set(Attributes.MARTHE_RECOVERABLE_CARDS, (String) null);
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
                if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || ctx.actionType() != GameActionType.ACTION
                        || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isAnyContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isAnyContested()
                        || ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !"200944".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                String type = ctx.card().get(Card.TYPE);
                if (type == null || !type.toLowerCase(Locale.ROOT).contains("equipment")) {
                    return CostDelta.ZERO;
                }
                if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                    return CostDelta.pool(-1);
                }
                if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                    return CostDelta.blood(-1);
                }
                return CostDelta.ZERO;
            }
        };
    }

    private static CombatEffectDefinition.Builder martyLechtansiPressEffect() {
        return CombatEffectDefinition.builder("200945:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200945:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .bloodCost(1)
                        .build());
    }

    private static GameActionDefinitionBuilder maryJohnsonStealAction() {
        String actionId = "200947:steal_mary";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Mary Johnson: Older [pre] Vampire Steals Mary")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(m -> m.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !m.isAnyContested()
                                        && !action.actingPlayerId().equals(m.controllerId()))
                                .ifPresent(mary -> {
                                    View actor = action.actingMinion();
                                    if (actor.integerValue(Attributes.CAPACITY, 0).value()
                                            <= mary.integerValue(Attributes.CAPACITY, 0).value()) {
                                        return;
                                    }
                                    UUID prevCtrlId = mary.controllerId();
                                    UUID newCtrlId = action.actingPlayerId();
                                    mary.set(Attributes.CONTROLLER, newCtrlId);
                                    PlayerView prevCtrl = prevCtrlId != null ? game.view().player(prevCtrlId) : null;
                                    PlayerView newCtrl = game.view().player(newCtrlId);
                                    if (prevCtrl != null) {
                                        prevCtrl.reconcile();
                                    }
                                    if (newCtrl != null) {
                                        newCtrl.reconcile();
                                    }
                                    game.reconcile();
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> {
                            int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                            UUID actorCtrl = actor.controllerId();
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> "200947".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .filter(v -> !actorCtrl.equals(v.controllerId()))
                                    .filter(v -> actorCap > v.integerValue(Attributes.CAPACITY, 0).value())
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        hasDiscipline(Disciplines.PRESENCE),
                        (game, actor) -> {
                            if (actor == null || actor.isAnyContested()) {
                                return false;
                            }
                            int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                            UUID actorCtrl = actor.controllerId();
                            return game.views().anyMatch(v ->
                                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isAnyContested()
                                            && "200947".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                            && !actorCtrl.equals(v.controllerId())
                                            && actorCap > v.integerValue(Attributes.CAPACITY, 0).value());
                        }));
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
                                    == Region.UNCONTROLLED
                                    && action.actingPlayerId().equals(uncontrolled.controllerId())
                                    && isVampire().test(game, uncontrolled)) {
                                uncontrolled.set(Attributes.BLOOD,
                                        uncontrolled.optionalInteger(Attributes.BLOOD, 0) + 2);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .uncontrolled().stream()
                                .filter(v -> isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && game.view().player(actor.controllerId()).uncontrolled().stream()
                                        .anyMatch(v -> isVampire().test(game, v))));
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

}
