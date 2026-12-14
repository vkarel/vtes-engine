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
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.StrikeCandidate;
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
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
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
                        .sterile()
                        .combatModifier(gabiRoundOneNoOpposingDodge()));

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
                        .stealth(-1)
                        .attributeEffect(gabrielTremblayCombatStrengthEffect())
                        .providedGameAction(gabrielTremblayDiscardAnarchForStrength()));

        add(cards, CardBuilder.create("200489")
                        .name("Gabrielle di Righetti (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("obf pot ANI AUS DOM THA")
                        .gameAction(gabrielleStealBloodOrLifeAction()));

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
                                            || subject == null || !provider.controllerId().equals(subject.id())
                                            || game.view().currentGameAction().isPresent()
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null
                                            || !provider.id().equals(action.actingMinionId())
                                            || !(action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                                    || action.state() == ActionState.MODIFY_ACTION
                                                    || action.state() == ActionState.SELECT_BLOCKERS
                                                    || action.state() == ActionState.BLOCK_ATTEMPT)
                                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                                            || action.id().equals(provider.optionalId(Attributes.GATHII_REVEAL_ACTION_ID).orElse(null))) {
                                        return false;
                                    }
                                    PlayerView ctrl = game.getView(subject.id(), PlayerView.class);
                                    return !ctrl.library().isEmpty();
                                })
                                .evaluate((game, actionView) -> {
                                    View provider = actionView.provider().orElse(null);
                                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                                    ActionView action = game.view().mandatoryCurrentAction();
                                    if (provider == null || playerId == null) {
                                        return;
                                    }
                                    PlayerView ctrl = game.getView(playerId, PlayerView.class);
                                    List<CardView> lib = ctrl.library();
                                    if (lib.isEmpty()) {
                                        return;
                                    }
                                    CardView top = lib.getFirst();
                                    game.view().set(Attributes.LAST_REVEALED_CARD, top.id());
                                    if ("Master".equals(top.card().get(Card.TYPE))) {
                                        StandardGameActions.payBlood(provider, 1);
                                        game.view().appendCurrentActionLogDetail(
                                                "Gathii reveals " + top.card().name() + " (Master) and burns 1 blood");
                                    } else {
                                        // Ruling [ANK 20231031]: usable when stealth not yet needed, but stealth is only gained when needed
                                        boolean stealthNeeded = action.state() == ActionState.BLOCK_ATTEMPT
                                                && action.blockingMinionId().isPresent()
                                                && action.intercept() >= action.stealth();
                                        if (stealthNeeded) {
                                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                        }
                                        game.view().appendCurrentActionLogDetail(
                                                "Gathii reveals " + top.card().name()
                                                        + (stealthNeeded ? " (+1 stealth)" : " (stealth not needed)"));
                                    }
                                    provider.set(Attributes.GATHII_REVEAL_ACTION_ID, action.id());
                                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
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
                                        .onBlocked((game, action, blocker) ->
                                                action.actingMinion().markUsedThisTurn("200502:take_control"))
                                        .resolveAction((game, action) -> {
                                            action.actingMinion().markUsedThisTurn("200502:take_control");
                                            action.sourceCard()
                                                    .filter(g -> g.optionalEnum(Attributes.REGION, Region.class, null)
                                                            == Region.READY && !g.isContested())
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
                                                    });
                                        }))
                                .assignable(vampireOfClan("Brujah"))
                                .usable((game, provider, subject) -> game != null
                                        && provider != null
                                        && subject != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && isReady().test(game, provider)
                                        && isReadyAndUnlocked().test(game, subject)
                                        && !subject.isUsedThisTurn("200502:take_control")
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
                                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                        && game.view().currentGameAction().isEmpty()
                                        && player.id().equals(game.view().activePlayerId())
                                        && !provider.isUsedThisTurn("200510:look")
                                        && player.prey() != null
                                        && !player.prey().isOusted()
                                        && !player.prey().id().equals(player.id())
                                        && !player.prey().hand().isEmpty())
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                                    if (!(actionView.controller() instanceof PlayerView player)
                                            || player.prey() == null
                                            || player.prey().isOusted()) {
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
                                    game.view().appendCurrentActionLogDetail(
                                            "Gerard Rafin looks at 1 random card in prey's hand");
                                }))));

        add(cards, CardBuilder.create("200511")
                        .name("Gharston Roland (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pot CHI")
                        .actionModifier(gharstonRolandFirstActionOnly()));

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
                        .disciplines("dom OBT POT PRE")
                        .providedGameAction(giangaleazzoLasombraEnterCombat())
                        .gameAction(giangaleazzoGehennaDiscardUnlock()));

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
                                .allowOutOfTurn()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().currentGameAction().isPresent()
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.GIANNI_INTERCEPT_ROUND, -1) == round) {
                                        return false;
                                    }
                                    return game.view().currentAction()
                                            .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                            .filter(a -> Optional.of(subject.id()).equals(a.impulsePlayerId()))
                                            .filter(a -> a.stealth() > a.intercept())
                                            .flatMap(ActionView::blockingMinion)
                                            .filter(b -> !b.id().equals(provider.id()))
                                            .filter(b -> subject.id().equals(b.controllerId()))
                                            .filter(b -> isVampire().test(game, b)
                                                    && hasSect(Sect.CAMARILLA).test(game, b))
                                            .isPresent();
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(gianni -> {
                                    ActionView action = game.view().mandatoryCurrentAction();
                                    if (gianni.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(gianni, 1);
                                    action.set(Attributes.INTERCEPT,
                                            action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                                    gianni.set(Attributes.GIANNI_INTERCEPT_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                }))));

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
                        .gameAction(giovanniAshHeapHuntAction()));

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
                        .frenzyImmune()
                        .combatEffect(CombatEffectDefinition.builder("200530:agg_as_normal")
                                .duration(CombatEffectDuration.COMBAT)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .gameAction(gotsdamCombatEndsStrike()));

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
                        .trigger(gracisRecordFailedBlockerTrigger()));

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
                        .gameAction(gravitnirForceAbstain()));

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
                        .disciplines("for pot ANI OBF")
                        .gameAction(greensleevesBoostHumoBleed()));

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
                        .bleed(3)
                        .costModifier(grimgrothTremereMageAllyDiscount()));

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
                        .disciplines("cel pot tha DOM NEC")
                        .combatModifier(gualtieroStrikeDamageModifier())
                        .providedGameAction(gualtieroBoostGiovanniNecAction())
                        .providedGameAction(gualtieroBoostGiovanniNecStrike()));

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
                        .disciplines("obt CEL DOM NEC POT")
                        .attributeEffect(guillaumeLocationHandSizeEffect())
                        .actionModifier(guillaumeRecruitEmployStealth()));

        add(cards, CardBuilder.create("200546")
                        .name("Guillermo Arsuaga (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for CEL PRE")
                        .costModifier(guillermoHavenDiscount()));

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
                                        .onBlocked((game, action, blocker) ->
                                                action.actingMinion().markUsedThisTurn("200549:enter_combat"))
                                        .resolveAction((game, action) -> {
                                            action.actingMinion().markUsedThisTurn("200549:enter_combat");
                                            StandardGameActions.resolveEnterCombatAction(game, action);
                                        }))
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
                                                    .filter(target -> !target.isContested()
                                                            && target.optionalEnum(Attributes.REGION, Region.class, null)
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
                                            if (!(subject.controller() instanceof PlayerView ctrl)
                                                    || subject.isUsedThisTurn("200549:enter_combat")) {
                                                return false;
                                            }
                                            return game.views()
                                                    .filter(v -> !v.isContested()
                                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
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
                        .bleed(2)
                        .providedGameAction(gustavBreidensteinLockForVotes()));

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
                        .strength(2)
                        .gameAction(gwenllianReduceBlockerIntercept()));

        add(cards, CardBuilder.create("200556")
                        .name("Gwyedd (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("tem ANI DEM FOR POT PRO")
                        .trigger(gwyeddRecordFailedBlockerTrigger()));
    }

    /** Serialized boolean attribute on {@code Gold Pan Dan} when eligible to unlock after combat. */
    public static final String GOLD_PAN_DAN_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("goldPanDanUnlockReady");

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
                return actor != null
                        && blocker != null
                        && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, blocker)
                        ? cost
                        : 0;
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
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String actionDefId) {
                if (!source.id().equals(actingMinion.id()) || source.isContested() || actionDefId == null) {
                    return Optional.empty();
                }
                var actionDef = game.actionDefinitions().findById(actionDefId).orElse(null);
                if (actionDef != null && actionDef.actionKind() == kind) {
                    return Optional.of(message);
                }
                if (kind == ActionKind.POLITICAL) {
                    int colon = actionDefId.indexOf(':');
                    String cardId = colon > 0 ? actionDefId.substring(0, colon) : actionDefId;
                    if (cardId.length() == 6 && cardId.charAt(0) == '1' && cardId.chars().allMatch(Character::isDigit)) {
                        try {
                            Card card = game.cards().byId(cardId);
                            String type = card.get(Card.TYPE);
                            if (type != null && type.contains("Political Action")) {
                                return Optional.of(message);
                            }
                        } catch (java.util.NoSuchElementException ignored) {
                            // Not a registered card ID.
                        }
                    }
                }
                return Optional.empty();
            }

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
                        inWindow(GameWindow.DISCARD_PHASE),
                        isActivePlayer(),
                        isLocked(),
                        canPayBlood(bloodCost),
                        (game, subject) -> subject != null
                                && subject.isInPlay()
                                && !subject.isContested()
                                && game.view().currentGameAction().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    if (vamp.optionalInteger(Attributes.BLOOD, 0) >= bloodCost) {
                        StandardGameActions.payBlood(vamp, bloodCost);
                        vamp.set(Attributes.LOCKED, false);
                    }
                }));
    }

