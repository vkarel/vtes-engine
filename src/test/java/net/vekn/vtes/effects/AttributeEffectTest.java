package net.vekn.vtes.effects;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.Value;

import static org.assertj.core.api.Assertions.assertThat;

class AttributeEffectTest {

    @Test
    void shouldApplyNumericDeltaEffect() {
        NumericAttributeEffect effect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Computer Hacking");

        assertThat(effect.attribute()).isEqualTo(Attributes.BLEED_AMOUNT);
        assertThat(effect.appliesTo(Attributes.BLEED_AMOUNT)).isTrue();
        assertThat(effect.appliesTo(Attributes.STEALTH)).isFalse();

        Value<String> base = Value.of("1", "Base bleed");
        Value<String> altered = effect.alter(base);

        assertThat(altered.value()).isEqualTo("2");
        assertThat(altered.description()).containsExactly("Base bleed", "+1 bleed from Computer Hacking");
    }

    @Test
    void shouldHandleNullBaseValueInNumericEffect() {
        NumericAttributeEffect effect = NumericAttributeEffect.delta(Attributes.STEALTH, 2, "+2 stealth");

        Value<String> altered = effect.alter(null);

        assertThat(altered.value()).isEqualTo("2");
        assertThat(altered.description()).containsExactly("+2 stealth");
    }

    @Test
    void shouldSupportCustomAttributeEffect() {
        AttributeEffect effect = current -> current.alter(current.value() + " [Modified]", "Custom modifier");

        assertThat(effect.attribute()).isNull();
        assertThat(effect.appliesTo(Attributes.DAMAGE)).isTrue();

        Value<String> base = Value.of("Normal", "Base");
        Value<String> altered = effect.alter(base);

        assertThat(altered.value()).isEqualTo("Normal [Modified]");
        assertThat(altered.description()).containsExactly("Base", "Custom modifier");
    }

    @Test
    void shouldFilterByTargetViewCondition() {
        NumericAttributeEffect conditionalEffect = NumericAttributeEffect.delta(
                Attributes.INTERCEPT,
                1,
                "+1 intercept if ready",
                view -> !view.optionalBoolean(Attributes.LOCKED, false)
        );

        assertThat(conditionalEffect.appliesTo(Attributes.INTERCEPT)).isTrue();
    }

    @Test
    void shouldSupportEffectLevelMarkerOnNumericAttributeEffect() {
        NumericAttributeEffect inferior = NumericAttributeEffect.delta(
                Attributes.BLEED_AMOUNT,
                1,
                "+1 bleed",
                Attributes.EFFECT_LEVEL_INFERIOR
        );
        NumericAttributeEffect superiorConditional = NumericAttributeEffect.delta(
                Attributes.BLEED_AMOUNT,
                2,
                "+2 bleed if ready",
                view -> !view.optionalBoolean(Attributes.LOCKED, false),
                Attributes.EFFECT_LEVEL_SUPERIOR
        );

        assertThat(inferior.effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(inferior.matchesEffectLevel(null)).isFalse();
        assertThat(inferior.appliesTo(Attributes.BLEED_AMOUNT, null, null)).isFalse();

        assertThat(superiorConditional.effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(superiorConditional.matchesEffectLevel(null)).isFalse();
    }
}

