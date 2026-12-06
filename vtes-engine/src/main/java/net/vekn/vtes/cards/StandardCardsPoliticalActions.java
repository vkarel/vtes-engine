package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.AllocationArgument;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.PoliticalCardFactories;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Political Action library cards.
 */
final class StandardCardsPoliticalActions {

    private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
            StandardCardsPoliticalActions::registerPart1,
            StandardCardsPoliticalActions::registerPart2,
            StandardCardsPoliticalActions::registerPart3,
            StandardCardsPoliticalActions::registerPart4,
            StandardCardsPoliticalActions::registerPart5);

    private StandardCardsPoliticalActions() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        StandardCards.runRegistrars(cards, PARTS);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, PoliticalWave22Factories.alastor("100038"));

        add(cards, CardBuilder.create("100056")
                .name("Anarch Salon")
                .type("Political Action")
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

        add(cards, PoliticalWave22Factories.anathema("100060"));

        add(cards, PoliticalWave22Factories.ancientInfluence("100064"));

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
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder("100084")
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.isInPlay()
                                                        && !v.isContested()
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
                        .usable(isReadyAndUnlocked()))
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
                                        && !v.isContested()
                                        && isVampire().test(game, v)
                                        && isReady().test(game, v)
                                        && !subject.controllerId().equals(v.controllerId()))))
                        .usable(providerAttachedToSubject())
                        .argumentValidator(Attributes.TARGET_MINION,
                                (av, val) -> StandardGameActions
                                        .minionTargetValidator(allOf(isVampire(), isReady()))
                                        .test(av, val)
                                        && !av.controllerId().equals(
                                                av.game().getView(UUID.fromString(val.trim())).controllerId())))
                .providedGameAction(GameActionDefinitionBuilder.create("100084:burn_referendum")
                        .name("Archon: Call Referendum to Burn")
                        .political(ReferendumDefinition.builder("100084:burn_referendum")
                                .resolvePassed((game, ref) -> ref.sourceCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(archon -> StandardGameActions.burnPermanentToAshHeap(game, archon))))
                        .assignable(vampireOfSect(Sect.CAMARILLA))
                        .usable(isReadyAndUnlocked())
                        .usable(providerInPlay())));

        add(cards, PoliticalWave13Factories.autarkisPersecution("100115"));

        add(cards, PoliticalWave22Factories.autoDaFe("100116"));

        add(cards, CardBuilder.create("100131")
                .name("Banishment")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .termValidator(
                                        Attributes.TARGET_MINION,
                                        StandardGameActions.youngerReadyVampireTargetValidator())
                                .resolvePassed(StandardGameActions::resolveBanishment))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), hasYoungerReadyVampire()))));

        add(cards, PoliticalCardFactories.clanJusticar("102268", "Banu Haqim"));

        add(cards, PoliticalWave13Factories.benefitPerformance("100151"));

        add(cards, PoliticalWave22Factories.beyondReproach("100158"));

        add(cards, PoliticalWave22Factories.bloodSiege("100210"));

        add(cards, PoliticalWave22Factories.brinksmanship("100255"));

        add(cards, PoliticalCardFactories.clanJusticar("100262", "Brujah"));

        add(cards, PoliticalWave22Factories.camarillaExemplary("100284"));

        add(cards, PoliticalWave22Factories.camarillaThreat("100285"));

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

        add(cards, PoliticalWave13Factories.cantTakeItWithYou("100289"));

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

        add(cards, PoliticalWave13Factories.codeOfMilanSuspended("100371"));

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

        add(cards, PoliticalWave13Factories.commandOfTheHarpies("100382"));

        add(cards, PoliticalWave13Factories.confiscation("102271"));

        add(cards, CardBuilder.create("100410")
                .name("Consanguineous Boon")
                .type("Political Action")
                .boon()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .termValidator(Attributes.CLAN, (actionView, clanStr) -> {
                                    if (clanStr == null || clanStr.isBlank()) {
                                        return false;
                                    }
                                    String trimmed = clanStr.trim();
                                    for (Clan c : Clan.values()) {
                                        if (c.getDisplayName().equalsIgnoreCase(trimmed)
                                                || c.name().equalsIgnoreCase(trimmed)) {
                                            return true;
                                        }
                                    }
                                    return false;
                                })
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

        add(cards, CardBuilder.create("100414")
                .name("Conservative Agitation")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .termValidator(
                                        Attributes.ALLOCATIONS,
                                        StandardGameActions.playerPoolAllocationValidator(
                                                2, StandardGameActions::activePlayerCount))
                                .resolvePassed(StandardGameActions::resolvePoolBurnAllocations))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), hasAtLeastActivePlayers(2)))));

        add(cards, PoliticalWave13Factories.corruptionsPurge("100431"));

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
    }

    private static void registerPart2(Map<String, Card> cards) {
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

        add(cards, PoliticalWave22Factories.cunctatorMotion("100481"));

        add(cards, PoliticalWave22Factories.deployTheHand("100525"));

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

        add(cards, PoliticalWave13Factories.diversity("100564"));

        add(cards, PoliticalWave22Factories.dogsOfWar("100569"));

        add(cards, CardBuilder.create("100570")
                .name("Domain Challenge")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed(StandardGameActions::resolveDomainChallenge))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())));

        add(cards, PoliticalWave22Factories.dramaticUpheaval("100583"));

        add(cards, PoliticalWave22Factories.eatTheRich("100605"));

        add(cards, CardBuilder.create("102318")
                .name("Empires Fall")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.empiresFallPlayersArgument())
                                .resolvePassed(StandardGameActions::resolveEmpiresFall))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(isReadyAndUnlocked())));

        add(cards, PoliticalWave13Factories.exclusionPrinciple("100671"));

        add(cards, PoliticalWave13Factories.excommunication("100672"));

        add(cards, CardBuilder.create("102276")
                .name("Expulsion")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.isInPlay()
                                                        && !v.isContested()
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
                                    UUID callerPlayerId = ref.callingPlayer().map(PlayerView::id).orElse(null);
                                    for (String token : raw.split(",")) {
                                        String trimmed = token.trim();
                                        if (!trimmed.isEmpty()) {
                                            UUID minionId = UUID.fromString(trimmed);
                                            game.views()
                                                    .filter(v -> minionId.equals(v.id()))
                                                    .findFirst()
                                                    .ifPresent(v -> TimedMinionRestrictions.applySilence(
                                                            v, EffectDuration.END_OF_TURN, callerPlayerId, "102276"));
                                        }
                                    }
                                }))
                        .assignable(vampireWithTitle(Title.PRIMOGEN, Title.PRINCE))
                        .usable(isReadyAndUnlocked())));

        add(cards, PoliticalWave13Factories.fanfareForElysium("100700"));

        add(cards, PoliticalWave13Factories.findingThePath("100732"));

        add(cards, PoliticalWave13Factories.firebrand("100736"));

        add(cards, PoliticalWave22Factories.firstTraditionTheMasquerade("100737"));

        add(cards, PoliticalWave22Factories.freeStatesRant("100790"));

        add(cards, PoliticalCardFactories.clanJusticar("100806", "Gangrel"));

        add(cards, PoliticalWave22Factories.giovanniAcceptance("100829"));

        add(cards, PoliticalWave13Factories.handIntervention("100881"));

        add(cards, PoliticalWave22Factories.hidingInTheOpen("100922"));

        add(cards, PoliticalWave22Factories.hierophant("100923"));

        add(cards, PoliticalWave22Factories.highStakes("100928"));

        add(cards, PoliticalWave13Factories.honorTheElders("100933"));

        add(cards, PoliticalWave22Factories.imperator("100960"));

        add(cards, PoliticalWave22Factories.investiture("101003"));

        add(cards, PoliticalWave22Factories.invitationAccepted("101004"));

        add(cards, PoliticalWave22Factories.jerichoFounding("101022"));
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, PoliticalWave13Factories.justicarRetribution("101031"));

        add(cards, PoliticalWave22Factories.kindredRestructure("101052"));

        add(cards, PoliticalWave22Factories.kindredSegregation("101053"));

        add(cards, CardBuilder.create("101056")
                .name("Kine Resources Contested")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.playerPoolAllocationArgument(Attributes.ALLOCATIONS, 2, 4))
                                .resolvePassed(StandardGameActions::resolvePoolBurnAllocations))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), hasAtLeastActivePlayers(2)))));

        add(cards, PoliticalWave22Factories.kuta("101069"));

        add(cards, PoliticalCardFactories.clanJusticar("102272", "Lasombra"));

        add(cards, PoliticalWave22Factories.legacyOfPander("101087"));

        add(cards, PoliticalWave22Factories.lextalionis("101099"));

        add(cards, PoliticalWave13Factories.lilyPrelude("101109"));

        add(cards, PoliticalCardFactories.clanJusticar("101154", "Malkavian"));

        add(cards, PoliticalWave13Factories.markOfTheDamned("101167"));

        add(cards, PoliticalWave22Factories.masqueradeEnforcement("101184"));

        add(cards, PoliticalWave22Factories.mightOfTheCamarilla("101208"));

        add(cards, PoliticalWave13Factories.myKinAgainstTheWorld("101260"));

        add(cards, PoliticalWave22Factories.nationalGuardSupport("101266"));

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
                                                && !v.isContested()
                                                && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && isVampire().test(game, v)
                                                && v.integerValue(Attributes.CAPACITY, 0).value() <= 4);
                                        StandardGameActions.payPool(game, player, hasYoungVamp ? 4 : 1);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())));

        add(cards, PoliticalCardFactories.clanJusticar("101299", "Nosferatu"));

        add(cards, PoliticalWave22Factories.overseer("101339"));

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

        add(cards, PoliticalWave13Factories.patsy("101377"));

        add(cards, PoliticalWave22Factories.peaceTreaty("101380"));

        add(cards, PoliticalWave13Factories.permanentVacation("101390"));

        add(cards, PoliticalWave13Factories.perpetualCare("101391"));

        add(cards, PoliticalWave22Factories.personaNonGrata("101393"));

        add(cards, PoliticalWave22Factories.politicalFlux("101414"));

        add(cards, PoliticalWave13Factories.politicalStranglehold("101417"));

        add(cards, PoliticalCardFactories.praxisSeizure("101447", "Amsterdam"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101448", "Athens", "Tremere"));
        add(cards, PoliticalCardFactories.praxisSeizure("101449", "Atlanta"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101450", "Barcelona", "Tremere"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101451", "Berlin", "Ventrue"));
        add(cards, PoliticalCardFactories.praxisSeizure("101452", "Boston"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101453", "Brussels", "Nosferatu"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101454", "Cairo", "Ventrue"));
        add(cards, PoliticalCardFactories.praxisSeizure("101455", "Chicago"));
        add(cards, PoliticalCardFactories.praxisSeizure("101456", "Cleveland"));
        add(cards, PoliticalCardFactories.praxisSeizure("101457", "Dallas"));
        add(cards, PoliticalCardFactories.praxisSeizure("101458", "Dublin"));
        add(cards, PoliticalCardFactories.praxisSeizure("101459", "Frankfurt"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101460", "Geneva", "Ventrue"));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101461", "Glasgow", "Gangrel"));
        add(cards, PoliticalCardFactories.praxisSeizure("101462", "Houston"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanLockAndVotes("101463", "Istanbul", "Banu Haqim"));
        add(cards, PoliticalCardFactories.praxisSeizure("101464", "London"));
        add(cards, PoliticalCardFactories.praxisSeizure("101465", "Miami"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101466", "Monaco", "Toreador"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101467", "Paris", "Toreador"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101468", "Rome", "Brujah"));
        add(cards, PoliticalCardFactories.praxisSeizure("101469", "Seattle"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanCapacity("101470", "Stockholm", "Malkavian"));
        add(cards, PoliticalCardFactories.praxisSeizureWithClanLockAndVotes("101471", "Venice", "Giovanni"));
        add(cards, PoliticalCardFactories.praxisSeizure("101472", "Washington, D.C."));
        add(cards, PoliticalCardFactories.praxisSeizure("102307", "York"));

        add(cards, PoliticalWave22Factories.praxisSolomon("101473"));

        add(cards, PoliticalWave13Factories.protectThineOwn("101499"));

        add(cards, PoliticalWave22Factories.publicVilification("101514"));

        add(cards, PoliticalWave13Factories.rabbleRazing("101535"));

        add(cards, CardBuilder.create("102303")
                .name("Raising the Portcullis")
                .type("Political Action")
                .clan("Lasombra")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    View card = ref.sourceCard()
                                            .or(() -> ref.optionalId(Attributes.ACTION)
                                                    .filter(game::hasView)
                                                    .map(id -> game.getView(id, net.vekn.vtes.views.ActionView.class))
                                                    .flatMap(net.vekn.vtes.views.ActionView::sourceCard))
                                            .orElse(null);
                                    PlayerView caller = ref.callingPlayer().orElse(null);
                                    if (card != null && caller != null) {
                                        card.set(Attributes.CONTROLLER, caller.id());
                                        card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                        caller.attachView(card);
                                        caller.reconcile();
                                    }
                                }))
                        .assignable(vampireOfClan("Lasombra"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && subject != null
                                        && game.views().noneMatch(v -> v.isInPlay()
                                                && subject.controllerId().equals(v.controllerId())
                                                && "102303".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("102303:burn")
                        .name("Call Referendum to Burn Raising the Portcullis")
                        .political(ReferendumDefinition.builder("102303:burn")
                                .resolvePassed((game, ref) -> ref.sourceCard()
                                        .or(() -> ref.optionalId(Attributes.PROVIDER)
                                                .filter(game::hasView)
                                                .map(game::getView))
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(providerInPlay())));

        add(cards, PoliticalWave22Factories.ravnosAcceptance("101551"));

        add(cards, CardBuilder.create("101567")
                .name("Reckless Agitation")
                .type("Political Action")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.otherPlayersPoolAllocationArgument(
                                        Attributes.ALLOCATIONS, 2, 6))
                                .resolvePassed(StandardGameActions::resolvePoolBurnAllocations))
                        .assignable(allOf(
                                isVampire(),
                                hasAnySect(Sect.INDEPENDENT, Sect.ANARCH),
                                hasMinCapacity(5)))
                        .usable(allOf(readyWithBlood(2), hasAtLeastActivePlayers(3)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, PoliticalWave13Factories.regainingTheUpperHand("101583"));

        add(cards, PoliticalWave22Factories.reinforcements("101590"));

        add(cards, PoliticalWave22Factories.reinsOfPower("101591"));

        add(cards, PoliticalWave22Factories.reversalOfFortunes("101629"));

        add(cards, PoliticalWave22Factories.revocationOfTyre("101630"));

        add(cards, CardBuilder.create("101631")
                .name("Revolutionary Council")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.revolutionaryCouncilAnarchsArgument())
                                .term(StandardGameActions.revolutionaryCouncilAllocationsArgument())
                                .resolvePassed(StandardGameActions::resolveRevolutionaryCouncil))
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(isReadyAndUnlocked())));

        add(cards, PoliticalWave22Factories.rumorsOfGehenna("101663"));

        add(cards, PoliticalWave22Factories.sabbatInquisitor("101666"));

        add(cards, PoliticalWave22Factories.sabbatPriest("101667"));

        add(cards, PoliticalWave22Factories.sabbatThreat("101668"));

        add(cards, PoliticalWave13Factories.sacrifice("101671"));

        add(cards, PoliticalWave13Factories.scourge("101695"));

        add(cards, PoliticalWave13Factories.screwTheMasquerade("101699"));

        add(cards, PoliticalWave22Factories.seraph("101723"));

        add(cards, PoliticalWave22Factories.snipeHunt("101815"));

        add(cards, PoliticalWave22Factories.sweeper("101915"));

        add(cards, PoliticalWave13Factories.templar("101952"));

        add(cards, PoliticalWave22Factories.theEldestCommandUndeath("100623"));

        add(cards, PoliticalWave13Factories.theFinalNights("100731"));

        add(cards, PoliticalWave22Factories.theMeddlingOfSemsith("101192"));
    }

    private static void registerPart5(Map<String, Card> cards) {
        add(cards, PoliticalWave13Factories.thePeaceOfKhetamon("101379"));

        add(cards, PoliticalWave13Factories.theSecretMustBeKept("101709"));

        add(cards, PoliticalWave13Factories.tithings("101986"));

        add(cards, PoliticalCardFactories.clanJusticar("101990", "Toreador"));

        add(cards, PoliticalWave13Factories.traditionUpheld("102004"));

        add(cards, PoliticalWave13Factories.transferOfPower("102010"));

        add(cards, PoliticalWave13Factories.treatyOfTyreEnforced("102019"));

        add(cards, PoliticalCardFactories.clanJusticar("102021", "Tremere"));

        add(cards, PoliticalWave22Factories.tribunalJudgment("102022"));

        add(cards, PoliticalWave22Factories.trumpedUpCharges("102042"));

        add(cards, PoliticalWave13Factories.velesHunt("102099"));

        add(cards, PoliticalCardFactories.clanJusticar("102111", "Ventrue"));

        add(cards, CardBuilder.create("102348")
                .name("War of Ages")
                .type("Political Action")
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed((game, ref) -> {
                                    View card = ref.sourceCard()
                                            .or(() -> ref.optionalId(Attributes.ACTION)
                                                    .filter(game::hasView)
                                                    .map(id -> game.getView(id, net.vekn.vtes.views.ActionView.class))
                                                    .flatMap(net.vekn.vtes.views.ActionView::sourceCard))
                                            .orElse(null);
                                    PlayerView caller = ref.callingPlayer().orElse(null);
                                    if (card != null && caller != null) {
                                        card.set(Attributes.CONTROLLER, caller.id());
                                        card.set(Attributes.LOCKED, false);
                                        card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                        caller.attachView(card);
                                        game.checkContest(card);
                                        caller.reconcile();
                                    }
                                }))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("102348:prey_burn_pool")
                        .name("War of Ages: Prey Burns 1 Pool")
                        .use()
                        .mandatory((game, subject) -> true)
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && subject instanceof PlayerView prey
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn("102348:unlock")
                                && prey.id().equals(game.view().player(provider.controllerId()).preyId()))
                        .evaluate((game, av) -> av.provider().ifPresent(war -> {
                            war.markUsedThisTurn("102348:unlock");
                            if (av.subject().orElse(null) instanceof PlayerView prey && !prey.isOusted()) {
                                StandardGameActions.payPool(game, prey, 1);
                                game.queue().push(net.vekn.vtes.events.Events.checkGameState());
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create("102348:burn")
                        .name("War of Ages: Call Referendum to Burn")
                        .political(ReferendumDefinition.builder("102348:burn")
                                .onStart((game, ref) -> ref.callingPlayer()
                                        .ifPresent(p -> StandardGameActions.payPool(game, p, 1)))
                                .resolvePassed((game, ref) -> ref.sourceCard()
                                        .or(() -> ref.optionalId(Attributes.PROVIDER)
                                                .filter(game::hasView)
                                                .map(game::getView))
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(readyWithPool(1))
                        .usable(providerInPlay())));

        add(cards, PoliticalWave13Factories.warrant("102148"));

        add(cards, PoliticalWave13Factories.watchtowerGreatestFall("102157"));

        add(cards, PoliticalWave13Factories.wrathOfTheInnerCircle("102195"));

        add(cards, PoliticalWave22Factories.yearOfFortune("102200"));

        add(cards, PoliticalWave22Factories.informationExchange("102383"));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
