package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.crypt.CryptCardsPtoQ;
import net.vekn.vtes.cards.crypt.CryptCardsSaToSe;
import net.vekn.vtes.cards.crypt.CryptCardsShToSz;
import net.vekn.vtes.cards.crypt.CryptCardsUtoV;
import net.vekn.vtes.cards.crypt.CryptCardsWtoZ;

import java.util.UUID;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 12C Group 2 Part 2 crypt vampires (28 special-text vampires:
 * {@code 200844}, {@code 200898}, {@code 200910}, {@code 201022}, {@code 201042}, {@code 201121},
 * {@code 201127}, {@code 201152}, {@code 201175}, {@code 201182}, {@code 201184}, {@code 201190},
 * {@code 201236}, {@code 201237}, {@code 201259}, {@code 201310}, {@code 201311}, {@code 201331},
 * {@code 201355}, {@code 201367}, {@code 201412}, {@code 201413}, {@code 201439}, {@code 201473},
 * {@code 201488}, {@code 201489}, {@code 201495}, {@code 201500}).
 */
class VampireWave12CTest {

    private static final String VAMP_NOSFERATU = "200064";      // Amadeo (Nosferatu, cap 3)
    private static final String VAMP_MINISTRY = "200777";       // Khalil Anvari (Ministry, cap 3)
    private static final String VAMP_TREMERE = "200031";        // Aisling Sturbridge (Tremere, cap 5)
    private static final String VAMP_SABBAT_OLDER = "200842";   // Lisette Vizquel (Sabbat Bishop, cap 6)
    private static final String VAMP_BISHOP_2 = "201140";       // Quentin (Sabbat Bishop, cap 9)
    private static final String VAMP_BISHOP_3 = "201451";       // Virgil (Sabbat Bishop, cap 8)
    private static final String VAMP_UNTITLED_NON_SAB = "200669"; // Jan Pieterzoon (Camarilla, cap 7)

    private static final String CARD_REVENANT = "101628";       // Tzimisce Retainer (1 blood)
    private static final String CARD_BLOOD_FURY = "100201";     // [tha] Combat strike (1 blood)
    private static final String CARD_APPORTATION = "100077";    // [tha] Combat non-strike (0 blood)
    private static final String CARD_POLITICAL = "100059";      // Anarchist Uprising (Political Action)
    private static final String CARD_SER_COMBAT = "101727";     // Serpent's Numbing Kiss ([ser] Combat)
    private static final String CARD_SER_ACTION = "100395";     // Concordance ([dai]/[ser] Action, 1 blood)
    private static final String CARD_OOT_MASTER = "101103";     // Life Boon (Out-of-turn Master)
    private static final String CARD_BASTARD_SWORD = "100139";  // Melee weapon Equipment
    private static final String CARD_TAJDID = "101927";         // Tajdid (Master)
    private static final String CARD_KALIS_FANG = "101032";     // Kali's Fang (Banu Haqim Equipment, 2 pool)
    private static final String CARD_CONTRACT = "100420";       // Contract (Master)
    private static final String CARD_FILLER = "100199";         // Blood Doll (Master)

    @Test
    void costModifiersAndClanSectTitleRequirementsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tailor = t.spawnVampire(t.alice(), "200844", 8);
        CardView magdelena = t.spawnVampire(t.alice(), "200898", 2);
        CardView marcellus = t.spawnVampire(t.alice(), "200910", 8);
        CardView murat = t.spawnVampire(t.alice(), "201022", 7);
        CardView philip = t.spawnVampire(t.alice(), "201121", 7);
        CardView regina = t.spawnVampire(t.alice(), "201175", 10);
        CardView rex = t.spawnVampire(t.alice(), "201184", 3);
        CardView victor = t.spawnVampire(t.alice(), "201439", 7);

        CardView bobNosferatu = t.spawnVampire(t.bob(), VAMP_NOSFERATU, 3);
        CardView bobMinistry = t.spawnVampire(t.bob(), VAMP_MINISTRY, 3);
        t.game().reconcile();

        Card revenant = t.game().cards().byId(CARD_REVENANT);
        Card bloodFury = t.game().cards().byId(CARD_BLOOD_FURY);
        Card apportation = t.game().cards().byId(CARD_APPORTATION);
        Card political = t.game().cards().byId(CARD_POLITICAL);
        Card serCombat = t.game().cards().byId(CARD_SER_COMBAT);

