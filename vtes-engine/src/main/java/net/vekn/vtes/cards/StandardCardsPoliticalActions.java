package net.vekn.vtes.cards;

import java.util.Map;
import java.util.UUID;
import net.vekn.vtes.effects.AllocationArgument;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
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

    private StandardCardsPoliticalActions() {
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
        add(cards, CardBuilder.create("100038")
                .name("Alastor")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.INNER_CIRCLE, Title.JUSTICAR)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100056")
                .name("Anarch Salon")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed(StandardGameActions::resolveAnarchSalon))
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100059")
                .name("Anarchist Uprising")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed(StandardGameActions::resolveAncillaEmpowerment))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100060")
                .name("Anathema")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100064")
                .name("Ancient Influence")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100065")
                .name("Ancilla Empowerment")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed(StandardGameActions::resolveAncillaEmpowerment))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100084")
                .name("Archon")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100115")
                .name("Autarkis Persecution")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100116")
                .name("Auto-da-f\u00e9")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(
                                isVampire(),
                                anyOf(
                                        hasAnyTitle(Title.CARDINAL, Title.REGENT),
                                        hasTrait("inquisitor"))))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                hasYoungerReadyVampire()))));

        add(cards, CardBuilder.create("102268")
                .name("Banu Haqim Justicar")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100151")
                .name("Benefit Performance")
                .type("Political Action")
                .clan("Daughter of Cacophony")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasClan("Daughter of Cacophony")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100158")
                .name("Beyond Reproach")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasTitle(Title.PRINCE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100210")
                .name("Blood Siege")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100255")
                .name("Brinksmanship")
                .type("Political Action")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100262")
                .name("Brujah Justicar")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100284")
                .name("Camarilla Exemplary")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100285")
                .name("Camarilla Threat")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1),
                                hasAtLeastActivePlayers(3)))));

        add(cards, CardBuilder.create("100289")
                .name("Can't Take it with You")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100294")
                .name("Cardinal Benediction")
                .type("Political Action")
                .attributeEffect(Attributes.TITLE, Title.CARDINAL)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .onStart((game, referendum) -> referendum.restrictVoterSects(Sect.SABBAT))
                                .term(StandardGameActions.cardinalBenedictionTargetArgument())
                                .resolvePassed(StandardGameActions::resolveCardinalBenediction))
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, net.vekn.vtes.enums.Region.class, null)
                                                == net.vekn.vtes.enums.Region.READY
                                                && !v.isContested()
                                                && isVampire().test(game, v)
                                                && hasSect(Sect.SABBAT).test(game, v)
                                                && v.integerValue(Attributes.CAPACITY, 0).value() >= 7)))));

        add(cards, CardBuilder.create("100371")
                .name("Code of Milan Suspended")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102312")
                .name("Cold War")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.coldWarPlayerArgument())
                                .term(StandardGameActions.coldWarLocationArgument())
                                .resolvePassed(StandardGameActions::resolveColdWar))
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100382")
                .name("Command of the Harpies")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102271")
                .name("Confiscation")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100410")
                .name("Consanguineous Boon")
                .type("Political Action")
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
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100411")
                .name("Consanguineous Condemnation")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                hasAtLeastActivePlayers(2)))));

        add(cards, CardBuilder.create("100431")
                .name("Corruption's Purge")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.INNER_CIRCLE, Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100451")
                .name("Crusade: Amsterdam")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100452")
                .name("Crusade: Aragon")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100453")
                .name("Crusade: Atlanta")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100454")
                .name("Crusade: Barcelona")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100455")
                .name("Crusade: Berlin")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100456")
                .name("Crusade: Brussels")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100457")
                .name("Crusade: Chicago")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100458")
                .name("Crusade: Detroit")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100459")
                .name("Crusade: Dublin")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100460")
                .name("Crusade: Frankfurt")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100461")
                .name("Crusade: Geneva")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100462")
                .name("Crusade: Houston")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100463")
                .name("Crusade: Istanbul")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100464")
                .name("Crusade: London")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100465")
                .name("Crusade: Mexico City")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100466")
                .name("Crusade: Miami")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100467")
                .name("Crusade: New York")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100468")
                .name("Crusade: Paris")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100469")
                .name("Crusade: Philadelphia")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100470")
                .name("Crusade: Pittsburgh")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100471")
                .name("Crusade: Rome")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100472")
                .name("Crusade: Toronto")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100473")
                .name("Crusade: Washington, D.C.")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100481")
                .name("Cunctator Motion")
                .type("Political Action")
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100525")
                .name("Deploy the Hand")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100557")
                .name("Disputed Territory")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.anyInPlayLocationTargetArgument(Attributes.TARGET_CARD))
                                .term(StandardGameActions.anyActivePlayerTargetArgument(Attributes.TARGET_PLAYER))
                                .resolvePassed(StandardGameActions::resolveDisputedTerritory))
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                existsViewMatching(isLocationPermanent())))));

        add(cards, CardBuilder.create("100564")
                .name("Diversity")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100569")
                .name("Dogs of War")
                .type("Political Action")
                .clan("Brujah antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasClan("Brujah antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100570")
                .name("Domain Challenge")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .resolvePassed(StandardGameActions::resolveDomainChallenge))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100583")
                .name("Dramatic Upheaval")
                .type("Political Action")
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100605")
                .name("Eat the Rich")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102318")
                .name("Empires Fall")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.empiresFallPlayersArgument())
                                .resolvePassed(StandardGameActions::resolveEmpiresFall))
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100671")
                .name("Exclusion Principle")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100672")
                .name("Excommunication")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.PRIMOGEN, Title.PRINCE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100700")
                .name("Fanfare for Elysium")
                .type("Political Action")
                .disciplines("mel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasDiscipline("mel")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("mel")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100732")
                .name("Finding the Path")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100736")
                .name("Firebrand")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100737")
                .name("First Tradition: The Masquerade")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100790")
                .name("Free States Rant")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasAnySect(Sect.INDEPENDENT, Sect.ANARCH)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100806")
                .name("Gangrel Justicar")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100829")
                .name("Giovanni Acceptance")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100881")
                .name("Hand Intervention")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100922")
                .name("Hiding in the Open")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100923")
                .name("Hierophant")
                .type("Political Action")
                .clan("Ministry")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasClan("Ministry")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100928")
                .name("High Stakes")
                .type("Political Action")
                .clan("Ventrue")
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasClan("Ventrue")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100933")
                .name("Honor the Elders")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100960")
                .name("Imperator")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101003")
                .name("Investiture")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.CARDINAL, Title.REGENT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101004")
                .name("Invitation Accepted")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101022")
                .name("Jericho Founding")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasNotSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101031")
                .name("Justicar Retribution")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101052")
                .name("Kindred Restructure")
                .type("Political Action")
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101053")
                .name("Kindred Segregation")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101056")
                .name("Kine Resources Contested")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.playerPoolAllocationArgument(Attributes.ALLOCATIONS, 2, 4))
                                .resolvePassed(StandardGameActions::resolvePoolBurnAllocations))
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                hasAtLeastActivePlayers(2)))));

        add(cards, CardBuilder.create("101069")
                .name("Kuta")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102272")
                .name("Lasombra Justicar")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101087")
                .name("Legacy of Pander")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101099")
                .name("Lextalionis")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101109")
                .name("Lily Prelude")
                .type("Political Action")
                .disciplines("mel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasDiscipline("mel")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("mel")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101154")
                .name("Malkavian Justicar")
                .type("Political Action")
                .unique()
                .attributeEffect(Attributes.TITLE, Title.JUSTICAR)
                .gameAction(StandardGameActions.clanJusticarAction("Malkavian")));

        add(cards, CardBuilder.create("101167")
                .name("Mark of the Damned")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101184")
                .name("Masquerade Enforcement")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101208")
                .name("Might of the Camarilla")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.INNER_CIRCLE, Title.JUSTICAR)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101260")
                .name("My Kin Against the World")
                .type("Political Action")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101266")
                .name("National Guard Support")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101271")
                .name("Neonate Breach")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101299")
                .name("Nosferatu Justicar")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101339")
                .name("Overseer")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON), hasMinCapacity(5)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101353")
                .name("Parity Shift")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.playerWithMorePoolTargetArgument(Attributes.TARGET_PLAYER))
                                .term(StandardGameActions.parityShiftAllocationArgument(Attributes.ALLOCATIONS))
                                .resolvePassed(StandardGameActions::resolveParityShift))
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                existsOtherPlayerWithMorePool()))));

        add(cards, CardBuilder.create("101377")
                .name("Patsy")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasTitle(Title.BARON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101380")
                .name("Peace Treaty")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101390")
                .name("Permanent Vacation")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101391")
                .name("Perpetual Care")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101393")
                .name("Persona Non Grata")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101414")
                .name("Political Flux")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101417")
                .name("Political Stranglehold")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101447")
                .name("Praxis Seizure: Amsterdam")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101448")
                .name("Praxis Seizure: Athens")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101449")
                .name("Praxis Seizure: Atlanta")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101450")
                .name("Praxis Seizure: Barcelona")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101451")
                .name("Praxis Seizure: Berlin")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101452")
                .name("Praxis Seizure: Boston")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101453")
                .name("Praxis Seizure: Brussels")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101454")
                .name("Praxis Seizure: Cairo")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101455")
                .name("Praxis Seizure: Chicago")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101456")
                .name("Praxis Seizure: Cleveland")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101457")
                .name("Praxis Seizure: Dallas")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101458")
                .name("Praxis Seizure: Dublin")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101459")
                .name("Praxis Seizure: Frankfurt")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101460")
                .name("Praxis Seizure: Geneva")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101461")
                .name("Praxis Seizure: Glasgow")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101462")
                .name("Praxis Seizure: Houston")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101463")
                .name("Praxis Seizure: Istanbul")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101464")
                .name("Praxis Seizure: London")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101465")
                .name("Praxis Seizure: Miami")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101466")
                .name("Praxis Seizure: Monaco")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101467")
                .name("Praxis Seizure: Paris")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101468")
                .name("Praxis Seizure: Rome")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101469")
                .name("Praxis Seizure: Seattle")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101470")
                .name("Praxis Seizure: Stockholm")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101471")
                .name("Praxis Seizure: Venice")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101472")
                .name("Praxis Seizure: Washington, D.C.")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102307")
                .name("Praxis Seizure: York")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101473")
                .name("Praxis Solomon")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101499")
                .name("Protect Thine Own")
                .type("Political Action")
                .bloodCost(1)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.INNER_CIRCLE, Title.JUSTICAR)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101514")
                .name("Public Vilification")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101535")
                .name("Rabble Razing")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                        .assignable(allOf(isVampire(), hasClan("Lasombra")))
                        .usable(allOf(
                                inPhase(Phase.MINION),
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
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null)));

        add(cards, CardBuilder.create("101551")
                .name("Ravnos Acceptance")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101567")
                .name("Reckless Agitation")
                .type("Political Action")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(
                                isVampire(),
                                hasAnySect(Sect.INDEPENDENT, Sect.ANARCH),
                                hasMinCapacity(5)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101583")
                .name("Regaining the Upper Hand")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101590")
                .name("Reinforcements")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101591")
                .name("Reins of Power")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101629")
                .name("Reversal of Fortunes")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101630")
                .name("Revocation of Tyre")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101631")
                .name("Revolutionary Council")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder()
                                .term(StandardGameActions.revolutionaryCouncilAnarchsArgument())
                                .term(StandardGameActions.revolutionaryCouncilAllocationsArgument())
                                .resolvePassed(StandardGameActions::resolveRevolutionaryCouncil))
                        .assignable(allOf(isVampire(), hasTitle(Title.BARON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101663")
                .name("Rumors of Gehenna")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101666")
                .name("Sabbat Inquisitor")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101667")
                .name("Sabbat Priest")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101668")
                .name("Sabbat Threat")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101671")
                .name("Sacrifice")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT), hasMinCapacity(8)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101695")
                .name("Scourge")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101699")
                .name("Screw the Masquerade!")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101723")
                .name("Seraph")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101815")
                .name("Snipe Hunt")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101915")
                .name("Sweeper")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasTitle(Title.BARON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101952")
                .name("Templar")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100623")
                .name("The Eldest Command Undeath")
                .type("Political Action")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100731")
                .name("The Final Nights")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101192")
                .name("The Meddling of Semsith")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
    }

    private static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101379")
                .name("The Peace of Khetamon")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101709")
                .name("The Secret Must Be Kept")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101986")
                .name("Tithings")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT), hasMinCapacity(7)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101990")
                .name("Toreador Justicar")
                .type("Political Action")
                .unique()
                .attributeEffect(Attributes.TITLE, Title.JUSTICAR)
                .gameAction(StandardGameActions.clanJusticarAction("Toreador")));

        add(cards, CardBuilder.create("102004")
                .name("Tradition Upheld")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.INNER_CIRCLE, Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102010")
                .name("Transfer of Power")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102019")
                .name("Treaty of Tyre Enforced")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102021")
                .name("Tremere Justicar")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102022")
                .name("Tribunal Judgment")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102042")
                .name("Trumped-Up Charges")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102099")
                .name("Veles' Hunt")
                .type("Political Action")
                .clan("Gangrel")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasClan("Gangrel")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("102111")
                .name("Ventrue Justicar")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                        .assignable(allOf(isVampire(), hasSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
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
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(), canPayPool(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null)));

        add(cards, CardBuilder.create("102148")
                .name("Warrant")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102157")
                .name("Watchtower: Greatest Fall")
                .type("Political Action")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("102195")
                .name("Wrath of the Inner Circle")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasTitle(Title.INNER_CIRCLE)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102200")
                .name("Year of Fortune")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102383")
                .name("Information Exchange")
                .type("Political Action")
                .clan("Nosferatu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political()
                        .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
