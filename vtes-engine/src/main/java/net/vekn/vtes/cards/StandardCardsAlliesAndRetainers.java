package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Ally and Retainer library cards.
 */
final class StandardCardsAlliesAndRetainers {

        private StandardCardsAlliesAndRetainers() {
        }

        /**
         * Registers cards into the provided map.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                registerPart1(cards);
                registerPart2(cards);
                registerPart3(cards);
                registerPart4(cards);
                registerPart5(cards);
        }

        private static void registerPart1(Map<String, Card> cards) {
                add(cards, CardBuilder.create("102217")
                                .name("47th Street Royals")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .clan("Brujah")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Brujah")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102217:reduce_bleed")
                                                .name("47th Street Royals: Burn to Reduce Bleed by 3")
                                                .reaction(ActionEffectDefinition.reaction()
                                                                .delta(Attributes.BLEED_AMOUNT, -3,
                                                                                "-3 bleed from 47th Street Royals"))
                                                .assignable(isPlayer())
                                                .usable(allOf(isPlayer(), isBleedAction(), isDirectedAtController()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.controllerId().equals(subject.id()))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(ally -> {
                                                                        ally.moveTo(Region.ASH_HEAP);
                                                                        game.reconcile();
                                                                }))));

                add(cards, CardBuilder.create("100014")
                                .name("Abyssal Hunter")
                                .type("Ally")
                                .life(4)
                                .strength(3)
                                .bleed(0)
                                .clan("Lasombra")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Lasombra")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102286")
                                .name("Aggressive Corpse")
                                .type("Ally")
                                .subtype("Zombie")
                                .life(3)
                                .strength(2)
                                .bleed(0)
                                .clan("Hecata")
                                .bloodCost(2)
                                .cannotGainLife()
                                .untargetableByDirectedActionDisciplines("dom", "pre")
                                .combatEffect(CombatEffectDefinition.builder("102286:undodgeable")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .initialUses(-1)
                                                .undodgeableStrikes(true))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Hecata")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

                add(cards, CardBuilder.create("100033")
                                .name("Akhenaten, The Sun Pharaoh")
                                .type("Ally")
                                .life(3)
                                .strength(3)
                                .bleed(1)
                                .unique()
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100039")
                                .name("Alia, God's Messenger")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100042")
                                .name("Amam the Devourer")
                                .type("Ally")
                                .life(3)
                                .strength(2)
                                .bleed(0)
                                .unique()
                                .clan("Ministry")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

                add(cards, CardBuilder.create("100044")
                                .name("Ambrosius, The Ferryman")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .clan("Giovanni")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100051")
                                .name("Ananasi Vampirephile")
                                .type("Ally")
                                .life(4)
                                .strength(2)
                                .bleed(1)
                                .clan("Guruhi")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                .assignable(allOf(isVampire(), hasClan("Guruhi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyGainLifeAction(1, 1)));

                add(cards, CardBuilder.create("100080")
                                .name("Arcane Appraiser")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(1)
                                .unique()
                                .clan("Toreador")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Toreador")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100083")
                                .name("Arcanum Investigator")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100090")
                                .name("Arms Dealer")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(0)
                                .clan("Brujah")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Brujah")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100103")
                                .name("Asanbonsam Ghoul")
                                .type("Ally")
                                .life(3)
                                .strength(2)
                                .bleed(0)
                                .clan("Tzimisce")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100160")
                                .name("Bima")
                                .type("Ally")
                                .life(2)
                                .strength(2)
                                .bleed(1)
                                .clan("Ministry")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100170")
                                .name("Black Spiral Buddy")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(0)
                                .clan("Gangrel antitribu")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                .assignable(allOf(isVampire(), hasClan("Gangrel antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("102293")
                                .name("Bone Shambler")
                                .type("Ally")
                                .subtype("Zombie")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .clan("Hecata")
                                .disciplines("obl")
                                .bloodCost(1)
                                .cannotHaveEquipmentOrRetainers()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                .assignable(allOf(isVampire(), hasDiscipline("obl"), hasClan("Hecata")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                                                null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasSuperiorDiscipline("obl"),
                                                                hasClan("Hecata")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102293:lock_shambler")
                                                .name("Bone Shambler: Lock Another Bone Shambler for +1 Bleed")
                                                .use()
                                                .assignable(isAlly())
                                                .usable(allOf(isActingMinion(), isBleedAction(), hasImpulse()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.id().equals(subject.id())
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && game.views().anyMatch(v -> !v.id()
                                                                                .equals(provider.id())
                                                                                && v.isInPlay()
                                                                                && !v.isContested()
                                                                                && !v.optionalBoolean(Attributes.LOCKED,
                                                                                                false)
                                                                                && provider.controllerId().equals(
                                                                                                v.controllerId())
                                                                                && "102293".equals(v.optionalString(
                                                                                                Attributes.CARD_ID)
                                                                                                .orElse(null))))
                                                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                View provider = actionView.provider().orElse(null);
                                                                if (provider == null
                                                                                || targetId.equals(provider.id())) {
                                                                        return false;
                                                                }
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && !v.optionalBoolean(
                                                                                                                Attributes.LOCKED,
                                                                                                                false)
                                                                                                && provider.controllerId()
                                                                                                                .equals(v.controllerId())
                                                                                                && "102293".equals(v
                                                                                                                .optionalString(Attributes.CARD_ID)
                                                                                                                .orElse(null)))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> {
                                                        actionView.optionalId(Attributes.TARGET_MINION)
                                                                        .flatMap(id -> game.views()
                                                                                        .filter(v -> id.equals(v.id()))
                                                                                        .findFirst())
                                                                        .ifPresent(other -> {
                                                                                other.set(Attributes.LOCKED, true);
                                                                                game.view().currentAction().ifPresent(
                                                                                                action -> action.set(
                                                                                                                Attributes.BLEED_AMOUNT,
                                                                                                                action.optionalInteger(
                                                                                                                                Attributes.BLEED_AMOUNT,
                                                                                                                                0)
                                                                                                                                + 1));
                                                                        });
                                                }))
                                .providedGameAction(GameActionDefinitionBuilder.create("102293:burn_hecata_blood")
                                                .name("Bone Shambler [OBL]: Burn Hecata Blood for +1 Bleed")
                                                .use()
                                                .assignable(isAlly())
                                                .usable(allOf(isActingMinion(), isBleedAction(), hasImpulse()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.id().equals(subject.id())
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                                                provider.get(Attributes.EFFECT_LEVEL))
                                                                && game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isContested()
                                                                                && provider.controllerId().equals(
                                                                                                v.controllerId())
                                                                                && isVampire().test(game, v)
                                                                                && hasClan("Hecata").test(game, v)
                                                                                && v.optionalInteger(Attributes.BLOOD,
                                                                                                0) >= 1))
                                                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                View provider = actionView.provider().orElse(null);
                                                                if (provider == null) {
                                                                        return false;
                                                                }
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && provider.controllerId()
                                                                                                                .equals(v.controllerId())
                                                                                                && isVampire().test(
                                                                                                                actionView.game(),
                                                                                                                v)
                                                                                                && hasClan("Hecata")
                                                                                                                .test(actionView.game(),
                                                                                                                                v)
                                                                                                && v.optionalInteger(
                                                                                                                Attributes.BLOOD,
                                                                                                                0) >= 1)
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> {
                                                        actionView.optionalId(Attributes.TARGET_MINION)
                                                                        .flatMap(id -> game.views()
                                                                                        .filter(v -> id.equals(v.id()))
                                                                                        .findFirst())
                                                                        .ifPresent(hecata -> {
                                                                                StandardGameActions.payBlood(hecata, 1);
                                                                                game.view().currentAction().ifPresent(
                                                                                                action -> action.set(
                                                                                                                Attributes.BLEED_AMOUNT,
                                                                                                                action.optionalInteger(
                                                                                                                                Attributes.BLEED_AMOUNT,
                                                                                                                                0)
                                                                                                                                + 1));
                                                                        });
                                                })));

                add(cards, CardBuilder.create("100254")
                                .name("Brigitte Gebauer")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(2)
                                .unique()
                                .clan("Giovanni")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100276")
                                .name("Caiaphas Smith")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100286")
                                .name("Camarilla Vitae Slave")
                                .type("Retainer")
                                .clan("Lasombra")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Lasombra")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100298")
                                .name("Carlton Van Wyk")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100331")
                                .name("Charigger, The Axe")
                                .type("Retainer")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100335")
                                .name("Charnas the Imp")
                                .type("Retainer")
                                .clan("Tremere")
                                .bloodCost(1)
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .actionKind(ActionKind.EMPLOY)
                                                                .baseStealth(1)
                                                                .directed((game, action) -> action
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .map(target -> !target.controllerId()
                                                                                                .equals(action.actingPlayerId()))
                                                                                .orElse(false))
                                                                .resolveAction((game, action) -> {
                                                                        View retainer = action.optionalId(
                                                                                        Attributes.SOURCE_CARD)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .orElse(null);
                                                                        View target = action.optionalId(
                                                                                        Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .orElse(null);
                                                                        if (retainer != null && target != null) {
                                                                                retainer.set(Attributes.LIFE, 1);
                                                                                retainer.set(Attributes.CONTROLLER,
                                                                                                target.controllerId());
                                                                                retainer.moveTo(Region.IN_PLAY);
                                                                                target.attachView(retainer);
                                                                                game.checkContest(retainer);
                                                                        }
                                                                }))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.minionTargetValidator(isReady()))
                                                .assignable(allOf(isVampire(), hasClan("Tremere")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                (g, s) -> g != null && existsViewMatching(
                                                                                allOf(isMinion(), isReady()))
                                                                                .test(g, s)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("100335:unlock_damage")
                                                .name("Charnas the Imp: Deal 1 Damage to Employer")
                                                .use()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.UNLOCK), isActivePlayer()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.attachedToId().map(subject.id()::equals)
                                                                                .orElse(false))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        actionView.subject().ifPresent(employer -> {
                                                                                if (employer.optionalCard()
                                                                                                .map(Card::isAlly)
                                                                                                .orElse(false)) {
                                                                                        int life = employer
                                                                                                        .optionalInteger(
                                                                                                                        Attributes.LIFE,
                                                                                                                        0);
                                                                                        int nextLife = Math.max(0,
                                                                                                        life - 1);
                                                                                        employer.set(Attributes.LIFE,
                                                                                                        nextLife);
                                                                                        if (nextLife <= 0) {
                                                                                                game.queue().push(Events
                                                                                                                .changeMinionRegion(
                                                                                                                                employer.id(),
                                                                                                                                Region.ASH_HEAP,
                                                                                                                                RegionChangeCause.CARD_EFFECT));
                                                                                        }
                                                                                } else {
                                                                                        int blood = employer
                                                                                                        .optionalInteger(
                                                                                                                        Attributes.BLOOD,
                                                                                                                        0);
                                                                                        if (blood >= 1) {
                                                                                                StandardGameActions
                                                                                                                .payBlood(employer,
                                                                                                                                1);
                                                                                        } else {
                                                                                                game.queue().push(Events
                                                                                                                .changeMinionRegion(
                                                                                                                                employer.id(),
                                                                                                                                Region.TORPOR,
                                                                                                                                RegionChangeCause.CARD_EFFECT));
                                                                                        }
                                                                                }
                                                                        });
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100335:reattach")
                                                .name("Charnas the Imp: Choose New Employer")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.attachedToId().isEmpty()
                                                                && subject != null
                                                                && provider.controllerId().equals(subject.id())
                                                                && existsViewMatching(allOf(isMinion(), isReady()))
                                                                                .test(game, subject))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.minionTargetValidator(isReady()))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(provider -> {
                                                                        View target = game.getView(actionView
                                                                                        .mandatoryId(Attributes.TARGET_MINION));
                                                                        provider.set(Attributes.CONTROLLER,
                                                                                        target.controllerId());
                                                                        target.attachView(provider);
                                                                }))));

                add(cards, CardBuilder.create("100338")
                                .name("Childling Muse")
                                .type("Retainer")
                                .clan("Malkavian")
                                .poolCost(1)
                                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                                                host -> "Malkavian".equals(host.value(Attributes.CLAN).value()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 1, 1,
                                                                                                null)))
                                                .assignable(allOf(isVampire(), hasClan("Malkavian")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("102234")
                                .name("City Star Taxi")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(0)
                                .clan("Ravnos")
                                .poolCost(3)
                                .combatEffect(CombatEffectDefinition.builder("102234:combat")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                                                "102234:strike",
                                                                StrikeKind.SPECIAL,
                                                                1,
                                                                DamageType.NORMAL,
                                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                                false))
                                                .maneuverGrant(ManeuverGrant.builder("102234:maneuver")
                                                                .direction(CombatRangeDirection.EITHER)
                                                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Ravnos")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102234:stealth")
                                                .name("City Star Taxi: Lock for +1 Stealth")
                                                .modifier(ActionEffectDefinition.modifier()
                                                                .delta(Attributes.STEALTH, 1,
                                                                                "+1 stealth from City Star Taxi"))
                                                .assignable(allOf(isVampire(), hasClan("Ravnos")))
                                                .usable(isActingMinion())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(taxi -> taxi.set(Attributes.LOCKED,
                                                                                true)))));

                add(cards, CardBuilder.create("100427")
                                .name("Corpse Balloon")
                                .type("Retainer")
                                .disciplines("vic")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("vic")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100428")
                                .name("Corpse Minion")
                                .type("Retainer")
                                .clan("Tremere")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Tremere")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("100429")
                                .name("Corrupt Construction")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(0)
                                .disciplines("vic")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false,
                                                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                .assignable(allOf(isVampire(), hasDiscipline("vic")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false, 2,
                                                                null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100434")
                                .name("Courier")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(1)
                                .clan("Nosferatu antitribu")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100475")
                                .name("Cry Wolf")
                                .type("Ally")
                                .life(3)
                                .strength(2)
                                .bleed(0)
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

                add(cards, CardBuilder.create("100476")
                                .name("Crypt's Sons")
                                .type("Retainer")
                                .subtype("Mortal")
                                .life(3)
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .actionKind(ActionKind.EMPLOY)
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 1, 3,
                                                                                                null)))
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("100476:cancel_block")
                                                .name("Crypt's Sons: Burn 1 Life to Cancel Block")
                                                .use()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(
                                                                isActingMinion(),
                                                                inActionState(ActionState.ACTION_BLOCKED)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.optionalInteger(Attributes.LIFE, 0) >= 1
                                                                && subject.id().equals(provider
                                                                                .optionalId(Attributes.ATTACHED_TO)
                                                                                .orElse(null)))
                                                .evaluate((game, av) -> av.provider().ifPresent(retainer -> {
                                                        int remaining = retainer.optionalInteger(Attributes.LIFE, 0) - 1;
                                                        if (remaining > 0) {
                                                                retainer.set(Attributes.LIFE, remaining);
                                                        } else {
                                                                retainer.set(Attributes.LIFE, 0);
                                                                StandardGameActions.burnPermanentToAshHeap(game, retainer);
                                                        }
                                                        game.view().currentAction().ifPresent(action -> {
                                                                action.blockingMinion()
                                                                                .ifPresent(blocker -> blocker.set(
                                                                                                Attributes.LOCKED, true));
                                                                action.failCurrentBlock();
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                .orElse(null),
                                                                                "burned 1 life from Crypt's Sons to lock blocker and continue");
                                                        });
                                                }))));

                add(cards, CardBuilder.create("100484")
                                .name("D'habi Revenant")
                                .type("Retainer")
                                .clan("Baali")
                                .burnOption()
                                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                                                host -> "Baali".equals(host.value(Attributes.CLAN).value()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 2,
                                                                                                null)))
                                                .assignable(allOf(isVampire(), hasClan("Baali")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102235")
                                .name("Dark Web Procurer")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .clan("Banu Haqim")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100500")
                                .name("Dauntain Black Magician")
                                .type("Ally")
                                .life(4)
                                .strength(3)
                                .bleed(0)
                                .clan("Malkavian antitribu")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Malkavian antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100536")
                                .name("Deviki Prasanta")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100568")
                                .name("Dog Pack")
                                .type("Retainer")
                                .clan("Gangrel")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Gangrel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))));

                add(cards, CardBuilder.create("102220")
                                .name("Double Deuce")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .stealth(1)
                                .clan("Gangrel")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Gangrel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("100579")
                                .name("Draeven Softfoot")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .clan("Kiasyd")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Kiasyd")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102317")
                                .name("Dread Mastiff")
                                .type("Retainer")
                                .subtype("Animal")
                                .life(2)
                                .disciplines("ani")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .actionKind(ActionKind.EMPLOY)
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 2,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR)))
                                                .assignable(allOf(isVampire(), hasDiscipline("ani"), hasPath("Caine")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .actionKind(ActionKind.EMPLOY)
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 2,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasSuperiorDiscipline("ani"),
                                                                hasPath("Caine")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102317:press")
                                                .name("Dread Mastiff: 1 Optional Press")
                                                .combat(CombatEffectDefinition.builder("102317:press_eff")
                                                                .duration(CombatEffectDuration.ROUND)
                                                                .initialUses(1)
                                                                .usableSteps(CombatStep.PRESS)
                                                                .pressGrant(PressGrant.builder("press")
                                                                                .direction(PressDirection.EITHER)
                                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                                .build())
                                                                .onAttach((game, combat, effect) -> effect
                                                                                .optionalId(Attributes.SOURCE_CARD)
                                                                                .filter(game::hasView)
                                                                                .map(game::getView)
                                                                                .ifPresent(retainer -> retainer
                                                                                                .markUsedInCombat("102317:press"))))
                                                .assignable(isMinion())
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.optionalInteger(Attributes.LIFE, 0) > 0
                                                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                                                provider.optionalString(
                                                                                                Attributes.EFFECT_LEVEL)
                                                                                                .orElse(null))
                                                                && subject.id().equals(provider
                                                                                .optionalId(Attributes.ATTACHED_TO)
                                                                                .orElse(null))
                                                                && !provider.isUsedInCombat("102317:press"))));

                add(cards, CardBuilder.create("100593")
                                .name("Duma Rafiki")
                                .type("Retainer")
                                .clan("Akunanse")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Akunanse")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102237")
                                .name("ECTU Operative")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(0)
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100607")
                                .name("Eccentric Billionaire")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(2)
                                .clan("Toreador antitribu")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Toreador antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));
        }

        private static void registerPart2(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100626")
                                .name("Elephant Guardian")
                                .type("Retainer")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100634")
                                .name("Emerald Legionnaire")
                                .type("Ally")
                                .life(2)
                                .strength(2)
                                .bleed(1)
                                .unique()
                                .clan("Harbinger of Skulls")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasClan("Harbinger of Skulls")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100661")
                                .name("Escaped Mental Patient")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(0)
                                .clan("Malkavian antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Malkavian antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

                add(cards, CardBuilder.create("100692")
                                .name("Faithful Servant")
                                .type("Retainer")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100719")
                                .name("Felix \"Fix\" Hessian")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .clan("Giovanni")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102249")
                                .name("Feral Hound")
                                .type("Retainer")
                                .subtype("Animal")
                                .clan("Ravnos")
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        StandardGameActions.resolveEquipOrEmployAction(
                                                                                        game, action, 0, 0, 1,
                                                                                        Attributes.EFFECT_LEVEL_INFERIOR);
                                                                        if (action.sourceCard()
                                                                                        .map(View::isInPlay)
                                                                                        .orElse(false)) {
                                                                                action.actingMinion().ifPresent(m -> m.set(
                                                                                                Attributes.UNLOCK_NEXT_DISCARD_PHASE,
                                                                                                true));
                                                                        }
                                                                }))
                                                .assignable(allOf(isVampire(), hasDiscipline("ani"), hasClan("Ravnos")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        StandardGameActions.resolveEquipOrEmployAction(
                                                                                        game, action, 0, 0, 1,
                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                        if (action.sourceCard()
                                                                                        .map(View::isInPlay)
                                                                                        .orElse(false)) {
                                                                                action.actingMinion().ifPresent(m -> m.set(
                                                                                                Attributes.LOCKED,
                                                                                                false));
                                                                        }
                                                                }))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasSuperiorDiscipline("ani"),
                                                                hasClan("Ravnos")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .providedGameAction(GameActionDefinitionBuilder.create("102249:intercept")
                                                .name("Feral Hound: Lock for +1 Intercept")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        || subject == null
                                                                        || !subject.id().equals(provider.controllerId())) {
                                                                return false;
                                                        }
                                                        UUID bearerId = provider.attachedToId().orElse(null);
                                                        ActionView action = game.view().currentAction().orElse(null);
                                                        return bearerId != null && action != null
                                                                        && bearerId.equals(action.blockingMinionId()
                                                                                        .orElse(null));
                                                })
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        ActionView action = game.view().currentAction().orElse(null);
                                                        if (action != null && !provider.optionalBoolean(Attributes.LOCKED,
                                                                        false)) {
                                                                provider.set(Attributes.LOCKED, true);
                                                                action.set(Attributes.INTERCEPT, action.optionalInteger(
                                                                                Attributes.INTERCEPT, 0) + 1);
                                                        }
                                                }))));

                add(cards, CardBuilder.create("102322")
                                .name("Fiorella, Empty One")
                                .type("Ally")
                                .subtype("Wraith")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102322:stealth")
                                                .name("Fiorella, Empty One: Lock for +1 Stealth")
                                                .use()
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isActingMinion(),
                                                                inActionState(
                                                                                ActionState.DECLARED,
                                                                                ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                ActionState.MODIFY_ACTION,
                                                                                ActionState.SELECT_BLOCKERS,
                                                                                ActionState.BLOCK_ATTEMPT,
                                                                                ActionState.BLOCKS_DECLINED),
                                                                (game, subject) -> subject != null
                                                                                && subject.optionalCard()
                                                                                                .map(c -> c.isAlly()
                                                                                                                && StandardGameActions
                                                                                                                                .isWraithOrZombieCard(c))
                                                                                                .orElse(false)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && !provider.id().equals(subject.id())
                                                                && provider.controllerId().equals(subject.controllerId()))
                                                .evaluate((game, av) -> av.provider().ifPresent(fiorella -> {
                                                        fiorella.set(Attributes.LOCKED, true);
                                                        game.view().currentAction().ifPresent(action -> {
                                                                action.set(Attributes.STEALTH,
                                                                                action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                                                "+1 stealth from Fiorella");
                                                        });
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102322:intercept")
                                                .name("Fiorella, Empty One: Lock for +1 Intercept")
                                                .reaction(ActionEffectDefinition.reaction()
                                                                .delta(Attributes.INTERCEPT, 1,
                                                                                "+1 intercept from Fiorella, Empty One"))
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isReady(),
                                                                (game, subject) -> subject != null
                                                                                && subject.optionalCard()
                                                                                                .map(c -> c.isAlly()
                                                                                                                && StandardGameActions
                                                                                                                                .isWraithOrZombieCard(c))
                                                                                                .orElse(false)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && !provider.id().equals(subject.id())
                                                                && provider.controllerId().equals(subject.controllerId()))
                                                .evaluate((game, av) -> av.provider()
                                                                .ifPresent(fiorella -> fiorella.set(Attributes.LOCKED, true)))));

                add(cards, CardBuilder.create("100776")
                                .name("Fortune Teller")
                                .type("Retainer")
                                .clan("Ravnos")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ravnos")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102324")
                                .name("Freakish Conglomeration")
                                .type("Ally")
                                .subtype("Zombie")
                                .life(3)
                                .strength(3)
                                .bleed(1)
                                .disciplines("obl tha")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyDiscipline("obl", "tha"),
                                                                hasPath("Death and the Soul")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false, 4,
                                                                null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnySuperiorDiscipline("obl", "tha"),
                                                                hasPath("Death and the Soul")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                .providedGameAction(GameActionDefinitionBuilder.create("102324:unlock_burn_life")
                                                .name("Freakish Conglomeration: Burn 1 Life During Unlock Phase")
                                                .use()
                                                .mandatory((game, subject) -> true)
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject instanceof PlayerView player
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && player.id().equals(provider.controllerId()))
                                                .evaluate((game, av) -> av.provider().ifPresent(ally -> {
                                                        ally.markUsedThisTurn();
                                                        int remaining = ally.optionalInteger(Attributes.LIFE, 0) - 1;
                                                        if (remaining > 0) {
                                                                ally.set(Attributes.LIFE, remaining);
                                                        } else {
                                                                ally.set(Attributes.LIFE, 0);
                                                                game.queue().pushFirst(Events.changeMinionRegion(
                                                                                ally.id(), Region.ASH_HEAP,
                                                                                RegionChangeCause.ZERO_LIFE));
                                                        }
                                                }))));

                add(cards, CardBuilder.create("100808")
                                .name("Gargoyle Slave")
                                .type("Ally")
                                .life(3)
                                .strength(2)
                                .bleed(0)
                                .clan("Tremere antitribu")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Tremere antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100817")
                                .name("Ghoul Escort")
                                .type("Retainer")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100818")
                                .name("Ghoul Messenger")
                                .type("Retainer")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100819")
                                .name("Ghoul Retainer")
                                .type("Retainer")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))));

                add(cards, CardBuilder.create("100821")
                                .name("Ghouled Street Thug")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .clan("Pander")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Pander")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100823")
                                .name("Gianna di Canneto")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .clan("Giovanni")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100832")
                                .name("Giulia Giovanni Abruzzina")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .clan("Giovanni")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100833")
                                .name("Giuseppe, Gravedigger")
                                .type("Retainer")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100844")
                                .name("Goth Band")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .clan("Toreador antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Toreador antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102326")
                                .name("Gravebound Drone")
                                .type("Ally")
                                .subtype("Zombie")
                                .life(2)
                                .strength(1)
                                .bleed(1)
                                .disciplines("obl")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasDiscipline("obl"),
                                                                hasPath("Death and the Soul")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                                                null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasSuperiorDiscipline("obl"),
                                                                hasPath("Death and the Soul")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102326:prevent")
                                                .name("Gravebound Drone: Burn 1 Life to Prevent 1 Damage to Another Copy")
                                                .combat(CombatEffectDefinition.builder("102326:prevent_eff")
                                                                .duration(CombatEffectDuration.ROUND)
                                                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                                                .amount(1)
                                                                                .allowedTypes(DamageType.NORMAL,
                                                                                                DamageType.AGGRAVATED)
                                                                                .allowedSources(
                                                                                                DamageSourceKind.MINION,
                                                                                                DamageSourceKind.RETAINER,
                                                                                                DamageSourceKind.CARD)
                                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                                .build())
                                                                .build())
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isReady(),
                                                                (game, subject) -> game != null && subject != null
                                                                                && "102326".equals(subject
                                                                                                .optionalString(Attributes.CARD_ID)
                                                                                                .orElse(null))
                                                                                && game.view().currentCombat()
                                                                                                .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                                                                                && c.isCombatant(subject
                                                                                                                                .id()))
                                                                                                .isPresent()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.id().equals(subject.id())
                                                                && provider.controllerId().equals(subject.controllerId())
                                                                && provider.optionalInteger(Attributes.LIFE, 0) >= 1)
                                                .evaluate((game, av) -> av.provider().ifPresent(donor -> {
                                                        int remaining = donor.optionalInteger(Attributes.LIFE, 0) - 1;
                                                        if (remaining > 0) {
                                                                donor.set(Attributes.LIFE, remaining);
                                                        } else {
                                                                donor.set(Attributes.LIFE, 0);
                                                                game.queue().pushFirst(Events.changeMinionRegion(
                                                                                donor.id(), Region.ASH_HEAP,
                                                                                RegionChangeCause.ZERO_LIFE));
                                                        }
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102326:bleed")
                                                .name("Gravebound Drone: Burn 1 Life from Another Copy for +1 Bleed")
                                                .use()
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isActingMinion(),
                                                                isBleedAction(),
                                                                inActionState(
                                                                                ActionState.DECLARED,
                                                                                ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                ActionState.MODIFY_ACTION,
                                                                                ActionState.SELECT_BLOCKERS,
                                                                                ActionState.BLOCK_ATTEMPT,
                                                                                ActionState.BLOCKS_DECLINED),
                                                                (game, subject) -> subject != null
                                                                                && "102326".equals(subject
                                                                                                .optionalString(Attributes.CARD_ID)
                                                                                                .orElse(null))
                                                                                && Attributes.EFFECT_LEVEL_SUPERIOR
                                                                                                .equalsIgnoreCase(subject
                                                                                                                .effectLevel()
                                                                                                                .orElse(""))))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.id().equals(subject.id())
                                                                && provider.controllerId().equals(subject.controllerId())
                                                                && provider.optionalInteger(Attributes.LIFE, 0) >= 1)
                                                .evaluate((game, av) -> av.provider().ifPresent(donor -> {
                                                        int remaining = donor.optionalInteger(Attributes.LIFE, 0) - 1;
                                                        if (remaining > 0) {
                                                                donor.set(Attributes.LIFE, remaining);
                                                        } else {
                                                                donor.set(Attributes.LIFE, 0);
                                                                game.queue().pushFirst(Events.changeMinionRegion(
                                                                                donor.id(), Region.ASH_HEAP,
                                                                                RegionChangeCause.ZERO_LIFE));
                                                        }
                                                        game.view().currentAction().ifPresent(action -> {
                                                                action.set(Attributes.BLEED_AMOUNT,
                                                                                action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                                                "+1 bleed from Gravebound Drone");
                                                        });
                                                }))));

                add(cards, CardBuilder.create("100855")
                                .name("Gregory Winter")
                                .type("Ally")
                                .life(4)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100858")
                                .name("Grey Thorne")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false))
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100867")
                                .name("Guardian Ghoul")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(0)
                                .clan("Tzimisce")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100875")
                                .name("Gypsies")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .clan("Gangrel")
                                .poolCost(3)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Gangrel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100890")
                                .name("Harzomatuili")
                                .type("Ally")
                                .life(4)
                                .strength(2)
                                .bleed(0)
                                .unique()
                                .poolCost(5)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 5, false))
                                                .assignable(allOf(isVampire(),
                                                                hasAnyTitle(Title.CARDINAL, Title.REGENT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(5)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("100891")
                                .name("Hatch the Viper")
                                .type("Retainer")
                                .disciplines("pro ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("pro", "ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("pro", "ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102327")
                                .name("Heartrender")
                                .type("Ally")
                                .subtype("Wraith")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create("102327:burn_ally_or_retainer")
                                                .name("Heartrender: Remove from Game to Burn Ally or Retainer")
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        action.actingMinion().ifPresent(hr -> hr
                                                                                        .moveTo(Region.REMOVED));
                                                                        action.optionalId(Attributes.TARGET_CARD)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(target -> target
                                                                                                        .moveTo(Region.ASH_HEAP));
                                                                        game.reconcile();
                                                                }))
                                                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID actorCtrlId = actionView.subject()
                                                                                .map(View::controllerId).orElse(null);
                                                                View target = actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .orElse(null);
                                                                if (target == null || !target.isInPlay()
                                                                                || target.isContested()
                                                                                || actorCtrlId == null
                                                                                || actorCtrlId.equals(target
                                                                                                .controllerId())) {
                                                                        return false;
                                                                }
                                                                return target.optionalCard().map(c -> {
                                                                        String type = c.get(Card.TYPE);
                                                                        String subtype = c.get(Card.SUBTYPE);
                                                                        return ("Ally".equals(type)
                                                                                        || "Retainer".equals(type))
                                                                                        && !"Wraith".equalsIgnoreCase(
                                                                                                        subtype)
                                                                                        && !"Zombie".equalsIgnoreCase(
                                                                                                        subtype);
                                                                }).orElse(false);
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .assignable(isAlly())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.inPlaySelfProviderUsable())));

                add(cards, CardBuilder.create("100911")
                                .name("Hellhound")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .cannotAct()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("100912")
                                .name("Herald of Topheth")
                                .type("Ally")
                                .life(5)
                                .strength(3)
                                .bleed(1)
                                .clan("Baali")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Baali")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("100914")
                                .name("Hexaped")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(0)
                                .clan("Tremere antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasClan("Tremere antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100929")
                                .name("High Top")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .intercept(1)
                                .clan("Ahrimane")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                .assignable(allOf(isVampire(), hasClan("Ahrimane")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("100932")
                                .name("Homunculus")
                                .type("Retainer")
                                .disciplines("pro")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 1,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR)))
                                                .assignable(allOf(isVampire(), hasDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 2,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("100932:unlock")
                                                .name("Homunculus: Burn 1 Blood to Unlock")
                                                .use()
                                                .assignable(isVampire())
                                                .usable(allOf(
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isReady(),
                                                                isLocked(),
                                                                canPayBlood(1),
                                                                (game, subject) -> game != null
                                                                                && game.view().currentGameAction()
                                                                                                .isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.optionalId(Attributes.ATTACHED_TO)
                                                                                .map(subject.id()::equals)
                                                                                .orElse(false))
                                                .evaluate((game, av) -> av.subject().ifPresent(employer -> {
                                                        StandardGameActions.payBlood(employer, 1);
                                                        employer.set(Attributes.LOCKED, false);
                                                        game.reconcile();
                                                }))));

                add(cards, CardBuilder.create("100956")
                                .name("Ilomba")
                                .type("Retainer")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100966")
                                .name("Impundulu")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(3, 0, false))
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100978")
                                .name("Infernal Familiar")
                                .type("Retainer")
                                .disciplines("tha")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100981")
                                .name("Infernal Servitor")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(3)
                                .unique()
                                .disciplines("dai")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, true,
                                                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                .assignable(allOf(isVampire(), hasDiscipline("dai"), isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, true,
                                                                null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai"),
                                                                isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100983")
                                .name("Informant")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(0)
                                .cannotAct()
                                .clan("Ishtarri")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Ishtarri")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101015")
                                .name("J. S. Simmons, Esq.")
                                .type("Retainer")
                                .unique()
                                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 1,
                                                                                                null)))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101017")
                                .name("Jackal")
                                .type("Retainer")
                                .disciplines("ani")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101018")
                                .name("Jackie Therman")
                                .type("Retainer")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101047")
                                .name("Kherebutu")
                                .type("Ally")
                                .life(3)
                                .strength(3)
                                .bleed(2)
                                .unique()
                                .clan("Ministry")
                                .poolCost(5)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 5, false))
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(5)))
                                                .usable(StandardGameActions.handProviderUsable())));
        }

        private static void registerPart3(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101094")
                                .name("Leonardo, Mortician")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .clan("Giovanni")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101129")
                                .name("Loyal Street Gang")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .clan("Brujah")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasClan("Brujah")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101148")
                                .name("Malajit Chandramouli")
                                .type("Retainer")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasNotSect(Sect.CAMARILLA)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("101164")
                                .name("Marijava Ghoul")
                                .type("Retainer")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101165")
                                .name("Marijava Thuggee")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(1)
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101182")
                                .name("Masquer")
                                .type("Retainer")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101194")
                                .name("Mehemet of the Ahl-i-Batin")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101197")
                                .name("Member of the Entourage")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(0)
                                .clan("Daughter of Cacophony")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Daughter of Cacophony")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102239")
                                .name("Michael Harris, the Incinerator")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101231")
                                .name("Moise Kasavubu")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isImbued())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101249")
                                .name("Mr. Winthrop")
                                .type("Retainer")
                                .unique()
                                .attributeEffect(Attributes.INTERCEPT, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 1,
                                                                                                null)))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101250")
                                .name("Muddled Vampire Hunter")
                                .type("Ally")
                                .life(1)
                                .strength(4)
                                .bleed(0)
                                .unique()
                                .clan("Malkavian")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Malkavian")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0)));

                add(cards, CardBuilder.create("101254")
                                .name("Murder of Crows")
                                .type("Retainer")
                                .disciplines("ani")
                                .bloodCost(1)
                                .combatEffect(CombatEffectDefinition.builder("101254:strike")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .onStrikeResolve((game, combat, effect) -> {
                                                        View source = effect.sourceCardId()
                                                                        .flatMap(id -> game.views()
                                                                                        .filter(v -> id.equals(v.id()))
                                                                                        .findFirst())
                                                                        .orElse(null);
                                                        if (source == null || !source.isInPlay()
                                                                        || source.isContested()) {
                                                                return;
                                                        }
                                                        effect.subjectId().ifPresent(ownerMinionId -> {
                                                                if (!combat.isCombatant(ownerMinionId)) {
                                                                        return;
                                                                }
                                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                                                .packetId(combat.nextDamageSequence())
                                                                                .targetMinionId(combat.opposingMinionId(
                                                                                                ownerMinionId))
                                                                                .sourceKind(DamageSourceKind.RETAINER)
                                                                                .sourceEntityId(source.id())
                                                                                .sourceCardId("101254")
                                                                                .damageType(DamageType.NORMAL)
                                                                                .initialAmount(1)
                                                                                .build());
                                                        });
                                                }))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 1,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR)))
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 2,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101261")
                                .name("Mylan Horseed")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(1)
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101264")
                                .name("Nar-Sheptha")
                                .type("Retainer")
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("101270")
                                .name("Neighborhood Watch Commander")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(0)
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false))
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101272")
                                .name("Nephandus")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(1)
                                .clan("Tremere antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Tremere antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101273")
                                .name("Nephren-Ka")
                                .type("Ally")
                                .life(5)
                                .strength(2)
                                .bleed(0)
                                .unique()
                                .clan("Ministry")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

                add(cards, CardBuilder.create("101293")
                                .name("Nocturn")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .disciplines("obt")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(1, 0, true,
                                                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                .assignable(allOf(isVampire(), hasDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(1, 0, true,
                                                                null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101317")
                                .name("Ohoyo Hopoksia (Bastet)")
                                .type("Ally")
                                .life(3)
                                .strength(3)
                                .bleed(0)
                                .unique()
                                .clan("Ahrimane")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Ahrimane")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("101320")
                                .name("Omael Kuman")
                                .type("Retainer")
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("101329")
                                .name("Order of Hermes Cabal")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(1)
                                .unique()
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(true, hasClan("Tremere"), 0, 0)));

                add(cards, CardBuilder.create("101333")
                                .name("Ossian")
                                .type("Ally")
                                .life(4)
                                .strength(2)
                                .bleed(0)
                                .unique()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 1)));

                add(cards, CardBuilder.create("101337")
                                .name("Outcast Mage")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(1)
                                .clan("Tremere")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Tremere")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101340")
                                .name("Owl Companion")
                                .type("Retainer")
                                .subtype("Animal")
                                .disciplines("ani")
                                .poolCost(1)
                                .attributeEffect(new AttributeEffect() {
                                        @Override
                                        public String attribute() {
                                                return Attributes.OPEN_OPPONENT_HAND_IN_COMBAT;
                                        }

                                        @Override
                                        public net.vekn.vtes.views.Value<String> alter(
                                                        net.vekn.vtes.views.Value<String> current) {
                                                return current.alter("true", "Owl Companion");
                                        }
                                })
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 1, 1,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR)))
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 1, 2,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101411")
                                .name("Political Ally")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(3)
                                .unique()
                                .clan("Ventrue")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Ventrue")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101412")
                                .name("Political Antagonist")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .clan("Ventrue antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Ventrue antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101419")
                                .name("Ponticulus")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .cannotAct()
                                .clan("Tremere")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Tremere")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101484")
                                .name("Priestess of Sekhmet")
                                .type("Retainer")
                                .clan("Ministry")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101491")
                                .name("Procurer")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(0)
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false))
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101519")
                                .name("Puppeteer")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(0)
                                .disciplines("nec")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false,
                                                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false, 2,
                                                                null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101527")
                                .name("Qetu the Evil Doer")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(2)
                                .unique()
                                .clan("Ministry")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101537")
                                .name("Rafastio Ghoul")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(1)
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101545")
                                .name("Raptor")
                                .type("Retainer")
                                .disciplines("ani")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101550")
                                .name("Raven Spy")
                                .type("Retainer")
                                .subtype("Animal")
                                .disciplines("ani")
                                .bloodCost(1)
                                .attributeEffect(Attributes.INTERCEPT, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 1,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR)))
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 2,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101556")
                                .name("Razor Bat")
                                .type("Retainer")
                                .clan("Gargoyle")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Gargoyle")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))));

                add(cards, CardBuilder.create("101563")
                                .name("Reanimated Corpse")
                                .type("Ally")
                                .life(2)
                                .strength(2)
                                .bleed(2)
                                .disciplines("thn")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitVariableBloodAllyActionDefinition(
                                                                false, Attributes.EFFECT_LEVEL_INFERIOR))
                                                .argument(StandardGameActions
                                                                .variableBloodCostArgument(Attributes.AMOUNT, 0))
                                                .assignable(allOf(isVampire(), hasDiscipline("thn")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitVariableBloodAllyActionDefinition(
                                                                false, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .argument(StandardGameActions
                                                                .variableBloodCostArgument(Attributes.AMOUNT, 0))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101576")
                                .name("Redcap Wilder")
                                .type("Retainer")
                                .disciplines("myt")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101600")
                                .name("Remnant of the Endless Storm")
                                .type("Ally")
                                .life(5)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .poolCost(6)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 6, false))
                                                .assignable(allOf(isVampire(), hasTitle(Title.MAGAJI)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(6)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("101602")
                                .name("Renegade Garou")
                                .type("Ally")
                                .life(3)
                                .strength(2)
                                .bleed(0)
                                .clan("Gangrel")
                                .poolCost(5)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 5, false))
                                                .assignable(allOf(isVampire(), hasClan("Gangrel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(5)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 1))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));
        }

        private static void registerPart4(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101605")
                                .name("Repo Man")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false))
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101612")
                                .name("Resplendent Protector")
                                .type("Retainer")
                                .clan("Toreador")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Toreador")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101628")
                                .name("Revenant")
                                .type("Retainer")
                                .clan("Tzimisce")
                                .bloodCost(1)
                                .attributeEffect(Attributes.INTERCEPT, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 2,
                                                                                                null)))
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101644")
                                .name("Robert Carter")
                                .type("Retainer")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101645")
                                .name("Rock Cat")
                                .type("Ally")
                                .life(4)
                                .strength(3)
                                .bleed(0)
                                .clan("Gargoyle")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                .assignable(allOf(isVampire(), hasClan("Gargoyle")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

                add(cards, CardBuilder.create("101650")
                                .name("Rom Gypsy")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(0)
                                .clan("Ravnos")
                                .poolCost(3)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Ravnos")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102304")
                                .name("Rotting Behemoth")
                                .type("Ally")
                                .subtype("Zombie")
                                .life(6)
                                .strength(3)
                                .bleed(0)
                                .cannotGainLife()
                                .clan("Hecata")
                                .disciplines("obl")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                                                                return;
                                                                        }
                                                                        StandardGameActions.resolveRecruitAllyAction(
                                                                                        game, action, 3, 0, false,
                                                                                        null, null, null,
                                                                                        Attributes.EFFECT_LEVEL_INFERIOR);
                                                                        action.sourceCard().ifPresent(behemoth -> StandardGameActions
                                                                                        .triggerRottingBehemothEnterPlay(
                                                                                                        game,
                                                                                                        behemoth,
                                                                                                        action.actingPlayerId(),
                                                                                                        action.id()));
                                                                }))
                                                .assignable(allOf(isVampire(), hasDiscipline("obl"), hasClan("Hecata")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                                                                return;
                                                                        }
                                                                        StandardGameActions.resolveRecruitAllyAction(
                                                                                        game, action, 3, 0, false,
                                                                                        null, null, null,
                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                        action.sourceCard().ifPresent(behemoth -> StandardGameActions
                                                                                        .triggerRottingBehemothEnterPlay(
                                                                                                        game,
                                                                                                        behemoth,
                                                                                                        action.actingPlayerId(),
                                                                                                        action.id()));
                                                                }))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasSuperiorDiscipline("obl"),
                                                                hasClan("Hecata")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 1, 0))
                                .providedGameAction(GameActionDefinitionBuilder.create("102304:press")
                                                .name("Rotting Behemoth: Burn 1 Life for 1 Press")
                                                .combat(CombatEffectDefinition.builder("102304:press_eff")
                                                                .duration(CombatEffectDuration.ROUND)
                                                                .initialUses(1)
                                                                .usableSteps(CombatStep.PRESS)
                                                                .pressGrant(PressGrant.builder("press")
                                                                                .direction(PressDirection.EITHER)
                                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                                .build())
                                                                .build())
                                                .assignable(isMinion())
                                                .usable((game, subject) -> {
                                                        if (game == null || subject == null) {
                                                                return false;
                                                        }
                                                        CombatView combat = game.view().currentCombat().orElse(null);
                                                        return combat != null
                                                                        && combat.round() == 1
                                                                        && combat.step() == CombatStep.PRESS
                                                                        && subject.optionalInteger(Attributes.LIFE, 0) >= 1
                                                                        && !subject.isUsedInCombatRound("102304:press");
                                                })
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.id().equals(subject.id())
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(
                                                                                provider.effectLevel().orElse("")))
                                                .evaluate((game, av) -> av.subject().ifPresent(behemoth -> {
                                                        behemoth.markUsedInCombatRound("102304:press");
                                                        int life = behemoth.optionalInteger(Attributes.LIFE, 0);
                                                        if (life > 1) {
                                                                behemoth.set(Attributes.LIFE, life - 1);
                                                        } else {
                                                                behemoth.set(Attributes.LIFE, 0);
                                                                game.queue().pushFirst(Events.changeMinionRegion(
                                                                                behemoth.id(), Region.ASH_HEAP,
                                                                                RegionChangeCause.ZERO_LIFE));
                                                        }
                                                }))));

                add(cards, CardBuilder.create("101665")
                                .name("Saatet-ta")
                                .type("Ally")
                                .life(2)
                                .strength(2)
                                .bleed(1)
                                .unique()
                                .clan("Ministry")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101675")
                                .name("Samuel Haight")
                                .type("Ally")
                                .life(4)
                                .strength(3)
                                .bleed(0)
                                .unique()
                                .poolCost(5)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 5, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(5)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("101687")
                                .name("Scapelli, The Family \"Mechanic\"")
                                .type("Ally")
                                .life(3)
                                .strength(0)
                                .bleed(1)
                                .unique()
                                .clan("Giovanni")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102292")
                                .name("Screamer")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .clan("Hecata")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasClan("Hecata")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102292:minus_stealth")
                                                .name("Screamer: Burn for -1 Stealth")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                hasActiveAction(),
                                                                hasImpulse(),
                                                                inActionState(
                                                                                ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                ActionState.MODIFY_ACTION,
                                                                                ActionState.SELECT_BLOCKERS,
                                                                                ActionState.BLOCK_ATTEMPT)))
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || provider.region() != Region.READY
                                                                        || provider.isContested()
                                                                        || !(subject instanceof PlayerView ctrl)
                                                                        || !ctrl.id().equals(provider.controllerId())) {
                                                                return false;
                                                        }
                                                        ActionView action = game.view().currentAction().orElse(null);
                                                        if (action == null) {
                                                                return false;
                                                        }
                                                        UUID actingPlayerId = action.actingPlayerId();
                                                        return ctrl.optionalId(Attributes.PREDATOR)
                                                                        .map(actingPlayerId::equals).orElse(false)
                                                                        || ctrl.optionalId(Attributes.PREY)
                                                                                        .map(actingPlayerId::equals)
                                                                                        .orElse(false);
                                                })
                                                .evaluate((game, av) -> {
                                                        av.provider().ifPresent(p -> StandardGameActions
                                                                        .burnPermanentToAshHeap(game, p));
                                                        game.view().currentAction().ifPresent(action -> action.set(
                                                                        Attributes.STEALTH,
                                                                        action.optionalInteger(Attributes.STEALTH, 0)
                                                                                        - 1));
                                                        game.reconcile();
                                                }))
                                .providedGameAction(GameActionDefinitionBuilder.create("102292:fail_action")
                                                .name("Screamer: Burn to Fail Action Directed at Your Ally")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                hasActiveAction(),
                                                                hasImpulse(),
                                                                inActionState(ActionState.SELECT_BLOCKERS)))
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || provider.region() != Region.READY
                                                                        || provider.isContested()
                                                                        || subject == null
                                                                        || !subject.id().equals(provider.controllerId())) {
                                                                return false;
                                                        }
                                                        ActionView action = game.view().currentAction().orElse(null);
                                                        if (action == null || !action.isDirected()
                                                                        || action.blockingMinionId().isPresent()
                                                                        || !action.attemptedBlockerIds().isEmpty()
                                                                        || !action.declinedBlockPlayerIds().isEmpty()
                                                                        || action.attachedEffects().stream().anyMatch(
                                                                                        e -> e.effectKind() == GameActionType.REACTION)) {
                                                                return false;
                                                        }
                                                        return action.targetMinion()
                                                                        .filter(t -> isAlly().test(game, t)
                                                                                        && subject.id().equals(
                                                                                                        t.controllerId()))
                                                                        .isPresent();
                                                })
                                                .evaluate((game, av) -> {
                                                        av.provider().ifPresent(p -> StandardGameActions
                                                                        .burnPermanentToAshHeap(game, p));
                                                        game.view().currentAction().ifPresent(ActionView::failAction);
                                                        game.reconcile();
                                                })));

                add(cards, CardBuilder.create("101734")
                                .name("Shade")
                                .type("Retainer")
                                .disciplines("obt")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101737")
                                .name("Shadow Court Satyr")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(1)
                                .clan("Gangrel antitribu")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Gangrel antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101750")
                                .name("Shaman")
                                .type("Retainer")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101751")
                                .name("Shambling Hordes")
                                .type("Ally")
                                .life(3)
                                .strength(0)
                                .bleed(0)
                                .disciplines("nec")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(3, 0, false,
                                                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(3, 0, false, 4,
                                                                null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

                add(cards, CardBuilder.create("102296")
                                .name("Spectral Servitor")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .disciplines("obl")
                                .bloodCost(1)
                                .playNonActionDisciplineCardsAsVampire("obl")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        boolean firstRecruit = action.actingMinion()
                                                                                        .map(a -> !a.isUsedThisTurn("recruit_ally"))
                                                                                        .orElse(false);
                                                                        StandardGameActions.resolveRecruitAllyAction(
                                                                                        game, action, 1, 0, true,
                                                                                        null, null, null,
                                                                                        Attributes.EFFECT_LEVEL_INFERIOR);
                                                                        if (firstRecruit) {
                                                                                action.actingMinion().ifPresent(
                                                                                                a -> a.set(Attributes.LOCKED, false));
                                                                        }
                                                                }))
                                                .assignable(allOf(isVampire(), hasDiscipline("obl")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        boolean firstRecruit = action.actingMinion()
                                                                                        .map(a -> !a.isUsedThisTurn("recruit_ally"))
                                                                                        .orElse(false);
                                                                        StandardGameActions.resolveRecruitAllyAction(
                                                                                        game, action, 1, 0, true,
                                                                                        null, null, null,
                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                        if (firstRecruit) {
                                                                                action.actingMinion().ifPresent(
                                                                                                a -> a.set(Attributes.LOCKED, false));
                                                                        }
                                                                }))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obl")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102296:keep")
                                                .name("Spectral Servitor [OBL]: Burn 1 Pool to Keep")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                canPayPool(1),
                                                                (game, subject) -> game != null
                                                                                && game.view().currentGameAction()
                                                                                                .isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                                                provider.optionalString(Attributes.EFFECT_LEVEL)
                                                                                                .orElse(null))
                                                                && !provider.isUsedThisTurn()
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId()))
                                                .evaluate((game, av) -> av.provider().ifPresent(servitor -> {
                                                        StandardGameActions.payPool(game,
                                                                        av.controller().as(PlayerView.class), 1);
                                                        servitor.markUsedThisTurn();
                                                        game.reconcile();
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102296:unlock_burn")
                                                .name("Spectral Servitor: Burn")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null
                                                                                && game.view().currentGameAction()
                                                                                                .isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && subject != null
                                                                && subject.id().equals(provider.controllerId()))
                                                .evaluate((game, av) -> av.provider().ifPresent(servitor -> {
                                                        servitor.markUsedThisTurn();
                                                        StandardGameActions.burnPermanentToAshHeap(game, servitor);
                                                        game.reconcile();
                                                }))));

                add(cards, CardBuilder.create("101853")
                                .name("Spiritual Protector")
                                .type("Retainer")
                                .clan("Giovanni")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))));

                add(cards, CardBuilder.create("101873")
                                .name("Stone Dog")
                                .type("Retainer")
                                .clan("Gargoyle")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Gargoyle")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))));

                add(cards, CardBuilder.create("101892")
                                .name("Succubus")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(0)
                                .clan("Tremere antitribu")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                .assignable(allOf(isVampire(), hasClan("Tremere antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101910")
                                .name("Survivalist")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(0)
                                .clan("Brujah antitribu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Brujah antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101914")
                                .name("Swarm")
                                .type("Retainer")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102360")
                                .name("Szlachta Assistant")
                                .type("Retainer")
                                .subtype("Ghoul")
                                .clan("Tzimisce")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 2,
                                                                                                null)))
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102360:reduce_cost")
                                                .name("Szlachta Assistant: Reduce Ghoul Ally Cost (-2)")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || subject == null
                                                                        || !subject.id().equals(provider.controllerId())
                                                                        || game.view().currentWindow() != GameWindow.PAY_COST) {
                                                                return false;
                                                        }
                                                        GameActionView payCost = CardCostCalculator
                                                                        .findActivePayCostView(game).orElse(null);
                                                        if (payCost == null) {
                                                                return false;
                                                        }
                                                        UUID employerId = provider.attachedToId().orElse(null);
                                                        UUID payingMinionId = payCost
                                                                        .optionalId(Attributes.COST_PAYING_MINION)
                                                                        .orElse(null);
                                                        if (employerId == null || !employerId.equals(payingMinionId)) {
                                                                return false;
                                                        }
                                                        Card sourceCard = payCost
                                                                        .optionalId(Attributes.COST_SOURCE_CARD)
                                                                        .map(game::getView)
                                                                        .flatMap(View::optionalCard)
                                                                        .orElse(null);
                                                        if (sourceCard == null || !sourceCard.isAlly()
                                                                        || !"Ghoul".equalsIgnoreCase(
                                                                                        sourceCard.get(Card.SUBTYPE))
                                                                        || !"Tzimisce".equalsIgnoreCase(
                                                                                        sourceCard.get(Card.CLAN))) {
                                                                return false;
                                                        }
                                                        return payCost.optionalInteger(Attributes.BLOOD_COST_REMAINING,
                                                                        0) > 0
                                                                        || payCost.optionalInteger(
                                                                                        Attributes.POOL_COST_REMAINING,
                                                                                        0) > 0;
                                                })
                                                .evaluate((game, av) -> {
                                                        View provider = av.provider().orElse(null);
                                                        GameActionView payCost = CardCostCalculator
                                                                        .findActivePayCostView(game).orElse(null);
                                                        if (!(provider instanceof CardView cv) || payCost == null) {
                                                                return;
                                                        }
                                                        int remBlood = payCost.optionalInteger(
                                                                        Attributes.BLOOD_COST_REMAINING, 0);
                                                        int remPool = payCost.optionalInteger(
                                                                        Attributes.POOL_COST_REMAINING, 0);
                                                        int reduceBlood = Math.min(2, remBlood);
                                                        int reducePool = Math.min(2 - reduceBlood, remPool);
                                                        cv.set(Attributes.ATTACHED_TO, (UUID) null);
                                                        cv.moveTo(Region.ASH_HEAP);
                                                        CardCostCalculator.reduceRemainingCost(game, reduceBlood,
                                                                        reducePool);
                                                })));

                add(cards, CardBuilder.create("102361")
                                .name("Szlachta Bodyguard")
                                .type("Retainer")
                                .subtype("Ghoul")
                                .clan("Tzimisce")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 2,
                                                                                                null)))
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102361:prevent")
                                                .name("Szlachta Bodyguard: Lock to Prevent 1 Damage")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || provider.optionalBoolean(Attributes.LOCKED,
                                                                                        false)
                                                                        || subject == null || !subject.id().equals(
                                                                                        provider.controllerId())) {
                                                                return false;
                                                        }
                                                        UUID employerId = provider.attachedToId().orElse(null);
                                                        return employerId != null && game.view().currentCombat()
                                                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION)
                                                                        .map(c -> c.pendingDamagePackets().stream()
                                                                                        .anyMatch(p -> p.remaining() > 0
                                                                                                        && !p.unpreventable()
                                                                                                        && employerId.equals(
                                                                                                                        p.targetMinionId())))
                                                                        .orElse(false);
                                                })
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        UUID employerId = provider.attachedToId().orElse(null);
                                                        if (employerId == null) {
                                                                return;
                                                        }
                                                        game.view().currentCombat().ifPresent(combat -> {
                                                                DamagePacket targetPkt = combat.pendingDamagePackets()
                                                                                .stream()
                                                                                .filter(p -> p.remaining() > 0
                                                                                                && !p.unpreventable()
                                                                                                && employerId.equals(p
                                                                                                                .targetMinionId()))
                                                                                .findFirst()
                                                                                .orElse(null);
                                                                if (targetPkt != null) {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        combat.applyExternalPrevention(
                                                                                        targetPkt.packetId(), 1);
                                                                }
                                                        });
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102361:fail_action")
                                                .name("Szlachta Bodyguard: Burn to Fail Directed Action")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || subject == null || !subject.id().equals(
                                                                                        provider.controllerId())) {
                                                                return false;
                                                        }
                                                        return game.view().currentAction()
                                                                        .filter(ActionView::isDirected)
                                                                        .filter(a -> {
                                                                                ActionState st = a.state();
                                                                                return st == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                                                                                || st == ActionState.MODIFY_ACTION
                                                                                                || st == ActionState.SELECT_BLOCKERS
                                                                                                || st == ActionState.BLOCK_ATTEMPT
                                                                                                || st == ActionState.BLOCKS_DECLINED;
                                                                        })
                                                                        .filter(a -> a.targetMinion()
                                                                                        .map(tm -> subject.id().equals(
                                                                                                        tm.controllerId()))
                                                                                        .orElse(false))
                                                                        .isPresent();
                                                })
                                                .evaluate((game, av) -> {
                                                        View provider = av.provider().orElse(null);
                                                        if (!(provider instanceof CardView cv)) {
                                                                return;
                                                        }
                                                        cv.set(Attributes.ATTACHED_TO, (UUID) null);
                                                        cv.moveTo(Region.ASH_HEAP);
                                                        game.view().currentAction().ifPresent(ActionView::failAction);
                                                })));

                add(cards, CardBuilder.create("101930")
                                .name("Talaq, The Immortal")
                                .type("Ally")
                                .life(3)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101937")
                                .name("Tara, The Hollow One")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .clan("Ravnos")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Ravnos")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101943")
                                .name("Tasha Morgan")
                                .type("Retainer")
                                .unique()
                                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 1,
                                                                                                null)))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101961")
                                .name("Terrorists")
                                .type("Ally")
                                .life(1)
                                .strength(2)
                                .bleed(1)
                                .clan("Banu Haqim")
                                .poolCost(2)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101963")
                                .name("Thadius Zho")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(2)
                                .unique()
                                .clan("Tremere")
                                .poolCost(3)
                                .combatEffect(CombatEffectDefinition.builder("101963:combat")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                                                "101963:strike",
                                                                StrikeKind.SPECIAL,
                                                                2,
                                                                DamageType.NORMAL,
                                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                                false))
                                                .maneuverGrant(ManeuverGrant.builder("101963:maneuver")
                                                                .direction(CombatRangeDirection.EITHER)
                                                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Tremere")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create("101963:burn_blood")
                                                .name("Thadius Zho: Burn Blood")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(target -> StandardGameActions
                                                                                                .payBlood(target, 1))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.minionTargetValidator(isVampire()))
                                                .assignable(isAlly())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.inPlaySelfProviderUsable())));

                add(cards, CardBuilder.create("100259")
                                .name("The Bruisers")
                                .type("Ally")
                                .life(2)
                                .strength(2)
                                .bleed(0)
                                .unique()
                                .clan("Brujah antitribu")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Brujah antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100822")
                                .name("The Ghouls of Plaza Morer\u00eda")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .clan("Banu Haqim")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101063")
                                .name("The Knights")
                                .type("Ally")
                                .life(2)
                                .strength(2)
                                .bleed(0)
                                .unique()
                                .clan("Brujah")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasClan("Brujah")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101799")
                                .name("The Slashers")
                                .type("Ally")
                                .life(3)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .clan("Brujah")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasClan("Brujah")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102363")
                                .name("The Vozhd of Gravesend")
                                .type("Ally")
                                .subtype("Ghoul")
                                .life(5)
                                .strength(4)
                                .bleed(0)
                                .unique()
                                .clan("Tzimisce")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        if (action.optionalBoolean(
                                                                                        Attributes.FOLLOWUP_DONE,
                                                                                        false)) {
                                                                                return;
                                                                        }
                                                                        StandardGameActions.resolveRecruitAllyAction(
                                                                                        game, action, 0, 4, false,
                                                                                        null, null, null, null);
                                                                        action.sourceCard().ifPresent(vozhd -> StandardGameActions
                                                                                        .triggerWarGhoulEnterPlaySacrifice(
                                                                                                        game,
                                                                                                        vozhd,
                                                                                                        action.actingPlayerId(),
                                                                                                        action.id()));
                                                                }))
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                .providedGameAction(GameActionDefinitionBuilder.create("102363:prevent")
                                                .name("The Vozhd of Gravesend: Prevent 1 Damage")
                                                .combat(CombatEffectDefinition.builder("102363:prevent_eff")
                                                                .duration(CombatEffectDuration.ROUND)
                                                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                                                .amount(1)
                                                                                .allowedTypes(DamageType.NORMAL,
                                                                                                DamageType.AGGRAVATED)
                                                                                .allowedSources(
                                                                                                DamageSourceKind.MINION,
                                                                                                DamageSourceKind.RETAINER,
                                                                                                DamageSourceKind.CARD)
                                                                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                                                .build())
                                                                .build())
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isReady(),
                                                                (game, subject) -> game != null && subject != null
                                                                                && !subject.isUsedInCombatRound(
                                                                                                "102363:prevent")
                                                                                && game.view().currentCombat()
                                                                                                .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                                                                                && c.isCombatant(subject
                                                                                                                                .id()))
                                                                                                .isPresent()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.id().equals(subject.id())
                                                                && provider.isInPlay()
                                                                && !provider.isContested())
                                                .evaluate((game, av) -> av.subject().ifPresent(
                                                                s -> s.markUsedInCombatRound("102363:prevent"))))
                                .providedGameAction(GameActionDefinitionBuilder.create("102363:cancel_strike")
                                                .name("The Vozhd of Gravesend: Burn 1 Life to Cancel Strike Card")
                                                .use()
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                inWindow(GameWindow.CANCEL_WINDOW),
                                                                hasPriority(),
                                                                isReady(),
                                                                (game, subject) -> {
                                                                        if (game == null || subject == null
                                                                                        || subject.optionalInteger(
                                                                                                        Attributes.LIFE,
                                                                                                        0) < 1) {
                                                                                return false;
                                                                        }
                                                                        CombatView combat = game.view().currentCombat()
                                                                                        .orElse(null);
                                                                        if (combat == null
                                                                                        || !combat.isCombatant(subject
                                                                                                        .id())) {
                                                                                return false;
                                                                        }
                                                                        GameActionView currentGa = game.view()
                                                                                        .currentGameAction()
                                                                                        .orElse(null);
                                                                        if (currentGa == null) {
                                                                                return false;
                                                                        }
                                                                        UUID oppId = combat.opposingMinionId(subject
                                                                                        .id());
                                                                        if (!oppId.equals(currentGa.subjectId()
                                                                                        .orElse(null))) {
                                                                                return false;
                                                                        }
                                                                        return currentGa.definition()
                                                                                        .combatEffectDefinition()
                                                                                        .flatMap(CombatEffectDefinition::strikeDefinition)
                                                                                        .isPresent();
                                                                }))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.id().equals(subject.id())
                                                                && provider.isInPlay()
                                                                && !provider.isContested())
                                                .evaluate((game, av) -> {
                                                        av.subject().ifPresent(vozhd -> {
                                                                int remaining = vozhd.optionalInteger(Attributes.LIFE,
                                                                                0) - 1;
                                                                if (remaining > 0) {
                                                                        vozhd.set(Attributes.LIFE, remaining);
                                                                } else {
                                                                        vozhd.set(Attributes.LIFE, 0);
                                                                        game.queue().pushFirst(Events
                                                                                        .changeMinionRegion(
                                                                                                        vozhd.id(),
                                                                                                        Region.ASH_HEAP,
                                                                                                        RegionChangeCause.ZERO_LIFE));
                                                                }
                                                        });
                                                        av.cancelParent();
                                                })));

                add(cards, CardBuilder.create("102364")
                                .name("The Vozhd of Juiz de Fora")
                                .type("Ally")
                                .subtype("Ghoul")
                                .life(5)
                                .strength(4)
                                .bleed(0)
                                .unique()
                                .clan("Tzimisce")
                                .poolCost(3)
                                .playDisciplineCardsAsVampire("ani", 5)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        StandardGameActions.resolveRecruitAllyAction(
                                                                                        game, action, 0, 3, false,
                                                                                        null, null, null, null);
                                                                        UUID burnId = action
                                                                                        .optionalId(Attributes.TARGET_CARD)
                                                                                        .orElse(action.sourceCard()
                                                                                                        .map(View::id)
                                                                                                        .orElse(null));
                                                                        if (burnId != null) {
                                                                                game.views().filter(v -> burnId
                                                                                                .equals(v.id()))
                                                                                                .findFirst()
                                                                                                .ifPresent(victim -> victim
                                                                                                                .moveTo(Region.ASH_HEAP));
                                                                                game.reconcile();
                                                                        }
                                                                }))
                                                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID selfId = actionView.provider().map(View::id)
                                                                                .orElse(null);
                                                                if (targetId.equals(selfId)) {
                                                                        return true;
                                                                }
                                                                UUID ctrlId = actionView.subject()
                                                                                .map(View::controllerId)
                                                                                .orElse(null);
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && v.optionalCard()
                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                c.get(Card.TYPE))
                                                                                                                                || "Retainer".equals(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                .orElse(false))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                .providedGameAction(GameActionDefinitionBuilder.create("102364:steal_blood")
                                                .name("The Vozhd of Juiz de Fora: Steal Blood as Life")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.controllerId().equals(subject.id())
                                                                && game.view().phase() == Phase.UNLOCK
                                                                && subject.id().equals(game.view().activePlayerId())
                                                                && provider.optionalInteger(
                                                                                Attributes.VOZHD_BLOOD_STEAL_ROUND,
                                                                                -1) != game.view().optionalInteger(
                                                                                                Attributes.ROUND, 0)
                                                                && provider.optionalInteger(Attributes.LIFE,
                                                                                0) < printedLife(provider)
                                                                && game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isContested()
                                                                                && subject.id().equals(v.controllerId())
                                                                                && isVampire().test(game, v)
                                                                                && hasClan("Tzimisce").test(game, v)
                                                                                && v.optionalInteger(Attributes.BLOOD,
                                                                                                0) >= 1))
                                                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                .orElse(null);
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && isVampire().test(
                                                                                                                actionView.game(),
                                                                                                                v)
                                                                                                && hasClan("Tzimisce")
                                                                                                                .test(actionView.game(),
                                                                                                                                v)
                                                                                                && v.optionalInteger(
                                                                                                                Attributes.BLOOD,
                                                                                                                0) >= 1)
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                .min(1)
                                                                .max(av -> {
                                                                        View vozhd = av.provider().orElse(null);
                                                                        UUID targetId = av
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .orElse(null);
                                                                        if (vozhd == null || targetId == null) {
                                                                                return 0;
                                                                        }
                                                                        View target = av.game().views()
                                                                                        .filter(v -> targetId
                                                                                                        .equals(v.id()))
                                                                                        .findFirst()
                                                                                        .orElse(null);
                                                                        if (target == null) {
                                                                                return 0;
                                                                        }
                                                                        int missingLife = Math.max(0,
                                                                                        printedLife(vozhd) - vozhd
                                                                                                        .optionalInteger(
                                                                                                                        Attributes.LIFE,
                                                                                                                        0));
                                                                        return Math.min(target.optionalInteger(
                                                                                        Attributes.BLOOD, 0),
                                                                                        missingLife);
                                                                })
                                                                .unit("blood")
                                                                .build())
                                                .evaluate((game, actionView) -> {
                                                        View vozhd = actionView.provider().orElse(null);
                                                        UUID targetId = actionView
                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                        .orElse(null);
                                                        int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                                                        if (vozhd == null || targetId == null || amount <= 0) {
                                                                return;
                                                        }
                                                        game.views().filter(v -> targetId.equals(v.id()))
                                                                        .findFirst()
                                                                        .ifPresent(tzimisce -> {
                                                                                int missing = Math.max(0, printedLife(
                                                                                                vozhd) - vozhd
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.LIFE,
                                                                                                                                0));
                                                                                int actual = Math.min(amount, Math.min(
                                                                                                tzimisce.optionalInteger(
                                                                                                                Attributes.BLOOD,
                                                                                                                0),
                                                                                                missing));
                                                                                if (actual > 0) {
                                                                                        tzimisce.set(Attributes.BLOOD,
                                                                                                        tzimisce.optionalInteger(
                                                                                                                        Attributes.BLOOD,
                                                                                                                        0) - actual);
                                                                                        vozhd.set(Attributes.LIFE, vozhd
                                                                                                        .optionalInteger(
                                                                                                                        Attributes.LIFE,
                                                                                                                        0) + actual);
                                                                                        vozhd.set(Attributes.VOZHD_BLOOD_STEAL_ROUND,
                                                                                                        game.view().optionalInteger(
                                                                                                                        Attributes.ROUND,
                                                                                                                        0));
                                                                                }
                                                                        });
                                                })));

                add(cards, CardBuilder.create("102267")
                                .name("The Vozhd of Sofia")
                                .type("Ally")
                                .subtype("Ghoul")
                                .life(5)
                                .strength(3)
                                .bleed(0)
                                .unique()
                                .clan("Tzimisce")
                                .poolCost(3)
                                .combatEffect(CombatEffectDefinition.builder("102267:combat")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                                                "102267:strike",
                                                                StrikeKind.SPECIAL,
                                                                3,
                                                                DamageType.NORMAL,
                                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                                false)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        StandardGameActions.resolveRecruitAllyAction(
                                                                                        game, action, 0, 3, false, null,
                                                                                        null, null, null);
                                                                        UUID burnId = action.optionalId(
                                                                                        Attributes.TARGET_CARD)
                                                                                        .orElse(action.sourceCard()
                                                                                                        .map(View::id)
                                                                                                        .orElse(null));
                                                                        if (burnId != null) {
                                                                                game.views().filter(v -> burnId
                                                                                                .equals(v.id()))
                                                                                                .findFirst()
                                                                                                .ifPresent(victim -> victim
                                                                                                                .moveTo(Region.ASH_HEAP));
                                                                                game.reconcile();
                                                                        }
                                                                }))
                                                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID selfId = actionView.provider().map(View::id)
                                                                                .orElse(null);
                                                                if (targetId.equals(selfId)) {
                                                                        return true;
                                                                }
                                                                UUID ctrlId = actionView.subject()
                                                                                .map(View::controllerId).orElse(null);
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && v.optionalCard()
                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                c.get(Card.TYPE))
                                                                                                                                || "Retainer".equals(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                .orElse(false))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                .providedGameAction(GameActionDefinitionBuilder.create("102267:discard_for_life")
                                                .name("The Vozhd of Sofia: Discard Ally/Retainer for +2 Life")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.controllerId().equals(subject.id())
                                                                && game.view().phase() == Phase.UNLOCK
                                                                && subject.id().equals(game.view().activePlayerId())
                                                                && game.views().anyMatch(v -> v.optionalEnum(
                                                                                Attributes.REGION, Region.class,
                                                                                null) == Region.HAND
                                                                                && subject.id().equals(v.controllerId())
                                                                                && v.optionalCard().map(c -> "Ally"
                                                                                                .equals(c.get(Card.TYPE))
                                                                                                || "Retainer".equals(c
                                                                                                                .get(Card.TYPE)))
                                                                                                .orElse(false)))
                                                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                .orElse(null);
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.HAND
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && v.optionalCard()
                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                c.get(Card.TYPE))
                                                                                                                                || "Retainer".equals(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                .orElse(false))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> {
                                                        actionView.optionalId(Attributes.TARGET_CARD)
                                                                        .flatMap(id -> game.views()
                                                                                        .filter(v -> id.equals(v.id()))
                                                                                        .findFirst())
                                                                        .ifPresent(card -> card
                                                                                        .moveTo(Region.ASH_HEAP));
                                                        actionView.provider().ifPresent(sofia -> sofia.set(
                                                                        Attributes.LIFE,
                                                                        sofia.optionalInteger(Attributes.LIFE, 0) + 2));
                                                        game.reconcile();
                                                })));

                add(cards, CardBuilder.create("102365")
                                .name("The Vozhd of Szczecin")
                                .type("Ally")
                                .subtype("Ghoul")
                                .life(5)
                                .strength(4)
                                .bleed(0)
                                .unique()
                                .clan("Tzimisce")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        if (action.optionalBoolean(
                                                                                        Attributes.FOLLOWUP_DONE,
                                                                                        false)) {
                                                                                return;
                                                                        }
                                                                        StandardGameActions.resolveRecruitAllyAction(
                                                                                        game, action, 0, 4, false,
                                                                                        null, null, null, null);
                                                                        action.sourceCard().ifPresent(vozhd -> StandardGameActions
                                                                                        .triggerWarGhoulEnterPlaySacrifice(
                                                                                                        game,
                                                                                                        vozhd,
                                                                                                        action.actingPlayerId(),
                                                                                                        action.id()));
                                                                }))
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                .providedGameAction(GameActionDefinitionBuilder.create("102365:prevent")
                                                .name("The Vozhd of Szczecin: Discard Protean Card to Prevent 2 Damage")
                                                .combat(CombatEffectDefinition.builder("102365:prevent_eff")
                                                                .duration(CombatEffectDuration.ROUND)
                                                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                                                .amount(2)
                                                                                .allowedTypes(DamageType.NORMAL,
                                                                                                DamageType.AGGRAVATED)
                                                                                .allowedSources(
                                                                                                DamageSourceKind.MINION,
                                                                                                DamageSourceKind.RETAINER,
                                                                                                DamageSourceKind.CARD)
                                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                                .build())
                                                                .build())
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .regions(Region.HAND)
                                                                .candidates(av -> {
                                                                        if (!(av.controller() instanceof PlayerView player)) {
                                                                                return List.of();
                                                                        }
                                                                        return player.hand().stream()
                                                                                        .filter(c -> c.optionalCard()
                                                                                                        .map(card -> card
                                                                                                                        .get(Disciplines.PROTEAN) != null)
                                                                                                        .orElse(false))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build())
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isReady(),
                                                                (game, subject) -> game != null && subject != null
                                                                                && !subject.isUsedInCombat(
                                                                                                "102365:prevent")
                                                                                && game.view().currentCombat()
                                                                                                .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                                                                                && c.isCombatant(subject
                                                                                                                                .id()))
                                                                                                .isPresent()
                                                                                && game.view().player(subject
                                                                                                .controllerId()) != null
                                                                                && game.view().player(subject
                                                                                                .controllerId())
                                                                                                .hand()
                                                                                                .stream()
                                                                                                .anyMatch(c -> c.optionalCard()
                                                                                                                .map(card -> card
                                                                                                                                .get(Disciplines.PROTEAN) != null)
                                                                                                                .orElse(false))))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.id().equals(subject.id())
                                                                && provider.isInPlay()
                                                                && !provider.isContested())
                                                .evaluate((game, av) -> {
                                                        av.subject().ifPresent(
                                                                        s -> s.markUsedInCombat("102365:prevent"));
                                                        av.optionalId(Attributes.TARGET_CARD)
                                                                        .filter(game::hasView)
                                                                        .map(game::getView)
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.ASH_HEAP);
                                                                                if (av.controller() instanceof PlayerView player) {
                                                                                        player.reconcile();
                                                                                }
                                                                        });
                                                }))
                                .providedGameAction(GameActionDefinitionBuilder.create("102365:unlock")
                                                .name("The Vozhd of Szczecin: Burn 1 Blood to Unlock")
                                                .use()
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                not(isActivePlayer()),
                                                                isReady(),
                                                                canPayBlood(1)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId()))
                                                .evaluate((game, av) -> av.provider().ifPresent(vozhd -> av.subject()
                                                                .ifPresent(vamp -> {
                                                                        StandardGameActions.payBlood(vamp, 1);
                                                                        vozhd.set(Attributes.LOCKED, false);
                                                                        game.view().appendActionLogDetail(
                                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                        .orElse(null),
                                                                                        "burned 1 blood to unlock The Vozhd of Szczecin");
                                                                })))));

                add(cards, CardBuilder.create("102047")
                                .name("Tunnel Runner")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(1)
                                .clan("Akunanse")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                .assignable(allOf(isVampire(), hasClan("Akunanse")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("102048")
                                .name("Tutu the Doubly Evil One")
                                .type("Ally")
                                .life(3)
                                .strength(2)
                                .bleed(1)
                                .unique()
                                .clan("Ministry")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102344")
                                .name("Twisted Bloodhound")
                                .type("Retainer")
                                .subtype("Ghoul")
                                .life(3)
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .actionKind(ActionKind.EMPLOY)
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 1, 3,
                                                                                                null)))
                                                .assignable(allOf(isVampire(), hasPath("Caine")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102344:enter_combat")
                                                .name("Twisted Bloodhound: Enter Combat")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(isReady())
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(),
                                                                isReadyAndUnlocked()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.optionalInteger(Attributes.LIFE, 0) > 0
                                                                && subject.id().equals(provider
                                                                                .optionalId(Attributes.ATTACHED_TO)
                                                                                .orElse(null)))));

                add(cards, CardBuilder.create("102053")
                                .name("Tye Cooper")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(1)
                                .unique()
                                .clan("Giovanni")
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));
        }

        private static void registerPart5(Map<String, Card> cards) {
                add(cards, CardBuilder.create("102065")
                                .name("Underbridge Stray")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(0)
                                .subtype("Animal")
                                .disciplines("ani")
                                .bloodCost(1)
                                .combatEffect(CombatEffectDefinition.builder("102065:press_effect")
                                                .duration(CombatEffectDuration.ROUND)
                                                .usableSteps(CombatStep.PRESS)
                                                .pressGrant(PressGrant.builder("102065:press_grant")
                                                                .direction(PressDirection.EITHER)
                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                                                null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false, 2,
                                                                1, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102065:press")
                                                .name("Underbridge Stray: Burn 1 Life for 1 Press")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || provider.optionalInteger(Attributes.LIFE,
                                                                                        0) < 1
                                                                        || subject == null || !subject.id().equals(
                                                                                        provider.controllerId())) {
                                                                return false;
                                                        }
                                                        CombatView combat = game.view().currentCombat().orElse(null);
                                                        return combat != null
                                                                        && (subject.id().equals(combat.actingMinion()
                                                                                        .controllerId())
                                                                                        || subject.id().equals(combat
                                                                                                        .defendingMinion()
                                                                                                        .controllerId()));
                                                })
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        UUID playerId = av.subject().map(View::id).orElse(null);
                                                        CombatView combat = game.view().currentCombat().orElse(null);
                                                        if (playerId == null || combat == null) {
                                                                return;
                                                        }
                                                        int newLife = provider.optionalInteger(Attributes.LIFE, 0) - 1;
                                                        provider.set(Attributes.LIFE, newLife);
                                                        if (newLife <= 0) {
                                                                StandardGameActions.burnPermanentToAshHeap(game,
                                                                                provider);
                                                        }
                                                        View combatant = playerId.equals(
                                                                        combat.actingMinion().controllerId())
                                                                                        ? combat.actingMinion()
                                                                                        : combat.defendingMinion();
                                                        CombatEffectView.builder(game)
                                                                        .combatId(combat.id())
                                                                        .definitionId("102065:press_effect")
                                                                        .duration(CombatEffectDuration.ROUND)
                                                                        .usesRemaining(1)
                                                                        .index(combat.nextEffectSequence())
                                                                        .subjectId(combatant.id())
                                                                        .sourceCardId(provider.id())
                                                                        .cardId("102065")
                                                                        .build();
                                                        combat.reconcile();
                                                        game.reconcile();
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102065:unlock")
                                                .name("Underbridge Stray: Burn to Unlock Controlled Minion")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || subject == null || !subject.id().equals(
                                                                                        provider.controllerId())) {
                                                                return false;
                                                        }
                                                        ActionView action = game.view().currentAction().orElse(null);
                                                        if (action == null || !action.isDirected()
                                                                        || !subject.id().equals(
                                                                                        action.targetPlayerId()
                                                                                                        .orElse(null))
                                                                        || provider.id().equals(action
                                                                                        .blockingMinionId()
                                                                                        .orElse(null))) {
                                                                return false;
                                                        }
                                                        return game.views().anyMatch(v -> v.isInPlay()
                                                                        && !v.isContested()
                                                                        && v.optionalEnum(Attributes.REGION,
                                                                                        Region.class, null) == Region.READY
                                                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject.id().equals(v.controllerId())
                                                                        && isMinion().test(game, v));
                                                })
                                                .argumentValidator(Attributes.TARGET_MINION, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID ctrlId = av.subject().map(View::id).orElse(null);
                                                                return av.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY
                                                                                                && v.optionalBoolean(
                                                                                                                Attributes.LOCKED,
                                                                                                                false)
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && isMinion().test(
                                                                                                                av.game(),
                                                                                                                v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        StandardGameActions.burnPermanentToAshHeap(game, provider);
                                                        av.optionalId(Attributes.TARGET_MINION)
                                                                        .flatMap(id -> game.views()
                                                                                        .filter(v -> id.equals(v.id()))
                                                                                        .findFirst())
                                                                        .ifPresent(target -> target.set(
                                                                                        Attributes.LOCKED, false));
                                                        game.reconcile();
                                                }))));

                add(cards, CardBuilder.create("102087")
                                .name("Vagabond Mystic")
                                .type("Ally")
                                .life(2)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .cannotBlockVampires()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102087:heal_ally")
                                                .name("Vagabond Mystic: Lock to Add 1 Life to Ally")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && provider.controllerId().equals(subject.id())
                                                                && game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isContested()
                                                                                && subject.id().equals(v.controllerId())
                                                                                && isAlly().test(game, v)
                                                                                && v.optionalInteger(Attributes.LIFE,
                                                                                                0) < printedLife(v)))
                                                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                .orElse(null);
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && isAlly().test(
                                                                                                                actionView.game(),
                                                                                                                v)
                                                                                                && v.optionalInteger(
                                                                                                                Attributes.LIFE,
                                                                                                                0) < printedLife(
                                                                                                                                v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
                                                .evaluate((game, actionView) -> {
                                                        actionView.provider().ifPresent(
                                                                        mystic -> mystic.set(Attributes.LOCKED, true));
                                                        actionView.optionalId(Attributes.TARGET_MINION)
                                                                        .flatMap(id -> game.views()
                                                                                        .filter(v -> id.equals(v.id()))
                                                                                        .findFirst())
                                                                        .ifPresent(target -> target.set(
                                                                                        Attributes.LIFE,
                                                                                        target.optionalInteger(
                                                                                                        Attributes.LIFE,
                                                                                                        0) + 1));
                                                })));

                add(cards, CardBuilder.create("102245")
                                .name("Valerie Diaz, Antigen Commander")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102103")
                                .name("Veneficti")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(2)
                                .unique()
                                .stealth(1)
                                .clan("Baali")
                                .poolCost(1)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasClan("Baali"), isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102107")
                                .name("Vengeful Spirit")
                                .type("Retainer")
                                .clan("Harbinger of Skulls")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Harbinger of Skulls")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102128")
                                .name("Vivienne G\u00e9roux")
                                .type("Ally")
                                .life(2)
                                .strength(2)
                                .bleed(1)
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102141")
                                .name("Walks-With-Might")
                                .type("Ally")
                                .life(4)
                                .strength(3)
                                .bleed(0)
                                .unique()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102144")
                                .name("War Ghoul")
                                .type("Ally")
                                .life(5)
                                .strength(4)
                                .bleed(0)
                                .clan("Tzimisce")
                                .poolCost(3)
                                .combatEffect(CombatEffectDefinition.builder("102144:prevent_1")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .initialUses(-1)
                                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                                .amount(1)
                                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                                .allowedSources(
                                                                                DamageSourceKind.MINION,
                                                                                DamageSourceKind.RETAINER,
                                                                                DamageSourceKind.CARD)
                                                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                                                                return;
                                                                        }
                                                                        StandardGameActions.resolveRecruitAllyAction(
                                                                                        game, action, 0, 3, false,
                                                                                        null, null, null, null);
                                                                        action.sourceCard().ifPresent(ghoul -> StandardGameActions
                                                                                        .triggerWarGhoulEnterPlaySacrifice(
                                                                                                        game,
                                                                                                        ghoul,
                                                                                                        action.actingPlayerId(),
                                                                                                        action.id()));
                                                                }))
                                                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                .providedGameAction(GameActionDefinitionBuilder.create("102144:burn_location")
                                                .name("War Ghoul: Lock and Burn Self to Burn a Location")
                                                .use()
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                (game, subject) -> game != null
                                                                                && subject != null
                                                                                && !subject.optionalBoolean(Attributes.LOCKED, false)
                                                                                && game.view().currentCombat().isEmpty()
                                                                                && game.views().anyMatch(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && v.optionalCard()
                                                                                                                .map(Card::isLocation)
                                                                                                                .orElse(false))))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.id().equals(subject.id())
                                                                && !provider.isContested()
                                                                && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                                || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .regions(Region.IN_PLAY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.isInPlay() && !v.isContested())
                                                                                .filter(v -> v.optionalCard()
                                                                                                .map(Card::isLocation)
                                                                                                .orElse(false))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .evaluate((game, av) -> {
                                                        View targetLoc = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                                                        av.subject().ifPresent(ghoul -> {
                                                                ghoul.set(Attributes.LOCKED, true);
                                                                ghoul.burn(Region.ASH_HEAP);
                                                        });
                                                        targetLoc.optionalId(Attributes.ATTACHED_TO)
                                                                        .filter(game::hasView)
                                                                        .ifPresent(hostId -> game.getView(hostId)
                                                                                        .detachView(targetLoc));
                                                        targetLoc.burn(Region.ASH_HEAP);
                                                        game.reconcile();
                                                        String locName = targetLoc.optionalCard().map(Card::name)
                                                                        .orElse("location");
                                                        game.view().appendActionLogDetail(
                                                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                                        "burned " + locName);
                                                })));

                add(cards, CardBuilder.create("102173")
                                .name("Wendell Delburton")
                                .type("Ally")
                                .life(3)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                add(cards, CardBuilder.create("102174")
                                .name("Werewolf Pack")
                                .type("Ally")
                                .life(3)
                                .strength(3)
                                .bleed(0)
                                .unique()
                                .clan("Gangrel")
                                .poolCost(4)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                .assignable(allOf(isVampire(), hasClan("Gangrel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(4)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102191")
                                .name("Wolf Companion")
                                .type("Retainer")
                                .subtype("Animal")
                                .disciplines("ani")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102202")
                                .name("Young Bloods")
                                .type("Ally")
                                .life(3)
                                .strength(2)
                                .bleed(0)
                                .unique()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102210")
                                .name("Zombie")
                                .type("Retainer")
                                .clan("Giovanni")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102367")
                                .name("Aaron Fletcher, Silent Investor")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102372")
                                .name("C\u00e3oera")
                                .type("Ally")
                                .life(2)
                                .strength(2)
                                .bleed(0)
                                .unique()
                                .clan("Nosferatu")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102380")
                                .name("Father Anthony")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102382")
                                .name("Iara")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .clan("Malkavian")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(allOf(isVampire(), hasClan("Malkavian")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102386")
                                .name("Mulher de Branco")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .clan("Hecata")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(allOf(isVampire(), hasClan("Hecata")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("102389")
                                .name("Ron Zertnert, S.A.D. Agent")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))
                                                .usable(StandardGameActions.handProviderUsable())));
        }

        private static int printedLife(View ally) {
                if (ally == null) {
                        return 0;
                }
                return ally.optionalCard().map(c -> {
                        String raw = c.get(Card.LIFE);
                        if (raw == null || raw.isBlank()) {
                                return 0;
                        }
                        try {
                                return Integer.parseInt(raw.trim());
                        } catch (NumberFormatException e) {
                                return 0;
                        }
                }).orElse(0);
        }

        private static void add(Map<String, Card> cards, CardBuilder builder) {
                Card card = builder.build();
                cards.put(card.id(), card);
        }
}
