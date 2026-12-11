package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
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
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.intDeltaEffect;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsUtoV, 72 cards).
 */
public final class CryptCardsUtoV {

    private CryptCardsUtoV() {
    }

    /**
     * Registers part 1 of CryptCardsUtoV (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201399")
                        .name("Ubende (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("for obf qui CEL PRE"));

        add(cards, CardBuilder.create("201400")
                        .name("Ublo-Satha (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel FOR POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere")
                        .combatEffect(CryptCardHelpers.preventOneDamageEachCombat("201400"))
                        .actionModifier(CryptCardHelpers.defensiveClanBleedAura(1, "Brujah")));

        add(cards, CardBuilder.create("201401")
                        .name("Uchenna (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ABO ANI FOR"));

        add(cards, CardBuilder.create("201402")
                        .name("Ugadja (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("dom for ABO ANI POT PRE"));

        add(cards, CardBuilder.create("201403")
                        .name("Ulrike Rothbart (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for"));

        add(cards, CardBuilder.create("201404")
                        .name("Ulugh Beg, The Watcher (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("cel for pot AUS DOM THA")
                        .attributeEffect(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 1)
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "ulughExtraDiscardAction", "Grants +1 discard phase action while ready")));

        add(cards, CardBuilder.create("201405")
                        .name("Uma Hatch (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("201406")
                        .name("Umdava (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("vic ABO ANI FOR PRE"));

        add(cards, CardBuilder.create("201407")
                        .name("Una (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Dublin")
                        .disciplines("dem ANI FOR PRE PRO")
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("201407", "for", true)));

        add(cards, CardBuilder.create("201408")
                        .name("Uncle George (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom obf DEM"));

        add(cards, CardBuilder.create("201409")
                        .name("Undele (G5)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("obf pre ser CEL FOR")
                        .providedGameAction(undeleRetrieveTwoMinionCardsPolitical()));

        add(cards, CardBuilder.create("201410")
                        .name("Unmada (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("cel for AUS DEM OBF VIC")
                        .attributeEffect(Attributes.HAND_SIZE, 1)
                        .attributeEffect(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 1));

        add(cards, CardBuilder.create("201411")
                        .name("The unnamed (G6)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("CEL DAI OBF PRE PRO")
                        .infernal());

        add(cards, CardBuilder.create("201412")
                        .name("Unre, Keeper of Golgotha (G2)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dom ser thn AUS FOR NEC")
                        .bleed(2)
                        .actionModifier(unreTrapCounterIntercept())
                        .trigger(CryptCardHelpers.unreCombatBurnCounterTrigger()));

        add(cards, CardBuilder.create("201413")
                        .name("Ur-Shulgi, The Shepherd (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus CEL DOM OBF QUI THA")
                        .bloodCursed()
                        .bleed(2)
                        .providedGameAction(urShulgiSearchTajdid()));

        add(cards, CardBuilder.create("201414")
                        .name("Urenna Bunu (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani pot pre"));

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

        add(cards, CardBuilder.create("201415")
                        .name("Uriah Winter (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pot")
                        .trigger(uriahUnlockDefectTrigger()));

        add(cards, CardBuilder.create("201416")
                        .name("Uriel (G4)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ani obe AUS FOR VAL"));

        add(cards, CardBuilder.create("201417")
                        .name("Urraca (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pre ANI CEL POT"));

        add(cards, CardBuilder.create("201418")
                        .name("Uta Kovacs (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ser AUS DOM THA"));

        add(cards, CardBuilder.create("201419")
                        .name("Uzoma (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus cel vic POT"));

        add(cards, CardBuilder.create("201420")
                        .name("Vaclav Petalengro (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pot ANI CHI")
                        .actionModifier(CryptCardHelpers.interceptVsClan(1, false, false, "Gangrel")));

        add(cards, CardBuilder.create("201707")
                        .name("Valentina Osako (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("PRE"));

        add(cards, CardBuilder.create("201822")
                        .name("Valerie Duval (G7)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("DOM FOR POT PRE")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201822:enter_combat")
                                .name("Valerie Duval: Enter Combat with Younger Non-Camarilla Vampire")
                                .action(ActionDefinition.builder()
                                        .directed(true)
                                        .enterCombat()
                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            View actor = av.subject().orElse(null);
                                            if (actor == null) {
                                                return List.of();
                                            }
                                            int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                            return av.game().views()
                                                    .filter(target -> !target.id().equals(actor.id())
                                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && isVampire().test(av.game(), target)
                                                            && !hasSect(Sect.CAMARILLA).test(av.game(), target)
                                                            && target.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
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
                                                        && !hasSect(Sect.CAMARILLA).test(game, v)
                                                        && v.integerValue(Attributes.CAPACITY, 0).value()
                                                                < subject.integerValue(Attributes.CAPACITY, 0).value())))));

        add(cards, CardBuilder.create("201653")
                        .name("Valerius (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pot DOM FOR PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201421")
                        .name("Valerius Maior, Hell's Fool (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("nec pre AUS DAI DOM THA")
                        .infernal()
                        .redList());

        add(cards, CardBuilder.create("201422")
                        .name("Valerius Maior, Hell's Fool (G4 ADV)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("nec pre AUS DAI DOM THA")
                        .advanced()
                        .infernal()
                        .redList());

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

        add(cards, CardBuilder.create("201423")
                        .name("Valkyrie (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pre pro")
                        .nonUnique()
                        .strength(2)
                        .actionModifier(valkyrieDirectedRequiresBrunhilde()));

        add(cards, CardBuilder.create("201424")
                        .name("Valois Sang, The Watcher (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("nec tha AUS DOM"));

        add(cards, CardBuilder.create("201425")
                        .name("Vanessa (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pre DOM FOR"));

        add(cards, CardBuilder.create("201426")
                        .name("Vardar Vardarian (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pre OBF QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("201427")
                        .name("Vasantasena (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pot AUS DEM OBF")
                        .bleed(2)
                        .actionModifier(vasantasenaBleedNoTitledStealth()));

        add(cards, CardBuilder.create("201428")
                        .name("Vasilis, The Traitor of Don Cruez (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre")
                        .actionModifier(vasilisGiovanniBleedAura()));
    }

    /**
     * Registers part 2 of CryptCardsUtoV (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201429")
                        .name("Vasiliy Vasilevich (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pro ANI CHI")
                        .bleed(2)
                        .trigger(vasiliyBleedPreyUnlockTrigger())
                        .providedGameAction(vasiliyPostBleedUnlock()));

        add(cards, CardBuilder.create("201430")
                        .name("Vasily (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Prague")
                        .disciplines("aus pre ser CEL")
                        .titleContestCostModifier((game, source, contestingVampire) -> {
                            if (!source.id().equals(contestingVampire.id())) {
                                return 0;
                            }
                            UUID edgeHolder = game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null);
                            return source.controllerId().equals(edgeHolder) ? 0 : 1;
                        }));

        add(cards, CardBuilder.create("201431")
                        .name("Vassily Taltos (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus cel chi dom for obf"));

        add(cards, CardBuilder.create("201432")
                        .name("Vedel Esbreno (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi for"));

        add(cards, CardBuilder.create("201433")
                        .name("Veejay Vinod (G6)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS")
                        .scarce()
                        .gameAction(CryptCardHelpers.burnBloodForStealth(
                                "201433", "Veejay Vinod", 2, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201434")
                        .name("Velya, The Flayer (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("for ANI AUS PRE VIC")
                        .combatEffect(velyaPressEffect())
                        .providedGameAction(velyaDiscardAusForPress()));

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

        add(cards, CardBuilder.create("201435")
                        .name("Venere Carboni (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ani AUS CEL PRE")
                        .providedGameAction(venereTorporUnlock()));

        add(cards, CardBuilder.create("201436")
                        .name("Verbruch (G5)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere")
                        .trigger(verbruchEnterPlayTrigger())
                        .providedGameAction(verbruchSearchTremereCrypt()));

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

        add(cards, CardBuilder.create("201438")
                        .name("Victor Donaldson (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Atlanta")
                        .disciplines("for pre DOM")
                        .recycleCancelledCardName("Golconda: Inner Peace")
                        .providedGameAction(GameActionDefinitionBuilder.create("201438:recycle_golconda")
                                .name("Victor Donaldson: Move Golconda to Library")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.controllerId().equals(subject.id())
                                        && provider.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD)
                                                .flatMap(cardId -> game.views().filter(v -> cardId.equals(v.id())).findFirst())
                                                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                                                .filter(c -> subject.id().equals(c.ownerId()))
                                                .isPresent())
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                    UUID cardId = provider.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD).orElse(null);
                                    provider.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, (UUID) null);
                                    if (cardId == null) {
                                        return;
                                    }
                                    game.views().filter(v -> cardId.equals(v.id())).findFirst().ifPresent(card -> {
                                        if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                                            PlayerView owner = game.getView(card.ownerId(), PlayerView.class);
                                            card.moveTo(Region.LIBRARY);
                                            owner.reconcile();
                                            owner.shuffle(owner.library());
                                        }
                                    });
                                }))));

        add(cards, CardBuilder.create("201439")
                        .name("Victor Gerard (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("cel dom for obf AUS PRE"));

        add(cards, CardBuilder.create("201440")
                        .name("Victor Pelletier (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel dom for PRE"));

        add(cards, CardBuilder.create("201441")
                        .name("Victor Revell, Loyalist (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dem pre CEL"));

        add(cards, CardBuilder.create("201442")
                        .name("Victor Tolliver (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot CEL"));

        add(cards, CardBuilder.create("201443")
                        .name("Victoria (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS")
                        .providedGameAction(victoriaBurnEdgeGainPool()));

        add(cards, CardBuilder.create("201444")
                        .name("Victoria Ash (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus cel dom PRE")
                        .providedGameAction(victoriaAshLockYoungerVampire()));

        add(cards, CardBuilder.create("201619")
                        .name("Victoria Ash (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom PRE")
                        .bleed(2)
                        .providedGameAction(victoriaAshDiscardForBleed()));

        add(cards, CardBuilder.create("201445")
                        .name("Victorine Lafourcade (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Atlanta")
                        .disciplines("tha DOM FOR PRE")
                        .providedGameAction(victorineBurnEdgeFailBleed())
                        .combatEffect(victorineOptionalPress()));

        add(cards, CardBuilder.create("201446")
                        .name("Vidal Jarbeaux (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel obf pot PRE")
                        .bleed(2)
                        .trigger(vidalClearClaimedRequirementTrigger())
                        .providedGameAction(vidalClaimRequirement()));

        add(cards, CardBuilder.create("201447")
                        .name("Viktor, The Night General (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ANI CEL PRE PRO")
                        .stealth(1));

        add(cards, CardBuilder.create("201448")
                        .name("Vincent Day, Paladin and Paragon (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom for pot tha"));

        add(cards, CardBuilder.create("201449")
                        .name("Violet Tremain (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dom pre tha vic")
                        .trigger(violetTremainCombatDamageTrigger())
                        .trigger(violetTremainPostCombatCapacityTrigger()));

        add(cards, CardBuilder.create("201450")
                        .name("Violette Prentiss (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom PRE"));

        add(cards, CardBuilder.create("201451")
                        .name("Virgil (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel AUS DEM OBF")
                        .providedGameAction(virgilStealRetainer())
                        .providedGameAction(virgilDrainRetainer()));

        add(cards, CardBuilder.create("201452")
                        .name("Virginie, Prodigy (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obt DOM POT")
                        .gameAction(CryptCardHelpers.burnBloodForBleed(
                                "201452", "Virginie, Prodigy", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201453")
                        .name("Viri (G6)")
                        .type("Vampire")
                        .subtype("Budapest")
                        .clan("Blood Brother")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("san vic")
                        .sterile());

        add(cards, CardBuilder.create("201454")
                        .name("Virstania, The Great Mother (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pre vic AUS THA")
                        .providedGameAction(virstaniaFreeSlaveGargoyleAction())
                        .providedGameAction(virstaniaNonSlaveGargoyleBleed())
                        .actionModifier(virstaniaGargoyleBleedBonus()));

        add(cards, CardBuilder.create("201455")
                        .name("Vittorio Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom for nec pot"));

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

        add(cards, CardBuilder.create("201456")
                        .name("Vlad Tepes (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus ANI DOM PRO THA VIC")
                        .bleed(2)
                        .meetsAllSectAndTitleRequirements());

        add(cards, CardBuilder.create("201457")
                        .name("Vliam Andor (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani"));

        add(cards, CardBuilder.create("201458")
                        .name("Volker, The Puppet Prince (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Frankfurt")
                        .disciplines("pot CEL")
                        .actionModifier(cannotBlockTitle(Title.PRIMOGEN)));

        add(cards, CardBuilder.create("201459")
                        .name("Volo (G5)")
                        .type("Vampire")
                        .subtype("Kiev")
                        .clan("Blood Brother")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pro san POT")
                        .sterile()
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.HUNT, -1)));
    }

    /**
     * Registers part 3 of CryptCardsUtoV (2 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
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
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.IN_PLAY)
                                        .candidates(av -> {
                                            UUID actorCtrlId = av.controllerId();
                                            if (actorCtrlId == null) {
                                                return List.of();
                                            }
                                            long actorLocs = av.game().views()
                                                    .filter(v -> actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                            && isLocationPermanent().test(av.game(), v))
                                                    .count();
                                            return av.game().views()
                                                    .filter(target -> isLocationPermanent().test(av.game(), target))
                                                    .filter(target -> {
                                                        UUID targetCtrlId = target.controllerId();
                                                        if (actorCtrlId.equals(targetCtrlId)) {
                                                            return false;
                                                        }
                                                        long targetLocs = av.game().views()
                                                                .filter(v -> targetCtrlId.equals(
                                                                        v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                                        && isLocationPermanent().test(av.game(), v))
                                                                .count();
                                                        return targetLocs > actorLocs;
                                                    })
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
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

        add(cards, CardBuilder.create("201460")
                        .name("Vulture (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("for pre ANI POT PRO")
                        .providedGameAction(vulturePostEquipVehicleUnlock()));
    }

/** KRCG card ID for {@code Tajdid} ({@code Ur-Shulgi} {@code 201413}). */
    private static final String CARD_TAJDID = "101927";

/** Serialized vampire attribute flag marking a slave Gargoyle freed by {@code Virstania} ({@code 201454}). */
    private static final String SLAVE_FREED = "slaveFreed";

/** Minion integer counter storing trap counters on {@code Unre, Keeper of Golgotha} ({@code 201412}). */
    public static final String UNRE_TRAP_COUNTERS = "unreTrapCounters";

/** Serialized boolean marker on {@code Vasiliy Vasilevich} when eligible to unlock after bleeding prey. */
    private static final String VASILIY_UNLOCK_READY =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("vasiliyUnlockReady");

private static final String VELYA_USED_COMBAT = "velyaUsedCombat";

/** Serialized boolean attribute marking {@code Verbruch}'s enter-play Tremere crypt search pending. */
    private static final String VERBRUCH_ENTER_PENDING = "verbruchEnterPending";

/** Serialized boolean attribute marking {@code Verbruch}'s enter-play ability triggered once. */
    private static final String VERBRUCH_ENTER_SEEN = "verbruchEnterSeen";

/** Option argument key for {@code Vidal Jarbeaux}'s requirement claim action. */
    public static final String VIDAL_CLAIM_OPTION = "vidalClaimOption";

private static final List<ArgumentPromptSpec.OptionItem> VIDAL_REQUIREMENT_OPTIONS = List.of(
            new ArgumentPromptSpec.OptionItem("sect:CAMARILLA", "Sect: Camarilla"),
            new ArgumentPromptSpec.OptionItem("sect:SABBAT", "Sect: Sabbat"),
            new ArgumentPromptSpec.OptionItem("sect:INDEPENDENT", "Sect: Independent"),
            new ArgumentPromptSpec.OptionItem("sect:ANARCH", "Sect: Anarch"),
            new ArgumentPromptSpec.OptionItem("sect:LAIBON", "Sect: Laibon"),
            new ArgumentPromptSpec.OptionItem("title:PRIMOGEN", "Title: Primogen"),
            new ArgumentPromptSpec.OptionItem("title:PRINCE", "Title: Prince"),
            new ArgumentPromptSpec.OptionItem("title:JUSTICAR", "Title: Justicar"),
            new ArgumentPromptSpec.OptionItem("title:INNER_CIRCLE", "Title: Inner Circle"),
            new ArgumentPromptSpec.OptionItem("title:BISHOP", "Title: Bishop"),
            new ArgumentPromptSpec.OptionItem("title:ARCHBISHOP", "Title: Archbishop"),
            new ArgumentPromptSpec.OptionItem("title:PRISCUS", "Title: Priscus"),
            new ArgumentPromptSpec.OptionItem("title:CARDINAL", "Title: Cardinal"),
            new ArgumentPromptSpec.OptionItem("title:REGENT", "Title: Regent"),
            new ArgumentPromptSpec.OptionItem("title:BARON", "Title: Baron"),
            new ArgumentPromptSpec.OptionItem("title:MAGAJI", "Title: Magaji"),
            new ArgumentPromptSpec.OptionItem("title:VOTES_1", "Title: 1 Vote"),
            new ArgumentPromptSpec.OptionItem("title:VOTES_2", "Title: 2 Votes"),
            new ArgumentPromptSpec.OptionItem("trait:blackHand", "Trait: Black Hand"),
            new ArgumentPromptSpec.OptionItem("trait:seraph", "Trait: Seraph"),
            new ArgumentPromptSpec.OptionItem("trait:redList", "Trait: Red List"),
            new ArgumentPromptSpec.OptionItem("trait:scarce", "Trait: Scarce"),
            new ArgumentPromptSpec.OptionItem("trait:sterile", "Trait: Sterile"),
            new ArgumentPromptSpec.OptionItem("clan:Assamite", "Clan: Banu Haqim / Assamite"),
            new ArgumentPromptSpec.OptionItem("clan:Banu Haqim", "Clan: Banu Haqim"),
            new ArgumentPromptSpec.OptionItem("clan:Baali", "Clan: Baali"),
            new ArgumentPromptSpec.OptionItem("clan:Brujah", "Clan: Brujah"),
            new ArgumentPromptSpec.OptionItem("clan:Brujah antitribu", "Clan: Brujah antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Gangrel", "Clan: Gangrel"),
            new ArgumentPromptSpec.OptionItem("clan:Gangrel antitribu", "Clan: Gangrel antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Giovanni", "Clan: Giovanni"),
            new ArgumentPromptSpec.OptionItem("clan:Hecata", "Clan: Hecata"),
            new ArgumentPromptSpec.OptionItem("clan:Lasombra", "Clan: Lasombra"),
            new ArgumentPromptSpec.OptionItem("clan:Malkavian", "Clan: Malkavian"),
            new ArgumentPromptSpec.OptionItem("clan:Malkavian antitribu", "Clan: Malkavian antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Ministry", "Clan: Ministry"),
            new ArgumentPromptSpec.OptionItem("clan:Nosferatu", "Clan: Nosferatu"),
            new ArgumentPromptSpec.OptionItem("clan:Nosferatu antitribu", "Clan: Nosferatu antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Ravnos", "Clan: Ravnos"),
            new ArgumentPromptSpec.OptionItem("clan:Salubri", "Clan: Salubri"),
            new ArgumentPromptSpec.OptionItem("clan:Salubri antitribu", "Clan: Salubri antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Toreador", "Clan: Toreador"),
            new ArgumentPromptSpec.OptionItem("clan:Toreador antitribu", "Clan: Toreador antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Tremere", "Clan: Tremere"),
            new ArgumentPromptSpec.OptionItem("clan:Tremere antitribu", "Clan: Tremere antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Tzimisce", "Clan: Tzimisce"),
            new ArgumentPromptSpec.OptionItem("clan:Ventrue", "Clan: Ventrue"),
            new ArgumentPromptSpec.OptionItem("clan:Ventrue antitribu", "Clan: Ventrue antitribu"));

/** Serialized comma-separated persistent list of requirements already met by {@code Vidal Jarbeaux} this game. */
    private static final String VIDAL_USED_REQUIREMENTS = "vidalUsedRequirements";

/** Combat UUID attribute recording opposing vampire suffering -1 capacity from {@code Violet Tremain} ({@code 201449}). */
    private static final String VIOLET_CAP_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("violetCapTarget");

/** Combat integer tracking hand-strike damage dealt by {@code Violet Tremain} ({@code 201449}). */
    private static final String VIOLET_HAND_DAMAGE = "violetHandDamage";

/** Action ID for {@code Virstania, The Great Mother}'s ({@code 201454}) non-slave Gargoyle +1 bleed action. */
    private static final String VIRSTANIA_GARGOYLE_BLEED = "201454:gargoyle_bleed";

/** Boolean flag on {@code Vulture} ({@code 201460}) tracking once-per-turn Anarch vehicle unlock. */
    public static final String VULTURE_UNLOCK_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("vultureUnlockUsed");

private static ActionModifier cannotBlockTitle(Title title) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.hasTitle(title).test(game, actor);
            }
        };
    }