private static List<UUID> duplicateCardsInPreyAshHeap(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null || ctrl.prey() == null || ctrl.prey().isOusted() || ctrl.prey().id().equals(ctrl.id())) {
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
        if (prey == null || prey.isOusted() || prey.id().equals(ctrl.id())) {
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
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId))
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            actor.markUsedThisTurn(actionId);
                            View target = action.targetMinion().orElse(null);
                            if (target == null
                                    || target.isContested()
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || actor.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            if (isVampire().test(game, target)) {
                                int stolen = Math.min(2, target.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    StandardGameActions.payBlood(target, stolen);
                                    StandardGameActions.gainBloodCapped(actor, stolen);
                                }
                            } else {
                                int currentLife = target.optionalInteger(Attributes.LIFE, 0);
                                int stolen = Math.min(2, currentLife);
                                if (stolen > 0) {
                                    int remaining = currentLife - stolen;
                                    if (remaining <= 0) {
                                        boolean imbued = target.optionalCard()
                                                .map(c -> "Imbued".equalsIgnoreCase(c.get(Card.TYPE)))
                                                .orElse(false);
                                        if (imbued) {
                                            target.set(Attributes.LIFE, 0);
                                            target.moveTo(Region.INCAPACITATED);
                                        } else {
                                            target.burn(Region.ASH_HEAP);
                                        }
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
                                .filter(v -> isMinion().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isContested()
                                && !actor.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && isMinion().test(game, v))));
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
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId))
                        .resolveAction((game, action) -> {
                            View gabrin = action.actingMinion();
                            gabrin.markUsedThisTurn(actionId);
                            action.targetMinion()
                                    .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !t.isContested()
                                            && (CardRequirements.isAlly().test(game, t)
                                                    || (CardRequirements.isVampire().test(game, t)
                                                            && t.integerValue(Attributes.CAPACITY, 0).value()
                                                                    < gabrin.integerValue(Attributes.CAPACITY, 0).value())))
                                    .ifPresent(target -> target.set(Attributes.LOCKED, true));
                        }))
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
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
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
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(ganhuru -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !ganhuru.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED
                                    || action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) <= 0
                                    || ganhuru.controllerId() == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(ganhuru.controllerId());
                            UUID preyId = ctrl != null ? ctrl.preyId() : null;
                            UUID targetPid = action.effectiveTargetPlayerId().orElse(null);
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
                            || game.view().currentWindow() != GameWindow.MASTER_PHASE
                            || game.view().currentGameAction().isPresent()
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
                    if (ctrl == null
                            || vamp.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                            || !ctrl.id().equals(vamp.ownerId())
                            || !vamp.optionalCard().map(Card::isVampire).orElse(false)) {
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
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && !provider.isUsedThisTurn(actionId)
                        && !findPreyUncontrolledWithBlood(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(gemini -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(uncontrolled -> {
                            PlayerView ctrl = game.view().player(gemini.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            int blood = uncontrolled.optionalInteger(Attributes.BLOOD, 0);
                            if (prey != null && !prey.isOusted()
                                    && uncontrolled.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                    && prey.id().equals(uncontrolled.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && blood >= 1) {
                                uncontrolled.set(Attributes.BLOOD, blood - 1);
                                prey.set(Attributes.POOL, prey.pool() + 1);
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
                        && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> isGeraldBlackHandTarget(game, provider, v)))
                .evaluate((game, av) -> av.provider().ifPresent(gerald -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (gerald.optionalInteger(Attributes.BLOOD, 0) >= 1
                                    && isGeraldBlackHandTarget(game, gerald, target)) {
                                StandardGameActions.payBlood(gerald, 1);
                                target.set(Card.BLACK_HAND, "true");
                                gerald.markUsedThisTurn(actionId);
                            }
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
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || source.isContested()
                        || !source.id().equals(ctx.payingMinion().id())
                        || ctx.actionType() != GameActionType.COMBAT) {
                    return CostDelta.ZERO;
                }
                boolean requiresSer = ctx.card().get(Disciplines.SERPENTIS) != null
                        && !ctx.card().get(Disciplines.SERPENTIS).isBlank();
                return requiresSer
                        ? CostDelta.blood(-1)
                        : CostDelta.ZERO;
            }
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
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 1)
                        .candidates(av -> av.provider().map(g -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested())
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
                        && inWindow(GameWindow.INFLUENCE_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && !provider.isUsedThisTurn(actionId)
                        && !game.view().player(subject.id()).crypt().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(gilbert -> {
                    PlayerView ctrl = game.view().player(gilbert.controllerId());
                    if (ctrl == null || ctrl.crypt().isEmpty() || gilbert.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(gilbert, 1);
                    CardView top = ctrl.crypt().getFirst();
                    boolean isMalkavian = top.optionalCard()
                            .map(c -> "Malkavian".equalsIgnoreCase(c.get(Card.CLAN)))
                            .orElse(false);
                    game.view().set(Attributes.LAST_REVEALED_CARD, top.id());
                    top.moveTo(Region.REMOVED);
                    if (isMalkavian) {
                        View target = av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && gilbert.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && isVampire().test(game, v)
                                        && !isTitled().test(game, v))
                                .orElseGet(() -> game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && gilbert.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && isVampire().test(game, v)
                                                && !isTitled().test(game, v))
                                        .findFirst()
                                        .orElse(null));
                        if (target != null) {
                            target.set(Attributes.SECT, Sect.ANARCH);
                        }
                    }
                    gilbert.markUsedThisTurn(actionId);
                    ctrl.reconcile();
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
                            || game.view().currentWindow() != GameWindow.DISCARD_PHASE
                            || game.view().currentGameAction().isPresent()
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
                    if (card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                            || !ctrl.id().equals(card.ownerId())) {
                        return;
                    }
                    if (card instanceof CardView cv) {
                        ctrl.discardCard(cv);
                    } else {
                        card.moveTo(Region.ASH_HEAP);
                        ctrl.reconcile();
                    }
                    giotto.markUsedThisTurn(actionId);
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
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId))
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            actor.markUsedThisTurn(actionId);
                            PlayerView ctrl = action.actingPlayer();
                            View chosen = action.targetCard().orElse(null);
                            if (chosen == null || ctrl.prey() == null
                                    || ctrl.prey().isOusted() || ctrl.prey().id().equals(ctrl.id())) {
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
                                && !actor.isContested()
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
                        .variableBloodCost((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .map(t -> t.optionalInteger(Attributes.BLOOD, 0))
                                .orElse(0))
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId))
                        .resolveAction((game, action) -> {
                            View gisela = action.actingMinion();
                            gisela.markUsedThisTurn(actionId);
                            UUID targetId = action.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            View target = game.getView(targetId);
                            PlayerView ctrl = action.actingPlayer();
                            PlayerView prey = ctrl.prey();
                            if (prey == null || prey.isOusted() || prey.id().equals(ctrl.id())
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || !prey.id().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            int x = target.optionalInteger(Attributes.BLOOD, 0);
                            if (x > 0) {
                                prey.set(Attributes.POOL, prey.pool() + x);
                            }
                            target.set(Attributes.BLOOD, 0);
                            target.moveTo(Region.ASH_HEAP);
                            prey.reconcile();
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
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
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
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(GOLD_PAN_DAN_UNLOCK_READY, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat().isEmpty()
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW)
                .evaluate((game, av) -> av.provider().ifPresent(dan -> {
                    if (dan.optionalInteger(Attributes.BLOOD, 0) >= 1
                            && dan.optionalBoolean(Attributes.LOCKED, false)
                            && dan.optionalBoolean(GOLD_PAN_DAN_UNLOCK_READY, false)) {
                        StandardGameActions.payBlood(dan, 1);
                        dan.set(Attributes.LOCKED, false);
                        dan.set(GOLD_PAN_DAN_UNLOCK_READY, (String) null);
                        dan.markUsedThisTurn(actionId);
                    }
                }));
    }

    private static TriggerDefinitionBuilder goldPanDanUnlockTrigger() {
        String actionId = "200527:post_combat_unlock";
        return TriggerDefinitionBuilder.create("200527:post_combat_opponent_not_ready")
                .name("Gold Pan Dan: Arm Post-Combat Unlock When Opposing Minion Leaves Ready")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && v.optionalBoolean(Attributes.LOCKED, false)
                                && !v.isUsedThisTurn(actionId))
                        .ifPresent(dan -> {
                            View opp = CryptCardHelpers.opposingCombatant(game, dan, context);
                            if (opp != null
                                    && opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                                dan.set(GOLD_PAN_DAN_UNLOCK_READY, true);
                            }
                        }));
    }

    private static GameActionDefinitionBuilder goratrixAdvBurnTremereAntiAction() {
        String actionId = "200529:burn_tremere_antitribu";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Goratrix (ADV): Burn a Tremere antitribu")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId))
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.targetMinion()
                                    .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !t.isContested()
                                            && CardRequirements.isVampire().test(game, t)
                                            && CardRequirements.hasClan("Tremere antitribu").test(game, t))
                                    .ifPresent(target -> target.burn(Region.ASH_HEAP));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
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
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && !subject.controllerId().equals(
                                                        v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && CardRequirements.isVampire().test(game, v)
                                                && CardRequirements.hasClan("Tremere antitribu").test(game, v))));
    }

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
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.actionKind() == ActionKind.BLEED
                            && action.outcome().isEmpty()
                            && (action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                    || action.state() == ActionState.MODIFY_ACTION
                                    || action.state() == ActionState.SELECT_BLOCKERS
                                    || action.state() == ActionState.BLOCK_ATTEMPT
                                    || action.state() == ActionState.BLOCKS_DECLINED)
                            && provider.id().equals(action.actingMinionId())
                            && Optional.of(subject.id()).equals(action.impulsePlayerId())
                            && !action.id().toString().equals(
                                    provider.optionalString(GORATRIX_ADV_USED_ACTION).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(gor -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (gor.optionalInteger(Attributes.BLOOD, 0) >= 1 && action.outcome().isEmpty()) {
                        StandardGameActions.payBlood(gor, 1);
                        action.set(Attributes.BLEED_AMOUNT,
                                action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
                        gor.set(GORATRIX_ADV_USED_ACTION, action.id().toString());
                    }
                }));
    }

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
                    if (CardRequirements.isVampire().test(game, opp)) {
                        int stolen = Math.min(2, opp.optionalInteger(Attributes.BLOOD, 0));
                        if (stolen > 0) {
                            StandardGameActions.payBlood(opp, stolen);
                            StandardGameActions.gainBloodCapped(striker, stolen);
                        }
                    } else {
                        // Ruling [ANK 20190701]: can steal 2 blood or life
                        int currentLife = opp.optionalInteger(Attributes.LIFE, 0);
                        int stolen = Math.min(2, currentLife);
                        if (stolen > 0) {
                            int remaining = currentLife - stolen;
                            opp.set(Attributes.LIFE, Math.max(0, remaining));
                            StandardGameActions.gainBloodCapped(striker, stolen);
                            if (remaining <= 0) {
                                boolean imbued = opp.optionalCard()
                                        .map(c -> "Imbued".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false);
                                game.queue().push(Events.changeMinionRegion(
                                        opp.id(),
                                        imbued ? Region.INCAPACITATED : Region.ASH_HEAP,
                                        RegionChangeCause.ZERO_LIFE));
                            }
                        }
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
                            if (subject == null
                                    || subject.isContested()
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null
                                    || ref.state() != ReferendumState.POLLING
                                    || ref.isBloodHunt()
                                    || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                    || !Optional.of(subject.controllerId()).equals(ref.impulsePlayerId())
                                    || ref.optionalBoolean(GRAVITNIR_USED_IN_REF, false)) {
                                return false;
                            }
                            return ref.callingMinion()
                                    .filter(m -> isVampire().test(game, m))
                                    .filter(m -> !ref.isMinionAbstaining(m.id()))
                                    .isPresent();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(gravitnir -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    if (gravitnir.optionalInteger(Attributes.BLOOD, 0) < 1
                            || ref.optionalBoolean(GRAVITNIR_USED_IN_REF, false)) {
                        return;
                    }
                    ref.callingMinion().ifPresent(acting -> {
                        StandardGameActions.payBlood(gravitnir, 1);
                        ref.set(GRAVITNIR_USED_IN_REF, true);
                        ref.cancelMinionVotesAndAbstain(acting.id(), "Forced to abstain by Gravitnir");
                        ref.set(Attributes.CONSECUTIVE_PASSES, 0);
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
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && !game.view().player(subject.id()).crypt().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(grendel -> {
                    List<CardView> crypt = game.view().player(grendel.controllerId()).crypt();
                    if (!crypt.isEmpty()) {
                        game.view().set(Attributes.LAST_REVEALED_CARD, crypt.getFirst().id());
                    }
                }));
    }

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
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || !(action.state() == ActionState.SELECT_BLOCKERS
                                    || action.state() == ActionState.BLOCK_ATTEMPT
                                    || action.state() == ActionState.BLOCKS_DECLINED)
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                            || action.bleedAmount() <= 0
                            || !provider.controllerId().equals(action.targetPlayerId().orElse(null))
                            || action.id().toString().equals(
                                    provider.optionalString(GRETA_USED_ACTION).orElse(null))) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return CardRequirements.isAlly().test(game, actor)
                            || (CardRequirements.isVampire().test(game, actor)
                                    && actor.integerValue(Attributes.CAPACITY, 0).value()
                                            < provider.integerValue(Attributes.CAPACITY, 0).value());
                })
                .evaluate((game, av) -> av.provider().ifPresent(greta -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (greta.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !greta.isContested()
                            && greta.optionalInteger(Attributes.BLOOD, 0) >= 1
                            && action.bleedAmount() > 0
                            && !action.id().toString().equals(
                                    greta.optionalString(GRETA_USED_ACTION).orElse(null))) {
                        StandardGameActions.payBlood(greta, 1);
                        action.set(Attributes.BLEED_AMOUNT,
                                action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - 1);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
                        greta.set(GRETA_USED_ACTION, action.id().toString());
                    }
                }));
    }

    private static GameActionDefinitionBuilder grotesqueBindLocation() {
        return GameActionDefinitionBuilder.create("200541:bind_location")
                .name("Grotesque: Bind to Controlled Location")
                .use()
                .mandatory((game, subject) -> subject != null
                        && game.views().anyMatch(v -> v.isInPlay()
                                && "200541".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.optionalBoolean(Attributes.GROTESQUE_BIND_PENDING, false)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider()
                                .map(g -> findEligibleGrotesqueLocations(av.game(), g))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && provider.optionalId(Attributes.GROTESQUE_LOCATION).isEmpty()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && hasEligibleGrotesqueLocation(game, provider))
                .evaluate((game, av) -> av.provider().ifPresent(g -> {
                    UUID chosen = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    List<UUID> eligible = findEligibleGrotesqueLocations(game, g);
                    if (chosen != null && eligible.contains(chosen)) {
                        g.set(Attributes.GROTESQUE_LOCATION, chosen);
                        g.set(Attributes.GROTESQUE_BIND_PENDING, (String) null);
                    } else if (eligible.isEmpty()) {
                        g.set(Attributes.GROTESQUE_BIND_PENDING, (String) null);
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
                                if (g.optionalBoolean(Attributes.GROTESQUE_BIND_PENDING, false)
                                        && !hasEligibleGrotesqueLocation(game, g)) {
                                    g.set(Attributes.GROTESQUE_BIND_PENDING, (String) null);
                                    g.burn(Region.REMOVED);
                                }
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
                                guardian.set(Attributes.GUARDIAN_RETALIATE_TARGET, action.actingMinion().id());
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
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction().isEmpty()
                        && game.view().currentCombat().isEmpty()
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && provider.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(opp -> opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !opp.isContested())
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(guardian -> {
                    UUID oppId = guardian.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET).orElse(null);
                    guardian.set(Attributes.GUARDIAN_RETALIATE_TARGET, (UUID) null);
                    if (oppId != null && game.hasView(oppId)
                            && guardian.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !guardian.isContested()
                            && !guardian.optionalBoolean(Attributes.LOCKED, false)) {
                        View opp = game.getView(oppId);
                        if (opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !opp.isContested()) {
                            guardian.set(Attributes.LOCKED, true);
                            // Ruling [ANK 20221102]: opponent is the acting minion in this combat
                            CombatView.createStandalone(game, oppId, guardian.id());
                        }
                    }
                }));
    }

    private static GameActionDefinitionBuilder gustavRemoveTitleAction() {
        String actionId = "200551:remove_title";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gustav Mallenhous: Remove a Bishop's or Archbishop's Title")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId))
                        .resolveAction((game, action) -> {
                            View gustav = action.actingMinion();
                            gustav.markUsedThisTurn(actionId);
                            action.targetMinion()
                                    .filter(target -> isGustavTitleTarget(game, gustav, target))
                                    .ifPresent(target -> CryptCardHelpers.removeTitleAndAttachedTitleCards(game, target));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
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
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v -> isGustavTitleTarget(game, subject, v))));
    }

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
                                && v.optionalCard()
                                        .map(c -> c.isGehenna() && "Event".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false)
                                && !subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))))
                .evaluate((game, av) -> av.provider().ifPresent(gwen -> {
                    gwen.markUsedThisTurn(actionId);
                    gwen.set(GWEN_FOUNDER_COUNTERS, gwen.optionalInteger(GWEN_FOUNDER_COUNTERS, 0) + 1);
                }));
    }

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
                        || host.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || host.optionalInteger(GWEN_FOUNDER_COUNTERS, 0) < 4) {
                    return current;
                }
                return (current != null ? current : Value.of(DisciplineLevel.SUPERIOR.toString()))
                        .alter(DisciplineLevel.SUPERIOR.toString(),
                                "Superior " + discipline + " from Gwen Brand (4+ founders)");
            }
        };
    }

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
                        || host.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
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
                || !CardRequirements.isVampire().test(game, v)
                || v.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            return false;
        }
        Title title = v.enumValue(Attributes.TITLE, Title.class, null).value();
        return title == Title.BISHOP || title == Title.ARCHBISHOP;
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
                .name("General Perfidio Díos: Burn 1 Blood to Unlock and Attempt to Block Action Directed at Controlled Location")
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
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !action.isDirected()
                            || action.state() != ActionState.SELECT_BLOCKERS
                            || !Optional.of(subject.id()).equals(action.currentBlockingPlayerId())
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                            || action.isBlockingForbidden(provider)) {
                        return false;
                    }
                    return action.targetCard()
                            .or(action::sourceCard)
                            .filter(t -> t.isInPlay() && !t.isContested())
                            .filter(t -> provider.controllerId().equals(t.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .flatMap(View::optionalCard)
                            .map(Card::isLocation)
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(perfidio -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (perfidio.optionalInteger(Attributes.BLOOD, 0) >= 1
                            && perfidio.optionalBoolean(Attributes.LOCKED, false)) {
                        StandardGameActions.payBlood(perfidio, 1);
                        perfidio.set(Attributes.LOCKED, false);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
                        game.queue().push(Events.declareBlock(perfidio.controllerId(), perfidio.id()));
                    }
                }));
    }

