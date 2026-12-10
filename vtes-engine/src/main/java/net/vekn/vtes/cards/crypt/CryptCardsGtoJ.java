package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireWave10BFactories;
import net.vekn.vtes.effects.VampireWave10CFactories;
import net.vekn.vtes.effects.VampireWave10FFactories;
import net.vekn.vtes.effects.VampireWave10GFactories;
import net.vekn.vtes.effects.VampireWave10HFactories;
import net.vekn.vtes.effects.VampireWave10IFactories;
import net.vekn.vtes.effects.VampireWave11DFactories;
import net.vekn.vtes.effects.VampireWave11EFactories;
import net.vekn.vtes.effects.VampireWave11FFactories;
import net.vekn.vtes.effects.VampireWave11GFactories;
import net.vekn.vtes.effects.VampireWave13BFactories;
import net.vekn.vtes.effects.VampireWave13DFactories;
import net.vekn.vtes.effects.VampireWave13EFactories;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave8CFactories;
import net.vekn.vtes.effects.VampireWave8DFactories;
import net.vekn.vtes.effects.VampireWave8EFactories;
import net.vekn.vtes.effects.VampireWave9BFactories;
import net.vekn.vtes.effects.VampireWave9EFactories;
import net.vekn.vtes.effects.VampireWave9FFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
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
 * Crypt cards (Vampires & Imbued) sorted G–J (ignoring leading "The ").
 */
public final class CryptCardsGtoJ {

    private CryptCardsGtoJ() {
    }

