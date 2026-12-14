package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 11A Group 2 crypt vampires (20 special-text Group 2 vampires:
 * {@code 200014}, {@code 200031}, {@code 200033}, {@code 200035}, {@code 200049}, {@code 200063},
 * {@code 200064}, {@code 200069}, {@code 200070}, {@code 200074}, {@code 200079}, {@code 200082},
 * {@code 200090}, {@code 200091}, {@code 200092}, {@code 200096}, {@code 200100}, {@code 200112},
 * {@code 200117}, {@code 200150}).
 */
class VampireWave11ATest {

    private static final String CARD_TREMERE_LOC = "100015";        // Academic Hunting Ground (Tremere Location)
    private static final String CARD_ANCILLA_EMP = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String CARD_CHILL_OBLIVION = "100341";     // Chill of Oblivion ([nec] Action)
    private static final String CARD_FLEETNESS = "100747";          // Fleetness ([cel] Action, 1 blood)
    private static final String CARD_SIDESLIP = "101779";           // Sideslip ([cel] Strike)
    private static final String VAMP_TOREADOR_SMALL = "200080";     // Andre LeRoux (Toreador, cap 3)
    private static final String VAMP_TREMERE_SMALL = "200210";      // Blythe Candeleria (Tremere, cap 3)
    private static final String VAMP_SABBAT = "200246";             // Carmen (Sabbat, cap 5)
    private static final String VAMP_PRINCE = "200753";             // Karen Suadela (Camarilla Prince, cap 7)

