package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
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
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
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
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.hasMatchingHandCard;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.matchingHandCardArgument;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.rosaMartinezUnlockRegentBloodTrigger;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsR, 87 cards).
 */
public final class CryptCardsR {

    private CryptCardsR() {
    }

    /**
     * Registers part 1 of CryptCardsR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201147")
                        .name("Rabbat, The Sewer Goddess (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot ANI FOR OBF")
                        .redList());

        add(cards, CardBuilder.create("201148")
                        .name("Rachel Brandywine (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cleveland")
                        .disciplines("ani AUS DEM OBF PRO")
                        .bleed(2)
                        .trigger(rachelDiscardPhaseTrackTrigger())
                        .providedGameAction(rachelShuffleDiscarded()));

        add(cards, CardBuilder.create("201149")
                        .name("Radeyah (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre CEL")
                        .providedGameAction(CryptCardHelpers.enterCombatAction(
                                "201149", "Radeyah: Enter Combat with a Ministry", 0, 0,
                                (actor, cand) -> !actor.controllerId().equals(cand.controllerId())
                                        && isVampire().test(actor.game(), cand)
                                        && hasClan("Ministry").test(actor.game(), cand))));

        add(cards, CardBuilder.create("201150")
                        .name("Radu Bistri (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("ani pre vic AUS DOM"));

        add(cards, CardBuilder.create("201151")
                        .name("Rafael de Corazon (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("AUS CEL DOM OBF PRE")
                        .bleed(3));

        add(cards, CardBuilder.create("201152")
                        .name("Rafaele Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel obf NEC")
                        .bleed(2)
                        .providedGameAction(rafaeleBleedPredator()));

        add(cards, CardBuilder.create("201153")
                        .name("Raful al-Zarqa (G2)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec obf AUS")
                        .scarce()
                        .providedGameAction(CryptCardHelpers.burnBloodForStealth(
                                "201153", "Raful al-Zarqa", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201660")
                        .name("Ragnar Nordstrom (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("cel pot ANI FOR PRO")
                        .combatModifier(ragnarStrengthVsAllyOrYounger())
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

        add(cards, CardBuilder.create("201154")
                        .name("Rain (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel chi dem pot pre AUS"));

        add(cards, CardBuilder.create("201155")
                        .name("Rake (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Atlanta")
                        .disciplines("aus cel pot PRE")
                        .attributeEffect(strengthBonusVsClan(
                                "Ventrue", 1, "+1 strength vs Ventrue (Rake)")));

        add(cards, CardBuilder.create("201156")
                        .name("Ramiel DuPre (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom PRE"));

        add(cards, CardBuilder.create("201157")
                        .name("Ramiro (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt vic"));

        add(cards, CardBuilder.create("201158")
                        .name("Ramona (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro")
                        .providedGameAction(GameActionDefinitionBuilder.create("201158:move_blood")
                                .name("Ramona: Move 1 Blood from a Controlled Ready Gangrel")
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
                                        && !provider.isUsedThisTurn("201158:move_blood")
                                        && game.views().anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && !v.id().equals(provider.id())
                                                && isReady().test(game, v)
                                                && hasClan("Gangrel").test(game, v)
                                                && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && v.optionalInteger(Attributes.BLOOD, 0) > 0))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.provider()
                                                .map(provider -> av.game().views()
                                                        .filter(v -> v.isInPlay()
                                                                && !v.isContested()
                                                                && !v.id().equals(provider.id())
                                                                && isReady().test(av.game(), v)
                                                                && hasClan("Gangrel").test(av.game(), v)
                                                                && av.controllerId().equals(
                                                                        v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                                && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                                                        .map(View::id)
                                                        .toList())
                                                .orElse(List.of()))
                                        .build())
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(ramona -> {
                                    UUID donorId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (donorId == null || !game.hasView(donorId)) {
                                        return;
                                    }
                                    View donor = game.getView(donorId);
                                    int donorBlood = donor.optionalInteger(Attributes.BLOOD, 0);
                                    if (donorBlood <= 0) {
                                        return;
                                    }
                                    donor.set(Attributes.BLOOD, donorBlood - 1);
                                    StandardGameActions.gainBloodCapped(ramona, 1);
                                    ramona.markUsedThisTurn("201158:move_blood");
                                }))));

        add(cards, CardBuilder.create("201159")
                        .name("Ramona (G2 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro")
                        .advanced()
                        .providedGameAction(ramonaAdvUnlockMoveBlood())
                        .providedGameAction(ramonaAdvMergedMasterBloodToPool()));

        add(cards, CardBuilder.create("201160")
                        .name("Randall (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("ANI AUS FOR PRO"));

        add(cards, CardBuilder.create("201161")
                        .name("Randel, The Coward (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for obt"));

        add(cards, CardBuilder.create("201162")
                        .name("Ranjan Rishi, Camarilla Scholar (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for DOM PRE")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Brujah", 1)));

        add(cards, CardBuilder.create("201163")
                        .name("Ransam, The Old Man (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom CEL PRE"));

        add(cards, CardBuilder.create("201164")
                        .name("Raphael Catarari (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot tha OBF PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201165")
                        .name("Raphaela Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot pre DOM NEC"));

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

        add(cards, CardBuilder.create("201166")
                        .name("Rashid Stockton (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf vic")
                        .blackHand());

        add(cards, CardBuilder.create("201167")
                        .name("Rashiel (G4)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for val"));

        add(cards, CardBuilder.create("201168")
                        .name("Rathmere (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pro FOR")
                        .attributeEffect(rathmereStrengthEffect()));

        add(cards, CardBuilder.create("201610")
                        .name("Rayne (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("201169")
                        .name("Raziya Samater (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot"));

        add(cards, CardBuilder.create("201170")
                        .name("Rebekah (G3)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Athens")
                        .disciplines("AUS CEL DOM OBF QUI")
                        .bloodCursed()
                        .providedGameAction(rebekahPollingDiscardAusForVotes()));

        add(cards, CardBuilder.create("201171")
                        .name("Rebekka, Chantry Elder of Munich (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot AUS PRE THA")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Malkavian", 1))
                        .actionModifier(CryptCardHelpers.flatStealth(1)));

        add(cards, CardBuilder.create("201172")
                        .name("Redbone McCray (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pro AUS PRE"));

        add(cards, CardBuilder.create("201173")
                        .name("Reg Driscoll (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for pre OBF THN")
                        .bleed(2)
                        .trigger(regDriscollEquipMoveTrigger())
                        .providedGameAction(regDriscollMoveEquipment()));

        add(cards, CardBuilder.create("201174")
                        .name("Regilio, The Seeker of Akhenaten (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf"));

        add(cards, CardBuilder.create("201648")
                        .name("Regina Blake (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS PRE")
                        .providedGameAction(reginaPayForLocation())
                        .costModifier(reginaLocationCostModifier()));

        add(cards, CardBuilder.create("201175")
                        .name("Regina Giovanni, The Right Hand of Augustus (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus for DOM NEC POT")
                        .costModifier(reginaGiovanniAllyRetainerDiscount()));

        add(cards, CardBuilder.create("201176")
                        .name("Reginald Moore (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("PRE"));

        add(cards, CardBuilder.create("201177")
                        .name("Reiner Stoschka (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf AUS DEM THA")
                        .masterDisciplineCardsAreTrifles());
    }

    /**
     * Registers part 2 of CryptCardsR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201178")
                        .name("Remilliard, Devout Crusader (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pre AUS"));

        add(cards, CardBuilder.create("201179")
                        .name("Renenet (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ser OBF PRE"));

        add(cards, CardBuilder.create("201180")
                        .name("Reverend Adams (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus PRE"));

        add(cards, CardBuilder.create("201181")
                        .name("Reverend Adams (G4 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus PRE")
                        .advanced());

        add(cards, CardBuilder.create("201182")
                        .name("Reverend Blackwood (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obf DOM THA")
                        .combatModifier(bloodSorceryStrikeDamageBonus(1)));

        add(cards, CardBuilder.create("201183")
                        .name("Reverend Djoser Jones (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre ser"));

        add(cards, CardBuilder.create("201184")
                        .name("Rex, The Necronomist (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pro vic")
                        .costModifier(rexCombatSurcharge()));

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
                        .actionModifier(cannotBeBlockedByAlliesOrCapacityAtMost(3))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "rextonUnblockableSmall", "Allies and vampires with capacity 3 or less cannot block Rexton")));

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

        add(cards, CardBuilder.create("201185")
                        .name("Reza Fatir, The Dark Angel (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pro CEL QUI")
                        .blackHand());

        add(cards, CardBuilder.create("201649")
                        .name("Richard de Worde (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha ANI OBF POT")
                        .trigger(CryptCardHelpers.recordBleedTargetPlayerTrigger(
                                "201649", "Richard de Worde", Attributes.RICHARD_BLEED_TARGET_PLAYER))
                        .providedGameAction(richardPostBleedDiscard()));

        add(cards, CardBuilder.create("201186")
                        .name("Richard Tauber, Ayelea's Puppet (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("tha AUS")
                        .actionModifier(CryptCardHelpers.interceptVsClan(
                                -1, false, false, "Lasombra", "Tzimisce")));

        add(cards, CardBuilder.create("201187")
                        .name("Richter, The Templar of Du Mont (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for pre CEL POT")
                        .strength(2));

        add(cards, CardBuilder.create("201188")
                        .name("Ricki Van Demsi (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro"));

        add(cards, CardBuilder.create("201189")
                        .name("Rico Loco (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("FOR")
                        .blackHand());

        add(cards, CardBuilder.create("201190")
                        .name("Rigby, Crusade Vanguard (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot CEL PRE")
                        .trigger(rigbyFailedBlockTrigger()));

        add(cards, CardBuilder.create("201191")
                        .name("Righteous Endeavor (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ANI AUS THA VIC")
                        .actionModifier(interceptVsInfernal(1))
                        .attributeEffect(righteousEndeavorStrengthEffect()));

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

        add(cards, CardBuilder.create("201192")
                        .name("Robert Price (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pro"));

        add(cards, CardBuilder.create("201683")
                        .name("Roberto Rivamonte (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("ANI OBF PRE"));

        add(cards, CardBuilder.create("201193")
                        .name("Robin Withers (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obf pre"));

        add(cards, CardBuilder.create("201194")
                        .name("Rocia (G4)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf FOR POT VIS"));

        add(cards, CardBuilder.create("201195")
                        .name("Roderick Phillips March (G4)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obt tha DOM MYT"));

        add(cards, CardBuilder.create("201196")
                        .name("Rodolfo (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pro AUS DEM OBF")
                        .bleed(2));

        add(cards, CardBuilder.create("201197")
                        .name("Rodrigo (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pre qui CEL"));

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
                                .argument(matchingHandCardArgument(card -> card.get(Disciplines.OBLIVION) != null))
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

        add(cards, CardBuilder.create("201198")
                        .name("Roger Farnsworth (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus OBF")
                        .blackHand());

        add(cards, CardBuilder.create("201199")
                        .name("Roland Bishop (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom obf"));

        add(cards, CardBuilder.create("201200")
                        .name("Roland Loussarian (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre"));

        add(cards, CardBuilder.create("201201")
                        .name("Roman Alexander (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pro"));

        add(cards, CardBuilder.create("201202")
                        .name("Roreca Quaid (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha"));

        add(cards, CardBuilder.create("201203")
                        .name("Rosa Hern\u00e1ndez (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI CEL FOR PRO"));

        add(cards, CardBuilder.create("201204")
                        .name("Rosa Mart\u00ednez (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("AUS CEL FOR PRE")
                        .bleed(2)
                        .trigger(rosaMartinezUnlockRegentBloodTrigger()));

        add(cards, CardBuilder.create("201567")
                        .name("Rosalina Cortez (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("THA"));

        add(cards, CardBuilder.create("201205")
                        .name("The Rose (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus PRE VIC"));
    }

    /**
     * Registers part 3 of CryptCardsR (17 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201650")
                        .name("Rose Abawi (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf pre")
                        .attributeEffect(roseMithrasBleedEffect()));

        add(cards, CardBuilder.create("201206")
                        .name("Rosemarie (G4)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("mel FOR"));

        add(cards, CardBuilder.create("201651")
                        .name("Rowena (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot FOR PRO")
                        .combatEffect(rowenaCombatEffect()));

        add(cards, CardBuilder.create("201207")
                        .name("Roxanne, Rectrix of the 13th Floor (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pot AUS DOM FOR OBF")
                        .gameAction(roxanneRush()));

        add(cards, CardBuilder.create("201684")
                        .name("Roy (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("obf")
                        .combatModifier(royStrengthVsTitled()));

        add(cards, CardBuilder.create("201208")
                        .name("Royce (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom")
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.BLEED, -1)));

        add(cards, CardBuilder.create("201209")
                        .name("Rudolfo Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("NEC"));

        add(cards, CardBuilder.create("201210")
                        .name("Rufina Soledad (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for"));

        add(cards, CardBuilder.create("201519")
                        .name("Rurik Rakoczy (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus ANI VIC")
                        .combatEffect(CryptCardHelpers.optionalPressEachCombat("201519"))
                        .attributeEffect(rurikLudmijlaBleedEffect()));

        add(cards, CardBuilder.create("201611")
                        .name("Ruslan Fedorenko (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pro"));

        add(cards, CardBuilder.create("201211")
                        .name("Rusticus (G5)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere"));

        add(cards, CardBuilder.create("201212")
                        .name("Ruth McGinley (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus cel obf DEM")
                        .attributeEffect(Attributes.GUN_FIRST_STRIKE, 1));

        add(cards, CardBuilder.create("201213")
                        .name("Rutor (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pro vic AUS DOM THA")
                        .actionModifier(rutorTzimisceInterceptPenalty()));

        add(cards, CardBuilder.create("201214")
                        .name("Ruxandra (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani aus OBF")
                        .actionModifier(CryptCardHelpers.blockerClanInterceptDelta("Ventrue", -1, false))
                        .providedGameAction(ruxandraMultiDiscard()));

        add(cards, CardBuilder.create("201568")
                        .name("Ryan (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf pot"));

        add(cards, CardBuilder.create("201215")
                        .name("Ryder (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pot FOR PRO"));

        add(cards, CardBuilder.create("201216")
                        .name("Ryszard (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pre pro CEL OBF"));
    }

private static final Set<String> MITHRAS_CARD_IDS = Set.of("201001", "201645");

/** Serialized CSV of card entity UUIDs discarded during controller's discard phase while {@code Rachel Brandywine} ({@code 201148}) is ready. */
    private static final String RACHEL_DISCARDED_CARDS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("rachelDiscardedCards");

private static final String REBEKAH_USED_REF = "usedRef:201170";

/** UUID attribute on {@code Reg Driscoll} ({@code 201173}) tracking just-equipped equipment movable to another minion. */
    private static final String REG_DRISCOLL_EQUIPPED_CARD = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("regDriscollEquippedCard");

private static CombatModifier bloodSorceryStrikeDamageBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int effectStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
                return source.id().equals(striker.id())
                        && isBloodSorceryStrike(game, combat, striker, strikeDef)
                        ? delta
                        : 0;
            }
        };
    }

