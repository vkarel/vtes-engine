package net.vekn.vtes.cards.crypt;

import java.util.EnumSet;
import java.util.List;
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
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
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
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.utils.Conversions;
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
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.agaitasArmPreyDraw;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.agaitasDrawFromPreyLibrary;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.hasMatchingHandCard;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.matchingHandCardArgument;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.pollingDiscardForVote;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsAaToAl, 85 cards).
 */
public final class CryptCardsAaToAl {

    private CryptCardsAaToAl() {
    }

    /**
     * Registers part 1 of CryptCardsAaToAl (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200001")
                        .name("Aabbt Kindred (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pre ser")
                        .nonUnique()
                        .combatEffect(CryptCardHelpers.preventOneDamageEachCombat("200001")));

        add(cards, CardBuilder.create("201733")
                        .name("Aaradhya, The Callous Tyrant (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("ANI DOM FOR POT PRE")
                        .path("Power and the Inner Voice")
                        .bleed(2)
                        .providedGameAction(aaradhyaPostActionUnlock()));

        add(cards, CardBuilder.create("200002")
                        .name("Aaron Bathurst (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for obf pot"));

        add(cards, CardBuilder.create("200003")
                        .name("Aaron Duggan, Cameron's Toady (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obt"));

        add(cards, CardBuilder.create("201663")
                        .name("Abaddon (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(8)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pot AUS DOM FOR")
                        .combatEffect(CombatEffectDefinition.builder("201663:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .maneuverGrant(ManeuverGrant.builder("201663:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())
                                .pressGrant(PressGrant.builder("201663:press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())));

        add(cards, CardBuilder.create("200004")
                        .name("Abd al-Rashid (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf CEL QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("200005")
                        .name("Abdelsobek (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for nec obf pre ser")
                        .gameAction(abdelsobekUnlockAction()));

        add(cards, CardBuilder.create("201734")
                        .name("Abderrahim, Death's Hand (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("tha AUS DOM OBL POT")
                        .path("Death and the Soul")
                        .strength(2)
                        .providedGameAction(abderrahimGrantStealth()));

        add(cards, CardBuilder.create("200006")
                        .name("Abebe (G4)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec obf thn"));

        add(cards, CardBuilder.create("200007")
                        .name("Abid bin Haji, Scholar of Mirrors (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS CEL OBF QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("200008")
                        .name("Abiku (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel obt AUS POT")
                        .actionModifier(CryptCardHelpers.standardHuntStealth(1)));

        add(cards, CardBuilder.create("201623")
                        .name("Abraham DuSable (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DOM FOR THA")
                        .providedGameAction(abrahamDiscardThaForStealthOrIntercept()));

        add(cards, CardBuilder.create("201634")
                        .name("Abraham Mellon (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for tha AUS DOM OBF")
                        .playAsClan("Tremere")
                        .attributeEffect(Attributes.HAND_SIZE, 1));

        add(cards, CardBuilder.create("200009")
                        .name("Abu Nuwasi (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel for"));

        add(cards, CardBuilder.create("200010")
                        .name("Accorri Giovanni (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani nec DOM POT"));

        add(cards, CardBuilder.create("200011")
                        .name("Adana de Sforza (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("aus CEL OBF POT PRE PRO")
                        .bleed(3)
                        .costModifier(adanaCombatDiscount()));

        add(cards, CardBuilder.create("201787")
                        .name("Addison Payne (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("obf pot DOM FOR PRE")
                        .countsAsTitleForRequirements(Title.PRINCE));

        add(cards, CardBuilder.create("200012")
                        .name("Adelaide Davis (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dem obf"));

        add(cards, CardBuilder.create("201635")
                        .name("Adelino Da Silva (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot pre tha")
                        .rescueCostModifier((game, source, actor, target) ->
                                actor != null && target != null
                                        && source.id().equals(actor.id())
                                        && target.integerValue(Attributes.CAPACITY, 0).value()
                                                > actor.integerValue(Attributes.CAPACITY, 0).value()
                                        ? -2
                                        : 0)
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "adelinoOlderRescueDiscount", "Rescuing an older vampire from torpor costs -2 blood")));

        add(cards, CardBuilder.create("200013")
                        .name("Adhiambo (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pot ANI VIC")
                        .actionModifier(adhiamboWeaponOrEnterCombatStealth()));

        add(cards, CardBuilder.create("201636")
                        .name("Adisa (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf")
                        .gameAction(adisaRush())
                        .attributeEffect(Attributes.SKIP_UNLOCK_AFTER_HUNT, 1));

        add(cards, CardBuilder.create("200014")
                        .name("Adonai (G2)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS VAL")
                        .bleed(2)
                        .attributeEffect(CryptCardHelpers.strengthVsClan(1, "Adonai", "Tremere"))
                        .gameAction(adonaiEnterCombatCamarilla()));

        add(cards, CardBuilder.create("200015")
                        .name("Adri, The Seeker (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for")
                        .actionModifier(CryptCardHelpers.interceptVsClan(1, false, false, "Ministry"))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "adriMinistryIntercept", "+1 intercept against Ministries")));

        add(cards, CardBuilder.create("200016")
                        .name("Adrianne (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pot pre")
                        .bleed(2));

        add(cards, CardBuilder.create("201664")
                        .name("Adrino Manauara (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Manaus")
                        .disciplines("pot ANI DOM PRO")
                        .combatEffect(adrinoPressToContinue()));

        add(cards, CardBuilder.create("201735")
                        .name("Aelswith, The Irresistible (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("pot AUS DOM FOR OBF")
                        .path("Cathari"));

        add(cards, CardBuilder.create("200017")
                        .name("Aeron (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("London")
                        .disciplines("aus pro ANI OBF POT")
                        .combatEffect(aeronCombatEffect()));

        add(cards, CardBuilder.create("200018")
                        .name("Afifa, The Herald (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom")
                        .trigger(afifaGehennaPreyPoolTrigger())
                        .providedGameAction(afifaDiscardBurnPool())
                        .providedGameAction(afifaDiscardBurnBlood()));

        add(cards, CardBuilder.create("200019")
                        .name("Agaitas, The Scholar of Antiquities (G2)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS NEC")
                        .providedGameAction(agaitasArmPreyDraw())
                        .providedGameAction(agaitasDrawFromPreyLibrary()));

        add(cards, CardBuilder.create("200020")
                        .name("Agatha (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf POT"));

        add(cards, CardBuilder.create("200021")
                        .name("\u00c1gi (G6)")
                        .type("Vampire")
                        .subtype("Budapest")
                        .clan("Blood Brother")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("FOR SAN VIC")
                        .sterile()
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("200021", "san", false)));

        add(cards, CardBuilder.create("201736")
                        .name("Agnieszka, Tempter of Legions (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Gdansk")
                        .disciplines("for pot AUS OBF PRE PRO")
                        .path("Cathari")
                        .bleed(2)
                        .gameAction(agnieszkaStrikeCombatEnds()));

        add(cards, CardBuilder.create("200022")
                        .name("Agrippina (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot OBF"));

        add(cards, CardBuilder.create("200023")
                        .name("Agru Kabera (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel nec pre FOR")
                        .bleed(2));

        add(cards, CardBuilder.create("200024")
                        .name("Ahmose Chambers (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ser"));
    }

    /**
     * Registers part 2 of CryptCardsAaToAl (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200025")
                        .name("Aidan Lyle (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom AUS CHI THA")
                        .combatEffect(CombatEffectDefinition.builder("200025:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .pressGrant(PressGrant.builder("200025:press")
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())));

        add(cards, CardBuilder.create("200026")
                        .name("Aimee Laroux (G4)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pre")
                        .providedGameAction(aimeeGainMelpominee()));

        add(cards, CardBuilder.create("200027")
                        .name("Aimery Methuin (G5)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pot AUS DOM FOR")
                        .actionModifier(CryptCardHelpers.youngerSectBlockerInterceptDelta(Sect.CAMARILLA, -1)));

        add(cards, CardBuilder.create("201708")
                        .name("Aintzane Arriaga (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("DOM OBL POT"));

        add(cards, CardBuilder.create("200028")
                        .name("Aisata Swanou (G5)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.LAIBON)
                        .disciplines("abo ANI FOR VIC")
                        .providedGameAction(aisataMasterDraw())
                        .providedGameAction(aisataMasterReturn()));

        add(cards, CardBuilder.create("200029")
                        .name("Aisha (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus ser PRE")
                        .gameAction(CryptCardHelpers.burnBloodForIntercept(
                                "200029", "Aisha", 1, 1, UsageLimit.ONCE_PER_TURN)));

        add(cards, CardBuilder.create("200030")
                        .name("Aisha az-Zahra (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("obf qui AUS CEL PRE")
                        .bleed(2)
                        .providedGameAction(aishaPollingVotes()));

        add(cards, CardBuilder.create("200031")
                        .name("Aisling Sturbridge (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom AUS THA")
                        .actionModifier(cannotBeBlockedByYoungerClan("Tremere")));

        add(cards, CardBuilder.create("201788")
                        .name("Aisling Sturbridge (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel dom obf AUS THA")
                        .providedGameAction(GameActionDefinitionBuilder.create("201788:unlock")
                                .name("Aisling Sturbridge: Discard Blood Sorcery Card to Unlock")
                                .use()
                                .postActionUse()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                                            || provider.isUsedThisTurn("201788:unlock")
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().currentGameAction().isPresent()) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                                        return false;
                                    }
                                    if (action.state() != ActionState.POST_ACTION
                                            || game.view().currentWindow() != GameWindow.POST_ACTION
                                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                                        return false;
                                    }
                                    if (!provider.id().equals(action.actingMinionId())) {
                                        return false;
                                    }
                                    return hasMatchingHandCard(game, subject.id(),
                                            c -> c.get(Disciplines.THAUMATURGY) != null);
                                })
                                .argument(matchingHandCardArgument(c -> c.get(Disciplines.THAUMATURGY) != null))
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(aisling -> {
                                    PlayerView ctrl = game.view().player(aisling.controllerId());
                                    actionView.optionalId(Attributes.TARGET_CARD)
                                            .map(game::getView)
                                            .ifPresent(card -> {
                                                if (ctrl != null && card instanceof CardView cv) {
                                                    ctrl.discardCard(cv);
                                                } else {
                                                    card.moveTo(Region.ASH_HEAP);
                                                }
                                            });
                                    aisling.set(Attributes.LOCKED, false);
                                    aisling.markUsedThisTurn("201788:unlock");
                                    aisling.set(Attributes.AISLING_UNLOCK_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 1));
                                }))));

        add(cards, CardBuilder.create("201737")
                        .name("Aitana, The Unholy (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for tha AUS OBL")
                        .path("Death and the Soul"));

        add(cards, CardBuilder.create("200032")
                        .name("Aiyana, The Wolfcatcher (G4)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pre spi")
                        .sterile()
                        .combatEffect(aiyanaWerewolfCombatEffect())
                        .trigger(aiyanaWerewolfCombatStartTrigger()));

        add(cards, CardBuilder.create("200033")
                        .name("Akram (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pot pre CEL QUI")
                        .trigger(akramRematchTrigger())
                        .providedGameAction(akramRematchCombat()));

        add(cards, CardBuilder.create("200034")
                        .name("Aksinya Daclau (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel tha ANI FOR PRE PRO")
                        .gameAction(aksinyaRedirectBleed()));

        add(cards, CardBuilder.create("200035")
                        .name("Al-Ashrad, Amr of Alamut (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus obf CEL QUI THA")
                        .bloodCursed()
                        .bleed(2)
                        .gameAction(alAshradBurnClanLocation()));

        add(cards, CardBuilder.create("200036")
                        .name("Al-Ashrad, Amr of Alamut (G2 ADV)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS CEL OBF QUI THA")
                        .bloodCursed()
                        .advanced()
                        .allowsFirstRoundBloodSorceryStrike()
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.INNER_CIRCLE, "Al-Ashrad (MERGED: Banu Haqim Inner Circle)"))
                        .actionModifier(mergedFlatBleed(1)));

        add(cards, CardBuilder.create("200037")
                        .name("Al-Muntaquim, The Avenger (G4)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf pre FOR POT TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .attributeEffect(alMuntaquimBleedBonusEffect())
                        .trigger(alMuntaquimGehennaUnlockTrigger())
                        .providedGameAction(alMuntaquimBurnCaitiffForBleed())
                        .providedGameAction(alMuntaquimGehennaUnlock()));

        add(cards, CardBuilder.create("200038")
                        .name("Al-Muntathir, God's Witness (G5)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("obf qui AUS FOR PRE TEM")
                        .scarce()
                        .blackHand()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .trigger(alMuntathirClanLimitTrigger()));

        add(cards, CardBuilder.create("200039")
                        .name("Alab\u00e1strom (G6)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus cel for POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .providedGameAction(alabastromUnlockGargoyle()));

        add(cards, CardBuilder.create("200040")
                        .name("Alan Sovereign (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre AUS DOM")
                        .trigger(alanSovereignInvestmentTrigger()));

        add(cards, CardBuilder.create("200041")
                        .name("Alan Sovereign (G3 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre AUS DOM")
                        .advanced()
                        .alternateCostSource(alanAdvEquipAlternateCostSource())
                        .providedGameAction(alanAdvEquipFromInvestment())
                        .providedGameAction(alanAdvMergedMasterWithdraw()));

        add(cards, CardBuilder.create("200042")
                        .name("Alcoan (G6)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS CEL NEC")
                        .providedGameAction(alcoanPeekOpposingHand()));

        add(cards, CardBuilder.create("200043")
                        .name("Aleister Crowley (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf DEM PRE THA")
                        .frenzyImmune());

        add(cards, CardBuilder.create("200044")
                        .name("Alejandro Aguirre (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus dom tha")
                        .providedGameAction(alejandroPreRangeDamage()));

        add(cards, CardBuilder.create("201717")
                        .name("Alek K\u00f6nig (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("OBL"));

        add(cards, CardBuilder.create("200045")
                        .name("Aleph (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom AUS"));

        add(cards, CardBuilder.create("200046")
                        .name("Alessandro Garcia (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pre pro")
                        .attributeEffect(CryptCardHelpers.conditionalOpponentClanStrength(
                                "Alessandro Garcia", "Lasombra")));

        add(cards, CardBuilder.create("200047")
                        .name("Alex Camille (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for obf PRO")
                        .gameAction(CryptCardHelpers.burnBloodForIntercept(
                                "200047", "Alex Camille", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200048")
                        .name("Alex Wilkins (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel")
                        .trigger(CryptCardHelpers.recordBleedTargetPlayerTrigger(
                                "200048", "Alex Wilkins", ALEX_WILKINS_STEAL_PLAYER))
                        .providedGameAction(alexWilkinsStealOption()));

        add(cards, CardBuilder.create("201529")
                        .name("Alexa Draper (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Melbourne")
                        .disciplines("for pot DOM PRE")
                        .providedGameAction(pollingDiscardForVote(
                                "201529:vote",
                                "Alexa Draper: Discard [dom] for +1 Vote",
                                card -> card.get(Disciplines.DOMINATE) != null)));

        add(cards, CardBuilder.create("201530")
                        .name("Alexander Silverson (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Birmingham")
                        .disciplines("pre AUS DOM OBF")
                        .referendumModifier(CryptCardHelpers.callerVampiresMustBurnBloodToVoteAgainst()));

        add(cards, CardBuilder.create("200049")
                        .name("Alexandra (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("dom ANI AUS CEL PRE")
                        .bleed(3)
                        .providedGameAction(alexandraLockOrUnlockToreador()));

        add(cards, CardBuilder.create("200050")
                        .name("Alexis Sorokin (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for CEL CHI OBF PRO")
                        .redList()
                        .gameAction(alexisSorokinDodge())
                        .gameAction(alexisSorokinStealEquipment())
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Toreador", 1)));

        add(cards, CardBuilder.create("200051")
                        .name("Alfred Benezri (G3)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus dom PRE THA")
                        .attributeEffect(alfredAllyStrengthPenalty()));

        add(cards, CardBuilder.create("200052")
                        .name("Alfred Benezri (G3 ADV)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus dom PRE THA")
                        .advanced()
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.ARCHBISHOP, "Alfred Benezri (MERGED: Archbishop of Montreal)"))
                        .attributeEffect(CryptCardHelpers.mergedCityEffect(
                                "Montreal", "Alfred Benezri (MERGED: Archbishop of Montreal)"))
                        .providedGameAction(alfredAdvEndSabbatCombat())
                        .providedGameAction(alfredAdvMergedPollingVote()));

        add(cards, CardBuilder.create("201738")
                        .name("Algirdas, The Solar Prophet (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pot ANI CEL THA")
                        .path("Caine")
                        .costModifier(ctx -> {
                            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null
                                    || ctx.card().isCrypt()
                                    || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            if (ctx.actionType() != null && ctx.actionType() != GameActionType.COMBAT) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            String cardType = ctx.card().get(Card.TYPE);
                            if (cardType == null || !cardType.contains("Combat")) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            boolean isStrikeCard = ctx.game().view().currentGameAction()
                                    .filter(ga -> ctx.card().id().equals(ga.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .flatMap(ga -> ga.definition().combatEffectDefinition())
                                    .map(d -> d.strikeDefinition().isPresent())
                                    .orElseGet(() -> ctx.card().definedCombatEffectDefinitions().stream()
                                            .anyMatch(d -> d.strikeDefinition().isPresent()));
                            if (!isStrikeCard || !CardRequirements.isVampire().test(ctx.game(), ctx.payingMinion())) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            CombatView combat = ctx.game().view().currentCombat().orElse(null);
                            if (combat == null) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            UUID payerId = ctx.payingMinion().id();
                            UUID opponentId;
                            if (payerId.equals(combat.actingMinionId())) {
                                opponentId = combat.defendingMinionId();
                            } else if (payerId.equals(combat.defendingMinionId())) {
                                opponentId = combat.actingMinionId();
                            } else {
                                return CostModifier.CostDelta.ZERO;
                            }
                            View opponent = opponentId != null ? ctx.game().getView(opponentId) : null;
                            if (opponent == null || opponent.isContested()
                                    || !"201738".equals(opponent.optionalString(Attributes.CARD_ID).orElse(null))) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            int payerCap = ctx.payingMinion().integerValue(Attributes.CAPACITY, 0).value();
                            int algirdasCap = opponent.integerValue(Attributes.CAPACITY, 0).value();
                            return payerCap < algirdasCap ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                        }));
    }

    /**
     * Registers part 3 of CryptCardsAaToAl (15 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200053")
                        .name("Ali Kar (G3)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf qui")
                        .bloodCursed());

        add(cards, CardBuilder.create("201531")
                        .name("Alice Chen (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Nairobi")
                        .disciplines("dom obf FOR PRE"));

        add(cards, CardBuilder.create("200054")
                        .name("Alicia Barrows (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Mexico City")
                        .disciplines("AUS DEM OBF POT PRE")
                        .providedGameAction(aliciaBarrowsDiscardGehenna()));

        add(cards, CardBuilder.create("201575")
                        .name("Alicia Cortez (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Tampa")
                        .disciplines("CEL DOM OBT")
                        .providedGameAction(aliciaCortezPostActionLock()));

        add(cards, CardBuilder.create("201576")
                        .name("Aline G\u00e4deke (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Mannheim")
                        .disciplines("cel POT PRE")
                        .providedGameAction(alineUnlockAfterAnarchAction()));

        add(cards, CardBuilder.create("200055")
                        .name("Allanyan Serata (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani AUS CEL OBT PRE")
                        .strength(2));

        add(cards, CardBuilder.create("200056")
                        .name("Allison Maller (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot pre"));

        add(cards, CardBuilder.create("200057")
                        .name("Allonzo Montoya (G3)")
                        .type("Vampire")
                        .clan("Abomination")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus OBF SER")
                        .scarce()
                        .sterile()
                        .actionModifier(cannotBlockUndirectedActions())
                        .actionModifier(CryptCardHelpers.stealthOnDiscipline(Disciplines.SERPENTIS, 1)));

        add(cards, CardBuilder.create("200058")
                        .name("Almiro Suarez (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus"));

        add(cards, CardBuilder.create("200059")
                        .name("Almodo Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom pot"));

        add(cards, CardBuilder.create("200060")
                        .name("Alonso Petrodon (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("for tha ANI DOM OBF POT")
                        .bleed(2)
                        .trigger(alonsoBleedDamageAnarchsTrigger()));

        add(cards, CardBuilder.create("200061")
                        .name("Alonzo Guillen (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pot OBF")
                        .providedGameAction(alonzoBurnEdgeLookAtHand()));

        add(cards, CardBuilder.create("200062")
                        .name("Alu (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf")
                        .bloodCursed());

        add(cards, CardBuilder.create("201577")
                        .name("Aluc Romas de Leon (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus obf pro PRE"));

        add(cards, CardBuilder.create("200063")
                        .name("Alvaro, The Scion of Angelica (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Pittsburgh")
                        .disciplines("dom pre OBT POT")
                        .bleed(2)
                        .trigger(alvaroAbstainTrigger())
                        .providedGameAction(alvaroAbstainGainBlood()));
    }

/** Self-expiring EOT marker on a player indicating they put a Gehenna card in play this turn ({@code Afifa, The Herald} {@code 200018}). */
    private static final String AFIFA_GEHENNA_PLAYED_THIS_TURN =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("afifaGehennaPlayedThisTurn");

/** Serialized flag key on {@code Aisata Swanou} while her master-phase return is pending. */
    public static final String AISATA_RETURN_PENDING = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("aisataReturnPending");

/** Serialized referendum UUID on {@code Aisha az-Zahra} enforcing once-per-referendum usage. */
    private static final String AISHA_USED_REF = "aishaUsedRef";

/** Serialized UUID of the opposing minion eligible for {@code Akram} ({@code 200033}) rematch combat. */
    private static final String AKRAM_REMATCH_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("akramRematchTarget");

/** Serialized UUID attribute on {@code Alex Wilkins} naming the Methuselah he just bled. */
    private static final String ALEX_WILKINS_STEAL_PLAYER = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("alexWilkinsStealPlayer");

/** Serialized vampire attribute storing the referendum UUID in which Alfred (ADV) used his polling ability. */
    private static final String ALFRED_ADV_USED_REF = "usedRef:200052";

/** Serialized hand summary attribute recorded by {@code Alicia Barrows} ({@code 200054}) when inspecting an opponent's hand. */
    public static final String ALICIA_REVEALED_HAND = "aliciaRevealedHand";

/** Serialized vampire attribute storing the last hand summary Alonzo Guillen inspected. */
    private static final String ALONZO_LAST_REVEALED_HAND = "alonzoLastRevealedHand";

/** Serialized vampire attribute storing the last player UUID whose hand Alonzo Guillen inspected. */
    public static final String ALONZO_LAST_REVEALED_PLAYER = "alonzoLastRevealedPlayer";

/** Serialized flag set on {@code Alvaro} ({@code 200063}) after abstaining in a resolved political action. */
    private static final String ALVARO_ABSTAIN_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("alvaroAbstainReady");

/** Permanent integer attribute counting Caitiff burned by {@code Al-Muntaquim, The Avenger} ({@code 200037}) for +1 bleed each. */
    private static final String AL_MUNTAQUIM_BLEED_BONUS = "alMuntaquimBleedBonus";

/** Self-expiring EOT marker arming optional unlock for {@code Al-Muntaquim, The Avenger} ({@code 200037}) after a Gehenna event is played. */
    private static final String AL_MUNTAQUIM_UNLOCK_READY =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("alMuntaquimUnlockReady");

