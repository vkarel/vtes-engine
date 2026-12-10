package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireWave10AFactories;
import net.vekn.vtes.effects.VampireWave10BFactories;
import net.vekn.vtes.effects.VampireWave10HFactories;
import net.vekn.vtes.effects.VampireWave10IFactories;
import net.vekn.vtes.effects.VampireWave11AFactories;
import net.vekn.vtes.effects.VampireWave11BFactories;
import net.vekn.vtes.effects.VampireWave11FFactories;
import net.vekn.vtes.effects.VampireWave12EFactories;
import net.vekn.vtes.effects.VampireWave13AFactories;
import net.vekn.vtes.effects.VampireWave13CFactories;
import net.vekn.vtes.effects.VampireWave13EFactories;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave8CFactories;
import net.vekn.vtes.effects.VampireWave8DFactories;
import net.vekn.vtes.effects.VampireWave8EFactories;
import net.vekn.vtes.effects.VampireWave9AFactories;
import net.vekn.vtes.effects.VampireWave9BFactories;
import net.vekn.vtes.effects.VampireWave9DFactories;
import net.vekn.vtes.effects.VampireWave9EFactories;
import net.vekn.vtes.effects.VampireWave9FFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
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
 * Crypt cards (Vampires & Imbued) sorted A–B (ignoring leading "The ", including non-alphabetic names).
 */
public final class CryptCardsAtoB {

    private CryptCardsAtoB() {
    }

