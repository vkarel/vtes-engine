package net.vekn.vtes.cards.crypt;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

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
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatCondition;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isDisciplineUsageForbidden;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.egothhaPreyLibraryBurnTrigger;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.intDeltaEffect;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsEtoF, 106 cards).
 */
public final class CryptCardsEtoF {

    private CryptCardsEtoF() {
    }

    /**
     * Registers part 1 of CryptCardsEtoF (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200396")
                        .name("Earl (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for pot"));

        add(cards, CardBuilder.create("200397")
                        .name("Earl \"Shaka74\" Deams (G4)")
                        .type("Imbued")
                        .clan("Visionary")
                        .capacity(6)
                        .group(4)
                        .disciplines("jud mar viz")
                        .actionModifier(earlShakaNonEnterCombatStealth())
                        .trigger(earlShakaUnlockConvictionBurnTrigger()));

        add(cards, CardBuilder.create("200398")
                        .name("Ebanezer Roush (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pro ANI OBF POT")
                        .gameAction(ebanezerRush()));

        add(cards, CardBuilder.create("200399")
                        .name("Echo (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom CEL OBF POT")
                        .attributeEffect(strengthVsRedList("Echo")));

        add(cards, CardBuilder.create("200400")
                        .name("Eddie Gaines (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dem pot")
                        .attributeEffect(Attributes.SKIP_UNLOCK_AFTER_HUNT, 1));

        add(cards, CardBuilder.create("200401")
                        .name("Edith Blount (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pot vic")
                        .combatEffect(edithBlountCombatGrants()));

        add(cards, CardBuilder.create("201796")
                        .name("Eduardo, o Or\u00e1culo Mascarado (G7)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("AUS DOM FOR OBF")
                        .providedGameAction(GameActionDefinitionBuilder.create("201796:polling_votes")
                                .name("Eduardo: Discard Random Card for +2 Votes")
                                .use()
                                .allowOutOfTurn()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().currentGameAction().isPresent()
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                        return false;
                                    }
                                    ReferendumView ref = game.view().currentReferendum()
                                            .filter(r -> r.state() == ReferendumState.POLLING)
                                            .filter(r -> !r.optionalBoolean(Attributes.AUTO_PASSED, false))
                                            .orElse(null);
                                    if (ref == null
                                            || !Optional.of(subject.id()).equals(ref.impulsePlayerId())
                                            || ref.hasUsedPollingAbility(provider.id(), "201796:polling_votes")) {
                                        return false;
                                    }
                                    return !game.view().player(subject.id()).hand().isEmpty();
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(eduardo -> {
                                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                                    if (playerId == null || ref == null) {
                                        return;
                                    }
                                    PlayerView ctrl = game.view().player(playerId);
                                    List<CardView> hand = ctrl.hand();
                                    if (hand.isEmpty()) {
                                        return;
                                    }
                                    CardView chosen = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                                    StandardGameActions.discardCardFromHandWithoutDraw(game, playerId, chosen.id());
                                    ctrl.enqueueDrawContext(net.vekn.vtes.effects.DrawContext.discardReplacement(
                                            chosen.id(), chosen.optionalString(Attributes.CARD_ID).orElse(null)));
                                    net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, playerId);
                                    ref.addMinionBonusVotes(eduardo.id(), 2);
                                    ref.markPollingAbilityUsed(eduardo.id(), "201796:polling_votes");
                                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                                }))));

        add(cards, CardBuilder.create("200402")
                        .name("Edward Neally (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pre DOM FOR")
                        .providedGameAction(edwardNeallyMasterHandSize())
                        .gameAction(edwardNeallyLookPreyHand()));

        add(cards, CardBuilder.create("200403")
                        .name("Edward Vignes (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for DOM PRE")
                        .providedGameAction(edwardVignesBurnDomToFailAction()));

        add(cards, CardBuilder.create("200404")
                        .name("Effie Lowery (G4)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf ANI SPI")
                        .sterile());

        add(cards, CardBuilder.create("201730")
                        .name("Egidia Arr\u00fa (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pro DOM OBL POT")
                        .strength(2)
                        .trigger(egidiaCombatLeaveReadyPoolBurnTrigger()));

        add(cards, CardBuilder.create("200405")
                        .name("Egothha (G2)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf AUS FOR NEC")
                        .trigger(egothhaPreyLibraryBurnTrigger()));

        add(cards, CardBuilder.create("200406")
                        .name("Ehrich Weiss (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom tha"));

        add(cards, CardBuilder.create("201749")
                        .name("El Monse\u00f1or (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom OBL")
                        .path("Death and the Soul"));

        add(cards, CardBuilder.create("201585")
                        .name("Elen Kamjian (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("CEL POT")
                        .actionModifier(elenKamjianStuckProhibition())
                        .attributeEffect(intDeltaEffect(Attributes.BLEED_AMOUNT, 1, "Elen Kamjian",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .filter(a -> host.id().equals(a.actingMinionId())
                                                        && "201585:mandatory_bleed".equals(a.definition().id()))
                                                .isPresent()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201585:mandatory_bleed")
                                .name("Elen Kamjian: Mandatory Bleed (+1 Bleed)")
                                .action(ActionDefinition.builder("201585:mandatory_bleed")
                                        .bleed()
                                        .directed(true)
                                        .resolveAction(StandardGameActions::resolveBleedAction))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        inPhase(Phase.MINION),
                                        (game, subject) -> StandardGameActions.isElenMandatoryBleedCondition(game, subject)
                                                && !subject.isUsedThisTurn("bleed_action")))
                                .mandatory((game, subject) -> StandardGameActions.isElenMandatoryBleedCondition(game, subject)
                                        && !subject.isUsedThisTurn("bleed_action"))
                                .evaluate((game, av) -> av.subject()
                                        .ifPresent(s -> s.markUsedThisTurn("201585:mandatory_bleed")))));

        add(cards, CardBuilder.create("200407")
                        .name("Elena Gutierrez (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pre"));

        add(cards, CardBuilder.create("200408")
                        .name("Elena Mendoza Vasquez (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt AUS THA"));

        add(cards, CardBuilder.create("201797")
                        .name("Elie Sansaricq (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("dom tha OBF PRE PRO")
                        .trigger(elieCombatDamageTrigger()));

        add(cards, CardBuilder.create("200409")
                        .name("Elihu (G4)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dai for POT PRE")
                        .infernal()
                        .combatModifier(CryptCardHelpers.meleeWeaponDamageBonus(2))
                        .combatModifier(meleeWeaponUndodgeable()));

        add(cards, CardBuilder.create("200410")
                        .name("Elimelech the Twice-Damned (G5)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(11)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pro AUS DEM DOM FOR OBF")
                        .blackHand()
                        .seraph()
                        .bleed(2)
                        .strength(2)
                        .combatModifier(firstStrikeAlways()));

        add(cards, CardBuilder.create("200411")
                        .name("Eliott Sinclair, Virtuoso Thespian (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus cel PRE")
                        .strength(2));

        add(cards, CardBuilder.create("200412")
                        .name("Elisabetta Romano (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom pro qui tha")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Ministry", 1)));

        add(cards, CardBuilder.create("201586")
                        .name("Elisha Tucker (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Pittsburgh")
                        .disciplines("cel obf pro PRE"));

        add(cards, CardBuilder.create("200413")
                        .name("Elizabeth Conde (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pre CEL FOR"));

        add(cards, CardBuilder.create("200414")
                        .name("Elizabeth Dimitros (G3)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf SER")
                        .actionModifier(cannotBeBlockedByCardIds("200594", "201591")));

        add(cards, CardBuilder.create("200415")
                        .name("Elizabeth Westcott (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani cel vic AUS"));

        add(cards, CardBuilder.create("200416")
                        .name("Ellen Fence, the Tracker (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus CEL OBF PRO")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200416", "Ellen Fence: Enter Combat with Locked Predator/Prey Minion", 0, 0,
                                (actor, target) -> isMinion().test(actor.game(), target)
                                        && isLocked().test(actor.game(), target)
                                        && CryptCardHelpers.isControlledByPredatorOrPrey(actor, target))));

        add(cards, CardBuilder.create("200417")
                        .name("Ellison Humboldt (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pro ANI OBF POT PRE")
                        .actionModifier(cannotBeBlockedByUncontestedTitle(Title.PRINCE))
                        .providedGameAction(ellisonForcePrinceVotes()));

        add(cards, CardBuilder.create("200418")
                        .name("Ember Wright (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom"));

        add(cards, CardBuilder.create("200419")
                        .name("Emerson Bridges (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Washington, D.C.")
                        .disciplines("pot DOM FOR PRE"));

        add(cards, CardBuilder.create("200420")
                        .name("Emerson Wilkershire III (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200421")
                        .name("Emily Carson (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for pre DOM")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("200421:unlock")
                                .name("Emily Carson: Burn Edge to Unlock")
                                .type(GameActionType.USE)
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReady(),
                                        isLocked(),
                                        inPhase(Phase.DISCARD),
                                        inWindow(GameWindow.DISCARD_PHASE),
                                        (game, subject) -> game.view().currentGameAction().isEmpty()
                                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                                && subject.optionalId(Attributes.CONTROLLER)
                                                        .filter(ctrlId -> ctrlId.equals(game.view().activePlayerId()))
                                                        .filter(ctrlId -> game.view().edgeHolderId().map(ctrlId::equals).orElse(false))
                                                        .isPresent()))
                                .evaluate((game, av) -> {
                                    game.view().clearEdge();
                                    av.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                                })));

        add(cards, CardBuilder.create("200422")
                        .name("Enam (G3)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cordoba")
                        .disciplines("cel obf pre QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("200423")
                        .name("Enid Blount (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pre vic")
                        .providedGameAction(enidBlountEdithStealth()));

        add(cards, CardBuilder.create("200424")
                        .name("Enkidu, The Noah (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for ANI CEL OBF POT PRO")
                        .redList()
                        .strength(3)
                        .gameAction(enkiduEnterCombatAction())
                        .actionModifier(enkiduCannotEquipOrUseEquipment())
                        .combatModifier(enkiduCannotUseWeaponOrStealEquipment())
                        .trigger(enkiduTrackEmployRetainerTrigger())
                        .trigger(enkiduEndOfTurnUnlockTrigger()));
    }

    /**
     * Registers part 2 of CryptCardsEtoF (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200425")
                        .name("Enzo Giovanni, Pentex Board of Directors (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pot tha DOM NEC")
                        .actionModifier(enzoPoliticalNonHighTitleIntercept())
                        .allowsCrossTableBlock((game, action, minion) ->
                                action != null
                                        && action.actionKind() == ActionKind.POLITICAL
                                        && !minion.controllerId().equals(action.actingMinion().controllerId())
                                        && CardRequirements.isVampire().test(game, action.actingMinion())));

        add(cards, CardBuilder.create("200426")
                        .name("Enzo Giovanni, Pentex Board of Directors (G2 ADV)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pre tha DOM NEC POT")
                        .advanced()
                        .trigger(enzoAdvFailedReferendumPreyBurnTrigger())
                        .providedGameAction(enzoAdvBurnForAgainstVotes()));

        add(cards, CardBuilder.create("200427")
                        .name("Epikasta Rigatos (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("New York")
                        .disciplines("cel AUS DOM PRE")
                        .recyclePlayedActionToLibrary()
                        .providedGameAction(GameActionDefinitionBuilder.create("200427:recycle_action")
                                .name("Epikasta Rigatos: Move Action Card to Library")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.controllerId().equals(subject.id())
                                        && subject.id().equals(game.view().activePlayerId())
                                        && game.view().currentAction().isEmpty()
                                        && game.view().currentGameAction().isEmpty()
                                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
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

        add(cards, CardBuilder.create("200428")
                        .name("Erebus (G3)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dem AUS FOR NEC")
                        .costModifier(erebusWraithDiscount()));

        add(cards, CardBuilder.create("200429")
                        .name("Eric Kressida (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel AUS DOM PRO THA")
                        .providedGameAction(ericKressidaEdgeLeaveTorpor()));

        add(cards, CardBuilder.create("200430")
                        .name("Eric Milliner (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("200431")
                        .name("Erichtho (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS DOM THA")
                        .costModifier(erichthoMageDiscount()));

        add(cards, CardBuilder.create("200432")
                        .name("Erick \"Shophet125\" Franco (G4)")
                        .type("Imbued")
                        .clan("Judge")
                        .capacity(4)
                        .group(4)
                        .disciplines("inn jud")
                        .trigger(erickFrancoEnterCombatMonsterConvictionTrigger()));

        add(cards, CardBuilder.create("200433")
                        .name("Erinyi (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot vis")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .attributeEffect(CryptCardHelpers.strengthVsClan(-1, "Erinyi", "Gangrel antitribu")));

        add(cards, CardBuilder.create("200434")
                        .name("Erlik (G3)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS CEL FOR NEC THN")
                        .bleed(2)
                        .attributeEffect(Attributes.HAND_SIZE, 1)
                        .providedGameAction(erlikEnterPlayDistribute()));

        add(cards, CardBuilder.create("200435")
                        .name("Ermenegildo, The Rake (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot DOM OBT")
                        .blackHand());

        add(cards, CardBuilder.create("200436")
                        .name("Esau (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DEM DOM OBF PRE")
                        .bleed(2)
                        .providedGameAction(esauCoinFlipBleed()));

        add(cards, CardBuilder.create("200437")
                        .name("Esoara (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for pot DOM"));

        add(cards, CardBuilder.create("200438")
                        .name("Ethan Locke (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Toronto")
                        .disciplines("aus cel pot DOM THA")
                        .gameAction(ethanStealDisciplineAction()));

        add(cards, CardBuilder.create("200439")
                        .name("\u00c9tienne Fauberge (G3)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI CEL CHI FOR")
                        .actionModifier(directedTargetExtraBloodCheck(
                                "Actions directed at \u00c9tienne Fauberge cost 1 additional blood"))
                        .costModifier(etienneDirectedTargetCostModifier())
                        .combatModifier(aggravatedHandVsClans("Baali", "Ministry")));

        add(cards, CardBuilder.create("200440")
                        .name("Etrius (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("pro AUS DOM OBF THA")
                        .bleed(3)
                        .gameAction(etriusStealBloodTremereAction()));

        add(cards, CardBuilder.create("200441")
                        .name("Eugene (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("AUS CEL FOR PRE")
                        .gameAction(eugeneDodgeAction()));

        add(cards, CardBuilder.create("200442")
                        .name("Eugenio Estevez (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for AUS THA"));

        add(cards, CardBuilder.create("201750")
                        .name("Eulogio S\u00e1nchez de los Reyes (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS DOM OBL THA")
                        .path("Death and the Soul")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201750:reorder_library")
                                .name("Eulogio: Reorder Top 5 Library Cards and Unlock (1 Blood)")
                                .action(ActionDefinition.builder("201750:reorder_library")
                                        .baseStealth(1)
                                        .directed(false)
                                        .variableBloodCost((game, action) -> 1)
                                        .resolveAction((game, action) -> {
                                            View actor = action.actingMinion();
                                            if (actor != null) {
                                                actor.markUsedThisTurn("201750:reorder_library");
                                                actor.set(Attributes.LOCKED, false);
                                            }
                                            PlayerView actorPlayer = action.actingPlayer();
                                            if (actor != null
                                                    && !action.optionalBoolean("eulogioReorderDone", false)
                                                    && actorPlayer.library().size() >= 2) {
                                                StandardGameActions.openFollowUpPrompt(
                                                        game,
                                                        StandardGameActions.EULOGIO_REORDER_LIBRARY,
                                                        actorPlayer.id(),
                                                        actor.id(),
                                                        action.id(),
                                                        Map.of());
                                            }
                                        }))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        inPhase(Phase.MINION),
                                        canPayBlood(1),
                                        (game, subject) -> subject != null
                                                && !subject.isContested()
                                                && !subject.isUsedThisTurn("201750:reorder_library")))));

        add(cards, CardBuilder.create("200443")
                        .name("Eurayle Gelasia Mylonas (G4)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pre AUS OBE")
                        .scarce()
                        .gameAction(eurayleUnlockMinionAction())
                        .actionModifier(eurayleUnlockOwnMinionStealth()));

        add(cards, CardBuilder.create("200444")
                        .name("Evan Klein (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dem pre OBF"));

        add(cards, CardBuilder.create("201627")
                        .name("Evan Klein (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pre OBF")
                        .actionModifier(evanKleinCoinFlip())
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "evanKleinCoinFlip", "Directed actions targeting Evan flip a coin; tails fails the action")));

        add(cards, CardBuilder.create("200445")
                        .name("Evan Rogers (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel qui")
                        .bloodCursed());

        add(cards, CardBuilder.create("200446")
                        .name("Evangeline (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pot pre"));

        add(cards, CardBuilder.create("200447")
                        .name("Evil Jensen (G4)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("mel nec pot FOR PRE")
                        .gameAction(evilJensenSearchCryptAction())
                        .actionModifier(evilJensenOlderBlockCost()));

        add(cards, CardBuilder.create("200448")
                        .name("Eze, The Demon Prince (G3)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(11)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("aus ANI NEC POT PRE THA")
                        .referendumModifier(CryptCardHelpers.flatVoteBonus(1))
                        .trigger(ezeNonHuntUnlockTrigger()));

        add(cards, CardBuilder.create("200449")
                        .name("Ezekiel, Lord of Montreal (G3)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pot PRE SER")
                        .blackHand());

        add(cards, CardBuilder.create("200450")
                        .name("Ezmerelda (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dom tha ANI CHI FOR PRE")
                        .bleed(2)
                        .providedGameAction(ezmereldaRemoveForPool()));

        add(cards, CardBuilder.create("200451")
                        .name("Ezra Hawthorne (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha"));

        add(cards, CardBuilder.create("200452")
                        .name("Fabrizia Contreraz (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Miami")
                        .disciplines("dem pot")
                        .referendumModifier(fabriziaNoCamarillaPreyPenalty()));

        add(cards, CardBuilder.create("200453")
                        .name("Fahd al-Zawba'a (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel for pre"));

        add(cards, CardBuilder.create("200454")
                        .name("Fairuza (G5)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pre CEL")
                        .gameAction(fairuzaBurnPreyMinionAction())
                        .actionModifier(fairuzaTargetHasReadyMinionPenalty()));

        add(cards, CardBuilder.create("200455")
                        .name("Fakir al Sidi (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("abo ANI FOR PRE PRO THA")
                        .bleed(2)
                        .strength(2)
                        .combatEffect(fakirAlSidiCombatEffect().build())
                        .gameAction(fakirAlSidiFailReferendum()));

        add(cards, CardBuilder.create("200456")
                        .name("Falhu Shibaba (G3)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ani CEL CHI FOR PRE")
                        .providedGameAction(falhuShibabaLockAction()));

        add(cards, CardBuilder.create("201587")
                        .name("Farah Sarroub (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Detroit")
                        .disciplines("aus obf CEL THA"));
    }

    /**
     * Registers part 3 of CryptCardsEtoF (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200457")
                        .name("Faruq (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for pot ANI PRO")
                        .combatEffect(CombatEffectDefinition.builder("200457:strength")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Faruq"))
                        .gameAction(GameActionDefinitionBuilder.create("200457:enter_combat")
                                .name("Faruq: Enter Combat with a Banu Haqim")
                                .action(ActionDefinition.builder("200457:enter_combat")
                                        .directed(true)
                                        .enterCombat()
                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                "200457:strength"))
                                        .resolveAction((game, action) -> {
                                            action.actingMinion().markUsedThisTurn("200457:enter_combat");
                                            StandardGameActions.resolveEnterCombatAction(game, action);
                                        }))
                                .assignable(isVampire())
                                .usable((game, subject) -> game != null
                                        && subject != null
                                        && !subject.isContested()
                                        && !subject.isUsedThisTurn("200457:enter_combat")
                                        && isReadyAndUnlocked().test(game, subject)
                                        && game.views().anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && isReady().test(game, v)
                                                && isVampire().test(game, v)
                                                && hasClan("Banu Haqim").test(game, v)
                                                && !subject.controllerId().equals(v.controllerId())))
                                .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                        allOf(isReady(), isVampire(), hasClan("Banu Haqim"))))));

        add(cards, CardBuilder.create("201588")
                        .name("Faruq Abd al-Qadir (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("cel obf POT PRE PRO")
                        .strength(2)
                        .combatModifier(faruqAbdAlQadirCorruptedCannotSce()));

        add(cards, CardBuilder.create("200458")
                        .name("Father Juan Carlos (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel pot tha PRE")
                        .gameAction(fatherJuanCarlosBleedStealth()));

        add(cards, CardBuilder.create("200459")
                        .name("Fatima al-Faqadi (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for CEL OBF QUI")
                        .bloodCursed()
                        .providedGameAction(fatimaBeforeRangeEquipWeapon()));

        add(cards, CardBuilder.create("200460")
                        .name("Federico di Padua (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani AUS OBF POT")
                        .combatEffect(federicoFirstRoundManeuver()));

        add(cards, CardBuilder.create("200461")
                        .name("Felicia Mostrom (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre AUS CEL"));

        add(cards, CardBuilder.create("200462")
                        .name("Feo Ramos (G3)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus")
                        .providedGameAction(feoRamosOpponentLock()));

        add(cards, CardBuilder.create("200463")
                        .name("Fergus Alexander (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pro")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200463", "Fergus Alexander: Enter Combat with Locked Sabbat Vampire", 0, 0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && isLocked().test(actor.game(), target)
                                        && target.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.SABBAT)));

        add(cards, CardBuilder.create("200464")
                        .name("Ferox, The Rock Lord (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani FOR POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .actionModifier(CryptCardHelpers.cannotPerformActionDefinition(
                                StandardGameActions.DIABLERIE, "This vampire cannot commit diablerie"))
                        .actionModifier(CryptCardHelpers.youngerBlockersAttemptBloodCost(1))
                        .gameAction(feroxEnterCombatNosferatuAction()));

        add(cards, CardBuilder.create("200465")
                        .name("Ferox, The Rock Lord (G2 ADV)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani FOR POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .advanced()
                        .actionModifier(CryptCardHelpers.cannotPerformActionDefinition(
                                StandardGameActions.DIABLERIE, "This vampire cannot commit diablerie"))
                        .actionModifier(CryptCardHelpers.interceptOnDirected(1, true))
                        .combatModifier(forbidOpposingCombatantDisciplines(
                                Disciplines.NECROMANCY, Disciplines.BLOOD_SORCERY)));

        add(cards, CardBuilder.create("200466")
                        .name("Fida'i (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel qui")
                        .bloodCursed()
                        .nonUnique()
                        .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                        .providedGameAction(fidaiUnlockByElderBanuHaqim()));

        add(cards, CardBuilder.create("200467")
                        .name("Fidus, The Shrunken Beast (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for tha vis")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere")
                        .strength(0)
                        .actionModifier(CryptCardHelpers.stealthOnUndirected(1)));

        add(cards, CardBuilder.create("201616")
                        .name("Fiorenza Savona (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus for DOM PRE"));

        add(cards, CardBuilder.create("200468")
                        .name("Fish (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pre ANI POT"));

        add(cards, CardBuilder.create("200469")
                        .name("Flavia, Avenging Angel (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("CEL OBF QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("201547")
                        .name("Fl\u00e1vio Gon\u00e7alves (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("S\u00e3o Paulo")
                        .disciplines("aus for CEL PRE")
                        .gameAction(GameActionDefinitionBuilder.create("201547:dodge")
                                .name("Fl\u00e1vio Gon\u00e7alves: Strike: Dodge (once each combat)")
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.builder("201547:dodge_strike", StrikeKind.DODGE)
                                                .allowedRanges(Set.of(CombatRange.CLOSE, CombatRange.LONG))
                                                .build())
                                        .onAttach((game, combat, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.FLAVIO_DODGE_COMBAT_ID, combat.id()))))
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> subject != null
                                        && !subject.isContested()
                                        && game.view().currentCombat()
                                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                        && !c.id().equals(subject.optionalId(Attributes.FLAVIO_DODGE_COMBAT_ID)
                                                                .orElse(null)))
                                                .isPresent())));

        add(cards, CardBuilder.create("200470")
                        .name("Fleurdumal (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Miami")
                        .disciplines("cel tha AUS DEM PRE")
                        .providedGameAction(fleurdumalOpenHand()));

        add(cards, CardBuilder.create("200471")
                        .name("Florentina Lengauer (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus OBF"));

        add(cards, CardBuilder.create("200472")
                        .name("Fode Kourouma (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani aus pre POT"));

        add(cards, CardBuilder.create("201751")
                        .name("Fotini Katsikaris (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for pot AUS DOM OBF")
                        .path("Cathari"));

        add(cards, CardBuilder.create("200473")
                        .name("Foureyes (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pot"));

        add(cards, CardBuilder.create("200474")
                        .name("Francesca Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec pot"));

        add(cards, CardBuilder.create("200475")
                        .name("Francis Milliner (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre vic NEC POT")
                        .attributeEffect(CryptCardHelpers.strengthVsClan(
                                1, "Francis Milliner", "Toreador", "Toreador antitribu")));

        add(cards, CardBuilder.create("200476")
                        .name("Francisco Domingo de Polonia (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("New York")
                        .disciplines("pro DOM OBT POT PRE")
                        .gameAction(CryptCardHelpers.burnBloodForBleed(
                                "200476", "Francisco Domingo de Polonia", 1, 1, UsageLimit.ONCE_PER_TURN)));

        add(cards, CardBuilder.create("200477")
                        .name("Franciscus (G2)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus")
                        .trigger(franciscusCombatDamageTrigger()));

        add(cards, CardBuilder.create("200479")
                        .name("Fran\u00e7ois \"Warden\" Loehr (G4)")
                        .type("Imbued")
                        .clan("Judge")
                        .capacity(3)
                        .group(4)
                        .disciplines("def jud")
                        .costModifier(francoisWardenTargetCostModifier()));

        add(cards, CardBuilder.create("200478")
                        .name("Fran\u00e7ois Villon (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Paris")
                        .disciplines("chi obf pot AUS CEL PRE")
                        .bleed(2)
                        .gameAction(francoisStealBloodYoungerAction()));

        add(cards, CardBuilder.create("201696")
                        .name("Fran\u00e7ois Villon (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Paris")
                        .disciplines("ani obf pot AUS CEL PRE")
                        .bleed(2)
                        .providedGameAction(francoisVillonG6UnlockLockYounger()));

        add(cards, CardBuilder.create("200480")
                        .name("Frank Litzpar (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for pot OBF"));

        add(cards, CardBuilder.create("200481")
                        .name("Frank Weisshadel (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pot tha"));

        add(cards, CardBuilder.create("201752")
                        .name("Frau Sch\u00e4del (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom for OBL THA")
                        .path("Death and the Soul")
                        .actionModifier(CryptCardHelpers.stealthOnRecruitOrEmploy(1, false)));

        add(cards, CardBuilder.create("200482")
                        .name("Freddy Gage (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot")
                        .actionModifier(defensiveTitledBleedAura(1)));

        add(cards, CardBuilder.create("200483")
                        .name("Frederick the Weak (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200484")
                        .name("Fr\u00e8re Marc (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for PRO THA"));

        add(cards, CardBuilder.create("200485")
                        .name("Frondator (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dom tha AUS")
                        .rescueOtherCostDelta(-1));
    }

    /**
     * Registers part 4 of CryptCardsEtoF (1 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200486")
                        .name("Fustuk (G5)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pot FOR VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere antitribu")
                        .providedGameAction(fustukLockToUnlockTremereAntitribu()));
    }

@FunctionalInterface
    private interface TargetPredicate {
        boolean test(Game game, View actor, View target);
    }

/** Serialized vampire attribute storing the last hand summary Edward Neally inspected. */
    public static final String EDWARD_NEALLY_REVEALED_HAND = "edwardNeallyRevealedHand";

private static final String ELLISON_USED_REF = "usedRef:200417";

/** Serialized vampire attribute counting blood already distributed by {@code Erlik} ({@code 200434}). */
    private static final String ERLIK_DISTRIBUTED_TOTAL = "erlikDistributedTotal";

/** Optional deterministic test override ({@code "HEADS"} / {@code "TAILS"}) for {@code Esau} ({@code 200436}). */
    public static final String ESAU_FORCED_FLIP = "esauForcedFlip";

private static final String ESAU_USED_ACTION = "esauBleedAction";

/** Action definition ID for Eurayle Gelasia Mylonas's ({@code 200443}) unlock-minion action. */
    public static final String EURAYLE_UNLOCK_ACTION = "200443:unlock_minion";

/** Serialized vampire attribute marking that Eze used his once-per-turn non-hunt unlock this turn. */
    private static final String EZE_UNLOCK_USED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("ezeUnlockUsedThisTurn");

/** Minion attribute recording the combat UUID in which {@code Fatima al-Faqadi} ({@code 200459}) already equipped a weapon. */
    private static final String FATIMA_EQUIP_COMBAT_ID = "fatimaEquipCombatId";

private static final String FLEURDUMAL_USED_COMBAT = "fleurdumalUsedCombat";

/** Combat integer attribute accumulating unprevented damage inflicted on {@code Franciscus} ({@code 200477}) during the current combat. */
    private static final String FRANCISCUS_COMBAT_DAMAGE = "franciscusCombatDamage";

private static CombatModifier aggravatedHandVsClans(String... clans) {
        return new CombatModifier() {
            @Override
            public boolean isHandStrikeAggravated(Game game, CombatView combat, View source, View striker) {
                if (!source.id().equals(striker.id())) {
                    return false;
                }
                UUID oppId = combat.opposingMinionId(striker.id());
                if (oppId == null || !game.hasView(oppId)) {
                    return false;
                }
                return CardRequirements.hasAnyClan(clans).test(game, game.getView(oppId));
            }
        };
    }

private static CostModifier allyOrRetainerDiscount(String vampireCardId, String subtypeName) {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (source == null || context == null || context.card() == null || context.payingMinion() == null) {
                    return CostDelta.ZERO;
                }
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || !source.id().equals(context.payingMinion().id())
                        || !vampireCardId.equals(source.optionalString(Attributes.CARD_ID).orElse(null))
                        || context.card().isCrypt()
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())
                        || context.actionType() != GameActionType.ACTION) {
                    return CostDelta.ZERO;
                }
                Card card = context.card();
                String type = card.get(Card.TYPE);
                boolean isAllyOrRetainer = card.isAlly()
                        || (type != null && type.toLowerCase(java.util.Locale.ROOT).contains("retainer"));
                if (!isAllyOrRetainer || !card.hasSubtype(subtypeName)) {
                    return CostDelta.ZERO;
                }
                if (context.basePoolCost() + context.variablePoolCost() > 0) {
                    return CostDelta.pool(-1);
                }
                if (context.baseBloodCost() + context.variableBloodCost() > 0) {
                    return CostDelta.blood(-1);
                }
                return CostDelta.ZERO;
            }
        };
    }

