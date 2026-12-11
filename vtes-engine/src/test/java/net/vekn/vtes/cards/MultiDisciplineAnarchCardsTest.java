package net.vekn.vtes.cards;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.client.ClientArgumentPrompt;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive tests for all 8 multi-discipline Anarch cards using the single-action
 * {@link Attributes#EFFECT_DISCIPLINES} multi-select argument pattern:
 * <ul>
 *   <li>{@code 102247} Break the Bonds ({@code ani/obf/pre})</li>
 *   <li>{@code 100868} Guardian Vigil ({@code aus/cel/for})</li>
 *   <li>{@code 100952} Illegalism ({@code cel/chi/pre})</li>
 *   <li>{@code 101041} Keystone Kine ({@code cel/nec/obf})</li>
 *   <li>{@code 101147} Make the Misere ({@code cel/obf/pot})</li>
 *   <li>{@code 101199} Memory Rift ({@code dem/obf/pre})</li>
 *   <li>{@code 101282} Ni Dieu ni Maître ({@code ani/for/vic})</li>
 *   <li>{@code 102232} The Platinum Protocol ({@code obf/pre/pro})</li>
 * </ul>
 */
class MultiDisciplineAnarchCardsTest {

    // Crypt vampires
    private static final String BOLESLAW = "201528";     // Anarch: ani, aus, cel, dom, obf, pre
    private static final String ADRINO = "201664";       // Anarch: pot, ANI, DOM, PRO (only ani of ani/obf/pre)
    private static final String ALABASTROM = "200039";   // Anarch: aus, cel, for, POT, VIS
    private static final String DOMINIQUE = "200358";    // Anarch: ani, dom, vic, AUS, FOR
    private static final String VAMP_OBF_SUP = "200018";
    private static final String VAMP_PLAIN = "201711";

    // Library cards
    private static final String BREAK_THE_BONDS = "102247";
    private static final String GUARDIAN_VIGIL = "100868";
    private static final String ILLEGALISM = "100952";
    private static final String KEYSTONE_KINE = "101041";
    private static final String MAKE_THE_MISERE = "101147";
    private static final String MEMORY_RIFT = "101199";
    private static final String NI_DIEU_NI_MAITRE = "101282";
    private static final String PLATINUM_PROTOCOL = "102232";
    private static final String HIDE_THE_MIND = "100921";
    private static final String TOUCH_OF_CLARITY = "101998";
    private static final String PROCURER = "101491";     // Ally, cost 1 pool
    private static final String AKHENATEN = "100033";    // Ally, cost 4 pool

    private static void passCancelPriorityFor(CardTestHarness harness, PlayerView player) {
        harness.game().queue().push(Events.passCancelPriority(player.id()));
        harness.game().handleAllEvents();
    }

    @ParameterizedTest(name = "multi-discipline Anarch card {0} defines exactly 1 implemented GameAction")
    @ValueSource(strings = {
            BREAK_THE_BONDS,
            GUARDIAN_VIGIL,
            ILLEGALISM,
            KEYSTONE_KINE,
            MAKE_THE_MISERE,
            MEMORY_RIFT,
            NI_DIEU_NI_MAITRE,
            PLATINUM_PROTOCOL
    })
    void allEightMultiDisciplineAnarchCardsDefineSingleImplementedAction(String cardId) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        Card card = t.cards().byId(cardId);
        assertThat(card.isImplemented())
                .as("Card %s (%s) should be implemented", cardId, card.name())
                .isTrue();
        assertThat(card.definedGameActions())
                .as("Card %s (%s) should expose exactly 1 multi-discipline GameAction", cardId, card.name())
                .hasSize(1);
    }

    @Test
    void multiDisciplinePromptAlwaysOpensAndPreselectsOwnedDisciplinesEvenForSingleDisciplineVampire() {
        // 1. Three-discipline vampire (Boleslaw has ani, obf, pre) -> all 3 options listed & preselected
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView boleslaw = t3.spawnVampire(t3.alice(), BOLESLAW, 6);
        CardView btb3 = t3.spawnHandCard(t3.alice(), BREAK_THE_BONDS);
        t3.enterMinionPhase(t3.alice());

        t3.chooseAction(t3.alice(), BREAK_THE_BONDS, boleslaw, btb3);

        ClientGameUpdate update3 = ClientStateSerializer.create()
                .project(t3.game(), t3.alice().id(), ClientSerializationMode.ALL);
        ClientArgumentPrompt prompt3 = update3.prompts().argumentPrompt();
        assertThat(prompt3).isNotNull();
        assertThat(prompt3.argumentName()).isEqualTo(Attributes.EFFECT_DISCIPLINES);
        assertThat(prompt3.spec()).isInstanceOf(ArgumentPromptSpec.OptionChoiceSpec.class);
        ArgumentPromptSpec.OptionChoiceSpec spec3 = (ArgumentPromptSpec.OptionChoiceSpec) prompt3.spec();
        assertThat(spec3.options()).extracting(ArgumentPromptSpec.OptionItem::value)
                .containsExactly("ani", "obf", "pre");
        assertThat(spec3.preselected()).containsExactly("ani", "obf", "pre");
        assertThat(spec3.minSelections()).isEqualTo(1);
        assertThat(spec3.maxSelections()).isEqualTo(3);

        // 2. Single-discipline vampire (Adrino has only ani from ani/obf/pre) -> prompt STILL opens, preselects ["ani"]
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView adrino = t1.spawnVampire(t1.alice(), ADRINO, 6);
        CardView btb1 = t1.spawnHandCard(t1.alice(), BREAK_THE_BONDS);
        t1.enterMinionPhase(t1.alice());

        t1.chooseAction(t1.alice(), BREAK_THE_BONDS, adrino, btb1);

        GameActionView pending = t1.game().view().currentGameAction().orElseThrow();
        assertThat(pending.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
        ClientGameUpdate update1 = ClientStateSerializer.create()
                .project(t1.game(), t1.alice().id(), ClientSerializationMode.ALL);
        ClientArgumentPrompt prompt1 = update1.prompts().argumentPrompt();
        assertThat(prompt1).isNotNull();
        ArgumentPromptSpec.OptionChoiceSpec spec1 = (ArgumentPromptSpec.OptionChoiceSpec) prompt1.spec();
        assertThat(spec1.options()).extracting(ArgumentPromptSpec.OptionItem::value)
                .containsExactly("ani");
        assertThat(spec1.preselected()).containsExactly("ani");
        assertThat(spec1.minSelections()).isEqualTo(1);
        assertThat(spec1.maxSelections()).isEqualTo(1);
    }

    @Test
    void keystoneKineAppliesSelectedDisciplinesAndOptionallyBurnsEligiblePreyAlly() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), BOLESLAW, 4); // capacity 6, current blood 4
        actor.set(Disciplines.NECROMANCY, DisciplineLevel.INFERIOR);
        CardView procurer = t.spawnInPlayCard(t.bob(), PROCURER);  // cost 1 pool <= bleed 2
        CardView akhenaten = t.spawnInPlayCard(t.bob(), AKHENATEN); // cost 4 pool > bleed 2
        procurer.moveTo(Region.READY);
        akhenaten.moveTo(Region.READY);
        t.game().reconcile();

        CardView kk = t.spawnHandCard(t.alice(), KEYSTONE_KINE);
        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.alice());

        // Use all 3 disciplines: [cel] (+1 blood), [nec] (+1 bleed -> 2), [obf] (optional burn prey ally <= 2)
        t.playCardAction(t.alice(), kk, 0, actor, Arg.of(Attributes.EFFECT_DISCIPLINES, "cel,nec,obf"));
        t.resolveCurrentActionUnblocked();

        // Bleed dealt 2, actor gained 1 blood (4 -> 5), follow-up prompt opened for burning prey's ally
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(actor.blood()).isEqualTo(5);

        GameActionView burnPrompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(burnPrompt.definition().id()).isEqualTo(StandardGameActions.KEYSTONE_KINE_BURN_ALLY);

        // Only Procurer (cost 1 <= 2) is an eligible candidate, NOT Akhenaten (cost 4 > 2)
        ClientGameUpdate update = ClientStateSerializer.create()
                .project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        ArgumentPromptSpec.EntityChoiceSpec choiceSpec =
                (ArgumentPromptSpec.EntityChoiceSpec) update.prompts().argumentPrompt().spec();
        assertThat(choiceSpec.candidateIds()).containsExactly(procurer.id());

        t.provideArg(t.alice(), Attributes.TARGET_MINION, procurer.id());
        assertThat(procurer.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(akhenaten.region()).isEqualTo(Region.READY);

        // Opting out of [nec] and [obf] -> bleed 1, gain 1 blood, no burn-ally follow-up
        CardTestHarness tOptOut = CardTestHarness.twoPlayer();
        CardView actor2 = tOptOut.spawnVampire(tOptOut.alice(), BOLESLAW, 4);
        actor2.set(Disciplines.NECROMANCY, DisciplineLevel.INFERIOR);
        CardView procurer2 = tOptOut.spawnInPlayCard(tOptOut.bob(), PROCURER);
        procurer2.moveTo(Region.READY);
        tOptOut.game().reconcile();
        CardView kk2 = tOptOut.spawnHandCard(tOptOut.alice(), KEYSTONE_KINE);
        int bobPool2 = tOptOut.bob().pool();
        tOptOut.enterMinionPhase(tOptOut.alice());

        tOptOut.playCardAction(tOptOut.alice(), kk2, 0, actor2, Arg.of(Attributes.EFFECT_DISCIPLINES, "cel"));
        tOptOut.resolveCurrentActionUnblocked();

        assertThat(tOptOut.bob().pool()).isEqualTo(bobPool2 - 1);
        assertThat(actor2.blood()).isEqualTo(5);
        assertThat(tOptOut.game().view().currentGameAction()).isEmpty();
        assertThat(procurer2.region()).isEqualTo(Region.READY);
    }

    @Test
    void niDieuNiMaitreAppliesForBlockCostVicStrengthAndAniNoManeuver() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView dom = t.spawnVampire(t.alice(), DOMINIQUE, 6);
        dom.set(Attributes.SECT, Sect.ANARCH);
        CardView blocker = t.spawnVampire(t.bob(), ALABASTROM, 6);
        CardView ndnm = t.spawnHandCard(t.alice(), NI_DIEU_NI_MAITRE);
        CardView gv = t.spawnHandCard(t.bob(), GUARDIAN_VIGIL);

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), dom);
        // Play Ni Dieu ni Maitre with all 3 disciplines: ani + for + vic
        t.playCardAction(t.alice(), ndnm, 0, dom, Arg.of(Attributes.EFFECT_DISCIPLINES, "ani,for,vic"));
        assertThat(bleed.blockAttemptCosts()).contains("BLOOD:1");

        // Bob blocks with Alabastrom (who pays 1 blood due to [for]) and plays Guardian Vigil [cel, for]
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        assertThat(blocker.blood()).isEqualTo(5);
        t.playCardAction(t.bob(), gv, 0, blocker, Arg.of(Attributes.EFFECT_DISCIPLINES, "cel,for"));

        // Action is blocked -> pass ACTION_BLOCKED window -> combat begins
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();

        CombatView combat = t.currentCombat();
        // [vic] grants +1 strength to Dominique (base 1 -> 2)
        assertThat(combat.effectiveStrength(dom.id())).isEqualTo(2);
        // [for] on Guardian Vigil kept Alabastrom unlocked when blocking
        assertThat(blocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // [ani] prevents opposing minion (Alabastrom) from maneuvering despite Guardian Vigil [cel]
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(combat.availableManeuverGrants(blocker.id())).isEmpty();
    }

    @Test
    void memoryRiftSkipsTargetMinionPromptWhenDemOptedOutAndPromptsWhenDemSelected() {
        // 1. Selecting only [obf] skips TARGET_MINION even when valid titled/younger targets exist
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), BOLESLAW, 6);
        actor.set(Disciplines.DEMENTATION, DisciplineLevel.INFERIOR);
        CardView younger = t.spawnVampire(t.bob(), VAMP_PLAIN, 2);
        CardView mr = t.spawnHandCard(t.alice(), MEMORY_RIFT);

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.playCardAction(t.alice(), mr, 0, actor, Arg.of(Attributes.EFFECT_DISCIPLINES, "obf"));

        assertThat(bleed.stealth()).isEqualTo(1);
        assertThat(bleed.isBlockingForbidden(younger)).isFalse();

        // 2. Selecting [dem, obf, pre] prompts TARGET_MINION, grants +1 stealth, and forbids target from blocking
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), BOLESLAW, 6);
        actor2.set(Disciplines.DEMENTATION, DisciplineLevel.INFERIOR);
        CardView younger2 = t2.spawnVampire(t2.bob(), VAMP_PLAIN, 2);
        CardView otherBlocker = t2.spawnVampire(t2.bob(), ALABASTROM, 6);
        CardView mr2 = t2.spawnHandCard(t2.alice(), MEMORY_RIFT);

        t2.enterMinionPhase(t2.alice());
        ActionView bleed2 = t2.declareBleed(t2.alice(), actor2);
        t2.playCardAction(t2.alice(), mr2, 0, actor2,
                Arg.of(Attributes.EFFECT_DISCIPLINES, "dem,obf,pre"),
                Arg.of(Attributes.TARGET_MINION, younger2.id()));

        assertThat(bleed2.stealth()).isEqualTo(1);
        assertThat(bleed2.isBlockingForbidden(younger2)).isTrue();
        assertThat(bleed2.isBlockingForbidden(otherBlocker)).isFalse();
    }

    @Test
    void hideTheMindCancelsGuardianVigilOnlyWhenAusIsIncludedInChosenDisciplines() {
        // Case A: Guardian Vigil played with [aus, cel] -> Hide the Mind [OBF] CAN cancel in CANCEL_WINDOW
        CardTestHarness tWithAus = CardTestHarness.twoPlayer();
        CardView actorA = tWithAus.spawnVampire(tWithAus.alice(), VAMP_OBF_SUP, 6);
        actorA.set(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR);
        CardView blockerA = tWithAus.spawnVampire(tWithAus.bob(), ALABASTROM, 6);
        CardView hideA = tWithAus.spawnHandCard(tWithAus.alice(), HIDE_THE_MIND);
        CardView gvA = tWithAus.spawnHandCard(tWithAus.bob(), GUARDIAN_VIGIL);

        tWithAus.enterMinionPhase(tWithAus.alice());
        tWithAus.declareBleed(tWithAus.alice(), actorA);
        tWithAus.passActionImpulseTo(tWithAus.bob());
        tWithAus.declareBlock(tWithAus.bob(), blockerA);

        // Bob chooses Guardian Vigil and picks "aus,cel"
        tWithAus.chooseAction(tWithAus.bob(), GUARDIAN_VIGIL, blockerA, gvA);
        tWithAus.provideArg(tWithAus.bob(), Attributes.EFFECT_DISCIPLINES, "aus,cel");

        // Now in CANCEL_WINDOW: advance cancel priority to Alice if Bob holds it first
        assertThat(tWithAus.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        if (tWithAus.bob().id().equals(tWithAus.game().view().priorityPlayerId().orElse(null))) {
            passCancelPriorityFor(tWithAus, tWithAus.bob());
        }
        GameActionDefinition hideReactionCancel = hideA.card().gameActions(tWithAus.game()).toList().get(1);
        assertThat(hideReactionCancel.isUsable(tWithAus.game(), actorA))
                .as("Hide the Mind [OBF] must be usable against Guardian Vigil played with [aus]")
                .isTrue();

        // Case B: Guardian Vigil played with [cel, for] (opting out of [aus]) -> Hide the Mind [OBF] CANNOT cancel
        CardTestHarness tNoAus = CardTestHarness.twoPlayer();
        CardView actorB = tNoAus.spawnVampire(tNoAus.alice(), VAMP_OBF_SUP, 6);
        actorB.set(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR);
        CardView blockerB = tNoAus.spawnVampire(tNoAus.bob(), ALABASTROM, 6);
        CardView hideB = tNoAus.spawnHandCard(tNoAus.alice(), HIDE_THE_MIND);
        CardView gvB = tNoAus.spawnHandCard(tNoAus.bob(), GUARDIAN_VIGIL);

        tNoAus.enterMinionPhase(tNoAus.alice());
        tNoAus.declareBleed(tNoAus.alice(), actorB);
        tNoAus.passActionImpulseTo(tNoAus.bob());
        tNoAus.declareBlock(tNoAus.bob(), blockerB);

        tNoAus.chooseAction(tNoAus.bob(), GUARDIAN_VIGIL, blockerB, gvB);
        tNoAus.provideArg(tNoAus.bob(), Attributes.EFFECT_DISCIPLINES, "cel,for");

        assertThat(tNoAus.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        if (tNoAus.bob().id().equals(tNoAus.game().view().priorityPlayerId().orElse(null))) {
            passCancelPriorityFor(tNoAus, tNoAus.bob());
        }
        GameActionDefinition hideReactionCancelB = hideB.card().gameActions(tNoAus.game()).toList().get(1);
        assertThat(hideReactionCancelB.isUsable(tNoAus.game(), actorB))
                .as("Hide the Mind [OBF] must NOT be usable when [aus] was opted out")
                .isFalse();
    }

    @Test
    void touchOfClarityCancelsMemoryRiftOnlyWhenDemOrPreChosen() {
        // Case A: Memory Rift played with [pre] -> Touch of Clarity CAN cancel
        CardTestHarness tPre = CardTestHarness.twoPlayer();
        CardView actorA = tPre.spawnVampire(tPre.alice(), BOLESLAW, 6);
        CardView defenderA = tPre.spawnVampire(tPre.bob(), VAMP_PLAIN, 5);
        defenderA.set(Disciplines.DEMENTATION, DisciplineLevel.INFERIOR);
        CardView mrA = tPre.spawnHandCard(tPre.alice(), MEMORY_RIFT);
        CardView tocA = tPre.spawnHandCard(tPre.bob(), TOUCH_OF_CLARITY);

        tPre.enterMinionPhase(tPre.alice());
        tPre.declareBleed(tPre.alice(), actorA);
        tPre.chooseAction(tPre.alice(), MEMORY_RIFT, actorA, mrA);
        tPre.provideArg(tPre.alice(), Attributes.EFFECT_DISCIPLINES, "pre");

        assertThat(tPre.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        if (tPre.alice().id().equals(tPre.game().view().priorityPlayerId().orElse(null))) {
            passCancelPriorityFor(tPre, tPre.alice());
        }
        GameActionDefinition tocInfA = tocA.card().gameActions(tPre.game()).toList().getFirst();
        assertThat(tocInfA.isUsable(tPre.game(), defenderA))
                .as("Touch of Clarity must be usable when Memory Rift uses [pre]")
                .isTrue();

        // Case B: Memory Rift played with only [obf] -> Touch of Clarity CANNOT cancel
        CardTestHarness tObf = CardTestHarness.twoPlayer();
        CardView actorB = tObf.spawnVampire(tObf.alice(), BOLESLAW, 6);
        CardView defenderB = tObf.spawnVampire(tObf.bob(), VAMP_PLAIN, 5);
        defenderB.set(Disciplines.DEMENTATION, DisciplineLevel.INFERIOR);
        CardView mrB = tObf.spawnHandCard(tObf.alice(), MEMORY_RIFT);
        CardView tocB = tObf.spawnHandCard(tObf.bob(), TOUCH_OF_CLARITY);

        tObf.enterMinionPhase(tObf.alice());
        tObf.declareBleed(tObf.alice(), actorB);
        tObf.chooseAction(tObf.alice(), MEMORY_RIFT, actorB, mrB);
        tObf.provideArg(tObf.alice(), Attributes.EFFECT_DISCIPLINES, "obf");

        assertThat(tObf.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        if (tObf.alice().id().equals(tObf.game().view().priorityPlayerId().orElse(null))) {
            passCancelPriorityFor(tObf, tObf.alice());
        }
        GameActionDefinition tocInfB = tocB.card().gameActions(tObf.game()).toList().getFirst();
        assertThat(tocInfB.isUsable(tObf.game(), defenderB))
                .as("Touch of Clarity must NOT be usable when Memory Rift uses only [obf]")
                .isFalse();
    }
}
