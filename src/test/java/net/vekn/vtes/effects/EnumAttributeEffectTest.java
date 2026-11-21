package net.vekn.vtes.effects;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.Value;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnumAttributeEffectTest {

    @Test
    void shouldSetConstantEnumValue() {
        EnumAttributeEffect<Sect> effect = EnumAttributeEffect.set(Attributes.SECT, Sect.ANARCH, "Became Anarch via The Red Sign");

        assertThat(effect.attribute()).isEqualTo(Attributes.SECT);
        assertThat(effect.appliesTo(Attributes.SECT)).isTrue();
        assertThat(effect.appliesTo(Attributes.CLAN)).isFalse();

        Value<String> base = Value.of("CAMARILLA", "Base sect");
        Value<String> altered = effect.alter(base);

        assertThat(altered.value()).isEqualTo("ANARCH");
        assertThat(altered.description()).containsExactly("Base sect", "Became Anarch via The Red Sign");
    }

    @Test
    void shouldModifyEnumValueDynamically() {
        EnumAttributeEffect<DisciplineLevel> effect = EnumAttributeEffect.of(
                "Auspex",
                DisciplineLevel.class,
                level -> level != null ? level.addLevel() : DisciplineLevel.INFERIOR,
                "+1 Auspex level from Auspex Master"
        );

        Value<String> inferior = Value.of("INFERIOR", "Base Auspex");
        Value<String> superior = effect.alter(inferior);

        assertThat(superior.value()).isEqualTo("SUPERIOR");
        assertThat(superior.description()).containsExactly("Base Auspex", "+1 Auspex level from Auspex Master");

        Value<String> fromNull = effect.alter(null);
        assertThat(fromNull.value()).isEqualTo("INFERIOR");
        assertThat(fromNull.description()).containsExactly("+1 Auspex level from Auspex Master");
    }

    @Test
    void shouldValidateNullArguments() {
        assertThatThrownBy(() -> new EnumAttributeEffect<>(null, Sect.class, s -> s, "desc"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("attribute is null");

        assertThatThrownBy(() -> new EnumAttributeEffect<>(Attributes.SECT, null, s -> s, "desc"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("enumClass is null");

        assertThatThrownBy(() -> new EnumAttributeEffect<>(Attributes.SECT, Sect.class, null, "desc"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("modifier is null");

        assertThatThrownBy(() -> EnumAttributeEffect.set(Attributes.CLAN, null, "desc"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("newValue is null");
    }

    @Test
    void shouldFilterEnumEffectByCondition() {
        EnumAttributeEffect<Sect> effect = EnumAttributeEffect.set(
                Attributes.SECT,
                Sect.ANARCH,
                "Became Anarch",
                host -> "Brujah".equals(host.get(Attributes.CLAN))
        );

        assertThat(effect.appliesTo(Attributes.SECT)).isTrue();
    }

    @Test
    void shouldSupportEffectLevelMarkerOnEnumAttributeEffect() {
        EnumAttributeEffect<Sect> inferiorSet = EnumAttributeEffect.set(
                Attributes.SECT,
                Sect.ANARCH,
                "Became Anarch",
                Attributes.EFFECT_LEVEL_INFERIOR
        );
        EnumAttributeEffect<DisciplineLevel> superiorTransform = EnumAttributeEffect.of(
                "Auspex",
                DisciplineLevel.class,
                level -> level != null ? level.addLevel() : DisciplineLevel.INFERIOR,
                "+1 Auspex",
                Attributes.EFFECT_LEVEL_SUPERIOR
        );
        EnumAttributeEffect<Clan> conditional = EnumAttributeEffect.set(
                Attributes.CLAN,
                Clan.TOREADOR,
                "Turned Toreador",
                host -> host != null,
                Attributes.EFFECT_LEVEL_SUPERIOR
        );

        assertThat(inferiorSet.effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(inferiorSet.matchesEffectLevel(null)).isFalse();
        assertThat(superiorTransform.effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(conditional.effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_SUPERIOR);
    }
}