private static ActionModifier cannotBeBlockedByCardIds(String... forbiddenCardIds) {
        Set<String> forbidden = Set.of(forbiddenCardIds);
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && candidateBlocker.optionalString(Attributes.CARD_ID)
                                .map(forbidden::contains)
                                .orElse(false);
            }
        };
    }

private static ActionModifier cannotBeBlockedByUncontestedTitle(Title title) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, candidateBlocker)
                        && !candidateBlocker.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && candidateBlocker.enumValue(Attributes.TITLE, Title.class, null).value() == title;
            }
        };
    }

private static ActionModifier defensiveTitledBleedAura(int delta) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !source.isContested()
                        && targetPlayer != null
                        && targetPlayer.id().equals(source.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, actingMinion)
                        && CardRequirements.hasAnyActualTitle().test(game, actingMinion)
                        ? delta
                        : 0;
            }
        };
    }

private static ActionModifier directedTargetExtraBloodCheck(String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || !action.isDirected()
                        || action.targetMinion().filter(t -> t.id().equals(source.id())).isEmpty()) {
                    return Optional.empty();
                }
                if (CardRequirements.isVampire().test(game, actingMinion)) {
                    return actingMinion.optionalInteger(Attributes.BLOOD, 0) < 1
                            ? Optional.of(message)
                            : Optional.empty();
                }
                if (CardRequirements.paysBloodWithLife(actingMinion)
                        && actingMinion.optionalBoolean(Attributes.PLAY_AS_VAMPIRE_DISCIPLINES, false)) {
                    return actingMinion.optionalInteger(Attributes.LIFE, 0) < 1
                            ? Optional.of(message)
                            : Optional.empty();
                }
                return Optional.of(message);
            }
        };
    }

