package net.vekn.vtes.cards;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinitionsRepository;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CardImplTest {

    @Test
    void shouldGatherAndFormatDisciplinesFromString() throws Exception {
        Card card = CardBuilder.create("1001")
                .name("Test Vampire")
                .disciplines("dom PRE for")
                .build();

        String formatted = invokeStringMethod(card, "disciplineString");
        assertThat(formatted.split(" ")).containsExactlyInAnyOrder("dom", "PRE", "for");

        Map<String, DisciplineLevel> map = invokeDisciplinesMethod(card, "gatherDisciplines");
        assertThat(map).containsOnly(
                Map.entry(Disciplines.DOMINATE, DisciplineLevel.INFERIOR),
                Map.entry(Disciplines.PRESENCE, DisciplineLevel.SUPERIOR),
                Map.entry(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR)
        );
    }

    @Test
    void shouldGatherAndFormatDisciplinesFromIndividualCalls() throws Exception {
        Card card = CardBuilder.create("1002")
                .name("Theo Bell")
                .discipline(Disciplines.CELERITY, DisciplineLevel.SUPERIOR)
                .discipline(Disciplines.DOMINATE, DisciplineLevel.INFERIOR)
                .discipline(Disciplines.POTENCE, DisciplineLevel.SUPERIOR)
                .build();

        String formatted = invokeStringMethod(card, "disciplineString");
        assertThat(formatted.split(" ")).containsExactlyInAnyOrder("CEL", "dom", "POT");
    }

    @Test
    void shouldOmitNoneLevelDisciplinesFromString() throws Exception {
        Card card = CardBuilder.create("1003")
                .name("Vampire With None")
                .discipline(Disciplines.CELERITY, DisciplineLevel.NONE)
                .discipline(Disciplines.POTENCE, DisciplineLevel.INFERIOR)
                .build();

        String formatted = invokeStringMethod(card, "disciplineString");
        assertThat(formatted).isEqualTo("pot");
    }

    @Test
    void shouldReturnEmptyStringWhenNoDisciplinesPresent() throws Exception {
        Card card = CardBuilder.create("1004")
                .name("Mortal")
                .build();

        String formatted = invokeStringMethod(card, "disciplineString");
        assertThat(formatted).isEmpty();

        Map<String, DisciplineLevel> map = invokeDisciplinesMethod(card, "gatherDisciplines");
        assertThat(map).isEmpty();
    }

    @Test
    void shouldSupportVirtuesAndBloodSorcery() throws Exception {
        Card card = CardBuilder.create("1005")
                .name("Special Card")
                .disciplines("fli STR viz DEF")
                .build();

        String formatted = invokeStringMethod(card, "disciplineString");
        assertThat(formatted.split(" ")).containsExactlyInAnyOrder("fli", "STR", "viz", "DEF");
    }

    @Test
    void shouldStoreAttributeEffects() {
        AttributeEffect custom = current -> current.alter("custom", "desc");
        Card card = CardBuilder.create("1006")
                .name(".44 Magnum")
                .attributeEffect(custom)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .attributeEffect(Attributes.SECT, Sect.ANARCH)
                .build();

        assertThat(card.attributeEffects()).hasSize(3);
        assertThat(card.attributeEffects().get(0)).isSameAs(custom);

        // Numeric effect auto-description
        AttributeEffect numEffect = card.attributeEffects().get(1);
        assertThat(numEffect.attribute()).isEqualTo(Attributes.BLEED_AMOUNT);
        assertThat(numEffect.alter(null).description()).containsExactly("+1 bleedAmount from .44 Magnum");

        // Enum effect auto-description
        AttributeEffect enumEffect = card.attributeEffects().get(2);
        assertThat(enumEffect.attribute()).isEqualTo(Attributes.SECT);
        assertThat(enumEffect.alter(null).description()).containsExactly("sect set to ANARCH by .44 Magnum");
    }

    @Test
    void shouldDetermineUniquenessDefaultsAndOverrides() {
        // Crypt card is unique by default
        Card vampire = CardBuilder.create("200001")
                .name("Aabbt Kindred")
                .type("Vampire")
                .build();
        assertThat(vampire.isCrypt()).isTrue();
        assertThat(vampire.isUnique()).isTrue();

        // Crypt card explicitly non-unique
        Card nonUniqueVampire = CardBuilder.create("200001")
                .name("Aabbt Kindred")
                .type("Vampire")
                .nonUnique()
                .build();
        assertThat(nonUniqueVampire.isCrypt()).isTrue();
        assertThat(nonUniqueVampire.isUnique()).isFalse();

        // Library card is non-unique by default
        Card weapon = CardBuilder.create("100001")
                .name(".44 Magnum")
                .type("Equipment")
                .build();
        assertThat(weapon.isCrypt()).isFalse();
        assertThat(weapon.isUnique()).isFalse();

        // Library card explicitly unique
        Card uniqueWeapon = CardBuilder.create("100243")
                .name("Bowl of Convergence")
                .type("Equipment")
                .unique()
                .build();
        assertThat(uniqueWeapon.isCrypt()).isFalse();
        assertThat(uniqueWeapon.isUnique()).isTrue();
    }

    @Test
    void shouldAssignIntrinsicAndProvidedGameActionsByCardType() {
        Card vampire = CardBuilder.create("200016")
                .name("Adrianne (G1)")
                .type("Vampire")
                .group(1)
                .build();

        assertThat(vampire.isCrypt()).isTrue();
        assertThat(vampire.isVampire()).isTrue();
        assertThat(vampire.isImbued()).isFalse();
        assertThat(vampire.gameActionIds()).containsExactlyInAnyOrder(
                StandardGameActions.INFLUENCE_TO,
                StandardGameActions.INFLUENCE_FROM,
                StandardGameActions.INFLUENCE_OUT,
                StandardGameActions.BLEED,
                StandardGameActions.HUNT,
                StandardGameActions.GO_ANARCH,
                StandardGameActions.RESCUE,
                StandardGameActions.RESCUE_SELF,
                StandardGameActions.DIABLERIE,
                StandardGameActions.CAST_VOTES,
                StandardGameActions.CAST_BALLOT,
                StandardGameActions.PAY_TITLE_CONTEST,
                StandardGameActions.YIELD_TITLE_CONTEST);
        assertThat(vampire.providedGameActionIds()).isEmpty();

        Card imbued = CardBuilder.create("200102")
                .name("Anna (G4)")
                .type("Imbued")
                .group(4)
                .build();

        assertThat(imbued.isCrypt()).isTrue();
        assertThat(imbued.isVampire()).isFalse();
        assertThat(imbued.isImbued()).isTrue();
        assertThat(imbued.gameActionIds()).containsExactlyInAnyOrder(
                StandardGameActions.INFLUENCE_TO,
                StandardGameActions.INFLUENCE_FROM,
                StandardGameActions.INFLUENCE_OUT,
                StandardGameActions.BLEED);
        assertThat(imbued.providedGameActionIds()).isEmpty();

        Card equipment = CardBuilder.create("100001")
                .name(".44 Magnum")
                .type("Equipment")
                .gameAction("equip_from_hand")
                .providedGameAction("shoot_magnum")
                .build();

        assertThat(equipment.isCrypt()).isFalse();
        assertThat(equipment.isVampire()).isFalse();
        assertThat(equipment.gameActionIds()).containsExactly("equip_from_hand");
        assertThat(equipment.providedGameActionIds()).containsExactly("shoot_magnum");

        Card withInlineDefs = CardBuilder.create("900099")
                .name("Inline Card")
                .type("Equipment")
                .gameAction(GameActionDefinitionBuilder.create().action())
                .providedGameAction(GameActionDefinitionBuilder.create().use())
                .build();

        assertThat(withInlineDefs.definedGameActions()).hasSize(2);
        assertThat(withInlineDefs.gameActionIds()).containsExactly("900099");
        assertThat(withInlineDefs.providedGameActionIds()).containsExactly("900099_2");
        assertThat(withInlineDefs.definedGameActions())
                .extracting(GameActionDefinition::name)
                .containsExactly("Inline Card", "Inline Card");
        assertThat(withInlineDefs.definedActionDefinitions())
                .extracting(ActionDefinition::id)
                .containsExactly("900099");

        Card composedCard = CardBuilder.create("900100")
                .name("Composed Action Card")
                .type("Action / Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder().bleed(1).directed(true)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed")))
                .build();

        assertThat(composedCard.definedActionDefinitions())
                .singleElement()
                .satisfies(ad -> {
                    assertThat(ad.id()).isEqualTo("900100");
                    assertThat(ad.actionKind()).isEqualTo(ActionKind.BLEED);
                    assertThat(ad.baseBleed()).isEqualTo(1);
                });
        assertThat(composedCard.definedActionEffectDefinitions())
                .singleElement()
                .satisfies(ed -> {
                    assertThat(ed.id()).isEqualTo("900100_2");
                    assertThat(ed.isLimitedBleed()).isTrue();
                    assertThat(ed.attributeEffects()).hasSize(1);
                });
    }

    @Test
    void shouldEvaluatePassiveCrossTableBlockPredicatesAndDefaults() {
        Card plainCard = CardBuilder.create("900200")
                .name("Plain Vampire")
                .type("Vampire")
                .build();
        assertThat(plainCard.crossTableBlockPredicates()).isEmpty();
        assertThat(plainCard.allowsCrossTableBlock(null, null, null)).isFalse();

        assertThatThrownBy(() -> CardBuilder.create("900201").allowsCrossTableBlock(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("CrossTableBlockPredicate is null");

        Card crossBlocker = CardBuilder.create("900202")
                .name("Cross Blocker")
                .type("Vampire")
                .allowsCrossTableBlock((game, action, candidate) -> {
                    View actor = action.actingMinion();
                    return actor.optionalCard().map(Card::isVampire).orElse(false)
                            && !actor.controllerId().equals(candidate.controllerId());
                })
                .build();
        Card allyCard = CardBuilder.create("900203")
                .name("Test Ally")
                .type("Ally")
                .build();
        assertThat(crossBlocker.crossTableBlockPredicates()).hasSize(1);

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);
        Entity bobE = EntityUtils.player("Bob", gameId);
        Entity vampireActorE = EntityUtils.card("900200", Region.READY, aliceE.id());
        Entity allyActorE = EntityUtils.card("900203", Region.READY, aliceE.id());
        Entity bobBlockerE = EntityUtils.card("900202", Region.READY, bobE.id());
        Entity aliceCrossBlockerE = EntityUtils.card("900202", Region.READY, aliceE.id());

        Environment env = Environment.builder()
                .cards(new CardsRepository(Map.of(
                        plainCard.id(), plainCard,
                        crossBlocker.id(), crossBlocker,
                        allyCard.id(), allyCard)))
                .views(Views.instance())
                .actionDefinitions(new ActionDefinitionsRepository(java.util.List.of(
                        ActionDefinition.builder(StandardGameActions.BLEED).bleed().build())))
                .build();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceE)
                .entity(bobE)
                .entity(vampireActorE)
                .entity(allyActorE)
                .entity(bobBlockerE)
                .entity(aliceCrossBlockerE)
                .build();

        ActionView vampireBleed = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(vampireActorE.id())
                .actingPlayerId(aliceE.id())
                .actionKind(ActionKind.BLEED)
                .build();
        ActionView allyBleed = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(allyActorE.id())
                .actingPlayerId(aliceE.id())
                .actionKind(ActionKind.BLEED)
                .build();

        View bobBlocker = game.getView(bobBlockerE.id());
        View aliceCrossBlocker = game.getView(aliceCrossBlockerE.id());

        assertThat(crossBlocker.allowsCrossTableBlock(game, vampireBleed, bobBlocker)).isTrue();
        assertThat(crossBlocker.allowsCrossTableBlock(game, allyBleed, bobBlocker)).isFalse();
        assertThat(crossBlocker.allowsCrossTableBlock(game, vampireBleed, aliceCrossBlocker)).isFalse();
    }

    @SuppressWarnings("unchecked")
    private Map<String, DisciplineLevel> invokeDisciplinesMethod(Card card, String methodName) throws Exception {
        Method method = CardImpl.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        return (Map<String, DisciplineLevel>) method.invoke(card);
    }

    private String invokeStringMethod(Card card, String methodName) throws Exception {
        Method method = CardImpl.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        return (String) method.invoke(card);
    }
}
