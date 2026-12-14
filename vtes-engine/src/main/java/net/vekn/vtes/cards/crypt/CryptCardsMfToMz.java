package net.vekn.vtes.cards.crypt;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsMfToMz, 58 cards).
 */
public final class CryptCardsMfToMz {

    private CryptCardsMfToMz() {
    }

    /**
     * Registers part 1 of CryptCardsMfToMz (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201725")
                        .name("\"Mother\" Anja Giovanni (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom pot AUS FOR OBL")
                        .providedGameAction(GameActionDefinitionBuilder.create("201725:unlock_hecata")
                                .name("\"Mother\" Anja Giovanni: Unlock Hecata (1 Blood)")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().currentWindow() != GameWindow.POST_ACTION
                                            || game.view().currentGameAction().isPresent()) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.ANJA_UNLOCK_ROUND, -1) == round) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null) {
                                        return false;
                                    }
                                    ActionOutcome outcome = action.outcome().orElse(null);
                                    boolean succeededOrFizzled = outcome == ActionOutcome.SUCCESSFUL
                                            || (outcome == ActionOutcome.FAILED
                                                    && action.optionalBoolean("failedByEffect", false));
                                    if (!succeededOrFizzled
                                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                                        return false;
                                    }
                                    View actor = action.actingMinion();
                                    if (actor == null || actor.id().equals(provider.id())
                                            || !subject.id().equals(actor.controllerId())
                                            || actor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || actor.isAnyContested()
                                            || !actor.optionalBoolean(Attributes.LOCKED, false)
                                            || !hasClan("Hecata").test(game, actor)) {
                                        return false;
                                    }
                                    boolean requiresObl = ActionModifier.actionRequiresDiscipline(
                                            game, action, Disciplines.OBLIVION);
                                    boolean cardRequiresHecataOrObl = action.optionalCardId()
                                            .map(id -> game.cards().byId(id))
                                            .map(c -> "Hecata".equalsIgnoreCase(c.get(Card.CLAN))
                                                    || c.get(Disciplines.OBLIVION) != null)
                                            .orElse(false);
                                    return requiresObl || cardRequiresHecataOrObl;
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(anja ->
                                        game.view().currentAction()
                                                .map(ActionView::actingMinion)
                                                .ifPresent(actor -> {
                                                    StandardGameActions.payBlood(anja, 1);
                                                    actor.set(Attributes.LOCKED, false);
                                                    anja.set(Attributes.ANJA_UNLOCK_ROUND,
                                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                                    game.reconcile();
                                                })))));

        add(cards, CardBuilder.create("200981")
                        .name("Michael diCarlo (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf qui CEL")
                        .providedGameAction(michaelDiCarloSetRangeLong()));

        add(cards, CardBuilder.create("200982")
                        .name("Michael Luther (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pre")
                        .providedGameAction(michaelLockForceCamarillaVotes())
                        .providedGameAction(michaelCombatDraw()));

        add(cards, CardBuilder.create("200983")
                        .name("Michaela (G5)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS FOR PRE VAL")
                        .providedGameAction(michaelaCancelGrappleOrAim()));

        add(cards, CardBuilder.create("201644")
                        .name("Mickey Wheeler (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani cel for pro")
                        .attributeEffect(mickeyStrengthVsOlder()));

        add(cards, CardBuilder.create("200984")
                        .name("Mictlantecuhtli (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre pro ANI FOR POT THA")
                        .strength(2)
                        .combatModifier(immuneToWeaponDamage())
                        .trigger(mictlantecuhtliDiablerieTrigger()));

        add(cards, CardBuilder.create("200985")
                        .name("Midget (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pre DEM")
                        .infernal()
                        .combatModifier(suppressAnimalRetainersWhileActingOrInCombat()));

        add(cards, CardBuilder.create("200986")
                        .name("Miguel Cordovera (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DOM POT THA")
                        .bleed(2)
                        .providedGameAction(miguelPredatorBorrow())
                        .trigger(miguelReturnControlTrigger()));

        add(cards, CardBuilder.create("200987")
                        .name("Miguel Santo Domingo (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for POT PRE")
                        .providedGameAction(miguelBoostSabbatBleed()));

        add(cards, CardBuilder.create("200988")
                        .name("Mikael Birkholm (G6)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for pot PRE TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .attributeEffect(Attributes.HAND_SIZE, 1)
                        .providedGameAction(mikaelSearchAimAbility()));

        add(cards, CardBuilder.create("200989")
                        .name("Miller Delmardigan, Teacher of Bahari (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus pro CEL PRE")
                        .strength(2)
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("200989", "cel", false)));

        add(cards, CardBuilder.create("200990")
                        .name("Milo, The Invisible Horror (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf"));

        add(cards, CardBuilder.create("201605")
                        .name("Milton Fox (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pre pro"));

        add(cards, CardBuilder.create("200991")
                        .name("Mimir (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("dom ANI FOR PRO THA")
                        .bleed(2)
                        .immuneToOtherPlayerMasters());

        add(cards, CardBuilder.create("201560")
                        .name("Min-seo (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel"));

        add(cards, CardBuilder.create("200992")
                        .name("Mina Grotius (G3)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .disciplines("cel FOR NEC")
                        .trigger(CryptCardHelpers.minaGrotiusBurnGainBloodTrigger())
                        .providedGameAction(minaBurnBloodForBleed()));

        add(cards, CardBuilder.create("200993")
                        .name("Miranda Sanova (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus obf pot CEL PRE")
                        .actionModifier(CryptCardHelpers.blockerClanInterceptDelta("Brujah", -1, true))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "mirandaBrujahInterceptPenalty", "Other Brujah get -1 intercept blocking Miranda")));

        add(cards, CardBuilder.create("200994")
                        .name("Mirembe Kabbada (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani PRO SER"));

        add(cards, CardBuilder.create("200995")
                        .name("Miriam Benyona (G2)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for obe AUS")
                        .scarce()
                        .rescueOtherCostDelta(-1)
                        .providedGameAction(miriamUnlockMoveBlood()));

        add(cards, CardBuilder.create("200996")
                        .name("Misrak (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("200997")
                        .name("Missy Shillingford (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Pittsburgh")
                        .disciplines("obf pre AUS SER"));

        add(cards, CardBuilder.create("200998")
                        .name("Mister Schwartz (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for obf NEC THN"));

        add(cards, CardBuilder.create("200999")
                        .name("Mistress Fanchon (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("AUS CEL DOM OBF THA VIC")
                        .bleed(3)
                        .gameAction(mistressFanchonSearchMinionCard()));

        add(cards, CardBuilder.create("201000")
                        .name("Mitchell, The Headhunter (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pot")
                        .beingRescuedCostDelta(1));

        add(cards, CardBuilder.create("201001")
                        .name("Mithras (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(11)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("DOM FOR POT PRE QUI")
                        .bleed(3)
                        .strength(2)
                        .referendumModifier(CryptCardHelpers.flatVoteBonus(2))
                        .providedGameAction(mithrasCancelYoungerReaction()));

        add(cards, CardBuilder.create("201645")
                        .name("Mithras (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(11)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("DOM FOR POT PRE THA")
                        .bleed(3)
                        .strength(2)
                        .referendumModifier(CryptCardHelpers.flatVoteBonus(2))
                        .referendumModifier(mithrasG6VoteAgainstTax())
                        .actionModifier(mithrasG6YoungerBlockTax()));

        add(cards, CardBuilder.create("201002")
                        .name("Mitru the Hunter (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for CEL OBF PRO")
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("201002", "cel", false)));

        add(cards, CardBuilder.create("201561")
                        .name("Mkhokheli (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cape Town")
                        .disciplines("aus cel for PRE"));

        add(cards, CardBuilder.create("201703")
                        .name("Modius (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Gary")
                        .disciplines("obf AUS CEL PRE")
                        .providedGameAction(CryptCardHelpers.pollingDiscardForVote(
                                "201703:vote",
                                "Modius: Discard Master for +1 Vote",
                                card -> "Master".equals(card.get(Card.TYPE)))));

        add(cards, CardBuilder.create("201704")
                        .name("Molly MacDonald (G7)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(10)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("ANI OBF POT PRO")
                        .strength(2)
                        .referendumModifier(mollyPreyNonCamarillaBonus())
                        .actionModifier(mollyPreyNonCamarillaBleed()));

        add(cards, CardBuilder.create("201003")
                        .name("Monica Chang (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("dom tha"));

        add(cards, CardBuilder.create("201723")
                        .name("Monica Giovanni (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS FOR OBL"));

        add(cards, CardBuilder.create("201004")
                        .name("Monique (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus for pro"));

        add(cards, CardBuilder.create("201005")
                        .name("Monique Kim (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel"));

        add(cards, CardBuilder.create("201006")
                        .name("Montano (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(11)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("ANI DOM FOR OBT POT")
                        .bleed(2)
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("201006", "obt", false))
                        .providedGameAction(montanoBurnBloodForStealth()));
    }

    /**
     * Registers part 2 of CryptCardsMfToMz (23 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201007")
                        .name("Montecalme (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("obt AUS CEL DOM PRE")
                        .gameAction(montecalmeBurnLocationPolitical()));

        add(cards, CardBuilder.create("201008")
                        .name("Monty Coven (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for pre CEL OBF QUI")
                        .trigger(CryptCardHelpers.montyCovenTitledBurnTrigger())
                        .providedGameAction(montyBecomeBishop())
                        .providedGameAction(montyBecomePriscus()));

        add(cards, CardBuilder.create("201724")
                        .name("Mora, the Death Seer (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani AUS FOR OBL")
                        .bleed(2)
                        .providedGameAction(GameActionDefinitionBuilder.create("201724:recycle")
                                .name("Mora: Move Ash Heap Library Card to Bottom of Library")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().phase() != Phase.DISCARD
                                            || game.view().currentWindow() != GameWindow.DISCARD_PHASE
                                            || game.view().currentGameAction().isPresent()
                                            || !isActivePlayer().test(game, subject)) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.MORA_RECYCLE_ROUND, -1) == round) {
                                        return false;
                                    }
                                    return game.views().anyMatch(v ->
                                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                    && subject.id().equals(v.controllerId())
                                                    && v.optionalCard().map(c -> !c.isCrypt()).orElse(false));
                                })
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.ASH_HEAP)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                        && av.controllerId().equals(v.controllerId())
                                                        && v.optionalCard().map(c -> !c.isCrypt()).orElse(false))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(mora ->
                                        actionView.optionalId(Attributes.TARGET_CARD)
                                                .map(game::getView)
                                                .ifPresent(card -> {
                                                    PlayerView ctrl = game.view().player(mora.controllerId());
                                                    int bottomIdx = ctrl.library().stream()
                                                            .mapToInt(v -> v.optionalInteger(Attributes.INDEX, 0))
                                                            .max()
                                                            .orElse(-1) + 1;
                                                    card.set(Attributes.INDEX, bottomIdx);
                                                    card.moveTo(Region.LIBRARY);
                                                    mora.set(Attributes.MORA_RECYCLE_ROUND,
                                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                                    game.reconcile();
                                                })))));

        add(cards, CardBuilder.create("201009")
                        .name("Mordechai Ben-Nun (G5)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI AUS FOR NEC")
                        .intercept(1));

        add(cards, CardBuilder.create("201010")
                        .name("Morel (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DEM OBF"));

        add(cards, CardBuilder.create("201011")
                        .name("Morlock (G4)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf FOR NEC THN")
                        .blackHand()
                        .bleed(2)
                        .combatEffect(morlockBurnRetainerStrike()));

        add(cards, CardBuilder.create("201012")
                        .name("Morrow the Sage (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel vic OBF PRO")
                        .gameAction(CryptCardHelpers.burnBloodForStealth(
                                "201012", "Morrow the Sage", 2, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201013")
                        .name("Mosfair (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom tha")
                        .blackHand());

        add(cards, CardBuilder.create("201014")
                        .name("Mouse (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani"));

        add(cards, CardBuilder.create("201015")
                        .name("Mowgli (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani cel FOR PRO")
                        .cannotManeuverToLong()
                        .cannotPressToEnd());

        add(cards, CardBuilder.create("201016")
                        .name("Mr. Noir (G4)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for obe")
                        .scarce()
                        .trigger(mrNoirBurnedInCombatPoolTrigger()));

        add(cards, CardBuilder.create("201017")
                        .name("Muaziz, Archon of Ulugh Beg (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom for THA")
                        .cannotCallBloodHunt()
                        .actionModifier(CryptCardHelpers.flatStealth(1)));

        add(cards, CardBuilder.create("201018")
                        .name("Mugur Sabau (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Pittsburgh")
                        .disciplines("vic CEL NEC OBF PRO")
                        .trigger(mugurDiablerieBleedTrigger())
                        .attributeEffect(mugurDiablerieBleedEffect()));

        add(cards, CardBuilder.create("201019")
                        .name("Muhandis (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for qui AUS CEL PRE")
                        .bleed(2)
                        .actionModifier(muhandisBlockVampireBloodCost()));

        add(cards, CardBuilder.create("201020")
                        .name("Muhsin Samir (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot DOM THA"));

        add(cards, CardBuilder.create("201021")
                        .name("Mukhtar Bey (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cairo")
                        .disciplines("obf pot FOR PRE QUI")
                        .cannotPressToContinue()
                        .trigger(mukhtarFiveGehennaUnlockBurnTrigger()));

        add(cards, CardBuilder.create("201022")
                        .name("Murat (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Istanbul")
                        .disciplines("ser OBF POT")
                        .costModifier(muratSerpentisCombatSurcharge()));

        add(cards, CardBuilder.create("201023")
                        .name("Muricia (G4)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI PRE SPI")
                        .sterile()
                        .strength(2)
                        .providedGameAction(muriciaTransformAhrimane()));

        add(cards, CardBuilder.create("201024")
                        .name("Muriel Foucade (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus DEM")
                        .strength(2));

        add(cards, CardBuilder.create("201025")
                        .name("Muse (G2)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for mel")
                        .intercept(-1));

        add(cards, CardBuilder.create("201027")
                        .name("Mustafa Rahman (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom"));

        add(cards, CardBuilder.create("201026")
                        .name("Mustafa, The Heir (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Istanbul")
                        .disciplines("cel dom FOR PRE")
                        .providedGameAction(GameActionDefinitionBuilder.create("201026:force_vote")
                                .name("Mustafa, The Heir: Force Vote")
                                .use()
                                .allowOutOfTurn()
                                .assignable(vampireOfClan("Toreador"))
                                .usable((game, provider, subject) -> {
                                    if (provider == null
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || provider.isAnyContested()
                                            || subject == null
                                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject.isAnyContested()
                                            || !isVampire().test(game, subject)
                                            || !hasClan("Toreador").test(game, subject)
                                            || provider.controllerId().equals(subject.controllerId())
                                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                            || game.view().currentWindow() == GameWindow.PAY_COST
                                            || game.view().currentGameAction().isPresent()) {
                                        return false;
                                    }
                                    int mustafaCap = provider instanceof CardView cv ? cv.capacity()
                                            : provider instanceof MinionView mv ? mv.capacity() : 0;
                                    int toreadorCap = subject instanceof CardView cv ? cv.capacity()
                                            : subject instanceof MinionView mv ? mv.capacity() : 0;
                                    if (toreadorCap <= mustafaCap) {
                                        return false;
                                    }
                                    return game.view().currentReferendum()
                                            .filter(ref -> ref.state() == ReferendumState.POLLING)
                                            .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                            .filter(ref -> Optional.of(subject.controllerId()).equals(ref.impulsePlayerId()))
                                            .filter(ref -> !ref.hasUsedPollingAbility(subject.id(), "201026:force_vote"))
                                            .filter(ref -> ref.availableVotesForMinion(provider) > 0
                                                    || ref.availableBallotsForMinion(provider) > 0)
                                            .isPresent();
                                })
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(subject -> {
                                    StandardGameActions.paySubjectBlood(av, 1);
                                    StandardGameActions.gainBloodCapped(provider, 1);
                                    game.view().currentReferendum().ifPresent(ref -> {
                                        ref.setForcedVoteController(provider.id(), subject.controllerId(), "Mustafa, The Heir");
                                        ref.markPollingAbilityUsed(subject.id(), "201026:force_vote");
                                        ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                                    });
                                })))));

        add(cards, CardBuilder.create("201028")
                        .name("Myrna Goldman (G6)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI DOM MYT OBT")
                        .bleed(2)
                        .providedGameAction(myrnaPeekTop3()));
    }

private static final String MICHAEL_DRAWN_COMBAT = "michaelDrawnCombat";

/** Serialized UUID attribute on {@code Miguel Cordovera} storing his previous controller while borrowed. */
    private static final String MIGUEL_PREVIOUS_CONTROLLER = "miguelPreviousController";

private static final String MINA_BLEED_ACTION = "minaBleedAction";

private static final String MITHRAS_CANCELLED_ACTION = "mithrasCancelledAction";

