package net.vekn.vtes.cards;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StandardCardsTest {

    @Test
    void shouldRegisterAllStandardCards() {
        Cards cards = StandardCards.create();

        // Total 4149 cards registered
        Card aabbt = cards.byId("200001");
        assertThat(aabbt).isNotNull();
        assertThat(aabbt.name()).isEqualTo("Aabbt Kindred (G2)");
        assertThat(aabbt.get(Card.TYPE)).isEqualTo("Vampire");
        assertThat(aabbt.get(Card.CLAN)).isEqualTo("Ministry");
        assertThat(aabbt.get(Card.CAPACITY)).isEqualTo("4");
        assertThat(aabbt.get(Card.GROUP)).isEqualTo("2");
        assertThat(aabbt.get(Card.SECT)).isEqualTo("INDEPENDENT");

        Card aaradhya = cards.byId("201733");
        assertThat(aaradhya).isNotNull();
        assertThat(aaradhya.name()).isEqualTo("Aaradhya, The Callous Tyrant (G6)");
        assertThat(aaradhya.get(Card.CLAN)).isEqualTo("Ventrue");
        assertThat(aaradhya.get(Card.TITLE)).isEqualTo("CARDINAL");
        assertThat(aaradhya.get(Card.SECT)).isEqualTo("SABBAT");
        assertThat(aaradhya.get(Card.CAPACITY)).isEqualTo("10");

        Card magnum = cards.byId("100001");
        assertThat(magnum).isNotNull();
        assertThat(magnum.name()).isEqualTo(".44 Magnum");
        assertThat(magnum.get(Card.TYPE)).isEqualTo("Equipment");
        assertThat(magnum.get(Card.POOL_COST)).isEqualTo("2");

        Card govern = cards.byId("100845");
        assertThat(govern).isNotNull();
        assertThat(govern.name()).isEqualTo("Govern the Unaligned");
        assertThat(govern.get(Card.TYPE)).isEqualTo("Action");
        assertThat(govern.get(Card.BLOOD_COST)).isEqualTo("1");
        assertThat(govern.get(Card.POOL_COST)).isNull();

        // Free Card (no cost)
        Card abombwe = cards.byId("100009");
        assertThat(abombwe.name()).isEqualTo("Abombwe");
        assertThat(abombwe.get(Card.BLOOD_COST)).isNull();
        assertThat(abombwe.get(Card.POOL_COST)).isNull();

        // Blood Cost (numeric)
        Card acrobatics = cards.byId("100020");
        assertThat(acrobatics.name()).isEqualTo("Acrobatics");
        assertThat(acrobatics.get(Card.BLOOD_COST)).isEqualTo("1");

        // Pool Cost (numeric)
        Card archon = cards.byId("100085");
        assertThat(archon.name()).isEqualTo("Archon Investigation");
        assertThat(archon.get(Card.POOL_COST)).isEqualTo("3");

        // Variable Blood Cost (X)
        Card awe = cards.byId("100119");
        assertThat(awe.name()).isEqualTo("Awe");
        assertThat(awe.get(Card.BLOOD_COST)).isEqualTo("X");

        // Variable Pool Cost (X)
        Card bounty = cards.byId("100242");
        assertThat(bounty.name()).isEqualTo("Bounty");
        assertThat(bounty.get(Card.POOL_COST)).isEqualTo("X");

        // Conviction Cost (X)
        Card livingWood = cards.byId("101115");
        assertThat(livingWood.name()).isEqualTo("Living Wood Staff");
        assertThat(livingWood.get(Card.CONVICTION_COST)).isEqualTo("X");

        // Burn Option
        Card blackBeast = cards.byId("100164");
        assertThat(blackBeast.name()).isEqualTo("The Black Beast");
        assertThat(blackBeast.get(Card.BURN_OPTION)).isEqualTo("true");
        assertThat(((CardImpl) blackBeast).burnOption()).isTrue();

        assertThat(magnum.get(Card.BURN_OPTION)).isNull();
        assertThat(((CardImpl) magnum).burnOption()).isFalse();
    }
}
