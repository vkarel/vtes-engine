package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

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
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.controlsEdge;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isAwakeForCurrentAction;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsG, 85 cards).
 */
public final class CryptCardsG {

    private CryptCardsG() {
    }

    /**
     * Registers part 1 of CryptCardsG (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200487")
                        .name("Gabi (G6)")
                        .type("Vampire")
                        .subtype("Budapest")
                        .clan("Blood Brother")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for SAN VIC")
                        .sterile());

        add(cards, CardBuilder.create("200488")
                        .name("Gabriel de Cambrai (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel dem obf pre")
                        .blackHand());

        add(cards, CardBuilder.create("201527")
                        .name("Gabriel Tremblay (G6)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus pot pro")
                        .stealth(-1));

        add(cards, CardBuilder.create("200489")
                        .name("Gabrielle di Righetti (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("obf pot ANI AUS DOM THA")
                        .providedGameAction(gabrielleStealBloodOrLifeAction()));

        add(cards, CardBuilder.create("200490")
                        .name("Gabrin (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom for ANI CHI")
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("200490", "chi", false))
                        .gameAction(gabrinLockAllyOrYoungerAction()));

        add(cards, CardBuilder.create("200491")
                        .name("Ga\u00ebl Pilet (G2)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi pre FOR MEL")
                        .actionModifier(maxInterceptCap(1)));

        add(cards, CardBuilder.create("200492")
                        .name("Ganesh (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("CHI DEM FOR")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Giovanni", 1)));

        add(cards, CardBuilder.create("200493")
                        .name("Ganhuru (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel pro FOR PRE")
                        .trigger(ganhuruUbendeBleedPoolTrigger())
                        .combatEffect(ganhuruCombatEffect().build()));

        add(cards, CardBuilder.create("200494")
                        .name("Garret (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre"));

        add(cards, CardBuilder.create("200495")
                        .name("Gaspare Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel nec POT")
                        .strength(2)
                        .providedGameAction(gaspareReturnVampireToCrypt()));

        add(cards, CardBuilder.create("201672")
                        .name("Gathii (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("obf ANI PRE")
                        .providedGameAction(GameActionDefinitionBuilder.create("201672:reveal_top")
                                .name("Gathii: Reveal Top of Library")
                                .use()
                                .assignable(CardRequirements.isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || subject == null || !provider.controllerId().equals(subject.id())) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null
                                            || !provider.id().equals(action.actingMinionId())
                                            || action.state() != ActionState.BLOCK_ATTEMPT
                                            || action.blockingMinionId().isEmpty()
                                            || action.intercept() < action.stealth()
                                            || action.id().equals(provider.optionalId(Attributes.GATHII_REVEAL_ACTION_ID).orElse(null))) {
                                        return false;
                                    }
                                    PlayerView ctrl = game.getView(subject.id(), PlayerView.class);
                                    return !ctrl.library().isEmpty();
                                })
                                .evaluate((game, actionView) -> {
                                    View provider = actionView.provider().orElse(null);
                                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (provider == null || playerId == null || action == null) {
                                        return;
                                    }
                                    PlayerView ctrl = game.getView(playerId, PlayerView.class);
                                    List<CardView> lib = ctrl.library();
                                    if (lib.isEmpty()) {
                                        return;
                                    }
                                    CardView top = lib.getFirst();
                                    if ("Master".equals(top.card().get(Card.TYPE))) {
                                        StandardGameActions.payBlood(provider, 1);
                                    } else {
                                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                    }
                                    provider.set(Attributes.GATHII_REVEAL_ACTION_ID, action.id());
                                })));

        add(cards, CardBuilder.create("200496")
                        .name("Gatjil Munyarryun (G5)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obt pre POT")
                        .blackHand());

        add(cards, CardBuilder.create("200497")
                        .name("Gavrylo (G5)")
                        .type("Vampire")
                        .subtype("Kiev")
                        .clan("Blood Brother")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pro san")
                        .sterile()
                        .actionModifier(alliesOrYoungerBlockersInterceptDelta(-1)));

        add(cards, CardBuilder.create("201718")
                        .name("Gebeyehu Abdu (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for AUS OBL"));

        add(cards, CardBuilder.create("201548")
                        .name("Gelasia Fotiou (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pre AUS DOM"));

        add(cards, CardBuilder.create("200498")
                        .name("Gem Ghastly (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus DEM OBF")
                        .playAsClan("Ventrue"));

        add(cards, CardBuilder.create("200499")
                        .name("Gemini (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obt pot OBF")
                        .providedGameAction(geminiUnlockMoveBloodToPool()));

        add(cards, CardBuilder.create("200500")
                        .name("General Perfidio D\u00edos (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dem obf AUS")
                        .providedGameAction(perfidioUnlockToBlockLocation()));

        add(cards, CardBuilder.create("200501")
                        .name("Genevieve (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("aus dom ANI FOR PRO")
                        .referendumModifier(politicalActionVoteBonus(1)));

        add(cards, CardBuilder.create("200502")
                        .name("Gengis (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pot")
                        .providedGameAction(GameActionDefinitionBuilder.create("200502:take_control")
                                .name("Gengis: Unlock and Take Control Until End of Turn")
                                .action(ActionDefinition.builder("200502:take_control")
                                        .directed(true)
                                        .resolveAction((game, action) -> action.sourceCard()
                                                .filter(g -> g.isInPlay() && !g.isContested())
                                                .ifPresent(gengis -> {
                                                    UUID prevCtrlId = gengis.optionalId(Attributes.CONTROLLER).orElse(null);
                                                    UUID newCtrlId = action.actingPlayerId();
                                                    gengis.set(Attributes.LOCKED, false);
                                                    if (prevCtrlId != null && !prevCtrlId.equals(newCtrlId)) {
                                                        if (gengis.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).isEmpty()) {
                                                            gengis.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, prevCtrlId);
                                                        }
                                                        gengis.set(Attributes.CONTROLLER, newCtrlId);
                                                        game.checkContest(gengis);
                                                        game.view().player(prevCtrlId).reconcile();
                                                        game.view().player(newCtrlId).reconcile();
                                                    }
                                                    gengis.reconcile();
                                                })))
                                .assignable(vampireOfClan("Brujah"))
                                .usable((game, provider, subject) -> game != null
                                        && provider != null
                                        && subject != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && isReady().test(game, provider)
                                        && isReadyAndUnlocked().test(game, subject)
                                        && !subject.controllerId().equals(provider.controllerId()))));

        add(cards, CardBuilder.create("200503")
                        .name("Gengis (G3 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("aus cel pot")
                        .advanced()
                        .trigger(gengisAdvBlockedSkipUnlockTrigger())
                        .attributeEffect(mergedDisciplineLevelUpEffect(
                                Disciplines.AUSPEX, "Gengis (MERGED: +1 Auspex)"))
                        .attributeEffect(mergedDisciplineLevelUpEffect(
                                Disciplines.CELERITY, "Gengis (MERGED: +1 Celerity)")));

        add(cards, CardBuilder.create("200504")
                        .name("Genina, The Red Poet (G3)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus cel for CHI OBF THN")
                        .redList()
                        .bloodHuntSendsToTorpor()
                        .actionModifier(geninaDiablerieOrUndirectedStealth()));

        add(cards, CardBuilder.create("200505")
                        .name("Gentha Shale (G4)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot spi ANI PRE")
                        .sterile()
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Ministry", 1)));

        add(cards, CardBuilder.create("200506")
                        .name("George Frederick (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("nec obf FOR THN"));

        add(cards, CardBuilder.create("200507")
                        .name("Gerald FitzGerald (G5)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS DOM THA")
                        .blackHand()
                        .seraph()
                        .providedGameAction(geraldMakeBlackHand()));

        add(cards, CardBuilder.create("200508")
                        .name("Gerald Windham (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DOM FOR THA")
                        .stealth(1)
                        .referendumModifier(geraldWindhamUntitledVotes()));

        add(cards, CardBuilder.create("200509")
                        .name("Gerard (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom for obt"));

        add(cards, CardBuilder.create("200510")
                        .name("Gerard Rafin (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for OBF POT")
                        .providedGameAction(GameActionDefinitionBuilder.create("200510:look_prey_hand")
                                .name("Gerard Rafin: Look at Random Card from Prey's Hand")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> game != null
                                        && provider != null
                                        && isReady().test(game, provider)
                                        && !provider.isContested()
                                        && subject instanceof PlayerView player
                                        && provider.controllerId().equals(player.id())
                                        && game.view().phase() == Phase.UNLOCK
                                        && player.id().equals(game.view().activePlayerId())
                                        && !provider.isUsedThisTurn("200510:look")
                                        && player.prey() != null
                                        && !player.prey().hand().isEmpty())
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                                    if (!(actionView.controller() instanceof PlayerView player) || player.prey() == null) {
                                        return;
                                    }
                                    List<CardView> preyHand = player.prey().hand();
                                    if (preyHand.isEmpty()) {
                                        return;
                                    }
                                    CardView chosen = preyHand.get(
                                            ThreadLocalRandom.current().nextInt(preyHand.size()));
                                    provider.markUsedThisTurn("200510:look");
                                    provider.set(Attributes.LAST_REVEALED_CARD, chosen.id());
                                    String cardName = chosen.optionalCard().map(Card::name).orElse("card");
                                    game.view().appendCurrentActionLogDetail(
                                            "Gerard Rafin looks at " + cardName + " in prey's hand");
                                }))));

        add(cards, CardBuilder.create("200511")
                        .name("Gharston Roland (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pot CHI"));

        add(cards, CardBuilder.create("200512")
                        .name("Ghede (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("FOR OBF POT PRE SER")
                        .gameAction(ghedeRush())
                        .costModifier(ghedeSerpentisCombatDiscount()));

        add(cards, CardBuilder.create("200513")
                        .name("Ghivran Dalaal, The Dead God (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus chi FOR"));

        add(cards, CardBuilder.create("200514")
                        .name("Giangaleazzo, The Traitor (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Milan")
                        .disciplines("dom OBT POT PRE"));

        add(cards, CardBuilder.create("200515")
                        .name("Gianmaria Giovanni (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec obt POT"));

        add(cards, CardBuilder.create("201798")
                        .name("Gianni D'Angelo (G7)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obf pot ANI")
                        .providedGameAction(GameActionDefinitionBuilder.create("201798:intercept")
                                .name("Gianni D'Angelo: Burn 1 Blood for +1 Intercept to Another Camarilla Vampire")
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
                                    if (provider.optionalInteger(Attributes.GIANNI_INTERCEPT_ROUND, -1) == round) {
                                        return false;
                                    }
                                    return game.view().currentAction()
                                            .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                            .filter(a -> a.stealth() > a.intercept())
                                            .flatMap(ActionView::blockingMinion)
                                            .filter(b -> !b.id().equals(provider.id()))
                                            .filter(b -> subject.id().equals(b.controllerId()))
                                            .filter(b -> isVampire().test(game, b)
                                                    && hasSect(Sect.CAMARILLA).test(game, b))
                                            .isPresent();
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(gianni ->
                                        game.view().currentAction().ifPresent(action -> {
                                            StandardGameActions.payBlood(gianni, 1);
                                            action.set(Attributes.INTERCEPT,
                                                    action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                            gianni.set(Attributes.GIANNI_INTERCEPT_ROUND,
                                                    game.view().optionalInteger(Attributes.ROUND, 0));
                                        })))));

        add(cards, CardBuilder.create("200516")
                        .name("Gideon Fontaine (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("PRE"));
    }

    /**
     * Registers part 2 of CryptCardsG (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200517")
                        .name("Gilbert Duane (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Miami")
                        .disciplines("AUS DOM OBF"));

        add(cards, CardBuilder.create("201617")
                        .name("Gilbert Duane (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Miami")
                        .disciplines("AUS DOM OBF")
                        .providedGameAction(gilbertInfluenceAnarchAbility()));

        add(cards, CardBuilder.create("200518")
                        .name("Gillespi Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus DOM NEC POT")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadySect(Sect.CAMARILLA, 1)));

        add(cards, CardBuilder.create("200519")
                        .name("Gillian Krader (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dem")
                        .actionModifier(cannotPerformActionKind(
                                ActionKind.POLITICAL, "Gillian Krader cannot perform political actions")));

        add(cards, CardBuilder.create("200520")
                        .name("Giotto Verducci (G2)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pot pre DAI OBF")
                        .infernal()
                        .actionModifier(allVampireBlockersAttemptBloodCost(1))
                        .providedGameAction(giottoOtherDiscardCycle()));

        add(cards, CardBuilder.create("200521")
                        .name("Giovanni del Georgio (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("DOM NEC POT PRO")
                        .providedGameAction(giovanniAshHeapHuntAction()));

        add(cards, CardBuilder.create("200522")
                        .name("Gisela Harden, The Winnower (G2)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("aus dem FOR NEC")
                        .gameAction(giselaBurnUncontrolledAction()));

        add(cards, CardBuilder.create("200523")
                        .name("Gitane St. Claire (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ANI FOR PRO"));

        add(cards, CardBuilder.create("200524")
                        .name("Giuliano Vincenzi (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for"));

        add(cards, CardBuilder.create("201753")
                        .name("Glissando (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pre AUS CEL")
                        .path("Cathari"));

        add(cards, CardBuilder.create("200525")
                        .name("Gloria Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec DOM"));

        add(cards, CardBuilder.create("200526")
                        .name("Glycon (G3)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel for OBF POT SER")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200526", "Glycon: Enter Combat with Locked Minion", 0, 0,
                                (actor, target) -> isMinion().test(actor.game(), target)
                                        && isLocked().test(actor.game(), target))));

        add(cards, CardBuilder.create("201712")
                        .name("Gnaeus Aemilius Augustinus (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Lima")
                        .disciplines("tha DOM OBL POT PRO"));

        add(cards, CardBuilder.create("200527")
                        .name("Gold Pan Dan (G5)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel POT PRE")
                        .trigger(goldPanDanUnlockTrigger())
                        .providedGameAction(goldPanDanUnlock()));

        add(cards, CardBuilder.create("200528")
                        .name("Goratrix (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("vic ANI AUS DOM THA")
                        .bleed(2)
                        .combatEffect(goratrixRangedStealBloodEffect()));

        add(cards, CardBuilder.create("200529")
                        .name("Goratrix (G2 ADV)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("vic ANI AUS DOM THA")
                        .advanced()
                        .gameAction(goratrixAdvBurnTremereAntiAction())
                        .providedGameAction(goratrixAdvMergedBurnBleed()));

        add(cards, CardBuilder.create("201754")
                        .name("Gostoso (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for obf pot PRE")
                        .path("Cathari"));

        add(cards, CardBuilder.create("200530")
                        .name("Gotsdam, The Tired Warrior (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani AUS DOM FOR PRE")
                        .frenzyImmune());

        add(cards, CardBuilder.create("200531")
                        .name("Gracetius (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ANI CEL POT PRE QUI")
                        .strength(2)
                        .gameAction(gracetiusWakeWithEdge()));

        add(cards, CardBuilder.create("200532")
                        .name("Gracis Nostinus (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus for DOM PRE")
                        .trigger(gracisRecordFailedBlockerTrigger())
                        .trigger(gracisLockFailedBlockersOnBlockTrigger())
                        .trigger(gracisLockFailedBlockersOnSuccessTrigger()));

        add(cards, CardBuilder.create("200533")
                        .name("Graham Gottesman (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Miami")
                        .disciplines("obf pre tha DOM FOR"));

        add(cards, CardBuilder.create("200534")
                        .name("Gratiano (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("obf pot DOM OBT")
                        .bleed(2)
                        .referendumModifier(flatBallotBonus(1)));

        add(cards, CardBuilder.create("200535")
                        .name("Gravitnir (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("AUS CEL DEM OBF VIC")
                        .providedGameAction(gravitnirForceAbstain()));

        add(cards, CardBuilder.create("201755")
                        .name("Gra\u017cyna \"Butcher\" Olesi\u0144ska (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pro ANI THA")
                        .path("Caine"));

        add(cards, CardBuilder.create("200536")
                        .name("Greensleeves (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("for pot ANI OBF"));

        add(cards, CardBuilder.create("200537")
                        .name("Greer Worder (G6)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("obt MYT"));

        add(cards, CardBuilder.create("201589")
                        .name("Greg Mazouni (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf tha"));

        add(cards, CardBuilder.create("200538")
                        .name("Greger Anderssen (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Stockholm")
                        .disciplines("dom pro AUS OBF"));

        add(cards, CardBuilder.create("200539")
                        .name("Grendel the Worm-Eaten (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot OBF")
                        .providedGameAction(grendelPeekCrypt()));

        add(cards, CardBuilder.create("200540")
                        .name("Greta Kircher (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf AUS CEL PRE")
                        .providedGameAction(gretaReduceBleed()));

        add(cards, CardBuilder.create("201522")
                        .name("Grimgroth (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for AUS DOM PRE THA")
                        .bleed(3));

        add(cards, CardBuilder.create("200541")
                        .name("Grotesque (G6)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pot vis")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere")
                        .nonUnique()
                        .trigger(grotesqueBoundLocationTrigger())
                        .providedGameAction(grotesqueBindLocation()));

        add(cards, CardBuilder.create("200542")
                        .name("Gualtiero Ghiberti (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pot tha DOM NEC"));

        add(cards, CardBuilder.create("201641")
                        .name("The Guardian (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani cel pot")
                        .actionModifier(guardianDirectedRequiresOlderUniqueNosferatu())
                        .trigger(guardianRecordBleederTrigger())
                        .providedGameAction(guardianRetaliateCombat()));

        add(cards, CardBuilder.create("200543")
                        .name("Guedado (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus obf vic"));
    }

    /**
     * Registers part 3 of CryptCardsG (15 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201515")
                        .name("Guggenheim (G5)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS CEL PRE"));

        add(cards, CardBuilder.create("200544")
                        .name("Guido Lucciano (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obf OBT"));

        add(cards, CardBuilder.create("200545")
                        .name("Guillaume Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obt CEL DOM NEC POT"));

        add(cards, CardBuilder.create("200546")
                        .name("Guillermo Arsuaga (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for CEL PRE"));

        add(cards, CardBuilder.create("200547")
                        .name("Gunnar (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for PRO"));

        add(cards, CardBuilder.create("200548")
                        .name("Gunther, Beast Lord (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus for pro ANI")
                        .gameAction(discardPhaseBurnBloodToUnlock("200548", "Gunther", 1)));

        add(cards, CardBuilder.create("200549")
                        .name("Gustaphe Brunnelle (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("obf ANI DOM POT")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("200549:enter_combat")
                                .name("Gustaphe Brunnelle: Enter Combat")
                                .action(ActionDefinition.builder()
                                        .directed(true)
                                        .enterCombat()
                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                net.vekn.vtes.enums.EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            if (!(av.controller() instanceof PlayerView ctrl)) {
                                                return java.util.List.of();
                                            }
                                            UUID predId = ctrl.predatorId();
                                            UUID preyId = ctrl.preyId();
                                            return av.game().views()
                                                    .filter(target -> target.optionalEnum(Attributes.REGION, Region.class, null)
                                                                    == Region.READY
                                                            && CardRequirements.isMinion().test(av.game(), target)
                                                            && (target.controllerId().equals(predId)
                                                                    || target.controllerId().equals(preyId)))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> {
                                            if (!(subject.controller() instanceof PlayerView ctrl)) {
                                                return false;
                                            }
                                            return game.views()
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && CardRequirements.isMinion().test(game, v))
                                                    .anyMatch(v -> v.controllerId().equals(ctrl.predatorId())
                                                            || v.controllerId().equals(ctrl.preyId()));
                                        }))));

        add(cards, CardBuilder.create("200550")
                        .name("Gustav Breidenstein (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Berlin")
                        .disciplines("aus cel pot DOM FOR PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("200551")
                        .name("Gustav Mallenhous (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("for obt AUS DOM")
                        .bleed(2)
                        .gameAction(gustavRemoveTitleAction()));

        add(cards, CardBuilder.create("200552")
                        .name("Gustavo Morales (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani cel for"));

        add(cards, CardBuilder.create("200553")
                        .name("Gwen Brand (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus chi")
                        .providedGameAction(gwenBrandUnlockCounter())
                        .attributeEffect(gwenNumericBonusEffect(Attributes.BLEED_AMOUNT, 1))
                        .attributeEffect(gwenNumericBonusEffect(Attributes.CAPACITY, 3))
                        .attributeEffect(gwenDisciplineBonusEffect(Disciplines.ANIMALISM))
                        .attributeEffect(gwenDisciplineBonusEffect(Disciplines.AUSPEX))
                        .attributeEffect(gwenDisciplineBonusEffect(Disciplines.CHIMERSTRY))
                        .attributeEffect(gwenDisciplineBonusEffect(Disciplines.FORTITUDE)));

        add(cards, CardBuilder.create("200554")
                        .name("Gwendolyn (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("aus tha CEL FOR POT PRE")
                        .bleed(3));

        add(cards, CardBuilder.create("200555")
                        .name("Gwendolyn Fleming (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pro AUS PRE"));

        add(cards, CardBuilder.create("201642")
                        .name("Gwenllian Arwyn (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani dom for CEL POT PRE")
                        .strength(2));

        add(cards, CardBuilder.create("200556")
                        .name("Gwyedd (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("tem ANI DEM FOR POT PRO"));
    }

/** Serialized boolean attribute on {@code Gold Pan Dan} when eligible to unlock after combat. */
    private static final String GOLD_PAN_DAN_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("goldPanDanUnlockReady");

private static final String GORATRIX_ADV_USED_ACTION = "goratrixAdvUsedAction";

/** Serialized action attribute listing comma-separated younger failed blockers for {@code Gracis Nostinus} ({@code 200532}). */
    private static final String GRACIS_FAILED_BLOCKERS = "gracisFailedBlockers";

/** Referendum flag tracking Gravitnir's ({@code 200535}) once-per-referendum abstain use. */
    private static final String GRAVITNIR_USED_IN_REF = "gravitnirUsedInRef";

private static final String GRETA_USED_ACTION = "gretaUsedAction";

/** Serialized integer attribute storing founder counters on {@code Gwen Brand}. */
    public static final String GWEN_FOUNDER_COUNTERS = "gwenFounderCounters";

private static ActionModifier allVampireBlockersAttemptBloodCost(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return actor != null && source.id().equals(actor.id()) ? cost : 0;
            }
        };
    }

