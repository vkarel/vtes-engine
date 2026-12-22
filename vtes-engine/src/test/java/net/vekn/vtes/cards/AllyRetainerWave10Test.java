package net.vekn.vtes.cards;

import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests covering all 48 Wave 10 Retainers (20) and Allies (28).
 */
class AllyRetainerWave10Test {

    private static final String VAMP_THA = "201623";       // Abraham DuSable (Tremere, THA)
    private static final String VAMP_MINISTRY = "200001";  // Aabbt Kindred (Ministry)
    private static final String VAMP_BANU = "200004";      // Abd al-Rashid (Banu Haqim)
    private static final String VAMP_GARGOYLE = "200465";  // Ferox (Gargoyle)
    private static final String VAMP_NEC = "200019";       // Agaitas (NEC)
    private static final String VAMP_VIC = "200013";       // Adhiambo (ANI VIC)
    private static final String VAMP_POT_FOR = "201733";   // Aaradhya (ANI FOR POT PRE)
    private static final String VAMP_OBT = "201575";       // Alicia Cortez (CEL OBT)
    private static final String VAMP_TOREADOR = "200016";  // Adrianne (Toreador)
    private static final String LOCATION_CARD = "100035";  // Al's Army Apparatus (location)
    private static final String WEAPON_MELEE = "100139";   // Bastard Sword
    private static final String WEAPON_RANGED = "100001";  // .44 Magnum
    private static final String MASTER_DISC = "100070";    // Animalism (Master: discipline)

