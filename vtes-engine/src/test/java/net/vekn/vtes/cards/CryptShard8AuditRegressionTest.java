package net.vekn.vtes.cards;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite verifying P0, stub, P1, P2, and systemic engine fixes
 * from the Crypt Shard 8 ({@code CryptCardsHtoI}) 8-point audit.
 */
class CryptShard8AuditRegressionTest {

    private static final String CARD_MAGNUM = "100001";            // .44 Magnum (Weapon)
    private static final String CARD_ARSON = "100094";             // Arson (delayReplacementAfterAction, burnsLocation)
    private static final String CARD_CHARNAS = "100335";           // Charnas the Imp (Demon retainer)
    private static final String CARD_CONTRACT = "100420";          // Contract (Master: Contract)
    private static final String CARD_DEFLECTION = "100518";        // Deflection ([dom] Reaction)
    private static final String CARD_HIDE = "100919";              // Hide (Innocence Power)
    private static final String CARD_KINDRED_COERCION = "101049";  // Kindred Coercion (X blood [dom] Reaction)
    private static final String CARD_LIVING_MANSE = "101114";      // Living Manse (Equipment + Location)
    private static final String CARD_POTENCE = "101424";           // Potence (Master: Discipline)
    private static final String CARD_POWERBASE_MTL = "101439";     // Powerbase: Montreal (Location)
    private static final String CARD_QETU = "101527";              // Qetu the Evil Doer (Mummy Ally)
    private static final String CARD_TELEPATHIC_MISDIR = "101949"; // Telepathic Misdirection ([aus] Reaction)
    private static final String CARD_DOUBLE_DEUCE = "102220";      // Double Deuce (Gangrel Ally, 2 pool)
    private static final String CARD_BONE_SHAMBLER = "102293";     // Bone Shambler (Oblivion Ally)
    private static final String CARD_BLOOD_DOLL = "100199";        // Blood Doll (Master)

    private static final String VAMP_ARIKA = "200135";             // Arika (Camarilla Ventrue Inner Circle)
    private static final String VAMP_GREENSLEEVES = "200536";      // Greensleeves (Sabbat Nosferatu antitribu)
    private static final String VAMP_HAAKON = "200557";            // Haakon Mortensen
    private static final String VAMP_HAGAR = "200560";             // Hagar Stone
    private static final String VAMP_HALIM = "200561";             // Halim Bey
    private static final String VAMP_HANDSOME_DAN = "200563";      // Handsome Dan
    private static final String VAMP_HANNIBAL_ADV = "200566";      // Hannibal (ADV)
    private static final String VAMP_HARDESTADT = "200568";        // Hardestadt
    private static final String VAMP_HAROLD_ZETTLER = "200572";    // Harold Zettler
    private static final String VAMP_HAZIMEL = "200578";           // Hazimel
    private static final String VAMP_HECTOR_TRELANE = "200582";    // Hector Trelane
    private static final String VAMP_HEKTOR = "200584";            // Hektor
    private static final String VAMP_HELEN_FAIRCHILD = "200585";   // Helen Fairchild
    private static final String VAMP_HELENA = "200586";            // Helena
    private static final String VAMP_HELENA_ADV = "200587";        // Helena (ADV)
    private static final String VAMP_HENRI_LAVENANT = "200589";    // Henri Lavenant
    private static final String VAMP_HERBERT_WESTIN = "200591";    // Herbert Westin
    private static final String VAMP_HERMANA_MAYOR = "200592";     // Hermana Hambrienta Mayor
    private static final String VAMP_HERMANA_MENOR = "200593";     // Hermana Hambrienta Menor
    private static final String VAMP_HESHA_G2 = "200594";          // Hesha Ruhadze (G2)
    private static final String VAMP_HILLANVALE = "200598";        // Hillanvale
    private static final String VAMP_THE_HORDE = "200605";         // The Horde
    private static final String VAMP_HOWLER = "200607";            // Howler
    private static final String VAMP_HUANG = "200609";             // Huang, Blood Cultist
    private static final String VAMP_HUITZ = "200611";             // Huitzilopochtli
    private static final String VAMP_HUKROS = "200612";            // Hukros
    private static final String VAMP_HULDU = "201757";             // Huldu, The Desecrator
    private static final String VAMP_HUMO = "200613";              // Humo
    private static final String VAMP_IAN_FORESTAL = "200616";      // Ian Forestal
    private static final String VAMP_IBN_KHALDUN = "200618";       // Ibn Khaldun, Scholar
    private static final String VAMP_ICARUS = "200619";            // Icarus, The Manchurian
    private static final String VAMP_ILIANA = "200626";            // Iliana
    private static final String VAMP_ILONKA = "201673";            // Ilonka
    private static final String VAMP_INEZ = "200632";              // Inez "Nurse216" Villagrande
    private static final String VAMP_INTISAR = "200637";           // Intisar
    private static final String VAMP_INYANGA = "200638";           // Inyanga
    private static final String VAMP_IRENA = "200640";             // Irena (Ravnos)
    private static final String VAMP_ISABEL_GIOVANNI = "200643";   // Isabel Giovanni (Giovanni)
    private static final String VAMP_ISANWAYEN = "200644";         // Isanwayen
    private static final String VAMP_ISOUDA = "200646";            // Isouda de Blaise

