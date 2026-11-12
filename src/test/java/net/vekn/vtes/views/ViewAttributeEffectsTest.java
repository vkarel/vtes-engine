package net.vekn.vtes.views;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.EnumAttributeEffect;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ViewAttributeEffectsTest {
    private Environment environment;
    private UUID gameId;
    private Entity gameEntity;
    private Entity playerEntity;

    @BeforeEach
    void setUp() {
        environment = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();
        gameId = UUID.randomUUID();
        gameEntity = EntityUtils.createTestGame(gameId);
        playerEntity = EntityUtils.player("Alice", gameId);
    }

    @Test
    void shouldResolveBaseValueFromEntityWhenPresent() {
        // Card 200016 = Adrianne, capacity is 7 on card
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200016")
                .attribute(Attributes.CAPACITY, "9") // Overridden on entity
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        Value<String> capacity = minionView.value(Attributes.CAPACITY);

        assertThat(capacity.value()).isEqualTo("9");
        assertThat(capacity.description()).containsExactly("Entity attribute");
    }

    @Test
    void shouldResolveBaseValueFromCardWhenAbsentOnEntity() {
        // Card 200016 = Adrianne, capacity is 7 on card
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200016")
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        Value<String> capacity = minionView.value(Attributes.CAPACITY);

        assertThat(capacity.value()).isEqualTo("6");
        assertThat(capacity.description()).containsExactly("Base from card Adrianne (G1)");
    }

    @Test
    void shouldResolveDefaultValueWhenAbsentOnBothEntityAndCard() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200016")
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        Value<String> stealth = minionView.value(Attributes.STEALTH, "0");

        assertThat(stealth.value()).isEqualTo("0");
        assertThat(stealth.description()).containsExactly("Default value");
    }

    @Test
    void shouldIterateAndApplyEffectsChain() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200016") // Adrianne (cap 7)
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);

        minionView.addAttributeEffect(NumericAttributeEffect.delta(Attributes.CAPACITY, 1, "+1 from Blood Doll"));
        minionView.addAttributeEffect(NumericAttributeEffect.delta(Attributes.CAPACITY, 2, "+2 from Discipline Master"));

        Value<String> alteredCapacity = minionView.value(Attributes.CAPACITY);

        assertThat(alteredCapacity.value()).isEqualTo("9"); // 6 + 1 + 2
        assertThat(alteredCapacity.description()).containsExactly(
                "Base from card Adrianne (G1)",
                "+1 from Blood Doll",
                "+2 from Discipline Master"
        );
    }

    @Test
    void shouldOnlyApplyEffectsMatchingTargetAttribute() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200016")
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        minionView.addAttributeEffect(NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed"));
        minionView.addAttributeEffect(NumericAttributeEffect.delta(Attributes.STEALTH, 2, "+2 stealth"));

        Value<String> bleed = minionView.value(Attributes.BLEED_AMOUNT, "1");
        Value<String> stealth = minionView.value(Attributes.STEALTH, "0");

        assertThat(bleed.value()).isEqualTo("2");
        assertThat(bleed.description()).containsExactly("Default value", "+1 bleed");

        assertThat(stealth.value()).isEqualTo("2");
        assertThat(stealth.description()).containsExactly("Default value", "+2 stealth");
    }

    @Test
    void shouldProvideTypedIntegerValue() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200016")
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        minionView.addAttributeEffect(NumericAttributeEffect.delta(Attributes.CAPACITY, 1, "+1 capacity"));

        Value<Integer> intValue = minionView.integerValue(Attributes.CAPACITY, 0);

        assertThat(intValue.value()).isEqualTo(7);
        assertThat(intValue.description()).containsExactly("Base from card Adrianne (G1)", "+1 capacity");
    }

    @Test
    void shouldManageAttributeEffectsList() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        AttributeEffect effect1 = NumericAttributeEffect.delta(Attributes.STEALTH, 1, "+1 stealth");
        AttributeEffect effect2 = NumericAttributeEffect.delta(Attributes.STEALTH, 1, "+1 stealth");

        minionView.addAttributeEffect(effect1);
        minionView.addAttributeEffect(effect2);
        assertThat(minionView.attributeEffects()).containsExactly(effect1, effect2);

        minionView.removeAttributeEffect(effect1);
        assertThat(minionView.attributeEffects()).containsExactly(effect2);

        minionView.clearAttributeEffects();
        assertThat(minionView.attributeEffects()).isEmpty();
    }

    @Test
    void shouldValidateNullArguments() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);

        assertThatThrownBy(() -> minionView.addAttributeEffect(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("effect is null");

        assertThatThrownBy(() -> minionView.value(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("attribute is null");
    }

    @Test
    void shouldAlterEnumAttributeSect() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200016") // Adrianne: Camarilla
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        Value<Sect> initialSect = minionView.enumValue(Attributes.SECT, Sect.class);
        assertThat(initialSect.value()).isEqualTo(Sect.CAMARILLA);
        assertThat(initialSect.description()).containsExactly("Base from card Adrianne (G1)");

        minionView.addAttributeEffect(EnumAttributeEffect.set(Attributes.SECT, Sect.ANARCH, "Became Anarch via The Red Sign"));

        Value<Sect> alteredSect = minionView.enumValue(Attributes.SECT, Sect.class);
        assertThat(alteredSect.value()).isEqualTo(Sect.ANARCH);
        assertThat(alteredSect.description()).containsExactly(
                "Base from card Adrianne (G1)",
                "Became Anarch via The Red Sign"
        );
    }

    @Test
    void shouldAlterEnumAttributeClan() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CLAN, Clan.TOREADOR.name())
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        Value<Clan> initialClan = minionView.enumValue(Attributes.CLAN, Clan.class);
        assertThat(initialClan.value()).isEqualTo(Clan.TOREADOR);

        minionView.addAttributeEffect(EnumAttributeEffect.set(Attributes.CLAN, Clan.BRUJAH, "Turned Brujah"));

        Value<Clan> alteredClan = minionView.enumValue(Attributes.CLAN, Clan.class);
        assertThat(alteredClan.value()).isEqualTo(Clan.BRUJAH);
        assertThat(alteredClan.description()).containsExactly(
                "Entity attribute",
                "Turned Brujah"
        );
    }

    @Test
    void shouldAlterDisciplineLevelEnum() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200016") // Adrianne has "aus cel pot pre"
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        Value<DisciplineLevel> initialAuspex = minionView.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE);
        assertThat(initialAuspex.value()).isEqualTo(DisciplineLevel.INFERIOR);

        minionView.addAttributeEffect(EnumAttributeEffect.of(
                Disciplines.AUSPEX,
                DisciplineLevel.class,
                level -> level != null ? level.addLevel() : DisciplineLevel.INFERIOR,
                "+1 Auspex level from Auspex Master"
        ));

        Value<DisciplineLevel> alteredAuspex = minionView.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE);
        assertThat(alteredAuspex.value()).isEqualTo(DisciplineLevel.SUPERIOR);
        assertThat(alteredAuspex.description()).containsExactly(
                "Base from card Adrianne (G1)",
                "+1 Auspex level from Auspex Master"
        );
    }

    @Test
    void shouldSupportBooleanValueWithEffects() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.LOCKED, "false")
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        Value<Boolean> unlocked = minionView.booleanValue(Attributes.LOCKED, false);
        assertThat(unlocked.value()).isFalse();

        minionView.addAttributeEffect(current -> current.alter("true", "Locked by Sensory Deprivation"));

        Value<Boolean> locked = minionView.booleanValue(Attributes.LOCKED, false);
        assertThat(locked.value()).isTrue();
        assertThat(locked.description()).containsExactly("Entity attribute", "Locked by Sensory Deprivation");
    }

    @Test
    void shouldComposeAttributeEffectsFromAttachedViews() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200016")
                .build();

        // Equipment card: .44 Magnum (100001)
        Entity equipmentEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "100001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.INDEX, 0)
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .entity(equipmentEntity)
                .build();

        MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
        CardView equipmentView = game.getView(equipmentEntity.id(), CardView.class);

        // Before attaching equipment: bleed is 1
        Value<String> initialBleed = minionView.value(Attributes.BLEED_AMOUNT, "1");
        assertThat(initialBleed.value()).isEqualTo("1");

        // Add effect to equipment: +1 bleed from Camera Phone / equipment
        AttributeEffect equipmentEffect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Camera Phone");
        equipmentView.addAttributeEffect(equipmentEffect);

        // Attach equipment to minion
        minionView.attachView(equipmentView);

        // Minion now reflects the attached view's effect
        Value<String> alteredBleed = minionView.value(Attributes.BLEED_AMOUNT, "1");
        assertThat(alteredBleed.value()).isEqualTo("2");
        assertThat(alteredBleed.description()).containsExactly("Default value", "+1 bleed from Camera Phone");
        assertThat(minionView.allAttributeEffects()).containsExactly(equipmentEffect);

        // Detaching equipment immediately removes effect
        minionView.detachView(equipmentView);
        Value<String> restoredBleed = minionView.value(Attributes.BLEED_AMOUNT, "1");
        assertThat(restoredBleed.value()).isEqualTo("1");
        assertThat(restoredBleed.description()).containsExactly("Default value");
        assertThat(minionView.allAttributeEffects()).isEmpty();
    }

    @Test
    void shouldAccumulateEffectsFromMultipleAttachedViewsAndDirectModifiers() {
        Entity minionEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200016")
                .build();

        Entity equipEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.INDEX, 0)
                .build();

        Entity retainerEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.INDEX, 1)
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .entity(equipEntity)
                .entity(retainerEntity)
                .build();

        MinionView minion = game.getView(minionEntity.id(), MinionView.class);
        CardView equip = game.getView(equipEntity.id(), CardView.class);
        CardView retainer = game.getView(retainerEntity.id(), CardView.class);

        // Direct modifier on minion (e.g. action modifier played)
        AttributeEffect directEffect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Action Modifier");
        minion.addAttributeEffect(directEffect);

        // Equipment effect
        AttributeEffect equipEffect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Equipment");
        equip.addAttributeEffect(equipEffect);

        // Retainer effect
        AttributeEffect retainerEffect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Retainer");
        retainer.addAttributeEffect(retainerEffect);

        minion.attachView(equip);
        minion.attachView(retainer);

        Value<String> totalBleed = minion.value(Attributes.BLEED_AMOUNT, "1");
        assertThat(totalBleed.value()).isEqualTo("5"); // 1 + 1 (direct) + 1 (equip) + 2 (retainer)
        assertThat(totalBleed.description()).containsExactly(
                "Default value",
                "+1 bleed from Action Modifier",
                "+1 bleed from Equipment",
                "+2 bleed from Retainer"
        );
        assertThat(minion.attributeEffects()).containsExactly(directEffect);
        assertThat(minion.allAttributeEffects()).containsExactly(directEffect, equipEffect, retainerEffect);
    }
}
