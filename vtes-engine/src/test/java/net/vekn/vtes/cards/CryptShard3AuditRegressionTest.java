package net.vekn.vtes.cards;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardsB;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionLogView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite verifying all systemic, P0, stub, P1, P2, P3, and coverage fixes from
 * the Crypt Shard 3 ({@code CryptCardsB}) 8-point audit.
 */
class CryptShard3AuditRegressionTest {

    private static final String CARD_MAGNUM = "100001";             // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_AMARANTH = "100043";           // Amaranth (Combat)
    private static final String CARD_ARCANE_LIB = "100081";         // Arcane Library (Master: Location, 1 pool)
    private static final String CARD_BARRENS = "100135";            // The Barrens (Master: Location, 0 pool)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String CARD_BUMS_RUSH = "100266";          // Bum's Rush (Action: enter combat)
    private static final String CARD_CONCEALED_WEAPON = "100392";   // Concealed Weapon (Combat)
    private static final String CARD_ELDER_LIBRARY = "100620";      // Elder Library (Unique Master: Location, 1 pool)
    private static final String CARD_FLAMETHROWER = "100742";       // Flamethrower (Equipment, 4 pool)
    private static final String CARD_ANCILLA_EMP = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_HEALING_TOUCH = "100901";      // Healing Touch (Action: rescue [OBE])
    private static final String CARD_PACK_ALPHA = "101342";         // Pack Alpha (Combat: employ retainer)
    private static final String CARD_RAVEN_SPY = "101550";          // Raven Spy (Retainer)
    private static final String CARD_WAR_GHOUL = "102144";          // War Ghoul (Tzimisce-recruited Ally)
    private static final String CARD_IARA = "102382";               // Iara (Malkavian-recruited Ally)
    private static final String CARD_FORTITUDE_MASTER = "100774";   // Fortitude (Master: Discipline)
    private static final String CARD_VAMP_TREMERE = "200068";       // Ambrogino Giovanni / wait: Tremere for AHG -> use 100620 Elder Library (1 pool) + 100081 Arcane Library

    private static final String VAMP_VANILLA_CAP4 = "200002";       // Aaron Bathurst (cap 4, Nosferatu, Camarilla)
    private static final String VAMP_VANILLA_CAP2 = "200003";       // Aaron Duggan (cap 2, Sabbat)
    private static final String VAMP_PRINCE_CAM = "200107";         // Anson (Camarilla Prince, 2 votes)
    private static final String VAMP_TZIMISCE = "200013";           // Adhiambo (Tzimisce, Sabbat)
    private static final String VAMP_GIOVANNI_CAP8 = "200164";      // Baldesar Rossellini (Giovanni, cap 8)
    private static final String VAMP_GIOVANNI_CAP5 = "200113";      // Andrea Giovanni (Giovanni, cap 5)
    private static final String IMBUED_ANNA = "200102";             // Anna "Dictatrix11" Suljic (Imbued, cap 6)

    private static boolean isProvidedUsable(CardTestHarness t, CardView provider, String actionId, PlayerView subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().byId(actionId);
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    @Test
    void p0SelfAbilityReachabilityAndUntestedNonVanillaStats() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bela = t.spawnVampire(t.alice(), "200187", 10);
        CardView bernard = t.spawnVampire(t.alice(), "200191", 5);
        CardView blackAnnis = t.spawnVampire(t.alice(), "200200", 9);
        CardView bulscu = t.spawnVampire(t.alice(), "200226", 8);
        CardView bystander = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP4, 4);

        // Untested non-vanilla Shard 3 cards
        CardView badrAlBudur = t.spawnVampire(t.alice(), "200161", 5);
        CardView bertrand = t.spawnVampire(t.alice(), "200192", 4);
        CardView beth = t.spawnVampire(t.alice(), "200193", 6);
        CardView bianca = t.spawnVampire(t.alice(), "200196", 6);
        CardView bituin = t.spawnVampire(t.alice(), "201525", 6);
        CardView blaise = t.spawnVampire(t.alice(), "200205", 7);
        CardView bloodyMary = t.spawnVampire(t.alice(), "200209", 8);
        CardView bryan = t.spawnVampire(t.alice(), "200225", 7);
        CardView bupe = t.spawnVampire(t.alice(), "200228", 7);
        t.game().reconcile();

