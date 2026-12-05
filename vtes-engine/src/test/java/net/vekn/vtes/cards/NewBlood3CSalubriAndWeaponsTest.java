package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for New Blood III (Companion) Batch 1:
 * Salubri (NB3C:PS) — Righteous Blade (102359), Angel's Gift (102349), Anticipation (102350),
 * plus weapons Femur of Toomler (100720), AK-47 (100032), Assault Rifle (100107),
 * and Flamethrower (100742).
 */
class NewBlood3CSalubriAndWeaponsTest {

    // Matthias (Salubri, Cap 7, nec AUS FOR OBE)
    private static final String MATTHIAS = "200963";
    // Horatio (Tzimisce, Cap 2, vic)
    private static final String HORATIO = "200603";
    // Antonio Delgado (Lasombra, Cap 9, tha DOM OBT POT)
    private static final String ANTONIO = "200117";
    // Anson (Camarilla Toreador, Cap 8)
    private static final String ANSON = "200105";
    // Blood Fury (1 blood, [tha] strike card)
    private static final String BLOOD_FURY = "100201";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allBatch1CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("102359", "102349", "102350", "100720", "100032", "100107", "100742")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void righteousBladeDealsStrengthPlus1AndGrantsContinuePress() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView matthias = t.spawnVampire(t.alice(), MATTHIAS, 7);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView blade = t.spawnHandCard(t.alice(), "102359");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102359", matthias, blade);
        t.resolveCurrentActionUnblocked();
        assertThat(blade.region()).isEqualTo(Region.IN_PLAY);

        CombatView combat = CombatView.createStandalone(t.game(), matthias.id(), anson.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseWeaponStrike(t.alice(), blade);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        // Matthias strength 1 + 1 = 2 normal damage on Anson (8 -> 6)
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(anson.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(combat.availablePressGrants(matthias.id()))
                .anyMatch(p -> p.sourceId().equals(blade.id())
                        && p.grant().direction() == PressDirection.CONTINUE);
    }

    @Test
    void angelsGiftEquipsMeleeWeaponFromHandOrGrantsCloseManeuverAndLimit1PerRound() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView matthias = t.spawnVampire(t.alice(), MATTHIAS, 7);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView blade = t.spawnHandCard(t.alice(), "102359");
        CardView gift1 = t.spawnHandCard(t.alice(), "102349");
        CardView gift2 = t.spawnHandCard(t.alice(), "102349");

        CombatView combat = CombatView.createStandalone(t.game(), matthias.id(), anson.id());
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);

        // Play Angel's Gift mode 1: equip Righteous Blade from hand
        assertThat(isUsable(t, "102349", matthias, gift1)).isTrue();
        t.playAction(t.alice(), "102349", matthias, gift1, Arg.of(Attributes.TARGET_CARD, blade));
        assertThat(blade.region()).isEqualTo(Region.IN_PLAY);
        assertThat(matthias.attachedViews()).anyMatch(v -> v.id().equals(blade.id()));
        // Limit 1 Angel's Gift per round
        assertThat(isUsable(t, "102349_2", matthias, gift2)).isFalse();

        // Advance to round 2 and test mode 2: 1 optional maneuver to close range
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        combat.declarePress(t.alice().id(), blade.id(), "102359:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(combat.round()).isEqualTo(2);

        assertThat(isUsable(t, "102349_2", matthias, gift2)).isTrue();
        t.playAction(t.alice(), "102349_2", matthias, gift2);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(combat.attachedEffects())
                .anyMatch(e -> "102349:maneuver".equals(e.definition().id()));
    }

    @Test
    void anticipationInfAdds2DamageToMeleeWeaponAndSupCancelsStrikeCardWithoutPayingCost() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView matthias = t.spawnVampire(t.alice(), MATTHIAS, 7);
        CardView antonio = t.spawnVampire(t.bob(), ANTONIO, 9);
        CardView blade = t.attachInPlayCard(t.alice(), matthias, "102359");
        CardView anticipation1 = t.spawnHandCard(t.alice(), "102350");
        CardView anticipation2 = t.spawnHandCard(t.alice(), "102350");
        CardView bloodFury = t.spawnHandCard(t.bob(), BLOOD_FURY);