private static ActionModifier cannotBeBlockedByAlliesOrCapacityAtMost(int maxCap) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (actor == null || !source.id().equals(actor.id())) {
                    return false;
                }
                return CardRequirements.isAlly().test(game, candidateBlocker)
                        || (CardRequirements.isVampire().test(game, candidateBlocker)
                                && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value() <= maxCap);
            }
        };
    }

private static List<UUID> findOtherControlledReadyMinions(Game game, View actor) {
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(actor.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherReadyControlledGangrel(Game game, View ramona) {
        UUID ctrlId = ramona.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(ramona.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Gangrel").test(game, v))
                .map(View::id)
                .toList();
    }

private static ActionModifier interceptVsInfernal(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isInfernal().test(game, actor)
                        ? delta
                        : 0;
            }
        };
    }

private static boolean isBloodSorceryStrike(
            Game game, CombatView combat, View striker, StrikeDefinition strikeDef) {
        if (combat != null) {
            Card src = combat.declaredStrike(striker.id())
                    .flatMap(DeclaredStrike::optionalSourceCardId)
                    .filter(game::hasView)
                    .map(game::getView)
                    .flatMap(View::optionalCard)
                    .orElse(null);
            if (src != null && src.get(Disciplines.BLOOD_SORCERY) != null
                    && !src.get(Disciplines.BLOOD_SORCERY).isBlank()) {
                return true;
            }
        }
        String defId = strikeDef.id();
        int colon = defId != null ? defId.indexOf(':') : -1;
        if (colon > 0) {
            Card card = CryptCardHelpers.safeCardById(game, defId.substring(0, colon));
            return card != null && card.get(Disciplines.BLOOD_SORCERY) != null
                    && !card.get(Disciplines.BLOOD_SORCERY).isBlank();
        }
        return false;
    }

private static TriggerDefinitionBuilder rachelDiscardPhaseTrackTrigger() {
        return TriggerDefinitionBuilder.create("201148:track_discard_phase_cards")
                .name("Rachel Brandywine: Track Cards Discarded During Discard Phase")
                .onCardDiscarded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(rachel -> {
                            UUID discardedId = context.subjectId();
                            UUID playerId = context.actingPlayerId().orElse(null);
                            if (discardedId == null || playerId == null
                                    || game.view().phase() != Phase.DISCARD
                                    || !playerId.equals(rachel.optionalId(Attributes.CONTROLLER).orElse(null))
                                    || !playerId.equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))) {
                                return;
                            }
                            CryptCardHelpers.appendCardId(
                                    rachel, RACHEL_DISCARDED_CARDS, discardedId);
                        }));
    }