private static ActionModifier alliesOrYoungerBlockersInterceptDelta(int delta) {
        return new ActionModifier() {
            @Override
            public int actorInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(actor.id())) {
                    return 0;
                }
                boolean matches = CardRequirements.isAlly().test(game, blocker)
                        || (CardRequirements.isVampire().test(game, blocker)
                                && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                        < actor.integerValue(Attributes.CAPACITY, 0).value());
                return matches ? delta : 0;
            }
        };
    }

private static ActionModifier cannotPerformActionKind(ActionKind kind, String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id()) && action.actionKind() == kind
                        ? Optional.of(message)
                        : Optional.empty();
            }
        };
    }

/**
     * Builds an innate discard-phase ability burning {@code bloodCost} blood to unlock this vampire
     * (e.g. {@code Gunther, Beast Lord}).
     *
     * @param cardId    vampire KRCG card ID
     * @param vampName  vampire display name
     * @param bloodCost blood burned to unlock
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder discardPhaseBurnBloodToUnlock(
            String cardId, String vampName, int bloodCost) {
        String actionId = cardId + ":discard_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood to Unlock in Discard Phase")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.DISCARD),
                        isActivePlayer(),
                        isReady(),
                        isLocked(),
                        canPayBlood(bloodCost)))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, bloodCost);
                    vamp.set(Attributes.LOCKED, false);
                }));
    }

private static List<UUID> duplicateCardsInPreyAshHeap(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null || ctrl.prey() == null) {
            return List.of();
        }
        List<CardView> preyAsh = ctrl.prey().ashHeap();
        Map<String, Long> counts = preyAsh.stream()
                .map(c -> c.optionalString(Attributes.CARD_ID).orElse(""))
                .filter(id -> !id.isEmpty())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return preyAsh.stream()
                .filter(c -> counts.getOrDefault(c.optionalString(Attributes.CARD_ID).orElse(""), 0L) >= 2)
                .map(View::id)
                .toList();
    }

private static List<UUID> findGiselaUncontrolledTargets(Game game, View gisela) {
        PlayerView ctrl = game.view().player(gisela.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted() || prey.id().equals(ctrl.id())) {
            return List.of();
        }
        int giselaBlood = gisela.optionalInteger(Attributes.BLOOD, 0);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) <= giselaBlood)
                .map(View::id)
                .toList();
    }

private static List<UUID> findPreyUncontrolledWithBlood(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

private static ReferendumModifier flatBallotBonus(int delta) {
        return new ReferendumModifier() {
            @Override
            public int minionBallotBonus(Game game, ReferendumView referendum, View source, View minion) {
                return source.id().equals(minion.id()) ? delta : 0;
            }
        };
    }

/**
     * Builds the steal-blood-or-life action of {@code Gabrielle di Righetti} ({@code 200489}):
     * steal 2 blood or life (becoming blood) from a ready minion as a +1 stealth Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder gabrielleStealBloodOrLifeAction() {
        String actionId = "200489:steal_blood_life";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gabrielle di Righetti: Steal 2 Blood or Life (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            View target = action.targetMinion().orElse(null);
                            if (actor == null || target == null) {
                                return;
                            }
                            if (isVampire().test(game, target)) {
                                int stolen = Math.min(2, target.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) - stolen);
                                    StandardGameActions.gainBloodCapped(actor, stolen);
                                }
                            } else {
                                int currentLife = target.optionalInteger(Attributes.LIFE, 0);
                                int stolen = Math.min(2, currentLife);
                                if (stolen > 0) {
                                    int remaining = currentLife - stolen;
                                    if (remaining <= 0) {
                                        target.burn(Region.ASH_HEAP);
                                    } else {
                                        target.set(Attributes.LIFE, remaining);
                                    }
                                    StandardGameActions.gainBloodCapped(actor, stolen);
                                }
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !actor.controllerId()
                                        .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(av.game(), v) || isAlly().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && (isVampire().test(game, v) || isAlly().test(game, v)))));
    }

/**
     * Builds the {@code +1} stealth directed locking action of {@code Gabrin} ({@code 200490}):
     * lock a ready unlocked ally or younger vampire controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder gabrinLockAllyOrYoungerAction() {
        String actionId = "200490:lock_ally_or_younger";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gabrin: Lock an Ally or Younger Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> target.set(Attributes.LOCKED, true))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View gabrin = av.subject().orElse(null);
                            if (gabrin == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> isGabrinLockTarget(av.game(), gabrin, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && game.views().anyMatch(v -> isGabrinLockTarget(game, subject, v))));
    }

/**
     * Builds the innate once-per-combat damage prevention of {@code Ganhuru} ({@code 200493}):
     * prevent 1 non-aggravated damage each combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder ganhuruCombatEffect() {
        return CombatEffectDefinition.builder("200493:combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder("200493:prevent")
                        .amount(1)
                        .allowedTypes(DamageType.NORMAL)
                        .allowedSources(
                                DamageSourceKind.MINION,
                                DamageSourceKind.RETAINER,
                                DamageSourceKind.CARD)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

private static TriggerDefinitionBuilder ganhuruUbendeBleedPoolTrigger() {
        return TriggerDefinitionBuilder.create("200493:ubende_bleed_pool")
                .name("Ganhuru: Gain 1 Pool When Bleeding Prey While Ubende Is Ready")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(ganhuru -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !ganhuru.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED
                                    || ganhuru.controllerId() == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(ganhuru.controllerId());
                            UUID preyId = ctrl != null ? ctrl.preyId() : null;
                            UUID targetPid = action.effectiveTargetPlayerId().orElse(preyId);
                            boolean ubendeReady = game.views().anyMatch(v ->
                                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isContested()
                                            && "201399".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                            if (ctrl != null && !ctrl.isOusted() && preyId != null
                                    && preyId.equals(targetPid) && ubendeReady) {
                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                            }
                        }));
    }

/**
     * Builds the master-phase crypt-return ability of {@code Gaspare Giovanni} ({@code 200495}):
     * burn 2 blood to move a vampire from controller's ash heap to the top of controller's crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder gaspareReturnVampireToCrypt() {
        return GameActionDefinitionBuilder.create("200495:crypt_return")
                .name("Gaspare Giovanni: Burn 2 Blood to Move Vampire from Ash Heap to Top of Crypt")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> {
                            View gaspare = av.provider().orElse(null);
                            if (gaspare == null) {
                                return List.of();
                            }
                            PlayerView ctrl = av.game().view().player(gaspare.controllerId());
                            if (ctrl == null) {
                                return List.of();
                            }
                            return ctrl.ashHeap().stream()
                                    .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || !subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.ashHeap().stream()
                            .anyMatch(c -> c.optionalCard().map(Card::isVampire).orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(gaspare -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (cardId == null || !game.hasView(cardId)
                            || gaspare.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    View vamp = game.getView(cardId);
                    PlayerView ctrl = game.view().player(gaspare.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    StandardGameActions.payBlood(gaspare, 2);
                    int minCryptIndex = ctrl.crypt().stream()
                            .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                            .min()
                            .orElse(0);
                    vamp.set(Attributes.INDEX, minCryptIndex - 1);
                    vamp.moveTo(Region.CRYPT);
                    ctrl.reconcile();
                }));
    }

/**
     * Builds the unlock-phase ability of {@code Gemini} ({@code 200499}): during your unlock phase,
     * if Gemini is ready, move 1 blood from a minion in your prey's uncontrolled region to prey's
     * pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder geminiUnlockMoveBloodToPool() {
        String actionId = "200499:unlock_drain_prey_uncontrolled";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gemini: Move 1 Blood from Prey's Uncontrolled Minion to Prey's Pool")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider()
                                .map(gemini -> findPreyUncontrolledWithBlood(av.game(), gemini.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !provider.isUsedThisTurn(actionId)
                        && !findPreyUncontrolledWithBlood(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(gemini -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(uncontrolled -> {
                            int blood = uncontrolled.optionalInteger(Attributes.BLOOD, 0);
                            if (blood >= 1) {
                                uncontrolled.set(Attributes.BLOOD, blood - 1);
                                PlayerView ctrl = game.view().player(gemini.controllerId());
                                PlayerView prey = ctrl != null ? ctrl.prey() : null;
                                if (prey != null) {
                                    prey.set(Attributes.POOL, prey.pool() + 1);
                                }
                                gemini.markUsedThisTurn(actionId);
                            }
                        })));
    }

private static TriggerDefinitionBuilder gengisAdvBlockedSkipUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200503:blocked_by_titled_skip_unlock")
                .name("Gengis (ADV): Skip Next Unlock When Blocked by Titled Vampire")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(gengis -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (action != null && blocker != null
                                    && gengis.id().equals(action.actingMinionId())
                                    && CardRequirements.isVampire().test(game, blocker)
                                    && CardRequirements.isTitled().test(game, blocker)) {
                                gengis.set(Attributes.SKIP_NEXT_UNLOCK, true);
                            }
                        }));
    }

private static ActionModifier geninaDiablerieOrUndirectedStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && (action.actionKind() == ActionKind.DIABLERIE || !action.isDirected())
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the unlock-phase ability of {@code Gerald FitzGerald} ({@code 200507}): during your
     * unlock phase, burn 1 blood to make a younger non-titled Sabbat vampire you control Black
     * Hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder geraldMakeBlackHand() {
        String actionId = "200507:make_black_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gerald FitzGerald: Burn 1 Blood to Make Younger Sabbat Vampire Black Hand")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(gerald -> av.game().views()
                                .filter(v -> isGeraldBlackHandTarget(av.game(), gerald, v))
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
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> isGeraldBlackHandTarget(game, provider, v)))
                .evaluate((game, av) -> av.provider().ifPresent(gerald -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(gerald, 1);
                            target.set(Card.BLACK_HAND, "true");
                            gerald.markUsedThisTurn(actionId);
                        })));
    }

private static ReferendumModifier geraldWindhamUntitledVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())
                        || minion.controllerId() == null
                        || CardRequirements.isTitled().test(game, minion)) {
                    return 0;
                }
                UUID ctrlId = minion.controllerId();
                return (int) game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> CardRequirements.isVampire().test(game, v)
                                && CardRequirements.isTitled().test(game, v))
                        .count();
            }
        };
    }

/**
     * Builds the enter-combat action of {@code Ghede} ({@code 200512}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ghedeRush() {
        return CryptCardHelpers.enterCombatAction(
                "200512", "Ghede: Enter Combat with a Minion", 0, 0, (actor, cand) -> true);
    }

/**
     * Builds the Serpentis combat blood discount of {@code Ghede} ({@code 200512}): combat cards
     * requiring Serpentis cost him 1 fewer blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier ghedeSerpentisCombatDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"200512".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            String type = ctx.card().get(Card.TYPE);
            boolean isCombat = type != null && type.contains("Combat");
            boolean requiresSer = ctx.card().get(Disciplines.SERPENTIS) != null
                    && !ctx.card().get(Disciplines.SERPENTIS).isBlank();
            return (isCombat && requiresSer)
                    ? CostModifier.CostDelta.blood(-1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the influence-phase crypt-remove ability of {@code Gilbert Duane} ({@code 201617}):
     * during controller's influence phase, burn 1 blood to reveal and remove top card of crypt;
     * if it is a Malkavian, make a chosen non-titled controlled vampire Anarch.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder gilbertInfluenceAnarchAbility() {
        String actionId = "201617:influence_anarch";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gilbert Duane: Burn 1 Blood to Reveal & Remove Top Crypt Card")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .selections(0, 1)
                        .candidates(av -> av.provider().map(g -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> g.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(av.game(), v))
                                .filter(v -> !isTitled().test(av.game(), v))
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
                        && inPhase(Phase.INFLUENCE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && !game.view().player(subject.id()).crypt().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(gilbert -> {
                    PlayerView ctrl = game.view().player(gilbert.controllerId());
                    if (ctrl.crypt().isEmpty()) {
                        return;
                    }
                    StandardGameActions.payBlood(gilbert, 1);
                    CardView top = ctrl.crypt().getFirst();
                    boolean isMalkavian = top.optionalCard()
                            .map(c -> "Malkavian".equalsIgnoreCase(c.get(Card.CLAN)))
                            .orElse(false);
                    game.view().set(Attributes.LAST_REVEALED_CARD, top.id());
                    top.burn(Region.REMOVED);
                    if (isMalkavian) {
                        av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(target -> target.set(Attributes.SECT, Sect.ANARCH));
                    }
                    gilbert.markUsedThisTurn(actionId);
                    game.reconcile();
                }));
    }

/**
     * Builds the out-of-turn discard-phase cycling ability of {@code Giotto Verducci}
     * ({@code 200520}): during another Methuselah's discard phase, discard 1 card from hand and
     * draw up afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder giottoOtherDiscardCycle() {
        String actionId = "200520:other_discard_cycle";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Giotto Verducci: Discard 1 Card During Another Methuselah's Discard Phase")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            View giotto = av.provider().orElse(null);
                            if (giotto == null) {
                                return List.of();
                            }
                            PlayerView ctrl = av.game().view().player(giotto.controllerId());
                            return ctrl == null ? List.of() : ctrl.hand().stream().map(View::id).toList();
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.DISCARD
                            || subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(giotto -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    PlayerView ctrl = game.view().player(giotto.controllerId());
                    if (cardId == null || !game.hasView(cardId) || ctrl == null) {
                        return;
                    }
                    View card = game.getView(cardId);
                    card.moveTo(Region.ASH_HEAP);
                    giotto.markUsedThisTurn(actionId);
                    ctrl.reconcile();
                    GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                }));
    }

/**
     * Builds the special hunt action of {@code Giovanni del Georgio} ({@code 200521}): remove two
     * copies of the same card in your prey's ash heap from the game to hunt with +2 hunt as a
     * +1 stealth undirected action (once per turn).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder giovanniAshHeapHuntAction() {
        String actionId = "200521:ash_hunt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Giovanni del Georgio: Remove 2 Copies in Prey's Ash Heap for +2 Hunt (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .actionKind(ActionKind.HUNT)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            PlayerView ctrl = action.actingPlayer().orElse(null);
                            View chosen = action.targetCard().orElse(null);
                            if (actor == null || ctrl == null || chosen == null || ctrl.prey() == null) {
                                return;
                            }
                            String targetCardId = chosen.optionalString(Attributes.CARD_ID).orElse(null);
                            if (targetCardId == null) {
                                return;
                            }
                            List<CardView> copies = ctrl.prey().ashHeap().stream()
                                    .filter(c -> targetCardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .limit(2)
                                    .toList();
                            if (copies.size() < 2) {
                                return;
                            }
                            for (CardView copy : copies) {
                                copy.moveTo(Region.REMOVED);
                            }
                            ctrl.prey().reconcile();
                            actor.markUsedThisTurn(actionId);
                            int amount = action.huntAmount() + 2;
                            StandardGameActions.gainBloodCapped(actor, amount);
                            game.view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.huntBloodGained(
                                    actor.id(), action.id(), amount));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject().map(actor -> duplicateCardsInPreyAshHeap(av.game(), actor))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && !duplicateCardsInPreyAshHeap(game, actor).isEmpty()));
    }

/**
     * Builds the directed uncontrolled-burning action of {@code Gisela Harden, The Winnower}
     * ({@code 200522}): burn an uncontrolled minion in prey's uncontrolled region costing X blood
     * (where X is the blood on that minion), returning X blood to prey's pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder giselaBurnUncontrolledAction() {
        String actionId = "200522:burn_uncontrolled";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gisela Harden: Burn an Uncontrolled Minion in Prey's Uncontrolled Region")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View gisela = action.actingMinion().orElse(null);
                            UUID targetId = action.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (gisela == null || targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            View target = game.getView(targetId);
                            if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED) {
                                return;
                            }
                            int x = target.optionalInteger(Attributes.BLOOD, 0);
                            if (gisela.optionalInteger(Attributes.BLOOD, 0) < x) {
                                return;
                            }
                            if (x > 0) {
                                StandardGameActions.payBlood(gisela, x);
                            }
                            PlayerView prey = game.view().player(target.controllerId());
                            if (prey != null && x > 0) {
                                prey.set(Attributes.POOL, prey.pool() + x);
                            }
                            target.set(Attributes.BLOOD, 0);
                            target.moveTo(Region.ASH_HEAP);
                            if (prey != null) {
                                prey.reconcile();
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> {
                            View gisela = av.subject().orElse(null);
                            if (gisela == null) {
                                return List.of();
                            }
                            return findGiselaUncontrolledTargets(av.game(), gisela);
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !findGiselaUncontrolledTargets(game, subject).isEmpty()));
    }

/**
     * Builds the post-combat unlock ability of {@code Gold Pan Dan} ({@code 200527}): once each
     * turn, after a combat involving Dan ends, if the opposing minion is not ready, Dan can burn
     * 1 blood to unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder goldPanDanUnlock() {
        String actionId = "200527:post_combat_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gold Pan Dan: Burn 1 Blood to Unlock After Combat")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(GOLD_PAN_DAN_UNLOCK_READY, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(dan -> {
                    StandardGameActions.payBlood(dan, 1);
                    dan.set(Attributes.LOCKED, false);
                    dan.set(GOLD_PAN_DAN_UNLOCK_READY, (String) null);
                    dan.markUsedThisTurn(actionId);
                }));
    }

private static TriggerDefinitionBuilder goldPanDanUnlockTrigger() {
        return CryptCardHelpers.readyOpponentNotReadyFlagTrigger(
                "200527", "Gold Pan Dan", GOLD_PAN_DAN_UNLOCK_READY, true);
    }

/**
     * Builds the directed action of {@code Goratrix (ADV)} ({@code 200529}): burn a ready Tremere
     * antitribu controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder goratrixAdvBurnTremereAntiAction() {
        String actionId = "200529:burn_tremere_antitribu";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Goratrix (ADV): Burn a Tremere antitribu")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> StandardGameActions.burnPermanentToAshHeap(game, target))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !actor.controllerId().equals(
                                            v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(av.game(), v))
                                    .filter(v -> CardRequirements.hasClan("Tremere antitribu").test(av.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && !subject.controllerId().equals(
                                                v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && CardRequirements.isVampire().test(game, v)
                                        && CardRequirements.hasClan("Tremere antitribu").test(game, v))));
    }

/**
     * Builds the {@code [MERGED]} once-per-action bleed boost of {@code Goratrix (ADV)}
     * ({@code 200529}): burn 1 blood for {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder goratrixAdvMergedBurnBleed() {
        return GameActionDefinitionBuilder.create("200529:merged_burn_bleed")
                .name("Goratrix (ADV) [MERGED]: Burn 1 Blood for +1 Bleed")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.MERGED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.actionKind() == ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && !action.id().toString().equals(
                                    provider.optionalString(GORATRIX_ADV_USED_ACTION).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(gor -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (gor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(gor, 1);
                                action.set(Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                gor.set(GORATRIX_ADV_USED_ACTION, action.id().toString());
                            }
                        })));
    }

/**
     * Builds the innate ranged blood-stealing strike of {@code Goratrix} ({@code 200528}): steal
     * 2 blood as a ranged strike.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder goratrixRangedStealBloodEffect() {
        StrikeDefinition strike = StrikeDefinition.builder("200528:steal_blood", StrikeKind.SPECIAL)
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
                    if (!CardRequirements.isVampire().test(game, opp)) {
                        return;
                    }
                    int stolen = Math.min(2, opp.optionalInteger(Attributes.BLOOD, 0));
                    if (stolen > 0) {
                        StandardGameActions.payBlood(opp, stolen);
                        StandardGameActions.gainBloodCapped(striker, stolen);
                    }
                })
                .build();
        return CombatEffectDefinition.builder("200528:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(strike);
    }

/**
     * Builds the Edge-gated wake ability of {@code Gracetius} ({@code 200531}): while controller
     * has The Edge, Gracetius can wake.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder gracetiusWakeWithEdge() {
        return GameActionDefinitionBuilder.create("200531:wake_edge")
                .name("Gracetius: Wake (While You Have The Edge)")
                .reaction(ActionEffectDefinition.reaction().wakesSubject())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isLocked(),
                        controlsEdge(),
                        not(isAwakeForCurrentAction()),
                        not(inReferendumState(ReferendumState.POST_REFERENDUM))));
    }

private static TriggerDefinitionBuilder gracisLockFailedBlockersOnBlockTrigger() {
        return TriggerDefinitionBuilder.create("200532:lock_failed_blockers_on_block")
                .name("Gracis Nostinus: Lock Recorded Failed Blockers When Blocked")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> {
                    ActionView action = CryptCardHelpers.resolveAction(game, context);
                    if (action != null) {
                        lockGracisFailedBlockers(game, action);
                    }
                });
    }

private static TriggerDefinitionBuilder gracisLockFailedBlockersOnSuccessTrigger() {
        return TriggerDefinitionBuilder.create("200532:lock_failed_blockers_on_success")
                .name("Gracis Nostinus: Lock Recorded Failed Blockers After Action Succeeds")
                .onActionResolved()
                .effect((game, trigger, context) -> {
                    if (!CryptCardHelpers.isSuccessful(context)) {
                        return;
                    }
                    ActionView action = CryptCardHelpers.resolveAction(game, context);
                    if (action != null) {
                        lockGracisFailedBlockers(game, action);
                    }
                });
    }

private static TriggerDefinitionBuilder gracisRecordFailedBlockerTrigger() {
        return TriggerDefinitionBuilder.create("200532:record_failed_blocker")
                .name("Gracis Nostinus: Record Younger Vampire Failing to Block")
                .onBlockFailed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(gracis -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (action == null || blocker == null
                                    || !gracis.id().equals(action.actingMinionId())) {
                                return;
                            }
                            if (CardRequirements.isVampire().test(game, blocker)
                                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                            < gracis.integerValue(Attributes.CAPACITY, 0).value()) {
                                String existing = action
                                        .optionalString(GRACIS_FAILED_BLOCKERS).orElse("");
                                String token = blocker.id().toString();
                                if (!existing.contains(token)) {
                                    action.set(GRACIS_FAILED_BLOCKERS,
                                            existing.isEmpty() ? token : existing + "," + token);
                                }
                            }
                        }));
    }

/**
     * Builds the polling-step abstain ability of {@code Gravitnir} ({@code 200535}): during the
     * polling step of a political action, burn 1 blood to force the acting vampire to abstain.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder gravitnirForceAbstain() {
        return GameActionDefinitionBuilder.create("200535:force_abstain")
                .name("Gravitnir: Burn 1 Blood to Force Acting Vampire to Abstain")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null
                                    || ref.state() != ReferendumState.POLLING
                                    || ref.isBloodHunt()
                                    || ref.optionalBoolean(GRAVITNIR_USED_IN_REF, false)) {
                                return false;
                            }
                            return ref.callingMinion()
                                    .filter(m -> isVampire().test(game, m))
                                    .filter(m -> !ref.isMinionAbstaining(m.id()))
                                    .isPresent();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(gravitnir -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || gravitnir.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    ref.callingMinion().ifPresent(acting -> {
                        StandardGameActions.payBlood(gravitnir, 1);
                        ref.set(GRAVITNIR_USED_IN_REF, true);
                        ref.cancelMinionVotesAndAbstain(acting.id(), "Forced to abstain by Gravitnir");
                    });
                }));
    }

/**
     * Builds the crypt-peek ability of {@code Grendel the Worm-Eaten} ({@code 200539}): while
     * ready, look at the top card of controller's crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder grendelPeekCrypt() {
        return GameActionDefinitionBuilder.create("200539:peek_crypt")
                .name("Grendel: Look at Top Card of Your Crypt")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !game.view().player(subject.id()).crypt().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(grendel -> {
                    List<CardView> crypt = game.view().player(grendel.controllerId()).crypt();
                    if (!crypt.isEmpty()) {
                        game.view().set(Attributes.LAST_REVEALED_CARD, crypt.getFirst().id());
                    }
                }));
    }

/**
     * Builds the once-per-action bleed reduction of {@code Greta Kircher} ({@code 200540}): if
     * Greta is ready and controller is being bled by an ally or younger vampire, burn 1 blood to
     * reduce the bleed amount by 1.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder gretaReduceBleed() {
        return GameActionDefinitionBuilder.create("200540:reduce_bleed")
                .name("Greta Kircher: Burn 1 Blood to Reduce Bleed by 1")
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
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.bleedAmount() <= 0
                            || !provider.controllerId().equals(action.targetPlayerId().orElse(null))
                            || action.id().toString().equals(
                                    provider.optionalString(GRETA_USED_ACTION).orElse(null))) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    if (actor == null) {
                        return false;
                    }
                    return CardRequirements.isAlly().test(game, actor)
                            || (CardRequirements.isVampire().test(game, actor)
                                    && actor.integerValue(Attributes.CAPACITY, 0).value()
                                            < provider.integerValue(Attributes.CAPACITY, 0).value());
                })
                .evaluate((game, av) -> av.provider().ifPresent(greta -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (greta.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(greta, 1);
                                action.set(Attributes.BLEED_AMOUNT,
                                        action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - 1);
                                greta.set(GRETA_USED_ACTION, action.id().toString());
                            }
                        })));
    }

/**
     * Builds the location-binding ability of {@code Grotesque} ({@code 200541}): choose a
     * controlled location not chosen for another Grotesque; checked on game-state check so
     * Grotesque is removed from the game if controller no longer controls that location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder grotesqueBindLocation() {
        return GameActionDefinitionBuilder.create("200541:bind_location")
                .name("Grotesque: Bind to Controlled Location")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(g -> {
                            List<UUID> claimed = av.game().views()
                                    .filter(View::isInPlay)
                                    .filter(v -> "200541".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .filter(v -> !v.id().equals(g.id()))
                                    .flatMap(v -> v.optionalId(Attributes.GROTESQUE_LOCATION).stream())
                                    .toList();
                            return av.game().views()
                                    .filter(View::isInPlay)
                                    .filter(v -> g.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalCard()
                                            .map(Card::isLocation)
                                            .orElse(false))
                                    .filter(v -> !claimed.contains(v.id()))
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && provider.optionalId(Attributes.GROTESQUE_LOCATION).isEmpty()
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(g -> {
                    UUID chosen = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (chosen != null && game.hasView(chosen)) {
                        g.set(Attributes.GROTESQUE_LOCATION, chosen);
                    } else {
                        g.burn(Region.REMOVED);
                        game.reconcile();
                    }
                }));
    }

private static TriggerDefinitionBuilder grotesqueBoundLocationTrigger() {
        return TriggerDefinitionBuilder.create("200541:bound_location_check")
                .name("Grotesque: Remove From Game If Bound Location Lost")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .ifPresent(g -> {
                            UUID locId = g.optionalId(Attributes.GROTESQUE_LOCATION).orElse(null);
                            if (locId == null) {
                                return;
                            }
                            UUID ctrlId = g.optionalId(Attributes.CONTROLLER).orElse(null);
                            boolean stillControlled = game.hasView(locId)
                                    && game.getView(locId).isInPlay()
                                    && ctrlId != null
                                    && ctrlId.equals(game.getView(locId).optionalId(Attributes.CONTROLLER).orElse(null));
                            if (!stillControlled) {
                                g.burn(Region.REMOVED);
                            }
                        }));
    }

private static ActionModifier guardianDirectedRequiresOlderUniqueNosferatu() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id()) || !action.isDirected()) {
                    return Optional.empty();
                }
                int guardCap = actingMinion.integerValue(Attributes.CAPACITY, 0).value();
                boolean hasOlderUniqueNos = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.id().equals(actingMinion.id())
                                && actingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasClan("Nosferatu").test(game, v)
                                && v.optionalCard().map(Card::isUnique).orElse(false)
                                && v.integerValue(Attributes.CAPACITY, 0).value() > guardCap);
                return hasOlderUniqueNos
                        ? Optional.empty()
                        : Optional.of(
                                "The Guardian cannot perform directed actions without a ready unique older Nosferatu");
            }
        };
    }

private static TriggerDefinitionBuilder guardianRecordBleederTrigger() {
        return TriggerDefinitionBuilder.create("201641:record_retaliate_target")
                .name("The Guardian: Record Minion That Successfully Bled Controller")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(guardian -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            UUID ctrlId = guardian.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId != null && action.targetPlayerId().filter(ctrlId::equals).isPresent()) {
                                action.actingMinion()
                                        .ifPresent(actor -> guardian.set(Attributes.GUARDIAN_RETALIATE_TARGET, actor.id()));
                            }
                        }));
    }

/**
     * Builds the post-bleed retaliation combat ability of {@code The Guardian} ({@code 201641}):
     * lock after resolution of a successful bleed against controller to enter combat with the
     * acting minion (who is the acting combatant).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder guardianRetaliateCombat() {
        return GameActionDefinitionBuilder.create("201641:retaliate_combat")
                .name("The Guardian: Lock to Enter Combat with Bleeding Minion")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat().isEmpty()
                        && provider.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(opp -> opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(guardian -> {
                    UUID oppId = guardian.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET).orElse(null);
                    guardian.set(Attributes.GUARDIAN_RETALIATE_TARGET, (UUID) null);
                    if (oppId != null && game.hasView(oppId)) {
                        guardian.set(Attributes.LOCKED, true);
                        // Ruling [ANK 20221102]: opponent is the acting minion in this combat
                        CombatView.createStandalone(game, oppId, guardian.id());
                    }
                }));
    }

/**
     * Builds the directed title-removal action of {@code Gustav Mallenhous} ({@code 200551}):
     * remove a bishop's or archbishop's title.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder gustavRemoveTitleAction() {
        String actionId = "200551:remove_title";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gustav Mallenhous: Remove a Bishop's or Archbishop's Title")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> {
                                    target.set(Attributes.TITLE, "");
                                    target.set(Attributes.CITY, "");
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View gustav = av.subject().orElse(null);
                            if (gustav == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> isGustavTitleTarget(av.game(), gustav, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && game.views().anyMatch(v -> isGustavTitleTarget(game, subject, v))));
    }

/**
     * Builds the mandatory unlock-phase founder-counter ability of {@code Gwen Brand}
     * ({@code 200553}): if any other Methuselah controls a Gehenna event during your unlock phase,
     * put 1 founder counter on Gwen.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder gwenBrandUnlockCounter() {
        String actionId = "200553:founder_counter";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gwen Brand: Add 1 Founder Counter (Opponent Controls Gehenna)")
                .use()
                .mandatory()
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
                        && game.views().anyMatch(v -> v.isInPlay()
                                && v.optionalCard().map(Card::isGehenna).orElse(false)
                                && !subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))))
                .evaluate((game, av) -> av.provider().ifPresent(gwen -> {
                    gwen.markUsedThisTurn(actionId);
                    gwen.set(GWEN_FOUNDER_COUNTERS, gwen.optionalInteger(GWEN_FOUNDER_COUNTERS, 0) + 1);
                }));
    }

/**
     * Builds a dynamic superior-discipline {@link AttributeEffect} active on {@code Gwen Brand}
     * while she has 4 or more founder counters.
     *
     * @param discipline full discipline name from {@link Disciplines}
     * @return dynamic {@link AttributeEffect}
     */
    private static AttributeEffect gwenDisciplineBonusEffect(String discipline) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return discipline;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested()
                        || host.optionalInteger(GWEN_FOUNDER_COUNTERS, 0) < 4) {
                    return current;
                }
                return (current != null ? current : Value.of(DisciplineLevel.SUPERIOR.toString()))
                        .alter(DisciplineLevel.SUPERIOR.toString(),
                                "Superior " + discipline + " from Gwen Brand (4+ founders)");
            }
        };
    }

