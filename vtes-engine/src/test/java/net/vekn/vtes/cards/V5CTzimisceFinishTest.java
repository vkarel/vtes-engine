package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionLogView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the final Fifth Edition Companion (V5C — Tzimisce) library cards:
 * War Ghoul (102144), Monstrous Form (102253), Sculpt the Flesh (102260),
 * Childe of the Revolution (102246), and Piper (101401).
 */
class V5CTzimisceFinishTest {

    // Ángel Guerrero (Anarch Baron, Tzimisce, Cap 7, ANI DOM PRO)
    private static final String ANGEL = "201665";
    // Anson (Camarilla Toreador, Cap 8, AUS CEL PRE, Prince)
    private static final String ANSON = "200105";
    // Protean (Discipline master card)
    private static final String PROTEAN = "101498";
    // Raven Spy (Retainer, 1 blood, ani)
    private static final String RAVEN_SPY = "101550";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allV5CTzimisceFinishCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("102144", "102253", "102260", "102246", "101401")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void warGhoulSacrificesOnEnterPlayPrevents1DamagePerRoundAndBurnsLocation() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView angel = t.spawnVampire(t.alice(), ANGEL, 7);
        CardView bobVamp = t.spawnVampire(t.bob(), ANSON, 8);
        CardView retainer = t.attachInPlayCard(t.alice(), angel, RAVEN_SPY);
        CardView bobLocation = t.spawnInPlayCard(t.bob(), "101350"); // Papillon (Location)
        CardView warGhoulHand = t.spawnHandCard(t.alice(), "102144");

        t.alice().set(Attributes.POOL, 20);
        t.enterMinionPhase(t.alice());

