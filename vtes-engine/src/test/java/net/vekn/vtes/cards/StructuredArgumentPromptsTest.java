package net.vekn.vtes.cards;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.client.ClientArgumentPrompt;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.arguments.AllocationArgument;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies structured {@link ArgumentPromptSpec} generation for cards migrated from legacy
 * {@code .argumentValidator(...)} / raw validators to typed {@link net.vekn.vtes.effects.arguments.EntityChoiceArgument},
 * {@link net.vekn.vtes.effects.arguments.AllocationArgument}, and {@link net.vekn.vtes.effects.arguments.OptionChoiceArgument}.
 */
class StructuredArgumentPromptsTest {

    private static ClientArgumentPrompt currentPrompt(CardTestHarness harness, PlayerView player) {
        ClientGameUpdate update = ClientStateSerializer.create()
                .project(harness.game(), player.id(), ClientSerializationMode.ALL);
        return update.prompts().argumentPrompt();
    }

    @Test
    void marchesaLilianaEmitsSevenCardAshHeapEntityChoiceSpec() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView liliana = t.spawnVampire(t.alice(), "201722", 9);
        List<CardView> ashCards = new java.util.ArrayList<>();
        for (int i = 0; i < 8; i++) {
            CardView c = t.spawnHandCard(t.alice(), "100135");
            c.moveTo(Region.ASH_HEAP);
            ashCards.add(c);
        }
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), liliana);
        t.chooseAction(t.alice(), "201722:bleed_bonus", liliana, liliana);

        ClientArgumentPrompt prompt = currentPrompt(t, t.alice());
        assertThat(prompt).isNotNull();
        assertThat(prompt.argumentName()).isEqualTo(Attributes.TARGET_CARD);
        assertThat(prompt.spec()).isInstanceOf(ArgumentPromptSpec.EntityChoiceSpec.class);
        ArgumentPromptSpec.EntityChoiceSpec spec = (ArgumentPromptSpec.EntityChoiceSpec) prompt.spec();
        assertThat(spec.regions()).containsExactly(Region.ASH_HEAP);
        assertThat(spec.minSelections()).isEqualTo(7);
        assertThat(spec.maxSelections()).isEqualTo(7);
        assertThat(spec.candidateIds()).hasSize(8);

        String sevenCsv = ashCards.subList(0, 7).stream()
                .map(c -> c.id().toString())
                .reduce((a, b) -> a + "," + b)
                .orElseThrow();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, sevenCsv);
        t.passCancelWindow();
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3);
    }

    @Test
    void revolutionaryCouncilEmitsStructuredEntityAndAllocationSpecsAndSkipsAllocationsAtZero() {
        // Case A: X = 2 -> EntityChoiceSpec (0..2) followed by AllocationSpec (total 4, loc/equip capped at 1)
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView baron = t.spawnVampire(t.alice(), "201664", 6);
        CardView anarch1 = t.spawnVampire(t.alice(), "201576", 4);
        CardView anarch2 = t.spawnVampire(t.alice(), "201576", 4);
        CardView bobVamp = t.spawnVampire(t.bob(), "201711", 5);
        CardView bobLoc = t.attachInPlayCard(t.bob(), t.bob(), "100135");
        CardView bobEquip = t.attachInPlayCard(t.bob(), bobVamp, "100001");
        CardView rc = t.spawnHandCard(t.alice(), "101631");
        t.enterMinionPhase(t.alice());

        t.playFirstUsableAction(t.alice(), baron, rc).passAllActionImpulse();

        ClientArgumentPrompt p1 = currentPrompt(t, t.alice());
        assertThat(p1).isNotNull();
        assertThat(p1.argumentName()).isEqualTo(Attributes.TARGET_MINIONS);
        ArgumentPromptSpec.EntityChoiceSpec anarchSpec = (ArgumentPromptSpec.EntityChoiceSpec) p1.spec();
        assertThat(anarchSpec.regions()).containsExactly(Region.READY);
        assertThat(anarchSpec.minSelections()).isEqualTo(0);
        assertThat(anarchSpec.maxSelections()).isEqualTo(2);
        assertThat(anarchSpec.candidateIds()).containsExactlyInAnyOrder(anarch1.id(), anarch2.id());

        t.provideArg(t.alice(), Attributes.TARGET_MINIONS, anarch1.id() + "," + anarch2.id());

        ClientArgumentPrompt p2 = currentPrompt(t, t.alice());
        assertThat(p2).isNotNull();
        assertThat(p2.argumentName()).isEqualTo(Attributes.ALLOCATIONS);
        ArgumentPromptSpec.AllocationSpec allocSpec = (ArgumentPromptSpec.AllocationSpec) p2.spec();
        assertThat(allocSpec.minTotal()).isEqualTo(4);
        assertThat(allocSpec.maxTotal()).isEqualTo(4);
        assertThat(allocSpec.candidateIds()).contains(t.alice().id(), t.bob().id(), bobLoc.id(), bobEquip.id());
        assertThat(allocSpec.perTargetMax()).containsEntry(bobLoc.id(), 1).containsEntry(bobEquip.id(), 1);

        // Case B: X = 0 ("") -> skips ALLOCATIONS prompt automatically and opens POLLING
        CardTestHarness tZero = CardTestHarness.twoPlayer();
        CardView baron0 = tZero.spawnVampire(tZero.alice(), "201664", 6);
        tZero.spawnVampire(tZero.bob(), "201711", 5);
        CardView rc0 = tZero.spawnHandCard(tZero.alice(), "101631");
        tZero.enterMinionPhase(tZero.alice());

        tZero.playFirstUsableAction(tZero.alice(), baron0, rc0)
                .passAllActionImpulse()
                .provideArg(tZero.alice(), Attributes.TARGET_MINIONS, "");
        assertThat(currentPrompt(tZero, tZero.alice())).isNull();
        assertThat(tZero.currentReferendum().state()).isEqualTo(ReferendumState.PRE_POLLING);
    }

    @Test
    void coldWarEmitsDynamicMinSelectionsAndSkipsLocationForNonCardinalWhenPlayerChosen() {
        // Non-Cardinal (Bishop) with location in play:
        // 1) Picks a player -> TARGET_CARD is skipped automatically (straight to POLLING)
        CardTestHarness tBishopPlayer = CardTestHarness.twoPlayer();
        CardView bishop = tBishopPlayer.spawnVampire(tBishopPlayer.alice(), "201734", 8);
        bishop.set(Attributes.TITLE, Title.BISHOP.name());
        tBishopPlayer.spawnVampire(tBishopPlayer.bob(), "201711", 5);
        tBishopPlayer.attachInPlayCard(tBishopPlayer.bob(), tBishopPlayer.bob(), "100135");
        CardView cw = tBishopPlayer.spawnHandCard(tBishopPlayer.alice(), "102312");
        tBishopPlayer.enterMinionPhase(tBishopPlayer.alice());

        tBishopPlayer.playFirstUsableAction(tBishopPlayer.alice(), bishop, cw).passAllActionImpulse();

        ArgumentPromptSpec.EntityChoiceSpec playerSpec =
                (ArgumentPromptSpec.EntityChoiceSpec) currentPrompt(tBishopPlayer, tBishopPlayer.alice()).spec();
        assertThat(playerSpec.minSelections()).isEqualTo(0);
        assertThat(playerSpec.maxSelections()).isEqualTo(1);

        tBishopPlayer.provideArg(tBishopPlayer.alice(), Attributes.TARGET_PLAYER, tBishopPlayer.bob().id());
        assertThat(currentPrompt(tBishopPlayer, tBishopPlayer.alice())).isNull();
        assertThat(tBishopPlayer.currentReferendum().state()).isEqualTo(ReferendumState.PRE_POLLING);

        // 2) Skips player ("") -> TARGET_CARD requires 1..1 location
        CardTestHarness tBishopLoc = CardTestHarness.twoPlayer();
        CardView bishop2 = tBishopLoc.spawnVampire(tBishopLoc.alice(), "201734", 8);
        bishop2.set(Attributes.TITLE, Title.BISHOP.name());
        tBishopLoc.spawnVampire(tBishopLoc.bob(), "201711", 5);
        CardView loc2 = tBishopLoc.attachInPlayCard(tBishopLoc.bob(), tBishopLoc.bob(), "100135");
        CardView cw2 = tBishopLoc.spawnHandCard(tBishopLoc.alice(), "102312");
        tBishopLoc.enterMinionPhase(tBishopLoc.alice());

        tBishopLoc.playFirstUsableAction(tBishopLoc.alice(), bishop2, cw2)
                .passAllActionImpulse()
                .provideArg(tBishopLoc.alice(), Attributes.TARGET_PLAYER, "");
        ArgumentPromptSpec.EntityChoiceSpec locSpec =
                (ArgumentPromptSpec.EntityChoiceSpec) currentPrompt(tBishopLoc, tBishopLoc.alice()).spec();
        assertThat(locSpec.regions()).containsExactly(Region.IN_PLAY);
        assertThat(locSpec.minSelections()).isEqualTo(1);
        assertThat(locSpec.maxSelections()).isEqualTo(1);
        assertThat(locSpec.candidateIds()).containsExactly(loc2.id());

        // 3) Cardinal who picks a player STILL gets optional 0..1 TARGET_CARD prompt
        CardTestHarness tCardinal = CardTestHarness.twoPlayer();
        CardView cardinal = tCardinal.spawnVampire(tCardinal.alice(), "201733", 9);
        tCardinal.spawnVampire(tCardinal.bob(), "201711", 5);
        CardView loc3 = tCardinal.attachInPlayCard(tCardinal.bob(), tCardinal.bob(), "100135");
        CardView cw3 = tCardinal.spawnHandCard(tCardinal.alice(), "102312");
        tCardinal.enterMinionPhase(tCardinal.alice());

        tCardinal.playFirstUsableAction(tCardinal.alice(), cardinal, cw3)
                .passAllActionImpulse()
                .provideArg(tCardinal.alice(), Attributes.TARGET_PLAYER, tCardinal.bob().id());
        ArgumentPromptSpec.EntityChoiceSpec optLocSpec =
                (ArgumentPromptSpec.EntityChoiceSpec) currentPrompt(tCardinal, tCardinal.alice()).spec();
        assertThat(optLocSpec.minSelections()).isEqualTo(0);
        assertThat(optLocSpec.maxSelections()).isEqualTo(1);
        assertThat(optLocSpec.candidateIds()).containsExactly(loc3.id());
    }

    @Test
    void empiresFallEmitsMultiPlayerEntityChoiceSpec() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cardinal = t.spawnVampire(t.alice(), "201733", 9);
        t.spawnVampire(t.bob(), "201734", 8);
        CardView ef = t.spawnHandCard(t.alice(), "102318");
        t.enterMinionPhase(t.alice());

        t.playFirstUsableAction(t.alice(), cardinal, ef).passAllActionImpulse();

        ClientArgumentPrompt prompt = currentPrompt(t, t.alice());
        assertThat(prompt).isNotNull();
        assertThat(prompt.argumentName()).isEqualTo(Attributes.TARGET_PLAYERS);
        ArgumentPromptSpec.EntityChoiceSpec spec = (ArgumentPromptSpec.EntityChoiceSpec) prompt.spec();
        assertThat(spec.entityTypes()).containsExactly(EntityType.PLAYER);
        assertThat(spec.minSelections()).isEqualTo(1);
        assertThat(spec.maxSelections()).isEqualTo(2);
        assertThat(spec.candidateIds()).containsExactlyInAnyOrder(t.alice().id(), t.bob().id());
    }

    @Test
    void anielEmitsOptionChoiceSpecIncludingBothCorruptionAndAttachedDisciplineCards() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aniel = t.spawnVampire(t.alice(), "201666", 6);
        CardView target = t.spawnVampire(t.bob(), "201711", 5);
        StandardGameActions.addCorruptionCounter(target, t.alice().id(), 1);
        CardView attachedDiscCard = t.attachInPlayCard(t.bob(), target, "101550");
        t.enterMinionPhase(t.alice());

        t.chooseAction(t.alice(), "201666:burn_corruption_or_discipline_card", aniel, aniel);
        ArgumentPromptSpec.EntityChoiceSpec minionSpec =
                (ArgumentPromptSpec.EntityChoiceSpec) currentPrompt(t, t.alice()).spec();
        assertThat(minionSpec.regions()).containsExactly(Region.READY);
        assertThat(minionSpec.candidateIds()).containsExactly(target.id());

        t.provideArg(t.alice(), Attributes.TARGET_MINION, target.id());
        ClientArgumentPrompt targetPrompt = currentPrompt(t, t.alice());
        assertThat(targetPrompt).isNotNull();
        assertThat(targetPrompt.argumentName()).isEqualTo(Attributes.TARGET);
        assertThat(targetPrompt.spec()).isInstanceOf(ArgumentPromptSpec.OptionChoiceSpec.class);
        ArgumentPromptSpec.OptionChoiceSpec optSpec = (ArgumentPromptSpec.OptionChoiceSpec) targetPrompt.spec();
        assertThat(optSpec.options()).extracting(ArgumentPromptSpec.OptionItem::value)
                .containsExactly("CORRUPTION", attachedDiscCard.id().toString());
    }

    @Test
    void spontaneousPowerEmitsDisciplineOptionDomain() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), "201711", 5);
        CardView sp = t.spawnHandCard(t.alice(), "101855");
        t.enterMasterPhase(t.alice(), 1);

        t.chooseAction(t.alice(), "101855", t.alice(), sp);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, vamp.id());

        ClientArgumentPrompt prompt = currentPrompt(t, t.alice());
        assertThat(prompt).isNotNull();
        assertThat(prompt.spec()).isInstanceOf(ArgumentPromptSpec.OptionChoiceSpec.class);
        ArgumentPromptSpec.OptionChoiceSpec spec = (ArgumentPromptSpec.OptionChoiceSpec) prompt.spec();
        assertThat(spec.domain()).isEqualTo(ArgumentPromptSpec.OptionDomain.DISCIPLINE);
    }

    @Test
    void bloodPuppyEmitsHumanReadableOptionLabels() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bp = t.spawnInPlayCard(t.alice(), "100207");
        bp.set(Attributes.BLOOD, 3);
        t.enterUnlockPhase(t.alice());

        t.chooseAction(t.alice(), "100207:unlock_use", t.alice(), bp);

        ClientArgumentPrompt prompt = currentPrompt(t, t.alice());
        assertThat(prompt).isNotNull();
        ArgumentPromptSpec.OptionChoiceSpec spec = (ArgumentPromptSpec.OptionChoiceSpec) prompt.spec();
        assertThat(spec.options()).extracting(ArgumentPromptSpec.OptionItem::label)
                .doesNotContain("TO_POOL", "FROM_BANK", "BURN_ALL")
                .contains("Move 1 blood to your pool", "Add 1 blood from blood bank");
    }

    @Test
    void raveEmitsDynamicallyClampedBloodNumberRangeSpec() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), "201711", 5);
        CardView ally = t.spawnVampire(t.alice(), "201576", 4);
        CardView rave = t.spawnHandCard(t.alice(), "101549");
        t.enterMinionPhase(t.alice());

        t.chooseAction(t.alice(), "101549", actor, rave);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, ally.id());

        ClientArgumentPrompt prompt = currentPrompt(t, t.alice());
        assertThat(prompt).isNotNull();
        assertThat(prompt.argumentName()).isEqualTo(Attributes.AMOUNT);
        assertThat(prompt.spec()).isInstanceOf(ArgumentPromptSpec.NumberRangeSpec.class);
        ArgumentPromptSpec.NumberRangeSpec spec = (ArgumentPromptSpec.NumberRangeSpec) prompt.spec();
        assertThat(spec.min()).isEqualTo(0);
        assertThat(spec.max()).isEqualTo(5);
        assertThat(spec.unit()).isEqualTo("blood");
    }

    @Test
    void allRegisteredGameActionsAndReferendumsUseStrictlyStructuredArguments() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> violations = new java.util.ArrayList<>();

        List<GameActionDefinition> allGameActions = t.cards().gameActionDefinitions();
        assertThat(allGameActions).isNotEmpty();
        for (GameActionDefinition def : allGameActions) {
            if (StandardGameActions.GAME_OF_MALKAV_CHOOSE.equals(def.id())) {
                continue; // Dedicated ClientSecretChoicePrompt sentinel
            }
            for (GameActionArgument arg : def.arguments()) {
                GameActionArgument unwrapped = arg.unwrap();
                if (!(unwrapped instanceof EntityChoiceArgument
                        || unwrapped instanceof OptionChoiceArgument
                        || unwrapped instanceof NumberRangeArgument
                        || unwrapped instanceof AllocationArgument)) {
                    violations.add("GameAction " + def.id() + " arg '" + arg.name() + "' is unstructured: "
                            + unwrapped.getClass().getName());
                }
            }
        }

        List<ReferendumDefinition> allReferendums = t.cards().referendumDefinitions();
        assertThat(allReferendums).isNotEmpty();
        for (ReferendumDefinition refDef : allReferendums) {
            for (GameActionArgument term : refDef.terms()) {
                GameActionArgument unwrapped = term.unwrap();
                if (!(unwrapped instanceof EntityChoiceArgument
                        || unwrapped instanceof OptionChoiceArgument
                        || unwrapped instanceof NumberRangeArgument
                        || unwrapped instanceof AllocationArgument)) {
                    violations.add("Referendum " + refDef.id() + " term '" + term.name() + "' is unstructured: "
                            + unwrapped.getClass().getName());
                }
            }
        }

        assertThat(violations)
                .as("All GameActionDefinitions and ReferendumDefinitions must use typed structured arguments")
                .isEmpty();
    }

    @Test
    void allRegisteredArgumentsHaveHumanReadablePromptDescriptions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> violations = new java.util.ArrayList<>();
        java.util.regex.Pattern camelCaseToken = java.util.regex.Pattern.compile("\\b[a-z]+[A-Z][A-Za-z]*\\b");
        List<String> allowedPrefixes = List.of("Choose ", "Allocate ", "Select ", "Pick ", "Discard ", "Burn ", "Move ");

        java.util.function.BiConsumer<String, GameActionArgument> checkArg = (ownerId, arg) -> {
            String desc = arg.description();
            if (desc == null || desc.isBlank()) {
                violations.add(ownerId + " arg '" + arg.name() + "' has blank description");
                return;
            }
            boolean validPrefix = allowedPrefixes.stream().anyMatch(desc::startsWith);
            if (!validPrefix) {
                violations.add(ownerId + " arg '" + arg.name() + "' does not start with imperative verb: '" + desc + "'");
            }
            if (desc.contains("_") || camelCaseToken.matcher(desc).find()) {
                violations.add(ownerId + " arg '" + arg.name() + "' leaks raw identifier token: '" + desc + "'");
            }
        };

        var repo = (net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository) t.game().gameActionDefinitions();
        for (GameActionDefinition def : repo.all()) {
            if (StandardGameActions.GAME_OF_MALKAV_CHOOSE.equals(def.id())) {
                continue;
            }
            for (GameActionArgument arg : def.arguments()) {
                checkArg.accept("GameAction " + def.id(), arg);
            }
        }
        for (ReferendumDefinition refDef : t.cards().referendumDefinitions()) {
            for (GameActionArgument term : refDef.terms()) {
                checkArg.accept("Referendum " + refDef.id(), term);
            }
        }

        assertThat(violations)
                .as("All registered GameActionArguments must have clean, human-readable prompt descriptions")
                .isEmpty();

        // Representative spot checks for semantic specificity
        GameActionDefinition misere = t.game().gameActionDefinitions().byId("101147");
        assertThat(misere.arguments()).extracting(GameActionArgument::description)
                .containsExactly(
                        "Choose Disciplines to use",
                        "Choose a locked ready minion controlled by another Methuselah");

        GameActionDefinition magicOfTheSmith = t.game().gameActionDefinitions().byId("101143");
        assertThat(magicOfTheSmith.arguments()).extracting(GameActionArgument::description)
                .containsExactly("Choose an equipment card from your library");

        GameActionDefinition dawnDecision = t.game().gameActionDefinitions().byId("100501:decision");
        assertThat(dawnDecision.arguments()).extracting(GameActionArgument::description)
                .containsExactly("Choose whether to cancel the block attempt or continue");

        GameActionDefinition pochtli = t.game().gameActionDefinitions().byId("201127:ash_to_library");
        assertThat(pochtli.arguments()).extracting(GameActionArgument::description)
                .containsExactly(
                        "Choose a library card from your ash heap to shuffle into your library",
                        "Choose a second library card from your ash heap to shuffle into your library (optional)");

        GameActionDefinition lazar = t.game().gameActionDefinitions().byId("200819:move_uncontrolled_blood");
        assertThat(lazar.arguments()).extracting(GameActionArgument::description)
                .containsExactly(
                        "Choose your prey",
                        "Choose an uncontrolled vampire controlled by your prey to take 1 blood from",
                        "Choose an uncontrolled vampire you control to receive 1 blood");

        ReferendumDefinition consanguineousBoon = t.game().referendumDefinitions().byId("100410");
        assertThat(consanguineousBoon.terms())
                .extracting(GameActionArgument::description)
                .containsExactly("Choose a Clan");
    }
}