private static CostModifier etienneDirectedTargetCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.game() == null || ctx.payingMinion() == null) {
                    return CostDelta.ZERO;
                }
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || ctx.actionType() != GameActionType.ACTION) {
                    return CostDelta.ZERO;
                }
                ActionView action = ctx.game().view().currentAction().orElse(null);
                if (action == null
                        || !action.isDirected()
                        || !ctx.payingMinion().id().equals(action.actingMinionId())) {
                    return CostDelta.ZERO;
                }
                return action.targetMinion().filter(t -> t.id().equals(source.id())).isPresent()
                        ? CostDelta.blood(1)
                        : CostDelta.ZERO;
            }
        };
    }

private static ActionModifier elenKamjianStuckProhibition() {
        return new ActionModifier() {
            @Override
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String requestedActionDefId) {
                if (!source.id().equals(actingMinion.id()) || source.isContested() || requestedActionDefId == null) {
                    return Optional.empty();
                }
                boolean isActionType = game.gameActionDefinitions().findById(requestedActionDefId)
                        .map(d -> d.type() == GameActionType.ACTION)
                        .orElse(false);
                if (isActionType
                        && StandardGameActions.isElenMandatoryBleedCondition(game, actingMinion)
                        && actingMinion.isUsedThisTurn("bleed_action")) {
                    return Optional.of("Elen Kamjian must bleed but has already performed a bleed action this turn");
                }
                return Optional.empty();
            }
        };
    }

