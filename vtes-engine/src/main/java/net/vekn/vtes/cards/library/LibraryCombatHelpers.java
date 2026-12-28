package net.vekn.vtes.cards.library;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.stream.Stream;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Combat library cards.
 */
public final class LibraryCombatHelpers {

    private LibraryCombatHelpers() {
    }

    public static CombatEffectDefinition.Builder rageOfApedemakEffect(int bonus) {
        return CombatEffectDefinition.builder()
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.HAND_STRIKE_DAMAGE_BONUS, bonus, "Rage of Apedemak")
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                    effect.set(Attributes.COUNTERS, 1);
                    combat.addCombatHandSizeBonus(subject.controllerId(), 1);
                    PlayerView ctrl = game.view().player(subject.controllerId());
                    if (ctrl != null && !ctrl.isOusted() && ctrl.hand().size() < ctrl.effectiveHandSize()) {
                        game.queue().push(net.vekn.vtes.events.Events.drawToHandsize(ctrl.id()));
                    }
                }))
                .onCombatEnd((game, combat, effect) -> {
                    if (effect.optionalInteger(Attributes.COUNTERS, 0) > 0) {
                        effect.set(Attributes.COUNTERS, 0);
                        effect.subject().ifPresent(subject ->
                                combat.addCombatHandSizeBonus(subject.controllerId(), -1));
                    }
                });
    }

    public static CombatEffectDefinition.Builder tranquilityShieldEffect(int preventAmount) {
        return CombatEffectDefinition.builder()
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .preventionSpec(DamagePreventionSpec.builder("prevent")
                        .amount(preventAmount)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(
                                DamageSourceKind.MINION,
                                DamageSourceKind.RETAINER,
                                DamageSourceKind.CARD)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                    combat.blockFrenzyForMinion(subject.id());
                    combat.cancelFrenzyEffectsOn(subject.id());
                }));
    }

    public static CombatEffectDefinition.Builder wallOfFilthAttachEffect(DisciplineLevel level) {
        return CombatEffectDefinition.builder()
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject ->
                        effect.sourceCardId().map(game::getView).ifPresent(card -> {
                            card.set(Attributes.EFFECT_LEVEL, level.name());
                            card.moveTo(Region.IN_PLAY);
                            subject.attachView(card);
                            card.syncProvidedGameActions();
                            subject.reconcile();
                            card.optionalId(Attributes.CONTROLLER)
                                    .map(cid -> game.view().player(cid))
                                    .ifPresent(PlayerView::reconcile);
                        })));
    }

    public static java.util.function.BiPredicate<net.vekn.vtes.Game, net.vekn.vtes.views.View> notPlayedMorbidityThisRound() {
        return (game, subject) -> game != null && subject != null
                && notPlayedCombatCardInRound("102332").test(game, subject)
                && game.view().currentCombat()
                .map(combat -> !combat.hasRoundUsedAction("102332:" + subject.id()))
                .orElse(false);
    }

    public static CombatEffectDefinition.Builder morbidityEffect(boolean superior) {
        String id = superior ? "102332:sup" : "102332:inf";
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                    combat.markRoundUsedAction("102332:" + subject.id());
                    var oppId = combat.opposingMinionId(subject.id());
                    var opp = game.getView(oppId);
                    int requested = Math.max(0, Math.min(2, effect.optionalInteger(Attributes.AMOUNT, 2)));
                    int moved = Math.min(requested, opp.optionalInteger(Attributes.BLOOD, 0));
                    if (moved > 0) {
                        StandardGameActions.payBlood(opp, moved);
                    }
                    effect.sourceCardId().map(game::getView).ifPresent(card -> {
                        card.set(Attributes.BLOOD, moved);
                        card.moveTo(Region.IN_PLAY);
                        card.optionalId(Attributes.CONTROLLER)
                                .map(cid -> game.view().player(cid))
                                .ifPresent(PlayerView::reconcile);
                    });
                }))
                .onCombatEnd((game, combat, effect) -> effect.subject().ifPresent(subject ->
                        effect.sourceCardId().map(game::getView).ifPresent(card -> {
                            if (!card.isInPlay()) {
                                return;
                            }
                            int stored = card.optionalInteger(Attributes.BLOOD, 0);
                            if (stored > 0) {
                                var opp = game.getView(combat.opposingMinionId(subject.id()));
                                StandardGameActions.gainBloodCapped(opp, stored);
                                card.set(Attributes.BLOOD, 0);
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                        })));
    }

    public static boolean hasPreventableCombatDamageForFortitude(net.vekn.vtes.Game game) {
        return game != null && game.view().currentCombat()
                .map(combat -> combat.pendingDamagePackets().stream()
                        .anyMatch(p -> p.remaining() > 0
                                && !p.unpreventable()
                                && !p.fortitudeUnpreventable()
                                && p.allowsPreventionByDisciplines(Set.of("for"))))
                .orElse(false);
    }

    public static boolean hasPreventableCombatDamageForFortitude(net.vekn.vtes.Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        UUID subjectId = subject.id();
        return game.view().currentCombat()
                .map(combat -> combat.pendingDamagePackets().stream()
                        .anyMatch(p -> subjectId.equals(p.targetMinionId())
                                && p.remaining() > 0
                                && !p.unpreventable()
                                && !p.fortitudeUnpreventable()
                                && p.allowsPreventionByDisciplines(Set.of("for"))))
                .orElse(false);
    }

    /**
     * Tests whether any pending combat damage packet is preventable by a card requiring {@code disciplines}.
     *
     * @param game        current game instance
     * @param disciplines lowercase discipline codes required by the prevention card
     * @return {@code true} if at least one matching preventable packet exists
     */
    public static boolean hasPreventableCombatDamageForDisciplines(
            net.vekn.vtes.Game game, Set<String> disciplines) {
        Set<String> discs = disciplines != null ? disciplines : Set.of();
        boolean usesFort = discs.contains("for");
        return game != null && game.view().currentCombat()
                .map(combat -> combat.pendingDamagePackets().stream()
                        .anyMatch(p -> p.remaining() > 0
                                && !p.unpreventable()
                                && (!usesFort || !p.fortitudeUnpreventable())
                                && p.allowsPreventionByDisciplines(discs)))
                .orElse(false);
    }

    public static void applyMartyrsResilience(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.GameActionView actionView,
            int bonusBurn) {
        applyMartyrsResilience(game, actionView, bonusBurn, Set.of("aus", "for"));
    }

    /**
     * Applies {@code Martyr's Resilience} prevention of {@code 1 + bonusBurn} across matching
     * pending damage packets targeting the chosen (or first damaged) combatant minion.
     *
     * @param game        current game instance
     * @param actionView  resolving game action view
     * @param bonusBurn   extra blood burned for additional prevention
     * @param disciplines discipline codes used to play the card
     */
    public static void applyMartyrsResilience(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.GameActionView actionView,
            int bonusBurn,
            Set<String> disciplines) {
        Set<String> discs = disciplines != null ? disciplines : Set.of();
        boolean usesFort = discs.contains("for");
        UUID chosenTarget = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
        game.view().currentCombat().ifPresent(combat -> {
            List<DamagePacket> matching = combat.pendingDamagePackets().stream()
                    .filter(p -> p.remaining() > 0
                            && !p.unpreventable()
                            && (!usesFort || !p.fortitudeUnpreventable())
                            && p.allowsPreventionByDisciplines(discs))
                    .toList();
            if (matching.isEmpty()) {
                return;
            }
            UUID targetId = chosenTarget != null ? chosenTarget : matching.get(0).targetMinionId();
            int remainingBudget = 1 + Math.max(0, bonusBurn);
            for (DamagePacket p : matching) {
                if (remainingBudget <= 0) {
                    break;
                }
                if (targetId.equals(p.targetMinionId())) {
                    int applied = Math.min(remainingBudget, p.remaining());
                    combat.applyExternalPrevention(p.packetId(), applied);
                    remainingBudget -= applied;
                }
            }
        });
    }

    public static void applyHiddenStrength(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.GameActionView actionView,
            boolean superior) {
        int burn = actionView.optionalInteger(Attributes.BLOOD_TO_BURN, 0);
        UUID subjectId = actionView.subjectId().orElse(null);
        game.view().currentCombat().ifPresent(combat -> {
            int remainingBudget = 1 + burn;
            if (subjectId != null) {
                for (DamagePacket p : combat.pendingDamagePackets()) {
                    if (remainingBudget <= 0) {
                        break;
                    }
                    if (subjectId.equals(p.targetMinionId())
                            && p.remaining() > 0
                            && !p.unpreventable()
                            && !p.fortitudeUnpreventable()
                            && p.allowsPreventionByDisciplines(Set.of("for"))) {
                        int applied = Math.min(remainingBudget, p.remaining());
                        combat.applyExternalPrevention(p.packetId(), applied);
                        remainingBudget -= applied;
                    }
                }
            }
            if (superior && subjectId != null) {
                net.vekn.vtes.views.CombatEffectView.builder(game)
                        .combatId(combat.id())
                        .definitionId("100918:press")
                        .duration(CombatEffectDuration.ROUND)
                        .usesRemaining(1)
                        .index(combat.nextEffectSequence())
                        .subjectId(subjectId)
                        .cardId("100918")
                        .build();
                combat.reconcile();
            }
        });
    }

    public static boolean hasPreternaturalStrength(net.vekn.vtes.views.View subject) {
        return subject != null && subject.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(subject.game(), v)
                        && "101483".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    public static int cardInt(Card card, String attr) {
        String raw = card.get(attr);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        return Integer.parseInt(raw.trim());
    }

    public static CardCostCalculator.EffectiveCost contrabandEffectiveCost(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.View subject,
            net.vekn.vtes.views.View cardView) {
        Card card = cardView.card();
        var controller = game.view().player(subject.controllerId());
        int poolCost = cardInt(card, Card.POOL_COST);
        int bloodCost = cardInt(card, Card.BLOOD_COST);
        CostContext ctx = new CostContext(
                game, card, cardView, GameActionType.COMBAT, subject, controller, null,
                bloodCost, poolCost, 0, 0);
        return CardCostCalculator.effectiveCost(ctx);
    }

    public static boolean isEligibleContrabandEquipment(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.View subject,
            net.vekn.vtes.views.View cardView,
            boolean superior) {
        if (game == null || subject == null || cardView == null || cardView.optionalCard().isEmpty()) {
            return false;
        }
        if (subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return false;
        }
        Card card = cardView.card();
        if (!"Equipment".equals(card.get(Card.TYPE)) || card.isUnique()) {
            return false;
        }
        if (card.gameActions(game).noneMatch(ga -> ga.isAssignable(game, subject))) {
            return false;
        }
        var effective = contrabandEffectiveCost(game, subject, cardView);
        int poolCost = effective.poolCost();
        int bloodCost = effective.bloodCost();
        var controller = game.view().player(subject.controllerId());
        int availBlood = subject.optionalInteger(Attributes.BLOOD, 0);
        if (availBlood < bloodCost) {
            return false;
        }
        int maxBloodSub = superior ? Math.min(poolCost / 2, availBlood - bloodCost) : 0;
        int minPoolNeeded = Math.max(0, poolCost - maxBloodSub);
        return controller.pool() >= minPoolNeeded;
    }

    public static boolean hasContrabandEquipment(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.View subject,
            boolean superior) {
        if (game == null || subject == null) {
            return false;
        }
        var controller = game.view().player(subject.controllerId());
        return controller.hand().stream()
                .anyMatch(card -> isEligibleContrabandEquipment(game, subject, card, superior));
    }

    public static EntityChoiceArgument contrabandEquipmentArgument(boolean superior) {
        return EntityChoiceArgument.builder(Attributes.EQUIPMENT_CARD)
                .description("Choose an equipment card from your hand")
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.subject()
                        .map(subject -> actionView.game().view().player(subject.controllerId()).hand().stream()
                                .filter(c -> isEligibleContrabandEquipment(actionView.game(), subject, c, superior))
                                .map(net.vekn.vtes.views.View::id)
                                .toList())
                        .orElse(java.util.List.of()))
                .build();
    }

    public static void resolveContraband(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.GameActionView actionView,
            boolean superior) {
        var subject = actionView.subject().orElse(null);
        var equipId = actionView.optionalId(Attributes.EQUIPMENT_CARD).orElse(null);
        if (subject == null || equipId == null) {
            return;
        }
        var equip = game.getView(equipId);
        Card equipCard = equip.optionalCard().orElse(null);
        if (equipCard == null) {
            return;
        }
        var effective = contrabandEffectiveCost(game, subject, equip);
        int poolCost = effective.poolCost();
        int bloodCost = effective.bloodCost();
        int availBloodForSub = Math.max(0, subject.optionalInteger(Attributes.BLOOD, 0) - bloodCost);
        int bloodSub = superior
                ? Math.min(Math.min(poolCost / 2, availBloodForSub), actionView.optionalInteger(Attributes.BLOOD_TO_BURN, 0))
                : 0;
        int finalPoolCost = Math.max(0, poolCost - bloodSub);
        int finalBloodCost = bloodCost + bloodSub;
        var controller = game.view().player(subject.controllerId());
        if (finalPoolCost > 0) {
            StandardGameActions.payPool(game, controller, finalPoolCost);
        }
        if (finalBloodCost > 0) {
            StandardGameActions.payBlood(subject, finalBloodCost);
        }
        equip.moveTo(Region.IN_PLAY);
        subject.attachView(equip);
        equip.syncProvidedGameActions();
        subject.reconcile();
        controller.reconcile();
        game.reconcile();
    }

    public static void suppressOpposingWeaponDamage(
            net.vekn.vtes.Game game,
            CombatView combat,
            CombatEffectView effect) {
        effect.subject().ifPresent(subject -> suppressOpposingWeaponDamageForStriker(game, combat, subject.id()));
    }

    /**
     * Suppresses the opposing vampire's weapon strike damage for the remainder of the current
     * combat round (used during strike resolution when not dodged per {@code [LSJ 20040928]}).
     *
     * @param game      the current game instance
     * @param combat    the active combat view
     * @param strikerId UUID of the striking vampire
     */
    public static void suppressOpposingWeaponDamageForStriker(
            net.vekn.vtes.Game game,
            CombatView combat,
            UUID strikerId) {
        UUID opponentId = combat.opposingMinionId(strikerId);
        View opponent = game.getView(opponentId);
        if (isVampire().test(game, opponent)) {
            combat.suppressWeaponDamageThisRound(opponentId);
        }
    }

    public static boolean notPlayedPackAlphaThisRound(Game game, View subject) {
        return game != null && subject != null
                && game.view().currentCombat().isPresent()
                && notPlayedCombatCardInRound("101342").test(game, subject)
                && !subject.isUsedInCombatRound("101342");
    }

    public static void markPackAlphaUsedThisRound(Game game, View subject) {
        if (subject != null) {
            subject.markUsedInCombatRound("101342");
        }
    }

    public static boolean isAnimalRetainerCard(View cardView) {
        return cardView != null && cardView.optionalCard()
                .map(c -> "Retainer".equals(c.get(Card.TYPE)) && "Animal".equals(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    public static List<UUID> eligiblePackAlphaHandRetainers(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        PlayerView controller = game.view().player(subject.controllerId());
        return controller.hand().stream()
                .filter(cardView -> isEligiblePackAlphaHandRetainer(game, subject, controller, cardView))
                .map(View::id)
                .toList();
    }

    public static boolean isEligiblePackAlphaHandRetainer(
            Game game, View subject, PlayerView controller, View cardView) {
        if (!isAnimalRetainerCard(cardView)
                || subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return false;
        }
        Card card = cardView.card();
        // Unique retainers may contest another Methuselah's copy, but the same Methuselah
        // cannot control two copies of the same unique card in play.
        if (card.isUnique() && game.views().anyMatch(v -> v.isInPlay()
                && controller.id().equals(v.controllerId())
                && card.id().equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
            return false;
        }
        CardCostCalculator.EffectiveCost eff = contrabandEffectiveCost(game, subject, cardView);
        if (controller.pool() < eff.poolCost() || subject.optionalInteger(Attributes.BLOOD, 0) < eff.bloodCost()) {
            return false;
        }
        if (game.gameActionDefinitions() != null) {
            List<net.vekn.vtes.effects.definitions.GameActionDefinition> defs = Stream.of(
                            card.id(), card.id() + "_1", card.id() + "_2")
                    .map(id -> game.gameActionDefinitions().findById(id))
                    .flatMap(Optional::stream)
                    .filter(ga -> ga.type() == GameActionType.ACTION)
                    .toList();
            if (!defs.isEmpty() && defs.stream().noneMatch(ga -> ga.isAssignable(game, subject))) {
                return false;
            }
        }
        return true;
    }

    public static List<UUID> attachedAnimalRetainers(View subject) {
        if (subject == null) {
            return List.of();
        }
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested() && isAnimalRetainerCard(v))
                .map(View::id)
                .toList();
    }

    public static void resolvePackAlphaInferior(Game game, net.vekn.vtes.views.GameActionView actionView) {
        View subject = actionView.subject().orElse(null);
        UUID targetCardId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (subject == null || targetCardId == null
                || subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return;
        }
        markPackAlphaUsedThisRound(game, subject);
        View retainer = game.getView(targetCardId);
        Card card = retainer.optionalCard().orElse(null);
        if (card == null) {
            return;
        }
        if (!LibraryCardSupport.canReceiveEquipmentOrRetainer(game, retainer, subject)) {
            return;
        }
        CardCostCalculator.EffectiveCost eff = contrabandEffectiveCost(game, subject, retainer);
        PlayerView controller = game.view().player(subject.controllerId());
        if (eff.poolCost() > 0) {
            StandardGameActions.payPool(game, controller, eff.poolCost());
        }
        if (eff.bloodCost() > 0) {
            StandardGameActions.payBlood(subject, eff.bloodCost());
        }
        int life = cardInt(card, Card.LIFE);
        if (life <= 0) {
            life = 1;
        }
        if (hasSuperiorDiscipline("ani").test(game, subject)) {
            int supLife = cardInt(card, Attributes.SUPERIOR_LIFE);
            if (supLife > life) {
                life = supLife;
            }
            retainer.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
        } else {
            retainer.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
        }
        retainer.set(Attributes.LIFE, life);
        retainer.set(Attributes.STARTING_LIFE, life);
        retainer.moveTo(Region.IN_PLAY);
        subject.attachView(retainer);
        game.checkContest(retainer);
        retainer.syncProvidedGameActions();
        if ("200157".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))
                && !subject.isContested()
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !subject.isUsedThisTurn("200157:recruit_employ_unlock")) {
            subject.set(net.vekn.vtes.cards.crypt.CryptCardsB.BABA_YAGA_UNLOCK_READY, true);
        }
        subject.reconcile();
        controller.reconcile();
    }

    public static void resolvePackAlphaSuperior(Game game, net.vekn.vtes.views.GameActionView actionView) {
        View subject = actionView.subject().orElse(null);
        UUID targetCardId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
        View packAlpha = actionView.provider().orElse(null);
        if (subject == null || targetCardId == null || packAlpha == null) {
            return;
        }
        markPackAlphaUsedThisRound(game, subject);
        View retainer = game.getView(targetCardId);
        StandardGameActions.burnPermanentToAshHeap(game, retainer);
        packAlpha.moveTo(Region.IN_PLAY);
        subject.attachView(packAlpha);
        packAlpha.syncProvidedGameActions();
        subject.reconcile();
        game.view().player(subject.controllerId()).reconcile();
    }

    public static int lightningReflexesMaxBurn(Game game, View subject, View provider) {
        if (game == null || subject == null) {
            return 0;
        }
        Card card = game.cards().byId("101107");
        PlayerView controller = game.view().players().stream()
                .filter(p -> subject.controllerId().equals(p.id()))
                .findFirst()
                .orElse(null);
        int effectiveBloodCost = net.vekn.vtes.effects.CardCostCalculator.effectiveCost(
                        new net.vekn.vtes.effects.CostModifier.CostContext(
                                game, card, provider, GameActionType.COMBAT,
                                subject, controller, Attributes.EFFECT_LEVEL_SUPERIOR,
                                1, 0, 0, 0))
                .bloodCost();
        return Math.max(0, subject.optionalInteger(Attributes.BLOOD, 0) - effectiveBloodCost);
    }

    public static CombatEffectDefinition.Builder limitedAdditionalStrikeEffect() {
        return CombatEffectDefinition.builder()
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                .limitedAdditionalStrike(true)
                .onAttach((game, combat, effect) -> effect.subject()
                        .ifPresent(subject -> combat.addLimitedAdditionalStrike(subject.id())));
    }

    public static StrikeDefinition stealBloodStrikeDefinition(String id, int amount) {
        return StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    var opponent = game.getView(combat.opposingMinionId(striker.id()));
                    boolean oppIsImbued = isImbued().test(game, opponent);
                    boolean oppIsMortalTrick = opponent.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
                    boolean oppIsAlly = isAlly().test(game, opponent);
                    int available = (oppIsAlly || oppIsImbued) && !oppIsMortalTrick
                            ? opponent.optionalInteger(Attributes.LIFE, 0)
                            : opponent.optionalInteger(Attributes.BLOOD, 0);
                    int effectiveAmount = amount
                            + net.vekn.vtes.effects.CombatModifier.stealBloodStrikeBonus(game, striker, source, id);
                    int stolen = Math.min(effectiveAmount, available);
                    if (stolen > 0) {
                        if (combat.optionalBoolean(Attributes.IN_SIMULTANEOUS_STRIKE_SUBPHASE, false)) {
                            String kind = oppIsMortalTrick
                                    ? "MORTAL_ALLY"
                                    : (oppIsImbued ? "IMBUED" : (oppIsAlly ? "ALLY" : "VAMPIRE"));
                            combat.queueSimultaneousStealBlood(striker.id(), opponent.id(), stolen, kind);
                            return;
                        }
                        if (oppIsMortalTrick) {
                            int remaining = available - stolen;
                            opponent.set(Attributes.BLOOD, remaining);
                            if (remaining <= 0) {
                                combat.recordPendingRegionChange(new PendingRegionChange(
                                        opponent.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                            }
                        } else if (oppIsAlly || oppIsImbued) {
                            int remaining = available - stolen;
                            opponent.set(Attributes.LIFE, remaining);
                            if (remaining <= 0) {
                                Region dest = oppIsImbued ? Region.INCAPACITATED : Region.ASH_HEAP;
                                combat.recordPendingRegionChange(new PendingRegionChange(
                                        opponent.id(), dest, RegionChangeCause.ZERO_LIFE));
                            }
                        } else {
                            StandardGameActions.payBlood(opponent, stolen);
                            combat.recordOathEligiblePair(striker.id(), opponent.id());
                        }
                        StandardGameActions.gainBloodCapped(striker, stolen);
                    }
                })
                .build();
    }

    public static List<UUID> opposingCombatantEquipment(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        return game.view().currentCombat()
                .filter(combat -> combat.isCombatant(subject.id()))
                .map(combat -> game.getView(combat.opposingMinionId(subject.id())).attachedViews().stream()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> v.optionalBoolean(Attributes.ACTS_AS_EQUIPMENT_IN_PLAY, false)
                                || v.optionalBoolean(Attributes.MOLOTOV_IS_EQUIPMENT, false)
                                || "101235".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                || "102169".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                || "102208".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                || v.optionalCard()
                                .map(c -> "Equipment".equals(c.get(Card.TYPE)))
                                .orElse(false))
                        .map(View::id)
                        .toList())
                .orElse(List.of());
    }

    public static boolean isOpposingCombatantVampire(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .filter(combat -> combat.isCombatant(subject.id()))
                .map(combat -> game.getView(combat.opposingMinionId(subject.id())))
                .map(opponent -> isVampire().test(game, opponent))
                .orElse(false);
    }

    public static CombatEffectDefinition.Builder drawingOutTheBeastEffect(String id, boolean superior) {
        CombatEffectDefinition.Builder builder = CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "+1 strength from Drawing Out the Beast")
                .maneuverToLongForbidden(true)
                .pressToEndForbidden(true)
                .equipmentForbidden(true)
                .onAttach((game, combat, effect) -> effect.subjectId()
                        .ifPresent(casterId -> effect.set(
                                Attributes.SUBJECT, combat.opposingMinionId(casterId))));
        if (superior) {
            builder.onPressStep((game, combat, effect) -> effect.subjectId().ifPresent(targetId ->
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(targetId)
                            .sourceKind(DamageSourceKind.CARD)
                            .sourceEntityId(effect.id())
                            .sourceCardId("100585")
                            .damageType(DamageType.NORMAL)
                            .initialAmount(1)
                            .unpreventable(true)
                            .build())));
        }
        return builder;
    }

    public static EntityChoiceArgument optionalMeleeWeaponArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a melee weapon to strike with (optional)")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> {
                    View subject = av.subject().orElse(null);
                    CombatView combat = av.game().view().currentCombat().orElse(null);
                    if (subject == null || combat == null || combat.isWeaponForbidden(subject.id())) {
                        return List.of();
                    }
                    return subject.attachedViews().stream()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && !v.optionalBoolean(Attributes.COAGULANT_PENALTY, false))
                            .filter(v -> v.optionalCard()
                                    .flatMap(Card::weaponDefinition)
                                    .filter(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                                    .filter(w -> !w.oncePerRound() || !combat.hasUsedWeaponThisRound(v.id()))
                                    .filter(w -> !w.oncePerCombat() || !combat.hasUsedWeaponThisCombat(v.id()))
                                    .filter(w -> combat.round() >= w.minRound())
                                    .filter(w -> combat.strikeRestrictionReason(subject.id(),
                                            StrikeCandidate.builder(StrikeKind.WEAPON_STRIKE)
                                                    .weaponCardId(v.id())
                                                    .strikeDefinitionId(w.strike().id())
                                                    .allowedRanges(w.strike().allowedRanges())
                                                    .build()).isEmpty())
                                    .isPresent())
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    public static CombatEffectDefinition.Builder handOrMeleeWeaponBonusStrike(
            String id, int bonusDamage) {
        String sourceCardId = id.contains(":") ? id.substring(0, id.indexOf(':')) : id;
        CombatEffectDefinition.Builder builder = CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.HAND_STRIKE)
                        .allowedRanges(CombatRange.CLOSE)
                        .bonusDamage(bonusDamage)
                        .damageType(DamageType.NORMAL)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID weaponId = source != null
                                    ? source.optionalId(Attributes.TARGET_CARD).orElse(null)
                                    : null;
                            if (weaponId != null && !combat.isWeaponForbidden(striker.id())
                                    && game.hasView(weaponId)) {
                                View weaponView = game.getView(weaponId);
                                if (weaponView.isInPlay()
                                        && !weaponView.isContested()
                                        && !weaponView.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                                        && striker.id().equals(
                                        weaponView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                    WeaponDefinition weaponDef = weaponView.optionalCard()
                                            .flatMap(Card::weaponDefinition)
                                            .orElse(null);
                                    if (weaponDef != null
                                            && weaponDef.weaponType() == WeaponDefinition.WeaponType.MELEE
                                            && (!weaponDef.oncePerRound() || !combat.hasUsedWeaponThisRound(weaponId))
                                            && (!weaponDef.oncePerCombat() || !combat.hasUsedWeaponThisCombat(weaponId))
                                            && combat.round() >= weaponDef.minRound()) {
                                        if (weaponDef.oncePerRound()) {
                                            combat.markWeaponUsedThisRound(weaponId);
                                        }
                                        if (weaponDef.oncePerCombat()) {
                                            combat.markWeaponUsedThisCombat(weaponId);
                                        }
                                        if (combat.strikePass() == 0 && weaponDef.additionalStrikes() > 0
                                                && combat.canGainAdditionalStrike(striker.id())) {
                                            combat.addAdditionalStrikes(striker.id(), weaponDef.additionalStrikes());
                                        }
                                        if (combat.strikePass() == 0 && weaponDef.limitedAdditionalStrikes() > 0
                                                && combat.canGainLimitedAdditionalStrike(striker.id())) {
                                            combat.addLimitedAdditionalStrikes(
                                                    striker.id(), weaponDef.limitedAdditionalStrikes());
                                        }
                                        if (combat.strikePass() == 0
                                                && ("100032".equals(weaponView.optionalString(Attributes.CARD_ID).orElse(null))
                                                || weaponDef.limitedAdditionalStrikeWithSelf())
                                                && combat.canGainLimitedAdditionalStrike(striker.id())) {
                                            combat.addLimitedAdditionalStrike(striker.id());
                                            combat.set(combat.isActingMinion(striker.id())
                                                            ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                                                            : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON,
                                                    weaponId);
                                        }
                                        DeclaredStrike weaponOpp = (opposing.kind() == StrikeKind.DODGE
                                                && net.vekn.vtes.effects.CombatModifier.isWeaponStrikeUndodgeable(
                                                game, combat, striker, weaponDef))
                                                ? DeclaredStrike.none()
                                                : opposing;
                                        List<DamagePacket> snapshot = combat.pendingDamagePackets();
                                        weaponDef.strike().resolve(
                                                game, combat, striker, weaponView, declared, weaponOpp);
                                        boolean suppressed = combat.isWeaponDamageSuppressedThisRound(striker.id())
                                                || combat.isWeaponIdSuppressedThisRound(weaponId);
                                        if (suppressed) {
                                            List<DamagePacket> after = combat.pendingDamagePackets();
                                            List<DamagePacket> kept = new ArrayList<>(snapshot);
                                            for (int i = snapshot.size(); i < after.size(); i++) {
                                                DamagePacket p = after.get(i);
                                                if (striker.id().equals(p.targetMinionId())) {
                                                    kept.add(p.weaponEntityId() == null ? p.withWeaponEntityId(weaponId) : p);
                                                }
                                            }
                                            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(kept));
                                        } else {
                                            boolean meleeAgg = combat.hasAggravatedMeleeWeapon(striker.id(), weaponId);
                                            boolean cleaveEnhanced = weaponView.optionalBoolean(
                                                    Attributes.CLEAVE_ENHANCED_WEAPON, false);
                                            int totalBonus = bonusDamage
                                                    + net.vekn.vtes.effects.CombatModifier.weaponStrikeDamageBonus(
                                                    game, combat, striker, weaponView, weaponDef)
                                                    + combat.aggravatedMeleeWeaponBonus(striker.id(), weaponId)
                                                    + (cleaveEnhanced ? 1 : 0);
                                            List<DamagePacket> after = new ArrayList<>(combat.pendingDamagePackets());
                                            List<DamagePacket> rebuilt = new ArrayList<>(after.size());
                                            boolean changed = false;
                                            for (int i = 0; i < after.size(); i++) {
                                                DamagePacket p = after.get(i);
                                                if (i < snapshot.size()) {
                                                    rebuilt.add(p);
                                                    continue;
                                                }
                                                DamagePacket upd = p.weaponEntityId() == null
                                                        ? p.withWeaponEntityId(weaponId)
                                                        : p;
                                                if (cleaveEnhanced && !striker.id().equals(upd.targetMinionId())
                                                        && upd.sourceKind() == DamageSourceKind.MINION) {
                                                    upd = upd.withIgnoresNonAggravatedImmunity(true);
                                                }
                                                if (meleeAgg && !striker.id().equals(upd.targetMinionId())
                                                        && upd.sourceKind() == DamageSourceKind.MINION
                                                        && upd.damageType() != DamageType.AGGRAVATED) {
                                                    upd = upd.withDamageType(DamageType.AGGRAVATED);
                                                }
                                                if (totalBonus != 0
                                                        && upd.sourceKind() == DamageSourceKind.MINION
                                                        && striker.id().equals(upd.sourceEntityId())
                                                        && !striker.id().equals(upd.targetMinionId())
                                                        && upd.initialAmount() > 0) {
                                                    int adjusted = Math.max(0, upd.initialAmount() + totalBonus);
                                                    if (adjusted <= 0) {
                                                        changed = true;
                                                        continue;
                                                    }
                                                    upd = upd.withInitialAmount(adjusted);
                                                }
                                                if (upd != p) {
                                                    changed = true;
                                                }
                                                rebuilt.add(upd);
                                            }
                                            if (changed) {
                                                combat.set(Attributes.PENDING_DAMAGE_PACKETS,
                                                        DamagePacket.encodeList(rebuilt));
                                            }
                                        }
                                        combat.consumeFiniteAggravatedStrikeEffects(striker.id(), false, weaponId);
                                        return;
                                    }
                                }
                            }
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            int total = Math.max(0, combat.effectiveStrength(striker.id())
                                    + combat.handStrikeDamageBonus(striker.id()) + bonusDamage);
                            if (total <= 0) {
                                return;
                            }
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(sourceCardId)
                                    .damageType(combat.handStrikeDamageType(striker.id()))
                                    .initialAmount(total)
                                    .fromHandStrike(true)
                                    .build());
                        })
                        .build());
        return builder;
    }

    public static List<UUID> opposingCombatantWeapons(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        return game.view().currentCombat()
                .filter(combat -> combat.isCombatant(subject.id()))
                .map(combat -> game.getView(combat.opposingMinionId(subject.id())).attachedViews().stream()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> v.optionalCard()
                                .flatMap(Card::weaponDefinition)
                                .isPresent())
                        .map(View::id)
                        .toList())
                .orElse(List.of());
    }

    public static EntityChoiceArgument opposingWeaponArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a weapon on the opposing minion")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject()
                        .map(subject -> opposingCombatantWeapons(av.game(), subject))
                        .orElse(List.of()))
                .build();
    }

    public static CombatEffectDefinition.Builder stealWeaponStrikeEffect(String id, boolean firstStrike) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CombatRange.CLOSE)
                        .firstStrike(firstStrike)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                return;
                            }
                            UUID weaponId = source.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (weaponId == null || !game.hasView(weaponId)) {
                                return;
                            }
                            UUID opponentId = combat.opposingMinionId(striker.id());
                            View opponent = game.getView(opponentId);
                            View weapon = game.getView(weaponId);
                            if (!weapon.isInPlay()
                                    || weapon.isContested()
                                    || !opponentId.equals(weapon.optionalId(Attributes.ATTACHED_TO).orElse(null))
                                    || weapon.optionalCard().flatMap(Card::weaponDefinition).isEmpty()) {
                                return;
                            }
                            UUID prevCtrlId = weapon.optionalId(Attributes.CONTROLLER).orElse(null);
                            UUID newCtrlId = striker.optionalId(Attributes.CONTROLLER).orElse(null);
                            opponent.detachView(weapon);
                            if (newCtrlId != null) {
                                weapon.set(Attributes.CONTROLLER, newCtrlId);
                            }
                            striker.attachView(weapon);
                            game.checkContest(weapon);
                            opponent.reconcile();
                            striker.reconcile();
                            if (prevCtrlId != null) {
                                game.view().player(prevCtrlId).reconcile();
                            }
                            if (newCtrlId != null && !newCtrlId.equals(prevCtrlId)) {
                                game.view().player(newCtrlId).reconcile();
                            }
                        })
                        .build());
    }

    public static boolean notPlayedImprovisedTacticsThisCombat(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .map(combat -> !combat.hasPlayedCombatCardInCombat(subject.id(), "100965"))
                .orElse(false);
    }

    public static void resolveImprovisedTacticsAusPressStep(
            Game game, CombatView combat, CombatEffectView effect) {
        effect.subject().ifPresent(subject -> {
            UUID controllerId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
            if (controllerId == null) {
                return;
            }
            PlayerView player = game.view().player(controllerId);
            if (player.isOusted()) {
                return;
            }
            List<CardView> library = player.library();
            if (!library.isEmpty()) {
                CardView drawn = library.getFirst();
                int nextHandIdx = player.hand().size();
                drawn.moveTo(Region.HAND);
                drawn.set(Attributes.INDEX, nextHandIdx);
                List<CardView> remaining = library.stream()
                        .filter(c -> !c.id().equals(drawn.id()))
                        .toList();
                for (int i = 0; i < remaining.size(); i++) {
                    remaining.get(i).set(Attributes.INDEX, i);
                }
                player.reconcile();
            }
            if (player.hand().size() > player.effectiveHandSize()) {
                player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                if (game.view().currentGameAction().isEmpty()) {
                    game.view().newGameAction(net.vekn.vtes.messages.ChooseGameAction.builder()
                            .gameId(game.id())
                            .playerId(player.id())
                            .actionId(StandardGameActions.FRAGMENT_DISCARD)
                            .subjectId(player.id())
                            .build());
                }
            }
        });
    }

    public static EntityChoiceArgument opposingEquipmentArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an equipment card on the opposing minion")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject()
                        .map(subject -> opposingCombatantEquipment(av.game(), subject))
                        .orElse(List.of()))
                .build();
    }

    public static CombatEffectDefinition.Builder destroyEquipmentStrikeEffect(String id, boolean withOneDamage) {
        StrikeDefinition.Builder strike = StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(CombatRange.CLOSE);
        if (withOneDamage) {
            strike.fixedDamage(1).damageType(DamageType.NORMAL);
        }
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(strike
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                return;
                            }
                            UUID equipId = source.optionalId(Attributes.TARGET_CARD).orElse(null);
                            UUID opponentId = combat.opposingMinionId(striker.id());
                            if (equipId != null && game.hasView(equipId)) {
                                View equip = game.getView(equipId);
                                if (equip.isInPlay()
                                        && !equip.isContested()
                                        && opponentId.equals(equip.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                    StandardGameActions.burnPermanentToAshHeap(game, equip);
                                }
                            }
                            if (withOneDamage) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(opponentId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId("100784")
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(1)
                                        .build());
                            }
                        })
                        .build());
    }

    public static CombatEffectDefinition.Builder breathOfTheDragonEffect(String id, int amount) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .fixedDamage(amount)
                        .damageType(DamageType.AGGRAVATED)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() != StrikeKind.DODGE) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId("100250")
                                        .damageType(DamageType.AGGRAVATED)
                                        .initialAmount(amount)
                                        .build());
                            }
                            if (combat.range() == CombatRange.CLOSE) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(striker.id())
                                        .sourceKind(DamageSourceKind.CARD)
                                        .sourceEntityId(source != null ? source.id() : striker.id())
                                        .sourceCardId("100250")
                                        .damageType(DamageType.AGGRAVATED)
                                        .initialAmount(amount)
                                        .build());
                            }
                        })
                        .build());
    }

    public static CombatEffectDefinition.Builder dodgeStrikeEffect(String id) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.DODGE)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build());
    }

    public static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
