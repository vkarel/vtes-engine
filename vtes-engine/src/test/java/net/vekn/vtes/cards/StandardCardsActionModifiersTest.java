package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;

/**
 * Integration tests for standard Action Modifier cards (stealth, block restrictions,
 * intercept penalties, limited/conditional bleed modifiers, and payment helpers).
 */
class StandardCardsActionModifiersTest {

    private static CardTestHarness createTable() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.alice().set(Attributes.POOL, 10);
        t.bob().set(Attributes.POOL, 10);
        t.carol().set(Attributes.POOL, 9);
        return t;
    }

    private static ActionView startHunt(CardTestHarness t, CardView actor) {
        t.playAction(t.alice(), StandardGameActions.HUNT, actor, null);
        return t.currentAction();
    }

    private static void declareBlockWithIntercept(CardTestHarness t, CardView blocker, int intercept) {
        blocker.set(Attributes.INTERCEPT, intercept);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker).passActionImpulse(t.bob());
    }

    private static void failAction(CardTestHarness t, ActionView action) {
        action.fail();
        t.game().handleAllEvents();
    }

    @Test
    void shouldPlayPureStealthModifiersWithActionConditionsAndBloodCosts() {
        CardTestHarness t = createTable();
        GameActionDefinitions defs = t.env().gameActionDefinitions();
        CardView adrino = t.spawnVampire(t.alice(), "201664", 5); // PRO, DOM
        CardView appius = t.spawnVampire(t.alice(), "200124", 5); // OBT, DOM, +1 stealth
        CardView abraham = t.spawnVampire(t.alice(), "201634", 5); // OBF, DOM
        CardView flier = t.spawnVampire(t.alice(), "200001", 4);
        flier.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR.name());
        CardView bobBlocker = t.spawnVampire(t.bob(), "200002", 4);

        CardView earthControlCard = t.spawnHandCard(t.alice(), "100600");
        CardView earthControlSupCard = t.spawnHandCard(t.alice(), "100600");
        CardView shadowPlayCard = t.spawnHandCard(t.alice(), "101743");
        CardView shroudBleedSupCard = t.spawnHandCard(t.alice(), "101775");

        // 1. Earth Control (100600 / 100600_2) requires active blocker with intercept >= stealth and pays 1 blood
        ActionView bleed1 = t.declareBleed(t.alice(), adrino);
        assertThat(defs.byId("100600").isUsable(t.game(), adrino)).isFalse();
        assertThat(defs.byId("100600_2").isUsable(t.game(), adrino)).isFalse();

        declareBlockWithIntercept(t, bobBlocker, 2); // intercept 2 >= stealth 0 -> Alice impulse
        assertThat(defs.byId("100600").isUsable(t.game(), adrino)).isTrue();
        assertThat(defs.byId("100600_2").isUsable(t.game(), adrino)).isTrue();

        t.playAction(t.alice(), "100600_2", adrino, earthControlSupCard);
        assertThat(bleed1.stealth()).isEqualTo(2);
        assertThat(adrino.blood()).isEqualTo(4);
        assertThat(defs.byId("100600").isUsable(t.game(), adrino)).isFalse();
        failAction(t, bleed1);

        // Inferior Earth Control (+1 stealth) on a fresh bleed
        adrino.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView bleed1b = t.declareBleed(t.alice(), adrino);
        declareBlockWithIntercept(t, bobBlocker, 0);
        t.playAction(t.alice(), "100600", adrino, earthControlCard);
        assertThat(bleed1b.stealth()).isEqualTo(1);
        assertThat(adrino.blood()).isEqualTo(3);
        failAction(t, bleed1b);

        // 2. Shroud of Night (101775 [obt] not bleed vs 101775_2 [OBT] allowed on bleed) & Soar unusable on bleed
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView bleed2 = t.declareBleed(t.alice(), appius);
        declareBlockWithIntercept(t, bobBlocker, 1); // Appius has +1 innate stealth -> 1 == intercept 1
        assertThat(defs.byId("101775").isUsable(t.game(), appius)).isFalse();
        assertThat(defs.byId("101775_2").isUsable(t.game(), appius)).isTrue();
        assertThat(defs.byId("100769").isUsable(t.game(), abraham)).isFalse();
        assertThat(defs.byId("101818").isUsable(t.game(), flier)).isFalse();

        t.playAction(t.alice(), "101775_2", appius, shroudBleedSupCard);
        assertThat(bleed2.stealth()).isEqualTo(2); // 1 innate + 1 Shroud
        assertThat(appius.blood()).isEqualTo(5); // 0 blood cost
        failAction(t, bleed2);

        // 3. Shadow Play (101743_2) on Hunt (+2 stealth, -1 blood)
        appius.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView hunt1 = startHunt(t, appius);
        declareBlockWithIntercept(t, bobBlocker, 2); // hunt 1 + Appius 1 = 2 == intercept 2
        assertThat(defs.byId("101775").isUsable(t.game(), appius)).isTrue(); // inferior works on non-bleed
        t.playAction(t.alice(), "101743_2", appius, shadowPlayCard);
        assertThat(hunt1.stealth()).isEqualTo(4); // 1 hunt + 1 Appius + 2 Shadow Play
        assertThat(appius.blood()).isEqualTo(4);
        assertThat(defs.byId("101775").isUsable(t.game(), appius)).isFalse();
        assertThat(defs.byId("101775_2").isUsable(t.game(), appius)).isFalse();
        failAction(t, hunt1);
    }

    @Test
    void shouldTestNonBleedAndUndirectedStealthModifiersOnHunt() {
        CardTestHarness t = createTable();
        GameActionDefinitions defs = t.env().gameActionDefinitions();
        CardView appius = t.spawnVampire(t.alice(), "200124", 5); // OBT, +1 stealth
        CardView abraham = t.spawnVampire(t.alice(), "201634", 5); // OBF
        CardView flier = t.spawnVampire(t.alice(), "200001", 4);
        flier.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR.name());
        CardView bobBlocker = t.spawnVampire(t.bob(), "200002", 4);

        CardView forgottenHuntCard = t.spawnHandCard(t.alice(), "100769");
        CardView shroudHuntInfCard = t.spawnHandCard(t.alice(), "101775");
        CardView shadowInfCard = t.spawnHandCard(t.alice(), "101743");
        CardView soarHuntCard = t.spawnHandCard(t.alice(), "101818");

        // Forgotten Labyrinth (100769_2) on Hunt (+3 stealth, -1 blood), rejected on bleed
        ActionView bleedCheck = t.declareBleed(t.alice(), abraham);
        declareBlockWithIntercept(t, bobBlocker, 2);
        assertThat(defs.byId("100769").isUsable(t.game(), abraham)).isFalse();
        assertThat(defs.byId("100769_2").isUsable(t.game(), abraham)).isFalse();
        failAction(t, bleedCheck);

        abraham.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView huntAbraham = startHunt(t, abraham);
        declareBlockWithIntercept(t, bobBlocker, 1); // hunt 1 == intercept 1
        assertThat(defs.byId("100769_2").isUsable(t.game(), abraham)).isTrue();
        t.playAction(t.alice(), "100769_2", abraham, forgottenHuntCard);
        assertThat(huntAbraham.stealth()).isEqualTo(4); // 1 hunt + 3 Forgotten Labyrinth
        assertThat(abraham.blood()).isEqualTo(4);
        failAction(t, huntAbraham);

        // Shroud of Night [obt] (101775) & Shadow Play [obt] (101743) on Appius Hunt
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView huntAppius = startHunt(t, appius);
        declareBlockWithIntercept(t, bobBlocker, 2); // hunt 1 + Appius 1 == 2
        assertThat(defs.byId("101775").isUsable(t.game(), appius)).isTrue();
        t.playAction(t.alice(), "101775", appius, shroudHuntInfCard);
        assertThat(huntAppius.stealth()).isEqualTo(3);
        assertThat(defs.byId("101743").isUsable(t.game(), appius)).isFalse();
        bobBlocker.set(Attributes.INTERCEPT, 3);
        assertThat(defs.byId("101743").isUsable(t.game(), appius)).isTrue();
        t.playAction(t.alice(), "101743", appius, shadowInfCard);
        assertThat(huntAppius.stealth()).isEqualTo(4);
        assertThat(appius.blood()).isEqualTo(4);
        failAction(t, huntAppius);

        // Soar (101818) unusable on directed bleed, usable on undirected Hunt (+1 stealth)
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView bleedFlier = t.declareBleed(t.alice(), flier);
        declareBlockWithIntercept(t, bobBlocker, 1);
        assertThat(defs.byId("101818").isUsable(t.game(), flier)).isFalse();
        failAction(t, bleedFlier);

        flier.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView huntFlier = startHunt(t, flier);
        declareBlockWithIntercept(t, bobBlocker, 1);
        assertThat(defs.byId("101818").isUsable(t.game(), flier)).isTrue();
        t.playAction(t.alice(), "101818", flier, soarHuntCard);
        assertThat(huntFlier.stealth()).isEqualTo(2); // 1 hunt + 1 Soar
        failAction(t, huntFlier);
    }

    @Test
    void shouldEnforceBlockRestrictionsAndInterceptPenalties() {
        CardTestHarness t = createTable();
        GameActionDefinitions defs = t.env().gameActionDefinitions();
        CardView alexis = t.spawnVampire(t.alice(), "200050", 6); // Ravnos, cap 8, OBF, PRO
        CardView abaddon = t.spawnVampire(t.alice(), "201663", 5); // Salubri, cap 8, DOM
        CardView aaradhya = t.spawnVampire(t.alice(), "201733", 5); // cap 10, DOM FOR POT PRE
        CardView agaitas = t.spawnVampire(t.alice(), "200019", 5); // Harbinger of Skulls, cap 6

        CardView bobYounger = t.spawnVampire(t.bob(), "200001", 4); // cap 4
        CardView bobObt = t.spawnVampire(t.bob(), "200003", 4); // cap 2, obt
        CardView bobCap8 = t.spawnVampire(t.bob(), "200030", 6); // cap 9

        // 1. Mantle of the Moon (101162) at action announcement: 4 blood cost, forbids all blockers
        CardView mantleCard = t.spawnHandCard(t.alice(), "101162");
        ActionView bleedMantle = t.declareBleed(t.alice(), alexis);
        assertThat(defs.byId("101162").isUsable(t.game(), alexis)).isTrue();
        t.playAction(t.alice(), "101162", alexis, mantleCard);
        assertThat(alexis.blood()).isEqualTo(2);
        assertThat(bleedMantle.isBlockingForbidden(bobYounger)).isTrue();
        assertThat(bleedMantle.isBlockingForbidden(bobObt)).isTrue();
        failAction(t, bleedMantle);

        // 2. Elder Impersonation (100617_2) during BLOCK_ATTEMPT: ceases block, forbids re-block, pays 1 blood
        alexis.set(Attributes.LOCKED, false);
        alexis.set(Attributes.BLOOD, 6);
        CardView elderImpCard = t.spawnHandCard(t.alice(), "100617");
        ActionView bleedElder = t.declareBleed(t.alice(), alexis);
        assertThat(CardRequirements.asActionIsAnnounced().test(t.game(), alexis)).isTrue();
        declareBlockWithIntercept(t, bobYounger, 1);
        assertThat(defs.byId("101162").isUsable(t.game(), alexis)).isFalse(); // blockAttempt > 0
        t.playAction(t.alice(), "100617_2", alexis, elderImpCard);
        assertThat(alexis.blood()).isEqualTo(5);
        assertThat(bleedElder.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleedElder.blockingMinionId()).isEmpty();
        assertThat(bleedElder.hasAttemptedBlock(bobYounger.id())).isTrue();
        assertThat(bleedElder.isBlockingForbidden(bobYounger)).isTrue();
        assertThat(CardRequirements.asActionIsAnnounced().test(t.game(), alexis)).isFalse();
        failAction(t, bleedElder);

        // 3. Forced Confessional & Seduction
        bobYounger.set(Attributes.LOCKED, false);
        bobObt.set(Attributes.LOCKED, false);
        CardView seduceInfCard = t.spawnHandCard(t.alice(), "101712");
        CardView seduceSupCard = t.spawnHandCard(t.alice(), "101712");
        CardView confInfCard = t.spawnHandCard(t.alice(), "102250");
        CardView confSupCard = t.spawnHandCard(t.alice(), "102250");

        ActionView bleedSalubri = t.declareBleed(t.alice(), abaddon); // cap 8
        t.chooseAction(t.alice(), "101712", abaddon, seduceInfCard);
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_MINION, bobCap8))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(bleedSalubri.isBlockingForbidden(bobCap8)).isFalse();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobYounger).passCancelWindow();
        assertThat(bleedSalubri.isBlockingForbidden(bobYounger)).isTrue();

        // bobObt blocks with intercept 2 -> Forced Confessional [dom] reduces intercept 2 -> 1
        declareBlockWithIntercept(t, bobObt, 2);
        t.playAction(t.alice(), "102250", abaddon, confInfCard);
        assertThat(bleedSalubri.intercept()).isEqualTo(1);

        // bobObt ceases, bobAlt declares block attempt 2 -> attempt-1 penalty does NOT leak
        CardView bobAlt = t.spawnVampire(t.bob(), "200002", 4);
        bleedSalubri.set(Attributes.STEALTH, 2); // exceed bobObt's remaining intercept 1 so Alice can pass & Bob can cease
        t.passActionImpulse(t.alice())
                .passActionImpulse(t.carol())
                .ceaseBlock(t.bob())
                .passActionImpulse(t.alice());
        bobAlt.set(Attributes.INTERCEPT, 2);
        t.declareBlock(t.bob(), bobAlt);
        assertThat(bleedSalubri.intercept()).isEqualTo(2);
        failAction(t, bleedSalubri);

        // Seduction [DOM] accepts older vampire (cap 9) and Forced Confessional [DOM] fails & forbids bobAlt
        abaddon.set(Attributes.LOCKED, false);
        bobAlt.set(Attributes.LOCKED, false);
        ActionView bleedSalubriSup = t.declareBleed(t.alice(), abaddon);
        t.playAction(t.alice(), "101712_2", abaddon, seduceSupCard, Arg.of(Attributes.TARGET_MINION, bobCap8));
        assertThat(bleedSalubriSup.isBlockingForbidden(bobCap8)).isTrue();

        declareBlockWithIntercept(t, bobAlt, 2);
        t.playAction(t.alice(), "102250_2", abaddon, confSupCard);
        assertThat(bleedSalubriSup.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleedSalubriSup.isBlockingForbidden(bobAlt)).isTrue();
        failAction(t, bleedSalubriSup);

        // 4. Relentlessness & Dominant Personality with Aaradhya
        bobAlt.set(Attributes.LOCKED, false);
        CardView domPersSupCard = t.spawnHandCard(t.alice(), "102316");
        CardView domPersInfCard = t.spawnHandCard(t.alice(), "102316");
        CardView relentSupCard = t.spawnHandCard(t.alice(), "102337");
        CardView relentInfCard = t.spawnHandCard(t.alice(), "102337");

        ActionView bleedAaradhya = t.declareBleed(t.alice(), aaradhya);
        t.playAction(t.alice(), "102316_2", aaradhya, domPersSupCard, Arg.of(Attributes.TARGET_MINION, bobCap8));
        assertThat(bleedAaradhya.isBlockingForbidden(bobCap8)).isTrue();

        declareBlockWithIntercept(t, bobAlt, 2);
        t.playAction(t.alice(), "102337_2", aaradhya, relentSupCard);
        assertThat(aaradhya.blood()).isEqualTo(4);
        assertThat(bleedAaradhya.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleedAaradhya.isBlockingForbidden(bobAlt)).isTrue();
        failAction(t, bleedAaradhya);

        // Inferior Dominant Personality (-1 intercept) + Relentlessness (+1 stealth)
        aaradhya.set(Attributes.LOCKED, false);
        bobAlt.set(Attributes.LOCKED, false);
        ActionView bleedAaradhyaInf = t.declareBleed(t.alice(), aaradhya);
        declareBlockWithIntercept(t, bobAlt, 2);
        t.playAction(t.alice(), "102316", aaradhya, domPersInfCard);
        assertThat(bleedAaradhyaInf.intercept()).isEqualTo(1);
        t.playAction(t.alice(), "102337", aaradhya, relentInfCard);
        assertThat(aaradhya.blood()).isEqualTo(3);
        assertThat(bleedAaradhyaInf.stealth()).isEqualTo(1);
        failAction(t, bleedAaradhyaInf);

        // 5. Acheron Vortex (100016): -1 intercept for blocker without [nec]/[obt], 0 penalty with [obt]
        bobYounger.set(Attributes.LOCKED, false);
        bobObt.set(Attributes.LOCKED, false);
        CardView acheronCard = t.spawnHandCard(t.alice(), "100016");
        ActionView bleedAgaitas = t.declareBleed(t.alice(), agaitas);
        t.playAction(t.alice(), "100016", agaitas, acheronCard);
        bobYounger.set(Attributes.INTERCEPT, 1);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobYounger);
        assertThat(bleedAgaitas.intercept()).isZero();
        bleedAgaitas.set(Attributes.STEALTH, 1);
        t.ceaseBlock(t.bob()).passActionImpulse(t.alice());
        bobObt.set(Attributes.INTERCEPT, 1);
        t.declareBlock(t.bob(), bobObt);
        assertThat(bleedAgaitas.intercept()).isEqualTo(1);
    }

    @Test
    void shouldEnforceLimitedAndConditionalBleedModifiersAndPayPoolHelper() {
        CardTestHarness t = createTable();
        GameActionDefinitions defs = t.env().gameActionDefinitions();
        CardView abraham = t.spawnVampire(t.alice(), "201634", 5); // DOM, OBF (Malkavian)
        CardView aleister = t.spawnVampire(t.alice(), "200043", 5); // DEM, PRE (Malkavian)
        CardView aisha = t.spawnVampire(t.alice(), "200030", 5); // PRE (Toreador)
        CardView adhiambo = t.spawnVampire(t.alice(), "200013", 5); // VIC (Tzimisce)
        CardView bobBlocker = t.spawnVampire(t.bob(), "200002", 4);

        CardView condCard = t.spawnHandCard(t.alice(), "100401");
        CardView threatsCard = t.spawnHandCard(t.alice(), "101978");
        CardView cmdBeastSupCard = t.spawnHandCard(t.alice(), "100381");
        CardView bondingSupCard = t.spawnHandCard(t.alice(), "100236");
        CardView confusionSupCard = t.spawnHandCard(t.alice(), "100405");
        CardView eyesOfChaosCard = t.spawnHandCard(t.alice(), "100682");
        CardView aireMalkCard = t.spawnHandCard(t.alice(), "100031");
        CardView aireTorSupCard = t.spawnHandCard(t.alice(), "100031");
        CardView aireTorInfCard = t.spawnHandCard(t.alice(), "100031");
        CardView foreshadowCard = t.spawnHandCard(t.alice(), "100765");
        CardView changelingInfCard = t.spawnHandCard(t.alice(), "100324");
        CardView changelingSupCard = t.spawnHandCard(t.alice(), "100324");
        t.alice().set(Attributes.HAND_SIZE, 20);

        // 1. Conditioning [DOM] (+3 bleed, -1 blood, blocks other limited bleed) + Command of the Beast [DOM] (+1)
        ActionView bleedDom = t.declareBleed(t.alice(), abraham);
        t.playAction(t.alice(), "100401_2", abraham, condCard);
        assertThat(abraham.blood()).isEqualTo(4);
        assertThat(bleedDom.bleedAmount()).isEqualTo(4);
        assertThat(bleedDom.hasPlayedLimitedBleedModifier()).isTrue();
        for (String blockedLimitedId : List.of("101978", "101978_2", "100236", "100236_2", "100381", "100765", "100765_2")) {
            assertThat(defs.byId(blockedLimitedId).isUsable(t.game(), abraham)).isFalse();
        }
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "101978", abraham, threatsCard))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(defs.byId("100381_2").isUsable(t.game(), abraham)).isTrue();
        t.playAction(t.alice(), "100381_2", abraham, cmdBeastSupCard);
        assertThat(bleedDom.bleedAmount()).isEqualTo(5);
        failAction(t, bleedDom);

        // 2. Bonding [DOM] & Foreshadowing Destruction [DOM] target-pool reactivity
        abraham.set(Attributes.LOCKED, false);
        ActionView bleedForeshadow = t.declareBleed(t.alice(), abraham); // Bob has pool == 10
        assertThat(bleedForeshadow.blockingMinionId()).isEmpty();
        t.playAction(t.alice(), "100765_2", abraham, foreshadowCard);
        assertThat(bleedForeshadow.bleedAmount()).isEqualTo(1); // +0 since Bob has 10 pool
        bleedForeshadow.changeTargetPlayer(t.carol().id()); // Carol has 9 pool
        assertThat(bleedForeshadow.bleedAmount()).isEqualTo(4); // 1 + 3
        bleedForeshadow.changeTargetPlayer(t.bob().id()); // back to Bob (10 pool)
        assertThat(bleedForeshadow.bleedAmount()).isEqualTo(1);
        failAction(t, bleedForeshadow);

        abraham.set(Attributes.LOCKED, false);
        ActionView bleedBonding = t.declareBleed(t.alice(), abraham);
        assertThat(defs.byId("100236").isUsable(t.game(), abraham)).isTrue();
        assertThat(defs.byId("100236_2").isUsable(t.game(), abraham)).isFalse();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        assertThat(defs.byId("100236_2").isUsable(t.game(), abraham)).isTrue();
        t.playAction(t.alice(), "100236_2", abraham, bondingSupCard);
        assertThat(bleedBonding.stealth()).isEqualTo(1);
        assertThat(bleedBonding.bleedAmount()).isEqualTo(2);
        failAction(t, bleedBonding);

        // 3. Confusion [DEM] + Aire of Elation (non-Toreador vs Toreador)
        ActionView bleedAleister = t.declareBleed(t.alice(), aleister);
        assertThat(defs.byId("100405").isUsable(t.game(), aleister)).isTrue();
        assertThat(defs.byId("100405_2").isUsable(t.game(), aleister)).isFalse();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        assertThat(defs.byId("100405_2").isUsable(t.game(), aleister)).isTrue();
        t.playAction(t.alice(), "100405_2", aleister, confusionSupCard);
        assertThat(bleedAleister.stealth()).isEqualTo(1);
        assertThat(bleedAleister.bleedAmount()).isEqualTo(2);
        assertThat(defs.byId("100682_2").isUsable(t.game(), aleister)).isFalse();
        assertThat(defs.byId("100031_2").isUsable(t.game(), aleister)).isFalse();
        failAction(t, bleedAleister);

        aleister.set(Attributes.LOCKED, false);
        ActionView bleedAireMalk = t.declareBleed(t.alice(), aleister);
        t.playAction(t.alice(), "100031_2", aleister, aireMalkCard);
        assertThat(aleister.blood()).isEqualTo(4);
        assertThat(bleedAireMalk.bleedAmount()).isEqualTo(3);
        failAction(t, bleedAireMalk);

        ActionView bleedAishaSup = t.declareBleed(t.alice(), aisha);
        t.playAction(t.alice(), "100031_2", aisha, aireTorSupCard);
        assertThat(aisha.blood()).isEqualTo(4);
        assertThat(bleedAishaSup.bleedAmount()).isEqualTo(5);
        failAction(t, bleedAishaSup);

        aisha.set(Attributes.LOCKED, false);
        ActionView bleedAishaInf = t.declareBleed(t.alice(), aisha);
        t.playAction(t.alice(), "100031", aisha, aireTorInfCard);
        assertThat(bleedAishaInf.bleedAmount()).isEqualTo(4);
        failAction(t, bleedAishaInf);

        // 4. Eyes of Chaos [DEM] & Changeling ([vic] limited bleed + [VIC] unlimited stealth)
        aleister.set(Attributes.LOCKED, false);
        ActionView bleedEyes = t.declareBleed(t.alice(), aleister);
        t.playAction(t.alice(), "100682_2", aleister, eyesOfChaosCard);
        assertThat(bleedEyes.bleedAmount()).isEqualTo(3);
        failAction(t, bleedEyes);

        ActionView bleedChangeling = t.declareBleed(t.alice(), adhiambo);
        t.playAction(t.alice(), "100324", adhiambo, changelingInfCard);
        assertThat(bleedChangeling.bleedAmount()).isEqualTo(2);
        assertThat(defs.byId("100324_2").isUsable(t.game(), adhiambo)).isFalse();
        failAction(t, bleedChangeling);

        adhiambo.set(Attributes.LOCKED, false);
        ActionView bleedChangelingSup = t.declareBleed(t.alice(), adhiambo);
        declareBlockWithIntercept(t, bobBlocker, 0);
        t.playAction(t.alice(), "100324_2", adhiambo, changelingSupCard);
        assertThat(bleedChangelingSup.stealth()).isEqualTo(1);
        failAction(t, bleedChangelingSup);

        // 5. StandardGameActions payment helpers edge & oust coverage
        StandardGameActions.payBlood(null, 1);
        StandardGameActions.payBlood(adhiambo, 0);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> StandardGameActions.paySubjectBlood(null, 1))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("actionView is null");
        StandardGameActions.payPool(t.game(), null, 1);
        StandardGameActions.payPool(t.game(), t.bob(), 0);
        StandardGameActions.payPool(t.game(), t.carol(), 4); // 9 -> 5
        assertThat(t.carol().pool()).isEqualTo(5);
        assertThat(t.carol().isOusted()).isFalse();
        StandardGameActions.payPool(t.game(), t.carol(), 5); // 5 -> 0 -> deferred to CheckGameStateEvent
        assertThat(t.carol().pool()).isZero();
        assertThat(t.carol().isOusted()).isFalse();
        t.pushAndHandle(Events.checkGameState());
        assertThat(t.carol().isOusted()).isTrue();
    }
}
