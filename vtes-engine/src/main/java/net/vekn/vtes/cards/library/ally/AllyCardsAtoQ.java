package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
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
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.providerControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.providerUnlocked;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAny;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAnySuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Ally library card registrations (85 cards, alphabetical).
 */
public final class AllyCardsAtoQ {

    private AllyCardsAtoQ() {
    }

    /**
     * Registers part 1 of AllyCardsAtoQ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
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
                                                        .assignable(vampireOfClan("Brujah"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102217:reduce_bleed")
                                                        .name("47th Street Royals: Burn to Reduce Bleed by 3")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.BLEED_AMOUNT, -3,
                                                                                        "-3 bleed from 47th Street Royals"))
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                isBleedAction(),
                                                                isDirectedAtController()))
                                                        .usable(providerControlledBySubject())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(ally -> {
                                                                                ally.moveTo(Region.ASH_HEAP);
                                                                                game.reconcile();
                                                                        }))));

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
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100014")
                                        .name("Abyssal Hunter")
                                        .type("Ally")
                                        .subtype("Demon")
                                        .life(4)
                                        .strength(3)
                                        .bleed(0)
                                        .clan("Lasombra")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Lasombra"))
                                                        .usable(readyWithPool(2))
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
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable(readyWithBlood(2))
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
                                                        .usable(readyWithPool(4))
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
                                                        .usable(isReadyAndUnlocked())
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
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

        add(cards, CardBuilder.create("100044")
                                        .name("Ambrosius, The Ferryman")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .clan("Giovanni")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100051")
                                        .name("Ananasi Vampirephile")
                                        .type("Ally")
                                        .subtype("Werewolf")
                                        .life(4)
                                        .strength(2)
                                        .bleed(1)
                                        .clan("Guruhi")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Guruhi"))
                                                        .usable(readyWithPool(4))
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
                                                        .assignable(vampireOfClan("Toreador"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, arcanumInvestigator("100083"));

        add(cards, armsDealer("100090"));

        add(cards, asanbonsamGhoul("100103"));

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
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, blackSpiralBuddy("100170"));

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
                                                        .assignable(allOf(vampireWith("obl"), hasClan("Hecata")))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(allOf(vampireWithSuperior("obl"), hasClan("Hecata")))
                                                        .usable(readyWithBlood(1))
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
                                                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(actionView -> {
                                                                                View provider = actionView.provider().orElse(null);
                                                                                if (provider == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(v -> !v.id().equals(provider.id())
                                                                                                                && v.isInPlay()
                                                                                                                && !v.isContested()
                                                                                                                && !v.optionalBoolean(
                                                                                                                                Attributes.LOCKED,
                                                                                                                                false)
                                                                                                                && provider.controllerId()
                                                                                                                                .equals(v.controllerId())
                                                                                                                && "102293".equals(v
                                                                                                                                .optionalString(Attributes.CARD_ID)
                                                                                                                                .orElse(null)))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.optionalId(Attributes.TARGET_MINION)
                                                                                .map(game::getView)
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
                                                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(actionView -> {
                                                                                View provider = actionView.provider().orElse(null);
                                                                                if (provider == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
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
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.optionalId(Attributes.TARGET_MINION)
                                                                                .map(game::getView)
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
                                        .subtype("Wraith")
                                        .life(3)
                                        .strength(1)
                                        .bleed(2)
                                        .unique()
                                        .clan("Giovanni")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, theBruisers("100259"));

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
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100298")
                                        .name("Carlton Van Wyk")
                                        .type("Ally")
                                        .subtype("Mortal")
                                        .life(2)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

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
                                                        .assignable(vampireOfClan("Ravnos"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102234:stealth")
                                                        .name("City Star Taxi: Lock for +1 Stealth")
                                                        .modifier(ActionEffectDefinition.modifier()
                                                                        .delta(Attributes.STEALTH, 1,
                                                                                        "+1 stealth from City Star Taxi"))
                                                        .assignable(vampireOfClan("Ravnos"))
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
                                                        .assignable(vampireWith("vic"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false, 2,
                                                                        null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(vampireWithSuperior("vic"))
                                                        .usable(readyWithPool(1))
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
                                                        .assignable(vampireOfClan("Nosferatu antitribu"))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100475")
                                        .name("Cry Wolf")
                                        .type("Ally")
                                        .subtype("Werewolf")
                                        .sect(Sect.ANARCH)
                                        .life(3)
                                        .strength(2)
                                        .bleed(0)
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

        add(cards, caoera("102372"));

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
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100500")
                                        .name("Dauntain Black Magician")
                                        .type("Ally")
                                        .subtype("Changeling")
                                        .life(4)
                                        .strength(3)
                                        .bleed(0)
                                        .clan("Malkavian antitribu")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Malkavian antitribu"))
                                                        .usable(readyWithPool(3))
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
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102220")
                                        .name("Double Deuce")
                                        .type("Ally")
                                        .subtype("Werewolf")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .stealth(1)
                                        .clan("Gangrel")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("100579")
                                        .name("Draeven Softfoot")
                                        .type("Ally")
                                        .subtype("Changeling")
                                        .life(1)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .clan("Kiasyd")
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfClan("Kiasyd"))
                                                        .usable(isReadyAndUnlocked())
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
                                                        .assignable(vampireOfClan("Toreador antitribu"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ectuOperative("102237"));

        add(cards, CardBuilder.create("100634")
                                        .name("Emerald Legionnaire")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(2)
                                        .strength(2)
                                        .bleed(1)
                                        .unique()
                                        .clan("Harbinger of Skulls")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfClan("Harbinger of Skulls"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, escapedMentalPatient("100661"));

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
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));
    }

    /**
     * Registers part 2 of AllyCardsAtoQ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, felixFixHessian("100719"));

        add(cards, CardBuilder.create("102322")
                                        .name("Fiorella, Empty One")
                                        .type("Ally")
                                        .path("Death and the Soul")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102322:stealth")
                                                        .name("Fiorella, Empty One: Lock for +1 Stealth")
                                                        .use()
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                canGainStealth(),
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

        add(cards, CardBuilder.create("102324")
                                        .name("Freakish Conglomeration")
                                        .type("Ally")
                                        .path("Death and the Soul")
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
                                                                vampireWithAny("obl", "tha"),
                                                                hasPath("Death and the Soul")))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false, 4,
                                                                        null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(allOf(
                                                                vampireWithAnySuperior("obl", "tha"),
                                                                hasPath("Death and the Soul")))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102324:unlock_burn_life")
                                                        .name("Freakish Conglomeration: Burn 1 Life During Unlock Phase")
                                                        .use()
                                                        .mandatory((game, subject) -> true)
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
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

        add(cards, gargoyleSlave("100808"));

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
                                                        .assignable(vampireOfClan("Pander"))
                                                        .usable(readyWithPool(2))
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
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100823")
                                        .name("Gianna di Canneto")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(2)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .clan("Giovanni")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100832")
                                        .name("Giulia Giovanni Abruzzina")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .clan("Giovanni")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false))
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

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
                                                        .assignable(vampireOfClan("Toreador antitribu"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102326")
                                        .name("Gravebound Drone")
                                        .type("Ally")
                                        .path("Death and the Soul")
                                        .subtype("Zombie")
                                        .life(2)
                                        .strength(1)
                                        .bleed(1)
                                        .disciplines("obl")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(allOf(vampireWith("obl"), hasPath("Death and the Soul")))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(allOf(
                                                                vampireWithSuperior("obl"),
                                                                hasPath("Death and the Soul")))
                                                        .usable(readyWithBlood(2))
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
                                                        .usable((game, subject) -> game != null && subject != null
                                                                                        && "102326".equals(subject
                                                                                                        .optionalString(Attributes.CARD_ID)
                                                                                                        .orElse(null))
                                                                                        && game.view().currentCombat()
                                                                                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                                                                                        && c.isCombatant(subject
                                                                                                                                        .id()))
                                                                                                        .isPresent())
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

        add(cards, gregoryWinter("100855"));

        add(cards, CardBuilder.create("100858")
                                        .name("Grey Thorne")
                                        .type("Ally")
                                        .sect(Sect.ANARCH)
                                        .life(2)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(readyWithBlood(2))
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
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, gypsies("100875"));

        add(cards, harzomatuili("100890"));

        add(cards, CardBuilder.create("102327")
                                        .name("Heartrender")
                                        .type("Ally")
                                        .path("Death and the Soul")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create("102327:burn_ally_or_retainer")
                                                        .name("Heartrender: Remove from Game to Burn Ally or Retainer")
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                action.actingMinion()
                                                                                                .moveTo(Region.REMOVED);
                                                                                action.optionalId(Attributes.TARGET_CARD)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .ifPresent(target -> target
                                                                                                                .moveTo(Region.ASH_HEAP));
                                                                                game.reconcile();
                                                                        }))
                                                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY, Region.IN_PLAY)
                                                                        .candidates(actionView -> {
                                                                                UUID actorCtrlId = actionView.subject()
                                                                                                .map(View::controllerId)
                                                                                                .orElse(null);
                                                                                if (actorCtrlId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(target -> target.isInPlay()
                                                                                                                && !target.isContested()
                                                                                                                && !actorCtrlId.equals(
                                                                                                                                target.controllerId())
                                                                                                                && target.optionalCard()
                                                                                                                                .map(c -> {
                                                                                                                                        String type = c.get(Card.TYPE);
                                                                                                                                        String subtype = c.get(Card.SUBTYPE);
                                                                                                                                        return ("Ally".equals(type)
                                                                                                                                                        || "Retainer".equals(type))
                                                                                                                                                        && !"Wraith".equalsIgnoreCase(subtype)
                                                                                                                                                        && !"Zombie".equalsIgnoreCase(subtype);
                                                                                                                                })
                                                                                                                                .orElse(false))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(isAlly())
                                                        .usable(isReadyAndUnlocked())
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
                                                        .usable(readyWithPool(2))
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
                                                        .assignable(vampireOfClan("Baali"))
                                                        .usable(readyWithPool(3))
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
                                                        .assignable(vampireOfClan("Tremere antitribu"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100929")
                                        .name("High Top")
                                        .type("Ally")
                                        .subtype("Werewolf")
                                        .life(3)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .intercept(1)
                                        .clan("Ahrimane")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Ahrimane"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("102382")
                                        .name("Iara")
                                        .type("Ally")
                                        .subtype("Changeling")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .clan("Malkavian")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Malkavian"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, impundulu("100966"));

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
                                                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, true,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                        .usable(readyWithPool(1))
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
                                                        .assignable(vampireOfClan("Ishtarri"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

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
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithPool(5))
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
                                                        .assignable(vampireOfClan("Brujah"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, leonardoMortician("101094"));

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
                                                        .assignable(vampireOfClan("Brujah"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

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
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, mehemetAhlIBatin("101194"));

        add(cards, CardBuilder.create("101197")
                                        .name("Member of the Entourage")
                                        .type("Ally")
                                        .life(2)
                                        .strength(0)
                                        .bleed(0)
                                        .clan("Daughter of Cacophony")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfClan("Daughter of Cacophony"))
                                                        .usable(isReadyAndUnlocked())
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
                                                        .usable(readyWithPool(3))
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
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, muddledVampireHunter("101250"));

        add(cards, CardBuilder.create("102386")
                                        .name("Mulher de Branco")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .clan("Hecata")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));
    }

    /**
     * Registers part 3 of AllyCardsAtoQ (15 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101261")
                                        .name("Mylan Horseed")
                                        .type("Ally")
                                        .subtype("Changeling")
                                        .life(1)
                                        .strength(0)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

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
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101272")
                                        .name("Nephandus")
                                        .type("Ally")
                                        .subtype("Mage")
                                        .life(2)
                                        .strength(0)
                                        .bleed(1)
                                        .clan("Tremere antitribu")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Tremere antitribu"))
                                                        .usable(readyWithPool(2))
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
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithPool(3))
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
                                                        .assignable(vampireWith("obt"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, true,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(vampireWithSuperior("obt"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101317")
                                        .name("Ohoyo Hopoksia (Bastet)")
                                        .type("Ally")
                                        .subtype("Werewolf")
                                        .life(3)
                                        .strength(3)
                                        .bleed(0)
                                        .unique()
                                        .clan("Ahrimane")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Ahrimane"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, orderOfHermesCabal("101329"));

        add(cards, CardBuilder.create("101333")
                                        .name("Ossian")
                                        .type("Ally")
                                        .subtype("Werewolf")
                                        .life(4)
                                        .strength(2)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 1)));

        add(cards, outcastMage("101337"));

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
                                                        .assignable(vampireOfClan("Ventrue"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, politicalAntagonist("101412"));

        add(cards, CardBuilder.create("101419")
                                        .name("Ponticulus")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .cannotAct()
                                        .clan("Tremere")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Tremere"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, procurer("101491"));

        add(cards, CardBuilder.create("101519")
                                        .name("Puppeteer")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(1)
                                        .bleed(0)
                                        .disciplines("nec")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(vampireWith("nec"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false, 2,
                                                                        null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, qetuTheEvilDoer("101527"));
    }

private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);

private static GameActionDefinitionBuilder addBloodToVampireAction(
            String actionId, String name, int stealth, boolean controlledOnly) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .ifPresent(vamp -> StandardGameActions.gainBloodCapped(vamp, 1))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(s -> av.game().views()
                                .filter(v -> isVampire().test(av.game(), v) && isReady().test(av.game(), v)
                                        && (!controlledOnly || s.controllerId().equals(v.controllerId())))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                        (game, s) -> game.views().anyMatch(v -> isVampire().test(game, v) && isReady().test(game, v)
                                && (!controlledOnly || s.controllerId().equals(v.controllerId())))))
                .usable(StandardGameActions.inPlaySelfProviderUsable());
    }

/**
     * Builds {@code Arcanum Investigator} ({@code 100083}): 2 pool, 2L/1S/0B; D action to burn an
     * equipment on a minion controlled by your predator or prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder arcanumInvestigator(String id) {
        BiPredicate<Game, View> predOrPreyEquip = (game, v) -> isEquipmentView(v)
                && v.isInPlay()
                && v.optionalId(Attributes.ATTACHED_TO).filter(game::hasView).isPresent();
        return AllyCardHelpers.allyBase(id, "Arcanum Investigator", "Mortal", 2, 1, 0, false, null, 0, 2,
                isMinion(), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_equip")
                        .name("Arcanum Investigator: Burn Predator/Prey Equipment")
                        .action(ActionDefinition.builder(id + ":burn_equip")
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(eq -> StandardGameActions.burnPermanentToAshHeap(game, eq))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject().map(s -> {
                                    PlayerView ctrl = av.game().view().player(s.controllerId());
                                    UUID predId = ctrl.predator().id();
                                    UUID preyId = ctrl.prey().id();
                                    return av.game().views()
                                            .filter(v -> predOrPreyEquip.test(av.game(), v))
                                            .filter(v -> {
                                                UUID hostCtrl = av.game()
                                                        .getView(v.optionalId(Attributes.ATTACHED_TO).orElseThrow())
                                                        .controllerId();
                                                return hostCtrl.equals(predId) || hostCtrl.equals(preyId);
                                            })
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> {
                                    PlayerView ctrl = game.view().player(s.controllerId());
                                    UUID predId = ctrl.predator().id();
                                    UUID preyId = ctrl.prey().id();
                                    return game.views().anyMatch(v -> predOrPreyEquip.test(game, v)
                                            && (game.getView(v.optionalId(Attributes.ATTACHED_TO).orElseThrow())
                                                    .controllerId().equals(predId)
                                                    || game.getView(v.optionalId(Attributes.ATTACHED_TO).orElseThrow())
                                                            .controllerId().equals(preyId)));
                                }))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

/**
     * Builds {@code Arms Dealer} ({@code 100090}): Brujah, 1L/1S/0B; +1 stealth action to search
     * library for a weapon and move it to hand (shuffle afterward).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder armsDealer(String id) {
        return AllyCardHelpers.allyBase(id, "Arms Dealer", "Mortal", 1, 1, 0, false, "Brujah", 0, 0,
                vampireOfClan("Brujah"), isReadyAndUnlocked())
                .gameAction(GameActionDefinitionBuilder.create(id + ":find_weapon")
                        .name("Arms Dealer: Search Library for Weapon")
                        .action(ActionDefinition.builder(id + ":find_weapon")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View ally = action.actingMinion();
                                    PlayerView ctrl = game.view().player(ally.controllerId());
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(w -> {
                                                w.moveTo(Region.HAND);
                                                ctrl.reconcile();
                                            });
                                    ctrl.shuffle(ctrl.library());
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> av.subject().map(s -> av.game().view().player(s.controllerId())
                                        .library().stream()
                                        .filter(c -> c.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.view().player(s.controllerId()).library().stream()
                                        .anyMatch(c -> c.optionalCard().flatMap(Card::weaponDefinition).isPresent())))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

/**
     * Builds {@code Asanbonsam Ghoul} ({@code 100103}): Tzimisce, 2 blood, 3L/2S/0B; +1 intercept
     * during directed actions; if it blocks a directed action, sets round 1 range to close.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder asanbonsamGhoul(String id) {
        AttributeEffect directedIntercept = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.INTERCEPT;
            }

            @Override
            public boolean test(View host) {
                return host != null && host.game().view().currentAction()
                        .map(ActionView::isDirected)
                        .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + 1), "+1 intercept from Asanbonsam Ghoul");
            }
        };
        return AllyCardHelpers.allyBase(id, "Asanbonsam Ghoul", "Ghoul", 3, 2, 0, false, "Tzimisce", 2, 0,
                vampireOfClan("Tzimisce"), readyWithBlood(2))
                .attributeEffect(directedIntercept)
                .combatEffect(CombatEffectDefinition.builder(id + ":set_close")
                        .duration(CombatEffectDuration.COMBAT)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                            boolean blockedDirected = combat.round() == 1
                                    && combat.isDefendingMinion(subId)
                                    && game.view().currentAction()
                                            .map(a -> a.isDirected()
                                                    && a.blockingMinion()
                                                            .map(b -> subId.equals(b.id()))
                                                            .orElse(false))
                                            .orElse(false);
                            if (blockedDirected) {
                                combat.setRangeBeforeDetermine(subId, CombatRange.CLOSE, null);
                            }
                        })));
    }

/**
     * Builds {@code Black Spiral Buddy} ({@code 100170}): Gangrel antitribu, 4 pool, 3L/1S/0B;
     * aggravated hand strikes; once each combat gets 1 limited additional strike; unlock phase
     * heal 1 life if below 3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blackSpiralBuddy(String id) {
        return AllyCardHelpers.allyBase(id, "Black Spiral Buddy", "Werewolf", 3, 1, 0, false, "Gangrel antitribu", 0, 4,
                vampireOfClan("Gangrel antitribu"), readyWithPool(4))
                .attributeEffect(CryptCardHelpers.aggravatedHandDamage())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_strike")
                        .name("Black Spiral Buddy: Gain Additional Strike (Limited)")
                        .combat(CombatEffectDefinition.builder(id + ":add_strike_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                                    combat.markCombatUsedAction(subId + ":" + id);
                                    if (combat.canGainLimitedAdditionalStrike(subId)) {
                                        combat.addLimitedAdditionalStrike(subId);
                                    }
                                })))
                        .assignable(isAlly())
                        .usable(allOf(isCombatant(), (game, s) -> game.view().currentCombat()
                                .map(c -> !c.hasCombatUsedAction(s.id() + ":" + id)
                                        && c.canGainLimitedAdditionalStrike(s.id()))
                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

private static GameActionDefinitionBuilder burnTorporVampireAction(String actionId, String name, int gainLife) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            StandardGameActions.burnPermanentToAshHeap(game, target);
                            if (gainLife > 0) {
                                View ally = action.actingMinion();
                                ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + gainLife);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> isVampire().test(av.game(), v)
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                        (game, s) -> game.views().anyMatch(v -> isVampire().test(game, v)
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)))
                .usable(StandardGameActions.inPlaySelfProviderUsable());
    }

/**
     * Builds {@code Cãoera} ({@code 102372}): Nosferatu, unique animal, 2 pool, 2L/2S/0B;
     * +1 stealth D action to steal 1 blood or life from another Methuselah's minion; +1 bleed for
     * each life above 2; 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder caoera(String id) {
        AttributeEffect lifeBleed = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                int extra = host != null ? Math.max(0, host.optionalInteger(Attributes.LIFE, 0) - 2) : 0;
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + extra), "Cãoera (+" + extra + " bleed)");
            }
        };
        return AllyCardHelpers.allyBase(id, "Cãoera", "Animal", 2, 2, 0, true, "Nosferatu", 0, 2,
                vampireOfClan("Nosferatu"), readyWithPool(2))
                .attributeEffect(lifeBleed)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(AllyCardHelpers.stealBloodOrLifeAction(id + ":steal", "Cãoera: Steal 1 Blood/Life (+1 Stealth)", true));
    }

/**
     * Builds {@code ECTU Operative} ({@code 102237}): 2 pool, 3L/1S/0B; 1R strike; 1 optional
     * maneuver each combat; D action to burn a vampire in torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ectuOperative(String id) {
        return AllyCardHelpers.allyBase(id, "ECTU Operative", "Mortal", 3, 1, 0, false, null, 0, 2,
                isMinion(), readyWithPool(2))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .gameAction(burnTorporVampireAction(id + ":burn_torpor", "ECTU Operative: Burn Torpor Vampire", 0));
    }

/**
     * Builds {@code Escaped Mental Patient} ({@code 100661}): Malkavian antitribu, 2 pool, 1L/1S/0B;
     * D enter combat; can strike hand strike +1 aggravated, burning himself at end of combat if resolved.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder escapedMentalPatient(String id) {
        return AllyCardHelpers.allyBase(id, "Escaped Mental Patient", "Mortal", 1, 1, 0, false, "Malkavian antitribu", 0, 2,
                vampireOfClan("Malkavian antitribu"), readyWithPool(2))
                .combatEffect(CombatEffectDefinition.builder(id + ":agg_strike")
                        .duration(CombatEffectDuration.COMBAT)
                        .strikeDefinition(StrikeDefinition.builder(id + ":agg_strike", StrikeKind.SPECIAL)
                                .allowedRanges(CLOSE_ONLY)
                                .bonusDamage(1)
                                .damageType(DamageType.AGGRAVATED)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (source != null) {
                                        source.set(Attributes.COUNTERS, 1);
                                    }
                                    if (opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    int dmg = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                                    if (dmg > 0) {
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                                .sourceKind(DamageSourceKind.MINION)
                                                .sourceEntityId(striker.id())
                                                .damageType(DamageType.AGGRAVATED)
                                                .initialAmount(dmg)
                                                .build());
                                    }
                                })
                                .build())
                        .onCombatEnd((game, combat, eff) -> {
                            if (eff.optionalInteger(Attributes.COUNTERS, 0) > 0) {
                                eff.subjectId().ifPresent(subId -> combat.recordPendingRegionChange(
                                        new PendingRegionChange(subId, Region.ASH_HEAP,
                                                RegionChangeCause.CARD_EFFECT)));
                            }
                        }))
                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0));
    }

/**
     * Builds {@code Felix "Fix" Hessian} ({@code 100719}): Giovanni, unique wraith, 2 pool,
     * 2L/1S/1B; +1 stealth D action costing 1 pool to burn a location.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder felixFixHessian(String id) {
        return AllyCardHelpers.allyBase(id, "Felix \"Fix\" Hessian", "Wraith", 2, 1, 1, true, "Giovanni", 0, 2,
                vampireOfClan("Giovanni"), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("Felix \"Fix\" Hessian: Burn Location (+1 Stealth, 1 Pool)")
                        .action(ActionDefinition.builder(id + ":burn_location")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.payPool(game,
                                            game.view().player(action.actingPlayerId()), 1);
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && isLocationView(v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), readyWithPool(1),
                                (game, s) -> game.views().anyMatch(v -> v.isInPlay() && isLocationView(v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

/**
     * Builds {@code Gargoyle Slave} ({@code 100808}): Tremere antitribu, 3 pool, 3L/2S/0B;
     * cannot use ranged weapons; prevent 1 damage each combat; if below 3 life, +1 stealth action
     * to gain 1 life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gargoyleSlave(String id) {
        return AllyCardHelpers.allyBase(id, "Gargoyle Slave", null, 3, 2, 0, false, "Tremere antitribu", 0, 3,
                vampireOfClan("Tremere antitribu"), readyWithPool(3))
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .forbidsStrike((game, combat, eff, striker, candidate) -> {
                            if (!eff.subjectId().map(striker.id()::equals).orElse(false)) {
                                return Optional.empty();
                            }
                            UUID wId = candidate.weaponCardId();
                            if (wId != null && game.hasView(wId)) {
                                boolean ranged = game.getView(wId).optionalCard()
                                        .flatMap(Card::weaponDefinition)
                                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                                        .orElse(false);
                                if (ranged) {
                                    return Optional.of("Gargoyle Slave cannot use ranged weapons");
                                }
                            }
                            return Optional.empty();
                        })
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":heal")
                        .name("Gargoyle Slave: Gain 1 Life (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":heal")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View ally = action.actingMinion();
                                    int life = ally.optionalInteger(Attributes.LIFE, 0);
                                    if (life < 3) {
                                        ally.set(Attributes.LIFE, life + 1);
                                    }
                                }))
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> s.optionalInteger(Attributes.LIFE, 0) < 3))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

/**
     * Builds {@code Gregory Winter} ({@code 100855}): Unique ghoul, 2 pool, 4L/1S/1B; +1 stealth D
     * action to steal 1 blood (becoming life) from another Methuselah's vampire; D action to burn a
     * vampire in torpor for +2 life; unlock phase burn 1 life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gregoryWinter(String id) {
        return AllyCardHelpers.allyBase(id, "Gregory Winter", "Ghoul", 4, 1, 1, true, null, 0, 2,
                isMinion(), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(id + ":steal_blood")
                        .name("Gregory Winter: Steal 1 Blood (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":steal_blood")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View ally = action.actingMinion();
                                    action.targetMinion().ifPresent(target -> {
                                            int cur = target.optionalInteger(Attributes.BLOOD, 0);
                                            if (cur > 0) {
                                                target.set(Attributes.BLOOD, cur - 1);
                                                ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                            }
                                        });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> isVampire().test(av.game(), v)
                                                && !s.controllerId().equals(v.controllerId())
                                                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isVampire().test(game, v)
                                        && !s.controllerId().equals(v.controllerId())
                                        && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(burnTorporVampireAction(id + ":burn_torpor", "Gregory Winter: Burn Torpor Vampire (+2 Life)", 2))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":decay")
                        .name("Gregory Winter: Unlock Phase Burn 1 Life")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ally -> ally.isInPlay() && !ally.isContested())
                                .ifPresent(ally -> {
                                    int rem = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
                                    ally.set(Attributes.LIFE, rem);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ally);
                                    }
                                })));
    }

/**
     * Builds {@code Gypsies} ({@code 100875}): Gangrel, unique, banned, 3 pool, 1L/1S/1B;
     * +1 stealth on each of their actions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gypsies(String id) {
        return AllyCardHelpers.allyBase(id, "Gypsies", "Mortal", 1, 1, 1, true, "Gangrel", 0, 3,
                vampireOfClan("Gangrel"), readyWithPool(3))
                .banned()
                .attributeEffect(Attributes.STEALTH, 1);
    }

/**
     * Builds {@code Harzomatuili} ({@code 100890}): Cardinal or Regent, unique werewolf, 5 pool,
     * 4L/2S/0B; 1 maneuver/combat; aggravated hand strikes; once per directed action burn 1 life
     * for +1 intercept; unlock phase heal 1 life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder harzomatuili(String id) {
        return AllyCardHelpers.allyBase(id, "Harzomatuili", "Werewolf", 4, 2, 0, true, null, 0, 5,
                vampireWithTitle(Title.CARDINAL, Title.REGENT), readyWithPool(5))
                .attributeEffect(CryptCardHelpers.aggravatedHandDamage())
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Harzomatuili: Burn 1 Life for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Harzomatuili")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(ally -> {
                                    int rem = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
                                    ally.set(Attributes.LIFE, rem);
                                    action.set(Attributes.COUNTERS, 1);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ally);
                                    }
                                })))
                        .assignable(isAlly())
                        .usable(allOf(isAlly(), isBlockingMinion(),
                                (game, s) -> s.optionalInteger(Attributes.LIFE, 0) >= 1
                                        && game.view().currentAction()
                                                .map(a -> a.isDirected() && a.optionalInteger(Attributes.COUNTERS, 0) == 0)
                                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

/**
     * Builds {@code Impundulu} ({@code 100966}): Unique demon, 3 blood, 1L/1S/0B; Flight, 1
     * maneuver/combat, 1R strike, +1 stealth D action to steal 1 blood or life from a minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder impundulu(String id) {
        return AllyCardHelpers.allyBase(id, "Impundulu", "Demon", 1, 1, 0, true, null, 3, 0,
                isVampire(), readyWithBlood(3))
                .disciplines("fli")
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .gameAction(AllyCardHelpers.stealBloodOrLifeAction(id + ":steal", "Impundulu: Steal 1 Blood/Life (+1 Stealth)", false));
    }

private static boolean isEquipmentView(View v) {
        return v.optionalCard()
                .map(c -> c.get(Card.TYPE))
                .map(t -> t != null && t.contains("Equipment"))
                .orElse(false);
    }

private static boolean isLocationView(View v) {
        return v.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.LOCATION)))
                .orElse(false);
    }

private static boolean isMasterDisciplineCard(View v) {
        return v.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.DISCIPLINE_MASTER)))
                .orElse(false);
    }

/**
     * Builds {@code Leonardo, Mortician} ({@code 101094}): Giovanni, unique mortal, 1 pool,
     * 2L/1S/0B; +1 stealth action to add 1 blood to a ready vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder leonardoMortician(String id) {
        return AllyCardHelpers.allyBase(id, "Leonardo, Mortician", "Mortal", 2, 1, 0, true, "Giovanni", 0, 1,
                vampireOfClan("Giovanni"), readyWithPool(1))
                .gameAction(addBloodToVampireAction(id + ":add_blood",
                        "Leonardo, Mortician: Add 1 Blood to Ready Vampire (+1 Stealth)", 1, false));
    }

/**
     * Builds {@code Mehemet of the Ahl-i-Batin} ({@code 101194}): Unique mage, 3 pool, 2L/0S/0B;
     * 2R strike; D action to burn 1 blood and a Master: Discipline card on a vampire controlled by prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mehemetAhlIBatin(String id) {
        return AllyCardHelpers.allyBase(id, "Mehemet of the Ahl-i-Batin", "Mage", 2, 0, 0, true, null, 0, 3,
                isMinion(), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, false, null))
                .gameAction(GameActionDefinitionBuilder.create(id + ":strip_disc")
                        .name("Mehemet: Burn 1 Blood and Master Discipline on Prey Vampire")
                        .action(ActionDefinition.builder(id + ":strip_disc")
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(disc -> {
                                            View vamp = disc.optionalId(Attributes.ATTACHED_TO)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .orElse(null);
                                            StandardGameActions.burnPermanentToAshHeap(game, disc);
                                            if (vamp != null) {
                                                int blood = vamp.optionalInteger(Attributes.BLOOD, 0);
                                                if (blood > 0) {
                                                    vamp.set(Attributes.BLOOD, blood - 1);
                                                }
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject().map(s -> {
                                    UUID preyId = av.game().view().player(s.controllerId()).prey().id();
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && isMasterDisciplineCard(v))
                                            .filter(v -> v.optionalId(Attributes.ATTACHED_TO)
                                                    .filter(av.game()::hasView)
                                                    .map(av.game()::getView)
                                                    .map(emp -> isVampire().test(av.game(), emp)
                                                            && preyId.equals(emp.controllerId()))
                                                    .orElse(false))
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> {
                                    UUID preyId = game.view().player(s.controllerId()).prey().id();
                                    return game.views().anyMatch(v -> v.isInPlay() && isMasterDisciplineCard(v)
                                            && v.optionalId(Attributes.ATTACHED_TO)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .map(emp -> isVampire().test(game, emp)
                                                            && preyId.equals(emp.controllerId()))
                                                    .orElse(false));
                                }))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

/**
     * Builds {@code Muddled Vampire Hunter} ({@code 101250}): Malkavian, unique mortal, 2 pool,
     * 1L/4S/0B; strikes with first strike; D action to enter combat with another Methuselah's vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder muddledVampireHunter(String id) {
        return AllyCardHelpers.allyBase(id, "Muddled Vampire Hunter", "Mortal", 1, 4, 0, true, "Malkavian", 0, 2,
                vampireOfClan("Malkavian"), readyWithPool(2))
                .combatEffect(CombatEffectDefinition.builder(id + ":first_strike")
                        .duration(CombatEffectDuration.COMBAT)
                        .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL))
                .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0));
    }

/**
     * Builds {@code Order of Hermes Cabal} ({@code 101329}): Unique mage, 4 pool, 2L/0S/1B;
     * 1R aggravated strike; D action to enter combat with any Tremere controlled by another Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder orderOfHermesCabal(String id) {
        return AllyCardHelpers.allyBase(id, "Order of Hermes Cabal", "Mage", 2, 0, 1, true, null, 0, 4,
                isMinion(), readyWithPool(4))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.AGGRAVATED, false, null))
                .gameAction(StandardGameActions.allyEnterCombatAction(true, hasClan("Tremere"), 0, 0));
    }

/**
     * Builds {@code Outcast Mage} ({@code 101337}): Tremere, 3 pool, 2L/0S/1B; 2R strike;
     * 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder outcastMage(String id) {
        return AllyCardHelpers.allyBase(id, "Outcast Mage", "Mage", 2, 0, 1, false, "Tremere", 0, 3,
                vampireOfClan("Tremere"), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, true, null));
    }

/**
     * Builds {@code Political Antagonist} ({@code 101412}): Ventrue antitribu, 2 pool, 1L/1S/1B;
     * during a political action, lock to give a Ventrue antitribu +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder politicalAntagonist(String id) {
        return AllyCardHelpers.allyBase(id, "Political Antagonist", "Mortal", 1, 1, 1, false, "Ventrue antitribu", 0, 2,
                vampireOfClan("Ventrue antitribu"), readyWithPool(2))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Political Antagonist: Lock for Ventrue antitribu +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Political Antagonist"))
                        .assignable(vampireOfClan("Ventrue antitribu"))
                        .usable(allOf(vampireOfClan("Ventrue antitribu"), isBlockingMinion(),
                                (game, s) -> game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.POLITICAL
                                                || a.definition().referendumDefinitionId().isPresent())
                                        .orElse(false)))
                        .usable(AllyCardHelpers.providerSameControllerAsSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(ally -> ally.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code Procurer} ({@code 101491}): 2 blood, Ghoul, 1L/1S/0B; +2 stealth action to
     * move 1 blood from the blood bank to a ready vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder procurer(String id) {
        return AllyCardHelpers.allyBase(id, "Procurer", "Ghoul", 1, 1, 0, false, null, 2, 0,
                isVampire(), readyWithBlood(2))
                .gameAction(addBloodToVampireAction(id + ":add_blood",
                        "Procurer: Add 1 Blood to Controlled Vampire (+2 Stealth)", 2, true));
    }

/**
     * Builds {@code Qetu the Evil Doer} ({@code 101527}): Ministry, unique mummy, 3 pool, 3L/1S/2B;
     * 1 optional press to end combat each combat; if burned, shuffle her into her owner's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder qetuTheEvilDoer(String id) {
        return AllyCardHelpers.allyBase(id, "Qetu the Evil Doer", "Mummy", 3, 1, 2, true, "Ministry", 0, 3,
                vampireOfClan("Ministry"), readyWithPool(3))
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.END)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":shuffle_on_burn")
                        .name("Qetu the Evil Doer: Shuffle Into Library When Burned")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> {
                            if (context.toRegion().orElse(null) != Region.ASH_HEAP) {
                                return;
                            }
                            trigger.source(game).ifPresent(qetu -> LibraryCardSupport.shuffleIntoOwnerLibrary(game, qetu));
                        }));
    }

/**
     * Builds {@code The Bruisers} ({@code 100259}): Brujah antitribu, unique, 3 pool, 2L/2S/0B;
     * D action to burn a location controlled by your prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theBruisers(String id) {
        return AllyCardHelpers.allyBase(id, "The Bruisers", "Mortal", 2, 2, 0, true, "Brujah antitribu", 0, 3,
                vampireOfClan("Brujah antitribu"), readyWithPool(3))
                .gameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("The Bruisers: Burn Prey Location")
                        .action(ActionDefinition.builder(id + ":burn_location")
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject().map(s -> {
                                    UUID preyId = av.game().view().player(s.controllerId()).prey().id();
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && isLocationView(v)
                                                    && preyId.equals(v.controllerId()))
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                                (game, s) -> {
                                    UUID preyId = game.view().player(s.controllerId()).prey().id();
                                    return game.views().anyMatch(v -> v.isInPlay() && isLocationView(v)
                                            && preyId.equals(v.controllerId()));
                                }))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }
}