/**
     * Builds the discard-phase library-return ability of {@code Rachel Brandywine} ({@code 201148}):
     * if Rachel is ready at the end of controller's discard phase, place cards discarded during
     * that discard phase back into controller's library and shuffle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder rachelShuffleDiscarded() {
        return GameActionDefinitionBuilder.create("201148:shuffle_discarded")
                .name("Rachel Brandywine: Shuffle Cards Discarded This Discard Phase into Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD
                        && !CryptCardHelpers.findRecoverableCardsInAshHeap(game, provider, RACHEL_DISCARDED_CARDS).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(rachel -> {
                    PlayerView ctrl = game.view().player(rachel.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    List<UUID> toReturn = CryptCardHelpers.findRecoverableCardsInAshHeap(game, rachel, RACHEL_DISCARDED_CARDS);
                    int nextIdx = ctrl.library().size();
                    for (UUID id : toReturn) {
                        View card = game.getView(id);
                        card.set(Attributes.INDEX, nextIdx++);
                        card.moveTo(Region.LIBRARY);
                    }
                    rachel.set(RACHEL_DISCARDED_CARDS, (String) null);
                    ctrl.reconcile();
                    if (!toReturn.isEmpty()) {
                        ctrl.shuffle(ctrl.library());
                        ctrl.reconcile();
                    }
                }));
    }

/**
     * Builds the directed bleed-predator action of {@code Rafaele Giovanni} ({@code 201152}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder rafaeleBleedPredator() {
        return GameActionDefinitionBuilder.create("201152:bleed_predator")
                .name("Rafaele Giovanni: Bleed Your Predator (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .bleed(0)
                        .resolveAction(StandardGameActions::resolveBleedAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(r -> {
                                    PlayerView ctrl = av.game().view().player(r.controllerId());
                                    PlayerView pred = ctrl != null ? ctrl.predator() : null;
                                    return (pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id()))
                                            ? List.of(pred.id())
                                            : List.<UUID>of();
                                })
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            PlayerView pred = ctrl != null ? ctrl.predator() : null;
                            return pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id());
                        }));
    }

private static CombatModifier ragnarStrengthVsAllyOrYounger() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                if (!source.id().equals(minion.id()) || opponent == null) {
                    return 0;
                }
                boolean oppAlly = CardRequirements.isAlly().test(game, opponent);
                boolean oppYounger = CardRequirements.isVampire().test(game, opponent)
                        && opponent.integerValue(Attributes.CAPACITY, 0).value()
                                < minion.integerValue(Attributes.CAPACITY, 0).value();
                return oppAlly || oppYounger ? 1 : 0;
            }
        };
    }

/**
     * Builds the {@code [MERGED]} master-phase ability of {@code Ramona (ADV)} ({@code 201159}):
     * move 1 blood from Ramona to controller's pool during controller's master phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ramonaAdvMergedMasterBloodToPool() {
        String actionId = "201159:merged_master_blood_to_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ramona (ADV) [MERGED]: Move 1 Blood to Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(ramona -> {
                    PlayerView ctrl = game.view().player(ramona.controllerId());
                    if (ctrl != null && ramona.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(ramona, 1);
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                        ramona.markUsedThisTurn(actionId);
                    }
                }));
    }

/**
     * Builds the unlock-phase ability of {@code Ramona (ADV)} ({@code 201159}): move 1 blood from
     * Ramona to any ready Gangrel controlled by her controller.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ramonaAdvUnlockMoveBlood() {
        String actionId = "201159:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ramona (ADV): Move 1 Blood to a Ready Controlled Gangrel")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(r -> findOtherReadyControlledGangrel(av.game(), r))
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
                        && !findOtherReadyControlledGangrel(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(ramona -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (ramona.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(ramona, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            ramona.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the {@code +1 strength} vs Sabbat vampire effect of {@code Rathmere}
     * ({@code 201168}).
     *
     * @return dynamic strength {@link AttributeEffect}
     */
    private static AttributeEffect rathmereStrengthEffect() {
        return CryptCardHelpers.conditionalCombatStrengthBonus(
                "+1 strength from Rathmere (vs Sabbat vampire)",
                (game, opp) -> isVampire().test(game, opp) && hasSect(Sect.SABBAT).test(game, opp));
    }

