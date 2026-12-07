package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave8CFactories;
import net.vekn.vtes.effects.VampireWave8DFactories;
import net.vekn.vtes.effects.VampireWave8EFactories;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Vampire crypt cards of Group 6.
 */
final class StandardCardsVampiresGroup6 {

    private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
            StandardCardsVampiresGroup6::registerPart1,
            StandardCardsVampiresGroup6::registerPart2,
            StandardCardsVampiresGroup6::registerPart3,
            StandardCardsVampiresGroup6::registerPart4,
            StandardCardsVampiresGroup6::registerPart5);

    private StandardCardsVampiresGroup6() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        StandardCards.runRegistrars(cards, PARTS);
    }

    private static void registerPart1(Map<String, Card> cards) {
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

        add(cards, CardBuilder.create("200007")
                .name("Abid bin Haji, Scholar of Mirrors (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS CEL OBF QUI")
                .bloodCursed());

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

        add(cards, CardBuilder.create("201635")
                .name("Adelino Da Silva (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot pre tha")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "adelinoOlderRescueDiscount", "Rescuing an older vampire from torpor costs -2 blood")));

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

        add(cards, CardBuilder.create("200015")
                .name("Adri, The Seeker (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(2)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("for")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "adriMinistryIntercept", "+1 intercept against Ministries")));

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

        add(cards, CardBuilder.create("201708")
                .name("Aintzane Arriaga (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("DOM OBL POT"));

        add(cards, CardBuilder.create("201737")
                .name("Aitana, The Unholy (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for tha AUS OBL")
                .path("Death and the Soul"));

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

        add(cards, CardBuilder.create("200042")
                .name("Alcoan (G6)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for AUS CEL NEC")
                .providedGameAction(VampireWave8CFactories.alcoanPeekOpposingHand()));

        add(cards, CardBuilder.create("201717")
                .name("Alek K\u00f6nig (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(3)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("OBL"));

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
                .disciplines("pre AUS DOM OBF"));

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

        add(cards, CardBuilder.create("201577")
                .name("Aluc Romas de Leon (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus obf pro PRE"));

        add(cards, CardBuilder.create("201624")
                .name("Amelia Locke (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel dom FOR PRE"));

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

        add(cards, CardBuilder.create("200089")
                .name("Angel Chavarria (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(3)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("THN"));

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

        add(cards, CardBuilder.create("201657")
                .name("Anita Wainwright (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("cel pre"));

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
                        "annabelleLockedToreadorStealth", "While locked, other controlled Toreador get +1 stealth")));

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

        add(cards, CardBuilder.create("201709")
                .name("Araceli \"Celia\" Rivera (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom obl"));

        add(cards, CardBuilder.create("200134")
                .name("Ariel (G6)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("AUS FOR VAL"));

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

        add(cards, CardBuilder.create("201655")
                .name("Arjun Shah (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("obf THA"));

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

        add(cards, CardBuilder.create("201534")
                .name("Aunt Linda (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("obf POT"));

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

        add(cards, CardBuilder.create("201637")
                .name("Ayse Dhanial (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom tha")
                .providedGameAction(VampireWave8EFactories.ayseDiscardForBlood()));

        add(cards, CardBuilder.create("200156")
                .name("Azrael (G6)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for AUS VAL")
                .combatEffect(VampireWave8CFactories.azraelNoPressToEnd())
                .providedGameAction(VampireWave8CFactories.azraelHuntRedirect()));

        add(cards, CardBuilder.create("201710")
                .name("Azucena (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("pot DOM OBL"));

        add(cards, CardBuilder.create("201536")
                .name("Baixinho (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obf"));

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

        add(cards, CardBuilder.create("201742")
                .name("Berenguela, The Vicious (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ANI OBF POT")
                .path("Caine"));

        add(cards, CardBuilder.create("200195")
                .name("Bez Dunsirn (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(2)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("POT")
                .trigger(VampireWave8CFactories.bezLeaveReadyDiscardTrigger()));

        add(cards, CardBuilder.create("201580")
                .name("Bijou (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel tha"));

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

        add(cards, CardBuilder.create("201538")
                .name("Bret Stryker (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("CEL PRE"));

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

        add(cards, CardBuilder.create("200229")
                .name("Byzar (G6)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(10)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("dom pre AUS FOR NEC OBF")
                .stealth(1));

        add(cards, CardBuilder.create("200241")
                .name("Cao Nguyen (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("SER"));

        add(cards, CardBuilder.create("201521")
                .name("Casey Snyder (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Columbus")
                .disciplines("ani cel for PRO"));

        add(cards, CardBuilder.create("201540")
                .name("Catalina Vega (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Buenos Aires")
                .disciplines("for AUS CEL PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201626")
                .name("Cedrick Calhoun (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("pot ANI DOM OBF")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "cedrickTorporOnFailedRef", "Goes to torpor if referendum he calls is cancelled or fails")));

        add(cards, CardBuilder.create("200264")
                .name("Chalcedony (G6)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("FOR POT THA VIS")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                .slave("Tremere")
                .costModifier(VampireWave8CFactories.chalcedonyGargoyleDiscount()));

        add(cards, CardBuilder.create("201541")
                .name("Chelsea Blake (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel for pre DOM"));

        add(cards, CardBuilder.create("201542")
                .name("Chrysanthemum (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom AUS THA"));

        add(cards, CardBuilder.create("201638")
                .name("Chun Hei (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("CEL POT PRE")
                .strength(2));

        add(cards, CardBuilder.create("201669")
                .name("Clara Hjortsh\u00f8j (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani aus dom PRO"));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201743")
                .name("Coco Thorn (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("dom for obf")
                .path("Cathari"));

        add(cards, CardBuilder.create("201543")
                .name("Colette (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom AUS OBF"));

        add(cards, CardBuilder.create("201744")
                .name("Concordia (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("for pot DOM PRE")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("200294")
                .name("Count Jocalo (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("NEC OBF PRE SER THA")
                .bleed(2));

        add(cards, CardBuilder.create("201745")
                .name("Crossbreaker (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("ANI OBF POT THA")
                .path("Caine")
                .gameAction(GameActionDefinitionBuilder.create()
                        .id("201745:agg_hands")
                        .name("Crossbreaker: Burn 1 Blood for Aggravated Hand Strikes")
                        .combat(CombatEffectDefinition.builder("201745:agg_hands")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION)
                                .aggravatedHandDamage(true)
                                .onAttach((game, combat, effect) ->
                                        effect.subjectId().ifPresent(combat::upgradePendingHandDamageToAggravated)))
                        .variableBloodCost((game, av) -> 1)
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> subject != null
                                        && !subject.isContested()
                                        && !subject.isUsedInCombatRound("201745:agg_hands")))
                        .evaluate((game, av) -> av.subject()
                                .ifPresent(s -> s.markUsedInCombatRound("201745:agg_hands")))));

        add(cards, CardBuilder.create("201582")
                .name("Crystal Lynn (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("OBF PRE PRO"));

        add(cards, CardBuilder.create("201746")
                .name("Cyan Sin (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(2)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("cel")
                .path("Cathari"));

        add(cards, CardBuilder.create("201729")
                .name("Dafina Hanganu (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Constanza")
                .disciplines("for DOM OBL POT")
                .gameAction(VampireAbilityFactories.enterCombatAction(
                        "201729", "Dafina Hanganu: Enter Combat with Minion", 0, 0,
                        (actor, target) -> isMinion().test(actor.game(), target))));

        add(cards, CardBuilder.create("201747")
                .name("Damian (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Pittsburgh")
                .disciplines("for pre DOM OBL POT")
                .path("Power and the Inner Voice")
                .attributeEffect(VampireWave8EFactories.damianCardinalBleedEffect()));

        add(cards, CardBuilder.create("201639")
                .name("Daria (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani AUS OBF")
                .providedGameAction(VampireWave8EFactories.dariaLockForNosferatuStealth()));

        add(cards, CardBuilder.create("201583")
                .name("Dario Ziggler (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani pro tha FOR"));

        add(cards, CardBuilder.create("200338")
                .name("Desiree Narayan, Anarch Historian (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani cel for nec CHI"));

        add(cards, CardBuilder.create("201748")
                .name("Devorah (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("cel for pot PRE")
                .path("Cathari")
                .attributeEffect(intDeltaEffect(Attributes.STEALTH, 1, "Devorah",
                        host -> host.isInPlay() && !host.isContested()
                                && host.controller() instanceof PlayerView p && p.pool() <= 5)));

        add(cards, CardBuilder.create("200341")
                .name("Dhita Choudhair (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus ANI CHI"));

        add(cards, CardBuilder.create("201584")
                .name("Doctor Morocco (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("cel obf pre PRO"));

        add(cards, CardBuilder.create("200356")
                .name("Domenic Giovanni (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec POT"));

        add(cards, CardBuilder.create("201544")
                .name("Donny Kowalczyk (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Pittsburgh")
                .disciplines("cel dom obf AUS"));

        add(cards, CardBuilder.create("200370")
                .name("Dorka (G6)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for san vic")
                .sterile());

        add(cards, CardBuilder.create("200371")
                .name("Dovey Ebfwe (G6)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ani for PRE SPI")
                .blackHand()
                .sterile());

        add(cards, CardBuilder.create("200382")
                .name("Dr. Oliver Genet (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot DOM NEC")
                .costModifier(VampireWave8CFactories.oliverGenetDiscount()));

        add(cards, CardBuilder.create("201546")
                .name("Dr. Stephen Norton (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus OBF"));

        add(cards, CardBuilder.create("201695")
                .name("D\u00f3nal O'Connor (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Dublin")
                .disciplines("CEL DOM POT")
                .gameAction(VampireWave8EFactories.donalMinionPhaseUnlock()));

        add(cards, CardBuilder.create("201730")
                .name("Egidia Arr\u00fa (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("pro DOM OBL POT")
                .strength(2));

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
                                    View actor = action.actingMinion().orElse(null);
                                    if (actor != null) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                    PlayerView actorPlayer = action.actingPlayer().orElse(null);
                                    if (actor != null && actorPlayer != null && actorPlayer.library().size() >= 2) {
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
                        .usable(allOf(isReadyAndUnlocked(), inPhase(Phase.MINION), canPayBlood(1)))));

        add(cards, CardBuilder.create("201627")
                .name("Evan Klein (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom pre OBF")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "evanKleinCoinFlip", "Directed actions targeting Evan flip a coin; tails fails the action")));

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

        add(cards, CardBuilder.create("201588")
                .name("Faruq Abd al-Qadir (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("cel obf POT PRE PRO")
                .strength(2));

        add(cards, CardBuilder.create("201616")
                .name("Fiorenza Savona (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus for DOM PRE"));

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

        add(cards, CardBuilder.create("201751")
                .name("Fotini Katsikaris (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for pot AUS DOM OBF")
                .path("Cathari"));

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
                .bleed(2));

        add(cards, CardBuilder.create("201752")
                .name("Frau Sch\u00e4del (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus dom for OBL THA")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("200487")
                .name("Gabi (G6)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for SAN VIC")
                .sterile());

        add(cards, CardBuilder.create("201527")
                .name("Gabriel Tremblay (G6)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus pot pro")
                .stealth(-1));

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

        add(cards, CardBuilder.create("201753")
                .name("Glissando (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("obf pre AUS CEL")
                .path("Cathari"));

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

        add(cards, CardBuilder.create("201754")
                .name("Gostoso (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for obf pot PRE")
                .path("Cathari"));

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
                .providedGameAction(VampireWave8CFactories.grotesqueBindLocation()));

        add(cards, CardBuilder.create("201642")
                .name("Gwenllian Arwyn (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(9)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani dom for CEL POT PRE")
                .strength(2));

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

        add(cards, CardBuilder.create("200570")
                .name("Harlan Graves (G6)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("mel pre FOR")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "harlanNoBloodHuntAndIntercept", "No blood hunt if diablerized; -1 intercept on non-bleed actions")));

        add(cards, CardBuilder.create("201756")
                .name("Hekla \"Bonecrusher\" J\u00f3nasd\u00f3ttir (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("cel POT THA")
                .path("Caine"));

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
                                        && v.optionalCard().map(StandardCardsVampiresGroup6::isHecataOrOblivionAlly).orElse(false))))
                        .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            try {
                                UUID targetId = UUID.fromString(valueStr.trim());
                                UUID ctrlId = actionView.controllerId();
                                return actionView.game().views()
                                        .filter(v -> targetId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                && ctrlId.equals(v.ownerId())
                                                && v.optionalCard().map(StandardCardsVampiresGroup6::isHecataOrOblivionAlly).orElse(false))
                                        .isPresent();
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })));

        add(cards, CardBuilder.create("200585")
                .name("Helen Fairchild (G6)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("cel obf pre spi")
                .sterile());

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

        add(cards, CardBuilder.create("200598")
                .name("Hillanvale (G6)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("obf FOR MEL")
                .providedGameAction(VampireWave8CFactories.hillanvaleDiscardMelForBleed()));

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

        add(cards, CardBuilder.create("201549")
                .name("Horace Radcliffe (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("obf ANI POT"));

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

        add(cards, CardBuilder.create("200615")
                .name("Iago Castille (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ANI CHI FOR OBT")
                .intercept(1));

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
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "imannaCallerVote", "+1 vote in referendums she calls")));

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
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200685")
                .name("Jean Lisle (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot FOR OBF THN")
                .gameAction(VampireWave8CFactories.jeanLisleAggHand()));

        add(cards, CardBuilder.create("201593")
                .name("Jenny Silver (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("obf PRE PRO"));

        add(cards, CardBuilder.create("201595")
                .name("Joaqu\u00edn de C\u00e1diz (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("for pro"));

        add(cards, CardBuilder.create("200725")
                .name("Josette (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot pre FOR OBF THN")
                .gameAction(VampireWave8CFactories.josetteStealTorporVampire()));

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
                .path("Cathari"));

        add(cards, CardBuilder.create("201596")
                .name("Kalinda (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("tha CEL OBF")
                .providedGameAction(GameActionDefinitionBuilder.create("201596:burn_edge_unlock")
                        .name("Kalinda: Burn Edge to Unlock")
                        .use()
                        .assignable(CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && !provider.isContested()
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.id())
                                && subject.id().equals(game.view().activePlayerId())
                                && game.view().hasEdge(subject.id()))
                        .evaluate((game, actionView) -> {
                            View provider = actionView.provider().orElse(null);
                            UUID playerId = actionView.subject().map(View::id).orElse(null);
                            if (provider == null || playerId == null || !game.view().hasEdge(playerId)) {
                                return;
                            }
                            game.view().clearEdge();
                            provider.set(Attributes.LOCKED, false);
                        })));

        add(cards, CardBuilder.create("201759")
                .name("Kalyani, Agent of Doom (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obf pot ANI CEL THA")
                .path("Caine")
                .strength(2));

        add(cards, CardBuilder.create("201713")
                .name("Kamaluddin (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for pot DOM OBL"));

        add(cards, CardBuilder.create("201597")
                .name("Kamile Paukstys (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani for PRO")
                .bleed(2));

        add(cards, CardBuilder.create("201621")
                .name("Karl Schrekt (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(10)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.VOTES_2)
                .disciplines("AUS DOM FOR PRE THA")
                .intercept(1));

        add(cards, CardBuilder.create("200756")
                .name("Karmenita Yoryari (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Lisbon")
                .disciplines("ANI CHI DEM FOR")
                .gameAction(VampireWave8CFactories.karmenitaBurnEquipmentOrLocation()));

        add(cards, CardBuilder.create("201598")
                .name("Kasim Bayar (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("aus pot CEL OBF THA")
                .bleed(2));

        add(cards, CardBuilder.create("201604")
                .name("Kassandra Tassaki (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Thessaloniki")
                .disciplines("obf CEL THA"));

        add(cards, CardBuilder.create("201552")
                .name("Kathy Glens (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel tha PRE"));

        add(cards, CardBuilder.create("201659")
                .name("Keegan (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus cel ANI FOR PRO")
                .providedGameAction(VampireWave8EFactories.keeganUnlockAfterGangrelAction()));

        add(cards, CardBuilder.create("201599")
                .name("Khadija Al-Kindi (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("CEL OBF THA"));

        add(cards, CardBuilder.create("201760")
                .name("Khin Aye (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("dom for POT PRE")
                .path("Power and the Inner Voice")
                .attributeEffect(intDeltaEffect(Attributes.HAND_SIZE, 1, "Khin Aye",
                        host -> host instanceof PlayerView p
                                && p.predator() != null
                                && readyMinionCount(p.predator()) > readyMinionCount(p))));

        add(cards, CardBuilder.create("200781")
                .name("Khurshid (G6)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("AUS FOR NEC POT")
                .strength(3));

        add(cards, CardBuilder.create("201574")
                .name("Kuy\u00e9n (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Santiago")
                .disciplines("ANI PRO")
                .costModifier(allyOrRetainerDiscount("201574",
                        card -> "Animal".equalsIgnoreCase(card.get(Card.SUBTYPE)))));

        add(cards, CardBuilder.create("200801")
                .name("La Viuda Blanca (G6)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for obf AUS NEC")
                .gameAction(VampireWave8CFactories.laViudaDrawTwoAction()));

        add(cards, CardBuilder.create("201643")
                .name("Lady Scarlett Churchill (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for PRE")
                .playAsClan("Toreador")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "scarlettPlayAsToreador", "Can play cards requiring a Toreador as if she were Toreador")));

        add(cards, CardBuilder.create("200808")
                .name("Lailah (G6)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus VAL"));

        add(cards, CardBuilder.create("201553")
                .name("Larissa Moreira (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pot ANI OBF")
                .providedGameAction(GameActionDefinitionBuilder.create("201553:bleed_boost")
                        .name("Larissa Moreira: Discard [ani] for +1 Bleed")
                        .use()
                        .assignable(CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || subject == null || !provider.controllerId().equals(subject.id())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.actionKind() != ActionKind.BLEED
                                    || !provider.id().equals(action.actingMinionId())
                                    || action.state() == ActionState.RESOLVING
                                    || action.state() == ActionState.RESOLVED
                                    || action.id().equals(provider.optionalId(Attributes.LARISSA_BLEED_ACTION_ID).orElse(null))) {
                                return false;
                            }
                            return hasMatchingHandCard(game, subject.id(),
                                    card -> card.get(Disciplines.ANIMALISM) != null);
                        })
                        .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) ->
                                isMatchingHandCard(actionView, valueStr,
                                        card -> card.get(Disciplines.ANIMALISM) != null))
                        .evaluate((game, actionView) -> {
                            View provider = actionView.provider().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider == null || action == null) {
                                return;
                            }
                            actionView.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
                            action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            provider.set(Attributes.LARISSA_BLEED_ACTION_ID, action.id());
                            game.reconcile();
                        })));

        add(cards, CardBuilder.create("201554")
                .name("Lauren (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("201761")
                .name("Lawbringer (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ani pro")
                .path("Caine"));

        add(cards, CardBuilder.create("200828")
                .name("Legba (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Port-au-Prince")
                .disciplines("obf PRE SER THA")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "legbaBlockOtherMinistries", "Other Methuselahs' Ministries cannot vote/ballot in Legba's referendums")));

        add(cards, CardBuilder.create("201721")
                .name("Lenelle, Mambo of Birmingham (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus FOR OBL")
                .gameAction(GameActionDefinitionBuilder.create("201721:exchange")
                        .name("Lenelle: Exchange Hand Card for Ash Heap Library Card (+1 Stealth, 1 Blood)")
                        .action(ActionDefinition.builder("201721:exchange")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    if (actor == null) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(actor, 1);
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .ifPresent(handCard -> handCard.moveTo(Region.ASH_HEAP));
                                    action.optionalId(Attributes.TARGET_CARD_2)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .ifPresent(ashCard -> ashCard.moveTo(Region.HAND));
                                    game.reconcile();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, subject) -> subject != null
                                        && game.views().anyMatch(v ->
                                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                        && subject.controllerId().equals(v.controllerId()))
                                        && game.views().anyMatch(v ->
                                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                        && subject.controllerId().equals(v.controllerId())
                                                        && v.optionalCard().map(c -> !c.isCrypt()).orElse(false))))
                        .argumentValidator(Attributes.TARGET_CARD, (av, valueStr) -> {
                            if (av == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            try {
                                UUID targetId = UUID.fromString(valueStr.trim());
                                return av.game().views()
                                        .filter(v -> targetId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.HAND)
                                        .filter(v -> av.controllerId().equals(v.controllerId()))
                                        .isPresent();
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })
                        .argumentValidator(Attributes.TARGET_CARD_2, (av, valueStr) -> {
                            if (av == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            try {
                                UUID targetId = UUID.fromString(valueStr.trim());
                                return av.game().views()
                                        .filter(v -> targetId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.ASH_HEAP)
                                        .filter(v -> av.controllerId().equals(v.controllerId()))
                                        .filter(v -> v.optionalCard().map(c -> !c.isCrypt()).orElse(false))
                                        .isPresent();
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })));

        add(cards, CardBuilder.create("201555")
                .name("Lenny Burkhead (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("obf pot pre ANI")
                .bleed(2));

        add(cards, CardBuilder.create("201526")
                .name("Leumeah (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Canberra")
                .disciplines("cel for pot PRE"));

        add(cards, CardBuilder.create("201762")
                .name("Lika, The Purger (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("dom pot")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201556")
                .name("Lloyd Brooks (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus pot DOM THA"));

        add(cards, CardBuilder.create("201763")
                .name("Loyiso, The Ruthless (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ani POT")
                .path("Caine"));

        add(cards, CardBuilder.create("200888")
                .name("Lupo Giovanni (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom pot pre NEC")
                .providedGameAction(VampireWave8CFactories.lupoUnlockGiovanniBlood()));

        add(cards, CardBuilder.create("200891")
                .name("Lydia, Grand Praetor (G6)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(9)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("dom pre AUS FOR POT TEM")
                .scarce()
                .gameAction(VampireAbilityFactories.burnBloodForStealth(
                        "200891", "Lydia, Grand Praetor", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201764")
                .name("Lyyli Y\u00f6syd\u00e4n (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("dom for obl POT")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("200897")
                .name("Madeleine Giovanni (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(9)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("CEL DOM NEC POT PRO")
                .trigger(VampireWave8DFactories.madeleineLeaveReadyBurnTrigger()));

        add(cards, CardBuilder.create("201557")
                .name("Madison (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("DOM FOR PRE"));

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
                                    || action.state() == ActionState.RESOLVING
                                    || action.state() == ActionState.RESOLVED) {
                                return false;
                            }
                            return hasMatchingHandCard(game, subject.id(),
                                    card -> "Political Action".equals(card.get(Card.TYPE)));
                        })
                        .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) ->
                                isMatchingHandCard(actionView, valueStr,
                                        card -> "Political Action".equals(card.get(Card.TYPE))))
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

        add(cards, CardBuilder.create("200901")
                .name("Malachai (G6)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pot pre VIS"));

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
                        .argumentValidator(Attributes.TARGET_CARD, (av, valueStr) -> {
                            if (av == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            String[] parts = valueStr.split(",");
                            if (parts.length != 7) {
                                return false;
                            }
                            java.util.Set<UUID> seen = new java.util.HashSet<>();
                            for (String part : parts) {
                                try {
                                    UUID cardId = UUID.fromString(part.trim());
                                    if (!seen.add(cardId)) {
                                        return false;
                                    }
                                    boolean valid = av.game().views()
                                            .filter(v -> cardId.equals(v.id()))
                                            .findFirst()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.ASH_HEAP)
                                            .filter(v -> av.controllerId().equals(v.controllerId()))
                                            .isPresent();
                                    if (!valid) {
                                        return false;
                                    }
                                } catch (IllegalArgumentException e) {
                                    return false;
                                }
                            }
                            return true;
                        })));

        add(cards, CardBuilder.create("201677")
                .name("Marialena (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani DOM PRO"));

        add(cards, CardBuilder.create("200928")
                .name("Marie-Pierre (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("for nec THN")
                .providedGameAction(VampireWave8DFactories.mariePierreFollowupCombat()));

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
                .costModifier(VampireWave8DFactories.martinoEquipmentDiscount()));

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

        add(cards, CardBuilder.create("201630")
                .name("Mason Ha (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel dom THA"));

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

        add(cards, CardBuilder.create("201631")
                .name("Mateo Garc\u00eda (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(2)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("pre"));

        add(cards, CardBuilder.create("200959")
                .name("Mateusz Kazimirski, Biker of Blood (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("qui CEL")
                .gameAction(VampireWave8DFactories.mateuszBecomeBlackHand()));

        add(cards, CardBuilder.create("200961")
                .name("Matthew (G6)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel AUS FOR OBE")
                .scarce()
                .providedGameAction(VampireWave8DFactories.matthewActivateMasterDiscount())
                .costModifier(VampireWave8DFactories.matthewMasterCostModifier()));

        add(cards, CardBuilder.create("201559")
                .name("Meaghan (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf"));

        add(cards, CardBuilder.create("201603")
                .name("Melech (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pro OBF"));

        add(cards, CardBuilder.create("201644")
                .name("Mickey Wheeler (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani cel for pro")
                .attributeEffect(VampireWave8EFactories.mickeyStrengthVsOlder()));

        add(cards, CardBuilder.create("200988")
                .name("Mikael Birkholm (G6)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for pot PRE TEM")
                .scarce()
                .providedGameAction(VampireWave8DFactories.mikaelSearchAimAbility()));

        add(cards, CardBuilder.create("201605")
                .name("Milton Fox (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pre pro"));

        add(cards, CardBuilder.create("201560")
                .name("Min-seo (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel"));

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

        add(cards, CardBuilder.create("201723")
                .name("Monica Giovanni (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS FOR OBL"));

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
                        .argumentValidator(Attributes.TARGET_CARD, (av, valueStr) -> {
                            if (av == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            try {
                                UUID targetId = UUID.fromString(valueStr.trim());
                                return av.game().views()
                                        .filter(v -> targetId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.ASH_HEAP)
                                        .filter(v -> av.controllerId().equals(v.controllerId()))
                                        .filter(v -> v.optionalCard().map(c -> !c.isCrypt()).orElse(false))
                                        .isPresent();
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })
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

        add(cards, CardBuilder.create("201028")
                .name("Myrna Goldman (G6)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ANI DOM MYT OBT")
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

        add(cards, CardBuilder.create("201765")
                .name("Nadezhda (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus obl")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("201031")
                .name("Nahum Enosh (G6)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(10)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pre AUS OBE OBF VAL")
                .scarce()
                .bleed(2));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201562")
                .name("Naomi Stewart (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom FOR PRE"));

        add(cards, CardBuilder.create("201563")
                .name("Nassir (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus THA"));

        add(cards, CardBuilder.create("201606")
                .name("Nathan Turner (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani PRO"));

        add(cards, CardBuilder.create("201632")
                .name("Nathaniel Bordruff (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani DOM OBF POT")
                .gameAction(VampireAbilityFactories.enterCombatAction(
                        "201632", "Nathaniel Bordruff: Enter Combat with Locked Vampire", 0, 0,
                        (actor, target) -> isVampire().test(actor.game(), target)
                                && isLocked().test(actor.game(), target))));

        add(cards, CardBuilder.create("201607")
                .name("Nayarana (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel THA"));

        add(cards, CardBuilder.create("201678")
                .name("Neserian (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("cel pro ANI DOM")
                .attributeEffect(intDeltaEffect(Attributes.BLEED_AMOUNT, -1, "Neserian",
                        host -> host.isInPlay() && !host.isContested()
                                && host.controller() instanceof PlayerView p
                                && countControlledLocations(p) == 0))
                .attributeEffect(intDeltaEffect(Attributes.VOTES, 1, "Neserian",
                        host -> host.isInPlay() && !host.isContested()
                                && host.controller() instanceof PlayerView p
                                && countControlledLocations(p) >= 1)));

        add(cards, CardBuilder.create("201564")
                .name("Nik Sikko (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre"));

        add(cards, CardBuilder.create("201705")
                .name("Nikolaus Vermeulen (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Brussels")
                .disciplines("for obf ANI POT")
                .providedGameAction(GameActionDefinitionBuilder.create("201705:burn_edge_influence")
                        .name("Nikolaus Vermeulen: Burn Edge for +1 Blood to Uncontrolled Nosferatu")
                        .use()
                        .assignable(CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.controllerId().equals(subject.id())
                                && subject.id().equals(game.view().activePlayerId())
                                && game.view().phase() == Phase.INFLUENCE
                                && game.view().hasEdge(subject.id())
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                        && subject.id().equals(v.controllerId())
                                        && CardRequirements.hasClan("Nosferatu").test(game, v)))
                        .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                                return false;
                            }
                            try {
                                UUID targetId = UUID.fromString(valueStr.trim());
                                UUID ctrlId = actionView.subject().map(View::id).orElse(null);
                                return actionView.game().views()
                                        .filter(v -> targetId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                && ctrlId != null
                                                && ctrlId.equals(v.controllerId())
                                                && CardRequirements.hasClan("Nosferatu").test(actionView.game(), v))
                                        .isPresent();
                            } catch (IllegalArgumentException e) {
                                return false;
                            }
                        })
                        .evaluate((game, actionView) -> {
                            UUID playerId = actionView.subject().map(View::id).orElse(null);
                            if (playerId == null || !game.view().hasEdge(playerId)) {
                                return;
                            }
                            actionView.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .ifPresent(target -> {
                                        game.view().clearEdge();
                                        StandardGameActions.gainBlood(target, 1);
                                    });
                        })));

        add(cards, CardBuilder.create("201061")
                .name("Nitidas (G6)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ani dom myt obt pre")
                .providedGameAction(VampireWave8DFactories.nitidasLockForHandSize()));

        add(cards, CardBuilder.create("201608")
                .name("Nonu Dis (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("for OBF PRE PRO")
                .bleed(2));

        add(cards, CardBuilder.create("201069")
                .name("Nuriel (G6)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("cel dom AUS FOR VAL")
                .providedGameAction(VampireWave8DFactories.nurielRoundOneAdditionalStrike()));

        add(cards, CardBuilder.create("201609")
                .name("Octane (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("CEL POT PRE"));

        add(cards, CardBuilder.create("201656")
                .name("Oluwafunmilayo (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Lagos")
                .disciplines("AUS CEL OBF THA"));

        add(cards, CardBuilder.create("201080")
                .name("Omer (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf CEL QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("201766")
                .name("Onkabetse, Arriviste (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for pot pre")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201565")
                .name("Oshri Dahan (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for pre"));

        add(cards, CardBuilder.create("201646")
                .name("Oskar Anasov (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot ANI OBF")
                .stealth(1));

        add(cards, CardBuilder.create("201767")
                .name("Osvaldo K\u00fchnemann (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for pot CEL PRE")
                .path("Cathari"));

        add(cards, CardBuilder.create("201726")
                .name("Parijat, the Dark Oracle (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS DOM FOR OBL"));

        add(cards, CardBuilder.create("201566")
                .name("Patrik S\u00f6derberg (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for tha AUS"));

        add(cards, CardBuilder.create("201727")
                .name("Peter St. John (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(2)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("obl"));

        add(cards, CardBuilder.create("201130")
                .name("Porphyry (G6)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("vis POT")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                .slave("Tremere")
                .attributeEffect(VampireWave8DFactories.porphyryLocationBleedEffect()));

        add(cards, CardBuilder.create("201682")
                .name("Prentis Derby (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani dom pro"));

        add(cards, CardBuilder.create("201768")
                .name("Przemys\u0142aw, War Beast (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel tha ANI PRO")
                .path("Caine"));

        add(cards, CardBuilder.create("201647")
                .name("Queen Anne (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(10)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("London")
                .disciplines("aus obf DOM FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201660")
                .name("Ragnar Nordstrom (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("cel pot ANI FOR PRO")
                .costModifier(ctx -> {
                    if (ctx == null || ctx.payingMinion() == null || ctx.card() == null
                            || !ctx.payingMinion().isInPlay() || ctx.payingMinion().isContested()
                            || !"201660".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))
                            || ctx.card().get(Disciplines.PROTEAN) == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    return ctx.baseBloodCost() + ctx.variableBloodCost() > 0
                            ? CostModifier.CostDelta.blood(-1)
                            : CostModifier.CostDelta.ZERO;
                }));

        add(cards, CardBuilder.create("201769")
                .name("Rasha Tarabzouni (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obl pre DOM POT")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201610")
                .name("Rayne (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(2)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pot"));

        add(cards, CardBuilder.create("201648")
                .name("Regina Blake (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS PRE")
                .providedGameAction(VampireWave8EFactories.reginaPayForLocation())
                .costModifier(VampireWave8EFactories.reginaLocationCostModifier()));

        add(cards, CardBuilder.create("201770")
                .name("Rexton \"Savage\" Abernathy (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Geneva")
                .disciplines("cel DOM POT PRE")
                .path("Power and the Inner Voice")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "rextonUnblockableSmall", "Allies and vampires with capacity 3 or less cannot block Rexton")));

        add(cards, CardBuilder.create("201649")
                .name("Richard de Worde (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("tha ANI OBF POT")
                .providedGameAction(VampireWave8EFactories.richardPostBleedDiscard()));

        add(cards, CardBuilder.create("201715")
                .name("Rinaldo Albizzi (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pre DOM OBL POT")
                .intercept(1));

        add(cards, CardBuilder.create("201732")
                .name("Roger de Camden (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(10)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Edinburgh")
                .disciplines("AUS FOR OBF OBL PRE")
                .costModifier(ctx -> ctx != null
                        && ctx.payingMinion() != null
                        && !ctx.payingMinion().isContested()
                        && "201732".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))
                        && ctx.card() != null
                        && ("Hecata".equals(ctx.card().get(Card.CLAN))
                                || ctx.card().get(Disciplines.OBLIVION) != null)
                        ? CostModifier.CostDelta.blood(-1)
                        : CostModifier.CostDelta.ZERO)
                .combatEffect(CombatEffectDefinition.builder("201732:maneuver_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.DETERMINE_RANGE)
                        .maneuverGrant(ManeuverGrant.builder("201732:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create("201732:grant_maneuver")
                        .name("Roger de Camden: Discard [obl] for 1 Maneuver")
                        .use()
                        .assignable(CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || subject == null || !provider.controllerId().equals(subject.id())) {
                                return false;
                            }
                            int round = game.view().optionalInteger(Attributes.ROUND, 0);
                            if (provider.optionalInteger(Attributes.ROGER_MANEUVER_ROUND, -1) == round) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null) {
                                return false;
                            }
                            boolean controlsCombatant = subject.id().equals(combat.actingMinion().controllerId())
                                    || subject.id().equals(combat.defendingMinion().controllerId());
                            return controlsCombatant && hasMatchingHandCard(game, subject.id(),
                                    card -> card.get(Disciplines.OBLIVION) != null);
                        })
                        .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) ->
                                isMatchingHandCard(actionView, valueStr,
                                        card -> card.get(Disciplines.OBLIVION) != null))
                        .evaluate((game, actionView) -> {
                            View provider = actionView.provider().orElse(null);
                            UUID playerId = actionView.subject().map(View::id).orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (provider == null || playerId == null || combat == null) {
                                return;
                            }
                            actionView.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
                            int round = game.view().optionalInteger(Attributes.ROUND, 0);
                            provider.set(Attributes.ROGER_MANEUVER_ROUND, round);
                            View combatant = playerId.equals(combat.actingMinion().controllerId())
                                    ? combat.actingMinion()
                                    : combat.defendingMinion();
                            CombatEffectView.builder(game)
                                    .combatId(combat.id())
                                    .definitionId("201732:maneuver_effect")
                                    .duration(CombatEffectDuration.ROUND)
                                    .usesRemaining(1)
                                    .index(combat.nextEffectSequence())
                                    .subjectId(combatant.id())
                                    .sourceCardId(provider.id())
                                    .cardId("201732")
                                    .build();
                            combat.reconcile();
                            game.reconcile();
                        })));

        add(cards, CardBuilder.create("201567")
                .name("Rosalina Cortez (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("THA"));

        add(cards, CardBuilder.create("201650")
                .name("Rose Abawi (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf pre")
                .attributeEffect(VampireWave8EFactories.roseMithrasBleedEffect()));

        add(cards, CardBuilder.create("201651")
                .name("Rowena (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani pot FOR PRO")
                .combatEffect(VampireWave8EFactories.rowenaCombatEffect()));

        add(cards, CardBuilder.create("201611")
                .name("Ruslan Fedorenko (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(2)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pro"));

        add(cards, CardBuilder.create("201568")
                .name("Ryan (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obf pot"));

        add(cards, CardBuilder.create("201786")
                .name("Saankal\u00e1xt (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus ANI DOM PRO")
                .gameAction(VampireWave8EFactories.saankalaxtStealEquipment()));

        add(cards, CardBuilder.create("201658")
                .name("Saku Pihlajam\u00e4ki (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Helsinki")
                .disciplines("for pro CEL POT PRE")
                .combatEffect(CombatEffectDefinition.builder("201658:combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("201658:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())));

        add(cards, CardBuilder.create("201771")
                .name("Sakura, The Merciless (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus pot DOM OBL THA")
                .path("Death and the Soul")
                .providedGameAction(GameActionDefinitionBuilder.create("201771:unlock")
                        .name("Sakura: Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || !provider.optionalBoolean(Attributes.LOCKED, false)
                                    || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || subject == null
                                    || !subject.id().equals(provider.controllerId())
                                    || !subject.id().equals(game.view().activePlayerId())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                                    || !provider.id().equals(action.actingMinionId())) {
                                return false;
                            }
                            if (action.state() != ActionState.POST_ACTION
                                    && game.view().currentWindow() != GameWindow.POST_ACTION) {
                                return false;
                            }
                            return action.optionalCardId()
                                    .map(id -> game.cards().byId(id))
                                    .map(c -> "Death and the Soul".equalsIgnoreCase(c.get(Card.PATH))
                                            || Set.of("102314", "102322", "102324", "102326", "102327", "102335")
                                                    .contains(c.id()))
                                    .orElse(false);
                        })
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(sakura -> {
                            StandardGameActions.payBlood(sakura, 1);
                            sakura.set(Attributes.LOCKED, false);
                            game.reconcile();
                        }))));

        add(cards, CardBuilder.create("201227")
                .name("Salvatore Giovanni (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom NEC POT"));

        add(cards, CardBuilder.create("201233")
                .name("Sanjay Chakrabarti (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani CHI"));

        add(cards, CardBuilder.create("201253")
                .name("Scout Youngwood (G6)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("for qui MEL OBF PRE")
                .providedGameAction(VampireWave8DFactories.scoutUnlockLockPreyMinion())
                .costModifier(VampireWave8DFactories.scoutReactionCostSurcharge()));

        add(cards, CardBuilder.create("201266")
                .name("Serenna the White (G6)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani dem AUS FOR OBE")
                .scarce()
                .providedGameAction(VampireWave8DFactories.serennaReduceBleed()));

        add(cards, CardBuilder.create("201662")
                .name("Sergio Bueno (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Santo Domingo")
                .disciplines("aus pot OBF PRE PRO"));

        add(cards, CardBuilder.create("201772")
                .name("Serhat Gunde, Combat Junkie (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for tha ANI OBF POT")
                .path("Caine")
                .combatEffect(CombatEffectDefinition.builder("201772:combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("201772:press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())));

        add(cards, CardBuilder.create("201272")
                .name("Shahara al-Rashwa (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre OBF SER"));

        add(cards, CardBuilder.create("201274")
                .name("Shalmath (G6)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(10)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("POT PRE TEM")
                .scarce()
                .gameAction(VampireWave8DFactories.shalmathUnlockOncePerTurn()));

        add(cards, CardBuilder.create("201612")
                .name("Siarhei Levchenko (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pot CEL PRE"));

        add(cards, CardBuilder.create("201287")
                .name("Silas (G6)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus dom val FOR")
                .providedGameAction(VampireWave8DFactories.silasExtraDiscardAction()));

        add(cards, CardBuilder.create("201652")
                .name("Sri Sansa (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus tha DOM")
                .providedGameAction(VampireWave8EFactories.sriSansaUnlockTransfer()));

        add(cards, CardBuilder.create("201569")
                .name("Sully (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom obf"));

        add(cards, CardBuilder.create("201773")
                .name("Surapong (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(2)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ani")
                .path("Caine"));

        add(cards, CardBuilder.create("201688")
                .name("Susie Kano (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(3)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani dom"));

        add(cards, CardBuilder.create("201774")
                .name("Suwira (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(2)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("pre")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201570")
                .name("Sybren van Oosten (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Rotterdam")
                .disciplines("dom tha FOR PRE"));

        add(cards, CardBuilder.create("201330")
                .name("Sylvie Helgon (G6)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus vic ANI PRE PRO SPI")
                .sterile());

        add(cards, CardBuilder.create("201571")
                .name("Tamoszius (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus CEL PRE"));

        add(cards, CardBuilder.create("201654")
                .name("Tegyrius, Vizier (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(10)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.VOTES_2)
                .disciplines("AUS CEL FOR PRE THA")
                .strength(2));

        add(cards, CardBuilder.create("201545")
                .name("The Dowager (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus pot ANI OBF"));

        add(cards, CardBuilder.create("201641")
                .name("The Guardian (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani cel pot")
                .providedGameAction(VampireWave8EFactories.guardianRetaliateCombat()));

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

        add(cards, CardBuilder.create("201411")
                .name("The unnamed (G6)")
                .type("Vampire")
                .clan("Baali")
                .capacity(10)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("CEL DAI OBF PRE PRO")
                .infernal());

        add(cards, CardBuilder.create("201613")
                .name("Theo Bell (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus dom CEL POT PRE")
                .strength(2));

        add(cards, CardBuilder.create("201728")
                .name("Tommaso Sforza (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom for AUS OBL THA")
                .providedGameAction(GameActionDefinitionBuilder.create("201728:end_combat")
                        .name("Tommaso Sforza: Burn 1 Blood to End Wraith/Zombie Combat")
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
                            if (provider.optionalInteger(Attributes.TOMMASO_END_COMBAT_ROUND, -1) == round) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.BEFORE_RANGE) {
                                return false;
                            }
                            return isControlledWraithOrZombie(game, combat.actingMinion(), subject.id())
                                    || isControlledWraithOrZombie(game, combat.defendingMinion(), subject.id());
                        })
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(tommaso ->
                                game.view().currentCombat().ifPresent(combat -> {
                                    StandardGameActions.payBlood(tommaso, 1);
                                    tommaso.set(Attributes.TOMMASO_END_COMBAT_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                    combat.enterEndOfCombat();
                                    game.reconcile();
                                })))));

        add(cards, CardBuilder.create("201572")
                .name("Trevon Parker (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS DOM THA"));

        add(cards, CardBuilder.create("201653")
                .name("Valerius (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(9)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel pot DOM FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201614")
                .name("Valeriya Zinovieva (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Moscow")
                .disciplines("cel pre pro POT")
                .strength(2));

        add(cards, CardBuilder.create("201433")
                .name("Veejay Vinod (G6)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(3)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS")
                .scarce()
                .gameAction(VampireAbilityFactories.burnBloodForStealth(
                        "201433", "Veejay Vinod", 2, 1, UsageLimit.ONCE_PER_ACTION)));
    }

    private static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201777")
                .name("Verrix, Naughty Boy (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel obf pro AUS PRE")
                .path("Cathari")
                .attributeEffect(intDeltaEffect(Attributes.STEALTH, 1, "Verrix, Naughty Boy",
                        host -> host.isInPlay() && !host.isContested()
                                && host.game() != null
                                && host.game().view().currentAction()
                                        .filter(a -> host.id().equals(a.actingMinionId())
                                                && a.actionKind() == ActionKind.BLEED)
                                        .isPresent())));

        add(cards, CardBuilder.create("201437")
                .name("Vestgeir (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(10)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("ANI CHI FOR PRE THA")
                .bleed(2));

        add(cards, CardBuilder.create("201453")
                .name("Viri (G6)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("san vic")
                .sterile());

        add(cards, CardBuilder.create("201615")
                .name("Vivian VI (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Johannesburg")
                .disciplines("obf tha PRE PRO"));

        add(cards, CardBuilder.create("201776")
                .name("V\u011bnceslava, The Implacable (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Ostrava")
                .disciplines("cel DOM FOR POT PRE")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201594")
                .name("Warmaksan (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Algiers")
                .disciplines("cel obf THA"));

        add(cards, CardBuilder.create("201573")
                .name("Wauneka (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani aus obf POT"));

        add(cards, CardBuilder.create("201690")
                .name("Whisper (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pro ANI DOM"));

        add(cards, CardBuilder.create("201471")
                .name("Winterlich (G6)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus dom for MYT OBT")
                .costModifier(VampireWave8DFactories.winterlichChangelingDiscount()));

        add(cards, CardBuilder.create("201472")
                .name("Wise Frog (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel qui OBF")
                .bloodCursed()
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "wiseFrogFirstStrikeYounger", "Strikes with first strike in combat with a younger vampire")));

        add(cards, CardBuilder.create("201480")
                .name("Xeper, Sultan of Lepers (G6)")
                .type("Vampire")
                .clan("Baali")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani dai pro OBF PRE")
                .infernal());

        add(cards, CardBuilder.create("201778")
                .name("Ximena (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("obf pre")
                .path("Cathari"));

        add(cards, CardBuilder.create("201716")
                .name("Yewon Ong (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Singapore")
                .disciplines("for DOM OBL POT")
                .providedGameAction(pollingDiscardForVote(
                        "201716:vote",
                        "Yewon Ong: Discard [obl] for +1 Vote",
                        card -> card.get(Disciplines.OBLIVION) != null)));

        add(cards, CardBuilder.create("201779")
                .name("Yurena, The Boor (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(2)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("tha")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("201780")
                .name("Zbigniew, Hunter of Mekhet (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus dom tha OBL")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("201508")
                .name("Zizi (G6)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("san vic")
                .sterile());

        add(cards, CardBuilder.create("200021")
                .name("\u00c1gi (G6)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("FOR SAN VIC")
                .sterile());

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

        add(cards, CardBuilder.create("201775")
                .name("\u00dcress\u00e9g (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Budapest")
                .disciplines("dom for CEL POT PRE")
                .path("Power and the Inner Voice")
                .attributeEffect(intDeltaEffect(Attributes.VOTES, 1, "\u00dcress\u00e9g",
                        host -> host.isInPlay() && !host.isContested()
                                && host.controller() instanceof PlayerView p
                                && p.prey() != null && p.prey().pool() <= 10))
                .attributeEffect(intDeltaEffect(Attributes.BLEED_AMOUNT, 1, "\u00dcress\u00e9g",
                        host -> host.isInPlay() && !host.isContested()
                                && host.controller() instanceof PlayerView p
                                && p.prey() != null && p.prey().pool() <= 10)));

        add(cards, CardBuilder.create("201787")
                .name("Addison Payne (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("obf pot DOM FOR PRE"));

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
                        .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) ->
                                isMatchingHandCard(actionView, valueStr,
                                        c -> c.get(Disciplines.THAUMATURGY) != null))
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(aisling -> {
                            actionView.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
                            aisling.set(Attributes.LOCKED, false);
                            aisling.set(Attributes.AISLING_UNLOCK_ROUND,
                                    game.view().optionalInteger(Attributes.ROUND, 0));
                        }))));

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
                        .argumentValidator(Attributes.TARGET_MINION, (av, value) -> {
                            UUID targetId = Conversions.toId(value);
                            if (targetId == null || av == null) {
                                return false;
                            }
                            View target = av.game().getView(targetId);
                            return target != null
                                    && !target.id().equals(av.subjectId().orElse(null))
                                    && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && isVampire().test(av.game(), target)
                                    && !hasSect(Sect.SABBAT).test(av.game(), target);
                        })
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && game.views().anyMatch(v ->
                                        !v.id().equals(subject.id())
                                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && isVampire().test(game, v)
                                                && !hasSect(Sect.SABBAT).test(game, v))))));

        add(cards, CardBuilder.create("201793")
                .name("Carter Vanderweyden (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pro AUS DOM OBF"));

        add(cards, CardBuilder.create("201795")
                .name("Durok (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus dom ANI CEL PRO"));

        add(cards, CardBuilder.create("201797")
                .name("Elie Sansaricq (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("dom tha OBF PRE PRO"));

        add(cards, CardBuilder.create("201801")
                .name("Julia Sowinski (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("obl pot DOM"));

        add(cards, CardBuilder.create("201802")
                .name("Kaiser (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("for pro ANI OBF POT")
                .providedGameAction(GameActionDefinitionBuilder.create("201802:reduce_bleed")
                        .name("Kaiser: Discard Discipline Card to Reduce Bleed by 1")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || action.actionKind() != ActionKind.BLEED
                                    || !Optional.of(subject.id()).equals(action.targetPlayerId())
                                    || action.bleedAmount() <= 0
                                    || action.outcome().isPresent()
                                    || action.state() == ActionState.IN_COMBAT
                                    || action.state() == ActionState.POST_BLOCK
                                    || action.state() == ActionState.POST_ACTION
                                    || action.state() == ActionState.REFERENDUM) {
                                return false;
                            }
                            if (action.id().toString().equals(
                                    provider.optionalString(Attributes.KAISER_REDUCE_ACTION_ID).orElse(null))) {
                                return false;
                            }
                            return hasMatchingHandCard(game, subject.id(),
                                    c -> Disciplines.ALL.stream().anyMatch(d -> c.get(d) != null));
                        })
                        .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) ->
                                isMatchingHandCard(actionView, valueStr,
                                        c -> Disciplines.ALL.stream().anyMatch(d -> c.get(d) != null)))
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(kaiser ->
                                game.view().currentAction().ifPresent(action -> {
                                    actionView.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
                                    action.set(Attributes.BLEED_AMOUNT,
                                            action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - 1);
                                    kaiser.set(Attributes.KAISER_REDUCE_ACTION_ID, action.id().toString());
                                })))));

        add(cards, CardBuilder.create("201803")
                .name("Kali (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani obf PRE")
                .providedGameAction(GameActionDefinitionBuilder.create("201803:reduce_cost")
                        .name("Kali: Discard Random Card to Reduce Location/Equipment Pool Cost by 1")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            int round = game.view().optionalInteger(Attributes.ROUND, 0);
                            if (provider.optionalInteger(Attributes.KALI_DISCOUNT_ROUND, -1) == round) {
                                return false;
                            }
                            Optional<GameActionView> payOpt = CardCostCalculator.findActivePayCostView(game)
                                    .filter(pay -> subject.id()
                                            .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                                    .filter(pay -> pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0);
                            if (payOpt.isEmpty()) {
                                return false;
                            }
                            UUID sourceCardId = payOpt.get().optionalId(Attributes.COST_SOURCE_CARD).orElse(null);
                            if (sourceCardId == null) {
                                return false;
                            }
                            boolean isLocationOrEquipment = game.views()
                                    .filter(v -> sourceCardId.equals(v.id()))
                                    .findFirst()
                                    .flatMap(View::optionalCard)
                                    .map(c -> c.isLocation() || "Equipment".equals(c.get(Card.TYPE)))
                                    .orElse(false);
                            if (!isLocationOrEquipment) {
                                return false;
                            }
                            return game.view().player(subject.id()).hand().stream()
                                    .anyMatch(c -> !sourceCardId.equals(c.id()));
                        })
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(kali -> {
                            UUID playerId = actionView.subject().map(View::id).orElse(null);
                            if (playerId == null) {
                                return;
                            }
                            UUID sourceCardId = CardCostCalculator.findActivePayCostView(game)
                                    .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                                    .orElse(null);
                            List<CardView> candidates = game.view().player(playerId).hand().stream()
                                    .filter(c -> !c.id().equals(sourceCardId))
                                    .toList();
                            if (candidates.isEmpty()) {
                                return;
                            }
                            CardView chosen = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
                            chosen.moveTo(Region.ASH_HEAP);
                            kali.set(Attributes.KALI_DISCOUNT_ROUND,
                                    game.view().optionalInteger(Attributes.ROUND, 0));
                            CardCostCalculator.reduceRemainingCost(game, 0, 1);
                        }))));

        add(cards, CardBuilder.create("201806")
                .name("Lu\u00edza (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("obl AUS"));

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

        add(cards, CardBuilder.create("201809")
                .name("Mel, a Guerreira Vibrante (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Campina Grande")
                .disciplines("CEL DOM POT PRE"));

        add(cards, CardBuilder.create("201814")
                .name("Rey, o Mentor (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Juiz de Fora")
                .disciplines("CEL POT")
                .strength(2));

        add(cards, CardBuilder.create("201817")
                .name("Tereza Rossi (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Curitiba")
                .path("Power and the Inner Voice")
                .disciplines("for DOM POT PRE")
                .path("Power and the Inner Voice")
                .strength(2));

        add(cards, CardBuilder.create("201818")
                .name("Tharmas (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani dom OBL POT")
                .combatEffect(CombatEffectDefinition.builder("201818:combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("201818:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .bloodCost(1)
                                .build())));

        add(cards, CardBuilder.create("201819")
                .name("Thomas Arturo (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel AUS PRE")
                .gameAction(GameActionDefinitionBuilder.create("201819:lock_titled")
                        .name("Thomas Arturo: Lock a Titled Vampire (+1 Stealth, 1 Blood)")
                        .action(ActionDefinition.builder("201819:lock_titled")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    if (actor == null) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(actor, 1);
                                    action.targetMinion().ifPresent(target -> target.set(Attributes.LOCKED, true));
                                })
                                .build())
                        .argumentValidator(Attributes.TARGET_MINION, (av, value) -> {
                            UUID targetId = Conversions.toId(value);
                            if (targetId == null || av == null) {
                                return false;
                            }
                            View target = av.game().getView(targetId);
                            UUID ctrlId = av.controllerId();
                            return target != null
                                    && !target.isContested()
                                    && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !target.optionalBoolean(Attributes.LOCKED, false)
                                    && isVampire().test(av.game(), target)
                                    && isTitled().test(av.game(), target)
                                    && ctrlId != null
                                    && !ctrlId.equals(target.controllerId());
                        })
                        .assignable(isVampire())
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, subject) -> subject != null && game.views().anyMatch(v ->
                                        !v.isContested()
                                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.optionalBoolean(Attributes.LOCKED, false)
                                                && isVampire().test(game, v)
                                                && isTitled().test(game, v)
                                                && !subject.controllerId().equals(v.controllerId()))))));

        add(cards, CardBuilder.create("201823")
                .name("Vritra (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus ANI DOM PRO")
                .strength(2)
                .gameAction(GameActionDefinitionBuilder.create("201823:steal_location")
                        .name("Vritra: Steal a Location (1 Blood)")
                        .action(ActionDefinition.builder("201823:steal_location")
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    if (actor == null) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(actor, 1);
                                    action.targetCard().ifPresent(loc ->
                                            loc.set(Attributes.CONTROLLER, actor.controllerId()));
                                })
                                .build())
                        .argumentValidator(Attributes.TARGET_CARD, (av, value) -> {
                            UUID targetId = Conversions.toId(value);
                            if (targetId == null || av == null) {
                                return false;
                            }
                            View target = av.game().getView(targetId);
                            UUID actorCtrlId = av.controllerId();
                            if (target == null || actorCtrlId == null
                                    || !isLocationPermanent().test(av.game(), target)) {
                                return false;
                            }
                            UUID targetCtrlId = target.controllerId();
                            if (actorCtrlId.equals(targetCtrlId)) {
                                return false;
                            }
                            long actorLocs = av.game().views()
                                    .filter(v -> actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && isLocationPermanent().test(av.game(), v))
                                    .count();
                            long targetLocs = av.game().views()
                                    .filter(v -> targetCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && isLocationPermanent().test(av.game(), v))
                                    .count();
                            return targetLocs > actorLocs;
                        })
                        .assignable(isVampire())
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, subject) -> {
                                    if (subject == null) {
                                        return false;
                                    }
                                    UUID ctrlId = subject.controllerId();
                                    long ownLocs = game.views()
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && isLocationPermanent().test(game, v))
                                            .count();
                                    return game.views()
                                            .filter(v -> isLocationPermanent().test(game, v)
                                                    && !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .map(View::controllerId)
                                            .distinct()
                                            .anyMatch(oppId -> game.views()
                                                    .filter(v -> oppId.equals(
                                                            v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                            && isLocationPermanent().test(game, v))
                                                    .count() > ownLocs);
                                }))));
    }

    static GameActionDefinitionBuilder pollingDiscardForVote(
            String actionId,
            String name,
            Predicate<Card> cardFilter) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .use()
                .assignable(CardRequirements.isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || provider.isContested()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject == null || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum()
                            .filter(r -> r.state() == ReferendumState.POLLING)
                            .orElse(null);
                    if (ref == null || ref.hasUsedPollingAbility(provider.id(), actionId)) {
                        return false;
                    }
                    return game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && subject.id().equals(v.controllerId())
                            && v.optionalCard().map(cardFilter::test).orElse(false));
                })
                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                    if (actionView == null || valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    try {
                        UUID targetId = UUID.fromString(valueStr.trim());
                        UUID ctrlId = actionView.subject().map(View::id).orElse(null);
                        return actionView.game().views()
                                .filter(v -> targetId.equals(v.id()))
                                .findFirst()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                        && ctrlId != null
                                        && ctrlId.equals(v.controllerId())
                                        && v.optionalCard().map(cardFilter::test).orElse(false))
                                .isPresent();
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                })
                .evaluate((game, actionView) -> {
                    View provider = actionView.provider().orElse(null);
                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                    if (provider == null || playerId == null) {
                        return;
                    }
                    View discarded = actionView.optionalId(Attributes.TARGET_CARD)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .orElse(null);
                    int bonus = 1;
                    if (discarded != null) {
                        boolean isPoliticalCard = discarded.optionalCard()
                                .map(c -> "Political Action".equals(c.get(Card.TYPE)))
                                .orElse(false);
                        if (isPoliticalCard && StandardGameActions.hasInPlayVampire(game, playerId, "201616")) {
                            bonus = 2;
                        }
                        discarded.moveTo(Region.ASH_HEAP);
                    }
                    int totalBonus = bonus;
                    game.view().currentReferendum().ifPresent(ref -> {
                        ref.addPlayerBonusVotes(playerId, totalBonus);
                        ref.markPollingAbilityUsed(provider.id(), actionId);
                    });
                    game.reconcile();
                });
    }

    static AttributeEffect intDeltaEffect(
            String attr,
            int delta,
            String reason,
            Predicate<View> condition) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attr;
            }

            @Override
            public boolean test(View host) {
                return host != null && condition.test(host);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current.alter(Integer.toString(parseIntOrZero(current.value()) + delta), reason);
            }
        };
    }

    private static CostModifier allyOrRetainerDiscount(String vampireCardId, Predicate<Card> cardFilter) {
        return ctx -> {
            if (ctx == null || ctx.payingMinion() == null || ctx.card() == null
                    || !ctx.payingMinion().isInPlay() || ctx.payingMinion().isContested()
                    || !vampireCardId.equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            String type = ctx.card().get(Card.TYPE);
            if ((!"Ally".equals(type) && !"Retainer".equals(type)) || !cardFilter.test(ctx.card())) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    private static long readyMinionCount(PlayerView player) {
        if (player == null || player.game() == null) {
            return 0;
        }
        return player.game().views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && player.id().equals(v.controllerId()))
                .count();
    }

    private static long countControlledLocations(PlayerView player) {
        if (player == null || player.game() == null) {
            return 0;
        }
        return player.game().views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && player.id().equals(v.controllerId())
                        && v.optionalCard().map(Card::isLocation).orElse(false))
                .count();
    }

    private static int countUniqueAttachedEquipment(View host) {
        if (host == null) {
            return 0;
        }
        return (int) host.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalCard()
                        .map(c -> "Equipment".equals(c.get(Card.TYPE)) && c.isUnique())
                        .orElse(false))
                .count();
    }

    static boolean isHecataOrOblivionAlly(Card card) {
        return card != null
                && card.isAlly()
                && ("Hecata".equals(card.get(Card.CLAN)) || card.get(Disciplines.OBLIVION) != null);
    }

    static int parseStartingLife(Card card) {
        return card == null ? 0 : parseIntOrZero(card.get(Card.LIFE));
    }

    static boolean hasMatchingHandCard(net.vekn.vtes.Game game, UUID controllerId, Predicate<Card> filter) {
        return game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                && controllerId.equals(v.controllerId())
                && v.optionalCard().map(filter::test).orElse(false));
    }

    static boolean isMatchingHandCard(net.vekn.vtes.views.GameActionView actionView, String valueStr,
            Predicate<Card> filter) {
        if (actionView == null || valueStr == null || valueStr.isBlank()) {
            return false;
        }
        try {
            UUID targetId = UUID.fromString(valueStr.trim());
            UUID ctrlId = actionView.subject().map(View::id).orElse(null);
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .findFirst()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && ctrlId != null
                            && ctrlId.equals(v.controllerId())
                            && v.optionalCard().map(filter::test).orElse(false))
                    .isPresent();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static int parseIntOrZero(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static boolean isControlledWraithOrZombie(
            net.vekn.vtes.Game game, View minion, UUID controllerId) {
        if (game == null || minion == null || controllerId == null
                || !controllerId.equals(minion.controllerId())
                || !isAlly().test(game, minion)) {
            return false;
        }
        return minion.optionalCard()
                .map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    return "Wraith".equalsIgnoreCase(sub) || "Zombie".equalsIgnoreCase(sub);
                })
                .orElse(false);
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
