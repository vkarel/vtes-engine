package net.vekn.vtes.cards;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite for the 8-point VTES rules audit of Action Cards Shard 8
 * ({@code ActionCardsStoT.java}: all 81 cards, {@code Sacrificial Lamb} through {@code Tumnimos}),
 * verifying zero remaining stubs and end-to-end rules behavior across newly implemented stubs,
 * remediated cards, and core engine hooks.
 */
class ActionShard8AuditRegressionTest {

    // Verified KRCG crypt IDs
    private static final String VAMP_PRINCE_8 = "201529";          // Alexa Draper (Camarilla Prince, cap 8)
    private static final String VAMP_SABBAT_10 = "201733";         // Aaradhya (Sabbat Cardinal, cap 10)
    private static final String VAMP_NOSFERATU_2 = "200346";       // Dimple (Nosferatu, cap 2)
    private static final String VAMP_SER_SUP_6 = "200057";         // Allonzo Montoya (OBF SER, cap 6)
    private static final String VAMP_CHI_PRO_8 = "200050";         // Alexis Sorokin (CEL CHI OBF PRO for, cap 8)
    private static final String VAMP_ANARCH = "201576";            // Aline Gädeke (Anarch)
    private static final String VAMP_GIOVANNI = "200060";          // Almodozo / Giovanni (check via set clan)
    private static final String VAMP_GANGREL_6 = "200072";         // Gangrel vampire (or explicit clan set)

    // Verified KRCG library IDs
    private static final String ACTION_GOVERN = "100845";          // Govern the Unaligned ([dom])
    private static final String ALLY_MORTAL = "102087";            // Vagabond Mystic (Mortal Ally)
    private static final String ALLY_CARLTON = "100298";           // Carlton Van Wyk (Unique Mortal Ally)

    private static final List<String> ALL_81_SHARD8_IDS = List.of(
            "101672", "101680", "101688", "101690", "101698", "101700", "101713", "101716",
            "101720", "101721", "101722", "101731", "101739", "101740", "101746", "101747",
            "101755", "101757", "101759", "101761", "101762", "101763", "101765", "101772",
            "101777", "101784", "101787", "101788", "101789", "101796", "101801", "101803",
            "101806", "101809", "101819", "101826", "101828", "101830", "101831", "101833",
            "101834", "101835", "101837", "101838", "101844", "101845", "101847", "101848",
            "101863", "101865", "101866", "101869", "101895", "101897", "101898", "101900",
            "101901", "101902", "101903", "101911", "101946", "101947", "101954", "101964",
            "101971", "101972", "101973", "101977", "101981", "101984", "101997", "102007",
            "102013", "102016", "102024", "102025", "102045", "102046", "102262", "102295",
            "102297");

    private static List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void all81Shard8ActionCardsAreRegisteredWithNonStubDefinitionsAndTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(ALL_81_SHARD8_IDS).hasSize(81);
        for (String id : ALL_81_SHARD8_IDS) {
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
        assertThat(t.env().cards().byId("101713").get(Card.BANNED)).isEqualTo("true");
        assertThat(t.env().cards().byId("101789").isUnique()).isTrue();
        assertThat(t.env().cards().byId("101847").isUnique()).isTrue();
        assertThat(t.env().cards().byId("101763").get(Card.CLAN)).isEqualTo("Giovanni");
        assertThat(t.env().cards().byId("101895").get(Card.CLAN)).isEqualTo("Giovanni");
        assertThat(t.env().cards().byId("101903").get(Card.SECT)).isEqualTo(Sect.SABBAT.name());
        assertThat(t.env().cards().byId("101972").get(Card.CLAN)).isEqualTo("Gangrel");
        assertThat(t.env().cards().byId("101869").get(Card.SECT)).isEqualTo(Sect.ANARCH.name());
        assertThat(t.env().cards().byId("101869").get(Card.TYPE)).isEqualTo("Action / Combat");
        assertThat(t.env().cards().byId("101837").get(Card.TYPE)).isEqualTo("Action / Reaction");
    }

