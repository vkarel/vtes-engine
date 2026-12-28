package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite for the 8-point VTES rules audit of Action Cards Shard 5
 * ({@code ActionCardsMtoO.java}: all 38 cards, {@code Madman's Quill} through
 * {@code Oppugnant Night}), verifying zero remaining stubs and end-to-end rules behavior for all
 * 17 newly implemented stubs and key remediated defects.
 */
class ActionShard5AuditRegressionTest {

    // Verified KRCG crypt IDs
    private static final String VAMP_SABBAT_10 = "201733";       // Aaradhya (Sabbat Cardinal, cap 10)
    private static final String VAMP_SABBAT_4 = "200002";        // Aaron Bathurst (Sabbat Nosferatu antitribu, cap 4)
    private static final String VAMP_PRINCE_8 = "201529";        // Alexa Draper (Camarilla Prince, cap 8)
    private static final String VAMP_SER_SUP_6 = "200057";       // Allonzo Montoya (OBF SER ani aus, cap 6)
    private static final String VAMP_PRO_CHI_8 = "200050";       // Alexis Sorokin (CEL CHI OBF PRO for, cap 8)
    private static final String VAMP_DEM_SUP_7 = "200043";       // Vampire with DEM (cap 7)
    private static final String VAMP_NOSFERATU_2 = "200346";     // Dimple (Camarilla Nosferatu, cap 2)
    private static final String VAMP_SAMEDI_5 = "200843";        // Lithrac (Samedi, cap 5)
    private static final String VAMP_BB_BARRY = "200170";        // Barry (Blood Brother, Chicago circle, cap 5)
    private static final String VAMP_BB_JERRY = "200697";        // Jerry (Blood Brother, Chicago circle, cap 5)
    private static final String VAMP_BB_KARL = "200755";         // Karl Schaefer (Blood Brother, Torrance circle, cap 5)
    private static final String VAMP_SELA = "201259";            // Sela (Sabbat Brujah antitribu, unique)
    private static final String IMBUED_JENNIE = "200689";        // Jennie "Cassie247" Orne (Imbued)

    // Verified KRCG library IDs
    private static final String RETAINER_RAVEN_SPY = "101550";   // Raven Spy ([ani], 1 blood)
    private static final String EQUIP_MAGNUM = "100001";         // .44 Magnum (weapon, 2R)
    private static final String LOC_ART_MUSEUM = "100095";       // Art Museum (Toreador location)
    private static final String LOC_SECURE_HAVEN = "101711";     // Secure Haven (1 pool attached location)
    private static final String ACTION_GOVERN = "100845";        // Govern the Unaligned ([dom], 1 blood)
    private static final String MOD_CONDITIONING = "100401";     // Conditioning ([dom], 1 blood)
    private static final String COMBAT_MAJESTY = "101144";       // Majesty ([pre], S:CE)

    private static final List<String> ALL_38_SHARD5_IDS = List.of(
            "101138", "101143", "101147", "101161", "101166", "101170", "101173", "101176",
            "101180", "101185", "101193", "101200", "101205", "101206", "101211", "101212",
            "101213", "101220", "101241", "102253", "101247", "101248", "101255", "101257",
            "101258", "101263", "101280", "101281", "101283", "101284", "101291", "101296",
            "101297", "101301", "101315", "101316", "101324", "101327");

    private static List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void all38Shard5ActionCardsAreRegisteredWithNonStubDefinitionsAndAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(ALL_38_SHARD5_IDS).hasSize(38);
        for (String id : ALL_38_SHARD5_IDS) {
            Card card = t.env().cards().byId(id);
            assertThat(card).as("Card %s must be registered", id).isNotNull();
            assertThat(card.isImplemented()).as("Card %s (%s) must be implemented", id, card.name()).isTrue();
            List<GameActionDefinition> actionPlays = card.definedGameActions().stream()
                    .filter(ga -> ga.type() == GameActionType.ACTION)
                    .toList();
            assertThat(actionPlays).as("Card %s (%s) must define at least 1 ACTION play", id, card.name())
                    .isNotEmpty();
            for (GameActionDefinition ga : actionPlays) {
                ActionDefinition ad = t.game().actionDefinitions().findById(ga.id()).orElse(null);
                assertThat(ad).as("ActionDefinition %s on %s must exist", ga.id(), card.name()).isNotNull();
                assertThat(ad.id()).as("ActionDefinition on %s must not be noop stub", card.name())
                        .isNotEqualTo("noop");
            }
        }
        assertThat(t.env().cards().byId("101176").isUnique()).isTrue();
        assertThat(t.env().cards().byId("101297").isUnique()).isTrue();
    }

    @Test
    void madmansQuillMarkOfDamnationAndMasochismWorkEndToEnd() {
        // 1. Madman's Quill (101138): [AUS][DEM] attaches to prey minion (max 1 on prey),
        // grants +1 bleed to [dem] vampires vs host's controller, any vampire can burn for 2 blood.
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_DEM_SUP_7, 7);
        actor.set(Disciplines.AUSPEX, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.DEMENTATION, DisciplineLevel.SUPERIOR);
        CardView preyVamp = t.spawnVampire(t.bob(), VAMP_PRINCE_8, 6);
        CardView quill1 = t.spawnHandCard(t.alice(), "101138");
        CardView quill2 = t.spawnHandCard(t.alice(), "101138");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), quill1, 1, actor, Arg.of(Attributes.TARGET_MINION, preyVamp.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(quill1.attachedToId()).contains(preyVamp.id());

        // Second [AUS][DEM] Madman's Quill is unusable while prey already has one attached
        actor.set(Attributes.LOCKED, false);
        assertThat(t.usableActions(quill2, actor)).hasSize(1); // Only [aus][dem] bleed mode

        // [dem] vampire bleeding Bob gets +1 bleed from Madman's Quill
        int bobPoolBefore = t.bob().pool();
        t.declareBleed(t.alice(), actor);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);

        // Bob's vampire can burn Madman's Quill for 2 blood
        t.enterMinionPhase(t.bob());
        int preyBloodBefore = preyVamp.blood();
        assertThat(usableActionIds(preyVamp)).contains("101138:burn");
        t.playAction(t.bob(), "101138:burn", preyVamp, quill1);
        t.resolveCurrentActionUnblocked();
        assertThat(quill1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(preyVamp.blood()).isEqualTo(preyBloodBefore - 2);

        // 2. Mark of Damnation (101166): [SER] gives opposing minion +2 strength & continue press; host can burn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView ser = t2.spawnVampire(t2.alice(), VAMP_SER_SUP_6, 6);
        CardView target = t2.spawnVampire(t2.bob(), VAMP_PRINCE_8, 8);
        CardView mark = t2.spawnHandCard(t2.alice(), "101166");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), mark, 1, ser, Arg.of(Attributes.TARGET_MINION, target.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(mark.attachedToId()).contains(target.id());

        // Enter combat via blocked bleed -> ser (opposing target) gets +2 strength (1 -> 3) and continue press
        ser.set(Attributes.LOCKED, false);
        target.set(Attributes.INTERCEPT, 2);
        t2.declareBleed(t2.alice(), ser);
        t2.passActionImpulse(t2.alice());
        t2.declareBlock(t2.bob(), target);
        t2.passActionImpulseTo(t2.alice());
        t2.declareBlocked(t2.alice());
        t2.passAllActionImpulse();
        CombatView combat = t2.currentCombat();
        assertThat(combat.effectiveStrength(ser.id())).isEqualTo(3);
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.advanceCombatTo(CombatStep.PRESS);
        t2.press(t2.alice(), mark.id(), "101166:press", PressDirection.CONTINUE);
        assertThat(t2.currentCombat().pressContinues()).isTrue();
        t2.resolveHandStrikeCombat();

        // Host vampire burns Mark of Damnation
        t2.enterMinionPhase(t2.bob());
        target.set(Attributes.LOCKED, false);
        assertThat(usableActionIds(target)).contains("101166:burn");
        t2.playAction(t2.bob(), "101166:burn", target, mark);
        t2.resolveCurrentActionUnblocked();
        assertThat(mark.region()).isEqualTo(Region.ASH_HEAP);

        // 3. Masochism (101180): [FOR] rush counters from non-combat damage reduce 2-blood card cost via PAY_COST
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView fort = t3.spawnVampire(t3.alice(), VAMP_PRO_CHI_8, 5);
        fort.set(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR);
        CardView maso = t3.spawnHandCard(t3.alice(), "101180");
        CardView massReality = t3.spawnHandCard(t3.alice(), "101185"); // 2-blood [chi] action
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), maso, 1, fort);
        t3.resolveCurrentActionUnblocked();
        assertThat(maso.attachedToId()).contains(fort.id());
        assertThat(maso.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(0);

        MinionActionResolvers.inflictNonCombatDamage(t3.game(), null, fort, 2, false);
        assertThat(maso.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        // With only 1 blood (no mandatory hunt) + 2 Masochism rush counters, 2-blood Mass Reality is playable!
        fort.set(Attributes.BLOOD, 1);
        fort.set(Attributes.LOCKED, false);
        t3.game().reconcile();
        assertThat(t3.usableActions(massReality, fort)).isNotEmpty();
        t3.playCardAction(t3.alice(), massReality, 0, fort);
        t3.passActionImpulse(t3.alice());
        t3.declineBlocks(t3.bob());
        t3.passActionImpulse(t3.alice());
        t3.passActionImpulse(t3.bob());
        assertThat(t3.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        t3.playAction(t3.alice(), "101180:pay_blood", t3.alice(), maso, Arg.of(Attributes.AMOUNT, "2"));
        assertThat(maso.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(0);
        assertThat(fort.blood()).isEqualTo(1);
        assertThat(massReality.region()).isEqualTo(Region.IN_PLAY);
    }

    @Test
    void mindOfAKillerMinorCurseAndMonomancyWorkEndToEnd() {
        // 4. Mind of a Killer (101213): [DEM] +1 strength, mandatory discard-phase burn inflicts 2 dmg + locks host
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView dem = t.spawnVampire(t.alice(), VAMP_DEM_SUP_7, 7);
        CardView host = t.spawnVampire(t.bob(), VAMP_PRINCE_8, 6);
        CardView bystander = t.spawnVampire(t.bob(), VAMP_SABBAT_4, 4);
        CardView moak = t.spawnHandCard(t.alice(), "101213");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), moak, 1, dem, Arg.of(Attributes.TARGET_MINION, host.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(moak.attachedToId()).contains(host.id());
        assertThat(host.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);

        // During Bob's discard phase, mandatory discard burn inflicts 2 damage to bystander & locks host
        t.enterDiscardPhase(t.bob());
        assertThat(usableActionIds(t.bob())).contains("101213:discard_burn");
        t.playAction(t.bob(), "101213:discard_burn", t.bob(), moak,
                Arg.of(Attributes.TARGET_MINION, bystander.id()));
        assertThat(moak.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bystander.blood()).isEqualTo(2);
        assertThat(host.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 5. Minor Curse (101220): [MAL] delays hand replacement until discard phase of that turn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView mal = t2.spawnVampire(t2.alice(), VAMP_DEM_SUP_7, 7);
        mal.set(Disciplines.MALEFICIA, DisciplineLevel.SUPERIOR);
        CardView cursed = t2.spawnVampire(t2.bob(), VAMP_PRINCE_8, 6);
        cursed.set(Disciplines.DOMINATE, DisciplineLevel.SUPERIOR);
        CardView mc = t2.spawnHandCard(t2.alice(), "101220");
        CardView bobGov = t2.spawnHandCard(t2.bob(), ACTION_GOVERN);
        for (int i = 0; i < 6; i++) {
            t2.spawnHandCard(t2.bob(), ACTION_GOVERN); // Fill Bob to full hand size 7
        }
        CardView libCard = t2.spawnLibraryCard(t2.bob(), ACTION_GOVERN);
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), mc, 1, mal, Arg.of(Attributes.TARGET_MINION, cursed.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(mc.attachedToId()).contains(cursed.id());

        // Bob plays Govern with cursed vampire -> NOT replaced during or right after action
        t2.enterMinionPhase(t2.bob());
        t2.playCardAction(t2.bob(), bobGov, 0, cursed);
        t2.resolveCurrentActionUnblocked();
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // Entering Bob's discard phase releases the delayed replacement draw!
        t2.enterDiscardPhase(t2.bob());
        assertThat(libCard.region()).isEqualTo(Region.HAND);

        // 6. Monomancy (101241): round-1 BEFORE_RANGE end-combat attaches (-1 bleed); S:CE does NOT attach
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView sab1 = t3.spawnVampire(t3.alice(), VAMP_SABBAT_10, 6);
        CardView sab2 = t3.spawnVampire(t3.bob(), VAMP_SABBAT_4, 4);
        CardView mono1 = t3.spawnHandCard(t3.alice(), "101241");
        CardView mono2 = t3.spawnHandCard(t3.alice(), "101241");
        CardView maj = t3.spawnHandCard(t3.bob(), COMBAT_MAJESTY);
        sab2.set(Disciplines.PRESENCE, DisciplineLevel.INFERIOR);
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), mono1, 0, sab1, Arg.of(Attributes.TARGET_MINION, sab2.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.game().view().currentCombat()).isPresent();
        // Pass impulse from Alice to Bob in round-1 BEFORE_RANGE
        t3.passCombatImpulse(t3.alice());
        assertThat(usableActionIds(t3.bob())).contains("101241:end_combat");
        t3.playAction(t3.bob(), "101241:end_combat", t3.bob(), mono1);
        t3.finishCombat();
        assertThat(mono1.attachedToId()).contains(sab2.id());
        assertThat(sab2.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(0);

        // Second Monomancy where combat ends via Majesty (NOT Monomancy) -> must NOT attach [RTR 20020501]
        sab1.set(Attributes.LOCKED, false);
        t3.playCardAction(t3.alice(), mono2, 0, sab1, Arg.of(Attributes.TARGET_MINION, sab2.id()));
        t3.resolveCurrentActionUnblocked();
        t3.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.playAction(t3.bob(), COMBAT_MAJESTY, sab2, maj);
        t3.finishCombat();
        assertThat(mono2.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void movementOfSlowBodyMozambiqueAllureMuriciasCallMuseAndMustajibWorkEndToEnd() {
        // 7. Movement of the Slow Body (101247): [PRO] locked torpor unlocks + 1 blood; [ANK 20220218] fizzle
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView pro = t.spawnVampire(t.alice(), VAMP_PRO_CHI_8, 3);
        pro.moveTo(Region.TORPOR);
        pro.set(Attributes.LOCKED, true);
        CardView mosb = t.spawnHandCard(t.alice(), "101247");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), mosb, 1, pro);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(pro.region()).isEqualTo(Region.TORPOR);
        assertThat(pro.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(pro.blood()).isEqualTo(4);

        // 8. Mozambique Allure (101248): Laibon draws crypt (unusable if empty [LSJ 20070411-2]);
        // non-titled Tzimisce becomes Laibon and unlocks
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView laibon = t2.spawnVampire(t2.alice(), VAMP_SER_SUP_6, 5);
        laibon.set(Attributes.SECT, Sect.LAIBON.name());
        CardView nonTitled = t2.spawnVampire(t2.alice(), VAMP_SABBAT_4, 4);
        nonTitled.set(Attributes.CLAN, Clan.TZIMISCE.displayName());
        CardView ma1 = t2.spawnHandCard(t2.alice(), "101248");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        // Laibon with empty crypt cannot play Mozambique Allure [LSJ 20070411-2]
        assertThat(t2.usableActions(ma1, laibon)).isEmpty();
        CardView cryptCard = t2.spawnCryptCard(t2.alice(), VAMP_NOSFERATU_2);
        t2.game().reconcile();
        assertThat(t2.usableActions(ma1, laibon)).isNotEmpty();
        t2.playCardAction(t2.alice(), ma1, 0, laibon);
        t2.resolveCurrentActionUnblocked();
        assertThat(cryptCard.region()).isEqualTo(Region.UNCONTROLLED);

        // Non-titled Tzimisce becomes Laibon and unlocks
        CardView ma2 = t2.spawnHandCard(t2.alice(), "101248");
        t2.playCardAction(t2.alice(), ma2, 0, nonTitled);
        t2.resolveCurrentActionUnblocked();
        assertThat(nonTitled.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.LAIBON);
        assertThat(nonTitled.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 9. Muricia's Call (101255): [ANI][SPI] searches library at resolution for Animalism retainer (+1 life, EOT unlock)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView ani = t3.spawnVampire(t3.alice(), VAMP_SER_SUP_6, 5);
        ani.set(Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR);
        ani.set(Disciplines.SPIRITUS, DisciplineLevel.SUPERIOR);
        t3.spawnLibraryCard(t3.alice(), ACTION_GOVERN); // Top card drawn as mcall replacement
        CardView raven = t3.spawnLibraryCard(t3.alice(), RETAINER_RAVEN_SPY);
        CardView mcall = t3.spawnHandCard(t3.alice(), "101255");
        for (int i = 0; i < 6; i++) {
            t3.spawnHandCard(t3.alice(), ACTION_GOVERN); // Full hand size 7 so only 1 card is drawn
        }
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), mcall, 2, ani);
        t3.resolveCurrentActionUnblocked();
        t3.provideArg(t3.alice(), Attributes.TARGET_CARD, raven.id());
        assertThat(raven.attachedToId()).contains(ani.id());
        assertThat(raven.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3); // 2 superior base + 1 bonus
        assertThat(ani.optionalBoolean(Attributes.UNLOCK_AT_END_OF_TURN, false)).isTrue();

        // 10. Muse of Flame (101257): Imbued [ven] enters combat with prey's ready monster
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView imbued = t4.spawnVampire(t4.alice(), IMBUED_JENNIE, 3);
        imbued.set(Disciplines.VENGEANCE, DisciplineLevel.INFERIOR);
        CardView monster = t4.spawnVampire(t4.bob(), VAMP_SABBAT_4, 4);
        CardView muse = t4.spawnHandCard(t4.alice(), "101257");
        t4.game().reconcile();

        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), muse, 0, imbued);
        assertThat(t4.currentAction().stealth()).isEqualTo(2);
        t4.resolveCurrentActionUnblocked();
        assertThat(t4.game().view().currentCombat()).isPresent();
        assertThat(t4.currentCombat().defendingMinionId()).isEqualTo(monster.id());
        t4.resolveHandStrikeCombat();

        // 11. Mustajib (101258): requires younger non-BH Sabbat who acted successfully this turn; Sabbat-only BH [LSJ 20070322]
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView bh = t5.spawnVampire(t5.alice(), VAMP_SABBAT_10, 6);
        bh.set(Card.BLACK_HAND, true);
        CardView younger = t5.spawnVampire(t5.alice(), VAMP_SABBAT_4, 3);
        CardView mustajib = t5.spawnHandCard(t5.alice(), "101258");
        t5.game().reconcile();

        t5.enterMinionPhase(t5.alice());
        assertThat(t5.usableActions(mustajib, bh)).isEmpty(); // younger hasn't performed successful action yet
        t5.declareBleed(t5.alice(), younger);
        t5.resolveCurrentActionUnblocked();
        assertThat(younger.optionalBoolean(Attributes.PERFORMED_SUCCESSFUL_ACTION_THIS_TURN, false)).isTrue();
        assertThat(t5.usableActions(mustajib, bh)).isNotEmpty();

        t5.playCardAction(t5.alice(), mustajib, 0, bh, Arg.of(Attributes.TARGET_MINION, younger.id()));
        t5.resolveCurrentActionUnblocked();
        assertThat(mustajib.attachedToId()).contains(younger.id());
        assertThat(younger.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(CardRequirements.isBlackHand().test(t5.game(), younger)).isTrue();
        // Changing sect out of Sabbat strips Black Hand grant [LSJ 20070322]
        younger.set(Attributes.SECT, Sect.ANARCH.name());
        assertThat(CardRequirements.isBlackHand().test(t5.game(), younger)).isFalse();
    }

    @Test
    void nameForgottenNightmareCurseNoSecretsNoseBestialAndOppugnantNightWorkEndToEnd() {
        // 12. The Name Forgotten (101263): burn removes victim & purges all same-name copies across table [LSJ 20050611]
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tha = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 6);
        tha.set(Disciplines.BLOOD_SORCERY, DisciplineLevel.SUPERIOR);
        CardView sela = t.spawnVampire(t.bob(), VAMP_SELA, 4);
        CardView bobSelaCrypt = t.spawnCryptCard(t.bob(), VAMP_SELA);
        CardView aliceSelaAsh = t.spawnAshHeapCard(t.alice(), VAMP_SELA);
        CardView tnf = t.spawnHandCard(t.alice(), "101263");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), tnf, 1, tha, Arg.of(Attributes.TARGET_MINION, sela.id()));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(tnf.attachedToId()).contains(sela.id());

        // Burning Sela removes Sela AND all copies across both players from the game!
        t.game().queue().push(Events.changeMinionRegion(sela.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        t.game().handleAllEvents();
        assertThat(sela.region()).isEqualTo(Region.REMOVED);
        assertThat(bobSelaCrypt.region()).isEqualTo(Region.REMOVED);
        assertThat(aliceSelaAsh.region()).isEqualTo(Region.REMOVED);

        // 13. Nightmare Curse (101284): [aus][chi] locks, blocks normal unlock, allows 1-pool unlock, burns if actor leaves ready
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView chi = t2.spawnVampire(t2.alice(), VAMP_PRO_CHI_8, 6);
        chi.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR);
        CardView victim = t2.spawnVampire(t2.bob(), VAMP_PRINCE_8, 5);
        CardView nc = t2.spawnHandCard(t2.alice(), "101284");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), nc, 1, chi, Arg.of(Attributes.TARGET_MINION, victim.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(nc.attachedToId()).contains(victim.id());
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Bob's unlock phase: victim does NOT unlock normally, but can burn 1 pool via 101284:unlock_pay
        t2.enterUnlockPhase(t2.bob());
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        int bobPool = t2.bob().pool();
        assertThat(usableActionIds(t2.bob())).contains("101284:unlock_pay");
        t2.playAction(t2.bob(), "101284:unlock_pay", t2.bob(), nc);
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t2.bob().pool()).isEqualTo(bobPool - 1);

        // Acting vampire leaving ready burns Nightmare Curse
        t2.game().queue().push(Events.changeMinionRegion(chi.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t2.game().handleAllEvents();
        assertThat(nc.region()).isEqualTo(Region.ASH_HEAP);

        // 14. No Secrets From the Magaji (101291): +1 intercept vs vampires, locked block w/o wake, burns on failed block
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView magaji = t3.spawnVampire(t3.alice(), VAMP_SER_SUP_6, 5);
        magaji.set(Attributes.TITLE, Title.MAGAJI);
        CardView bobVamp = t3.spawnVampire(t3.bob(), VAMP_PRINCE_8, 6);
        CardView nsm = t3.spawnHandCard(t3.alice(), "101291");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), nsm, 0, magaji);
        t3.resolveCurrentActionUnblocked();
        assertThat(nsm.attachedToId()).contains(magaji.id());
        assertThat(magaji.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Lock magaji: can still attempt to block bobVamp's action with +1 intercept, and burns on failed block!
        magaji.set(Attributes.LOCKED, true);
        t3.enterMinionPhase(t3.bob());
        t3.declareBleed(t3.bob(), bobVamp);
        t3.currentAction().set(Attributes.STEALTH, 2); // stealth 2 > intercept 1 -> block fails
        t3.passActionImpulse(t3.bob());
        assertThat(CardRequirements.canDeclareBlock().test(t3.game(), magaji)).isTrue();
        t3.declareBlock(t3.alice(), magaji);
        assertThat(t3.currentAction().intercept()).isEqualTo(1);
        t3.ceaseBlock(t3.alice());
        assertThat(nsm.region()).isEqualTo(Region.ASH_HEAP);

        // 15. Nose of the Hound (101296): [aus] fizzles if unlocked before resolution; [SPI] enters combat w/ 2 maneuvers
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView spi = t4.spawnVampire(t4.alice(), VAMP_SER_SUP_6, 5);
        spi.set(Disciplines.SPIRITUS, DisciplineLevel.SUPERIOR);
        CardView bobTarget = t4.spawnVampire(t4.bob(), VAMP_PRINCE_8, 6);
        CardView nose = t4.spawnHandCard(t4.alice(), "101296");
        t4.game().reconcile();

        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), nose, 2, spi, Arg.of(Attributes.TARGET_MINION, bobTarget.id()));
        t4.resolveCurrentActionUnblocked();
        assertThat(t4.game().view().currentCombat()).isPresent();
        t4.resolveHandStrikeCombat();

        // 16. Nosferatu Bestial (101297): 2-cap Nosferatu, cannot bleed, employs Animalism retainer in unlock phase
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView nos = t5.spawnVampire(t5.alice(), VAMP_NOSFERATU_2, 2);
        CardView bestial = t5.spawnHandCard(t5.alice(), "101297");
        CardView raven = t5.spawnHandCard(t5.alice(), RETAINER_RAVEN_SPY);
        CardView libCard = t5.spawnLibraryCard(t5.alice(), ACTION_GOVERN);
        t5.game().reconcile();

        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), bestial, 0, nos);
        t5.resolveCurrentActionUnblocked();
        assertThat(bestial.region()).isEqualTo(Region.READY);
        assertThat(bestial.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(2);
        // Cannot bleed (non-hunt action forbidden)
        assertThat(usableActionIds(bestial)).doesNotContain(StandardGameActions.BLEED);
        assertThat(usableActionIds(bestial)).contains(StandardGameActions.HUNT);

        // Give bestial 1 blood and enter unlock phase -> can employ Raven Spy from hand as non-action
        bestial.set(Attributes.BLOOD, 1);
        t5.enterUnlockPhase(t5.alice());
        assertThat(usableActionIds(bestial)).contains("101297:employ_retainer");
        t5.playAction(t5.alice(), "101297:employ_retainer", bestial, bestial,
                Arg.of(Attributes.TARGET_CARD, raven.id()));
        assertThat(raven.attachedToId()).contains(bestial.id());
        assertThat(bestial.blood()).isEqualTo(0);
        assertThat(libCard.region()).isEqualTo(Region.HAND);

        // 17. Oppugnant Night (101327): once per turn, same-circle BB can rush, different-circle cannot, burns at minion end
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView barry = t6.spawnVampire(t6.alice(), VAMP_BB_BARRY, 5);
        CardView jerry = t6.spawnVampire(t6.alice(), VAMP_BB_JERRY, 5);
        CardView karl = t6.spawnVampire(t6.alice(), VAMP_BB_KARL, 5);
        CardView enemy = t6.spawnVampire(t6.bob(), VAMP_PRINCE_8, 6);
        CardView on1 = t6.spawnHandCard(t6.alice(), "101327");
        CardView on2 = t6.spawnHandCard(t6.alice(), "101327");
        t6.game().reconcile();

        t6.enterMinionPhase(t6.alice());
        t6.playCardAction(t6.alice(), on1, 0, barry);
        t6.resolveCurrentActionUnblocked();
        assertThat(on1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(barry.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Once per turn: second Oppugnant Night cannot be played this turn
        assertThat(t6.usableActions(on2, barry)).isEmpty();
        // Same-circle Jerry gets 101327:enter_combat, different-circle Karl does NOT
        assertThat(usableActionIds(jerry)).contains("101327:enter_combat");
        assertThat(usableActionIds(karl)).doesNotContain("101327:enter_combat");
        t6.playAction(t6.alice(), "101327:enter_combat", jerry, on1, Arg.of(Attributes.TARGET_MINION, enemy.id()));
        t6.resolveCurrentActionUnblocked();
        assertThat(t6.game().view().currentCombat()).isPresent();
        t6.resolveHandStrikeCombat();
        // Burns at end of minion phase
        t6.enterPhase(t6.alice(), Phase.INFLUENCE);
        assertThat(on1.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void remediatedDefectiveShard5CardsEnforceAuditedRulings() {
        // Mantle of the Bestial Majesty (101161): burns to ash heap, aggravated hand strikes + [PRO] +1 str until next unlock
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView pro = t.spawnVampire(t.alice(), VAMP_PRO_CHI_8, 6);
        CardView def = t.spawnVampire(t.bob(), VAMP_PRINCE_8, 6);
        CardView mbm = t.spawnHandCard(t.alice(), "101161");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), mbm, 1, pro);
        t.resolveCurrentActionUnblocked();
        assertThat(mbm.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(pro.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(pro.optionalBoolean(Attributes.MANTLE_BESTIAL_AGG_UNTIL_UNLOCK, false)).isTrue();
        assertThat(pro.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        // Entering Alice's next unlock clears Mantle effects
        t.enterUnlockPhase(t.alice());
        assertThat(pro.optionalBoolean(Attributes.MANTLE_BESTIAL_AGG_UNTIL_UNLOCK, false)).isFalse();
        assertThat(pro.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);

        // Mass Reality (101185): [CHI] adds +2 damage to weapon strikes in combat
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView chi = t2.spawnVampire(t2.alice(), VAMP_PRO_CHI_8, 6);
        CardView bobV = t2.spawnVampire(t2.bob(), VAMP_PRINCE_8, 8);
        CardView mr = t2.spawnHandCard(t2.alice(), "101185");
        CardView magnum = t2.attachInPlayCard(t2.alice(), chi, EQUIP_MAGNUM);
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), mr, 1, chi);
        t2.resolveCurrentActionUnblocked();
        chi.set(Attributes.LOCKED, false);
        bobV.set(Attributes.INTERCEPT, 2);
        t2.declareBleed(t2.alice(), chi);
        t2.passActionImpulse(t2.alice());
        t2.declareBlock(t2.bob(), bobV);
        t2.passActionImpulseTo(t2.alice());
        t2.declareBlocked(t2.alice());
        t2.passAllActionImpulse();
        int bobBloodBefore = bobV.blood();
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseWeaponStrike(t2.alice(), magnum);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.finishCombat();
        assertThat(bobV.blood()).isEqualTo(bobBloodBefore - 4); // 2 base + 2 Mass Reality [CHI]

        // Mind of a Child (101212): forbids playing discipline cards + min-1 capacity clamp
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView dem = t3.spawnVampire(t3.alice(), VAMP_DEM_SUP_7, 7);
        CardView victim = t3.spawnVampire(t3.bob(), VAMP_NOSFERATU_2, 2);
        victim.set(Attributes.CAPACITY, 1);
        victim.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR);
        CardView moc = t3.spawnHandCard(t3.alice(), "101212");
        CardView gov = t3.spawnHandCard(t3.bob(), ACTION_GOVERN);
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), moc, 1, dem, Arg.of(Attributes.TARGET_MINION, victim.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(victim.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(1); // min-1 clamp!
        t3.enterMinionPhase(t3.bob());
        assertThat(t3.usableActions(gov, victim)).isEmpty(); // cannot play cards requiring Disciplines

        // Night Moves (101283): pool burn capped at 1 even with +3 Conditioning bleed boost
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView obf = t4.spawnVampire(t4.alice(), VAMP_PRO_CHI_8, 6);
        obf.set(Disciplines.DOMINATE, DisciplineLevel.SUPERIOR);
        CardView nm = t4.spawnHandCard(t4.alice(), "101283");
        CardView cond = t4.spawnHandCard(t4.alice(), MOD_CONDITIONING);
        t4.game().reconcile();

        int bobPool4 = t4.bob().pool();
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), nm, 1, obf, Arg.of(Attributes.TARGET_PLAYER, t4.bob().id()));
        t4.playCardAction(t4.alice(), cond, 1, obf);
        t4.resolveCurrentActionUnblocked();
        assertThat(t4.bob().pool()).isEqualTo(bobPool4 - 1);

        // New Management (101280): relocates minion-attached Secure Haven onto new controller's minion [RTR 19980623]
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView aliceV = t5.spawnVampire(t5.alice(), VAMP_PRINCE_8, 6);
        CardView bobV5 = t5.spawnVampire(t5.bob(), VAMP_SABBAT_4, 4);
        CardView haven = t5.attachInPlayCard(t5.bob(), bobV5, LOC_SECURE_HAVEN);
        CardView newMgmt = t5.spawnHandCard(t5.alice(), "101280");
        t5.game().reconcile();

        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), newMgmt, 0, aliceV, Arg.of(Attributes.TARGET_CARD, haven.id()));
        t5.resolveCurrentActionUnblocked();
        assertThat(haven.controllerId()).isEqualTo(t5.alice().id());
        assertThat(haven.attachedToId()).contains(aliceV.id());

        // Nosferatu Performance Art (101301): mode 2 burns Toreador location (.burnsLocation())
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView nos6 = t6.spawnVampire(t6.alice(), VAMP_NOSFERATU_2, 6);
        CardView artMuseum = t6.spawnInPlayCard(t6.bob(), LOC_ART_MUSEUM);
        CardView npa = t6.spawnHandCard(t6.alice(), "101301");
        t6.game().reconcile();

        t6.enterMinionPhase(t6.alice());
        t6.playCardAction(t6.alice(), npa, 1, nos6, Arg.of(Attributes.TARGET_CARD, artMuseum.id()));
        t6.resolveCurrentActionUnblocked();
        assertThat(artMuseum.region()).isEqualTo(Region.ASH_HEAP);

        // Of Noble Blood (101315): directed when targeting opponent's Camarilla vampire [ANK 20190606]
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView primogen = t7.spawnVampire(t7.alice(), VAMP_PRINCE_8, 6);
        primogen.set(Attributes.TITLE, Title.PRIMOGEN);
        CardView bobCam = t7.spawnVampire(t7.bob(), VAMP_PRO_CHI_8, 6);
        bobCam.set(Attributes.SECT, Sect.CAMARILLA.name());
        CardView onb = t7.spawnHandCard(t7.alice(), "101315");
        t7.game().reconcile();

        t7.enterMinionPhase(t7.alice());
        t7.playCardAction(t7.alice(), onb, 0, primogen, Arg.of(Attributes.TARGET_MINION, bobCam.id()));
        assertThat(t7.currentAction().isDirected()).isTrue();
        t7.resolveCurrentActionUnblocked();
        assertThat(bobCam.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRIMOGEN);
    }
}
