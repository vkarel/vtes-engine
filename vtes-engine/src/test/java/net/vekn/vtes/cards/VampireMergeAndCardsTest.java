package net.vekn.vtes.cards;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;

import org.junit.jupiter.api.Test;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the full VEKN Vampire Merge rules (advanced on top applying in full,
 * base underneath retaining special text, burning both cards together) and the three merge cards:
 * {@code Legacy} ({@code 101085}), {@code Epiphany} ({@code 100655}), and
 * {@code Gift of Experience} ({@code 100826}).
 */
class VampireMergeAndCardsTest {

    private static final String BECKETT_BASE = "200183"; // cap 7, cel ANI FOR PRO, special action
    private static final String BECKETT_ADV = "200184"; // cap 8, cel tha ANI FOR PRO
    private static final String DYLAN_BASE = "200394"; // cap 6, aus cel dom for pro
    private static final String DYLAN_ADV = "200395"; // cap 6, aus cel dai dom pro FOR, Infernal, Red List
    private static final String LEGACY = "101085";
    private static final String EPIPHANY = "100655";
    private static final String GIFT_OF_EXPERIENCE = "100826";

    @Test
    void mergePutsAdvancedOnTopRetainsBaseSpecialTextAndBurnsBothCardsTogether() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView beckett = t.spawnVampire(t.alice(), BECKETT_BASE, 5);
        CardView beckettAdv = t.spawnUncontrolled(t.alice(), BECKETT_ADV, 4);
        int poolBefore = t.alice().pool();

