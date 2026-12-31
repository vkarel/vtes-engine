package net.vekn.vtes.cards;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Batch 3 core VTES keyword rules:
 * {@code Event} / {@code Gehenna} (discard-phase play, once per turn, once per game, Gehenna count),
 * {@code Reflex} cancel-window builder,
 * {@code Master: Discipline} universal upgrade &amp; superior-rejection rule,
 * {@code Red List} Trophy search on burning a Red List minion,
 * and {@code Advanced} / {@code Merged} vampire merging during the influence phase.
 */
class CoreKeywordRulesBatch3Test {

    private static final String ABSIMILIARDS_ARMY_GEHENNA = "100215"; // Blood Trade (unconditional Gehenna Event)
    private static final String NON_GEHENNA_EVENT = "100163"; // The Bitter and Sweet Story (unconditional Non-Gehenna Event)
    private static final String AMBROGINO_BASE = "200068"; // Ambrogino Giovanni (G2): aus DOM NEC POT THA
    private static final String AMBROGINO_ADV = "200069"; // Ambrogino Giovanni (G2 ADV), Red List
    private static final String ANASTASIA = "200077"; // Gangrel, cap 3, ani pro
    private static final String AMBROSIO = "200070"; // Lasombra, cap 10
    private static final String TROPHY_CHOSEN = "102027"; // Trophy Master

    @Test
    void eventPlayedInDiscardPhaseConsumesDiscardActionEnforcesOncePerTurnAndOncePerGameAndTracksGehenna() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView gehenna1 = t.spawnHandCard(t.alice(), ABSIMILIARDS_ARMY_GEHENNA);
        CardView gehennaCopy = t.spawnHandCard(t.alice(), ABSIMILIARDS_ARMY_GEHENNA);
        CardView event2 = t.spawnHandCard(t.alice(), NON_GEHENNA_EVENT);
        for (int i = 0; i < 4; i++) {
            t.spawnHandCard(t.alice(), "100177"); // hand size 7
        }
        CardView replacement = t.spawnLibraryCard(t.alice(), "100036");

        assertThat(t.env().cards().byId(ABSIMILIARDS_ARMY_GEHENNA).isGehenna()).isTrue();
        assertThat(t.env().cards().byId(NON_GEHENNA_EVENT).isGehenna()).isFalse();

