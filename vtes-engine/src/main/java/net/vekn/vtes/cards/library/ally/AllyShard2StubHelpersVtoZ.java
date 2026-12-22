package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActiveCombat;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Ally Shard 2 registrations for cards {@code 102087} ({@code Vagabond Mystic}) through
 * {@code 102202} ({@code Young Bloods}), covering all 13 cards in the V–Z range.
 */
public final class AllyShard2StubHelpersVtoZ {

    private static final String CLAN_BAALI = "Baali";
    private static final String CLAN_GANGREL = "Gangrel";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_TZIMISCE = "Tzimisce";

    private static final String SUBTYPE_DEMON = "Demon";
    private static final String SUBTYPE_GHOUL = "Ghoul";
    private static final String SUBTYPE_MAGE = "Mage";
    private static final String SUBTYPE_MORTAL = "Mortal";
    private static final String SUBTYPE_OPERATION_ANTIGEN = "Operation Antigen";
    private static final String SUBTYPE_WEREWOLF = "Werewolf";

    private static final String RETAINER_TYPE = "Retainer";
    private static final String WAR_GHOUL_SACRIFICE_FLAG = "warGhoulSacrificeTriggered";
    private static final String VALERIE_PREVENT_ACTION_ID = "102245:prevent_non_agg";
    private static final String VALERIE_POST_COMBAT_UNLOCK_ID = "102245:post_combat_unlock";
    private static final String OPTION_UNLOCK = "UNLOCK";
    private static final String OPTION_DECLINE = "DECLINE";

    private AllyShard2StubHelpersVtoZ() {
    }

    /**
     * Registers all 13 Ally cards from {@code Vagabond Mystic} ({@code 102087}) through
     * {@code Young Bloods} ({@code 102202}) into {@code cards}.
     *
     * @param cards destination map keyed by KRCG card ID, must not be null
     */
    public static void registerVtoZ(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards is null");
        add(cards, vagabondMystic("102087"));
        add(cards, valerieDiaz("102245"));
        add(cards, veneficti("102103"));
        add(cards, vivienneGeroux("102128"));
        add(cards, vozhdOfGravesend("102363"));
        add(cards, vozhdOfJuizDeFora("102364"));
        add(cards, vozhdOfSofia("102267"));
        add(cards, vozhdOfSzczecin("102365"));
        add(cards, walksWithMight("102141"));
        add(cards, warGhoul("102144"));
        add(cards, wendellDelburton("102173"));
        add(cards, werewolfPack("102174"));
        add(cards, youngBloods("102202"));
    }