/**
     * Builds the enter-combat action of {@code Ebanezer Roush} ({@code 200398}): +2 stealth Ⓓ
     * enter combat with a vampire of capacity below 4 controlled by predator or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ebanezerRush() {
        return CryptCardHelpers.enterCombatAction(
                "200398", "Ebanezer Roush: Enter Combat with Young Vampire (+2 Stealth)", 2, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && cand.integerValue(Attributes.CAPACITY, 0).value() < 4
                        && CryptCardHelpers.isControlledByPredatorOrPrey(actor, cand));
    }

/**
     * Builds the combat effect of {@code Edith Blount} ({@code 200401}): if {@code Enid Blount}
     * ({@code 200423}) is in your ready region, Edith gets 1 optional maneuver and 1 optional press
     * each combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder edithBlountCombatGrants() {
        CombatCondition enidReady = (game, combat, minion, source) -> minion != null
                && !minion.isContested()
                && game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && minion.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && "200423".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        return CombatEffectDefinition.builder("200401:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("200401:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen(enidReady)
                        .build())
                .pressGrant(PressGrant.builder("200401:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen(enidReady)
                        .build());
    }

/**
     * Builds the prey-hand inspection action of {@code Edward Neally} ({@code 200402}): +1 stealth
     * directed action costing 1 blood to look at your prey's hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder edwardNeallyLookPreyHand() {
        String actionId = "200402:look_prey_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Edward Neally: Look at Prey's Hand (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .variableBloodCost((game, action) -> 1)
                        .resolveAction((game, action) -> {
                            View edward = action.actingMinion();
                            edward.markUsedThisTurn(actionId);
                            PlayerView ctrl = game.view().player(edward.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            String summary = prey == null || prey.hand().isEmpty()
                                    ? "(empty hand)"
                                    : String.join(", ", prey.hand().stream()
                                            .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                                            .toList());
                            edward.set(EDWARD_NEALLY_REVEALED_HAND, summary);
                            game.view().recordActionStatusLog(
                                    edward.controllerId(),
                                    edward.id(),
                                    "edward_neally_prey_hand",
                                    "Edward Neally: looked at prey's hand",
                                    summary);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose your prey")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(s -> av.game().view().player(s.controllerId()))
                                .map(PlayerView::prey)
                                .filter(p -> p != null && !p.isOusted())
                                .map(p -> List.of(p.id()))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && game.view().player(subject.controllerId()).prey() != null
                                && !game.view().player(subject.controllerId()).prey().isOusted()));
    }

/**
     * Builds the master-phase hand-size increase ability of {@code Edward Neally} ({@code 200402}):
     * spend 1 master phase action to increase your hand size by 1 for the remainder of the turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder edwardNeallyMasterHandSize() {
        return GameActionDefinitionBuilder.create("200402:master_hand_size")
                .name("Edward Neally: Use Master Phase Action for +1 Hand Size Until End of Turn")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject instanceof PlayerView pv
                        && pv.id().equals(provider.controllerId())
                        && pv.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.MASTER
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && pv.masterActions() >= 1)
                .evaluate((game, av) -> av.subject().ifPresent(s -> {
                    if (s instanceof PlayerView pv && pv.masterActions() >= 1) {
                        pv.set(Attributes.MASTER_ACTIONS, pv.masterActions() - 1);
                        pv.set(Attributes.TEMP_HAND_SIZE_EOT, pv.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0) + 1);
                    }
                }));
    }

/**
     * Builds the action-cancelling ability of {@code Edward Vignes} ({@code 200403}): burn a card
     * requiring Dominate {@code [dom]} from your hand to cause an action directed at Edward to fail
     * (not usable during an active block attempt or once blocked).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder edwardVignesBurnDomToFailAction() {
        return GameActionDefinitionBuilder.create("200403:burn_dom_fail_action")
                .name("Edward Vignes: Burn [dom] Card from Hand to Cause Directed Action at Edward to Fail")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider().map(edward -> findDomHandCards(av.game(), edward.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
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
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !action.isDirected()
                            || !(action.state() == ActionState.MODIFY_ACTION
                                    || action.state() == ActionState.SELECT_BLOCKERS
                                    || action.state() == ActionState.BLOCKS_DECLINED)
                            || action.blockingMinionId().isPresent()
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                            || !action.targetMinion().map(t -> provider.id().equals(t.id())).orElse(false)) {
                        return false;
                    }
                    return !findDomHandCards(game, provider.controllerId()).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(edward -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (cardId == null || action == null || !game.hasView(cardId)) {
                        return;
                    }
                    View domCard = game.getView(cardId);
                    PlayerView ctrl = game.view().player(edward.controllerId());
                    if (ctrl != null && domCard instanceof CardView cv) {
                        ctrl.discardCard(cv);
                    } else {
                        domCard.moveTo(Region.ASH_HEAP);
                        if (ctrl != null) {
                            ctrl.reconcile();
                        }
                    }
                    action.failFromEffect();
                }));
    }

private static TriggerDefinitionBuilder elieCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("201797:combat_damage_corruption")
                .name("Elie Sansaricq: +1 Corruption Counter Once Per Combat on Damage")
                .onCombatDamageInflicted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(elie -> {
                            CombatView combat = CryptCardHelpers.resolveCombat(game, context);
                            UUID targetId = context.subjectId();
                            if (combat == null || targetId == null || !game.hasView(targetId)
                                    || !context.inflictorId().filter(elie.id()::equals).isPresent()) {
                                return;
                            }
                            if (!combat.id().toString().equals(
                                    elie.optionalString(Attributes.ELIE_CORRUPTION_COMBAT_ID).orElse(null))) {
                                elie.set(Attributes.ELIE_CORRUPTION_COMBAT_ID, combat.id().toString());
                                StandardGameActions.addCorruptionCounter(
                                        game.getView(targetId), elie.controllerId(), 1);
                            }
                        }));
    }

/**
     * Builds the referendum vote-forcing ability of {@code Ellison Humboldt} ({@code 200417}):
     * once per non-auto-passing referendum (even while locked or in torpor), burn 1 blood to force
     * a ready prince to cast votes and ballots as Ellison's controller chooses.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ellisonForcePrinceVotes() {
        return GameActionDefinitionBuilder.create("200417:force_prince_votes")
                .name("Ellison Humboldt: Burn 1 Blood to Force a Ready Prince's Votes and Ballots")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyPrinces(av.game()))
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
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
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
                            && !ref.hasUsedPollingAbility(provider.id(), "200417:force_prince_votes")
                            && !findReadyPrinces(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(ellison -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .ifPresent(princeId -> {
                                if (ellison.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                    return;
                                }
                                VoteSide side = av.optionalString(Attributes.VOTE_SIDE)
                                        .map(VoteSide::valueOf)
                                        .orElse(VoteSide.FOR);
                                StandardGameActions.payBlood(ellison, 1);
                                ellison.set(ELLISON_USED_REF, ref.id().toString());
                                ref.markPollingAbilityUsed(ellison.id(), "200417:force_prince_votes");
                                ref.forceMinionVotesAndBallots(princeId, side);
                                ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                            });
                }));
    }

/**
     * Builds the sibling-stealth ability of {@code Enid Blount} ({@code 200423}): if
     * {@code Edith Blount} ({@code 200401}) is in your ready region, Edith may burn 1 blood to
     * give Enid {@code +1} stealth for the current action (repeatable per LSJ 20040617).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder enidBlountEdithStealth() {
        return GameActionDefinitionBuilder.create("200423:edith_burn_stealth")
                .name("Enid Blount: Burn 1 Blood on Edith Blount for +1 Stealth")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && canGainStealth().test(game, provider)
                        && game.view().currentAction()
                                .filter(a -> provider.id().equals(a.actingMinionId()))
                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                .filter(a -> a.blockingMinionId().isPresent())
                                .filter(a -> Optional.of(subject.id()).equals(a.impulsePlayerId()))
                                .filter(a -> a.intercept() >= a.stealth())
                                .isPresent()
                        && findReadyEdithWithBlood(game, provider.controllerId()) != null)
                .evaluate((game, av) -> av.provider().ifPresent(enid -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    View edith = findReadyEdithWithBlood(game, enid.controllerId());
                    if (edith != null) {
                        StandardGameActions.payBlood(edith, 1);
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                }));
    }

/**
     * Builds the polling-step vote ability of {@code Enzo Giovanni (ADV)} ({@code 200426}): during
     * the polling step of any political action, burn 1 blood to gain {@code +4} votes against the
     * referendum.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder enzoAdvBurnForAgainstVotes() {
        String actionId = "200426:burn_for_against_votes";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Enzo Giovanni (ADV): Burn 1 Blood for +4 Votes Against")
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
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && ref.actionId().isPresent()
                            && !ref.isBloodHunt()
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && Optional.of(subject.id()).equals(ref.impulsePlayerId())
                            && !ref.hasUsedPollingAbility(provider.id(), actionId);
                })
                .evaluate((game, av) -> av.provider().ifPresent(enzo -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    if (enzo.optionalInteger(Attributes.BLOOD, 0) >= 1
                            && !ref.hasUsedPollingAbility(enzo.id(), actionId)) {
                        StandardGameActions.payBlood(enzo, 1);
                        ref.markPollingAbilityUsed(enzo.id(), actionId);
                        ref.addInitialVotesAgainst(4);
                        ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                }));
    }

private static TriggerDefinitionBuilder enzoAdvFailedReferendumPreyBurnTrigger() {
        return TriggerDefinitionBuilder.create("200426:merged_failed_ref_prey_burn")
                .name("Enzo Giovanni (ADV) [MERGED]: Prey Burns 1 Pool When Referendum Fails")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && v.optionalBoolean(Attributes.MERGED, false))
                        .ifPresent(enzo -> {
                            if (context.referendumOutcome().orElse(null) != ReferendumOutcome.FAILED) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(enzo.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            if (prey != null && !prey.isOusted() && !prey.id().equals(ctrl.id())) {
                                StandardGameActions.payPool(game, prey, 1);
                            }
                        }));
    }

private static ActionModifier enzoPoliticalNonHighTitleIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id())
                        || action.actionKind() != ActionKind.POLITICAL) {
                    return 0;
                }
                Title actorTitle = (actor != null && !actor.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                        ? actor.enumValue(Attributes.TITLE, Title.class, null).value()
                        : null;
                boolean excludedTitle = actorTitle == Title.PRINCE
                        || actorTitle == Title.JUSTICAR
                        || actorTitle == Title.INNER_CIRCLE;
                return excludedTitle ? 0 : 1;
            }
        };
    }

/**
     * Builds the Wraith cost discount of {@code Erebus} ({@code 200428}): Wraith allies and
     * retainers cost Erebus 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier erebusWraithDiscount() {
        return allyOrRetainerDiscount("200428", "Wraith");
    }

/**
     * Builds the Mage cost discount of {@code Erichtho} ({@code 200431}): actions to recruit or
     * employ Mage allies and retainers cost Erichtho 1 less pool or blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier erichthoMageDiscount() {
        return allyOrRetainerDiscount("200431", "Mage");
    }

/**
     * Builds the enter-play blood distribution ability of {@code Erlik} ({@code 200434}): as Erlik
     * enters play, distribute up to 5 blood from him to any of your uncontrolled Harbingers of
     * Skulls.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder erlikEnterPlayDistribute() {
        return GameActionDefinitionBuilder.create("200434:enter_play_distribute")
                .name("Erlik: Distribute Up to 5 Blood to Uncontrolled Harbingers of Skulls")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider()
                                .map(e -> findUncontrolledHarbingers(av.game(), e.controllerId()))
                                .orElse(List.of()))
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(av -> av.provider()
                                .map(e -> Math.min(
                                        5 - e.optionalInteger(ERLIK_DISTRIBUTED_TOTAL, 0),
                                        e.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || provider.optionalBoolean(Attributes.ERLIK_ENTER_PLAY_PENDING, false))
                        && provider.optionalBoolean(Attributes.ERLIK_ENTER_PLAY_PENDING, false)
                        && provider.optionalInteger(ERLIK_DISTRIBUTED_TOTAL, 0) < 5
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && !findUncontrolledHarbingers(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(erlik -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            int remaining = 5 - erlik.optionalInteger(ERLIK_DISTRIBUTED_TOTAL, 0);
                            int requested = av.optionalString(Attributes.AMOUNT).map(Integer::parseInt).orElse(1);
                            int moved = Math.min(Math.min(remaining, Math.max(0, requested)),
                                    erlik.optionalInteger(Attributes.BLOOD, 0));
                            if (moved > 0) {
                                StandardGameActions.payBlood(erlik, moved);
                                target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + moved);
                                int newTotal = erlik.optionalInteger(ERLIK_DISTRIBUTED_TOTAL, 0) + moved;
                                erlik.set(ERLIK_DISTRIBUTED_TOTAL, newTotal);
                                if (newTotal >= 5 || erlik.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                                    erlik.set(Attributes.ERLIK_ENTER_PLAY_PENDING, (String) null);
                                }
                            }
                        })));
    }

/**
     * Builds the coin-flip bleed boost of {@code Esau} ({@code 200436}): when Esau declares a bleed
     * action, burn 1 blood to flip a coin; on heads, Esau gets {@code +1} bleed for that action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder esauCoinFlipBleed() {
        return GameActionDefinitionBuilder.create("200436:coin_flip_bleed")
                .name("Esau: Burn 1 Blood and Flip a Coin (Heads -> +1 Bleed)")
                .use()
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
                    return action != null
                            && action.actionKind() == ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            && Optional.of(subject.id()).equals(action.impulsePlayerId())
                            && !action.id().toString().equals(provider.optionalString(ESAU_USED_ACTION).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(esau -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (esau.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(esau, 1);
                    esau.set(ESAU_USED_ACTION, action.id().toString());
                    String forced = esau.optionalString(ESAU_FORCED_FLIP).orElse(null);
                    boolean heads = forced != null
                            ? "HEADS".equalsIgnoreCase(forced)
                            : ThreadLocalRandom.current().nextBoolean();
                    if (heads) {
                        action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                    }
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

/**
     * Builds the directed Discipline-master stealing action of {@code Ethan Locke} ({@code 200438}):
     * steal a Discipline master card from another vampire (moving it to Ethan) if Ethan does not
     * already possess the superior level of that Discipline.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ethanStealDisciplineAction() {
        String actionId = "200438:steal_discipline_card";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ethan Locke: Steal a Discipline Master Card")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View ethan = action.actingMinion();
                            ethan.markUsedThisTurn(actionId);
                            UUID cardId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (cardId == null || !game.hasView(cardId)) {
                                return;
                            }
                            View discCard = game.getView(cardId);
                            if (!isEligibleDisciplineTargetForEthan(game, ethan, discCard)) {
                                return;
                            }
                            discCard.attachedToId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(oldHost -> oldHost.detachView(discCard));
                            discCard.set(Attributes.CONTROLLER, ethan.controllerId());
                            ethan.attachView(discCard);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> {
                            View ethan = av.subject().orElse(null);
                            if (ethan == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> isEligibleDisciplineTargetForEthan(av.game(), ethan, v))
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
                                && game.views().anyMatch(v -> isEligibleDisciplineTargetForEthan(game, subject, v))));
    }

/**
     * Builds the {@code +1} stealth directed blood-stealing action of {@code Etrius}
     * ({@code 200440}): steal up to 3 blood from a Tremere vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder etriusStealBloodTremereAction() {
        String actionId = "200440:steal_blood_tremere";
        return stealBloodDirectedAction(
                actionId,
                "Etrius: Steal up to 3 Blood from a Tremere Vampire (+1 Stealth)",
                1,
                3,
                (game, actor, target) -> !actor.controllerId().equals(target.controllerId())
                        && CardRequirements.isVampire().test(game, target)
                        && CardRequirements.hasClan("Tremere").test(game, target));
    }

/**
     * Builds the once-per-combat dodge strike of {@code Eugene} ({@code 200441}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder eugeneDodgeAction() {
        String actionId = "200441:dodge";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Eugene: Strike: Dodge (Once per Combat)")
                .combat(CombatEffectDefinition.builder("200441:dodge_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200441:dodge_strike", StrikeKind.DODGE)
                                .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombat(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(e -> e.markUsedInCombat(actionId)));
    }

/**
     * Builds the unlock-minion action of {@code Eurayle Gelasia Mylonas} ({@code 200443}): unlock
     * a ready locked minion as an action (gets {@code +2} stealth via {@link ActionModifier}
     * if controlled by Eurayle's controller).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder eurayleUnlockMinionAction() {
        return GameActionDefinitionBuilder.create(EURAYLE_UNLOCK_ACTION)
                .name("Eurayle Gelasia Mylonas: Unlock a Minion (+2 Stealth if Yours)")
                .action(ActionDefinition.builder(EURAYLE_UNLOCK_ACTION)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(EURAYLE_UNLOCK_ACTION);
                            action.targetMinion()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isContested())
                                    .ifPresent(v -> v.set(Attributes.LOCKED, false));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyLockedMinions(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(EURAYLE_UNLOCK_ACTION)
                                && !findReadyLockedMinions(game).isEmpty()));
    }

private static ActionModifier eurayleUnlockOwnMinionStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && EURAYLE_UNLOCK_ACTION.equals(action.actionDefinitionId())
                        && action.targetMinion()
                                .map(t -> Objects.equals(actingMinion.controllerId(), t.controllerId()))
                                .orElse(false)
                        ? 2
                        : 0;
            }
        };
    }

private static ActionModifier evanKleinCoinFlip() {
        return new ActionModifier() {
            @Override
            public boolean failsOnAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!action.isDirected()
                        || action.targetMinion().filter(t -> t.id().equals(source.id())).isEmpty()
                        || actingPlayerId.equals(source.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return false;
                }
                String forced = source.optionalString(Attributes.EVAN_KLEIN_FORCED_FLIP).orElse(null);
                return forced != null
                        ? "TAILS".equalsIgnoreCase(forced)
                        : ThreadLocalRandom.current().nextBoolean();
            }
        };
    }

private static TriggerDefinitionBuilder ezeNonHuntUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200448:non_hunt_unlock")
                .name("Eze: Mandatory Once-Per-Turn Unlock After Non-Hunt Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(eze -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context) && action != null
                                    && eze.id().equals(action.actingMinionId())
                                    && action.actionKind() != ActionKind.HUNT
                                    && !eze.optionalBoolean(EZE_UNLOCK_USED_THIS_TURN, false)) {
                                eze.set(EZE_UNLOCK_USED_THIS_TURN, true);
                                eze.set(Attributes.LOCKED, false);
                            }
                        }));
    }

/**
     * Builds the unlock-phase removal ability of {@code Ezmerelda} ({@code 200450}): if Ezmerelda
     * is ready during controller's unlock phase, remove her from the game to gain 11 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ezmereldaRemoveForPool() {
        return GameActionDefinitionBuilder.create("200450:rfg_for_pool")
                .name("Ezmerelda: Remove from Game to Gain 11 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && subject.id().equals(game.view().activePlayerId()))
                .evaluate((game, av) -> av.provider().ifPresent(ez -> {
                    UUID ctrlId = ez.controllerId();
                    ez.burn(Region.REMOVED);
                    PlayerView ctrl = game.view().player(ctrlId);
                    if (ctrl != null) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 11);
                    }
                }));
    }

private static ReferendumModifier fabriziaNoCamarillaPreyPenalty() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id()) || minion.controllerId() == null) {
                    return 0;
                }
                PlayerView ctrl = game.view().player(minion.controllerId());
                UUID preyId = ctrl != null ? ctrl.preyId() : null;
                if (preyId == null) {
                    return -2;
                }
                boolean preyHasCamarilla = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && v.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.CAMARILLA);
                return preyHasCamarilla ? 0 : -2;
            }
        };
    }

/**
     * Builds the directed burn-blood-or-life action of {@code Fairuza} ({@code 200454}): burn
     * 1 blood or life from a minion controlled by your prey as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder fairuzaBurnPreyMinionAction() {
        String actionId = "200454:burn_prey_minion";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Fairuza: Burn 1 Blood or Life from a Prey's Minion")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.targetMinion()
                                    .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !t.isContested())
                                    .ifPresent(target -> {
                                        if (isVampire().test(game, target)) {
                                            if (target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(target, 1);
                                            }
                                        } else {
                                            int life = target.optionalInteger(Attributes.LIFE, 0) - 1;
                                            if (life <= 0) {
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
                                                target.set(Attributes.LIFE, life);
                                            }
                                        }
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> isReadyPreyMinion(av.game(), actor, v))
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
                                && game.views().anyMatch(v -> isReadyPreyMinion(game, actor, v))));
    }

private static ActionModifier fairuzaTargetHasReadyMinionPenalty() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id()) || targetPlayer == null) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasReadyMinion = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isMinion().test(game, v));
                return hasReadyMinion ? -1 : 0;
            }
        };
    }

/**
     * Builds the once-per-combat optional press of {@code Fakir al Sidi} ({@code 200455}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder fakirAlSidiCombatEffect() {
        return CombatEffectDefinition.builder("200455:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200455:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the polling-step fail ability of {@code Fakir al Sidi} ({@code 200455}): burn 3 blood
     * during the polling step of a political action before votes and ballots are cast to have the
     * referendum fail.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder fakirAlSidiFailReferendum() {
        String actionId = "200455:fail_referendum";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Fakir al Sidi: Burn 3 Blood Before Votes/Ballots to Fail Referendum")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        canPayBlood(3),
                        (game, subject) -> {
                            if (subject == null
                                    || !subject.isInPlay()
                                    || subject.isContested()
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            return ref != null
                                    && ref.state() == ReferendumState.POLLING
                                    && !ref.isBloodHunt()
                                    && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                    && Optional.of(subject.controllerId()).equals(ref.impulsePlayerId())
                                    && !ref.hasUsedPollingAbility(subject.id(), actionId)
                                    && !ref.isEdgeBurned()
                                    && ref.castVotesFor() == 0
                                    && ref.castVotesAgainst() == 0
                                    && ref.ballotsFor() == 0
                                    && ref.ballotsAgainst() == 0;
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(fakir -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    if (ref == null
                            || ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || ref.hasUsedPollingAbility(fakir.id(), actionId)
                            || ref.isEdgeBurned()
                            || ref.castVotesFor() != 0
                            || ref.castVotesAgainst() != 0
                            || ref.ballotsFor() != 0
                            || ref.ballotsAgainst() != 0
                            || fakir.optionalInteger(Attributes.BLOOD, 0) < 3) {
                        return;
                    }
                    ref.markPollingAbilityUsed(fakir.id(), actionId);
                    StandardGameActions.payBlood(fakir, 3);
                    ref.failFromEffect();
                }));
    }

/**
     * Builds the vulnerability action provided by {@code Falhu Shibaba} ({@code 200456}): any
     * Laibon may take a directed action costing 1 blood to lock Falhu and cause him not to unlock
     * as normal on his next unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder falhuShibabaLockAction() {
        String actionId = "200456:laibon_lock_falhu";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Falhu Shibaba: Lock Falhu and Skip His Next Unlock (1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .variableBloodCost((game, action) -> 1)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            View falhu = action.targetMinion().orElse(null);
                            if (falhu != null
                                    && falhu.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !falhu.isContested()) {
                                falhu.set(Attributes.LOCKED, true);
                                falhu.set(Attributes.SKIP_NEXT_UNLOCK, true);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> "200456".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(allOf(isVampire(),
                        (game, v) -> v != null && v.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.LAIBON))
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> actor != null
                                && !actor.isContested()
                                && !actor.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && "200456".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))));
    }

/**
     * Builds the bleed-trade modifier of {@code Father Juan Carlos} ({@code 200458}): during a
     * bleed action he is performing, burn 1 blood to get {@code -1} bleed and {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder fatherJuanCarlosBleedStealth() {
        String actionId = "200458:bleed_for_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Father Juan Carlos: Burn 1 Blood for -1 Bleed and +1 Stealth")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        canGainStealth(),
                        (game, subject) -> {
                            if (subject == null
                                    || subject.isContested()
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            return action != null
                                    && action.actionKind() == ActionKind.BLEED
                                    && subject.id().equals(action.actingMinionId())
                                    && Optional.of(subject.controllerId()).equals(action.impulsePlayerId())
                                    && !action.optionalBoolean(actionId, false);
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(juan -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (action == null || juan.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(juan, 1);
                    action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - 1);
                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    action.set(actionId, true);
                }));
    }

/**
     * Builds the once-per-combat before-range weapon-equipping ability of {@code Fatima al-Faqadi}
     * ({@code 200459}): equip a weapon card from hand paying its normal cost.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder fatimaBeforeRangeEquipWeapon() {
        return GameActionDefinitionBuilder.create("200459:combat_equip_weapon")
                .name("Fatima al-Faqadi: Equip Weapon from Hand Before Range")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(f -> findAffordableWeaponsInHand(av.game(), f))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || Boolean.parseBoolean(provider.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || combat.step() != CombatStep.BEFORE_RANGE
                            || !combat.isCombatant(provider.id())
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    if (combat.id().toString().equals(provider.optionalString(FATIMA_EQUIP_COMBAT_ID).orElse(null))) {
                        return false;
                    }
                    return !findAffordableWeaponsInHand(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(fatima -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(weapon -> {
                            PlayerView ctrl = game.view().player(fatima.controllerId());
                            Card def = weapon.optionalCard().orElse(null);
                            CombatView combat = game.view().mandatoryCurrentCombat();
                            if (ctrl == null || def == null || combat == null) {
                                return;
                            }
                            CostModifier.CostContext costCtx = new CostModifier.CostContext(
                                    game, def, weapon, GameActionType.USE, fatima, ctrl, null,
                                    CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST),
                                    CardCostCalculator.parsePrintedCost(def, Card.POOL_COST),
                                    0, 0);
                            CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(costCtx);
                            int bloodCost = eff.bloodCost();
                            int poolCost = eff.poolCost();
                            if (fatima.optionalInteger(Attributes.BLOOD, 0) < bloodCost || ctrl.pool() < poolCost) {
                                return;
                            }
                            if (bloodCost > 0) {
                                StandardGameActions.payBlood(fatima, bloodCost);
                            }
                            if (poolCost > 0) {
                                StandardGameActions.payPool(game, ctrl, poolCost);
                            }
                            weapon.moveTo(Region.IN_PLAY);
                            fatima.attachView(weapon);
                            fatima.set(FATIMA_EQUIP_COMBAT_ID, combat.id().toString());
                            combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                            game.checkContest(weapon);
                            ctrl.reconcile();
                            game.reconcile();
                        })));
    }

/**
     * Builds the innate round-1 optional maneuver combat effect of {@code Federico di Padua}
     * ({@code 200460}): 1 optional maneuver during the first round of combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder federicoFirstRoundManeuver() {
        return CombatEffectDefinition.builder("200460:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("200460:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && cv.round() == 1)
                        .build());
    }

/**
     * Builds the opponent unlock-phase lock ability provided by {@code Feo Ramos} ({@code 200462}):
     * during Feo's controller's unlock phase, an older Sabbat vampire controlled by another
     * Methuselah can burn 1 blood to lock Feo.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder feoRamosOpponentLock() {
        return GameActionDefinitionBuilder.create("200462:lock_feo")
                .name("Feo Ramos: Burn 1 Blood on Older Opponent Sabbat Vampire to Lock Feo")
                .use()
                .allowOutOfTurn()
                .assignable(allOf(isVampire(),
                        (game, v) -> v != null && v.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.SABBAT))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !subject.isContested()
                        && !provider.controllerId().equals(subject.controllerId())
                        && provider.controllerId().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && subject.integerValue(Attributes.CAPACITY, 0).value()
                                > provider.integerValue(Attributes.CAPACITY, 0).value()
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .evaluate((game, av) -> av.provider().ifPresent(feo -> av.subject().ifPresent(sabbat -> {
                    if (!feo.optionalBoolean(Attributes.LOCKED, false)
                            && sabbat.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(sabbat, 1);
                        feo.set(Attributes.LOCKED, true);
                    }
                })));
    }

/**
     * Builds the directed enter-combat action of {@code Ferox, The Rock Lord} ({@code 200464}):
     * enter combat with a ready Nosferatu controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder feroxEnterCombatNosferatuAction() {
        return CryptCardHelpers.enterCombatAction(
                "200464",
                "Ferox: Enter Combat with a Nosferatu",
                0,
                0,
                (actor, target) -> actor != null
                        && target != null
                        && !actor.controllerId().equals(target.controllerId())
                        && CardRequirements.isVampire().test(actor.game(), target)
                        && CardRequirements.hasClan("Nosferatu").test(actor.game(), target));
    }

/**
     * Builds the unlock-phase ability of {@code Fida'i} ({@code 200466}): during controller's
     * unlock phase, any ready Banu Haqim controlled by Fida'i's controller with capacity 7 or more
     * can burn 1 blood to unlock this Fida'i.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder fidaiUnlockByElderBanuHaqim() {
        return GameActionDefinitionBuilder.create("200466:unlock_fidai")
                .name("Fida'i: Burn 1 Blood from Ready Banu Haqim (Cap 7+) to Unlock")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(fidai -> findEligibleBanuHaqimUnlockers(av.game(), fidai))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && !findEligibleBanuHaqimUnlockers(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(fidai -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(elder -> {
                            if (elder.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(elder, 1);
                            fidai.set(Attributes.LOCKED, false);
                        })));
    }

private static List<UUID> findAffordableWeaponsInHand(Game game, View fatima) {
        PlayerView ctrl = game.view().player(fatima.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        int blood = fatima.optionalInteger(Attributes.BLOOD, 0);
        int pool = ctrl.pool();
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard().map(card -> {
                    if (!CryptCardHelpers.isEquipmentCard(card) || card.weaponDefinition().isEmpty()) {
                        return false;
                    }
                    boolean meetsRequirements = card.gameActions(game)
                            .anyMatch(ga -> ga.type() == GameActionType.ACTION && ga.isAssignable(game, fatima));
                    if (!meetsRequirements) {
                        return false;
                    }
                    if (card.isUnique()) {
                        boolean ctrlAlreadyHas = game.views().anyMatch(v -> v.isInPlay()
                                && ctrl.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && card.id().equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                        if (ctrlAlreadyHas) {
                            return false;
                        }
                    }
                    CostModifier.CostContext costCtx = new CostModifier.CostContext(
                            game, card, c, GameActionType.USE, fatima, ctrl, null,
                            CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST),
                            CardCostCalculator.parsePrintedCost(card, Card.POOL_COST),
                            0, 0);
                    CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(costCtx);
                    return eff.bloodCost() <= blood && eff.poolCost() <= pool;
                }).orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findDomHandCards(Game game, UUID playerId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(Disciplines.DOMINATE) != null
                                && !card.get(Disciplines.DOMINATE).isBlank())
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

private static List<UUID> findEligibleBanuHaqimUnlockers(Game game, View fidai) {
        UUID ctrlId = fidai.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Banu Haqim").test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() >= 7)
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

private static View findReadyEdithWithBlood(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "200401".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .findFirst()
                .orElse(null);
    }

private static List<UUID> findReadyLockedMinions(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findReadyPrinces(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> !v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE)
                .map(View::id)
                .toList();
    }

private static List<UUID> findUncontrolledHarbingers(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        || ctrlId.equals(v.optionalId(Attributes.OWNER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Harbinger of Skulls").test(game, v))
                .map(View::id)
                .toList();
    }

private static CombatModifier firstStrikeAlways() {
        return new CombatModifier() {
            @Override
            public boolean hasFirstStrike(Game game, CombatView combat, View source, View striker, View opposing) {
                return source.id().equals(striker.id());
            }
        };
    }

/**
     * Builds the open-hand pre-combat ability of {@code Fleurdumal} ({@code 200470}): if blocked,
     * burn 1 blood before combat to force the opposing minion's controller to play with an open
     * hand during the resulting combat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder fleurdumalOpenHand() {
        return GameActionDefinitionBuilder.create("200470:open_hand_combat")
                .name("Fleurdumal: Burn 1 Blood Before Combat for Opposing Controller Open Hand")
                .use()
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
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.round() == 1
                            && combat.step() == CombatStep.BEFORE_RANGE
                            && combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                            && provider.id().equals(combat.actingMinionId())
                            && Optional.of(subject.id()).equals(combat.impulsePlayerId())
                            && !combat.id().toString().equals(provider.optionalString(FLEURDUMAL_USED_COMBAT).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(fleur -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    if (fleur.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(fleur, 1);
                        fleur.set(FLEURDUMAL_USED_COMBAT, combat.id().toString());
                        combat.set(Attributes.OPEN_OPPONENT_HAND_IN_COMBAT, true);
                        combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                }));
    }

private static CombatModifier forbidOpposingCombatantDisciplines(String... disciplines) {
        java.util.Set<String> banned = java.util.Set.of(disciplines);
        return new CombatModifier() {
            @Override
            public boolean isDisciplineUsageForbidden(
                    Game game, CombatView combat, View source, View subject, String disciplineKey) {
                if (!banned.contains(disciplineKey) || !combat.isCombatant(subject.id())) {
                    return false;
                }
                UUID oppId = combat.opposingMinionId(subject.id());
                return source.id().equals(oppId);
            }
        };
    }

private static TriggerDefinitionBuilder franciscusCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("200477:combat_damage_burn_threshold")
                .name("Franciscus: Burn Without Torpor If Taking > 3 Damage in One Combat")
                .onCombatDamageInflicted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(franciscus -> {
                            CombatView combat = CryptCardHelpers.resolveCombat(game, context);
                            if (combat == null || !franciscus.id().equals(context.subjectId())) {
                                return;
                            }
                            int total = combat.optionalInteger(FRANCISCUS_COMBAT_DAMAGE, 0)
                                    + context.damageAmount();
                            combat.set(FRANCISCUS_COMBAT_DAMAGE, total);
                            if (total > 3) {
                                combat.recordPendingRegionChange(new PendingRegionChange(
                                        franciscus.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            }
                        }));
    }

/**
     * Builds the {@code +1} stealth directed blood-stealing action of {@code François Villon}
     * ({@code 200478}): steal up to 2 blood from a younger vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder francoisStealBloodYoungerAction() {
        String actionId = "200478:steal_blood_younger";
        return stealBloodDirectedAction(
                actionId,
                "François Villon: Steal up to 2 Blood from a Younger Vampire (+1 Stealth)",
                1,
                2,
                (game, actor, target) -> !actor.controllerId().equals(target.controllerId())
                        && CardRequirements.isVampire().test(game, target)
                        && target.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value());
    }

/**
     * Builds the lock-to-unlock ability of {@code Fustuk} ({@code 200486}): lock Fustuk (even in
     * torpor) to unlock a Tremere antitribu.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder fustukLockToUnlockTremereAntitribu() {
        String actionId = "200486:unlock_tremere_anti";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Fustuk: Lock to Unlock a Tremere antitribu")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(fustuk -> av.game().views()
                                .filter(v -> isLockedTremereAntitribu(av.game(), fustuk, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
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
                    if (game.view().currentAction().isPresent()
                            && game.view().currentCombat().isEmpty()
                            && game.view().currentReferendum().isEmpty()
                            && !Optional.of(subject.id()).equals(game.view().currentAction().get().impulsePlayerId())) {
                        return false;
                    }
                    return game.views().anyMatch(v -> isLockedTremereAntitribu(game, provider, v));
                })
                .evaluate((game, av) -> av.provider().ifPresent(fustuk -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            fustuk.set(Attributes.LOCKED, true);
                            target.set(Attributes.LOCKED, false);
                            game.view().currentAction()
                                    .filter(a -> game.view().currentCombat().isEmpty()
                                            && game.view().currentReferendum().isEmpty())
                                    .ifPresent(a -> a.set(Attributes.CONSECUTIVE_PASSES, 0));
                        })));
    }

private static boolean isEligibleDisciplineTargetForEthan(Game game, View ethan, View cardView) {
        if (game == null || ethan == null || cardView == null || !cardView.isInPlay() || cardView.isContested()) {
            return false;
        }
        Card card = cardView.optionalCard().orElse(null);
        if (card == null || (!card.isDisciplineMaster() && !StandardGameActions.isDisciplineCard(cardView))) {
            return false;
        }
        if (ethan.controllerId().equals(cardView.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        UUID hostId = cardView.attachedToId().orElse(null);
        if (hostId == null || hostId.equals(ethan.id()) || !game.hasView(hostId)) {
            return false;
        }
        View host = game.getView(hostId);
        if (!host.isInPlay() || host.isContested() || !CardRequirements.isVampire().test(game, host)) {
            return false;
        }
        Optional<String> rawDisc = card.disciplineGranted()
                .or(() -> cardView.optionalString(Attributes.OPTION));
        if (rawDisc.isEmpty()) {
            return false;
        }
        String discKey = resolveDisciplineKey(rawDisc.get());
        return ethan.enumValue(discKey, DisciplineLevel.class, DisciplineLevel.NONE).value()
                != DisciplineLevel.SUPERIOR;
    }

private static boolean isLockedTremereAntitribu(Game game, View fustuk, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && !v.id().equals(fustuk.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && v.optionalBoolean(Attributes.LOCKED, false)
                && isVampire().test(game, v)
                && hasClan("Tremere antitribu").test(game, v);
    }

private static boolean isReadyPreyMinion(Game game, View actor, View cand) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null || ctrl.prey() == null || cand == null || !cand.isInPlay() || cand.isContested()) {
            return false;
        }
        return cand.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && ctrl.prey().id().equals(cand.optionalId(Attributes.CONTROLLER).orElse(null))
                && CardRequirements.isMinion().test(game, cand);
    }

private static CombatModifier meleeWeaponUndodgeable() {
        return new CombatModifier() {
            @Override
            public boolean isWeaponStrikeUndodgeable(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id())
                        && weapon.weaponType() == WeaponDefinition.WeaponType.MELEE;
            }
        };
    }

private static String resolveDisciplineKey(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        try {
            String mapped = DisciplineHelper.toDiscipline(raw);
            return mapped != null ? mapped : raw;
        } catch (RuntimeException ignored) {
            return raw;
        }
    }

private static GameActionDefinitionBuilder stealBloodDirectedAction(
            String actionId,
            String name,
            int bonusStealth,
            int maxBlood,
            TargetPredicate targetPredicate) {
        ActionDefinition.Builder actionDef = ActionDefinition.builder(actionId)
                .directed(true)
                .resolveAction((game, action) -> {
                    View actor = action.actingMinion();
                    actor.markUsedThisTurn(actionId);
                    View target = action.targetMinion().orElse(null);
                    if (target == null
                            || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || target.isContested()) {
                        return;
                    }
                    int stolen = Math.min(maxBlood, target.optionalInteger(Attributes.BLOOD, 0));
                    if (stolen > 0) {
                        StandardGameActions.payBlood(target, stolen);
                        StandardGameActions.gainBloodCapped(actor, stolen);
                    }
                });
        if (bonusStealth > 0) {
            actionDef.baseStealth(bonusStealth);
        }
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(actionDef)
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
                                    .filter(v -> !v.id().equals(actor.id()))
                                    .filter(v -> targetPredicate.test(av.game(), actor, v))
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
                                                && !v.id().equals(subject.id())
                                                && targetPredicate.test(game, subject, v))));
    }

private static AttributeEffect strengthVsRedList(String cardName) {
        return CryptCardHelpers.combatStrengthDelta(1, "+1 strength vs Red List minion (" + cardName + ")",
                (game, combat, self, opp) -> opp != null && CardRequirements.isRedList().test(game, opp));
    }

    /**
     * Builds the non-enter-combat stealth bonus of {@code Earl "Shaka74" Deams} ({@code 200397}):
     * {@code +1} stealth on actions other than actions to enter combat.
     */
    private static ActionModifier earlShakaNonEnterCombatStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !source.isContested()
                        && action != null
                        && action.actionKind() != ActionKind.ENTER_COMBAT
                        ? 1
                        : 0;
            }
        };
    }

    /**
     * Builds the unlock-phase conviction burn trigger of {@code Earl "Shaka74" Deams} ({@code 200397}):
     * during controller's unlock phase, if controller controls more than 2 ready imbued, Earl burns 1 conviction.
     */
    private static TriggerDefinitionBuilder earlShakaUnlockConvictionBurnTrigger() {
        return TriggerDefinitionBuilder.create("200397:unlock_burn_conviction")
                .name("Earl \"Shaka74\" Deams: Burn 1 Conviction if Controlling >2 Ready Imbued")
                .onPhaseBegin(Phase.UNLOCK)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(earl -> {
                            UUID ctrlId = earl.controllerId();
                            if (!Objects.equals(ctrlId, game.view().activePlayerId())) {
                                return;
                            }
                            long readyImbued = game.views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isContested()
                                            && Objects.equals(ctrlId, v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && v.optionalCard()
                                                    .map(c -> "Imbued".equalsIgnoreCase(c.get(Card.TYPE)))
                                                    .orElse(false))
                                    .count();
                            if (readyImbued > 2 && StandardGameActions.convictionCount(earl) >= 1) {
                                StandardGameActions.payConviction(earl, 1);
                            }
                        }));
    }

    /**
     * Builds the combat leave-ready pool-burn trigger of {@code Egidia Arrú} ({@code 201730}):
     * after a minion in combat with Egidia leaves the ready region, their controller burns 1 pool.
     */
    private static TriggerDefinitionBuilder egidiaCombatLeaveReadyPoolBurnTrigger() {
        return TriggerDefinitionBuilder.create("201730:combat_leave_ready_burn_pool")
                .name("Egidia Arr\u00fa: Opposing Combatant Controller Burns 1 Pool on Leaving Ready")
                .type(net.vekn.vtes.triggers.TriggerType.MINION_LEAVE_READY)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(egidia -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            UUID leavingId = context.subjectId();
                            if (combat == null
                                    || leavingId == null
                                    || !combat.isCombatant(egidia.id())
                                    || !combat.isCombatant(leavingId)
                                    || egidia.id().equals(leavingId)) {
                                return;
                            }
                            UUID victimCtrlId = context.previousControllerId().orElse(null);
                            if (victimCtrlId != null && game.hasView(victimCtrlId)) {
                                PlayerView victimCtrl = game.view().player(victimCtrlId);
                                if (victimCtrl != null && !victimCtrl.isOusted()) {
                                    StandardGameActions.payPool(game, victimCtrl, 1);
                                }
                            }
                        }));
    }

    /**
     * Builds the directed enter-combat action of {@code Enkidu, The Noah} ({@code 200424}): enter
     * combat with any ready minion controlled by another Methuselah as a Ⓓ action.
     */
    private static GameActionDefinitionBuilder enkiduEnterCombatAction() {
        return CryptCardHelpers.enterCombatAction(
                "200424",
                "Enkidu, The Noah: Enter Combat with Any Minion",
                0,
                0,
                (actor, target) -> CardRequirements.isMinion().test(actor.game(), target));
    }

    /**
     * Builds the equipment prohibition {@link ActionModifier} of {@code Enkidu, The Noah} ({@code 200424}):
     * cannot have or use equipment (may still equip location-equipment per {@code [LSJ 20050315]}).
     */
    private static ActionModifier enkiduCannotEquipOrUseEquipment() {
        return new ActionModifier() {
            @Override
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String actionDefId) {
                if (!source.id().equals(actingMinion.id()) || source.isContested() || actionDefId == null) {
                    return Optional.empty();
                }
                var actionDef = game.actionDefinitions().findById(actionDefId).orElse(null);
                if (actionDef != null && actionDef.actionKind() == ActionKind.EQUIP) {
                    return Optional.of("Enkidu, The Noah cannot have or use equipment");
                }
                int colon = actionDefId.indexOf(':');
                String cardId = colon > 0 ? actionDefId.substring(0, colon) : actionDefId;
                if (cardId.length() == 6 && cardId.charAt(0) == '1' && cardId.chars().allMatch(Character::isDigit)) {
                    try {
                        Card card = game.cards().byId(cardId);
                        if ("Equipment".equalsIgnoreCase(card.get(Card.TYPE)) && !card.isLocation()) {
                            return Optional.of("Enkidu, The Noah cannot have or use equipment");
                        }
                    } catch (java.util.NoSuchElementException ignored) {
                        // Not a registered card ID.
                    }
                }
                return Optional.empty();
            }

            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id()) || source.isContested()) {
                    return Optional.empty();
                }
                if (ActionModifier.isEquipAction(game, action)) {
                    boolean isLocationEquip = action.sourceCard()
                            .flatMap(View::optionalCard)
                            .map(Card::isLocation)
                            .orElse(false);
                    if (!isLocationEquip) {
                        return Optional.of("Enkidu, The Noah cannot have or use equipment");
                    }
                }
                return Optional.empty();
            }
        };
    }

    /**
     * Builds the weapon/steal-equipment combat prohibition of {@code Enkidu, The Noah} ({@code 200424}).
     */
    private static CombatModifier enkiduCannotUseWeaponOrStealEquipment() {
        return new CombatModifier() {
            @Override
            public Optional<String> strikeDeclarationProhibitionReason(
                    Game game,
                    CombatView combat,
                    View source,
                    View striker,
                    net.vekn.vtes.effects.combat.StrikeCandidate candidate) {
                if (!source.id().equals(striker.id()) || source.isContested()) {
                    return Optional.empty();
                }
                if (candidate.kind() == StrikeKind.WEAPON_STRIKE) {
                    return Optional.of("Enkidu, The Noah cannot use equipment");
                }
                return Optional.empty();
            }
        };
    }

    /**
     * Records when {@code Enkidu, The Noah} ({@code 200424}) successfully performs an employ-retainer action.
     */
    private static TriggerDefinitionBuilder enkiduTrackEmployRetainerTrigger() {
        return TriggerDefinitionBuilder.create("200424:track_employ_retainer")
                .name("Enkidu, The Noah: Track Successful Employ Retainer Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(enkidu -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context)
                                    && action != null
                                    && enkidu.id().equals(action.actingMinionId())
                                    && ActionModifier.isEmployRetainerAction(game, action)) {
                                enkidu.set(Attributes.ENKIDU_EMPLOYED_RETAINER_THIS_TURN, true);
                            }
                        }));
    }

    /**
     * Unlocks {@code Enkidu, The Noah} ({@code 200424}) at the end of his controller's turn if he
     * successfully employed a retainer this turn.
     */
    private static TriggerDefinitionBuilder enkiduEndOfTurnUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200424:eot_unlock_retainer")
                .name("Enkidu, The Noah: Unlock at End of Turn After Employing Retainer")
                .onPhaseEnd(Phase.DISCARD)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalBoolean(Attributes.ENKIDU_EMPLOYED_RETAINER_THIS_TURN, false))
                        .ifPresent(enkidu -> {
                            UUID endingPlayerId = context.subjectId() != null
                                    ? context.subjectId()
                                    : game.view().activePlayerId();
                            if (Objects.equals(enkidu.controllerId(), endingPlayerId)) {
                                enkidu.set(Attributes.ENKIDU_EMPLOYED_RETAINER_THIS_TURN, (String) null);
                                if (enkidu.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !enkidu.isContested()) {
                                    enkidu.set(Attributes.LOCKED, false);
                                }
                            }
                        }));
    }

    /**
     * Builds the torpor escape ability of {@code Eric Kressida} ({@code 200429}): if Eric is in
     * torpor during any other Methuselah's discard phase, burn the Edge to move him to ready region.
     */
    private static GameActionDefinitionBuilder ericKressidaEdgeLeaveTorpor() {
        return GameActionDefinitionBuilder.create("200429:edge_leave_torpor")
                .name("Eric Kressida: Burn the Edge During Another Methuselah's Discard Phase to Leave Torpor")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && !Objects.equals(subject.id(), game.view().activePlayerId())
                        && game.view().hasEdge(subject.id())
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW)
                .evaluate((game, av) -> av.provider().ifPresent(eric -> {
                    UUID ctrlId = eric.controllerId();
                    if (!game.view().hasEdge(ctrlId)
                            || eric.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
                        return;
                    }
                    game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                    eric.moveTo(Region.READY);
                    game.reconcile();
                }));
    }

    /**
     * Builds the enter-combat conviction gain trigger of {@code Erick "Shophet125" Franco}
     * ({@code 200432}): if Erick successfully enters combat with a monster (vampire or ally) as an
     * action, he may gain 1 conviction from controller's hand or ash heap before combat begins.
     */
    private static TriggerDefinitionBuilder erickFrancoEnterCombatMonsterConvictionTrigger() {
        return TriggerDefinitionBuilder.create("200432:enter_combat_conviction")
                .name("Erick \"Shophet125\" Franco: Gain 1 Conviction Entering Combat with Monster")
                .onCombatStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(erick -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null
                                    || combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                                    || !erick.id().equals(combat.actingMinionId())) {
                                return;
                            }
                            View opp = combat.defendingMinion();
                            boolean oppIsMonster = opp != null
                                    && (CardRequirements.isVampire().test(game, opp)
                                            || CardRequirements.isAlly().test(game, opp));
                            if (!oppIsMonster) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(erick.controllerId());
                            if (ctrl == null || ctrl.isOusted()) {
                                return;
                            }
                            CardView convictionCard = ctrl.ashHeap().stream()
                                    .filter(c -> c.optionalCard()
                                            .map(card -> "Conviction".equalsIgnoreCase(card.get(Card.TYPE)))
                                            .orElse(false))
                                    .findFirst()
                                    .or(() -> ctrl.hand().stream()
                                            .filter(c -> c.optionalCard()
                                                    .map(card -> "Conviction".equalsIgnoreCase(card.get(Card.TYPE)))
                                                    .orElse(false))
                                            .findFirst())
                                    .orElse(null);
                            if (convictionCard != null) {
                                Region prevReg = convictionCard.optionalEnum(Attributes.REGION, Region.class, null);
                                convictionCard.moveTo(Region.IN_PLAY);
                                erick.attachView(convictionCard);
                                ctrl.reconcile();
                                if (prevReg == Region.HAND) {
                                    net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                                }
                                game.reconcile();
                            }
                        }));
    }

    /**
     * Builds the crypt-search action of {@code Evil Jensen} ({@code 200447}): {@code +1} stealth
     * undirected action costing 2 pool to search controller's crypt for a vampire, move it to
     * uncontrolled region, and shuffle the crypt.
     */
    private static GameActionDefinitionBuilder evilJensenSearchCryptAction() {
        String actionId = "200447:search_crypt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Evil Jensen: Search Crypt for Vampire (2 Pool, +1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(false)
                        .variablePoolCost((game, action) -> 2)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            PlayerView ctrl = action.actingPlayer();
                            action.targetCard()
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.CRYPT
                                            && ctrl.id().equals(c.ownerId())
                                            && isVampire().test(game, c))
                                    .ifPresent(vamp -> {
                                        vamp.moveTo(Region.UNCONTROLLED);
                                        ctrl.reconcile();
                                    });
                            ctrl.shuffle(ctrl.crypt());
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a vampire in your crypt")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .crypt().stream()
                                .filter(c -> isVampire().test(av.game(), c))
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
                                && game.view().player(actor.controllerId()).pool() >= 2
                                && game.view().player(actor.controllerId()).crypt().stream()
                                        .anyMatch(c -> isVampire().test(game, c))));
    }

    /**
     * Builds the older-actor block cost of {@code Evil Jensen} ({@code 200447}): Evil Jensen must
     * burn 1 blood to attempt to block older vampires.
     */
    private static ActionModifier evilJensenOlderBlockCost() {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !source.isContested()
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value()
                                > source.integerValue(Attributes.CAPACITY, 0).value()
                        ? 1
                        : 0;
            }
        };
    }

    /**
     * Builds the anti-S:CE combat modifier of {@code Faruq Abd al-Qadir} ({@code 201588}): minions
     * with any of Faruq's controller's corruption counters in combat with Faruq cannot strike:
     * combat ends.
     */
    private static CombatModifier faruqAbdAlQadirCorruptedCannotSce() {
        return new CombatModifier() {
            @Override
            public Optional<String> strikeDeclarationProhibitionReason(
                    Game game,
                    CombatView combat,
                    View source,
                    View striker,
                    net.vekn.vtes.effects.combat.StrikeCandidate candidate) {
                if (candidate.kind() != StrikeKind.COMBAT_ENDS
                        || source.isContested()
                        || !combat.isCombatant(source.id())
                        || !combat.isCombatant(striker.id())
                        || source.id().equals(striker.id())) {
                    return Optional.empty();
                }
                if (StandardGameActions.corruptionCounters(striker, source.controllerId()) > 0) {
                    return Optional.of("Faruq Abd al-Qadir forbids Strike: combat ends by corrupted minions");
                }
                return Optional.empty();
            }
        };
    }

    /**
     * Builds the target-action surcharge {@link CostModifier} of {@code François "Warden" Loehr}
     * ({@code 200479}): other Methuselahs' actions targeting François cost an additional blood or life.
     */
    private static CostModifier francoisWardenTargetCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.game() == null || ctx.payingMinion() == null) {
                    return CostDelta.ZERO;
                }
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || ctx.actionType() != GameActionType.ACTION) {
                    return CostDelta.ZERO;
                }
                ActionView action = ctx.game().view().currentAction().orElse(null);
                if (action == null
                        || !ctx.payingMinion().id().equals(action.actingMinionId())
                        || Objects.equals(source.controllerId(), action.actingPlayerId())) {
                    return CostDelta.ZERO;
                }
                UUID targetId = action.optionalId(Attributes.TARGET_MINION)
                        .or(() -> action.optionalId(Attributes.TARGET))
                        .orElse(null);
                return source.id().equals(targetId) ? CostDelta.blood(1) : CostDelta.ZERO;
            }
        };
    }

    /**
     * Builds the unlock-phase younger-vampire locking ability of {@code François Villon (G6)}
     * ({@code 201696}): if François is ready during controller's unlock phase, burn 2 blood to lock
     * a younger vampire.
     */
    private static GameActionDefinitionBuilder francoisVillonG6UnlockLockYounger() {
        String actionId = "201696:unlock_lock_younger";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Fran\u00e7ois Villon: Burn 2 Blood During Unlock Phase to Lock a Younger Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a younger ready unlocked vampire to lock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(villon -> {
                            int cap = villon.integerValue(Attributes.CAPACITY, 0).value();
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isContested()
                                            && !v.id().equals(villon.id())
                                            && !v.optionalBoolean(Attributes.LOCKED, false)
                                            && isVampire().test(av.game(), v)
                                            && v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                            || !Objects.equals(subject.id(), game.view().activePlayerId())
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    int cap = provider.integerValue(Attributes.CAPACITY, 0).value();
                    return game.views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested()
                                    && !v.id().equals(provider.id())
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && isVampire().test(game, v)
                                    && v.integerValue(Attributes.CAPACITY, 0).value() < cap);
                })
                .evaluate((game, av) -> av.provider().ifPresent(villon -> {
                    if (villon.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !t.isContested()
                                    && isVampire().test(game, t)
                                    && t.integerValue(Attributes.CAPACITY, 0).value()
                                            < villon.integerValue(Attributes.CAPACITY, 0).value())
                            .ifPresent(target -> {
                                villon.markUsedThisTurn(actionId);
                                StandardGameActions.payBlood(villon, 2);
                                target.set(Attributes.LOCKED, true);
                            });
                }));
    }
}