private static List<UUID> findAttachedRetainersWithLife(View host) {
        return host.attachedViews().stream()
                .filter(View::isInPlay)
                .filter(att -> att.optionalInteger(Attributes.LIFE, 0) > 0)
                .filter(att -> att.optionalCard()
                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findHandCardsWithDiscipline(Game game, UUID playerId, String disciplineKey) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(disciplineKey) != null && !card.get(disciplineKey).isBlank())
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

private static List<UUID> findMinionsWithRetainers(Game game, UUID excludeId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested() && !excludeId.equals(v.id()))
                .filter(v -> v.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && att.optionalCard()
                                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false)))
                .map(View::id)
                .toList();
    }

private static List<UUID> findTremereInCrypt(Game game, View verbruch) {
        PlayerView ctrl = game.view().player(verbruch.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.crypt().stream()
                .filter(c -> hasClan("Tremere").test(game, c))
                .map(View::id)
                .toList();
    }

private static List<UUID> findYoungerReadyVampires(Game game, View victoria) {
        int myCap = victoria.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(victoria.id()))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < myCap)
                .map(View::id)
                .toList();
    }

private static boolean isMinionLibraryCard(View v) {
        return v.optionalCard()
                .map(c -> {
                    String type = c.get(Card.TYPE);
                    return type != null
                            && !"Master".equalsIgnoreCase(type)
                            && !"Event".equalsIgnoreCase(type)
                            && !"Vampire".equalsIgnoreCase(type)
                            && !"Imbued".equalsIgnoreCase(type);
                })
                .orElse(false);
    }