    /**
     * Registers part 1 of CryptCardsGtoJ (60 cards).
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
                        .providedGameAction(VampireWave9BFactories.gabrielleStealBloodOrLifeAction()));

        // Gabrin (200490): [chi] cards cost 1 fewer blood; +1 stealth D action lock an ally or younger vampire
                add(cards, CardBuilder.create("200490")
                        .name("Gabrin (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom for ANI CHI")
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200490", "chi", false))
                        .gameAction(VampireWave11DFactories.gabrinLockAllyOrYoungerAction()));

        // Gaël Pilet (200491): intercept capped at 1
                add(cards, CardBuilder.create("200491")
                        .name("Ga\u00ebl Pilet (G2)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi pre FOR MEL")
                        .actionModifier(CryptInterceptModifiers.maxInterceptCap(1)));

        // Ganesh (200492): +1 bleed vs Methuselah with ready Giovanni via VampireSpecialRules
                add(cards, CardBuilder.create("200492")
                        .name("Ganesh (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("CHI DEM FOR")
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Giovanni", 1)));

        // Ganhuru (200493): prevent 1 non-aggravated damage each combat; +1 pool when bleeding prey if Ubende ready
                add(cards, CardBuilder.create("200493")
                        .name("Ganhuru (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel pro FOR PRE")
                        .trigger(CryptActionTriggers.ganhuruUbendeBleedPoolTrigger())
                        .combatEffect(VampireWave13BFactories.ganhuruCombatEffect().build()));

        add(cards, CardBuilder.create("200494")
                        .name("Garret (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre"));

        // Gaspare Giovanni (200495): master phase burn 2 blood to move vampire from ash heap to top of crypt; +1 strength
                add(cards, CardBuilder.create("200495")
                        .name("Gaspare Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel nec POT")
                        .strength(2)
                        .providedGameAction(VampireWave11DFactories.gaspareReturnVampireToCrypt()));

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

        // Gavrylo (200497): allies and younger vampires -1 intercept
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
                        .actionModifier(CryptInterceptModifiers.alliesOrYoungerBlockersInterceptDelta(-1)));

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

        // Gemini (200499): during unlock phase, move 1 blood from prey's uncontrolled minion to prey's pool
                add(cards, CardBuilder.create("200499")
                        .name("Gemini (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obt pot OBF")
                        .providedGameAction(VampireWave10BFactories.geminiUnlockMoveBloodToPool()));

        // General Perfidio Díos (200500): burn 1 blood to unlock and attempt to block action directed at controlled location
                add(cards, CardBuilder.create("200500")
                        .name("General Perfidio D\u00edos (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dem obf AUS")
                        .providedGameAction(VampireWave10GFactories.perfidioUnlockToBlockLocation()));

        // Genevieve (200501): +1 additional vote during each political action
                add(cards, CardBuilder.create("200501")
                        .name("Genevieve (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("aus dom ANI FOR PRO")
                        .referendumModifier(CryptReferendumModifiers.politicalActionVoteBonus(1)));

        // Gengis (ADV) (200503): blocked by titled vampire -> skips next unlock; MERGED +1 level aus & cel
                add(cards, CardBuilder.create("200503")
                        .name("Gengis (G3 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("aus cel pot")
                        .advanced()
                        .trigger(CryptActionTriggers.gengisAdvBlockedSkipUnlockTrigger())
                        .attributeEffect(VampireWave10BFactories.mergedDisciplineLevelUpEffect(
                                Disciplines.AUSPEX, "Gengis (MERGED: +1 Auspex)"))
                        .attributeEffect(VampireWave10BFactories.mergedDisciplineLevelUpEffect(
                                Disciplines.CELERITY, "Gengis (MERGED: +1 Celerity)")));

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

        // Genina, The Red Poet (200504): Blood Hunt -> torpor instead of burn; +1 stealth on diablerie & undirected (via VampireSpecialRules)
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
                        .actionModifier(CryptBleedStealthModifiers.geninaDiablerieOrUndirectedStealth()));

        // Gentha Shale (200505): +1 bleed vs Methuselah controlling a ready Ministry (via VampireActionRules)
                add(cards, CardBuilder.create("200505")
                        .name("Gentha Shale (G4)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot spi ANI PRE")
                        .sterile()
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Ministry", 1)));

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
                        .providedGameAction(VampireWave9BFactories.geraldMakeBlackHand()));

        add(cards, CardBuilder.create("200508")
                        .name("Gerald Windham (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DOM FOR THA")
                        .stealth(1)
                        .referendumModifier(CryptReferendumModifiers.geraldWindhamUntitledVotes()));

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
                        .gameAction(VampireWave8CFactories.ghedeRush())
                        .costModifier(VampireWave8CFactories.ghedeSerpentisCombatDiscount()));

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
                        .providedGameAction(VampireWave8DFactories.gilbertInfluenceAnarchAbility()));

        // Gillespi Giovanni (200518): Independent; +1 bleed vs Methuselah controlling a ready Camarilla vampire (via VampireActionRules)
                add(cards, CardBuilder.create("200518")
                        .name("Gillespi Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus DOM NEC POT")
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadySect(Sect.CAMARILLA, 1)));

        // Gillian Krader (200519): cannot perform political actions
                add(cards, CardBuilder.create("200519")
                        .name("Gillian Krader (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dem")
                        .actionModifier(CryptActionModifiers.cannotPerformActionKind(
                                ActionKind.POLITICAL, "Gillian Krader cannot perform political actions")));

        // Giotto Verducci (200520): another Methuselah's discard phase discard 1 card & draw up; vampires burn 1 blood to attempt to block; Infernal
                add(cards, CardBuilder.create("200520")
                        .name("Giotto Verducci (G2)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pot pre DAI OBF")
                        .infernal()
                        .actionModifier(CryptActionModifiers.allVampireBlockersAttemptBloodCost(1))
                        .providedGameAction(VampireWave11DFactories.giottoOtherDiscardCycle()));

        add(cards, CardBuilder.create("200521")
                        .name("Giovanni del Georgio (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("DOM NEC POT PRO")
                        .providedGameAction(VampireWave9BFactories.giovanniAshHeapHuntAction()));

        // Gisela Harden, The Winnower (200522): D action costing X blood to burn uncontrolled minion with X blood in prey's uncontrolled region, returning X blood to prey's pool
                add(cards, CardBuilder.create("200522")
                        .name("Gisela Harden, The Winnower (G2)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("aus dem FOR NEC")
                        .gameAction(VampireWave11DFactories.giselaBurnUncontrolledAction()));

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
                        .gameAction(VampireAbilityFactories.enterCombatAction(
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
                        .trigger(CryptCombatTriggers.goldPanDanUnlockTrigger())
                        .providedGameAction(VampireWave9BFactories.goldPanDanUnlock()));

        // Goratrix (ADV) (200529): D action burn Tremere antitribu; MERGED once/action burn 1 blood for +1 bleed
                add(cards, CardBuilder.create("200529")
                        .name("Goratrix (G2 ADV)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("vic ANI AUS DOM THA")
                        .advanced()
                        .gameAction(VampireWave11DFactories.goratrixAdvBurnTremereAntiAction())
                        .providedGameAction(VampireWave11DFactories.goratrixAdvMergedBurnBleed()));

        // Goratrix (200528): ranged strike steal 2 blood; +1 bleed
                add(cards, CardBuilder.create("200528")
                        .name("Goratrix (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("vic ANI AUS DOM THA")
                        .bleed(2)
                        .combatEffect(VampireWave11DFactories.goratrixRangedStealBloodEffect()));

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

        // Gracetius (200531): while controller has The Edge, can wake; +1 strength
        add(cards, CardBuilder.create("200531")
                        .name("Gracetius (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ANI CEL POT PRE QUI")
                        .strength(2)
                        .gameAction(VampireWave13EFactories.gracetiusWakeWithEdge()));

        // Gracis Nostinus (200532): younger vampire failing to block locks at end of action
                add(cards, CardBuilder.create("200532")
                        .name("Gracis Nostinus (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus for DOM PRE")
                        .trigger(CryptActionTriggers.gracisRecordFailedBlockerTrigger())
                        .trigger(CryptActionTriggers.gracisLockFailedBlockersOnBlockTrigger())
                        .trigger(CryptActionTriggers.gracisLockFailedBlockersOnSuccessTrigger()));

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

        // Gratiano (200534): +1 Priscus ballot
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
                        .referendumModifier(CryptReferendumModifiers.flatBallotBonus(1)));

        // Gravitnir (200535): polling burn 1 blood to force acting vampire to abstain
                add(cards, CardBuilder.create("200535")
                        .name("Gravitnir (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("AUS CEL DEM OBF VIC")
                        .providedGameAction(VampireWave13BFactories.gravitnirForceAbstain()));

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
    }

    /**
     * Registers part 2 of CryptCardsGtoJ (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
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
                        .providedGameAction(VampireWave8AFactories.grendelPeekCrypt()));

        // Greta Kircher (200540): once/action burn 1 blood to reduce bleed by an ally or younger vampire by 1
                add(cards, CardBuilder.create("200540")
                        .name("Greta Kircher (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf AUS CEL PRE")
                        .providedGameAction(VampireWave11DFactories.gretaReduceBleed()));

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
                        .trigger(CryptStateCheckTriggers.grotesqueBoundLocationTrigger())
                        .providedGameAction(VampireWave8CFactories.grotesqueBindLocation()));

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
                        .actionModifier(CryptActionModifiers.guardianDirectedRequiresOlderUniqueNosferatu())
                        .trigger(CryptActionTriggers.guardianRecordBleederTrigger())
                        .providedGameAction(VampireWave8EFactories.guardianRetaliateCombat()));

        add(cards, CardBuilder.create("200543")
                        .name("Guedado (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus obf vic"));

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
                        .gameAction(VampireAbilityFactories.discardPhaseBurnBloodToUnlock("200548", "Gunther", 1)));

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
                                .argument(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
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

        // Gustav Mallenhous (200551): D action remove a bishop's or archbishop's title; +1 bleed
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
                        .gameAction(VampireWave11DFactories.gustavRemoveTitleAction()));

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
                        .providedGameAction(VampireWave9EFactories.gwenBrandUnlockCounter())
                        .attributeEffect(VampireWave9EFactories.gwenNumericBonusEffect(Attributes.BLEED_AMOUNT, 1))
                        .attributeEffect(VampireWave9EFactories.gwenNumericBonusEffect(Attributes.CAPACITY, 3))
                        .attributeEffect(VampireWave9EFactories.gwenDisciplineBonusEffect(Disciplines.ANIMALISM))
                        .attributeEffect(VampireWave9EFactories.gwenDisciplineBonusEffect(Disciplines.AUSPEX))
                        .attributeEffect(VampireWave9EFactories.gwenDisciplineBonusEffect(Disciplines.CHIMERSTRY))
                        .attributeEffect(VampireWave9EFactories.gwenDisciplineBonusEffect(Disciplines.FORTITUDE)));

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

        // Haakon Mortensen (200557): unlock phase move 1 blood to uncontrolled Gangrel/Gangrel antitribu; action grant 1 blood to unlocked vampire
                add(cards, CardBuilder.create("200557")
                        .name("Haakon Mortensen (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI FOR PRO")
                        .providedGameAction(VampireWave11DFactories.haakonUnlockMoveBlood())
                        .gameAction(VampireWave11DFactories.haakonGrantBloodUnlockedAction()));

        add(cards, CardBuilder.create("200558")
                        .name("Hadrian Garrick (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf pre")
                        .strength(2));

        // Hafsa, The Watcher (200559): Camarilla blockers burn 1 blood; Banu Haqim +1 bleed against controller
                add(cards, CardBuilder.create("200559")
                        .name("Hafsa, The Watcher (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel OBF QUI")
                        .bloodCursed()
                        .actionModifier(CryptActionModifiers.blockAttemptBloodCostFromSect(Sect.CAMARILLA, 1))
                        .actionModifier(CryptBleedStealthModifiers.defensiveClanBleedAura(1, "Banu Haqim")));

        add(cards, CardBuilder.create("201783")
                        .name("Hafthor Thorsteinsson (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("pot ANI OBF PRE")
                        .intercept(1));

        // Hagar Stone (200560): +1 hand size while ready; unlocked delays card replacement during turn
                add(cards, CardBuilder.create("200560")
                        .name("Hagar Stone (G5)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("obf AUS DEM")
                        .blackHand()
                        .attributeEffect(Attributes.HAND_SIZE, 1)
                        .trigger(CryptCardHelpers.hagarStoneTurnEndReleaseTrigger())
                        .trigger(CryptCardHelpers.hagarStoneLeaveReadyReleaseTrigger())
                        .trigger(CryptStateCheckTriggers.hagarStoneStateCheckReleaseTrigger()));

        add(cards, CardBuilder.create("200561")
                        .name("Halim Bey (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf tha DOM SER"));

        add(cards, CardBuilder.create("200562")
                        .name("Hamid Mansour (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for pre"));

        add(cards, CardBuilder.create("200563")
                        .name("Handsome Dan (G6)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus cel for pot vis"));

        add(cards, CardBuilder.create("201590")
                        .name("Hanna Nokelainen (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani for pro"));

        // Hanna Redmonds (200564): older opposing vampire gets 1 optional maneuver or press on round 1
                add(cards, CardBuilder.create("200564")
                        .name("Hanna Redmonds (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf tha")
                        .combatEffect(VampireWave10GFactories.hannaOpponentRound1Grant()));

        // Hannibal (ADV) (200566): during any Methuselah's minion phase burn 2 blood to unlock
                add(cards, CardBuilder.create("200566")
                        .name("Hannibal (G2 ADV)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("cel dom AUS DEM OBF")
                        .advanced()
                        .providedGameAction(VampireWave11DFactories.hannibalAdvBurnToUnlock()));

        // Hannibal (200565): D action steal up to 2 blood from a Sabbat vampire
                add(cards, CardBuilder.create("200565")
                        .name("Hannibal (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("cel dom AUS DEM OBF")
                        .gameAction(VampireWave11DFactories.hannibalStealBloodSabbatAction()));

        add(cards, CardBuilder.create("200567")
                        .name("Hannigan (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom AUS THA"));

        add(cards, CardBuilder.create("200568")
                        .name("Hardestadt (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("cel pro DOM FOR POT PRE")
                        .bleed(2)
                        .strength(3));

        add(cards, CardBuilder.create("200569")
                        .name("Harika Guljan (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("200570")
                        .name("Harlan Graves (G6)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("mel pre FOR")
                        .actionModifier(CryptInterceptModifiers.interceptOnNonActionKind(ActionKind.BLEED, -1))
                        .trigger(CryptBloodHuntTriggers.forbidBloodHuntWhenDiablerized("200570", "Harlan Graves"))
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "harlanNoBloodHuntAndIntercept", "No blood hunt if diablerized; -1 intercept on non-bleed actions")));

        add(cards, CardBuilder.create("200571")
                        .name("Harold Tanner (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani dom obf POT")
                        .openOpponentHandInCombat());

        add(cards, CardBuilder.create("200572")
                        .name("Harold Zettler, Pentex Director (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("vic AUS DEM OBF POT")
                        .stealth(1));

        // Harrod (200573): unlock phase look at a card in prey's uncontrolled region; +2 bleed
                add(cards, CardBuilder.create("200573")
                        .name("Harrod (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("aus pre ANI CEL OBF POT")
                        .bleed(3)
                        .providedGameAction(VampireWave11DFactories.harrodPeekPreyUncontrolled()));

                add(cards, CardBuilder.create("200574")
                        .name("Harry Reese (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf FOR PRO")
                        .combatModifier(CryptCombatEffects.damageVsNonMortalAlly(1)));

        // Hartmut Stover (200575): vampires voting against his referendum burn 1 blood; discard phase burn Edge for +1 pool
                add(cards, CardBuilder.create("200575")
                        .name("Hartmut Stover (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Berlin")
                        .disciplines("dom for CEL OBF PRO")
                        .trigger(CryptReferendumTriggers.punishOpposingVotersTrigger("200575", "Hartmut Stover"))
                        .providedGameAction(VampireWave10HFactories.hartmutDiscardEdgeForPool()));

        add(cards, CardBuilder.create("200576")
                        .name("Hasani (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("for ABO"));

        add(cards, CardBuilder.create("200577")
                        .name("Hasina Kesi (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot")
                        .trigger(VampireWave8AFactories.hasinaEnterTorporTrigger()));

        add(cards, CardBuilder.create("200578")
                        .name("Hazimel (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dem ANI AUS CHI FOR POT")
                        .bleed(2));

        add(cards, CardBuilder.create("200579")
                        .name("Heather Florent, The Opportunist (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom FOR PRE")
                        .providedGameAction(VampireWave8AFactories.heatherEdgeBloodAbility()));

        add(cards, CardBuilder.create("200580")
                        .name("Hecate (G5)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS FOR NEC")
                        .trigger(CryptActionTriggers.recordBleedTargetPlayerTrigger(
                                "200580", "Hecate", VampireWave9BFactories.HECATE_BLEED_TARGET))
                        .providedGameAction(VampireWave9BFactories.hecateBurnTopLibrary()));

        add(cards, CardBuilder.create("200581")
                        .name("Hector Sosa (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre POT"));

        add(cards, CardBuilder.create("200582")
                        .name("Hector Trelane (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec AUS THA")
                        .allowsFirstRoundBloodSorceryStrike());

        add(cards, CardBuilder.create("200583")
                        .name("Heinrick Schlempt (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("tha"));

        add(cards, CardBuilder.create("201756")
                        .name("Hekla \"Bonecrusher\" J\u00f3nasd\u00f3ttir (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("cel POT THA")
                        .path("Caine"));

        add(cards, CardBuilder.create("200584")
                        .name("Hektor (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("for CEL POT PRE QUI"));

        add(cards, CardBuilder.create("201731")
                        .name("Hel-Bl\u00e1 (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf AUS FOR OBL POT")
                        .gameAction(GameActionDefinitionBuilder.create("201731:reanimate_ally")
                                .name("Hel-Bl\u00e1: Move Hecata/Oblivion Ally from Ash Heap")
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            StandardGameActions.payActingMinionBlood(action, 1);
                                            UUID actingPlayerId = action.actingPlayerId();
                                            action.optionalId(Attributes.TARGET_CARD)
                                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                                                    .filter(v -> actingPlayerId.equals(v.ownerId()))
                                                    .ifPresent(ally -> {
                                                        int startingLife = parseStartingLife(ally.optionalCard().orElse(null));
                                                        ally.set(Attributes.CONTROLLER, actingPlayerId);
                                                        ally.moveTo(Region.READY);
                                                        ally.set(Attributes.LOCKED, true);
                                                        ally.set(Attributes.LIFE, startingLife);
                                                        game.checkContest(ally);
                                                        game.reconcile();
                                                    });
                                        }))
                                .assignable(CardRequirements.isVampire())
                                .usable(CardRequirements.allOf(
                                        CardRequirements.inPhase(Phase.MINION),
                                        CardRequirements.isReadyAndUnlocked(),
                                        CardRequirements.canPayBlood(1),
                                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                && subject.controllerId().equals(v.ownerId())
                                                && v.optionalCard().map(CryptCardHelpers::isHecataOrOblivionAlly).orElse(false))))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.ASH_HEAP)
                                        .candidates(actionView -> {
                                            UUID ctrlId = actionView.controllerId();
                                            return actionView.game().views()
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                            && ctrlId.equals(v.ownerId())
                                                            && v.optionalCard().map(CryptCardHelpers::isHecataOrOblivionAlly).orElse(false))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())));

        add(cards, CardBuilder.create("200585")
                        .name("Helen Fairchild (G6)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf pre spi")
                        .sterile());

                add(cards, CardBuilder.create("200587")
                        .name("Helena (G3 ADV)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dai obf pre tha AUS CEL DOM")
                        .advanced()
                        .infernal()
                        .combatModifier(CryptCombatEffects.mergedImmuneToDemonDamage())
                        .costModifier(VampireWave10HFactories.helenaAdvFreeAusDomReactions())
                        .attributeEffect(VampireWave10HFactories.helenaAdvMergedDisciplinePlusOne(
                                Disciplines.DAIMOINON, "Helena (ADV) [MERGED: +1 Daimoinon]"))
                        .attributeEffect(VampireWave10HFactories.helenaAdvMergedDisciplinePlusOne(
                                Disciplines.OBTENEBRATION, "Helena (ADV) [MERGED: +1 Obtenebration]")));

        // Helena (200586): locked & ready burn 1 blood to wake for blocking / [aus] reactions; +1 bleed
                add(cards, CardBuilder.create("200586")
                        .name("Helena (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pre tha AUS CEL DOM")
                        .bleed(2)
                        .gameAction(VampireWave10HFactories.helenaWakeForAus()));
    }

    /**
     * Registers part 3 of CryptCardsGtoJ (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200588")
                        .name("Helena Casimir (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel for DOM POT PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201799")
                        .name("Hellene Panhard (G7)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("New York")
                        .disciplines("AUS DOM FOR PRE"));

                add(cards, CardBuilder.create("200589")
                        .name("Henri Lavenant (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pot qui DOM OBT")
                        .blackHand()
                        .combatHandSizeBonus(1));

        // Henry Taylor (200590): after action resolution, move a combat card Henry played from ash heap to top of library
                add(cards, CardBuilder.create("200590")
                        .name("Henry Taylor (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pre pro POT")
                        .trigger(CryptCardPlayedTriggers.henryTaylorCombatCardTrigger())
                        .providedGameAction(VampireWave10IFactories.henryRecoverCombatCard()));

        add(cards, CardBuilder.create("200591")
                        .name("Herbert Westin (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot OBF PRE"));

        add(cards, CardBuilder.create("200592")
                        .name("Hermana Hambrienta Mayor (G4)")
                        .type("Vampire")
                        .subtype("Mexico City")
                        .clan("Blood Brother")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for pot san"));

        add(cards, CardBuilder.create("200593")
                        .name("Hermana Hambrienta Menor (G4)")
                        .type("Vampire")
                        .subtype("Mexico City")
                        .clan("Blood Brother")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot san"));

        add(cards, CardBuilder.create("200594")
                        .name("Hesha Ruhadze (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani obf pre SER"));

        add(cards, CardBuilder.create("201591")
                        .name("Hesha Ruhadze (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani aus obf PRE PRO")
                        .attributeEffect(new AttributeEffect() {
                            @Override
                            public String attribute() {
                                return Attributes.BLEED_AMOUNT;
                            }

                            @Override
                            public boolean test(View host) {
                                return countUniqueAttachedEquipment(host) > 0;
                            }

                            @Override
                            public Value<String> alter(Value<String> current) {
                                return current;
                            }

                            @Override
                            public Value<String> alter(View host, Value<String> current) {
                                int bonus = countUniqueAttachedEquipment(host);
                                return bonus > 0
                                        ? current.alter(
                                                Integer.toString(parseIntOrZero(current.value()) + bonus),
                                                "Hesha Ruhadze")
                                        : current;
                            }
                        }));

        add(cards, CardBuilder.create("200595")
                        .name("Hester Reed (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pot"));

        add(cards, CardBuilder.create("200596")
                        .name("Hezekiah Rutledge (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani cel pot PRE"));

        // High Priest Angra Mainyu (200597): prey -1 hand size while ready (via VampireLifecycleRules); burn Edge on non-bleed action for +1 stealth; Infernal
                add(cards, CardBuilder.create("200597")
                        .name("High Priest Angra Mainyu (G2)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dem ser DAI OBF PRE")
                        .infernal()
                        .providedGameAction(VampireWave11DFactories.angraBurnEdgeForStealth())
                        .attributeEffect(CryptCardHelpers.preyHandSizeEffect(-1, "High Priest Angra Mainyu")));

        add(cards, CardBuilder.create("200598")
                        .name("Hillanvale (G6)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("obf FOR MEL")
                        .actionModifier(CryptInterceptModifiers.interceptVsNonIndependentNonAnarch(-1))
                        .providedGameAction(VampireWave8CFactories.hillanvaleDiscardMelForBleed()));

        // Hiram "Hide" DeVries (200599): actions burning a controlled location cost +1 blood while ready
                add(cards, CardBuilder.create("200599")
                        .name("Hiram \"Hide\" DeVries (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre")
                        .costModifier(VampireWave9FFactories.hiramBurnLocationCostModifier()));

        add(cards, CardBuilder.create("201719")
                        .name("Hiromitsu Asano (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for obl"));

        add(cards, CardBuilder.create("201720")
                        .name("Holliday \"Burgundy\" Hall (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus FOR OBL"));

        add(cards, CardBuilder.create("200600")
                        .name("Homa (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("AUS CEL POT"));

        add(cards, CardBuilder.create("200601")
                        .name("Honest Abe (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200602")
                        .name("Honorine Ateba (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel nec FOR PRE"));

        add(cards, CardBuilder.create("201800")
                        .name("Hope (G7)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom")
                        .providedGameAction(GameActionDefinitionBuilder.create("201800:stealth")
                                .name("Hope: Burn 1 Blood for +1 Stealth")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> isHopeBleedUsable(provider, subject, game)
                                        && game.view().currentAction()
                                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                                .filter(a -> a.blockingMinionId().isPresent())
                                                .filter(a -> a.intercept() >= a.stealth())
                                                .isPresent())
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(hope ->
                                        game.view().currentAction().ifPresent(action -> {
                                            StandardGameActions.payBlood(hope, 1);
                                            action.set(Attributes.STEALTH,
                                                    action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                        }))))
                        .providedGameAction(GameActionDefinitionBuilder.create("201800:bleed")
                                .name("Hope: Burn 1 Blood for +1 Bleed")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> isHopeBleedUsable(provider, subject, game))
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(hope ->
                                        game.view().currentAction().ifPresent(action -> {
                                            StandardGameActions.payBlood(hope, 1);
                                            action.set(Attributes.BLEED_AMOUNT,
                                                    action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                        })))));

        add(cards, CardBuilder.create("201549")
                        .name("Horace Radcliffe (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf ANI POT"));

        add(cards, CardBuilder.create("200603")
                        .name("Horatio (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("vic"));

        // Horatio Ballard (200604): if untitled Camarilla, +1 stealth political action to become Prince of Chicago
                add(cards, CardBuilder.create("200604")
                        .name("Horatio Ballard (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus DOM FOR PRE")
                        .gameAction(VampireWave10BFactories.horatioBecomePrinceOfChicago()));

        add(cards, CardBuilder.create("200605")
                        .name("The Horde (G6)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dai obf pre")
                        .infernal()
                        .nonUnique());

        add(cards, CardBuilder.create("200606")
                        .name("Horrock (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("vic ANI PRO")
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200606", "pro", false)));

        add(cards, CardBuilder.create("201550")
                        .name("Horst von Br\u00fchl (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Mannheim")
                        .disciplines("aus dom pre FOR"));

        add(cards, CardBuilder.create("200607")
                        .name("Howler (G2)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf ANI PRE SPI")
                        .sterile()
                        .strength(2)
                        .combatEffect(VampireWave11FFactories.howlerCombatEffect()));

        add(cards, CardBuilder.create("200608")
                        .name("Hrothulf (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pot pro CEL FOR PRE")
                        .gameAction(GameActionDefinitionBuilder.create("200608:enter_combat")
                                .name("Hrothulf: Burn the Edge to Enter Combat")
                                .action(ActionDefinition.builder("200608:enter_combat")
                                        .directed(true)
                                        .enterCombat()
                                        .resolveAction((game, action) -> {
                                            PlayerView actorPlayer = action.actingPlayer().orElse(null);
                                            if (actorPlayer == null || !controlsEdge().test(game, actorPlayer)) {
                                                game.view().appendCurrentActionLogDetail(
                                                        "Hrothulf's action fizzles (controller no longer has the Edge)");
                                                return;
                                            }
                                            game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                                            StandardGameActions.resolveEnterCombatAction(game, action);
                                        }))
                                .assignable(isVampire())
                                .usable((game, subject) -> game != null
                                        && subject != null
                                        && !subject.isContested()
                                        && isReadyAndUnlocked().test(game, subject)
                                        && controlsEdge().test(game, game.view().player(subject.controllerId()))
                                        && game.views().anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && isMinion().test(game, v)
                                                && isReady().test(game, v)
                                                && !subject.controllerId().equals(v.controllerId())))
                                .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))));

        add(cards, CardBuilder.create("200609")
                        .name("Huang, Blood Cultist (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pro")
                        .providedGameAction(VampireAbilityFactories.othersCanEnterCombatAction(
                                "200609", "Huang, Blood Cultist", "Gangrel antitribu")));

        // Hugo (200610): -1 intercept against Lasombra and Tzimisce
                add(cards, CardBuilder.create("200610")
                        .name("Hugo (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pre vic POT")
                        .actionModifier(CryptInterceptModifiers.interceptVsClan(
                                -1, false, false, "Lasombra", "Tzimisce")));

        // Huitzilopochtli (200611): master phase burn 1 pool for +1 master phase action; Infernal; +1 bleed
                add(cards, CardBuilder.create("200611")
                        .name("Huitzilopochtli (G2)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS DAI DOM OBF POT PRE")
                        .infernal()
                        .bleed(2)
                        .providedGameAction(VampireWave11DFactories.huitzilopochtliBurnPoolMasterAction()));

        add(cards, CardBuilder.create("200612")
                        .name("Hukros (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("abo cel ANI OBF PRO VIC"));

        add(cards, CardBuilder.create("201757")
                        .name("Huldu, The Desecrator (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("obf tha AUS FOR OBL")
                        .path("Death and the Soul")
                        .bleed(2));

        add(cards, CardBuilder.create("200613")
                        .name("Humo (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf obt ANI POT"));

        // Husamettin (200614): after burning a vampire with a contract on them, search library for a Master: Discipline card and put it on him
                add(cards, CardBuilder.create("200614")
                        .name("Husamettin (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot pre CEL OBF QUI")
                        .bloodCursed()
                        .trigger(CryptCardHelpers.husamettinContractBurnTrigger())
                        .providedGameAction(VampireWave11GFactories.husamettinSearchDiscipline()));

        add(cards, CardBuilder.create("200615")
                        .name("Iago Castille (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI CHI FOR OBT")
                        .intercept(1));

        add(cards, CardBuilder.create("201697")
                        .name("Ian Carfax (G7)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("for pro AUS DOM THA")
                        .intercept(1)
                        .trigger(CryptCombatTriggers.ianCarfaxUnlockTrigger())
                        .providedGameAction(VampireWave13DFactories.ianCarfaxPostCombatUnlock()));

        // Ian Forestal (200616): plays Discipline cards as basic; each attached Master: Discipline card gives superior (CardRequirements)
                add(cards, CardBuilder.create("200616")
                        .name("Ian Forestal (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS DOM THA"));

        add(cards, CardBuilder.create("200617")
                        .name("Ian Wallingford (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus CEL PRE"));

        add(cards, CardBuilder.create("200618")
                        .name("Ibn Khaldun, Scholar (G4)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for POT PRE TEM")
                        .scarce());

        add(cards, CardBuilder.create("200619")
                        .name("Icarus, The Manchurian (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for pro OBF POT"));

        // Idalia, Prophet of Guadalajara (200620): after successful equip action, may unlock in next discard phase
                add(cards, CardBuilder.create("200620")
                        .name("Idalia, Prophet of Guadalajara (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dem AUS")
                        .trigger(CryptActionTriggers.idaliaEquipUnlockTrigger())
                        .providedGameAction(VampireWave11DFactories.idaliaDiscardUnlock()));

        add(cards, CardBuilder.create("200621")
                        .name("Idrissa (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus CEL"));

        add(cards, CardBuilder.create("200622")
                        .name("Ignacio, The Black Priest (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt pot"));

        add(cards, CardBuilder.create("200623")
                        .name("Ignatius (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom tha"));

        // Ignazio Giovanni (200624): D enter combat with predator/prey vampire (cap <= 6); +1 strength
                add(cards, CardBuilder.create("200624")
                        .name("Ignazio Giovanni (G3)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf DOM FOR NEC POT")
                        .strength(2)
                        .gameAction(VampireWave10FFactories.ignazioEnterCombatAction()));

        add(cards, CardBuilder.create("200625")
                        .name("Igo the Hungry (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre pro")
                        .attributeEffect(VampireWave8AFactories.igoNoHuntStealthEffect()));

        add(cards, CardBuilder.create("200626")
                        .name("Iliana (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha DOM FOR PRO")
                        .attributeEffect(Attributes.CONTRACTS_FORBIDDEN, 1));

        add(cards, CardBuilder.create("200627")
                        .name("Ilias cel Frumos (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus vic"));

        add(cards, CardBuilder.create("201673")
                        .name("Ilonka (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("tha AUS DOM FOR"));

        add(cards, CardBuilder.create("200628")
                        .name("Ilse (G2)")
                        .type("Vampire")
                        .subtype("Torrance")
                        .clan("Blood Brother")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for pro POT SAN")
                        .sterile());

        // Ilyana Ravidovich (200629): +2 controller votes on Blood Hunt on Ilyana; once/action burn 1 blood for +1 intercept
                add(cards, CardBuilder.create("200629")
                        .name("Ilyana Ravidovich (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom for pre")
                        .trigger(CryptBloodHuntTriggers.controllerBloodHuntBonusVotesTrigger(
                                "200629", "Ilyana Ravidovich", 2))
                        .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                                "200629", "Ilyana Ravidovich", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200630")
                        .name("Imanna (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("cel for pre OBF QUI")
                        .bloodCursed()
                        .referendumModifier(CryptReferendumModifiers.callerVoteBonus(1))
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "imannaCallerVote", "+1 vote in referendums she calls")));

        add(cards, CardBuilder.create("200631")
                        .name("Imogen (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Miami")
                        .disciplines("obf pro vic AUS DEM")
                        .gameAction(VampireWave11EFactories.imogenExchangeHandAshAction()));

        add(cards, CardBuilder.create("201592")
                        .name("Indira (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("PRO"));

        add(cards, CardBuilder.create("201551")
                        .name("In\u00eas Trist\u00e3o (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Rio de Janeiro")
                        .disciplines("aus dom pre THA"));

        add(cards, CardBuilder.create("200632")
                        .name("Inez \"Nurse216\" Villagrande (G4)")
                        .type("Imbued")
                        .clan("Innocent")
                        .capacity(3)
                        .group(4)
                        .disciplines("inn"));

        add(cards, CardBuilder.create("200633")
                        .name("Ingram Frizer (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pot AUS OBF")
                        .blackHand());

        add(cards, CardBuilder.create("200634")
                        .name("Ingrid Rossler (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Geneva")
                        .disciplines("dom ANI FOR PRO")
                        .attributeEffect(Attributes.INFLUENCE_BONUS_TRANSFERS, 2));

        add(cards, CardBuilder.create("200635")
                        .name("Ingrid Russo (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for DOM"));
    }

    /**
     * Registers part 4 of CryptCardsGtoJ (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200636")
                        .name("Iniko, The Black Lion (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel ANI OBT POT PRE")
                        .stealth(1));

        add(cards, CardBuilder.create("200637")
                        .name("Intisar (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pot OBF PRE SER")
                        .providedGameAction(VampireWave11EFactories.intisarUnlockPayLock()));

        add(cards, CardBuilder.create("200638")
                        .name("Inyanga (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom nec ANI AUS FOR PRO")
                        .intercept(1));

        // Ira Rivers (200639): +1 intercept vs political actions; on playing [aus] card, draw 1 extra card & discard down
                add(cards, CardBuilder.create("200639")
                        .name("Ira Rivers (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Dallas")
                        .disciplines("ani pre AUS CEL")
                        .actionModifier(CryptInterceptModifiers.interceptOnActionKind(ActionKind.POLITICAL, 1))
                        .trigger(CryptCardPlayedTriggers.iraRiversAuspexExtraDrawTrigger())
                        .providedGameAction(VampireWave10HFactories.iraAusExtraDraw()));

        add(cards, CardBuilder.create("200640")
                        .name("Irena (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("ani for pre CHI"));

        // Iris Bennett (200641): older vampire blocking Iris looks at controller's hand
                add(cards, CardBuilder.create("200641")
                        .name("Iris Bennett (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pro")
                        .trigger(CryptActionTriggers.irisBlockedRevealHandTrigger()));

        add(cards, CardBuilder.create("200642")
                        .name("Isabel de Leon (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS"));

        add(cards, CardBuilder.create("200643")
                        .name("Isabel Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot DOM NEC"));

        add(cards, CardBuilder.create("200644")
                        .name("Isanwayen (G4)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("DOM MYT OBT"));

        add(cards, CardBuilder.create("200645")
                        .name("Ismitta (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus cel pot"));

        add(cards, CardBuilder.create("200646")
                        .name("Isouda de Blaise (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus CEL OBF PRE"));

        add(cards, CardBuilder.create("200647")
                        .name("Itzahk Levine (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("200649")
                        .name("Ivan Krenyenko (G2 ADV)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ANI CHI FOR POT")
                        .advanced()
                        .bleed(2)
                        .costModifier(VampireWave11EFactories.ivanAdvEquipmentDiscount())
                        .attributeEffect(VampireWave11EFactories.ivanAdvMergedStrength()));

        add(cards, CardBuilder.create("200648")
                        .name("Ivan Krenyenko (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ANI CHI FOR POT")
                        .strength(2)
                        .providedGameAction(VampireWave11EFactories.ivanUnlockSearchEquipment()));

        add(cards, CardBuilder.create("200650")
                        .name("Izhim abd Azrael (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pot CEL OBF QUI THA")
                        .blackHand()
                        .seraph()
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200650", "qui", false))
                        .costModifier(VampireWave9BFactories.izhimWeaponDiscount()));

        // J. Oswald "Ozzy" Hyde-White (200651): unlock d6 (1-2: +1 stealth; 5-6: -1 bleed & +1 strength)
                add(cards, CardBuilder.create("200651")
                        .name("J. Oswald \"Ozzy\" Hyde-White (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom pre AUS FOR OBF")
                        .attributeEffect(VampireWave10CFactories.ozzyRollStrengthBonus())
                        .trigger(ozzyUnlockRollTrigger())
                        .actionModifier(CryptBleedStealthModifiers.ozzyDieRollModifier()));

        add(cards, CardBuilder.create("200656")
                        .name("Jack \"Hannibal137\" Harmon (G4)")
                        .type("Imbued")
                        .clan("Defender")
                        .capacity(4)
                        .group(4)
                        .disciplines("def jud"));

        add(cards, CardBuilder.create("200652")
                        .name("Jack (G2)")
                        .type("Vampire")
                        .subtype("Torrance")
                        .clan("Blood Brother")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for pot san")
                        .sterile()
                        .strength(2)
                        .trigger(CryptCardPlayedTriggers.jackConsumeLocationDiscountTrigger())
                        .providedGameAction(VampireWave11FFactories.jackLockLocationDiscount())
                        .costModifier(VampireWave11FFactories.jackLocationCostModifier()));

                add(cards, CardBuilder.create("200654")
                        .name("Jack Dawson (G2 ADV)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel nec qui thn FOR OBF")
                        .advanced()
                        .combatModifier(CryptCombatEffects.firstStrikeVsWerewolf())
                        .providedGameAction(VampireWave11GFactories.jackDawsonAdvWeaponAdditionalStrike()));

        // Jack Dawson (200653): when moved from uncontrolled to ready, may equip a weapon card from hand paying normal cost
                add(cards, CardBuilder.create("200653")
                        .name("Jack Dawson (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel nec qui thn FOR OBF")
                        .trigger(CryptStateCheckTriggers.jackDawsonEnterReadyEquipTrigger())
                        .trigger(CryptCardPlayedTriggers.jackDawsonInfluenceOutEquipTrigger())
                        .providedGameAction(VampireWave11GFactories.jackDawsonEquipWeaponOnReady()));

        add(cards, CardBuilder.create("200655")
                        .name("Jack Drake (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("pre tha CEL POT")
                        .strength(2));

        add(cards, CardBuilder.create("200657")
                        .name("Jack Tredegar (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200658")
                        .name("Jackie (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("DEM"));

        add(cards, CardBuilder.create("200659")
                        .name("Jacko (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obt CEL POT PRE")
                        .gameAction(VampireWave11FFactories.jackoRound1AdditionalStrike()));

        add(cards, CardBuilder.create("200660")
                        .name("Jackson Asher (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom"));

        add(cards, CardBuilder.create("200662")
                        .name("Jacob Bragg (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pot"));

        add(cards, CardBuilder.create("200663")
                        .name("Jacob Fermor (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani tha PRO"));

        // Jacob, The Glitch (200661): +4 capacity while controlled; predator master action + discard master -> redraw hand
                add(cards, CardBuilder.create("200661")
                        .name("Jacob, The Glitch (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("THA")
                        .attributeEffect(VampireWave10CFactories.jacobControlledCapacityBonus())
                        .providedGameAction(VampireWave10CFactories.jacobPredatorHandWipe()));

        add(cards, CardBuilder.create("200664")
                        .name("Jacques Molay (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf val CEL POT PRE")
                        .strength(2));

        add(cards, CardBuilder.create("201523")
                        .name("Jacques Rouge (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Versailles")
                        .disciplines("ani pot pre OBF"));

        add(cards, CardBuilder.create("200665")
                        .name("Jaggedy Andy (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("200666")
                        .name("Jalal Sayad (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot CEL QUI")
                        .bloodCursed()
                        .trigger(CryptCombatTriggers.jalalRematchTrigger())
                        .providedGameAction(VampireWave11FFactories.jalalRematchCombat()));

        // Jalan-Aajav (200667): once/round burn 1 blood to treat agg damage as normal; 1 optional press each combat
                add(cards, CardBuilder.create("200667")
                        .name("Jalan-Aajav (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani CEL FOR POT PRO")
                        .blackHand()
                        .seraph()
                        .combatEffect(VampireWave10GFactories.jalanOptionalPress())
                        .providedGameAction(VampireWave10GFactories.roundTreatAggravatedAsNormal(
                                "200667:agg_as_normal",
                                "Jalan-Aajav: Burn 1 Blood to Treat Aggravated Damage as Normal This Round")));

        add(cards, CardBuilder.create("200668")
                        .name("Jamal (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("pot CEL OBF PRE PRO QUI")
                        .bloodCursed()
                        .redList()
                        .bleed(2)
                        .attributeEffect(CryptCombatEffects.strengthVsAllyOrCamarillaVampire("Jamal")));

        // Jan Pieterzoon (ADV) (200670): burn 3 blood to cancel a Gehenna card as played; [MERGED] +3 votes while Independent or Anarch and Gehenna in play
                add(cards, CardBuilder.create("200670")
                        .name("Jan Pieterzoon (G2 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot pre DOM FOR")
                        .advanced()
                        .referendumModifier(CryptReferendumModifiers.janPieterzoonAdvMergedGehennaVotes())
                        .providedGameAction(VampireWave11GFactories.janPieterzoonAdvCancelGehenna()));

        // Jan Pieterzoon (200669): while ready, every Methuselah's hand size is reduced by 1 (VampireLifecycleRules)
                add(cards, CardBuilder.create("200669")
                        .name("Jan Pieterzoon (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre DOM FOR")
                        .bleed(2)
                        .attributeEffect(CryptCardHelpers.globalHandSizeEffect(-1, "Jan Pieterzoon")));

        add(cards, CardBuilder.create("200671")
                        .name("Jane Sims (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus pro VIC"));

        // Janet Langer (200672): must burn 1 blood to attempt to block
                add(cards, CardBuilder.create("200672")
                        .name("Janet Langer (G5)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre MEL")
                        .actionModifier(CryptActionModifiers.selfBlockAttemptBloodCost(1)));

        add(cards, CardBuilder.create("200673")
                        .name("Janey Pickman (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for ANI PRO"));

        add(cards, CardBuilder.create("200674")
                        .name("Janine (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("200675")
                        .name("Jann Berger (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Monaco")
                        .disciplines("dem for CEL POT PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("200676")
                        .name("Janni (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel for obf qui")
                        .bloodCursed());

        // Jara Drory (200677): unlock phase burn 1 blood to swap random predator hand card with predator ash heap card
                add(cards, CardBuilder.create("200677")
                        .name("Jara Drory (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus pot ANI OBF")
                        .providedGameAction(VampireWave10HFactories.jaraUnlockSwapPredatorCard()));

                add(cards, CardBuilder.create("200678")
                        .name("Jaroslav Pascek (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("for obf CEL POT PRE")
                        .intercept(1)
                        .combatModifier(CryptCombatEffects.meleeWeaponDamageBonus(2))
                        .gameAction(VampireWave10FFactories.jaroslavDamagePreySabbat()));

        add(cards, CardBuilder.create("201628")
                        .name("Jason \"Son\" Newberry (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pre AUS DOM OBF")
                        .bleed(2));

                add(cards, CardBuilder.create("200679")
                        .name("Jason, The World's Voice (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for AUS DEM OBF")
                        .trigger(CryptActionTriggers.jasonRecordBlockerTrigger())
                        .trigger(CryptCombatTriggers.jasonBlockerBurnTrigger())
                        .providedGameAction(VampireWave10CFactories.jasonBurnBloodForBleed()));

        add(cards, CardBuilder.create("200681")
                        .name("Javier Montoya (G2 ADV)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("ani cel AUS PRE THA")
                        .advanced()
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.BARON, "Javier Montoya (ADV) [MERGED]"))
                        .attributeEffect(VampireWave11EFactories.mergedCityEffect(
                                "Barcelona", "Javier Montoya (ADV) [MERGED]"))
                        .providedGameAction(VampireWave11EFactories.javierAdvUnlockYoungerAnarch()));

                add(cards, CardBuilder.create("200680")
                        .name("Javier Montoya (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Barcelona")
                        .disciplines("ani cel pre AUS THA")
                        .bleed(2)
                        .rescueOtherCostDelta(-1));

        add(cards, CardBuilder.create("200682")
                        .name("Jayakumar (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi tha ANI FOR")
                        .providedGameAction(VampireWave9BFactories.jayakumarStealEquipmentAction()));

        add(cards, CardBuilder.create("200683")
                        .name("Jayne Jonestown (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("PRE")
                        .redList());

        add(cards, CardBuilder.create("200684")
                        .name("Jazz Wentworth (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for PRE")
                        .gameAction(VampireWave8AFactories.jazzTakeEdgeAction()));

        add(cards, CardBuilder.create("200685")
                        .name("Jean Lisle (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot FOR OBF THN")
                        .gameAction(VampireWave8CFactories.jeanLisleAggHand()));

        add(cards, CardBuilder.create("201674")
                        .name("Jean-Fran\u00e7ois (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("ani obf pre"));

        add(cards, CardBuilder.create("200686")
                        .name("Jefferson Foster (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("for tha AUS DOM"));

        add(cards, CardBuilder.create("200687")
                        .name("Jeffrey Mullins (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel OBF"));

        add(cards, CardBuilder.create("200688")
                        .name("Jenna Cross (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("pot pre CEL")
                        .sterile());

        add(cards, CardBuilder.create("200689")
                        .name("Jennie \"Cassie247\" Orne (G4)")
                        .type("Imbued")
                        .clan("Visionary")
                        .capacity(5)
                        .group(4)
                        .disciplines("inn jud viz"));

        add(cards, CardBuilder.create("200690")
                        .name("Jennifer \"Flame61\" Vidisania (G4)")
                        .type("Imbued")
                        .clan("Avenger")
                        .capacity(4)
                        .group(4)
                        .disciplines("ven viz"));

        add(cards, CardBuilder.create("201593")
                        .name("Jenny Silver (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("obf PRE PRO"));

        add(cards, CardBuilder.create("200691")
                        .name("Jephta Hester (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus DOM FOR"));
    }

    /**
     * Registers part 5 of CryptCardsGtoJ (53 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200692")
                        .name("Jeremiah Noble (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pre CEL POT"));

        add(cards, CardBuilder.create("200696")
                        .name("Jeremy \"Wix\" Wyzchovsky (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf pot")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("200696:bleed")
                                .name("Jeremy \"Wix\" Wyzchovsky: Bleed (+1)")
                                .action(ActionDefinition.builder()
                                        .actionKind(ActionKind.BLEED)
                                        .bleed(1)
                                        .directed(true)
                                        .resolveAction(StandardGameActions::resolveBleedAction))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())));

        // Jeremy MacNeil (ADV) (200694): D enter combat with younger predator/prey vampire; MERGED Baron of Los Angeles
                add(cards, CardBuilder.create("200694")
                        .name("Jeremy MacNeil (G3 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("cel chi AUS POT PRE")
                        .advanced()
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.BARON, "Jeremy MacNeil (MERGED: Baron of Los Angeles)"))
                        .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                                "Los Angeles", "Jeremy MacNeil (MERGED: Baron of Los Angeles)"))
                        .gameAction(VampireWave10CFactories.jeremyMacNeilEnterCombat()));

        add(cards, CardBuilder.create("200693")
                        .name("Jeremy MacNeil (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel chi AUS POT PRE"));

        // Jeremy Talbot (200695): unlock phase even pool -> +1 blood, odd pool -> -1 blood via VampireSpecialRules
                add(cards, CardBuilder.create("200695")
                        .name("Jeremy Talbot (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dem obf")
                        .trigger(jeremyTalbotUnlockBloodTrigger()));

        add(cards, CardBuilder.create("200697")
                        .name("Jerry (G2)")
                        .type("Vampire")
                        .subtype("Chicago")
                        .clan("Blood Brother")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for pot SAN")
                        .sterile()
                        .providedGameAction(VampireWave11EFactories.jerryChicagoCircleMoveBlood()));

        // Jesse Menks (200698): unlocks when controller plays a Gehenna card
                add(cards, CardBuilder.create("200698")
                        .name("Jesse Menks (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Amsterdam")
                        .disciplines("ani AUS DOM FOR")
                        .trigger(CryptCardPlayedTriggers.jesseMenksGehennaUnlockTrigger()));

        // Jessica (ADV) (200700): +1 stealth on political actions (VampireActionRules); [MERGED] Archbishop of Brussels
                add(cards, CardBuilder.create("200700")
                        .name("Jessica (G2 ADV)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("AUS CEL OBT PRE")
                        .advanced()
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.ARCHBISHOP, "Jessica (ADV) [MERGED]"))
                        .attributeEffect(VampireWave11EFactories.mergedCityEffect(
                                "Brussels", "Jessica (ADV) [MERGED]"))
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

        add(cards, CardBuilder.create("200699")
                        .name("Jessica (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("AUS CEL OBT PRE"));

        add(cards, CardBuilder.create("200701")
                        .name("Jes\u00fas Alcal\u00e1 (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel"));

        add(cards, CardBuilder.create("200702")
                        .name("Jezebelle (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pro"));

        add(cards, CardBuilder.create("200704")
                        .name("Jibade el-Bahrawi (G4 ADV)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus CEL DEM FOR PRE")
                        .advanced());

        add(cards, CardBuilder.create("200703")
                        .name("Jibade el-Bahrawi (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus CEL DEM FOR PRE"));

        // Jimmy Dunn (200705): cannot be contested; if a second Jimmy enters play, burn the first Jimmy instead
                add(cards, CardBuilder.create("200705")
                        .name("Jimmy Dunn (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for CEL POT")
                        .trigger(CryptStateCheckTriggers.jimmyDunnBurnOlderCopyTrigger()));

        add(cards, CardBuilder.create("200706")
                        .name("Jing Wei (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom tha"));

        add(cards, CardBuilder.create("200707")
                        .name("Jo\u00e3o Bil\u00e9 (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre DOM FOR")
                        .cannotBlockTitledWhileUntitled()
                        .stealthOnPutVampireInPlay(1));

        add(cards, CardBuilder.create("201595")
                        .name("Joaqu\u00edn de C\u00e1diz (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("for pro"));

                add(cards, CardBuilder.create("200708")
                        .name("Joaquin Murietta (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pre qui AUS CEL")
                        .combatModifier(CryptCombatEffects.longRangeRangedWeaponDamageBonus(1))
                        .gameAction(VampireWave10CFactories.joaquinRound1AdditionalStrike()));

        // Joaquina Amaya (200709): +1 stealth during equip actions (VampireActionRules)
                add(cards, CardBuilder.create("200709")
                        .name("Joaquina Amaya (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI CHI FOR")
                        .actionModifier(CryptBleedStealthModifiers.joaquinaEquipStealth()));

        add(cards, CardBuilder.create("200710")
                        .name("Joe \"Boot\" Hill (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for obf CEL QUI")
                        .blackHand()
                        .strength(2));

        add(cards, CardBuilder.create("200711")
                        .name("Johan Wrede (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha"));

        // Johann Matheson (200712): immune to Ecstasy, The Jones, XTC-Laced Blood
                add(cards, CardBuilder.create("200712")
                        .name("Johann Matheson (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus chi")
                        .actionModifier(CryptActionModifiers.johannForbiddenCards())
                        .trigger(CryptStateCheckTriggers.johannMathesonForbiddenAttachmentsTrigger()));

        add(cards, CardBuilder.create("200713")
                        .name("Johannes Castelein (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Amsterdam")
                        .disciplines("DEM DOM FOR PRE"));

        add(cards, CardBuilder.create("200714")
                        .name("Johannes Worringen (G5)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Amsterdam")
                        .disciplines("dom AUS THA"));

        add(cards, CardBuilder.create("200715")
                        .name("John \"Cop90\" O'Malley (G4)")
                        .type("Imbued")
                        .clan("Avenger")
                        .capacity(4)
                        .group(4)
                        .disciplines("jud ven"));

        // John Paleologus (200716): unlock phase burn 2 blood to burn 1 pool from prey
                add(cards, CardBuilder.create("200716")
                        .name("John Paleologus (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Istanbul")
                        .disciplines("pot ANI AUS CEL VIC")
                        .providedGameAction(VampireWave10CFactories.johnPaleologusUnlockBurnPreyPool()));

        add(cards, CardBuilder.create("200717")
                        .name("Jonathan Gursel (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pre"));

        // Jorge De La Muerte, The Agent (200718): +1 bleed vs Methuselah controlling a ready Sabbat vampire (VampireActionRules)
                add(cards, CardBuilder.create("200718")
                        .name("Jorge De La Muerte, The Agent (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for nec OBF THN")
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadySect(Sect.SABBAT, 1)));

        add(cards, CardBuilder.create("200719")
                        .name("Josef (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani obf obt"));

        add(cards, CardBuilder.create("200720")
                        .name("Josef von Bauren (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("cel ANI DEM OBF POT")
                        .bleed(2)
                        .stealth(1));

        add(cards, CardBuilder.create("200721")
                        .name("Joseph Cambridge (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ani dom obf POT"));

        // Joseph DiGiaccomo (200722): unlocks when any master location enters play
                add(cards, CardBuilder.create("200722")
                        .name("Joseph DiGiaccomo (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom for PRE")
                        .trigger(CryptStateCheckTriggers.josephDiGiaccomoLocationUnlockTrigger()));

        add(cards, CardBuilder.create("200723")
                        .name("Joseph Fischer (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("PRO"));

        // Joseph O'Grady (200724): polling step burn 1 blood for +1 vote (once/referendum); +1 strength
                add(cards, CardBuilder.create("200724")
                        .name("Joseph O'Grady (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel DOM FOR")
                        .strength(2)
                        .providedGameAction(VampireWave10FFactories.josephPollingVote()));

        add(cards, CardBuilder.create("200725")
                        .name("Josette (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot pre FOR OBF THN")
                        .gameAction(VampireWave8CFactories.josetteStealTorporVampire()));

        // Joshua Tarnopolski (200726): allies & retainers cost -1 pool/blood; +2 strength vs Sabbat vampire
                add(cards, CardBuilder.create("200726")
                        .name("Joshua Tarnopolski (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pot CEL PRE")
                        .costModifier(VampireWave10CFactories.joshuaAllyRetainerDiscount())
                        .attributeEffect(VampireWave10CFactories.joshuaSabbatStrengthBonus()));

        add(cards, CardBuilder.create("200727")
                        .name("Jost Werner (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani AUS PRE")
                        .stealth(1));

        add(cards, CardBuilder.create("200728")
                        .name("Jozz (G6)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec")
                        .scarce()
                        .gameAction(VampireAbilityFactories.enterCombatAction(
                                "200728", "Jozz: Enter Combat with Ally or Cap <= 2x Vampire", 0, 0,
                                (actor, target) -> isAlly().test(actor.game(), target)
                                        || (isVampire().test(actor.game(), target)
                                                && target.integerValue(Attributes.CAPACITY, 0).value()
                                                        <= 2 * actor.integerValue(Attributes.CAPACITY, 0).value()))));

        add(cards, CardBuilder.create("200729")
                        .name("Juan Cali (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for"));

        add(cards, CardBuilder.create("200730")
                        .name("Juanita Santiago (G2)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pre spi")
                        .sterile());

        add(cards, CardBuilder.create("200731")
                        .name("Jubal (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("for pot ABO ANI"));

        add(cards, CardBuilder.create("200732")
                        .name("Judah (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani dom POT"));

        // Juggler (200733): once/combat burn 1 blood for maneuver; once/combat at long range burn 1 blood to dodge + limited additional strike
                add(cards, CardBuilder.create("200733")
                        .name("Juggler (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pot CEL DOM")
                        .combatEffect(VampireWave10IFactories.jugglerManeuverCombatEffect())
                        .gameAction(VampireWave10IFactories.jugglerLongRangeDodgeAndStrike()));

        add(cards, CardBuilder.create("200734")
                        .name("Julia Prima (G2)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus myt DOM OBT")
                        .gameAction(VampireWave11EFactories.juliaBleedAnyMethuselahAction())
                        .gameAction(VampireAbilityFactories.burnBloodForBleed(
                                "200734", "Julia Prima", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201801")
                        .name("Julia Sowinski (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("obl pot DOM"));

        add(cards, CardBuilder.create("200735")
                        .name("Julian Sanders (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot CEL PRE")
                        .combatEffect(VampireWave11EFactories.julianOncePerCombatPress()));

        add(cards, CardBuilder.create("201698")
                        .name("Juliet Parr (G7)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("cel pot AUS DOM OBF")
                        .combatEffect(CombatEffectDefinition.builder("201698:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .maneuverGrant(ManeuverGrant.builder("201698:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())));

        // Julio Martinez (200736): Sabbat bishop; burn 1 blood for +1 intercept blocking Camarilla vampire (repeatable); +1 strength
                add(cards, CardBuilder.create("200736")
                        .name("Julio Martinez (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("nec ANI DOM OBF POT")
                        .strength(2)
                        .providedGameAction(VampireWave10FFactories.julioBurnBloodForInterceptVsCamarilla()));

        // Julius (200737): if Julius goes into torpor, burn him
                add(cards, CardBuilder.create("200737")
                        .name("Julius (G2)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("qui ser")
                        .trigger(CryptStateCheckTriggers.juliusBurnInTorporTrigger()));

        add(cards, CardBuilder.create("200738")
                        .name("Juniper (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani dom pre FOR"));

        add(cards, CardBuilder.create("201758")
                        .name("J\u00fcrgen, The Libertine (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Mannheim")
                        .disciplines("obf AUS CEL PRE")
                        .path("Cathari")
                        .actionModifier(CryptActionModifiers.blockAttemptBloodOrLifeCost(1)));

        add(cards, CardBuilder.create("200740")
                        .name("Justine Chen, Innocent (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200739")
                        .name("Justine, Elder of Dallas (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("obf AUS DOM THA")
                        .actionModifier(CryptActionModifiers.justineSkipBlockLockSmallVampire())
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "justineNoLockSmallBlocker", "Does not lock when blocking vampire capacity < 4")));
    }
}