        // 1. Recruit War Ghoul -> opens WAR_GHOUL_SACRIFICE follow-up prompt nested under recruit action
        t.playAction(t.alice(), "102144", angel, warGhoulHand);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.WAR_GHOUL_SACRIFICE);

        // Burn Raven Spy so War Ghoul survives
        t.provideArg(t.alice(), Attributes.TARGET_CARD, retainer);
        assertThat(retainer.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(warGhoulHand.region()).isEqualTo(Region.UNCONTROLLED);

        // Verify sacrifice follow-up was logged under War Ghoul's ActionLog entry
        List<ActionLogView> logs = t.game().views()
                .filter(ActionLogView.class::isInstance)
                .map(ActionLogView.class::cast)
                .toList();
        ActionLogView recruitLog = logs.stream()
                .filter(l -> "102144".equals(l.gameActionId()))
                .findFirst().orElseThrow();
        assertThat(logs).anySatisfy(l -> {
            assertThat(l.gameActionId()).isEqualTo(StandardGameActions.WAR_GHOUL_SACRIFICE);
            assertThat(l.parentId()).contains(recruitLog.id());
        });

        // 2. Recruiting a second War Ghoul with no other ally/retainer burns itself automatically
        warGhoulHand.burn(Region.ASH_HEAP);
        angel.set(Attributes.LOCKED, false);
        CardView warGhoulAlone = t.spawnHandCard(t.alice(), "102144");
        t.playAction(t.alice(), "102144", angel, warGhoulAlone);
        t.resolveCurrentActionUnblocked();
        assertThat(warGhoulAlone.region()).isEqualTo(Region.ASH_HEAP);

        // 3. War Ghoul in play prevents 1 damage in combat (2 damage -> 1 damage -> 5 -> 4 life)
        CardView ghoul = t.spawnAlly(t.alice(), "102144", 5);
        CombatView combat = CombatView.createStandalone(t.game(), ghoul.id(), bobVamp.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        bobVamp.set(Attributes.STRENGTH, 2);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        int ghoulPacketId = combat.pendingDamagePackets().stream()
                .filter(p -> ghoul.id().equals(p.targetMinionId()))
                .findFirst().orElseThrow().packetId();
        var preventEffect = combat.attachedEffects().stream()
                .filter(e -> "102144:prevent_1".equals(e.definition().id()))
                .findFirst().orElseThrow();
        t.preventDamage(t.alice(), ghoulPacketId, preventEffect.id(), "prevent", 1);
        while (t.game().view().currentCombat().isPresent()) {
            CombatView c = t.game().view().currentCombat().orElseThrow();
            var imp = c.impulsePlayerId().orElse(t.alice().id());
            t.passCombatImpulse(imp.equals(t.alice().id()) ? t.alice() : t.bob());
        }
        assertThat(ghoul.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        // 4. Outside combat, War Ghoul can lock and burn itself to burn a location
        assertThat(isUsable(t, "102144:burn_location", ghoul, ghoul)).isTrue();
        t.playAction(t.alice(), "102144:burn_location", ghoul, ghoul,
                Arg.of(Attributes.TARGET_CARD, bobLocation));
        assertThat(ghoul.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobLocation.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void monstrousFormInferiorGrantsCombatStrengthAndSuperiorLocksForStrengthManeuverOrPress() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView angel = t.spawnVampire(t.alice(), ANGEL, 7);
        CardView bobVamp = t.spawnVampire(t.bob(), ANSON, 8);
        CardView mfInf1 = t.spawnHandCard(t.alice(), "102253");
        CardView mfInf2 = t.spawnHandCard(t.alice(), "102253");
        CardView mfSup = t.spawnHandCard(t.alice(), "102253");

        // 1. [DOM][PRO] action attaches Monstrous Form to Ángel
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102253_2", angel, mfSup);
        t.resolveCurrentActionUnblocked();
        assertThat(mfSup.region()).isEqualTo(Region.IN_PLAY);
        assertThat(angel.attachedViews()).contains(mfSup);

        // 2. In combat BEFORE_RANGE: play [dom][pro] for +1 strength this combat (1 per round max)
        CombatView combat = CombatView.createStandalone(t.game(), angel.id(), bobVamp.id());
        assertThat(combat.effectiveStrength(angel.id())).isEqualTo(1);
        t.playAction(t.alice(), "102253", angel, mfInf1);
        assertThat(combat.effectiveStrength(angel.id())).isEqualTo(2);
        assertThat(isUsable(t, "102253", angel, mfInf2)).isFalse();

        // 3. Bob passes combat impulse back to Alice -> lock attached [DOM][PRO] Monstrous Form for +1 more strength
        t.passCombatImpulse(t.bob());
        assertThat(isUsable(t, "102253:strength", angel, mfSup)).isTrue();
        t.playAction(t.alice(), "102253:strength", angel, mfSup);
        assertThat(mfSup.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(combat.effectiveStrength(angel.id())).isEqualTo(3);
        assertThat(isUsable(t, "102253:strength", angel, mfSup)).isFalse();
    }

    @Test
    void sculptTheFleshDealsAggravatedAtInferiorAndAttachesUnlockDrainAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView angel = t.spawnVampire(t.alice(), ANGEL, 7);
        CardView bobVamp = t.spawnVampire(t.bob(), ANSON, 8);
        CardView sculptSup = t.spawnHandCard(t.alice(), "102260");

        // 1. [PRO]: +1 damage hand strike (2 normal damage: 8 -> 6) and attaches to opposing minion
        CombatView combat = CombatView.createStandalone(t.game(), angel.id(), bobVamp.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.playAction(t.alice(), "102260_2", angel, sculptSup);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        while (t.game().view().currentCombat().isPresent()) {
            CombatView c = t.game().view().currentCombat().orElseThrow();
            var imp = c.impulsePlayerId().orElse(t.alice().id());
            t.passCombatImpulse(imp.equals(t.alice().id()) ? t.alice() : t.bob());
        }
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(sculptSup.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobVamp.attachedViews()).contains(sculptSup);

        // 2. Mandatory unlock-phase burn on Bob's unlock phase: burns 1 blood (6 -> 5)
        t.enterUnlockPhase(t.bob());
        assertThat(isUsable(t, "102260:unlock_burn", t.bob(), sculptSup)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("102260:unlock_burn")
                .isMandatory(t.game(), sculptSup, t.bob())).isTrue();
        t.playAction(t.bob(), "102260:unlock_burn", t.bob(), sculptSup);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // 3. Any minion can burn Sculpt the Flesh as a +1 stealth action
        t.enterMinionPhase(t.bob());
        bobVamp.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), "102260:burn_card", bobVamp, sculptSup);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(sculptSup.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void childeOfTheRevolutionEntersAsAnarchClanVampireAndSearchesDiscipline() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView angel = t.spawnVampire(t.alice(), ANGEL, 7); // Tzimisce Baron
        CardView childe = t.spawnHandCard(t.alice(), "102246");
        CardView proteanInLib = t.spawnLibraryCard(t.alice(), PROTEAN);

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102246", angel, childe);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Card became a 1-cap Anarch Tzimisce vampire in READY with 0 blood
        assertThat(childe.region()).isEqualTo(Region.READY);
        assertThat(childe.optionalInteger(Attributes.CAPACITY, 0)).isEqualTo(1);
        assertThat(childe.optionalInteger(Attributes.BLOOD, -1)).isEqualTo(0);
        assertThat(CardRequirements.isVampire().test(t.game(), childe)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), childe)).isTrue();
        assertThat(CardRequirements.hasClan("Tzimisce").test(t.game(), childe)).isTrue();

        // Follow-up discipline search prompt opened -> attach Protean from library
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.CHILDE_REVOLUTION_DISCIPLINE);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, proteanInLib);
        assertThat(proteanInLib.region()).isEqualTo(Region.IN_PLAY);
        assertThat(childe.attachedViews()).contains(proteanInLib);
        assertThat(CardRequirements.hasDiscipline("pro").test(t.game(), childe)).isTrue();
    }

    @Test
    void piperLocksAnarchAndEmploysRetainerOrRecruitsAllyDirectlyFromHand() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView angel = t.spawnVampire(t.alice(), ANGEL, 7); // Ready unlocked Anarch with ANI
        CardView ravenSpy = t.spawnHandCard(t.alice(), RAVEN_SPY); // 1 blood retainer requiring ani
        CardView piper = t.spawnHandCard(t.alice(), "101401");

        t.enterMasterPhase(t.alice(), 1);
        t.playAction(t.alice(), "101401", t.alice(), piper,
                Arg.of(Attributes.TARGET_MINION, angel),
                Arg.of(Attributes.TARGET_CARD, ravenSpy));

        // Ángel locked, paid 1 blood, and employed Raven Spy without an action
        assertThat(angel.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(angel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(ravenSpy.region()).isEqualTo(Region.IN_PLAY);
        assertThat(angel.attachedViews()).contains(ravenSpy);
        assertThat(t.game().view().currentAction()).isEmpty();
    }
}
