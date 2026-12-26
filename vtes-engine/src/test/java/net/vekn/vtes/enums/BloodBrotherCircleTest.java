package net.vekn.vtes.enums;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardTestHarness;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class BloodBrotherCircleTest {

    private static final String VAMP_BARRY_CHICAGO = "200170";
    private static final String VAMP_JERRY_CHICAGO = "200697";
    private static final String VAMP_ILSE_TORRANCE = "200628";
    private static final String VAMP_ANGELO = "200094";
    private static final String VAMP_NEW_BLOOD = "201052";
    private static final String CARD_ACHILLES_HEEL = "100017";

    @Test
    void enumContainsOnlyTheFiveCanonicalVtesCircles() {
        assertThat(BloodBrotherCircle.values()).containsExactly(
                BloodBrotherCircle.BUDAPEST,
                BloodBrotherCircle.CHICAGO,
                BloodBrotherCircle.KIEV,
                BloodBrotherCircle.MEXICO_CITY,
                BloodBrotherCircle.TORRANCE);

        assertThat(BloodBrotherCircle.standardOptionItems().stream()
                .map(ArgumentPromptSpec.OptionItem::value)
                .toList())
                .containsExactly("Budapest", "Chicago", "Kiev", "Mexico City", "Torrance");

        assertThat(BloodBrotherCircle.fromName("Chicago")).contains(BloodBrotherCircle.CHICAGO);
        assertThat(BloodBrotherCircle.fromName("chicago circle")).contains(BloodBrotherCircle.CHICAGO);
        assertThat(BloodBrotherCircle.fromName("MEXICO_CITY")).contains(BloodBrotherCircle.MEXICO_CITY);
        assertThat(BloodBrotherCircle.fromName("Atlanta")).isEmpty();
        assertThat(BloodBrotherCircle.fromName("Detroit")).isEmpty();
        assertThat(BloodBrotherCircle.fromName("New York")).isEmpty();
        assertThat(BloodBrotherCircle.fromName("New Orleans")).isEmpty();
        assertThat(BloodBrotherCircle.fromName("Pittsburgh")).isEmpty();
        assertThat(BloodBrotherCircle.fromName("Washington")).isEmpty();
    }

    @Test
    void everyPrintedCircleBloodBrotherInStandardCardsMatchesCanonicalEnum() {
        Set<String> circlelessBloodBrothers = Set.of(VAMP_ANGELO, VAMP_NEW_BLOOD);
        List<Card> printedBloodBrothers = StandardCards.create().all().stream()
                .filter(Card::isVampire)
                .filter(c -> Clan.BLOOD_BROTHER.displayName().equalsIgnoreCase(c.get(Card.CLAN)))
                .toList();

        assertThat(printedBloodBrothers).hasSize(24);
        for (Card card : printedBloodBrothers) {
            String subtype = card.get(Card.SUBTYPE);
            if (circlelessBloodBrothers.contains(card.id())) {
                assertThat(subtype).as("Circleless Blood Brother %s", card.name()).isNull();
            } else {
                assertThat(BloodBrotherCircle.fromName(subtype))
                        .as("Circle Blood Brother %s (%s) subtype=%s", card.name(), card.id(), subtype)
                        .isPresent();
            }
        }
    }

    @Test
    void achillesHeelOnlyOffersCanonicalCirclesAndInPlayUniqueCircles() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_BARRY_CHICAGO, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), "200076", 4);
        CardView heel = t.spawnHandCard(t.alice(), CARD_ACHILLES_HEEL);
        t.enterMasterPhase(t.alice(), 1);

        t.chooseAction(t.alice(), CARD_ACHILLES_HEEL, t.alice(), heel);
        GameActionView ga = t.game().view().currentGameAction().orElseThrow();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobVamp.id());

        ArgumentPromptSpec.OptionChoiceSpec spec = (ArgumentPromptSpec.OptionChoiceSpec)
                ga.argumentPromptSpec().orElseThrow();
        List<String> offered = spec.options().stream()
                .map(ArgumentPromptSpec.OptionItem::value)
                .toList();
        assertThat(offered).containsExactly("Budapest", "Chicago", "Kiev", "Mexico City", "Torrance");
    }

    @Test
    void sameCircleCheckDistinguishesGroup2ChicagoFromTorranceAndHonorsNewBloodAndAngelo() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView barry = t.spawnVampire(t.alice(), VAMP_BARRY_CHICAGO, 5);
        CardView jerry = t.spawnVampire(t.alice(), VAMP_JERRY_CHICAGO, 5);
        CardView ilse = t.spawnVampire(t.alice(), VAMP_ILSE_TORRANCE, 5);
        CardView angelo = t.spawnVampire(t.alice(), VAMP_ANGELO, 5);
        CardView newBlood = t.spawnVampire(t.alice(), VAMP_NEW_BLOOD, 2);

        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(barry, jerry)).isTrue();
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(barry, ilse)).isFalse();
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(angelo, barry)).isTrue();
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(angelo, ilse)).isTrue();

        newBlood.set(Attributes.NEW_BLOOD_CIRCLE, BloodBrotherCircle.CHICAGO.displayName());
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(newBlood, barry)).isTrue();
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(newBlood, ilse)).isFalse();
    }
}