    @Test
    void howlerForbidsSelfWeaponsOnlyAndAllowsOpponentWeaponStrikes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView howler = t.spawnVampire(t.alice(), VAMP_HOWLER, 8);
        CardView opp = t.spawnVampire(t.bob(), VAMP_IRENA, 5);

        CardView howlerMagnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        howlerMagnum.moveTo(Region.READY);
        howler.attachView(howlerMagnum);

        CardView oppMagnum = t.spawnHandCard(t.bob(), CARD_MAGNUM);
        oppMagnum.moveTo(Region.READY);
        opp.attachView(oppMagnum);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(howler, opp, CombatStep.DETERMINE_RANGE, t.alice());
        // Howler cannot use .44 Magnum maneuver (selfWeaponsForbidden), but retains her own 200607:maneuver
        assertThat(combat.availableManeuverGrants(howler.id()))
                .anyMatch(g -> "200607:maneuver".equals(g.grant().grantId()))
                .noneMatch(g -> g.sourceId().equals(howlerMagnum.id()));
        // Opponent CAN use .44 Magnum maneuver and weapon strike against Howler (P0 fix)
        assertThat(combat.availableManeuverGrants(opp.id()))
                .anyMatch(g -> g.sourceId().equals(oppMagnum.id()));

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThatThrownBy(() -> t.chooseWeaponStrike(t.alice(), howlerMagnum))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Weapons cannot be used");
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        // Opponent's weapon strike succeeds cleanly!
        t.chooseWeaponStrike(t.bob(), oppMagnum);
        combat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void stubsBatch1HalimHandsomeDanHardestadtHaroldHazimelHectorHektorHelen() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView halim = t.spawnVampire(t.alice(), VAMP_HALIM, 6);
        CardView mummy = t.spawnAlly(t.alice(), CARD_QETU, 3);
        CardView dan = t.spawnVampire(t.alice(), VAMP_HANDSOME_DAN, 5);
        CardView hardestadt = t.spawnVampire(t.alice(), VAMP_HARDESTADT, 11);
        CardView arika = t.spawnVampire(t.bob(), VAMP_ARIKA, 11);
        CardView harold = t.spawnVampire(t.alice(), VAMP_HAROLD_ZETTLER, 9);
        CardView giovanni = t.spawnVampire(t.bob(), VAMP_ISABEL_GIOVANNI, 5);
        CardView hektor = t.spawnVampire(t.alice(), VAMP_HEKTOR, 9);
        CardView horde = t.spawnVampire(t.bob(), VAMP_THE_HORDE, 3);
        CardView helen = t.spawnVampire(t.alice(), VAMP_HELEN_FAIRCHILD, 4);
        CardView magnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView livingManse = t.spawnHandCard(t.alice(), CARD_LIVING_MANSE);
        t.game().reconcile();

        // 200563 Handsome Dan has Flight
        assertThat(CardRequirements.hasDiscipline(Disciplines.FLIGHT).test(t.game(), dan)).isTrue();

