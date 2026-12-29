package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StandardCardsReactionsTest {

    private static CardTestHarness createTable() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.alice().set(Attributes.POOL, 10);
        t.bob().set(Attributes.POOL, 10);
        t.carol().set(Attributes.POOL, 10);
        return t.enterMinionPhase(t.alice());
    }

    private static ActionView startBleed(CardTestHarness t, View actor, UUID targetPlayerId) {
        ActionView action = t.declareBleed(t.alice(), actor);
        assertThat(action.targetPlayerId()).contains(targetPlayerId);
        return action;
    }

    private static ActionView startHunt(CardTestHarness t, View actor) {
        t.playAction(t.alice(), StandardGameActions.HUNT, actor, null);
        return t.currentAction();
    }

    private static void declareBlockWithStealth(
            CardTestHarness t, ActionView action, int stealth, View blocker) {
        action.set(Attributes.STEALTH, stealth);
        t.passActionImpulse(t.alice())
                .declareBlock(t.bob(), blocker);
    }

    private static void passTierTwoIfOpen(CardTestHarness t) {
        while (t.game().view().currentAction()
                .map(a -> a.state() == ActionState.SELECT_BLOCKERS)
                .orElse(false)) {
            ActionView cur = t.currentAction();
            UUID impulse = cur.impulsePlayerId().orElseThrow();
            if (cur.canPlayerDeclineBlocks(impulse)) {
                t.declineBlocks(t.player(impulse));
            } else {
                t.passActionImpulse(t.player(impulse));
            }
        }
    }

    private static void enterBlocksDeclinedBobImpulse(CardTestHarness t) {
        t.passActionImpulse(t.alice())
                .declineBlocks(t.bob());
        passTierTwoIfOpen(t);
        t.passActionImpulse(t.alice());
    }

    private static void failAction(CardTestHarness t, ActionView action) {
        action.fail();
        t.game().handleAllEvents();
    }

    @Test
    void shouldPlayInterceptReactionsWithStealthAndConditionChecks() {
        CardTestHarness t = createTable();
        GameActionDefinitions defs = t.env().gameActionDefinitions();

        // Actors
        CardView aabbt = t.spawnVampire(t.alice(), "200001", 5); // Independent, untitled, no cel
        CardView aisling = t.spawnVampire(t.alice(), "201788", 5); // Camarilla Primogen (titled), cel
        CardView adana = t.spawnVampire(t.alice(), "200011", 6); // Camarilla Inner Circle, CEL

        // Reactors for Bob
        CardView abaddon = t.spawnVampire(t.bob(), "201663", 5); // AUS, DOM, FOR
        CardView aisha = t.spawnVampire(t.bob(), "200030", 5); // Anarch, AUS, CEL, PRE
        CardView accorri = t.spawnVampire(t.bob(), "200010", 5); // Giovanni
        CardView agrippina = t.spawnVampire(t.bob(), "200022", 5); // Nosferatu untitled
        CardView alonso = t.spawnVampire(t.bob(), "200060", 6); // Nosferatu Justicar (titled)
        CardView alMuntathir = t.spawnVampire(t.bob(), "200038", 5); // Black Hand, AUS
        CardView flier = t.spawnVampire(t.bob(), "200002", 4);
        flier.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR.name());

        CardView enhancedInf = t.spawnHandCard(t.bob(), "100644");
        CardView enhancedSup = t.spawnHandCard(t.bob(), "100644");
        CardView patrolCard = t.spawnHandCard(t.bob(), "101374");
        CardView protRacketUnt = t.spawnHandCard(t.bob(), "101501");
        CardView protRacketTit = t.spawnHandCard(t.bob(), "101501");
        CardView rooftopInf = t.spawnHandCard(t.bob(), "101651");
        CardView rooftopSup = t.spawnHandCard(t.bob(), "101651");
        CardView steadInf = t.spawnHandCard(t.bob(), "101864");
        CardView venetianCard = t.spawnHandCard(t.bob(), "102105");
        CardView warrensUnt = t.spawnHandCard(t.bob(), "102216");
        CardView warrensTit = t.spawnHandCard(t.bob(), "102216");
        CardView watchCmdCard = t.spawnHandCard(t.bob(), "102154");
        CardView telMisInfCard = t.spawnHandCard(t.bob(), "101949");
        CardView myEnemyInfCard = t.spawnHandCard(t.bob(), "101259");
        t.bob().set(Attributes.HAND_SIZE, 20);

        // 1. Enhanced Senses (100644 / 100644_2), Rooftop Shadow [cel], Venetian Conference invalid vs Independent
        ActionView bleedAabbt = startBleed(t, aabbt, t.bob().id());
        // Cannot gain intercept without blocker when stealth == intercept
        assertThat(defs.byId("100644").isUsable(t.game(), abaddon)).isFalse();
        declareBlockWithStealth(t, bleedAabbt, 3, abaddon);
        assertThat(defs.byId("102105").isUsable(t.game(), accorri)).isFalse(); // accorri isn't blocking, actor Independent
        t.playAction(t.bob(), "100644_2", abaddon, enhancedSup);
        assertThat(bleedAabbt.intercept()).isEqualTo(2); // 2 < 3 -> can still gain intercept
        failAction(t, bleedAabbt);

        // Enhanced Senses [aus] (+1) raises intercept 1 == stealth 1 -> afterwards canGainIntercept() is false
        aabbt.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedAabbt2 = startBleed(t, aabbt, t.bob().id());
        declareBlockWithStealth(t, bleedAabbt2, 1, abaddon);
        t.playAction(t.bob(), "100644", abaddon, enhancedInf);
        assertThat(bleedAabbt2.intercept()).isEqualTo(1);
        assertThat(defs.byId("101949").isUsable(t.game(), abaddon)).isFalse(); // intercept == stealth
        failAction(t, bleedAabbt2);

        // 2. Patrol (101374), Protection Racket (101501 untitled vs titled), Telepathic Misdirection [aus], My Enemy's Enemy [aus]
        aabbt.set(Attributes.LOCKED, false);
        ActionView bleedFlier = startBleed(t, aabbt, t.bob().id());
        declareBlockWithStealth(t, bleedFlier, 1, flier);
        t.playAction(t.bob(), "101374", flier, patrolCard);
        assertThat(bleedFlier.intercept()).isEqualTo(1);
        failAction(t, bleedFlier);

        aabbt.set(Attributes.LOCKED, false);
        ActionView bleedProtUnt = startBleed(t, aabbt, t.bob().id());
        declareBlockWithStealth(t, bleedProtUnt, 1, aisha);
        t.playAction(t.bob(), "101501", aisha, protRacketUnt);
        assertThat(bleedProtUnt.intercept()).isEqualTo(1); // actor untitled -> +1
        failAction(t, bleedProtUnt);

        aisha.set(Attributes.LOCKED, false);
        ActionView bleedProtTit = startBleed(t, aisling, t.bob().id());
        declareBlockWithStealth(t, bleedProtTit, 3, aisha);
        t.playAction(t.bob(), "101501", aisha, protRacketTit);
        assertThat(bleedProtTit.intercept()).isEqualTo(2); // actor titled (Primogen) -> +2
        assertThat(defs.byId("101651").isUsable(t.game(), aisha)).isFalse(); // aisling has [cel]
        assertThat(defs.byId("101651_2").isUsable(t.game(), aisha)).isTrue(); // aisling lacks [CEL]
        t.playAction(t.bob(), "101949", aisha, telMisInfCard);
        assertThat(bleedProtTit.intercept()).isEqualTo(3);
        assertThat(aisha.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        failAction(t, bleedProtTit);

        // 3. Rooftop Shadow [cel] & [CEL], Venetian Conference, Watch Commander, My Enemy's Enemy [aus]
        aabbt.set(Attributes.LOCKED, false);
        aisha.set(Attributes.LOCKED, false);
        ActionView bleedRooftopInf = startBleed(t, aabbt, t.bob().id());
        declareBlockWithStealth(t, bleedRooftopInf, 1, aisha); // aabbt lacks cel
        assertThat(defs.byId("101651").isUsable(t.game(), aisha)).isTrue();
        t.playAction(t.bob(), "101651", aisha, rooftopInf);
        assertThat(bleedRooftopInf.intercept()).isEqualTo(1);
        assertThat(aisha.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        failAction(t, bleedRooftopInf);

        // Adana (Camarilla, CEL): Venetian Conference works, Rooftop Shadow [CEL] rejected, My Enemy's Enemy [aus] works
        ActionView bleedAdana = startBleed(t, adana, t.bob().id());
        declareBlockWithStealth(t, bleedAdana, 3, accorri);
        assertThat(defs.byId("102105").isUsable(t.game(), accorri)).isTrue();
        t.playAction(t.bob(), "102105", accorri, venetianCard);
        assertThat(bleedAdana.intercept()).isEqualTo(2);
        assertThat(accorri.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        failAction(t, bleedAdana);

        adana.set(Attributes.LOCKED, false);
        aisha.set(Attributes.LOCKED, false);
        ActionView bleedAdanaRooftop = startBleed(t, adana, t.bob().id());
        declareBlockWithStealth(t, bleedAdanaRooftop, 2, aisha);
        assertThat(defs.byId("101651_2").isUsable(t.game(), aisha)).isFalse(); // Adana has CEL
        assertThat(defs.byId("101949").isUsable(t.game(), aisha)).isTrue();
        failAction(t, bleedAdanaRooftop);

        aisling.set(Attributes.LOCKED, false);
        aisha.set(Attributes.LOCKED, false);
        ActionView bleedAislingRooftop = startBleed(t, aisling, t.bob().id());
        declareBlockWithStealth(t, bleedAislingRooftop, 2, aisha);
        assertThat(defs.byId("101651_2").isUsable(t.game(), aisha)).isTrue(); // Aisling has cel, not CEL
        t.playAction(t.bob(), "101651_2", aisha, rooftopSup);
        assertThat(bleedAislingRooftop.intercept()).isEqualTo(1);
        failAction(t, bleedAislingRooftop);

        adana.set(Attributes.LOCKED, false);
        ActionView bleedWatch = startBleed(t, adana, t.bob().id());
        declareBlockWithStealth(t, bleedWatch, 3, alMuntathir);
        assertThat(defs.byId("102154").isUsable(t.game(), alMuntathir)).isTrue();
        t.playAction(t.bob(), "102154", alMuntathir, watchCmdCard);
        assertThat(bleedWatch.intercept()).isEqualTo(1);
        t.playAction(t.bob(), "101259", alMuntathir, myEnemyInfCard);
        assertThat(bleedWatch.intercept()).isEqualTo(2);
        failAction(t, bleedWatch);

        // Undirected Hunt: Steadfastness [for] & Watch Commander & The Warrens are NOT usable
        adana.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        alMuntathir.set(Attributes.LOCKED, false);
        ActionView huntUndir = startHunt(t, adana);
        declareBlockWithStealth(t, huntUndir, 2, agrippina);
        assertThat(defs.byId("102216").isUsable(t.game(), agrippina)).isFalse();
        assertThat(defs.byId("101864").isUsable(t.game(), agrippina)).isFalse();
        failAction(t, huntUndir);

        // Directed bleed: The Warrens untitled (+2) vs titled (+3) and Steadfastness [for] (+1)
        adana.set(Attributes.LOCKED, false);
        agrippina.set(Attributes.LOCKED, false);
        ActionView bleedWarrensUnt = startBleed(t, adana, t.bob().id());
        declareBlockWithStealth(t, bleedWarrensUnt, 3, agrippina);
        t.playAction(t.bob(), "102216", agrippina, warrensUnt);
        assertThat(bleedWarrensUnt.intercept()).isEqualTo(2);
        assertThat(agrippina.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        failAction(t, bleedWarrensUnt);

        adana.set(Attributes.LOCKED, false);
        ActionView bleedWarrensTit = startBleed(t, adana, t.bob().id());
        declareBlockWithStealth(t, bleedWarrensTit, 4, alonso);
        t.playAction(t.bob(), "102216", alonso, warrensTit);
        assertThat(bleedWarrensTit.intercept()).isEqualTo(3);
        assertThat(alonso.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        failAction(t, bleedWarrensTit);

        adana.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedSteadInf = startBleed(t, adana, t.bob().id());
        declareBlockWithStealth(t, bleedSteadInf, 2, abaddon);
        assertThat(defs.byId("101864").isUsable(t.game(), abaddon)).isTrue();
        t.playAction(t.bob(), "101864", abaddon, steadInf);
        assertThat(bleedSteadInf.intercept()).isEqualTo(1);
        failAction(t, bleedSteadInf);
    }

    @Test
    void shouldPlayBleedReductionReactionsWithSectAndTraitRestrictions() {
        CardTestHarness t = createTable();
        GameActionDefinitions defs = t.env().gameActionDefinitions();

        CardView adana = t.spawnVampire(t.alice(), "200011", 6); // Camarilla, +2 bleed (base 3)
        CardView aabbt = t.spawnVampire(t.alice(), "200001", 4); // Independent, base 1
        CardView appius = t.spawnVampire(t.alice(), "200124", 5); // Sabbat Black Hand, base 1

        CardView abaddon = t.spawnVampire(t.bob(), "201663", 5); // Independent, AUS FOR
        CardView alMuntathir = t.spawnVampire(t.bob(), "200038", 5); // Black Hand, AUS

        CardView counterInf = t.spawnHandCard(t.bob(), "101948");
        CardView counterSup = t.spawnHandCard(t.bob(), "101948");
        CardView steadSup = t.spawnHandCard(t.bob(), "101864");
        CardView bannerCard = t.spawnHandCard(t.bob(), "100132");
        CardView truthCard = t.spawnHandCard(t.bob(), "102043");

        // 1. Camarilla Adana bleeds Bob (base bleed 3): Telepathic Counter [AUS] (-2), Banner (-1) -> 0
        ActionView bleedAdana = startBleed(t, adana, t.bob().id());
        assertThat(bleedAdana.bleedAmount()).isEqualTo(3);
        enterBlocksDeclinedBobImpulse(t);

        t.playAction(t.bob(), "101948_2", abaddon, counterSup); // -2
        assertThat(bleedAdana.bleedAmount()).isEqualTo(1);
        t.playAction(t.bob(), "100132", abaddon, bannerCard); // -1 (Adana is Camarilla)
        assertThat(bleedAdana.bleedAmount()).isZero();
        // Truth in Ink (-2) floors at 0
        assertThat(defs.byId("102043").isUsable(t.game(), alMuntathir)).isTrue(); // Adana not Black Hand
        t.playAction(t.bob(), "102043", alMuntathir, truthCard);
        assertThat(bleedAdana.bleedAmount()).isZero();
        failAction(t, bleedAdana);

        // 2. Independent Aabbt bleeds Bob: Banner of Neutrality is NOT usable vs Independent
        ActionView bleedAabbt = startBleed(t, aabbt, t.bob().id());
        enterBlocksDeclinedBobImpulse(t);
        assertThat(defs.byId("100132").isUsable(t.game(), abaddon)).isFalse();
        assertThat(defs.byId("101864_2").isUsable(t.game(), abaddon)).isTrue();
        t.playAction(t.bob(), "101864_2", abaddon, steadSup); // -1 -> bleed drops 1 -> 0
        assertThat(bleedAabbt.bleedAmount()).isZero();
        failAction(t, bleedAabbt);

        // 3. Black Hand Appius bleeds Bob: Truth in Ink is NOT usable vs Black Hand; Telepathic Counter [aus] & Banner work
        ActionView bleedAppius = startBleed(t, appius, t.bob().id());
        enterBlocksDeclinedBobImpulse(t);
        assertThat(defs.byId("102043").isUsable(t.game(), alMuntathir)).isFalse();
        assertThat(defs.byId("100132").isUsable(t.game(), abaddon)).isTrue();
        t.playAction(t.bob(), "101948", alMuntathir, counterInf); // -1 -> bleed drops 1 -> 0
        assertThat(bleedAppius.bleedAmount()).isZero();
        failAction(t, bleedAppius);
    }

    @Test
    void shouldRedirectBleedsInBlocksDeclinedAndEnforceTwoPlayerAndPredatorRules() {
        CardTestHarness t = createTable();
        GameActionDefinitions defs = t.env().gameActionDefinitions();

        // Alice controls Lucian (cap 11, +3 bleed -> 4) & Aabbt (cap 4, base bleed 1)
        CardView lucian = t.spawnVampire(t.alice(), "200871", 6);
        CardView aabbt = t.spawnVampire(t.alice(), "200001", 4);
        // Bob controls Abaddon (cap 8, AUS DOM)
        CardView abaddon = t.spawnVampire(t.bob(), "201663", 8);

        CardView deflectInfCard = t.spawnHandCard(t.bob(), "100518");
        CardView deflectSupCard = t.spawnHandCard(t.bob(), "100518");
        CardView redirectInfCard = t.spawnHandCard(t.bob(), "101578");
        CardView redirectSupCard = t.spawnHandCard(t.bob(), "101578");
        CardView telMisSupCard = t.spawnHandCard(t.bob(), "101949");
        CardView myEnemySupCard = t.spawnHandCard(t.bob(), "101259");

        // 1. Deflection [DOM] (100518_2): unusable in SELECT_BLOCKERS; in BLOCKS_DECLINED, rejects Alice/Bob, pays 1 blood,
        //    does NOT lock Abaddon, redirects bleed Alice -> Carol, and resets to SELECT_BLOCKERS
        ActionView bleed1 = startBleed(t, lucian, t.bob().id());
        t.passActionImpulse(t.alice());
        assertThat(defs.byId("100518_2").isUsable(t.game(), abaddon)).isFalse(); // SELECT_BLOCKERS

        t.declineBlocks(t.bob());
        passTierTwoIfOpen(t);
        t.passActionImpulse(t.alice());
        assertThat(bleed1.state()).isEqualTo(ActionState.BLOCKS_DECLINED);
        assertThat(defs.byId("100518_2").isUsable(t.game(), abaddon)).isTrue();

        // Validator rejects acting player (Alice) and self (Bob), then accepts Carol
        t.chooseAction(t.bob(), "100518_2", abaddon, deflectSupCard);
        assertThatThrownBy(() -> t.provideArg(t.bob(), Attributes.TARGET_PLAYER, t.alice()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(bleed1.targetPlayerId()).contains(t.bob().id());

        t.provideArg(t.bob(), Attributes.TARGET_PLAYER, t.carol()).passCancelWindow();

        assertThat(bleed1.targetPlayerId()).contains(t.carol().id());
        assertThat(bleed1.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleed1.blockingOrder()).containsExactly(t.carol().id());
        assertThat(abaddon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isFalse(); // [DOM] does not lock
        failAction(t, bleed1);

        // 2. Deflection [dom] (100518): locks Abaddon and pays 1 blood
        lucian.set(Attributes.LOCKED, false);
        ActionView bleed2 = startBleed(t, lucian, t.bob().id());
        enterBlocksDeclinedBobImpulse(t);
        assertThat(defs.byId("101578").isUsable(t.game(), abaddon)).isFalse(); // Lucian (11) >= Abaddon (8)
        assertThat(defs.byId("101578_2").isUsable(t.game(), abaddon)).isTrue(); // Redirection [DOM] ignores capacity
        t.playAction(t.bob(), "100518", abaddon, deflectInfCard, Arg.of(Attributes.TARGET_PLAYER, t.carol()));
        assertThat(bleed2.targetPlayerId()).contains(t.carol().id());
        assertThat(abaddon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        failAction(t, bleed2);

        // 3. Redirection [dom] (101578) vs younger Aabbt (cap 4 < 8) & Redirection [DOM] (101578_2) vs older Lucian (cap 11)
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedYoung = startBleed(t, aabbt, t.bob().id());
        enterBlocksDeclinedBobImpulse(t);
        assertThat(defs.byId("101578").isUsable(t.game(), abaddon)).isTrue();
        t.playAction(t.bob(), "101578", abaddon, redirectInfCard, Arg.of(Attributes.TARGET_PLAYER, t.carol()));
        assertThat(bleedYoung.targetPlayerId()).contains(t.carol().id());
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        failAction(t, bleedYoung);

        lucian.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedOlder = startBleed(t, lucian, t.bob().id());
        enterBlocksDeclinedBobImpulse(t);
        t.playAction(t.bob(), "101578_2", abaddon, redirectSupCard, Arg.of(Attributes.TARGET_PLAYER, t.carol()));
        assertThat(bleedOlder.targetPlayerId()).contains(t.carol().id());
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        failAction(t, bleedOlder);

        // 4. Telepathic Misdirection [AUS] (101949_2): locks & pays 1 blood in BLOCKS_DECLINED
        lucian.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedTelMis = startBleed(t, lucian, t.bob().id());
        t.passActionImpulse(t.alice());
        assertThat(defs.byId("101949_2").isUsable(t.game(), abaddon)).isFalse(); // SELECT_BLOCKERS
        t.declineBlocks(t.bob());
        passTierTwoIfOpen(t);
        t.passActionImpulse(t.alice());
        assertThat(defs.byId("101949_2").isUsable(t.game(), abaddon)).isTrue();
        t.playAction(t.bob(), "101949_2", abaddon, telMisSupCard, Arg.of(Attributes.TARGET_PLAYER, t.carol()));
        assertThat(bleedTelMis.targetPlayerId()).contains(t.carol().id());
        assertThat(abaddon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        failAction(t, bleedTelMis);

        // 5. My Enemy's Enemy [AUS] (101259_2): redirects Alice's bleed on Bob to Alice's predator (Carol)
        //    and locks Abaddon without requiring TARGET_PLAYER argument
        lucian.set(Attributes.LOCKED, false);
        abaddon.set(Attributes.LOCKED, false);
        ActionView bleedEnemy = startBleed(t, lucian, t.bob().id());
        enterBlocksDeclinedBobImpulse(t);
        assertThat(defs.byId("101259_2").isUsable(t.game(), abaddon)).isTrue();
        t.playAction(t.bob(), "101259_2", abaddon, myEnemySupCard);
        assertThat(bleedEnemy.targetPlayerId()).contains(t.carol().id());
        assertThat(bleedEnemy.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(abaddon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        failAction(t, bleedEnemy);

        // 6. Unusable when acting player is NOT Bob's predator or when only 2 Methuselahs remain
        abaddon.set(Attributes.LOCKED, false);
        t.game().view().oustPlayer(t.carol());
        t.game().handleAllEvents();

        lucian.set(Attributes.LOCKED, false);
        ActionView bleedTwoPlayer = startBleed(t, lucian, t.bob().id());
        enterBlocksDeclinedBobImpulse(t);
        for (String redirectId : List.of("100518", "100518_2", "101578", "101578_2", "101949_2", "101259_2")) {
            assertThat(defs.byId(redirectId).isUsable(t.game(), abaddon)).isFalse();
        }
        failAction(t, bleedTwoPlayer);
    }
}
