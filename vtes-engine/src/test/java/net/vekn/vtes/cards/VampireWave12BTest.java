package net.vekn.vtes.cards;

import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireSpecialRules;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 12B Group 2 Part 2 crypt vampires (33 special-text vampires:
 * {@code 201017}, {@code 201067}, {@code 201079}, {@code 201114}, {@code 201117}, {@code 201139},
 * {@code 201149}, {@code 201153}, {@code 201159}, {@code 201162}, {@code 201171}, {@code 201186},
 * {@code 201208}, {@code 201225}, {@code 201228}, {@code 201229}, {@code 201240}, {@code 201242},
 * {@code 201260}, {@code 201286}, {@code 201288}, {@code 201319}, {@code 201322}, {@code 201337},
 * {@code 201362}, {@code 201400}, {@code 201420}, {@code 201427}, {@code 201428}, {@code 201443},
 * {@code 201444}, {@code 201458}, {@code 201509}).
 */
class VampireWave12BTest {

    private static final String VAMP_VENTRUE = "200669";        // Jan Pieterzoon (Ventrue)
    private static final String VAMP_TREMERE = "200031";        // Aisling Sturbridge (Tremere)
    private static final String VAMP_BRUJAH = "201428";         // Vasilis (Brujah, cap 2)
    private static final String VAMP_NOSFERATU = "200064";      // Amadeo (Nosferatu, cap 3)
    private static final String VAMP_TZIMISCE_YOUNG = "200980"; // Meshenka (Tzimisce, cap 8 < 9)
    private static final String VAMP_LASOMBRA = "200003";       // Aaron Duggan (Lasombra, cap 2)
    private static final String VAMP_MINISTRY = "200777";       // Khalil Anvari (Ministry, cap 3)
    private static final String VAMP_GIOVANNI = "200425";       // Enzo Giovanni (Giovanni, cap 6)
    private static final String VAMP_BISHOP = "200842";         // Lisette Vizquel (Bishop, cap 6)
    private static final String VAMP_PRIMOGEN = "201034";       // Nakova (Primogen, cap 6)

    @Test
    void activeAbilitiesAndCombatEffectsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nu = t.spawnVampire(t.alice(), "201067", 9);
        CardView omaya = t.spawnVampire(t.alice(), "201079", 7);
        CardView petru = t.spawnVampire(t.alice(), "201117", 7);
        CardView radeyah = t.spawnVampire(t.alice(), "201149", 6);
        CardView raful = t.spawnVampire(t.alice(), "201153", 6);
        CardView ramonaAdv = t.spawnVampire(t.alice(), "201159", 4);
        CardView salinger = t.spawnVampire(t.alice(), "201225", 9);
        CardView samantha = t.spawnVampire(t.alice(), "201228", 10);
        CardView sargon = t.spawnVampire(t.alice(), "201240", 5);
        CardView sarrasine = t.spawnVampire(t.alice(), "201242", 7);
        CardView silvia = t.spawnVampire(t.alice(), "201288", 10);
        CardView theo = t.spawnVampire(t.alice(), "201362", 7);
        CardView ublo = t.spawnVampire(t.alice(), "201400", 7);
        CardView victoria = t.spawnVampire(t.alice(), "201443", 5);
        CardView victoriaAsh = t.spawnVampire(t.alice(), "201444", 6);

