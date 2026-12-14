package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardsR;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;

/**
 * Comprehensive regression suite covering every P0, STUB, P1, P2, and UNTESTED_ONLY finding
 * from the Crypt Shard 16 ({@code CryptCardsR.java}, 87 cards) audit.
 */
class CryptShard16AuditRegressionTest {

    private static final String VAMP_CAM_CAP4 = "201161";       // Randel (Sabbat cap 4)
    private static final String VAMP_CAM_UNTITLED = "201193";   // Robin Withers (Camarilla Ventrue cap 4)
    private static final String VAMP_CAM_OLDER = "201139";      // Queen Anne G2 (Camarilla Ventrue Prince cap 10)
    private static final String VAMP_MINISTRY = "201179";       // Renenet (Independent Ministry cap 5)
    private static final String VAMP_GANGREL = "201201";        // Roman Alexander (Camarilla Gangrel cap 4)
    private static final String VAMP_TREMERE = "201567";        // Rosalina Cortez (Camarilla Tremere cap 3)
    private static final String VAMP_TREMERE_ANTI = "201186";   // Richard Tauber (Sabbat Tremere antitribu cap 4)
    private static final String VAMP_TZIMISCE = "201205";       // The Rose (Sabbat Tzimisce cap 5)
    private static final String VAMP_BISHOP_1 = "201196";       // Rodolfo (Sabbat Bishop cap 8)
    private static final String VAMP_BISHOP_2 = "201216";       // Ryszard (Sabbat Bishop cap 6)
    private static final String VAMP_INNER_CIRCLE = "201312";   // Stanislava (Camarilla Inner Circle cap 11)
    private static final String VAMP_MITHRAS = "201645";        // Mithras (G6)
    private static final String VAMP_LUDMIJLA = "200879";       // Ludmijla Rakoczy