/**
     * Builds a dynamic {@code +1} integer {@link AttributeEffect} active on {@code Gwen Brand}
     * while she has 4 or more founder counters.
     *
     * @param attributeName target attribute (e.g. {@link Attributes#BLEED_AMOUNT} or {@link Attributes#CAPACITY})
     * @param defaultValue  fallback base integer value
     * @return dynamic {@link AttributeEffect}
     */
    private static AttributeEffect gwenNumericBonusEffect(String attributeName, int defaultValue) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested()
                        || host.optionalInteger(GWEN_FOUNDER_COUNTERS, 0) < 4) {
                    return current;
                }
                int base = current != null && current.value() != null
                        ? Integer.parseInt(current.value())
                        : defaultValue;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "+1 " + attributeName + " from Gwen Brand (4+ founders)");
            }
        };
    }

private static boolean isGabrinLockTarget(Game game, View gabrin, View candidate) {
        if (candidate == null || candidate.isContested() || candidate.id().equals(gabrin.id())
                || candidate.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || candidate.optionalBoolean(Attributes.LOCKED, false)) {
            return false;
        }
        if (gabrin.controllerId().equals(candidate.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        if (CardRequirements.isAlly().test(game, candidate)) {
            return true;
        }
        return CardRequirements.isVampire().test(game, candidate)
                && candidate.integerValue(Attributes.CAPACITY, 0).value()
                        < gabrin.integerValue(Attributes.CAPACITY, 0).value();
    }

private static boolean isGeraldBlackHandTarget(Game game, View gerald, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && !v.id().equals(gerald.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && gerald.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v)
                && hasSect(Sect.SABBAT).test(game, v)
                && !isTitled().test(game, v)
                && v.integerValue(Attributes.CAPACITY, 0).value()
                        < gerald.integerValue(Attributes.CAPACITY, 0).value();
    }

private static boolean isGustavTitleTarget(Game game, View gustav, View v) {
        if (v == null || v.isContested() || v.id().equals(gustav.id())
                || v.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || gustav.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                || !CardRequirements.isVampire().test(game, v)
                || v.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            return false;
        }
        Title title = v.enumValue(Attributes.TITLE, Title.class, null).value();
        return title == Title.BISHOP || title == Title.ARCHBISHOP;
    }

private static void lockGracisFailedBlockers(Game game, ActionView action) {
        java.util.Objects.requireNonNull(game, "game is null");
        java.util.Objects.requireNonNull(action, "action is null");
        String raw = action.optionalString(GRACIS_FAILED_BLOCKERS).orElse("");
        if (raw.isBlank()) {
            return;
        }
        action.set(GRACIS_FAILED_BLOCKERS, (String) null);
        for (String idStr : raw.split(",")) {
            if (idStr.isBlank()) {
                continue;
            }
            UUID id = UUID.fromString(idStr.trim());
            if (game.hasView(id)) {
                View v = game.getView(id);
                if (v.isInPlay()) {
                    v.set(Attributes.LOCKED, true);
                }
            }
        }
    }

private static ActionModifier maxInterceptCap(int cap) {
        return new ActionModifier() {
            @Override
            public int clampBlockerIntercept(
                    Game game, ActionView action, View source, View blocker, int totalIntercept) {
                return source.id().equals(blocker.id()) ? Math.min(cap, totalIntercept) : totalIntercept;
            }
        };
    }

/**
     * Builds a {@code [MERGED]} +1 discipline level {@link AttributeEffect} (promoting
     * {@code NONE -> INFERIOR} and {@code INFERIOR -> SUPERIOR}) for merged advanced vampires such
     * as {@code Gengis (ADV)} ({@code 200503}).
     *
     * @param disciplineKey full discipline name from {@link Disciplines}
     * @param desc          description label
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect mergedDisciplineLevelUpEffect(String disciplineKey, String desc) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return disciplineKey;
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
                String cur = value != null ? value.value() : null;
                DisciplineLevel next;
                if (cur == null || cur.isBlank() || DisciplineLevel.NONE.name().equalsIgnoreCase(cur)) {
                    next = DisciplineLevel.INFERIOR;
                } else if (DisciplineLevel.INFERIOR.name().equalsIgnoreCase(cur)) {
                    next = DisciplineLevel.SUPERIOR;
                } else {
                    return value;
                }
                return (value != null ? value : Value.of(DisciplineLevel.NONE.name()))
                        .alter(next.name(), desc);
            }
        };
    }

/**
     * Builds the location-defense unlock ability of {@code General Perfidio Díos} ({@code 200500}):
     * burn 1 blood to unlock so he can attempt to block an action directed at a controlled location
     * (repeatable during the same action).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder perfidioUnlockToBlockLocation() {
        return GameActionDefinitionBuilder.create("200500:unlock_block_location")
                .name("General Perfidio Díos: Burn 1 Blood to Unlock Against Action Directed at Controlled Location")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !action.isDirected()
                            || action.state() == ActionState.RESOLVING
                            || action.state() == ActionState.RESOLVED) {
                        return false;
                    }
                    return action.targetCard()
                            .filter(t -> provider.controllerId().equals(t.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .flatMap(View::optionalCard)
                            .map(Card::isLocation)
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(perfidio -> {
                    if (perfidio.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(perfidio, 1);
                        perfidio.set(Attributes.LOCKED, false);
                    }
                }));
    }

private static ReferendumModifier politicalActionVoteBonus(int delta) {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return source.id().equals(minion.id()) && referendum.actionId().isPresent() ? delta : 0;
            }
        };
    }
}