/**
     * Builds the polling-step Auspex-discard vote ability of {@code Rebekah} ({@code 201170}):
     * once per non-auto-passing referendum, discard a card requiring Auspex {@code [aus]} to get
     * {@code +2} votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder rebekahPollingDiscardAusForVotes() {
        return GameActionDefinitionBuilder.create("201170:polling_aus_votes")
                .name("Rebekah: Discard [aus] Card for +2 Votes (Once Per Referendum)")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(r -> CryptCardHelpers.findHandCardsWithDiscipline(av.game(), r.controllerId(), Disciplines.AUSPEX))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && !ref.id().toString().equals(provider.optionalString(REBEKAH_USED_REF).orElse(null))
                            && !CryptCardHelpers.findHandCardsWithDiscipline(game, provider.controllerId(), Disciplines.AUSPEX)
                                    .isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(rebekah -> game.view().currentReferendum()
                        .ifPresent(ref -> {
                            UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (cardId == null || !game.hasView(cardId)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(rebekah.controllerId());
                            game.getView(cardId).moveTo(Region.ASH_HEAP);
                            if (ctrl != null) {
                                ctrl.reconcile();
                            }
                            rebekah.set(REBEKAH_USED_REF, ref.id().toString());
                            ref.addMinionBonusVotes(rebekah.id(), 2);
                        })));
    }

private static TriggerDefinitionBuilder regDriscollEquipMoveTrigger() {
        return TriggerDefinitionBuilder.create("201173:record_equipped_card")
                .name("Reg Driscoll: Record Newly Equipped Card for Optional Move")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(reg -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !reg.id().equals(action.actingMinionId())) {
                                return;
                            }
                            View srcView = action.sourceCard().orElse(null);
                            Card srcCard = srcView != null ? srcView.optionalCard().orElse(null) : null;
                            if (srcView != null && srcCard != null
                                    && "Equipment".equalsIgnoreCase(srcCard.get(Card.TYPE))
                                    && srcView.isInPlay()
                                    && reg.id().equals(srcView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                reg.set(REG_DRISCOLL_EQUIPPED_CARD, srcView.id());
                            }
                        }));
    }

/**
     * Builds the post-equip transfer ability of {@code Reg Driscoll} ({@code 201173}): after Reg
     * performs a successful equip action, move the equipment to any ready minion you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder regDriscollMoveEquipment() {
        return GameActionDefinitionBuilder.create("201173:move_equipment")
                .name("Reg Driscoll: Move Equipped Equipment to Another Ready Minion")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(reg -> findOtherControlledReadyMinions(av.game(), reg))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && provider.optionalId(REG_DRISCOLL_EQUIPPED_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(eq -> eq.isInPlay()
                                        && provider.id().equals(eq.optionalId(Attributes.ATTACHED_TO).orElse(null)))
                                .isPresent()
                        && !findOtherControlledReadyMinions(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(reg -> {
                    UUID eqId = reg.optionalId(REG_DRISCOLL_EQUIPPED_CARD).orElse(null);
                    UUID destId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (eqId == null || destId == null || !game.hasView(eqId) || !game.hasView(destId)) {
                        return;
                    }
                    View eq = game.getView(eqId);
                    View dest = game.getView(destId);
                    reg.detachView(eq);
                    dest.attachView(eq);
                    reg.set(REG_DRISCOLL_EQUIPPED_CARD, (UUID) null);
                    game.reconcile();
                }));
    }

/**
     * Cost modifier for {@code Regina Giovanni, The Right Hand of Augustus} ({@code 201175}):
     * allies and retainers cost Regina 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier reginaGiovanniAllyRetainerDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"201175".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            String type = ctx.card().get(Card.TYPE);
            if (!"Ally".equalsIgnoreCase(type) && !"Retainer".equalsIgnoreCase(type)) {
                return CostModifier.CostDelta.ZERO;
            }
            return CryptCardHelpers.minusOneBloodOrPool(ctx);
        };
    }

/**
     * Builds the location {@link CostModifier} paired with {@link #reginaPayForLocation()}.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier reginaLocationCostModifier() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingPlayer() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!ctx.card().isLocation()
                    || !ctx.payingPlayer().optionalBoolean(Attributes.REGINA_LOCATION_DISCOUNT, false)) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the blood-for-location payment ability of {@code Regina Blake} ({@code 201648}): pay
     * 1 of Regina's blood (even in torpor) toward the blood or pool cost of the next location card
     * controller plays.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder reginaPayForLocation() {
        return GameActionDefinitionBuilder.create("201648:pay_location_blood")
                .name("Regina Blake: Use 1 Blood to Reduce Location Card Cost by 1")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !game.view().player(subject.id()).optionalBoolean(Attributes.REGINA_LOCATION_DISCOUNT, false))
                .evaluate((game, av) -> av.provider().ifPresent(regina -> {
                    StandardGameActions.payBlood(regina, 1);
                    game.view().player(regina.controllerId()).set(Attributes.REGINA_LOCATION_DISCOUNT, true);
                }));
    }

/**
     * Cost modifier for {@code Rex, The Necronomist} ({@code 201184}): combat cards cost Rex
     * {@code +1} blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier rexCombatSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"201184".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            return (ctx.actionType() == GameActionType.COMBAT || "Combat".equalsIgnoreCase(ctx.card().get(Card.TYPE)))
                    ? CostModifier.CostDelta.blood(1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the post-bleed hand-discard ability of {@code Richard de Worde} ({@code 201649}):
     * after Richard successfully bleeds, look at target Methuselah's hand and optionally burn 1
     * blood to discard 1 card from it.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder richardPostBleedDiscard() {
        return GameActionDefinitionBuilder.create("201649:discard_hand_card")
                .name("Richard de Worde: Look at Target's Hand & Burn 1 Blood to Discard 1 Card")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider()
                                .flatMap(r -> r.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER))
                                .map(pid -> av.game().view().player(pid).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && provider.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER)
                                .map(pid -> !game.view().player(pid).hand().isEmpty())
                                .orElse(false))
                .evaluate((game, av) -> av.provider().ifPresent(richard -> {
                    UUID targetPid = richard.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER).orElse(null);
                    richard.set(Attributes.RICHARD_BLEED_TARGET_PLAYER, (UUID) null);
                    if (targetPid == null) {
                        return;
                    }
                    PlayerView targetPlayer = game.view().player(targetPid);
                    if (!targetPlayer.hand().isEmpty()) {
                        game.view().set(Attributes.LAST_REVEALED_CARD, targetPlayer.hand().getFirst().id());
                    }
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(card -> {
                                StandardGameActions.payBlood(richard, 1);
                                card.moveTo(Region.ASH_HEAP);
                                targetPlayer.reconcile();
                            });
                }));
    }

private static TriggerDefinitionBuilder rigbyFailedBlockTrigger() {
        return TriggerDefinitionBuilder.create("201190:failed_block_sabbat_blood")
                .name("Rigby: Move 1 Blood to Predator's Bishop on Failed Block vs Sabbat")
                .onBlockFailed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(rigby -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action == null || context.blockerId().filter(rigby.id()::equals).isEmpty()) {
                                return;
                            }
                            View actor = action.actingMinion().orElse(null);
                            if (actor == null || actor.isContested()
                                    || rigby.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !CardRequirements.isVampire().test(game, actor)
                                    || !CardRequirements.hasSect(Sect.SABBAT).test(game, actor)) {
                                return;
                            }
                            PlayerView rigbyCtrl = rigby.optionalId(Attributes.CONTROLLER)
                                    .map(game.view()::player)
                                    .orElse(null);
                            PlayerView pred = rigbyCtrl != null ? rigbyCtrl.predator() : null;
                            if (pred != null && !pred.isOusted()) {
                                game.views()
                                        .filter(v -> v.isInPlay() && !v.isContested())
                                        .filter(v -> pred.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> CardRequirements.isVampire().test(game, v))
                                        .filter(v -> CardRequirements.hasTitle(Title.BISHOP).test(game, v))
                                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0)
                                                < v.integerValue(Attributes.CAPACITY, 0).value())
                                        .findFirst()
                                        .ifPresent(bishop -> {
                                            StandardGameActions.payBlood(rigby, 1);
                                            StandardGameActions.gainBloodCapped(bishop, 1);
                                        });
                            }
                        }));
    }

/**
     * Builds the {@code +1 strength} vs infernal minion effect of {@code Righteous Endeavor}
     * ({@code 201191}).
     *
     * @return dynamic strength {@link AttributeEffect}
     */
    private static AttributeEffect righteousEndeavorStrengthEffect() {
        return CryptCardHelpers.conditionalCombatStrengthBonus(
                "+1 strength from Righteous Endeavor (vs infernal minion)",
                (game, opp) -> isInfernal().test(game, opp));
    }

