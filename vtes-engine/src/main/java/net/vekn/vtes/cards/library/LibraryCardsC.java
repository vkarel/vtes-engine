package net.vekn.vtes.cards.library;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.ActionCardFactories;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionWave16Factories;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllocationArgument;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.CombatCardFactories;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatUtilityFactories;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave23Factories;
import net.vekn.vtes.effects.CombatWave25Factories;
import net.vekn.vtes.effects.CombatWave9Factories;
import net.vekn.vtes.effects.CostModifier.CostDelta;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.EquipmentActionWave14Factories;
import net.vekn.vtes.effects.EquipmentCardFactories;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.MasterCardFactories;
import net.vekn.vtes.effects.MasterWave12Factories;
import net.vekn.vtes.effects.MasterWave17Factories;
import net.vekn.vtes.effects.MasterWave21Factories;
import net.vekn.vtes.effects.ModifierReactionFactories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.ModifierReactionWave18Factories;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.PendingRegionChange;
import net.vekn.vtes.effects.PoliticalCardFactories;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.ReactionWave25Factories;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.RetainerWave25Factories;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerPriority;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.controlledNonCamarillaVampireIds;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasAttachedCardId;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasEquippableLibraryEquipment;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.makeTheMisereAction;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.resolveMagicOfTheSmith;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.resolvePreternaturalStrength;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.validateMagicOfTheSmithTarget;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.armBlackThroneForContract;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.isControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.lockAndTickDreamsOfTheSphinx;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.oldestReadyBrujahIds;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.referendumChoosesControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.smilingJackPaidThisTurn;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.*;
import static net.vekn.vtes.effects.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.StandardGameActions.anyOpponentPlayerTargetArgument;
import static net.vekn.vtes.effects.StandardGameActions.gainActingPlayerPool;
import static net.vekn.vtes.effects.StandardGameActions.gainBlood;
import static net.vekn.vtes.effects.StandardGameActions.resolveBleedAction;
import static net.vekn.vtes.effects.StandardGameActions.uncontrolledVampireTargetValidator;
import static net.vekn.vtes.effects.StandardGameActions.youngerUncontrolledVampireTargetValidator;

/**
 * Library cards sorted C (ignoring leading "The ").
 */
public final class LibraryCardsC {

    private LibraryCardsC() {
    }