        // Before merge: base Beckett (cap 7, no Blood Sorcery/Thaumaturgy)
        assertThat(beckett.capacity()).isEqualTo(7);
        assertThat(beckett.enumValue(Disciplines.BLOOD_SORCERY, DisciplineLevel.class).value()).isNull();

        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 4);
        t.playAction(t.alice(), StandardGameActions.MERGE_VAMPIRE, beckettAdv, beckettAdv);

        // Cost: 4 transfers + 1 pool; incoming uncontrolled blood burned; in-play blood (5) preserved
        assertThat(t.alice().transfers()).isEqualTo(0);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(beckett.blood()).isEqualTo(5);
        assertThat(beckettAdv.blood()).isEqualTo(0);
        assertThat(beckettAdv.region()).isEqualTo(Region.REMOVED);

        // Advanced card applies in full on top (cardId switched to ADV, cap 8, gains tha)
        assertThat(beckett.cardId()).isEqualTo(BECKETT_ADV);
        assertThat(beckett.capacity()).isEqualTo(8);
        assertThat(beckett.enumValue(Disciplines.BLOOD_SORCERY, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(CardRequirements.isMerged().test(t.game(), beckett)).isTrue();
        assertThat(beckett.optionalMergedCard().map(Card::id)).contains(BECKETT_BASE);

        // Base card's special text still applies (Beckett base's special action stays assigned)
        assertThat(beckett.gameActions().stream().map(GameActionDefinition::id))
                .anyMatch(id -> id.startsWith(BECKETT_BASE + ":"));

        // When the merged vampire is burned, BOTH the advanced and base crypt cards go to the ash heap
        t.pushAndHandle(Events.burnPermanent(beckett.id(), Region.ASH_HEAP));
        assertThat(beckett.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(beckettAdv.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(CardRequirements.isMerged().test(t.game(), beckett)).isFalse();
    }

    @Test
    void legacyUnlocksAdvancedVampireMergesBaseFromCryptAndAllowsBurnOptionWhenOnlyAdvIsInTorpor() {
        CardTestHarness t = CardTestHarness.threePlayer();
        assertThat(t.env().cards().byId(LEGACY).isImplemented()).isTrue();
        assertThat(t.env().cards().byId(LEGACY).isBurnOption()).isTrue();

        CardView dylanAdv = t.spawnVampire(t.alice(), DYLAN_ADV, 6);
        CardView dylanBaseInCrypt = t.spawnCryptCard(t.alice(), DYLAN_BASE);
        CardView beckettBase = t.spawnVampire(t.alice(), BECKETT_BASE, 7);
        CardView legacy = t.spawnHandCard(t.alice(), LEGACY);

        t.enterMinionPhase(t.alice());
        // Base vampire cannot play Legacy; unmerged advanced vampire can
        assertThat(t.usableActions(legacy, beckettBase)).isEmpty();
        assertThat(t.usableActions(legacy, dylanAdv)).isNotEmpty();

        t.chooseAction(t.alice(), LEGACY, dylanAdv, legacy);
        t.passCancelWindow();
        ActionView action = t.currentAction();
        assertThat(action.stealth()).isEqualTo(2);
        assertThat(action.isDirected()).isFalse();

        t.resolveCurrentActionUnblocked();
        // Legacy unlocks the acting advanced vampire and merges the base version from crypt
        assertThat(dylanAdv.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(CardRequirements.isMerged().test(t.game(), dylanAdv)).isTrue();
        assertThat(dylanAdv.cardId()).isEqualTo(DYLAN_ADV);
        assertThat(dylanAdv.optionalMergedCard().map(Card::id)).contains(DYLAN_BASE);
        assertThat(dylanBaseInCrypt.region()).isEqualTo(Region.REMOVED);

        // Already merged vampire cannot play another Legacy
        CardView legacy2 = t.spawnHandCard(t.alice(), LEGACY);
        assertThat(t.usableActions(legacy2, dylanAdv)).isEmpty();

        // Ruling [LSJ 20091203]: Burn Option IS usable when your only unmerged ADV vampire is in torpor
        CardTestHarness tTorpor = CardTestHarness.threePlayer();
        tTorpor.spawnTorporVampire(tTorpor.alice(), DYLAN_ADV, 0);
        CardView legacyTorpor = tTorpor.spawnHandCard(tTorpor.alice(), LEGACY);
        tTorpor.enterUnlockPhase(tTorpor.alice());
        assertThat(tTorpor.usableActions(legacyTorpor, legacyTorpor).stream().map(GameActionDefinition::id))
                .contains(StandardGameActions.BURN_OPTION_DISCARD);
    }

    @Test
    void epiphanyUnlocksBaseVampireAndMergesAdvancedFromAshHeapPuttingAdvancedOnTop() {
        CardTestHarness t = CardTestHarness.threePlayer();
        assertThat(t.env().cards().byId(EPIPHANY).isImplemented()).isTrue();

        CardView dylanBase = t.spawnVampire(t.alice(), DYLAN_BASE, 6);
        CardView dylanAdvInAshHeap = t.spawnAshHeapCard(t.alice(), DYLAN_ADV);
        CardView beckettAdv = t.spawnVampire(t.alice(), BECKETT_ADV, 8);
        CardView epiphany = t.spawnHandCard(t.alice(), EPIPHANY);

        t.enterMinionPhase(t.alice());
        // Advanced vampire cannot play Epiphany; unmerged base vampire can
        assertThat(t.usableActions(epiphany, beckettAdv)).isEmpty();
        assertThat(t.usableActions(epiphany, dylanBase)).isNotEmpty();

        t.chooseAction(t.alice(), EPIPHANY, dylanBase, epiphany);
        t.passCancelWindow();
        ActionView action = t.currentAction();
        assertThat(action.stealth()).isEqualTo(2);
        assertThat(action.isDirected()).isFalse();

        t.resolveCurrentActionUnblocked();
        // Unlocked, merged, and Dylan ADV is now on top (gaining Infernal, Red List, dai, FOR)
        assertThat(dylanBase.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(CardRequirements.isMerged().test(t.game(), dylanBase)).isTrue();
        assertThat(dylanBase.cardId()).isEqualTo(DYLAN_ADV);
        assertThat(CardRequirements.isInfernal().test(t.game(), dylanBase)).isTrue();
        assertThat(CardRequirements.isRedList().test(t.game(), dylanBase)).isTrue();
        assertThat(dylanBase.enumValue(Disciplines.FORTITUDE, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        assertThat(dylanAdvInAshHeap.region()).isEqualTo(Region.REMOVED);
    }

    @Test
    void giftOfExperienceLocksChosenVampireAndMergesCounterpartFromCryptOnly() {
        CardTestHarness t = CardTestHarness.threePlayer();
        assertThat(t.env().cards().byId(GIFT_OF_EXPERIENCE).isImplemented()).isTrue();

        CardView beckettBase = t.spawnVampire(t.alice(), BECKETT_BASE, 7);
        CardView beckettAdvInCrypt = t.spawnCryptCard(t.alice(), BECKETT_ADV);
        CardView gift = t.spawnHandCard(t.alice(), GIFT_OF_EXPERIENCE);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), gift, Arg.of(Attributes.TARGET_MINION, beckettBase));

        // Chosen vampire is locked, merged with ADV from crypt on top (cap 8, gains tha)
        assertThat(beckettBase.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(CardRequirements.isMerged().test(t.game(), beckettBase)).isTrue();
        assertThat(beckettBase.cardId()).isEqualTo(BECKETT_ADV);
        assertThat(beckettBase.capacity()).isEqualTo(8);
        assertThat(beckettAdvInCrypt.region()).isEqualTo(Region.REMOVED);

        // Gift of Experience searches CRYPT only (does not pull from ash heap)
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView dylanBase = t2.spawnVampire(t2.alice(), DYLAN_BASE, 6);
        CardView dylanAdvInAsh = t2.spawnAshHeapCard(t2.alice(), DYLAN_ADV);
        CardView gift2 = t2.spawnHandCard(t2.alice(), GIFT_OF_EXPERIENCE);
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), gift2, Arg.of(Attributes.TARGET_MINION, dylanBase));
        assertThat(dylanBase.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(CardRequirements.isMerged().test(t2.game(), dylanBase)).isFalse();
        assertThat(dylanAdvInAsh.region()).isEqualTo(Region.ASH_HEAP);
    }
}