/**
     * Builds the Mithras bleed bonus of {@code Rose Abawi} ({@code 201650}): +1 bleed while
     * controller controls Mithras ({@code 201001} or {@code 201645}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect roseMithrasBleedEffect() {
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
                if (host == null || host.isContested()) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null || action.actionKind() != ActionKind.BLEED
                        || !host.id().equals(action.actingMinionId())) {
                    return value;
                }
                UUID ctrlId = host.controllerId();
                boolean controlsMithras = host.game().views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && MITHRAS_CARD_IDS.contains(v.optionalString(Attributes.CARD_ID).orElse("")));
                if (!controlsMithras) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 bleed while controlling Mithras (Rose Abawi)");
            }
        };
    }

/**
     * Builds the innate combat effects of {@code Rowena} ({@code 201651}): prevent 1
     * non-aggravated damage each round, plus strike: combat ends against a werewolf.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder rowenaCombatEffect() {
        return CombatEffectDefinition.builder("201651:combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder("201651:prevent")
                        .amount(1)
                        .allowedTypes(DamageType.NORMAL)
                        .allowedSources(
                                DamageSourceKind.MINION,
                                DamageSourceKind.RETAINER,
                                DamageSourceKind.CARD)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .strikeDefinition(StrikeDefinition.builder("201651:werewolf_sce", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId != null && game.hasView(oppId)) {
                                View opp = game.getView(oppId);
                                String sub = opp.optionalString(Card.SUBTYPE)
                                        .or(() -> opp.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                                        .orElse("");
                                if ("Werewolf".equalsIgnoreCase(sub)) {
                                    combat.enterEndOfCombat();
                                }
                            }
                        })
                        .build());
    }

/**
     * Builds the enter-combat action of {@code Roxanne, Rectrix of the 13th Floor} ({@code 201207}):
     * +1 stealth Ⓓ enter combat with a vampire of capacity below 4 controlled by predator or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder roxanneRush() {
        return CryptCardHelpers.enterCombatAction(
                "201207", "Roxanne: Enter Combat with Young Vampire (+1 Stealth)", 1, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && cand.integerValue(Attributes.CAPACITY, 0).value() < 4
                        && CryptCardHelpers.isControlledByPredatorOrPrey(actor, cand));
    }

private static CombatModifier royStrengthVsTitled() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                if (!source.id().equals(minion.id()) || opponent == null) {
                    return 0;
                }
                return CardRequirements.isVampire().test(game, opponent)
                        && CardRequirements.isTitled().test(game, opponent)
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the conditional {@code +1 bleed} {@link AttributeEffect} of {@code Rurik Rakoczy}
     * ({@code 201519}): while {@code Ludmijla Rakoczy} ({@code 200879}) is ready, Rurik gets
     * +1 bleed.
     *
     * @return dynamic {@link AttributeEffect} on {@link Attributes#BLEED_AMOUNT}
     */
    private static AttributeEffect rurikLudmijlaBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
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
                boolean ludmijlaReady = host.game().views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && "200879".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                if (!ludmijlaReady) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 1;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "+1 bleed from Rurik Rakoczy (Ludmijla ready)");
            }
        };
    }