        // 200568 Hardestadt forces contesting Ventrue Inner Circle (Arika) to yield in unlock phase
        t.game().checkTitleContest(hardestadt);
        assertThat(arika.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        assertThat(arika.usableGameActions())
                .noneMatch(d -> StandardGameActions.PAY_TITLE_CONTEST.equals(d.id()))
                .anyMatch(d -> StandardGameActions.YIELD_TITLE_CONTEST.equals(d.id()));

        // 200561 Halim Bey grants controlled Mummy +1 stealth
        t.enterMinionPhase(t.alice());
        ActionView mummyBleed = t.declareBleed(t.alice(), mummy);
        assertThat(mummyBleed.stealth()).isGreaterThanOrEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 200585 Helen Fairchild cannot equip non-location equipment, CAN equip equipment-location [LSJ 20050315]
        assertThat(StandardGameActions.handProviderUsable().test(t.game(), magnum, helen)).isFalse();
        assertThat(StandardGameActions.handProviderUsable().test(t.game(), livingManse, helen)).isTrue();

        // 200572 Harold Zettler: Giovanni gets +1 bleed against Harold's controller
        t.enterMinionPhase(t.bob());
        ActionView gioBleed = t.declareBleed(t.bob(), giovanni);
        assertThat(gioBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // 200584 Hektor: Baali gets +1 bleed against Hektor's controller; hand strikes aggravated
        ActionView baaliBleed = t.declareBleed(t.bob(), horde);
        assertThat(baaliBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        CombatView hektorCombat = t.startCombatAtStep(hektor, horde, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(hektorCombat.attachedEffects().stream()
                .anyMatch(eff -> hektor.id().equals(eff.subjectId().orElse(null))
                        && eff.definition().aggravatedHandDamage())).isTrue();
        hektorCombat.enterEndOfCombat();
        t.finishCombat();

        // 200578 Hazimel: non-Ravnos burns 2 blood to announce directed action, Ravnos pays 0
        CardView hazimel = t.spawnVampire(t.bob(), VAMP_HAZIMEL, 11);
        CardView ravnos = t.spawnVampire(t.alice(), VAMP_IRENA, 5);
        CardView nonRavnos = t.spawnVampire(t.alice(), VAMP_HEKTOR, 4);
        t.enterMinionPhase(t.alice());
        ActionView mockDirectedAtHazimel = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.RESCUE)
                .actingMinionId(nonRavnos.id())
                .actingPlayerId(t.alice().id())
                .argument(Attributes.TARGET_MINION, hazimel.id().toString())
                .build();
        mockDirectedAtHazimel.set(Attributes.DIRECTED, true);
        assertThat(ActionModifier.announcementBloodCost(t.game(), mockDirectedAtHazimel, nonRavnos, t.alice().id()))
                .isEqualTo(2);
        assertThat(ActionModifier.announcementBloodCost(t.game(), mockDirectedAtHazimel, ravnos, t.alice().id()))
                .isEqualTo(0);
        t.game().removeEntity(mockDirectedAtHazimel.id());

        // 200582 Hector Trelane: sent to torpor in combat -> burned instead and opponent gains 4 pool
        CardView hector = t.spawnVampire(t.alice(), VAMP_HECTOR_TRELANE, 5);
        int bobPoolBefore = t.bob().pool();
        CombatView hectorCombat = t.startCombatAtStep(hector, giovanni, CombatStep.CHOOSE_STRIKES, t.alice());
        t.game().queue().push(Events.changeMinionRegion(hector.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        t.game().handleAllEvents();
        assertThat(hector.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore + 4);
        hectorCombat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void stubsBatch2HerbertHermanasHeshaG2HordeHukrosHulduHumoIbnIcarusInezInyangaIsanwayenIsouda() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView herbert = t.spawnVampire(t.alice(), VAMP_HERBERT_WESTIN, 5);
        CardView hesha = t.spawnVampire(t.alice(), VAMP_HESHA_G2, 3);
        CardView horde = t.spawnVampire(t.alice(), VAMP_THE_HORDE, 3);
        CardView greensleeves = t.spawnVampire(t.alice(), VAMP_GREENSLEEVES, 7);
        CardView humo = t.spawnVampire(t.alice(), VAMP_HUMO, 6);
        CardView hukros = t.spawnVampire(t.alice(), VAMP_HUKROS, 10);
        CardView huldu = t.spawnVampire(t.alice(), VAMP_HULDU, 8);
        CardView ibn = t.spawnVampire(t.alice(), VAMP_IBN_KHALDUN, 7);
        CardView icarus = t.spawnVampire(t.alice(), VAMP_ICARUS, 7);
        CardView inyanga = t.spawnVampire(t.alice(), VAMP_INYANGA, 9);
        CardView isanwayen = t.spawnVampire(t.alice(), VAMP_ISANWAYEN, 6);
        CardView isouda = t.spawnVampire(t.alice(), VAMP_ISOUDA, 7);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_IRENA, 5);
        for (int i = 0; i < 12; i++) {
            t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView bobHandCard = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // 200592 & 200593 Hermana Mayor & Menor are non-unique and burn 2 blood on influence entry
        CardView mayor1 = t.spawnVampire(t.alice(), VAMP_HERMANA_MAYOR, 4);
        CardView mayor2 = t.spawnVampire(t.bob(), VAMP_HERMANA_MAYOR, 4);
        t.game().checkContest(mayor1);
        t.game().checkContest(mayor2);
        assertThat(mayor1.isContested()).isFalse();
        assertThat(mayor2.isContested()).isFalse();
        CardView menorUnctrl = t.spawnUncontrolled(t.alice(), VAMP_HERMANA_MENOR, 3);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.INFLUENCE);
        t.playAction(t.alice(), StandardGameActions.INFLUENCE_OUT, menorUnctrl, menorUnctrl);
        // Excess blood drains to capacity 2 first [LSJ 20051126], then burns 2 blood -> 0 blood (ready, not burned)
        assertThat(menorUnctrl.region()).isEqualTo(Region.READY);
        assertThat(menorUnctrl.blood()).isEqualTo(0);
        menorUnctrl.set(Attributes.LOCKED, true); // avoid mandatory hunt blocking Hesha's hunt below

        // 200594 Hesha Ruhadze (G2): +1 stealth when hunting and +1 hunt
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, hesha, hesha);
        ActionView hunt = t.currentAction();
        assertThat(hunt.stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(hesha.blood()).isEqualTo(5); // 3 + (1 + 1)

        // 200605 The Horde: usable even in torpor [LSJ 20011022] to give another infernal minion +1 bleed
        horde.moveTo(Region.TORPOR);
        horde.set(Attributes.LOCKED, false);
        CardView infernalActor = t.spawnVampire(t.alice(), VAMP_HUITZ, 10);
        ActionView infBleed = t.declareBleed(t.alice(), infernalActor);
        t.playAction(t.alice(), "200605:boost_infernal_bleed", horde, horde);
        assertThat(horde.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(infBleed.bleedAmount()).isEqualTo(3); // Huitz base 2 + 1 from Horde
        t.resolveCurrentActionUnblocked();

        // 200613 Humo: burns 1 blood to give Greensleeves +1 stealth once per action during block attempt
        ActionView gsBleed = t.declareBleed(t.alice(), greensleeves);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobVamp).passActionImpulse(t.bob());
        t.playAction(t.alice(), "200613:boost_greensleeves_stealth", humo, humo);
        assertThat(humo.blood()).isEqualTo(5);
        assertThat(gsBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 200619 Icarus: successful bleed arms private hand peek visible only to Alice
        ActionView icarusBleed = t.declareBleed(t.alice(), icarus);
        t.resolveCurrentActionUnblocked();
        t.playAction(t.alice(), "200619:peek_bled_hand", t.alice(), icarus);
        var aliceView = ClientStateSerializer.create().project(t.game(), t.alice().id());
        assertThat(aliceView.entities()).anyMatch(e -> e.id().equals(bobHandCard.id()));

        // 200591 Herbert Westin: successful equip arms draw 1 card
        CardView magnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        int handBeforeEquip = t.alice().hand().size();
        t.playCardAction(t.alice(), magnum, 0, herbert);
        t.resolveCurrentActionUnblocked();
        assertThat(herbert.optionalBoolean(Attributes.HERBERT_EQUIP_DRAW_READY, false)).isTrue();
        t.playAction(t.alice(), "200591:draw_after_equip", t.alice(), herbert);
        assertThat(herbert.optionalBoolean(Attributes.HERBERT_EQUIP_DRAW_READY, false)).isFalse();
        assertThat(t.alice().hand().size()).isGreaterThanOrEqualTo(handBeforeEquip);
        // Herbert drew above hand size (8 > 7), opening the mandatory discard-down prompt
        if (t.game().view().currentGameAction().isPresent()) {
            t.provideArg(t.alice(), Attributes.TARGET_CARD, t.alice().hand().getFirst().id());
        }

        // 200612 Hukros: unlock phase moves hand card face-down under Hukros (hidden from Bob, visible & playable for Alice)
        CardView stashed = t.spawnHandCard(t.alice(), CARD_ARSON);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.playAction(t.alice(), "200612:stash_card", t.alice(), hukros, Arg.of(Attributes.TARGET_CARD, stashed.id()));
        assertThat(stashed.optionalBoolean(Attributes.HUKROS_STASHED_CARD, false)).isTrue();
        assertThat(stashed.attachedToId()).contains(hukros.id());
        var bobProj = ClientStateSerializer.create().project(t.game(), t.bob().id());
        assertThat(bobProj.entities().stream().filter(e -> e.id().equals(stashed.id())).findFirst())
                .isPresent()
                .get()
                .extracting(e -> e.cardId())
                .isNull();
        assertThat(StandardGameActions.handProviderUsable().test(t.game(), stashed, hukros)).isTrue();

        // 201757 Huldu: once/combat prevents 1 damage to another controlled combatant
        CombatView hulduCombat = t.startCombatAtStep(hesha, bobVamp, CombatStep.DAMAGE_RESOLUTION, t.alice());
        DamagePacket pkt = DamagePacket.builder()
                .packetId(hulduCombat.nextDamageSequence())
                .targetMinionId(hesha.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobVamp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build();
        hulduCombat.addPendingDamagePacket(pkt);
        t.playAction(t.alice(), "201757:prevent_damage", huldu, huldu);
        assertThat(huldu.blood()).isEqualTo(7);
        assertThat(hulduCombat.pendingDamagePackets().stream()
                .filter(p -> p.packetId() == pkt.packetId()).findFirst().orElseThrow().remaining()).isEqualTo(1);
        hulduCombat.enterEndOfCombat();
        t.finishCombat();

        // 200618 Ibn Khaldun: cannot use [cel], discard phase burn 1 blood to unlock
        assertThat(CardRequirements.hasDiscipline(Disciplines.CELERITY).test(t.game(), ibn)).isFalse();
        ibn.set(Attributes.LOCKED, true);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.DISCARD);
        t.playAction(t.alice(), "200618:discard_unlock", t.alice(), ibn);
        assertThat(ibn.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(ibn.blood()).isEqualTo(6);

        // 200646 Isouda de Blaise: discard phase burn Edge to unlock
        isouda.set(Attributes.LOCKED, true);
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.playAction(t.alice(), "200646:discard_edge_unlock", t.alice(), isouda);
        assertThat(isouda.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();

        // 200644 Isanwayen: master-phase lock for +1 master action; +1 blood torpor rescue cost
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.MASTER);
        int mastersBefore = t.alice().masterActions();
        t.playAction(t.alice(), "200644:lock_master_action", t.alice(), isanwayen);
        assertThat(isanwayen.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().masterActions()).isEqualTo(mastersBefore + 1);
        isanwayen.moveTo(Region.TORPOR);
        assertThat(StandardMinionLifecycleActions.effectiveRescueCost(t.game(), hesha, isanwayen)).isEqualTo(3);

        // 200638 Inyanga: Gangrel ally costs 1 fewer pool
        Card gangrelAlly = t.game().cards().byId(CARD_DOUBLE_DEUCE);
        CardCostCalculator.EffectiveCost allyCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), gangrelAlly, null, GameActionType.ACTION, inyanga, t.alice(), null, 0, 2, 0, 0, 0, 0));
        assertThat(allyCost.poolCost()).isEqualTo(1);

        // 200632 Inez "Nurse216" Villagrande: pre-contest enter-play Innocence power search [LSJ 20080526]
        CardView hideInLib = t.spawnLibraryCard(t.alice(), CARD_HIDE);
        CardView inez = t.spawnUncontrolled(t.alice(), VAMP_INEZ, 3);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.INFLUENCE);
        t.playAction(t.alice(), StandardGameActions.INFLUENCE_OUT, inez, inez);
        assertThat(inez.optionalBoolean(Attributes.INEZ_ENTER_PLAY_PENDING, false)).isTrue();
        t.playAction(t.alice(), "200632:search_innocence_power", t.alice(), inez,
                Arg.of(Attributes.TARGET_CARD, hideInLib.id()));
        assertThat(hideInLib.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hideInLib.attachedToId()).contains(inez.id());
    }

    @Test
    void p1AndP2SystemicFixesHagarHelenaHelenaAdvIanForestalIlianaIlonkaHenriHillanvaleHuangLimits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hillanvale = t.spawnVampire(t.alice(), VAMP_HILLANVALE, 5);
        CardView ianForestal = t.spawnVampire(t.alice(), VAMP_IAN_FORESTAL, 8);
        CardView iliana = t.spawnVampire(t.bob(), VAMP_ILIANA, 7);
        CardView huang = t.spawnVampire(t.alice(), VAMP_HUANG, 1);
        CardView gangrelAntitribu = t.spawnVampire(t.alice(), VAMP_HUKROS, 10);
        CardView huitz = t.spawnVampire(t.alice(), VAMP_HUITZ, 10);
        CardView intisar = t.spawnVampire(t.alice(), VAMP_INTISAR, 8);
        CardView haakon = t.spawnVampire(t.alice(), VAMP_HAAKON, 6);
        CardView hannibalAdv = t.spawnVampire(t.alice(), VAMP_HANNIBAL_ADV, 10);
        t.game().reconcile();

        // 200598 Hillanvale is Independent (NOT Anarch!)
        assertThat(CardRequirements.hasSect(Sect.INDEPENDENT).test(t.game(), hillanvale)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), hillanvale)).isFalse();

        // 200609 Huang: same-controller Gangrel antitribu CANNOT rush own Huang
        t.enterMinionPhase(t.alice());
        assertThat(gangrelAntitribu.usableGameActions())
                .noneMatch(d -> "200609:rushed_by_gangrel_antitribu".equals(d.id()));

        // 200616 Ian Forestal: [LSJ 20011217] cannot meet 2 missing disciplines; 1 Master: Disc -> SUPERIOR & no duplicate
        assertThat(CardRequirements.hasAllDisciplines("ani", "pro").test(t.game(), ianForestal)).isFalse();
        assertThat(CardRequirements.hasAllDisciplines("aus", "ani").test(t.game(), ianForestal)).isTrue();
        assertThat(CardRequirements.hasActualDiscipline("ani").test(t.game(), ianForestal)).isFalse();
        CardView pot1 = t.spawnHandCard(t.alice(), CARD_POTENCE);
        assertThat(StandardMinionLifecycleActions.applyDisciplineMaster(t.game(), ianForestal, pot1, "pot")).isTrue();
        assertThat(CardRequirements.hasSuperiorDiscipline("pot").test(t.game(), ianForestal)).isTrue();
        assertThat(CardRequirements.canReceiveDisciplineMaster("pot").test(t.game(), ianForestal)).isFalse();
        // Does NOT upgrade unrelated inferior discipline to superior!
        ianForestal.set(Disciplines.CELERITY, DisciplineLevel.INFERIOR.toString());
        assertThat(CardRequirements.hasSuperiorDiscipline("cel").test(t.game(), ianForestal)).isFalse();

        // 200626 Iliana: Contract (100420) cannot target Iliana
        CardView contract = t.spawnHandCard(t.alice(), CARD_CONTRACT);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(CardRequirements.canReceiveContract().test(t.game(), iliana)).isFalse();
        assertThat(CardRequirements.canReceiveContract().test(t.game(), huang)).isTrue();
        assertThat(contract.card().id()).isEqualTo(CARD_CONTRACT);

        // 200611 Huitzilopochtli: once per master phase limit
        t.playAction(t.alice(), "200611:burn_pool_master_action", t.alice(), huitz);
        assertThat(t.alice().usableGameActions())
                .noneMatch(d -> "200611:burn_pool_master_action".equals(d.id()));

        // 200637 Intisar & 200557 Haakon: once per unlock phase limits
        CardView unctrlGangrel = t.spawnUncontrolled(t.alice(), VAMP_HUKROS, 0);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.playAction(t.alice(), "200637:unlock_pay_lock", t.alice(), intisar,
                Arg.of(Attributes.TARGET_MINION, iliana.id()));
        assertThat(t.alice().usableGameActions())
                .noneMatch(d -> "200637:unlock_pay_lock".equals(d.id()));
        t.playAction(t.alice(), "200557:unlock_move_blood", t.alice(), haakon,
                Arg.of(Attributes.TARGET_MINION, unctrlGangrel.id()));
        assertThat(t.alice().usableGameActions())
                .noneMatch(d -> "200557:unlock_move_blood".equals(d.id()));

        // 200566 Hannibal (ADV): once per minion phase
        t.enterMinionPhase(t.alice());
        hannibalAdv.set(Attributes.LOCKED, true);
        t.playAction(t.alice(), "200566:burn_to_unlock", t.alice(), hannibalAdv);
        hannibalAdv.set(Attributes.LOCKED, true);
        assertThat(t.alice().usableGameActions())
                .noneMatch(d -> "200566:burn_to_unlock".equals(d.id()));

        // 200586 Helena: woken for [aus] CAN play Telepathic Misdirection, CANNOT play Deflection [dom]
        CardTestHarness tHelena = CardTestHarness.threePlayer();
        CardView helenaAttacker = tHelena.spawnVampire(tHelena.alice(), VAMP_HILLANVALE, 5);
        CardView helena = tHelena.spawnVampire(tHelena.bob(), VAMP_HELENA, 10);
        helena.set(Attributes.LOCKED, true);
        CardView defl = tHelena.spawnHandCard(tHelena.bob(), CARD_DEFLECTION);
        CardView tele = tHelena.spawnHandCard(tHelena.bob(), CARD_TELEPATHIC_MISDIR);
        tHelena.enterMinionPhase(tHelena.alice());
        ActionView bleedAtBob = tHelena.declareBleed(tHelena.alice(), helenaAttacker);
        tHelena.advanceActionTo(ActionState.SELECT_BLOCKERS);
        tHelena.passActionImpulseTo(tHelena.bob());
        tHelena.playAction(tHelena.bob(), "200586:wake_aus", helena, helena);
        assertThat(bleedAtBob.isAwakeForAction(helena.id())).isTrue();
        tHelena.declineBlocks(tHelena.bob());
        tHelena.advanceActionTo(ActionState.BLOCKS_DECLINED);
        tHelena.passActionImpulseTo(tHelena.bob());
        assertThat(bleedAtBob.state()).isEqualTo(ActionState.BLOCKS_DECLINED);
        assertThat(bleedAtBob.impulsePlayerId()).contains(tHelena.bob().id());
        assertThat(bleedAtBob.isAwakeForReaction(helena.id(), List.of("AUS"))).isTrue();
        assertThat(bleedAtBob.isAwakeForReaction(helena.id(), List.of("dom"))).isFalse();
        assertThat(tele.card().gameActions(tHelena.game())
                .anyMatch(d -> d.isAssignable(tHelena.game(), helena) && d.isUsable(tHelena.game(), tele, helena))).isTrue();
        assertThat(defl.card().gameActions(tHelena.game())
                .anyMatch(d -> d.isAssignable(tHelena.game(), helena) && d.isUsable(tHelena.game(), defl, helena))).isFalse();
        tHelena.resolveCurrentActionUnblocked();

        // 200587 Helena (ADV) merged: immune to non-combat Charnas demon damage [LSJ 20010627] & Kindred Coercion X at 0 blood [LSJ 20051117]
        CardView helenaAdv = t.spawnVampire(t.bob(), VAMP_HELENA_ADV, 5);
        helenaAdv.set(Attributes.MERGED, true);
        CardView charnas = t.spawnHandCard(t.bob(), CARD_CHARNAS);
        charnas.moveTo(Region.IN_PLAY);
        helenaAdv.attachView(charnas);
        MinionActionResolvers.inflictNonCombatDamage(t.game(), charnas, helenaAdv, 1, false);
        assertThat(helenaAdv.blood()).isEqualTo(5);

        helenaAdv.set(Attributes.BLOOD, 0);
        CardView kc = t.spawnHandCard(t.bob(), CARD_KINDRED_COERCION);
        CardCostCalculator.EffectiveCost kcCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), kc.card(), kc, GameActionType.REACTION, helenaAdv, t.bob(), null, 0, 0, 3, 0, 0, 0));
        assertThat(kcCost.bloodCost()).isEqualTo(0);

        // 200589 Henri Lavenant: entering combat immediately draws controller from 7 cards to 8 cards
        CardTestHarness tHenri = CardTestHarness.twoPlayer();
        CardView henri = tHenri.spawnVampire(tHenri.alice(), VAMP_HENRI_LAVENANT, 7);
        CardView opp = tHenri.spawnVampire(tHenri.bob(), VAMP_IRENA, 5);
        for (int i = 0; i < 10; i++) {
            tHenri.spawnLibraryCard(tHenri.alice(), CARD_BLOOD_DOLL);
        }
        for (int i = 0; i < 7; i++) {
            tHenri.spawnHandCard(tHenri.alice(), CARD_BLOOD_DOLL);
        }
        assertThat(tHenri.alice().hand()).hasSize(7);
        CombatView henriCombat = tHenri.startCombatAtStep(henri, opp, CombatStep.BEFORE_RANGE, tHenri.alice());
        tHenri.game().handleAllEvents();
        assertThat(tHenri.alice().hand()).hasSize(8);
        henriCombat.enterEndOfCombat();
        tHenri.finishCombat();

        // 200560 Hagar Stone: delay stacks over Arson's delayReplacementAfterAction [LSJ 20070320-1]
        CardTestHarness tHagar = CardTestHarness.twoPlayer();
        CardView hagar = tHagar.spawnVampire(tHagar.alice(), VAMP_HAGAR, 8);
        CardView actor = tHagar.spawnVampire(tHagar.alice(), VAMP_IRENA, 5);
        CardView bobLoc = tHagar.spawnHandCard(tHagar.bob(), CARD_POWERBASE_MTL);
        bobLoc.moveTo(Region.READY);
        for (int i = 0; i < 5; i++) {
            tHagar.spawnLibraryCard(tHagar.alice(), CARD_BLOOD_DOLL);
        }
        for (int i = 0; i < 7; i++) {
            tHagar.spawnHandCard(tHagar.alice(), CARD_BLOOD_DOLL);
        }
        CardView arson = tHagar.spawnHandCard(tHagar.alice(), CARD_ARSON);
        tHagar.enterMinionPhase(tHagar.alice());
        // Hagar Stone grants +1 hand size (7 + 1 = 8).
        assertThat(tHagar.alice().hand()).hasSize(8);
        tHagar.playCardAction(tHagar.alice(), arson, 0, actor, Arg.of(Attributes.TARGET_CARD, bobLoc.id()));
        tHagar.resolveCurrentActionUnblocked();
        // Arson's action ended, but Hagar is still unlocked -> replacement stays delayed (hand stays at 7)!
        assertThat(tHagar.alice().optionalInteger(Attributes.DELAYED_HAGAR_REPLACEMENTS, 0)).isGreaterThanOrEqualTo(1);
        assertThat(tHagar.alice().hand()).hasSize(7);
        // Once Hagar locks and state check runs, delayed replacement releases and Alice draws back to 8!
        hagar.set(Attributes.LOCKED, true);
        tHagar.game().queue().push(Events.checkGameState());
        tHagar.game().handleAllEvents();
        assertThat(tHagar.alice().optionalInteger(Attributes.DELAYED_HAGAR_REPLACEMENTS, 0)).isEqualTo(0);
        assertThat(tHagar.alice().hand()).hasSize(8);

        // 201673 Ilonka: two-step LOOK then PASS lets Bob inspect Alice's hand without discarding
        CardTestHarness tIlonka = CardTestHarness.twoPlayer();
        CardView bleeder = tIlonka.spawnVampire(tIlonka.alice(), VAMP_IRENA, 5);
        CardView ilonka = tIlonka.spawnVampire(tIlonka.bob(), VAMP_ILONKA, 7);
        tIlonka.spawnHandCard(tIlonka.alice(), CARD_BLOOD_DOLL);
        tIlonka.spawnHandCard(tIlonka.alice(), CARD_MAGNUM);
        tIlonka.enterMinionPhase(tIlonka.alice());
        tIlonka.declareBleed(tIlonka.alice(), bleeder);
        tIlonka.resolveCurrentActionUnblocked();
        assertThat(tIlonka.game().view().currentGameAction()).isPresent();
        tIlonka.provideArg(tIlonka.bob(), Attributes.OPTION, "LOOK");
        // Still prompted for optional discard after looking!
        assertThat(tIlonka.game().view().currentGameAction()).isPresent();
        assertThat(ilonka.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(tIlonka.bob().id());
        tIlonka.provideArg(tIlonka.bob(), Attributes.OPTION, "PASS");
        // Hand untouched (2 cards), ability marked used
        assertThat(tIlonka.alice().hand()).hasSize(2);
        assertThat(ilonka.isUsedThisTurn("201673:discard")).isTrue();
    }
}