    /**
     * Registers part 1 of LibraryCardsC (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, MasterCardFactories.cadet("100275"));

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

        add(cards, MasterWave17Factories.cairoIntlAirport("100277"));

        add(cards, ActionCardFactories.theCall("100278"));

        add(cards, CardBuilder.create("100279")
                        .name("Call of the Hungry Dead")
                        .type("Action Modifier")
                        .disciplines("nec")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .conditionalDelta(
                                                Attributes.INTERCEPT,
                                                -1,
                                                "-1 intercept from Call of the Hungry Dead",
                                                StandardGameActions.currentBlockAttemptActive()))
                                .assignable(vampireWith("nec"))
                                .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> {
                                            action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, 1));
                                            StandardGameActions.failCurrentBlockOnAttach().accept(game, action, effect);
                                        })
                                        .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                                .assignable(vampireWithSuperior("nec"))
                                .usable(allOf(
                                        isReady(),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        hasBlockingMinion(),
                                        (game, subject) -> subject != null
                                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1))));

        add(cards, CardBuilder.create("100280")
                                        .name("Call the Great Beast")
                                        .type("Action")
                                        .clan("Baali")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Baali"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CombatCardFactories.callTheLamprey("100281"));

        add(cards, CombatWave19Factories.callTheWildHunt("100282"));

        add(cards, ModifierReactionWave11Factories.camaraderie("100283"));

        add(cards, MasterWave17Factories.camarillaConclave("102269"));

        add(cards, PoliticalWave22Factories.camarillaExemplary("100284"));

        add(cards, PoliticalWave22Factories.camarillaThreat("100285"));

        add(cards, RetainerWave25Factories.camarillaVitaeSlave("100286"));

        add(cards, CardBuilder.create("102270")
                        .name("Camarilla's Iron Fist")
                        .type("Political Action")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                                .entityTypes(EntityType.PLAYER)
                                                .candidates(av -> av.game().view().players().stream()
                                                        .filter(p -> !p.isOusted())
                                                        .map(PlayerView::id)
                                                        .toList())
                                                .selections(1, 1)
                                                .build())
                                        .term(AllocationArgument.builder(Attributes.ALLOCATIONS)
                                                .targetEntityTypes(EntityType.PLAYER)
                                                .candidates(av -> {
                                                    UUID chosen = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                                                    return av.game().view().players().stream()
                                                            .filter(p -> !p.isOusted())
                                                            .map(PlayerView::id)
                                                            .filter(pid -> !pid.equals(chosen))
                                                            .toList();
                                                })
                                                .exactTotal(5)
                                                .minTargets(2)
                                                .minPerTarget(1)
                                                .unit("pool")
                                                .build())
                                        .resolvePassed((game, ref) -> {
                                            StandardGameActions.resolvePoolBurnAllocations(game, ref);
                                            ref.optionalId(Attributes.TARGET_PLAYER).ifPresent(pid -> {
                                                PlayerView p = game.view().player(pid);
                                                if (!p.isOusted()) {
                                                    p.set(Attributes.POOL, p.pool() + 1);
                                                }
                                            });
                                        }))
                                .assignable(allOf(vampireOfSect(Sect.CAMARILLA), isTitled()))
                                .usable(allOf(readyWithBlood(1), hasAtLeastActivePlayers(3)))));

        add(cards, EquipmentCardFactories.cameraPhone("100287"));

        add(cards, CardBuilder.create("100288")
                                        .name("Campground Hunting Ground")
                                        .type("Master")
                                        .clan("Gangrel antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Gangrel antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, PoliticalWave13Factories.cantTakeItWithYou("100289"));

        add(cards, CardBuilder.create("100290")
                        .name("Canine Horde")
                        .type("Combat")
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100290:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "100290:inf",
                                                StrikeKind.SPECIAL,
                                                1,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false)))
                                .assignable(vampireWith("ani"))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100290:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("100290:sup", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .firstStrike(true)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                                        return;
                                                    }
                                                    UUID opponentId = combat.opposingMinionId(striker.id());
                                                    source.optionalId(Attributes.TARGET_CARD)
                                                            .filter(game::hasView)
                                                            .map(game::getView)
                                                            .filter(equip -> equip.isInPlay()
                                                                    && !equip.isContested()
                                                                    && opponentId.equals(
                                                                            equip.optionalId(Attributes.ATTACHED_TO)
                                                                                    .orElse(null))
                                                                    && equip.optionalCard()
                                                                            .map(c -> "Equipment".equals(c.get(Card.TYPE)))
                                                                            .orElse(false))
                                                            .ifPresent(equip -> {
                                                                StandardGameActions.burnPermanentToAshHeap(game, equip);
                                                                String equipName = equip.optionalCard()
                                                                        .map(c -> c.get(Card.NAME))
                                                                        .orElse("equipment");
                                                                combat.recordCombatLog("STRIKE", striker.id(),
                                                                        "Canine Horde destroys " + equipName);
                                                            });
                                                })
                                                .build()))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.IN_PLAY)
                                        .candidates(av -> av.subject()
                                                .map(s -> LibraryCombatHelpers.opposingCombatantEquipment(av.game(), s))
                                                .orElse(List.of()))
                                        .build())
                                .assignable(vampireWithSuperior("ani"))
                                .usable((game, subject) -> !LibraryCombatHelpers.opposingCombatantEquipment(game, subject)
                                        .isEmpty())
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100291")
                        .name("Canopic Jar")
                        .type("Equipment")
                        .disciplines("ser")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWith("ser"))
                                .usable(isReadyAndUnlocked()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWithSuperior("ser"))
                                .usable(isReadyAndUnlocked())));

        add(cards, AllyRetainerFactories.caoera("102372"));

        add(cards, CardBuilder.create("100292")
                                        .name("Capitalist")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, false, true)));

        add(cards, CardBuilder.create("102298")
                                        .name("Cappadocian Crypt")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Hecata")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(allOf(isReady(), hasClan("Hecata"))))));

        add(cards, ModifierReactionWave18Factories.carBomb("100293"));

        add(cards, CardBuilder.create("100294")
                        .name("Cardinal Benediction")
                        .type("Political Action")
                        .attributeEffect(Attributes.TITLE, Title.CARDINAL)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .onStart((game, referendum) -> referendum.restrictVoterSects(Sect.SABBAT))
                                        .term(StandardGameActions.cardinalBenedictionTargetArgument())
                                        .resolvePassed(StandardGameActions::resolveCardinalBenediction))
                                .assignable(vampireOfSect(Sect.SABBAT))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> game != null && game.views().anyMatch(v ->
                                                v.optionalEnum(Attributes.REGION, net.vekn.vtes.enums.Region.class, null)
                                                        == net.vekn.vtes.enums.Region.READY
                                                        && !v.isContested()
                                                        && isVampire().test(game, v)
                                                        && hasSect(Sect.SABBAT).test(game, v)
                                                        && v.integerValue(Attributes.CAPACITY, 0).value() >= 7)))));

        add(cards, ReactionWave24Factories.cardinalSinFailureOfMission("100295"));

        add(cards, ReactionWave24Factories.cardinalSinInsubordination("100296"));

        add(cards, CardBuilder.create("100297")
                                        .name("Carfax Abbey")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        2,
                                                        controlsMinionMatching(
                                                                        allOf(isReady(), isVampire(), hasSect(Sect.ANARCH)))))
                                        .providedGameAction(StandardGameActions.carfaxAbbeyGainBlood()));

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
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, MasterCardFactories.carnivale("100299"));

        add(cards, ActionWave20Factories.carrionCoffin("100300"));

        add(cards, CardBuilder.create("100301")
                        .name("Carrion Crows")
                        .type("Combat")
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .onStrikeResolve((game, combat, effect) -> effect.subjectId().ifPresent(subjectId -> {
                                            if (!combat.isCombatant(subjectId)) {
                                                return;
                                            }
                                            combat.addPendingDamagePacket(DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(combat.opposingMinionId(subjectId))
                                                    .sourceKind(DamageSourceKind.CARD)
                                                    .sourceEntityId(effect.id())
                                                    .sourceCardId("100301")
                                                    .damageType(DamageType.NORMAL)
                                                    .initialAmount(1)
                                                    .build());
                                        })))
                                .assignable(vampireWith("ani"))
                                .usable(notPlayedCombatCardInCombat("100301")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .onStrikeResolve((game, combat, effect) -> effect.subjectId().ifPresent(subjectId -> {
                                            if (!combat.isCombatant(subjectId)) {
                                                return;
                                            }
                                            combat.addPendingDamagePacket(DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(combat.opposingMinionId(subjectId))
                                                    .sourceKind(DamageSourceKind.CARD)
                                                    .sourceEntityId(effect.id())
                                                    .sourceCardId("100301")
                                                    .damageType(DamageType.NORMAL)
                                                    .initialAmount(2)
                                                    .build());
                                        })))
                                .assignable(vampireWithSuperior("ani"))
                                .usable(notPlayedCombatCardInCombat("100301"))));

        add(cards, MasterWave17Factories.carthageRemembered("100302"));

        add(cards, CardBuilder.create("100303")
                                        .name("Carver's Meat Packing and Storage")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100303:add_blood")
                                                        .name("Carver's Meat Packing: Add X Blood")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.MASTER),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject instanceof PlayerView player
                                                                        && player.id().equals(provider.controllerId())
                                                                        && game.views().anyMatch(v -> v.optionalInteger(
                                                                                        Attributes.HOSTAGE_COUNTERS, 0) > 0)
                                                                        && game.views().anyMatch(v -> player.id().equals(
                                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                        && v.optionalEnum(Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                        && isVampire().test(game, v)))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                Game g = av.game();
                                                                                UUID ctrlId = av.controllerId();
                                                                                return g.views()
                                                                                                .filter(v -> ctrlId.equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null))
                                                                                                                && v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.READY
                                                                                                                && isVampire().test(
                                                                                                                                g,
                                                                                                                                v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                int hostageVamps = (int) game.views()
                                                                                                .filter(v -> v.optionalInteger(
                                                                                                                Attributes.HOSTAGE_COUNTERS,
                                                                                                                0) > 0)
                                                                                                .count();
                                                                                if (hostageVamps <= 0
                                                                                                || provider.optionalBoolean(
                                                                                                                Attributes.LOCKED,
                                                                                                                false)) {
                                                                                        return;
                                                                                }
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                StandardGameActions.gainBloodCapped(target,
                                                                                                hostageVamps);
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100303:burn_hostage")
                                                        .name("Carver's Meat Packing: Burn 2 Blood to Clear Hostage Counters")
                                                        .use()
                                                        .assignable(isVampire())
                                                        .usable(allOf(
                                                                        inPhase(Phase.UNLOCK),
                                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                                        isReady(),
                                                                        canPayBlood(2),
                                                                        (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && game.views().anyMatch(v -> v.optionalInteger(
                                                                                        Attributes.HOSTAGE_COUNTERS, 0) > 0))
                                                        .variableBloodCost((game, av) -> 2)
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.TORPOR)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalInteger(
                                                                                                        Attributes.HOSTAGE_COUNTERS,
                                                                                                        0) > 0)
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.subject().ifPresent(
                                                                                s -> StandardGameActions.payBlood(s, 2));
                                                                View target = game.getView(actionView
                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                target.set(Attributes.HOSTAGE_COUNTERS, (String) null);
                                                                game.reconcile();
                                                        }))
                                        .trigger(TriggerDefinitionBuilder.create("100303:hostage_on_torpor")
                                                        .name("Carver's Meat Packing: Place Hostage Counter")
                                                        .onMinionEnterTorpor()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> {
                                                                UUID minionId = context.subjectId();
                                                                if (minionId == null || !game.hasView(minionId)) {
                                                                        return;
                                                                }
                                                                View minion = game.getView(minionId);
                                                                if (isVampire().test(game, minion)
                                                                                && minion.integerValue(Attributes.CAPACITY, 0)
                                                                                                .value() <= 3) {
                                                                        minion.set(Attributes.HOSTAGE_COUNTERS,
                                                                                        minion.optionalInteger(
                                                                                                        Attributes.HOSTAGE_COUNTERS,
                                                                                                        0) + 1);
                                                                }
                                                        }))
                                        .trigger(TriggerDefinitionBuilder.create("100303:clear_hostages")
                                                        .name("Carver's Meat Packing: Clear Hostage Counters")
                                                        .onCardLeavePlay()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(true)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> game.views()
                                                                        .filter(v -> v.optionalInteger(
                                                                                        Attributes.HOSTAGE_COUNTERS, 0) > 0)
                                                                        .forEach(v -> v.set(Attributes.HOSTAGE_COUNTERS,
                                                                                        (String) null)))));

        add(cards, CombatWave19Factories.caselessRounds("100304"));

        add(cards, ActionWave16Factories.catBurglary("100305"));

        add(cards, CardBuilder.create("100306")
                        .name("Catacombs")
                        .type("Equipment")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isVampire())
                                .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("100307")
                        .name("Catatonic Fear")
                        .type("Combat")
                        .disciplines("pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100307:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("100307:inf", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("pre"))
                                .usable(canPayBlood(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100307:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .onAttach((game, combat, effect) -> effect.set(Attributes.COMBAT_ROUND, combat.round()))
                                        .strikeDefinition(StrikeDefinition.builder("100307:sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() != StrikeKind.DODGE
                                                            && combat.range() == CombatRange.CLOSE) {
                                                        combat.set(Attributes.CATATONIC_FEAR_TARGET,
                                                                combat.opposingMinionId(striker.id()));
                                                    }
                                                })
                                                .build())
                                        .onCombatEnd((game, combat, effect) -> {
                                            if (game.view().optionalId(Attributes.QUEUED_COMBAT_PARENT_ACTION).isPresent()) {
                                                return;
                                            }
                                            if (effect.optionalInteger(Attributes.COMBAT_ROUND, -1) != combat.round()) {
                                                return;
                                            }
                                            combat.optionalId(Attributes.CATATONIC_FEAR_TARGET)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(opp -> {
                                                        if (opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                                                            return;
                                                        }
                                                        if (isVampire().test(game, opp)) {
                                                            int blood = opp.optionalInteger(Attributes.BLOOD, 0);
                                                            if (blood > 0) {
                                                                StandardGameActions.payBlood(opp, 1);
                                                            } else {
                                                                opp.moveTo(Region.TORPOR);
                                                                opp.set(Attributes.LOCKED, true);
                                                            }
                                                        } else if (isAlly().test(game, opp)) {
                                                            int nextLife = opp.optionalInteger(Attributes.LIFE, 0) - 1;
                                                            opp.set(Attributes.LIFE, Math.max(0, nextLife));
                                                            if (nextLife <= 0) {
                                                                StandardGameActions.burnPermanentToAshHeap(game, opp);
                                                            }
                                                        }
                                                    });
                                        }))
                                .assignable(vampireWithSuperior("pre"))
                                .usable(canPayBlood(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100308")
                        .name("Cats' Guidance")
                        .type("Reaction")
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .usableAfterBlocking()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                                .assignable(vampireWith("ani"))
                                .usable(allOf(isReady(), isLocked())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Cats' Guidance"))
                                .assignable(vampireWithSuperior("ani"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CombatCardFactories.cauldronOfBlood("100309"));

        add(cards, CardBuilder.create("100310")
                                        .name("Cavalier")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster()));

        add(cards, CardBuilder.create("100311")
                                        .name("Cave of Apples")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Ministry")
                                        .poolCost(3)
                                        .gameAction(StandardGameActions.locationPlay(3, controlsReadyClan("Ministry")))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100311:corrupt")
                                                        .name("Cave of Apples: Place Corruption Counter")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveCaveOfApplesAction))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> {
                                                                                PlayerView prey = game.view()
                                                                                                .player(subject.controllerId())
                                                                                                .prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return false;
                                                                                }
                                                                                int actorCap = subject.integerValue(
                                                                                                Attributes.CAPACITY, 0).value();
                                                                                return game.views().anyMatch(v -> isReady()
                                                                                                .test(game, v)
                                                                                                && prey.id().equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null))
                                                                                                && (isAlly().test(game, v)
                                                                                                                || (isVampire().test(
                                                                                                                                game,
                                                                                                                                v)
                                                                                                                                && v.integerValue(
                                                                                                                                                Attributes.CAPACITY,
                                                                                                                                                0)
                                                                                                                                                .value() < actorCap)));
                                                                        }))
                                                        .usable(providerControlledBySubject())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                PlayerView prey = av.game().view()
                                                                                                .player(av.controllerId())
                                                                                                .prey();
                                                                                View actor = av.subject().orElse(null);
                                                                                if (prey == null || prey.isOusted()
                                                                                                || actor == null) {
                                                                                        return List.of();
                                                                                }
                                                                                int actorCap = actor.integerValue(
                                                                                                Attributes.CAPACITY, 0).value();
                                                                                return av.game().views()
                                                                                                .filter(v -> isReady().test(
                                                                                                                av.game(), v))
                                                                                                .filter(v -> prey.id().equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                                .filter(v -> isAlly().test(
                                                                                                                av.game(), v)
                                                                                                                || (isVampire().test(
                                                                                                                                av.game(),
                                                                                                                                v)
                                                                                                                                && v.integerValue(
                                                                                                                                                Attributes.CAPACITY,
                                                                                                                                                0)
                                                                                                                                                .value() < actorCap))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())));

        add(cards, CardBuilder.create("100312")
                                        .name("Celerity")
                                        .type("Master")
                                        .disciplineMasterEffects("cel")
                                        .gameAction(StandardGameActions.disciplineMaster("cel")));

        add(cards, ActionWave20Factories.celestialHarmony("100313"));

        add(cards, MasterWave17Factories.censusTaker("100314"));

        add(cards, CardBuilder.create("100315")
                                        .name("Centralized Background Check")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .costModifier(StandardGameActions.centralizedBackgroundCheckCostModifier())
                                        .gameAction(StandardGameActions.locationPlay(0, null)));
    }

    /**
     * Registers part 2 of LibraryCardsC (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100316")
                                        .name("Chain of Command")
                                        .type("Action")
                                        .disciplines("dom")
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dom"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("dom"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, EquipmentCardFactories.fixedCloseWeapon(
                        "100317", "Chainsaw", 2, 3, DamageType.NORMAL, false, true));

        add(cards, ActionWave20Factories.chairOfHades("100318"));

        add(cards, EquipmentCardFactories.chaliceOfKinship("100319"));

        add(cards, CardBuilder.create("100320")
                                        .name("Chameleon")
                                        .type("Action")
                                        .title(Title.BARON)
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.BARON))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatWave9Factories.chameleonsColors("100321"));

        add(cards, CardBuilder.create("100322")
                        .name("Champion")
                        .type("Power")
                        .disciplines("def")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("def"))
                                .usable(allOf(isReady(), canPayConviction(2)))));

        add(cards, CardBuilder.create("100323")
                        .name("Change of Target")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> action.cancelByChangeOfTarget()))
                                .assignable(isMinion())
                                .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion()))));

        add(cards, CardBuilder.create("100324")
                        .name("Changeling")
                        .type("Action Modifier")
                        .disciplines("vic")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Changeling"))
                                .assignable(vampireWith("vic"))
                                .usable(allOf(isReady(), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Changeling"))
                                .assignable(vampireWithSuperior("vic"))
                                .usable(allOf(isReady(), canGainStealth()))));

        add(cards, EquipmentCardFactories.changelingSkinMask("100325"));

        add(cards, MasterWave21Factories.chanjelinWard("100326"));

        add(cards, CardBuilder.create("100327")
                                        .name("Channel 10")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.channel10Intercept()));

        add(cards, CombatCardFactories.channelingTheBeast("100328"));

        add(cards, CardBuilder.create("100329")
                                        .name("Chantry")
                                        .type("Master")
                                        .clan("Tremere")
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Tremere"))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100329:use")
                                                        .name("Chantry: Rescue Tremere from Torpor")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        inPhase(Phase.MASTER),
                                                                        isActivePlayer(),
                                                                        existsViewMatching(allOf(
                                                                                        isVampire(),
                                                                                        hasClan("Tremere"),
                                                                                        inRegion(Region.TORPOR))),
                                                                        anyOf(
                                                                                        canPayPool(1),
                                                                                        controlsMinionMatching(allOf(
                                                                                                        isReady(),
                                                                                                        hasClan("Tremere"),
                                                                                                        canPayBlood(1))))))
                                                        .usable(providerUnlocked())
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        allOf(isVampire(), hasClan("Tremere"),
                                                                                        inRegion(Region.TORPOR)),
                                                                        Region.TORPOR))
                                                        .evaluate((game, actionView) -> {
                                                                actionView.provider()
                                                                                .ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                                Optional.ofNullable(actionView.controller())
                                                                                .filter(PlayerView.class::isInstance)
                                                                                .map(PlayerView.class::cast)
                                                                                .ifPresent(player -> {
                                                                                        if (player.pool() >= 1) {
                                                                                                StandardGameActions.payPool(
                                                                                                                game, player,
                                                                                                                1);
                                                                                        } else {
                                                                                                player.controlledPermanents()
                                                                                                                .stream()
                                                                                                                .filter(m -> isReady()
                                                                                                                                .test(game, m)
                                                                                                                                && hasClan("Tremere")
                                                                                                                                                .test(game, m)
                                                                                                                                && canPayBlood(1)
                                                                                                                                                .test(game, m))
                                                                                                                .findFirst()
                                                                                                                .ifPresent(m -> StandardGameActions
                                                                                                                                .payBlood(m, 1));
                                                                                        }
                                                                                });
                                                                View target = game.getView(actionView
                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                target.moveTo(Region.READY);
                                                                target.optionalId(Attributes.CONTROLLER)
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .filter(PlayerView.class::isInstance)
                                                                                .map(PlayerView.class::cast)
                                                                                .ifPresent(PlayerView::reconcile);
                                                        })));

        add(cards, CardBuilder.create("100330")
                                        .name("Charge of the Buffalo")
                                        .type("Action")
                                        .disciplines("spi for")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("for"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("spi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("spi"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, RetainerWave25Factories.chariggerTheAxe("100331"));

        add(cards, CardBuilder.create("100332")
                                        .name("Charisma")
                                        .type("Master")
                                        .unique()
                                        .costModifier(StandardGameActions.charismaCostModifier())
                                        .gameAction(StandardGameActions.charismaPlay()));

        add(cards, CombatWave15Factories.charismaticAura("100333"));

        add(cards, CardBuilder.create("100334")
                                        .name("Charming Lobby")
                                        .type("Action")
                                        .disciplines("pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(isReadyAndUnlocked())));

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
                                                        .argument(StandardGameActions.minionTargetArgument(isReady(),
                                                                        Region.READY))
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
                                                        .argument(StandardGameActions.minionTargetArgument(isReady(),
                                                                        Region.READY))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                provider.set(Attributes.CONTROLLER,
                                                                                                target.controllerId());
                                                                                target.attachView(provider);
                                                                        }))));

        add(cards, CombatWave23Factories.chaveDeBraco("102373"));

        add(cards, ActionWave20Factories.cheatTheFates("100336"));

        add(cards, CardBuilder.create("100337")
                        .name("Cheval de Bataille")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                                .usable(isReady())));

        add(cards, CardBuilder.create("102246")
                                        .name("Childe of the Revolution")
                                        .type("Action")
                                        .title(Title.BARON)
                                        .capacity(1)
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .putsVampireInPlay()
                                                                        .resolveAction(StandardGameActions::resolveChildeOfTheRevolutionAction))
                                                        .assignable(allOf(vampireWithTitle(Title.BARON), isNonSterile()))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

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
                                                        .assignable(vampireOfClan("Malkavian"))
                                                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100339")
                                        .name("Children of Osiris")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("100340")
                                        .name("Children of Stone")
                                        .type("Action")
                                        .disciplines("vis tha")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tha"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("vis"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("vis"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100341")
                                        .name("Chill of Oblivion")
                                        .type("Action")
                                        .disciplines("nec")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("nec"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100342")
                                        .name("Chimerstry")
                                        .type("Master")
                                        .disciplineMasterEffects("chi")
                                        .gameAction(StandardGameActions.disciplineMaster("chi")));

        add(cards, CombatWave23Factories.chiramsHold("100343"));

        add(cards, CardBuilder.create("100344")
                        .name("Chiropteran Marauder")
                        .type("Combat")
                        .disciplines("vic")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100344:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                        .initialUses(1)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("vic")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100344:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES,
                                                CombatStep.DAMAGE_RESOLUTION)
                                        .aggravatedHandDamage(true)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            StandardGameActions.payBlood(subject, 1);
                                            combat.upgradePendingHandDamageToAggravated(subject.id());
                                        })))
                                .assignable(vampireWithSuperior("vic"))
                                .usable((game, subject) -> subject != null
                                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)));

        add(cards, ActionWave16Factories.choir("100345"));

        add(cards, EquipmentActionWave14Factories.chronicleOfTheLostTribe("100346"));

        add(cards, MasterWave12Factories.churchOfTheOrderOfStBlaise("100347"));

        add(cards, CardBuilder.create("100348")
                                        .name("The Church of Vindicated Faith")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                        allOf(isReady(), isImbued()))))));

        add(cards, CombatWave9Factories.circle("100349"));

        add(cards, CardBuilder.create("102374")
                                        .name("Circulatory System Outlet")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood(
                                                        (g, v) -> v.optionalInteger(Attributes.BLOOD, 0) == 0))
                                        .providedGameAction(StandardGameActions.stealLocationAction(
                                                        StandardGameActions.CIRCULATORY_SYSTEM_STEAL,
                                                        "Steal Circulatory System Outlet",
                                                        isVampire(),
                                                        null)));

        add(cards, ModifierReactionWave11Factories.circumspectRevelation("100350"));

        add(cards, CardBuilder.create("100351")
                                        .name("City Gangrel Connections")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Gangrel antitribu")
                                        .attributeEffect(Attributes.VOTES, 1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0, controlsMinionMatching(
                                                                        allOf(isReady(), hasClan("Gangrel antitribu"))))));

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

        add(cards, ModifierReactionWave18Factories.claimingTheBody("100352"));

        add(cards, ActionWave16Factories.clanImpersonation("100353"));

        add(cards, CardBuilder.create("100354")
                        .name("Clan Loyalty")
                        .type("Action Modifier")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(isVampire())
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100355")
                                        .name("Clandestine Contract")
                                        .type("Action")
                                        .subtype("Contract")
                                        .clan("Banu Haqim")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireOfClan("Banu Haqim"), hasMinCapacity(5)))
                                                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100356")
                        .name("Claws of the Dead")
                        .type("Combat")
                        .disciplines("pro")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES,
                                                CombatStep.DAMAGE_RESOLUTION)
                                        .aggravatedHandDamage(true)
                                        .onAttach((game, combat, effect) ->
                                                effect.subjectId().ifPresent(combat::upgradePendingHandDamageToAggravated)))
                                .assignable(vampireWith("pro"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(canPayBlood(1))));
    }

    /**
     * Registers part 3 of LibraryCardsC (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, EquipmentActionWave14Factories.cleansingRitual("100357"));

        add(cards, CombatWave25Factories.cleave("100358"));

        add(cards, CardBuilder.create("100359")
                                        .name("Clio's Kiss")
                                        .type("Action")
                                        .disciplines("tem dom")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dom"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tem"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tem"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("100360")
                                        .name("Cloak of Blood")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), hasMinCapacity(6)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100361")
                        .name("Cloak of the Abalone")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100362")
                        .name("Cloak the Gathering")
                        .type("Action Modifier")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Cloak the Gathering"))
                                .assignable(vampireWith("obf"))
                                .usable(allOf(isReady(), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usableByNonActingMinion()
                                        .delta(Attributes.STEALTH, 1,
                                                "+1 stealth from Cloak the Gathering (superior)"))
                                .assignable(vampireWithSuperior("obf"))
                                .usable(allOf(
                                        isReady(),
                                        actingMinionMatches(isVampire()),
                                        hasBlockingMinion(),
                                        (g, s) -> g != null && g.view().currentAction()
                                                .map(a -> a.intercept() >= a.stealth())
                                                .orElse(false)))));

        add(cards, CombatWave19Factories.clockwerx("100363"));

        add(cards, CardBuilder.create("100364")
                        .name("Closed Session")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.restrictVoterSects(Sect.CAMARILLA))))
                                .assignable(vampireWithTitle(Title.INNER_CIRCLE, Title.JUSTICAR, Title.PRINCE))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.POLLING),
                                        (game, subject) -> game != null && game.view().currentReferendum()
                                                .map(ref -> ref.castVotesFor() == 0
                                                        && ref.castVotesAgainst() == 0
                                                        && ref.ballotsFor() == 0
                                                        && ref.ballotsAgainst() == 0
                                                        && !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                                .orElse(false)))));

        add(cards, ActionWave16Factories.clothosGift("100365"));

        add(cards, CardBuilder.create("100366")
                                        .name("Club Illusion")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100366:bleed")
                                                        .name("Club Illusion: Burn 1 Blood for +1 Bleed")
                                                        .modifier(ActionEffectDefinition.modifier()
                                                                        .delta(Attributes.BLEED_AMOUNT, 1,
                                                                                        "+1 bleed from Club Illusion"))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(allOf(
                                                                        isActingMinion(),
                                                                        isBleedAction(),
                                                                        inActionState(
                                                                                        net.vekn.vtes.enums.ActionState.DECLARED,
                                                                                        net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS),
                                                                        hasNoBlockingMinion(),
                                                                        canPayBlood(1)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && game.view().currentAction()
                                                                                        .map(a -> !a.isUsedInAction("100366"))
                                                                                        .orElse(false))
                                                        .evaluate((game, av) -> {
                                                                av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                                                game.view().currentAction()
                                                                                .ifPresent(a -> a.markUsedInAction("100366"));
                                                        })));

        add(cards, CardBuilder.create("100367")
                                        .name("Club Zombie")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(4)
                                        .gameAction(StandardGameActions.locationPlay(4, null))
                                        .providedGameAction(StandardGameActions.clubZombieIntercept())
                                        .providedGameAction(StandardGameActions.clubZombieGainBlood())
                                        .trigger(TriggerDefinitionBuilder.create("100367:record_unlock_eligibility")
                                                        .name("Club Zombie: Record Start-of-Turn Unlock Eligibility")
                                                        .onPhaseBegin(Phase.UNLOCK)
                                                        .priority(TriggerPriority.BEFORE_STANDARD)
                                                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                                                        .matchSubject(true)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(v -> v.set(
                                                                                        Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN,
                                                                                        !v.isContested() && !v.optionalBoolean(
                                                                                                        Attributes.LOCKED,
                                                                                                        false) ? Boolean.TRUE.toString()
                                                                                                                        : null))))
                                        .trigger(TriggerDefinitionBuilder.create("100367:clear_unlock_eligibility")
                                                        .name("Club Zombie: Clear Unlock Eligibility")
                                                        .onPhaseEnd(Phase.UNLOCK)
                                                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                                                        .matchSubject(true)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(v -> v.set(
                                                                                        Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN,
                                                                                        (String) null)))));

        add(cards, CombatCardFactories.coagulateBlood("100368"));

        add(cards, CardBuilder.create("100369")
                                        .name("Coagulated Entity")
                                        .type("Action")
                                        .disciplines("san")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("san"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("san"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatWave19Factories.cobraFangs("100370"));

        add(cards, PoliticalWave13Factories.codeOfMilanSuspended("100371"));

        add(cards, CardBuilder.create("100372")
                                        .name("Code of Samiel")
                                        .type("Master")
                                        .clan("Salubri antitribu")
                                        .poolCost(2)
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(2),
                                                                        controlsReadyClan("Salubri antitribu")))));

        add(cards, CardBuilder.create("100373")
                        .name("Codex of the Damned")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100374")
                        .name("Codex of the Edenic Groundskeepers")
                        .type("Equipment")
                        .poolCost(1)
                        .unique()
                        .actionModifier(LibraryActionModifiers.codexBleedAndStealthModifier())
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("100374:bleed")
                                .name("Codex of the Edenic Groundskeepers: Bleed (1 Blood)")
                                .action(ActionDefinition.builder("100374:bleed")
                                        .bleed()
                                        .directed(true)
                                        .resolveAction((game, action) -> {
                                            action.actingMinion().ifPresent(m -> StandardGameActions.payBlood(m, 1));
                                            StandardGameActions.bleedActionDefinition().resolve(game, action);
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(readyWithBlood(1))
                                .usable(providerAttachedToSubject())));

        add(cards, CardBuilder.create("100375")
                                        .name("Cold Amber's Hold")
                                        .type("Action")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isVampire())
                                                        .usable(readyWithBlood(2))));

        add(cards, CombatUtilityFactories.coldAura("100376"));

        add(cards, CardBuilder.create("102312")
                        .name("Cold War")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.coldWarPlayerArgument())
                                        .term(StandardGameActions.coldWarLocationArgument())
                                        .resolvePassed(StandardGameActions::resolveColdWar))
                                .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                                .usable(isReadyAndUnlocked())));

        add(cards, CombatWave9Factories.collapseTheArches("100377"));

        add(cards, CardBuilder.create("100378")
                        .name("Coma")
                        .type("Combat")
                        .disciplines("dem")
                        .bloodCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100378:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.builder("100378:inf", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatRange.CLOSE)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() == StrikeKind.DODGE) {
                                                        return;
                                                    }
                                                    var opponent = game.getView(combat.opposingMinionId(striker.id()));
                                                    if (isVampire().test(game, opponent)) {
                                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                                opponent.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                                                    }
                                                })
                                                .build()))
                                .assignable(vampireWith("dem"))
                                .usable(canPayBlood(3)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100378:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.builder("100378:sup", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatRange.CLOSE)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() == StrikeKind.DODGE) {
                                                        return;
                                                    }
                                                    var opponent = game.getView(combat.opposingMinionId(striker.id()));
                                                    if (isVampire().test(game, opponent)) {
                                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                                opponent.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                                                        int stuns = opponent.optionalInteger(Attributes.STUN_COUNTERS, 0);
                                                        opponent.set(Attributes.STUN_COUNTERS, stuns + 1);
                                                    }
                                                })
                                                .build()))
                                .assignable(vampireWithSuperior("dem"))
                                .usable(canPayBlood(3))));

        add(cards, EquipmentCardFactories.rangedWeapon(
                        "100379", "Combat Shotgun", 3, 3, DamageType.NORMAL, false, false, false, 1));

        add(cards, ModifierReactionWave18Factories.command("100380"));

        add(cards, CardBuilder.create("100381")
                        .name("Command of the Beast")
                        .type("Action Modifier")
                        .disciplines("dom")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Command of the Beast"))
                                .assignable(vampireWith("dom"))
                                .usable(allOf(isReady(), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Command of the Beast"))
                                .assignable(vampireWithSuperior("dom"))
                                .usable(allOf(isReady(), isBleedAction()))));

        add(cards, PoliticalWave13Factories.commandOfTheHarpies("100382"));

        add(cards, MasterWave12Factories.commandPerformance("100383"));

        add(cards, ActionWave16Factories.commandTheLegion("100384"));

        add(cards, MasterWave17Factories.communalHavenCathedral("100385"));

        add(cards, CardBuilder.create("100386")
                                        .name("Communal Haven: Temple")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .actionModifier(LibraryActionModifiers.communalHavenTempleIntercept())
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1,
                                                        (g, s) -> s instanceof PlayerView p
                                                                        && StandardGameActions.countControlledCardsInPlay(
                                                                                        g, p.id(),
                                                                                        StandardGameActions.CARD_COMMUNAL_HAVEN_TEMPLE) == 0)));

        add(cards, CardBuilder.create("100387")
                                        .name("Community Justice")
                                        .type("Action")
                                        .sect(Sect.INDEPENDENT, Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(),
                                                                        hasAnySect(Sect.INDEPENDENT, Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100388")
                                        .name("Compel the Spirit")
                                        .type("Action")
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

        add(cards, CombatCardFactories.compress("100389"));

        add(cards, CardBuilder.create("100390")
                                        .name("Computer Hacking")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100391")
                                        .name("Conceal")
                                        .type("Action")
                                        .disciplines("obf")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action
                                                                                        .optionalId(Attributes.TARGET_CARD)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .filter(target -> StandardGameActions
                                                                                                        .isInPlayEquipment(game,
                                                                                                                        target))
                                                                                        .ifPresent(target -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        target))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> StandardGameActions
                                                                                                        .isInPlayEquipment(av
                                                                                                                        .game(),
                                                                                                                        v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(vampireWith("obf"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                existsViewMatching(
                                                                                        StandardGameActions::isInPlayEquipment))))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action
                                                                                        .optionalId(Attributes.TARGET_CARD)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .filter(target -> isLocationPermanent()
                                                                                                        .test(game, target))
                                                                                        .ifPresent(target -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        target))))
                                                        .argument(StandardGameActions.anyInPlayLocationTargetArgument(
                                                                        Attributes.TARGET_CARD))
                                                        .assignable(vampireWithSuperior("obf"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                existsViewMatching(isLocationPermanent())))));

        add(cards, CombatWave19Factories.concealedWeapon("100392"));

        add(cards, EquipmentActionWave14Factories.concertTour("100393"));

        add(cards, CardBuilder.create("100394")
                        .name("Concoction of Vitality")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100395")
                                        .name("Concordance")
                                        .type("Action")
                                        .disciplines("dai ser")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                        .usable(readyWithBlood(1))));

        add(cards, EquipmentActionWave14Factories.condemnTheSinsOfTheFather("100396"));

        add(cards, CardBuilder.create("100397")
                                        .name("Condemnation: Betrayed")
                                        .type("Action")
                                        .disciplines("dai ser")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100398")
                                        .name("Condemnation: Doomed")
                                        .type("Action")
                                        .disciplines("dai obf")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obf"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100399")
                                        .name("Condemnation: Languid")
                                        .type("Action")
                                        .disciplines("dai pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100400")
                                        .name("Condemnation: Mute")
                                        .type("Action")
                                        .disciplines("dai chi")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("chi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                        .usable(isReadyAndUnlocked())));
    }

    /**
     * Registers part 4 of LibraryCardsC (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100401")
                        .name("Conditioning")
                        .type("Action Modifier")
                        .disciplines("dom")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Conditioning"))
                                .assignable(vampireWith("dom"))
                                .usable(allOf(isReady(), canPayBlood(1), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 3, "+3 bleed from Conditioning"))
                                .assignable(vampireWithSuperior("dom"))
                                .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))));

        add(cards, MasterWave17Factories.conductor("100402"));

        add(cards, PoliticalWave13Factories.confiscation("102271"));

        add(cards, CombatCardFactories.conflagration("100403"));

        add(cards, ModifierReactionWave18Factories.conflictOfInterests("100404"));

        add(cards, CardBuilder.create("100405")
                        .name("Confusion")
                        .type("Action Modifier")
                        .disciplines("dem")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Confusion"))
                                .assignable(vampireWith("dem"))
                                .usable(allOf(isReady(), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Confusion")
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Confusion"))
                                .assignable(vampireWithSuperior("dem"))
                                .usable(allOf(isReady(), isBleedAction()))));

        add(cards, ModifierReactionWave18Factories.confusionOfTheEye("100406"));

        add(cards, CardBuilder.create("100407")
                                        .name("Conniver")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, false, false)));

        add(cards, CombatWave23Factories.conquerTheBeast("100408"));

        add(cards, CardBuilder.create("100409")
                        .name("Conquest of Humanity")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("100410")
                        .name("Consanguineous Boon")
                        .type("Political Action")
                        .boon()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.clanArgument(Attributes.CLAN))
                                        .resolvePassed((game, referendum) -> {
                                            String chosen = referendum.optionalString(Attributes.CLAN).orElse("").trim();
                                            if (chosen.isEmpty()) {
                                                return;
                                            }
                                            game.views()
                                                    .filter(PlayerView.class::isInstance)
                                                    .map(PlayerView.class::cast)
                                                    .filter(p -> !p.isOusted())
                                                    .forEach(player -> {
                                                        long count = player.controlledPermanents().stream()
                                                                .filter(v -> isReady().test(game, v)
                                                                        && hasClan(chosen).test(game, v))
                                                                .count();
                                                        if (count > 0) {
                                                            player.set(Attributes.POOL, player.pool() + (int) count);
                                                        }
                                                    });
                                        }))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())));

        add(cards, PoliticalWave13Factories.consanguineousCondemnation("100411"));

        add(cards, CardBuilder.create("100412")
                        .name("Conscripted Statue")
                        .type("Action Modifier")
                        .disciplines("vis")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("vis"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("vis"))
                                .usable(isReady())));

        add(cards, ActionWave20Factories.consecrationRites("100413"));

        add(cards, CardBuilder.create("100414")
                        .name("Conservative Agitation")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.playerPoolAllocationArgument(
                                                Attributes.ALLOCATIONS,
                                                2, StandardGameActions::activePlayerCount))
                                        .resolvePassed(StandardGameActions::resolvePoolBurnAllocations))
                                .assignable(isVampire())
                                .usable(allOf(isReadyAndUnlocked(), hasAtLeastActivePlayers(2)))));

        add(cards, CardBuilder.create("102288")
                        .name("Consign to Oblivion")
                        .type("Action Modifier")
                        .disciplines("obl")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .costModifier(ctx -> ctx.actionType() == GameActionType.REACTION
                                                ? CostModifier.CostDelta.blood(1)
                                                : CostModifier.CostDelta.ZERO))
                                .assignable(vampireWith("obl"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        inActionState(ActionState.DECLARED, ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                ActionState.SELECT_BLOCKERS),
                                        hasNoBlockingMinion())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .costModifier(ctx -> ctx.actionType() == GameActionType.REACTION
                                                ? CostModifier.CostDelta.blood(1)
                                                : CostModifier.CostDelta.ZERO)
                                        .onAttach((game, action, effect) -> action.set(
                                                Attributes.DELAY_REACTION_REPLACEMENT, true)))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        inActionState(ActionState.DECLARED, ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                ActionState.SELECT_BLOCKERS),
                                        hasNoBlockingMinion()))));

        add(cards, CardBuilder.create("100415")
                                        .name("Consignment to Duat")
                                        .type("Action")
                                        .disciplines("ser")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ser"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("100416")
                                        .name("Constant Revolution")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> {
                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                card.set(Attributes.COUNTERS,
                                                                                                                1);
                                                                                                game.checkContest(card);
                                                                                                game.reconcile();
                                                                                        })))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(isReadyAndUnlocked()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100416:unlock_counter")
                                                        .name("Constant Revolution: Add 1 Counter")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject instanceof PlayerView activePlayer
                                                                        && !activePlayer.isOusted()
                                                                        && activePlayer.id().equals(provider.controllerId()))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.markUsedThisTurn();
                                                                                card.set(Attributes.COUNTERS,
                                                                                                card.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0) + 1);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100416:resolve_unlock")
                                                        .name("Constant Revolution: Burn Random Hand Cards / Burn Pool")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject instanceof PlayerView activePlayer
                                                                        && !activePlayer.isOusted()
                                                                        && !activePlayer.id().equals(provider.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                                                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                        .min(0)
                                                                        .max(av -> {
                                                                                PlayerView activePlayer = av.game().view()
                                                                                                .player(av.controllerId());
                                                                                int counters = av.provider()
                                                                                                .map(c -> c.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0))
                                                                                                .orElse(0);
                                                                                return Math.min(counters,
                                                                                                activePlayer.hand().size());
                                                                        })
                                                                        .split(
                                                                                        av -> av.provider()
                                                                                                        .map(c -> c.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0))
                                                                                                        .orElse(0),
                                                                                        "pool",
                                                                                        "cards")
                                                                        .unit("random hand cards to burn")
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                PlayerView activePlayer = game.view().player(
                                                                                                actionView.controllerId());
                                                                                int counters = card.optionalInteger(
                                                                                                Attributes.COUNTERS, 0);
                                                                                if (counters <= 0 || card.isUsedThisTurn()) {
                                                                                        return;
                                                                                }
                                                                                card.markUsedThisTurn();
                                                                                int chosenCards = actionView.optionalInteger(
                                                                                                Attributes.AMOUNT, 0);
                                                                                var hand = new ArrayList<>(activePlayer.hand());
                                                                                int actualCards = Math.min(
                                                                                                Math.max(0, chosenCards),
                                                                                                Math.min(counters,
                                                                                                                hand.size()));
                                                                                for (int i = 0; i < actualCards; i++) {
                                                                                        int idx = ThreadLocalRandom.current()
                                                                                                        .nextInt(hand.size());
                                                                                        View chosen = hand.remove(idx);
                                                                                        chosen.moveTo(Region.ASH_HEAP);
                                                                                }
                                                                                int poolToBurn = counters - actualCards;
                                                                                if (poolToBurn > 0) {
                                                                                        StandardGameActions.payPool(game,
                                                                                                        activePlayer,
                                                                                                        poolToBurn);
                                                                                }
                                                                                activePlayer.reconcile();
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100416:burn")
                                                        .name("Constant Revolution: Burn")
                                                        .action(ActionDefinition.builder("100416:burn")
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                action.actingPlayer().ifPresent(
                                                                                                p -> StandardGameActions
                                                                                                                .payPool(game, p,
                                                                                                                                1));
                                                                                action.sourceCard()
                                                                                                .filter(View::isInPlay)
                                                                                                .ifPresent(card -> card.burn(
                                                                                                                Region.ASH_HEAP));
                                                                        }))
                                                        .assignable(isVampire())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject)
                                                                        && canPayPool(1).test(game, subject))));

        add(cards, ReactionWave24Factories.consumeTheDead("100417"));

        add(cards, CardBuilder.create("100418")
                                        .name("Contagion")
                                        .type("Action")
                                        .disciplines("dai")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100419")
                                        .name("Contingency Planning")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("102352")
                        .name("Contraband")
                        .type("Combat")
                        .clan("Ravnos")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE))
                                .assignable(allOf(vampireWith("obf"), hasClan("Ravnos")))
                                .usable(allOf(
                                        notPlayedCombatCardInCombat("102352"),
                                        (game, subject) -> LibraryCombatHelpers.hasContrabandEquipment(game, subject, false)))
                                .argument(LibraryCombatHelpers.contrabandEquipmentArgument(false))
                                .evaluate((game, actionView) -> LibraryCombatHelpers.resolveContraband(game, actionView, false)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE))
                                .assignable(allOf(vampireWithSuperior("obf"), hasClan("Ravnos")))
                                .usable(allOf(
                                        notPlayedCombatCardInCombat("102352"),
                                        (game, subject) -> LibraryCombatHelpers.hasContrabandEquipment(game, subject, true)))
                                .argument(LibraryCombatHelpers.contrabandEquipmentArgument(true))
                                .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                        .min(actionView -> 0)
                                        .max(actionView -> {
                                            var subject = actionView.subject().orElse(null);
                                            var equipId = actionView.optionalId(Attributes.EQUIPMENT_CARD).orElse(null);
                                            if (subject == null || equipId == null) {
                                                return 0;
                                            }
                                            var equip = actionView.game().getView(equipId);
                                            int poolCost = equip.optionalCard()
                                                    .map(c -> LibraryCombatHelpers.cardInt(c, Card.POOL_COST))
                                                    .orElse(0);
                                            return Math.min(poolCost / 2, subject.optionalInteger(Attributes.BLOOD, 0));
                                        })
                                        .unit("blood")
                                        .build())
                                .evaluate((game, actionView) -> LibraryCombatHelpers.resolveContraband(game, actionView, true))));

        add(cards, MasterWave17Factories.contract("100420"));

        add(cards, MasterWave17Factories.conventoDaPenhaVilaVelha("102375"));

        add(cards, MasterCardFactories.clanBloodToUncontrolledMaster(
                                        "100421", "Convergence", "Pander"));

        add(cards, EquipmentActionWave14Factories.cooler("100422"));

        add(cards, CombatWave23Factories.coordinateAttacks("100423"));

        add(cards, MasterWave17Factories.coronersContact("100424"));

        add(cards, CardBuilder.create("100425")
                                        .name("Corporal Reservoir")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100426")
                                        .name("Corporate Hunting Ground")
                                        .type("Master")
                                        .clan("Ventrue antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Ventrue antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, AllyRetainerFactories.corpseBalloon("100427"));

        add(cards, AllyRetainerFactories.corpseMinion("100428"));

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

        add(cards, ActionWave20Factories.corruption("100430"));

        add(cards, PoliticalWave13Factories.corruptionsPurge("100431"));

        add(cards, ReactionWave25Factories.coterieTactics("100432"));

        add(cards, ModifierReactionWave18Factories.councilOfSeraphim("100433"));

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

        add(cards, CardBuilder.create("100435")
                                        .name("The Coven")
                                        .type("Master")
                                        .unique()
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> {
                                                                PlayerView player = actionView.controller()
                                                                                .as(PlayerView.class);
                                                                StandardGameActions.putPlayedMasterInPlay(game, actionView,
                                                                                player);
                                                                actionView.subject().ifPresent(card -> {
                                                                        game.checkContest(card);
                                                                        card.syncProvidedGameActions();
                                                                });
                                                        }))
                                        .providedGameAction(StandardGameActions.theCovenAddBlood())
                                        .trigger(TriggerDefinitionBuilder.create("100435:handoff")
                                                        .name("The Coven (Discard Handoff)")
                                                        .onPhaseBegin(Phase.DISCARD)
                                                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                                                        .matchSubject(true)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.subject(game)
                                                                        .map(v -> v.as(PlayerView.class))
                                                                        .ifPresent(ctrl -> trigger.source(game)
                                                                                        .filter(coven -> coven.isInPlay()
                                                                                                        && !coven.isContested())
                                                                                        .ifPresent(coven -> ctrl.optionalId(
                                                                                                        Attributes.PREDATOR)
                                                                                                        .flatMap(predId -> game
                                                                                                                        .views()
                                                                                                                        .filter(v -> predId
                                                                                                                                        .equals(v.id()))
                                                                                                                        .filter(PlayerView.class::isInstance)
                                                                                                                        .map(PlayerView.class::cast)
                                                                                                                        .findFirst())
                                                                                                        .ifPresent(predator -> {
                                                                                                                coven.set(Attributes.CONTROLLER,
                                                                                                                                predator.id());
                                                                                                                coven.set(Attributes.ATTACHED_TO,
                                                                                                                                predator.id());
                                                                                                                coven.syncProvidedGameActions();
                                                                                                                ctrl.reconcile();
                                                                                                                predator.reconcile();
                                                                                                        }))))));

        add(cards, CardBuilder.create("100436")
                                        .name("Covenant of Blood")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                        isVampire(),
                                                                        hasNotSect(Sect.CAMARILLA),
                                                                        hasMinCapacity(8)))
                                                        .usable(readyWithBlood(1))));

        add(cards, ModifierReactionFactories.covincraft("100437"));

        add(cards, CardBuilder.create("100438")
                                        .name("Cracking the Wall")
                                        .type("Master")
                                        .clan("Malkavian antitribu")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsReadyClan("Malkavian antitribu")))));

        add(cards, CombatWave9Factories.crawlingChamber("100439"));

        add(cards, CardBuilder.create("100440")
                                        .name("Create Gargoyle")
                                        .type("Action")
                                        .clan("Tremere / Tremere antitribu")
                                        .capacity(2)
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                        isVampire(),
                                                                        hasAnyClan("Tremere", "Tremere antitribu"),
                                                                        isNonSterile()))
                                                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100441")
                                        .name("Creation Rites")
                                        .type("Action")
                                        .capacity(1)
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT),
                                                                isNonSterile()))
                                                        .usable(readyWithBlood(1))));
    }

    /**
     * Registers part 5 of LibraryCardsC (44 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100442")
                                        .name("Creep Show")
                                        .type("Master")
                                        .trifle()
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, true, true)));

        add(cards, CombatWave19Factories.creepingInfection("100443"));

        add(cards, CardBuilder.create("102213")
                                        .name("Creeping Sabotage")
                                        .type("Action")
                                        .clan("Nosferatu")
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .variableBloodCost((game, action) -> StandardGameActions
                                                                                        .countControlledInPlayCopies(
                                                                                                        game,
                                                                                                        action.actingPlayerId(),
                                                                                                        "102213"))
                                                                        .resolveAction(StandardGameActions::putPlayedActionCardInPlay))
                                                        .assignable(vampireOfClan("Nosferatu"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null && subject != null
                                                                                        && canPayBlood(StandardGameActions
                                                                                                        .countControlledInPlayCopies(
                                                                                                                        game,
                                                                                                                        subject.controllerId(),
                                                                                                                        "102213"))
                                                                                                        .test(game, subject))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102213:unlock_burn")
                                                        .name("Creeping Sabotage: Prey Burns 1 Pool")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject instanceof PlayerView ctrl
                                                                        && !ctrl.isOusted()
                                                                        && ctrl.id().equals(provider.controllerId())
                                                                        && ctrl.prey() != null
                                                                        && !ctrl.prey().isOusted())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.markUsedThisTurn();
                                                                                PlayerView prey = actionView.controller()
                                                                                                .as(PlayerView.class).prey();
                                                                                if (prey != null && !prey.isOusted()) {
                                                                                        StandardGameActions.payPool(game, prey,
                                                                                                        1);
                                                                                }
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(StandardGameActions.burnInPlayCardAction("102213")));

        add(cards, CardBuilder.create("100444")
                                        .name("Creepshow Casino")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.creepshowCasinoStealth()));

        add(cards, CardBuilder.create("100445")
                                        .name("Crematorium")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Harbinger of Skulls")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1,
                                                        controlsMinionMatching(
                                                                        allOf(isReady(), hasClan("Harbinger of Skulls")))))
                                        .providedGameAction(StandardGameActions.crematoriumBurnVampire()));

        add(cards, ModifierReactionWave18Factories.crimethInc("100446"));

        add(cards, ReactionWave25Factories.crimsonFury("100447"));

        add(cards, CardBuilder.create("100448")
                        .name("The Crimson Sentinel")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, MasterWave21Factories.theCrocodileTemple("100449"));

        add(cards, CardBuilder.create("100450")
                        .name("Crocodile's Tongue")
                        .type("Action Modifier")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> action.blockingMinion().ifPresent(blocker -> {
                                            boolean isAlly = blocker.optionalCard().map(Card::isAlly).orElse(false);
                                            int available = isAlly
                                                    ? blocker.optionalInteger(Attributes.LIFE, 0)
                                                    : blocker.optionalInteger(Attributes.BLOOD, 0);
                                            if (available >= 1) {
                                                if (isAlly) {
                                                    blocker.set(Attributes.LIFE, available - 1);
                                                } else {
                                                    StandardGameActions.payBlood(blocker, 1);
                                                }
                                            } else {
                                                effect.set(Attributes.TARGET_PLAYER, blocker.controller().id());
                                                effect.set(Attributes.TARGET_MINION, blocker.id());
                                            }
                                        }))
                                        .forbidsBlock((g, act, eff, cand) -> eff.optionalId(Attributes.TARGET_PLAYER)
                                                .map(pid -> pid.equals(cand.controller().id())
                                                        && !eff.optionalId(Attributes.TARGET_MINION)
                                                                .map(cand.id()::equals)
                                                                .orElse(false))
                                                .orElse(false)))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(
                                        isReady(),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        hasBlockingMinion(),
                                        (g, s) -> g.view().currentAction().flatMap(ActionView::blockingMinion)
                                                .map(blocker -> blocker.optionalCard().map(Card::isAlly).orElse(false)
                                                        || (blocker.optionalCard().map(Card::isVampire).orElse(false)
                                                                && blocker.optionalInteger(Attributes.CAPACITY, 0) < g.view()
                                                                        .currentAction().flatMap(ActionView::actingMinion)
                                                                        .map(a -> a.optionalInteger(Attributes.CAPACITY, 0))
                                                                        .orElse(0)))
                                                .orElse(false))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> action.blockingMinion().ifPresent(blocker -> {
                                            boolean isAlly = blocker.optionalCard().map(Card::isAlly).orElse(false);
                                            int available = isAlly
                                                    ? blocker.optionalInteger(Attributes.LIFE, 0)
                                                    : blocker.optionalInteger(Attributes.BLOOD, 0);
                                            if (available >= 2) {
                                                if (isAlly) {
                                                    blocker.set(Attributes.LIFE, available - 2);
                                                } else {
                                                    StandardGameActions.payBlood(blocker, 2);
                                                }
                                            } else {
                                                action.failBlockAndLockOutController();
                                            }
                                        })))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(
                                        isReady(),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        hasBlockingMinion(),
                                        (g, s) -> g.view().currentAction().flatMap(ActionView::blockingMinion)
                                                .map(blocker -> blocker.optionalCard().map(Card::isAlly).orElse(false)
                                                        || (blocker.optionalCard().map(Card::isVampire).orElse(false)
                                                                && blocker.optionalInteger(Attributes.CAPACITY, 0) < g.view()
                                                                        .currentAction().flatMap(ActionView::actingMinion)
                                                                        .map(a -> a.optionalInteger(Attributes.CAPACITY, 0))
                                                                        .orElse(0)))
                                                .orElse(false)))));

        add(cards, PoliticalCardFactories.crusadeWithClanUnlock("100451", "Amsterdam", "Ventrue antitribu"));

        add(cards, PoliticalCardFactories.crusadeAragon("100452"));

        add(cards, PoliticalCardFactories.crusade("100453", "Atlanta"));

        add(cards, PoliticalCardFactories.crusadeWithClanUnlock("100454", "Barcelona", "Tremere antitribu"));

        add(cards, PoliticalCardFactories.crusadeWithClanUnlock("100455", "Berlin", "Lasombra"));

        add(cards, PoliticalCardFactories.crusadeWithClanUnlock("100456", "Brussels", "Toreador antitribu"));

        add(cards, PoliticalCardFactories.crusade("100457", "Chicago"));

        add(cards, PoliticalCardFactories.crusade("100458", "Detroit"));

        add(cards, PoliticalCardFactories.crusadeWithClanUnlock("100459", "Dublin", "Gangrel antitribu"));

        add(cards, PoliticalCardFactories.crusade("100460", "Frankfurt"));

        add(cards, PoliticalCardFactories.crusadeWithClanUnlock("100461", "Geneva", "Malkavian antitribu"));

        add(cards, PoliticalCardFactories.crusade("100462", "Houston"));

        add(cards, PoliticalCardFactories.crusadeWithClanUnlock("100463", "Istanbul", "Tzimisce"));

        add(cards, PoliticalCardFactories.crusadeWithClanUnlock("100464", "London", "Nosferatu antitribu"));

        add(cards, PoliticalCardFactories.crusade("100465", "Mexico City"));

        add(cards, PoliticalCardFactories.crusade("100466", "Miami"));

        add(cards, PoliticalCardFactories.crusade("100467", "New York"));

        add(cards, PoliticalCardFactories.crusade("100468", "Paris"));

        add(cards, PoliticalCardFactories.crusade("100469", "Philadelphia"));

        add(cards, PoliticalCardFactories.crusade("100470", "Pittsburgh"));

        add(cards, PoliticalCardFactories.crusadeWithClanUnlock("100471", "Rome", "Brujah antitribu"));

        add(cards, PoliticalCardFactories.crusade("100472", "Toronto"));

        add(cards, PoliticalCardFactories.crusadeWithClanUnlock("100473", "Washington, D.C.", "Ventrue antitribu"));

        add(cards, CardBuilder.create("100474")
                        .name("The Crusader Sword")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(allOf(isMinion(), anyOf(hasTrait("trueFaith"), isImbued())))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100475")
                                        .name("Cry Wolf")
                                        .type("Ally")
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

        add(cards, CardBuilder.create("100476")
                                        .name("Crypt's Sons")
                                        .type("Retainer")
                                        .sect(Sect.ANARCH)
                                        .subtype("Mortal")
                                        .life(3)
                                        .unique()
                                        .poolCost(1)
                                        .retainerCombatDamage(1, false)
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

        add(cards, ActionWave16Factories.crypticMission("100477"));

        add(cards, CardBuilder.create("100478")
                        .name("Cryptic Rider")
                        .type("Action Modifier")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(isVampire())
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, ActionWave16Factories.cullTheHerd("100479"));

        add(cards, MasterWave21Factories.cultivatedBloodShortage("100480"));

        add(cards, PoliticalWave22Factories.cunctatorMotion("100481"));

        add(cards, CardBuilder.create("100482")
                                        .name("Curmudgeon")
                                        .type("Master")
                                        .trifle()
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, true, false))
                                        .providedGameAction(StandardGameActions.curmudgeonChooseTarget()));

        add(cards, CardBuilder.create("100483")
                                        .name("Curse of Nitocris")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102313")
                                        .name("Cursed Abattoir")
                                        .type("Master")
                                        .path("Death and the Soul")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                        hasPath("Death and the Soul")))))
                                        .providedGameAction(StandardGameActions.cursedAbattoirBleed())
                                        .trigger(TriggerDefinitionBuilder.create("102313:zombie_burned")
                                                        .name("Cursed Abattoir: Gain Counter on Zombie Burn")
                                                        .onCardBurned()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(abattoir -> {
                                                                                UUID burnedId = context.subjectId();
                                                                                UUID prevCtrl = context.previousControllerId()
                                                                                                .orElse(null);
                                                                                if (burnedId == null || !game.hasView(burnedId)
                                                                                                || !abattoir.controllerId()
                                                                                                                .equals(prevCtrl)) {
                                                                                        return;
                                                                                }
                                                                                boolean isZombie = game.getView(burnedId)
                                                                                                .optionalCard()
                                                                                                .map(c -> "Zombie"
                                                                                                                .equalsIgnoreCase(
                                                                                                                                c.get(Card.SUBTYPE)))
                                                                                                .orElse(false);
                                                                                if (isZombie) {
                                                                                        abattoir.set(Attributes.COUNTERS,
                                                                                                        abattoir.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0) + 1);
                                                                                }
                                                                        }))));
    }
}
