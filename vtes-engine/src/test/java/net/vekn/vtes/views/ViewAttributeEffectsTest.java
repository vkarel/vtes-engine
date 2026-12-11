package net.vekn.vtes.views;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.EnumAttributeEffect;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ViewAttributeEffectsTest {
        private static final String ADRIANNE_ID = "200016"; // Adrianne (G1): Cap 6, Toreador, Camarilla, aus cel pot
                                                            // pre, +1 bleed

        private Environment environment;
        private Game game;
        private Entity playerEntity;

        @BeforeEach
        void setUp() {
                environment = Environment.builder()
                                .cards(StandardCards.create())
                                .views(Views.instance())
                                .build();
                UUID gameId = UUID.randomUUID();
                Entity gameEntity = EntityUtils.createTestGame(gameId);
                playerEntity = EntityUtils.player("Alice", gameId);

                game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .build();
        }

        private MinionView createMinion(Consumer<Entity.Builder> customizer) {
                Entity.Builder builder = Entity.builder()
                                .id(UUID.randomUUID())
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, ADRIANNE_ID);
                if (customizer != null) {
                        customizer.accept(builder);
                }
                Entity minionEntity = builder.build();
                game.registerEntity(minionEntity);
                return game.getView(minionEntity.id(), MinionView.class);
        }

        private MinionView createMinion() {
                return createMinion(null);
        }

        private CardView createAttachedCard(MinionView host, String cardId, AttributeEffect... effects) {
                Entity cardEntity = Entity.builder()
                                .id(UUID.randomUUID())
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                host.game().registerEntity(cardEntity);
                CardView cardView = host.game().getView(cardEntity.id(), CardView.class);
                for (AttributeEffect effect : effects) {
                        cardView.addAttributeEffect(effect);
                }
                host.attachView(cardView);
                return cardView;
        }

        @Test
        void shouldResolveBaseValueFromEntityWhenPresent() {
                MinionView minion = createMinion(b -> b.attribute(Attributes.CAPACITY, "9"));
                Value<String> capacity = minion.value(Attributes.CAPACITY);

                assertThat(capacity.value()).isEqualTo("9");
                assertThat(capacity.description()).containsExactly("Entity attribute");
        }

        @Test
        void shouldResolveBaseValueFromCardWhenAbsentOnEntity() {
                MinionView minion = createMinion();
                Value<String> capacity = minion.value(Attributes.CAPACITY);

                assertThat(capacity.value()).isEqualTo("6");
                assertThat(capacity.description()).containsExactly("Base from card Adrianne (G1)");
        }

        @Test
        void shouldResolveDefaultValueWhenAbsentOnBothEntityAndCard() {
                MinionView minion = createMinion();
                Value<String> stealth = minion.value(Attributes.STEALTH, "0");

                assertThat(stealth.value()).isEqualTo("0");
                assertThat(stealth.description()).containsExactly("Default value");
        }

        @Test
        void shouldIterateAndApplyEffectsChain() {
                MinionView minion = createMinion();
                minion.addAttributeEffect(NumericAttributeEffect.delta(Attributes.CAPACITY, 1, "+1 from Blood Doll"));
                minion.addAttributeEffect(
                                NumericAttributeEffect.delta(Attributes.CAPACITY, 2, "+2 from Discipline Master"));

                Value<String> alteredCapacity = minion.value(Attributes.CAPACITY);

                assertThat(alteredCapacity.value()).isEqualTo("9"); // 6 + 1 + 2
                assertThat(alteredCapacity.description()).containsExactly(
                                "Base from card Adrianne (G1)",
                                "+1 from Blood Doll",
                                "+2 from Discipline Master");
        }

        @Test
        void shouldOnlyApplyEffectsMatchingTargetAttribute() {
                MinionView minion = createMinion();
                minion.addAttributeEffect(NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed"));
                minion.addAttributeEffect(NumericAttributeEffect.delta(Attributes.STEALTH, 2, "+2 stealth"));

                Value<String> bleed = minion.value(Attributes.BLEED_AMOUNT, "1");
                Value<String> stealth = minion.value(Attributes.STEALTH, "0");

                assertThat(bleed.value()).isEqualTo("3");
                assertThat(bleed.description()).containsExactly("Base from card Adrianne (G1)", "+1 bleed");

                assertThat(stealth.value()).isEqualTo("2");
                assertThat(stealth.description()).containsExactly("Default value", "+2 stealth");
        }

        @Test
        void shouldProvideTypedIntegerValue() {
                MinionView minion = createMinion();
                minion.addAttributeEffect(NumericAttributeEffect.delta(Attributes.CAPACITY, 1, "+1 capacity"));

                Value<Integer> intValue = minion.integerValue(Attributes.CAPACITY, 0);

                assertThat(intValue.value()).isEqualTo(7);
                assertThat(intValue.description()).containsExactly("Base from card Adrianne (G1)", "+1 capacity");
        }

        @Test
        void shouldManageAttributeEffectsList() {
                MinionView minion = createMinion();
                AttributeEffect effect1 = NumericAttributeEffect.delta(Attributes.STEALTH, 1, "+1 stealth");
                AttributeEffect effect2 = NumericAttributeEffect.delta(Attributes.STEALTH, 1, "+1 stealth");

                minion.addAttributeEffect(effect1);
                minion.addAttributeEffect(effect2);
                assertThat(minion.attributeEffects()).containsExactly(effect1, effect2);

                minion.removeAttributeEffect(effect1);
                assertThat(minion.attributeEffects()).containsExactly(effect2);

                minion.clearAttributeEffects();
                assertThat(minion.attributeEffects()).isEmpty();
        }

        @Test
        void shouldValidateNullArguments() {
                MinionView minion = createMinion();

                assertThatThrownBy(() -> minion.addAttributeEffect(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> minion.value(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
        }

        @Test
        void shouldAlterEnumAttributeSect() {
                MinionView minion = createMinion();
                Value<Sect> initialSect = minion.enumValue(Attributes.SECT, Sect.class);
                assertThat(initialSect.value()).isEqualTo(Sect.CAMARILLA);
                assertThat(initialSect.description()).containsExactly("Base from card Adrianne (G1)");

                minion.addAttributeEffect(
                                EnumAttributeEffect.set(Attributes.SECT, Sect.ANARCH,
                                                "Became Anarch via The Red Sign"));

                Value<Sect> alteredSect = minion.enumValue(Attributes.SECT, Sect.class);
                assertThat(alteredSect.value()).isEqualTo(Sect.ANARCH);
                assertThat(alteredSect.description()).containsExactly(
                                "Base from card Adrianne (G1)",
                                "Became Anarch via The Red Sign");
        }

        @Test
        void shouldAlterEnumAttributeClan() {
                MinionView minion = createMinion(b -> b.attribute(Attributes.CLAN, Clan.TOREADOR.name()));
                Value<Clan> initialClan = minion.enumValue(Attributes.CLAN, Clan.class);
                assertThat(initialClan.value()).isEqualTo(Clan.TOREADOR);

                minion.addAttributeEffect(EnumAttributeEffect.set(Attributes.CLAN, Clan.BRUJAH, "Turned Brujah"));

                Value<Clan> alteredClan = minion.enumValue(Attributes.CLAN, Clan.class);
                assertThat(alteredClan.value()).isEqualTo(Clan.BRUJAH);
                assertThat(alteredClan.description()).containsExactly(
                                "Entity attribute",
                                "Turned Brujah");
        }

        @Test
        void shouldAlterDisciplineLevelEnum() {
                MinionView minion = createMinion();
                Value<DisciplineLevel> initialAuspex = minion.enumValue(Disciplines.AUSPEX, DisciplineLevel.class,
                                DisciplineLevel.NONE);
                assertThat(initialAuspex.value()).isEqualTo(DisciplineLevel.INFERIOR);

                minion.addAttributeEffect(EnumAttributeEffect.of(
                                Disciplines.AUSPEX,
                                DisciplineLevel.class,
                                level -> level != null ? level.addLevel() : DisciplineLevel.INFERIOR,
                                "+1 Auspex level from Auspex Master"));

                Value<DisciplineLevel> alteredAuspex = minion.enumValue(Disciplines.AUSPEX, DisciplineLevel.class,
                                DisciplineLevel.NONE);
                assertThat(alteredAuspex.value()).isEqualTo(DisciplineLevel.SUPERIOR);
                assertThat(alteredAuspex.description()).containsExactly(
                                "Base from card Adrianne (G1)",
                                "+1 Auspex level from Auspex Master");
        }

        @Test
        void shouldSupportBooleanValueWithEffects() {
                MinionView minion = createMinion(b -> b.attribute(Attributes.LOCKED, "false"));
                Value<Boolean> unlocked = minion.booleanValue(Attributes.LOCKED, false);
                assertThat(unlocked.value()).isFalse();

                minion.addAttributeEffect(current -> current.alter("true", "Locked by Sensory Deprivation"));

                Value<Boolean> locked = minion.booleanValue(Attributes.LOCKED, false);
                assertThat(locked.value()).isTrue();
                assertThat(locked.description()).containsExactly("Entity attribute", "Locked by Sensory Deprivation");
        }

        @Test
        void shouldComposeAttributeEffectsFromAttachedViews() {
                MinionView minion = createMinion();
                assertThat(minion.value(Attributes.BLEED_AMOUNT, "1").value()).isEqualTo("2");

                AttributeEffect equipmentEffect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1,
                                "+1 bleed from Camera Phone");
                CardView equipment = createAttachedCard(minion, "100001", equipmentEffect);

                Value<String> alteredBleed = minion.value(Attributes.BLEED_AMOUNT, "1");
                assertThat(alteredBleed.value()).isEqualTo("3");
                assertThat(alteredBleed.description()).containsExactly("Base from card Adrianne (G1)",
                                "+1 bleed from Camera Phone");
                assertThat(minion.allAttributeEffects()).containsExactly(equipmentEffect);

                minion.detachView(equipment);
                Value<String> restoredBleed = minion.value(Attributes.BLEED_AMOUNT, "1");
                assertThat(restoredBleed.value()).isEqualTo("2");
                assertThat(restoredBleed.description()).containsExactly("Base from card Adrianne (G1)");
                assertThat(minion.allAttributeEffects()).isEmpty();
        }

        @Test
        void shouldAccumulateEffectsFromMultipleAttachedViewsAndDirectModifiers() {
                MinionView minion = createMinion();

                AttributeEffect directEffect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1,
                                "+1 bleed from Action Modifier");
                AttributeEffect equipEffect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1,
                                "+1 bleed from Equipment");
                AttributeEffect retainerEffect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 2,
                                "+2 bleed from Retainer");

                minion.addAttributeEffect(directEffect);
                createAttachedCard(minion, "100001", equipEffect);
                createAttachedCard(minion, "101249", retainerEffect);

                Value<String> totalBleed = minion.value(Attributes.BLEED_AMOUNT, "1");
                assertThat(totalBleed.value()).isEqualTo("6"); // 2 + 1 (direct) + 1 (equip) + 2 (retainer)
                assertThat(totalBleed.description()).containsExactly(
                                "Base from card Adrianne (G1)",
                                "+1 bleed from Action Modifier",
                                "+1 bleed from Equipment",
                                "+2 bleed from Retainer");
                assertThat(minion.attributeEffects()).containsExactly(directEffect);
                assertThat(minion.allAttributeEffects())
                                .contains(directEffect, equipEffect, retainerEffect)
                                .containsAll(environment.cards().byId("101249").attributeEffects());
                assertThat(minion.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        }

        @Test
        void shouldSupplyCardAttributeEffectsFromAttachedViewToHost() {
                Card cameraPhone = CardBuilder.create("100999")
                                .name("Camera Phone")
                                .type("Equipment")
                                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                                .build();

                Game customGame = createGameWithCards(cameraPhone);
                MinionView minion = createMinionInGame(customGame, ADRIANNE_ID, null);

                CardView equip = createAttachedCardInGame(customGame, minion, "100999");

                Value<String> totalBleed = minion.value(Attributes.BLEED_AMOUNT, "1");
                assertThat(totalBleed.value()).isEqualTo("3");
                assertThat(totalBleed.description()).containsExactly(
                                "Base from card Adrianne (G1)",
                                "+1 bleedAmount from Camera Phone");
                assertThat(minion.allAttributeEffects()).containsExactlyElementsOf(cameraPhone.attributeEffects());

                minion.detachView(equip);
                assertThat(minion.value(Attributes.BLEED_AMOUNT, "1").value()).isEqualTo("2");
                assertThat(minion.allAttributeEffects()).isEmpty();
        }

        @Test
        void shouldEvaluateConditionalAttributeEffectAgainstHostMinion() {
                Card erebusMask = CardBuilder.create("100657")
                                .name("Erebus Mask")
                                .type("Equipment")
                                .attributeEffect(Attributes.STEALTH, 1,
                                                host -> "Harbinger of Skulls".equals(host.get(Attributes.CLAN)))
                                .build();

                Card alcoanHarbinger = CardBuilder.create("200042")
                                .name("Alcoan (G6)")
                                .type("Vampire")
                                .clan("Harbinger of Skulls")
                                .build();

                Game customGame = createGameWithCards(erebusMask, alcoanHarbinger);
                MinionView toreador = createMinionInGame(customGame, ADRIANNE_ID,
                                b -> b.attribute(Attributes.CLAN, "Toreador"));
                MinionView harbinger = createMinionInGame(customGame, "200042",
                                b -> b.attribute(Attributes.CLAN, "Harbinger of Skulls"));

                CardView mask = createAttachedCardInGame(customGame, toreador, "100657");
                assertThat(toreador.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(0);

                toreador.detachView(mask);
                harbinger.attachView(mask);
                assertThat(harbinger.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);
        }

        private Game createGameWithCards(Card... extraCards) {
                Map<String, Card> cardMap = new HashMap<>();
                cardMap.put(ADRIANNE_ID, environment.cards().byId(ADRIANNE_ID));
                for (Card card : extraCards) {
                        cardMap.put(card.id(), card);
                }

                Environment customEnv = Environment.builder()
                                .cards(new CardsRepository(cardMap))
                                .views(Views.instance())
                                .build();

                UUID gId = UUID.randomUUID();
                return new Game.Builder()
                                .environment(customEnv)
                                .id(gId)
                                .entity(EntityUtils.createTestGame(gId))
                                .entity(playerEntity)
                                .build();
        }

        private MinionView createMinionInGame(Game g, String cardId, Consumer<Entity.Builder> customizer) {
                Entity.Builder builder = Entity.builder()
                                .id(UUID.randomUUID())
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, cardId);
                if (customizer != null) {
                        customizer.accept(builder);
                }
                Entity minionEntity = builder.build();
                g.registerEntity(minionEntity);
                return g.getView(minionEntity.id(), MinionView.class);
        }

        private CardView createAttachedCardInGame(Game g, MinionView host, String cardId) {
                Entity cardEntity = Entity.builder()
                                .id(UUID.randomUUID())
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                g.registerEntity(cardEntity);
                CardView cardView = g.getView(cardEntity.id(), CardView.class);
                host.attachView(cardView);
                return cardView;
        }

        @Test
        void shouldContestWhenSecondPlayerPlaysSameUniqueCard() {
                Card sportBike = CardBuilder.create("101856")
                                .name("Sport Bike")
                                .type("Equipment")
                                .unique()
                                .attributeEffect(Attributes.INTERCEPT, 1)
                                .build();

                Game customGame = createGameWithCards(sportBike);

                Entity p2 = EntityUtils.player("Bob", customGame.id());
                customGame.registerEntity(p2);

                MinionView minion1 = createMinionInGame(customGame, ADRIANNE_ID, null);
                MinionView minion2 = createMinionInGame(customGame, ADRIANNE_ID,
                                b -> b.attribute(Attributes.CONTROLLER, p2.id()));

                // Player 1 equips Sport Bike (READY region)
                CardView bike1 = createAttachedCardInGame(customGame, minion1, "101856");
                assertThat(customGame.checkContest(bike1)).isFalse();
                assertThat(bike1.isInPlay()).isTrue();
                assertThat(bike1.isContested()).isFalse();
                assertThat(minion1.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

                // Player 2 equips second copy of Sport Bike
                CardView bike2 = createAttachedCardInGame(customGame, minion2, "101856");
                assertThat(customGame.checkContest(bike2)).isTrue();

                // Both bikes are now CONTESTED and out-of-play
                assertThat(bike1.isContested()).isTrue();
                assertThat(bike1.region()).isEqualTo(Region.CONTESTED);
                assertThat(bike1.isInPlay()).isFalse();

                assertThat(bike2.isContested()).isTrue();
                assertThat(bike2.region()).isEqualTo(Region.CONTESTED);
                assertThat(bike2.isInPlay()).isFalse();

                // Contested cards provide no benefits
                assertThat(minion1.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(0);
                assertThat(minion2.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(0);
                assertThat(bike1.providedAttributeEffects(minion1)).isEmpty();
                assertThat(bike2.providedAttributeEffects(minion2)).isEmpty();

                // Third copy also enters contested
                MinionView minion3 = createMinionInGame(customGame, ADRIANNE_ID, null);
                CardView bike3 = createAttachedCardInGame(customGame, minion3, "101856");
                assertThat(customGame.checkContest(bike3)).isTrue();
                assertThat(bike3.isContested()).isTrue();
                assertThat(bike3.region()).isEqualTo(Region.CONTESTED);
                assertThat(minion3.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(0);
        }

        @Test
        void shouldNotContestNonUniqueCards() {
                Card cameraPhone = CardBuilder.create("100999")
                                .name(".44 Magnum")
                                .type("Equipment")
                                .nonUnique()
                                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                                .build();

                Game customGame = createGameWithCards(cameraPhone);

                Entity p2 = EntityUtils.player("Bob", customGame.id());
                customGame.registerEntity(p2);

                MinionView minion1 = createMinionInGame(customGame, ADRIANNE_ID, null);
                MinionView minion2 = createMinionInGame(customGame, ADRIANNE_ID,
                                b -> b.attribute(Attributes.CONTROLLER, p2.id()));

                CardView gun1 = createAttachedCardInGame(customGame, minion1, "100999");
                assertThat(customGame.checkContest(gun1)).isFalse();

                CardView gun2 = createAttachedCardInGame(customGame, minion2, "100999");
                assertThat(customGame.checkContest(gun2)).isFalse();

                assertThat(gun1.isContested()).isFalse();
                assertThat(gun2.isContested()).isFalse();
                assertThat(minion1.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(3);
                assertThat(minion2.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(3);
        }

        @Test
        void shouldContestUniqueVampiresEnteringReadyRegion() {
                // Adrianne is unique crypt card by default
                Entity p2 = EntityUtils.player("Bob", game.id());
                game.registerEntity(p2);

                MinionView adrianne1 = createMinion(b -> b.attribute(Attributes.REGION, Region.READY));
                assertThat(game.checkContest(adrianne1)).isFalse();
                assertThat(adrianne1.isContested()).isFalse();
                assertThat(adrianne1.isInPlay()).isTrue();

                MinionView adrianne2 = createMinion(b -> {
                        b.attribute(Attributes.CONTROLLER, p2.id());
                        b.attribute(Attributes.REGION, Region.READY);
                });
                assertThat(game.checkContest(adrianne2)).isTrue();

                assertThat(adrianne1.isContested()).isTrue();
                assertThat(adrianne1.region()).isEqualTo(Region.CONTESTED);
                assertThat(adrianne2.isContested()).isTrue();
                assertThat(adrianne2.region()).isEqualTo(Region.CONTESTED);
        }

        @Test
        void shouldFilterCardEffectsByEffectLevelAndPreserveThroughJsonSerialization() {
                // Heart of the City (100904): +1 bleed at inferior, +2 bleed at superior
                MinionView minion = createMinion(b -> b.attribute(Attributes.REGION, Region.READY));

                Entity heartEntity = Entity.builder()
                                .id(UUID.randomUUID())
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100904")
                                .attribute(Attributes.REGION, Region.IN_PLAY)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                game.registerEntity(heartEntity);
                CardView heartCard = game.getView(heartEntity.id(), CardView.class);
                minion.attachView(heartCard);

                // No effectLevel set -> neither inferior nor superior bleed effect applies
                assertThat(heartCard.effectLevel()).isEmpty();
                assertThat(heartCard.providedAttributeEffects(minion)).isEmpty();
                assertThat(minion.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

                // Marked as inferior -> +1 bleed applies
                heartCard.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                assertThat(heartCard.effectLevel()).contains(Attributes.EFFECT_LEVEL_INFERIOR);
                assertThat(heartCard.providedAttributeEffects(minion)).hasSize(1);
                Value<Integer> infBleed = minion.integerValue(Attributes.BLEED_AMOUNT, 1);
                assertThat(infBleed.value()).isEqualTo(3);
                assertThat(infBleed.description()).containsExactly("Base from card Adrianne (G1)",
                                "+1 bleedAmount from Heart of the City");

                // Serialize to JSON, reconstruct Game, and reconcile -> inferior marker and +1
                // bleed persist
                String jsonInferior = game.toJson();
                assertThat(jsonInferior).contains("\"effectLevel\":\"inferior\"");

                Game restoredInfGame = new Game.Builder()
                                .environment(environment)
                                .fromJson(jsonInferior)
                                .build();
                restoredInfGame.reconcile();
                MinionView restoredInfMinion = restoredInfGame.getView(minion.id(), MinionView.class);
                CardView restoredInfHeart = restoredInfGame.getView(heartCard.id(), CardView.class);
                assertThat(restoredInfHeart.effectLevel()).contains(Attributes.EFFECT_LEVEL_INFERIOR);
                assertThat(restoredInfMinion.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);

                // Marked as superior -> +2 bleed applies instead
                heartCard.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
                assertThat(heartCard.effectLevel()).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
                assertThat(heartCard.providedAttributeEffects(minion)).hasSize(1);
                Value<Integer> supBleed = minion.integerValue(Attributes.BLEED_AMOUNT, 1);
                assertThat(supBleed.value()).isEqualTo(4);
                assertThat(supBleed.description()).containsExactly("Base from card Adrianne (G1)",
                                "+2 bleedAmount from Heart of the City");

                // Serialize and restore superior state as well
                String jsonSuperior = game.toJson();
                assertThat(jsonSuperior).contains("\"effectLevel\":\"superior\"");

                Game restoredSupGame = new Game.Builder()
                                .environment(environment)
                                .fromJson(jsonSuperior)
                                .build();
                restoredSupGame.reconcile();
                MinionView restoredSupMinion = restoredSupGame.getView(minion.id(), MinionView.class);
                CardView restoredSupHeart = restoredSupGame.getView(heartCard.id(), CardView.class);
                assertThat(restoredSupHeart.effectLevel()).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
                assertThat(restoredSupMinion.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(4);
        }

        @Test
        void shouldSetEffectLevelDuringActionEvaluationAndSupportMixedConditionalEffects() {
                Card dualCard = CardBuilder.create("900904")
                                .name("Dual Mode Permanent")
                                .type("Action")
                                .attributeEffect(Attributes.INTERCEPT, 1)
                                .attributeEffect(Attributes.BLEED_AMOUNT, 1, Attributes.EFFECT_LEVEL_INFERIOR)
                                .attributeEffect(Attributes.BLEED_AMOUNT, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                                .attributeEffect(Attributes.SECT, Sect.ANARCH,
                                                host -> "Toreador".equals(host.get(Attributes.CLAN)),
                                                Attributes.EFFECT_LEVEL_SUPERIOR)
                                .build();

                GameActionDefinition playInferior = GameActionDefinitionBuilder.create("play_dual_inf")
                                .event()
                                .evaluate((g, actionView) -> {
                                        CardView subjectCard = actionView.subject().orElseThrow().as(CardView.class);
                                        View host = g.getView(actionView.mandatoryId(Attributes.ACTING_MINION));
                                        subjectCard.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                                        subjectCard.moveTo(Region.IN_PLAY);
                                        host.attachView(subjectCard);
                                })
                                .build();

                GameActionDefinition playSuperior = GameActionDefinitionBuilder.create("play_dual_sup")
                                .event()
                                .evaluate((g, actionView) -> {
                                        CardView subjectCard = actionView.subject().orElseThrow().as(CardView.class);
                                        View host = g.getView(actionView.mandatoryId(Attributes.ACTING_MINION));
                                        subjectCard.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
                                        subjectCard.moveTo(Region.IN_PLAY);
                                        host.attachView(subjectCard);
                                })
                                .build();

                Environment customEnv = Environment.builder()
                                .cards(new CardsRepository(Map.of(
                                                ADRIANNE_ID, environment.cards().byId(ADRIANNE_ID),
                                                "900904", dualCard)))
                                .views(Views.instance())
                                .gameActionDefinitions(new GameActionDefinitionsRepository(
                                                List.of(playInferior, playSuperior)))
                                .build();

                UUID gId = UUID.randomUUID();
                Game customGame = new Game.Builder()
                                .environment(customEnv)
                                .id(gId)
                                .entity(EntityUtils.createTestGame(gId))
                                .entity(playerEntity)
                                .build();
                customGame.reconcile();
                GameView gameView = customGame.view();
                gameView.randomOrder();

                Entity minionEntity = Entity.builder()
                                .id(UUID.randomUUID())
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, ADRIANNE_ID)
                                .attribute(Attributes.REGION, Region.READY)
                                .build();
                Entity card1Entity = Entity.builder()
                                .id(UUID.randomUUID())
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "900904")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                customGame.registerEntity(minionEntity);
                customGame.registerEntity(card1Entity);
                MinionView minion = customGame.getView(minionEntity.id(), MinionView.class);
                CardView cardView = customGame.getView(card1Entity.id(), CardView.class);

                // Execute inferior mode evaluation
                GameActionView infAction = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gId)
                                .playerId(playerEntity.id())
                                .actionId("play_dual_inf")
                                .subjectId(cardView.id())
                                .build());
                infAction.set(Attributes.ACTING_MINION, minion.id());
                gameView.passCancelPriority();
                customGame.handleEvent();

                assertThat(cardView.effectLevel()).contains(Attributes.EFFECT_LEVEL_INFERIOR);
                assertThat(minion.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
                assertThat(minion.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);
                assertThat(minion.enumValue(Attributes.SECT, Sect.class).value()).isEqualTo(Sect.CAMARILLA);

                // Execute superior mode evaluation -> +1 intercept, +2 bleed, and SECT ->
                // ANARCH for Toreador
                GameActionView supAction = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gId)
                                .playerId(playerEntity.id())
                                .actionId("play_dual_sup")
                                .subjectId(cardView.id())
                                .build());
                supAction.set(Attributes.ACTING_MINION, minion.id());
                gameView.passCancelPriority();
                customGame.handleEvent();

                assertThat(cardView.effectLevel()).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
                assertThat(minion.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
                assertThat(minion.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(4);
                assertThat(minion.enumValue(Attributes.SECT, Sect.class).value()).isEqualTo(Sect.ANARCH);
        }

}