        CombatView combat = CombatView.createStandalone(t.game(), matthias.id(), antonio.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // 1. [aus] Anticipation with Righteous Blade -> strength 1 + 1 (blade) + 2 = 4 damage
        assertThat(isUsable(t, "102350", matthias, anticipation1)).isTrue();
        t.playAction(t.alice(), "102350", matthias, anticipation1, Arg.of(Attributes.TARGET_CARD, blade));

        // 2. Bob attempts Blood Fury (1 blood strike card) -> opens CANCEL_WINDOW -> Alice plays [AUS] Anticipation
        t.chooseAction(t.bob(), BLOOD_FURY, antonio, bloodFury);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(isUsable(t, "102350_2", matthias, anticipation2)).isTrue();
        t.chooseAction(t.alice(), "102350_2", matthias, anticipation2);
        t.passCancelWindow();

        // Matthias paid 1 blood (7 -> 6), Antonio did NOT pay Blood Fury's 1 blood (still 9),
        // Blood Fury went to ash heap, and Antonio must choose a strike again!
        assertThat(matthias.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(antonio.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(9);
        assertThat(bloodFury.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.declaredStrike(antonio.id())).isEmpty();

        // Antonio declares a normal hand strike; round resolves: Antonio takes 4 damage (9 -> 5)
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(antonio.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void femurOfToomlerAndFlamethrowerDealAggravatedDamage() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView horatio = t.spawnVampire(t.alice(), HORATIO, 2);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView femur = t.attachInPlayCard(t.alice(), horatio, "100720");
        CardView flamethrower = t.attachInPlayCard(t.bob(), anson, "100742");

        CombatView combat = CombatView.createStandalone(t.game(), horatio.id(), anson.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseWeaponStrike(t.alice(), femur);
        t.chooseWeaponStrike(t.bob(), flamethrower);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(t.damagePacketFor(anson).damageType()).isEqualTo(DamageType.AGGRAVATED);
        assertThat(t.damagePacketFor(anson).initialAmount()).isEqualTo(2); // strength 1 + 1
        assertThat(t.damagePacketFor(horatio).damageType()).isEqualTo(DamageType.AGGRAVATED);
        assertThat(t.damagePacketFor(horatio).initialAmount()).isEqualTo(2); // 2R agg
    }

    @Test
    void ak47GrantsLimitedAdditionalStrikeRestrictedToAk47AndAssaultRifleDeals4RWithManeuver() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView horatio = t.spawnVampire(t.alice(), HORATIO, 5);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView ak47 = t.attachInPlayCard(t.alice(), horatio, "100032");
        CardView assaultRifle = t.attachInPlayCard(t.bob(), anson, "100107");

        CombatView combat = CombatView.createStandalone(t.game(), horatio.id(), anson.id());
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        // Assault Rifle grants 1 optional maneuver to LONG
        assertThat(combat.availableManeuverGrants(anson.id()))
                .anyMatch(m -> m.sourceId().equals(assaultRifle.id()));
        t.passCombatImpulse(t.alice());
        combat.declareManeuver(t.bob().id(), assaultRifle.id(), "100107:maneuver", CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Pass 0: AK-47 deals 2R (Anson 8 -> 6), Assault Rifle deals 4R (Horatio 5 -> 1)
        t.chooseWeaponStrike(t.alice(), ak47);
        t.chooseWeaponStrike(t.bob(), assaultRifle);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // Pass 1 (additional strike from AK-47): Anson has 6 blood, Horatio has 1 blood, strikePass == 1
        assertThat(combat.strikePass()).isEqualTo(1);
        assertThat(anson.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(horatio.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Restricted to AK-47 only: another weapon or hand strike is rejected
        CardView extraBlade = t.attachInPlayCard(t.alice(), horatio, "102359");
        combat.setRange(CombatRange.CLOSE);
        assertThatThrownBy(() -> combat.chooseStrike(
                t.alice().id(), StrikeKind.WEAPON_STRIKE, extraBlade.id(), null, null, false, false))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Striking again with AK-47 works and deals another 2R (Anson 6 -> 4)
        t.chooseWeaponStrike(t.alice(), ak47);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(anson.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }
}
