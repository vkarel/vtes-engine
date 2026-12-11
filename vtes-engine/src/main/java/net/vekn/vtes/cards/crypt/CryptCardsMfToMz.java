package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.Collections;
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
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.EntityType;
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
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.ANJA_UNLOCK_ROUND, -1) == round) {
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
                                    View actor = action.actingMinion().orElse(null);
                                    if (actor == null || actor.id().equals(provider.id())
                                            || !subject.id().equals(actor.controllerId())
                                            || actor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || !hasClan("Hecata").test(game, actor)) {
                                        return false;
                                    }
                                    boolean usedObl = action.optionalString(Attributes.ACTION_DISCIPLINES_USED)
                                            .map(s -> java.util.Arrays.stream(s.split(","))
                                                    .anyMatch(d -> "obl".equalsIgnoreCase(d.trim())))
                                            .orElse(false);
                                    boolean cardRequiresHecataOrObl = action.optionalCardId()
                                            .map(id -> game.cards().byId(id))
                                            .map(c -> "Hecata".equalsIgnoreCase(c.get(Card.CLAN))
                                                    || c.get(Disciplines.OBLIVION) != null)
                                            .orElse(false);
                                    return usedObl || cardRequiresHecataOrObl;
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(anja ->
                                        game.view().currentAction()
                                                .flatMap(ActionView::actingMinion)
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
                        .disciplines("obf qui CEL"));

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
                        .bleed(3));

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
                        .strength(2));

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
                        .providedGameAction(montecalmeBurnLocationPolitical()));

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
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().phase() != Phase.DISCARD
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
                                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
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
                        .bleed(2));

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
                        .disciplines("ani cel FOR PRO"));

        add(cards, CardBuilder.create("201016")
                        .name("Mr. Noir (G4)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for obe")
                        .scarce());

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
                        .disciplines("vic CEL NEC OBF PRO"));

        add(cards, CardBuilder.create("201019")
                        .name("Muhandis (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for qui AUS CEL PRE")
                        .bleed(2));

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
                        .disciplines("obf pot FOR PRE QUI"));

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
                        .strength(2));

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
                                .assignable(vampireOfClan("Toreador"))
                                .usable((game, provider, subject) -> {
                                    if (provider == null
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || provider.isContested()
                                            || subject == null
                                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject.isContested()
                                            || !isVampire().test(game, subject)
                                            || !hasClan("Toreador").test(game, subject)
                                            || provider.controllerId().equals(subject.controllerId())
                                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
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
                                            .filter(ref -> !ref.hasUsedPollingAbility(subject.id(), "201026:force_vote"))
                                            .filter(ref -> ref.availableVotesForMinion(provider) > 0
                                                    || ref.availableBallotsForMinion(provider) > 0)
                                            .isPresent();
                                })
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(subject -> {
                                    StandardGameActions.paySubjectBlood(av, 1);
                                    if (provider instanceof CardView cv) {
                                        cv.gainBlood(1);
                                    } else if (provider instanceof MinionView mv) {
                                        mv.gainBlood(1);
                                    }
                                    game.view().currentReferendum().ifPresent(ref -> {
                                        ref.setForcedVoteController(provider.id(), subject.controllerId(), "Mustafa, The Heir");
                                        ref.markPollingAbilityUsed(subject.id(), "201026:force_vote");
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
                        .bleed(2));
    }

private static final String MICHAEL_DRAWN_COMBAT = "michaelDrawnCombat";

/** Serialized UUID attribute on {@code Miguel Cordovera} storing his previous controller while borrowed. */
    private static final String MIGUEL_PREVIOUS_CONTROLLER = "miguelPreviousController";

private static final String MINA_BLEED_ACTION = "minaBleedAction";

private static final String MITHRAS_CANCELLED_ACTION = "mithrasCancelledAction";

/** Serialized vampire attribute storing the vote value of a titled vampire recently burned by Monty Coven. */
    public static final String MONTY_PENDING_TITLE_VOTES = "montyPendingTitleVotes";

private static List<UUID> findOtherReadyVampires(Game game, View miriam) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(miriam.id()))
                .filter(v -> isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findReadyCamarillaVampires(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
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
                if (!source.id().equals(target.id())) {
                    return false;
                }
                UUID dmgSrcId = packet.sourceEntityId();
                if (dmgSrcId != null && game.hasView(dmgSrcId)
                        && game.getView(dmgSrcId).optionalCard()
                                .map(c -> c.weaponDefinition().isPresent()).orElse(false)) {
                    return true;
                }
                if (combat != null && packet.sourceKind() == DamageSourceKind.MINION) {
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
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return combat != null
                            && combat.isCombatant(provider.id())
                            && !combat.id().toString().equals(
                                    provider.optionalString(MICHAEL_DRAWN_COMBAT).orElse(null))
                            && ctrl != null
                            && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(michael -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            PlayerView ctrl = game.view().player(michael.controllerId());
                            if (ctrl == null || ctrl.library().isEmpty()) {
                                return;
                            }
                            michael.set(MICHAEL_DRAWN_COMBAT, combat.id().toString());
                            net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                        })));
    }

/**
     * Builds the referendum vote-forcing ability of {@code Michael Luther} ({@code 200982}): lock
     * Michael during a referendum to change the votes and ballots of a Camarilla vampire to votes
     * and ballots of controller's choice.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder michaelLockForceCamarillaVotes() {
        return GameActionDefinitionBuilder.create("200982:lock_force_cam_votes")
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
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && !findReadyCamarillaVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(michael -> game.view().currentReferendum()
                        .ifPresent(ref -> av.optionalId(Attributes.TARGET_MINION)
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
                                }))));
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
                            || provider.isContested()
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
                    if (pending == null) {
                        return false;
                    }
                    UUID oppId = combat.opposingMinionId(provider.id());
                    if (!oppId.equals(pending.subjectId().orElse(null))) {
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
                if (host == null || host.isContested()) {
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
                        .filter(v -> !v.isContested())
                        .ifPresent(mictlan -> {
                            UUID ctrlId = mictlan.controllerId();
                            if (ctrlId == null) {
                                return;
                            }
                            game.views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !v.id().equals(mictlan.id()))
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(game, v))
                                    .toList()
                                    .forEach(other -> StandardGameActions.gainBloodCapped(other, 1));
                        }));
    }

/**
     * Builds the Sabbat bleed-boost ability of {@code Miguel Santo Domingo} ({@code 200987}):
     * during a bleed action by another controlled Sabbat vampire, burn 1 blood from Miguel to give
     * it {@code +1} bleed.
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
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.state() == ActionState.RESOLVING
                            || action.state() == ActionState.RESOLVED) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    return actor != null
                            && !actor.id().equals(provider.id())
                            && provider.controllerId().equals(actor.controllerId())
                            && CardRequirements.isVampire().test(game, actor)
                            && CardRequirements.hasSect(Sect.SABBAT).test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(miguel -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (miguel.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(miguel, 1);
                                action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            }
                        })));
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
                            || provider.isContested()
                            || provider.optionalId(MIGUEL_PREVIOUS_CONTROLLER).isPresent()
                            || subject == null) {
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
     * ({@code 200986}): restores control to his previous controller when the minion phase ends.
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
                            miguel.set(Attributes.CONTROLLER, prevCtrl);
                            miguel.set(MIGUEL_PREVIOUS_CONTROLLER, (UUID) null);
                            game.reconcile();
                        })))
                .build();
    }

/**
     * Builds the gun-aim library search ability of {@code Mikael Birkholm} ({@code 200988}): as
     * Mikael chooses a strike in combat, find the first Aim card in controller's library into hand
     * (and shuffle library).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder mikaelSearchAimAbility() {
        String actionId = "200988:search_aim";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Mikael Birkholm: Find First Aim Card in Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat()
                                .filter(c -> c.isCombatant(provider.id()))
                                .filter(c -> c.step() == CombatStep.BEFORE_STRIKES
                                        || c.step() == CombatStep.CHOOSE_STRIKES)
                                .filter(c -> !(c.id() + ":" + c.round()).equals(
                                        provider.optionalString("usedRound:" + actionId).orElse(null)))
                                .isPresent()
                        && !game.view().player(subject.id()).library().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(mikael -> {
                    PlayerView ctrl = game.view().player(mikael.controllerId());
                    Optional<CardView> aim = ctrl.library().stream()
                            .filter(c -> c.optionalCard().map(Card::isAim).orElse(false))
                            .findFirst();
                    aim.ifPresent(card -> {
                        card.set(Attributes.INDEX, ctrl.hand().size());
                        card.moveTo(Region.HAND);
                    });
                    List<CardView> remaining = new ArrayList<>(ctrl.library());
                    Collections.shuffle(remaining);
                    for (int i = 0; i < remaining.size(); i++) {
                        remaining.get(i).set(Attributes.INDEX, i);
                    }
                    ctrl.reconcile();
                    game.view().currentCombat()
                            .ifPresent(c -> mikael.set("usedRound:" + actionId, c.id() + ":" + c.round()));
                }));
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
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(miriam -> findOtherReadyVampires(av.game(), miriam))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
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
                    boolean mithrasActing = ongoing.actingMinion()
                            .map(a -> provider.id().equals(a.id()))
                            .orElse(false);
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
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.BLOCK_ATTEMPT
                            || action.blockingMinionId().isEmpty()
                            || action.intercept() < action.stealth()) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    return actor != null && provider.controllerId().equals(actor.controllerId());
                })
                .evaluate((game, av) -> av.provider().ifPresent(montano -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (montano.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(montano, 1);
                                action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            }
                        })));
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
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(View::isInPlay)
                                        .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(loc -> {
                                    loc.burn(Region.ASH_HEAP);
                                    game.reconcile();
                                })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> game.views()
                                .anyMatch(v -> v.isInPlay()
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
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && provider.optionalInteger(MONTY_PENDING_TITLE_VOTES, -1) >= 0)
                .evaluate((game, av) -> av.provider().ifPresent(monty -> {
                    monty.set(MONTY_PENDING_TITLE_VOTES, (String) null);
                    monty.set(Attributes.TITLE, Title.BISHOP);
                    monty.set(Attributes.CITY, (String) null);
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
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && provider.optionalInteger(MONTY_PENDING_TITLE_VOTES, -1) >= 3)
                .evaluate((game, av) -> av.provider().ifPresent(monty -> {
                    monty.set(MONTY_PENDING_TITLE_VOTES, (String) null);
                    monty.set(Attributes.TITLE, Title.PRISCUS);
                    monty.set(Attributes.CITY, (String) null);
                }));
    }

/**
     * Cost modifier for {@code Murat} ({@code 201022}): combat cards requiring Serpentis
     * ({@code [ser]}) cost Ministries 1 additional blood when in combat with Murat.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier muratSerpentisCombatSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Combat".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.card().get(Disciplines.SERPENTIS) == null || ctx.card().get(Disciplines.SERPENTIS).isBlank()) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!CardRequirements.hasClan("Ministry").test(ctx.game(), ctx.payingMinion())) {
                return CostModifier.CostDelta.ZERO;
            }
            CombatView combat = ctx.game().view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(ctx.payingMinion().id())) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID oppId = combat.opposingMinionId(ctx.payingMinion().id());
            if (oppId != null && ctx.game().hasView(oppId)) {
                View opp = ctx.game().getView(oppId);
                if (!opp.isContested() && "201022".equals(opp.optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostModifier.CostDelta.blood(1);
                }
            }
            return CostModifier.CostDelta.ZERO;
        };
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
                        .flatMap(ActionView::actingMinion)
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
}