        // Little Tailor of Prague (200844): Tzimisce/[vic] allies & retainers cost -1 blood/pool
        var tailorCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), revenant, null, GameActionType.ACTION, tailor, t.alice(), null, 1, 0, 0, 0));
        assertThat(tailorCost.bloodCost()).isZero();

        // Magdelena Schaefer (200898): [tha] strike cards cost +1 blood; non-strike [tha] unaffected
        var magStrike = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), bloodFury, null, GameActionType.COMBAT, magdelena, t.alice(), null, 1, 0, 0, 0));
        assertThat(magStrike.bloodCost()).isEqualTo(2);
        var magNonStrike = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), apportation, null, GameActionType.COMBAT, magdelena, t.alice(), null, 0, 0, 0, 0));
        assertThat(magNonStrike.bloodCost()).isZero();

        // Marcellus (200910): while ready, political actions cost Nosferatu +1 blood (non-Nosferatu +0)
        var nosPol = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), political, null, GameActionType.ACTION, bobNosferatu, t.bob(), null, 0, 0, 0, 0));
        assertThat(nosPol.bloodCost()).isEqualTo(1);
        var nonNosPol = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), political, null, GameActionType.ACTION, marcellus, t.alice(), null, 0, 0, 0, 0));
        assertThat(nonNosPol.bloodCost()).isZero();

        // Murat (201022): [ser] combat cards cost Ministry +1 blood when in combat with Murat
        var serOutside = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), serCombat, null, GameActionType.COMBAT, bobMinistry, t.bob(), null, 1, 0, 0, 0));
        assertThat(serOutside.bloodCost()).isEqualTo(1);
        CombatView combat = t.startStandaloneCombat(murat, bobMinistry);
        var serInCombat = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), serCombat, null, GameActionType.COMBAT, bobMinistry, t.bob(), null, 1, 0, 0, 0));
        assertThat(serInCombat.bloodCost()).isEqualTo(2);
        combat.enterEndOfCombat();
        t.finishCombat();

        // Regina Giovanni (201175): allies & retainers cost Regina -1 blood/pool
        var reginaCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), revenant, null, GameActionType.ACTION, regina, t.alice(), null, 1, 0, 0, 0));
        assertThat(reginaCost.bloodCost()).isZero();

        // Rex, The Necronomist (201184): combat cards cost Rex +1 blood
        var rexCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), apportation, null, GameActionType.COMBAT, rex, t.alice(), null, 0, 0, 0, 0));
        assertThat(rexCost.bloodCost()).isEqualTo(1);

        // Philip van Vermeer IV (201121): plays cards requiring Ventrue as if Ventrue (not Ventrue outside card play)
        assertThat(CardRequirements.hasClan("Ventrue").test(t.game(), philip)).isFalse();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), philip, "100928", GameActionType.ACTION,
                () -> CardRequirements.hasClan("Ventrue").test(t.game(), philip))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), philip, "100928", GameActionType.ACTION,
                () -> CardRequirements.hasAnyClan("Ventrue", "Toreador").test(t.game(), philip))).isTrue();

        // Victor Gerard (201439): Anarch; plays cards requiring Camarilla, and while Baron also Prince
        // ([LSJ 20050119]: alias applies only during normal card play, never outside card play)
        assertThat(victor.optionalEnum(Attributes.SECT, Sect.class, null)).isEqualTo(Sect.ANARCH);
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), victor)).isFalse();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), victor, "100928", GameActionType.ACTION,
                () -> CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), victor))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), victor, "100928", GameActionType.ACTION,
                () -> CardRequirements.hasTitle(Title.PRINCE).test(t.game(), victor))).isFalse();
        victor.set(Attributes.TITLE, Title.BARON);
        assertThat(CardRequirements.hasTitle(Title.PRINCE).test(t.game(), victor)).isFalse();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), victor, "100928", GameActionType.ACTION,
                () -> CardRequirements.hasTitle(Title.PRINCE).test(t.game(), victor))).isTrue();
    }

    @Test
    void activeAbilitiesAndSearchesWork() {
        // 3-player table: Alice -> prey Bob -> prey Carol (Alice's predator is Carol)
        CardTestHarness t = CardTestHarness.threePlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();
        PlayerView carol = t.carol();

        // Fill hands to 7 so auto-draw never pulls test library cards prematurely
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(alice, CARD_FILLER);
            t.spawnHandCard(bob, CARD_FILLER);
            t.spawnHandCard(carol, CARD_FILLER);
        }

        CardView nefertiti = t.spawnVampire(alice, "201042", 10);
        CardView pochtli = t.spawnVampire(alice, "201127", 8);
        CardView rafaele = t.spawnVampire(alice, "201152", 6);
        CardView spiridonas = t.spawnVampire(alice, "201310", 9);
        CardView synesios = t.spawnVampire(alice, "201331", 8);
        CardView tereza = t.spawnVampire(alice, "201355", 8);
        CardView thomas = t.spawnVampire(alice, "201367", 4);
        CardView urShulgi = t.spawnVampire(alice, "201413", 11);
        CardView wolf = t.spawnVampire(alice, "201473", 4);
        CardView yongSun = t.spawnVampire(alice, "201488", 10);
        CardView yusuf = t.spawnVampire(alice, "201495", 5);
        CardView zahir = t.spawnVampire(alice, "201500", 6);

        CardView bobTremere = t.spawnVampire(bob, VAMP_TREMERE, 5);
        CardView bobMinistry = t.spawnVampire(bob, VAMP_MINISTRY, 3);

        // Library & ash heap fixtures
        CardView tajdid = t.spawnLibraryCard(alice, CARD_TAJDID);
        CardView sword = t.spawnLibraryCard(alice, CARD_BASTARD_SWORD);
        CardView contract = t.spawnLibraryCard(alice, CARD_CONTRACT);
        CardView ash1 = t.spawnAshHeapCard(alice, CARD_FILLER);
        CardView ash2 = t.spawnAshHeapCard(alice, CARD_FILLER);
        CardView bobCryptTop = t.spawnCryptCard(bob, VAMP_NOSFERATU);
        bobCryptTop.set(Attributes.INDEX, 0);
        CardView bobCryptSecond = t.spawnCryptCard(bob, VAMP_MINISTRY);
        bobCryptSecond.set(Attributes.INDEX, 1);
        t.game().reconcile();

        // Ur-Shulgi (201413): unlock phase search library for Tajdid to hand
        t.enterUnlockPhase(alice);
        t.playAction(alice, "201413:search_tajdid", alice, urShulgi,
                CardTestHarness.Arg.of(CryptCardHelpers.SEARCH_LIBRARY_CARD, tajdid));
        assertThat(tajdid.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        t.discardDownToHandSize(alice, tajdid);

        // Minion phase actions
        t.enterMinionPhase(alice);

        // Nefertiti (201042): +1 stealth D action costing 1 blood puts 1 corruption counter on prey's minion
        int nefBlood = nefertiti.blood();
        t.playAction(alice, "201042:put_corruption_counter", nefertiti, nefertiti,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMinistry));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(nefertiti.blood()).isEqualTo(nefBlood - 1);
        assertThat(MinionActionResolvers.corruptionCounters(bobMinistry, alice.id())).isEqualTo(1);

        // Pochtli (201127): +1 stealth action moves up to 2 library cards from ash heap to library
        t.playAction(alice, "201127:ash_to_library", pochtli, pochtli,
                CardTestHarness.Arg.of(CryptCardsPtoQ.POCHTLI_CARD_1, ash1),
                CardTestHarness.Arg.of(CryptCardsPtoQ.POCHTLI_CARD_2, ash2));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(ash1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.LIBRARY);
        assertThat(ash2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.LIBRARY);

        // Rafaele Giovanni (201152): D action bleeds controller's predator (Carol, not prey Bob)
        int carolPool = carol.pool();
        t.playAction(alice, "201152:bleed_predator", rafaele, rafaele,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, carol));
        t.resolveCurrentActionUnblocked();
        assertThat(carol.pool()).isEqualTo(carolPool - 2); // Rafaele has inherent bleed 2

        // Spiridonas (201310): once/turn burn X+2 blood for +X bleed on current bleed action
        int bobPoolBeforeSpir = bob.pool();
        int spirBlood = spiridonas.blood();
        t.declareBleed(alice, spiridonas);
        t.playAction(alice, "201310:burn_for_bleed", spiridonas, spiridonas,
                CardTestHarness.Arg.of(Attributes.AMOUNT, "2")); // costs 4 blood for +2 bleed (total 3)
        t.resolveCurrentActionUnblocked();
        assertThat(spiridonas.blood()).isEqualTo(spirBlood - 4);
        assertThat(bob.pool()).isEqualTo(bobPoolBeforeSpir - 3);

        // Tereza Rostas (201355): D action costing 2 blood steals the Edge
        t.game().view().set(Attributes.EDGE_HOLDER, bob.id());
        int terBlood = tereza.blood();
        t.playAction(alice, "201355:steal_edge", tereza, tereza,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, bob));
        t.resolveCurrentActionUnblocked();
        assertThat(tereza.blood()).isEqualTo(terBlood - 2);
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).contains(alice.id());

        // Thomas Steed (201367): +1 stealth action searches library for melee weapon to hand & discards down
        t.playAction(alice, "201367:search_melee_weapon", thomas, thomas,
                CardTestHarness.Arg.of(CryptCardHelpers.SEARCH_LIBRARY_CARD, sword));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(sword.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(alice.optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();
        while (alice.optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)) {
            CardView discard = alice.hand().stream()
                    .filter(c -> !c.id().equals(sword.id()))
                    .findFirst().orElseThrow();
            if (t.game().view().currentGameAction().isPresent()) {
                t.provideArg(alice, Attributes.TARGET_CARD, discard);
            } else {
                t.playAction(alice, StandardGameActions.FRAGMENT_DISCARD, alice, alice,
                        CardTestHarness.Arg.of(Attributes.TARGET_CARD, discard));
            }
        }
        assertThat(alice.hand()).hasSizeLessThanOrEqualTo(alice.handSize());

        // Zahir (201500): +1 stealth action searches library for contract card to hand & discards down
        t.playAction(alice, "201500:search_contract", zahir, zahir,
                CardTestHarness.Arg.of(CryptCardHelpers.SEARCH_LIBRARY_CARD, contract));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(contract.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(alice.optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();
        while (alice.optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)) {
            CardView discard = alice.hand().stream()
                    .filter(c -> !c.id().equals(contract.id()))
                    .findFirst().orElseThrow();
            if (t.game().view().currentGameAction().isPresent()) {
                t.provideArg(alice, Attributes.TARGET_CARD, discard);
            } else {
                t.playAction(alice, StandardGameActions.FRAGMENT_DISCARD, alice, alice,
                        CardTestHarness.Arg.of(Attributes.TARGET_CARD, discard));
            }
        }
        assertThat(alice.hand()).hasSizeLessThanOrEqualTo(alice.handSize());

        // Yong-Sun (201488): D action burns top card of prey's crypt
        t.playAction(alice, "201488:burn_prey_crypt", yongSun, yongSun,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, bob));
        t.resolveCurrentActionUnblocked();
        assertThat(bobCryptTop.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(bobCryptSecond.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.CRYPT);

        // Wolf Valentine (201473): 1 optional press to continue combat vs Tremere (not vs non-Tremere)
        CombatView wolfVsTremere = t.startStandaloneCombat(wolf, bobTremere);
        wolfVsTremere.set(Attributes.COMBAT_STEP, CombatStep.PRESS);
        wolfVsTremere.set(Attributes.IMPULSE_PLAYER, alice.id());
        t.playAction(alice, "201473:tremere_press", wolf, wolf);
        assertThat(wolf.isUsedInCombat("201473:tremere_press")).isTrue();
        wolfVsTremere.enterEndOfCombat();
        t.finishCombat();

        CombatView wolfVsMinistry = t.startStandaloneCombat(wolf, bobMinistry);
        wolfVsMinistry.set(Attributes.COMBAT_STEP, CombatStep.PRESS);
        wolfVsMinistry.set(Attributes.IMPULSE_PLAYER, alice.id());
        assertThat(wolf.card().gameActions(t.game())
                .filter(a -> "201473:tremere_press".equals(a.id()))
                .findFirst().orElseThrow()
                .isUsable(t.game(), wolf, wolf)).isFalse();
        wolfVsMinistry.enterEndOfCombat();
        t.finishCombat();

        // Yusuf (201495): after successful equip of Banu Haqim equipment, unlock during discard phase
        CardView kalisFang = t.spawnHandCard(alice, CARD_KALIS_FANG);
        String equipActionId = t.game().cards().byId(CARD_KALIS_FANG)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, equipActionId, yusuf, kalisFang);
        t.resolveCurrentActionUnblocked();
        assertThat(yusuf.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(yusuf.optionalBoolean(CryptCardsWtoZ.YUSUF_UNLOCK_READY, false)).isTrue();
        t.enterDiscardPhase(alice);
        t.playAction(alice, "201495:discard_unlock", alice, yusuf);
        assertThat(yusuf.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Synesios (201331): cannot use [cel]; OOT master arms 1-pool bonus master action next turn
        assertThat(CardRequirements.isDisciplineUsageForbidden(t.game(), synesios, Disciplines.CELERITY)).isTrue();
        t.enterMinionPhase(bob); // Bob's turn -> Alice plays OOT master Life Boon
        alice.set(Attributes.MASTER_ACTIONS, 1);
        t.game().view().set(Attributes.PRIORITY_PLAYER, alice.id());
        CardView lifeBoon = t.spawnHandCard(alice, CARD_OOT_MASTER);
        String lifeBoonActionId = t.game().cards().byId(CARD_OOT_MASTER)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, lifeBoonActionId, alice, lifeBoon);
        assertThat(synesios.optionalBoolean(CryptCardsShToSz.SYNESIOS_OOT_READY, false)).isTrue();
        int alicePoolBeforeSyn = alice.pool();
        t.playAction(alice, "201331:oot_bonus_master_action", alice, synesios);
        assertThat(alice.pool()).isEqualTo(alicePoolBeforeSyn - 1);
        assertThat(alice.optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0)).isEqualTo(1);
    }

    @Test
    void passiveActionCombatAndLifecycleHooksWork() {
        // 3-player table: Alice -> prey Bob -> prey Carol (Alice's predator is Carol)
        CardTestHarness t = CardTestHarness.threePlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();
        PlayerView carol = t.carol();

        CardView blackwood = t.spawnVampire(alice, "201182", 6);
        CardView saqqaf = t.spawnVampire(alice, "201236", 9);
        CardView sarah = t.spawnVampire(alice, "201237", 3);
        CardView sela = t.spawnVampire(alice, "201259", 6);
        CardView spleen = t.spawnVampire(alice, "201311", 2);
        CardView unre = t.spawnVampire(alice, "201412", 9);
        CardView yongSunAdv = t.spawnVampire(alice, "201489", 10);

        CardView bobBishop = t.spawnVampire(bob, VAMP_SABBAT_OLDER, 6);
        CardView bobBishop2 = t.spawnVampire(bob, VAMP_BISHOP_2, 5);
        CardView bobNonSab = t.spawnVampire(bob, VAMP_UNTITLED_NON_SAB, 7);
        CardView carolBishop = t.spawnVampire(carol, VAMP_BISHOP_3, 4); // not at full cap (cap 8)
        CardView rigby = t.spawnVampire(alice, "201190", 5);
        t.game().reconcile();

        // Reverend Blackwood (201182): damaging strikes requiring [tha] inflict +1 damage
        StrikeDefinition thaStrike = t.game().cards().byId(CARD_BLOOD_FURY)
                .gameActions(t.game())
                .findFirst().orElseThrow()
                .combatEffectDefinition().orElseThrow()
                .strikeDefinition().orElseThrow();
        assertThat(net.vekn.vtes.effects.CombatModifier.effectStrikeDamageBonus(t.game(), null, blackwood, thaStrike))
                .isEqualTo(1);

        // Sarah Brando (201237): -1 stealth on actions directed at controller of a ready bishop or archbishop
        t.enterMinionPhase(alice);
        ActionView sarahBleed = t.declareBleed(alice, sarah);
        assertThat(sarahBleed.stealth()).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();

        // Saqqaf (201236): once/turn gain 1 pool after successful action requiring [ser]
        CardView concordance = t.spawnHandCard(alice, CARD_SER_ACTION);
        String serActionId = t.game().cards().byId(CARD_SER_ACTION)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        int alicePoolBeforeSaq = alice.pool();
        t.playAction(alice, serActionId, saqqaf, concordance);
        t.resolveCurrentActionUnblocked();
        assertThat(alice.pool()).isEqualTo(alicePoolBeforeSaq + 1);
        assertThat(saqqaf.optionalBoolean(CryptCardsSaToSe.SAQQAF_POOL_USED, false)).isTrue();

        // Sela (201259): after becoming an archbishop, each ready bishop controlled by prey burns 1 blood
        int b1Blood = bobBishop.blood();
        int b2Blood = bobBishop2.blood();
        sela.set(Attributes.TITLE, Title.ARCHBISHOP);
        t.pushAndHandle(Events.checkGameState());
        assertThat(bobBishop.blood()).isEqualTo(b1Blood - 1);
        assertThat(bobBishop2.blood()).isEqualTo(b2Blood - 1);
        assertThat(sela.optionalBoolean(CryptCardsSaToSe.SELA_ARCHBISHOP_FIRED, false)).isTrue();

        // Spleen (201311): if blocked by an older vampire, burns 1 blood before block resolution
        int spleenBlood = spleen.blood();
        t.declareBleed(alice, spleen);
        t.passActionImpulse(alice);
        t.declareBlock(bob, bobNonSab); // cap 7 > Spleen cap 2
        t.passActionImpulseTo(alice);
        t.declareBlocked(alice);
        t.passActionImpulse(bob);
        assertThat(spleen.blood()).isEqualTo(spleenBlood - 1);
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Unre, Keeper of Golgotha (201412): +1 trap counter when opposing minion burned in combat; +1 intercept/counter
        CardView doomedOpponent = t.spawnVampire(bob, VAMP_MINISTRY, 1);
        CombatView unreCombat = t.startStandaloneCombat(unre, doomedOpponent);
        doomedOpponent.burn();
        t.pushAndHandle(Events.checkGameState());
        assertThat(unre.optionalInteger(CryptCardsUtoV.UNRE_TRAP_COUNTERS, 0)).isEqualTo(1);
        unreCombat.enterEndOfCombat();
        t.finishCombat();
        ActionView dummyAct = t.declareBleed(alice, blackwood); // unused vampire for intercept delta check
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), dummyAct, blackwood, unre)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Yong-Sun (ADV) (201489): +X bleed where X = vampires in target Methuselah's ash heap
        // bob already has doomedOpponent (1 vampire) in ash heap; add one more vampire to bob's ash heap (X = 2)
        CardView bobAshVamp = t.spawnAshHeapCard(bob, VAMP_NOSFERATU);
        assertThat(bobAshVamp.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        int bobPoolBeforeYs = bob.pool();
        t.declareBleed(alice, yongSunAdv);
        t.resolveCurrentActionUnblocked();
        assertThat(bob.pool()).isEqualTo(bobPoolBeforeYs - 3); // base 1 + 2 vampires in Bob's ash heap

        // Rigby (201190): failed block vs Sabbat vampire moves 1 blood to predator's (Carol's) bishop not at full cap
        t.enterMinionPhase(carol);
        int rigbyBlood = rigby.blood();
        int carolBishopBlood = carolBishop.blood();
        ActionView carolSabbatAction = t.declareBleed(carol, carolBishop); // Carol's prey is Alice
        carolSabbatAction.set(Attributes.STEALTH, 2);
        t.passActionImpulse(carol);
        t.declareBlock(alice, rigby);
        t.ceaseBlock(alice);
        // Block fails (stealth 2 > intercept 0); Rigby moves 1 blood to Carol's bishop
        assertThat(rigby.blood()).isEqualTo(rigbyBlood - 1);
        assertThat(carolBishop.blood()).isEqualTo(carolBishopBlood + 1);
        // Clean up Carol's action
        UUID currentActId = t.game().view().optionalId(Attributes.CURRENT_ACTION).orElse(null);
        if (currentActId != null) {
            t.resolveCurrentActionUnblocked();
        }
    }
}