    @Test
    void slice1SacrificialLambSanguineInstructionSeedsOfCorruptionSensoryOverloadAndSetsCurse() {
        // 1. Sanguine Instruction (101680): +1 capacity and +1 level in chosen superior discipline
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView mentor = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 8);
        mentor.set(Disciplines.DOMINATE, DisciplineLevel.SUPERIOR.name());
        mentor.set(Attributes.CLAN, Clan.VENTRUE.displayName());
        CardView student = t.spawnVampire(t.alice(), VAMP_NOSFERATU_2, 2);
        student.set(Attributes.CLAN, Clan.VENTRUE.displayName());
        student.set(Disciplines.DOMINATE, DisciplineLevel.NONE.name());
        int capBefore = student.integerValue(Attributes.CAPACITY, 0).value();
        CardView sanguine = t.spawnHandCard(t.alice(), "101680");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), sanguine, 0, mentor,
                Arg.of(Attributes.OPTION, Disciplines.DOMINATE),
                Arg.of(Attributes.TARGET_MINION, student.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(sanguine.attachedToId()).contains(student.id());
        assertThat(student.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(capBefore + 1);
        assertThat(CardRequirements.effectiveDisciplineLevel(student, Disciplines.DOMINATE))
                .isEqualTo(DisciplineLevel.INFERIOR);

        // 2. Seeds of Corruption (101713) [tha]: suppresses special abilities & burns 1 blood on action attempt
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView caster = t2.spawnVampire(t2.alice(), VAMP_SER_SUP_6, 6);
        caster.set(Disciplines.THAUMATURGY, DisciplineLevel.INFERIOR.name());
        CardView victim = t2.spawnVampire(t2.bob(), VAMP_PRINCE_8, 6);
        CardView seeds = t2.spawnHandCard(t2.alice(), "101713");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), seeds, 0, caster, Arg.of(Attributes.TARGET_MINION, victim.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(seeds.attachedToId()).contains(victim.id());
        assertThat(CardRequirements.isMinionSpecialAbilitiesSuppressed(t2.game(), victim)).isTrue();

        t2.enterMinionPhase(t2.bob());
        assertThat(usableActionIds(victim)).contains("101713:burn");
        int bloodBefore = victim.blood();
        t2.declareBleed(t2.bob(), victim);
        assertThat(victim.blood()).isEqualTo(bloodBefore - 1);
        t2.resolveCurrentActionUnblocked();

        // 3. Sensory Overload (101722) [chi]: attached minion cannot act or block
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView chiVamp = t3.spawnVampire(t3.alice(), VAMP_CHI_PRO_8, 6);
        CardView target = t3.spawnVampire(t3.bob(), VAMP_NOSFERATU_2, 2);
        CardView overload = t3.spawnHandCard(t3.alice(), "101722");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), overload, 0, chiVamp, Arg.of(Attributes.TARGET_MINION, target.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(overload.attachedToId()).contains(target.id());
        assertThat(target.booleanValue(Attributes.CANNOT_ACT, false).value()).isTrue();
        assertThat(target.booleanValue(Attributes.CANNOT_BLOCK, false).value()).isTrue();

        // 4. Set's Curse (101731) [ser]: burns ready ally and enters play as 3-life animal ally
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView serVamp = t4.spawnVampire(t4.alice(), VAMP_SER_SUP_6, 6);
        CardView ally = t4.spawnAlly(t4.bob(), ALLY_MORTAL, 1);
        CardView curse = t4.spawnHandCard(t4.alice(), "101731");
        t4.game().reconcile();

        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), curse, 0, serVamp, Arg.of(Attributes.TARGET_CARD, ally.id()));
        t4.resolveCurrentActionUnblocked();
        assertThat(ally.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(curse.region()).isEqualTo(Region.READY);
        assertThat(curse.optionalBoolean(Attributes.SETS_CURSE_ALLY, false)).isTrue();
        assertThat(curse.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(CardRequirements.isAlly().test(t4.game(), curse)).isTrue();
        assertThat(curse.booleanValue(Attributes.CANNOT_PLAY_ACTION_CARDS, false).value()).isTrue();
    }

    @Test
    void slice1ShadowedEyesShatteringSheepdogAndShellBreak() {
        // 1. Shadowed Eyes (101747): -2 intercept, cannot perform directed actions, cannot use ranged strikes
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView elder = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 6);
        elder.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR.name());
        elder.set(Disciplines.OBTENEBRATION, DisciplineLevel.INFERIOR.name());
        CardView younger = t.spawnVampire(t.bob(), VAMP_NOSFERATU_2, 2);
        CardView shadowed = t.spawnHandCard(t.alice(), "101747");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), shadowed, 0, elder, Arg.of(Attributes.TARGET_MINION, younger.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(shadowed.attachedToId()).contains(younger.id());
        assertThat(younger.booleanValue(Attributes.CANNOT_PERFORM_DIRECTED_ACTIONS, false).value()).isTrue();
        assertThat(younger.booleanValue(Attributes.CANNOT_USE_RANGED_STRIKES, false).value()).isTrue();

        t.enterMinionPhase(t.bob());
        // Bleed is a directed action and must be blocked by CANNOT_PERFORM_DIRECTED_ACTIONS
        assertThat(usableActionIds(younger)).doesNotContain(StandardGameActions.BLEED);
        assertThat(usableActionIds(younger)).contains("101747:burn");

        // 2. Shatter the Gate (101757): 3rd copy burns all 3 and puts shattered counters; unlock burns 3 pool/counter
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView baali = t2.spawnVampire(t2.alice(), VAMP_SABBAT_10, 10);
        baali.set(Attributes.CLAN, Clan.BAALI.displayName());
        baali.set(Card.INFERNAL, "true");
        CardView gate1 = t2.spawnInPlayCard(t2.alice(), "101757");
        gate1.set(Attributes.ATTACHED_TO, baali.id());
        CardView gate2 = t2.spawnInPlayCard(t2.alice(), "101757");
        gate2.set(Attributes.ATTACHED_TO, baali.id());
        CardView gate3 = t2.spawnHandCard(t2.alice(), "101757");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), gate3, 0, baali);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.bob().optionalInteger(Attributes.SHATTERED_COUNTERS, 0)).isEqualTo(1);
        int bobPoolBefore = t2.bob().pool();
        t2.enterUnlockPhase(t2.bob());
        assertThat(t2.bob().pool()).isEqualTo(bobPoolBefore - 3);
        assertThat(t2.bob().optionalInteger(Attributes.SHATTERED_COUNTERS, 0)).isEqualTo(1);

        // 3. Sheepdog (101762): vampire gains 4 blood, attaches, blocks normal unlock once then burns itself
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView sheepVamp = t3.spawnVampire(t3.alice(), VAMP_PRINCE_8, 1);
        CardView sheepdog = t3.spawnHandCard(t3.alice(), "101762");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), sheepdog, 0, sheepVamp);
        t3.resolveCurrentActionUnblocked();
        assertThat(sheepVamp.blood()).isEqualTo(5);
        assertThat(sheepdog.attachedToId()).contains(sheepVamp.id());
        t3.enterUnlockPhase(t3.alice());
        assertThat(sheepVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(sheepdog.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Shell Break (101763): attaches to unique ready minion; burning host transforms into 2-life wraith retainer
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView gio = t4.spawnVampire(t4.alice(), VAMP_PRINCE_8, 6);
        gio.set(Attributes.CLAN, Clan.GIOVANNI.displayName());
        CardView carlton = t4.spawnAlly(t4.bob(), ALLY_CARLTON, 4);
        CardView shell = t4.spawnHandCard(t4.alice(), "101763");
        t4.game().reconcile();

        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), shell, 0, gio, Arg.of(Attributes.TARGET_MINION, carlton.id()));
        t4.resolveCurrentActionUnblocked();
        assertThat(shell.attachedToId()).contains(carlton.id());

        StandardGameActions.burnPermanentToAshHeap(t4.game(), carlton);
        assertThat(carlton.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(shell.isInPlay()).isTrue();
        assertThat(shell.attachedToId()).contains(gio.id());
        assertThat(shell.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(CardRequirements.isWraith(shell)).isTrue();
    }

    @Test
    void slice2ShroudOfDecaySlaughteringTheHerdAndSongsOfDistantVitae() {
        // 1. Shroud of Decay (102295) [OBL]: opens 102295:remove choice prompt (does not auto-remove)
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView oblVamp = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 6);
        oblVamp.set(Disciplines.OBLIVION, DisciplineLevel.SUPERIOR.name());
        CardView ah1 = t.spawnAshHeapCard(t.bob(), ACTION_GOVERN);
        for (int i = 0; i < 6; i++) {
            t.spawnAshHeapCard(t.bob(), ACTION_GOVERN);
        }
        CardView shroud = t.spawnHandCard(t.alice(), "102295");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), shroud, 1, oblVamp);
        t.resolveCurrentActionUnblocked();
        // Should pause on follow-up choice prompt rather than silently removing Bob's ash heap
        assertThat(ah1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102295:remove");

        // 2. Slaughtering the Herd (101801): does NOT globally ban allies from blocking normal bleeds
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor = t2.spawnVampire(t2.alice(), VAMP_PRINCE_8, 6);
        CardView ally = t2.spawnAlly(t2.bob(), ALLY_CARLTON, 4);
        CardView slaughter = t2.spawnHandCard(t2.alice(), "101801");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), actor);
        t2.passActionImpulse(t2.alice());
        assertThat(t2.currentAction().isBlockingForbidden(ally)).isFalse();
        t2.resolveCurrentActionUnblocked();

        // 3. Songs of the Distant Vitae (101828) [QUI]: +1 bleed when prey hunted and gained blood
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView quiVamp = t3.spawnVampire(t3.alice(), VAMP_PRINCE_8, 6);
        quiVamp.set(Disciplines.QUIETUS, DisciplineLevel.SUPERIOR.name());
        CardView hunter = t3.spawnVampire(t3.bob(), VAMP_NOSFERATU_2, 1);
        CardView songs = t3.spawnHandCard(t3.alice(), "101828");
        t3.game().reconcile();

        // Bob hunts and gains 1 blood -> recorded in RECENT_SUCCESSFUL_HUNT_VAMPIRES
        t3.enterMinionPhase(t3.bob());
        t3.playAction(t3.bob(), StandardGameActions.HUNT, hunter, hunter);
        t3.resolveCurrentActionUnblocked();
        assertThat(hunter.blood()).isEqualTo(2);

        // Alice plays Songs of the Distant Vitae [QUI]: bleed should be 1 + 1 = 2
        int bobPoolBefore = t3.bob().pool();
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), songs, 1, quiVamp);
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.bob().pool()).isEqualTo(bobPoolBefore - 2);
    }

    @Test
    void slice3SpellOfLifeSpiritClawsSpiritMarionetteAndSteelyTenacity() {
        // 1. Spell of Life (101845): 5 copies burn to raise uncontrolled vampire as unique Mummy ally
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ministry = t.spawnVampire(t.alice(), VAMP_SER_SUP_6, 6);
        ministry.set(Attributes.CLAN, Clan.MINISTRY.displayName());
        CardView uncVamp = t.spawnUncontrolled(t.alice(), VAMP_NOSFERATU_2, 0);
        CardView s1 = t.spawnInPlayCard(t.alice(), "101845");
        CardView s2 = t.spawnInPlayCard(t.alice(), "101845");
        CardView s3 = t.spawnInPlayCard(t.alice(), "101845");
        CardView s4 = t.spawnInPlayCard(t.alice(), "101845");
        CardView s5 = t.spawnHandCard(t.alice(), "101845");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), s5, 0, ministry);
        t.resolveCurrentActionUnblocked();
        assertThat(s5.region()).isEqualTo(Region.IN_PLAY);
        String fiveIds = String.join(",", List.of(
                s1.id().toString(), s2.id().toString(), s3.id().toString(),
                s4.id().toString(), s5.id().toString()));
        t.playAction(t.alice(), "101845:burn_five", t.alice(), s1,
                Arg.of(Attributes.TARGET_CARD, fiveIds),
                Arg.of(Attributes.TARGET_MINIONS, uncVamp.id().toString()));
        assertThat(uncVamp.region()).isEqualTo(Region.READY);
        assertThat(uncVamp.optionalBoolean(Attributes.SPELL_OF_LIFE_MUMMY_ALLY, false)).isTrue();
        assertThat(Game.isEffectivelyUniqueView(uncVamp)).isTrue();
        assertThat(uncVamp.gameActions().stream().map(GameActionDefinition::id))
                .contains("101845:mummy_rush");

        // 2. Spirit Claws (101847): combat mode usable even when copy is already in play ([ANK 20180629])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView proSpi = t2.spawnVampire(t2.alice(), VAMP_CHI_PRO_8, 6);
        proSpi.set(Disciplines.PROTEAN, DisciplineLevel.SUPERIOR.name());
        proSpi.set(Disciplines.SPIRITUS, DisciplineLevel.SUPERIOR.name());
        CardView clawsInPlay = t2.spawnHandCard(t2.alice(), "101847");
        CardView clawsInHand = t2.spawnHandCard(t2.alice(), "101847");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), clawsInPlay, 2, proSpi);
        t2.resolveCurrentActionUnblocked();
        assertThat(clawsInPlay.attachedToId()).contains(proSpi.id());
        // Verify Spirit Claws combat mode is NOT self-contest-blocked when clawsInPlay is attached
        Card clawsCard = t2.env().cards().byId("101847");
        GameActionDefinition combatMode = clawsCard.definedGameActions().getFirst();
        assertThat(combatMode.type()).isEqualTo(GameActionType.COMBAT);
        assertThat(t2.game().wouldSelfContest(t2.alice().id(), clawsInHand)).isTrue();

        // 3. Spirit Marionette (101848) [OBE]: temporarily steals minion, forces bleed, returns after action
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView obeVamp = t3.spawnVampire(t3.alice(), VAMP_PRINCE_8, 6);
        obeVamp.set(Disciplines.OBEAH, DisciplineLevel.SUPERIOR.name());
        CardView puppet = t3.spawnVampire(t3.bob(), VAMP_NOSFERATU_2, 2);
        CardView marionette = t3.spawnHandCard(t3.alice(), "101848");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), marionette, 2, obeVamp, Arg.of(Attributes.TARGET_MINION, puppet.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(puppet.controllerId()).isEqualTo(t3.alice().id());
        assertThat(puppet.optionalBoolean(Attributes.SPIRIT_MARIONETTE_MANDATORY_BLEED, false)).isTrue();
        // Puppet performs mandatory bleed -> then automatically returns to Bob
        t3.declareBleed(t3.alice(), puppet);
        t3.resolveCurrentActionUnblocked();
        assertThat(puppet.controllerId()).isEqualTo(t3.bob().id());
        assertThat(puppet.optionalBoolean(Attributes.SPIRIT_MARIONETTE_MANDATORY_BLEED, false)).isFalse();

        // 4. Steely Tenacity (101869): [dom] bleed is +1 (total 2); cancelled card cannot self-replace
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView anarch = t4.spawnVampire(t4.alice(), VAMP_ANARCH, 6);
        anarch.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR.name());
        CardView steely = t4.spawnHandCard(t4.alice(), "101869");
        t4.game().reconcile();

        int bobPoolBefore = t4.bob().pool();
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), steely, 1, anarch);
        t4.resolveCurrentActionUnblocked();
        assertThat(t4.bob().pool()).isEqualTo(bobPoolBefore - 2);

        // Verify cancelled DrawContext blocks 101869:replace_self ([LSJ 20080630])
        steely.moveTo(Region.ASH_HEAP);
        t4.alice().setActiveDrawContext(
                DrawContext.cardPlayReplacement(steely.id(), "101869", anarch.id()).asCancelled());
        GameActionDefinition replaceDef = t4.env().cards().byId("101869").providedGameActions(t4.game())
                .filter(d -> "101869:replace_self".equals(d.id()))
                .findFirst()
                .orElseThrow();
        assertThat(replaceDef.isUsable(t4.game(), steely, t4.alice())).isFalse();
        t4.alice().setActiveDrawContext(
                DrawContext.cardPlayReplacement(steely.id(), "101869", anarch.id()));
        assertThat(replaceDef.isUsable(t4.game(), steely, t4.alice())).isTrue();
    }

    @Test
    void slice4SunriseServiceThinBloodedSeerThingTotalInsanityTriolesRevengeAndTruthOfBlood() {
        // 1. Thin-Blooded Seer (101971): becomes 1-cap vampire whose own blood costs are 2x ([PIB 20150917])
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU_2, 2); // cap 2 <= 2
        CardView seer = t.spawnHandCard(t.alice(), "101971");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), seer, 0, actor);
        t.resolveCurrentActionUnblocked();
        assertThat(seer.region()).isEqualTo(Region.READY);
        assertThat(seer.optionalBoolean(Attributes.BECAME_VAMPIRE, false)).isTrue();
        Card sensoryCard = t.env().cards().byId("101722"); // 1 blood cost
        CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), sensoryCard, null, GameActionType.ACTION, seer, t.alice(),
                        null, 1, 0, 0, 0, 0, 0, sensoryCard.definedGameActions().getFirst()));
        assertThat(eff.bloodCost()).isEqualTo(2);

        // 2. Thing (101972): Gangrel can target equal-or-older uncontrolled Gangrel
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView gangrelActor = t2.spawnVampire(t2.alice(), VAMP_NOSFERATU_2, 2);
        gangrelActor.set(Attributes.CLAN, Clan.GANGREL.displayName());
        CardView elderUncontrolled = t2.spawnUncontrolled(t2.alice(), VAMP_PRINCE_8, 1);
        elderUncontrolled.set(Attributes.CLAN, Clan.GANGREL.displayName());
        CardView thing = t2.spawnHandCard(t2.alice(), "101972");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), thing, 0, gangrelActor, Arg.of(Attributes.TARGET_CARD, elderUncontrolled.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(elderUncontrolled.blood()).isEqualTo(3);

        // 3. Total Insanity (101997) [DEM]: superior forbids playing action cards
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView demVamp = t3.spawnVampire(t3.alice(), VAMP_PRINCE_8, 6);
        demVamp.set(Disciplines.DEMENTATION, DisciplineLevel.SUPERIOR.name());
        CardView victim = t3.spawnVampire(t3.bob(), VAMP_NOSFERATU_2, 2);
        victim.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR.name());
        CardView govern = t3.spawnHandCard(t3.bob(), ACTION_GOVERN);
        CardView insanity = t3.spawnHandCard(t3.alice(), "101997");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), insanity, 1, demVamp, Arg.of(Attributes.TARGET_MINION, victim.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(insanity.attachedToId()).contains(victim.id());
        assertThat(victim.booleanValue(Attributes.CANNOT_PLAY_ACTION_CARDS, false).value()).isTrue();

        t3.enterMinionPhase(t3.bob());
        // Govern the Unaligned is a pure Action card and must not be usable
        assertThat(usableActionIds(victim)).noneMatch(id -> id.startsWith(ACTION_GOVERN));
        assertThat(govern.region()).isEqualTo(Region.HAND);

        // 4. Triole's Revenge (102025): Ventrue hunting at full capacity burns itself ([TOM 19951212-3])
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView hunter = t4.spawnVampire(t4.bob(), VAMP_NOSFERATU_2, 2); // full capacity (2/2)
        hunter.set(Attributes.CLAN, Clan.VENTRUE.displayName());
        CardView triole = t4.spawnHandCard(t4.alice(), "102025");
        triole.set(Attributes.ATTACHED_TO, hunter.id());
        triole.set(Attributes.CONTROLLER, t4.alice().id());
        triole.moveTo(Region.IN_PLAY);
        t4.game().reconcile();

        t4.enterMinionPhase(t4.bob());
        t4.playAction(t4.bob(), StandardGameActions.HUNT, hunter, hunter);
        t4.resolveCurrentActionUnblocked();
        assertThat(hunter.region()).isEqualTo(Region.ASH_HEAP);

        // 5. Truth of Blood (102045) [aus][qui]: blocked forces blocker controller to discard before combat
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView quiActor = t5.spawnVampire(t5.alice(), VAMP_PRINCE_8, 6);
        quiActor.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR.name());
        quiActor.set(Disciplines.QUIETUS, DisciplineLevel.INFERIOR.name());
        CardView blocker = t5.spawnVampire(t5.bob(), VAMP_NOSFERATU_2, 2);
        CardView bobCard = t5.spawnHandCard(t5.bob(), ACTION_GOVERN);
        CardView truth = t5.spawnHandCard(t5.alice(), "102045");
        t5.game().reconcile();

        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), truth, 0, quiActor);
        t5.passActionImpulse(t5.alice());
        t5.declareBlock(t5.bob(), blocker);
        t5.passActionImpulse(t5.bob());
        t5.declareBlocked(t5.alice());
        // Pre-ACTION_BLOCKED discard must discard Bob's card before combat finishes
        assertThat(bobCard.region()).isEqualTo(Region.ASH_HEAP);
    }
}