        // Self-only abilities MUST be assigned to the vampire itself and NEVER leaked to bystanders
        assertThat(bela.gameActions()).extracting(GameActionDefinition::id).contains("200187:burn_x_votes");
        assertThat(bernard.gameActions()).extracting(GameActionDefinition::id).contains("200191:blood_hunt_small");
        assertThat(blackAnnis.gameActions()).extracting(GameActionDefinition::id).contains("200200:enter_combat");
        assertThat(bulscu.gameActions()).extracting(GameActionDefinition::id).contains("200226:steal_loc_or_equip");

        assertThat(bystander.gameActions()).extracting(GameActionDefinition::id)
                .doesNotContain("200187:burn_x_votes", "200191:blood_hunt_small",
                        "200200:enter_combat", "200226:steal_loc_or_equip");

        // Verify all 9 untested non-vanilla cards' traits/titles/stats
        assertThat(CardRequirements.isBloodCursed().test(t.game(), badrAlBudur)).isTrue();
        assertThat(CardRequirements.isBloodCursed().test(t.game(), bertrand)).isTrue();
        assertThat(beth.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(bianca.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(bituin.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(bituin.optionalString(Attributes.CITY)).contains("Manila");
        assertThat(blaise.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(bloodyMary.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRIMOGEN);
        assertThat(bloodyMary.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(bryan.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(bupe.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
    }

    @Test
    void barbaroDynamicInfernalUnlockAndIndependentNra() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView barbaro = t.spawnVampire(t.alice(), "200166", 5);
        CardView target = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP4, 4);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // [LSJ 20100909]: Barbaro can perform BOTH distinct actions in the same turn
        t.playAction(t.alice(), "200166:change_clan", barbaro, barbaro);
        t.resolveCurrentActionUnblocked();
        assertThat(barbaro.optionalString(Attributes.CLAN)).contains("Tremere antitribu");

        barbaro.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "200166:taint_minion", barbaro, barbaro, Arg.of(Attributes.TARGET_MINION, target));
        t.resolveCurrentActionUnblocked();
        assertThat(target.optionalInteger(CryptCardsB.BARBARO_TAINT_COUNTERS, 0)).isEqualTo(1);

        // Rule 6.2.1: cannot repeat taint_minion on the same turn even if unlocked
        barbaro.set(Attributes.LOCKED, false);
        assertThat(barbaro.usableGameActions()).extracting(GameActionDefinition::id)
                .doesNotContain("200166:taint_minion");

        // Next turn: 2nd taint turns target dynamically infernal and assigns INFERNAL_UNLOCK
        barbaro.set(Attributes.USED_THIS_TURN, (String) null);
        t.playAction(t.alice(), "200166:taint_minion", barbaro, barbaro, Arg.of(Attributes.TARGET_MINION, target));
        t.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.isInfernal().test(t.game(), target)).isTrue();
        assertThat(target.gameActions()).extracting(GameActionDefinition::id)
                .contains(StandardGameActions.INFERNAL_UNLOCK);

        // On Bob's unlock phase, locked target stays locked until Bob pays 1 pool via INFERNAL_UNLOCK
        target.set(Attributes.LOCKED, true);
        t.enterPhase(t.bob(), Phase.UNLOCK);
        assertThat(target.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        int bobPoolBefore = t.bob().pool();
        assertThat(target.usableGameActions()).extracting(GameActionDefinition::id)
                .contains(StandardGameActions.INFERNAL_UNLOCK);
        t.playAction(t.bob(), StandardGameActions.INFERNAL_UNLOCK, target, target);
        assertThat(target.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
    }

    @Test
    void belaKardozaBernardAndBruceDeGuyReferendumAbilities() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bruce = t.spawnVampire(t.alice(), "200222", 10);
        CardView bela = t.spawnVampire(t.alice(), "200187", 10);
        CardView bernard = t.spawnVampire(t.alice(), "200191", 5);
        CardView camPrince = t.spawnVampire(t.bob(), VAMP_PRINCE_CAM, 8);
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP4, 4);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.game().reconcile();

        // Bruce de Guy (200222) MUST be Sabbat (not Camarilla)
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t.game(), bruce)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), bruce)).isFalse();

        // Bruce announces Ancilla Empowerment and burns 1 blood to prevent Camarilla vampires from casting votes/ballots
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), bruce, ancilla);
        assertThat(isProvidedUsable(t, bruce, "200222:block_camarilla_votes", t.alice())).isTrue();
        t.playAction(t.alice(), "200222:block_camarilla_votes", t.alice(), bruce);
        assertThat(bruce.blood()).isEqualTo(9);

        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        // Camarilla Prince has 0 votes during Bruce's referendum, while Sabbat Bruce has his 3 Cardinal votes
        assertThat(ref.availableVotesForMinion(camPrince)).isZero();
        assertThat(ref.availableVotesForMinion(bruce)).isEqualTo(3);

        // Bela Kardoza: burn X blood for +X votes once per referendum ([ANK 20220705])
        assertThat(bela.usableGameActions()).extracting(GameActionDefinition::id)
                .contains("200187:burn_x_votes");
        t.playAction(t.alice(), "200187:burn_x_votes", bela, bela, Arg.of(Attributes.AMOUNT, "2"));
        assertThat(bela.blood()).isEqualTo(8);
        assertThat(ref.availableVotesForMinion(bela)).isEqualTo(2);
        // Second activation in same referendum is forbidden
        assertThat(bela.usableGameActions()).extracting(GameActionDefinition::id)
                .doesNotContain("200187:burn_x_votes");

        t.castVotes(t.alice(), bruce, VoteSide.FOR, 3);
        while (t.game().view().currentReferendum().isPresent()) {
            UUID imp = t.currentReferendum().impulsePlayerId().orElseThrow();
            t.passReferendumImpulse(imp.equals(t.alice().id()) ? t.alice() : t.bob());
        }
        t.resolveCurrentActionUnblocked();

        // Bernard, the Scourge (200191): respects CANNOT_CALL_BLOOD_HUNT ([LSJ 20100129])
        bernard.set(Attributes.CANNOT_CALL_BLOOD_HUNT, true);
        assertThat(bernard.usableGameActions()).extracting(GameActionDefinition::id)
                .doesNotContain("200191:blood_hunt_small");
        bernard.set(Attributes.CANNOT_CALL_BLOOD_HUNT, (String) null);

        // Bernard chooses target in terms and respects BLOOD_HUNT_TORPOR_INSTEAD_OF_BURN
        bobSmall.set(Attributes.BLOOD_HUNT_TORPOR_INSTEAD_OF_BURN, true);
        t.playAction(t.alice(), "200191:blood_hunt_small", bernard, bernard);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobSmall.id());
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), bruce, VoteSide.FOR, 3);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(bobSmall.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.TORPOR);

        // Bernard NRA: cannot repeat on same turn even if unlocked
        bernard.set(Attributes.LOCKED, false);
        assertThat(bernard.usableGameActions()).extracting(GameActionDefinition::id)
                .doesNotContain("200191:blood_hunt_small");
    }

    @Test
    void baldesarBeatriceBenedictAndBulscuAdvStubImplementations() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView baldesar = t.spawnVampire(t.alice(), "200164", 8);
        CardView beatrice = t.spawnAlly(t.alice(), "200181", 3);
        CardView otherImbued = t.spawnAlly(t.alice(), IMBUED_ANNA, 1);
        CardView benedict = t.spawnVampire(t.alice(), "200189", 6);
        CardView bobOlderGio = t.spawnVampire(t.bob(), VAMP_GIOVANNI_CAP8, 8);
        CardView bobYoungerGio = t.spawnVampire(t.bob(), VAMP_GIOVANNI_CAP5, 5);
        CardView bulscuAdv = t.spawnVampire(t.alice(), "200227", 8);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_BARRENS);
        CardView elderLib1 = t.spawnHandCard(t.alice(), CARD_ELDER_LIBRARY);
        CardView arcaneLib = t.spawnHandCard(t.alice(), CARD_ARCANE_LIB);
        // Spawn a ready Tremere so Arcane Library is playable
        t.spawnVampire(t.alice(), "200148", 5);
        t.game().reconcile();

        // 1. Béatrice "Oracle171" Tremblay (200181): +1 bleed & mandatory unlock-phase 1 unpreventable damage
        assertThat(beatrice.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        // Temporarily move baldesar to torpor so Alice's oldest ready Giovanni is Benedict (cap 6)
        baldesar.moveTo(Region.TORPOR);
        t.game().reconcile();

        t.enterPhase(t.alice(), Phase.UNLOCK);
        assertThat(isProvidedUsable(t, beatrice, "200181:unlock_damage", t.alice())).isTrue();
        t.playAction(t.alice(), "200181:unlock_damage", t.alice(), beatrice,
                Arg.of(Attributes.TARGET_MINION, otherImbued));
        assertThat(otherImbued.optionalInteger(Attributes.LIFE, 0)).isZero();
        assertThat(otherImbued.optionalEnum(Attributes.REGION, Region.class, null))
                .isEqualTo(Region.INCAPACITATED);

        // 2. Benedict Giovanni, Agent (200189): older Giovanni steals him during controller's unlock phase
        assertThat(bobYoungerGio.usableGameActions()).extracting(GameActionDefinition::id)
                .doesNotContain("200189:steal_benedict");
        assertThat(bobOlderGio.usableGameActions()).extracting(GameActionDefinition::id)
                .contains("200189:steal_benedict");
        t.playAction(t.bob(), "200189:steal_benedict", bobOlderGio, benedict);
        assertThat(bobOlderGio.blood()).isEqualTo(7);
        assertThat(benedict.controllerId()).isEqualTo(t.bob().id());

        // Benedict cannot block undirected actions (e.g., Hunt)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, bulscuAdv, bulscuAdv);
        ActionView hunt = t.currentAction();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), hunt, bulscuAdv, benedict)).isTrue();
        t.resolveCurrentActionUnblocked();

        // 3. Baldesar Rossellini (200164): once each turn -1 pool on location/equipment when ready
        baldesar.moveTo(Region.READY);
        t.game().reconcile();
        t.enterPhase(t.alice(), Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 2);
        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), elderLib1); // printed 1 pool -> discounted to 0 pool
        assertThat(t.alice().pool()).isEqualTo(poolBefore);
        t.playMaster(t.alice(), arcaneLib); // 2nd location same turn -> full 2 pool (discount already spent!)
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);

        // 4. Bulscu (ADV) (200227): +1 stealth on actions directed at a location or equipment
        t.enterMinionPhase(t.alice());
        bulscuAdv.set(Attributes.LOCKED, false);
        ActionView locAction = ActionView.builder(t.game())
                .actionDefinitionId("200226:steal_loc_or_equip")
                .actingMinionId(bulscuAdv.id())
                .actingPlayerId(t.alice().id())
                .directed(true)
                .baseStealth(0)
                .argument(Attributes.TARGET_CARD, bobLoc.id())
                .build();
        assertThat(locAction.stealth()).isEqualTo(1);
        ActionView undirectedAction = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.HUNT)
                .actingMinionId(bulscuAdv.id())
                .actingPlayerId(t.alice().id())
                .directed(false)
                .baseStealth(0)
                .build();
        assertThat(undirectedAction.stealth()).isZero();
    }

    @Test
    void byzarBurnReplacementAllFiveRulings() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView byzar = t.spawnVampire(t.alice(), "200229", 5);
        CardView magnum = t.spawnInPlayCard(t.alice(), CARD_MAGNUM);
        byzar.attachView(magnum);
        CardView diablerist = t.spawnVampire(t.bob(), VAMP_PRINCE_CAM, 8);
        CardView amaranth1 = t.spawnHandCard(t.bob(), CARD_AMARANTH);
        CardView amaranth2 = t.spawnHandCard(t.bob(), CARD_AMARANTH);
        t.game().reconcile();

        // 1. Direct burn replaces with +1 burn counter + torpor, preserving attached equipment ([LSJ 20091217])
        byzar.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        assertThat(byzar.optionalInteger(Attributes.BYZAR_BURN_COUNTERS, 0)).isEqualTo(1);
        assertThat(byzar.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.TORPOR);
        assertThat(magnum.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(magnum.attachedToId()).contains(byzar.id());

        // 2. Diablerie attempt against Byzar is unsuccessful: blood & equipment stay, no Blood Hunt ([LSJ 20100228])
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.DIABLERIE, diablerist, diablerist,
                Arg.of(Attributes.TARGET_MINION, byzar));
        t.resolveCurrentActionUnblocked();
        assertThat(byzar.optionalInteger(Attributes.BYZAR_BURN_COUNTERS, 0)).isEqualTo(2);
        assertThat(byzar.blood()).isEqualTo(5);
        assertThat(magnum.attachedToId()).contains(byzar.id());
        assertThat(t.game().view().currentReferendum()).isEmpty();

        // 3. 3rd burn counter removes Byzar from the game
        byzar.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        assertThat(byzar.optionalInteger(Attributes.BYZAR_BURN_COUNTERS, 0)).isEqualTo(3);
        assertThat(byzar.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);

        // 4. Contested Byzar burns normally without replacement ([LSJ 20100423])
        CardView contestedByzar = t.spawnVampire(t.alice(), "200229", 5);
        contestedByzar.set(Attributes.CONTESTED, true);
        contestedByzar.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        assertThat(contestedByzar.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 5. In-combat Amaranth against Byzar adds 1 burn counter, keeps him going to torpor, allows 2nd Amaranth ([ANK 20210424])
        CardView byzarCombat = t.spawnVampire(t.alice(), "200229", 5);
        diablerist.set(Attributes.LOCKED, false);
        t.game().reconcile();
        CombatView combat = t.startCombatAtStep(diablerist, byzarCombat, CombatStep.END_OF_ROUND, t.bob());
        combat.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                byzarCombat.id(), Region.TORPOR, net.vekn.vtes.enums.RegionChangeCause.UNMENDED_DAMAGE));
        t.playFirstUsableAction(t.bob(), diablerist, amaranth1);
        assertThat(byzarCombat.optionalInteger(Attributes.BYZAR_BURN_COUNTERS, 0)).isEqualTo(1);
        assertThat(combat.isGoingToTorpor(byzarCombat.id())).isTrue();
        assertThat(combat.optionalId(Attributes.AMARANTH_BLOOD_HUNT_DIABLERIST)).isEmpty();
        combat.passImpulse(t.alice().id());
        t.playFirstUsableAction(t.bob(), diablerist, amaranth2);
        assertThat(byzarCombat.optionalInteger(Attributes.BYZAR_BURN_COUNTERS, 0)).isEqualTo(2);
    }

    @Test
    void babaYagaBajazetBakrBaronAndBaronDieudonneFixes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView baba = t.spawnVampire(t.alice(), "200157", 11);
        CardView bajazet = t.spawnVampire(t.alice(), "200162", 6);
        CardView bakr = t.spawnVampire(t.alice(), "200163", 8);
        CardView theBaron = t.spawnVampire(t.alice(), "200167", 9);
        CardView dieudonne = t.spawnVampire(t.alice(), "200168", 9);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_GIOVANNI_CAP8, 8);
        CardView bobSecretCard = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        CardView packAlpha = t.spawnHandCard(t.alice(), CARD_PACK_ALPHA);
        CardView ravenSpy = t.spawnHandCard(t.alice(), CARD_RAVEN_SPY);
        CardView bumsRush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.game().reconcile();

        // 1. The Baron (200167): public ActionLogView detail MUST NOT leak Bob's private hand card names
        t.enterPhase(t.alice(), Phase.UNLOCK);
        t.playAction(t.alice(), "200167:look_at_giovanni_hands", t.alice(), theBaron);
        List<ActionLogView> allLogs = t.game().views()
                .filter(ActionLogView.class::isInstance)
                .map(ActionLogView.class::cast)
                .toList();
        assertThat(allLogs).isNotEmpty();
        assertThat(allLogs).allSatisfy(l -> assertThat(l.detail().orElse("")).doesNotContain("Blood Doll"));
        assertThat(theBaron.optionalString(CryptCardsB.BARON_REVEALED_PLAYERS).orElse(""))
                .contains(t.bob().id().toString());

        // 2. Baba Yaga (200157): Pack Alpha employ unlocks her ([PIB 20150105-2]) & agg hand strike usable after both strikes chosen ([RTR 19960112])
        t.enterMinionPhase(t.alice());
        baba.set(Attributes.LOCKED, true);
        CombatView babaCombat = t.startCombatAtStep(baba, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        t.playFirstUsableAction(t.alice(), baba, packAlpha, Arg.of(Attributes.TARGET_CARD, ravenSpy));
        assertThat(isProvidedUsable(t, baba, "200157:recruit_employ_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "200157:recruit_employ_unlock", t.alice(), baba);
        assertThat(baba.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        babaCombat.enterEndOfCombat();
        t.finishCombat();

        // [RTR 19960112]: Bajazet can activate aggravated hand strikes AFTER both strikes are chosen
        CombatView bajCombat = t.startCombatAtStep(bajazet, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        bajCombat.chooseStrike(t.alice().id(), StrikeKind.HAND_STRIKE, null, null, null, false, false);
        bajCombat.chooseStrike(t.bob().id(), StrikeKind.HAND_STRIKE, null, null, null, false, false);
        assertThat(bajCombat.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        assertThat(isProvidedUsable(t, bajazet, "200162:agg_hand_strike", t.alice())).isTrue();
        t.playAction(t.alice(), "200162:agg_hand_strike", t.alice(), bajazet);
        assertThat(bajCombat.handStrikeDamageType(bajazet.id())).isEqualTo(DamageType.AGGRAVATED);
        bajCombat.passImpulse(t.alice().id());
        t.finishCombat();

        // 3. Bakr (200163): if blood drops to 0 before resolution, enter_combat fizzles without starting combat
        CardView bobTarget2 = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP4, 4);
        t.game().reconcile();
        bakr.set(Attributes.BLOOD, 1);
        t.playAction(t.alice(), "200163:enter_combat", bakr, bakr, Arg.of(Attributes.TARGET_MINION, bobTarget2));
        bakr.set(Attributes.BLOOD, 0);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isEmpty();
        bakr.set(Attributes.BLOOD, 1); // avoid mandatory hunt in minion phase below

        // 4. Baron Dieudonne (200168): POST_ACTION opens after a successful enter-combat action
        t.playFirstUsableAction(t.alice(), dieudonne, bumsRush, Arg.of(Attributes.TARGET_MINION, bobTarget2));
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();
        assertThat(t.game().view().currentAction()).isPresent();
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);
        assertThat(isProvidedUsable(t, dieudonne, "200168:unlock", t.alice())).isTrue();
        int dieuBloodBefore = dieudonne.blood();
        t.playAction(t.alice(), "200168:unlock", t.alice(), dieudonne);
        assertThat(dieudonne.blood()).isEqualTo(dieuBloodBefore - 1);
        assertThat(dieudonne.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void bronwenLimitedDodgeBossCallihanNegativeInterceptAndRescueBan() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bronwen = t.spawnVampire(t.alice(), "200220", 10);
        CardView bossBase = t.spawnVampire(t.alice(), "200212", 5);
        CardView torporVamp = t.spawnVampire(t.alice(), VAMP_VANILLA_CAP4, 4);
        torporVamp.moveTo(Region.TORPOR);
        CardView healingTouch = t.spawnHandCard(t.alice(), CARD_HEALING_TOUCH);
        CardView bossAdv = t.spawnVampire(t.bob(), "200213", 5);
        CardView sabbatActor = t.spawnVampire(t.alice(), VAMP_VANILLA_CAP2, 2);
        t.game().reconcile();

        // 1. Bronwen (200220): innate dodge is strictly once per combat
        CombatView combat = t.startCombatAtStep(bronwen, bossAdv, CombatStep.CHOOSE_STRIKES, t.alice());
        var dodgeCand = combat.legalStrikeCandidates(bronwen.id()).stream()
                .filter(c -> c.kind() == StrikeKind.DODGE)
                .findFirst()
                .orElseThrow();
        combat.chooseStrike(t.alice().id(), StrikeKind.DODGE, null, dodgeCand.sourceCardId(),
                dodgeCand.strikeDefinitionId(), false, false);
        combat.chooseStrike(t.bob().id(), StrikeKind.HAND_STRIKE, null, null, null, false, false);
        // Round 2: Bronwen no longer has her innate dodge available
        combat.set(Attributes.COMBAT_STEP, CombatStep.CHOOSE_STRIKES);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        assertThat(combat.legalStrikeCandidates(bronwen.id()))
                .noneMatch(c -> c.kind() == StrikeKind.DODGE);
        assertThatThrownBy(() -> combat.chooseStrike(t.alice().id(), StrikeKind.DODGE, null,
                dodgeCand.sourceCardId(), dodgeCand.strikeDefinitionId(), false, false))
                .isInstanceOf(RuntimeException.class);
        combat.enterEndOfCombat();
        t.finishCombat();

        // 2. Boss Callihan (ADV) (200213): 0-intercept Boss Callihan ADV has -1 intercept vs 0-stealth Sabbat
        t.enterMinionPhase(t.alice());
        ActionView sabBleed = t.declareBleed(t.alice(), sabbatActor);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), bossAdv);
        assertThat(sabBleed.intercept()).isEqualTo(-1);
        assertThat(sabBleed.intercept()).isLessThan(sabBleed.stealth());
        t.resolveCurrentActionUnblocked();

        // 3. Boss Callihan (base) (200212): cannot perform card-based rescue (Healing Touch [OBE]) either
        assertThat(bossBase.usableGameActions()).extracting(GameActionDefinition::id)
                .doesNotContain(StandardGameActions.RESCUE);
        assertThat(t.game().cards().byId(CARD_HEALING_TOUCH).gameActions(t.game())
                .anyMatch(def -> ActionModifier.actionDefinitionProhibitionReason(t.game(), bossBase, def.id())
                        .isPresent())).isTrue();
    }

    @Test
    void blackAnnisBeastBindusaraBoleslawAndBlackCatFixes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView blackAnnis = t.spawnVampire(t.alice(), "200200", 1);
        CardView beast = t.spawnVampire(t.alice(), "200179", 7);
        CardView bindusara = t.spawnVampire(t.alice(), "200199", 7);
        CardView boleslaw = t.spawnVampire(t.alice(), "201528", 6);
        CardView blackCat = t.spawnVampire(t.bob(), "200201", 5);
        CardView bulscu = t.spawnVampire(t.alice(), "200226", 8);
        CardView bobFlamethrower = t.spawnInPlayCard(t.bob(), CARD_FLAMETHROWER);
        blackCat.attachView(bobFlamethrower);
        CardView bumsRush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        CardView concealed = t.spawnHandCard(t.alice(), CARD_CONCEALED_WEAPON);
        CardView magnumInHand = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView boleslawCopyInCrypt = t.spawnCryptCard(t.alice(), "201528");
        t.game().reconcile();

        // 1. Black Annis (200200): 1 blood is enough for a 0-blood Bleed (costs 1) -> succeeds and spends 1 blood
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), blackAnnis);
        t.resolveCurrentActionUnblocked();
        assertThat(blackAnnis.blood()).isZero();

        // 2. Beast (200179): cannotHaveEquipmentOrRetainers blocks transfers, Concealed Weapon, & CombatView
        assertThat(beast.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()).isTrue();
        LibraryCardSupport.transferEquipmentOrRetainer(t.game(), bobFlamethrower, beast);
        assertThat(bobFlamethrower.attachedToId()).contains(blackCat.id());
        CombatView beastCombat = t.startCombatAtStep(beast, blackCat, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(beastCombat.isEquipmentForbidden(beast.id())).isTrue();
        assertThat(t.game().cards().byId(CARD_CONCEALED_WEAPON).gameActions(t.game())
                .noneMatch(ga -> ga.isUsable(t.game(), concealed, beast))).isTrue();
        beastCombat.enterEndOfCombat();
        t.finishCombat();

        // 3. Black Cat (200201) + Bulscu (200226) ([RTR 19941109]): Flamethrower (4 pool) costs 3 on Black Cat -> Bulscu can steal!
        assertThat(CardCostCalculator.effectiveEquipmentPoolCost(t.game(), bobFlamethrower)).isEqualTo(3);
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.playAction(t.alice(), "200226:steal_loc_or_equip", bulscu, bulscu,
                Arg.of(Attributes.TARGET_CARD, bobFlamethrower));
        t.resolveCurrentActionUnblocked();
        assertThat(bobFlamethrower.attachedToId()).contains(bulscu.id());
        // Once transferred off Black Cat, Flamethrower reverts to 4 pool!
        assertThat(CardCostCalculator.effectiveEquipmentPoolCost(t.game(), bobFlamethrower)).isEqualTo(4);
        // Bulscu NRA: cannot repeat steal on same turn
        bulscu.set(Attributes.LOCKED, false);
        assertThat(bulscu.usableGameActions()).extracting(GameActionDefinition::id)
                .doesNotContain("200226:steal_loc_or_equip");

        // 4. Bindusara (200199): attaches Elder Library to controller (+1 hand size), contests duplicates, & enforces NRA
        while (t.alice().hand().size() < t.alice().handSize()) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView elderLibInDeck = t.spawnLibraryCard(t.alice(), CARD_ELDER_LIBRARY);
        t.alice().reconcile();
        assertThat(elderLibInDeck.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.LIBRARY);
        int handSizeBefore = t.alice().handSize();
        t.playAction(t.alice(), "200199:search_library_master", bindusara, bindusara,
                Arg.of(Attributes.TARGET_CARD, elderLibInDeck));
        t.resolveCurrentActionUnblocked();
        assertThat(elderLibInDeck.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(elderLibInDeck.attachedToId()).contains(t.alice().id());
        assertThat(t.alice().handSize()).isEqualTo(handSizeBefore + 1);
        bindusara.set(Attributes.LOCKED, false);
        assertThat(bindusara.usableGameActions()).extracting(GameActionDefinition::id)
                .doesNotContain("200199:search_library_master");

        // 5. Bolesław Gutowski (201528): [ANK 20231031] revealing Bolesław when stealth is NOT needed grants 0 stealth;
        //    non-Bolesław +1 strength expires at ACTION_END (not EOT)
        ActionView bAct = t.declareBleed(t.alice(), boleslaw);
        t.playAction(t.alice(), "201528:reveal_crypt", boleslaw, null);
        assertThat(bAct.stealth()).isZero();
        t.resolveCurrentActionUnblocked();

        // Replace crypt with non-Bolesław and test ACTION_END expiry
        boleslawCopyInCrypt.moveTo(Region.REMOVED);
        t.spawnCryptCard(t.alice(), VAMP_VANILLA_CAP4);
        t.alice().reconcile();
        boleslaw.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.HUNT, boleslaw, boleslaw);
        t.playAction(t.alice(), "201528:reveal_crypt", boleslaw, null);
        assertThat(boleslaw.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(boleslaw.optionalBoolean(Attributes.BOLESLAW_STRENGTH_BONUS, false)).isFalse();
        assertThat(boleslaw.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
    }

    @Test
    void basirBatshevaBeckettBenjaminRoseBezBlytheBretBranimiraAndBrunhildeFixes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView basir = t.spawnVampire(t.alice(), "200175", 1);
        CardView batshevaBase = t.spawnVampire(t.alice(), "200176", 6);
        CardView batshevaAdvUnctrl = t.spawnCryptCard(t.alice(), "200177");
        CardView blythe = t.spawnVampire(t.alice(), "200210", 3);
        CardView benjamin = t.spawnVampire(t.alice(), "200190", 7);
        CardView branimira = t.spawnVampire(t.alice(), "201667", 6);
        CardView brunhildeBase = t.spawnVampire(t.alice(), "200223", 8);
        CardView brunhildeAdvCard = t.spawnCryptCard(t.alice(), "200224");
        CardView warGhoul = t.spawnAlly(t.bob(), CARD_WAR_GHOUL, 3);
        CardView iara = t.spawnAlly(t.bob(), CARD_IARA, 2);
        CardView tzimisce = t.spawnVampire(t.bob(), VAMP_TZIMISCE, 5);
        CardView fortMaster = t.spawnHandCard(t.bob(), CARD_FORTITUDE_MASTER);
        t.game().reconcile();

        // 1. Basir (200175): declarative CANNOT_PLAY_REACTION_CARDS; does NOT gain blood from opponent's Master Discipline
        assertThat(TimedMinionRestrictions.hasRestriction(basir, MinionRestriction.CANNOT_PLAY_REACTION_CARDS)).isTrue();
        basir.set(Attributes.BLOOD, 0);
        t.enterPhase(t.bob(), Phase.MASTER);
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.playMaster(t.bob(), fortMaster, Arg.of(Attributes.TARGET_MINION, basir));
        assertThat(basir.blood()).isZero();
        basir.set(Attributes.BLOOD, 1); // avoid mandatory hunt in Alice's minion phase below

        // 2. Clan checks ignore Allies (War Ghoul / Iara), and merged Batsheva doesn't double-count vs Tzimisce
        CombatView blytheVsIara = t.startStandaloneCombat(blythe, iara);
        assertThat(blytheVsIara.effectiveStrength(blythe.id())).isEqualTo(1);
        blytheVsIara.enterEndOfCombat();
        t.finishCombat();

        CombatView batVsWarGhoul = t.startStandaloneCombat(batshevaBase, warGhoul);
        assertThat(batVsWarGhoul.effectiveStrength(batshevaBase.id())).isEqualTo(1);
        batVsWarGhoul.enterEndOfCombat();
        t.finishCombat();

        StandardMinionLifecycleActions.performVampireMerge(t.game(), batshevaBase, batshevaAdvUnctrl);
        CombatView mergedBatVsTzimisce = t.startStandaloneCombat(batshevaBase, tzimisce);
        // Base 1 + merged +1 + Tzimisce +1 = 3 (NOT 4!)
        assertThat(mergedBatVsTzimisce.effectiveStrength(batshevaBase.id())).isEqualTo(3);
        mergedBatVsTzimisce.enterEndOfCombat();
        t.finishCombat();

        // 3. Benjamin Rose (200190): city "Washington, D.C.", increments base HAND_SIZE without baking auras
        assertThat(benjamin.optionalString(Attributes.CITY)).contains("Washington, D.C.");
        t.alice().set(Attributes.TEMP_HAND_SIZE_EOT, -2); // temporary -2 aura
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200190:political", benjamin, benjamin);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), benjamin, VoteSide.FOR, 2);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(t.alice().optionalInteger(Attributes.HAND_SIZE, 7)).isEqualTo(8);

        // 4. Branimira (201667): +1 intercept only when READY (0 in torpor)
        t.alice().set(Attributes.POOL, 9);
        assertThat(branimira.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        branimira.moveTo(Region.TORPOR);
        assertThat(branimira.integerValue(Attributes.INTERCEPT, 0).value()).isZero();

        // 5. Brunhilde (ADV) (200224): real merge changes base Independent -> Anarch ([ANK 20180524])
        brunhildeBase.set(Attributes.SECT, Sect.INDEPENDENT.name());
        StandardMinionLifecycleActions.performVampireMerge(t.game(), brunhildeBase, brunhildeAdvCard);
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), brunhildeBase)).isTrue();
    }
}