    /**
     * Registers part 1 of CryptCardsAtoB (60 cards).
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
                        .nonUnique());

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
                        .bleed(2));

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
                        .providedGameAction(VampireWave9AFactories.abdelsobekUnlockAction()));

        add(cards, CardBuilder.create("201734")
                        .name("Abderrahim, Death's Hand (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("tha AUS DOM OBL POT")
                        .path("Death and the Soul")
                        .strength(2));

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

        // Abiku (200008): +1 stealth when hunting (VampireActionRules)
        add(cards, CardBuilder.create("200008")
                        .name("Abiku (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel obt AUS POT")
                        .actionModifier(CryptBleedStealthModifiers.standardHuntStealth(1)));

        add(cards, CardBuilder.create("201623")
                        .name("Abraham DuSable (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DOM FOR THA")
                        .providedGameAction(VampireWave8DFactories.abrahamDiscardThaForStealthOrIntercept()));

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

        // Adana de Sforza (200011): combat cards cost Adana -1 blood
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
                        .costModifier(VampireWave13AFactories.adanaCombatDiscount()));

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
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "adelinoOlderRescueDiscount", "Rescuing an older vampire from torpor costs -2 blood")));

        // Adhiambo (200013): +1 stealth equipping weapon from hand or entering combat (VampireActionRules)
        add(cards, CardBuilder.create("200013")
                        .name("Adhiambo (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pot ANI VIC")
                        .actionModifier(CryptBleedStealthModifiers.adhiamboWeaponOrEnterCombatStealth()));

        add(cards, CardBuilder.create("201636")
                        .name("Adisa (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf")
                        .gameAction(VampireWave8EFactories.adisaRush())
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
                        .attributeEffect(CryptCombatEffects.strengthVsClan(1, "Adonai", "Tremere"))
                        .gameAction(VampireWave11AFactories.adonaiEnterCombatCamarilla()));

        add(cards, CardBuilder.create("200015")
                        .name("Adri, The Seeker (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for")
                        .actionModifier(CryptInterceptModifiers.interceptVsClan(1, false, false, "Ministry"))
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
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
                        .combatEffect(VampireWave8EFactories.adrinoPressToContinue()));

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

        // Aeron (200017): close-range +1 environmental damage on strike resolution + once/combat burn 1 blood for press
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
                        .combatEffect(VampireWave10AFactories.aeronCombatEffect()));

        // Afifa, The Herald (200018): Gehenna in play -> prey burns 1 pool; discard phase without Gehenna -> burn 1 blood on another ready vampire or burn 1 pool
        add(cards, CardBuilder.create("200018")
                        .name("Afifa, The Herald (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom")
                        .trigger(CryptCardPlayedTriggers.afifaGehennaPreyPoolTrigger())
                        .providedGameAction(VampireWave13CFactories.afifaDiscardBurnPool())
                        .providedGameAction(VampireWave13CFactories.afifaDiscardBurnBlood()));

        // Agaitas, The Scholar of Antiquities (200019): optional card replacement drawn face-up from prey's library into hand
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
                        .sterile());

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
                        .bleed(2));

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

        // Aimee Laroux (200026): burn 1 pool + 4 transfers for +1 [mel]; cannot play reaction cards (TimedMinionRestrictions)
        add(cards, CardBuilder.create("200026")
                        .name("Aimee Laroux (G4)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pre")
                        .providedGameAction(VampireWave13CFactories.aimeeGainMelpominee()));

        // Aimery Methuin (200027): younger Camarilla -1 intercept
        add(cards, CardBuilder.create("200027")
                        .name("Aimery Methuin (G5)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pot AUS DOM FOR")
                        .actionModifier(CryptInterceptModifiers.youngerSectBlockerInterceptDelta(Sect.CAMARILLA, -1)));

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
                        .providedGameAction(VampireWave9AFactories.aisataMasterDraw())
                        .providedGameAction(VampireWave9AFactories.aisataMasterReturn()));

        add(cards, CardBuilder.create("200029")
                        .name("Aisha (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus ser PRE")
                        .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                                "200029", "Aisha", 1, 1, UsageLimit.ONCE_PER_TURN)));

        // Aisha az-Zahra (200030): polling burn 1 blood for +1 vote per ready controlled Anarch; +1 bleed
        add(cards, CardBuilder.create("200030")
                        .name("Aisha az-Zahra (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("obf qui AUS CEL PRE")
                        .bleed(2)
                        .providedGameAction(VampireWave13EFactories.aishaPollingVotes()));

        // Aisling Sturbridge (200031): younger Tremere cannot block Aisling
        add(cards, CardBuilder.create("200031")
                        .name("Aisling Sturbridge (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom AUS THA")
                        .actionModifier(CryptActionModifiers.cannotBeBlockedByYoungerClan("Tremere")));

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
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.AISLING_UNLOCK_ROUND, -1) == round) {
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
                                    if (!provider.id().equals(action.actingMinionId())) {
                                        return false;
                                    }
                                    return hasMatchingHandCard(game, subject.id(),
                                            c -> c.get(Disciplines.THAUMATURGY) != null);
                                })
                                .argument(matchingHandCardArgument(c -> c.get(Disciplines.THAUMATURGY) != null))
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(aisling -> {
                                    actionView.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
                                    aisling.set(Attributes.LOCKED, false);
                                    aisling.set(Attributes.AISLING_UNLOCK_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 0));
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
                        .sterile());

        add(cards, CardBuilder.create("200033")
                        .name("Akram (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pot pre CEL QUI")
                        .trigger(CryptCombatTriggers.akramRematchTrigger())
                        .providedGameAction(VampireWave11AFactories.akramRematchCombat()));

        // Aksinya Daclau (200034): once/turn after blocks declined on bleed against you, discard Master to redirect bleed
        add(cards, CardBuilder.create("200034")
                        .name("Aksinya Daclau (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel tha ANI FOR PRE PRO")
                        .gameAction(VampireWave13CFactories.aksinyaRedirectBleed()));

        // Al-Ashrad, Amr of Alamut (ADV) (200036): round-1 [tha] strikes; blood cursed; [MERGED] Banu Haqim Inner Circle (4 votes) +1 bleed (VampireActionRules)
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
                        .referendumModifier(CryptReferendumModifiers.mergedVoteBonus(Title.INNER_CIRCLE.votes(), true))
                        .actionModifier(CryptBleedStealthModifiers.mergedFlatBleed(1)));

        // Al-Ashrad, Amr of Alamut (200035): D action costing 2 blood to burn a location requiring a clan; blood cursed; +1 bleed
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
                        .gameAction(VampireWave11AFactories.alAshradBurnClanLocation()));

        // Al-Muntaquim, The Avenger (200037): unlock burn Caitiff for permanent +1 bleed; unlock after Gehenna event; cannot use [cel]; scarce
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
                        .attributeEffect(VampireWave13CFactories.alMuntaquimBleedBonusEffect())
                        .trigger(CryptCardPlayedTriggers.alMuntaquimGehennaUnlockTrigger())
                        .providedGameAction(VampireWave13CFactories.alMuntaquimBurnCaitiffForBleed())
                        .providedGameAction(VampireWave13CFactories.alMuntaquimGehennaUnlock()));

        // Al-Muntathir (200038): 4+ True Brujah burn; [cel] restriction via VampireSpecialRules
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
                        .trigger(CryptStateCheckTriggers.alMuntathirClanLimitTrigger()));

        add(cards, CardBuilder.create("200039")
                        .name("Alab\u00e1strom (G6)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus cel for POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .providedGameAction(VampireWave8CFactories.alabastromUnlockGargoyle()));

        // Alan Sovereign (ADV) (200041): equip pool cost from controlled investments; MERGED master phase move 1 counter from any investment to pool
                add(cards, CardBuilder.create("200041")
                        .name("Alan Sovereign (G3 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre AUS DOM")
                        .advanced()
                        .providedGameAction(VampireWave10HFactories.alanAdvEquipFromInvestment())
                        .providedGameAction(VampireWave10HFactories.alanAdvMergedMasterWithdraw()));

                add(cards, CardBuilder.create("200040")
                        .name("Alan Sovereign (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre AUS DOM")
                        .trigger(CryptCardPlayedTriggers.alanSovereignInvestmentTrigger()));

        add(cards, CardBuilder.create("200042")
                        .name("Alcoan (G6)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS CEL NEC")
                        .providedGameAction(VampireWave8CFactories.alcoanPeekOpposingHand()));

        add(cards, CardBuilder.create("200043")
                        .name("Aleister Crowley (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf DEM PRE THA")
                        .frenzyImmune());

        // Alejandro Aguirre (200044): lock before range in outside combat for 1 unpreventable damage each
                add(cards, CardBuilder.create("200044")
                        .name("Alejandro Aguirre (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus dom tha")
                        .providedGameAction(VampireWave10AFactories.alejandroPreRangeDamage()));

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
    }

    /**
     * Registers part 2 of CryptCardsAtoB (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        // Alessandro Garcia (200046): +1 strength in combat with a Lasombra
                add(cards, CardBuilder.create("200046")
                        .name("Alessandro Garcia (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pre pro")
                        .attributeEffect(VampireWave13AFactories.conditionalOpponentClanStrength(
                                "Alessandro Garcia", "Lasombra")));

        add(cards, CardBuilder.create("200047")
                        .name("Alex Camille (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for obf PRO")
                        .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                                "200047", "Alex Camille", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200048")
                        .name("Alex Wilkins (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel")
                        .trigger(CryptActionTriggers.recordBleedTargetPlayerTrigger(
                                "200048", "Alex Wilkins", VampireWave9BFactories.ALEX_WILKINS_STEAL_PLAYER))
                        .providedGameAction(VampireWave9BFactories.alexWilkinsStealOption()));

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
                        .referendumModifier(CryptReferendumModifiers.callerVampiresMustBurnBloodToVoteAgainst()));

        // Alexandra (200049): once during your turn lock or unlock another ready Toreador; +2 bleed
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
                        .providedGameAction(VampireWave11AFactories.alexandraLockOrUnlockToreador()));

        // Alexis Sorokin (200050): once/combat dodge; D steal equipment; +1 bleed vs ready Toreador (VampireActionRules)
                add(cards, CardBuilder.create("200050")
                        .name("Alexis Sorokin (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for CEL CHI OBF PRO")
                        .redList()
                        .providedGameAction(VampireWave13AFactories.alexisSorokinDodge())
                        .providedGameAction(VampireWave13AFactories.alexisSorokinStealEquipment())
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Toreador", 1)));

        // Alfred Benezri (ADV) (200052): lock before range to end combat between two other Sabbat vampires; MERGED Archbishop + polling vote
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
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.ARCHBISHOP, "Alfred Benezri (MERGED: Archbishop of Montreal)"))
                        .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                                "Montreal", "Alfred Benezri (MERGED: Archbishop of Montreal)"))
                        .providedGameAction(VampireWave10AFactories.alfredAdvEndSabbatCombat())
                        .providedGameAction(VampireWave10AFactories.alfredAdvMergedPollingVote()));

        // Alfred Benezri (200051): -1 strength in combat with an ally
                add(cards, CardBuilder.create("200051")
                        .name("Alfred Benezri (G3)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus dom PRE THA")
                        .attributeEffect(VampireWave10AFactories.alfredAllyStrengthPenalty()));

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
                            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            boolean isStrikeCard = ctx.card().definedCombatEffectDefinitions().stream()
                                    .anyMatch(d -> d.strikeDefinition().isPresent());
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

        // Alicia Barrows (200054): unlock with Edge -> inspect opponent hand & discard up to 2 Gehenna events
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
                        .providedGameAction(VampireWave13CFactories.aliciaBarrowsDiscardGehenna()));

        // Alicia Cortez (201575): post-action after successful directed action, discard Political Action to lock younger target vampire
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
                        .providedGameAction(VampireWave13CFactories.aliciaCortezPostActionLock()));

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
                        .providedGameAction(VampireWave8DFactories.alineUnlockAfterAnarchAction()));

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

        // Allonzo Montoya (200057): +1 stealth on [ser] actions; cannot block undirected actions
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
                        .actionModifier(CryptActionModifiers.cannotBlockUndirectedActions())
                        .actionModifier(CryptBleedStealthModifiers.stealthOnDiscipline(Disciplines.SERPENTIS, 1)));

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
                        .trigger(CryptActionTriggers.alonsoBleedDamageAnarchsTrigger()));

        // Alonzo Guillen (200061): unlock/discard phase burn The Edge to look at another Methuselah's hand
                add(cards, CardBuilder.create("200061")
                        .name("Alonzo Guillen (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pot OBF")
                        .providedGameAction(VampireWave10AFactories.alonzoBurnEdgeLookAtHand()));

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

        // Alvaro, The Scion of Angelica (200063): after political action resolution, if abstained (even in torpor), gain 2 blood; +1 bleed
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
                        .trigger(CryptReferendumTriggers.alvaroAbstainTrigger())
                        .providedGameAction(VampireWave11AFactories.alvaroAbstainGainBlood()));

        // Amadeo (200064): +1 hunt
                add(cards, CardBuilder.create("200064")
                        .name("Amadeo (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani aus pre OBF POT")
                        .attributeEffect(Attributes.HUNT_AMOUNT, 1));

        // Amaravati (200065): polling burn 2 blood to give each ready Banu Haqim you control +1 vote
                add(cards, CardBuilder.create("200065")
                        .name("Amaravati (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi DOM OBF QUI")
                        .bloodCursed()
                        .providedGameAction(VampireWave13AFactories.amaravatiBanuHaqimVotes()));

        add(cards, CardBuilder.create("200066")
                        .name("Amavi (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pre pro ABO ANI FOR")
                        .bleed(2));

        add(cards, CardBuilder.create("200067")
                        .name("Amber (G5)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel AUS PRE"));

        // Ambrogino Giovanni (ADV) (200069): unlock phase remove 7 cards from ash heap to gain 2 blood; MERGED +1 stealth (via VampireSpecialRules)
                add(cards, CardBuilder.create("200069")
                        .name("Ambrogino Giovanni (G2 ADV)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus DOM NEC POT THA")
                        .advanced()
                        .redList()
                        .bleed(2)
                        .providedGameAction(VampireWave11AFactories.ambroginoAdvUnlockRemoveAsh())
                        .actionModifier(CryptBleedStealthModifiers.mergedFlatStealth(1)));

        add(cards, CardBuilder.create("200068")
                        .name("Ambrogino Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("aus DOM NEC POT THA")
                        .bleed(2));

        // Ambrosio Luis Monçada, Plenipotentiary (200070): cannot block & directed actions cost +1 pool; discard phase unlock another Lasombra
                add(cards, CardBuilder.create("200070")
                        .name("Ambrosio Luis Mon\u00e7ada, Plenipotentiary (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("aus for DOM OBT POT PRE")
                        .actionModifier(CryptActionModifiers.cannotBlock())
                        .actionModifier(CryptActionModifiers.directedTargetExtraPoolCheck(
                                "Actions directed at Ambrosio Luis Monçada cost 1 additional pool"))
                        .trigger(CryptActionTriggers.directedTargetExtraPoolCostTrigger(
                                "200070", "Ambrosio Luis Monçada"))
                        .providedGameAction(VampireWave11AFactories.moncadaDiscardUnlockLasombra()));

        add(cards, CardBuilder.create("200071")
                        .name("Amelia (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("CEL POT PRE")
                        .gameAction(VampireAbilityFactories.enterCombatAction(
                                "200071", "Amelia: Enter Combat with Cap <= 3 Vampire (+1 Stealth)", 1, 0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && target.integerValue(Attributes.CAPACITY, 0).value() <= 3)));

        add(cards, CardBuilder.create("201624")
                        .name("Amelia Locke (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel dom FOR PRE"));

                add(cards, CardBuilder.create("200072")
                        .name("Amelia, The Blood Red Tears (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf POT")
                        .trigger(CryptCombatTriggers.ameliaPostCombatBurnTrigger()));

        // Amenophobis (200073): +1 bleed vs Edge holder; draw 1 card & discard down after any successful [ser] action
                add(cards, CardBuilder.create("200073")
                        .name("Amenophobis (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom pre OBF SER")
                        .trigger(CryptActionTriggers.amenophobisSerpentisDrawTrigger())
                        .providedGameAction(VampireWave13AFactories.amenophobisSerpentisDraw())
                        .actionModifier(CryptBleedStealthModifiers.bleedVsEdgeHolder(1)));

        add(cards, CardBuilder.create("201512")
                        .name("America Johnson (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("vic AUS"));

        // Amisa (200074): D action lock a vampire with capacity 8 or more
                add(cards, CardBuilder.create("200074")
                        .name("Amisa (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("pre pro OBF SER")
                        .gameAction(VampireWave11AFactories.amisaLockCap8()));

        add(cards, CardBuilder.create("200075")
                        .name("Ana Rita Monta\u00f1a (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom obf VIC"));

        add(cards, CardBuilder.create("200076")
                        .name("Anarch Convert (ANY)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group("ANY")
                        .sect(Sect.ANARCH)
                        .providedGameAction(VampireWave8AFactories.anarchConvertAbility()));

        add(cards, CardBuilder.create("200077")
                        .name("Anastasia Grey (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pro"));

        // Anastasz di Zagreb (200078): -1 vote if another Justicar ready; ranged steal 1 blood strike
                add(cards, CardBuilder.create("200078")
                        .name("Anastasz di Zagreb (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("ani cel dom AUS THA")
                        .referendumModifier(CryptReferendumModifiers.anastaszOtherJusticarPenalty())
                        .combatEffect(VampireWave10AFactories.anastaszRangedStealStrike()));

        // Anatole, Prophet of Gehenna (200079): master phase look at & shuffle top 5 cards of library; +1 intercept
                add(cards, CardBuilder.create("200079")
                        .name("Anatole, Prophet of Gehenna (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for AUS DEM OBF")
                        .intercept(1)
                        .providedGameAction(VampireWave11AFactories.anatoleMasterShuffleTop5()));

        add(cards, CardBuilder.create("201532")
                        .name("Andi Liu (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Taipei")
                        .disciplines("aus obf pre DOM"));

        add(cards, CardBuilder.create("200080")
                        .name("Andre LeRoux (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus")
                        .attributeEffect(VampireWave9AFactories.andreLeRouxBleedEffect())
                        .providedGameAction(VampireWave9AFactories.andreLeRouxReduceForBonus()));

        add(cards, CardBuilder.create("200081")
                        .name("Andr\u00e9 the Manipulator (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("FOR PRO")
                        .attributeEffect(Attributes.HAND_SIZE, 2));

        // Andrea Giovanni (200082): +1 stealth during actions requiring Necromancy [nec] (via VampireSpecialRules)
                add(cards, CardBuilder.create("200082")
                        .name("Andrea Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot vic DOM NEC")
                        .actionModifier(CryptBleedStealthModifiers.stealthOnDiscipline(Disciplines.NECROMANCY, 1)));

        add(cards, CardBuilder.create("200083")
                        .name("Andreas, The Bard of Crete (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom pro AUS CEL PRE")
                        .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                                "200083", "Andreas", 1, 1, UsageLimit.ONCE_PER_TURN)));

        add(cards, CardBuilder.create("200084")
                        .name("Andrei Puxon (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani cel chi for"));

        add(cards, CardBuilder.create("200085")
                        .name("Andrew Emory (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus dom pot OBT"));

        add(cards, CardBuilder.create("200086")
                        .name("Andrew Stuart (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DOM THA")
                        .trigger(CryptActionTriggers.andrewStuartAsPlayedCancelTrigger()));

        // Andy (200087): older opposing vampire gets 1 optional press each combat
                add(cards, CardBuilder.create("200087")
                        .name("Andy (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for")
                        .providedGameAction(VampireWave13AFactories.andyOlderOpponentPress()));

        add(cards, CardBuilder.create("200088")
                        .name("Angel (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel"));

        add(cards, CardBuilder.create("200089")
                        .name("Angel Chavarria (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("THN"));

        add(cards, CardBuilder.create("201665")
                        .name("\u00c1ngel Guerrero (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Ciudad Ju\u00e1rez")
                        .disciplines("ANI DOM PRO"));

        // Angela Decker (200090): after burned in combat, controller burns 2 pool
                add(cards, CardBuilder.create("200090")
                        .name("Angela Decker (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pre")
                        .trigger(CryptCardHelpers.angelaDeckerBurnedTrigger()));

        // Angela Preston (200091): influence phase lock to unlock another vampire; +1 blood to attempt to block older vampire
                add(cards, CardBuilder.create("200091")
                        .name("Angela Preston (G2)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for MEL PRE")
                        .actionModifier(CryptActionModifiers.selfBlockAttemptBloodCostVsOlder(1))
                        .providedGameAction(VampireWave11AFactories.angelaPrestonInfluenceUnlock()));

        // Angelica, The Canonicus (200092): during an action discard Master card(s) for +1 intercept each
                add(cards, CardBuilder.create("200092")
                        .name("Angelica, The Canonicus (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("cel obf DOM OBT POT")
                        .providedGameAction(VampireWave11AFactories.angelicaDiscardMasterIntercept()));

        add(cards, CardBuilder.create("200093")
                        .name("Angelique (G6)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS FOR NEC SER THA")
                        .costModifier(VampireAbilityFactories.clanAuraDisciplineCostMinusOne(
                                "200093", "Harbinger of Skulls", "nec")));

        // Angelo (200094): wildcard Blood Brother circle; D action burn location; cannot have/use retainers
                add(cards, CardBuilder.create("200094")
                        .name("Angelo (G3)")
                        .type("Vampire")
                        .clan("Blood Brother")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot vic CEL FOR SAN")
                        .redList()
                        .sterile()
                        .wildcardBloodBrotherCircle()
                        .actionModifier(CryptActionModifiers.cannotEmployRetainers(
                                "Angelo cannot have or use retainers"))
                        .gameAction(VampireWave10HFactories.angeloBurnLocationAction()));
    }

    /**
     * Registers part 3 of CryptCardsAtoB (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200095")
                        .name("Angus the Unruled (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("cel for pot ANI PRO")
                        .strength(2));

        add(cards, CardBuilder.create("201666")
                        .name("Aniel (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for AUS DOM")
                        .gameAction(GameActionDefinitionBuilder.create("201666:burn_corruption_or_discipline_card")
                                .name("Aniel: Burn Corruption Counter or Discipline Card")
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(true)
                                        .resolveAction((game, action) -> {
                                            StandardGameActions.payActingMinionBlood(action, 1);
                                            View targetMinion = action.optionalId(Attributes.TARGET_MINION)
                                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                    .orElse(null);
                                            if (targetMinion == null || !targetMinion.isInPlay()) {
                                                return;
                                            }
                                            String choice = action.optionalString(Attributes.TARGET).orElse("");
                                            if ("CORRUPTION".equalsIgnoreCase(choice)) {
                                                StandardGameActions.removeOneCorruptionCounter(targetMinion);
                                            } else {
                                                try {
                                                    UUID cardId = UUID.fromString(choice.trim());
                                                    targetMinion.attachedViews().stream()
                                                            .filter(v -> cardId.equals(v.id()) && v.isInPlay())
                                                            .findFirst()
                                                            .ifPresent(card -> {
                                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                                                game.reconcile();
                                                            });
                                                } catch (IllegalArgumentException ignored) {
                                                    // ignore invalid target
                                                }
                                            }
                                        }))
                                .assignable(CardRequirements.isVampire())
                                .usable(CardRequirements.allOf(
                                        CardRequirements.inPhase(Phase.MINION),
                                        CardRequirements.isReadyAndUnlocked(),
                                        CardRequirements.canPayBlood(1),
                                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                                !v.id().equals(subject.id())
                                                && !v.isContested()
                                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && CardRequirements.isMinion().test(game, v)
                                                && hasAnielBurnableTarget(v))))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(actionView -> {
                                            UUID actorId = actionView.subjectId().orElse(null);
                                            return actionView.game().views()
                                                    .filter(v -> !v.id().equals(actorId)
                                                            && !v.isContested()
                                                            && v.optionalEnum(Attributes.REGION, Region.class, null)
                                                                    == Region.READY
                                                            && CardRequirements.isMinion().test(actionView.game(), v)
                                                            && hasAnielBurnableTarget(v))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build()
                                        .withDescription("Choose another ready minion with a corruption counter or discipline card"))
                                .argument(OptionChoiceArgument.builder(
                                                Attributes.TARGET, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                        .options(actionView -> {
                                            View targetMinion = actionView.optionalId(Attributes.TARGET_MINION)
                                                    .flatMap(id -> actionView.game().views()
                                                            .filter(v -> id.equals(v.id())).findFirst())
                                                    .orElse(null);
                                            if (targetMinion == null) {
                                                return List.of();
                                            }
                                            List<ArgumentPromptSpec.OptionItem> items = new java.util.ArrayList<>();
                                            if (StandardGameActions.totalCorruptionCounters(targetMinion) >= 1) {
                                                items.add(new ArgumentPromptSpec.OptionItem(
                                                        "CORRUPTION", "Burn 1 corruption counter"));
                                            }
                                            targetMinion.attachedViews().stream()
                                                    .filter(att -> att.isInPlay()
                                                            && att.optionalCard()
                                                                    .map(CryptCardHelpers::requiresAnyDiscipline)
                                                                    .orElse(false))
                                                    .forEach(att -> items.add(new ArgumentPromptSpec.OptionItem(
                                                            att.id().toString(),
                                                            "Burn " + att.optionalCard()
                                                                    .map(Card::name)
                                                                    .orElse("attached card"))));
                                            return items;
                                        })
                                        .build()
                                        .withDescription("Choose a corruption counter or attached discipline card to burn"))));

        // Anisa Marianna Lopez (200096): D action costing 1 pool to burn a predator/prey vampire with capacity < 4
                add(cards, CardBuilder.create("200096")
                        .name("Anisa Marianna Lopez (G2)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus FOR NEC QUI")
                        .gameAction(VampireWave11AFactories.anisaBurnSmallVamp()));

        add(cards, CardBuilder.create("201657")
                        .name("Anita Wainwright (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("200097")
                        .name("Anjalika Underwood (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus chi for ANI"));

        add(cards, CardBuilder.create("200098")
                        .name("Anka, Priestess of Thorns (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani chi pro")
                        .gameAction(VampireAbilityFactories.enterCombatAction(
                                "200098", "Anka: Enter Combat with Lasombra", 0, 0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && hasClan("Lasombra").test(actor.game(), target))));

        add(cards, CardBuilder.create("200099")
                        .name("Ankh-sen-Sutekh (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf PRE SER")
                        .bleed(2));

                add(cards, CardBuilder.create("200100")
                        .name("Ankla Hotep (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pro CHI FOR OBF PRE")
                        .beingRescuedCostDelta(-2)
                        .combatEffect(VampireWave11AFactories.anklaOptionalPressCombatEffect()));

        add(cards, CardBuilder.create("200101")
                        .name("The Ankou (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DEM OBF")
                        .trigger(CryptActionTriggers.ankouRecordHunterTrigger())
                        .providedGameAction(VampireWave9EFactories.theAnkouBurnHunterAction()));

        add(cards, CardBuilder.create("200102")
                        .name("Anna \"Dictatrix11\" Suljic (G4)")
                        .type("Imbued")
                        .clan("Martyr")
                        .capacity(6)
                        .group(4)
                        .disciplines("mar red viz"));

        // Annabelle Triabell (200103): +1 stealth action (1 blood) giving Toreador +1 bleed this turn and unlocking on success
                add(cards, CardBuilder.create("200103")
                        .name("Annabelle Triabell (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom for AUS CEL PRE")
                        .gameAction(VampireWave10AFactories.annabelleToreadorBleedAction()));

        add(cards, CardBuilder.create("201693")
                        .name("Annabelle Triabell (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom for AUS CEL PRE")
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "annabelleLockedToreadorStealth", "While locked, other controlled Toreador get +1 stealth"))
                        .actionModifier(CryptBleedStealthModifiers.annabelleG6LockedToreadorStealthAura()));

        // Annazir (200104): D action to burn a location or steal an equipment; Infernal; +1 bleed
        add(cards, CardBuilder.create("200104")
                        .name("Annazir (G5)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("DAI OBF POT PRE")
                        .infernal()
                        .bleed(2)
                        .gameAction(VampireWave13EFactories.annazirBurnLocationOrStealEquipment()));

        add(cards, CardBuilder.create("200105")
                        .name("Anne-Marie Bourgeois, Inconnu Recruiter (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre AUS")
                        .costModifier(VampireWave9AFactories.anneMarieEquipmentDiscount()));

        add(cards, CardBuilder.create("200106")
                        .name("Anneke (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("dom AUS CEL PRE")
                        .bleed(2)
                        .allowsCrossTableBlock((game, action, minion) ->
                                !minion.optionalId(Attributes.CONTROLLER).map(action.actingPlayerId()::equals).orElse(true)
                                        && action.actingMinion()
                                                .map(actor -> CardRequirements.isVampire().test(game, actor))
                                                .orElse(false)));

        add(cards, CardBuilder.create("201739")
                        .name("Anousha, The Maniac (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dom ANI PRO THA")
                        .path("Caine")
                        .strength(2));

        add(cards, CardBuilder.create("200107")
                        .name("Anson (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Seattle")
                        .disciplines("aus dom CEL PRE")
                        .trigger(VampireWave8AFactories.ansonExtraMasterActionTrigger()));

        // Antara (200108): Independent; +1 intercept vs Sabbat; burns 1 blood after any Gehenna event
                add(cards, CardBuilder.create("200108")
                        .name("Antara (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus obf pre CEL FOR QUI")
                        .bloodCursed()
                        .actionModifier(CryptInterceptModifiers.interceptVsSect(Sect.SABBAT, 1))
                        .trigger(CryptCardPlayedTriggers.antaraGehennaBurnBloodTrigger()));

        add(cards, CardBuilder.create("200109")
                        .name("Antoine, The Lost (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dem OBF"));

        // Antoinette Dubois (200111): Toreador & Toreador antitribu cannot block Antoinette
                add(cards, CardBuilder.create("200111")
                        .name("Antoinette Dubois (G4)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for mel PRE")
                        .intercept(-1)
                        .actionModifier(CryptActionModifiers.cannotBeBlockedByClans(
                                "Toreador", "Toreador antitribu")));

        // Antoinette DuChamp (200112): [cel] action cards and strike cards cost +1 blood
                add(cards, CardBuilder.create("200112")
                        .name("Antoinette DuChamp (G2)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre")
                        .costModifier(VampireWave11AFactories.antoinetteCelExtraBlood()));

        add(cards, CardBuilder.create("200110")
                        .name("Antoinette, She Who Watches (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel obf AUS PRE"));

        add(cards, CardBuilder.create("200113")
                        .name("Anton (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf vic ANI AUS")
                        .intercept(1));

        // Antón de Concepción (200114): 1 optional maneuver during first round of combat
                add(cards, CardBuilder.create("200114")
                        .name("Ant\u00f3n de Concepci\u00f3n (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Chicago")
                        .disciplines("aus ANI DOM OBT POT")
                        .providedGameAction(VampireWave13AFactories.antonRound1Maneuver()));

        // Antonino (200115): +1 stealth on undirected actions via VampireSpecialRules
                add(cards, CardBuilder.create("200115")
                        .name("Antonino (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pre pro FOR")
                        .actionModifier(CryptBleedStealthModifiers.stealthOnUndirected(1)));

        // Antonio d'Erlette (200116): influence phase spend 4 transfers to search library/hand for playable Mage ally
        add(cards, CardBuilder.create("200116")
                        .name("Antonio d'Erlette (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for pot THA")
                        .providedGameAction(VampireWave13CFactories.antonioSearchMageAlly()));

        // Antonio Delgado (200117): after his political action passes, may unlock during discard phase
                add(cards, CardBuilder.create("200117")
                        .name("Antonio Delgado (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Atlanta")
                        .disciplines("tha DOM OBT POT")
                        .trigger(CryptReferendumTriggers.antonioDelgadoPassedTrigger())
                        .providedGameAction(VampireWave11AFactories.antonioDiscardUnlock()));

        // Antonio Veradas (200118): +1 stealth equipping weapon via VampireSpecialRules; discard phase burn 1 blood to unlock
                add(cards, CardBuilder.create("200118")
                        .name("Antonio Veradas (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obf CEL POT PRE")
                        .providedGameAction(VampireWave10AFactories.antonioDiscardUnlock())
                        .actionModifier(CryptBleedStealthModifiers.antonioWeaponEquipStealth()));

        add(cards, CardBuilder.create("200119")
                        .name("Anu Diptinatpa (G6)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus vic DOM NEC")
                        .scarce()
                        .providedGameAction(VampireWave8CFactories.anuBleedBoost()));

        add(cards, CardBuilder.create("200120")
                        .name("Anvil (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom pre tha CEL POT"));

        add(cards, CardBuilder.create("200121")
                        .name("Anwar (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel obf qui")
                        .bloodCursed());

        add(cards, CardBuilder.create("201740")
                        .name("Anxo Vilela (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obl AUS THA")
                        .path("Death and the Soul")
                        .attributeEffect(intDeltaEffect(Attributes.STRENGTH, 1, "Anxo Vilela",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.controller() instanceof PlayerView p
                                        && p.game() != null
                                        && p.id().equals(p.game().view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))));

        add(cards, CardBuilder.create("200122")
                        .name("Apache Jones (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for obf DEM"));

        add(cards, CardBuilder.create("200123")
                        .name("Apolonia Czarnecki (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre AUS DEM OBF")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("200123:steal_blood")
                                .name("Apolonia Czarnecki: Steal Blood")
                                .action(ActionDefinition.builder()
                                        .directed(true)
                                        .resolveAction((game, action) -> {
                                            View actor = action.actingMinion().orElse(null);
                                            View target = action.optionalId(Attributes.TARGET_MINION)
                                                    .map(game::getView)
                                                    .orElse(null);
                                            if (actor != null && target != null
                                                    && target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(target, 1);
                                                StandardGameActions.gainBloodCapped(actor, 1);
                                            }
                                        }))
                                .argument(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                net.vekn.vtes.enums.EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> {
                                            if (av.subject().isEmpty()) {
                                                return java.util.List.of();
                                            }
                                            int actorCap = av.subject().get().integerValue(Attributes.CAPACITY, 0).value();
                                            return av.game().views()
                                                    .filter(target -> {
                                                        Region region = target.optionalEnum(Attributes.REGION, Region.class, null);
                                                        return (region == Region.READY || region == Region.TORPOR)
                                                                && isVampire().test(av.game(), target)
                                                                && target.integerValue(Attributes.CAPACITY, 0).value() < actorCap
                                                                && target.optionalInteger(Attributes.BLOOD, 0) >= 1;
                                                    })
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> {
                                            int actorCap = subject.integerValue(Attributes.CAPACITY, 0).value();
                                            return game.views()
                                                    .filter(v -> {
                                                        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                                                        return r == Region.READY || r == Region.TORPOR;
                                                    })
                                                    .filter(v -> isVampire().test(game, v))
                                                    .anyMatch(v -> v.integerValue(Attributes.CAPACITY, 0).value() < actorCap
                                                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1);
                                        }))));

        add(cards, CardBuilder.create("200124")
                        .name("Appius Claudius Corvus (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel nec DOM OBT POT")
                        .blackHand()
                        .seraph()
                        .stealth(1));

        add(cards, CardBuilder.create("200126")
                        .name("Appolonius (G1 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.ANARCH)
                        .disciplines("dom CEL FOR POT PRE")
                        .advanced()
                        .attributeEffect(VampireWave8AFactories.appoloniusBleedEffect())
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(Title.BARON, "Baron of London (Merged)"))
                        .attributeEffect(VampireWave8AFactories.mergedCityEffect("London", "Baron of London (Merged)"))
                        .gameAction(VampireWave8AFactories.appoloniusMergedRush()));

        // Appolonius (200125): 1 optional press each combat; +1 bleed
        add(cards, CardBuilder.create("200125")
                        .name("Appolonius (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for pot CEL PRE")
                        .bleed(2)
                        .combatEffect(VampireWave9AFactories.optionalPressEachCombat("200125")));

        add(cards, CardBuilder.create("201709")
                        .name("Araceli \"Celia\" Rivera (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obl"));

        add(cards, CardBuilder.create("200127")
                        .name("The Arcadian (G5)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("chi for DOM MYT OBT")
                        .providedGameAction(VampireWave9DFactories.theArcadianBleedAction()));

                add(cards, CardBuilder.create("200128")
                        .name("Ardan Lane (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom obf pre AUS THA")
                        .combatModifier(CryptCombatEffects.bloodSorceryStealBloodBonus(1)));

        add(cards, CardBuilder.create("200129")
                        .name("Aredhel (G4)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus FOR VAL")
                        .blackHand());

        // Aren, Priest of Eshu (200130): +1 stealth political (VampireActionRules); opposing voters burn 1 blood
                add(cards, CardBuilder.create("200130")
                        .name("Aren, Priest of Eshu (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani obf POT PRE")
                        .trigger(CryptReferendumTriggers.punishOpposingVotersTrigger("200130", "Aren, Priest of Eshu"))
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

        add(cards, CardBuilder.create("200131")
                        .name("Ariadne (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("chi ANI FOR PRO")
                        .cannotCallBloodHunt()
                        .attributeEffect(Attributes.HUNT_AMOUNT, 1));

        add(cards, CardBuilder.create("200132")
                        .name("Ariane (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("cel pot pre")
                        .attributeEffect(CryptCardHelpers.intDeltaEffect(
                                Attributes.STEALTH, -1, "Ariane",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .filter(a -> host.id().equals(a.actingMinionId()) && !a.isDirected())
                                                .isPresent())));

                add(cards, CardBuilder.create("200133")
                        .name("Arianne, The Conqueror (G5)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus CEL DOM PRE")
                        .trigger(CryptCombatTriggers.ariannePostCombatDamageTrigger())
                        .gameAction(VampireWave9FFactories.arianneCombatEndsStrike()));

        add(cards, CardBuilder.create("200134")
                        .name("Ariel (G6)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS FOR VAL"));

        add(cards, CardBuilder.create("201789")
                        .name("Ar\u00edete (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .path("Caine")
                        .disciplines("ANI CEL PRO THA")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201789:enter_combat")
                                .name("Ar\u00edete: Enter Combat with Non-Sabbat Vampire")
                                .action(ActionDefinition.builder()
                                        .directed(true)
                                        .enterCombat()
                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            UUID actorId = av.subjectId().orElse(null);
                                            return av.game().views()
                                                    .filter(target -> !target.id().equals(actorId)
                                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && isVampire().test(av.game(), target)
                                                            && !hasSect(Sect.SABBAT).test(av.game(), target))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                                !v.id().equals(subject.id())
                                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        && isVampire().test(game, v)
                                                        && !hasSect(Sect.SABBAT).test(game, v))))));

        // Arika (200135): prey's unlock phase taxes prey's locations (1 pool or burn) via VampireLifecycleRules; +2 bleed
                add(cards, CardBuilder.create("200135")
                        .name("Arika (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("aus cel DOM FOR OBF PRE")
                        .bleed(3)
                        .trigger(arikaPreyLocationsTaxTrigger()));

        add(cards, CardBuilder.create("200136")
                        .name("Arishat (G6)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("DAI OBF PRE")
                        .infernal());

        // Aristotle de Laurent (200137): while ready, each Methuselah gets +1 hand size (via VampireSpecialRules); +1 stealth
                add(cards, CardBuilder.create("200137")
                        .name("Aristotle de Laurent (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("pot AUS DEM OBF PRE")
                        .stealth(1)
                        .attributeEffect(CryptCardHelpers.globalHandSizeEffect(1, "Aristotle de Laurent")));

        add(cards, CardBuilder.create("201655")
                        .name("Arjun Shah (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf THA"));

        // Armin Brenner (200138): +1 pool after a referendum called by Armin passes
                add(cards, CardBuilder.create("200138")
                        .name("Armin Brenner (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Washington")
                        .disciplines("ani obf CEL FOR POT PRE")
                        .trigger(CryptReferendumTriggers.arminBrennerPassedPoolTrigger()));

        add(cards, CardBuilder.create("200139")
                        .name("Arnold Simpson (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot"));

        // Arnulf Jormungandrsson (200140): block attempt forbids acting minion's dem/dom/nec/pre action modifiers
                add(cards, CardBuilder.create("200140")
                        .name("Arnulf Jormungandrsson (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel OBF PRE SER")
                        .trigger(CryptActionTriggers.arnulfBlockAttemptTrigger()));

        // Arriette Sylla (200141): -1 bleed if she has no Orun attached (VampireActionRules)
                add(cards, CardBuilder.create("200141")
                        .name("Arriette Sylla (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("POT")
                        .actionModifier(CryptBleedStealthModifiers.arrietteNoOrunPenalty()));

        add(cards, CardBuilder.create("200142")
                        .name("Art Morgan (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ANI FOR POT PRO")
                        .providedGameAction(VampireWave9AFactories.artMorganUnlockWerewolf()));

        add(cards, CardBuilder.create("200143")
                        .name("Artemis (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel for DEM OBF"));

        add(cards, CardBuilder.create("200144")
                        .name("Arthur Denholm (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf AUS DEM"));

        add(cards, CardBuilder.create("200145")
                        .name("Asguresh (G5)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus CEL NEC")
                        .scarce()
                        .providedGameAction(VampireWave9AFactories.asgureshCancelCombatCard()));

        add(cards, CardBuilder.create("200146")
                        .name("Ash Harrison (G5)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom AUS THA")
                        .blackHand()
                        .combatEffect(VampireWave9AFactories.ashHarrisonLongAggravatedStrike()));
    }

    /**
     * Registers part 4 of CryptCardsAtoB (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201620")
                        .name("Ashlesha (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus chi"));

        add(cards, CardBuilder.create("201533")
                        .name("Ashley (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obf"));

        add(cards, CardBuilder.create("201741")
                        .name("Ashur-uballit, Son of the Abyss (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("AUS DOM FOR OBL THA")
                        .path("Death and the Soul")
                        .bleed(2));

        add(cards, CardBuilder.create("201578")
                        .name("Asmin Kobane (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obf tha CEL"));

        // Assad Salhoum (200147): gains 1 blood on successful block before combat begins
                add(cards, CardBuilder.create("200147")
                        .name("Assad Salhoum (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dem dom obf")
                        .trigger(CryptActionTriggers.assadBlockGainBloodTrigger()));

        add(cards, CardBuilder.create("200148")
                        .name("Astrid Thomas (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus pot DOM THA")
                        .alignsTremereVotes()
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "astridTremereVoteAlign", "Non-abstaining Tremere cast votes and ballots with Astrid at tally")));

        add(cards, CardBuilder.create("201579")
                        .name("Atiena (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Mombasa")
                        .disciplines("obf pot pre CEL"));

        add(cards, CardBuilder.create("200149")
                        .name("Augustus Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("cel pre AUS DOM NEC POT")
                        .bleed(2)
                        .trigger(CryptCardHelpers.augustusRecordBurnedVampireTrigger())
                        .gameAction(VampireWave11FFactories.augustusReviveAction()));

        add(cards, CardBuilder.create("201534")
                        .name("Aunt Linda (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf POT"));

        // Aurora Van Brande, Paladin (200150): innate strike: 1R damage
                add(cards, CardBuilder.create("200150")
                        .name("Aurora Van Brande, Paladin (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for pot OBT")
                        .combatEffect(VampireWave11AFactories.auroraRangedStrike()));

        add(cards, CardBuilder.create("200151")
                        .name("Axel Von Anders (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf pot PRE"));

        add(cards, CardBuilder.create("200152")
                        .name("Ayelea, The Manipulator (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("pre AUS DOM OBT THA")
                        .gameAction(VampireWave11FFactories.ayeleaStealTremereAntiAction()));

        add(cards, CardBuilder.create("201535")
                        .name("Ayelech (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Addis Ababa")
                        .disciplines("AUS DOM THA"));

        // Ayo Igoli (200153): +1 vote per ready titled vampire you control; discard phase move 2 blood to uncontrolled Laibon
        add(cards, CardBuilder.create("200153")
                        .name("Ayo Igoli (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obf tha AUS CEL FOR PRE")
                        .referendumModifier(CryptReferendumModifiers.ayoIgoliControllerTitledVotes())
                        .providedGameAction(VampireWave13AFactories.ayoDiscardMoveBlood()));

        add(cards, CardBuilder.create("201637")
                        .name("Ayse Dhanial (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom tha")
                        .providedGameAction(VampireWave8EFactories.ayseDiscardForBlood()));

        // Azaneal (200154): actions to put vampires in play cost -1 blood or pool
        add(cards, CardBuilder.create("200154")
                        .name("Azaneal (G4)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre tha DAI OBF OBT")
                        .infernal()
                        .costModifier(VampireWave13AFactories.azanealPutVampireDiscount()));

        // Aziz, Dammar of Istanbul (200155): status counter on opposing vampire burned in combat; +1 vote per counter
        add(cards, CardBuilder.create("200155")
                        .name("Aziz, Dammar of Istanbul (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("ser CEL OBF PRE QUI")
                        .bloodCursed()
                        .strength(2)
                        .referendumModifier(CryptReferendumModifiers.azizStatusCounterVotes())
                        .trigger(CryptCardHelpers.azizCombatBurnCounterTrigger()));

        add(cards, CardBuilder.create("200156")
                        .name("Azrael (G6)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS VAL")
                        .trigger(CryptActionTriggers.azraelHuntBloodRedirectTrigger())
                        .combatEffect(VampireWave8CFactories.azraelNoPressToEnd())
                        .providedGameAction(VampireWave8CFactories.azraelHuntRedirect()));

        add(cards, CardBuilder.create("201710")
                        .name("Azucena (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot DOM OBL")
                        .actionModifier(CryptInterceptModifiers.azucenaLasombraCapacityIntercept()));

        // Baba Yaga, the Iron Hag (200157): once/turn unlock on recruit/employ; once/round burn 1 blood for agg hand strikes; +1 strength; +1 bleed
        add(cards, CardBuilder.create("200157")
                        .name("Baba Yaga, the Iron Hag (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(11)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI AUS FOR OBF POT THA")
                        .bleed(2)
                        .strength(2)
                        .trigger(CryptActionTriggers.babaYagaRecruitEmployUnlockTrigger())
                        .providedGameAction(VampireWave13EFactories.babaYagaRecruitEmployUnlock())
                        .providedGameAction(VampireWave13EFactories.babaYagaAggHandStrike()));

        // Babalawo Alafin (200158): unlock phase discard 2 cards (draw afterward); if same card, each other Methuselah -1 hand size until their next unlock
        add(cards, CardBuilder.create("200158")
                        .name("Babalawo Alafin (G4)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani AUS FOR NEC")
                        .providedGameAction(VampireWave13CFactories.babalawoAlafinDiscardTwo()));

        add(cards, CardBuilder.create("200159")
                        .name("Badger (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot FOR PRO"));

        add(cards, CardBuilder.create("200161")
                        .name("Badr al-Budur (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel dom qui OBF")
                        .bloodCursed());

        add(cards, CardBuilder.create("200160")
                        .name("Badr, Shadow of Granada (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("DOM OBT POT")
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200160", "obt", false)));

        add(cards, CardBuilder.create("201536")
                        .name("Baixinho (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf"));

        // Bajazet al-Nasir (200162): once/combat burn 1 blood for aggravated hand strikes this round
                add(cards, CardBuilder.create("200162")
                        .name("Bajazet al-Nasir (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel for pre OBF QUI")
                        .bloodCursed()
                        .providedGameAction(VampireWave11BFactories.bajazetAggHandStrike()));

        add(cards, CardBuilder.create("200163")
                        .name("Bakr (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dem pro CEL OBF QUI")
                        .bloodCursed()
                        .gameAction(VampireAbilityFactories.enterCombatAction(
                                "200163", "Bakr: Enter Combat (+1 Stealth, Cost 1 Blood)", 1, 1,
                                (actor, target) -> isMinion().test(actor.game(), target))));

        add(cards, CardBuilder.create("200164")
                        .name("Baldesar Rossellini (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for nec DOM POT")
                        .strength(2));

        add(cards, CardBuilder.create("200165")
                        .name("Banjoko (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pot DOM")
                        .blackHand()
                        .seraph());

        add(cards, CardBuilder.create("201781")
                        .name("Barachiel (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani AUS DOM FOR")
                        .gameAction(VampireAbilityFactories.enterCombatAction(
                                "201781", "Barachiel: Enter Combat with Minion", 0, 0,
                                (actor, target) -> isMinion().test(actor.game(), target))));

        // Barbaro Lucchese (200166): +1 stealth change clan; +1 stealth D taint counter -> infernal at 2
                add(cards, CardBuilder.create("200166")
                        .name("Barbaro Lucchese (G3)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dai obf pre tha")
                        .infernal()
                        .gameAction(VampireWave10AFactories.barbaroChangeClanAction())
                        .gameAction(VampireWave10AFactories.barbaroTaintAction()));

        // The Baron (200167): unlock phase look at hand of each Methuselah controlling a ready Giovanni
                add(cards, CardBuilder.create("200167")
                        .name("The Baron (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dom FOR NEC OBF THN")
                        .bleed(2)
                        .providedGameAction(VampireWave12EFactories.theBaronLookAtGiovanniHands()));

        // Baron Dieudonne (200168): minion phase burn 1 blood to unlock after successful action
                add(cards, CardBuilder.create("200168")
                        .name("Baron Dieudonne (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Brussels")
                        .disciplines("ANI OBF POT PRO")
                        .providedGameAction(VampireWave13AFactories.baronDieudonneUnlock()));

        add(cards, CardBuilder.create("200169")
                        .name("Baroque (G5)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for obf NEC THN")
                        .gameAction(VampireAbilityFactories.enterCombatAction(
                                "200169", "Baroque: Enter Combat with Younger Non-Giovanni/Nosferatu", 0, 0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && target.integerValue(Attributes.CAPACITY, 0).value()
                                                < actor.integerValue(Attributes.CAPACITY, 0).value()
                                        && !hasClan("Giovanni").test(actor.game(), target)
                                        && !hasClan("Nosferatu").test(actor.game(), target))));

                add(cards, CardBuilder.create("200170")
                        .name("Barry (G2)")
                        .type("Vampire")
                        .subtype("Chicago")
                        .clan("Blood Brother")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for pot san vic")
                        .sterile()
                        .attributeEffect(CryptCombatEffects.strengthVsAllyOrYoungerVampire("Barry")));

        // Barth (200171): prey/predator cap <= 3 vampires get -1 stealth while Barth is ready & unlocked via VampireSpecialRules
                add(cards, CardBuilder.create("200171")
                        .name("Barth (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel PRE")
                        .actionModifier(CryptBleedStealthModifiers.barthNeighborSmallVampireStealthPenalty()));

        // Bartholomew (200172): if unlocked at start of controller's turn, +1 pool (via VampireLifecycleRules)
                add(cards, CardBuilder.create("200172")
                        .name("Bartholomew (G2)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt AUS MYT NEC")
                        .trigger(bartholomewUnlockPoolTrigger()));

                add(cards, CardBuilder.create("200173")
                        .name("Basil (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf")
                        .attributeEffect(CryptCombatEffects.basilOlderOpponentStrengthAura()));

        add(cards, CardBuilder.create("200174")
                        .name("Basilia (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("obf pot ANI FOR PRO")
                        .attributeEffect(VampireAbilityFactories.aggravatedHandDamage()));

        add(cards, CardBuilder.create("200175")
                        .name("Basir (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("qui")
                        .bloodCursed()
                        .actionModifier(CryptActionModifiers.cannotBlock())
                        .trigger(CryptCardPlayedTriggers.basirDisciplineMasterBloodTrigger()));

        // Batsheva (ADV) (200177): +1 strength vs Malkavian; [MERGED] +1 strength (+ bonus vs Malkavian/Tzimisce)
                add(cards, CardBuilder.create("200177")
                        .name("Batsheva (G4 ADV)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obt pot ANI PRE")
                        .advanced()
                        .attributeEffect(VampireWave13AFactories.batshevaAdvStrength()));

        // Batsheva (200176): +1 strength in combat with a Tzimisce
                add(cards, CardBuilder.create("200176")
                        .name("Batsheva (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obt pot ANI PRE")
                        .attributeEffect(VampireWave13AFactories.conditionalOpponentClanStrength(
                                "Batsheva", "Tzimisce")));

        add(cards, CardBuilder.create("200178")
                        .name("Bear Paw (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre pro ANI"));

        // Beast, The Leatherface of Detroit (200179): cannot play action cards or have equipment/retainers; D enter combat with any other Methuselah's minion
                add(cards, CardBuilder.create("200179")
                        .name("Beast, The Leatherface of Detroit (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani cel OBF POT")
                        .strength(2)
                        .actionModifier(CryptActionModifiers.beastRestrictions())
                        .gameAction(VampireWave11BFactories.beastEnterCombatAny()));

        add(cards, CardBuilder.create("200181")
                        .name("B\u00e9atrice \"Oracle171\" Tremblay (G4)")
                        .type("Imbued")
                        .clan("Innocent")
                        .capacity(3)
                        .group(4)
                        .disciplines("inn ven"));

        add(cards, CardBuilder.create("200180")
                        .name("B\u00e9atrice L'Angou (G2)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom nec MYT"));

        add(cards, CardBuilder.create("200182")
                        .name("Beauregard Krueller (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dem obf"));

        // Beckett (ADV) (200184): +X hand size per Gehenna card in play via VampireSpecialRules; leave ready -> discard hand
                add(cards, CardBuilder.create("200184")
                        .name("Beckett (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel tha ANI FOR PRO")
                        .advanced()
                        .trigger(VampireWave10AFactories.beckettAdvLeaveReadyTrigger())
                        .attributeEffect(CryptCardHelpers.beckettAdvGehennaHandSizeEffect()));

        add(cards, CardBuilder.create("200183")
                        .name("Beckett (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel ANI FOR PRO")
                        .gameAction(GameActionDefinitionBuilder.create("200183:draw_three")
                                .name("Beckett: Draw 3 Cards and Discard Down to Hand Size")
                                .action(ActionDefinition.builder("200183:draw_three")
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> action.actingPlayer().ifPresent(player -> {
                                            int toDraw = Math.min(3, player.library().size());
                                            if (toDraw > 0) {
                                                List<CardView> drawn = List.copyOf(player.library().subList(0, toDraw));
                                                int nextHandIdx = player.hand().size();
                                                for (CardView card : drawn) {
                                                    card.moveTo(Region.HAND);
                                                    card.set(Attributes.INDEX, nextHandIdx++);
                                                }
                                                List<CardView> remaining = player.library().stream()
                                                        .filter(c -> !drawn.contains(c))
                                                        .toList();
                                                for (int i = 0; i < remaining.size(); i++) {
                                                    remaining.get(i).set(Attributes.INDEX, i);
                                                }
                                                player.reconcile();
                                            }
                                            if (player.hand().size() > player.handSize()) {
                                                player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                                if (game.view().currentGameAction().isEmpty()) {
                                                    game.view().newGameAction(net.vekn.vtes.messages.ChooseGameAction.builder()
                                                            .gameId(game.id())
                                                            .playerId(player.id())
                                                            .actionId(StandardGameActions.FRAGMENT_DISCARD)
                                                            .subjectId(player.id())
                                                            .build());
                                                }
                                            }
                                        })))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("200185")
                        .name("Beetleman (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf ANI"));

        add(cards, CardBuilder.create("200186")
                        .name("Bela (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani obf pro DEM")
                        .stealth(-1)
                        .cannotPerformPoliticalActions());

        // Bela Kardoza (200187): polling burn X blood for +X votes
                add(cards, CardBuilder.create("200187")
                        .name("Bela Kardoza (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom CEL POT PRE VIC")
                        .providedGameAction(VampireWave13AFactories.belaKardozaBurnXVotes()));

        add(cards, CardBuilder.create("201537")
                        .name("Belinde (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Copenhagen")
                        .disciplines("ani aus pot OBF"));

        add(cards, CardBuilder.create("200188")
                        .name("Belle Equitone (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ser"));

        add(cards, CardBuilder.create("200189")
                        .name("Benedict Giovanni, Agent (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel dom nec FOR POT"));

        add(cards, CardBuilder.create("201524")
                        .name("Benedito, a Lanterna (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Fortaleza")
                        .disciplines("ani aus obf POT"));

        add(cards, CardBuilder.create("200190")
                        .name("Benjamin Rose (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Washington")
                        .disciplines("ani pot AUS OBF")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("200190:political")
                                .name("Benjamin Rose: +1 Hand Size Referendum")
                                .action(ActionDefinition.builder()
                                        .actionKind(net.vekn.vtes.enums.ActionKind.POLITICAL)
                                        .baseStealth(1))
                                .political(ReferendumDefinition.builder("200190:ref")
                                        .resolvePassed((game, ref) -> ref.callingPlayer()
                                                .ifPresent(p -> p.set(Attributes.HAND_SIZE, p.handSize() + 1))))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("201742")
                        .name("Berenguela, The Vicious (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI OBF POT")
                        .path("Caine"));

        // Bernard, the Scourge (200191): +1 stealth political action to call blood hunt on cap <= 4 vampire
                add(cards, CardBuilder.create("200191")
                        .name("Bernard, the Scourge (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pre pro")
                        .providedGameAction(VampireWave13AFactories.bernardCallBloodHuntSmall()));

        add(cards, CardBuilder.create("200192")
                        .name("Bertrand d'Anjou (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus cel qui")
                        .bloodCursed());
    }

    /**
     * Registers part 5 of CryptCardsAtoB (48 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200193")
                        .name("Beth Malcolm (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani FOR PRE")
                        .bleed(2));

        // Bethany Ray (200194): Toreador / Toreador antitribu +1 bleed against controller via VampireSpecialRules
                add(cards, CardBuilder.create("200194")
                        .name("Bethany Ray (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus PRE")
                        .actionModifier(CryptBleedStealthModifiers.defensiveClanBleedAura(1, "Toreador", "Toreador antitribu")));

        add(cards, CardBuilder.create("200195")
                        .name("Bez Dunsirn (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("POT")
                        .trigger(VampireWave8CFactories.bezLeaveReadyDiscardTrigger()));

        add(cards, CardBuilder.create("200196")
                        .name("Bianca (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre CEL")
                        .strength(2));

        add(cards, CardBuilder.create("201580")
                        .name("Bijou (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel tha"));

        add(cards, CardBuilder.create("200197")
                        .name("Bill Butler (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pro"));

        add(cards, CardBuilder.create("200198")
                        .name("Billy (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for AUS"));

        // Bindusara, Historian of the Kindred (200199): search library for Arcane Library / Elder Library / Fragment of the Book of Nod
                add(cards, CardBuilder.create("200199")
                        .name("Bindusara, Historian of the Kindred (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha AUS DOM FOR PRE")
                        .bleed(2)
                        .gameAction(VampireWave11BFactories.bindusaraSearchLibraryMaster()));

        add(cards, CardBuilder.create("201525")
                        .name("Bituin (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Manila")
                        .disciplines("ani cel dom THA"));

        // Black Annis (200200): D enter combat with predator/prey minion; other non-hunt actions cost +1 blood
                add(cards, CardBuilder.create("200200")
                        .name("Black Annis (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pro OBF POT")
                        .stealth(1)
                        .strength(2)
                        .actionModifier(CryptActionModifiers.blackAnnisNonHuntExtraBloodCheck())
                        .trigger(CryptActionTriggers.blackAnnisExtraBloodPayTrigger())
                        .providedGameAction(VampireAbilityFactories.enterCombatAction(
                                "200200", "Black Annis: Enter Combat with Predator/Prey Minion", 0, 0,
                                (actor, cand) -> {
                                    PlayerView ctrl = actor.game().view().player(actor.controllerId());
                                    if (ctrl == null) {
                                        return false;
                                    }
                                    UUID candCtrl = cand.optionalId(Attributes.CONTROLLER).orElse(null);
                                    if (candCtrl == null) {
                                        return false;
                                    }
                                    boolean isPrey = ctrl.prey() != null && candCtrl.equals(ctrl.prey().id());
                                    boolean isPred = ctrl.predator() != null && candCtrl.equals(ctrl.predator().id());
                                    return (isPrey || isPred)
                                            && net.vekn.vtes.cards.CardRequirements.isMinion().test(actor.game(), cand);
                                })));

        add(cards, CardBuilder.create("200201")
                        .name("Black Cat (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre CEL")
                        .costModifier(VampireWave8AFactories.blackCatEquipmentDiscount()));

        add(cards, CardBuilder.create("200202")
                        .name("Black Lotus (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus obf ser DOM"));

        add(cards, CardBuilder.create("200203")
                        .name("Black Wallace (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obt tha DOM POT"));

        // Blackhorse Tanner (200204): once/turn place just-drawn card on bottom of library & draw a new card
                add(cards, CardBuilder.create("200204")
                        .name("Blackhorse Tanner (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS DOM FOR")
                        .blackHand()
                        .trigger(CryptCardHelpers.blackhorseCardPutInHandTrigger())
                        .providedGameAction(VampireWave10IFactories.blackhorseBottomRedraw()));

        add(cards, CardBuilder.create("200205")
                        .name("Blaise (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf vic ANI CEL")
                        .strength(2));

        // Blanche Hill (200206): once/turn unlock after successfully hunting; Scarce
                add(cards, CardBuilder.create("200206")
                        .name("Blanche Hill (G2)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus FOR OBE")
                        .scarce()
                        .providedGameAction(VampireWave11BFactories.blancheHuntUnlock()));

        add(cards, CardBuilder.create("200207")
                        .name("Blister (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pot"));

        add(cards, CardBuilder.create("200208")
                        .name("Bloodfeud (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf"));

        add(cards, CardBuilder.create("200209")
                        .name("Bloody Mary (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pre AUS DEM OBF")
                        .bleed(2));

                add(cards, CardBuilder.create("200210")
                        .name("Blythe Candeleria (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus THA")
                        .attributeEffect(CryptCombatEffects.strengthVsClan(-1, "Blythe Candeleria", "Malkavian")));

        add(cards, CardBuilder.create("200211")
                        .name("Bobby Lemon (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pro ANI"));

        add(cards, CardBuilder.create("201528")
                        .name("Boles\u0142aw Gutowski (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani aus cel dom obf pre")
                        .gameAction(VampireWave8DFactories.boleslawRevealCryptAbility())
                        .attributeEffect(VampireWave8DFactories.boleslawStrengthBonusEffect()));

        // Boss Callihan (ADV) (200213): Anarch; -1 intercept vs Sabbat; MERGED Baron of New York
                add(cards, CardBuilder.create("200213")
                        .name("Boss Callihan (G3 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("dom for pro PRE")
                        .advanced()
                        .actionModifier(CryptInterceptModifiers.interceptVsSect(Sect.SABBAT, -1))
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.BARON, "Boss Callihan (MERGED: Baron of New York)"))
                        .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                                "New York", "Boss Callihan (MERGED: Baron of New York)")));

        // Boss Callihan (200212): cannot rescue other vampires from torpor
                add(cards, CardBuilder.create("200212")
                        .name("Boss Callihan (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for pro PRE")
                        .actionModifier(CryptActionModifiers.cannotPerformActionDefinition(
                                StandardGameActions.RESCUE,
                                "Boss Callihan cannot rescue other vampires from torpor")));

        add(cards, CardBuilder.create("200214")
                        .name("Bothwell (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani for"));

        add(cards, CardBuilder.create("200215")
                        .name("Boy Toy (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dem"));

        add(cards, CardBuilder.create("200216")
                        .name("Brachah (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for CEL PRE"));

        add(cards, CardBuilder.create("201711")
                        .name("Braden White (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obl pot"));

        add(cards, CardBuilder.create("201581")
                        .name("Brandon Grime (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pot pre tha CEL"));

        add(cards, CardBuilder.create("201667")
                        .name("Branimira (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Sofia")
                        .disciplines("dom pre pro ANI")
                        .attributeEffect(intDeltaEffect(Attributes.INTERCEPT, 1, "Branimira",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.controller() instanceof PlayerView p && p.pool() <= 9)));

        add(cards, CardBuilder.create("200217")
                        .name("Brazil (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus"));

        add(cards, CardBuilder.create("201538")
                        .name("Bret Stryker (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("CEL PRE")
                        .actionModifier(CryptInterceptModifiers.interceptVsTitledVampire(-1)));

        add(cards, CardBuilder.create("200218")
                        .name("Brian Thompson (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi for"));

        add(cards, CardBuilder.create("200219")
                        .name("Brigitte Mandisa (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for obf thn NEC"));

        add(cards, CardBuilder.create("201539")
                        .name("Brock Sterling (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("FOR"));

        // Bronwen (200220): once/combat strike: dodge
                add(cards, CardBuilder.create("200220")
                        .name("Bronwen (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("dom obt CEL POT PRE")
                        .combatEffect(VampireWave11BFactories.bronwenDodgeCombatEffect()));

        add(cards, CardBuilder.create("200221")
                        .name("Brooke (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom tha"));

        add(cards, CardBuilder.create("200222")
                        .name("Bruce de Guy (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.CARDINAL)
                        .disciplines("AUS DOM FOR OBT")
                        .bleed(2));

        // Brunhilde (ADV) (200224): Go Anarch costs 0 blood for controlled vampires; MERGED D enter combat with non-Anarch
                add(cards, CardBuilder.create("200224")
                        .name("Brunhilde (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Stockholm")
                        .disciplines("pre ANI FOR PRO")
                        .advanced()
                        .freeGoAnarch()
                        .costModifier(VampireWave10BFactories.brunhildeGoAnarchCostModifier())
                        .gameAction(VampireWave10BFactories.brunhildeMergedEnterCombat()));

        // Brunhilde (200223): +1 bleed vs Methuselah controlling a ready Ventrue (via VampireSpecialRules); +1 strength
                add(cards, CardBuilder.create("200223")
                        .name("Brunhilde (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre ANI FOR PRO")
                        .strength(2)
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Ventrue", 1)));

        add(cards, CardBuilder.create("201790")
                        .name("Bruxa Branca (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(5)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS FOR")
                        .providedGameAction(GameActionDefinitionBuilder.create("201790:intercept")
                                .name("Bruxa Branca: +1 Intercept")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.BRUXA_INTERCEPT_ROUND, -1) == round) {
                                        return false;
                                    }
                                    return game.view().currentAction()
                                            .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                            .filter(a -> Optional.of(provider.id()).equals(a.blockingMinionId()))
                                            .filter(a -> a.stealth() > a.intercept())
                                            .isPresent();
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(bruxa ->
                                        game.view().currentAction().ifPresent(action -> {
                                            action.set(Attributes.INTERCEPT,
                                                    action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                            bruxa.set(Attributes.BRUXA_INTERCEPT_ROUND,
                                                    game.view().optionalInteger(Attributes.ROUND, 0));
                                        })))));

        add(cards, CardBuilder.create("200225")
                        .name("Bryan Van Duesen (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pre DOM THA")
                        .bleed(2));

        add(cards, CardBuilder.create("200227")
                        .name("Bulscu (G5 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre AUS DOM FOR")
                        .advanced()
                        .strength(2)
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.PRINCE, "Bulscu (ADV) [MERGED: Prince of Budapest]"))
                        .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                                "Budapest", "Bulscu (ADV) [MERGED: Prince of Budapest]")));

        add(cards, CardBuilder.create("200226")
                        .name("Bulscu (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pot pre AUS FOR")
                        .providedGameAction(VampireWave9AFactories.bulscuStealAction()));

        add(cards, CardBuilder.create("200228")
                        .name("Bupe Kuila (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pre OBF POT SER")
                        .intercept(1));

        add(cards, CardBuilder.create("200229")
                        .name("Byzar (G6)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pre AUS FOR NEC OBF")
                        .stealth(1));

        add(cards, CardBuilder.create("201661")
                        .name("\"Coach\" Tyrone Soros (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("obf pre"));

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
    }
}