    @Test
    void all48Wave10CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> ids = List.of(
                // 20 Retainers
                "100427", "100428", "100626", "100692", "100833", "100891", "101017", "101018",
                "101148", "101164", "101320", "101556", "101612", "101644", "101734", "101750",
                "101873", "102107", "102191", "102210",
                // 28 Allies
                "100083", "100090", "100103", "100170", "100259", "100661", "100719", "100808",
                "100855", "100875", "100890", "100966", "101094", "101194", "101250", "101329",
                "101337", "101412", "101491", "101527", "101602", "101650", "101687", "101799",
                "101892", "101910", "102237", "102372");
        assertThat(ids).hasSize(48);
        for (String id : ids) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void retainersCombatDamageAndPreventionWork() {
        // 1. Elephant Guardian (100626): 2 close damage when fighting an acting minion
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_POT_FOR, 5);
            t.attachInPlayCard(t.bob(), b, "100626");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.chooseStrike(t.alice(), StrikeKind.DODGE);
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            assertThat(t.damagePacketFor(a).initialAmount()).isEqualTo(2);
        }

        // 2. Hatch the Viper (100891): [PRO][SER] prevent 1 + 2 close strike-resolution damage
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_POT_FOR, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView htv = t.attachInPlayCard(t.alice(), a, "100891");
            htv.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            CombatEffectView eff = t.findCombatEffectByCard(a, "100891");
            assertThat(eff.definition().preventionSpecs()).hasSize(1);
            t.chooseStrike(t.alice(), StrikeKind.DODGE);
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(2);
        }

        // 3. Razor Bat (101556): +1 intercept + 1R damage even at LONG range
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_GARGOYLE, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.attachInPlayCard(t.alice(), a, "101556");
            t.game().reconcile();

            assertThat(a.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
            CombatView c = t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            c.setRange(CombatRange.LONG);
            t.chooseStrike(t.alice(), StrikeKind.DODGE);
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(1);
        }

        // 4. Resplendent Protector (101612): prevent 1 each combat
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_TOREADOR, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.attachInPlayCard(t.alice(), a, "101612");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            assertThat(t.findCombatEffectByCard(a, "101612").definition().preventionSpecs()).hasSize(1);
        }

        // 5-7. Shade (101734), Wolf Companion (102191), Vengeful Spirit (102107): 1 close damage (+1 bleed on VS)
        for (String retId : List.of("101734", "102191", "102107")) {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_OBT, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.attachInPlayCard(t.alice(), a, retId);
            t.game().reconcile();

            if ("102107".equals(retId)) {
                assertThat(a.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
            }
            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.chooseStrike(t.alice(), StrikeKind.DODGE);
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(1);
        }

        // 8. Stone Dog (101873): Gargoyle rush D action + 1 close damage
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_GARGOYLE, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView dog = t.attachInPlayCard(t.alice(), a, "101873");
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "101873:rush", a, dog, CardTestHarness.Arg.of(Attributes.TARGET_MINION, b));
            t.resolveCurrentActionUnblocked();
            assertThat(t.currentCombat()).isNotNull();
            t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
            t.chooseStrike(t.alice(), StrikeKind.DODGE);
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(1);
        }

        // 9. Zombie (102210): burn as +1 stealth action to gain 2 blood
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_NEC, 2);
            CardView z = t.attachInPlayCard(t.alice(), a, "102210");
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "102210:consume", a, z);
            t.resolveCurrentActionUnblocked();
            assertThat(z.region()).isEqualTo(Region.ASH_HEAP);
            assertThat(a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        }
    }

    @Test
    void retainersStealthInterceptManeuverRangeAndTriggersWork() {
        // 10. Corpse Balloon (100427): [VIC] +1 intercept during directed action + maneuver round 1
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_VIC, 5);
            CardView cb = t.attachInPlayCard(t.bob(), b, "100427");
            cb.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.declareBleed(t.alice(), a);
            assertThat(b.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
            t.passActionImpulseTo(t.bob());
            t.declareBlock(t.bob(), b);
            t.passAllActionImpulse();
            CombatView c = t.currentCombat();
            t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
            t.maneuverFromCard(t.bob(), b, "100427", "maneuver", CombatRange.LONG);
            assertThat(c.range()).isEqualTo(CombatRange.LONG);
        }

        // 11. Corpse Minion (100428): burn X blood for +X intercept
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 5);
            a.set(Attributes.STEALTH, 1);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView cm = t.attachInPlayCard(t.bob(), b, "100428");
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            ActionView act = t.declareBleed(t.alice(), a);
            t.passActionImpulseTo(t.bob());
            t.declareBlock(t.bob(), b);
            t.passActionImpulseTo(t.bob());
            t.playAction(t.bob(), "100428:intercept", b, cm, CardTestHarness.Arg.of(Attributes.COUNTERS, "2"));
            assertThat(b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
            assertThat(act.optionalInteger(Attributes.INTERCEPT, 0)).isEqualTo(2);
        }

        // 12. Faithful Servant (100692): torpor vampire gains 1 blood at start of minion phase
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnTorporVampire(t.alice(), VAMP_THA, 0);
            t.attachInPlayCard(t.alice(), a, "100692");
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            assertThat(a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        }

        // 13-14. Giuseppe (100833) & Marijava Ghoul (101164): +1 stealth on Necromancy / Presence actions
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_POT_FOR, 5);
            t.attachInPlayCard(t.alice(), a, "101164");
            CardView preAction = t.spawnHandCard(t.alice(), "101819"); // Social Charm (pre)
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "101819", a, preAction);
            assertThat(a.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);
        }
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_NEC, 5);
            CardView giuseppe = t.attachInPlayCard(t.alice(), a, "100833");
            CardView necAction = t.spawnHandCard(t.alice(), "100318"); // Chair of Hades (nec)
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "100318", a, necAction,
                    CardTestHarness.Arg.of(Attributes.TARGET_CARD, giuseppe.id()));
            assertThat(a.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);
        }

        // 15. Jackal (101017): [ANI] +2 stealth when prey controls ready Ministry
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_POT_FOR, 5);
            t.spawnVampire(t.bob(), VAMP_MINISTRY, 4);
            CardView j = t.attachInPlayCard(t.alice(), a, "101017");
            j.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
            t.game().reconcile();

            assertThat(a.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(2);
        }

        // 16. Jackie Therman (101018): 1 optional maneuver each combat
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.attachInPlayCard(t.alice(), a, "101018");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.DETERMINE_RANGE, t.alice());
            t.maneuverFromCard(t.alice(), a, "101018", "maneuver", CombatRange.LONG);
            assertThat(c.range()).isEqualTo(CombatRange.LONG);
        }

        // 17. Malajit Chandramouli (101148): lock for +1 stealth; burns if action blocked
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_OBT, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            b.set(Attributes.INTERCEPT, 2);
            CardView mal = t.attachInPlayCard(t.alice(), a, "101148");
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            ActionView act = t.declareBleed(t.alice(), a);
            t.passActionImpulseTo(t.bob());
            t.declareBlock(t.bob(), b);
            t.passActionImpulseTo(t.alice());
            t.playAction(t.alice(), "101148:stealth", a, mal);
            assertThat(act.stealth()).isEqualTo(1);
            assertThat(mal.optionalBoolean(Attributes.LOCKED, false)).isTrue();
            t.passAllActionImpulse();
            assertThat(mal.region()).isEqualTo(Region.ASH_HEAP);
        }

        // 18. Omael Kuman (101320): burn 1 blood before range round 1 to set LONG
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_BANU, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView om = t.attachInPlayCard(t.alice(), a, "101320");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "101320:set_long", a, om);
            assertThat(a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
            assertThat(c.range()).isEqualTo(CombatRange.LONG);
        }

        // 19. Robert Carter (101644): +2 bleed & mandatory unlock phase choice burns 1 blood or Carter
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 3);
            CardView rc = t.attachInPlayCard(t.alice(), a, "101644");
            t.game().reconcile();

            assertThat(a.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);
            t.enterUnlockPhase(t.alice());
            t.playAction(t.alice(), "101644:unlock", t.alice(), rc,
                    CardTestHarness.Arg.of(Attributes.OPTION, "BURN_BLOOD"));
            assertThat(a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        }

        // 20. Shaman (101750): +1 intercept & shuffle into library for +1 stealth
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 5);
            a.set(Attributes.SECT, Sect.LAIBON.name());
            CardView sh = t.attachInPlayCard(t.alice(), a, "101750");
            for (int i = 0; i < 7; i++) {
                t.spawnHandCard(t.alice(), "100318");
            }
            CardView blocker = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.game().reconcile();

            assertThat(a.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
            t.enterMinionPhase(t.alice());
            ActionView act = t.declareBleed(t.alice(), a);
            t.passActionImpulseTo(t.bob());
            t.declareBlock(t.bob(), blocker);
            t.passActionImpulseTo(t.alice());
            t.playAction(t.alice(), "101750:stealth", a, sh);
            assertThat(act.stealth()).isEqualTo(1);
            assertThat(sh.region()).isEqualTo(Region.LIBRARY);
        }
    }

    @Test
    void alliesBurnEquipLocationSearchAndBloodActionsWork() {
        // 21. Arcanum Investigator (100083): burns prey equipment
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "100083", 2);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView eq = t.attachInPlayCard(t.bob(), b, WEAPON_MELEE);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "100083:burn_equip", ally, ally, CardTestHarness.Arg.of(Attributes.TARGET_CARD, eq));
            t.resolveCurrentActionUnblocked();
            assertThat(eq.region()).isEqualTo(Region.ASH_HEAP);
        }

        // 22. Arms Dealer (100090): searches library for weapon to hand, then discards a card
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "100090", 1);
            CardView w = t.spawnLibraryCard(t.alice(), WEAPON_MELEE);
            CardView discardable = t.spawnHandCard(t.alice(), LOCATION_CARD);
            for (int i = 0; i < 6; i++) {
                t.spawnHandCard(t.alice(), LOCATION_CARD);
            }
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "100090:find_weapon", ally, ally);
            t.resolveCurrentActionUnblocked();
            t.provideArg(t.alice(), Attributes.TARGET_CARD, w);
            t.provideArg(t.alice(), Attributes.TARGET_CARD, discardable);
            assertThat(w.region()).isEqualTo(Region.HAND);
            assertThat(discardable.region()).isEqualTo(Region.ASH_HEAP);
        }

        // 23. The Bruisers (100259): burns prey location
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "100259", 2);
            CardView loc = t.spawnInPlayCard(t.bob(), LOCATION_CARD);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "100259:burn_location", ally, ally, CardTestHarness.Arg.of(Attributes.TARGET_CARD, loc));
            t.resolveCurrentActionUnblocked();
            assertThat(loc.region()).isEqualTo(Region.ASH_HEAP);
        }

        // 24. Felix "Fix" Hessian (100719): +1 stealth 1 pool burns location
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "100719", 2);
            CardView loc = t.spawnInPlayCard(t.bob(), LOCATION_CARD);
            int poolBefore = t.alice().pool();
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "100719:burn_location", ally, ally, CardTestHarness.Arg.of(Attributes.TARGET_CARD, loc));
            t.resolveCurrentActionUnblocked();
            assertThat(loc.region()).isEqualTo(Region.ASH_HEAP);
            assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        }

        // 25. Gregory Winter (100855): steal blood, burn torpor vamp +2 life, unlock decay -1 life
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "100855", 4);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView torp = t.spawnTorporVampire(t.bob(), VAMP_OBT, 0);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "100855:steal_blood", ally, ally, CardTestHarness.Arg.of(Attributes.TARGET_MINION, b));
            t.resolveCurrentActionUnblocked();
            assertThat(b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
            assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);

            ally.set(Attributes.LOCKED, false);
            t.playAction(t.alice(), "100855:burn_torpor", ally, ally, CardTestHarness.Arg.of(Attributes.TARGET_MINION, torp));
            t.resolveCurrentActionUnblocked();
            assertThat(torp.region()).isEqualTo(Region.ASH_HEAP);
            assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(7);

            t.enterUnlockPhase(t.alice());
            assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(6);
        }

        // 26-27. Leonardo (101094) & Procurer (101491): add 1 blood to ready vampire
        for (String[] pair : new String[][]{{"101094", "101094:add_blood"}, {"101491", "101491:add_blood"}}) {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), pair[0], 2);
            CardView v = t.spawnVampire(t.alice(), VAMP_THA, 2);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), pair[1], ally, ally, CardTestHarness.Arg.of(Attributes.TARGET_MINION, v));
            t.resolveCurrentActionUnblocked();
            assertThat(v.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        }

        // 28. Mehemet (101194): burns prey Master: Discipline & 1 blood
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "101194", 2);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView md = t.attachInPlayCard(t.bob(), b, MASTER_DISC);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "101194:strip_disc", ally, ally, CardTestHarness.Arg.of(Attributes.TARGET_CARD, md));
            t.resolveCurrentActionUnblocked();
            assertThat(md.region()).isEqualTo(Region.ASH_HEAP);
            assertThat(b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        }

        // 29. ECTU Operative (102237): burns torpor vampire + has 1R strike & maneuver
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "102237", 3);
            CardView torp = t.spawnTorporVampire(t.bob(), VAMP_OBT, 0);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "102237:burn_torpor", ally, ally, CardTestHarness.Arg.of(Attributes.TARGET_MINION, torp));
            t.resolveCurrentActionUnblocked();
            assertThat(torp.region()).isEqualTo(Region.ASH_HEAP);
        }
    }

    @Test
    void alliesCombatStrikesFirstStrikeManeuversAndPressesWork() {
        // 30. Asanbonsam Ghoul (100103): +1 directed intercept + sets close range round 1 on block
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 4);
            CardView ally = t.spawnAlly(t.bob(), "100103", 3);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.declareBleed(t.alice(), a);
            assertThat(ally.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
            t.passActionImpulseTo(t.bob());
            t.declareBlock(t.bob(), ally);
            t.passAllActionImpulse();
            CombatView c = t.currentCombat();
            assertThat(c.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)).isTrue();
            assertThat(c.range()).isEqualTo(CombatRange.CLOSE);
        }

        // 31. Black Spiral Buddy (100170): agg hand + mandatory limited additional strike each round + unlock heal
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "100170", 2);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(ally, b, CombatStep.CHOOSE_STRIKES, t.alice());
            assertThat(c.handStrikeDamageType(ally.id())).isEqualTo(DamageType.AGGRAVATED);
            t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            t.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> mandatory limited additional strike pass 1
            assertThat(c.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
            assertThat(c.strikePass()).isEqualTo(1);
            c.enterEndOfCombat();
            t.finishCombat();
            t.enterUnlockPhase(t.alice());
            assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        }

        // 32. Escaped Mental Patient (100661): agg +1 strike burns self at end of combat
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "100661", 1);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.game().reconcile();

            t.startCombatAtStep(ally, b, CombatStep.CHOOSE_STRIKES, t.alice());
            CombatEffectView eff = t.findCombatEffect("100661:agg_strike");
            t.chooseCardStrike(t.alice(), StrikeKind.HAND_STRIKE, eff, "100661:agg_strike");
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            t.passCombatStep(); // GAIN_ADDITIONAL_STRIKE
            t.passCombatStep(); // PRESS
            t.passCombatStep(); // END_OF_ROUND
            t.passCombatStep(); // END_OF_COMBAT -> burns ally
            assertThat(ally.region()).isEqualTo(Region.ASH_HEAP);
        }

        // 33. Gargoyle Slave (100808): forbids ranged weapon + prevent 1 + heal <3
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "100808", 2);
            CardView gun = t.attachInPlayCard(t.alice(), ally, WEAPON_RANGED);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "100808:heal", ally, ally);
            t.resolveCurrentActionUnblocked();
            assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

            CombatView c = t.startCombatAtStep(ally, b, CombatStep.CHOOSE_STRIKES, t.alice());
            assertThat(c.legalStrikeCandidates(ally.id()).stream()
                    .noneMatch(sc -> gun.id().equals(sc.weaponCardId()))).isTrue();
            assertThat(t.findCombatEffect("100808:combat").definition().preventionSpecs()).hasSize(1);
        }

        // 34. Harzomatuili (100890): agg hand + maneuver + burn 1 life for +1 intercept
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 5);
            CardView ally = t.spawnAlly(t.bob(), "100890", 4);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            a.set(Attributes.STEALTH, 1);
            ActionView act = t.declareBleed(t.alice(), a);
            t.passActionImpulseTo(t.bob());
            t.declareBlock(t.bob(), ally);
            t.passActionImpulseTo(t.bob());
            t.playAction(t.bob(), "100890:intercept", ally, ally);
            assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
            assertThat(act.intercept()).isEqualTo(1);
        }

        // 35. Impundulu (100966): 1R strike + maneuver + steal 1 blood
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "100966", 1);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "100966:steal", ally, ally, CardTestHarness.Arg.of(Attributes.TARGET_MINION, b));
            t.resolveCurrentActionUnblocked();
            assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
            assertThat(b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        }

        // 36. Muddled Vampire Hunter (101250): First Strike with 4 strength
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "101250", 1);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 2);
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(ally, b, CombatStep.CHOOSE_STRIKES, t.alice());
            assertThat(c.legalStrikeCandidates(ally.id()).stream()
                    .anyMatch(sc -> sc.kind() == StrikeKind.HAND_STRIKE && sc.firstStrike())).isTrue();
            t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(4);
        }

        // 37. Order of Hermes Cabal (101329): 1R aggravated strike
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "101329", 2);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            t.game().reconcile();

            t.startCombatAtStep(ally, b, CombatStep.CHOOSE_STRIKES, t.alice());
            CombatEffectView eff = t.findCombatEffect("101329:combat");
            t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, eff, "101329:strike");
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(t.damagePacketFor(b).damageType()).isEqualTo(DamageType.AGGRAVATED);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(1);
        }

        // 38. Outcast Mage (101337): 2R strike + maneuver
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "101337", 2);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(ally, b, CombatStep.DETERMINE_RANGE, t.alice());
            t.maneuverFromCard(t.alice(), ally, "101337", "maneuver", CombatRange.LONG);
            assertThat(c.range()).isEqualTo(CombatRange.LONG);
            t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
            CombatEffectView eff = t.findCombatEffect("101337:combat");
            t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, eff, "101337:strike");
            t.chooseStrike(t.bob(), StrikeKind.NONE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(2);
        }

        // 39. Qetu the Evil Doer (101527): press to end + shuffles into owner library when burned
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "101527", 3);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            t.game().reconcile();

            t.startCombatAtStep(ally, b, CombatStep.PRESS, t.alice());
            assertThat(t.findCombatEffect("101527:combat").definition().pressGrants().getFirst().direction())
                    .isEqualTo(PressDirection.END);
            t.pushAndHandle(Events.changeMinionRegion(ally.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            assertThat(ally.region()).isEqualTo(Region.LIBRARY);
        }

        // 40. Renegade Garou (101602): limited add strike + maneuver + heal
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "101602", 2);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(ally, b, CombatStep.GAIN_ADDITIONAL_STRIKE, t.alice());
            // [PIB 20121028]: Renegade Garou's limited additional strike is mandatory and granted automatically.
            t.passCombatImpulse(t.alice());
            t.passCombatImpulse(t.bob());
            assertThat(c.strikePass()).isEqualTo(1);
            assertThat(c.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
            assertThat(t.findCombatEffect("101602:maneuver").definition().maneuverGrants()).hasSize(1);
        }
    }

    @Test
    void alliesRemainingStrikesStealthInterceptBleedAndManeuverGrantsWork() {
        // 41. Gypsies (100875): +1 stealth
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "100875", 1);
            t.game().reconcile();
            assertThat(ally.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);
        }

        // 42. Political Antagonist (101412): lock for Ventrue antitribu +1 intercept during political action
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_POT_FOR, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            b.set(Attributes.CLAN, "Ventrue antitribu");
            CardView ally = t.spawnAlly(t.bob(), "101412", 1);
            CardView pol = t.spawnHandCard(t.alice(), "100059"); // Anarchist Uprising
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "100059", a, pol);
            t.passActionImpulseTo(t.bob());
            t.declareBlock(t.bob(), b);
            t.passActionImpulseTo(t.bob());
            t.playAction(t.bob(), "101412:intercept", b, ally);
            assertThat(ally.optionalBoolean(Attributes.LOCKED, false)).isTrue();
            assertThat(t.currentAction().intercept()).isEqualTo(1);
        }

        // 43. Rom Gypsy (101650): lock for Ravnos +1 stealth
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 5);
            a.set(Attributes.CLAN, "Ravnos");
            CardView ally = t.spawnAlly(t.alice(), "101650", 2);
            CardView blocker = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            ActionView act = t.declareBleed(t.alice(), a);
            t.passActionImpulseTo(t.bob());
            t.declareBlock(t.bob(), blocker);
            t.passActionImpulseTo(t.alice());
            t.playAction(t.alice(), "101650:stealth", a, ally);
            assertThat(ally.optionalBoolean(Attributes.LOCKED, false)).isTrue();
            assertThat(act.stealth()).isEqualTo(1);
        }

        // 44-45. Scapelli (101687: 2R + press continue) & The Slashers (101799: 1R)
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "101687", 3);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.game().reconcile();

            t.startCombatAtStep(ally, b, CombatStep.CHOOSE_STRIKES, t.alice());
            CombatEffectView eff = t.findCombatEffect("101687:combat");
            assertThat(eff.definition().pressGrants().getFirst().direction()).isEqualTo(PressDirection.CONTINUE);
            t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, eff, "101687:strike");
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(2);
        }
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "101799", 3);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            t.game().reconcile();

            t.startCombatAtStep(ally, b, CombatStep.CHOOSE_STRIKES, t.alice());
            CombatEffectView eff = t.findCombatEffect("101799:combat");
            t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, eff, "101799:strike");
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(1);
        }

        // 46. Succubus (101892): agg hand + burn 1 life for +1 bleed
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "101892", 3);
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            ActionView act = t.declareBleed(t.alice(), ally);
            t.playAction(t.alice(), "101892:bleed_boost", ally, ally);
            assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
            assertThat(act.bleedAmount()).isEqualTo(1);
        }

        // 47. Survivalist (101910): lock to give Brujah antitribu 1 maneuver
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 5);
            a.set(Attributes.CLAN, "Brujah antitribu");
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView ally = t.spawnAlly(t.alice(), "101910", 1);
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.DETERMINE_RANGE, t.alice());
            t.playAction(t.alice(), "101910:grant_maneuver", a, ally);
            assertThat(ally.optionalBoolean(Attributes.LOCKED, false)).isTrue();
            assertThat(c.range()).isEqualTo(CombatRange.LONG);
        }

        // 48. Caoera (102372): steal 1 blood -> 3 life -> +1 bleed
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView ally = t.spawnAlly(t.alice(), "102372", 2);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            t.game().reconcile();

            assertThat(ally.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(0);
            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "102372:steal", ally, ally, CardTestHarness.Arg.of(Attributes.TARGET_MINION, b));
            t.resolveCurrentActionUnblocked();
            assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
            assertThat(ally.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(1);
        }
    }
}
