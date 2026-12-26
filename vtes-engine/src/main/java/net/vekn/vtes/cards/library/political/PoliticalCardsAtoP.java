package net.vekn.vtes.cards.library.political;

import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.arguments.AllocationArgument;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionTokens;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.PoliticalReferendumActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Political library card registrations (141 cards, alphabetical).
 */
public final class PoliticalCardsAtoP {

    private PoliticalCardsAtoP() {
    }

    /**
     * Registers part 1 of PoliticalCardsAtoP (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, alastor("100038"));

        add(cards, CardBuilder.create("100056")
                .name("Anarch Salon")
                .type("Political Action")
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed(StandardGameActions::resolveAnarchSalon))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100059")
                .name("Anarchist Uprising")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed(StandardGameActions::resolveAncillaEmpowerment))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())));

        add(cards, anathema("100060"));

        add(cards, ancientInfluence("100064"));

        add(cards, CardBuilder.create("100065")
                .name("Ancilla Empowerment")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed(StandardGameActions::resolveAncillaEmpowerment))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100084")
                .name("Archon")
                .type("Political Action")
                .trigger(LibraryActionModifiers.archonBlockAttemptBloodBurnTrigger())
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder("100084")
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.isInPlay()
                                                        && !v.isAnyContested()
                                                        && vampireOfSect(Sect.CAMARILLA).test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.sourceCard().ifPresent(card -> ref
                                        .optionalId(Attributes.TARGET_MINION)
                                        .map(game::getView)
                                        .filter(View::isInPlay)
                                        .ifPresent(target -> {
                                            card.moveTo(Region.IN_PLAY);
                                            card.set(Attributes.CONTROLLER, target.controllerId());
                                            target.attachView(card);
                                            card.syncProvidedGameActions();
                                            game.reconcile();
                                        }))))
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("100084:enter_combat")
                        .name("Archon: Enter Combat")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v)
                                        && isReady().test(game, v)
                                        && !subject.controllerId().equals(v.controllerId()))))
                        .usable(providerAttachedToSubject())
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(isVampire(), isReady()))))
                .providedGameAction(GameActionDefinitionBuilder.create("100084:burn_referendum")
                        .name("Archon: Call Referendum to Burn")
                        .political(ReferendumDefinition.builder("100084:burn_referendum")
                                .resolvePassed((game, ref) -> ref.sourceCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(archon -> StandardGameActions.burnPermanentToAshHeap(game, archon))))
                        .assignable(vampireOfSect(Sect.CAMARILLA))
                        .usable(isReadyAndUnlocked())
                        .usable(providerInPlay()))
                .trigger(net.vekn.vtes.triggers.TriggerDefinitionBuilder.create("100084:no_blood_hunt")
                        .name("Archon: No Blood Hunt on Attached Vampire")
                        .onBloodHuntStart()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .flatMap(View::attachedToId)
                                .filter(hostId -> context.diableristId().filter(hostId::equals).isPresent())
                                .ifPresent(hostId -> {
                                    UUID refId = context.subjectId();
                                    if (refId != null && game.hasView(refId)
                                            && game.getView(refId) instanceof net.vekn.vtes.views.ReferendumView ref) {
                                        ref.cancelBloodHuntStart();
                                    }
                                }))));

        add(cards, autarkisPersecution("100115"));

        add(cards, autoDaFe("100116"));

        add(cards, CardBuilder.create("100131")
                .name("Banishment")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.youngerReadyVampireTargetArgument(Attributes.TARGET_MINION))
                                .resolvePassed(StandardGameActions::resolveBanishment))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), hasYoungerReadyVampire()))));

        add(cards, PoliticalCardHelpers.clanJusticar("102268", "Banu Haqim"));

        add(cards, benefitPerformance("100151"));

        add(cards, beyondReproach("100158"));

        add(cards, bloodSiege("100210"));

        add(cards, brinksmanship("100255"));

        add(cards, PoliticalCardHelpers.clanJusticar("100262", "Brujah"));

        add(cards, camarillaExemplary("100284"));

        add(cards, camarillaThreat("100285"));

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

        add(cards, cantTakeItWithYou("100289"));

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
                                                && !v.isAnyContested()
                                                && isVampire().test(game, v)
                                                && hasSect(Sect.SABBAT).test(game, v)
                                                && !PoliticalCardHelpers.hasPersonaNonGrata(v)
                                                && v.integerValue(Attributes.CAPACITY, 0).value() >= 7)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, codeOfMilanSuspended("100371"));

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

        add(cards, commandOfTheHarpies("100382"));

        add(cards, confiscation("102271"));

        add(cards, CardBuilder.create("100410")
                .name("Consanguineous Boon")
                .type("Political Action")
                .boon()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.clanArgument(Attributes.CLAN))
                                .resolvePassed((game, referendum) -> {
                                    Clan chosen = referendum.optionalString(Attributes.CLAN)
                                            .flatMap(Clan::fromName)
                                            .orElse(null);
                                    if (chosen == null) {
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

        add(cards, consanguineousCondemnation("100411"));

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

        add(cards, corruptionsPurge("100431"));

        add(cards, PoliticalCardHelpers.crusadeWithClanUnlock("100451", "Amsterdam", "Ventrue antitribu"));

        add(cards, crusadeAragon("100452"));

        add(cards, PoliticalCardHelpers.crusade("100453", "Atlanta"));

        add(cards, PoliticalCardHelpers.crusadeWithClanUnlock("100454", "Barcelona", "Tremere antitribu"));

        add(cards, PoliticalCardHelpers.crusadeWithClanUnlock("100455", "Berlin", "Lasombra"));

        add(cards, PoliticalCardHelpers.crusadeWithClanUnlock("100456", "Brussels", "Toreador antitribu"));
    }

    /**
     * Registers part 2 of PoliticalCardsAtoP (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, PoliticalCardHelpers.crusade("100457", "Chicago"));

        add(cards, PoliticalCardHelpers.crusade("100458", "Detroit"));

        add(cards, PoliticalCardHelpers.crusadeWithClanUnlock("100459", "Dublin", "Gangrel antitribu"));

        add(cards, PoliticalCardHelpers.crusade("100460", "Frankfurt"));

        add(cards, PoliticalCardHelpers.crusadeWithClanUnlock("100461", "Geneva", "Malkavian antitribu"));

        add(cards, PoliticalCardHelpers.crusade("100462", "Houston"));

        add(cards, PoliticalCardHelpers.crusadeWithClanUnlock("100463", "Istanbul", "Tzimisce"));

        add(cards, PoliticalCardHelpers.crusadeWithClanUnlock("100464", "London", "Nosferatu antitribu"));

        add(cards, PoliticalCardHelpers.crusade("100465", "Mexico City"));

        add(cards, PoliticalCardHelpers.crusade("100466", "Miami"));

        add(cards, PoliticalCardHelpers.crusade("100467", "New York"));

        add(cards, PoliticalCardHelpers.crusade("100468", "Paris"));

        add(cards, PoliticalCardHelpers.crusade("100469", "Philadelphia"));

        add(cards, PoliticalCardHelpers.crusade("100470", "Pittsburgh"));

        add(cards, PoliticalCardHelpers.crusadeWithClanUnlock("100471", "Rome", "Brujah antitribu"));

        add(cards, PoliticalCardHelpers.crusade("100472", "Toronto"));

        add(cards, PoliticalCardHelpers.crusadeWithClanUnlock("100473", "Washington, D.C.", "Ventrue antitribu"));

        add(cards, cunctatorMotion("100481"));

        add(cards, deployTheHand("100525"));

        add(cards, CardBuilder.create("100557")
                .name("Disputed Territory")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.anyInPlayLocationTargetArgument(Attributes.TARGET_CARD))
                                .term(StandardGameActions.anyActivePlayerTargetArgument(Attributes.TARGET_PLAYER))
                                .resolvePassed(StandardGameActions::resolveDisputedTerritory))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(isLocationPermanent())))));

        add(cards, diversity("100564"));

        add(cards, dogsOfWar("100569"));

        add(cards, CardBuilder.create("100570")
                .name("Domain Challenge")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed(StandardGameActions::resolveDomainChallenge))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())));

        add(cards, dramaticUpheaval("100583"));

        add(cards, eatTheRich("100605"));

        add(cards, theEldestCommandUndeath("100623"));

        add(cards, CardBuilder.create("102318")
                .name("Empires Fall")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.empiresFallPlayersArgument())
                                .resolvePassed(StandardGameActions::resolveEmpiresFall))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(isReadyAndUnlocked())));

        add(cards, exclusionPrinciple("100671"));

        add(cards, excommunication("100672"));

        add(cards, CardBuilder.create("102276")
                .name("Expulsion")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.isInPlay()
                                                        && !v.isAnyContested()
                                                        && isMinion().test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .selections(0, 2)
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    String raw = ref.optionalString(Attributes.TARGET_MINIONS).orElse("");
                                    if (raw.isBlank()) {
                                        return;
                                    }
                                    UUID callerPlayerId = ref.callingPlayerId();
                                    for (String token : raw.split(",")) {
                                        String trimmed = token.trim();
                                        if (!trimmed.isEmpty()) {
                                            UUID minionId = UUID.fromString(trimmed);
                                            TimedMinionRestrictions.applySilence(
                                                    game.getView(minionId), EffectDuration.END_OF_TURN, callerPlayerId, "102276");
                                        }
                                    }
                                }))
                        .assignable(vampireWithTitle(Title.PRIMOGEN, Title.PRINCE))
                        .usable(isReadyAndUnlocked())));

        add(cards, fanfareForElysium("100700"));

        add(cards, theFinalNights("100731"));

        add(cards, findingThePath("100732"));

        add(cards, firebrand("100736"));

        add(cards, firstTraditionTheMasquerade("100737"));
    }

    /**
     * Registers part 3 of PoliticalCardsAtoP (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, freeStatesRant("100790"));

        add(cards, PoliticalCardHelpers.clanJusticar("100806", "Gangrel"));

        add(cards, giovanniAcceptance("100829"));

        add(cards, handIntervention("100881"));

        add(cards, hidingInTheOpen("100922"));

        add(cards, hierophant("100923"));

        add(cards, highStakes("100928"));

        add(cards, honorTheElders("100933"));

        add(cards, imperator("100960"));

        add(cards, informationExchange("102383"));

        add(cards, investiture("101003"));

        add(cards, invitationAccepted("101004"));

        add(cards, jerichoFounding("101022"));

        add(cards, justicarRetribution("101031"));

        add(cards, kindredRestructure("101052"));

        add(cards, kindredSegregation("101053"));

        add(cards, CardBuilder.create("101056")
                .name("Kine Resources Contested")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.playerPoolAllocationArgument(Attributes.ALLOCATIONS, 2, 4))
                                .resolvePassed(StandardGameActions::resolvePoolBurnAllocations))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), hasAtLeastActivePlayers(2)))));

        add(cards, kuta("101069"));

        add(cards, PoliticalCardHelpers.clanJusticar("102272", "Lasombra"));

        add(cards, legacyOfPander("101087"));

        add(cards, lextalionis("101099"));

        add(cards, lilyPrelude("101109"));

        add(cards, PoliticalCardHelpers.clanJusticar("101154", "Malkavian"));

        add(cards, markOfTheDamned("101167"));

        add(cards, masqueradeEnforcement("101184"));

        add(cards, theMeddlingOfSemsith("101192"));

        add(cards, mightOfTheCamarilla("101208"));

        add(cards, myKinAgainstTheWorld("101260"));

        add(cards, nationalGuardSupport("101266"));

        add(cards, CardBuilder.create("101271")
                .name("Neonate Breach")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder("101271")
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                                        .entityTypes(EntityType.PLAYER)
                                        .selections(1, 10)
                                        .candidates(av -> av.game().view().players().stream()
                                                .filter(p -> !p.isOusted())
                                                .map(PlayerView::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    String raw = ref.argument(Attributes.TARGET_PLAYERS).orElse("");
                                    if (raw.isBlank()) {
                                        return;
                                    }
                                    for (String token : raw.split(",")) {
                                        String trimmed = token.trim();
                                        if (trimmed.isEmpty()) {
                                            continue;
                                        }
                                        UUID playerId;
                                        try {
                                            playerId = UUID.fromString(trimmed);
                                        } catch (IllegalArgumentException ignored) {
                                            continue;
                                        }
                                        PlayerView player = game.view().players().stream()
                                                .filter(p -> playerId.equals(p.id()) && !p.isOusted())
                                                .findFirst()
                                                .orElse(null);
                                        if (player == null) {
                                            continue;
                                        }
                                        boolean hasYoungVamp = game.views().anyMatch(v -> v.optionalEnum(
                                                Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isAnyContested()
                                                && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && isVampire().test(game, v)
                                                && v.integerValue(Attributes.CAPACITY, 0).value() <= 4);
                                        StandardGameActions.payPool(game, player, hasYoungVamp ? 4 : 1);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())));

        add(cards, PoliticalCardHelpers.clanJusticar("101299", "Nosferatu"));

        add(cards, overseer("101339"));

        add(cards, CardBuilder.create("101353")
                .name("Parity Shift")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.playerWithMorePoolTargetArgument(Attributes.TARGET_PLAYER))
                                .term(StandardGameActions.parityShiftAllocationArgument(Attributes.ALLOCATIONS))
                                .resolvePassed(StandardGameActions::resolveParityShift))
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                        .usable(allOf(isReadyAndUnlocked(), existsOtherPlayerWithMorePool()))));

        add(cards, patsy("101377"));

        add(cards, thePeaceOfKhetamon("101379"));
    }

    /**
     * Registers part 4 of PoliticalCardsAtoP (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, peaceTreaty("101380"));

        add(cards, permanentVacation("101390"));

        add(cards, perpetualCare("101391"));

        add(cards, personaNonGrata("101393"));

        add(cards, politicalFlux("101414"));

        add(cards, politicalStranglehold("101417"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101447", "Amsterdam"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101448", "Athens", "Tremere"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101449", "Atlanta"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101450", "Barcelona", "Tremere"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101451", "Berlin", "Ventrue"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101452", "Boston"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101453", "Brussels", "Nosferatu"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101454", "Cairo", "Ventrue"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101455", "Chicago"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101456", "Cleveland"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101457", "Dallas"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101458", "Dublin"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101459", "Frankfurt"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101460", "Geneva", "Ventrue"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101461", "Glasgow", "Gangrel"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101462", "Houston"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanLockAndVotes("101463", "Istanbul", "Banu Haqim"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101464", "London"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101465", "Miami"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101466", "Monaco", "Toreador"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101467", "Paris", "Toreador"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101468", "Rome", "Brujah"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101469", "Seattle"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanCapacity("101470", "Stockholm", "Malkavian"));

        add(cards, PoliticalCardHelpers.praxisSeizureWithClanLockAndVotes("101471", "Venice", "Giovanni"));

        add(cards, PoliticalCardHelpers.praxisSeizure("101472", "Washington, D.C."));

        add(cards, PoliticalCardHelpers.praxisSeizure("102307", "York"));

        add(cards, praxisSolomon("101473"));

        add(cards, protectThineOwn("101499"));
    }

    /**
     * Registers part 5 of PoliticalCardsAtoP (1 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        add(cards, publicVilification("101514"));
    }

    private static final String TARGET_COUNTER_ATTR = "deployTheHandCounter";

    /**
     * Builds {@code Alastor} ({@code 100038}): requires Justicar or Inner Circle; choose a ready
     * Camarilla vampire -> attach (max 1), equip first equipment from library if available at half
     * cost rounded down; host gets +1 stealth D enter-combat action and cannot commit diablerie.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static AttributeEffect booleanTrueEffect(String attributeName, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null
                        ? current.alter(Boolean.TRUE.toString(), description)
                        : Value.of(Boolean.TRUE.toString(), description);
            }
        };
    }

    private static boolean wasOncePerGamePlayed(Game game, String cardId, String legacyFlag) {
        if (legacyFlag != null && game.view().optionalBoolean(legacyFlag, false)) {
            return true;
        }
        String raw = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        return java.util.Arrays.asList(raw.split(",")).contains(cardId);
    }

    private static CardBuilder alastor(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                isReady(), vampireOfSect(Sect.CAMARILLA), notHasAttachedCard(id));
        String equipPromptId = id + ":equip";
        GameActionDefinition equipPrompt = GameActionDefinitionBuilder.create(equipPromptId)
                .name("Alastor: Search Library for Equipment (Optional)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose up to 1 equipment card from your library to equip on the Alastor")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .selections(0, 1)
                        .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                .filter(c -> c.optionalCard()
                                        .map(cd -> cd.get(Card.TYPE) != null
                                                && cd.get(Card.TYPE).contains("Equipment"))
                                        .orElse(false))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    PlayerView caller = game.view().player(av.controllerId());
                    View target = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(eq -> target != null && target.isInPlay()
                                    && eq.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                    && caller.id().equals(eq.ownerId()))
                            .ifPresent(eq -> {
                                int poolCost = parseCost(eq.optionalCard()
                                        .map(cd -> cd.get(Card.POOL_COST)).orElse(null)) / 2;
                                int bloodCost = parseCost(eq.optionalCard()
                                        .map(cd -> cd.get(Card.BLOOD_COST)).orElse(null)) / 2;
                                if (poolCost > 0 && caller.pool() >= poolCost) {
                                    StandardGameActions.payPool(game, caller, poolCost);
                                }
                                if (bloodCost > 0
                                        && target.optionalInteger(Attributes.BLOOD, 0) >= bloodCost) {
                                    StandardGameActions.payBlood(target, bloodCost);
                                }
                                eq.set(Attributes.CONTROLLER, target.controllerId());
                                eq.moveTo(Region.IN_PLAY);
                                target.attachView(eq);
                                eq.syncProvidedGameActions();
                            });
                    caller.reconcile();
                    caller.shuffle(caller.library());
                    game.reconcile();
                })
                .build();

        return CardBuilder.create(id)
                .name("Alastor")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(booleanTrueEffect(Card.BLOOD_CURSED, "Alastor (cannot commit diablerie)"))
                .providedGameAction(equipPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> {
                                            PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, target);
                                            PlayerView caller = game.view().player(ref.callingPlayerId());
                                            boolean hasEquip = caller.library().stream()
                                                    .anyMatch(c -> c.optionalCard()
                                                            .map(cd -> cd.get(Card.TYPE) != null
                                                                    && cd.get(Card.TYPE).contains("Equipment"))
                                                            .orElse(false));
                                            if (hasEquip) {
                                                StandardGameActions.openFollowUpPrompt(
                                                        game,
                                                        equipPromptId,
                                                        caller.id(),
                                                        caller.id(),
                                                        null,
                                                        Map.of(Attributes.TARGET_MINION, target.id().toString()));
                                            }
                                        })))
                        .assignable(vampireWithTitle(Title.INNER_CIRCLE, Title.JUSTICAR))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Alastor: Enter Combat with Vampire (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .baseStealth(1))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(PoliticalCardHelpers.providerAttachedToMinion())
                        .argument(readyVampireTargetArg()));
    }

    /**
     * Builds {@code Anathema} ({@code 100060}): requires Prince or Justicar; choose a ready
     * vampire -> attach; if attached vampire reaches 0 blood in combat, burn it and opposing
     * controller gains pool equal to its capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder anathema(String id) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), isVampire());
        return CardBuilder.create(id)
                .name("Anathema")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(target -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, target))))
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":combat_burn")
                        .onMinionEnterTorpor()
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> {
                            View card = trigger.source(game).orElse(null);
                            if (card == null
                                    || !card.isInPlay()
                                    || card.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, card)
                                    || card.attachedToId().isEmpty()
                                    || game.view().currentCombat().isEmpty()
                                    || !card.attachedToId().get().equals(ctx.subjectId())) {
                                return;
                            }
                            card.attachedToId()
                                    .filter(game::hasView).map(game::getView)
                                    .ifPresent(host -> {
                                        int cap = PoliticalCardHelpers.capacityOf(host);
                                        game.view().currentCombat().ifPresent(combat -> {
                                            UUID oppId = host.id().equals(combat.actingMinionId())
                                                    ? combat.defendingMinionId()
                                                    : combat.actingMinionId();
                                            if (oppId != null && game.hasView(oppId)) {
                                                PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
                                                PoliticalCardHelpers.gainPool(oppCtrl, cap);
                                            }
                                        });
                                        host.burn(Region.ASH_HEAP);
                                        game.reconcile();
                                    });
                        })
                        .build());
    }

    /**
     * Builds {@code Ancient Influence} ({@code 100064}): max 1 per game; each Methuselah gains
     * pool equal to a ready vampire they control's capacity, then burns 5 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ancientInfluence(String id) {
        return CardBuilder.create(id)
                .name("Ancient Influence")
                .type(CardTypes.POLITICAL_ACTION)
                .oncePerGame()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> game.view().set(PoliticalCardHelpers.PLAYED_ONCE_PREFIX + id, true))
                                .resolvePassed((game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                                    int bestCap = game.views()
                                            .filter(v -> p.id().equals(v.controllerId())
                                                    && isReady().test(game, v) && isVampire().test(game, v))
                                            .mapToInt(PoliticalCardHelpers::capacityOf)
                                            .max().orElse(0);
                                    PoliticalCardHelpers.gainPool(p, bestCap);
                                    StandardGameActions.payPool(game, p, 5);
                                })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !wasOncePerGamePlayed(game, id, PoliticalCardHelpers.PLAYED_ONCE_PREFIX + id))));
    }

    /**
     * Builds {@code Autarkis Persecution} ({@code 100115}): each Methuselah gains 1 pool for each
     * minion they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder autarkisPersecution(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Autarkis Persecution", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                    int minions = (int) game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isMinion().test(game, v)
                                    && anyOf(isReady(), isInTorpor()).test(game, v))
                            .count();
                    PoliticalCardHelpers.gainPool(p, minions);
                }));
    }

    /**
     * Builds {@code Auto-da-fé} ({@code 100116}): requires Cardinal, Regent, or Inquisitor; choose
     * a vampire with capacity < 8 -> controller burns {@code 8 - capacity} pool or burns vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder autoDaFe(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), isVampire(), (g, v) -> PoliticalCardHelpers.capacityOf(v) < 8);
        String choosePromptId = id + ":choose";
        GameActionDefinition choosePrompt = GameActionDefinitionBuilder.create(choosePromptId)
                .name("Auto-da-fé: Burn X Pool or Burn Vampire")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Burn X pool to save the vampire, or burn the vampire")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OptionTokens.PAY, "Burn X pool"),
                                new ArgumentPromptSpec.OptionItem(OptionTokens.BURN, "Burn vampire")))
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(v -> {
                            int cost = Math.max(0, 8 - PoliticalCardHelpers.capacityOf(v));
                            PlayerView ctrl = game.view().player(v.controllerId());
                            String choice = av.optionalString(Attributes.OPTION).orElse(OptionTokens.BURN);
                            if (OptionTokens.PAY.equalsIgnoreCase(choice) && ctrl.pool() >= cost) {
                                StandardGameActions.payPool(game, ctrl, cost);
                            } else {
                                v.burn(Region.ASH_HEAP);
                            }
                            game.reconcile();
                        }))
                .build();

        return CardBuilder.create(id)
                .name("Auto-da-fé")
                .type(CardTypes.POLITICAL_ACTION)
                .providedGameAction(choosePrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            int cost = Math.max(0, 8 - PoliticalCardHelpers.capacityOf(v));
                                            PlayerView ctrl = game.view().player(v.controllerId());
                                            if (ctrl.pool() >= cost) {
                                                StandardGameActions.openFollowUpPrompt(
                                                        game,
                                                        choosePromptId,
                                                        ctrl.id(),
                                                        ctrl.id(),
                                                        null,
                                                        Map.of(Attributes.TARGET_MINION, v.id().toString()));
                                            } else {
                                                v.burn(Region.ASH_HEAP);
                                                game.reconcile();
                                            }
                                        })))
                        .assignable(anyOf(vampireWithTitle(Title.CARDINAL, Title.REGENT),
                                allOf(isVampire(), PoliticalCardHelpers.isInquisitor())))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Benefit Performance} ({@code 100151}): Daughter of Cacophony; you gain 1 pool
     * for each ready Daughter of Cacophony you control, and each non-Daughter of Cacophony vampire
     * casting votes or ballots in favor gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder benefitPerformance(String id) {
        return CardBuilder.create(id)
                .name("Benefit Performance")
                .type(CardTypes.POLITICAL_ACTION)
                .clan("Daughter of Cacophony")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    PlayerView caller = game.view().player(ref.callingPlayerId());
                                    int count = (int) game.views()
                                            .filter(v -> caller.id().equals(v.controllerId())
                                                    && isReady().test(game, v)
                                                    && vampireOfClan(Clan.DAUGHTER_OF_CACOPHONY).test(game, v))
                                            .count();
                                    PoliticalCardHelpers.gainPool(caller, count);
                                    for (UUID voterId : ref.minionsWhoVotedFor()) {
                                        if (!game.hasView(voterId)) {
                                            continue;
                                        }
                                        View v = game.getView(voterId);
                                        if (isVampire().test(game, v)
                                                && !hasClan(Clan.DAUGHTER_OF_CACOPHONY).test(game, v)) {
                                            StandardGameActions.gainBloodCapped(v, 1);
                                        }
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.DAUGHTER_OF_CACOPHONY))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Beyond Reproach} ({@code 100158}): requires Prince; put in play (Primogen
     * cannot attempt political actions and get -1 vote); any vampire may call +1 stealth referendum
     * to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder beyondReproach(String id) {
        return CardBuilder.create(id)
                .name("Beyond Reproach")
                .type(CardTypes.POLITICAL_ACTION)
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> actionDefinitionProhibitionReason(
                            Game game, View source, View actingMinion, String actionDefId) {
                        if (actingMinion == null || actionDefId == null
                                || !vampireWithTitle(Title.PRIMOGEN).test(game, actingMinion)) {
                            return Optional.empty();
                        }
                        boolean isPolitical = game.actionDefinitions() != null
                                && game.actionDefinitions().findById(actionDefId)
                                .map(ad -> ad.actionKind() == ActionKind.POLITICAL)
                                .orElse(false);
                        if (!isPolitical && game.cards() != null) {
                            try {
                                Card c = game.cards().byId(actionDefId);
                                isPolitical = c != null && CardTypes.POLITICAL_ACTION.equals(c.get(Card.TYPE));
                            } catch (NoSuchElementException ignored) {
                                // non-card action definition ID (e.g., standard_bleed)
                            }
                        }
                        return isPolitical
                                ? Optional.of("Beyond Reproach: Primogen cannot attempt political actions")
                                : Optional.empty();
                    }

                    @Override
                    public Optional<String> validateActionAnnouncement(
                            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                        if (action != null && action.actionKind() == ActionKind.POLITICAL
                                && actingMinion != null
                                && vampireWithTitle(Title.PRIMOGEN).test(game, actingMinion)) {
                            return Optional.of("Beyond Reproach: Primogen cannot attempt political actions");
                        }
                        return Optional.empty();
                    }
                })
                .referendumModifier(new net.vekn.vtes.effects.ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                        if (referendum == null || minion == null
                                || referendum.isBloodHunt()
                                || referendum.action().map(a -> a.actionKind() != ActionKind.POLITICAL).orElse(true)) {
                            return 0;
                        }
                        return vampireWithTitle(Title.PRIMOGEN).test(game, minion) ? -1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                        game, ref, game.view().player(ref.callingPlayerId()))))
                        .assignable(vampireWithTitle(Title.PRINCE))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Beyond Reproach", isVampire()));
    }

    /**
     * Builds {@code Blood Siege} ({@code 100210}): requires Archbishop, Priscus, Cardinal, or
     * Regent; no action modifiers during/after referendum; any ready vampire can burn 1 blood per
     * vote gained; choose a ready Sabbat vampire and a ready Prince -> Prince loses title, card
     * attaches to Sabbat vampire as Archbishop of that city.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodSiege(String id) {
        BiPredicate<Game, View> sabbatFilter = allOf(
                isReady(), vampireOfSect(Sect.SABBAT), PoliticalCardHelpers.notPersonaNonGrata());
        BiPredicate<Game, View> princeFilter = allOf(isReady(), isVampire(),
                net.vekn.vtes.cards.CardRequirements.hasActualTitle(Title.PRINCE));
        String burnVoteId = id + ":burn_blood_for_vote";
        GameActionDefinition burnVoteAction = GameActionDefinitionBuilder.create(burnVoteId)
                .name("Blood Siege: Burn 1 Blood on Ready Vampire for +1 Vote")
                .use()
                .allowOutOfPlayProvider()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        notInInterruptWindow(),
                        hasActivePoliticalReferendum(),
                        isPollingReferendum(),
                        hasImpulse(),
                        (game, subject) -> subject != null && game.view().currentReferendum()
                                .filter(ref -> !ref.isBloodHunt()
                                        && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                        && ref.action()
                                        .flatMap(ActionView::optionalCardId)
                                        .map(id::equals)
                                        .orElse(false))
                                .isPresent()
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && isVampire().test(game, v)
                                        && !v.isAnyContested()
                                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire you control to burn 1 blood for +1 vote")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> av.controllerId().equals(v.controllerId())
                                        && isReady().test(av.game(), v)
                                        && isVampire().test(av.game(), v)
                                        && !v.isAnyContested()
                                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(vamp -> av.controllerId().equals(vamp.controllerId())
                                && isReady().test(game, vamp)
                                && isVampire().test(game, vamp)
                                && !vamp.isAnyContested()
                                && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .ifPresent(vamp -> game.view().currentReferendum()
                                .filter(ref -> ref.state() == ReferendumState.POLLING
                                        && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                        && ref.action().flatMap(ActionView::optionalCardId).map(id::equals).orElse(false))
                                .ifPresent(ref -> {
                                    StandardGameActions.payBlood(vamp, 1);
                                    ref.addMinionBonusVotes(vamp.id(), 1);
                                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                                })))
                .build();

        return CardBuilder.create(id)
                .name("Blood Siege")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(Attributes.TITLE, Title.ARCHBISHOP)
                .providedGameAction(burnVoteAction)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> ref.action()
                                        .ifPresent(act -> act.set(Attributes.NO_ACTION_MODIFIERS, true)))
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), sabbatFilter))
                                        .build())
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), princeFilter))
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    View sabbat = ref.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    View prince = ref.optionalId(Attributes.TARGET_MINION_2)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    if (sabbat == null || prince == null) {
                                        return;
                                    }
                                    String city = Optional.ofNullable(prince.value(Attributes.CITY, null).value())
                                            .filter(s -> !s.isBlank())
                                            .or(() -> prince.optionalString(Attributes.CITY).filter(s -> !s.isBlank()))
                                            .or(() -> prince.optionalCard().map(c -> c.get(Card.CITY))
                                                    .filter(s -> !s.isBlank()))
                                            .orElse(null);
                                    PoliticalCardHelpers.stripTitle(game, prince);
                                    if (!PoliticalCardHelpers.hasPersonaNonGrata(sabbat)) {
                                        PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, sabbat);
                                        if (city != null && !city.isBlank()) {
                                            ref.action().flatMap(ActionView::sourceCard)
                                                    .ifPresent(c -> c.set(Attributes.CITY, city));
                                            sabbat.set(Attributes.CITY, city);
                                        }
                                        game.checkTitleContest(sabbat);
                                    }
                                    game.reconcile();
                                }))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(),
                                PoliticalCardHelpers.hasMatchingView(sabbatFilter), PoliticalCardHelpers.hasMatchingView(princeFilter)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Brinksmanship} ({@code 100255}): cost 1 pool; put in play (Methuselah with
     * empty library and less than full hand at unlock must withdraw or be ousted).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder brinksmanship(String id) {
        return CardBuilder.create(id)
                .name("Brinksmanship")
                .type(CardTypes.POLITICAL_ACTION)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                        game, ref, game.view().player(ref.callingPlayerId()))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), canPayPool(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_check")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> {
                            View card = trigger.source(game).orElse(null);
                            if (card == null || !card.isInPlay() || card.isAnyContested()) {
                                return;
                            }
                            UUID activeId = game.view().activePlayerId();
                            if (activeId == null) {
                                return;
                            }
                            PlayerView active = game.view().player(activeId);
                            if (active.library().isEmpty() && active.hand().size() < active.effectiveHandSize()) {
                                active.set(Attributes.OPTION, "brinksmanship:mustWithdraw");
                            }
                        })
                        .build());
    }

    /**
     * Builds {@code Camarilla Exemplary} ({@code 100284}): requires Camarilla vampire; choose a
     * Camarilla vampire -> for remainder of game, any vampire attempting to block it burns 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder camarillaExemplary(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), vampireOfSect(Sect.CAMARILLA));
        return CardBuilder.create(id)
                .name("Camarilla Exemplary")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> v.set(
                                                Attributes.BLOCK_ATTEMPT_BURN_BLOOD,
                                                v.optionalInteger(Attributes.BLOCK_ATTEMPT_BURN_BLOOD, 0) + 1))))
                        .assignable(vampireOfSect(Sect.CAMARILLA))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter))));
    }

    /**
     * Builds {@code Camarilla Threat} ({@code 100285}): put in play (discard phase action costs +1
     * pool); any vampire may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder camarillaThreat(String id) {
        return permanentPoliticalWithBurnRef(id, "Camarilla Threat", isVampire(), isVampire());
    }

    /**
     * Builds {@code Can't Take it with You} ({@code 100289}): each Methuselah gains 1 pool, then
     * burns 1 pool for each equipment, location, or retainer card they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cantTakeItWithYou(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Can't Take it with You", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                    PoliticalCardHelpers.gainPool(p, 1);
                    int count = (int) game.views()
                            .filter(v -> v.isInPlay()
                                    && p.id().equals(v.controllerId())
                                    && v.optionalCard().map(c -> {
                                String t = c.get(Card.TYPE);
                                return c.isLocation()
                                        || (t != null && (t.contains("Equipment") || t.contains("Retainer")));
                            }).orElse(false))
                            .count();
                    if (count > 0) {
                        StandardGameActions.payPool(game, p, count);
                    }
                }));
    }

    /**
     * Builds {@code Code of Milan Suspended} ({@code 100371}): requires Sabbat vampire; Methuselah
     * with The Edge burns 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder codeOfMilanSuspended(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Code of Milan Suspended", vampireOfSect(Sect.SABBAT),
                allOf(isReadyAndUnlocked(), (game, s) -> game.view().edgeHolderId().isPresent()),
                (game, ref) -> game.view().edgeHolderId()
                        .filter(game::hasView)
                        .map(pid -> game.view().player(pid))
                        .ifPresent(holder -> StandardGameActions.payPool(game, holder, 1)));
    }

    /**
     * Builds {@code Command of the Harpies} ({@code 100382}): requires Camarilla vampire; choose a
     * ready Prince -> that Prince loses their title.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder commandOfTheHarpies(String id) {
        return stripTitleReferendum(
                id, "Command of the Harpies", vampireOfSect(Sect.CAMARILLA), Title.PRINCE);
    }

    /**
     * Builds {@code Confiscation} ({@code 102271}): requires titled vampire; choose an equipment
     * and a vampire -> chosen vampire takes control of chosen equipment.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder confiscation(String id) {
        BiPredicate<Game, View> isInPlayEquipment = (game, v) -> v.isInPlay()
                && !v.isAnyContested()
                && v.optionalCard()
                .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains("Equipment"))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Confiscation")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.IN_PLAY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> isInPlayEquipment.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> isReady().test(av.game(), v)
                                                        && isVampire().test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    Optional<View> equipOpt = ref.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView).map(game::getView);
                                    Optional<View> vampOpt = ref.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView);
                                    if (equipOpt.isPresent() && vampOpt.isPresent()) {
                                        View equip = equipOpt.get();
                                        View vamp = vampOpt.get();
                                        equip.set(Attributes.CONTROLLER, vamp.controllerId());
                                        vamp.attachView(equip);
                                        equip.syncProvidedGameActions();
                                        game.reconcile();
                                    }
                                }))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isInPlayEquipment.test(game, v)))));
    }

    /**
     * Builds {@code Consanguineous Condemnation} ({@code 100411}): choose a clan -> lock all
     * vampires of that clan.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder consanguineousCondemnation(String id) {
        return CardBuilder.create(id)
                .name("Consanguineous Condemnation")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.clanArgument(Attributes.CLAN))
                                .resolvePassed((game, ref) -> ref.optionalString(Attributes.CLAN)
                                        .flatMap(Clan::fromName)
                                        .ifPresent(clan -> game.views()
                                                .filter(v -> isReady().test(game, v)
                                                        && vampireOfClan(clan).test(game, v))
                                                .forEach(v -> v.set(Attributes.LOCKED, true)))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Corruption's Purge} ({@code 100431}): requires Prince, Justicar, or Inner
     * Circle; each Ministry burns 2 blood, and each Ministry with 0 blood goes to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder corruptionsPurge(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Corruption's Purge",
                vampireWithTitle(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE),
                isReadyAndUnlocked(),
                (game, ref) -> game.views()
                        .filter(v -> isReady().test(game, v) && vampireOfClan(Clan.MINISTRY).test(game, v))
                        .toList()
                        .forEach(m -> {
                            int b = m.optionalInteger(Attributes.BLOOD, 0);
                            if (b > 0) {
                                StandardGameActions.payBlood(m, Math.min(2, b));
                            }
                            if (m.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                                game.queue().push(Events.changeMinionRegion(
                                        m.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                            }
                        }));
    }

    /**
     * Builds {@code Crusade: Aragon}: grants {@link Title#ARCHBISHOP} of Aragon to the acting
     * Sabbat vampire, or to {@code Lucita} instead if she is in play and Sabbat.
     *
     * @param id KRCG card identifier ({@code "100452"}), must not be null
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder crusadeAragon(String id) {
        return PoliticalCardHelpers.crusadeBase(id, "Aragon", null, true);
    }

    /**
     * Builds {@code Cunctator Motion} ({@code 100481}): banned ante political action; rearranges
     * ante cards among surviving Methuselahs when playing for ante.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cunctatorMotion(String id) {
        return CardBuilder.create(id)
                .name("Cunctator Motion")
                .type(CardTypes.POLITICAL_ACTION)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> game.view().set(Attributes.OPTION, "anteRearranged")))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Deploy the Hand} ({@code 100525}): requires ready Archbishop, Cardinal, or
     * Regent; choose 1+ Methuselahs without a target counter -> each gets a target counter (unlock
     * trigger deals 2 unpreventable damage to a ready minion; burn Edge to remove counter).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder deployTheHand(String id) {
        return CardBuilder.create(id)
                .name("Deploy the Hand")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                                        .entityTypes(EntityType.PLAYER)
                                        .selections(1, 10)
                                        .candidates(av -> PoliticalCardHelpers.activePlayers(av.game()).stream()
                                                .filter(p -> !p.optionalBoolean(TARGET_COUNTER_ATTR, false))
                                                .map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    for (UUID pid : PoliticalCardHelpers.parseUuidCsv_Wave22(ref.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
                                        PlayerView p = game.view().player(pid);
                                        if (p != null && !p.isOusted()) {
                                            p.set(TARGET_COUNTER_ATTR, true);
                                        }
                                    }
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                }))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> PoliticalCardHelpers.activePlayers(game).stream()
                                        .anyMatch(p -> !p.optionalBoolean(TARGET_COUNTER_ATTR, false))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_damage")
                        .name("Deploy the Hand: Choose Ready Minion to Take 2 Unpreventable Damage")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(id + ":unlock_damage")
                                && subject instanceof PlayerView active
                                && !active.isOusted()
                                && active.optionalBoolean(TARGET_COUNTER_ATTR, false)
                                && game.views().anyMatch(v -> active.id().equals(v.controllerId())
                                && isReady().test(game, v) && isMinion().test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v) && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn(id + ":unlock_damage");
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(m -> PoliticalCardHelpers.dealDamage(game, m, 2));
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_edge")
                        .name("Deploy the Hand: Burn Edge to Remove Target Counter")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && subject instanceof PlayerView p
                                && p.optionalBoolean(TARGET_COUNTER_ATTR, false)
                                && game.view().hasEdge(p.id()))
                        .evaluate((game, av) -> {
                            PlayerView p = game.view().player(av.controllerId());
                            game.view().clearEdge();
                            p.set(TARGET_COUNTER_ATTR, (String) null);
                        }));
    }

    /**
     * Builds {@code Diversity} ({@code 100564}): each Methuselah gains X pool where X is the number
     * of distinct clans among their ready vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder diversity(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Diversity", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                    Set<String> clans = new HashSet<>();
                    game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isReady().test(game, v)
                                    && isVampire().test(game, v))
                            .forEach(v -> v.optionalCard()
                                    .map(c -> c.get(Card.CLAN))
                                    .filter(cl -> cl != null && !cl.isBlank())
                                    .ifPresent(clans::add));
                    PoliticalCardHelpers.gainPool(p, clans.size());
                }));
    }

    /**
     * Builds {@code Dogs of War} ({@code 100569}): Brujah antitribu; put in play; Brujah antitribu
     * can enter combat with a minion as a D action; burn to cancel a blood hunt on a Brujah
     * antitribu; any vampire may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dogsOfWar(String id) {
        return CardBuilder.create(id)
                .name("Dogs of War")
                .type(CardTypes.POLITICAL_ACTION)
                .clan("Brujah antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                        game, ref, game.view().player(ref.callingPlayerId()))))
                        .assignable(vampireOfClan(Clan.BRUJAH_ANTITRIBU))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Dogs of War: Enter Combat with Minion")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .requiredClans(Clan.BRUJAH_ANTITRIBU))
                        .assignable(vampireOfClan(Clan.BRUJAH_ANTITRIBU))
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider))
                        .argument(readyMinionTargetArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_blood_hunt")
                        .name("Dogs of War: Burn to Cancel Blood Hunt on Brujah antitribu")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && game.view().currentGameAction().isEmpty()
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().currentReferendum()
                                .filter(ReferendumView::isBloodHunt)
                                .flatMap(ReferendumView::targetMinion)
                                .map(m -> hasClan(Clan.BRUJAH_ANTITRIBU).test(game, m))
                                .orElse(false))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.view().currentReferendum().ifPresent(r -> r.cancel(av.controllerId()));
                        }))
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Dogs of War", isVampire()));
    }

    /**
     * Builds {@code Dramatic Upheaval} ({@code 100583}): banned; choose another Methuselah ->
     * switch places with that Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dramaticUpheaval(String id) {
        return CardBuilder.create(id)
                .name("Dramatic Upheaval")
                .type(CardTypes.POLITICAL_ACTION)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> PoliticalCardHelpers.activePlayers(av.game()).stream()
                                                .filter(p -> !p.id().equals(av.controllerId()))
                                                .map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.targetPlayerId().ifPresent(otherId ->
                                        swapPlayerSeats(game, ref.callingPlayerId(), otherId))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> PoliticalCardHelpers.activePlayers(game).size() >= 2)));
    }

    /**
     * Builds {@code Eat the Rich} ({@code 100605}): requires Anarch; titled vampires get -1 vote;
     * choose 1+ Methuselahs -> each burns 1 pool (+3 more if they control a ready titled vampire).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eatTheRich(String id) {
        return CardBuilder.create(id)
                .name("Eat the Rich")
                .type(CardTypes.POLITICAL_ACTION)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> penalizeTitledVotes(game, ref))
                                .term(PoliticalCardHelpers.anyActivePlayersArg())
                                .resolvePassed((game, ref) -> {
                                    for (UUID pid : PoliticalCardHelpers.parseUuidCsv_Wave22(ref.optionalString(Attributes.TARGET_PLAYERS).orElse(""))) {
                                        PlayerView p = game.view().player(pid);
                                        if (p == null || p.isOusted()) {
                                            continue;
                                        }
                                        boolean hasTitled = game.views().anyMatch(v -> pid.equals(v.controllerId())
                                                && isReady().test(game, v) && isVampire().test(game, v)
                                                && isTitled().test(game, v));
                                        StandardGameActions.payPool(game, p, hasTitled ? 4 : 1);
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked()));
    }

    private static List<UUID> eligibleKinTargets(Game game, View actor) {
        int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
        boolean isLaibon = hasSect(Sect.LAIBON).test(game, actor);
        Clan clan = evaluatedClan(actor).orElse(null);
        return game.views()
                .filter(v -> !v.id().equals(actor.id())
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() < cap
                        && ((isLaibon && hasSect(Sect.LAIBON).test(game, v))
                        || (clan != null && hasClan(clan).test(game, v))))
                .map(View::id)
                .toList();
    }

    /**
     * Builds {@code Exclusion Principle} ({@code 100671}): each Methuselah gains 1 pool for each
     * ready Independent or Anarch vampire they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder exclusionPrinciple(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Exclusion Principle", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                    int count = (int) game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isReady().test(game, v)
                                    && isVampire().test(game, v)
                                    && anyOf(hasSect(Sect.INDEPENDENT), hasSect(Sect.ANARCH)).test(game, v))
                            .count();
                    PoliticalCardHelpers.gainPool(p, count);
                }));
    }

    /**
     * Builds {@code Excommunication} ({@code 100672}): requires Sabbat vampire; choose a ready
     * Archbishop -> that Archbishop loses their title.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder excommunication(String id) {
        return stripTitleReferendum(
                id, "Excommunication", vampireOfSect(Sect.SABBAT), Title.ARCHBISHOP);
    }

    /**
     * Builds {@code Fanfare for Elysium} ({@code 100700}): {@code [mel]} choose up to 5 older
     * vampires -> each gains 1 blood; {@code [MEL]} as above and put in play (unique; burn before
     * range is determined to end combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fanfareForElysium(String id) {
        GameActionArgument olderVampsArg = EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(1, 5)
                .candidates(av -> av.game().view().currentAction()
                        .map(ActionView::actingMinion)
                        .map(actor -> {
                            int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                            return av.game().views()
                                    .filter(v -> isReady().test(av.game(), v)
                                            && isVampire().test(av.game(), v)
                                            && v.integerValue(Attributes.CAPACITY, 0).value() > cap)
                                    .map(View::id)
                                    .toList();
                        })
                        .orElse(List.of()))
                .build();
        BiPredicate<Game, View> hasOlderVampire = (game, actor) -> {
            int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
            return game.views().anyMatch(v -> isReady().test(game, v)
                    && isVampire().test(game, v)
                    && v.integerValue(Attributes.CAPACITY, 0).value() > cap);
        };
        return CardBuilder.create(id)
                .name("Fanfare for Elysium")
                .type(CardTypes.POLITICAL_ACTION)
                .disciplines("mel")
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(olderVampsArg)
                                .resolvePassed((game, ref) -> PoliticalCardHelpers.parseUuidCsv(ref.optionalString(Attributes.TARGET_MINIONS).orElse(""))
                                        .stream()
                                        .filter(game::hasView).map(game::getView)
                                        .forEach(v -> StandardGameActions.gainBloodCapped(v, 1))))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReadyAndUnlocked(), hasOlderVampire)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(olderVampsArg)
                                .resolvePassed((game, ref) -> {
                                    PoliticalCardHelpers.parseUuidCsv(ref.optionalString(Attributes.TARGET_MINIONS).orElse(""))
                                            .stream()
                                            .filter(game::hasView).map(game::getView)
                                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(game, ref, game.view().player(ref.callingPlayerId()));
                                }))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReadyAndUnlocked(), hasOlderVampire))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Fanfare for Elysium: Burn to End Combat")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveCombat(),
                                inCombatStep(CombatStep.BEFORE_RANGE),
                                (game, subject) -> game != null
                                        && game.view().currentGameAction().isEmpty()
                                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                        && game.view().currentWindow() != GameWindow.PAY_COST))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject instanceof PlayerView p
                                && p.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                            game.view().mandatoryCurrentCombat().enterEndOfCombat();
                        }));
    }

    /**
     * Builds {@code Finding the Path} ({@code 100732}): choose at least half of the Methuselahs in
     * the game -> each chosen burns 1 pool and each other gains 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder findingThePath(String id) {
        return CardBuilder.create(id)
                .name("Finding the Path")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                                        .entityTypes(EntityType.PLAYER)
                                        .selections(1, 10)
                                        .candidates(av -> PoliticalCardHelpers.activePlayers(av.game()).stream().map(View::id).toList())
                                        .validator((av, chosen) -> {
                                            int active = PoliticalCardHelpers.activePlayers(av.game()).size();
                                            return chosen.size() >= (active + 1) / 2;
                                        })
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    Set<UUID> chosen = new HashSet<>(
                                            PoliticalCardHelpers.parseUuidCsv(ref.optionalString(Attributes.TARGET_PLAYERS).orElse("")));
                                    for (PlayerView p : PoliticalCardHelpers.activePlayers(game)) {
                                        if (chosen.contains(p.id())) {
                                            StandardGameActions.payPool(game, p, 1);
                                        } else {
                                            PoliticalCardHelpers.gainPool(p, 1);
                                        }
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Firebrand} ({@code 100736}): requires Anarch; attach to acting Anarch (max 1):
     * +1 vote, burn 1 blood in minion phase to unlock a ready younger Anarch, burns if attached
     * Anarch goes to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder firebrand(String id) {
        return CardBuilder.create(id)
                .name("Firebrand")
                .type(CardTypes.POLITICAL_ACTION)
                .sect(Sect.ANARCH)
                .attributeEffect(Attributes.VOTES, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> ref.callingMinion().ifPresent(actor -> {
                                    if (MasterLocationActions.countAttachedCards(actor, id) == 0) {
                                        PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, actor);
                                    }
                                })))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, actor) -> MasterLocationActions.countAttachedCards(actor, id) == 0))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_anarch")
                        .name("Firebrand: Burn 1 Blood to Unlock Younger Anarch")
                        .use()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                isActivePlayer(),
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> providerAttachedToSubject().test(game, provider, subject)
                                && game.views().anyMatch(v -> !v.id().equals(subject.id())
                                && isReady().test(game, v)
                                && v.optionalBoolean(Attributes.LOCKED, false)
                                && vampireOfSect(Sect.ANARCH).test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value()
                                < subject.integerValue(Attributes.CAPACITY, 0).value()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(actor -> {
                                    int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                    return av.game().views()
                                            .filter(v -> !v.id().equals(actor.id())
                                                    && isReady().test(av.game(), v)
                                                    && v.optionalBoolean(Attributes.LOCKED, false)
                                                    && vampireOfSect(Sect.ANARCH).test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                                            .map(View::id)
                                            .toList();
                                }).orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.subject().ifPresent(actor -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(target -> {
                                    StandardGameActions.payBlood(actor, 1);
                                    target.set(Attributes.LOCKED, false);
                                }))))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":burn_on_torpor")
                        .name("Firebrand: Burn on Torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code First Tradition: The Masquerade} ({@code 100737}): requires Prince or Justicar;
     * put in play with 6 remaining pool-burn counters; each Methuselah burns 2 pool during their
     * unlock phase; burns when controller has burned 6 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder firstTraditionTheMasquerade(String id) {
        String unlockActionId = id + ":unlock_burn";
        return CardBuilder.create(id)
                .name("First Tradition: The Masquerade")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    PlayerView caller = game.view().player(ref.callingPlayerId());
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(game, ref, caller);
                                    ref.action().flatMap(ActionView::sourceCard).ifPresent(c -> {
                                        c.set(Attributes.FIRST_TRADITION_PAID_POOL, 0);
                                        c.set(Attributes.FIRST_TRADITION_SKIPPED_TURNS, 0);
                                    });
                                }))
                        .assignable(vampireWithTitle(Title.PRINCE, Title.JUSTICAR))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockActionId)
                        .name("First Tradition: The Masquerade: Burn 2 Pool or Skip Turn")
                        .use()
                        .mandatory()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(unlockActionId)
                                && subject instanceof PlayerView active
                                && !active.isOusted())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Burn 2 pool for First Tradition: The Masquerade or skip your entire turn")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OptionTokens.PAY, "Burn 2 pool"),
                                        new ArgumentPromptSpec.OptionItem("SKIP", "Skip entire turn")))
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(card -> card.isInPlay()
                                        && !card.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, card)
                                        && !card.isUsedThisTurn(unlockActionId))
                                .ifPresent(card -> {
                                    card.markUsedThisTurn(unlockActionId);
                                    PlayerView active = game.view().player(av.controllerId());
                                    String choice = av.optionalString(Attributes.OPTION).orElse(OptionTokens.PAY);
                                    boolean isController = active.id().equals(card.controllerId());
                                    if ("SKIP".equalsIgnoreCase(choice)) {
                                        if (isController) {
                                            int skipped = card.optionalInteger(Attributes.FIRST_TRADITION_SKIPPED_TURNS, 0) + 1;
                                            card.set(Attributes.FIRST_TRADITION_SKIPPED_TURNS, skipped);
                                            if (skipped >= 3) {
                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                            }
                                        }
                                        game.view().nextTurn();
                                    } else {
                                        StandardGameActions.payPool(game, active, 2);
                                        if (isController) {
                                            int paid = card.optionalInteger(Attributes.FIRST_TRADITION_PAID_POOL, 0) + 2;
                                            card.set(Attributes.FIRST_TRADITION_PAID_POOL, paid);
                                            if (paid >= 6) {
                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                            }
                                        }
                                    }
                                    game.reconcile();
                                })));
    }

    /**
     * Builds {@code Free States Rant} ({@code 100790}): requires Independent or Anarch vampire;
     * titled vampires get -1 vote; allocate {@code ceil(capacity / 2)} points (max 3 per vampire)
     * among ready vampires -> each burns blood equal to allocated points.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder freeStatesRant(String id) {
        return CardBuilder.create(id)
                .name("Free States Rant")
                .type(CardTypes.POLITICAL_ACTION)
                .sect(Sect.INDEPENDENT, Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> penalizeTitledVotes(game, ref))
                                .term(AllocationArgument.builder(Attributes.ALLOCATIONS)
                                        .targetEntityTypes(EntityType.MINION, EntityType.CARD)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), allOf(isReady(), isVampire())))
                                        .exactTotal(av -> {
                                            int cap = av.game().view().currentAction()
                                                    .map(ActionView::actingMinion)
                                                    .map(PoliticalCardHelpers::capacityOf)
                                                    .orElse(2);
                                            return Math.max(1, (cap + 1) / 2);
                                        })
                                        .minTargets(1)
                                        .minPerTarget(1)
                                        .maxPerTarget(3)
                                        .unit("blood")
                                        .build())
                                .resolvePassed((game, ref) -> ref.allocationsRaw().ifPresent(raw -> {
                                    Map<UUID, Integer> allocs = PoliticalReferendumActions.parseAllocations(raw);
                                    allocs.forEach((vid, amt) -> {
                                        if (game.hasView(vid)) {
                                            View v = game.getView(vid);
                                            int burn = Math.min(amt, v.optionalInteger(Attributes.BLOOD, 0));
                                            if (burn > 0) {
                                                StandardGameActions.payBlood(v, burn);
                                            }
                                        }
                                    });
                                })))
                        .assignable(anyOf(vampireOfSect(Sect.INDEPENDENT), vampireOfSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Giovanni Acceptance} ({@code 100829}): put in play; Giovanni become Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder giovanniAcceptance(String id) {
        return PoliticalCardHelpers.clanAcceptanceToCamarilla(id, "Giovanni Acceptance", "Giovanni");
    }

    /**
     * Builds {@code Hand Intervention} ({@code 100881}): requires titled Sabbat vampire; choose a
     * Methuselah (max 1) -> attach to Methuselah (-1 hand size); that Methuselah may burn The Edge
     * to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder handIntervention(String id) {
        return CardBuilder.create(id)
                .name("Hand Intervention")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(Attributes.HAND_SIZE, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> PoliticalCardHelpers.activePlayers(av.game()).stream()
                                                .filter(p -> MasterLocationActions.countAttachedCards(p, id) == 0)
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_PLAYER)
                                        .filter(game::hasView)
                                        .map(pid -> game.view().player(pid))
                                        .ifPresent(target -> PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(game, ref, target))))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> PoliticalCardHelpers.activePlayers(game).stream()
                                        .anyMatch(p -> MasterLocationActions.countAttachedCards(p, id) == 0)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_edge")
                        .name("Hand Intervention: Burn the Edge to Burn")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && subject instanceof PlayerView p
                                && Optional.of(p.id()).equals(provider.optionalId(Attributes.ATTACHED_TO))
                                && game.view().hasEdge(p.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            game.view().clearEdge();
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                        })));
    }

    /**
     * Builds {@code Hiding in the Open} ({@code 100922}): requires Laibon (max 1); attach to
     * acting Laibon (+1 bleed; cards requiring a non-Laibon title cannot be played on/against it).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hidingInTheOpen(String id) {
        return CardBuilder.create(id)
                .name("Hiding in the Open")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.BLEED_AMOUNT, 1, "Hiding in the Open (+1 bleed)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> ref.callingMinion()
                                        .ifPresent(actor -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, actor))))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Hierophant} ({@code 100923}): Ministry; choose any Ministry -> attach (+1 vote;
     * vampire blocking this vampire burns 1 blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hierophant(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), vampireOfClan(Clan.MINISTRY));
        return CardBuilder.create(id)
                .name("Hierophant")
                .type(CardTypes.POLITICAL_ACTION)
                .clan("Ministry")
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.VOTES, 1, "Hierophant (+1 vote)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v))))
                        .assignable(vampireOfClan(Clan.MINISTRY))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code High Stakes} ({@code 100928}): Ventrue, banned ante political action; each
     * Methuselah antes top card of library (moves to removed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder highStakes(String id) {
        return CardBuilder.create(id)
                .name("High Stakes")
                .type(CardTypes.POLITICAL_ACTION)
                .clan("Ventrue")
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                                    List<CardView> lib = p.library();
                                    if (!lib.isEmpty()) {
                                        lib.get(0).moveTo(Region.REMOVED);
                                        game.reconcile();
                                    }
                                })))
                        .assignable(vampireOfClan(Clan.VENTRUE))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Honor the Elders} ({@code 100933}): each ready vampire with capacity 8+ gains
     * 1 blood, and each uncontrolled vampire with capacity 8+ gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder honorTheElders(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Honor the Elders", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> {
                    game.views()
                            .filter(v -> isReady().test(game, v)
                                    && isVampire().test(game, v)
                                    && hasMinCapacity(8).test(game, v))
                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                    game.views()
                            .filter(v -> inRegion(Region.UNCONTROLLED).test(game, v)
                                    && isVampire().test(game, v)
                                    && hasMinCapacity(8).test(game, v))
                            .forEach(v -> v.set(Attributes.BLOOD, v.optionalInteger(Attributes.BLOOD, 0) + 1));
                });
    }

    /**
     * Builds {@code Imperator} ({@code 100960}): unique Camarilla title (3 votes); choose a
     * Camarilla vampire with capacity 8 or more -> attach (+3 votes, +3 blood hunt votes).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static final String BLOOD_HUNT_ACTION_CARD_ID = "100202";

    private static List<UUID> findImperatorBloodHuntCards(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> controllerId.equals(v.controllerId())
                        && BLOOD_HUNT_ACTION_CARD_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findImperatorBloodHuntTargets(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isReady().test(game, v)
                        && isVampire().test(game, v)
                        && !v.isAnyContested()
                        && !vampireWithTitle(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE).test(game, v))
                .map(View::id)
                .toList();
    }

    private static CardBuilder imperator(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()),
                vampireOfSect(Sect.CAMARILLA),
                hasMinCapacity(8),
                PoliticalCardHelpers.notPersonaNonGrata());
        String playBhId = id + ":play_blood_hunt";
        return CardBuilder.create(id)
                .name("Imperator")
                .type(CardTypes.POLITICAL_ACTION)
                .unique()
                .attributeEffect(Attributes.TITLE, Title.IMPERATOR)
                .referendumModifier(new net.vekn.vtes.effects.ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(
                            Game game,
                            ReferendumView ref,
                            View source,
                            View minion) {
                        if (ref == null || source == null || minion == null
                                || !source.isInPlay() || source.isAnyContested()
                                || !source.attachedToId().filter(minion.id()::equals).isPresent()) {
                            return 0;
                        }
                        if (!minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && ref.isBloodHunt()) {
                            return 3;
                        }
                        return 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            if (!PoliticalCardHelpers.hasPersonaNonGrata(v)) {
                                                PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v);
                                                game.checkTitleContest(v);
                                            }
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(playBhId)
                        .name("Imperator: Play Blood Hunt from Hand or Ash Heap as a Prince")
                        .action(ActionDefinition.builder(playBhId)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target ->
                                        action.targetCard()
                                                .filter(c -> BLOOD_HUNT_ACTION_CARD_ID.equals(
                                                        c.optionalString(Attributes.CARD_ID).orElse(null)))
                                                .ifPresent(bhCard -> {
                                                    bhCard.moveTo(Region.IN_PLAY);
                                                    target.attachView(bhCard);
                                                    bhCard.syncProvidedGameActions();
                                                    game.reconcile();
                                                }))))
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(c -> BLOOD_HUNT_ACTION_CARD_ID.equals(
                                        c.optionalString(Attributes.CARD_ID).orElse(null)))
                                .ifPresent(bhCard -> {
                                    boolean fromHand = bhCard.optionalEnum(Attributes.REGION, Region.class, null)
                                            == Region.HAND;
                                    UUID ownerId = bhCard.controllerId();
                                    bhCard.moveTo(Region.AS_IS_PLAYED);
                                    av.set(Attributes.SOURCE_CARD, bhCard.id());
                                    av.set(Attributes.CARD_ID, BLOOD_HUNT_ACTION_CARD_ID);
                                    if (fromHand) {
                                        av.set(Attributes.PLAYED_FROM_HAND_CARD, bhCard.id());
                                        if (ownerId != null) {
                                            PlayerView ctrl = game.view().player(ownerId);
                                            if (ctrl != null) {
                                                ctrl.reconcile();
                                            }
                                            net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, ownerId);
                                        }
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND, Region.ASH_HEAP)
                                .candidates(av -> findImperatorBloodHuntCards(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> findImperatorBloodHuntTargets(av.game()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, actor) -> actor != null
                                        && !actor.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                        && !findImperatorBloodHuntCards(game, actor.controllerId()).isEmpty()
                                        && !findImperatorBloodHuntTargets(game).isEmpty()))
                        .usable(PoliticalCardHelpers.providerAttachedToMinion()));
    }

    /**
     * Builds {@code Information Exchange} ({@code 102383}): Nosferatu; allocate 3 pool burn among
     * 1+ Methuselahs and choose one of them to discard 1 card from their hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder informationExchange(String id) {
        String discardPromptId = id + ":discard";
        GameActionDefinition discardPrompt = GameActionDefinitionBuilder.create(discardPromptId)
                .name("Information Exchange: Choose Up to 1 Card to Discard from Chosen Methuselah's Hand")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose up to 1 card from the chosen Methuselah's hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(0, 1)
                        .candidates(av -> av.optionalId(Attributes.TARGET_PLAYER)
                                .filter(av.game()::hasView)
                                .map(pid -> av.game().view().player(pid).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_PLAYER)
                        .filter(game::hasView)
                        .map(game.view()::player)
                        .ifPresent(chosen -> {
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(cid -> game.getView(cid, CardView.class))
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                            && chosen.id().equals(c.ownerId()))
                                    .ifPresent(chosen::discardCard);
                            chosen.reconcile();
                            game.reconcile();
                        }))
                .build();

        return CardBuilder.create(id)
                .name("Information Exchange")
                .type(CardTypes.POLITICAL_ACTION)
                .clan("Nosferatu")
                .providedGameAction(discardPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.playerPoolAllocationArgument(
                                        Attributes.ALLOCATIONS, 1, 3))
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> PoliticalCardHelpers.activePlayers(av.game()).stream().map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    ref.allocationsRaw().ifPresent(raw -> {
                                        Map<UUID, Integer> allocs = PoliticalReferendumActions.parseAllocations(raw);
                                        allocs.forEach((pid, amt) -> {
                                            PlayerView p = game.view().player(pid);
                                            if (p != null && !p.isOusted()) {
                                                StandardGameActions.payPool(game, p, amt);
                                            }
                                        });
                                    });
                                    ref.targetPlayer().ifPresent(chosen -> {
                                        List<CardView> hand = chosen.hand();
                                        if (!hand.isEmpty()) {
                                            UUID callerId = ref.callingPlayerId();
                                            for (CardView hc : hand) {
                                                hc.set(Attributes.PRIVATE_PEEK_VIEWER, callerId);
                                            }
                                            StandardGameActions.openFollowUpPrompt(
                                                    game,
                                                    discardPromptId,
                                                    callerId,
                                                    callerId,
                                                    null,
                                                    Map.of(Attributes.TARGET_PLAYER, chosen.id().toString()));
                                        }
                                    });
                                }))
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Investiture} ({@code 101003}): requires Cardinal or Regent; each ready Cardinal
     * gets +1 vote; Camarilla vampires cannot vote; choose a Sabbat vampire -> attach granting
     * {@link Title#PRISCUS}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder investiture(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), vampireOfSect(Sect.SABBAT), PoliticalCardHelpers.notPersonaNonGrata());
        return CardBuilder.create(id)
                .name("Investiture")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(Attributes.TITLE, Title.PRISCUS)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> {
                                    ref.prohibitVoterSect(Sect.CAMARILLA);
                                    game.views()
                                            .filter(v -> isReady().test(game, v)
                                                    && vampireWithTitle(Title.CARDINAL).test(game, v))
                                            .forEach(c -> ref.addMinionBonusVotes(c.id(), 1));
                                })
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            if (!PoliticalCardHelpers.hasPersonaNonGrata(v)) {
                                                PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v);
                                            }
                                        })))
                        .assignable(vampireWithTitle(Title.CARDINAL, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Invitation Accepted} ({@code 101004}): put in play; Ministry become Camarilla.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder invitationAccepted(String id) {
        return PoliticalCardHelpers.clanAcceptanceToCamarilla(id, "Invitation Accepted", "Ministry");
    }

    /**
     * Builds {@code Jericho Founding} ({@code 101022}): requires non-Camarilla vampire; burn all
     * in-play locations.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder jerichoFounding(String id) {
        String promptId = id + ":repay_or_burn";
        return PoliticalCardHelpers.simplePolitical(id, "Jericho Founding",
                allOf(isVampire(), not(hasSect(Sect.CAMARILLA))),
                isReadyAndUnlocked(),
                (game, ref) -> {
                    List<View> locations = game.views()
                            .filter(v -> v.isInPlay()
                                    && v.optionalCard().map(Card::isLocation).orElse(false))
                            .sorted(Comparator.comparing(v -> v.id().toString()))
                            .toList();
                    PoliticalCardHelpers.enqueueRepayOrBurnTargets(game, locations, promptId);
                })
                .providedGameAction(PoliticalCardHelpers.repayOrBurnPromptDef(
                        promptId, "Jericho Founding", "Location"));
    }

    /**
     * Builds {@code Justicar Retribution} ({@code 101031}): requires Camarilla vampire; burns all
     * vampires with current bleed 3 or more.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder justicarRetribution(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Justicar Retribution", vampireOfSect(Sect.CAMARILLA), isReadyAndUnlocked(),
                (game, ref) -> game.views()
                        .filter(v -> isVampire().test(game, v)
                                && anyOf(isReady(), isInTorpor()).test(game, v)
                                && v.integerValue(Attributes.BLEED_AMOUNT, 1).value() >= 3)
                        .toList()
                        .forEach(v -> game.queue().push(
                                Events.changeMinionRegion(v.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT))));
    }

    /**
     * Builds {@code Kindred Restructure} ({@code 101052}): banned; requires Prince or Justicar;
     * choose another Methuselah to swap seats with in the new seating order.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kindredRestructure(String id) {
        return CardBuilder.create(id)
                .name("Kindred Restructure")
                .type(CardTypes.POLITICAL_ACTION)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> PoliticalCardHelpers.activePlayers(av.game()).stream()
                                                .filter(p -> !p.id().equals(av.controllerId()))
                                                .map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.targetPlayerId().ifPresent(otherId ->
                                        swapPlayerSeats(game, ref.callingPlayerId(), otherId))))
                        .assignable(vampireWithTitle(Title.PRINCE, Title.JUSTICAR))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> PoliticalCardHelpers.activePlayers(game).size() >= 2)));
    }

    /**
     * Builds {@code Kindred Segregation} ({@code 101053}): burn all in-play allies.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kindredSegregation(String id) {
        String promptId = id + ":repay_or_burn";
        return PoliticalCardHelpers.simplePolitical(id, "Kindred Segregation", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> {
                    List<View> allies = game.views()
                            .filter(v -> v.isInPlay() && isAlly().test(game, v))
                            .sorted(Comparator.comparing(v -> v.id().toString()))
                            .toList();
                    PoliticalCardHelpers.enqueueRepayOrBurnTargets(game, allies, promptId);
                })
                .providedGameAction(PoliticalCardHelpers.repayOrBurnPromptDef(
                        promptId, "Kindred Segregation", "Ally"));
    }

    /**
     * Builds {@code Kuta} ({@code 101069}): requires Laibon; choose a younger vampire with capacity
     * 6 or less -> attach (directed actions cost +1 blood; cannot block older vampires); any
     * vampire may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kuta(String id) {
        return CardBuilder.create(id)
                .name("Kuta")
                .type(CardTypes.POLITICAL_ACTION)
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        if (source == null || actor == null || candidateBlocker == null
                                || !source.attachedToId().map(candidateBlocker.id()::equals).orElse(false)
                                || !isVampire().test(game, actor)) {
                            return false;
                        }
                        return PoliticalCardHelpers.capacityOf(actor)
                                > PoliticalCardHelpers.capacityOf(candidateBlocker);
                    }
                })
                .costModifier(ctx -> {
                    if (ctx == null || ctx.payingMinion() == null || ctx.card() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean hasKuta = ctx.payingMinion().attachedViews().stream()
                            .anyMatch(att -> att.isInPlay() && !att.isAnyContested()
                                    && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                    if (!hasKuta) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean isDirected = ctx.game().view().currentAction()
                            .map(ActionView::isDirected).orElse(false);
                    return isDirected ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> {
                                            int actorCap = av.game().view().currentAction()
                                                    .map(ActionView::actingMinion)
                                                    .map(PoliticalCardHelpers::capacityOf)
                                                    .orElse(0);
                                            return av.game().views()
                                                    .filter(v -> anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                            && isVampire().test(av.game(), v)
                                                            && PoliticalCardHelpers.capacityOf(v) <= 6 && PoliticalCardHelpers.capacityOf(v) < actorCap)
                                                    .map(View::id).toList();
                                        })
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v))))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> {
                            int cap = PoliticalCardHelpers.capacityOf(s);
                            return game.views().anyMatch(v -> anyOf(isReady(), isInTorpor()).test(game, v)
                                    && isVampire().test(game, v) && PoliticalCardHelpers.capacityOf(v) <= 6 && PoliticalCardHelpers.capacityOf(v) < cap);
                        }))
                        .usable(StandardGameActions.handProviderUsable()))
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn Kuta", isVampire()));
    }

    /**
     * Builds {@code Legacy of Pander} ({@code 101087}): requires Sabbat vampire; put in play (each
     * non-titled Pander gets 1 vote); Sabbat vampires may call a +1 stealth referendum to burn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder legacyOfPander(String id) {
        return permanentPoliticalWithBurnRef(
                id, "Legacy of Pander", vampireOfSect(Sect.SABBAT), vampireOfSect(Sect.SABBAT))
                .referendumModifier(new net.vekn.vtes.effects.ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                        if (minion == null || !isReady().test(game, minion)) {
                            return 0;
                        }
                        return vampireOfClan(Clan.PANDER).test(game, minion)
                                && !isTitled().test(game, minion)
                                ? 1
                                : 0;
                    }
                });
    }

    private static List<UUID> lextalionisCandidates(Game game, UUID callerPlayerId) {
        if (game == null || callerPlayerId == null || !game.hasView(callerPlayerId)) {
            return List.of();
        }
        PlayerView caller = game.view().player(callerPlayerId);
        int callerLastTurn = caller.optionalInteger(Attributes.LAST_TURN_NUMBER, 0);
        return PoliticalCardHelpers.activePlayers(game).stream()
                .filter(p -> p.optionalInteger(Attributes.LAST_VP_GAINED_TURN, -1) > callerLastTurn)
                .map(View::id)
                .toList();
    }

    /**
     * Builds {@code Lextalionis} ({@code 101099}): choose a Methuselah who received a victory point
     * since your last turn -> lock all their minions and they do not unlock during their next
     * unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lextalionis(String id) {
        return CardBuilder.create(id)
                .name("Lextalionis")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> lextalionisCandidates(av.game(), av.controllerId()))
                                        .build())
                                .resolvePassed((game, ref) -> ref.targetPlayerId().ifPresent(pid -> game.views()
                                        .filter(v -> pid.equals(v.controllerId())
                                                && isReady().test(game, v) && isMinion().test(game, v))
                                        .toList()
                                        .forEach(m -> {
                                            m.set(Attributes.LOCKED, true);
                                            m.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                        }))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> s != null && !lextalionisCandidates(game, s.controllerId()).isEmpty())));
    }

    /**
     * Builds {@code Lily Prelude} ({@code 101109}): cost 1 blood; {@code [mel]} allocate 4 points
     * of pool burn among 1+ Methuselahs; {@code [MEL]} as above and choose a Methuselah to gain 1
     * pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lilyPrelude(String id) {
        return CardBuilder.create(id)
                .name("Lily Prelude")
                .type(CardTypes.POLITICAL_ACTION)
                .disciplines("mel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.playerPoolAllocationArgument(
                                        Attributes.ALLOCATIONS, 1, 4))
                                .resolvePassed(PoliticalReferendumActions::resolvePoolBurnAllocations))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.playerPoolAllocationArgument(
                                        Attributes.ALLOCATIONS, 1, 4))
                                .term(PoliticalReferendumActions.anyActivePlayerTargetArgument(
                                        Attributes.TARGET_PLAYER))
                                .resolvePassed((game, ref) -> {
                                    PoliticalReferendumActions.resolvePoolBurnAllocations(game, ref);
                                    ref.optionalId(Attributes.TARGET_PLAYER)
                                            .filter(game::hasView)
                                            .map(pid -> game.view().player(pid))
                                            .ifPresent(p -> PoliticalCardHelpers.gainPool(p, 1));
                                }))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))));
    }

    /**
     * Builds {@code Mark of the Damned} ({@code 101167}): each Methuselah burns X pool where X is
     * the number of vampires in their prey's ash heap.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder markOfTheDamned(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Mark of the Damned", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                    PlayerView prey = p.prey();
                    if (prey == null) {
                        return;
                    }
                    int vamps = (int) prey.ashHeap().stream()
                            .filter(c -> isVampire().test(game, c))
                            .count();
                    if (vamps > 0) {
                        StandardGameActions.payPool(game, p, vamps);
                    }
                }));
    }

    /**
     * Builds {@code Masquerade Enforcement} ({@code 101184}): requires Prince or Justicar; put in
     * play (moving a vampire uncontrolled -> ready costs +1 pool); Camarilla vampire may call +1
     * stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder masqueradeEnforcement(String id) {
        return permanentPoliticalWithBurnRef(id, "Masquerade Enforcement",
                vampireWithTitle(Title.PRINCE, Title.JUSTICAR), vampireOfSect(Sect.CAMARILLA));
    }

    /**
     * Builds {@code Might of the Camarilla} ({@code 101208}): requires Justicar or Inner Circle;
     * each Methuselah burns a vampire in their uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static void openNextMightOfCamarillaPrompt(Game game, String promptId) {
        List<UUID> queue = new ArrayList<>(PoliticalCardHelpers.parseUuidCsv(
                game.view().optionalString(Attributes.MIGHT_OF_CAMARILLA_QUEUE).orElse("")));
        while (!queue.isEmpty()) {
            UUID pid = queue.removeFirst();
            game.view().set(Attributes.MIGHT_OF_CAMARILLA_QUEUE,
                    queue.isEmpty() ? null : PoliticalCardHelpers.encodeUuidCsv(queue));
            if (!game.hasView(pid)) {
                continue;
            }
            PlayerView p = game.view().player(pid);
            if (p.isOusted()) {
                continue;
            }
            List<CardView> uncs = p.uncontrolled().stream()
                    .filter(v -> isVampire().test(game, v))
                    .toList();
            if (uncs.isEmpty()) {
                continue;
            }
            if (uncs.size() == 1) {
                uncs.getFirst().burn(Region.ASH_HEAP);
                game.reconcile();
                continue;
            }
            StandardGameActions.openFollowUpPrompt(game, promptId, pid, pid, null, Map.of());
            return;
        }
        game.view().set(Attributes.MIGHT_OF_CAMARILLA_QUEUE, (String) null);
    }

    private static CardBuilder mightOfTheCamarilla(String id) {
        String choosePromptId = id + ":choose_burn";
        GameActionDefinition choosePrompt = GameActionDefinitionBuilder.create(choosePromptId)
                .name("Might of the Camarilla: Choose an Uncontrolled Vampire to Burn")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose one of your uncontrolled vampires to burn")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.game().view().player(av.controllerId()).uncontrolled().stream()
                                .filter(v -> isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(u -> u.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                    && av.controllerId().equals(u.controllerId())
                                    && isVampire().test(game, u))
                            .ifPresent(u -> {
                                u.burn(Region.ASH_HEAP);
                                game.reconcile();
                            });
                    openNextMightOfCamarillaPrompt(game, choosePromptId);
                })
                .build();

        return PoliticalCardHelpers.simplePolitical(id, "Might of the Camarilla",
                vampireWithTitle(Title.JUSTICAR, Title.INNER_CIRCLE),
                isReadyAndUnlocked(),
                (game, ref) -> {
                    List<UUID> promptPlayers = new ArrayList<>();
                    for (PlayerView p : PoliticalCardHelpers.activePlayers(game)) {
                        List<CardView> uncs = p.uncontrolled().stream()
                                .filter(v -> isVampire().test(game, v))
                                .toList();
                        if (uncs.size() == 1) {
                            uncs.getFirst().burn(Region.ASH_HEAP);
                            game.reconcile();
                        } else if (uncs.size() > 1) {
                            promptPlayers.add(p.id());
                        }
                    }
                    if (!promptPlayers.isEmpty()) {
                        game.view().set(Attributes.MIGHT_OF_CAMARILLA_QUEUE,
                                PoliticalCardHelpers.encodeUuidCsv(promptPlayers));
                        if (game.view().currentGameAction().isEmpty()) {
                            openNextMightOfCamarillaPrompt(game, choosePromptId);
                        }
                    }
                })
                .providedGameAction(choosePrompt);
    }

    /**
     * Builds {@code My Kin Against the World} ({@code 101260}): cost X blood, max 1/turn; choose X
     * younger same-clan (or Laibon) vampires -> unlock acting vampire and chosen vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder myKinAgainstTheWorld(String id) {
        return CardBuilder.create(id)
                .name("My Kin Against the World")
                .type(CardTypes.POLITICAL_ACTION)
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> game.view().set(
                                        Attributes.MY_KIN_CALLED_TURN, game.view().turnNumber()))
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .selections(1, 10)
                                        .candidates(av -> av.game().view().currentAction()
                                                .map(ActionView::actingMinion)
                                                .map(actor -> eligibleKinTargets(av.game(), actor))
                                                .orElse(List.of()))
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    List<UUID> targets = PoliticalCardHelpers.parseUuidCsv(
                                            ref.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                                    ref.callingMinion().ifPresent(actor -> {
                                        int cost = Math.min(targets.size(), actor.optionalInteger(Attributes.BLOOD, 0));
                                        if (cost > 0) {
                                            StandardGameActions.payBlood(actor, cost);
                                        }
                                        actor.set(Attributes.LOCKED, false);
                                    });
                                    targets.stream().filter(game::hasView).map(game::getView)
                                            .forEach(v -> v.set(Attributes.LOCKED, false));
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                (game, actor) -> game.view().optionalInteger(Attributes.MY_KIN_CALLED_TURN, -1)
                                        != game.view().turnNumber()
                                        && !eligibleKinTargets(game, actor).isEmpty())));
    }

    /**
     * Builds {@code National Guard Support} ({@code 101266}): requires titled vampire; max 1 in
     * play; put in play (-1 stealth on directed actions); gains 1 counter during controller's
     * unlock phase; any vampire may call +1 stealth referendum to burn (each counter adds +1 vote
     * in favor of burning).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nationalGuardSupport(String id) {
        return CardBuilder.create(id)
                .name("National Guard Support")
                .type(CardTypes.POLITICAL_ACTION)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        return action != null && action.isDirected() ? -1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                        game, ref, game.view().player(ref.callingPlayerId()))))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().noneMatch(v -> v.isInPlay()
                                        && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_counter")
                        .name("National Guard Support: Add 1 Counter")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(id + ":unlock_counter")
                                && subject != null
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn(id + ":unlock_counter");
                            card.set(Attributes.COUNTERS, card.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            game.reconcile();
                        })))
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", true))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn National Guard Support", isVampire()));
    }

    private static BiPredicate<Game, View> notHasAttachedCard(String cardId) {
        return (game, v) -> v != null && v.attachedViews().stream()
                .noneMatch(att -> att.isInPlay()
                        && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Builds {@code Overseer} ({@code 101339}): requires Laibon with capacity > 4; Title
     * ({@link Title#MAGAJI}, 2 votes); each ready Guruhi gets +1 vote; attach to acting Laibon.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder overseer(String id) {
        return CardBuilder.create(id)
                .name("Overseer")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(Attributes.TITLE, Title.MAGAJI)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .bonusVoteClan("Guruhi")
                                .onStart((game, ref) -> ref.set(Attributes.IGNORE_MAGAJI_FOR_VOTES, true))
                                .resolvePassed((game, ref) -> ref.callingMinion()
                                        .filter(actor -> !PoliticalCardHelpers.hasPersonaNonGrata(actor))
                                        .ifPresent(actor ->
                                                PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, actor))))
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), hasMinCapacity(5)))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.notPersonaNonGrata()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static int parseCost(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    /**
     * Builds {@code Patsy} ({@code 101377}): requires Baron & controlling The Edge; choose a
     * titled non-Anarch vampire -> burn The Edge, remove their title, and their controller burns 2
     * pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder patsy(String id) {
        BiPredicate<Game, View> titledNonAnarch = allOf(
                isReady(), isVampire(), isTitled(), not(hasSect(Sect.ANARCH)));
        return CardBuilder.create(id)
                .name("Patsy")
                .type(CardTypes.POLITICAL_ACTION)
                .title(Title.BARON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> titledNonAnarch.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    if (game.view().hasEdge(ref.callingPlayerId())) {
                                        game.view().clearEdge();
                                    }
                                    ref.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView)
                                            .ifPresent(vamp -> {
                                                PoliticalCardHelpers.stripTitle(game, vamp);
                                                StandardGameActions.payPool(
                                                        game, game.view().player(vamp.controllerId()), 2);
                                            });
                                }))
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.view().hasEdge(s.controllerId())
                                        && game.views().anyMatch(v -> titledNonAnarch.test(game, v)))));
    }

    /**
     * Builds {@code Peace Treaty} ({@code 101380}): burn all in-play weapon equipment cards.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder peaceTreaty(String id) {
        String promptId = id + ":repay_or_burn";
        return PoliticalCardHelpers.simplePolitical(id, "Peace Treaty", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> {
                    List<View> weapons = game.views()
                            .filter(v -> v.isInPlay() && v.optionalCard()
                                    .map(c -> c.weaponDefinition().isPresent())
                                    .orElse(false))
                            .sorted(Comparator.comparing(v -> v.id().toString()))
                            .toList();
                    PoliticalCardHelpers.enqueueRepayOrBurnTargets(game, weapons, promptId);
                })
                .providedGameAction(PoliticalCardHelpers.repayOrBurnPromptDef(
                        promptId, "Peace Treaty", "Weapon"));
    }

    private static void penalizeTitledVotes(Game game, ReferendumView ref) {
        game.views()
                .filter(v -> isReady().test(game, v) && isVampire().test(game, v)
                        && isTitled().test(game, v)
                        && !vampireWithTitle(Title.PRISCUS).test(game, v))
                .forEach(v -> ref.addMinionBonusVotes(v.id(), -1));
        ref.set(Attributes.PRISCUS_BALLOT_PENALTY,
                ref.optionalInteger(Attributes.PRISCUS_BALLOT_PENALTY, 0) + 1);
        ref.set(Attributes.EDGE_VOTE_BONUS,
                ref.optionalInteger(Attributes.EDGE_VOTE_BONUS, 0) + 1);
    }

    private static CardBuilder permanentPoliticalWithBurnRef(
            String id,
            String name,
            BiPredicate<Game, View> callerAssignable,
            BiPredicate<Game, View> burnRefCaller) {
        return CardBuilder.create(id)
                .name(name)
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                        game, ref, game.view().player(ref.callingPlayerId()))))
                        .assignable(callerAssignable)
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn " + name, burnRefCaller));
    }

    /**
     * Builds {@code Permanent Vacation} ({@code 101390}): choose a ready ally -> remove from the
     * game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder permanentVacation(String id) {
        return CardBuilder.create(id)
                .name("Permanent Vacation")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> isReady().test(av.game(), v) && isAlly().test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(ally -> {
                                            ally.moveTo(Region.REMOVED);
                                            game.reconcile();
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isReady().test(game, v) && isAlly().test(game, v)))));
    }

    /**
     * Builds {@code Perpetual Care} ({@code 101391}): each Methuselah burns 2 pool for each
     * vampire in torpor they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder perpetualCare(String id) {
        return PoliticalCardHelpers.simplePolitical(id, "Perpetual Care", isVampire(), isReadyAndUnlocked(),
                (game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                    int torp = (int) game.views()
                            .filter(v -> p.id().equals(v.controllerId())
                                    && isVampire().test(game, v)
                                    && isInTorpor().test(game, v))
                            .count();
                    if (torp > 0) {
                        StandardGameActions.payPool(game, p, torp * 2);
                    }
                }));
    }

    /**
     * Builds {@code Persona Non Grata} ({@code 101393}): requires titled vampire; choose a
     * non-titled or Anarch vampire (max 1) -> attach (cannot gain non-Anarch title, -1 stealth on
     * directed actions).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder personaNonGrata(String id) {
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()), isVampire(),
                anyOf(not(isTitled()), vampireOfSect(Sect.ANARCH)),
                notHasAttachedCard(id));
        return CardBuilder.create(id)
                .name("Persona Non Grata")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(booleanTrueEffect(
                        Attributes.PERSONA_NON_GRATA_ACTIVE, "Persona Non Grata (cannot gain non-Anarch title)"))
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (action != null && action.isDirected() && source != null && actingMinion != null
                                && source.attachedToId().map(actingMinion.id()::equals).orElse(false)) {
                            return -1;
                        }
                        return 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> PoliticalCardHelpers.matchingViews(av.game(), targetFilter))
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> PoliticalCardHelpers.putReferendumCardInPlayOnHost(game, ref, v))))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(), PoliticalCardHelpers.hasMatchingView(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Political Flux} ({@code 101414}): choose a number from 1 to 12 -> sets next
     * predator oust pool reward to that number ({@link Attributes#POLITICAL_FLUX_OUST_POOL}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder politicalFlux(String id) {
        return CardBuilder.create(id)
                .name("Political Flux")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(NumberRangeArgument.builder(Attributes.AMOUNT)
                                        .min(1).max(12).unit("pool").build())
                                .resolvePassed((game, ref) -> {
                                    int reward = ref.optionalInteger(Attributes.AMOUNT, 6);
                                    game.view().set(Attributes.POLITICAL_FLUX_OUST_POOL, reward);
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Political Stranglehold} ({@code 101417}): max 1/game (cancel/block-safe); each
     * Methuselah gains 3 pool for each vampire they control with capacity 8 or more.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder politicalStranglehold(String id) {
        String flag = "played_once_" + id;
        return CardBuilder.create(id)
                .name("Political Stranglehold")
                .type(CardTypes.POLITICAL_ACTION)
                .oncePerGame()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> game.view().set(flag, true))
                                .resolvePassed((game, ref) -> PoliticalCardHelpers.activePlayers(game).forEach(p -> {
                                    int bigVamps = (int) game.views()
                                            .filter(v -> p.id().equals(v.controllerId())
                                                    && isVampire().test(game, v)
                                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                                    && hasMinCapacity(8).test(game, v))
                                            .count();
                                    PoliticalCardHelpers.gainPool(p, bigVamps * 3);
                                })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !wasOncePerGamePlayed(game, id, flag))));
    }

    /**
     * Builds {@code Praxis Solomon} ({@code 101473}): usable only if at least one card is
     * contested; choose a contested card to yield (burns chosen copy and clears contest).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder praxisSolomon(String id) {
        return CardBuilder.create(id)
                .name("Praxis Solomon")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                        .regions(Region.IN_PLAY, Region.READY, Region.TORPOR)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.isInPlay() && v.isContested())
                                                .map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(contested -> {
                                            String cardId = contested.optionalString(Attributes.CARD_ID).orElse(null);
                                            StandardGameActions.burnPermanentToAshHeap(game, contested);
                                            if (cardId != null) {
                                                List<View> others = game.views()
                                                        .filter(v -> v.isInPlay()
                                                                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                                        .toList();
                                                if (others.size() == 1) {
                                                    others.get(0).set(Attributes.CONTESTED, false);
                                                }
                                            }
                                            game.reconcile();
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> v.isInPlay() && v.isContested()))));
    }

    /**
     * Builds {@code Protect Thine Own} ({@code 101499}): cost 1 blood; requires Justicar or Inner
     * Circle; choose a non-Camarilla vampire (capacity < 6 unless Inner Circle) -> burn that
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder protectThineOwn(String id) {
        return CardBuilder.create(id)
                .name("Protect Thine Own")
                .type(CardTypes.POLITICAL_ACTION)
                .banned()
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> {
                                            boolean isIC = av.game().view().currentAction()
                                                    .map(ActionView::actingMinion)
                                                    .map(a -> vampireWithTitle(Title.INNER_CIRCLE).test(av.game(), a))
                                                    .orElse(false);
                                            return av.game().views()
                                                    .filter(v -> isVampire().test(av.game(), v)
                                                            && anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                            && !hasSect(Sect.CAMARILLA).test(av.game(), v)
                                                            && (isIC || v.integerValue(Attributes.CAPACITY, 0).value() < 6))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .ifPresent(vid -> game.queue().push(
                                                Events.changeMinionRegion(
                                                        vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)))))
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.INNER_CIRCLE))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), (game, actor) -> {
                            boolean isIC = vampireWithTitle(Title.INNER_CIRCLE).test(game, actor);
                            return game.views().anyMatch(v -> isVampire().test(game, v)
                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                    && !hasSect(Sect.CAMARILLA).test(game, v)
                                    && (isIC || v.integerValue(Attributes.CAPACITY, 0).value() < 6));
                        })));
    }

    /**
     * Builds {@code Public Vilification} ({@code 101514}): requires titled Sabbat vampire; choose
     * a ready younger vampire controlled by another Methuselah and a recipient vampire -> moves up
     * to 3 blood from target to recipient.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder publicVilification(String id) {
        return CardBuilder.create(id)
                .name("Public Vilification")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            View actor = av.game().view().currentAction()
                                                    .map(ActionView::actingMinion).orElse(null);
                                            int cap = actor != null ? PoliticalCardHelpers.capacityOf(actor) : 0;
                                            return av.game().views()
                                                    .filter(v -> isReady().test(av.game(), v)
                                                            && isVampire().test(av.game(), v)
                                                            && !av.controllerId().equals(v.controllerId())
                                                            && PoliticalCardHelpers.capacityOf(v) < cap)
                                                    .map(View::id).toList();
                                        })
                                        .build())
                                .term(AllocationArgument.builder(Attributes.ALLOCATIONS)
                                        .targetEntityTypes(EntityType.MINION, EntityType.CARD)
                                        .candidates(av -> {
                                            UUID victimId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                            return av.game().views()
                                                    .filter(v -> v.isInPlay()
                                                            && !v.isAnyContested()
                                                            && anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                            && isVampire().test(av.game(), v)
                                                            && !v.id().equals(victimId))
                                                    .map(View::id).toList();
                                        })
                                        .exactTotal(3)
                                        .minTargets(1)
                                        .minPerTarget(1)
                                        .unit("blood")
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    View victim = ref.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    if (victim == null) {
                                        return;
                                    }
                                    int remaining = victim.optionalInteger(Attributes.BLOOD, 0);
                                    Map<UUID, Integer> allocs = PoliticalReferendumActions.parseAllocations(
                                            ref.allocationsRaw().orElse(""));
                                    for (Map.Entry<UUID, Integer> entry : allocs.entrySet()) {
                                        if (remaining <= 0) {
                                            break;
                                        }
                                        UUID recId = entry.getKey();
                                        if (victim.id().equals(recId) || !game.hasView(recId)) {
                                            continue;
                                        }
                                        int move = Math.min(remaining, Math.max(0, entry.getValue()));
                                        if (move > 0) {
                                            StandardGameActions.payBlood(victim, move);
                                            StandardGameActions.gainBloodCapped(game.getView(recId), move);
                                            remaining -= move;
                                        }
                                    }
                                }))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> {
                            int cap = PoliticalCardHelpers.capacityOf(s);
                            return game.views().anyMatch(v -> isReady().test(game, v)
                                    && isVampire().test(game, v)
                                    && !s.controllerId().equals(v.controllerId())
                                    && PoliticalCardHelpers.capacityOf(v) < cap);
                        })));
    }

    private static EntityChoiceArgument readyMinionTargetArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> isReady().test(av.game(), v) && isMinion().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

    private static EntityChoiceArgument readyVampireTargetArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> isReady().test(av.game(), v) && isVampire().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

    private static List<PlayerView> seatOrder(Game game) {
        List<PlayerView> active = PoliticalCardHelpers.activePlayers(game);
        if (active.isEmpty()) {
            return List.of();
        }
        List<PlayerView> ordered = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        PlayerView cur = active.get(0);
        while (cur != null && seen.add(cur.id())) {
            ordered.add(cur);
            cur = cur.prey();
        }
        for (PlayerView p : active) {
            if (seen.add(p.id())) {
                ordered.add(p);
            }
        }
        return ordered;
    }

    private static void stripTitle(Game game, View vampire) {
        vampire.set(Attributes.TITLE, "");
        vampire.set(Attributes.CONTESTED_TITLE, (String) null);
        vampire.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && att.attributeEffects().stream()
                        .anyMatch(ae -> Attributes.TITLE.equals(ae.attribute())))
                .toList()
                .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
        game.reconcile();
    }

    private static CardBuilder stripTitleReferendum(
            String id,
            String name,
            BiPredicate<Game, View> callerFilter,
            Title targetTitle) {
        BiPredicate<Game, View> targetFilter = allOf(isReady(), vampireWithTitle(targetTitle));
        return CardBuilder.create(id)
                .name(name)
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> targetFilter.test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> PoliticalCardHelpers.stripTitle(game, v))))
                        .assignable(callerFilter)
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> targetFilter.test(game, v)))));
    }

    private static void swapPlayerSeats(Game game, UUID firstId, UUID secondId) {
        if (firstId == null || secondId == null || firstId.equals(secondId)) {
            return;
        }
        List<PlayerView> order = seatOrder(game);
        int idxA = -1;
        int idxB = -1;
        for (int i = 0; i < order.size(); i++) {
            if (firstId.equals(order.get(i).id())) {
                idxA = i;
            } else if (secondId.equals(order.get(i).id())) {
                idxB = i;
            }
        }
        if (idxA < 0 || idxB < 0) {
            return;
        }
        List<PlayerView> swapped = new ArrayList<>(order);
        PlayerView tmp = swapped.get(idxA);
        swapped.set(idxA, swapped.get(idxB));
        swapped.set(idxB, tmp);
        int n = swapped.size();
        for (int i = 0; i < n; i++) {
            PlayerView p = swapped.get(i);
            PlayerView prey = swapped.get((i + 1) % n);
            PlayerView pred = swapped.get((i - 1 + n) % n);
            p.set(Attributes.PREY, prey.id());
            p.set(Attributes.PREDATOR, pred.id());
        }
        game.reconcile();
    }

    /**
     * Builds {@code The Eldest Command Undeath} ({@code 100623}): cost X blood; requires Laibon;
     * choose a vampire controlled by your prey with capacity < X -> burn that vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theEldestCommandUndeath(String id) {
        return CardBuilder.create(id)
                .name("The Eldest Command Undeath")
                .type(CardTypes.POLITICAL_ACTION)
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, ref) -> ref.action()
                                        .ifPresent(act -> act.set(Attributes.CANNOT_GAIN_BLOOD_THIS_ACTION, true)))
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY, Region.TORPOR)
                                        .candidates(av -> {
                                            int x = av.game().view().currentAction()
                                                    .map(a -> a.optionalInteger(Attributes.AMOUNT, 0))
                                                    .orElse(0);
                                            PlayerView prey = av.game().view().player(av.controllerId()).prey();
                                            if (prey == null) {
                                                return List.of();
                                            }
                                            return av.game().views()
                                                    .filter(v -> prey.id().equals(v.controllerId())
                                                            && anyOf(isReady(), isInTorpor()).test(av.game(), v)
                                                            && isVampire().test(av.game(), v)
                                                            && PoliticalCardHelpers.capacityOf(v) < x)
                                                    .map(View::id).toList();
                                        })
                                        .build())
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(v -> {
                                            v.burn(Region.ASH_HEAP);
                                            game.reconcile();
                                        })))
                        .evaluate((game, av) -> game.view().currentAction()
                                .ifPresent(act -> act.set(Attributes.CANNOT_GAIN_BLOOD_THIS_ACTION, true)))
                        .variableBloodCost((game, av) -> Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)))
                        .argument(StandardGameActions.variableBloodCostArgument(Attributes.AMOUNT, 2))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(2), (game, s) -> {
                            PlayerView prey = game.view().player(s.controllerId()).prey();
                            if (prey == null) {
                                return false;
                            }
                            int blood = s.optionalInteger(Attributes.BLOOD, 0);
                            return game.views().anyMatch(v -> prey.id().equals(v.controllerId())
                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                    && isVampire().test(game, v) && PoliticalCardHelpers.capacityOf(v) < blood);
                        })));
    }

    /**
     * Builds {@code The Final Nights} ({@code 100731}): passed -> each vampire burns 1 blood;
     * failed -> acting vampire burns 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theFinalNights(String id) {
        return CardBuilder.create(id)
                .name("The Final Nights")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> game.views()
                                        .filter(v -> isVampire().test(game, v)
                                                && anyOf(isReady(), isInTorpor()).test(game, v)
                                                && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                                        .forEach(v -> StandardGameActions.payBlood(v, 1)))
                                .resolveFailed((game, ref) -> ref.callingMinion()
                                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) > 0)
                                        .ifPresent(v -> StandardGameActions.payBlood(v, 1))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code The Meddling of Semsith} ({@code 101192}): choose another Methuselah; put in
     * play (-1 hand size to controller; chosen Methuselah does not replace cards during minion
     * phases); any vampire may call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theMeddlingOfSemsith(String id) {
        return CardBuilder.create(id)
                .name("The Meddling of Semsith")
                .type(CardTypes.POLITICAL_ACTION)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.HAND_SIZE, -1, "The Meddling of Semsith (-1 hand size)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                        .entityTypes(EntityType.PLAYER)
                                        .candidates(av -> PoliticalCardHelpers.activePlayers(av.game()).stream()
                                                .filter(p -> !p.id().equals(av.controllerId()))
                                                .map(View::id).toList())
                                        .build())
                                .resolvePassed((game, ref) -> {
                                    UUID chosenId = ref.targetPlayerId().orElse(null);
                                    PoliticalCardHelpers.putReferendumCardInPlayOnPlayer(
                                            game, ref, game.view().player(ref.callingPlayerId()));
                                    if (chosenId != null) {
                                        ref.action().flatMap(ActionView::sourceCard)
                                                .ifPresent(c -> c.set(Attributes.TARGET_PLAYER, chosenId));
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> PoliticalCardHelpers.activePlayers(game).size() >= 2))
                        .usable(StandardGameActions.handProviderUsable()))
                .referendumDefinition(PoliticalCardHelpers.burnCardReferendumDef(id + ":burn_ref:ref", false))
                .providedGameAction(PoliticalCardHelpers.burnCardReferendumAction(
                        id + ":burn_ref", "Call Referendum to Burn The Meddling of Semsith", isVampire()));
    }

    /**
     * Builds {@code The Peace of Khetamon} ({@code 101379}): choose a vampire in torpor -> move
     * that vampire to the uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder thePeaceOfKhetamon(String id) {
        return CardBuilder.create(id)
                .name("The Peace of Khetamon")
                .type(CardTypes.POLITICAL_ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(PoliticalReferendumActions.torporVampireArgument(Attributes.TARGET_MINION))
                                .resolvePassed((game, ref) -> ref.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView).map(game::getView)
                                        .ifPresent(vamp -> PoliticalReferendumActions.moveVampireToUncontrolled(
                                                game, vamp))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> game.views()
                                        .anyMatch(v -> isVampire().test(game, v) && isInTorpor().test(game, v)))));
    }
}