private static ActionModifier rutorTzimisceInterceptPenalty() {
        return new ActionModifier() {
            @Override
            public int actorInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(actor.id()) && "Tzimisce".equals(blocker.get(Card.CLAN)) ? -1 : 0;
            }
        };
    }

/**
     * Builds the discard-phase multi-discard ability of {@code Ruxandra} ({@code 201214}): spend
     * 1 discard phase action and lock Ruxandra (even in torpor) to discard any number of cards at
     * once and replace them.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ruxandraMultiDiscard() {
        String actionId = "201214:multi_discard";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ruxandra: Lock and Spend Discard Action to Discard Any Number of Cards")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 99)
                        .candidates(av -> av.provider()
                                .map(p -> av.game().view().player(p.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !inPhase(Phase.DISCARD).test(game, subject)
                            || !isActivePlayer().test(game, subject)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0) >= 1 && !ctrl.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(ruxandra -> {
                    PlayerView ctrl = game.view().player(ruxandra.controllerId());
                    int remaining = ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0);
                    if (remaining < 1) {
                        return;
                    }
                    List<UUID> chosenIds = CryptCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse(""));
                    List<CardView> toDiscard = new ArrayList<>();
                    for (UUID cid : chosenIds) {
                        if (game.hasView(cid)) {
                            CardView card = game.getView(cid, CardView.class);
                            if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                    && ctrl.id().equals(card.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                toDiscard.add(card);
                            }
                        }
                    }
                    if (!toDiscard.isEmpty()) {
                        ruxandra.set(Attributes.LOCKED, true);
                        ctrl.set(Attributes.DISCARD_ACTIONS, remaining - 1);
                        for (CardView card : toDiscard) {
                            ctrl.discardCard(card);
                        }
                        int draws = Math.min(toDiscard.size(), ctrl.library().size());
                        if (draws > 0) {
                            net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), draws);
                        }
                    }
                }));
    }

/**
     * Builds a reusable conditional combat strength bonus against opposing vampires of a given
     * clan (used by {@code Rake} {@code 201155} for +1 strength vs Ventrue, and reusable across
     * other clan-hatred vampires).
     *
     * @param targetClan opposing vampire clan name (e.g. {@code "Ventrue"})
     * @param bonus      strength delta
     * @param desc       human-readable modifier label
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect strengthBonusVsClan(String targetClan, int bonus, String desc) {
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
                if (!hasClan(targetClan).test(host.game(), opp)) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + bonus), desc);
            }
        };
    }
}
