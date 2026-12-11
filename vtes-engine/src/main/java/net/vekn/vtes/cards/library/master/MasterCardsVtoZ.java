package net.vekn.vtes.cards.library.master;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasUncontrolledVampireMatching;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.providerInPlay;
import static net.vekn.vtes.cards.CardRequirements.providerUnlockedControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.isControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.referendumChoosesControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations (36 cards, alphabetical).
 */
public final class MasterCardsVtoZ {

    private MasterCardsVtoZ() {
    }

    /**
     * Registers part 1 of MasterCardsVtoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102088")
                                        .name("Vampiric Disease")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102092")
                                        .name("Vast Wealth")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102092:equip")
                                                        .name("Vast Wealth: Equip from Library")
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EQUIP)
                                                                        .resolveAction(StandardGameActions::resolveVastWealthEquip))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(provider -> provider.set(Attributes.LOCKED,
                                                                                        true)))));

        add(cards, ventrueDirectorateAssembly("102108"));

        add(cards, CardBuilder.create("102109")
                                        .name("Ventrue Headquarters")
                                        .type("Master")
                                        .clan("Ventrue")
                                        .poolCost(1)
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Ventrue")))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102109:use")
                                                        .name("Ventrue Headquarters: Cast 3 Votes")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject instanceof PlayerView player
                                                                        && provider.controllerId().equals(player.id()))
                                                        .argument(OptionChoiceArgument
                                                                        .builder(Attributes.VOTE_SIDE,
                                                                                        ArgumentPromptSpec.OptionDomain.CUSTOM)
                                                                        .options(List.of(
                                                                                        new ArgumentPromptSpec.OptionItem(
                                                                                                        VoteSide.FOR.name(),
                                                                                                        "For"),
                                                                                        new ArgumentPromptSpec.OptionItem(
                                                                                                        VoteSide.AGAINST.name(),
                                                                                                        "Against")))
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                VoteSide side = VoteSide.valueOf(
                                                                                                actionView.mandatoryString(
                                                                                                                Attributes.VOTE_SIDE)
                                                                                                                .toUpperCase());
                                                                                game.view().currentReferendum().ifPresent(
                                                                                                ref -> ref.castDirectVotes(
                                                                                                                actionView.controller()
                                                                                                                                .id(),
                                                                                                                provider.id(),
                                                                                                                side, 3));
                                                                        }))));

        add(cards, ventrueInvestment("102110"));

        add(cards, CardBuilder.create("102113")
                                        .name("Vessel")
                                        .type("Master")
                                        .trifle()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.vesselMaster())
                                        .providedGameAction(StandardGameActions.vesselBloodToPool())
                                        .providedGameAction(StandardGameActions.vesselPoolToBlood()));

        add(cards, CardBuilder.create("102116")
                                        .name("Vicissitude")
                                        .type("Master")
                                        .disciplineMasterEffects("vic")
                                        .gameAction(StandardGameActions.disciplineMaster("vic")));

        add(cards, CardBuilder.create("102117")
                                        .name("Vicissitude Poisoning")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102119")
                                        .name("Vigil: The Thin Line")
                                        .type("Master")
                                        .clan("Defender")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionMatching(
                                                                        allOf(isReady(), isImbued(), hasClan(
                                                                                        "Defender"))))));

        add(cards, CardBuilder.create("102121")
                                        .name("Villein")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(StandardGameActions.villeinMaster()));

        add(cards, CardBuilder.create("102123")
                                        .name("Virolax Facility")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102126")
                                        .name("Visit from the Capuchin")
                                        .type("Master")
                                        .unique()
                                        .attributeEffect(LibraryActionModifiers.visitFromTheCapuchinHandSize())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.set(Attributes.COUNTERS, 4);
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102126:replace_draw")
                                                        .name("Visit from the Capuchin: Burn Counter Instead of Replacing")
                                                        .use()
                                                        .replacementDraw()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (!(subject instanceof PlayerView player)) {
                                                                        return false;
                                                                }
                                                                View cap = provider != null
                                                                                ? provider
                                                                                : game.views()
                                                                                                .filter(v -> v.isInPlay() && !v
                                                                                                                .isContested())
                                                                                                .filter(v -> player.id()
                                                                                                                .equals(
                                                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                                                .orElse(null)))
                                                                                                .filter(v -> "102126".equals(
                                                                                                                v.optionalString(
                                                                                                                                Attributes.CARD_ID)
                                                                                                                                .orElse(null)))
                                                                                                .findFirst()
                                                                                                .orElse(null);
                                                                boolean replacingSelf = cap != null
                                                                                && player.activeDrawContext()
                                                                                                .map(ctx -> cap.id().equals(
                                                                                                                ctx.sourceCardId()))
                                                                                                .orElse(false);
                                                                return cap != null
                                                                                && !replacingSelf
                                                                                && cap.isInPlay()
                                                                                && !cap.isContested()
                                                                                && player.id().equals(cap.controllerId())
                                                                                && cap.optionalInteger(Attributes.COUNTERS,
                                                                                                0) > 0;
                                                        })
                                                        .evaluate((game, actionView) -> {
                                                                View cap = actionView.provider().orElseGet(() -> game.views()
                                                                                .filter(v -> v.isInPlay() && !v.isContested())
                                                                                .filter(v -> actionView.controllerId().equals(
                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                .filter(v -> "102126".equals(
                                                                                                v.optionalString(
                                                                                                                Attributes.CARD_ID)
                                                                                                                .orElse(null)))
                                                                                .findFirst()
                                                                                .orElse(null));
                                                                if (cap != null) {
                                                                        int remaining = cap.optionalInteger(Attributes.COUNTERS,
                                                                                        0) - 1;
                                                                        if (remaining <= 0) {
                                                                                cap.set(Attributes.COUNTERS, 0);
                                                                                cap.burn(Region.ASH_HEAP);
                                                                        } else {
                                                                                cap.set(Attributes.COUNTERS, remaining);
                                                                        }
                                                                        game.reconcile();
                                                                }
                                                        })));

        add(cards, voxDomini("102132"));

        add(cards, CardBuilder.create("102133")
                                        .name("Vox Senis")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, vulnerability("102134"));

        add(cards, CardBuilder.create("102142")
                                        .name("Wall Street Night, Financial Newspaper")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102142:intercept")
                                                        .name("Wall Street Night: Lock for +1 Intercept")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.INTERCEPT, 1,
                                                                                        "+1 intercept from Wall Street Night"))
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                        isReady(),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentAction()
                                                                                                        .filter(a -> !a.isDirected())
                                                                                                        .isPresent()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(loc -> loc.set(Attributes.LOCKED, true))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102142:steal_investment")
                                                        .name("Wall Street Night: Move 1 Counter from Investment Card to Pool")
                                                        .action(ActionDefinition.builder("102142:steal_investment")
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.targetCard()
                                                                                        .filter(inv -> inv.isInPlay()
                                                                                                        && !inv.isContested()
                                                                                                        && inv.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0) >= 1)
                                                                                        .ifPresent(inv -> action.actingPlayer()
                                                                                                        .ifPresent(player -> {
                                                                                                                inv.set(Attributes.COUNTERS,
                                                                                                                                inv.optionalInteger(
                                                                                                                                                Attributes.COUNTERS,
                                                                                                                                                0)
                                                                                                                                                - 1);
                                                                                                                player.set(Attributes.POOL,
                                                                                                                                player.pool() + 1);
                                                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                                                "moved 1 counter from investment to pool");
                                                                                                        }))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.IN_PLAY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && !v.isContested())
                                                                                        .filter(v -> v.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0) >= 1)
                                                                                        .filter(v -> {
                                                                                                String cid = v.optionalString(
                                                                                                                Attributes.CARD_ID)
                                                                                                                .orElse("");
                                                                                                return "101502".equals(cid)
                                                                                                                || "101707".equals(
                                                                                                                                cid)
                                                                                                                || "101769".equals(
                                                                                                                                cid)
                                                                                                                || "101917".equals(
                                                                                                                                cid)
                                                                                                                || "102110".equals(
                                                                                                                                cid);
                                                                                        })
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> game != null && game.views()
                                                                                        .anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && v.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0) >= 1
                                                                                                        && java.util.Set.of(
                                                                                                                        "101502",
                                                                                                                        "101707",
                                                                                                                        "101769",
                                                                                                                        "101917",
                                                                                                                        "102110")
                                                                                                                        .contains(v.optionalString(
                                                                                                                                        Attributes.CARD_ID)
                                                                                                                                        .orElse("")))))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(loc -> loc.set(Attributes.LOCKED, true)))));

        add(cards, CardBuilder.create("102147")
                                        .name("Warning Sirens")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("102149")
                                        .name("Warsaw Station")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Nosferatu")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Nosferatu")))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102149:unlock_nosferatu")
                                                        .name("Warsaw Station: Unlock Acting Nosferatu After Successful Undirected Action")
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
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                if (action == null || action.isDirected()
                                                                                || action.optionalBoolean(
                                                                                                Attributes.WARSAW_STATION_UNLOCK,
                                                                                                false)) {
                                                                        return false;
                                                                }
                                                                return action.actingMinion()
                                                                                .filter(actor -> hasClan("Nosferatu").test(game,
                                                                                                actor))
                                                                                .isPresent();
                                                        })
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> game.view().currentAction()
                                                                                        .ifPresent(action -> {
                                                                                                card.set(Attributes.LOCKED,
                                                                                                                true);
                                                                                                action.set(Attributes.WARSAW_STATION_UNLOCK,
                                                                                                                true);
                                                                                                game.reconcile();
                                                                                        }))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102149:rescue_torpor")
                                                        .name("Warsaw Station: Burn to Move Nosferatu from Torpor to Ready")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.views().anyMatch(v -> v.optionalEnum(
                                                                                        Attributes.REGION, Region.class,
                                                                                        null) == Region.TORPOR
                                                                                        && isVampire().test(game, v)
                                                                                        && hasClan("Nosferatu").test(game, v)))
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        allOf(isVampire(), hasClan("Nosferatu"),
                                                                                        inRegion(Region.TORPOR)),
                                                                        Region.TORPOR))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> actionView
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(vamp -> {
                                                                                                card.burn(Region.ASH_HEAP);
                                                                                                vamp.moveTo(Region.READY);
                                                                                                game.reconcile();
                                                                                        })))));

        add(cards, CardBuilder.create("102150")
                                        .name("Warzone Hunting Ground")
                                        .type("Master")
                                        .clan("Brujah")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Brujah", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("102151")
                                        .name("Wash")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(StandardGameActions.wash()));

        add(cards, CardBuilder.create("102152")
                                        .name("Wasserschloss Anif, Austria")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Tremere")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0, controlsMinionMatching(allOf(isReady(), hasClan("Tremere")))))
                                        .providedGameAction(StandardGameActions.wasserschlossAddBlood())
                                        .providedGameAction(StandardGameActions.wasserschlossToUncontrolled())
                                        .providedGameAction(StandardGameActions.wasserschlossBurn()));

        add(cards, CardBuilder.create("102153")
                                        .name("Waste Management Operation")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Brujah antitribu")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1,
                                                        controlsMinionMatching(allOf(isReady(), hasClan("Brujah antitribu")))))
                                        .providedGameAction(StandardGameActions.wasteManagementReturn()));

        add(cards, watchtowerChosenAreCalled("102155"));

        add(cards, watchtowerFourRideForth("102156"));

        add(cards, CardBuilder.create("102158")
                                        .name("Watchtower: The Wolves Feed")
                                        .type("Master")
                                        .watchtower()
                                        .poolCost(1)
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                                        isSeraph()))))));

        add(cards, CardBuilder.create("102166")
                                        .name("Week of Nightmares")
                                        .type("Master")
                                        .clan("Ravnos")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        controlsReadyClan("Ravnos"),
                                                                        (game, subject) -> !game.view().optionalBoolean(
                                                                                        Attributes.WEEK_OF_NIGHTMARES_PLAYED,
                                                                                        false)))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> {
                                                                                game.view().set(Attributes.WEEK_OF_NIGHTMARES_PLAYED,
                                                                                                true);
                                                                                StandardGameActions.putPlayedMasterInPlay(game,
                                                                                                actionView, player);
                                                                                actionView.provider()
                                                                                                .ifPresent(card -> card.set(
                                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                                10));
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102166:hunt")
                                                        .name("Week of Nightmares: Steal 1 Blood from Another Ravnos")
                                                        .action(ActionDefinition.builder("102166:hunt")
                                                                        .hunt()
                                                                        .directed(true)
                                                                        .baseStealth(1)
                                                                        .resolveAction((game, action) -> {
                                                                                View actor = action.actingMinion().orElse(null);
                                                                                View target = action.targetMinion()
                                                                                                .orElse(null);
                                                                                if (actor != null && target != null
                                                                                                && canPayBlood(1).test(game,
                                                                                                                target)) {
                                                                                        StandardGameActions.payBlood(target, 1);
                                                                                        StandardGameActions.gainBloodCapped(
                                                                                                        actor, 1);
                                                                                }
                                                                        })
                                                                        .build())
                                                        .assignable(vampireOfClan("Ravnos"))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> subject != null
                                                                                        && game.views().anyMatch(v -> v
                                                                                                        .optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                        && !v.isContested()
                                                                                                        && !v.id().equals(
                                                                                                                        subject.id())
                                                                                                        && isVampire().test(
                                                                                                                        game, v)
                                                                                                        && hasClan("Ravnos")
                                                                                                                        .test(game, v)
                                                                                                        && canPayBlood(1).test(
                                                                                                                        game,
                                                                                                                        v))))
                                                        .usable(providerInPlay())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.subject()
                                                                                        .map(actor -> av.game().views()
                                                                                                        .filter(v -> v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                                        && !v.isContested()
                                                                                                                        && !v.id().equals(
                                                                                                                                        actor.id())
                                                                                                                        && isVampire().test(
                                                                                                                                        av.game(),
                                                                                                                                        v)
                                                                                                                        && hasClan("Ravnos")
                                                                                                                                        .test(av.game(), v)
                                                                                                                        && canPayBlood(1)
                                                                                                                                        .test(av.game(), v))
                                                                                                        .map(View::id)
                                                                                                        .toList())
                                                                                        .orElse(List.of()))
                                                                        .build()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102166:move_counter")
                                                        .name("Week of Nightmares: Move Nightmare Counter to a Ravnos")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || provider.optionalInteger(
                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                0) <= 0
                                                                                || subject == null
                                                                                || !subject.id().equals(
                                                                                                game.view().activePlayerId())
                                                                                || game.view().phase() != Phase.UNLOCK) {
                                                                        return false;
                                                                }
                                                                String marker = game.view().optionalInteger(Attributes.ROUND, 1)
                                                                                + ":" + subject.id();
                                                                if (marker.equals(game.view()
                                                                                .optionalString(Attributes.WEEK_OF_NIGHTMARES_MOVED_TURN)
                                                                                .orElse(null))) {
                                                                        return false;
                                                                }
                                                                return game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isContested()
                                                                                && isVampire().test(game, v)
                                                                                && hasClan("Ravnos").test(game, v));
                                                        })
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && isVampire().test(av
                                                                                                                        .game(),
                                                                                                                        v)
                                                                                                        && hasClan("Ravnos")
                                                                                                                        .test(av.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                String marker = game.view().optionalInteger(Attributes.ROUND, 1)
                                                                                + ":" + av.controllerId();
                                                                game.view().set(Attributes.WEEK_OF_NIGHTMARES_MOVED_TURN,
                                                                                marker);
                                                                int remaining = Math.max(
                                                                                0,
                                                                                provider.optionalInteger(
                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                0) - 1);
                                                                provider.set(Attributes.NIGHTMARE_COUNTERS, remaining);
                                                                View target = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_MINION));
                                                                target.set(Attributes.NIGHTMARE_COUNTERS,
                                                                                target.optionalInteger(
                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                0) + 1);
                                                                if (remaining <= 0) {
                                                                        game.views()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && isVampire().test(
                                                                                                                        game, v)
                                                                                                        && hasClan("Ravnos")
                                                                                                                        .test(game, v)
                                                                                                        && v.optionalInteger(
                                                                                                                        Attributes.NIGHTMARE_COUNTERS,
                                                                                                                        0) > 0)
                                                                                        .toList()
                                                                                        .forEach(ravnos -> {
                                                                                                int counters = ravnos
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.NIGHTMARE_COUNTERS,
                                                                                                                                0);
                                                                                                ravnos.set(Attributes.NIGHTMARE_COUNTERS,
                                                                                                                (String) null);
                                                                                                if (ravnos.optionalInteger(
                                                                                                                Attributes.BLOOD,
                                                                                                                0) >= counters) {
                                                                                                        StandardGameActions
                                                                                                                        .payBlood(ravnos,
                                                                                                                                        counters);
                                                                                                } else {
                                                                                                        game.queue().push(Events
                                                                                                                        .changeMinionRegion(
                                                                                                                                        ravnos.id(),
                                                                                                                                        Region.ASH_HEAP,
                                                                                                                                        net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
                                                                                                }
                                                                                        });
                                                                        PlayerView owner = game.view()
                                                                                        .player(provider.ownerId());
                                                                        provider.set(Attributes.INDEX, owner.ashHeap().size());
                                                                        provider.moveTo(Region.ASH_HEAP);
                                                                        owner.reconcile();
                                                                }
                                                        }))));

        add(cards, CardBuilder.create("102167")
                                        .name("Weeping Stone")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(3)
                                        .attributeEffect(Attributes.HAND_SIZE, 1)
                                        .gameAction(StandardGameActions.locationPlay(3, null))
                                        .providedGameAction(StandardGameActions.weepingStoneGainBlood())
                                        .providedGameAction(StandardGameActions.weepingStoneBurn()));

        add(cards, CardBuilder.create("102176")
                                        .name("Whispers of the Nictuku")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102180")
                                        .name("Wider View")
                                        .type("Master")
                                        .trifle()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))
                                                        .evaluate((game, actionView) -> {
                                                                PlayerView player = actionView.controller()
                                                                                .as(PlayerView.class);
                                                                StandardGameActions.putPlayedMasterInPlay(game, actionView,
                                                                                player);
                                                                actionView.subject().ifPresent(View::syncProvidedGameActions);
                                                        }))
                                        .providedGameAction(StandardGameActions.widerViewCycleCrypt())
                                        .providedGameAction(StandardGameActions.widerViewBurnForPool()));

        add(cards, CardBuilder.create("102189")
                                        .name("WMRH Talk Radio")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(StandardGameActions.wmrhIntercept()));

        add(cards, CardBuilder.create("102198")
                                        .name("XTC-Laced Blood")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("102199")
                                        .name("Yawp Court")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                        hasSect(Sect.SABBAT))))));

        add(cards, CardBuilder.create("102201")
                                        .name("Yoruba Shrine")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Banu Haqim")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Banu Haqim")))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102201:fail_action")
                                                        .name("Yoruba Shrine: Lock to Fail Directed Action")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveAction(),
                                                                        inActionState(
                                                                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        ActionState.SELECT_BLOCKERS),
                                                                        hasImpulse(),
                                                                        (game, subject) -> subject != null
                                                                                        && game.view().currentAction()
                                                                                                        .filter(ActionView::isDirected)
                                                                                                        .filter(a -> a.blockAttempt() == 0
                                                                                                                        && a.attachedEffects()
                                                                                                                                        .stream()
                                                                                                                                        .allMatch(e -> e.definition()
                                                                                                                                                        .isAsActionIsAnnounced()))
                                                                                                        .flatMap(ActionView::targetMinion)
                                                                                                        .filter(target -> isControlledReadyBanuHaqim(
                                                                                                                        game,
                                                                                                                        target,
                                                                                                                        subject.id()))
                                                                                                        .isPresent()))
                                                        .usable(providerUnlockedControlledBySubject())
                                                        .evaluate((game, av) -> av.provider().ifPresent(shrine -> {
                                                                shrine.set(Attributes.LOCKED, true);
                                                                game.view().currentAction().ifPresent(action -> {
                                                                        action.actingMinion()
                                                                                        .ifPresent(actor -> actor.set(
                                                                                                        Attributes.LOCKED,
                                                                                                        false));
                                                                        action.failFromEffect();
                                                                });
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102201:fail_referendum")
                                                        .name("Yoruba Shrine: Lock to Fail Referendum")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING),
                                                                        hasImpulse(),
                                                                        (game, subject) -> subject != null
                                                                                        && game.view().currentReferendum()
                                                                                                        .filter(ref -> ref
                                                                                                                        .castVotesFor() == 0
                                                                                                                        && ref.castVotesAgainst() == 0
                                                                                                                        && ref.ballotsFor() == 0
                                                                                                                        && ref.ballotsAgainst() == 0
                                                                                                                        && !ref.optionalBoolean(
                                                                                                                                        Attributes.AUTO_PASSED,
                                                                                                                                        false))
                                                                                                        .filter(ref -> referendumChoosesControlledReadyBanuHaqim(
                                                                                                                        game,
                                                                                                                        ref,
                                                                                                                        subject.id()))
                                                                                                        .isPresent()))
                                                        .usable(providerUnlockedControlledBySubject())
                                                        .evaluate((game, av) -> av.provider().ifPresent(shrine -> {
                                                                shrine.set(Attributes.LOCKED, true);
                                                                game.view().currentReferendum().ifPresent(ref -> {
                                                                        ref.callingMinion()
                                                                                        .ifPresent(m -> m.set(Attributes.LOCKED,
                                                                                                        false));
                                                                        ref.action()
                                                                                        .flatMap(ActionView::actingMinion)
                                                                                        .ifPresent(m -> m.set(Attributes.LOCKED,
                                                                                                        false));
                                                                        ref.failFromEffect();
                                                                });
                                                        }))));

        add(cards, CardBuilder.create("102207")
                                        .name("Zillah's Valley")
                                        .type("Master")
                                        .poolCost(5)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(5),
                                                                        hasUncontrolledVampireMatching(hasMinCapacity(8))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.UNCONTROLLED)
                                                                        .candidates(actionView -> actionView.game().views()
                                                                                        .filter(v -> actionView.controllerId()
                                                                                                        .equals(v.optionalId(
                                                                                                                        Attributes.CONTROLLER)
                                                                                                                        .orElse(null)))
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.UNCONTROLLED)
                                                                                        .filter(v -> isVampire().test(
                                                                                                        actionView.game(), v))
                                                                                        .filter(v -> hasMinCapacity(8).test(
                                                                                                        actionView.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                View target = game.getView(
                                                                                actionView.mandatoryId(Attributes.TARGET_CARD));
                                                                if (target.optionalEnum(Attributes.REGION, Region.class,
                                                                                null) == Region.UNCONTROLLED) {
                                                                        StandardGameActions.gainBlood(target, 4);
                                                                }
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, CardBuilder.create("102211")
                                        .name("Zoning Board")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));
    }

    /**
     * Registers part 2 of MasterCardsVtoZ (1 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102212")
                                        .name("Zoo Hunting Ground")
                                        .type("Master")
                                        .clan("Gangrel")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Gangrel", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));
    }

private static GameActionDefinitionBuilder playWatchtower(int poolCost) {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(canPayPool(poolCost),
                        controlsMinionMatching(allOf(isReady(), isVampire(), isSeraph()))))
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    UUID playedId = av.provider().map(View::id).orElse(null);
                    game.views()
                            .filter(v -> v.isInPlay() && !v.id().equals(playedId)
                                    && v.optionalCard().map(Card::isWatchtower).orElse(false))
                            .toList()
                            .forEach(old -> StandardGameActions.burnPermanentToAshHeap(game, old));
                    StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                });
    }

/**
     * Builds {@code Ventrue Directorate Assembly} ({@code 102108}): Ventrue master, 2 pool; each
     * ready Ventrue gets +1 vote during political actions; any minion can burn this card as a
     * directed action (Brujah get +1 stealth on that action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ventrueDirectorateAssembly(String id) {
        return CardBuilder.create(id)
                .name("Ventrue Directorate Assembly")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_VENTRUE)
                .poolCost(2)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        return isReady().test(game, host) && vampireOfClan(MasterCardHelpers.CLAN_VENTRUE).test(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from Ventrue Directorate Assembly");
                    }
                })
                .gameAction(MasterCardHelpers.putInPlayMasterAction(2, controlsReadyClan(MasterCardHelpers.CLAN_VENTRUE)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Ventrue Directorate Assembly",
                        isMinion(),
                        0,
                        (game, action) -> action.actingMinion()
                                .filter(m -> hasClan(MasterCardHelpers.CLAN_BRUJAH).test(game, m))
                                .isPresent() ? 1 : 0));
    }

/**
     * Builds {@code Ventrue Investment} ({@code 102110}): requires Ventrue antitribu; enters with
     * 1 blood per Ventrue antitribu you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ventrueInvestment(String id) {
        return MasterCardHelpers.investmentMaster(id, "Ventrue Investment", 0, "Ventrue antitribu", (game, av) -> {
            UUID ctrlId = av.controllerId();
            return (int) game.views()
                    .filter(v -> v.isInPlay() && !v.isContested())
                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> isVampire().test(game, v) && hasClan("Ventrue antitribu").test(game, v))
                    .count();
        });
    }

/**
     * Builds {@code Vox Domini} ({@code 102132}): 1 pool, out-of-turn; fail an active
     * referendum (once per game per Methuselah).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder voxDomini(String id) {
        return MasterCardHelpers.masterCard(id, "Vox Domini", null, 1, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .usable(allOf(canPayPool(1), hasActiveReferendum(),
                                (game, s) -> game.view().currentReferendum()
                                        .map(r -> r.state() == ReferendumState.POLLING
                                                || r.state() == ReferendumState.PRE_POLLING)
                                        .orElse(false)))
                        .evaluate((game, av) -> game.view().currentReferendum()
                                .ifPresent(ReferendumView::failFromEffect)));
    }

/**
     * Builds {@code Vulnerability} ({@code 102134}): cost 1 pool; burn a vampire in torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vulnerability(String id) {
        return CardBuilder.create(id)
                .name("Vulnerability")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(1), (game, s) -> game.views()
                                .anyMatch(v -> isVampire().test(game, v) && isInTorpor().test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isVampire().test(av.game(), v)
                                                && isInTorpor().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .ifPresent(vid -> game.queue().push(
                                            Events.changeMinionRegion(vid, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Watchtower: Chosen are Called} ({@code 102155}): watchtower, cost 1 pool,
     * burn option, requires ready Seraph; use a master phase action to draw 3 cards (then discard
     * down to hand size); burns if another watchtower enters play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder watchtowerChosenAreCalled(String id) {
        return CardBuilder.create(id)
                .name("Watchtower: Chosen are Called")
                .type(MasterCardHelpers.MASTER_TYPE)
                .watchtower()
                .poolCost(1)
                .burnOption()
                .gameAction(playWatchtower(1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":draw3")
                        .name("Watchtower: Chosen are Called — Draw 3 Cards")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !player.library().isEmpty())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int draws = Math.min(3, ctrl.library().size());
                            if (draws > 0) {
                                net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), draws);
                            }
                        }));
    }

/**
     * Builds {@code Watchtower: Four Ride Forth} ({@code 102156}): watchtower, cost 1 pool, burn
     * option, requires ready Seraph; during your discard phase, lock to unlock any ready Black Hand
     * vampire; burns if another watchtower enters play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder watchtowerFourRideForth(String id) {
        return CardBuilder.create(id)
                .name("Watchtower: Four Ride Forth")
                .type(MasterCardHelpers.MASTER_TYPE)
                .watchtower()
                .poolCost(1)
                .burnOption()
                .gameAction(playWatchtower(1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_bh")
                        .name("Watchtower: Four Ride Forth — Unlock Black Hand Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.DISCARD), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> isReady().test(game, v)
                                        && isVampire().test(game, v)
                                        && isBlackHand().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v)
                                                && isBlackHand().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(bh -> {
                                    card.set(Attributes.LOCKED, true);
                                    bh.set(Attributes.LOCKED, false);
                                }))));
    }
}