    @Test
    void adonaiAislingAkramAlAshradAlexandraAlvaroAndAuroraWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aurora = t.spawnVampire(t.alice(), "200150", 6);
        CardView adonai = t.spawnVampire(t.alice(), "200014", 7);
        CardView aisling = t.spawnVampire(t.alice(), "200031", 5);
        CardView akram = t.spawnVampire(t.alice(), "200033", 8);
        CardView alAshrad = t.spawnVampire(t.alice(), "200035", 9);
        CardView alexandra = t.spawnVampire(t.alice(), "200049", 11);
        CardView alvaro = t.spawnVampire(t.alice(), "200063", 3);
        CardView aliceToreador = t.spawnVampire(t.alice(), VAMP_TOREADOR_SMALL, 3);
        CardView aliceAncilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);

        CardView bobTremereSmall = t.spawnVampire(t.bob(), VAMP_TREMERE_SMALL, 3);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView bobTremereLoc = t.spawnInPlayCard(t.bob(), CARD_TREMERE_LOC);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Adonai (200014): Sabbat; +1 strength vs Tremere; D action enter combat with another Methuselah's Camarilla vampire
        assertThat(adonai.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        t.playAction(t.alice(), "200014:enter_combat_camarilla", adonai, adonai,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTremereSmall));
        t.resolveCurrentActionUnblocked();
        CombatView adonaiCombat = t.currentCombat();
        assertThat(adonaiCombat.effectiveStrength(adonai.id())).isEqualTo(2);
        adonaiCombat.enterEndOfCombat();
        t.finishCombat();

        // Aurora Van Brande, Paladin (200150): innate strike: 1R damage at long range
        CombatView auroraCombat = t.startCombatAtStep(aurora, bobPrince, CombatStep.CHOOSE_STRIKES, t.alice());
        auroraCombat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        int bobPrinceBefore = bobPrince.blood();
        t.chooseStrikeDefinition(t.alice(), StrikeKind.SPECIAL, "200150:combat");
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobPrince.blood()).isEqualTo(bobPrinceBefore - 1);
        auroraCombat.enterEndOfCombat();
        t.finishCombat();

        // Aisling Sturbridge (200031): younger Tremere cannot block Aisling (older Camarilla non-Tremere can)
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, aisling, bobTremereSmall)).isTrue();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, aisling, bobPrince)).isFalse();

        // Akram (200033): once/turn after completing combat, if both ready, burn 1 blood for rematch combat
        CombatView akramCombat1 = t.startStandaloneCombat(akram, bobPrince);
        akramCombat1.enterEndOfCombat();
        t.finishCombat();
        int akramBloodBefore = akram.blood();
        assertThat(isProvidedUsable(t, akram, "200033:rematch_combat", t.alice())).isTrue();
        t.playAction(t.alice(), "200033:rematch_combat", t.alice(), akram);
        assertThat(akram.blood()).isEqualTo(akramBloodBefore - 1);
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        assertThat(isProvidedUsable(t, akram, "200033:rematch_combat", t.alice())).isFalse();

        // Al-Ashrad (200035): D action costing 2 blood burns a location requiring a clan
        int alAshradBloodBefore = alAshrad.blood();
        t.playAction(t.alice(), "200035:burn_clan_location", alAshrad, alAshrad,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobTremereLoc));
        t.resolveCurrentActionUnblocked();
        t.pushAndHandle(Events.checkGameState());
        assertThat(alAshrad.blood()).isEqualTo(alAshradBloodBefore - 2);
        assertThat(bobTremereLoc.region()).isEqualTo(Region.ASH_HEAP);

        // Alexandra (200049): once during controller's turn lock or unlock another ready Toreador
        assertThat(aliceToreador.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(isProvidedUsable(t, alexandra, "200049:lock_or_unlock_toreador", t.alice())).isTrue();
        t.playAction(t.alice(), "200049:lock_or_unlock_toreador", t.alice(), alexandra,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceToreador));
        assertThat(aliceToreador.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(isProvidedUsable(t, alexandra, "200049:lock_or_unlock_toreador", t.alice())).isFalse();

        // Alvaro (200063): after political action resolves, if abstained (even in torpor), gain 2 blood
        alvaro.moveTo(Region.TORPOR);
        t.game().reconcile();
        t.playFirstUsableAction(t.alice(), alexandra, aliceAncilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(isProvidedUsable(t, alvaro, "200063:abstain_gain_blood", t.alice())).isTrue();
        t.playAction(t.alice(), "200063:abstain_gain_blood", t.alice(), alvaro);
        assertThat(alvaro.blood()).isEqualTo(5); // 3 + 2 in torpor!
    }

    @Test
    void amadeoAmbroginoAdvMoncadaAmisaAnatoleAndreaAndAngelaDeckerWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView amadeo = t.spawnVampire(t.alice(), "200064", 4);
        CardView ambroginoAdv = t.spawnVampire(t.alice(), "200069", 5);
        CardView moncada = t.spawnVampire(t.alice(), "200070", 10);
        CardView aliceLasombra = t.spawnVampire(t.alice(), "200063", 9);
        CardView amisa = t.spawnVampire(t.alice(), "200074", 8);
        CardView anatole = t.spawnVampire(t.alice(), "200079", 8);
        CardView andrea = t.spawnVampire(t.alice(), "200082", 7);
        CardView angelaDecker = t.spawnVampire(t.alice(), "200090", 1);

        CardView aliceChill = t.spawnHandCard(t.alice(), CARD_CHILL_OBLIVION);
        for (int i = 0; i < 7; i++) {
            CardView c = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
            c.moveTo(Region.ASH_HEAP);
        }
        for (int i = 0; i < 6; i++) {
            t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        }

        CardView bobCap8 = t.spawnVampire(t.bob(), "200033", 8); // Akram (cap 8)
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        t.game().reconcile();

        // Ambrogino Giovanni (ADV) (200069): unlock phase remove 7 cards from ash heap to gain 2 blood; MERGED +1 stealth
        t.enterPhase(t.alice(), Phase.UNLOCK);
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
            t.alice().reconcile();
        }
        assertThat(isProvidedUsable(t, ambroginoAdv, "200069:unlock_remove_ash", t.alice())).isTrue();
        String sevenAshIds = String.join(",",
                t.alice().ashHeap().stream().limit(7).map(c -> c.id().toString()).toList());
        t.playAction(t.alice(), "200069:unlock_remove_ash", t.alice(), ambroginoAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, sevenAshIds));
        assertThat(ambroginoAdv.blood()).isEqualTo(7);
        assertThat(t.alice().ashHeap()).isEmpty();

        // Anatole (200079): master phase look at & shuffle top 5 cards of library (+1 intercept)
        t.enterMasterPhase(t.alice(), 1);
        assertThat(anatole.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(isProvidedUsable(t, anatole, "200079:master_shuffle_top5", t.alice())).isTrue();
        t.playAction(t.alice(), "200079:master_shuffle_top5", t.alice(), anatole);
        assertThat(isProvidedUsable(t, anatole, "200079:master_shuffle_top5", t.alice())).isFalse();
        assertThat(t.alice().library()).hasSize(6);

        // Amadeo (200064): +1 hunt (gains 2 blood instead of 1)
        t.enterMinionPhase(t.alice());
        int amadeoBefore = amadeo.blood();
        t.playAction(t.alice(), StandardGameActions.HUNT, amadeo, amadeo);
        t.resolveCurrentActionUnblocked();
        assertThat(amadeo.blood()).isEqualTo(amadeoBefore + 2);

        // Ambrogino (ADV) [MERGED] +1 stealth
        ambroginoAdv.set(Attributes.MERGED, true);
        t.declareBleed(t.alice(), ambroginoAdv);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Andrea Giovanni (200082): +1 stealth during actions requiring Necromancy [nec]
        t.playFirstUsableAction(t.alice(), andrea, aliceChill);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Amisa (200074): D action locks a ready vampire with capacity 8 or more
        t.playAction(t.alice(), "200074:lock_cap8", amisa, amisa,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobCap8));
        t.resolveCurrentActionUnblocked();
        assertThat(bobCap8.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Ambrosio Luis Monçada (200070): cannot block; discard phase unlock another Lasombra; directed actions cost +1 pool
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, bobSabbat, moncada)).isTrue();
        aliceLasombra.set(Attributes.LOCKED, true);
        t.enterDiscardPhase(t.alice());
        assertThat(isProvidedUsable(t, moncada, "200070:discard_unlock_lasombra", t.alice())).isTrue();
        t.playAction(t.alice(), "200070:discard_unlock_lasombra", t.alice(), moncada,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceLasombra));
        assertThat(aliceLasombra.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Bob directs an action (Amisa's lock_cap8? Or Bob's Adonai/directed action -> use Monçada as target of Bob's Amisa or rescue?
        // Use Bob's Amisa locking Monçada (cap 10 >= 8) to verify Bob pays 1 extra pool!)
        CardView bobAmisa = t.spawnVampire(t.bob(), "200074", 8);
        t.game().reconcile();
        t.enterMinionPhase(t.bob());
        int bobPoolBeforeMoncada = t.bob().pool();
        t.playAction(t.bob(), "200074:lock_cap8", bobAmisa, bobAmisa,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, moncada));
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBeforeMoncada - 1);

        // Angela Decker (200090): after burned in combat, controller burns 2 pool
        int alicePoolBeforeBurn = t.alice().pool();
        CombatView angelaCombat = t.startStandaloneCombat(bobSabbat, angelaDecker);
        angelaDecker.burn(Region.ASH_HEAP);
        t.pushAndHandle(Events.checkGameState());
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeBurn - 2);
        angelaCombat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void angelaPrestonAngelicaAnisaAnklaAntoinetteAndAntonioWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView angelaPreston = t.spawnVampire(t.alice(), "200091", 5);
        CardView angelica = t.spawnVampire(t.alice(), "200092", 10);
        CardView anisa = t.spawnVampire(t.alice(), "200096", 8);
        CardView ankla = t.spawnVampire(t.alice(), "200100", 9);
        CardView antoinette = t.spawnVampire(t.alice(), "200112", 1);
        CardView antonio = t.spawnVampire(t.alice(), "200117", 9);

        CardView aliceMaster1 = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView aliceMaster2 = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView aliceFleetness = t.spawnHandCard(t.alice(), CARD_FLEETNESS);
        CardView aliceSideslip = t.spawnHandCard(t.alice(), CARD_SIDESLIP);
        CardView aliceAncilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);

        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_TREMERE_SMALL, 3);
        t.game().reconcile();

        // Angela Preston (200091): +1 blood to attempt to block an older vampire + influence phase lock to unlock another vampire
        assertThat(ActionModifier.blockAttemptBloodCost(t.game(), null, bobPrince, angelaPreston))
                .isEqualTo(1);
        assertThat(ActionModifier.blockAttemptBloodCost(t.game(), null, bobSmall, angelaPreston))
                .isZero();

        t.enterMinionPhase(t.alice());
        anisa.set(Attributes.LOCKED, true);
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        assertThat(isProvidedUsable(t, angelaPreston, "200091:influence_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "200091:influence_unlock", t.alice(), angelaPreston,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, anisa));
        assertThat(angelaPreston.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(anisa.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Anisa Marianna Lopez (200096): D action costing 1 pool burns predator/prey vampire with capacity < 4
        t.enterMinionPhase(t.alice());
        int alicePoolBeforeAnisa = t.alice().pool();
        t.playAction(t.alice(), "200096:burn_small_vamp", anisa, anisa,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSmall));
        t.resolveCurrentActionUnblocked();
        t.pushAndHandle(Events.checkGameState());
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeAnisa - 1);
        assertThat(bobSmall.region()).isEqualTo(Region.ASH_HEAP);

        // Ankla Hotep (200100): rescuing from torpor costs -2 blood + 1 optional press each combat
        assertThat(StandardGameActions.effectiveRescueCost(t.game(), anisa, ankla)).isEqualTo(0);
        CombatView anklaCombat = t.startCombatAtStep(ankla, bobPrince, CombatStep.PRESS, t.alice());
        t.pressFromEffect(t.alice(), "200100:combat", "200100:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(anklaCombat.round()).isEqualTo(2);
        anklaCombat.enterEndOfCombat();
        t.finishCombat();

        // Antoinette DuChamp (200112): [cel] action cards and strike cards cost +1 blood
        CardCostCalculator.EffectiveCost celActionCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), aliceFleetness.card(), aliceFleetness, GameActionType.ACTION,
                        antoinette, t.alice(), null, 1, 0, 0, 0));
        CardCostCalculator.EffectiveCost celStrikeCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), aliceSideslip.card(), aliceSideslip, GameActionType.COMBAT,
                        antoinette, t.alice(), null, 0, 0, 0, 0));
        assertThat(celActionCost.bloodCost()).isEqualTo(2);
        assertThat(celStrikeCost.bloodCost()).isEqualTo(1);

        // Antonio Delgado (200117): after his political action passes, may unlock during discard phase
        t.playFirstUsableAction(t.alice(), antonio, aliceAncilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(antonio.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.enterDiscardPhase(t.alice());
        assertThat(isProvidedUsable(t, antonio, "200117:discard_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "200117:discard_unlock", t.alice(), antonio);
        assertThat(antonio.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Angelica, The Canonicus (200092): during an action discard X Master cards all at once for +X intercept
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobPrince);
        t.currentAction().set(Attributes.STEALTH, 2);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.alice());
        t.declareBlock(t.alice(), angelica);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "200092:discard_master_intercept", t.alice(), angelica,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceMaster1.id() + "," + aliceMaster2.id()));
        assertThat(aliceMaster1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceMaster2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentAction().intercept()).isEqualTo(2);
        assertThat(isProvidedUsable(t, angelica, "200092:discard_master_intercept", t.alice())).isFalse();
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }
}