    /**
     * Builds the optional post-political-action unlock ability of {@code Aaradhya, The Callous Tyrant}
     * ({@code 201733}): can unlock after performing a successful political action (even if the
     * referendum failed; usable when in torpor per [LSJ 20011022]).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder aaradhyaPostActionUnlock() {
        String actionId = "201733:unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Aaradhya: Unlock After Successful Political Action")
                .use()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.isUsedInAction(actionId)
                            || subject == null || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.POLITICAL
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || !provider.id().equals(action.actingMinionId())) {
                        return false;
                    }
                    return (action.state() == ActionState.POST_ACTION
                            || game.view().currentWindow() == GameWindow.POST_ACTION)
                            && Optional.of(subject.id()).equals(action.impulsePlayerId());
                })
                .evaluate((game, av) -> av.provider().ifPresent(aaradhya -> {
                    aaradhya.set(Attributes.LOCKED, false);
                    aaradhya.markUsedInAction(actionId);
                }));
    }

    /**
     * Builds the stealth-granting ability of {@code Abderrahim, Death's Hand} ({@code 201734}):
     * during an action, burn 1 blood to give an ally or younger vampire you control +1 stealth
     * (usable when in torpor per [LSJ 20011022]).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder abderrahimGrantStealth() {
        String actionId = "201734:stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Abderrahim: Burn 1 Blood for +1 Stealth to Controlled Ally or Younger Vampire")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedInAction(actionId)
                            || subject == null || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()) {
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
                    if (actor == null || actor.id().equals(provider.id())
                            || !subject.id().equals(actor.optionalId(Attributes.CONTROLLER).orElse(null))) {
                        return false;
                    }
                    if (isAlly().test(game, actor)) {
                        return true;
                    }
                    if (isVampire().test(game, actor)) {
                        int abCap = provider.integerValue(Attributes.CAPACITY, 0).value();
                        int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                        return actorCap < abCap;
                    }
                    return false;
                })
                .evaluate((game, av) -> av.provider().ifPresent(abderrahim -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    StandardGameActions.payBlood(abderrahim, 1);
                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    abderrahim.markUsedInAction(actionId);
                }));
    }

    /**
     * Builds the innate combat strike of {@code Agnieszka, Tempter of Legions} ({@code 201736}):
     * burn 1 blood to strike: combat ends.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder agnieszkaStrikeCombatEnds() {
        String actionId = "201736:strike_combat_ends";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Agnieszka: Burn 1 Blood to Strike: Combat Ends")
                .combat(CombatEffectDefinition.builder("201736:sce_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("201736:sce_strike", StrikeKind.COMBAT_ENDS)
                                .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isContested()))
                .evaluate((game, av) -> av.subject().ifPresent(agnieszka -> StandardGameActions.payBlood(agnieszka, 1)));
    }

    /**
     * Builds the werewolf-combat effect definition for {@code Aiyana, The Wolfcatcher} ({@code 200032}):
     * optional press once per combat and burn 1 blood once per round to prevent all werewolf damage.
     * Uses non-empty {@code usableSteps} so it is attached only by {@link #aiyanaWerewolfCombatStartTrigger()}
     * when opposing a werewolf.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder aiyanaWerewolfCombatEffect() {
        return CombatEffectDefinition.builder("200032:vs_werewolf")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.PRESS, CombatStep.RESOLVE_STRIKES)
                .pressGrant(PressGrant.builder("200032:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build())
                .preventionSpec(net.vekn.vtes.effects.combat.DamagePreventionSpec.builder("200032:prevent_werewolf")
                        .amount(999)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION, DamageSourceKind.CARD, DamageSourceKind.RETAINER)
                        .duration(CombatEffectDuration.ROUND)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .bloodCost(1)
                        .build());
    }

    /**
     * Builds the combat-start trigger of {@code Aiyana, The Wolfcatcher} ({@code 200032}): attaches
     * {@code 200032:vs_werewolf} when Aiyana enters combat with a werewolf.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder aiyanaWerewolfCombatStartTrigger() {
        return TriggerDefinitionBuilder.create("200032:werewolf_combat_start")
                .name("Aiyana: Optional Press and Prevent Werewolf Damage")
                .onCombatStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(aiyana -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || !combat.isCombatant(aiyana.id())) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(aiyana.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            if (!CryptCardHelpers.isWerewolf(opp)) {
                                return;
                            }
                            CombatEffectDefinition def = game.combatEffectDefinitions().byId("200032:vs_werewolf");
                            net.vekn.vtes.views.CombatEffectView.builder(game)
                                    .combatId(combat.id())
                                    .definitionId(def.id())
                                    .duration(def.duration())
                                    .usesRemaining(def.initialUses())
                                    .index(combat.nextEffectSequence())
                                    .subjectId(aiyana.id())
                                    .sourceCardId(aiyana.id())
                                    .cardId("200032")
                                    .build();
                            combat.reconcile();
                        }));
    }

/**
     * Builds the unlock action of {@code Abdelsobek} ({@code 200005}): unlock a vampire or mummy
     * you control as a +1 stealth action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder abdelsobekUnlockAction() {
        String actionId = "200005:unlock_vampire_or_mummy";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Abdelsobek: Unlock a Vampire or Mummy You Control (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .ifPresent(target -> target.set(Attributes.LOCKED, false))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> isLockedControlledVampireOrMummy(av.game(), actor, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && game.views()
                                .anyMatch(v -> isLockedControlledVampireOrMummy(game, actor, v))));
    }

/**
     * Builds the discard-Blood-Sorcery ability of {@code Abraham DuSable} ({@code 201623}): during
     * an action, discard a card requiring Blood Sorcery ({@code tha}) for +1 stealth (if acting)
     * or +1 intercept (if blocking).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder abrahamDiscardThaForStealthOrIntercept() {
        String actionId = "201623:discard_tha";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Abraham DuSable: Discard [tha] Card for +1 Stealth or +1 Intercept")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider().map(ab -> av.game().view()
                                .player(ab.controllerId()).hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> card.get(Disciplines.THAUMATURGY) != null
                                                && !card.get(Disciplines.THAUMATURGY).isBlank())
                                        .orElse(false))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedInAction(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                .filter(a -> a.blockingMinionId().isPresent())
                                .filter(a -> Optional.of(subject.id()).equals(a.impulsePlayerId()))
                                .filter(a -> (provider.id().equals(a.actingMinionId())
                                                && a.intercept() >= a.stealth())
                                        || (a.blockingMinionId().map(provider.id()::equals).orElse(false)
                                                && a.stealth() > a.intercept()))
                                .isPresent()
                        && game.view().player(subject.id()).hand().stream()
                                .anyMatch(c -> c.optionalCard()
                                        .map(card -> card.get(Disciplines.THAUMATURGY) != null
                                                && !card.get(Disciplines.THAUMATURGY).isBlank())
                                        .orElse(false)))
                .evaluate((game, av) -> av.provider().ifPresent(ab -> {
                    PlayerView ctrl = game.view().player(ab.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(card -> {
                                if (ctrl != null && card instanceof CardView cv) {
                                    ctrl.discardCard(cv);
                                } else {
                                    card.moveTo(Region.ASH_HEAP);
                                    if (ctrl != null) {
                                        ctrl.reconcile();
                                    }
                                }
                            });
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (ab.id().equals(action.actingMinionId())) {
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    } else {
                        action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                    }
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    ab.markUsedInAction(actionId);
                }));
    }

/**
     * Cost modifier for {@code Adana de Sforza} ({@code 200011}): combat cards cost Adana 1 fewer
     * blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier adanaCombatDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || ctx.card().isCrypt()
                    || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())
                    || !"200011".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean isCombat = ctx.actionType() == GameActionType.COMBAT
                    || (ctx.actionType() == null && "Combat".equalsIgnoreCase(ctx.card().get(Card.TYPE)));
            return (isCombat && ctx.baseBloodCost() + ctx.variableBloodCost() > 0)
                    ? CostModifier.CostDelta.blood(-1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

private static ActionModifier adhiamboWeaponOrEnterCombatStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                boolean isWeaponEquip = action.sourceCard()
                        .filter(sc -> sc.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED)
                        .flatMap(View::optionalCard)
                        .filter(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                        .flatMap(Card::weaponDefinition)
                        .isPresent();
                boolean isEnterCombat = action.actionKind() == ActionKind.ENTER_COMBAT
                        || (action.actionDefinitionId() != null
                                && action.actionDefinitionId().endsWith(":enter_combat"));
                return (isWeaponEquip || isEnterCombat) ? 1 : 0;
            }
        };
    }

/**
     * Builds the enter-combat action of {@code Adisa} ({@code 201636}): enter combat with an ally
     * or younger vampire as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder adisaRush() {
        return CryptCardHelpers.enterCombatAction(
                "201636", "Adisa: Enter Combat with Ally or Younger Vampire", 0, 0,
                (actor, cand) -> isAlly().test(actor.game(), cand)
                        || (isVampire().test(actor.game(), cand)
                                && cand.integerValue(Attributes.CAPACITY, 0).value()
                                        < actor.integerValue(Attributes.CAPACITY, 0).value()));
    }

/**
     * Builds the directed enter-combat action of {@code Adonai} ({@code 200014}): enter combat
     * with any ready Camarilla vampire controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder adonaiEnterCombatCamarilla() {
        String actionId = "200014:enter_combat_camarilla";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Adonai: Enter Combat with Another Methuselah's Camarilla Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> findOtherPlayerCamarillaVampires(av.game(), actor))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findOtherPlayerCamarillaVampires(game, actor).isEmpty()));
    }

/**
     * Builds the innate press-to-continue combat effect of {@code Adrino Manauara} ({@code 201664}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder adrinoPressToContinue() {
        return CombatEffectDefinition.builder("201664:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201664:press")
                        .direction(PressDirection.CONTINUE)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .mandatory()
                        .build());
    }

/**
     * Builds the combat effect of {@code Aeron} ({@code 200017}): opposing minions take +1
     * environmental damage during strike resolution at close range, and once each combat Aeron may
     * burn 1 blood for a press.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder aeronCombatEffect() {
        return CombatEffectDefinition.builder("200017:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200017:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .bloodCost(1)
                        .build())
                .onStrikeResolve((game, combat, effect) -> {
                    if (combat.range() != CombatRange.CLOSE) {
                        return;
                    }
                    UUID aeronId = effect.subjectId().orElse(null);
                    if (aeronId == null || !game.hasView(aeronId)) {
                        return;
                    }
                    View aeron = game.getView(aeronId);
                    if (aeron.isContested()
                            || aeron.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(aeronId);
                    if (oppId == null || !game.hasView(oppId)) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    if (opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                        return;
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(oppId)
                            .sourceKind(DamageSourceKind.CARD)
                            .sourceEntityId(aeronId)
                            .sourceCardId("200017")
                            .damageType(DamageType.NORMAL)
                            .initialAmount(1)
                            .build());
                });
    }

/**
     * Builds the discard-phase alternate blood burn of {@code Afifa, The Herald} ({@code 200018}):
     * burn 1 blood on another ready vampire you control instead of burning 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder afifaDiscardBurnBlood() {
        return GameActionDefinitionBuilder.create("200018:discard_burn_blood")
                .name("Afifa, The Herald: Burn 1 Blood on Another Ready Vampire (No Gehenna Card Played)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.DISCARD), inWindow(GameWindow.DISCARD_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> game.view().currentGameAction().isEmpty()
                        && afifaDiscardObligationPending(game, provider, subject)
                        && !otherReadyControlledVampiresWithBlood(game, provider).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready vampire you control to burn 1 blood")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(p -> otherReadyControlledVampiresWithBlood(av.game(), p).stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(afifa -> {
                    View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                    StandardGameActions.payBlood(target, 1);
                    afifa.markUsedThisTurn();
                }));
    }

/**
     * Builds the mandatory discard-phase pool burn fallback of {@code Afifa, The Herald}
     * ({@code 200018}): if controller did not put a Gehenna card in play during their discard
     * phase, burn 1 pool (alternative to burning 1 blood on another ready vampire).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder afifaDiscardBurnPool() {
        return GameActionDefinitionBuilder.create("200018:discard_burn_pool")
                .name("Afifa, The Herald: Burn 1 Pool (No Gehenna Card Played)")
                .use()
                .mandatory()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.DISCARD), inWindow(GameWindow.DISCARD_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> game.view().currentGameAction().isEmpty()
                        && afifaDiscardObligationPending(game, provider, subject))
                .evaluate((game, av) -> av.provider().ifPresent(afifa -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    StandardGameActions.payPool(game, ctrl, 1);
                    afifa.markUsedThisTurn();
                }));
    }

private static boolean afifaDiscardObligationPending(Game game, View provider, View subject) {
        if (provider == null || !provider.isInPlay() || provider.isContested()
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || provider.isUsedThisTurn()
                || subject == null || !subject.id().equals(provider.controllerId())) {
            return false;
        }
        PlayerView ctrl = game.view().player(subject.id());
        return !ctrl.optionalBoolean(AFIFA_GEHENNA_PLAYED_THIS_TURN, false);
    }

private static TriggerDefinitionBuilder afifaGehennaPreyPoolTrigger() {
        return TriggerDefinitionBuilder.create("200018:gehenna_prey_burn_pool")
                .name("Afifa, The Herald: Prey Burns 1 Pool When Controller Plays Gehenna Card")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(afifa -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            UUID actingPlayerId = context.actingPlayerId().orElse(null);
                            if (playedCard == null || !playedCard.isGehenna()
                                    || actingPlayerId == null
                                    || !actingPlayerId.equals(afifa.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            PlayerView ctrlPlayer = game.view().player(actingPlayerId);
                            if (ctrlPlayer == null) {
                                return;
                            }
                            if (game.view().phase() == Phase.DISCARD) {
                                ctrlPlayer.set(AFIFA_GEHENNA_PLAYED_THIS_TURN, true);
                            }
                            if (afifa.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                PlayerView prey = ctrlPlayer.prey();
                                if (prey != null && !prey.isOusted() && !prey.id().equals(ctrlPlayer.id())) {
                                    StandardGameActions.payPool(game, prey, 1);
                                }
                            }
                        }));
    }

/**
     * Builds the influence-phase training ability of {@code Aimee Laroux} ({@code 200026}):
     * burn 1 pool and use 4 transfers to give Aimee +1 level of Melpominee {@code [mel]}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder aimeeGainMelpominee() {
        return GameActionDefinitionBuilder.create("200026:gain_melpominee")
                .name("Aimee Laroux: Burn 1 Pool & 4 Transfers for +1 Level of Melpominee")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), inWindow(GameWindow.INFLUENCE_PHASE),
                        isActivePlayer(), canPayPool(1)))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject == null || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    if (ctrl.transfers() < 4) {
                        return false;
                    }
                    DisciplineLevel current = provider.enumValue(
                            Disciplines.MELPOMINEE, DisciplineLevel.class, DisciplineLevel.NONE).value();
                    return current != DisciplineLevel.SUPERIOR;
                })
                .evaluate((game, av) -> av.provider().ifPresent(aimee -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    StandardGameActions.payPool(game, ctrl, 1);
                    ctrl.set(Attributes.TRANSFERS, ctrl.transfers() - 4);
                    DisciplineLevel current = aimee.enumValue(
                            Disciplines.MELPOMINEE, DisciplineLevel.class, DisciplineLevel.NONE).value();
                    DisciplineLevel next = current == DisciplineLevel.NONE
                            ? DisciplineLevel.INFERIOR
                            : DisciplineLevel.SUPERIOR;
                    aimee.set(Disciplines.MELPOMINEE, next.name());
                }));
    }

/**
     * Builds step 1 of {@code Aisata Swanou}'s ({@code 200028}) master-phase ability: once per
     * master phase, draw 1 card and schedule a mandatory move of 1 hand card to the ash heap or
     * top of the library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder aisataMasterDraw() {
        String actionId = "200028:master_draw";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Aisata Swanou: Draw 1 Card and Return 1 Card")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.MASTER).test(game, subject)
                        && inWindow(GameWindow.MASTER_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && !provider.isUsedThisTurn(actionId)
                        && !provider.optionalBoolean(AISATA_RETURN_PENDING, false)
                        && !game.view().player(subject.id()).library().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(aisata -> {
                    PlayerView ctrl = game.view().player(aisata.controllerId());
                    aisata.markUsedThisTurn(actionId);
                    ctrl.drawCard();
                    if (!ctrl.hand().isEmpty()) {
                        aisata.set(AISATA_RETURN_PENDING, true);
                    }
                }));
    }

/**
     * Builds step 2 (mandatory follow-up) of {@code Aisata Swanou}'s ({@code 200028}) master-phase
     * ability: move a card from hand to either the ash heap or the top of the library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder aisataMasterReturn() {
        String actionId = "200028:master_return";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Aisata Swanou: Move Hand Card to Ash Heap or Top of Library")
                .use()
                .mandatory()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(p -> av.game().view().player(p.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(av -> List.of(
                                new ArgumentPromptSpec.OptionItem("TOP_OF_LIBRARY", "Move to top of library"),
                                new ArgumentPromptSpec.OptionItem("ASH_HEAP", "Move to ash heap")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.MASTER).test(game, subject)
                        && inWindow(GameWindow.MASTER_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalBoolean(AISATA_RETURN_PENDING, false)
                        && !game.view().player(subject.id()).hand().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(aisata -> {
                    aisata.set(AISATA_RETURN_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(aisata.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, CardView.class))
                            .ifPresent(card -> {
                                String dest = av.optionalString(Attributes.OPTION).orElse("ASH_HEAP");
                                if ("TOP_OF_LIBRARY".equalsIgnoreCase(dest)) {
                                    moveToTopOfLibrary(ctrl, card);
                                } else {
                                    ctrl.discardCard(card);
                                }
                            });
                }));
    }

/**
     * Builds the polling-step vote boost of {@code Aisha az-Zahra} ({@code 200030}): once per
     * referendum during the polling step (not auto-passing), burn 1 blood (usable while locked)
     * to gain +1 vote for each ready Anarch controlled by Aisha's controller.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder aishaPollingVotes() {
        String actionId = "200030:polling_anarch_votes";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Aisha az-Zahra: Burn 1 Blood for +1 Vote per Ready Anarch You Control")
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
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || (ref.impulsePlayerId().isPresent()
                                    && !Optional.of(subject.id()).equals(ref.impulsePlayerId()))) {
                        return false;
                    }
                    return !ref.hasUsedPollingAbility(provider.id(), actionId);
                })
                .evaluate((game, av) -> av.provider().ifPresent(aisha -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    if (aisha.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(aisha, 1);
                        ref.markPollingAbilityUsed(aisha.id(), actionId);
                        aisha.set(AISHA_USED_REF, ref.id().toString());
                        UUID ctrlId = aisha.controllerId();
                        int readyAnarchs = (int) game.views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(game, v) && hasSect(Sect.ANARCH).test(game, v))
                                .count();
                        if (readyAnarchs > 0) {
                            ref.addMinionBonusVotes(aisha.id(), readyAnarchs);
                        }
                    }
                }));
    }

/**
     * Builds the once-per-turn rematch combat ability of {@code Akram} ({@code 200033}): after
     * completing combat, if Akram and the opposing minion are still ready, burn 1 blood to begin
     * another combat with the opposing minion.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder akramRematchCombat() {
        String actionId = "200033:rematch_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Akram: Burn 1 Blood to Begin Another Combat with Opposing Minion")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentCombat().isPresent()
                            || game.view().currentGameAction().isPresent()
                            || game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent()) {
                        return false;
                    }
                    UUID oppId = provider.optionalId(AKRAM_REMATCH_TARGET).orElse(null);
                    if (oppId == null || !game.hasView(oppId)) {
                        return false;
                    }
                    View opp = game.getView(oppId);
                    return opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !opp.isContested();
                })
                .evaluate((game, av) -> av.provider().ifPresent(akram -> {
                    UUID oppId = akram.optionalId(AKRAM_REMATCH_TARGET).orElse(null);
                    if (oppId == null || !game.hasView(oppId) || akram.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    if (opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || opp.isContested()) {
                        return;
                    }
                    StandardGameActions.payBlood(akram, 1);
                    akram.markUsedThisTurn(actionId);
                    akram.set(AKRAM_REMATCH_TARGET, (UUID) null);
                    game.view().currentAction().ifPresent(a -> a.set(Attributes.CONTINUE_ACTION_AFTER_COMBAT, false));
                    CombatView.createStandalone(game, akram.id(), opp.id());
                }));
    }

private static TriggerDefinitionBuilder akramRematchTrigger() {
        return CryptCardHelpers.readyRematchTargetTrigger("200033", "Akram", AKRAM_REMATCH_TARGET);
    }

/**
     * Builds the bleed-redirection ability of {@code Aksinya Daclau} ({@code 200034}): once each
     * turn after blocks are declined on a bleed against you, if Aksinya is ready and unlocked,
     * discard a Master card from hand to redirect the bleed to any other Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder aksinyaRedirectBleed() {
        String actionId = "200034:redirect_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Aksinya Daclau: Discard Master to Redirect Bleed")
                .reaction(ActionEffectDefinition.reaction()
                        .onAttach(StandardGameActions.redirectBleedOnAttach(false)))
                .assignable(isVampire())
                .usable(allOf(isReadyAndUnlocked(), inActionState(ActionState.BLOCKS_DECLINED),
                        isBleedAction(), isDirectedAtController()))
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null || !provider.id().equals(subject.id())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    boolean hasMasterInHand = ctrl.hand().stream()
                            .anyMatch(c -> c.optionalCard()
                                    .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                                    .orElse(false));
                    return hasMasterInHand && !redirectCandidatePlayers(game, provider.controllerId()).isEmpty();
                })
                .argument(EntityChoiceArgument.builder(Attributes.SOURCE_CARD)
                        .description("Choose a Master card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                                        .orElse(false))
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose another Methuselah to redirect the bleed to")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> redirectCandidatePlayers(av.game(), av.controllerId()))
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(aksinya -> {
                    UUID masterCardId = av.mandatoryId(Attributes.SOURCE_CARD);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), masterCardId);
                    aksinya.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the clan-location-burning directed action of {@code Al-Ashrad, Amr of Alamut}
     * ({@code 200035}): costs 2 blood to burn a location requiring a clan.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alAshradBurnClanLocation() {
        String actionId = "200035:burn_clan_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Al-Ashrad: Burn a Location Requiring a Clan (2 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (actor.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                StandardGameActions.payBlood(actor, 2);
                                action.targetCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(loc -> loc.burn(Region.ASH_HEAP));
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findClanLocations(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(2),
                        (game, actor) -> !findClanLocations(game).isEmpty()));
    }

/**
     * Builds the permanent bleed bonus attribute effect of {@code Al-Muntaquim, The Avenger}
     * ({@code 200037}), adding {@link #AL_MUNTAQUIM_BLEED_BONUS} to his bleed.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect alMuntaquimBleedBonusEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                int bonus = host != null ? host.optionalInteger(AL_MUNTAQUIM_BLEED_BONUS, 0) : 0;
                if (bonus <= 0) {
                    return current;
                }
                int base = Conversions.optionalInteger(current.value()).orElse(0);
                return current.alter(String.valueOf(base + bonus),
                        "Al-Muntaquim, The Avenger (+" + bonus + " bleed)");
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }
        };
    }

/**
     * Builds the unlock-phase Caitiff sacrifice of {@code Al-Muntaquim, The Avenger} ({@code 200037}):
     * burn a Caitiff you control for +1 bleed until the end of the game.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alMuntaquimBurnCaitiffForBleed() {
        String actionId = "200037:burn_caitiff_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Al-Muntaquim: Burn Controlled Caitiff for Permanent +1 Bleed")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isUsedThisTurn(actionId)
                        && game.view().currentGameAction().isEmpty()
                        && subject != null && subject.id().equals(provider.controllerId())
                        && !controlledCaitiffVampires(game, subject.id()).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a Caitiff you control to burn")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> controlledCaitiffVampires(av.game(), av.controllerId()).stream()
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(alMuntaquim -> {
                    View caitiff = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                    caitiff.burn(Region.ASH_HEAP);
                    alMuntaquim.set(AL_MUNTAQUIM_BLEED_BONUS,
                            alMuntaquim.optionalInteger(AL_MUNTAQUIM_BLEED_BONUS, 0) + 1);
                    alMuntaquim.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the optional Gehenna-event unlock of {@code Al-Muntaquim, The Avenger} ({@code 200037}):
     * after a Gehenna event is played, he can unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alMuntaquimGehennaUnlock() {
        return GameActionDefinitionBuilder.create("200037:gehenna_unlock")
                .name("Al-Muntaquim: Unlock After Gehenna Event Played")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(AL_MUNTAQUIM_UNLOCK_READY, false)
                        && game.view().currentGameAction().isEmpty()
                        && subject != null && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(alMuntaquim -> {
                    alMuntaquim.set(AL_MUNTAQUIM_UNLOCK_READY, (String) null);
                    alMuntaquim.set(Attributes.LOCKED, false);
                }));
    }

private static TriggerDefinitionBuilder alMuntaquimGehennaUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200037:gehenna_unlock")
                .name("Al-Muntaquim: Arm Unlock After Gehenna Event Played")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && v.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(al -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            if (playedCard != null && playedCard.isGehenna()
                                    && context.gameActionType().orElse(null) == GameActionType.EVENT) {
                                al.set(AL_MUNTAQUIM_UNLOCK_READY, true);
                            }
                        }));
    }

private static TriggerDefinitionBuilder alMuntathirClanLimitTrigger() {
        return TriggerDefinitionBuilder.create("200038:true_brujah_limit")
                .name("Al-Muntathir: Burn If Controller Controls 4+ True Brujah")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(al -> {
                            UUID ctrlId = al.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId == null) {
                                return;
                            }
                            long count = game.views()
                                    .filter(v -> v.isInPlay() && !v.isContested())
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(game, v))
                                    .filter(v -> CardRequirements.hasClan("True Brujah").test(game, v))
                                    .count();
                            if (count >= 4) {
                                al.burn(Region.ASH_HEAP);
                            }
                        }));
    }

/**
     * Builds the unlock ability of {@code Alabástrom} ({@code 200039}): once during controller's
     * turn while Alabástrom is ready, unlock another ready Gargoyle controlled by controller.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alabastromUnlockGargoyle() {
        String actionId = "200039:unlock_gargoyle";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alab\u00e1strom: Unlock Another Ready Gargoyle")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(al -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !v.id().equals(al.id()))
                                .filter(v -> al.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> hasClan("Gargoyle").test(av.game(), v))
                                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && game.view().currentGameAction().isEmpty()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && hasClan("Gargoyle").test(game, v)
                                && v.optionalBoolean(Attributes.LOCKED, false)))
                .evaluate((game, av) -> av.provider().ifPresent(al -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            target.set(Attributes.LOCKED, false);
                            al.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the investment-equip-funding ability of {@code Alan Sovereign (ADV)} ({@code 200041}):
     * while Alan is ready during an equip action by a controlled minion, move 1 counter from a
     * controlled investment card to your pool to help pay the pool cost of equipping.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static net.vekn.vtes.effects.CostModifier.AlternateCostSource alanAdvEquipAlternateCostSource() {
        return new net.vekn.vtes.effects.CostModifier.AlternateCostSource() {
            @Override
            public int availablePoolContribution(
                    net.vekn.vtes.effects.CostModifier.CostContext context, int effectiveBloodCost) {
                if (context == null || context.game() == null || context.payingPlayer() == null
                        || context.card() == null
                        || !"Equipment".equalsIgnoreCase(context.card().get(Card.TYPE))) {
                    return 0;
                }
                Game game = context.game();
                UUID playerId = context.payingPlayer().id();
                boolean alanReady = game.views().anyMatch(v ->
                        "200041".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
                if (!alanReady) {
                    return 0;
                }
                return game.views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> v.optionalCard().map(Card::isInvestment).orElse(false))
                        .mapToInt(v -> Math.max(0, v.optionalInteger(Attributes.BLOOD, 0)))
                        .sum();
            }
        };
    }

    private static GameActionDefinitionBuilder alanAdvEquipFromInvestment() {
        return GameActionDefinitionBuilder.create("200041:equip_from_investment")
                .name("Alan Sovereign (ADV): Pay 1 Equip Pool Cost from Controlled Investment Card")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> av.provider()
                                .map(a -> findInvestmentsWithBlood(av.game(), a.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usableInPayCost()
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    if (findInvestmentsWithBlood(game, provider.controllerId()).isEmpty()) {
                        return false;
                    }
                    return net.vekn.vtes.effects.CardCostCalculator.findActivePayCostView(game)
                            .filter(pay -> subject.id().equals(
                                    pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                            .filter(pay -> pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0)
                            .filter(pay -> isControlledEquipPayment(game, pay, subject.id()))
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(alan -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(inv -> {
                            int blood = inv.optionalInteger(Attributes.BLOOD, 0);
                            if (blood >= 1) {
                                inv.set(Attributes.BLOOD, blood - 1);
                                net.vekn.vtes.effects.CardCostCalculator.reduceRemainingCost(game, 0, 1);
                            }
                        })));
    }

    private static boolean isControlledEquipPayment(Game game, View pay, UUID controllerId) {
        View payingMinion = pay.optionalId(Attributes.COST_PAYING_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (payingMinion != null && !controllerId.equals(payingMinion.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        boolean isEquipCard = pay.optionalId(Attributes.COST_SOURCE_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .flatMap(View::optionalCard)
                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
        if (isEquipCard) {
            return true;
        }
        return pay.optionalId(Attributes.COST_TARGET_ACTION)
                .filter(game::hasView)
                .map(id -> game.getView(id, ActionView.class))
                .map(a -> a.actionKind() == ActionKind.EQUIP)
                .orElse(false);
    }

/**
     * Builds the {@code [MERGED]} master-phase investment withdrawal ability of {@code Alan
     * Sovereign (ADV)} ({@code 200041}): during your master phase while Alan is ready, move 1
     * counter from any investment card in play to your pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alanAdvMergedMasterWithdraw() {
        String actionId = "200041:merged_master_withdraw";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alan Sovereign (MERGED): Move 1 Counter from Any Investment Card to Your Pool")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findInvestmentsWithBlood(av.game(), null))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.MASTER
                        && game.view().currentWindow() == GameWindow.MASTER_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && !findInvestmentsWithBlood(game, null).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(alan -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(inv -> {
                            int blood = inv.optionalInteger(Attributes.BLOOD, 0);
                            PlayerView ctrl = game.view().player(alan.controllerId());
                            if (blood >= 1 && ctrl != null) {
                                inv.set(Attributes.BLOOD, blood - 1);
                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                alan.markUsedThisTurn(actionId);
                            }
                        })));
    }

private static TriggerDefinitionBuilder alanSovereignInvestmentTrigger() {
        return TriggerDefinitionBuilder.create("200040:investment_bonus_blood")
                .name("Alan Sovereign: +1 Counter on Played Investment Card")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(alan -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            String actionId = context.actionId().orElse(null);
                            UUID playedEntityId = context.subjectId();
                            if (playedCard == null
                                    || !playedCard.isInvestment()
                                    || actionId == null
                                    || !playedCard.gameActionIds().contains(actionId)
                                    || playedEntityId == null
                                    || !game.hasView(playedEntityId)) {
                                return;
                            }
                            View playedView = game.getView(playedEntityId);
                            UUID ctrlId = alan.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (playedView.isInPlay()
                                    && ctrlId != null
                                    && ctrlId.equals(playedView.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                playedView.set(Attributes.BLOOD, playedView.optionalInteger(Attributes.BLOOD, 0) + 1);
                            }
                        }));
    }

/**
     * Builds the combat hand-peek ability of {@code Alcoan} ({@code 200042}): in round 1 before
     * range against an ally or younger vampire, look at opposing controller's hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alcoanPeekOpposingHand() {
        String actionId = "200042:peek_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alcoan: Look at Opposing Controller's Hand")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.isUsedInCombat(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow().isCombatWindow()
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentCombat()
                                .filter(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE)
                                .filter(c -> c.isCombatant(provider.id()))
                                .filter(c -> c.impulsePlayerId().isEmpty()
                                        || Optional.of(subject.id()).equals(c.impulsePlayerId()))
                                .filter(c -> {
                                    UUID oppId = c.opposingMinionId(provider.id());
                                    if (oppId == null || !game.hasView(oppId)) {
                                        return false;
                                    }
                                    View opp = game.getView(oppId);
                                    boolean validTarget = isAlly().test(game, opp)
                                            || (isVampire().test(game, opp)
                                                    && opp.integerValue(Attributes.CAPACITY, 0).value()
                                                            < provider.integerValue(Attributes.CAPACITY, 0).value());
                                    return validTarget && !game.view().player(opp.controllerId()).hand().isEmpty();
                                })
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(alcoan -> {
                    CombatView c = game.view().mandatoryCurrentCombat();
                    UUID oppId = c.opposingMinionId(alcoan.id());
                    if (oppId != null && game.hasView(oppId)) {
                        List<CardView> oppHand = game.view().player(game.getView(oppId).controllerId()).hand();
                        if (!oppHand.isEmpty()) {
                            game.view().set(Attributes.LAST_REVEALED_CARD, oppHand.getFirst().id());
                        }
                        alcoan.markUsedInCombat(actionId);
                    }
                }));
    }

/**
     * Builds the pre-range ability of {@code Alejandro Aguirre} ({@code 200044}): if ready, lock
     * before range is determined in any combat that does not involve him to inflict 1 unpreventable
     * damage on each combatant.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alejandroPreRangeDamage() {
        return GameActionDefinitionBuilder.create("200044:pre_range_damage")
                .name("Alejandro Aguirre: Lock Before Range to Inflict 1 Unpreventable Damage on Each Combatant")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow().isCombatWindow()
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE)
                                .filter(c -> !c.isCombatant(provider.id()))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(alejandro -> {
    CombatView combat = game.view().mandatoryCurrentCombat();
                            alejandro.set(Attributes.LOCKED, true);
                            for (UUID targetId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(targetId)
                                        .sourceKind(DamageSourceKind.CARD)
                                        .sourceEntityId(alejandro.id())
                                        .sourceCardId("200044")
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(1)
                                        .unpreventable(true)
                                        .build());
                            }
                        }));
    }

/**
     * Builds the post-bleed steal ability of {@code Alex Wilkins} ({@code 200048}): if Alex
     * successfully bleeds, the target Methuselah can burn 1 additional pool to steal him after
     * resolution.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alexWilkinsStealOption() {
        String actionId = "200048:steal_alex";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alex Wilkins: Burn 1 Pool to Steal Alex")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || subject == null
                            || game.view().currentGameAction().isPresent()
                            || !provider.optionalId(ALEX_WILKINS_STEAL_PLAYER).map(subject.id()::equals).orElse(false)) {
                        return false;
                    }
                    PlayerView thief = game.view().player(subject.id());
                    return thief != null && !thief.isOusted() && thief.pool() >= 1;
                })
                .evaluate((game, av) -> av.provider().ifPresent(alex -> av.subject().ifPresent(targetPlayer -> {
                    alex.set(ALEX_WILKINS_STEAL_PLAYER, (UUID) null);
                    PlayerView thief = game.view().player(targetPlayer.id());
                    StandardGameActions.payPool(game, thief, 1);
                    StandardGameActions.transferPermanentControl(game, alex, thief);
                })));
    }

/**
     * Builds the once-per-turn lock/unlock ability of {@code Alexandra} ({@code 200049}): once
     * during controller's turn, lock or unlock another ready Toreador (usable in torpor per
     * {@code [LSJ 20011022]}; locking a blocking minion fails their block per {@code [LSJ 20010702]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alexandraLockOrUnlockToreador() {
        String actionId = "200049:lock_or_unlock_toreador";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alexandra: Lock or Unlock Another Ready Toreador (Once/Turn)")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(a -> findOtherReadyToreador(av.game(), a.id()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && game.view().currentGameAction().isEmpty()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && !findOtherReadyToreador(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(alex -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            boolean currentlyLocked = target.optionalBoolean(Attributes.LOCKED, false);
                            target.set(Attributes.LOCKED, !currentlyLocked);
                            alex.markUsedThisTurn(actionId);
                            if (!currentlyLocked) {
                                game.view().currentAction().ifPresent(ActionView::enforceBlockRestrictions);
                            }
                        })));
    }

/**
     * Builds the once-per-combat dodge strike of {@code Alexis Sorokin} ({@code 200050}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alexisSorokinDodge() {
        String actionId = "200050:dodge";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alexis Sorokin: Strike: Dodge (Once per Combat)")
                .combat(CombatEffectDefinition.builder("200050:dodge_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200050:dodge_strike", StrikeKind.DODGE)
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
                .evaluate((game, av) -> av.subject().ifPresent(a -> a.markUsedInCombat(actionId)));
    }

/**
     * Builds the directed equipment-steal action of {@code Alexis Sorokin} ({@code 200050}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alexisSorokinStealEquipment() {
        return GameActionDefinitionBuilder.create("200050:steal_equipment")
                .name("Alexis Sorokin: Steal an Equipment (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View alexis = action.actingMinion();
                            View host = action.targetMinion().orElse(null);
                            View eq = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (alexis == null || host == null || eq == null || !eq.isInPlay()) {
                                return;
                            }
                            host.detachView(eq);
                            eq.set(Attributes.CONTROLLER, alexis.controllerId());
                            alexis.attachView(eq);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.subject()
                                .map(a -> findMinionsWithEquipment(av.game(), a))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(av.game()::hasView)
                                .map(av.game()::getView)
                                .map(host -> host.attachedViews().stream()
                                        .filter(View::isInPlay)
                                        .filter(att -> att.optionalCard()
                                                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findMinionsWithEquipment(game, subject).isEmpty()));
    }

/**
     * Builds the pre-range combat-ending ability of {@code Alfred Benezri (ADV)} ({@code 200052}):
     * if ready, lock before range is determined to end combat involving two other Sabbat vampires.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alfredAdvEndSabbatCombat() {
        return GameActionDefinitionBuilder.create("200052:end_sabbat_combat")
                .name("Alfred Benezri (ADV): Lock Before Range to End Combat Between Two Other Sabbat Vampires")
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
                            || !game.view().currentWindow().isCombatWindow()
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || combat.step() != CombatStep.BEFORE_RANGE
                            || combat.isCombatant(provider.id())) {
                        return false;
                    }
                    View m1 = game.getView(combat.actingMinionId());
                    View m2 = game.getView(combat.defendingMinionId());
                    return CardRequirements.isVampire().test(game, m1)
                            && CardRequirements.hasSect(Sect.SABBAT).test(game, m1)
                            && CardRequirements.isVampire().test(game, m2)
                            && CardRequirements.hasSect(Sect.SABBAT).test(game, m2);
                })
                .evaluate((game, av) -> av.provider().ifPresent(alfred -> {
    CombatView combat = game.view().mandatoryCurrentCombat();
                            alfred.set(Attributes.LOCKED, true);
                            combat.enterEndOfCombat();
                        }));
    }

/**
     * Builds the {@code [MERGED]} polling ability of {@code Alfred Benezri (ADV)} ({@code 200052}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alfredAdvMergedPollingVote() {
        return CryptCardHelpers.pollingBurnBloodForVote(
                "200052:merged_vote",
                "Alfred Benezri (MERGED): Burn 1 Blood for +1 Vote",
                ALFRED_ADV_USED_REF,
                true);
    }

/**
     * Builds the conditional strength penalty of {@code Alfred Benezri} ({@code 200051}):
     * {@code -1} strength in combat with an ally.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect alfredAllyStrengthPenalty() {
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
                if (oppId == null || !game.hasView(oppId)
                        || !CardRequirements.isAlly().test(game, game.getView(oppId))) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(Math.max(0, base - 1)), "Alfred Benezri (-1 strength vs ally)");
            }
        };
    }

/**
     * Builds the Edge-gated hand inspection and Gehenna discard ability of {@code Alicia Barrows}
     * ({@code 200054}): during your unlock phase while holding the Edge, look at another
     * Methuselah's hand and discard up to 2 Gehenna event cards from it.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static List<UUID> aliciaGehennaCandidates(net.vekn.vtes.views.GameActionView av) {
        UUID targetPid = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
        if (targetPid == null) {
            return List.of();
        }
        PlayerView target = av.game().view().player(targetPid);
        if (target == null) {
            return List.of();
        }
        return target.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.isGehenna() && "Event".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static GameActionDefinitionBuilder aliciaBarrowsDiscardGehenna() {
        String actionId = "200054:edge_discard_gehenna";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alicia Barrows: Inspect Opponent Hand & Discard Up to 2 Gehenna Events")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isUsedThisTurn(actionId)
                        && game.view().currentGameAction().isEmpty()
                        && subject != null && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                        && game.view().players().stream()
                                .anyMatch(p -> !p.isOusted() && !p.id().equals(subject.id())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose another Methuselah whose hand to inspect")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.game().view().players().stream()
                                .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose up to 2 Gehenna event cards to discard from target hand")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(0, 2)
                        .maxSelections(av -> Math.min(2, aliciaGehennaCandidates(av).size()))
                        .candidates(CryptCardsAaToAl::aliciaGehennaCandidates)
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(alicia -> {
                    PlayerView target = game.view().player(av.mandatoryId(Attributes.TARGET_PLAYER));
                    String summary = target.hand().stream()
                            .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                            .reduce((a, b) -> a + ", " + b)
                            .orElse("");
                    alicia.set(ALICIA_REVEALED_HAND, summary);
                    String chosenRaw = av.optionalString(Attributes.TARGET_CARD).orElse("");
                    if (!chosenRaw.isBlank()) {
                        for (String token : chosenRaw.split(",")) {
                            String trimmed = token.trim();
                            if (!trimmed.isEmpty()) {
                                UUID cardId = UUID.fromString(trimmed);
                                if (game.hasView(cardId)) {
                                    StandardGameActions.discardCardFromHandWithoutDraw(game, target.id(), cardId);
                                }
                            }
                        }
                    }
                    alicia.markUsedThisTurn(actionId);
                }));
    }

private static List<View> aliciaCortezLockCandidates(Game game, View alicia, ActionView action) {
        UUID targetPlayerId = action.targetPlayerId()
                .or(() -> action.targetMinion().flatMap(m -> m.optionalId(Attributes.CONTROLLER)))
                .or(() -> action.targetCard().flatMap(c -> c.optionalId(Attributes.CONTROLLER)))
                .orElse(null);
        if (targetPlayerId == null) {
            return List.of();
        }
        int aliciaCap = alicia.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < aliciaCap)
                .toList();
    }

/**
     * Builds the post-action ability of {@code Alicia Cortez} ({@code 201575}): after Alicia
     * performs a successful directed action, discard a Political Action card to lock a younger
     * vampire controlled by the target Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder aliciaCortezPostActionLock() {
        String actionId = "201575:post_action_lock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alicia Cortez: Discard Political Action to Lock Younger Target Vampire")
                .use()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedInAction(actionId)
                            || subject == null || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || !action.isDirected()
                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                            || !provider.id().equals(action.actingMinionId())
                            || (action.state() != ActionState.POST_ACTION
                                    && game.view().currentWindow() != GameWindow.POST_ACTION)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    boolean hasPolitical = ctrl.hand().stream().anyMatch(CryptCardsAaToAl::isPoliticalActionCard);
                    return hasPolitical && !aliciaCortezLockCandidates(game, provider, action).isEmpty();
                })
                .argument(EntityChoiceArgument.builder(Attributes.SOURCE_CARD)
                        .description("Choose a Political Action card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .filter(CryptCardsAaToAl::isPoliticalActionCard)
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a younger vampire controlled by the target Methuselah to lock")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .flatMap(p -> av.game().view().currentAction()
                                        .map(act -> aliciaCortezLockCandidates(av.game(), p, act).stream()
                                                .map(View::id)
                                                .toList()))
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> av.provider().ifPresent(alicia -> {
                    UUID polCardId = av.mandatoryId(Attributes.SOURCE_CARD);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), polCardId);
                    View victim = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                    victim.set(Attributes.LOCKED, true);
                    alicia.markUsedInAction(actionId);
                }));
    }

/**
     * Builds the post-Anarch-action unlock ability of {@code Aline Gädeke} ({@code 201576}): once
     * each turn during the resolve-action ({@link ActionState#POST_ACTION}) step of a successful
     * action performed by another Anarch vampire controlled by Aline's controller, burn 1 blood to
     * unlock Aline.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alineUnlockAfterAnarchAction() {
        String actionId = "201576:unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Aline G\u00e4deke: Burn 1 Blood to Unlock After Controlled Anarch Action")
                .use()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || game.view().currentGameAction().isPresent()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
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
                    return actor != null
                            && !actor.id().equals(provider.id())
                            && subject.id().equals(actor.controllerId())
                            && isVampire().test(game, actor)
                            && hasSect(Sect.ANARCH).test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(aline -> {
                    StandardGameActions.payBlood(aline, 1);
                    aline.set(Attributes.LOCKED, false);
                    aline.markUsedThisTurn(actionId);
                    game.reconcile();
                }));
    }

private static TriggerDefinitionBuilder alonsoBleedDamageAnarchsTrigger() {
        return TriggerDefinitionBuilder.create("200060:bleed_damage_anarchs")
                .name("Alonso Petrodon: Damage Each Anarch Controlled by Bled Methuselah")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(alonso -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !alonso.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED
                                    || action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) <= 0) {
                                return;
                            }
                            UUID bleedTargetId = action.effectiveTargetPlayerId().orElse(null);
                            if (bleedTargetId != null) {
                                game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> bleedTargetId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> CardRequirements.isVampire().test(game, v)
                                                && CardRequirements.hasSect(Sect.ANARCH).test(game, v))
                                        .toList()
                                        .forEach(anarch -> CryptCardHelpers.applyOneDamageToMinion(game, anarch));
                            }
                        }));
    }

/**
     * Builds the Edge-burning hand-inspection ability of {@code Alonzo Guillen} ({@code 200061}):
     * during your unlock phase or discard phase, if ready, burn The Edge to look at another
     * Methuselah's hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alonzoBurnEdgeLookAtHand() {
        return GameActionDefinitionBuilder.create("200061:burn_edge_look")
                .name("Alonzo Guillen: Burn The Edge to Look at Another Methuselah's Hand")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.game().view().players().stream()
                                .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    Phase phase = game.view().phase();
                    GameWindow window = game.view().currentWindow();
                    return provider != null
                            && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !provider.isContested()
                            && subject != null
                            && subject.id().equals(provider.controllerId())
                            && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            && (phase == Phase.UNLOCK || phase == Phase.DISCARD)
                            && (window == GameWindow.UNLOCK_PHASE || window == GameWindow.DISCARD_PHASE)
                            && game.view().currentGameAction().isEmpty()
                            && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                            && game.view().players().stream()
                                    .anyMatch(p -> !p.isOusted() && !p.id().equals(subject.id()));
                })
                .evaluate((game, av) -> av.provider().ifPresent(alonzo -> {
                    UUID targetPid = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                    if (targetPid == null) {
                        return;
                    }
                    game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                    PlayerView target = game.view().player(targetPid);
                    String handSummary = target == null || target.hand().isEmpty()
                            ? "(empty hand)"
                            : String.join(", ", target.hand().stream()
                                    .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                                    .toList());
                    int handCount = target == null ? 0 : target.hand().size();
                    alonzo.set(ALONZO_LAST_REVEALED_PLAYER, targetPid);
                    alonzo.set(ALONZO_LAST_REVEALED_HAND, handSummary);
                    game.view().recordActionStatusLog(
                            alonzo.controllerId(),
                            alonzo.id(),
                            "alonzo_look_hand",
                            "Alonzo Guillen: looked at target Methuselah's hand",
                            handCount + " card(s)");
                }));
    }

/**
     * Builds the post-political-action blood-gain ability of {@code Alvaro, The Scion of Angelica}
     * ({@code 200063}): after resolution of any political action, if Alvaro abstained (even in
     * torpor), gain 2 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder alvaroAbstainGainBlood() {
        return GameActionDefinitionBuilder.create("200063:abstain_gain_blood")
                .name("Alvaro: Gain 2 Blood After Abstaining in Political Action")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(ALVARO_ABSTAIN_READY, false)
                        && game.view().currentGameAction().isEmpty()
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(alvaro -> {
                    alvaro.set(ALVARO_ABSTAIN_READY, (String) null);
                    StandardGameActions.gainBloodCapped(alvaro, 2);
                }));
    }

private static TriggerDefinitionBuilder alvaroAbstainTrigger() {
        return TriggerDefinitionBuilder.create("200063:referendum_abstain_blood")
                .name("Alvaro: Arm +2 Blood When Abstaining from Referendum")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(alvaro -> {
                            ReferendumView ref = CryptCardHelpers.resolveReferendum(game, context);
                            ReferendumOutcome outcome = context.referendumOutcome().orElse(null);
                            if (ref != null
                                    && !ref.isBloodHunt()
                                    && ref.actionId().isPresent()
                                    && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                    && outcome != ReferendumOutcome.CANCELLED
                                    && ref.votesCastByMinion(alvaro.id()) == 0
                                    && ref.ballotsCastByMinion(alvaro.id()) == 0) {
                                alvaro.set(ALVARO_ABSTAIN_READY, true);
                            }
                        }));
    }

private static ActionModifier cannotBeBlockedByYoungerClan(String clan) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, candidateBlocker)
                        && CardRequirements.hasClan(clan).test(game, candidateBlocker)
                        && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value();
            }
        };
    }

private static ActionModifier cannotBlockUndirectedActions() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && action != null
                        && !action.isDirected();
            }
        };
    }

private static List<View> controlledCaitiffVampires(Game game, UUID ctrlId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v) && hasClan("Caitiff").test(game, v))
                .toList();
    }

private static List<UUID> findClanLocations(Game game) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalCard()
                        .filter(Card::isLocation)
                        .map(c -> c.get(Card.CLAN) != null && !c.get(Card.CLAN).isBlank())
                        .orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findInvestmentsWithBlood(Game game, UUID controllerFilter) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> controllerFilter == null
                        || controllerFilter.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard().map(Card::isInvestment).orElse(false))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

private static List<UUID> findMinionsWithEquipment(Game game, View actor) {
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested() && !actor.id().equals(v.id()))
                .filter(v -> ctrlId == null || !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && att.optionalCard()
                                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false)))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherPlayerCamarillaVampires(Game game, View actor) {
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(actor.id()))
                .filter(v -> ctrlId == null || !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.CAMARILLA)
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherReadyToreador(Game game, UUID alexId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(alexId))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Toreador").test(game, v))
                .map(View::id)
                .toList();
    }

private static boolean isLockedControlledVampireOrMummy(Game game, View actor, View cand) {
        if (cand == null || !cand.isInPlay() || cand.isContested()) {
            return false;
        }
        if (cand.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !cand.optionalBoolean(Attributes.LOCKED, false)
                || cand.id().equals(actor.id())
                || !actor.controllerId().equals(cand.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        return isVampire().test(game, cand) || CryptCardHelpers.isSubtype(cand, "Mummy");
    }

private static boolean isPoliticalActionCard(CardView c) {
        return c.optionalCard()
                .map(card -> "Political Action".equalsIgnoreCase(card.get(Card.TYPE)))
                .orElse(false);
    }

private static ActionModifier mergedFlatBleed(int delta) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.id().equals(actingMinion.id())
                        && actingMinion.optionalBoolean(Attributes.MERGED, false)
                        ? delta
                        : 0;
            }
        };
    }

private static void moveToTopOfLibrary(PlayerView ctrl, CardView card) {
        int minIdx = ctrl.library().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                .min()
                .orElse(0);
        card.moveTo(Region.LIBRARY);
        card.set(Attributes.INDEX, minIdx - 1);
        ctrl.reconcile();
    }

private static List<View> otherReadyControlledVampiresWithBlood(Game game, View afifa) {
        UUID ctrlId = afifa.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(afifa.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .toList();
    }

private static List<UUID> redirectCandidatePlayers(Game game, UUID controllerId) {
        UUID actingPlayerId = game.view().currentAction()
                .map(ActionView::actingPlayerId)
                .orElse(null);
        return game.view().players().stream()
                .filter(p -> !p.isOusted()
                        && !p.id().equals(controllerId)
                        && !p.id().equals(actingPlayerId))
                .map(View::id)
                .toList();
    }
}
