package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;
import static net.vekn.vtes.effects.standard.StandardGameActions.*;

/**
 * Standard Action library card registrations (Shard 8: 81 cards, {@code Sacrificial Lamb}
 * through {@code Tumnimos}).
 */
public final class ActionCardsStoT {

    private ActionCardsStoT() {
    }

    /**
     * Registers part 1 of ActionCardsStoT (35 cards: {@code 101672}–{@code 101809}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, ActionShard8StubHelpersSaToSh.sacrificialLamb("101672"));
        add(cards, ActionShard8StubHelpersSaToSh.sanguineInstruction("101680"));
        add(cards, ActionShard8StubHelpersSaToSh.scarletLore("101688"));
        add(cards, ActionShard8StubHelpersSaToSh.schreckNet("101690"));

        add(cards, CardBuilder.create("101698")
                .name("Scouting Mission")
                .type(CardTypes.ACTION)
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("dom"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    addBloodToUncontrolledTarget(action, 2);
                                    game.view().appendCurrentActionLogDetail(
                                            "Added 2 blood to younger uncontrolled vampire");
                                }))
                        .argument(StandardGameActions.youngerUncontrolledVampireTargetArgument(
                                Attributes.TARGET_CARD)
                                .withTargetActionLabel(StandardGameActions.addBloodTargetActionLabel(2)))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReadyAndUnlocked(), hasYoungerUncontrolledVampire()))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionShard8StubHelpersSaToSh.scrounging("101700"));
        add(cards, ActionShard8StubHelpersSaToSh.seedsOfCorruption("101713"));
        add(cards, ActionShard8StubHelpersSaToSh.senseDeath("101716"));
        add(cards, ActionShard8StubHelpersSaToSh.senseVitality("101720"));
        add(cards, ActionShard8StubHelpersSaToSh.sensoryDeprivation("101721"));
        add(cards, ActionShard8StubHelpersSaToSh.sensoryOverload("101722"));
        add(cards, ActionShard8StubHelpersSaToSh.setsCurse("101731"));
        add(cards, ActionShard8StubHelpersSaToSh.shadowOfTaint("101739"));
        add(cards, ActionShard8StubHelpersSaToSh.shadowOfTheBeast("101740"));
        add(cards, ActionShard8StubHelpersSaToSh.shadowTwin("101746"));
        add(cards, ActionShard8StubHelpersSaToSh.shadowedEyes("101747"));
        add(cards, ActionShard8StubHelpersSaToSh.sharedNightmare("101755"));
        add(cards, ActionShard8StubHelpersSaToSh.shatterTheGate("101757"));
        add(cards, ActionShard8StubHelpersSaToSh.shattering("101759"));
        add(cards, ActionShard8StubHelpersSaToSh.shatteringCrescendo("101761"));

        add(cards, ActionShard8StubHelpersSheToSou.sheepdog("101762"));
        add(cards, ActionShard8StubHelpersSheToSou.shellBreak("101763"));
        add(cards, ActionShard8StubHelpersSheToSou.shepherdsInnocence("101765"));

        add(cards, CardBuilder.create("101772")
                .name("Show of Force")
                .type(CardTypes.ACTION)
                .disciplines("pot pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithAll("pot", "pre"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithAllSuperior("pot", "pre"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionShard8StubHelpersSheToSou.shroudOfDecay("102295"));
        add(cards, ActionShard8StubHelpersSheToSou.sibylsTongue("101777"));
        add(cards, ActionShard8StubHelpersSheToSou.siphon("101784"));
        add(cards, ActionShard8StubHelpersSheToSou.siresCommandChilderInherit("101787"));
        add(cards, ActionShard8StubHelpersSheToSou.sixthTraditionDestruction("101788"));
        add(cards, ActionShard8StubHelpersSheToSou.skaald("101789"));
        add(cards, skullduggery("101796"));
        add(cards, slaughteringTheHerd("101801"));
        add(cards, ActionShard8StubHelpersSheToSou.sleepOfReason("101803"));
        add(cards, ActionShard8StubHelpersSheToSou.sleightOfHand("101806"));
        add(cards, smashAndGrab("101809"));
    }

    /**
     * Registers part 2 of ActionCardsStoT (35 cards: {@code 101819}–{@code 101977}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101819")
                .name("Social Charm")
                .type(CardTypes.ACTION)
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("pre"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (resolveBleedAction(game, action) >= 1) {
                                        gainActingPlayerPool(action, 1);
                                    }
                                }))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionShard8StubHelpersSheToSou.songOfPan("101826"));
        add(cards, ActionShard8StubHelpersSheToSou.songsOfTheDistantVitae("101828"));
        add(cards, ActionShard8StubHelpersSheToSou.soulDecoration("101830"));
        add(cards, ActionShard8StubHelpersSheToSou.soulFeasting("101831"));
        add(cards, ActionShard8StubHelpersSheToSou.soulOfTheEarth("101833"));
        add(cards, ActionShard8StubHelpersSheToSou.soulPainting("101834"));

        add(cards, ActionShard8StubHelpersSowToSum.soulScan("101835"));
        add(cards, ActionShard8StubHelpersSowToSum.soundOfABreakingOath("101837"));
        add(cards, ActionShard8StubHelpersSowToSum.sowingDissension("101838"));
        add(cards, ActionShard8StubHelpersSowToSum.speedOfThought("101844"));
        add(cards, ActionShard8StubHelpersSowToSum.spellOfLife("101845"));
        add(cards, ActionShard8StubHelpersSowToSum.spiritClaws("101847"));
        add(cards, ActionShard8StubHelpersSowToSum.spiritMarionette("101848"));
        add(cards, splitTheVeil("102297"));
        add(cards, ActionShard8StubHelpersSowToSum.theStatusPerfectus("101863"));
        add(cards, ActionShard8StubHelpersSowToSum.stealTheMind("101865"));
        add(cards, ActionShard8StubHelpersSowToSum.stealingYears("101866"));
        add(cards, ActionShard8StubHelpersSowToSum.steelyTenacity("101869"));
        add(cards, ActionShard8StubHelpersSowToSum.sudarioRefraction("101895"));
        add(cards, ActionShard8StubHelpersSowToSum.summonHistory("101897"));
        add(cards, ActionShard8StubHelpersSowToSum.summonSoul("101898"));
        add(cards, ActionShard8StubHelpersSowToSum.summonTheAbyss("101900"));
        add(cards, ActionShard8StubHelpersSowToSum.summonTheSerpent("101901"));
        add(cards, ActionShard8StubHelpersSowToSum.theSummoning("101902"));

        add(cards, ActionShard8StubHelpersSunToTu.sunriseService("101903"));
        add(cards, ActionShard8StubHelpersSunToTu.suspensionOfDisbelief("101911"));
        add(cards, ActionShard8StubHelpersSunToTu.tattooSignal("101946"));
        add(cards, ActionShard8StubHelpersSunToTu.tauntTheCagedBeast("101947"));
        add(cards, ActionShard8StubHelpersSunToTu.temptation("101954"));
        add(cards, ActionShard8StubHelpersSunToTu.thanksForTheDonation("101964"));
        add(cards, ActionShard8StubHelpersSunToTu.thinBloodedSeer("101971"));

        add(cards, CardBuilder.create("101972")
                .name("Thing")
                .type(CardTypes.ACTION)
                .clan("Gangrel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .description("Add 2 blood to a Gangrel in your uncontrolled region")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    addBloodToUncontrolledTarget(action, 2);
                                    game.view().appendCurrentActionLogDetail(
                                            "Added 2 blood to uncontrolled Gangrel");
                                }))
                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                Attributes.TARGET_CARD,
                                allOf(isVampire(), hasClan(Clan.GANGREL)))
                                .withTargetActionLabel(StandardGameActions.addBloodTargetActionLabel(2)))
                        .assignable(vampireOfClan(Clan.GANGREL))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                hasUncontrolledVampireMatching(allOf(isVampire(), hasClan(Clan.GANGREL)))))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionShard8StubHelpersSunToTu.thirdTraditionProgeny("101973"));
        add(cards, ActionShard8StubHelpersSunToTu.threadingThePathOfOrpheus("101977"));
    }

    /**
     * Registers part 3 of ActionCardsStoT (11 cards: {@code 101981}–{@code 102046}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, ActionShard8StubHelpersSunToTu.thronesCrumble("101981"));

        add(cards, CardBuilder.create("101984")
                .name("Tier of Souls")
                .type(CardTypes.ACTION)
                .disciplines("ani")
                .maxOnePerMinion()
                .actionModifier(LibraryActionModifiers.attachedBleedBonus(1, true))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> StandardGameActions
                                        .resolveTierOfSoulsAction(game, action, false)))
                        .description("Target minion burns 1 blood or life; acting vampire gains 1 blood")
                        .argument(StandardGameActions.preyMinionWithBloodOrLifeTargetArgument())
                        .assignable(vampireWith("ani"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                StandardGameActions.hasPreyMinionWithBloodOrLife()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> StandardGameActions
                                        .resolveTierOfSoulsAction(game, action, true)))
                        .description("Burn 1 blood or life from prey's minion; gain 1 blood; attach for +1 bleed")
                        .argument(StandardGameActions.preyMinionWithBloodOrLifeTargetArgument())
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                StandardGameActions.hasPreyMinionWithBloodOrLife(),
                                (game, subject) -> !StandardGameActions.hasAttachedCard(subject, "101984")))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(StandardGameActions.burnInPlayCardAction("101984")));

        add(cards, ActionShard8StubHelpersSunToTu.totalInsanity("101997"));
        add(cards, touchOfValeren("102262"));
        add(cards, ActionShard8StubHelpersSunToTu.trainer("102007"));
        add(cards, ActionShard8StubHelpersSunToTu.travelersObeyTheTenets("102013"));
        add(cards, ActionShard8StubHelpersSunToTu.treatTheSickMind("102016"));
        add(cards, ActionShard8StubHelpersSunToTu.theTrickOfTheDanya("102024"));
        add(cards, ActionShard8StubHelpersSunToTu.triolesRevenge("102025"));
        add(cards, ActionShard8StubHelpersSunToTu.truthOfBlood("102045"));
        add(cards, ActionShard8StubHelpersSunToTu.tumnimos("102046"));
    }

    private static CardBuilder skullduggery(String id) {
        return ActionCardHelpers.actionCard(id, "Skullduggery", "obf pre pro", 0)
                .sect(Sect.ANARCH)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver"))
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder slaughteringTheHerd(String id) {
        return CardBuilder.create(id)
                .name("Slaughtering the Herd")
                .type(CardTypes.ACTION)
                .disciplines("dom")
                .bloodCost(2)
                .actionModifier(LibraryActionModifiers.actionCardAlliesCannotBlockBleed())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("dom"))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    UUID predId = action.actingPlayer().predatorId();
                                    if (predId == null || !isReady().test(game, actor)) {
                                        return;
                                    }
                                    action.sourceCard().ifPresent(card -> action.targetMinion()
                                            .filter(t -> !t.isAnyContested()
                                                    && predId.equals(t.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && isVampire().test(game, t)
                                                    && anyOf(isReady(), inRegion(Region.TORPOR)).test(game, t))
                                            .ifPresent(target -> {
                                                card.set(Attributes.CONTROLLER, target.controllerId());
                                                card.moveTo(Region.IN_PLAY);
                                                card.set(Attributes.ACTING_MINION, action.actingMinionId());
                                                target.attachView(card);
                                                card.syncProvidedGameActions();
                                                game.view().fireTriggersNow(
                                                        TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                                game.reconcile();
                                            }));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire controlled by your predator to receive Slaughtering the Herd")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    PlayerView actorPlayer = av.game().view().player(av.controllerId());
                                    UUID predId = actorPlayer.predatorId();
                                    if (predId == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> !v.isAnyContested()
                                                    && predId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && isVampire().test(av.game(), v)
                                                    && anyOf(isReady(), inRegion(Region.TORPOR)).test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(readyWithBlood(2), (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            UUID predId = game.view().player(subject.controllerId()).predatorId();
                            return predId != null && game.views().anyMatch(
                                    v -> !v.isAnyContested()
                                            && predId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && isVampire().test(game, v)
                                            && anyOf(isReady(), inRegion(Region.TORPOR)).test(game, v));
                        }))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_self")
                        .name("Slaughtering the Herd: Burn 4 Blood to Burn")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReady(), canPayBlood(4)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> av.subject().ifPresent(vampire -> {
                            StandardGameActions.payBlood(vampire, 4);
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned 4 blood to burn Slaughtering the Herd");
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_caster_leave_ready")
                        .name("Slaughtering the Herd: Burn When Acting Vampire Leaves Ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(card -> {
                            if (!card.isInPlay()) {
                                return;
                            }
                            UUID leftId = context.subjectId();
                            if (leftId != null
                                    && card.optionalId(Attributes.ACTING_MINION).map(leftId::equals).orElse(false)) {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            }
                        })));
    }

    private static CardBuilder smashAndGrab(String id) {
        return CardBuilder.create(id)
                .name("Smash and Grab")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .disciplines("ani dem pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_CARD))
                                .resolveAction((game, action) -> action.targetCard()
                                        .filter(t -> t.isInPlay() && !t.isAnyContested()
                                                && ((isAlly().test(game, t) && isReady().test(game, t))
                                                || CardTypes.RETAINER.equalsIgnoreCase(t.get(Card.TYPE))))
                                        .ifPresent(target -> {
                                            int remaining = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - 2);
                                            target.set(Attributes.LIFE, remaining);
                                            if (remaining <= 0) {
                                                if (isAlly().test(game, target)) {
                                                    // [ANK 20220507]: preserve BURNED_BY_MINION & Trophy hooks
                                                    game.queue().push(Events.changeMinionRegion(
                                                            target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                                                } else {
                                                    StandardGameActions.burnPermanentToAshHeap(game, target);
                                                }
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a ready ally or retainer to burn 2 life from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && ((isAlly().test(av.game(), v) && isReady().test(av.game(), v))
                                                || CardTypes.RETAINER.equalsIgnoreCase(v.get(Card.TYPE))))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> game != null && game.views()
                                .anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                                        && ((isAlly().test(game, v) && isReady().test(game, v))
                                        || CardTypes.RETAINER.equalsIgnoreCase(v.get(Card.TYPE))))))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView ap = action.actingPlayer();
                                    UUID predId = ap.predatorId();
                                    UUID preyId = ap.preyId();
                                    action.targetCard()
                                            .filter(t -> isLocationPermanent().test(game, t)
                                                    && !ap.id().equals(t.controllerId())
                                                    && (t.controllerId().equals(predId)
                                                    || t.controllerId().equals(preyId)))
                                            .ifPresent(target -> StandardGameActions.burnPermanentToAshHeap(game, target));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location controlled by your predator or prey to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> {
                                    PlayerView actorPlayer = av.game().view().player(av.controllerId());
                                    UUID predId = actorPlayer.predatorId();
                                    UUID preyId = actorPlayer.preyId();
                                    return av.game().views()
                                            .filter(v -> isLocationPermanent().test(av.game(), v)
                                                    && !actorPlayer.id().equals(v.controllerId())
                                                    && (v.controllerId().equals(predId)
                                                    || v.controllerId().equals(preyId)))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            PlayerView actorPlayer = game.view().player(subject.controllerId());
                            UUID predId = actorPlayer.predatorId();
                            UUID preyId = actorPlayer.preyId();
                            return game.views().anyMatch(
                                    v -> isLocationPermanent().test(game, v)
                                            && !actorPlayer.id().equals(v.controllerId())
                                            && (v.controllerId().equals(predId)
                                            || v.controllerId().equals(preyId)));
                        }))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder splitTheVeil(String id) {
        return CardBuilder.create(id)
                .name("Split the Veil")
                .type(CardTypes.ACTION)
                .clan("Hecata")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.moveTo(Region.IN_PLAY);
                                    card.set(Attributes.COUNTERS, 2);
                                    card.syncProvidedGameActions();
                                    game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                    game.reconcile();
                                    game.view().appendCurrentActionLogDetail("entered play with 2 counters");
                                })))
                        .assignable(vampireOfClan(Clan.HECATA))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_counter")
                        .name("Split the Veil: Burn 1 Counter")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && subject instanceof PlayerView player
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn()
                                && player.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                && !player.isUsedThisTurn("102297:2"))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView player = av.controller().as(PlayerView.class);
                            card.markUsedThisTurn();
                            if (!player.isUsedThisTurn("102297:1")) {
                                player.markUsedThisTurn("102297:1");
                            } else {
                                player.markUsedThisTurn("102297:2");
                            }
                            int remaining = Math.max(0, card.optionalInteger(Attributes.COUNTERS, 0) - 1);
                            card.set(Attributes.COUNTERS, remaining);
                            if (remaining == 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                boolean hasTarget = player.ashHeap().stream()
                                        .anyMatch(v -> v.optionalCard()
                                                .map(c -> c.isAlly() && StandardGameActions.isWraithOrZombieCard(c))
                                                .orElse(false)
                                                && !game.wouldSelfContest(player.id(), v));
                                if (hasTarget) {
                                    StandardGameActions.openFollowUpPrompt(
                                            game, StandardGameActions.SPLIT_THE_VEIL_RESURRECT,
                                            player.id(), player.id(), null);
                                }
                            }
                        })));
    }

    private static CardBuilder touchOfValeren(String id) {
        return CardBuilder.create(id)
                .name("Touch of Valeren")
                .type("Action / Combat")
                .clan("Salubri")
                .disciplines("for")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent_other")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(Integer.MAX_VALUE)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(StandardGameActions::resolveTouchOfValerenAction))
                        .argument(StandardGameActions.minionTargetArgument(isReady(), Region.READY))
                        .assignable(allOf(vampireWith("for"), hasClan(Clan.SALUBRI)))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(vampireWith("for"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(canPayBlood(1), hasOpposingMinionDamage()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .nonCombatant()
                        .assignable(allOf(vampireWithSuperior("for"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(
                                canPayBlood(1),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentCombat()
                                        .filter(combat -> combat.step() == CombatStep.DAMAGE_RESOLUTION
                                                && !combat.isCombatant(subject.id())
                                                && !combat.hasCombatUsedAction(id + ":for_prevent:" + subject.id()))
                                        .map(combat -> combat.pendingDamagePackets().stream()
                                                .anyMatch(p -> p.remaining() > 0
                                                        && !p.unpreventable()
                                                        && p.sourceKind() == DamageSourceKind.MINION
                                                        && Objects.equals(p.sourceEntityId(),
                                                                combat.opposingMinionId(p.targetMinionId()))
                                                        && subject.controllerId().equals(
                                                                game.getView(p.targetMinionId()).controllerId())))
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, actionView) -> {
                            net.vekn.vtes.views.CombatView combat = game.view().mandatoryCurrentCombat();
                            actionView.subject().ifPresent(subject -> combat.pendingDamagePackets().stream()
                                    .filter(p -> p.remaining() > 0
                                            && !p.unpreventable()
                                            && p.sourceKind() == DamageSourceKind.MINION
                                            && Objects.equals(p.sourceEntityId(),
                                                    combat.opposingMinionId(p.targetMinionId()))
                                            && subject.controllerId().equals(
                                                    game.getView(p.targetMinionId()).controllerId()))
                                    .map(DamagePacket::targetMinionId)
                                    .findFirst()
                                    .ifPresent(beneficiaryId -> {
                                        combat.markCombatUsedAction(id + ":for_prevent:" + subject.id());
                                        CombatEffectView effect = CombatEffectView.builder(game)
                                                .combatId(combat.id())
                                                .definitionId(id + ":prevent_other")
                                                .duration(CombatEffectDuration.ROUND)
                                                .usesRemaining(1)
                                                .index(combat.nextEffectSequence())
                                                .subjectId(beneficiaryId)
                                                .cardId(id)
                                                .build();
                                        combat.attachView(effect);
                                        combat.reconcile();
                                    }));
                        }));
    }
}