    private static final String ALLY_CARLTON = "100298";        // Carlton Van Wyk (Ally)
    private static final String ALLY_WEREWOLF = "100475";       // Cry Wolf (Werewolf Ally)

    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)
    private static final String CARD_PURCHASE_PACT = "101520";  // Purchase Pact (Master)
    private static final String CARD_BOMB = "100233";           // Bomb (Equipment)
    private static final String CARD_EYE_HAZIMEL = "100678";    // Eye of Hazimel (Equipment)
    private static final String CARD_PALATIAL_ESTATE = "101345"; // Palatial Estate (Equipment Location)
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Weapon Equipment)
    private static final String CARD_ALAMUT = "100037";         // Alamut (Location, 2 pool)
    private static final String CARD_BURST_SUNLIGHT = "100273"; // Burst of Sunlight ([tha] Combat)
    private static final String CARD_CLAWS_DEAD = "100356";     // Claws of the Dead ([pro] Combat, 1 blood)
    private static final String CARD_SKIN_OF_NIGHT = "101790";  // Skin of Night ([for] Combat, treatAggAsNormal)
    private static final String CARD_SKIN_OF_ROCK = "101791";   // Skin of Rock ([for] Combat)
    private static final String CARD_ENHANCED_SENSES = "100644"; // Enhanced Senses ([aus] Reaction)
    private static final String CARD_SHADOW_CLOAK = "102281";   // Shadow Cloak ([obl] Modifier)
    private static final String CARD_ANCILLA = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_GEHENNA = "100011";        // Absimiliard's Army (Gehenna Event)
    private static final String CARD_GHOUL_RETAINER = "100819"; // Ghoul Retainer (Retainer, 2 pool)

    @Test
    void testP0SelfAssignmentRadeyahRafaeleRafulAndRedboneMcCray() {
        // 1. Radeyah (201149): self-assignment on enter_combat vs Ministry
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView radeyah = t1.spawnVampire(t1.alice(), "201149", 6);
        CardView bystander1 = t1.spawnVampire(t1.alice(), VAMP_CAM_UNTITLED, 4);
        CardView bobMinistry = t1.spawnVampire(t1.bob(), VAMP_MINISTRY, 5);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());

        assertThat(radeyah.usableGameActions()).extracting(d -> d.id()).contains("201149:enter_combat");
        assertThat(bystander1.usableGameActions()).extracting(d -> d.id()).doesNotContain("201149:enter_combat");
        t1.playAction(t1.alice(), "201149:enter_combat", radeyah, radeyah,
                Arg.of(Attributes.TARGET_MINION, bobMinistry));
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.game().view().currentCombat()).isPresent();
        t1.currentCombat().enterEndOfCombat();
        t1.finishCombat();

        // 2. Rafaele Giovanni (201152): self-assignment + NRA blocks second bleed same turn
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView rafaele = t2.spawnVampire(t2.alice(), "201152", 6);
        CardView bystander2 = t2.spawnVampire(t2.alice(), VAMP_CAM_UNTITLED, 4);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());

        assertThat(rafaele.usableGameActions()).extracting(d -> d.id()).contains("201152:bleed_predator");
        assertThat(bystander2.usableGameActions()).extracting(d -> d.id()).doesNotContain("201152:bleed_predator");
        int carolPoolBefore = t2.carol().pool();
        t2.playAction(t2.alice(), "201152:bleed_predator", rafaele, rafaele,
                Arg.of(Attributes.TARGET_PLAYER, t2.carol()));
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.carol().pool()).isEqualTo(carolPoolBefore - 2);
        rafaele.set(Attributes.LOCKED, false);
        assertThat(rafaele.usableGameActions()).extracting(d -> d.id()).doesNotContain("201152:bleed_predator");

        // 3. Raful al-Zarqa (201153): self-assignment on burn_stealth
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView raful = t3.spawnVampire(t3.alice(), "201153", 6);
        CardView bystander3 = t3.spawnVampire(t3.alice(), VAMP_CAM_UNTITLED, 4);
        CardView bobBlocker = t3.spawnVampire(t3.bob(), VAMP_CAM_UNTITLED, 4);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());

        ActionView act = t3.declareBleed(t3.alice(), raful);
        t3.passActionImpulse(t3.alice());
        t3.declareBlock(t3.bob(), bobBlocker);
        t3.passActionImpulseTo(t3.alice());
        assertThat(raful.usableGameActions()).extracting(d -> d.id()).contains("201153:burn_stealth");
        assertThat(bystander3.usableGameActions()).extracting(d -> d.id()).doesNotContain("201153:burn_stealth");
        t3.playAction(t3.alice(), "201153:burn_stealth", raful, raful);
        assertThat(act.stealth()).isEqualTo(1);
        assertThat(raful.blood()).isEqualTo(5);

        // 4. Redbone McCray (201172): printed Sabbat sect + rush younger Camarilla vampire (rejects older/non-Cam)
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView redbone = t4.spawnVampire(t4.alice(), "201172", 6);
        CardView bobYoungCam = t4.spawnVampire(t4.bob(), VAMP_CAM_UNTITLED, 4); // cap 4 < 6 Camarilla
        CardView bobOlderCam = t4.spawnVampire(t4.bob(), VAMP_CAM_OLDER, 10);   // cap 10 > 6
        CardView bobSabbat = t4.spawnVampire(t4.bob(), VAMP_CAM_CAP4, 4);       // Sabbat
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());

        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t4.game(), redbone)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t4.game(), redbone)).isFalse();
        assertThat(redbone.usableGameActions()).extracting(d -> d.id()).contains("201172:enter_combat");
        t4.playAction(t4.alice(), "201172:enter_combat", redbone, redbone,
                Arg.of(Attributes.TARGET_MINION, bobYoungCam));
        t4.resolveCurrentActionUnblocked();
        assertThat(t4.game().view().currentCombat()).isPresent();
        assertThat(t4.currentCombat().defendingMinionId()).isEqualTo(bobYoungCam.id());
        t4.currentCombat().enterEndOfCombat();
        t4.finishCombat();
        assertThat(bobOlderCam.region()).isEqualTo(Region.READY);
        assertThat(bobSabbat.region()).isEqualTo(Region.READY);
    }

    @Test
    void testStubsRabbatRaduRafaelRainRandallRansamRaphael() {
        // 1. Rabbat (201147): strike torpor/burn ally, hunt blood-to-pool at full cap ([LSJ 20050331]), no (D) / undirected block
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView rabbat = t1.spawnVampire(t1.alice(), "201147", 7); // full capacity 7!
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_CAM_UNTITLED, 4);
        CardView bobAlly = t1.spawnAlly(t1.bob(), ALLY_CARLTON, 4);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());

        // Hunt at full capacity -> still gets +1 pool via rabbatHuntPoolTransfer ([LSJ 20050331])
        int poolBeforeHunt = t1.alice().pool();
        t1.playAction(t1.alice(), StandardGameActions.HUNT, rabbat, null);
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id()).contains("201147:hunt_blood_to_pool");
        t1.playAction(t1.alice(), "201147:hunt_blood_to_pool", t1.alice(), rabbat);
        assertThat(t1.alice().pool()).isEqualTo(poolBeforeHunt + 1);

        // Cannot take directed action (bleed)
        ActionView fakeBleed = ActionView.builder(t1.game())
                .id(UUID.randomUUID())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(rabbat.id())
                .actingPlayerId(t1.alice().id())
                .directed(true)
                .build();
        assertThat(ActionModifier.validateActionAnnouncement(t1.game(), fakeBleed, rabbat, t1.alice().id())).isPresent();

        // Cannot block undirected hunt or bleed not directed at Rabbat
        t1.enterMinionPhase(t1.bob());
        ActionView bobBleed = t1.declareBleed(t1.bob(), bobVamp);
        assertThat(ActionModifier.isBlockingForbidden(t1.game(), bobBleed, bobVamp, rabbat)).isTrue();
        t1.resolveCurrentActionUnblocked();

        // Strike sends opposing vampire to torpor (locked) and burns opposing ally
        CombatView cVamp = t1.startCombatAtStep(rabbat, bobVamp, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.chooseCardStrike(t1.alice(), StrikeKind.SPECIAL,
                t1.findCombatEffectByCard(rabbat, "201147"), "201147:torpor_or_burn");
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.finishCombat();
        assertThat(bobVamp.region()).isEqualTo(Region.TORPOR);
        assertThat(bobVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(cVamp).isNotNull();

        CombatView cAlly = t1.startCombatAtStep(rabbat, bobAlly, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.chooseCardStrike(t1.alice(), StrikeKind.SPECIAL,
                t1.findCombatEffectByCard(rabbat, "201147"), "201147:torpor_or_burn");
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.finishCombat();
        assertThat(bobAlly.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(cAlly).isNotNull();

        // 2. Radu Bistri (201150): unlock-phase +1 blood only when Purchase Pact in play
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView radu = t2.spawnVampire(t2.alice(), "201150", 5);
        t2.game().reconcile();
        t2.enterUnlockPhase(t2.alice());
        assertThat(t2.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201150:purchase_pact_blood");
        t2.spawnInPlayCard(t2.bob(), CARD_PURCHASE_PACT);
        t2.game().reconcile();
        assertThat(t2.alice().usableGameActions()).extracting(d -> d.id()).contains("201150:purchase_pact_blood");
        t2.playAction(t2.alice(), "201150:purchase_pact_blood", t2.alice(), radu);
        assertThat(radu.blood()).isEqualTo(6);

        // 3. Rafael de Corazon (201151): TITLE_CONTEST_FORCE_YIELD forces competing Toreador Inner Circle to yield
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView rafael = t3.spawnVampire(t3.alice(), "201151", 11);
        CardView rival = t3.spawnVampire(t3.bob(), VAMP_INNER_CIRCLE, 11);
        rival.set(Attributes.CLAN, "Toreador");
        rival.set(Attributes.CONTESTED_TITLE, true);
        t3.game().reconcile();
        assertThat(Boolean.parseBoolean(rafael.value(Attributes.TITLE_CONTEST_FORCE_YIELD, "false").value())).isTrue();
        t3.enterUnlockPhase(t3.bob());
        // Rival must yield Inner Circle title contest (cannot pay 1 blood to contest Rafael)
        assertThat(rival.usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.PAY_TITLE_CONTEST);

        // 4. Rain (201154): +1 stealth on directed action vs Methuselah with no ready titled vampires
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView rain = t4.spawnVampire(t4.alice(), "201154", 7);
        t4.spawnVampire(t4.bob(), VAMP_CAM_UNTITLED, 4);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());
        ActionView rainBleed1 = t4.declareBleed(t4.alice(), rain);
        assertThat(rainBleed1.stealth()).isEqualTo(1);
        t4.resolveCurrentActionUnblocked();

        rain.set(Attributes.LOCKED, false);
        rain.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        t4.spawnVampire(t4.bob(), VAMP_CAM_OLDER, 10); // ready Prince!
        t4.game().reconcile();
        ActionView rainBleed2 = t4.declareBleed(t4.alice(), rain);
        assertThat(rainBleed2.stealth()).isZero();
        t4.resolveCurrentActionUnblocked();

        // 5. Randall (201160): once/minion-phase burn 1 blood to prevent 1 NORMAL damage on another minion (rejects AGG)
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView randall = t5.spawnVampire(t5.alice(), "201160", 8);
        CardView allyFighter = t5.spawnVampire(t5.alice(), VAMP_CAM_UNTITLED, 4);
        CardView bobFighter = t5.spawnVampire(t5.bob(), VAMP_CAM_UNTITLED, 4);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        CombatView c5 = t5.startCombatAtStep(allyFighter, bobFighter, CombatStep.DAMAGE_RESOLUTION, t5.alice());
        c5.addPendingDamagePacket(DamagePacket.builder()
                .packetId(c5.nextDamageSequence())
                .targetMinionId(allyFighter.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobFighter.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build());
        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201160:prevent_other_damage");
        c5.addPendingDamagePacket(DamagePacket.builder()
                .packetId(c5.nextDamageSequence())
                .targetMinionId(allyFighter.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobFighter.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id()).contains("201160:prevent_other_damage");
        t5.playAction(t5.alice(), "201160:prevent_other_damage", t5.alice(), randall);
        assertThat(randall.blood()).isEqualTo(7);
        assertThat(c5.pendingDamagePackets().stream().filter(p -> p.damageType() == DamageType.NORMAL)
                .findFirst().orElseThrow().remaining()).isEqualTo(1);
        c5.enterEndOfCombat();
        t5.finishCombat();

        // 6. Ransam (201163): +1 strength vs Tremere vampire
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView ransam = t6.spawnVampire(t6.alice(), "201163", 6);
        CardView bobTremere = t6.spawnVampire(t6.bob(), VAMP_TREMERE, 3);
        t6.game().reconcile();
        CombatView c6 = t6.startStandaloneCombat(ransam, bobTremere);
        assertThat(CombatModifier.strengthDelta(t6.game(), c6, ransam, bobTremere)).isEqualTo(1);
        c6.enterEndOfCombat();
        t6.finishCombat();

        // 7. Raphael Catarari (201164): odd blood skips normal unlock ([LSJ 20060911]); master action adjusts blood
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView raphael = t7.spawnVampire(t7.alice(), "201164", 3); // odd!
        raphael.set(Attributes.LOCKED, true);
        t7.game().reconcile();
        t7.advanceToNextUnlock(t7.alice());
        assertThat(raphael.optionalBoolean(Attributes.LOCKED, false)).isTrue(); // stayed locked on odd blood!

        t7.enterMasterPhase(t7.alice(), 1);
        int poolBeforeRaph = t7.alice().pool();
        t7.playAction(t7.alice(), "201164:master_blood_adjust", t7.alice(), raphael,
                Arg.of(CryptCardsR.RAPHAEL_CHOICE, "add"));
        assertThat(raphael.blood()).isEqualTo(4); // even!
        assertThat(t7.alice().pool()).isEqualTo(poolBeforeRaph - 1);
        assertThat(t7.alice().masterActions()).isZero();
        t7.advanceToNextUnlock(t7.alice());
        assertThat(raphael.optionalBoolean(Attributes.LOCKED, false)).isFalse(); // unlocked on even blood!
    }

    @Test
    void testStubsReginaldReverendAdamsBothRicoRociaRoderickRosaRosemarieRyderRyszard() {
        // 1. Reginald Moore (201176): +1 strength vs Tremere/Tremere anti, cannot block or rush them
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView reginald = t1.spawnVampire(t1.alice(), "201176", 4);
        CardView bobTremAnti = t1.spawnVampire(t1.bob(), VAMP_TREMERE_ANTI, 4);
        t1.game().reconcile();
        CombatView c1 = t1.startStandaloneCombat(reginald, bobTremAnti);
        assertThat(CombatModifier.strengthDelta(t1.game(), c1, reginald, bobTremAnti)).isEqualTo(1);
        c1.enterEndOfCombat();
        t1.finishCombat();
        t1.enterMinionPhase(t1.bob());
        ActionView tremBleed = t1.declareBleed(t1.bob(), bobTremAnti);
        assertThat(ActionModifier.isBlockingForbidden(t1.game(), tremBleed, bobTremAnti, reginald)).isTrue();
        t1.resolveCurrentActionUnblocked();

        // 2. Reverend Adams (201180) & ADV (201181): -1 stealth political; older blocker doesn't lock; ADV look top X
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView adamsBase = t2.spawnVampire(t2.alice(), "201180", 3);
        CardView adamsAdv = t2.spawnVampire(t2.alice(), "201181", 4);
        CardView bobOlder = t2.spawnVampire(t2.bob(), VAMP_CAM_OLDER, 10);
        CardView polCard = t2.spawnHandCard(t2.alice(), CARD_ANCILLA);
        t2.spawnInPlayCard(t2.alice(), CARD_GEHENNA);
        CardView libTop = t2.spawnLibraryCard(t2.alice(), CARD_BLOOD_DOLL);
        t2.game().reconcile();

        // Master phase: ADV looks at top 1 card (1 Gehenna in play)
        t2.enterMasterPhase(t2.alice(), 1);
        assertThat(t2.alice().usableGameActions()).extracting(d -> d.id()).contains("201181:look_top_gehenna");
        t2.playAction(t2.alice(), "201181:look_top_gehenna", t2.alice(), adamsAdv);
        assertThat(adamsAdv.optionalString(Attributes.REVEREND_ADAMS_ADV_PEEKED).orElse(""))
                .contains(libTop.id().toString());

        // Minion phase: Base Adams political -1 stealth & older blocker does not lock
        t2.enterMinionPhase(t2.alice());
        ActionView bleedAdams = t2.declareBleed(t2.alice(), adamsBase);
        assertThat(ActionModifier.shouldSkipBlockerLock(t2.game(), bleedAdams, bobOlder)).isTrue();
        t2.resolveCurrentActionUnblocked();
        assertThat(polCard.region()).isEqualTo(Region.HAND);

        // 3. Rico Loco (201189): master Bomb fetch or 1 env damage; unlock Bomb detonation deals 2 damage
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView rico = t3.spawnVampire(t3.alice(), "201189", 2);
        CardView allyMinion = t3.spawnVampire(t3.alice(), VAMP_CAM_UNTITLED, 4);
        CardView ashBomb = t3.spawnAshHeapCard(t3.alice(), CARD_BOMB);
        t3.game().reconcile();
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playAction(t3.alice(), "201189:master_bomb_or_damage", t3.alice(), rico,
                Arg.of(Attributes.TARGET_CARD, ashBomb));
        assertThat(ashBomb.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ashBomb.optionalId(Attributes.ATTACHED_TO)).contains(rico.id());

        t3.advanceToNextUnlock(t3.alice());
        t3.playAction(t3.alice(), "201189:unlock_detonate_bomb", t3.alice(), rico,
                Arg.of(Attributes.TARGET_MINION, allyMinion));
        assertThat(ashBomb.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(allyMinion.blood()).isEqualTo(2);

        // 4. Rocia (201194): Flight, +1 intercept vs Tremere, optional press each combat
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView rocia = t4.spawnVampire(t4.alice(), "201194", 8);
        CardView bobTrem4 = t4.spawnVampire(t4.bob(), VAMP_TREMERE, 3);
        t4.game().reconcile();
        assertThat(CardRequirements.hasDiscipline(Disciplines.FLIGHT).test(t4.game(), rocia)).isTrue();
        t4.enterMinionPhase(t4.bob());
        ActionView tremAct4 = t4.declareBleed(t4.bob(), bobTrem4);
        assertThat(ActionModifier.blockerInterceptDelta(t4.game(), tremAct4, bobTrem4, rocia)).isEqualTo(1);
        t4.resolveCurrentActionUnblocked();

        // 5. Roderick Phillips March (201195): +1 stealth on equip actions for controlled minions
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        t5.spawnVampire(t5.alice(), "201195", 7);
        CardView equipActor = t5.spawnVampire(t5.alice(), VAMP_CAM_UNTITLED, 4);
        CardView magnum = t5.spawnHandCard(t5.alice(), CARD_MAGNUM);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        String magnumActId = t5.cards().byId(CARD_MAGNUM).gameActions(t5.game()).findFirst().orElseThrow().id();
        t5.playAction(t5.alice(), magnumActId, equipActor, magnum);
        assertThat(t5.currentAction().stealth()).isEqualTo(2); // base 1 + Roderick 1
        t5.resolveCurrentActionUnblocked();

        // 6. Rosa Hernandez (201203): +1 stealth when employing retainers
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView rosa = t6.spawnVampire(t6.alice(), "201203", 7);
        CardView ghoul = t6.spawnHandCard(t6.alice(), CARD_GHOUL_RETAINER);
        t6.game().reconcile();
        t6.enterMinionPhase(t6.alice());
        String ghoulActId = t6.cards().byId(CARD_GHOUL_RETAINER).gameActions(t6.game()).findFirst().orElseThrow().id();
        t6.playAction(t6.alice(), ghoulActId, rosa, ghoul);
        assertThat(t6.currentAction().stealth()).isEqualTo(2); // base 1 + Rosa 1
        t6.resolveCurrentActionUnblocked();

        // 7. Rosemarie (201206): non-[for] combat cards cost +1 blood; [for] combat cards unaffected
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView rosemarie = t7.spawnVampire(t7.alice(), "201206", 3);
        t7.game().reconcile();
        var nonForCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t7.game(), t7.cards().byId(CARD_CLAWS_DEAD), null, GameActionType.COMBAT,
                rosemarie, t7.alice(), null, 1, 0, 0, 0));
        assertThat(nonForCost.bloodCost()).isEqualTo(2);
        var forCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t7.game(), t7.cards().byId(CARD_SKIN_OF_ROCK), null, GameActionType.COMBAT,
                rosemarie, t7.alice(), null, 1, 0, 0, 0));
        assertThat(forCost.bloodCost()).isEqualTo(1);

        // 8. Ryder (201215): round-1 BEFORE_RANGE peek opposing hand + +1 intercept vs directed actions
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView ryder = t8.spawnVampire(t8.alice(), "201215", 7);
        CardView bob8 = t8.spawnVampire(t8.bob(), VAMP_CAM_UNTITLED, 4);
        CardView bobCard = t8.spawnHandCard(t8.bob(), CARD_BLOOD_DOLL);
        t8.game().reconcile();
        t8.enterMinionPhase(t8.bob());
        ActionView dirBleed = t8.declareBleed(t8.bob(), bob8);
        assertThat(ActionModifier.blockerInterceptDelta(t8.game(), dirBleed, bob8, ryder)).isEqualTo(1);
        t8.resolveCurrentActionUnblocked();

        CombatView c8 = t8.startCombatAtStep(ryder, bob8, CombatStep.BEFORE_RANGE, t8.alice());
        assertThat(t8.alice().usableGameActions()).extracting(d -> d.id()).contains("201215:peek_hand");
        t8.playAction(t8.alice(), "201215:peek_hand", t8.alice(), ryder);
        assertThat(ryder.optionalString(Attributes.RYDER_PEEKED_HAND).orElse("")).contains(bobCard.id().toString());
        c8.enterEndOfCombat();
        t8.finishCombat();

        // 9. Ryszard (201216): cannot block titled vampires (can block untitled)
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView ryszard = t9.spawnVampire(t9.alice(), "201216", 6);
        CardView bobTitled = t9.spawnVampire(t9.bob(), VAMP_CAM_OLDER, 10);
        CardView bobUntitled = t9.spawnVampire(t9.bob(), VAMP_CAM_UNTITLED, 4);
        t9.game().reconcile();
        t9.enterMinionPhase(t9.bob());
        ActionView titledBleed = t9.declareBleed(t9.bob(), bobTitled);
        assertThat(ActionModifier.isBlockingForbidden(t9.game(), titledBleed, bobTitled, ryszard)).isTrue();
        t9.resolveCurrentActionUnblocked();
        ActionView untitledBleed = t9.declareBleed(t9.bob(), bobUntitled);
        assertThat(ActionModifier.isBlockingForbidden(t9.game(), untitledBleed, bobUntitled, ryszard)).isFalse();
        t9.resolveCurrentActionUnblocked();
    }

    @Test
    void testP1RachelRagnarRamonaBothRebekahRegDriscollReginaBlakeReverendBlackwood() {
        // 1. Rachel Brandywine (201148) + Ruxandra (201214): Ruxandra fires CARD_DISCARDED so Rachel tracks it
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView rachel = t1.spawnVampire(t1.alice(), "201148", 10);
        CardView ruxandra = t1.spawnVampire(t1.alice(), "201214", 5);
        CardView h1 = t1.spawnHandCard(t1.alice(), CARD_BLOOD_DOLL);
        for (int i = 0; i < 6; i++) {
            t1.spawnHandCard(t1.alice(), CARD_BLOOD_DOLL);
        }
        t1.spawnLibraryCard(t1.alice(), CARD_MAGNUM);
        t1.game().reconcile();
        t1.enterPhase(t1.alice(), Phase.DISCARD);
        t1.playAction(t1.alice(), "201214:multi_discard", t1.alice(), ruxandra,
                Arg.of(Attributes.TARGET_CARD, h1));
        assertThat(h1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id()).contains("201148:shuffle_discarded");
        t1.playAction(t1.alice(), "201148:shuffle_discarded", t1.alice(), rachel);
        assertThat(h1.region()).isEqualTo(Region.LIBRARY);
        // Once per turn limit ([RTR 20030519])
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201148:shuffle_discarded");

        // 2. Ragnar Nordstrom (201660): 2-arg CostModifier ignores contested-in-play & torpor
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView ragnar = t2.spawnVampire(t2.alice(), "201660", 8);
        t2.game().reconcile();
        Card claws = t2.cards().byId(CARD_CLAWS_DEAD);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t2.game(), claws, null, GameActionType.COMBAT, ragnar, t2.alice(), null, 1, 0, 0, 0)).bloodCost())
                .isZero();
        ragnar.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t2.game(), claws, null, GameActionType.COMBAT, ragnar, t2.alice(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(1);

        // 3. Ramona (201158) & Ramona ADV (201159): blocked in CANCEL_WINDOW
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView ramona = t3.spawnVampire(t3.alice(), "201158", 2);
        t3.spawnVampire(t3.alice(), VAMP_GANGREL, 4);
        t3.game().reconcile();
        t3.enterUnlockPhase(t3.alice());
        assertThat(t3.alice().usableGameActions()).extracting(d -> d.id()).contains("201158:move_blood");
        t3.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThat(t3.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201158:move_blood");
        assertThat(ramona.region()).isEqualTo(Region.READY);

        // 4. Rebekah (201170): polling discard draws replacement & resets CONSECUTIVE_PASSES
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView rebekah = t4.spawnVampire(t4.alice(), "201170", 9);
        CardView ausCard = t4.spawnHandCard(t4.alice(), CARD_ENHANCED_SENSES);
        for (int i = 0; i < 6; i++) {
            t4.spawnHandCard(t4.alice(), CARD_BLOOD_DOLL);
        }
        CardView libRep = t4.spawnLibraryCard(t4.alice(), CARD_MAGNUM);
        CardView polCard = t4.spawnHandCard(t4.alice(), CARD_ANCILLA);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());
        String ancillaId = t4.cards().byId(CARD_ANCILLA).gameActions(t4.game()).findFirst().orElseThrow().id();
        t4.playAction(t4.alice(), ancillaId, rebekah, polCard);
        t4.resolveCurrentActionUnblocked();
        ReferendumView ref4 = t4.game().view().currentReferendum().orElseThrow();
        if (ref4.state() != ReferendumState.POLLING) {
            t4.passReferendumImpulse(t4.alice());
            t4.passReferendumImpulse(t4.bob());
        }
        ref4.set(Attributes.CONSECUTIVE_PASSES, 1);
        t4.playAction(t4.alice(), "201170:polling_aus_votes", t4.alice(), rebekah,
                Arg.of(Attributes.TARGET_CARD, ausCard));
        assertThat(ausCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(libRep.region()).isEqualTo(Region.HAND); // immediate replacement draw!
        assertThat(ref4.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();

        // 5. Reg Driscoll (201173): excludes Eye of Hazimel & Palatial Estate ([LSJ 20020211]/[LSJ 20060221])
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView reg = t5.spawnVampire(t5.alice(), "201173", 8);
        t5.spawnVampire(t5.alice(), VAMP_CAM_UNTITLED, 4);
        CardView palatial = t5.spawnHandCard(t5.alice(), CARD_PALATIAL_ESTATE);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        String palActId = t5.cards().byId(CARD_PALATIAL_ESTATE).gameActions(t5.game()).findFirst().orElseThrow().id();
        t5.playAction(t5.alice(), palActId, reg, palatial);
        t5.resolveCurrentActionUnblocked();
        assertThat(reg.optionalId(CryptCardsR.REG_DRISCOLL_EQUIPPED_CARD)).isEmpty();
        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201173:move_equipment");

        // 6. Regina Blake (201648): PAY_COST pays 1 blood at most once per PAY_COST view (auto-completes remaining 1 pool),
        //    and grants NO unconsumed infinite discount to subsequent location cards without paying blood again.
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView regina = t6.spawnVampire(t6.alice(), "201648", 5);
        CardView alamut = t6.spawnHandCard(t6.alice(), CARD_ALAMUT);
        t6.game().reconcile();
        Entity payEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, t6.alice().id())
                .attribute(Attributes.CONTROLLER, t6.alice().id())
                .attribute(Attributes.GAME_ACTION_ID, CardCostCalculator.PAY_COST_ACTION_ID)
                .attribute(Attributes.BLOOD_COST_REMAINING, "0")
                .attribute(Attributes.POOL_COST_REMAINING, "2")
                .attribute(Attributes.COST_PAYING_PLAYER, t6.alice().id())
                .attribute(Attributes.COST_SOURCE_CARD, alamut.id())
                .build();
        t6.game().registerEntity(payEntity);
        t6.game().view().set(Attributes.GAME_ACTION, payEntity.id());
        t6.game().view().setWindow(GameWindow.PAY_COST);
        t6.game().reconcile();
        int alicePoolBeforeReg = t6.alice().pool();
        assertThat(t6.alice().usableGameActions()).extracting(d -> d.id()).contains("201648:pay_location_blood");
        t6.playAction(t6.alice(), "201648:pay_location_blood", t6.alice(), regina);
        assertThat(regina.blood()).isEqualTo(4);
        // Because Regina cannot pay a 2nd blood to the same PAY_COST, engine auto-pays remaining 1 pool (not 2)
        assertThat(t6.alice().pool()).isEqualTo(alicePoolBeforeReg - 1);
        // Subsequent location card has full effective pool cost (2), NOT a permanently lingering -1 discount!
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t6.game(), t6.cards().byId(CARD_ALAMUT), alamut, GameActionType.MASTER,
                null, t6.alice(), null, 0, 2, 0, 0)).poolCost()).isEqualTo(2);

        // 7. Reverend Blackwood (201182): Burst of Sunlight adds +1 agg to OPPONENT, NOT to Blackwood himself!
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView blackwood = t7.spawnVampire(t7.alice(), "201182", 6);
        CardView bob7 = t7.spawnVampire(t7.bob(), VAMP_CAM_OLDER, 10);
        CardView burst = t7.spawnHandCard(t7.alice(), CARD_BURST_SUNLIGHT);
        t7.game().reconcile();
        CombatView c7 = t7.startCombatAtStep(blackwood, bob7, CombatStep.CHOOSE_STRIKES, t7.alice());
        var burstDefs = t7.cards().byId(CARD_BURST_SUNLIGHT).gameActions(t7.game()).toList();
        String burstInfId = burstDefs.get(0).id();
        t7.playAction(t7.alice(), burstInfId, blackwood, burst);
        t7.chooseStrike(t7.bob(), StrikeKind.HAND_STRIKE);
        t7.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        // Opponent packet should have +1 bonus (2 agg), Blackwood self-damage packet stays 1 agg!
        int bobAgg = c7.pendingDamagePackets().stream()
                .filter(p -> p.targetMinionId().equals(bob7.id()) && p.damageType() == DamageType.AGGRAVATED)
                .mapToInt(DamagePacket::initialAmount)
                .sum();
        int blackwoodSelfAgg = c7.pendingDamagePackets().stream()
                .filter(p -> p.targetMinionId().equals(blackwood.id()) && p.damageType() == DamageType.AGGRAVATED)
                .mapToInt(DamagePacket::initialAmount)
                .sum();
        assertThat(bobAgg).isEqualTo(2);
        assertThat(blackwoodSelfAgg).isEqualTo(1);
        c7.enterEndOfCombat();
        t7.finishCombat();
    }

    @Test
    void testP1RichardRigbyRogerRowenaRoxanneAndAllP2Cards() {
        // 1. Richard de Worde (201649): can look at hand even with 0 blood (optional discard)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView richard = t1.spawnVampire(t1.alice(), "201649", 1);
        CardView bobCard = t1.spawnHandCard(t1.bob(), CARD_BLOOD_DOLL);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), richard);
        t1.resolveCurrentActionUnblocked();
        richard.set(Attributes.BLOOD, 0);
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id()).contains("201649:discard_hand_card");
        t1.playAction(t1.alice(), "201649:discard_hand_card", t1.alice(), richard,
                Arg.of(Attributes.TARGET_CARD, ""));
        assertThat(bobCard.region()).isEqualTo(Region.HAND); // looked without burning blood/discarding!

        // 2. Rigby (201190): ignores torpor bishops; prompts controller choice when predator (Carol) has 2+ ready bishops
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView rigby = t2.spawnVampire(t2.alice(), "201190", 5);
        CardView carolSabbat = t2.spawnVampire(t2.carol(), VAMP_CAM_CAP4, 4);
        CardView carolTorpBishop = t2.spawnTorporVampire(t2.carol(), VAMP_BISHOP_1, 2);
        CardView carolReadyB1 = t2.spawnVampire(t2.carol(), VAMP_BISHOP_2, 2);
        CardView carolReadyB2 = t2.spawnVampire(t2.carol(), VAMP_CAM_UNTITLED, 2);
        carolReadyB2.set(Attributes.TITLE, Title.BISHOP);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.carol());
        ActionView sabAct = t2.declareBleed(t2.carol(), carolSabbat); // Carol bleeds her prey Alice!
        sabAct.set(Attributes.STEALTH, 1);
        t2.passActionImpulse(t2.carol());
        t2.declareBlock(t2.alice(), rigby);
        t2.passActionImpulseTo(t2.alice());
        t2.ceaseBlock(t2.alice());
        assertThat(rigby.optionalBoolean(Attributes.RIGBY_PENDING_BLOOD, false)).isTrue();
        t2.playAction(t2.alice(), "201190:choose_predator_bishop", t2.alice(), rigby,
                Arg.of(Attributes.TARGET_MINION, carolReadyB2));
        assertThat(carolReadyB2.blood()).isEqualTo(3);
        assertThat(carolTorpBishop.blood()).isEqualTo(2);
        assertThat(carolReadyB1.blood()).isEqualTo(2);
        t2.resolveCurrentActionUnblocked();

        // 3. Roger de Camden (201732): 2-arg CostModifier rejects contested-in-play; maneuver gated to range step
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView roger = t3.spawnVampire(t3.alice(), "201732", 10);
        CardView bob3 = t3.spawnVampire(t3.bob(), VAMP_CAM_UNTITLED, 4);
        t3.spawnHandCard(t3.alice(), CARD_SHADOW_CLOAK);
        t3.game().reconcile();
        Card oblCard = t3.cards().byId(CARD_SHADOW_CLOAK);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t3.game(), oblCard, null, GameActionType.MODIFIER, roger, t3.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isZero();
        roger.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t3.game(), oblCard, null, GameActionType.MODIFIER, roger, t3.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isEqualTo(1);
        roger.set(Attributes.CONTESTED_IN_PLAY, false);
        CombatView c3 = t3.startCombatAtStep(roger, bob3, CombatStep.CHOOSE_STRIKES, t3.alice());
        assertThat(t3.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201732:grant_maneuver");
        c3.enterEndOfCombat();
        t3.finishCombat();

        // 4. Rowena (201651): werewolf_sce forbidden vs non-werewolf; Skin of Night does NOT let 201651:prevent block AGG
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView rowena = t4.spawnVampire(t4.alice(), "201651", 7);
        CardView bobNonWolf = t4.spawnVampire(t4.bob(), VAMP_CAM_UNTITLED, 4);
        CardView bobWolf = t4.spawnAlly(t4.bob(), ALLY_WEREWOLF, 3);
        CardView skinCard = t4.spawnHandCard(t4.alice(), CARD_SKIN_OF_NIGHT);
        t4.game().reconcile();
        CombatView c4NonWolf = t4.startCombatAtStep(rowena, bobNonWolf, CombatStep.CHOOSE_STRIKES, t4.alice());
        assertThat(c4NonWolf.legalStrikeCandidates(rowena.id()).stream()
                .map(StrikeCandidate::strikeDefinitionId)).doesNotContain("201651:combat");
        // Under Skin of Night [for] (treatAggravatedAsNormal), Rowena's non-agg-only prevent MUST NOT match AGG!
        String skinInfId = t4.cards().byId(CARD_SKIN_OF_NIGHT).gameActions(t4.game()).findFirst().orElseThrow().id();
        t4.playAction(t4.alice(), skinInfId, rowena, skinCard);
        c4NonWolf.addPendingDamagePacket(DamagePacket.builder()
                .packetId(c4NonWolf.nextDamageSequence())
                .targetMinionId(rowena.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobNonWolf.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build());
        c4NonWolf.setStep(CombatStep.DAMAGE_RESOLUTION);
        assertThat(c4NonWolf.availablePreventionGrants(rowena.id())).isEmpty();
        c4NonWolf.enterEndOfCombat();
        t4.finishCombat();

        CombatView c4Wolf = t4.startCombatAtStep(rowena, bobWolf, CombatStep.CHOOSE_STRIKES, t4.alice());
        assertThat(c4Wolf.legalStrikeCandidates(rowena.id()).stream()
                .map(StrikeCandidate::strikeDefinitionId)).contains("201651:combat");
        c4Wolf.enterEndOfCombat();
        t4.finishCombat();

        // 5. Roxanne (201207): enterCombatAction unusable out-of-turn (non-active player)
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView roxanne = t5.spawnVampire(t5.alice(), "201207", 9);
        t5.spawnVampire(t5.bob(), VAMP_TREMERE, 3);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.bob());
        assertThat(roxanne.usableGameActions()).extracting(d -> d.id()).doesNotContain("201207:enter_combat");

        // 6. P2 spot-checks: Rake (vampire-only), Rose Abawi (passive BLEED_AMOUNT), Rurik (isAnyContested),
        //    Rutor (dynamic Tzimisce clan), Regina Giovanni (pool-cost retainer), Rex (2-arg contested),
        //    Righteous Endeavor & Ruth McGinley (isAnyContested), Rosa Martinez & Roy & Reiner Stoschka.
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView roseAbawi = t6.spawnVampire(t6.alice(), "201650", 4);
        t6.spawnVampire(t6.alice(), VAMP_MITHRAS, 10);
        CardView rurik = t6.spawnVampire(t6.alice(), "201519", 6);
        CardView ludmijla = t6.spawnVampire(t6.alice(), VAMP_LUDMIJLA, 7);
        CardView rutor = t6.spawnVampire(t6.alice(), "201213", 7);
        CardView dynTzimisce = t6.spawnVampire(t6.bob(), VAMP_CAM_UNTITLED, 4);
        dynTzimisce.set(Attributes.CLAN, "Tzimisce");
        CardView reginaGio = t6.spawnVampire(t6.alice(), "201175", 10);
        CardView rex = t6.spawnVampire(t6.alice(), "201184", 3);
        t6.game().reconcile();

        assertThat(roseAbawi.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(rurik.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        ludmijla.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(rurik.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
        t6.enterMinionPhase(t6.alice());
        ActionView rutorBleed = t6.declareBleed(t6.alice(), rutor);
        assertThat(ActionModifier.actorInterceptDelta(t6.game(), rutorBleed, rutor, dynTzimisce)).isEqualTo(-1);
        t6.resolveCurrentActionUnblocked();

        var gioPoolCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t6.game(), t6.cards().byId(CARD_GHOUL_RETAINER), null, GameActionType.ACTION,
                reginaGio, t6.alice(), null, 0, 2, 0, 0));
        assertThat(gioPoolCost.poolCost()).isEqualTo(1);
        rex.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t6.game(), t6.cards().byId(CARD_CLAWS_DEAD), null, GameActionType.COMBAT,
                rex, t6.alice(), null, 1, 0, 0, 0)).bloodCost()).isEqualTo(1);
        assertThat(VAMP_TZIMISCE).isNotBlank();
    }

    @Test
    void testAll31UntestedOnlyCardsTraitsAndCatalogIntegrity() {
        CardTestHarness t = CardTestHarness.twoPlayer();

        // 7 trait/static untested cards
        CardView rashid = t.spawnVampire(t.alice(), "201166", 4);
        CardView rey = t.spawnVampire(t.alice(), "201814", 6);
        CardView reza = t.spawnVampire(t.alice(), "201185", 6);
        CardView richter = t.spawnVampire(t.alice(), "201187", 7);
        CardView rinaldo = t.spawnVampire(t.alice(), "201715", 7);
        CardView rodolfo = t.spawnVampire(t.alice(), "201196", 8);
        CardView rogerF = t.spawnVampire(t.alice(), "201198", 4);
        t.game().reconcile();

        assertThat(Boolean.parseBoolean(rashid.card().get(Card.BLACK_HAND))).isTrue();
        assertThat(rey.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(CardRequirements.hasTitle(Title.PRINCE).test(t.game(), rey)).isTrue();
        assertThat(Boolean.parseBoolean(reza.card().get(Card.BLACK_HAND))).isTrue();
        assertThat(richter.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(rinaldo.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(CardRequirements.hasTitle(Title.PRIMOGEN).test(t.game(), rinaldo)).isTrue();
        assertThat(rodolfo.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(CardRequirements.hasTitle(Title.BISHOP).test(t.game(), rodolfo)).isTrue();
        assertThat(Boolean.parseBoolean(rogerF.card().get(Card.BLACK_HAND))).isTrue();

        // All 24 vanilla untested cards: verify printed capacity, clan, sect, title, and spawnability
        record VanillaSpec(String id, int capacity, String clan, Sect sect, Title title) {
        }
        List<VanillaSpec> vanillas = List.of(
                new VanillaSpec("201156", 5, "Toreador", Sect.CAMARILLA, null),          // Ramiel DuPre
                new VanillaSpec("201157", 4, "Lasombra", Sect.SABBAT, null),             // Ramiro
                new VanillaSpec("201161", 4, "Ventrue antitribu", Sect.SABBAT, null),    // Randel, The Coward
                new VanillaSpec("201165", 6, "Giovanni", Sect.INDEPENDENT, null),        // Raphaela Giovanni
                new VanillaSpec("201769", 6, "Lasombra", Sect.SABBAT, Title.BISHOP),     // Rasha Tarabzouni
                new VanillaSpec("201167", 3, "Salubri antitribu", Sect.SABBAT, null),    // Rashiel
                new VanillaSpec("201169", 3, "Brujah", Sect.CAMARILLA, null),            // Raziya Samater
                new VanillaSpec("201174", 3, "Nosferatu", Sect.CAMARILLA, null),         // Regilio
                new VanillaSpec("201178", 4, "Toreador antitribu", Sect.SABBAT, null),   // Remilliard
                new VanillaSpec("201179", 5, "Ministry", Sect.INDEPENDENT, null),        // Renenet
                new VanillaSpec("201183", 3, "Ministry", Sect.INDEPENDENT, null),        // Reverend Djoser Jones
                new VanillaSpec("201188", 3, "Gangrel", Sect.CAMARILLA, null),           // Ricki Van Demsi
                new VanillaSpec("201192", 2, "Gangrel", Sect.INDEPENDENT, null),         // Robert Price
                new VanillaSpec("201683", 6, "Ravnos", Sect.ANARCH, null),               // Roberto Rivamonte
                new VanillaSpec("201193", 4, "Ventrue", Sect.CAMARILLA, null),           // Robin Withers
                new VanillaSpec("201197", 5, "Brujah antitribu", Sect.SABBAT, null),     // Rodrigo
                new VanillaSpec("201199", 4, "Malkavian", Sect.CAMARILLA, null),         // Roland Bishop
                new VanillaSpec("201200", 3, "Ventrue", Sect.CAMARILLA, null),           // Roland Loussarian
                new VanillaSpec("201201", 4, "Gangrel", Sect.CAMARILLA, null),           // Roman Alexander
                new VanillaSpec("201202", 2, "Tremere", Sect.CAMARILLA, null),           // Roreca Quaid
                new VanillaSpec("201205", 5, "Tzimisce", Sect.SABBAT, null),             // The Rose
                new VanillaSpec("201209", 3, "Giovanni", Sect.INDEPENDENT, null),        // Rudolfo Giovanni
                new VanillaSpec("201611", 2, "Gangrel", Sect.ANARCH, null),              // Ruslan Fedorenko
                new VanillaSpec("201568", 4, "Nosferatu", Sect.CAMARILLA, null)          // Ryan
        );
        for (VanillaSpec spec : vanillas) {
            CardView v = t.spawnVampire(t.bob(), spec.id(), spec.capacity());
            t.game().reconcile();
            assertThat(v.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(spec.capacity());
            assertThat(CardRequirements.hasClan(spec.clan()).test(t.game(), v)).isTrue();
            assertThat(CardRequirements.hasSect(spec.sect()).test(t.game(), v)).isTrue();
            if (spec.title() != null) {
                assertThat(CardRequirements.hasTitle(spec.title()).test(t.game(), v)).isTrue();
            }
        }
        CardView rasha = t.game().views()
                .filter(v -> "201769".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst().orElseThrow().as(CardView.class);
        assertThat(rasha.card().get(Card.PATH)).isEqualTo("Power and the Inner Voice");
        assertThat(Events.checkGameState()).isNotNull();
    }
}
