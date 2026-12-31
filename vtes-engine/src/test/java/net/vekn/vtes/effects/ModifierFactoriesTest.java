package net.vekn.vtes.effects;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ModifierFactoriesTest {

    @Test
    void shouldCreateWorkingModifierAttributeGrantAndArgumentFactories() {
        Card loc = CardBuilder.create("loc-1")
                .name("Test Location")
                .type("Master")
                .location()
                .attributeEffect(AttributeEffect.globalNumericDelta(
                        Attributes.BLEED_AMOUNT, 2, "+2 from Test Location",
                        (provider, host) -> host.isInReadyRegion()))
                .costModifier(CostModifier.activePermanent((src, ctx) -> CostModifier.CostDelta.blood(-1)))
                .actionModifier(ActionModifier.stealth((g, a, s, m) -> 1))
                .actionModifier(ActionModifier.blockerIntercept((g, a, s, act, blk) -> 2))
                .actionModifier(ActionModifier.bleed((g, a, s, m, tgt) -> 1))
                .actionModifier(ActionModifier.forbidBlock((g, a, s, act, blk) -> true))
                .combatModifier(CombatModifier.strength((g, c, s, m, o) -> 3))
                .combatModifier(CombatModifier.weaponDamage((g, c, s, m, wv, w) -> 1))
                .combatModifier(CombatModifier.forbidStrike((g, c, s, m, cand) -> Optional.of("blocked")))
                .referendumModifier(ReferendumModifier.voteBonus((g, r, s, m) -> 2))
                .referendumModifier(ReferendumModifier.forbidVoting((g, r, s, m) -> true))
                .build();
        Card vampCard = CardBuilder.create("vamp-1")
                .name("Test Vamp")
                .type("Vampire")
                .capacity(5)
                .attributeEffect(AttributeEffect.booleanTrue("testFlag", "flag set"))
                .attributeEffect(AttributeEffect.numericDelta(Attributes.STRENGTH, 1, "+1 str", null))
                .build();

        var cards = new CardsRepository(Map.of(loc.id(), loc, vampCard.id(), vampCard));
        Environment env = Environment.builder().cards(cards).views(Views.instance()).build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity alice = EntityUtils.player("Alice", gameId);
        Entity locEntity = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.CARD_ID, loc.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.INDEX, 0)
                .build();
        Entity vampEntity = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.CARD_ID, vampCard.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.INDEX, 1)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(alice)
                .entity(locEntity)
                .entity(vampEntity)
                .build();
        game.reconcile();

        View locView = game.getView(locEntity.id());
        View vampView = game.getView(vampEntity.id());

        // AttributeEffect factories
        assertThat(vampView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);
        assertThat(vampView.integerValue(Attributes.BLEED_AMOUNT, 1).descriptions()).contains("+2 from Test Location");
        assertThat(vampView.booleanValue("testFlag", false).value()).isTrue();
        assertThat(vampView.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);

        // CostModifier factory
        CostModifier costMod = loc.costModifiers().getFirst();
        assertThat(costMod.delta(null)).isEqualTo(CostModifier.CostDelta.ZERO);
        assertThat(costMod.delta(locView, null)).isEqualTo(CostModifier.CostDelta.blood(-1));
        locView.set(Attributes.CONTESTED, true);
        assertThat(costMod.delta(locView, null)).isEqualTo(CostModifier.CostDelta.ZERO);
        locView.set(Attributes.CONTESTED, false);

        // ActionModifier, CombatModifier, ReferendumModifier factories
        assertThat(loc.actionModifiers().get(0).stealthDelta(game, null, locView, vampView)).isEqualTo(1);
        assertThat(loc.actionModifiers().get(1).blockerInterceptDelta(game, null, locView, vampView, vampView)).isEqualTo(2);
        assertThat(loc.actionModifiers().get(2).bleedDelta(game, null, locView, vampView, null)).isEqualTo(1);
        assertThat(loc.actionModifiers().get(3).isBlockingForbidden(game, null, locView, vampView, vampView)).isTrue();

        assertThat(loc.combatModifiers().get(0).strengthDelta(game, null, locView, vampView, null)).isEqualTo(3);
        assertThat(loc.combatModifiers().get(1).weaponStrikeDamageDelta(game, null, locView, vampView, null, null)).isEqualTo(1);
        assertThat(loc.combatModifiers().get(2).strikeDeclarationProhibitionReason(game, null, locView, vampView, null))
                .contains("blocked");

        assertThat(loc.referendumModifiers().get(0).minionVoteBonus(game, null, locView, vampView)).isEqualTo(2);
        assertThat(loc.referendumModifiers().get(1).isMinionForbiddenFromVoting(game, null, locView, vampView)).isTrue();

        // ManeuverGrant, PressGrant & CombatEffectDefinition shorthand factories
        ManeuverGrant mSingle = ManeuverGrant.singleUse("m1");
        assertThat(mSingle.direction()).isEqualTo(CombatRangeDirection.EITHER);
        assertThat(mSingle.usage()).isEqualTo(CombatGrantUsage.SINGLE_USE);
        ManeuverGrant mOnce = ManeuverGrant.oncePerCombat("m2");
        assertThat(mOnce.usage()).isEqualTo(CombatGrantUsage.ONCE_PER_COMBAT);

        PressGrant pSingle = PressGrant.singleUse("p1");
        assertThat(pSingle.direction()).isEqualTo(PressDirection.EITHER);
        assertThat(pSingle.usage()).isEqualTo(CombatGrantUsage.SINGLE_USE);
        PressGrant pOnce = PressGrant.oncePerCombat("p2");
        assertThat(pOnce.usage()).isEqualTo(CombatGrantUsage.ONCE_PER_COMBAT);

        CombatEffectDefinition effectDef = CombatEffectDefinition.builder("eff-1")
                .maneuver("m-short", CombatRangeDirection.CLOSE, CombatGrantUsage.SINGLE_USE)
                .press("p-short", PressDirection.CONTINUE, CombatGrantUsage.ONCE_PER_COMBAT)
                .build();
        assertThat(effectDef.maneuverGrants()).hasSize(1);
        assertThat(effectDef.maneuverGrants().getFirst().direction()).isEqualTo(CombatRangeDirection.CLOSE);
        assertThat(effectDef.pressGrants()).hasSize(1);
        assertThat(effectDef.pressGrants().getFirst().direction()).isEqualTo(PressDirection.CONTINUE);

        // EntityChoiceArgument factories
        EntityChoiceArgument readyMinionArg = EntityChoiceArgument.readyMinion(Attributes.TARGET_MINION, null).build();
        EntityChoiceArgument inPlayCardArg = EntityChoiceArgument.inPlayCard(Attributes.TARGET_CARD, (g, v) -> v.hasCardId(loc.id())).build();
        EntityChoiceArgument playerArg = EntityChoiceArgument.activePlayer(Attributes.TARGET_PLAYER, null).build();
        assertThat(readyMinionArg.name()).isEqualTo(Attributes.TARGET_MINION);
        assertThat(inPlayCardArg.name()).isEqualTo(Attributes.TARGET_CARD);
        assertThat(playerArg.name()).isEqualTo(Attributes.TARGET_PLAYER);

        // TriggerDefinitionBuilder & GameActionDefinitionBuilder fluent presets
        var triggerDef = net.vekn.vtes.triggers.TriggerDefinitionBuilder
                .clearAttributesAtPhaseEnd("test-clear", Phase.MINION,
                        net.vekn.vtes.triggers.TriggerSubjectScope.CONTROLLER, "tempFlag")
                .onlyWhenSourceActive()
                .build();
        var trigger = net.vekn.vtes.triggers.Trigger.create(
                locView.id(), alice.id(), alice.id(), triggerDef);
        assertThat(triggerDef.condition().test(game, trigger)).isTrue();
        locView.set(Attributes.CONTESTED, true);
        assertThat(triggerDef.condition().test(game, trigger)).isFalse();
        locView.set(Attributes.CONTESTED, false);

        locView.set("tempFlag", "yes");
        triggerDef.effect().execute(game, trigger,
                new net.vekn.vtes.triggers.TriggerContext(triggerDef.type(), Phase.MINION, alice.id(), Map.of()));
        assertThat(locView.optionalString("tempFlag")).isEmpty();

        var unlockAction = net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.create("test-unlock-once")
                .use()
                .inUnlockPhase()
                .usableOncePerTurnProvider()
                .evaluate((g, av) -> { })
                .build();
        assertThat(unlockAction.isUsable(game, locView, vampView)).isTrue();
        locView.markUsedThisTurn();
        assertThat(unlockAction.isUsable(game, locView, vampView)).isFalse();
    }
}
