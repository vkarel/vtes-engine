package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.AllyRetainerFactories;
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
 * First shard of standard Ally and Retainer library card registrations (parts 1-3).
 */
final class StandardCardsAlliesAndRetainersPart1 {

        private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
                        StandardCardsAlliesAndRetainersPart1::registerPart1,
                        StandardCardsAlliesAndRetainersPart1::registerPart2,
                        StandardCardsAlliesAndRetainersPart1::registerPart3);

        private StandardCardsAlliesAndRetainersPart1() {
        }

        /**
         * Registers the first half of standard Ally and Retainer cards.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                StandardCards.runRegistrars(cards, PARTS);
        }

        private static void registerPart1(Map<String, Card> cards) {
                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102217")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100014")
                                .name("Abyssal Hunter")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102286")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100033")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100039")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100042")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100044")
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
                                                .assignable(vampireOfClan("Giovanni"))
                                                .usable(readyWithPool(3))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100051")
                                .name("Ananasi Vampirephile")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100080")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.arcanumInvestigator("100083"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.armsDealer("100090"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.asanbonsamGhoul("100103"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100160")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.blackSpiralBuddy("100170"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102293")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100254")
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
                                                .assignable(vampireOfClan("Giovanni"))
                                                .usable(readyWithPool(3))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100276")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100286")
                                .name("Camarilla Vitae Slave")
                                .type("Retainer")
                                .clan("Lasombra")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Lasombra"))
                                                .usable(readyWithBlood(2))));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100298")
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
                                                .usable(readyWithPool(2))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100331")
                                .name("Charigger, The Axe")
                                .type("Retainer")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Giovanni"))
                                                .usable(isReadyAndUnlocked())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100335")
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
                                                .assignable(vampireOfClan("Tremere"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100338")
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
                                                .assignable(vampireOfClan("Malkavian"))
                                                .usable(readyWithPool(1))));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102234")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.corpseBalloon("100427"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.corpseMinion("100428"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100429")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100434")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100475")
                                .name("Cry Wolf")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100476")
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
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("100476:cancel_block")
                                                .name("Crypt's Sons: Burn 1 Life to Cancel Block")
                                                .use()
                                                .assignable(vampireOfSect(Sect.ANARCH))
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100484")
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
                                                .assignable(vampireOfClan("Baali"))
                                                .usable(isReadyAndUnlocked())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102235")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100500")
                                .name("Dauntain Black Magician")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100536")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100568")
                                .name("Dog Pack")
                                .type("Retainer")
                                .subtype("Animal")
                                .life(1)
                                .clan("Gangrel")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .actionKind(ActionKind.EMPLOY)
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 2, 1,
                                                                                                null)))
                                                .assignable(vampireOfClan("Gangrel"))
                                                .usable(readyWithPool(2))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102220")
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
                                                .assignable(vampireOfClan("Gangrel"))
                                                .usable(readyWithPool(2))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100579")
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
                                                .assignable(vampireOfClan("Kiasyd"))
                                                .usable(isReadyAndUnlocked())
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102317")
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
                                                .assignable(allOf(vampireWith("ani"), hasPath("Caine")))
                                                .usable(readyWithBlood(1))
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
                                                .assignable(allOf(vampireWithSuperior("ani"), hasPath("Caine")))
                                                .usable(readyWithBlood(1))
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100593")
                                .name("Duma Rafiki")
                                .type("Retainer")
                                .clan("Akunanse")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Akunanse"))
                                                .usable(readyWithBlood(1))));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.ectuOperative("102237"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100607")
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
        }

        private static void registerPart2(Map<String, Card> cards) {
                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.elephantGuardian("100626"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100634")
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
                                                .assignable(vampireOfClan("Harbinger of Skulls"))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.escapedMentalPatient("100661"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.faithfulServant("100692"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.felixFixHessian("100719"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102249")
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
                                                .assignable(allOf(vampireWith("ani"), hasClan("Ravnos")))
                                                .usable(isReadyAndUnlocked()))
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
                                                .assignable(allOf(vampireWithSuperior("ani"), hasClan("Ravnos")))
                                                .usable(isReadyAndUnlocked()))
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102322")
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
                                                .usable(readyWithPool(1))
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100776")
                                .name("Fortune Teller")
                                .type("Retainer")
                                .clan("Ravnos")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ravnos"))
                                                .usable(readyWithBlood(1))));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102324")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.gargoyleSlave("100808"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100817")
                                .name("Ghoul Escort")
                                .type("Retainer")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(isReadyAndUnlocked())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100818")
                                .name("Ghoul Messenger")
                                .type("Retainer")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.LAIBON))
                                                .usable(isReadyAndUnlocked())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100819")
                                .name("Ghoul Retainer")
                                .type("Retainer")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(readyWithPool(2))));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100821")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100823")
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
                                                .assignable(vampireOfClan("Giovanni"))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100832")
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
                                                .assignable(vampireOfClan("Giovanni"))
                                                .usable(readyWithBlood(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.giuseppeGravedigger("100833"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100844")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102326")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.gregoryWinter("100855"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100858")
                                .name("Grey Thorne")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100867")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.gypsies("100875"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.harzomatuili("100890"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.hatchTheViper("100891"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102327")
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
                                                .usable(readyWithPool(1))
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
                                                .usable(isReadyAndUnlocked())
                                                .usable(StandardGameActions.inPlaySelfProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100911")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100912")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100914")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100929")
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
                                                .assignable(vampireOfClan("Ahrimane"))
                                                .usable(readyWithPool(4))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100932")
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
                                                .assignable(vampireWith("pro"))
                                                .usable(isReadyAndUnlocked())
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 2,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(vampireWithSuperior("pro"))
                                                .usable(isReadyAndUnlocked())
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100956")
                                .name("Ilomba")
                                .type("Retainer")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.LAIBON))
                                                .usable(isReadyAndUnlocked())));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.impundulu("100966"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100978")
                                .name("Infernal Familiar")
                                .type("Retainer")
                                .disciplines("tha")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tha"))
                                                .usable(readyWithBlood(2))));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100981")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100983")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101015")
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
                                                .usable(isReadyAndUnlocked())));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.jackal("101017"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.jackieTherman("101018"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101047")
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
        }

        private static void registerPart3(Map<String, Card> cards) {
                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.leonardoMortician("101094"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101129")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.malajitChandramouli("101148"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.marijavaGhoul("101164"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101165")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101182")
                                .name("Masquer")
                                .type("Retainer")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(readyWithBlood(1))));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.mehemetAhlIBatin("101194"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101197")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102239")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101231")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101249")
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
                                                .usable(isReadyAndUnlocked())));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.muddledVampireHunter("101250"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101254")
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
                                                .assignable(vampireWith("ani"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 2,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(vampireWithSuperior("ani"))
                                                .usable(readyWithBlood(1))));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101261")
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
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101264")
                                .name("Nar-Sheptha")
                                .type("Retainer")
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Banu Haqim"))
                                                .usable(readyWithPool(1))));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101270")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101272")
                                .name("Nephandus")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101273")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101293")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101317")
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
                                                .assignable(vampireOfClan("Ahrimane"))
                                                .usable(readyWithPool(3))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.omaelKuman("101320"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.orderOfHermesCabal("101329"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101333")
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
                                                .usable(readyWithPool(3))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 1)));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.outcastMage("101337"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101340")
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
                                                .assignable(vampireWith("ani"))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 1, 2,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(vampireWithSuperior("ani"))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101411")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.politicalAntagonist("101412"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101419")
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
                                                .assignable(vampireOfClan("Tremere"))
                                                .usable(readyWithPool(2))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101484")
                                .name("Priestess of Sekhmet")
                                .type("Retainer")
                                .clan("Ministry")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ministry"))
                                                .usable(readyWithBlood(1))));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.procurer("101491"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101519")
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
                                                .assignable(vampireWith("nec"))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false, 2,
                                                                null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.qetuTheEvilDoer("101527"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101537")
                                .name("Rafastio Ghoul")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(1)
                                .poolCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                .assignable(isMinion())
                                                .usable(readyWithPool(3))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101545")
                                .name("Raptor")
                                .type("Retainer")
                                .subtype("Animal")
                                .life(1)
                                .disciplines("ani")
                                .bloodCost(2)
                                .attributeEffect(Attributes.INTERCEPT, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .actionKind(ActionKind.EMPLOY)
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 2, 0, 1,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR)))
                                                .assignable(vampireWith("ani"))
                                                .usable(readyWithBlood(2))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .actionKind(ActionKind.EMPLOY)
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 2, 0, 1,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(vampireWithSuperior("ani"))
                                                .usable(readyWithBlood(2))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101550")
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
                                                .assignable(vampireWith("ani"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 2,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(vampireWithSuperior("ani"))
                                                .usable(readyWithBlood(1))));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.razorBat("101556"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101563")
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
                                                .assignable(vampireWith("thn"))
                                                .usable(isReadyAndUnlocked())
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitVariableBloodAllyActionDefinition(
                                                                false, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                .argument(StandardGameActions
                                                                .variableBloodCostArgument(Attributes.AMOUNT, 0))
                                                .assignable(vampireWithSuperior("thn"))
                                                .usable(isReadyAndUnlocked())
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101576")
                                .name("Redcap Wilder")
                                .type("Retainer")
                                .disciplines("myt")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("myt"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("myt"))
                                                .usable(readyWithBlood(2))));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101600")
                                .name("Remnant of the Endless Storm")
                                .type("Ally")
                                .life(5)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .poolCost(6)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 6, false))
                                                .assignable(vampireWithTitle(Title.MAGAJI))
                                                .usable(readyWithPool(6))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.renegadeGarou("101602"));
        }

}