    /**
     * Builds {@code Vagabond Mystic} ({@code 102087}): Unique mortal, 0 cost, 2L/0S/0B;
     * lock to add 1 life to an ally you control who has fewer life than its starting life
     * (forbidden during {@link CombatStep#DAMAGE_RESOLUTION} per {@code [LSJ 20001111]}, usable
     * on recruit turn per {@code [ANK 20180517]}); cannot block vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vagabondMystic(String id) {
        return AllyCardHelpers.allyBase(id, "Vagabond Mystic", SUBTYPE_MORTAL, 2, 0, 0,
                        true, null, 0, 0, isMinion(), isReadyAndUnlocked())
                .cannotBlockVampires()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":heal_ally")
                        .name("Vagabond Mystic: Lock to Add 1 Life to Ally")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> isNotInDamageResolution(game)))
                        .usable((game, provider, subject) -> isReadyUnlockedOwnedBy(game, provider, subject)
                                && game.views().anyMatch(v -> isHealableControlledAlly(game, subject.id(), v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an ally you control with fewer life than its starting life to gain 1 life")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID ctrlId = av.subject().map(View::id).orElse(null);
                                    if (ctrlId == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isHealableControlledAlly(av.game(), ctrlId, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View mystic = av.provider().orElse(null);
                            View ctrl = av.subject().orElse(null);
                            if (!isNotInDamageResolution(game)
                                    || !isReadyUnlockedOwnedBy(game, mystic, ctrl)) {
                                return;
                            }
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            View target = game.getView(targetId);
                            if (!isHealableControlledAlly(game, ctrl.id(), target)) {
                                return;
                            }
                            mystic.set(Attributes.LOCKED, true);
                            int startingLife = StandardCardFollowUpActions.startingLife(target);
                            int currentLife = target.optionalInteger(Attributes.LIFE, 0);
                            target.set(Attributes.LIFE, Math.min(startingLife, currentLife + 1));
                            game.reconcile();
                        }));
    }

    private static boolean isNotInDamageResolution(Game game) {
        return game != null && game.view().currentCombat()
                .map(c -> c.step() != CombatStep.DAMAGE_RESOLUTION)
                .orElse(true);
    }

    private static boolean isHealableControlledAlly(Game game, UUID controllerId, View candidate) {
        if (game == null || controllerId == null || candidate == null) {
            return false;
        }
        return candidate.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !candidate.isAnyContested()
                && controllerId.equals(candidate.controllerId())
                && isAlly().test(game, candidate)
                && candidate.optionalInteger(Attributes.LIFE, 0) < StandardCardFollowUpActions.startingLife(candidate);
    }

    /**
     * Builds {@code Valerie Diaz, Antigen Commander} ({@code 102245}): Unique mortal, Operation
     * Antigen, 3 pool, 3L/1S/1B; if in combat with a vampire, burn 1 pool once each round to make
     * her immune to all non-aggravated damage from a strike or damaging effect; once each turn
     * after combat involving Valerie ends, she can unlock if the opposing vampire is not ready
     * (prompt opened by {@code CombatStateSupport.finishCombatPostEffects}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder valerieDiaz(String id) {
        return AllyCardHelpers.allyBase(id, "Valerie Diaz, Antigen Commander", SUBTYPE_MORTAL, 3, 1, 1,
                        true, null, 0, 3, isMinion(), readyWithPool(3))
                .subtype(SUBTYPE_OPERATION_ANTIGEN)
                .providedGameAction(GameActionDefinitionBuilder.create(VALERIE_PREVENT_ACTION_ID)
                        .name("Valerie Diaz, Antigen Commander: Burn 1 Pool for Non-Aggravated Immunity")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                hasActiveCombat(),
                                hasCombatImpulse()))
                        .usable(AllyShard2StubHelpersVtoZ::isValeriePreventUsable)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a non-aggravated damage packet to make Valerie Diaz immune to")
                                .options(av -> {
                                    View valerie = av.provider().orElse(null);
                                    CombatView combat = av.game().view().currentCombat().orElse(null);
                                    if (valerie == null || combat == null) {
                                        return List.of();
                                    }
                                    return valerieEligiblePackets(combat, valerie.id()).stream()
                                            .map(pkt -> new ArgumentPromptSpec.OptionItem(
                                                    String.valueOf(pkt.packetId()),
                                                    "Normal damage (" + pkt.remaining()
                                                            + " remaining, packet #" + pkt.packetId() + ")"))
                                            .toList();
                                })
                                .build())
                        .evaluate(AllyShard2StubHelpersVtoZ::resolveValeriePreventNonAgg))
                .providedGameAction(GameActionDefinitionBuilder.create(VALERIE_POST_COMBAT_UNLOCK_ID)
                        .name("Valerie Diaz, Antigen Commander: Post-Combat Unlock")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to unlock Valerie Diaz, Antigen Commander")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(
                                                OPTION_UNLOCK, "Unlock Valerie Diaz, Antigen Commander"),
                                        new ArgumentPromptSpec.OptionItem(
                                                OPTION_DECLINE, "Leave locked")))
                                .build())
                        .evaluate((game, av) -> {
                            String choice = av.optionalString(Attributes.OPTION).orElse("").trim();
                            if (!OPTION_UNLOCK.equalsIgnoreCase(choice)) {
                                return;
                            }
                            av.provider().or(av::subject).ifPresent(valerie -> {
                                if (isActiveReadyUncontestedAlly(game, valerie)
                                        && valerie.optionalBoolean(Attributes.LOCKED, false)
                                        && !valerie.isUsedThisTurn(VALERIE_POST_COMBAT_UNLOCK_ID)) {
                                    valerie.markUsedThisTurn(VALERIE_POST_COMBAT_UNLOCK_ID);
                                    valerie.set(Attributes.LOCKED, false);
                                    game.reconcile();
                                }
                            });
                        }));
    }

    private static boolean isValeriePreventUsable(Game game, View provider, View subject) {
        if (!isActiveReadyUncontestedAlly(game, provider)
                || !(subject instanceof PlayerView player)
                || player.isOusted()
                || player.pool() < 1
                || !player.id().equals(provider.controllerId())
                || provider.isUsedInCombatRound(VALERIE_PREVENT_ACTION_ID)) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null
                || combat.step() != CombatStep.DAMAGE_RESOLUTION
                || !combat.isCombatant(provider.id())) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(provider.id());
        if (oppId == null || !game.hasView(oppId) || !isVampire().test(game, game.getView(oppId))) {
            return false;
        }
        return !valerieEligiblePackets(combat, provider.id()).isEmpty();
    }

    private static List<DamagePacket> valerieEligiblePackets(CombatView combat, UUID valerieId) {
        if (combat == null || valerieId == null) {
            return List.of();
        }
        return combat.pendingDamagePackets().stream()
                .filter(p -> p.remaining() > 0
                        && valerieId.equals(p.targetMinionId())
                        && p.damageType() == DamageType.NORMAL
                        && !p.ignoresNonAggravatedImmunity())
                .toList();
    }

    private static void resolveValeriePreventNonAgg(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View valerie = av.provider().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (!isValeriePreventUsable(game, valerie, ctrl) || combat == null) {
            return;
        }
        int chosenPacketId;
        try {
            chosenPacketId = Integer.parseInt(av.mandatoryString(Attributes.OPTION).trim());
        } catch (NumberFormatException ignored) {
            return;
        }
        valerieEligiblePackets(combat, valerie.id()).stream()
                .filter(p -> p.packetId() == chosenPacketId)
                .findFirst()
                .ifPresent(pkt -> {
                    StandardGameActions.payPool(game, ctrl, 1);
                    valerie.markUsedInCombatRound(VALERIE_PREVENT_ACTION_ID);
                    if (!pkt.unpreventable()) {
                        combat.applyExternalPrevention(pkt.packetId(), pkt.remaining());
                    } else {
                        combat.updateDamagePacket(pkt.withAdditionalPrevention(pkt.remaining()));
                        combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                    game.reconcile();
                });
    }

    /**
     * Builds {@code Veneficti} ({@code 102103}): Baali, unique mage, 1 pool, burn option, 2L/1S/2B;
     * requires an infernal vampire; +1 stealth; D action to steal a demon ally controlled by another
     * Methuselah or burn a demon retainer in play; cannot be targeted by directed actions performed
     * by allies or vampires with capacity 6 or less (enforced in {@code CardRequirements}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder veneficti(String id) {
        String actionId = id + ":steal_or_burn_demon";
        return AllyCardHelpers.allyBase(id, "Veneficti", SUBTYPE_MAGE, 2, 1, 2,
                        true, CLAN_BAALI, 0, 1,
                        allOf(vampireOfClan(Clan.BAALI), isInfernal()), readyWithPool(1))
                .stealth(1)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create(actionId)
                        .name("Veneficti: Steal Demon Ally or Burn Demon Retainer (D)")
                        .action(ActionDefinition.builder(actionId)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View veneficti = action.actingMinion();
                                    if (!isActiveReadyUncontestedAlly(game, veneficti)) {
                                        return;
                                    }
                                    UUID actingCtrlId = action.actingPlayerId();
                                    action.targetCard()
                                            .filter(t -> isVenefictiTarget(game, actingCtrlId, t))
                                            .ifPresent(target -> {
                                                if (isAlly().test(game, target)) {
                                                    PlayerView actingPlayer = game.view().player(actingCtrlId);
                                                    if (actingPlayer != null && !actingPlayer.isOusted()) {
                                                        StandardGameActions.transferPermanentControl(
                                                                game, target, actingPlayer);
                                                        game.reconcile();
                                                    }
                                                } else {
                                                    StandardGameActions.burnPermanentToAshHeap(game, target);
                                                    game.reconcile();
                                                }
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a demon ally controlled by another Methuselah to steal or a demon retainer in play to burn")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> isVenefictiTarget(av.game(), s.controllerId(), v))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, s) -> s != null && game.views()
                                        .anyMatch(v -> isVenefictiTarget(game, s.controllerId(), v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

    private static boolean isVenefictiTarget(Game game, UUID actingCtrlId, View candidate) {
        if (game == null || candidate == null || candidate.isAnyContested()) {
            return false;
        }
        Card card = candidate.optionalCard().orElse(null);
        if (card == null || !card.hasSubtype(SUBTYPE_DEMON)) {
            return false;
        }
        if (isAlly().test(game, candidate)) {
            return candidate.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && actingCtrlId != null
                    && !actingCtrlId.equals(candidate.controllerId());
        }
        return candidate.isInPlay() && RETAINER_TYPE.equalsIgnoreCase(card.get(Card.TYPE));
    }

    /**
     * Builds {@code Vivienne Géroux} ({@code 102128}): Unique ghoul, requires an Anarch, 1 pool,
     * 2L/2S/1B; plays cards requiring basic Celerity {@code [cel]} and/or Fortitude {@code [for]}
     * as an Anarch vampire (not herself Anarch per {@code [ANK 20230417]}); controller's vampires
     * get -1 stealth during political actions; controlled vampire D action to give control to
     * another Methuselah; another Methuselah's vampire D action to steal Vivienne.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vivienneGeroux(String id) {
        String giveActionId = id + ":give_control";
        String stealActionId = id + ":steal";
        return AllyCardHelpers.allyBase(id, "Vivienne G\u00e9roux", SUBTYPE_GHOUL, 2, 2, 1,
                        true, null, 0, 1, vampireOfSect(Sect.ANARCH), readyWithPool(1))
                .sect(Sect.ANARCH)
                .playDisciplineCardsAsVampire("cel,for", 0, Sect.ANARCH)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (game == null || action == null || actingMinion == null
                                || !isActiveReadyUncontestedAlly(game, source)) {
                            return 0;
                        }
                        boolean isPolitical = action.actionKind() == ActionKind.POLITICAL
                                || action.definition().referendumDefinitionId().isPresent();
                        if (!isPolitical || !isVampire().test(game, actingMinion)) {
                            return 0;
                        }
                        UUID ctrlId = source.controllerId();
                        return ctrlId != null && ctrlId.equals(actingMinion.controllerId()) ? -1 : 0;
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create(giveActionId)
                        .name("Vivienne G\u00e9roux: Give Control to Another Methuselah (D)")
                        .action(ActionDefinition.builder(giveActionId)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View vivienne = action.sourceCard().orElse(null);
                                    if (!isActiveReadyUncontestedAlly(game, vivienne)
                                            || !action.actingPlayerId().equals(vivienne.controllerId())) {
                                        return;
                                    }
                                    PlayerView targetPlayer = action.targetPlayerId()
                                            .map(game.view()::player)
                                            .orElse(null);
                                    if (targetPlayer == null
                                            || targetPlayer.isOusted()
                                            || targetPlayer.id().equals(action.actingPlayerId())) {
                                        return;
                                    }
                                    StandardGameActions.transferPermanentControl(game, vivienne, targetPlayer);
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose another Methuselah to take control of Vivienne G\u00e9roux")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> {
                                    UUID ctrlId = av.subject().map(View::controllerId).orElse(null);
                                    if (ctrlId == null) {
                                        return List.of();
                                    }
                                    return av.game().view().players().stream()
                                            .filter(p -> !p.isOusted() && !ctrlId.equals(p.id()))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, s) -> s != null && game.view().players().stream()
                                        .anyMatch(p -> !p.isOusted() && !p.id().equals(s.controllerId()))))
                        .usable(AllyCardHelpers.providerSameControllerAsSubject())
                        .usable((game, provider, subject) -> isActiveReadyUncontestedAlly(game, provider)))
                .providedGameAction(GameActionDefinitionBuilder.create(stealActionId)
                        .name("Vivienne G\u00e9roux: Steal Vivienne G\u00e9roux (D)")
                        .action(ActionDefinition.builder(stealActionId)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View vivienne = action.sourceCard().orElse(null);
                                    if (!isActiveReadyUncontestedAlly(game, vivienne)
                                            || action.actingPlayerId().equals(vivienne.controllerId())) {
                                        return;
                                    }
                                    PlayerView stealer = game.view().player(action.actingPlayerId());
                                    if (stealer == null || stealer.isOusted()) {
                                        return;
                                    }
                                    StandardGameActions.transferPermanentControl(game, vivienne, stealer);
                                    game.reconcile();
                                }))
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveReadyUncontestedAlly(game, provider)
                                && subject != null
                                && provider.controllerId() != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    /**
     * Builds {@code The Vozhd of Gravesend} ({@code 102363}): Tzimisce, unique ghoul, 4 pool,
     * 5L/4S/0B; burn a controlled ally or retainer after entering play ({@code [ANK 20170309-2]});
     * D action to enter combat with a vampire; prevent 1 damage each round of combat; burn 1 life
     * during combat to cancel a strike card played from hand by the opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vozhdOfGravesend(String id) {
        return CardBuilder.create(id)
                .name("The Vozhd of Gravesend")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .life(5)
                .strength(4)
                .bleed(0)
                .unique()
                .clan(CLAN_TZIMISCE)
                .poolCost(4)
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent_1")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .preventionSpec(DamagePreventionSpec.builder(id + ":prevent_1_spec")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(
                                        DamageSourceKind.MINION,
                                        DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                .build()))
                .gameAction(warGhoulRecruitAction(4))
                .trigger(warGhoulEnterPlaySacrificeTrigger(id, "The Vozhd of Gravesend"))
                .trigger(warGhoulLeavePlayResetTrigger(id, "The Vozhd of Gravesend"))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(true, null, 0, 0, true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_strike")
                        .name("The Vozhd of Gravesend: Burn 1 Life to Cancel Strike Card")
                        .use()
                        .cancelWindow()
                        .allowOutOfTurn()
                        .assignable(isMinion())
                        .usable(allOf(
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                isReady(),
                                AllyShard2StubHelpersVtoZ::isVozhdGravesendCancelStrikeUsable))
                        .usable((game, provider, subject) -> isActiveReadyUncontestedAlly(game, provider)
                                && subject != null
                                && provider.id().equals(subject.id()))
                        .evaluate((game, av) -> av.subject().ifPresent(vozhd -> {
                            if (!isActiveReadyUncontestedAlly(game, vozhd)
                                    || vozhd.optionalInteger(Attributes.LIFE, 0) < 1) {
                                return;
                            }
                            int remaining = vozhd.optionalInteger(Attributes.LIFE, 0) - 1;
                            vozhd.set(Attributes.LIFE, Math.max(0, remaining));
                            av.cancelParent();
                            if (remaining <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, vozhd);
                                game.view().currentCombat()
                                        .filter(c -> c.isCombatant(vozhd.id()))
                                        .ifPresent(CombatView::enterEndOfCombat);
                            }
                            game.reconcile();
                        })));
    }

    private static boolean isVozhdGravesendCancelStrikeUsable(Game game, View subject) {
        if (!isActiveReadyUncontestedAlly(game, subject)
                || subject.optionalInteger(Attributes.LIFE, 0) < 1) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return false;
        }
        GameActionView currentGa = game.view().currentGameAction().orElse(null);
        if (currentGa == null
                || currentGa.definition().type() != GameActionType.COMBAT
                || currentGa.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(subject.id());
        if (oppId == null || !oppId.equals(currentGa.subjectId().orElse(null))) {
            return false;
        }
        return currentGa.definition()
                .combatEffectDefinition()
                .flatMap(CombatEffectDefinition::strikeDefinition)
                .isPresent();
    }

    /**
     * Builds {@code The Vozhd of Juiz de Fora} ({@code 102364}): Tzimisce, unique ghoul, 3 pool,
     * 5L/4S/0B; burn a controlled ally or retainer after entering play ({@code [ANK 20170309-2]});
     * D action to enter combat with a vampire; play cards requiring basic Animalism {@code [ani]}
     * as a vampire with capacity 5; during controller's unlock phase, steal any amount of blood
     * (becoming life) from a Tzimisce you control, not to exceed starting life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vozhdOfJuizDeFora(String id) {
        String stealBloodId = id + ":steal_blood";
        return CardBuilder.create(id)
                .name("The Vozhd of Juiz de Fora")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .life(5)
                .strength(4)
                .bleed(0)
                .unique()
                .clan(CLAN_TZIMISCE)
                .poolCost(3)
                .playDisciplineCardsAsVampire("ani", 5)
                .gameAction(warGhoulRecruitAction(3))
                .trigger(warGhoulEnterPlaySacrificeTrigger(id, "The Vozhd of Juiz de Fora"))
                .trigger(warGhoulLeavePlayResetTrigger(id, "The Vozhd of Juiz de Fora"))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(true, null, 0, 0, true))
                .providedGameAction(GameActionDefinitionBuilder.create(stealBloodId)
                        .name("The Vozhd of Juiz de Fora: Steal Blood as Life")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isVozhdJuizStealUsable(game, provider, subject, stealBloodId))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Tzimisce you control to steal blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    UUID ctrlId = av.subject().map(View::id).orElse(null);
                                    if (ctrlId == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isControlledTzimisceWithBlood(av.game(), ctrlId, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood to steal as life for The Vozhd of Juiz de Fora")
                                .min(1)
                                .max(av -> {
                                    View vozhd = av.provider().orElse(null);
                                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (vozhd == null || targetId == null || !av.game().hasView(targetId)) {
                                        return 0;
                                    }
                                    View target = av.game().getView(targetId);
                                    int missingLife = Math.max(0,
                                            StandardCardFollowUpActions.startingLife(vozhd)
                                                    - vozhd.optionalInteger(Attributes.LIFE, 0));
                                    return Math.min(target.optionalInteger(Attributes.BLOOD, 0), missingLife);
                                })
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> {
                            View vozhd = av.provider().orElse(null);
                            View ctrl = av.subject().orElse(null);
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            int amount = av.optionalInteger(Attributes.AMOUNT, 0);
                            if (!isVozhdJuizStealUsable(game, vozhd, ctrl, stealBloodId)
                                    || targetId == null
                                    || !game.hasView(targetId)
                                    || amount <= 0) {
                                return;
                            }
                            View tzimisce = game.getView(targetId);
                            if (!isControlledTzimisceWithBlood(game, ctrl.id(), tzimisce)) {
                                return;
                            }
                            int missing = Math.max(0, StandardCardFollowUpActions.startingLife(vozhd)
                                    - vozhd.optionalInteger(Attributes.LIFE, 0));
                            int actual = Math.min(amount, Math.min(
                                    tzimisce.optionalInteger(Attributes.BLOOD, 0), missing));
                            if (actual > 0) {
                                StandardGameActions.payBlood(tzimisce, actual);
                                vozhd.set(Attributes.LIFE, vozhd.optionalInteger(Attributes.LIFE, 0) + actual);
                                vozhd.markUsedThisTurn(stealBloodId);
                                game.reconcile();
                            }
                        }));
    }

    private static boolean isVozhdJuizStealUsable(Game game, View provider, View subject, String stealBloodId) {
        return isActiveReadyUncontestedAlly(game, provider)
                && subject != null
                && subject.id().equals(provider.controllerId())
                && !provider.isUsedThisTurn(stealBloodId)
                && provider.optionalInteger(Attributes.LIFE, 0) < StandardCardFollowUpActions.startingLife(provider)
                && game.views().anyMatch(v -> isControlledTzimisceWithBlood(game, subject.id(), v));
    }

    private static boolean isControlledTzimisceWithBlood(Game game, UUID controllerId, View candidate) {
        return game != null
                && controllerId != null
                && candidate != null
                && candidate.isInPlay()
                && !candidate.isAnyContested()
                && controllerId.equals(candidate.controllerId())
                && isVampire().test(game, candidate)
                && hasClan(Clan.TZIMISCE).test(game, candidate)
                && candidate.optionalInteger(Attributes.BLOOD, 0) >= 1;
    }

    /**
     * Builds {@code The Vozhd of Sofia} ({@code 102267}): Tzimisce, unique ghoul, 3 pool,
     * 5L/3S/0B; burn a controlled ally or retainer after entering play ({@code [ANK 20170309-2]});
     * 3R normal strike; D action to enter combat with any minion; during controller's unlock phase,
     * discard an ally or retainer card (without replacement) to add 2 life to this ally (uncapped).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vozhdOfSofia(String id) {
        String discardId = id + ":discard_for_life";
        return CardBuilder.create(id)
                .name("The Vozhd of Sofia")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .life(5)
                .strength(3)
                .bleed(0)
                .unique()
                .clan(CLAN_TZIMISCE)
                .poolCost(3)
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 3, DamageType.NORMAL, false, null))
                .gameAction(warGhoulRecruitAction(3))
                .trigger(warGhoulEnterPlaySacrificeTrigger(id, "The Vozhd of Sofia"))
                .trigger(warGhoulLeavePlayResetTrigger(id, "The Vozhd of Sofia"))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(false, null, 0, 0, true))
                .providedGameAction(GameActionDefinitionBuilder.create(discardId)
                        .name("The Vozhd of Sofia: Discard Ally/Retainer for +2 Life")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isVozhdSofiaDiscardUsable(game, provider, subject, discardId))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an ally or retainer card in your hand to discard for +2 life")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> {
                                    UUID ctrlId = av.subject().map(View::id).orElse(null);
                                    if (ctrlId == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isAllyOrRetainerInHand(ctrlId, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View sofia = av.provider().orElse(null);
                            View ctrl = av.subject().orElse(null);
                            UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (!isVozhdSofiaDiscardUsable(game, sofia, ctrl, discardId)
                                    || cardId == null
                                    || !game.hasView(cardId)) {
                                return;
                            }
                            View card = game.getView(cardId);
                            if (!isAllyOrRetainerInHand(ctrl.id(), card)) {
                                return;
                            }
                            card.moveTo(Region.ASH_HEAP);
                            sofia.set(Attributes.LIFE, sofia.optionalInteger(Attributes.LIFE, 0) + 2);
                            sofia.markUsedThisTurn(discardId);
                            game.reconcile();
                        }));
    }

    private static boolean isVozhdSofiaDiscardUsable(Game game, View provider, View subject, String discardId) {
        return isActiveReadyUncontestedAlly(game, provider)
                && subject != null
                && subject.id().equals(provider.controllerId())
                && !provider.isUsedThisTurn(discardId)
                && game.views().anyMatch(v -> isAllyOrRetainerInHand(subject.id(), v));
    }

    private static boolean isAllyOrRetainerInHand(UUID controllerId, View candidate) {
        return controllerId != null
                && candidate != null
                && candidate.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                && controllerId.equals(candidate.controllerId())
                && candidate.optionalCard()
                        .map(c -> c.isAlly() || RETAINER_TYPE.equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false);
    }

    /**
     * Builds {@code The Vozhd of Szczecin} ({@code 102365}): Tzimisce, unique ghoul, 4 pool,
     * 5L/4S/0B; burn a controlled ally or retainer after entering play ({@code [ANK 20170309-2]});
     * D action to enter combat with a vampire; once each combat discard a card requiring Protean
     * {@code [pro]} to prevent 2 damage; during any other Methuselah's minion phase, a Tzimisce
     * you control can burn 1 blood to unlock this ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vozhdOfSzczecin(String id) {
        String preventId = id + ":prevent";
        return CardBuilder.create(id)
                .name("The Vozhd of Szczecin")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .life(5)
                .strength(4)
                .bleed(0)
                .unique()
                .clan(CLAN_TZIMISCE)
                .poolCost(4)
                .gameAction(warGhoulRecruitAction(4))
                .trigger(warGhoulEnterPlaySacrificeTrigger(id, "The Vozhd of Szczecin"))
                .trigger(warGhoulLeavePlayResetTrigger(id, "The Vozhd of Szczecin"))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(true, null, 0, 0, true))
                .providedGameAction(GameActionDefinitionBuilder.create(preventId)
                        .name("The Vozhd of Szczecin: Discard Protean Card to Prevent 2 Damage")
                        .combat(CombatEffectDefinition.builder(id + ":prevent_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(2)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .inPlayProvidedAbility()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card requiring Protean in your hand to discard")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> {
                                    if (!(av.controller() instanceof PlayerView player)) {
                                        return List.of();
                                    }
                                    return player.hand().stream()
                                            .filter(AllyShard2StubHelpersVtoZ::requiresProtean)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isMinion())
                        .usable((game, subject) -> game != null && subject != null
                                && !subject.isUsedInCombat(preventId)
                                && game.view().currentCombat()
                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                && c.isCombatant(subject.id()))
                                        .isPresent()
                                && hasProteanCardInHand(game, subject.controllerId()))
                        .usable((game, provider, subject) -> isActiveReadyUncontestedAlly(game, provider)
                                && subject != null
                                && provider.id().equals(subject.id()))
                        .evaluate((game, av) -> {
                            View vozhd = av.subject().orElse(null);
                            if (!isActiveReadyUncontestedAlly(game, vozhd)) {
                                return;
                            }
                            vozhd.markUsedInCombat(preventId);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("The Vozhd of Szczecin: Burn 1 Blood to Unlock")
                        .use()
                        .allowOutOfTurn()
                        .assignable(vampireOfClan(Clan.TZIMISCE))
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                not(isActivePlayer()),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                isReady(),
                                canPayBlood(1)))
                        .usable((game, provider, subject) -> isActiveReadyUncontestedAlly(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.optionalBoolean(Attributes.LOCKED, false)
                                && provider.controllerId() != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(vozhd -> av.subject().ifPresent(vamp -> {
                            if (!isActiveReadyUncontestedAlly(game, vozhd)
                                    || !vozhd.optionalBoolean(Attributes.LOCKED, false)
                                    || vamp.isAnyContested()
                                    || !isReady().test(game, vamp)
                                    || vamp.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !Objects.equals(vozhd.controllerId(), vamp.controllerId())) {
                                return;
                            }
                            StandardGameActions.payBlood(vamp, 1);
                            vozhd.set(Attributes.LOCKED, false);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned 1 blood to unlock The Vozhd of Szczecin");
                            game.reconcile();
                        }))));
    }

    private static boolean hasProteanCardInHand(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        PlayerView player = game.view().player(controllerId);
        return player != null && player.hand().stream().anyMatch(AllyShard2StubHelpersVtoZ::requiresProtean);
    }

    private static boolean requiresProtean(View cardView) {
        return cardView != null && cardView.optionalCard()
                .map(card -> card.get(Disciplines.PROTEAN) != null)
                .orElse(false);
    }

    /**
     * Builds {@code Walks-With-Might} ({@code 102141}): Unique werewolf, 2 pool, 4L/3S/0B;
     * +1 intercept against Ministries; Master cards cost his controller 1 additional pool to play
     * ({@code [LSJ 20081124-1]}); each strike or damaging effect made against him inflicts 1 less
     * damage on him.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder walksWithMight(String id) {
        return AllyCardHelpers.allyBase(id, "Walks-With-Might", SUBTYPE_WEREWOLF, 4, 3, 0,
                        true, null, 0, 2, isMinion(), readyWithPool(2))
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (game == null || actor == null || blocker == null
                                || !isActiveReadyUncontestedAlly(game, source)
                                || !source.id().equals(blocker.id())) {
                            return 0;
                        }
                        return hasClan(Clan.MINISTRY).test(game, actor) ? 1 : 0;
                    }
                })
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext ctx) {
                        if (source == null || ctx == null || ctx.game() == null || ctx.payingPlayer() == null
                                || !isActiveReadyUncontestedAlly(ctx.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        if (!ctx.payingPlayer().id().equals(source.controllerId())) {
                            return CostDelta.ZERO;
                        }
                        if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                            return CostDelta.ZERO;
                        }
                        boolean isMaster = ctx.actionType() == GameActionType.MASTER
                                || (ctx.card() != null && LibraryCardSupport.hasCardType(ctx.card(), "Master"));
                        return isMaster ? CostDelta.pool(1) : CostDelta.ZERO;
                    }
                })
                .combatModifier(new CombatModifier() {
                    @Override
                    public int incomingDamageDelta(
                            Game game, CombatView combat, View source, DamagePacket packet, View target) {
                        if (game == null || packet == null || target == null
                                || !isActiveReadyUncontestedAlly(game, source)
                                || !source.id().equals(target.id())
                                || packet.initialAmount() <= 0) {
                            return 0;
                        }
                        return -1;
                    }

                    @Override
                    public int incomingPostCombatDamageDelta(
                            Game game, CombatView combat, View source, View attacker, View target) {
                        if (game == null || target == null
                                || !isActiveReadyUncontestedAlly(game, source)
                                || !source.id().equals(target.id())) {
                            return 0;
                        }
                        return -1;
                    }
                });
    }

    /**
     * Builds {@code War Ghoul} ({@code 102144}): Tzimisce, non-unique ghoul, 3 pool, 5L/4S/0B;
     * burn a controlled ally or retainer after entering play ({@code [ANK 20170309-2]}); prevent
     * 1 damage each round of combat; D action to enter combat with a vampire; lock and burn itself
     * to burn a location, except during combat (usable out of turn per {@code [PIB 20121031]},
     * honoring {@code Guardian Ghoul} via {@link StandardGameActions#burnPermanentToAshHeap}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder warGhoul(String id) {
        return CardBuilder.create(id)
                .name("War Ghoul")
                .type(AllyCardHelpers.ALLY_TYPE)
                .subtype(SUBTYPE_GHOUL)
                .life(5)
                .strength(4)
                .bleed(0)
                .clan(CLAN_TZIMISCE)
                .poolCost(3)
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent_1")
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
                .gameAction(warGhoulRecruitAction(3))
                .trigger(warGhoulEnterPlaySacrificeTrigger(id, "War Ghoul"))
                .trigger(warGhoulLeavePlayResetTrigger(id, "War Ghoul"))
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(true, null, 0, 0, true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("War Ghoul: Lock and Burn Self to Burn a Location")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isMinion())
                        .usable(allOf(
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                AllyShard2StubHelpersVtoZ::isWarGhoulBurnLocationUsable))
                        .usable((game, provider, subject) -> isActiveReadyUncontestedAlly(game, provider)
                                && subject != null
                                && provider.id().equals(subject.id()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location in play to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(AllyShard2StubHelpersVtoZ::isBurnableLocation)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View ghoul = av.subject().orElse(null);
                            UUID locId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (!isWarGhoulBurnLocationUsable(game, ghoul)
                                    || locId == null
                                    || !game.hasView(locId)) {
                                return;
                            }
                            View targetLoc = game.getView(locId);
                            if (!isBurnableLocation(targetLoc)) {
                                return;
                            }
                            String locName = targetLoc.optionalCard().map(Card::name).orElse("location");
                            ghoul.set(Attributes.LOCKED, true);
                            StandardGameActions.burnPermanentToAshHeap(game, ghoul);
                            StandardGameActions.burnPermanentToAshHeap(game, targetLoc);
                            game.reconcile();
                            if (!targetLoc.isInPlay()) {
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "burned " + locName);
                            }
                        }));
    }

    private static boolean isWarGhoulBurnLocationUsable(Game game, View subject) {
        return isActiveReadyUncontestedAlly(game, subject)
                && !subject.optionalBoolean(Attributes.LOCKED, false)
                && game.view().currentCombat().isEmpty()
                && game.views().anyMatch(AllyShard2StubHelpersVtoZ::isBurnableLocation);
    }

    private static boolean isBurnableLocation(View candidate) {
        return candidate != null
                && candidate.isInPlay()
                && !candidate.isAnyContested()
                && candidate.optionalCard().map(Card::isLocation).orElse(false);
    }

    /**
     * Builds {@code Wendell Delburton} ({@code 102173}): Unique mortal, 3 pool, 3L/0S/0B;
     * 2R normal strike; +2 damage with melee weapons ({@code [RTR 19960221]} {@code [RTR 19970630]});
     * 1 optional maneuver each combat; D action to enter combat with any minion; mandatory unlock-phase
     * heal +1 life if at 2 or less life; mandatory unlock-phase 2 unpreventable damage to a ready
     * controlled vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wendellDelburton(String id) {
        String unlockDamageId = id + ":unlock_damage";
        return AllyCardHelpers.allyBase(id, "Wendell Delburton", SUBTYPE_MORTAL, 3, 0, 0,
                        true, null, 0, 3, isMinion(), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, true, null))
                .combatModifier(new CombatModifier() {
                    @Override
                    public int weaponStrikeDamageDelta(
                            Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                        if (game == null || striker == null || weapon == null
                                || !isActiveReadyUncontestedAlly(game, source)
                                || !source.id().equals(striker.id())) {
                            return 0;
                        }
                        return weapon.weaponType() == WeaponDefinition.WeaponType.MELEE ? 2 : 0;
                    }
                })
                .gameAction(StandardCardFollowUpActions.allyEnterCombatAction(false, null, 0, 0, true))
                .providedGameAction(StandardCardFollowUpActions.allyUnlockPhaseHealAction(
                        id, "Wendell Delburton", 2, 1))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockDamageId)
                        .name("Wendell Delburton: Inflict 2 Unpreventable Damage on Controlled Vampire")
                        .use()
                        .mandatory((game, subject) -> true)
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isWendellUnlockDamageUsable(
                                game, provider, subject, unlockDamageId))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to take 2 unpreventable damage from Wendell Delburton")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID ctrlId = av.subject().map(View::id).orElse(null);
                                    if (ctrlId == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isControlledReadyVampire(av.game(), ctrlId, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View wendell = av.provider().orElse(null);
                            View ctrl = av.subject().orElse(null);
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (!isWendellUnlockDamageUsable(game, wendell, ctrl, unlockDamageId)
                                    || targetId == null
                                    || !game.hasView(targetId)) {
                                return;
                            }
                            View target = game.getView(targetId);
                            if (!isControlledReadyVampire(game, ctrl.id(), target)) {
                                return;
                            }
                            wendell.markUsedThisTurn(unlockDamageId);
                            MinionActionResolvers.inflictNonCombatDamage(game, wendell, target, 2, false);
                            game.reconcile();
                        }));
    }

    private static boolean isWendellUnlockDamageUsable(
            Game game, View provider, View subject, String unlockDamageId) {
        return isActiveReadyUncontestedAlly(game, provider)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId())
                && !provider.isUsedThisTurn(unlockDamageId)
                && game.views().anyMatch(v -> isControlledReadyVampire(game, player.id(), v));
    }

    private static boolean isControlledReadyVampire(Game game, UUID controllerId, View candidate) {
        return game != null
                && controllerId != null
                && candidate != null
                && !candidate.isAnyContested()
                && isVampire().test(game, candidate)
                && isReady().test(game, candidate)
                && controllerId.equals(candidate.controllerId());
    }

    /**
     * Builds {@code Werewolf Pack} ({@code 102174}): Gangrel, unique werewolf, 4 pool, 3L/3S/0B;
     * not affected by damage from melee weapons.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder werewolfPack(String id) {
        return AllyCardHelpers.allyBase(id, "Werewolf Pack", SUBTYPE_WEREWOLF, 3, 3, 0,
                        true, CLAN_GANGREL, 0, 4, vampireOfClan(Clan.GANGREL), readyWithPool(4))
                .combatModifier(new CombatModifier() {
                    @Override
                    public boolean isImmuneToDamage(
                            Game game, CombatView combat, View source, DamagePacket packet, View target) {
                        if (game == null || packet == null || target == null
                                || !isActiveReadyUncontestedAlly(game, source)
                                || !source.id().equals(target.id())) {
                            return false;
                        }
                        if (packet.optionalWeaponEntityId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .flatMap(View::optionalCard)
                                .map(AllyShard2StubHelpersVtoZ::isMeleeWeaponCard)
                                .orElse(false)) {
                            return true;
                        }
                        if (packet.optionalSourceCardId()
                                .map(cardId -> isMeleeWeaponCardId(game, cardId))
                                .orElse(false)) {
                            return true;
                        }
                        return game.hasView(packet.sourceEntityId())
                                && game.getView(packet.sourceEntityId())
                                        .optionalCard()
                                        .map(AllyShard2StubHelpersVtoZ::isMeleeWeaponCard)
                                        .orElse(false);
                    }

                    @Override
                    public boolean isImmuneToSourceDamage(Game game, View source, View target, View damageSource) {
                        if (game == null || target == null || damageSource == null
                                || !isActiveReadyUncontestedAlly(game, source)
                                || !source.id().equals(target.id())) {
                            return false;
                        }
                        return damageSource.optionalCard()
                                .map(AllyShard2StubHelpersVtoZ::isMeleeWeaponCard)
                                .orElse(false);
                    }
                });
    }

    private static boolean isMeleeWeaponCard(Card card) {
        return card != null && card.weaponDefinition()
                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                .orElse(false);
    }

    private static boolean isMeleeWeaponCardId(Game game, String cardId) {
        if (game == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        try {
            return isMeleeWeaponCard(game.cards().byId(cardId));
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /**
     * Builds {@code Young Bloods} ({@code 102202}): Unique mortal, 2 pool, 3L/2S/0B; +1 stealth D
     * action to burn 2 blood from a locked vampire with capacity less than 8 (allows 0 or 1 blood
     * per {@code [LSJ 20070213]}; fizzles if unlocked at resolution per {@code [ANK 20210124]});
     * if a vampire controlled by another Methuselah burns Young Bloods in combat ({@code [LSJ 20080212]})
     * or as an action, that vampire gains 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder youngBloods(String id) {
        String burnBloodId = id + ":burn_blood";
        return AllyCardHelpers.allyBase(id, "Young Bloods", SUBTYPE_MORTAL, 3, 2, 0,
                        true, null, 0, 2, isMinion(), readyWithPool(2))
                .gameAction(GameActionDefinitionBuilder.create(burnBloodId)
                        .name("Young Bloods: Burn 2 Blood from Locked Vampire (Cap < 8) (+1 Stealth)")
                        .action(ActionDefinition.builder(burnBloodId)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View youngBloods = action.actingMinion();
                                    if (!isActiveReadyUncontestedAlly(game, youngBloods)) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(v -> isYoungBloodsTarget(game, v))
                                            .ifPresent(target -> {
                                                int toBurn = Math.min(2, target.optionalInteger(Attributes.BLOOD, 0));
                                                if (toBurn > 0) {
                                                    StandardGameActions.payBlood(target, toBurn);
                                                }
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a locked vampire with capacity less than 8 to burn 2 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isYoungBloodsTarget(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, s) -> game.views().anyMatch(v -> isYoungBloodsTarget(game, v))))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_gain_blood")
                        .name("Young Bloods: Opposing Vampire Gains 2 Blood on Burn")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> {
                            if (context.toRegion().orElse(null) != Region.ASH_HEAP || context.wasContested()) {
                                return;
                            }
                            UUID prevCtrl = context.previousControllerId().orElse(null);
                            if (prevCtrl == null) {
                                return;
                            }
                            UUID burnedId = context.subjectId();
                            UUID combatOppId = context.combatOpponentId()
                                    .or(() -> game.view().currentCombat()
                                            .filter(c -> burnedId != null && c.isCombatant(burnedId))
                                            .map(c -> c.opposingMinionId(burnedId)))
                                    .orElse(null);
                            if (combatOppId != null) {
                                awardYoungBloodsKillBlood(game, combatOppId, prevCtrl);
                                return;
                            }
                            if (game.view().currentCombat().isEmpty()
                                    && game.view().currentReferendum().isEmpty()) {
                                UUID actorId = context.burnerId()
                                        .or(() -> game.view().currentAction().map(ActionView::actingMinionId))
                                        .orElse(null);
                                awardYoungBloodsKillBlood(game, actorId, prevCtrl);
                            }
                        }));
    }

    private static boolean isYoungBloodsTarget(Game game, View candidate) {
        return game != null
                && candidate != null
                && !candidate.isAnyContested()
                && isVampire().test(game, candidate)
                && isReady().test(game, candidate)
                && isLocked().test(game, candidate)
                && candidate.integerValue(Attributes.CAPACITY, 0).value() < 8;
    }

    private static void awardYoungBloodsKillBlood(Game game, UUID killerId, UUID previousControllerId) {
        if (killerId == null || !game.hasView(killerId)) {
            return;
        }
        View killer = game.getView(killerId);
        if (killer.isInPlay()
                && !killer.isAnyContested()
                && isVampire().test(game, killer)
                && !previousControllerId.equals(killer.controllerId())) {
            StandardGameActions.gainBloodCapped(killer, 2);
            game.reconcile();
        }
    }

    private static GameActionDefinitionBuilder warGhoulRecruitAction(int poolCost) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.RECRUIT)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            StandardGameActions.resolveRecruitAllyAction(
                                    game, action, 0, poolCost, false,
                                    null, null, null, null);
                        }))
                .assignable(vampireOfClan(Clan.TZIMISCE))
                .usable(readyWithPool(poolCost))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static TriggerDefinitionBuilder warGhoulEnterPlaySacrificeTrigger(String id, String cardName) {
        return TriggerDefinitionBuilder.create(id + ":enter_play_sacrifice")
                .name(cardName + ": Burn Controlled Ally or Retainer on Enter Play")
                .onCardEnterPlay()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(ally -> {
                    UUID ctrlId = ally.controllerId();
                    if (ctrlId != null && ally.isInPlay()) {
                        UUID parentActionId = game.view().currentAction().map(View::id).orElse(null);
                        StandardCardFollowUpActions.triggerWarGhoulEnterPlaySacrifice(
                                game, ally, ctrlId, parentActionId);
                    }
                }));
    }

    private static TriggerDefinitionBuilder warGhoulLeavePlayResetTrigger(String id, String cardName) {
        return TriggerDefinitionBuilder.create(id + ":leave_play_reset")
                .name(cardName + ": Clear Enter-Play Sacrifice Guard on Leave Play")
                .onCardLeavePlay()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .ifPresent(ally -> ally.set(WAR_GHOUL_SACRIFICE_FLAG, (String) null)));
    }

    private static boolean isActiveReadyUncontestedAlly(Game game, View view) {
        return game != null
                && view != null
                && view.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }

    private static boolean isReadyUnlockedOwnedBy(Game game, View provider, View subject) {
        return isActiveReadyUncontestedAlly(game, provider)
                && subject != null
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject.id().equals(provider.controllerId());
    }
}