    /** Serialized vampire attribute storing the vote value of a titled vampire recently burned by Monty Coven. */
    public static final String MONTY_PENDING_TITLE_VOTES = Attributes.MONTY_PENDING_TITLE_VOTES;

private static List<UUID> findOtherReadyVampires(Game game, View miriam) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(miriam.id()))
                .filter(v -> isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findReadyCamarillaVampires(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.CAMARILLA)
                .map(View::id)
                .toList();
    }

private static CombatModifier immuneToWeaponDamage() {
        return new CombatModifier() {
            @Override
            public boolean isImmuneToDamage(
                    Game game, CombatView combat, View source, DamagePacket packet, View target) {
                if (!source.id().equals(target.id()) || source.isAnyContested() || target.isAnyContested()) {
                    return false;
                }
                String srcCardId = packet.sourceCardId();
                if (srcCardId != null && !srcCardId.isBlank()) {
                    Card srcCard = game.cards().byId(srcCardId);
                    if (srcCard != null) {
                        return srcCard.weaponDefinition().isPresent();
                    }
                }
                UUID dmgSrcId = packet.sourceEntityId();
                if (dmgSrcId != null && game.hasView(dmgSrcId)
                        && game.getView(dmgSrcId).optionalCard()
                                .map(c -> c.weaponDefinition().isPresent()).orElse(false)) {
                    return true;
                }
                if (srcCardId == null && combat != null && packet.sourceKind() == DamageSourceKind.MINION) {
                    UUID oppId = combat.opposingMinionId(target.id());
                    return oppId != null && combat.declaredStrike(oppId)
                            .map(s -> s.kind() == StrikeKind.WEAPON_STRIKE || s.weaponCardId() != null)
                            .orElse(false);
                }
                return false;
            }

            @Override
            public boolean isImmuneToSourceDamage(Game game, View source, View target, View damageSource) {
                return source.id().equals(target.id())
                        && !source.isAnyContested()
                        && !target.isAnyContested()
                        && damageSource.optionalCard().map(c -> c.weaponDefinition().isPresent()).orElse(false);
            }
        };
    }

    /**
     * Builds the combat-entry draw/discard ability of {@code Michael Luther} ({@code 200982}):
     * when Michael enters combat, draw 1 card and discard down to hand size afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder michaelCombatDraw() {
        return GameActionDefinitionBuilder.create("200982:combat_draw")
                .name("Michael Luther: Draw 1 Card and Discard Down to Hand Size When Entering Combat")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return combat != null
                            && combat.round() == 1
                            && combat.step() == CombatStep.BEFORE_RANGE
                            && combat.isCombatant(provider.id())
                            && Optional.of(subject.id()).equals(combat.impulsePlayerId())
                            && !combat.id().toString().equals(
                                    provider.optionalString(MICHAEL_DRAWN_COMBAT).orElse(null))
                            && ctrl != null
                            && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(michael -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    PlayerView ctrl = game.view().player(michael.controllerId());
                    if (ctrl == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    michael.set(MICHAEL_DRAWN_COMBAT, combat.id().toString());
                    net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                    ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                }));
    }

    /**
     * Builds the referendum vote-forcing ability of {@code Michael Luther} ({@code 200982}): lock
     * Michael during a referendum (even in torpor per {@code [LSJ 20011022]}, once per referendum
     * per {@code [LSJ 20041207]}) to change the votes and ballots of a Camarilla vampire to votes
     * and ballots of controller's choice.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder michaelLockForceCamarillaVotes() {
        String actionId = "200982:lock_force_cam_votes";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Michael Luther: Lock to Force a Camarilla Vampire's Votes and Ballots")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyCamarillaVampires(av.game()))
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                                new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && Optional.of(subject.id()).equals(ref.impulsePlayerId())
                            && !ref.hasUsedPollingAbility(provider.id(), actionId)
                            && !findReadyCamarillaVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(michael -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .ifPresent(targetId -> {
                                if (michael.optionalBoolean(Attributes.LOCKED, false)) {
                                    return;
                                }
                                VoteSide side = av.optionalString(Attributes.VOTE_SIDE)
                                        .map(VoteSide::valueOf)
                                        .orElse(VoteSide.FOR);
                                michael.set(Attributes.LOCKED, true);
                                ref.forceMinionVotesAndBallots(targetId, side);
                                ref.markPollingAbilityUsed(michael.id(), actionId);
                                ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                            });
                }));
    }

    /**
     * Builds the cancel-grapple-or-aim ability of {@code Michaela} ({@code 200983}): once each
     * combat, burn 1 blood to cancel a grapple or aim card as it is played by an opposing minion,
     * and its cost is not paid.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder michaelaCancelGrappleOrAim() {
        String actionId = "200983:cancel_grapple_or_aim";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Michaela: Burn 1 Blood to Cancel Opposing Grapple or Aim Card")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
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
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    if (pending == null || pending.state() == GameActionState.CANCELLED) {
                        return false;
                    }
                    UUID oppId = combat.opposingMinionId(provider.id());
                    if (oppId == null || !oppId.equals(pending.subjectId().orElse(null))) {
                        return false;
                    }
                    return pending.provider()
                            .flatMap(View::optionalCard)
                            .map(c -> c.isGrapple() || c.isAim())
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(michaela -> {
                    StandardGameActions.payBlood(michaela, 1);
                    michaela.markUsedInCombat(actionId);
                    av.cancelParent();
                }));
    }

    /**
     * Builds the conditional strength bonus of {@code Mickey Wheeler} ({@code 201644}): +1
     * strength in combat with an older vampire.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect mickeyStrengthVsOlder() {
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
                if (host == null || host.isAnyContested()) {
                    return value;
                }
                CombatView combat = host.game().view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return value;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !host.game().hasView(oppId)) {
                    return value;
                }
                View opp = host.game().getView(oppId);
                if (!isVampire().test(host.game(), opp)
                        || opp.integerValue(Attributes.CAPACITY, 0).value()
                                <= host.integerValue(Attributes.CAPACITY, 0).value()) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 strength vs older vampire (Mickey Wheeler)");
            }
        };
    }

private static TriggerDefinitionBuilder mictlantecuhtliDiablerieTrigger() {
        return TriggerDefinitionBuilder.create("200984:diablerie_other_vampires_blood")
                .name("Mictlantecuhtli: Other Ready Controlled Vampires Gain 1 Blood on Diablerie")
                .onDiablerieCompleted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isAnyContested())
                        .ifPresent(mictlan -> {
                            UUID ctrlId = mictlan.controllerId();
                            if (ctrlId == null) {
                                return;
                            }
                            game.views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> !v.id().equals(mictlan.id()))
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(game, v))
                                    .toList()
                                    .forEach(other -> StandardGameActions.gainBloodCapped(other, 1));
                        }));
    }

    /**
     * Builds the Sabbat bleed-boost ability of {@code Miguel Santo Domingo} ({@code 200987}):
     * during a bleed action (before resolution per {@code [ANK 20231124]} / {@code [LSJ 19970718]})
     * by another controlled Sabbat vampire, burn 1 blood from Miguel to give it {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder miguelBoostSabbatBleed() {
        return GameActionDefinitionBuilder.create("200987:boost_sabbat_bleed")
                .name("Miguel Santo Domingo: Burn 1 Blood to Give Another Controlled Sabbat Vampire +1 Bleed")
                .use()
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
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.outcome().isPresent()
                            || (action.state() != ActionState.DECLARED
                                    && action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                    && action.state() != ActionState.MODIFY_ACTION
                                    && action.state() != ActionState.SELECT_BLOCKERS
                                    && action.state() != ActionState.BLOCK_ATTEMPT
                                    && action.state() != ActionState.BLOCKS_DECLINED)
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return actor != null
                            && !actor.id().equals(provider.id())
                            && provider.controllerId().equals(actor.controllerId())
                            && CardRequirements.isVampire().test(game, actor)
                            && CardRequirements.hasSect(Sect.SABBAT).test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(miguel -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (miguel.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(miguel, 1);
                        action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                }));
    }

    /**
     * Builds the predator borrow ability of {@code Miguel Cordovera} ({@code 200986}): during
     * controller's predator's minion phase, predator can burn 1 pool to unlock and take control of
     * Miguel until the end of the minion phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder miguelPredatorBorrow() {
        return GameActionDefinitionBuilder.create("200986:predator_borrow")
                .name("Miguel Cordovera: Burn 1 Pool to Unlock and Take Control Until End of Minion Phase")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer(), canPayPool(1)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || provider.optionalId(MIGUEL_PREVIOUS_CONTROLLER).isPresent()
                            || subject == null
                            || game.view().currentWindow() != GameWindow.MINION_PHASE_ACTION
                            || game.view().currentAction().isPresent()
                            || game.view().currentCombat().isPresent()
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView currentCtrl = game.view().player(provider.controllerId());
                    return currentCtrl != null
                            && subject.id().equals(currentCtrl.predatorId());
                })
                .evaluate((game, av) -> av.provider().ifPresent(miguel -> {
                    PlayerView predator = game.view().player(av.controllerId());
                    if (predator == null || predator.pool() < 1) {
                        return;
                    }
                    StandardGameActions.payPool(game, predator, 1);
                    miguel.set(MIGUEL_PREVIOUS_CONTROLLER, miguel.controllerId());
                    miguel.set(Attributes.CONTROLLER, predator.id());
                    miguel.set(Attributes.LOCKED, false);
                    game.reconcile();
                }));
    }

    /**
     * Builds the end-of-minion-phase control-return trigger for {@code Miguel Cordovera}
     * ({@code 200986}): restores control to his previous controller when the minion phase ends
     * (cleaning up cleanly if the previous controller was ousted or Miguel became contested).
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition miguelReturnControlTrigger() {
        return TriggerDefinitionBuilder.create("200986:return_control")
                .name("Miguel Cordovera: Return Control at End of Minion Phase")
                .onPhaseEnd(Phase.MINION)
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .ifPresent(miguel -> miguel.optionalId(MIGUEL_PREVIOUS_CONTROLLER).ifPresent(prevCtrl -> {
                            miguel.set(MIGUEL_PREVIOUS_CONTROLLER, (UUID) null);
                            PlayerView prevPlayer = game.view().player(prevCtrl);
                            if (prevPlayer == null || prevPlayer.isOusted()) {
                                miguel.burn(Region.ASH_HEAP);
                            } else {
                                miguel.set(Attributes.CONTROLLER, prevCtrl);
                                game.checkContest(miguel);
                            }
                            game.reconcile();
                        })))
                .build();
    }

    /**
     * Builds the gun-aim library search ability of {@code Mikael Birkholm} ({@code 200988}): as
     * Mikael chooses a gun strike, find the first Aim card from the top of controller's library
     * and use it free of cost if Mikael meets its requirements (attaching it to
     * {@code Light Intensifying Goggles} if equipped per {@code [LSJ 20100209]}, otherwise moving
     * it to the ash heap without putting it into hand per {@code [LSJ 20100511]}), shuffling
     * library afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder mikaelSearchAimAbility() {
        String actionId = "200988:search_aim";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Mikael Birkholm: Use First Aim Card in Library on Gun Strike")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || !combat.isCombatant(provider.id())
                            || combat.step() != CombatStep.CHOOSE_STRIKES
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())
                            || !hasEquippedGun(provider)) {
                        return false;
                    }
                    boolean declaredNonGun = combat.declaredStrike(provider.id())
                            .map(s -> s.kind() != StrikeKind.WEAPON_STRIKE
                                    || s.weaponCardId() == null
                                    || !game.hasView(s.weaponCardId())
                                    || !isGunWeaponView(game.getView(s.weaponCardId())))
                            .orElse(false);
                    if (declaredNonGun) {
                        return false;
                    }
                    String passKey = combat.id() + ":" + combat.round() + ":" + combat.strikePass();
                    if (passKey.equals(provider.optionalString("usedPass:" + actionId).orElse(null))
                            || combat.hasRoundUsedAction(provider.id() + ":aim")
                            || provider.isUsedInCombatRound("aim_pass_" + combat.strikePass())) {
                        return false;
                    }
                    boolean hadCancelledAim = game.view().currentAction()
                            .flatMap(a -> a.optionalString(Attributes.CANCELLED_PLAYED_CARDS))
                            .map(raw -> Arrays.stream(raw.split(","))
                                    .map(String::trim)
                                    .filter(t -> t.startsWith(provider.id() + ":"))
                                    .map(t -> t.substring(t.indexOf(':') + 1))
                                    .map(game.cards()::byId)
                                    .anyMatch(c -> c != null && c.isAim()))
                            .orElse(false);
                    if (hadCancelledAim) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(mikael -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    PlayerView ctrl = game.view().player(mikael.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    String passKey = combat.id() + ":" + combat.round() + ":" + combat.strikePass();
                    mikael.set("usedPass:" + actionId, passKey);

                    Optional<CardView> aimOpt = ctrl.library().stream()
                            .filter(c -> c.optionalCard().map(Card::isAim).orElse(false))
                            .findFirst();
                    aimOpt.ifPresent(aimCard -> {
                        Card aimStatic = aimCard.optionalCard().orElse(null);
                        if (aimStatic == null) {
                            return;
                        }
                        Optional<GameActionDefinition> usableDef = aimStatic.gameActions(game)
                                .filter(def -> def.type() == GameActionType.COMBAT)
                                .filter(def -> def.isAssignable(game, mikael))
                                .filter(def -> def.combatEffectDefinition().isPresent())
                                .findFirst();
                        if (usableDef.isEmpty()) {
                            return;
                        }
                        CombatEffectDefinition combatDef = usableDef.get().combatEffectDefinition().get();
                        CombatEffectView effectView = CombatEffectView.builder(game)
                                .combatId(combat.id())
                                .definitionId(combatDef.id())
                                .duration(combatDef.duration())
                                .usesRemaining(combatDef.initialUses())
                                .index(combat.nextEffectSequence())
                                .subjectId(mikael.id())
                                .sourceCardId(aimCard.id())
                                .cardId(aimStatic.id())
                                .build();
                        combat.reconcile();
                        combatDef.onAttach(game, combat, effectView);
                        combat.markRoundUsedAction(mikael.id() + ":aim");
                        mikael.markUsedInCombatRound("aim_pass_" + combat.strikePass());

                        Optional<View> goggles = mikael.attachedViews().stream()
                                .filter(v -> v.isInPlay() && !v.isAnyContested()
                                        && "101106".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .findFirst();
                        if (goggles.isPresent()) {
                            aimCard.moveTo(Region.IN_PLAY);
                            goggles.get().attachView(aimCard);
                        } else {
                            aimCard.set(Attributes.INDEX, ctrl.ashHeap().size());
                            aimCard.moveTo(Region.ASH_HEAP);
                        }
                    });
                    CryptCardHelpers.shuffleLibrary(ctrl);
                    ctrl.reconcile();
                    combat.reconcile();
                }));
    }

    private static boolean hasEquippedGun(View minion) {
        return minion.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .anyMatch(CryptCardsMfToMz::isGunWeaponView);
    }

    private static boolean isGunWeaponView(View weaponView) {
        if (weaponView == null) {
            return false;
        }
        return weaponView.optionalCard()
                .filter(c -> !Boolean.parseBoolean(c.get(Attributes.NOT_GUN)))
                .flatMap(Card::weaponDefinition)
                .filter(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                .isPresent();
    }

/**
     * Builds the once-per-action bleed boost of {@code Mina Grotius} ({@code 200992}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder minaBurnBloodForBleed() {
        return CryptCardHelpers.oncePerActionBurnBloodForBleed(
                "200992:burn_for_bleed",
                "Mina Grotius: Burn 1 Blood for +1 Bleed (Once Per Action)",
                MINA_BLEED_ACTION,
                false);
    }

/**
     * Builds the unlock-phase ability of {@code Miriam Benyona} ({@code 200995}): during
     * controller's unlock phase, move 1 blood from Miriam to a ready vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder miriamUnlockMoveBlood() {
        String actionId = "200995:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Miriam Benyona: Move 1 Blood to a Ready Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(miriam -> findOtherReadyVampires(av.game(), miriam))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && !findOtherReadyVampires(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(miriam -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (miriam.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(miriam, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            miriam.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the once-per-action reflex cancel ability of {@code Mithras} ({@code 201001}): once
     * each action Mithras performs, burn 2 blood to cancel a reaction card as it is played by a
     * younger vampire (no cost is paid).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder mithrasCancelYoungerReaction() {
        return GameActionDefinitionBuilder.create("201001:cancel_younger_reaction")
                .name("Mithras: Burn 2 Blood to Cancel Reaction Card Played by a Younger Vampire")
                .use()
                .reflex()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)) {
                        return false;
                    }
                    ActionView ongoing = game.view().currentAction().orElse(null);
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    if (ongoing == null || pending == null) {
                        return false;
                    }
                    boolean mithrasActing = provider.id().equals(ongoing.actingMinionId());
                    if (!mithrasActing
                            || ongoing.id().toString().equals(
                                    provider.optionalString(MITHRAS_CANCELLED_ACTION).orElse(null))
                            || pending.definition().type() != GameActionType.REACTION
                            || pending.provider().flatMap(View::optionalCard).isEmpty()) {
                        return false;
                    }
                    View reactingMinion = pending.subject().orElse(null);
                    if (reactingMinion == null || !CardRequirements.isVampire().test(game, reactingMinion)) {
                        return false;
                    }
                    int mithrasCap = provider.integerValue(Attributes.CAPACITY, 0).value();
                    int reactorCap = reactingMinion.integerValue(Attributes.CAPACITY, 0).value();
                    return reactorCap < mithrasCap;
                })
                .evaluate((game, av) -> av.provider().ifPresent(mithras -> game.view().currentAction()
                        .ifPresent(ongoing -> {
                            if (mithras.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                StandardGameActions.payBlood(mithras, 2);
                                mithras.set(MITHRAS_CANCELLED_ACTION, ongoing.id().toString());
                                av.cancelParent();
                            }
                        })));
    }

private static ActionModifier mollyPreyNonCamarillaBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id()) || actingMinion.controllerId() == null) {
                    return 0;
                }
                PlayerView ctrl = game.view().player(actingMinion.controllerId());
                UUID preyId = ctrl != null ? ctrl.preyId() : null;
                if (preyId == null) {
                    return 0;
                }
                boolean preyHasNonCam = game.views().anyMatch(v ->
                        (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                && !v.isContested()
                                && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && v.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA);
                return preyHasNonCam ? 1 : 0;
            }
        };
    }

private static ReferendumModifier mollyPreyNonCamarillaBonus() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id()) || minion.controllerId() == null) {
                    return 0;
                }
                PlayerView ctrl = game.view().player(minion.controllerId());
                UUID preyId = ctrl != null ? ctrl.preyId() : null;
                if (preyId == null) {
                    return 0;
                }
                boolean preyHasNonCamarilla = game.views().anyMatch(v ->
                        (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                && !v.isContested()
                                && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && v.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA);
                return preyHasNonCamarilla ? 1 : 0;
            }
        };
    }

/**
     * Builds the stealth-granting ability of {@code Montano} ({@code 201006}): during an action,
     * burn 1 blood from Montano (even while locked or in torpor) to give a controlled acting minion
     * {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder montanoBurnBloodForStealth() {
        return GameActionDefinitionBuilder.create("201006:burn_for_stealth")
                .name("Montano: Burn 1 Blood to Give Controlled Acting Minion +1 Stealth")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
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
                    if (action == null
                            || action.state() != ActionState.BLOCK_ATTEMPT
                            || action.blockingMinionId().isEmpty()
                            || action.intercept() < action.stealth()
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return actor != null && provider.controllerId().equals(actor.controllerId());
                })
                .evaluate((game, av) -> av.provider().ifPresent(montano -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (montano.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(montano, 1);
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                }));
    }

    /**
     * Builds the political action of {@code Montecalme} ({@code 201007}): call a referendum to
     * burn any location as a +1 stealth political action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder montecalmeBurnLocationPolitical() {
        String actionId = "201007:burn_location_ref";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Montecalme: Call Referendum to Burn Any Location (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("201007:ref")
                        .term(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                                .candidates(av -> av.game().views()
                                        .filter(View::isInPlay)
                                        .filter(v -> !v.isAnyContested())
                                        .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .filter(v -> !v.isAnyContested())
                                .ifPresent(loc -> {
                                    loc.burn(Region.ASH_HEAP);
                                    game.reconcile();
                                })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> !actor.isAnyContested()
                                && game.view().currentWindow() == GameWindow.MINION_PHASE_ACTION
                                && game.view().currentAction().isEmpty()
                                && game.view().currentGameAction().isEmpty()
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && v.optionalCard().map(Card::isLocation).orElse(false))));
    }

/**
     * Builds the Bishop-claiming ability of {@code Monty Coven} ({@code 201008}): after Monty burns
     * a titled vampire, he can become a Bishop.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder montyBecomeBishop() {
        String actionId = "201008:become_bishop";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Monty Coven: Become a Bishop")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && CardRequirements.hasSect(Sect.SABBAT).test(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalInteger(MONTY_PENDING_TITLE_VOTES, -1) >= 0)
                .evaluate((game, av) -> av.provider().ifPresent(monty -> {
                    monty.set(MONTY_PENDING_TITLE_VOTES, (String) null);
                    monty.set(Attributes.TITLE, Title.BISHOP);
                    monty.set(Attributes.CITY, (String) null);
                    game.reconcile();
                }));
    }

    /**
     * Builds the Priscus-claiming ability of {@code Monty Coven} ({@code 201008}): after Monty
     * burns a titled vampire whose title was worth 3 or more votes, he can become a Priscus instead.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder montyBecomePriscus() {
        String actionId = "201008:become_priscus";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Monty Coven: Become a Priscus")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && CardRequirements.hasSect(Sect.SABBAT).test(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalInteger(MONTY_PENDING_TITLE_VOTES, -1) >= 3)
                .evaluate((game, av) -> av.provider().ifPresent(monty -> {
                    monty.set(MONTY_PENDING_TITLE_VOTES, (String) null);
                    monty.set(Attributes.TITLE, Title.PRISCUS);
                    monty.set(Attributes.CITY, (String) null);
                    game.reconcile();
                }));
    }

    /**
     * Cost modifier for {@code Murat} ({@code 201022}): combat cards requiring Serpentis
     * ({@code [ser]}) cost Ministries 1 additional blood when in combat with Murat (supporting
     * dual-type {@code Action Modifier / Combat} cards played as combat cards and respecting the
     * active mode's required disciplines on choice-discipline cards).
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier muratSerpentisCombatSurcharge() {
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
                if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                    return CostDelta.ZERO;
                }
                boolean isCombatPlay = ctx.actionType() == GameActionType.COMBAT
                        || (ctx.actionType() == null
                                && "Combat".equalsIgnoreCase(ctx.card().get(Card.TYPE)));
                if (!isCombatPlay) {
                    return CostDelta.ZERO;
                }
                if (!requiresSerpentisForContext(ctx)) {
                    return CostDelta.ZERO;
                }
                if (!CardRequirements.hasClan("Ministry").test(ctx.game(), ctx.payingMinion())) {
                    return CostDelta.ZERO;
                }
                CombatView combat = ctx.game().view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(ctx.payingMinion().id())) {
                    return CostDelta.ZERO;
                }
                UUID oppId = combat.opposingMinionId(ctx.payingMinion().id());
                if (oppId == null || !ctx.game().hasView(oppId)) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || source.isAnyContested()
                            || !oppId.equals(source.id())) {
                        return CostDelta.ZERO;
                    }
                    return CostDelta.blood(1);
                }
                View opp = ctx.game().getView(oppId);
                if (opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !opp.isAnyContested()
                        && "201022".equals(opp.optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.blood(1);
                }
                return CostDelta.ZERO;
            }
        };
    }

    private static boolean requiresSerpentisForContext(CostModifier.CostContext ctx) {
        Optional<GameActionView> activeAction = ctx.game().view().currentGameAction();
        if (activeAction.isPresent()) {
            List<String> reqDiscs = activeAction.get().definition().requiredDisciplines();
            if (reqDiscs != null && !reqDiscs.isEmpty()) {
                return reqDiscs.stream().anyMatch(d -> {
                    String normalized = DisciplineHelper.toDiscipline(d);
                    return Disciplines.SERPENTIS.equalsIgnoreCase(d)
                            || Disciplines.SERPENTIS.equalsIgnoreCase(normalized);
                });
            }
        }
        String serAttr = ctx.card().get(Disciplines.SERPENTIS);
        return serAttr != null && !serAttr.isBlank();
    }

private static CombatModifier suppressAnimalRetainersWhileActingOrInCombat() {
        return new CombatModifier() {
            @Override
            public boolean suppressesPermanent(Game game, View source, View permanent) {
                Card card = permanent.optionalCard().orElse(null);
                if (card == null || !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                    return false;
                }
                String sub = card.get(Card.SUBTYPE);
                if (sub == null || !sub.toLowerCase(Locale.ROOT).contains("animal")) {
                    return false;
                }
                boolean acting = game.view().currentAction()
                        .map(ActionView::actingMinion)
                        .filter(a -> source.id().equals(a.id()))
                        .isPresent();
                if (acting) {
                    return true;
                }
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && game.view().currentCombat()
                                .map(c -> c.isCombatant(source.id()))
                                .orElse(false);
            }
        };
    }

    /**
     * Builds the round-1 set-range-to-long ability of {@code Michael diCarlo} ({@code 200981}):
     * if Michael performs a successful action to enter combat with a minion, he can set the range
     * for the first round of the resulting combat to long ({@code [RTR 19970630]} /
     * {@code [ANK 20180720]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder michaelDiCarloSetRangeLong() {
        String actionId = "200981:set_range_long";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Michael diCarlo: Set Round 1 Range to Long")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || combat.round() != 1
                            || combat.step() != CombatStep.BEFORE_RANGE
                            || !provider.id().equals(combat.actingMinionId())
                            || combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                            || combat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    return combat.parentAction()
                            .filter(a -> provider.id().equals(a.actingMinionId()))
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(michael -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    combat.setRangeBeforeDetermine(michael.id(), CombatRange.LONG, null);
                }));
    }

    /**
     * Builds the library-search action of {@code Mistress Fanchon} ({@code 200999}): search
     * controller's library for a minion card, reveal it, and move it to hand as a +1 stealth
     * undirected action (shuffling library afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder mistressFanchonSearchMinionCard() {
        String actionId = "200999:search_minion_card";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Mistress Fanchon: Search Library for a Minion Card (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            action.targetCard()
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                                    .filter(c -> ctrl.id().equals(c.ownerId()))
                                    .filter(c -> c.optionalCard().map(Card::isMinionCard).orElse(false))
                                    .ifPresent(found -> {
                                        found.set(Attributes.INDEX, ctrl.hand().size());
                                        found.moveTo(Region.HAND);
                                    });
                            CryptCardHelpers.shuffleLibrary(ctrl);
                            ctrl.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> {
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            if (ctrl == null) {
                                return List.of();
                            }
                            return ctrl.library().stream()
                                    .filter(c -> c.optionalCard().map(Card::isMinionCard).orElse(false))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor.isAnyContested()
                                    || game.view().currentWindow() != GameWindow.MINION_PHASE_ACTION
                                    || game.view().currentAction().isPresent()
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null && ctrl.library().stream()
                                    .anyMatch(c -> c.optionalCard().map(Card::isMinionCard).orElse(false));
                        }));
    }

    /**
     * Builds the younger-vampire vote-against blood tax of {@code Mithras (G6)} ({@code 201645}):
     * younger vampires must burn 1 blood to cast votes or ballots against a referendum called by
     * Mithras (applies in torpor per {@code [LSJ 20011022]}).
     *
     * @return configured {@link ReferendumModifier}
     */
    private static ReferendumModifier mithrasG6VoteAgainstTax() {
        return new ReferendumModifier() {
            @Override
            public boolean requiresBloodToVoteAgainst(
                    Game game, ReferendumView referendum, View source, View minion) {
                if (!source.isInPlay() || source.isAnyContested() || minion == null
                        || !CardRequirements.isVampire().test(game, minion)
                        || !referendum.callingMinionId().map(source.id()::equals).orElse(false)) {
                    return false;
                }
                int mithrasCap = source.integerValue(Attributes.CAPACITY, 0).value();
                int voterCap = minion.integerValue(Attributes.CAPACITY, 0).value();
                return voterCap < mithrasCap;
            }
        };
    }

    /**
     * Builds the younger-vampire block-attempt blood tax of {@code Mithras (G6)} ({@code 201645}):
     * younger vampires must burn 1 blood to attempt to block Mithras (applies in torpor per
     * {@code [LSJ 20011022]}).
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier mithrasG6YoungerBlockTax() {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.isInPlay() || source.isAnyContested()
                        || actor == null || !source.id().equals(actor.id())
                        || blocker == null || !CardRequirements.isVampire().test(game, blocker)) {
                    return 0;
                }
                int mithrasCap = source.integerValue(Attributes.CAPACITY, 0).value();
                int blockerCap = blocker.integerValue(Attributes.CAPACITY, 0).value();
                return blockerCap < mithrasCap ? 1 : 0;
            }
        };
    }

    /**
     * Builds the innate ranged burn-retainer strike of {@code Morlock} ({@code 201011}):
     * strike, ranged: burn a retainer employed by the opposing minion.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder morlockBurnRetainerStrike() {
        StrikeDefinition strike = StrikeDefinition.builder("201011:burn_retainer", StrikeKind.SPECIAL)
                .allowedRanges(Set.of(CombatRange.CLOSE, CombatRange.LONG))
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    if (oppId == null || !game.hasView(oppId)) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    opp.attachedViews().stream()
                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                            .filter(v -> v.optionalCard()
                                    .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                    .orElse(false))
                            .findFirst()
                            .ifPresent(retainer -> StandardGameActions.burnPermanentToAshHeap(game, retainer));
                })
                .build();
        return CombatEffectDefinition.builder("201011:burn_retainer")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(strike);
    }

    /**
     * Builds the burned-in-combat pool trigger of {@code Mr. Noir} ({@code 201016}): after Mr.
     * Noir is burned in combat, controller gains 2 pool.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder mrNoirBurnedInCombatPoolTrigger() {
        return TriggerDefinitionBuilder.create("201016:burned_in_combat_pool")
                .name("Mr. Noir: Gain 2 Pool After Burned in Combat")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> {
                    if (context.wasContested() || context.combatOpponentId().isEmpty()) {
                        return;
                    }
                    UUID prevCtrlId = context.previousControllerId().orElse(null);
                    if (prevCtrlId == null) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(prevCtrlId);
                    if (ctrl != null && !ctrl.isOusted()) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 2);
                    }
                });
    }

    /**
     * Builds the diablerie trigger of {@code Mugur Sabau} ({@code 201018}): each time Mugur
     * commits diablerie, increments his persistent {@link Attributes#MUGUR_DIABLERIE_BLEED}
     * counter by 1.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder mugurDiablerieBleedTrigger() {
        return TriggerDefinitionBuilder.create("201018:diablerie_bleed_bonus")
                .name("Mugur Sabau: Permanent +1 Bleed After Committing Diablerie")
                .onDiablerieCompleted()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .filter(v -> !v.isAnyContested())
                        .ifPresent(mugur -> mugur.set(
                                Attributes.MUGUR_DIABLERIE_BLEED,
                                mugur.optionalInteger(Attributes.MUGUR_DIABLERIE_BLEED, 0) + 1)));
    }

    /**
     * Builds the stacking bleed attribute effect of {@code Mugur Sabau} ({@code 201018}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect mugurDiablerieBleedEffect() {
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
                if (host == null || host.isAnyContested()) {
                    return value;
                }
                int bonus = host.optionalInteger(Attributes.MUGUR_DIABLERIE_BLEED, 0);
                if (bonus <= 0) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + bonus),
                        "+" + bonus + " bleed from diablerie (Mugur Sabau)");
            }
        };
    }

    /**
     * Builds the block-attempt blood cost of {@code Muhandis} ({@code 201019}): Muhandis must burn
     * 1 blood to attempt to block a vampire.
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier muhandisBlockVampireBloodCost() {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.isInPlay() || source.isAnyContested()
                        || blocker == null || !source.id().equals(blocker.id())
                        || actor == null || !CardRequirements.isVampire().test(game, actor)) {
                    return 0;
                }
                return 1;
            }
        };
    }

    /**
     * Builds the unlock-phase Gehenna burn trigger of {@code Mukhtar Bey} ({@code 201021}): if
     * there are five or more Gehenna cards in play during controller's unlock phase, burn Mukhtar.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder mukhtarFiveGehennaUnlockBurnTrigger() {
        return TriggerDefinitionBuilder.create("201021:five_gehenna_burn")
                .name("Mukhtar Bey: Burn If Five Gehenna Cards Are in Play During Unlock Phase")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .filter(v -> !v.isAnyContested())
                        .ifPresent(mukhtar -> {
                            UUID activePlayerId = context.actingPlayerId()
                                    .or(() -> game.view().optionalId(Attributes.ACTIVE_PLAYER))
                                    .orElse(null);
                            if (activePlayerId == null || !activePlayerId.equals(mukhtar.controllerId())) {
                                return;
                            }
                            long gehennaCount = game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> v.optionalCard().map(Card::isGehenna).orElse(false))
                                    .count();
                            if (gehennaCount >= 5) {
                                mukhtar.burn(Region.ASH_HEAP);
                                game.reconcile();
                            }
                        }));
    }

    /**
     * Builds the unlock-phase Ahrimane transformation ability of {@code Muricia} ({@code 201023}):
     * during controller's unlock phase, a controlled {@code Gangrel antitribu} may burn 1 blood to
     * become a sterile {@code Ahrimane} and gain 1 level of Spiritus ({@code [spi]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder muriciaTransformAhrimane() {
        String actionId = "201023:transform_ahrimane";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Muricia: Burn 1 Blood to Become a Sterile Ahrimane (+1 Spiritus)")
                .use()
                .assignable(isVampire())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && subject != null
                        && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !subject.isAnyContested()
                        && provider.controllerId().equals(subject.controllerId())
                        && isVampire().test(game, subject)
                        && hasClan("Gangrel antitribu").test(game, subject)
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && game.view().phase() == Phase.UNLOCK
                        && subject.controllerId().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    if (vamp.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(vamp, 1);
                    vamp.set(Attributes.CLAN, "Ahrimane");
                    vamp.set(Card.STERILE, true);
                    DisciplineLevel current = vamp.enumValue(
                            Disciplines.SPIRITUS, DisciplineLevel.class, DisciplineLevel.NONE).value();
                    vamp.set(Disciplines.SPIRITUS, current.addLevel());
                    game.reconcile();
                }));
    }

    /**
     * Builds the unlock-phase library-peek ability of {@code Myrna Goldman} ({@code 201028}):
     * during controller's unlock phase, look at the top 3 cards of controller's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder myrnaPeekTop3() {
        String actionId = "201028:peek_top_3";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Myrna Goldman: Look at Top 3 Cards of Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(myrna -> {
                    PlayerView ctrl = game.view().player(myrna.controllerId());
                    if (ctrl == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    List<CardView> top3 = ctrl.library().stream().limit(3).toList();
                    top3.forEach(c -> c.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id()));
                    String csv = top3.stream()
                            .map(c -> c.id().toString())
                            .collect(Collectors.joining(","));
                    myrna.set(Attributes.MYRNA_PEEKED_TOP3, csv);
                    myrna.markUsedThisTurn(actionId);
                }));
    }
}