private static List<UUID> parseUuidList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        for (String token : raw.split(",")) {
            UUID id = Conversions.toId(token.trim());
            if (id != null && !ids.contains(id)) {
                ids.add(id);
            }
        }
        return ids;
    }

private static Set<String> parseVidalUsed(View vidal) {
        String raw = vidal.optionalString(VIDAL_USED_REQUIREMENTS).orElse("");
        Set<String> used = new LinkedHashSet<>();
        if (!raw.isBlank()) {
            Arrays.stream(raw.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .forEach(used::add);
        }
        return used;
    }

/**
     * Builds the political action of {@code Undele} ({@code 201409}): call a referendum to move
     * two minion cards from your ash heap to your hand as a +1 stealth political action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder undeleRetrieveTwoMinionCardsPolitical() {
        String actionId = "201409:retrieve_two_minion_cards";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Undele: Call Referendum to Move 2 Minion Cards from Ash Heap to Hand (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("201409:ref")
                        .term(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(2, 2)
                                .candidates(av -> {
                                    PlayerView caller = av.game().view().player(av.controllerId());
                                    if (caller == null) {
                                        return List.of();
                                    }
                                    return caller.ashHeap().stream()
                                            .filter(CryptCardsUtoV::isMinionLibraryCard)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .resolvePassed((game, ref) -> ref.callingPlayer().ifPresent(ctrl -> {
                            List<UUID> ids = parseUuidList(ref.optionalString(Attributes.TARGET_CARD).orElse(""));
                            for (UUID cid : ids) {
                                if (game.hasView(cid)) {
                                    CardView cv = game.getView(cid, CardView.class);
                                    if (cv.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                                        cv.set(Attributes.INDEX, ctrl.hand().size());
                                        cv.moveTo(Region.HAND);
                                    }
                                }
                            }
                            ctrl.reconcile();
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && game.view().player(actor.controllerId()).ashHeap().stream()
                                        .filter(CryptCardsUtoV::isMinionLibraryCard)
                                        .count() >= 2));
    }

private static ActionModifier unreTrapCounterIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        ? blocker.optionalInteger(UNRE_TRAP_COUNTERS, 0)
                        : 0;
            }
        };
    }

/**
     * Builds the unlock-phase library-search ability of {@code Ur-Shulgi, The Shepherd}
     * ({@code 201413}): if ready during controller's unlock phase, search library for a card named
     * {@code Tajdid} ({@code 101927}), reveal it, and move it to hand (shuffle afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder urShulgiSearchTajdid() {
        String actionId = "201413:search_tajdid";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ur-Shulgi: Search Library for Tajdid")
                .use()
                .argument(EntityChoiceArgument.builder(CryptCardHelpers.SEARCH_LIBRARY_CARD)
                        .description("Choose a Tajdid card from your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.provider()
                                .map(u -> CryptCardHelpers.findLibraryCardsMatching(av.game(), u.controllerId(),
                                        c -> CARD_TAJDID.equals(c.optionalString(Attributes.CARD_ID).orElse(null))))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !CryptCardHelpers.findLibraryCardsMatching(game, provider.controllerId(),
                                c -> CARD_TAJDID.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                .isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(ur -> av.optionalId(CryptCardHelpers.SEARCH_LIBRARY_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(card -> {
                            PlayerView ctrl = game.view().player(ur.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            CryptCardHelpers.moveLibraryCardToHandAndShuffle(ctrl, card);
                            ur.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the unlock-phase defection trigger of {@code Uriah Winter} ({@code 201415}): if
     * controller's prey has more pool than controller at the beginning of controller's unlock phase
     * (even if Uriah is in torpor), prey takes control of Uriah.
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition uriahUnlockDefectTrigger() {
        return TriggerDefinitionBuilder.create("201415:unlock_defect")
                .onPhaseBegin(Phase.UNLOCK)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(uriah -> {
                    if (!uriah.isInPlay() || uriah.isContested()) {
                        return;
                    }
                    UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                    if (activeId == null || !activeId.equals(uriah.controllerId())) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(activeId);
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    if (prey != null && !prey.id().equals(ctrl.id()) && prey.pool() > ctrl.pool()) {
                        uriah.set(Attributes.CONTROLLER, prey.id());
                        game.reconcile();
                    }
                }))
                .build();
    }

private static ActionModifier valkyrieDirectedRequiresBrunhilde() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id()) || !action.isDirected()) {
                    return Optional.empty();
                }
                boolean brunhildeReady = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && ("200223".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                        || "200224".equals(v.optionalString(Attributes.CARD_ID).orElse(null))));
                return brunhildeReady
                        ? Optional.empty()
                        : Optional.of("Valkyrie cannot perform directed actions unless Brunhilde is ready");
            }
        };
    }

private static ActionModifier vasantasenaBleedNoTitledStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || action.actionKind() != ActionKind.BLEED) {
                    return 0;
                }
                UUID targetPid = ActionModifier.resolveDirectedTargetPlayerId(action);
                if (targetPid == null) {
                    return 0;
                }
                boolean hasTitled = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.isTitled().test(game, v));
                return hasTitled ? 0 : 1;
            }
        };
    }

private static ActionModifier vasilisGiovanniBleedAura() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && CardRequirements.hasClan("Giovanni").test(game, actingMinion)
                        && ActionModifier.controlsReadyClanVampire(game, targetPlayer.id(), "Brujah")
                        ? 1
                        : 0;
            }
        };
    }

private static TriggerDefinitionBuilder vasiliyBleedPreyUnlockTrigger() {
        return TriggerDefinitionBuilder.create("201429:arm_bleed_prey_unlock")
                .name("Vasiliy Vasilevich: Arm Optional Unlock After Bleeding Prey")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(vasiliy -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !vasiliy.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED
                                    || vasiliy.controllerId() == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(vasiliy.controllerId());
                            UUID bleedTargetId = action.effectiveTargetPlayerId().orElse(null);
                            if (ctrl != null && bleedTargetId != null && bleedTargetId.equals(ctrl.preyId())) {
                                vasiliy.set(VASILIY_UNLOCK_READY, true);
                            }
                        }));
    }

/**
     * Builds the optional post-bleed unlock ability of {@code Vasiliy Vasilevich} ({@code 201429}):
     * unlock after successfully bleeding controller's prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder vasiliyPostBleedUnlock() {
        return GameActionDefinitionBuilder.create("201429:post_bleed_unlock")
                .name("Vasiliy Vasilevich: Unlock After Successfully Bleeding Your Prey")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(VASILIY_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(vasiliy -> {
                    vasiliy.set(Attributes.LOCKED, false);
                    vasiliy.set(VASILIY_UNLOCK_READY, (String) null);
                }));
    }

/**
     * Builds the once-per-combat Auspex-discard press ability of {@code Velya, The Flayer}
     * ({@code 201434}): during the press step, discard a card requiring Auspex {@code [aus]} to
     * gain 1 press.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder velyaDiscardAusForPress() {
        return GameActionDefinitionBuilder.create("201434:discard_aus_press")
                .name("Velya, The Flayer: Discard [aus] Card for 1 Press (Once Per Combat)")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(v -> findHandCardsWithDiscipline(av.game(), v.controllerId(), Disciplines.AUSPEX))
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
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.step() == CombatStep.PRESS
                            && combat.isCombatant(provider.id())
                            && !combat.id().toString().equals(provider.optionalString(VELYA_USED_COMBAT).orElse(null))
                            && !findHandCardsWithDiscipline(game, provider.controllerId(), Disciplines.AUSPEX)
                                    .isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(velya -> game.view().currentCombat()
                        .ifPresent(combat -> av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .ifPresent(cardId -> {
                                    PlayerView ctrl = game.view().player(velya.controllerId());
                                    game.getView(cardId).moveTo(Region.ASH_HEAP);
                                    if (ctrl != null) {
                                        ctrl.reconcile();
                                    }
                                    velya.set(VELYA_USED_COMBAT, combat.id().toString());
                                    CryptCardHelpers.grantTimedCombatEffectUse(game, combat, "201434:press_effect",
                                            velya.id(), velya.id(), "201434");
                                }))));
    }

/**
     * Builds the press combat effect definition used by {@code Velya, The Flayer} ({@code 201434})
     * when discarding an Auspex {@code [aus]} card during the press step.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder velyaPressEffect() {
        return CombatEffectDefinition.builder("201434:press_effect")
                .duration(CombatEffectDuration.ROUND)
                .initialUses(1)
                .pressGrant(PressGrant.builder("201434:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .usableWhen((game, combat, minion, source) -> source != null
                                && source.optionalBoolean(CryptCardHelpers.GRANT_ACTIVE_ATTR, false))
                        .build());
    }

/**
     * Builds the torpor-escape unlock ability of {@code Venere Carboni} ({@code 201435}): if
     * Venere is in torpor during your unlock phase, burn 1 blood to move to your ready region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder venereTorporUnlock() {
        String actionId = "201435:unlock_leave_torpor";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Venere Carboni: Burn 1 Blood During Unlock Phase to Move from Torpor to Ready")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK)
                .evaluate((game, av) -> av.provider().ifPresent(venere -> {
                    if (venere.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(venere, 1);
                        venere.markUsedThisTurn(actionId);
                        venere.moveTo(Region.READY);
                        game.reconcile();
                    }
                }));
    }

private static TriggerDefinitionBuilder verbruchEnterPlayTrigger() {
        return TriggerDefinitionBuilder.create("201436:enter_play_tremere_search")
                .name("Verbruch: Arm Tremere Crypt Search on Entering Play")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .filter(v -> !v.optionalBoolean(VERBRUCH_ENTER_SEEN, false))
                        .ifPresent(verbruch -> {
                            verbruch.set(VERBRUCH_ENTER_SEEN, true);
                            verbruch.set(VERBRUCH_ENTER_PENDING, true);
                        }));
    }

/**
     * Builds the enter-play crypt-search ability of {@code Verbruch} ({@code 201436}): as Verbruch
     * enters play, search your crypt for a Tremere, reveal them, and move them to your
     * uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder verbruchSearchTremereCrypt() {
        String actionId = "201436:search_tremere_crypt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Verbruch: Search Crypt for a Tremere and Move to Uncontrolled")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT)
                        .candidates(av -> av.provider().map(v -> findTremereInCrypt(av.game(), v)).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && provider.optionalBoolean(VERBRUCH_ENTER_PENDING, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !findTremereInCrypt(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(verbruch -> {
                    verbruch.set(VERBRUCH_ENTER_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(verbruch.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, CardView.class))
                            .ifPresent(trem -> {
                                if (trem.optionalEnum(Attributes.REGION, Region.class, null) == Region.CRYPT) {
                                    trem.set(Attributes.INDEX, ctrl.uncontrolled().size());
                                    trem.moveTo(Region.UNCONTROLLED);
                                    ctrl.shuffle(ctrl.crypt());
                                    ctrl.reconcile();
                                }
                            });
                }));
    }

/**
     * Builds the bleed-boost ability of {@code Victoria Ash} ({@code 201619}): while Victoria is
     * ready, discard 1 card during a bleed action (before resolution) to give an acting Banu Haqim
     * +1 bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder victoriaAshDiscardForBleed() {
        return GameActionDefinitionBuilder.create("201619:discard_for_bleed")
                .name("Victoria Ash: Discard 1 Card to Give Acting Banu Haqim +1 Bleed")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.SOURCE_CARD)
                        .description("Choose 1 card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .map(View::id)
                                .toList())
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    if (ctrl == null || ctrl.hand().isEmpty()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || action.actionKind() != ActionKind.BLEED) {
                        return false;
                    }
                    ActionState step = action.state();
                    if (step == ActionState.RESOLVING || step == ActionState.RESOLVED
                            || step == ActionState.POST_ACTION) {
                        return false;
                    }
                    return action.actingMinion()
                            .filter(actor -> hasClan("Banu Haqim").test(game, actor))
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(victoria -> {
                    UUID cardId = av.mandatoryId(Attributes.SOURCE_CARD);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, av.controllerId(), cardId);
                    game.view().currentAction().ifPresent(action ->
                            action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1));
                }));
    }

/**
     * Builds the {@code +1} stealth directed action of {@code Victoria Ash} ({@code 201444}): lock
     * a younger ready vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder victoriaAshLockYoungerVampire() {
        return GameActionDefinitionBuilder.create("201444:lock_younger_vampire")
                .name("Victoria Ash: Lock a Younger Ready Vampire (+1 Stealth D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(v -> findYoungerReadyVampires(av.game(), v))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findYoungerReadyVampires(game, subject).isEmpty()));
    }

/**
     * Builds the master-phase Edge-burning ability of {@code Victoria} ({@code 201443}): during
     * controller's master phase, burn the Edge to gain 2 pool if Victoria is ready.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder victoriaBurnEdgeGainPool() {
        return GameActionDefinitionBuilder.create("201443:burn_edge_gain_pool")
                .name("Victoria: Burn the Edge to Gain 2 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && isActivePlayer().test(game, subject)
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(victoria -> {
                    PlayerView ctrl = game.view().player(victoria.controllerId());
                    if (ctrl != null
                            && ctrl.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                        ctrl.set(Attributes.POOL, ctrl.pool() + 2);
                    }
                }));
    }

/**
     * Builds the Edge-burning bleed-cancelling ability of {@code Victorine Lafourcade}
     * ({@code 201445}): when a vampire of capacity 4 or less is bleeding you, burn The Edge to
     * cause the action to fail.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder victorineBurnEdgeFailBleed() {
        return GameActionDefinitionBuilder.create("201445:edge_fail_bleed")
                .name("Victorine Lafourcade: Burn The Edge to Cause Bleed by Cap <= 4 Vampire to Fail")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.state() == ActionState.RESOLVING
                            || action.state() == ActionState.RESOLVED
                            || !provider.controllerId().equals(action.targetPlayerId().orElse(null))) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    return actor != null
                            && CardRequirements.isVampire().test(game, actor)
                            && actor.integerValue(Attributes.CAPACITY, 0).value() <= 4;
                })
                .evaluate((game, av) -> av.provider().ifPresent(victorine -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (victorine.controllerId().equals(
                                    game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                                game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                                action.failFromEffect();
                            }
                        })));
    }

/**
     * Builds the once-per-combat optional press combat effect of {@code Victorine Lafourcade}
     * ({@code 201445}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder victorineOptionalPress() {
        return CombatEffectDefinition.builder("201445:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201445:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the once-per-requirement-per-game requirement-meeting action of {@code Vidal Jarbeaux}
     * ({@code 201446}): choose a clan, sect, title, or non-infernal vampire trait that Vidal has
     * not yet met this game to satisfy that requirement for the next card play.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder vidalClaimRequirement() {
        return GameActionDefinitionBuilder.create("201446:claim_requirement")
                .name("Vidal Jarbeaux: Meet a Clan, Sect, or Non-Infernal Trait Requirement (Once per Game Each)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(OptionChoiceArgument.builder(VIDAL_CLAIM_OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose a clan, sect, title, or non-infernal trait for Vidal Jarbeaux to meet")
                        .options(VIDAL_REQUIREMENT_OPTIONS)
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(vidal -> {
                    String chosen = av.optionalString(VIDAL_CLAIM_OPTION).orElse("");
                    if (chosen.isBlank() || chosen.toLowerCase().contains("infernal")) {
                        return;
                    }
                    Set<String> used = parseVidalUsed(vidal);
                    if (used.contains(chosen)) {
                        return;
                    }
                    used.add(chosen);
                    vidal.set(VIDAL_USED_REQUIREMENTS, String.join(",", used));
                    vidal.set(CryptCardHelpers.VIDAL_ACTIVE_REQUIREMENT, chosen);
                }));
    }

private static TriggerDefinitionBuilder vidalClearClaimedRequirementTrigger() {
        return TriggerDefinitionBuilder.create("201446:clear_claimed_requirement")
                .name("Vidal Jarbeaux: Clear Claimed Requirement After Playing Card")
                .onCardPlayed()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(vidal -> {
                    if ("201446:claim_requirement".equals(context.actionId().orElse(null))) {
                        return;
                    }
                    UUID actingPlayerId = context.actingPlayerId().orElse(null);
                    if (actingPlayerId != null
                            && actingPlayerId.equals(vidal.optionalId(Attributes.CONTROLLER).orElse(null))
                            && vidal.optionalString(CryptCardHelpers.VIDAL_ACTIVE_REQUIREMENT).isPresent()) {
                        vidal.set(CryptCardHelpers.VIDAL_ACTIVE_REQUIREMENT, (String) null);
                    }
                }));
    }

private static TriggerDefinitionBuilder violetTremainCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("201449:combat_hand_damage_track")
                .name("Violet Tremain: Track Hand Strike Damage for End-of-Combat Capacity Reduction")
                .onCombatDamageInflicted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(violet -> {
                            CombatView combat = CryptCardHelpers.resolveCombat(game, context);
                            UUID targetId = context.subjectId();
                            if (combat == null || targetId == null || !game.hasView(targetId)
                                    || !context.inflictorId().filter(violet.id()::equals).isPresent()) {
                                return;
                            }
                            View target = game.getView(targetId);
                            boolean isHandStrike = context.isHandDamage()
                                    || combat.declaredStrike(violet.id())
                                            .map(ds -> ds.kind() == StrikeKind.HAND_STRIKE)
                                            .orElse(false);
                            if (isHandStrike && CardRequirements.isVampire().test(game, target)) {
                                int total = combat.optionalInteger(VIOLET_HAND_DAMAGE, 0)
                                        + context.damageAmount();
                                combat.set(VIOLET_HAND_DAMAGE, total);
                                if (total >= 2) {
                                    violet.set(VIOLET_CAP_TARGET, target.id());
                                }
                            }
                        }));
    }

private static TriggerDefinitionBuilder violetTremainPostCombatCapacityTrigger() {
        return TriggerDefinitionBuilder.create("201449:post_combat_capacity_reduction")
                .name("Violet Tremain: -1 Capacity After Combat on 2+ Hand Damage")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(violet -> {
                    if (CryptCardHelpers.opposingCombatant(game, violet, context) == null) {
                        return;
                    }
                    UUID targetId = violet.optionalId(VIOLET_CAP_TARGET).orElse(null);
                    violet.set(VIOLET_CAP_TARGET, (UUID) null);
                    if (targetId != null && game.hasView(targetId)) {
                        View victim = game.getView(targetId);
                        if (victim.isInPlay() && CardRequirements.isVampire().test(game, victim)) {
                            int cap = victim.integerValue(Attributes.CAPACITY, 1).value();
                            victim.set(Attributes.CAPACITY, Math.max(1, cap - 1));
                        }
                    }
                }));
    }

/**
     * Builds the {@code +1} stealth life-steal action of {@code Virgil} ({@code 201451}): steal
     * all of the life from a retainer attached to Virgil (as blood).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder virgilDrainRetainer() {
        return GameActionDefinitionBuilder.create("201451:drain_retainer")
                .name("Virgil: Steal All Life from Attached Retainer (+1 Stealth)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View virgil = action.actingMinion().orElse(null);
                            View ret = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (virgil == null || ret == null || !ret.isInPlay()
                                    || !virgil.id().equals(ret.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                return;
                            }
                            int life = ret.optionalInteger(Attributes.LIFE, 0);
                            if (life > 0) {
                                ret.set(Attributes.LIFE, 0);
                                StandardGameActions.gainBloodCapped(virgil, life);
                            }
                            ret.burn();
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.subject()
                                .map(v -> findAttachedRetainersWithLife(v))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findAttachedRetainersWithLife(subject).isEmpty()));
    }

/**
     * Builds the directed retainer-stealing action of {@code Virgil} ({@code 201451}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder virgilStealRetainer() {
        return GameActionDefinitionBuilder.create("201451:steal_retainer")
                .name("Virgil: Steal a Retainer (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View virgil = action.actingMinion().orElse(null);
                            View host = action.targetMinion().orElse(null);
                            View ret = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (virgil == null || host == null || ret == null || !ret.isInPlay()) {
                                return;
                            }
                            host.detachView(ret);
                            ret.set(Attributes.CONTROLLER, virgil.controllerId());
                            virgil.attachView(ret);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(v -> findMinionsWithRetainers(av.game(), v.id()))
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
                                                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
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
                                && !findMinionsWithRetainers(game, subject.id()).isEmpty()));
    }

/**
     * Builds the slave-freeing action provided by ready {@code Virstania, The Great Mother}
     * ({@code 201454}): any ready slave Gargoyle may remove its slave status and become an
     * Independent vampire as a +1 stealth undirected action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder virstaniaFreeSlaveGargoyleAction() {
        String actionId = "201454:free_slave_gargoyle";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Virstania: Slave Gargoyle Removes Slave Status and Becomes Independent (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(garg -> {
                            garg.set(SLAVE_FREED, true);
                            garg.set(Card.SLAVE_CLAN, (String) null);
                            garg.set(Attributes.SECT, Sect.INDEPENDENT);
                            game.reconcile();
                        })))
                .assignable(allOf(isVampire(), CardRequirements.hasClan("Gargoyle")))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && inPhase(Phase.MINION).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && isReadyAndUnlocked().test(game, subject)
                        && CardRequirements.hasClan("Gargoyle").test(game, subject)
                        && CardRequirements.isSlave().test(game, subject));
    }

private static ActionModifier virstaniaGargoyleBleedBonus() {
        return CryptCardHelpers.actionDefBleedBonus(VIRSTANIA_GARGOYLE_BLEED, 1, false);
    }

/**
     * Builds the +1 bleed directed action provided by ready {@code Virstania, The Great Mother}
     * ({@code 201454}) to non-slave Gargoyles (costs 1 blood).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder virstaniaNonSlaveGargoyleBleed() {
        return GameActionDefinitionBuilder.create(VIRSTANIA_GARGOYLE_BLEED)
                .name("Virstania: Non-Slave Gargoyle Bleed at +1 Bleed (Costs 1 Blood)")
                .action(ActionDefinition.builder(VIRSTANIA_GARGOYLE_BLEED)
                        .bleed()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().ifPresent(garg -> {
                                if (garg.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(garg, 1);
                                }
                            });
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject().map(actor -> {
                            PlayerView ctrl = av.game().view().player(actor.controllerId());
                            if (ctrl == null || ctrl.prey() == null || ctrl.prey().isOusted()) {
                                return List.<UUID>of();
                            }
                            return List.of(ctrl.prey().id());
                        }).orElse(List.of()))
                        .build())
                .assignable(allOf(isVampire(), CardRequirements.hasClan("Gargoyle")))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && inPhase(Phase.MINION).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && isReadyAndUnlocked().test(game, subject)
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && CardRequirements.hasClan("Gargoyle").test(game, subject)
                        && !CardRequirements.isSlave().test(game, subject));
    }

/**
     * Builds the optional once-per-turn post-action unlock ability of {@code Vulture}
     * ({@code 201460}): in the {@link ActionState#POST_ACTION} step after a controlled Anarch
     * successfully equips with a vehicle from hand, unlock that Anarch.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder vulturePostEquipVehicleUnlock() {
        String actionId = "201460:unlock_after_vehicle";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Vulture: Unlock Controlled Anarch After Equipping Vehicle")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(VULTURE_UNLOCK_USED, false)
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
                    View actor = action.actingMinion().orElse(null);
                    if (actor == null
                            || actor.isContested()
                            || !actor.optionalBoolean(Attributes.LOCKED, false)
                            || !subject.id().equals(actor.controllerId())
                            || !hasSect(Sect.ANARCH).test(game, actor)) {
                        return false;
                    }
                    Card resolvedCard = action.sourceCard().flatMap(View::optionalCard)
                            .or(() -> action.optionalCardId().map(game.cards()::byId))
                            .orElse(null);
                    return resolvedCard != null && resolvedCard.isVehicle();
                })
                .evaluate((game, av) -> av.provider().ifPresent(vulture -> game.view().currentAction()
                        .flatMap(ActionView::actingMinion)
                        .ifPresent(actor -> {
                            actor.set(Attributes.LOCKED, false);
                            vulture.set(VULTURE_UNLOCK_USED, true);
                            game.reconcile();
                        })));
    }
}