        // Gangrel ally for Ramona (200399 -> let's use Ramona's own clan vampire: 200234 / 200263 / 200170)
        // 200559 is Banu Haqim; 200170 is Gangrel! Let's verify in game via Ramona's clan or spawn a Gangrel: 200265 / 200314
        CardView bobMinistry = t.spawnVampire(t.bob(), VAMP_MINISTRY, 3);
        CardView bobLasombra = t.spawnVampire(t.bob(), VAMP_LASOMBRA, 2);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_NOSFERATU, 2);
        t.game().reconcile();

        // Nu (201067): cannot use [cel] cards; minion phase burn 1 blood to unlock
        assertThat(VampireSpecialRules.isDisciplineUsageForbidden(t.game(), nu, Disciplines.CELERITY)).isTrue();
        t.enterMinionPhase(t.alice());
        nu.set(Attributes.LOCKED, true);
        int nuBlood = nu.blood();
        t.playAction(t.alice(), "201067:minion_phase_unlock", t.alice(), nu);
        assertThat(nu.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(nu.blood()).isEqualTo(nuBlood - 1);

        // Petru Sipos (201117): D action steal 1 blood from vampire in torpor
        petru.set(Attributes.BLOOD, 5);
        t.playAction(t.alice(), "201117:steal_torpor_blood", petru, petru,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTorpor));
        t.resolveCurrentActionUnblocked();
        assertThat(petru.blood()).isEqualTo(6);
        assertThat(bobTorpor.blood()).isEqualTo(1);

        // Raful al-Zarqa (201153): once/action burn 1 blood for +1 stealth (during block attempt)
        ActionView rafulBleed = t.declareBleed(t.alice(), raful);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobMinistry);
        t.passActionImpulseTo(t.alice());
        int rafulBlood = raful.blood();
        t.playAction(t.alice(), "201153:burn_stealth", raful, raful);
        assertThat(raful.blood()).isEqualTo(rafulBlood - 1);
        assertThat(rafulBleed.stealth()).isEqualTo(1);
        rafulBleed.failCurrentBlock();
        t.resolveCurrentActionUnblocked();

        // Sargon (201240): controller gains the Edge after successful action
        t.game().view().set(Attributes.EDGE_HOLDER, (java.util.UUID) null);
        t.declareBleed(t.alice(), sargon);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).contains(t.alice().id());

        // Victoria Ash (201444): +1 stealth D action lock a younger ready vampire
        t.playAction(t.alice(), "201444:lock_younger_vampire", victoriaAsh, victoriaAsh,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMinistry));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobMinistry.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Radeyah (201149), Salinger (201225), Theo Bell (201362): enter combat D actions
        t.playAction(t.alice(), "201149:enter_combat", radeyah, radeyah,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMinistry));
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        t.playAction(t.alice(), "201225:enter_combat", salinger, salinger,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobLasombra));
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        t.playAction(t.alice(), "201362:enter_combat", theo, theo,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobLasombra));
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Master phase Edge-burn & Ramona [MERGED]: Sarrasine (+1 master action), Victoria (+2 pool), Ramona (+1 pool)
        t.enterMasterPhase(t.alice(), 1);
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.playAction(t.alice(), "201242:burn_edge_master_action", t.alice(), sarrasine);
        assertThat(t.alice().optionalInteger(Attributes.MASTER_ACTIONS, 0)).isEqualTo(2);
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();

        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        int alicePool = t.alice().pool();
        t.playAction(t.alice(), "201443:burn_edge_gain_pool", t.alice(), victoria);
        assertThat(t.alice().pool()).isEqualTo(alicePool + 2);

        ramonaAdv.set(Attributes.MERGED, true);
        int ramBlood = ramonaAdv.blood();
        int poolBeforeRam = t.alice().pool();
        t.playAction(t.alice(), "201159:merged_master_blood_to_pool", t.alice(), ramonaAdv);
        assertThat(ramonaAdv.blood()).isEqualTo(ramBlood - 1);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeRam + 1);

        // Combat passives: Omaya & Ublo-Satha (prevent 1 damage/combat), Silvia (press), Samantha (agg hand)
        CombatView omayaC = t.startStandaloneCombat(omaya, bobLasombra);
        assertThat(omayaC.attachedEffects()).anyMatch(e -> !e.definition().preventionSpecs().isEmpty());
        omayaC.enterEndOfCombat();
        t.finishCombat();

        CombatView ubloC = t.startStandaloneCombat(ublo, bobLasombra);
        assertThat(ubloC.attachedEffects()).anyMatch(e -> !e.definition().preventionSpecs().isEmpty());
        assertThat(CardRequirements.hasDiscipline(Disciplines.FLIGHT).test(t.game(), ublo)).isTrue();
        ubloC.enterEndOfCombat();
        t.finishCombat();

        CombatView silviaC = t.startStandaloneCombat(silvia, bobLasombra);
        silviaC.set(Attributes.COMBAT_STEP, CombatStep.PRESS);
        assertThat(silviaC.availablePressGrants(silvia.id())).isNotEmpty();
        silviaC.enterEndOfCombat();
        t.finishCombat();

        assertThat(samantha.booleanValue(Attributes.AGGRAVATED_HAND_DAMAGE, false).value()).isTrue();
    }

    @Test
    void bleedStealthInterceptBlockAndBloodHuntPassivesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.bob().set(Attributes.POOL, 60);
        CardView muaziz = t.spawnVampire(t.alice(), "201017", 7);
        CardView samat = t.spawnVampire(t.alice(), "201229", 6);
        CardView theo = t.spawnVampire(t.alice(), "201362", 7);
        CardView peter = t.spawnVampire(t.alice(), "201114", 4);
        CardView queenAnne = t.spawnVampire(t.alice(), "201139", 10);
        CardView ranjan = t.spawnVampire(t.alice(), "201162", 5);
        CardView rebekka = t.spawnVampire(t.alice(), "201171", 8);
        CardView sigrid = t.spawnVampire(t.alice(), "201286", 6);
        CardView stravinsky = t.spawnVampire(t.alice(), "201319", 9);
        CardView royce = t.spawnVampire(t.alice(), "201208", 1);
        CardView selaAdv = t.spawnVampire(t.alice(), "201260", 7);
        CardView suhailah = t.spawnVampire(t.alice(), "201322", 9);
        CardView zoe = t.spawnVampire(t.alice(), "201509", 3);
        CardView aliceGiovanni = t.spawnVampire(t.alice(), VAMP_GIOVANNI, 6);
        CardView aliceBrujah = t.spawnVampire(t.alice(), VAMP_BRUJAH, 2); // Vasilis (201428)
        CardView ramonaAdv = t.spawnVampire(t.alice(), "201159", 4);
        CardView aliceGangrel = t.spawnVampire(t.alice(), "200265", 3); // Chandler Hungerford (Gangrel)
        CardView alicePrimogen = t.spawnVampire(t.alice(), VAMP_PRIMOGEN, 6);

        CardView bobVentrue = t.spawnVampire(t.bob(), VAMP_VENTRUE, 7);
        CardView bobTremere = t.spawnVampire(t.bob(), VAMP_TREMERE, 5);
        CardView bobMalk = t.spawnVampire(t.bob(), "201443", 5); // Victoria (Malkavian)
        CardView bobNos = t.spawnVampire(t.bob(), VAMP_NOSFERATU, 3);
        CardView bobTzim = t.spawnVampire(t.bob(), VAMP_TZIMISCE_YOUNG, 8);
        CardView bobBrujah = t.spawnVampire(t.bob(), "201458", 5); // Volker (Brujah Prince of Frankfurt)
        CardView bobUblo = t.spawnVampire(t.bob(), "201400", 7);
        CardView bobBishop = t.spawnVampire(t.bob(), VAMP_BISHOP, 6);
        CardView bobRich = t.spawnVampire(t.bob(), "201186", 4);
        CardView bobSam = t.spawnVampire(t.bob(), "201228", 10);
        CardView bobTalley = t.spawnVampire(t.bob(), "201337", 6);
        CardView bobVaclav = t.spawnVampire(t.bob(), "201420", 6);
        t.game().reconcile();

        // Ramona (ADV) unlock phase: move 1 blood to ready controlled Gangrel
        t.enterUnlockPhase(t.alice());
        aliceGangrel.set(Attributes.BLOOD, 2);
        int ramBefore = ramonaAdv.blood();
        t.playAction(t.alice(), "201159:unlock_move_blood", t.alice(), ramonaAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceGangrel));
        assertThat(ramonaAdv.blood()).isEqualTo(ramBefore - 1);
        assertThat(aliceGangrel.blood()).isEqualTo(3);

        // Blood Hunt prohibitions: Muaziz, Samat, and Theo (with Prince)
        assertThat(StandardGameActions.startBloodHuntReferendum(t.game(), muaziz, t.alice().id(), bobNos)).isNull();
        assertThat(StandardGameActions.startBloodHuntReferendum(t.game(), samat, t.alice().id(), bobNos)).isNull();
        assertThat(StandardGameActions.startBloodHuntReferendum(t.game(), theo, t.alice().id(), bobNos)).isNull(); // Queen Anne (Prince) ready
        assertThat(t.game().view().currentReferendum()).isEmpty();

        // Conditional bleeds
        t.enterMinionPhase(t.alice());
        ActionView a;
        a = t.declareBleed(t.alice(), peter);
        assertThat(a.bleedAmount()).isEqualTo(2); // Bob has Ventrue
        t.resolveCurrentActionUnblocked();

        a = t.declareBleed(t.alice(), queenAnne);
        assertThat(a.bleedAmount()).isEqualTo(3); // base 2 + 1 (Bob has Tremere)
        t.resolveCurrentActionUnblocked();

        a = t.declareBleed(t.alice(), ranjan);
        assertThat(a.bleedAmount()).isEqualTo(2); // Bob has Brujah
        t.resolveCurrentActionUnblocked();

        a = t.declareBleed(t.alice(), rebekka);
        assertThat(a.bleedAmount()).isEqualTo(2); // Bob has Malkavian
        assertThat(a.stealth()).isEqualTo(1);     // Rebekka +1 stealth
        t.resolveCurrentActionUnblocked();

        a = t.declareBleed(t.alice(), sigrid);
        assertThat(a.bleedAmount()).isEqualTo(2); // Bob has Nosferatu
        t.resolveCurrentActionUnblocked();

        a = t.declareBleed(t.alice(), stravinsky);
        assertThat(a.bleedAmount()).isEqualTo(3); // base 2 + 1 (Bob has younger Tzimisce cap 8 < 9)
        // Richard Tauber (201186): -1 intercept vs Tzimisce
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), a, stravinsky, bobRich)).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();

        // Vasilis (201428) ready -> all Giovanni get +1 bleed vs controller of ready Brujah
        a = t.declareBleed(t.alice(), aliceGiovanni);
        assertThat(a.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Ublo-Satha (201400) on Bob -> Brujah (Vasilis) gets +1 bleed vs Bob
        a = t.declareBleed(t.alice(), aliceBrujah);
        assertThat(a.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Royce (-1 bleed stealth), Sela ADV (+1 vs ready bishop), Suhailah (+1 if prey has Prince), Muaziz (+1 stealth)
        a = t.declareBleed(t.alice(), royce);
        assertThat(a.stealth()).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();

        a = t.declareBleed(t.alice(), selaAdv);
        assertThat(a.stealth()).isEqualTo(1); // Bob has ready Bishop
        t.resolveCurrentActionUnblocked();

        a = t.declareBleed(t.alice(), suhailah);
        assertThat(a.stealth()).isEqualTo(1); // Bob (prey) has Volker (Prince)
        t.resolveCurrentActionUnblocked();

        a = t.declareBleed(t.alice(), muaziz);
        assertThat(a.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Zöe (201509): does not get +1 stealth when hunting (0 instead of 1)
        zoe.set(Attributes.BLOOD, 1);
        t.playAction(t.alice(), StandardGameActions.HUNT, zoe, zoe);
        assertThat(t.currentAction().stealth()).isZero();
        t.resolveCurrentActionUnblocked();

        // Samantha (+1 vs Lasombra), Vaclav (+1 vs Gangrel), Volker (cannot block Primogen), Talley (+1 directed at other minion)
        CardView aliceLas = t.spawnVampire(t.alice(), VAMP_LASOMBRA, 2);
        a = t.declareBleed(t.alice(), aliceLas);
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), a, aliceLas, bobSam)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        a = t.declareBleed(t.alice(), aliceGangrel);
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), a, aliceGangrel, bobVaclav)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        a = t.declareBleed(t.alice(), alicePrimogen);
        assertThat(VampireSpecialRules.isBlockingForbidden(t.game(), a, alicePrimogen, bobBrujah)).isTrue();
        t.resolveCurrentActionUnblocked();

        // Talley (+1 intercept when action directed at another minion Bob controls)
        t.playAction(t.alice(), "201362:enter_combat", theo, theo,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVentrue));
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), t.currentAction(), theo, bobTalley)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Vasantasena (201427): +1 stealth bleeding Methuselah controlling no ready titled vampire
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView vasantasena = t2.spawnVampire(t2.alice(), "201427", 9);
        t2.spawnVampire(t2.bob(), VAMP_LASOMBRA, 2); // untitled
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());
        ActionView vBleed = t2.declareBleed(t2.alice(), vasantasena);
        assertThat(vBleed.stealth()).isEqualTo(1);
        t2.resolveCurrentActionUnblocked();

        // Keep references used
        assertThat(bobTremere.isInPlay()).isTrue();
        assertThat(bobMalk.isInPlay()).isTrue();
        assertThat(bobTzim.isInPlay()).isTrue();
        assertThat(bobUblo.isInPlay()).isTrue();
        assertThat(bobBishop.isInPlay()).isTrue();
    }
}