private static ReferendumModifier politicalActionVoteBonus(int delta) {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return source.id().equals(minion.id())
                        && referendum.actionId().isPresent()
                        && !referendum.isBloodHunt()
                        ? delta
                        : 0;
            }
        };
    }

    /**
     * Tests whether {@code grotesque}'s controller currently has at least one uncontested in-play
     * location not already chosen for another {@code Grotesque} ({@code 200541}).
     *
     * @param game      active game instance
     * @param grotesque the Grotesque entering play
     * @return {@code true} if at least one eligible location exists
     */
    public static boolean hasEligibleGrotesqueLocation(Game game, View grotesque) {
        if (game == null || grotesque == null || grotesque.controllerId() == null) {
            return false;
        }
        return !findEligibleGrotesqueLocations(game, grotesque).isEmpty();
    }

    private static List<UUID> findEligibleGrotesqueLocations(Game game, View grotesque) {
        if (game == null || grotesque == null || grotesque.controllerId() == null) {
            return List.of();
        }
        List<UUID> claimed = game.views()
                .filter(View::isInPlay)
                .filter(v -> "200541".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> !v.id().equals(grotesque.id()))
                .flatMap(v -> v.optionalId(Attributes.GROTESQUE_LOCATION).stream())
                .toList();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> grotesque.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                .filter(v -> !claimed.contains(v.id()))
                .map(View::id)
                .toList();
    }

    /**
     * Locks younger vampires recorded as failed blockers at the true end of an action for
     * {@code Gracis Nostinus} ({@code 200532}) and {@code Gwyedd} ({@code 200556}).
     *
     * @param game   active game instance
     * @param action concluding minion action
     */
    public static void lockRecordedYoungerFailedBlockers(Game game, ActionView action) {
        java.util.Objects.requireNonNull(game, "game is null");
        java.util.Objects.requireNonNull(action, "action is null");
        lockRecordedBlockersFromAttribute(game, action, GRACIS_FAILED_BLOCKERS);
        lockRecordedBlockersFromAttribute(game, action, Attributes.GWYEDD_FAILED_BLOCKERS);
    }

    private static void lockRecordedBlockersFromAttribute(Game game, ActionView action, String attr) {
        String raw = action.optionalString(attr).orElse("");
        if (raw.isBlank()) {
            return;
        }
        action.set(attr, (String) null);
        View actor = action.actingMinion();
        if (actor.isContested() || actor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            return;
        }
        for (String idStr : raw.split(",")) {
            if (idStr.isBlank()) {
                continue;
            }
            UUID id = UUID.fromString(idStr.trim());
            if (game.hasView(id)) {
                View v = game.getView(id);
                if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY && !v.isContested()) {
                    v.set(Attributes.LOCKED, true);
                }
            }
        }
    }

    private static CombatModifier gabiRoundOneNoOpposingDodge() {
        return new CombatModifier() {
            @Override
            public Optional<String> strikeDeclarationProhibitionReason(
                    Game game, CombatView combat, View source, View striker, StrikeCandidate candidate) {
                if (source.isContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || combat.round() != 1
                        || !combat.isCombatant(source.id())
                        || source.id().equals(striker.id())
                        || candidate.kind() != StrikeKind.DODGE) {
                    return Optional.empty();
                }
                return Optional.of("A minion opposing Gabi cannot strike: dodge during the first round of combat");
            }
        };
    }

    private static AttributeEffect gabrielTremblayCombatStrengthEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested() || host.game() == null) {
                    return current;
                }
                boolean boosted = host.game().view().currentCombat()
                        .map(c -> c.hasCombatUsedAction("201527:anarch_strength:" + host.id()))
                        .orElse(false);
                if (!boosted) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 1;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "+1 strength from Gabriel Tremblay");
            }
        };
    }

    private static GameActionDefinitionBuilder gabrielTremblayDiscardAnarchForStrength() {
        String actionId = "201527:anarch_strength";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gabriel Tremblay: Discard Anarch Card for +1 Strength This Combat")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider().map(g -> findAnarchHandCards(av.game(), g.controllerId()))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.isCombatant(provider.id())
                            && Optional.of(subject.id()).equals(combat.impulsePlayerId())
                            && !combat.hasCombatUsedAction(actionId + ":" + provider.id())
                            && !findAnarchHandCards(game, provider.controllerId()).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(gabriel -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    PlayerView ctrl = game.view().player(gabriel.controllerId());
                    String token = actionId + ":" + gabriel.id();
                    if (cardId == null || !game.hasView(cardId) || ctrl == null
                            || combat.hasCombatUsedAction(token)) {
                        return;
                    }
                    View card = game.getView(cardId);
                    if (card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                            || !ctrl.id().equals(card.ownerId())
                            || !card.optionalCard().map(Card::requiresAnarch).orElse(false)) {
                        return;
                    }
                    if (card instanceof CardView cv) {
                        ctrl.discardCard(cv);
                    } else {
                        card.moveTo(Region.ASH_HEAP);
                        ctrl.reconcile();
                    }
                    combat.markCombatUsedAction(token);
                    combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                    GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                }));
    }

    private static List<UUID> findAnarchHandCards(Game game, UUID playerId) {
        PlayerView ctrl = playerId != null ? game.view().player(playerId) : null;
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard().map(Card::requiresAnarch).orElse(false))
                .map(View::id)
                .toList();
    }

    private static ActionModifier gharstonRolandFirstActionOnly() {
        String reason = "Gharston Roland cannot perform an action after any minion has already performed an action this turn";
        return new ActionModifier() {
            @Override
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String actionDefId) {
                if (!source.id().equals(actingMinion.id()) || source.isContested()) {
                    return Optional.empty();
                }
                return game.view().optionalInteger(Attributes.ACTIONS_THIS_MINION_PHASE, 0) > 0
                        ? Optional.of(reason)
                        : Optional.empty();
            }

            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id()) || source.isContested()) {
                    return Optional.empty();
                }
                return game.view().optionalInteger(Attributes.ACTIONS_THIS_MINION_PHASE, 0) > 0
                        ? Optional.of(reason)
                        : Optional.empty();
            }
        };
    }

    private static GameActionDefinitionBuilder giangaleazzoLasombraEnterCombat() {
        String actionId = "200514:lasombra_enter_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Giangaleazzo: Lasombra Enter Combat")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId))
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.sourceCard()
                                    .filter(g -> g.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !g.isContested())
                                    .ifPresent(g -> {
                                        action.set(Attributes.TARGET_MINION, g.id());
                                        StandardGameActions.resolveEnterCombatAction(game, action);
                                    });
                        }))
                .assignable(vampireOfClan("Lasombra"))
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && subject != null
                        && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && inPhase(Phase.MINION).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && isReadyAndUnlocked().test(game, subject)
                        && !subject.isUsedThisTurn(actionId)
                        && !subject.controllerId().equals(provider.controllerId()));
    }

    private static GameActionDefinitionBuilder giangaleazzoGehennaDiscardUnlock() {
        String actionId = "200514:gehenna_discard_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Giangaleazzo: Burn 1 Blood to Unlock During Discard Phase (Gehenna in Play)")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.DISCARD),
                        inWindow(GameWindow.DISCARD_PHASE),
                        isActivePlayer(),
                        isReady(),
                        isLocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && game.view().currentGameAction().isEmpty()
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && v.optionalCard()
                                                .map(c -> c.isGehenna() && "Event".equalsIgnoreCase(c.get(Card.TYPE)))
                                                .orElse(false))))
                .evaluate((game, av) -> av.subject().ifPresent(g -> {
                    if (g.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(g, 1);
                        g.set(Attributes.LOCKED, false);
                        g.markUsedThisTurn(actionId);
                    }
                }));
    }

    private static GameActionDefinitionBuilder gotsdamCombatEndsStrike() {
        String actionId = "200530:combat_ends";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gotsdam: Burn 1 Blood to Strike: Combat Ends")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null
                                    || combat.step() != CombatStep.CHOOSE_STRIKES
                                    || !combat.isCombatant(subject.id())
                                    || !Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                                    || combat.declaredStrike(subject.id()).isPresent()) {
                                return false;
                            }
                            StrikeCandidate sce = StrikeCandidate.builder(StrikeKind.COMBAT_ENDS)
                                    .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                    .build();
                            return combat.strikeRestrictionReason(subject.id(), sce).isEmpty();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(gotsdam -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    if (gotsdam.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(gotsdam, 1);
                    combat.chooseStrike(
                            gotsdam.controllerId(),
                            StrikeKind.COMBAT_ENDS,
                            null,
                            null,
                            actionId,
                            false,
                            false);
                }));
    }

    private static GameActionDefinitionBuilder greensleevesBoostHumoBleed() {
        String actionId = "200536:boost_humo_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Greensleeves: Burn 1 Blood to Give Humo +1 Bleed")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> {
                            if (subject == null
                                    || subject.isContested()
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentCombat().isPresent()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.actionKind() != ActionKind.BLEED
                                    || action.outcome().isPresent()
                                    || !(action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                            || action.state() == ActionState.MODIFY_ACTION
                                            || action.state() == ActionState.SELECT_BLOCKERS
                                            || action.state() == ActionState.BLOCK_ATTEMPT
                                            || action.state() == ActionState.BLOCKS_DECLINED)
                                    || !Optional.of(subject.controllerId()).equals(action.impulsePlayerId())) {
                                return false;
                            }
                            View actor = action.actingMinion();
                            return actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !actor.isContested()
                                    && subject.controllerId().equals(actor.controllerId())
                                    && "200613".equals(actor.optionalString(Attributes.CARD_ID).orElse(null));
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(gs -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (gs.optionalInteger(Attributes.BLOOD, 0) < 1 || action.outcome().isPresent()) {
                        return;
                    }
                    StandardGameActions.payBlood(gs, 1);
                    action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    private static CostModifier grimgrothTremereMageAllyDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || source.isContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || ctx.actionType() != GameActionType.ACTION) {
                    return CostDelta.ZERO;
                }
                if (!source.controllerId().equals(ctx.payingMinion().controllerId())) {
                    return CostDelta.ZERO;
                }
                if (!CardRequirements.hasClan("Tremere").test(ctx.game(), ctx.payingMinion())) {
                    return CostDelta.ZERO;
                }
                if (!ctx.card().isAlly() || !ctx.card().hasSubtype("Mage")) {
                    return CostDelta.ZERO;
                }
                return CostDelta.pool(-2);
            }
        };
    }

    private static CombatModifier gualtieroStrikeDamageModifier() {
        return new CombatModifier() {
            @Override
            public int effectStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
                if (combat == null || striker == null || source == null || source.isContested()) {
                    return 0;
                }
                UUID boostedStriker = combat.optionalId("gualtieroBoostedStriker").orElse(null);
                if (striker.id().equals(boostedStriker)) {
                    return combat.optionalInteger(Attributes.GUALTIERO_BONUS_DAMAGE, 0);
                }
                return 0;
            }
        };
    }

    private static boolean isOtherGiovanniWithNecCard(Game game, View gualtiero, View actor, Card card) {
        if (gualtiero == null || actor == null || card == null || gualtiero.id().equals(actor.id())) {
            return false;
        }
        if (!CardRequirements.isVampire().test(game, actor)
                || !CardRequirements.hasClan("Giovanni").test(game, actor)) {
            return false;
        }
        String nec = card.get(Disciplines.NECROMANCY);
        return nec != null && !nec.isBlank();
    }

    private static GameActionDefinitionBuilder gualtieroBoostGiovanniNecAction() {
        String actionId = "200542:boost_nec_action";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gualtiero Ghiberti: Burn 1 Blood to Boost Giovanni [nec] Action")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("STEALTH", "+1 Stealth"),
                                new ArgumentPromptSpec.OptionItem("DAMAGE", "+1 Damage / Blood Burned")))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.optionalBoolean(Attributes.GUALTIERO_USED_THIS_TURN, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    Card card = action.sourceCard().flatMap(View::optionalCard).orElse(null);
                    return isOtherGiovanniWithNecCard(game, provider, action.actingMinion(), card);
                })
                .evaluate((game, av) -> av.provider().ifPresent(gualtiero -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (gualtiero.optionalInteger(Attributes.BLOOD, 0) < 1
                            || gualtiero.optionalBoolean(Attributes.GUALTIERO_USED_THIS_TURN, false)) {
                        return;
                    }
                    StandardGameActions.payBlood(gualtiero, 1);
                    gualtiero.set(Attributes.GUALTIERO_USED_THIS_TURN, true);
                    String choice = av.optionalString(Attributes.OPTION).orElse("STEALTH");
                    if ("DAMAGE".equalsIgnoreCase(choice)) {
                        action.set(Attributes.GUALTIERO_BONUS_DAMAGE,
                                action.optionalInteger(Attributes.GUALTIERO_BONUS_DAMAGE, 0) + 1);
                    } else {
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    }
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    private static GameActionDefinitionBuilder gualtieroBoostGiovanniNecStrike() {
        String actionId = "200542:boost_nec_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gualtiero Ghiberti: Burn 1 Blood for +1 Damage/Blood Burned on Giovanni [nec] Strike")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.optionalBoolean(Attributes.GUALTIERO_USED_THIS_TURN, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || !(combat.step() == CombatStep.CHOOSE_STRIKES
                                    || combat.step() == CombatStep.RESOLVE_STRIKES)
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    return findNecStrikeGiovanni(game, combat, provider) != null;
                })
                .evaluate((game, av) -> av.provider().ifPresent(gualtiero -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    UUID strikerId = findNecStrikeGiovanni(game, combat, gualtiero);
                    if (strikerId == null
                            || gualtiero.optionalInteger(Attributes.BLOOD, 0) < 1
                            || gualtiero.optionalBoolean(Attributes.GUALTIERO_USED_THIS_TURN, false)) {
                        return;
                    }
                    StandardGameActions.payBlood(gualtiero, 1);
                    gualtiero.set(Attributes.GUALTIERO_USED_THIS_TURN, true);
                    combat.set("gualtieroBoostedStriker", strikerId);
                    combat.set(Attributes.GUALTIERO_BONUS_DAMAGE,
                            combat.optionalInteger(Attributes.GUALTIERO_BONUS_DAMAGE, 0) + 1);
                    combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    private static UUID findNecStrikeGiovanni(Game game, CombatView combat, View gualtiero) {
        for (UUID combatantId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            if (!game.hasView(combatantId)) {
                continue;
            }
            View striker = game.getView(combatantId);
            var declaredOpt = combat.declaredStrike(combatantId);
            if (declaredOpt.isEmpty()) {
                continue;
            }
            UUID srcId = declaredOpt.get().sourceCardId();
            Card strikeCard = null;
            if (srcId != null && game.hasView(srcId)) {
                View srcView = game.getView(srcId);
                if (srcView instanceof CombatEffectView eff) {
                    strikeCard = eff.optionalCardId().map(game.cards()::byId).orElse(null);
                } else {
                    strikeCard = srcView.optionalCard().orElse(null);
                }
            }
            if (strikeCard == null && declaredOpt.get().strikeDefinitionId() != null) {
                String defId = declaredOpt.get().strikeDefinitionId();
                int colon = defId.indexOf(':');
                String cid = colon > 0 ? defId.substring(0, colon) : defId;
                if (cid.length() == 6 && cid.charAt(0) == '1' && cid.chars().allMatch(Character::isDigit)) {
                    try {
                        strikeCard = game.cards().byId(cid);
                    } catch (java.util.NoSuchElementException ignored) {
                        // Not a registered card ID.
                    }
                }
            }
            if (isOtherGiovanniWithNecCard(game, gualtiero, striker, strikeCard)) {
                return combatantId;
            }
        }
        return null;
    }

    private static AttributeEffect guillaumeLocationHandSizeEffect() {
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.HAND_SIZE;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null
                        || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || provider.isContested()
                        || provider.game() == null
                        || !(host instanceof PlayerView target)
                        || !target.id().equals(provider.controllerId())) {
                    return current;
                }
                long locations = provider.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> target.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                        .count();
                if (locations <= 0) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 7;
                return current.alter(Integer.toString(base + (int) locations),
                        "+" + locations + " hand size from Guillaume Giovanni");
            }
        };
    }

    private static ActionModifier guillaumeRecruitEmployStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || source.isContested()) {
                    return 0;
                }
                return ActionModifier.isRecruitOrEmployAction(game, action) ? 1 : 0;
            }
        };
    }

    private static CostModifier guillermoHavenDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null || source.isContested()) {
                    return CostDelta.ZERO;
                }
                if (!ctx.card().hasSubtype("Haven")) {
                    return CostDelta.ZERO;
                }
                boolean playedByGuillermo = ctx.payingMinion() != null && source.id().equals(ctx.payingMinion().id());
                boolean playedOnGuillermo = false;
                if (!playedByGuillermo && ctx.game() != null) {
                    playedOnGuillermo = ctx.game().view().currentGameAction()
                            .flatMap(ga -> ga.optionalId(Attributes.TARGET_MINION))
                            .map(source.id()::equals)
                            .orElse(false);
                }
                if (!playedByGuillermo && !playedOnGuillermo) {
                    return CostDelta.ZERO;
                }
                if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                    return CostDelta.blood(-1);
                }
                if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                    return CostDelta.pool(-1);
                }
                return CostDelta.ZERO;
            }
        };
    }

    private static GameActionDefinitionBuilder gustavBreidensteinLockForVotes() {
        String actionId = "200550:lock_for_votes";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gustav Breidenstein: Lock During Polling for +5 Votes")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && Optional.of(subject.id()).equals(ref.impulsePlayerId())
                            && !ref.hasUsedPollingAbility(provider.id(), actionId);
                })
                .evaluate((game, av) -> av.provider().ifPresent(gustav -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    if (gustav.optionalBoolean(Attributes.LOCKED, false)
                            || ref.hasUsedPollingAbility(gustav.id(), actionId)) {
                        return;
                    }
                    gustav.set(Attributes.LOCKED, true);
                    ref.markPollingAbilityUsed(gustav.id(), actionId);
                    ref.addMinionBonusVotes(gustav.id(), 5);
                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    private static GameActionDefinitionBuilder gwenllianReduceBlockerIntercept() {
        String actionId = "201642:reduce_blocker_intercept";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gwenllian Arwyn: Burn 1 Blood to Give Blocking Vampire -1 Intercept")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        canPayBlood(1),
                        (game, subject) -> {
                            if (subject == null
                                    || !subject.isInPlay()
                                    || subject.isContested()
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            return action != null
                                    && action.state() == ActionState.BLOCK_ATTEMPT
                                    && subject.id().equals(action.actingMinionId())
                                    && Optional.of(subject.controllerId()).equals(action.impulsePlayerId())
                                    && action.blockingMinion()
                                            .filter(b -> CardRequirements.isVampire().test(game, b))
                                            .isPresent();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(gwen -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (gwen.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(gwen, 1);
                    action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) - 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    private static TriggerDefinitionBuilder gwyeddRecordFailedBlockerTrigger() {
        return TriggerDefinitionBuilder.create("200556:record_failed_blocker")
                .name("Gwyedd: Record Younger Vampire Failing to Block Undirected Action")
                .onBlockFailed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(gwyedd -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (action == null || blocker == null
                                    || action.isDirected()
                                    || !gwyedd.id().equals(action.actingMinionId())) {
                                return;
                            }
                            if (CardRequirements.isVampire().test(game, blocker)
                                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                            < gwyedd.integerValue(Attributes.CAPACITY, 0).value()) {
                                String existing = action
                                        .optionalString(Attributes.GWYEDD_FAILED_BLOCKERS).orElse("");
                                String token = blocker.id().toString();
                                if (!existing.contains(token)) {
                                    action.set(Attributes.GWYEDD_FAILED_BLOCKERS,
                                            existing.isEmpty() ? token : existing + "," + token);
                                }
                            }
                        }));
    }
}