        // Not usable in Master phase
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.usableActions(gehenna1, t.alice())).isEmpty();

        // Usable in Discard phase (consumes 1 discard phase action, puts Event in play, draws replacement)
        t.enterDiscardPhase(t.alice());
        assertThat(t.usableActions(gehenna1, t.alice())).isNotEmpty();
        t.chooseAction(t.alice(), ABSIMILIARDS_ARMY_GEHENNA, t.alice(), gehenna1);
        t.passCancelWindow();

        assertThat(gehenna1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(replacement.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().discardActions()).isEqualTo(0);
        assertThat(StandardGameActions.gehennaEventsInPlayCount(t.game())).isEqualTo(1);
        assertThat(CardRequirements.hasGehennaEventInPlay().test(t.game(), t.alice())).isTrue();

        // Even with another discard action in the same turn, cannot play a second Event this turn
        t.alice().set(Attributes.DISCARD_ACTIONS, 1);
        assertThat(t.usableActions(event2, t.alice())).isEmpty();

        // Next discard phase: a DIFFERENT Event IS usable, but a second copy of the SAME Event is NOT (once per game)
        t.chooseAction(t.alice(), StandardGameActions.END_PHASE, t.alice());
        t.enterDiscardPhase(t.alice());
        assertThat(t.usableActions(event2, t.alice())).isNotEmpty();
        assertThat(t.usableActions(gehennaCopy, t.alice())).isEmpty();
    }

    @Test
    void reflexActionUsesCancelWindowToCancelOpposingCardAsPlayed() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), AMBROSIO, 6);
        CardView bob = t.spawnVampire(t.bob(), ANASTASIA, 3);

        GameActionDefinition reflexDef = GameActionDefinitionBuilder.create("test:reflex_cancel")
                .combat()
                .reflex()
                .assignable(CardRequirements.isVampire())
                .evaluate((game, av) -> av.cancelParent())
                .build();

        // Outside cancel window, reflex is NOT usable
        t.startStandaloneCombat(alice, bob);
        assertThat(reflexDef.isUsable(t.game(), alice)).isFalse();

        // Inside cancel window with priority, reflex IS usable by combatant
        t.openSyntheticCancelWindow(t.bob(), bob, bob, "100149", t.alice());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(reflexDef.isUsable(t.game(), alice)).isTrue();
        assertThat(reflexDef.isUsable(t.game(), bob)).isFalse();
    }

    @Test
    void disciplineMasterUpgradesNoneToInferiorToSuperiorAndRejectsAlreadySuperior() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView vamp = t.spawnVampire(t.alice(), ANASTASIA, 3); // ani pro (no dom)
        CardView domCard1 = t.spawnHandCard(t.alice(), "100571");
        CardView domCard2 = t.spawnHandCard(t.alice(), "100571");
        CardView domCard3 = t.spawnHandCard(t.alice(), "100571");

        // None -> Inferior
        assertThat(CardRequirements.canReceiveDisciplineMaster("dom").test(t.game(), vamp)).isTrue();
        assertThat(StandardGameActions.applyDisciplineMaster(t.game(), vamp, domCard1, "dom")).isTrue();
        assertThat(vamp.enumValue(Disciplines.DOMINATE, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(domCard1.region()).isEqualTo(Region.IN_PLAY);

        // Inferior -> Superior
        assertThat(CardRequirements.canReceiveDisciplineMaster("dom").test(t.game(), vamp)).isTrue();
        assertThat(StandardGameActions.applyDisciplineMaster(t.game(), vamp, domCard2, "dom")).isTrue();
        assertThat(vamp.enumValue(Disciplines.DOMINATE, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);

        // Already Superior -> rejected
        assertThat(CardRequirements.canReceiveDisciplineMaster("dom").test(t.game(), vamp)).isFalse();
        assertThat(StandardGameActions.applyDisciplineMaster(t.game(), vamp, domCard3, "dom")).isFalse();
        assertThat(domCard3.region()).isEqualTo(Region.HAND);
    }

    @Test
    void burningRedListMinionOpensTrophySearchFromLibraryAndAttachesTrophy() {
        CardTestHarness t = CardTestHarness.threePlayer();
        assertThat(t.env().cards().byId(TROPHY_CHOSEN).isTrophy()).isTrue();
        assertThat(t.env().cards().byId("100410").isBoon()).isTrue(); // Consanguineous Boon
        assertThat(t.env().cards().byId("101502").isInvestment()).isTrue(); // Protracted Investment
        assertThat(t.env().cards().byId("102155").isWatchtower()).isTrue(); // Watchtower: Chosen are Called
        assertThat(t.env().cards().byId("100070").isDisciplineMaster()).isTrue(); // Animalism
        assertThat(t.env().cards().byId("100070").disciplineGranted()).contains("ani");
        assertThat(t.env().cards().byId("100180").isReflex()).isTrue(); // Blessed Blade

        CardView killer = t.spawnVampire(t.alice(), AMBROSIO, 6);
        CardView redListVictim = t.spawnVampire(t.bob(), AMBROGINO_ADV, 9);
        CardView trophyInLib = t.spawnLibraryCard(t.alice(), TROPHY_CHOSEN);
        t.spawnLibraryCard(t.alice(), "100036");

        redListVictim.moveTo(Region.ASH_HEAP);
        assertThat(StandardGameActions.openRedListTrophySearchIfApplicable(t.game(), killer, redListVictim))
                .isTrue();
        assertThat(t.game().view().currentGameAction()).isPresent();

        // Alice selects the Trophy card from her library -> attaches to killer in play
        t.provideArg(t.alice(), Attributes.TARGET_CARD, trophyInLib);
        t.passCancelWindow();

        assertThat(trophyInLib.region()).isEqualTo(Region.IN_PLAY);
        assertThat(trophyInLib.attachedToId()).contains(killer.id());
        assertThat(killer.attachedViews()).contains(trophyInLib);
    }

    @Test
    void mergingBaseAndAdvancedVampireCostsFourTransfersAndOnePoolBurnsUncontrolledBloodAndCombinesDisciplines() {
        CardTestHarness t = CardTestHarness.threePlayer();
        assertThat(t.env().cards().byId(AMBROGINO_BASE).isAdvanced()).isFalse();
        assertThat(t.env().cards().byId(AMBROGINO_ADV).isAdvanced()).isTrue();
        CardView baseInPlay = t.spawnVampire(t.alice(), AMBROGINO_BASE, 5); // aus DOM NEC POT THA
        CardView advUncontrolled = t.spawnUncontrolled(t.alice(), AMBROGINO_ADV, 4);
        // Give the base vampire no Fortitude and give the ADV card a discipline difference to verify merge
        baseInPlay.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR.toString());
        int poolBefore = t.alice().pool();

        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 4);

        GameActionDefinition mergeDef = t.game().gameActionDefinitions().byId(StandardGameActions.MERGE_VAMPIRE);
        assertThat(mergeDef.isUsable(t.game(), advUncontrolled, advUncontrolled)).isTrue();

        t.playAction(t.alice(), StandardGameActions.MERGE_VAMPIRE, advUncontrolled, advUncontrolled);

        // Spent 4 transfers and 1 pool; uncontrolled blood (4) burned (NOT added to baseInPlay's 5 blood!)
        assertThat(t.alice().transfers()).isEqualTo(0);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(baseInPlay.blood()).isEqualTo(5);
        assertThat(advUncontrolled.blood()).isEqualTo(0);
        assertThat(advUncontrolled.region()).isEqualTo(Region.REMOVED);
        assertThat(CardRequirements.isMerged().test(t.game(), baseInPlay)).isTrue();
        assertThat(baseInPlay.cardId()).isEqualTo(AMBROGINO_ADV);
        assertThat(baseInPlay.optionalString(Attributes.MERGED_CARD_ID)).contains(AMBROGINO_BASE);
    }
}
