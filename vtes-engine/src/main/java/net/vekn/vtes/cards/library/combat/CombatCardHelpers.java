package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared templates, predicates, and helpers for Combat library cards.
 */
public final class CombatCardHelpers {

    private CombatCardHelpers() {
    }

    static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);

    static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);



    static final Set<CombatRange> LONG_ONLY = Set.of(CombatRange.LONG);


    static void addBlood(View minion, int amount) {
        if (amount > 0) {
            minion.set(Attributes.BLOOD, minion.optionalInteger(Attributes.BLOOD, 0) + amount);
        }
    }

    static void adjustNewMinionPackets(CombatView combat, int beforeSize, UUID strikerId, int bonus) {
        if (bonus == 0) {
            return;
        }
        List<DamagePacket> after = combat.pendingDamagePackets();
        if (after.size() <= beforeSize) {
            return;
        }
        List<DamagePacket> updated = new ArrayList<>(after.size());
        boolean changed = false;
        for (int i = 0; i < after.size(); i++) {
            DamagePacket p = after.get(i);
            if (i >= beforeSize
                    && p.sourceKind() == DamageSourceKind.MINION
                    && strikerId.equals(p.sourceEntityId())
                    && !strikerId.equals(p.targetMinionId())
                    && p.initialAmount() > 0) {
                updated.add(p.withInitialAmount(Math.max(1, p.initialAmount() + bonus)));
                changed = true;
            } else {
                updated.add(p);
            }
        }
        if (changed) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(updated));
        }
    }

    static BiPredicate<Game, View> atRange(CombatRange range) {
        return (game, subject) -> game != null
                && game.view().currentCombat().map(c -> c.range() == range).orElse(false);
    }

    static BiPredicate<Game, View> atRange_Wave15(CombatRange range) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> c.range() == range)
                .orElse(false);
    }

    static BiPredicate<Game, View> atRange_Wave23(CombatRange range) {
        return (g, s) -> g.view().currentCombat().map(c -> c.range() == range).orElse(false);
    }

    static void attachCombatCardToTarget(
            Game game,
            View source,
            UUID targetId,
            java.util.function.Consumer<CardView> customizer) {
        if (source == null) {
            return;
        }
        View cardView = source.optionalId(Attributes.SOURCE_CARD)
                .flatMap(cid -> LibraryCardSupport.findView(game, cid))
                .orElse(source);
        if (cardView instanceof CardView card) {
            View target = game.getView(targetId);
            card.moveTo(Region.IN_PLAY);
            target.attachView(card);
            customizer.accept(card);
            card.syncProvidedGameActions();
            game.reconcile();
        }
    }

    static void attachCombatCardToTarget_Wave23(
            Game game, View source, UUID targetId, Consumer<CardView> customizer) {
        if (source == null) {
            return;
        }
        View cardView = source.optionalId(Attributes.SOURCE_CARD)
                .flatMap(cid -> findView_Wave23(game, cid))
                .orElse(source);
        if (cardView instanceof CardView card) {
            View target = game.getView(targetId);
            card.moveTo(Region.IN_PLAY);
            target.attachView(card);
            customizer.accept(card);
            card.syncProvidedGameActions();
            game.reconcile();
        }
    }

    static CombatEffectView attachCombatSubEffect(
            Game game, CombatView combat, String defId, CombatEffectDuration duration, UUID subjectId, int uses) {
        return attachCombatSubEffect(game, combat, defId, duration, subjectId, uses, null);
    }

    static CombatEffectView attachCombatSubEffect(
            Game game,
            CombatView combat,
            String defId,
            CombatEffectDuration duration,
            UUID subjectId,
            int uses,
            String cardId) {
        CombatEffectView.Builder builder = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(defId)
                .duration(duration)
                .usesRemaining(uses)
                .index(combat.nextEffectSequence())
                .subjectId(subjectId);
        if (cardId != null && !cardId.isBlank()) {
            builder.cardId(cardId);
        }
        CombatEffectView eff = builder.build();
        combat.reconcile();
        return eff;
    }

    static CombatEffectView attachCombatSubEffect_Wave9(
            Game game,
            CombatView combat,
            String defId,
            CombatEffectDuration duration,
            UUID subjectId,
            int usesRemaining) {
        CombatEffectView eff = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(defId)
                .duration(duration)
                .usesRemaining(usesRemaining)
                .index(combat.nextEffectSequence())
                .subjectId(subjectId)
                .build();
        combat.reconcile();
        return eff;
    }

    static CombatEffectDefinition.Builder attachOnStrikeEffect(
            String defId, int damage, String effectLevel, boolean burnIfMortal) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .fixedDamage(damage)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            if (damage > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(source != null
                                                ? source.optionalString(Attributes.CARD_ID).orElse(null)
                                                : null)
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(damage)
                                        .build());
                            }
                            if (burnIfMortal
                                    && (isSubtype(opp, "Mortal")
                                    || opp.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false))) {
                                combat.recordPendingRegionChange(
                                        new PendingRegionChange(oppId, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            } else {
                                View cardView = resolveCardFromStrikeSource(game, source);
                                if (cardView != null) {
                                    cardView.setEffectLevel(effectLevel);
                                    cardView.moveTo(Region.IN_PLAY);
                                    opp.attachView(cardView);
                                    cardView.syncProvidedGameActions();
                                    opp.reconcile();
                                    game.view().player(striker.controllerId()).reconcile();
                                    game.reconcile();
                                }
                            }
                        })
                        .build());
    }

    static GameActionDefinitionBuilder burnAttachedSelfAction(String cardId, String cardName, int stealth) {
        return GameActionDefinitionBuilder.create(cardId + ":burn_attached")
                .name(cardName + ": Burn Attached Card")
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            Optional<View> specificProvider = action.sourceCard()
                                    .filter(a -> a.isInPlay() && !a.isContested()
                                            && cardId.equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                            && a.attachedToId().map(actor.id()::equals).orElse(false));
                            if (specificProvider.isPresent()) {
                                StandardGameActions.burnPermanentToAshHeap(game, specificProvider.get());
                                return;
                            }
                            actor.attachedViews().stream()
                                    .filter(a -> a.isInPlay() && !a.isContested()
                                            && cardId.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .findFirst()
                                    .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }))
                .assignable(isMinion())
                .usable((game, provider, subject) -> game != null
                        && provider != null && provider.isInPlay() && !provider.isContested()
                        && subject != null && isReadyAndUnlocked().test(game, subject)
                        && provider.attachedToId().map(subject.id()::equals).orElse(false));
    }

    static CombatEffectDefinition.Builder burnAttachedStrikeEffect(
            String id, boolean firstStrike, boolean allowEquipment, boolean allowRetainer) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .firstStrike(firstStrike)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                return;
                            }
                            UUID targetId = source.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View target = game.getView(targetId);
                            boolean validType = (allowEquipment && isEquipmentView(target))
                                    || (allowRetainer && isRetainerView(target));
                            if (target.isInPlay()
                                    && !target.isContested()
                                    && oppId.equals(target.optionalId(Attributes.ATTACHED_TO).orElse(null))
                                    && validType) {
                                StandardGameActions.burnPermanentToAshHeap(game, target);
                            }
                        })
                        .build());
    }

    static void burnUpToBlood(View vampire, int amount) {
        int available = vampire.optionalInteger(Attributes.BLOOD, 0);
        int burn = Math.min(amount, available);
        if (burn > 0) {
            StandardGameActions.payBlood(vampire, burn);
        }
    }

    static void burnUpToBlood_Wave9(View vampire, int amount) {
        int current = vampire.optionalInteger(Attributes.BLOOD, 0);
        if (current > 0) {
            vampire.set(Attributes.BLOOD, Math.max(0, current - amount));
        }
    }

    static GameActionDefinitionBuilder cancelFrenzyOnSelfAction(BiPredicate<Game, View> assignable) {
        return LibraryCardSupport.reflexCancelFrenzyAction("abo", 0).assignable(assignable);
    }

    static GameActionDefinitionBuilder cancelOpposingGrappleAction(
            BiPredicate<Game, View> assignable,
            int bloodCost,
            java.util.function.BiConsumer<Game, GameActionView> extra) {
        return cancelOpposingGrappleAction(assignable, bloodCost, extra, true);
    }

    static GameActionDefinitionBuilder cancelOpposingGrappleAction(
            BiPredicate<Game, View> assignable,
            int bloodCost,
            java.util.function.BiConsumer<Game, GameActionView> extra,
            boolean costStillPaid) {
        BiPredicate<Game, View> usable = allOf(isReady(), opposingPlayingGrapple());
        if (bloodCost > 0) {
            usable = allOf(usable, hasRawBlood(bloodCost));
        }
        return GameActionDefinitionBuilder.create()
                .combat()
                .reflex()
                .assignable(assignable)
                .usable(usable)
                .usable(StandardGameActions.handProviderUsable())
                .evaluate((game, av) -> {
                    if (bloodCost > 0) {
                        av.subject().ifPresent(s -> StandardGameActions.payBlood(s, bloodCost));
                    }
                    if (extra != null) {
                        extra.accept(game, av);
                    }
                    if (costStillPaid && av.parent() != null) {
                        av.parent().set(Attributes.COST_STILL_PAID, true);
                    }
                    av.cancelParent();
                });
    }

    static int capacityOf(View v) {
        return v != null ? v.integerValue(Attributes.CAPACITY, 0).value() : 0;
    }

    static int capacityOf_Wave23(View minion) {
        return minion.integerValue(Attributes.CAPACITY, 0).value();
    }

    static int circleOf(View minion) {
        return minion.optionalCard()
                .map(c -> {
                    String g = c.get(Card.GROUP);
                    try {
                        return g != null ? Integer.parseInt(g.trim()) : -1;
                    } catch (NumberFormatException ignored) {
                        return -1;
                    }
                })
                .orElse(-1);
    }

    static int circleOf_Wave23(View minion) {
        return minion.optionalCard().map(c -> {
            String g = c.get(Card.GROUP);
            try {
                return g != null ? Integer.parseInt(g.trim()) : -1;
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }).orElse(-1);
    }

    static CardBuilder combatCard(String id, String name, String disciplines, int bloodCost) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder b = CardBuilder.create(id).name(name).type(CardTypes.COMBAT);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        return b;
    }

    static CardBuilder combatCard(
            String id, String name, String disciplines, Clan clan, int bloodCost,
            boolean frenzy, boolean reflex, boolean burnOption) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(CardTypes.COMBAT);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (clan != null) {
            b.clan(clan);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (frenzy) {
            b.frenzy();
        }
        if (reflex) {
            b.reflex();
        }
        if (burnOption) {
            b.burnOption();
        }
        return b;
    }

    static CardBuilder combatCard_Wave19(
            String id,
            String name,
            String disciplines,
            Clan clan,
            int bloodCost,
            boolean reflex,
            boolean frenzy,
            boolean burnOption) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(CardTypes.COMBAT);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (clan != null) {
            b.clan(clan);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (reflex) {
            b.reflex();
        }
        if (frenzy) {
            b.frenzy();
        }
        if (burnOption) {
            b.burnOption();
        }
        return b;
    }

    static CardBuilder combatCard(
            String id,
            String name,
            String disciplines,
            Clan clan,
            int bloodCost,
            boolean burnOption) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(CardTypes.COMBAT);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (clan != null) {
            b.clan(clan);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (burnOption) {
            b.burnOption();
        }
        return b;
    }

    static CardBuilder combatCard_Wave9(String id, String name, String disciplines, int bloodCost) {
        CardBuilder builder = CardBuilder.create(id).name(name).type(CardTypes.COMBAT);
        if (disciplines != null && !disciplines.isBlank()) {
            builder.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            builder.bloodCost(bloodCost);
        }
        return builder;
    }

    static List<CardView> combatCardsInAshHeap(PlayerView player) {
        return player.ashHeap().stream()
                .filter(c -> c.optionalCard().map(cd -> cd.get(Card.TYPE) != null
                        && cd.get(Card.TYPE).contains(CardTypes.COMBAT)).orElse(false))
                .toList();
    }

    static Optional<GameActionView> currentOpposingGameAction(Game game, View subject) {
        if (game == null || subject == null || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            return Optional.empty();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return Optional.empty();
        }
        UUID oppId = combat.opposingMinionId(subject.id());
        return game.view().currentGameAction()
                .filter(ga -> ga.subjectId().map(oppId::equals).orElse(false));
    }

    static GameActionDefinitionBuilder discOption(
            CombatEffectDefinition.Builder effect,
            String disc,
            boolean superior,
            int bloodCost,
            BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .combat(effect)
                .assignable(superior ? vampireWithSuperior(disc) : vampireWith(disc))
                .usable(StandardGameActions.handProviderUsable());
        if (bloodCost > 0 && extraUsable != null) {
            b.usable(allOf(canPayBlood(bloodCost), extraUsable));
        } else if (bloodCost > 0) {
            b.usable(canPayBlood(bloodCost));
        } else if (extraUsable != null) {
            b.usable(extraUsable);
        }
        return b;
    }

    static GameActionDefinitionBuilder discOption_Wave15(
            CombatEffectDefinition.Builder effectBuilder,
            String disc,
            boolean superior,
            int bloodCost,
            BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .combat(effectBuilder)
                .assignable(superior ? vampireWithSuperior(disc) : vampireWith(disc))
                .usable(StandardGameActions.handProviderUsable());
        if (bloodCost > 0 && extraUsable != null) {
            b.usable(allOf(canPayBlood(bloodCost), extraUsable));
        } else if (bloodCost > 0) {
            b.usable(canPayBlood(bloodCost));
        } else if (extraUsable != null) {
            b.usable(extraUsable);
        }
        return b;
    }

    static CombatEffectDefinition.Builder dodgeEffect(
            String id,
            Set<CombatRange> ranges,
            boolean withManeuver,
            PressDirection pressDir,
            boolean withLimitedAdditionalStrike) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.DODGE)
                        .allowedRanges(ranges)
                        .build());
        if (withManeuver || pressDir != null) {
            b.duration(CombatEffectDuration.ROUND);
            List<CombatStep> steps = new ArrayList<>();
            if (withManeuver) {
                steps.add(CombatStep.DETERMINE_RANGE);
                b.maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
            }
            steps.add(CombatStep.CHOOSE_STRIKES);
            if (pressDir != null) {
                b.pressGrant(PressGrant.builder("press")
                        .direction(pressDir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
            }
            if (withLimitedAdditionalStrike) {
                b.limitedAdditionalStrike(true)
                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(s -> {
                            if (combat.canGainLimitedAdditionalStrike(s.id())) {
                                combat.addLimitedAdditionalStrike(s.id());
                            }
                        }));
            }
            b.usableSteps(steps.toArray(CombatStep[]::new));
        } else {
            b.duration(CombatEffectDuration.STRIKE)
                    .usableSteps(CombatStep.CHOOSE_STRIKES)
                    .initialUses(1);
            if (withLimitedAdditionalStrike) {
                b.limitedAdditionalStrike(true)
                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(s -> {
                            if (combat.canGainLimitedAdditionalStrike(s.id())) {
                                combat.addLimitedAdditionalStrike(s.id());
                            }
                        }));
            }
        }
        return b;
    }

    static CombatEffectDefinition.Builder dodgeEffect(String id, Set<CombatRange> ranges) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                        .allowedRanges(ranges)
                        .build());
    }

    static Optional<View> findSameCircleCombatant(Game game, View subject) {
        return game.view().currentCombat().flatMap(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                .filter(m -> !m.id().equals(subject.id())
                        && Objects.equals(m.controllerId(), subject.controllerId())
                        && hasClan(Clan.BLOOD_BROTHER).test(game, m)
                        && net.vekn.vtes.effects.ActionModifier.sameBloodBrotherCircleForSanguinus(subject, m))
                .findFirst());
    }

    static boolean isGunWeaponView(View v) {
        if (v == null || !v.isInPlay() || v.isContested()
                || v.optionalBoolean(Attributes.AMMO_FORBIDDEN, false)) {
            return false;
        }
        return v.optionalCard()
                .filter(c -> !Boolean.parseBoolean(c.get(Attributes.NOT_GUN)))
                .filter(c -> !Boolean.parseBoolean(c.get(Attributes.AMMO_FORBIDDEN)))
                .flatMap(Card::weaponDefinition)
                .map(wd -> wd.weaponType() == WeaponDefinition.WeaponType.RANGED)
                .orElse(false);
    }

    static Optional<View> findSubjectGun(Game game, CombatView combat, UUID subjectId) {
        return combat.declaredStrike(subjectId)
                .filter(ds -> ds.kind() == StrikeKind.WEAPON_STRIKE)
                .flatMap(DeclaredStrike::optionalWeaponCardId)
                .flatMap(wid -> LibraryCardSupport.findView(game, wid))
                .filter(CombatCardHelpers::isGunWeaponView);
    }

    static Optional<View> findUnlockedAye(View subject) {
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && "100120".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && !v.optionalBoolean(Attributes.LOCKED, false))
                .findFirst();
    }

    static Optional<View> findView(Game game, UUID id) {
        Objects.requireNonNull(game, "game is null");
        return id == null ? Optional.empty() : Optional.of(game.getView(id));
    }

    static Optional<View> findView_Wave23(Game game, UUID id) {
        Objects.requireNonNull(game, "game is null");
        return id == null ? Optional.empty() : Optional.of(game.getView(id));
    }

    static StrikeDefinition.StrikeResolver fixedDamageResolver(
            int amount, DamageType damageType, boolean undodgeable, boolean unpreventable) {
        return (game, combat, striker, source, declared, opposing) -> {
            if (!undodgeable && opposing.kind() == StrikeKind.DODGE) {
                return;
            }
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(combat.opposingMinionId(striker.id()))
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(striker.id())
                    .sourceCardId(source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null)
                    .damageType(damageType)
                    .initialAmount(amount)
                    .unpreventable(unpreventable)
                    .build());
        };
    }

    static CombatEffectDefinition fixedRangedStrike(
            String defId, String cardId, int dmg, DamageType damageType, boolean unpreventable) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
                        .fixedDamage(dmg)
                        .damageType(damageType)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(cardId)
                                    .damageType(damageType)
                                    .initialAmount(dmg)
                                    .unpreventable(unpreventable)
                                    .build());
                        })
                        .build())
                .build();
    }

    static CombatEffectDefinition.Builder fixedStrike(
            String id, int dmg, DamageType type, Set<CombatRange> ranges, boolean unpreventable) {
        return fixedStrike(id, null, dmg, type, ranges, unpreventable, null);
    }

    static CombatEffectDefinition.Builder fixedStrike(
            String id,
            String cardId,
            int dmg,
            DamageType type,
            Set<CombatRange> ranges,
            boolean unpreventable,
            String onlyPreventableByDisciplines) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(ranges)
                        .fixedDamage(dmg)
                        .damageType(type)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() != StrikeKind.DODGE && dmg > 0) {
                                String resolvedCardId = cardId != null
                                        ? cardId
                                        : (source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null);
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(resolvedCardId)
                                        .damageType(type)
                                        .initialAmount(dmg)
                                        .unpreventable(unpreventable)
                                        .onlyPreventableByDisciplines(onlyPreventableByDisciplines)
                                        .build());
                            }
                        })
                        .build());
    }

    static CombatEffectDefinition.Builder fixedStrikeEffect(
            String id,
            int baseAmount,
            DamageType damageType,
            Set<CombatRange> ranges,
            boolean unpreventable,
            boolean withManeuver,
            PressDirection pressDir,
            boolean plusOneVsAlly) {
        StrikeDefinition strike = StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(ranges)
                .fixedDamage(baseAmount)
                .damageType(damageType)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    UUID targetId = combat.opposingMinionId(striker.id());
                    View target = game.getView(targetId);
                    int amount = baseAmount + (plusOneVsAlly && target != null && isAlly().test(game, target) ? 1 : 0);
                    if (amount > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(targetId)
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null)
                                .damageType(damageType)
                                .initialAmount(amount)
                                .unpreventable(unpreventable)
                                .build());
                    }
                })
                .build();
        return wrapStrikeWithOptionalGrants(id, strike, withManeuver, pressDir);
    }

    static CombatEffectDefinition.Builder fixedStrikeEffect(
            String id,
            int amount,
            DamageType damageType,
            Set<CombatRange> ranges,
            boolean undodgeable,
            boolean firstStrike,
            boolean unpreventable) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(ranges)
                        .fixedDamage(amount)
                        .damageType(damageType)
                        .undodgeable(undodgeable)
                        .firstStrike(firstStrike)
                        .resolver(fixedDamageResolver(amount, damageType, undodgeable, unpreventable))
                        .build());
    }

    static CombatEffectDefinition.Builder handBonusStrikeEffect(String id, int bonus) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                        id, bonus, DamageType.NORMAL, false, false, false));
    }

    static CombatEffectDefinition.Builder handOrMeleeBonusStrikeEffect(String id, int bonusDamage) {
        return handOrMeleeStrikeEffect(id, bonusDamage, bonusDamage, false, null);
    }

    /**
     * Builds a combat strike effect usable as either a hand strike or a melee weapon strike.
     *
     * @param id          combat effect definition identifier
     * @param handBonus   bonus damage on a hand strike
     * @param meleeBonus  bonus damage on a melee weapon strike
     * @param undodgeable {@code true} if the strike cannot be dodged
     * @param pressDir    optional press direction granted alongside the strike, or {@code null}
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder handOrMeleeStrikeEffect(
            String id,
            int handBonus,
            int meleeBonus,
            boolean undodgeable,
            PressDirection pressDir) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id)
                .duration(pressDir != null ? CombatEffectDuration.ROUND : CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(pressDir != null ? -1 : 1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.HAND_STRIKE)
                        .allowedRanges(CLOSE_ONLY)
                        .bonusDamage(handBonus)
                        .damageType(DamageType.NORMAL)
                        .undodgeable(undodgeable)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            DeclaredStrike effectiveOpp = undodgeable ? DeclaredStrike.none() : opposing;
                            UUID weaponId = source != null
                                    ? source.optionalId(Attributes.TARGET_CARD).orElse(null)
                                    : null;
                            if (weaponId != null && !combat.isWeaponForbidden(striker.id())
                                    && game.hasView(weaponId)) {
                                View weaponView = game.getView(weaponId);
                                if (weaponView.isInPlay() && !weaponView.isContested()
                                        && !weaponView.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                                        && striker.id().equals(weaponView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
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
                                            combat.addLimitedAdditionalStrikes(striker.id(), weaponDef.limitedAdditionalStrikes());
                                        }
                                        if (combat.strikePass() == 0 && weaponDef.limitedAdditionalStrikeWithSelf()
                                                && combat.canGainLimitedAdditionalStrike(striker.id())) {
                                            combat.addLimitedAdditionalStrike(striker.id());
                                            combat.set(combat.isActingMinion(striker.id())
                                                    ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                                                    : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON, weaponId);
                                        }
                                        List<DamagePacket> snapshot = combat.pendingDamagePackets();
                                        DeclaredStrike weaponOpp = (effectiveOpp.kind() == StrikeKind.DODGE
                                                && net.vekn.vtes.effects.CombatModifier.isWeaponStrikeUndodgeable(
                                                game, combat, striker, weaponDef))
                                                ? DeclaredStrike.none()
                                                : effectiveOpp;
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
                                            boolean cleaveEnhanced = weaponView.optionalBoolean(Attributes.CLEAVE_ENHANCED_WEAPON, false);
                                            int totalMeleeBonus = meleeBonus
                                                    + net.vekn.vtes.effects.CombatModifier.weaponStrikeDamageBonus(
                                                    game, combat, striker, weaponView, weaponDef)
                                                    + combat.aggravatedMeleeWeaponBonus(striker.id(), weaponId)
                                                    + (cleaveEnhanced ? 1 : 0);
                                            List<DamagePacket> after = new ArrayList<>(combat.pendingDamagePackets());
                                            boolean changed = false;
                                            for (int i = snapshot.size(); i < after.size(); i++) {
                                                DamagePacket p = after.get(i);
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
                                                if (upd != p) {
                                                    after.set(i, upd);
                                                    changed = true;
                                                }
                                            }
                                            if (changed) {
                                                combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
                                            }
                                            adjustNewMinionPackets(combat, snapshot.size(), striker.id(), totalMeleeBonus);
                                        }
                                        combat.consumeFiniteAggravatedStrikeEffects(striker.id(), false, weaponId);
                                        return;
                                    }
                                }
                            }
                            if (!undodgeable && opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            int total = Math.max(0, combat.effectiveStrength(striker.id())
                                    + combat.handStrikeDamageBonus(striker.id()) + handBonus);
                            if (total > 0) {
                                String cardId = source != null
                                        ? source.optionalString(Attributes.CARD_ID).orElse(null)
                                        : null;
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(cardId)
                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                        .initialAmount(total)
                                        .fromHandStrike(true)
                                        .build());
                            }
                        })
                        .build());
        if (pressDir != null) {
            b.pressGrant(PressGrant.builder("press")
                    .direction(pressDir)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b;
    }

    static StrikeDefinition handStrikeDefinition(String defId, String cardId, int bonusDamage) {
        return StrikeDefinition.builder(defId, StrikeKind.HAND_STRIKE)
                .allowedRanges(CLOSE_ONLY)
                .bonusDamage(bonusDamage)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                            + combat.handStrikeDamageBonus(striker.id()) + bonusDamage);
                    if (dmg > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(cardId)
                                .damageType(combat.handStrikeDamageType(striker.id()))
                                .initialAmount(dmg)
                                .build());
                    }
                })
                .build();
    }

    static boolean hasAttachedCard(View host, String cardId) {
        return host.attachedViews().stream()
                .anyMatch(att -> att.isInPlay() && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    static BiPredicate<Game, View> hasFlight() {
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            DisciplineLevel level = subject.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value();
            return level != null && level != DisciplineLevel.NONE;
        };
    }

    static BiPredicate<Game, View> hasUnusedAmmoGun() {
        return (game, subject) -> game.view().currentCombat()
                .flatMap(c -> findSubjectGun(game, c, subject.id())
                        .filter(g -> !c.hasCombatUsedAction("ammo:" + g.id())))
                .isPresent();
    }

    static boolean isBeingDiablerizedInAction(Game game, View subject) {
        if (game == null || subject == null || !subject.isInPlay() || subject.isContested()) {
            return false;
        }
        if (game.view().currentReferendum().isPresent()) {
            return false;
        }
        return game.view().currentAction()
                .filter(a -> a.actionKind() == ActionKind.DIABLERIE
                        || StandardGameActions.DIABLERIE.equals(a.actionDefinitionId()))
                .filter(a -> a.targetMinionId().map(subject.id()::equals).orElse(false))
                .isPresent();
    }

    static BiPredicate<Game, View> isBlockingCombatant() {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .map(c -> c.isDefendingMinion(subject.id()))
                .orElse(false)
                && game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .map(b -> subject.id().equals(b.id()))
                .orElse(false);
    }

    static BiPredicate<Game, View> isCombatRound(int round) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> c.round() == round)
                .orElse(false);
    }

    static BiPredicate<Game, View> isCombatRound_Wave9(int expectedRound) {
        return (game, subject) -> game != null
                && game.view().currentCombat().map(c -> c.round() == expectedRound).orElse(false);
    }

    static boolean isEquipmentView(View v) {
        if (v == null) {
            return false;
        }
        if (v.isInPlay()
                && (v.optionalBoolean(Attributes.ACTS_AS_EQUIPMENT_IN_PLAY, false)
                || v.optionalBoolean(Attributes.MOLOTOV_IS_EQUIPMENT, false)
                || "101235".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                || "102169".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                || "102208".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
            return true;
        }
        return v.optionalCard()
                .map(c -> c.get(Card.TYPE))
                .map(t -> t != null && t.contains("Equipment"))
                .orElse(false);
    }

    static boolean isRetainerView(View v) {
        return v.optionalCard()
                .map(c -> c.get(Card.TYPE))
                .map(t -> t != null && t.contains("Retainer"))
                .orElse(false);
    }

    static boolean isSubtype(View v, String subtype) {
        return v != null && v.optionalCard()
                .map(c -> c.hasSubtype(subtype))
                .orElse(false);
    }

    static CombatEffectDefinition.Builder maneuverEffect(String id, CombatRangeDirection dir) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DETERMINE_RANGE)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(dir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
    }

    static BiPredicate<Game, View> notUsedThisCombat(String key) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> !c.hasCombatUsedAction(subject.id() + ":" + key))
                .orElse(true);
    }

    static BiPredicate<Game, View> notUsedThisCombat_Wave9(String cardId) {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .map(c -> !c.hasCombatUsedAction(subject.id() + ":" + cardId))
                .orElse(false);
    }

    static BiPredicate<Game, View> notUsedThisRound(String key) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> !c.hasRoundUsedAction(subject.id() + ":" + key))
                .orElse(true);
    }

    static BiPredicate<Game, View> notUsedThisRound_Wave9(String cardId) {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .map(c -> !c.hasRoundUsedAction(subject.id() + ":" + cardId))
                .orElse(false);
    }

    static BiPredicate<Game, View> oncePerCombat(String key) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> !c.hasCombatUsedAction(subject.id() + ":" + key))
                .orElse(false);
    }

    static BiPredicate<Game, View> oncePerCombat_Wave23(String key) {
        return (g, s) -> g.view().currentCombat()
                .map(c -> !c.hasCombatUsedAction(s.id() + ":" + key)).orElse(false);
    }

    static BiPredicate<Game, View> oncePerRound(String key) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> !c.hasRoundUsedAction(subject.id() + ":" + key))
                .orElse(false);
    }

    static BiPredicate<Game, View> oncePerRound_Wave23(String key) {
        return (g, s) -> g.view().currentCombat()
                .map(c -> !c.hasRoundUsedAction(s.id() + ":" + key)).orElse(false);
    }

    static Optional<View> opposingCombatant(Game game, View subject) {
        if (game == null || subject == null) {
            return Optional.empty();
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> game.getView(c.opposingMinionId(subject.id())));
    }

    static Optional<View> opposingCombatant_Wave23(Game game, View subject) {
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> game.getView(c.opposingMinionId(subject.id())));
    }

    static EntityChoiceArgument opposingEquipmentArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an equipment card on the opposing minion")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject().flatMap(s -> opposingCombatant(av.game(), s))
                        .map(opp -> opp.attachedViews().stream()
                                .filter(v -> v.isInPlay() && !v.isContested() && isEquipmentView(v))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    static BiPredicate<Game, View> opposingHasEquipment() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> opp.attachedViews().stream()
                        .anyMatch(v -> v.isInPlay() && !v.isContested() && isEquipmentView(v)))
                .orElse(false);
    }

    static BiPredicate<Game, View> opposingIsVampire() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isVampire().test(game, opp))
                .orElse(false);
    }

    static BiPredicate<Game, View> opposingPlayingGrapple() {
        return (game, subject) -> currentOpposingGameAction(game, subject)
                .flatMap(GameActionView::provider)
                .flatMap(View::optionalCard)
                .map(Card::isGrapple)
                .orElse(false);
    }

    static BiPredicate<Game, View> opposingPlayingStrikeCard() {
        return (game, subject) -> game != null
                && game.view().currentCombat()
                .map(c -> c.step() == CombatStep.CHOOSE_STRIKES)
                .orElse(false)
                && currentOpposingGameAction(game, subject)
                .filter(ga -> ga.provider().flatMap(View::optionalCard).isPresent())
                .filter(ga -> ga.definition().combatEffectDefinition()
                        .filter(eff -> eff.strikeDefinition().isPresent()
                                && eff.usableSteps().contains(CombatStep.CHOOSE_STRIKES))
                        .isPresent())
                .isPresent();
    }

    static EntityChoiceArgument optionalMeleeWeaponArgument() {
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

    static CombatEffectDefinition.Builder perRoundPreventEffect(
            String id, int amount, boolean strikeOnly) {
        DamagePreventionSpec.Builder spec = DamagePreventionSpec.builder("prevent")
                .amount(amount)
                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                .usage(CombatGrantUsage.ONCE_PER_ROUND);
        if (strikeOnly) {
            spec.allowedSources(DamageSourceKind.MINION);
        } else {
            spec.allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD);
        }
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE, CombatStep.BEFORE_STRIKES,
                        CombatStep.DAMAGE_RESOLUTION, CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS)
                .preventionSpec(spec.build());
    }

    static CombatEffectDefinition.Builder pressEffect(String id, PressDirection dir) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.PRESS)
                .pressGrant(PressGrant.builder("press")
                        .direction(dir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
    }

    static void preventDamageTo(CombatView combat, UUID targetId, int maxAmount) {
        preventDamageTo(combat, targetId, maxAmount, false, false, Set.of());
    }

    static void preventDamageTo(
            CombatView combat,
            UUID targetId,
            int maxAmount,
            boolean strikeOnly,
            boolean isFortitude,
            Set<String> sourceDiscs) {
        int remainingBudget = maxAmount;
        for (DamagePacket p : combat.pendingDamagePackets()) {
            if (remainingBudget <= 0) {
                break;
            }
            if (targetId.equals(p.targetMinionId())
                    && p.remaining() > 0
                    && !p.unpreventable()
                    && (!strikeOnly || p.sourceKind() == DamageSourceKind.MINION)
                    && (!isFortitude || !p.fortitudeUnpreventable())
                    && p.allowsPreventionByDisciplines(sourceDiscs)) {
                int prev = Math.min(remainingBudget, p.remaining());
                combat.applyExternalPrevention(p.packetId(), prev);
                if (remainingBudget != Integer.MAX_VALUE) {
                    remainingBudget -= prev;
                }
            }
        }
    }

    static CombatEffectDefinition.Builder preventEffect(
            String id, int amount, boolean allowAggravated, boolean strikeOnly) {
        DamagePreventionSpec.Builder spec = DamagePreventionSpec.builder("prevent")
                .amount(amount)
                .usage(CombatGrantUsage.SINGLE_USE);
        if (allowAggravated) {
            spec.allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED);
        } else {
            spec.allowedTypes(DamageType.NORMAL);
        }
        if (strikeOnly) {
            spec.allowedSources(DamageSourceKind.MINION);
        } else {
            spec.allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD);
        }
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .preventionSpec(spec.build());
    }

    static GameActionDefinitionBuilder reflexCancelFrenzy(String disc, int bloodCost) {
        return LibraryCardSupport.reflexCancelFrenzyAction(disc, bloodCost);
    }

    static View resolveCardFromStrikeSource(Game game, View source) {
        if (source == null) {
            return null;
        }
        return source.optionalId(Attributes.SOURCE_CARD)
                .flatMap(cid -> findView(game, cid))
                .orElse(source);
    }

    static List<View> retainersOf(View host) {
        return host.attachedViews().stream()
                .filter(a -> a.isInPlay() && !a.isContested()
                        && a.optionalCard().map(c -> CardTypes.RETAINER.equalsIgnoreCase(c.get(Card.TYPE))).orElse(false))
                .toList();
    }

    static BiPredicate<Game, View> roundAtLeast(int minRound) {
        return (game, subject) -> game != null
                && game.view().currentCombat().map(c -> c.round() >= minRound).orElse(false);
    }

    static BiPredicate<Game, View> roundAtLeast_Wave15(int minRound) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> c.round() >= minRound)
                .orElse(false);
    }

    static CombatEffectDefinition.Builder sceContinueActionEffect(
            String id, Set<CombatRange> ranges, boolean allowBleed, boolean allowPolitical) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.COMBAT_ENDS)
                        .allowedRanges(ranges)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (!combat.isActingMinion(striker.id())) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.outcome().filter(o -> o == ActionOutcome.BLOCKED).isEmpty()) {
                                return;
                            }
                            boolean isBleed = action.definition().actionKind() == ActionKind.BLEED;
                            boolean isPolitical = action.definition().actionKind() == ActionKind.POLITICAL
                                    || action.definition().referendumDefinitionId().isPresent();
                            if ((!isBleed || allowBleed) && (!isPolitical || allowPolitical)) {
                                combat.setContinueActionAfterCombat(true);
                            }
                        })
                        .build());
    }

    static CombatEffectDefinition.Builder sceEffect(
            String id, boolean continueIfBlocked, boolean unlockSelf, boolean unlockOpponent) {
        StrikeDefinition.Builder strike = StrikeDefinition.builder(id, StrikeKind.COMBAT_ENDS)
                .allowedRanges(BOTH_RANGES);
        if (continueIfBlocked || unlockSelf || unlockOpponent) {
            strike.resolver((game, combat, striker, source, declared, opposing) -> {
                if (continueIfBlocked && striker != null) {
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action != null
                            && striker.id().equals(action.actingMinionId())
                            && action.outcome().filter(o -> o == ActionOutcome.BLOCKED).isPresent()) {
                        combat.setContinueActionAfterCombat(true);
                    }
                }
                if (unlockSelf && striker != null) {
                    striker.set(Attributes.LOCKED, false);
                }
                if (unlockOpponent && striker != null) {
                    View opp = game.getView(combat.opposingMinionId(striker.id()));
                    if (opp != null) {
                        opp.set(Attributes.LOCKED, false);
                    }
                }
            });
        }
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(strike.build());
    }

    static CombatEffectDefinition.Builder sceEffect(String id, Set<CombatRange> ranges) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(id + ":sce", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(ranges)
                        .build());
    }

    static CombatEffectDefinition.Builder sceEffect(
            String id, Set<CombatRange> ranges, boolean continueAction) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.COMBAT_ENDS)
                        .allowedRanges(ranges)
                        .continueActionAfterCombat(continueAction)
                        .build());
    }

    static CombatEffectDefinition.Builder sceWithPostCombatDamage(
            String id,
            Set<CombatRange> ranges,
            int postCombatDamage,
            boolean requireCloseForDamage,
            boolean burnOneToUnlock) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.COMBAT_ENDS)
                        .allowedRanges(ranges)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (burnOneToUnlock) {
                                StandardGameActions.payBlood(striker, 1);
                                striker.set(Attributes.LOCKED, false);
                            }
                            boolean dealDmg = opposing.kind() != StrikeKind.DODGE
                                    && (!requireCloseForDamage || combat.range() == CombatRange.CLOSE);
                            if (source != null) {
                                source.set(Attributes.COUNTERS, dealDmg ? postCombatDamage : 0);
                            }
                        })
                        .build())
                .onCombatEnd((game, combat, eff) -> {
                    int dmg = eff.optionalInteger(Attributes.COUNTERS, 0);
                    if (dmg > 0
                            && game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isEmpty()
                            && game.view().optionalId(Attributes.QUEUED_COMBAT_PARENT_ACTION).isEmpty()) {
                        eff.subjectId().ifPresent(subId ->
                                combat.applyPostCombatUnpreventableDamage(combat.opposingMinionId(subId), dmg));
                    }
                });
    }

    static BiPredicate<Game, View> selfReadyAndOpponentNotReady() {
        return (game, subject) -> game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> {
                    boolean selfReady = isReady().test(game, subject) && c.pendingRegionChange(subject.id()).isEmpty();
                    UUID oppId = c.opposingMinionId(subject.id());
                    View opp = game.getView(oppId);
                    boolean oppNotReady = !isReady().test(game, opp) || c.pendingRegionChange(oppId).isPresent();
                    return selfReady && oppNotReady;
                })
                .orElse(false);
    }

    static CombatEffectDefinition.Builder setRangeEffect(
            String id, CombatRange targetRange, int extraBloodBurn, PressDirection pressDir) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, e) -> e.subject().ifPresent(s -> {
                    if (extraBloodBurn > 0) {
                        StandardGameActions.payBlood(s, extraBloodBurn);
                    }
                    combat.setRangeBeforeDetermine(s.id(), targetRange, null);
                }));
        if (pressDir != null) {
            b.pressGrant(PressGrant.builder("press")
                    .direction(pressDir)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b;
    }

    static CombatEffectDefinition.Builder stealBloodEffect(
            String id, int amount, Set<CombatRange> ranges, boolean includeAllyLife) {
        StrikeDefinition strike = StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(ranges)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    View opp = game.getView(combat.opposingMinionId(striker.id()));
                    if (opp == null) {
                        return;
                    }
                    int effectiveAmount = amount + net.vekn.vtes.effects.CombatModifier.stealBloodStrikeBonus(
                            game, striker, source, id);
                    boolean oppIsImbued = isImbued().test(game, opp);
                    boolean oppIsMortalTrick = opp.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
                    boolean oppIsAlly = isAlly().test(game, opp);
                    boolean simultaneous = combat.optionalBoolean(Attributes.IN_SIMULTANEOUS_STRIKE_SUBPHASE, false);
                    if (oppIsMortalTrick) {
                        if (!includeAllyLife) {
                            return;
                        }
                        int available = opp.optionalInteger(Attributes.BLOOD, 0);
                        int stolen = Math.min(effectiveAmount, available);
                        if (stolen > 0) {
                            if (simultaneous) {
                                combat.queueSimultaneousStealBlood(striker.id(), opp.id(), stolen, "MORTAL_ALLY");
                            } else {
                                int remaining = available - stolen;
                                opp.set(Attributes.BLOOD, remaining);
                                StandardGameActions.gainBloodCapped(striker, stolen);
                                if (remaining <= 0) {
                                    combat.recordPendingRegionChange(new PendingRegionChange(
                                            opp.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                                }
                            }
                        }
                    } else if (oppIsAlly || oppIsImbued) {
                        if (!includeAllyLife) {
                            return;
                        }
                        int available = opp.optionalInteger(Attributes.LIFE, 0);
                        int stolen = Math.min(effectiveAmount, available);
                        if (stolen > 0) {
                            if (simultaneous) {
                                combat.queueSimultaneousStealBlood(
                                        striker.id(), opp.id(), stolen, oppIsImbued ? "IMBUED" : "ALLY");
                            } else {
                                int remaining = available - stolen;
                                opp.set(Attributes.LIFE, remaining);
                                StandardGameActions.gainBloodCapped(striker, stolen);
                                if (remaining <= 0) {
                                    Region dest = oppIsImbued ? Region.INCAPACITATED : Region.ASH_HEAP;
                                    combat.recordPendingRegionChange(new PendingRegionChange(
                                            opp.id(), dest, RegionChangeCause.ZERO_LIFE));
                                }
                            }
                        }
                    } else {
                        int available = opp.optionalInteger(Attributes.BLOOD, 0);
                        int stolen = Math.min(effectiveAmount, available);
                        if (stolen > 0) {
                            if (simultaneous) {
                                combat.queueSimultaneousStealBlood(striker.id(), opp.id(), stolen, "VAMPIRE");
                            } else {
                                StandardGameActions.payBlood(opp, stolen);
                                StandardGameActions.gainBloodCapped(striker, stolen);
                                combat.recordOathEligiblePair(striker.id(), opp.id());
                            }
                        }
                    }
                })
                .build();
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(strike);
    }

    static CombatEffectDefinition.Builder strengthRangedStrikeEffect(
            String id, int bonusDamage, boolean undodgeable, boolean withManeuver, PressDirection pressDir) {
        StrikeDefinition strike = StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(BOTH_RANGES)
                .bonusDamage(bonusDamage)
                .damageType(DamageType.NORMAL)
                .undodgeable(undodgeable)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (!undodgeable && opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + bonusDamage);
                    if (amount > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(amount)
                                .build());
                    }
                })
                .build();
        return wrapStrikeWithOptionalGrants(id, strike, withManeuver, pressDir);
    }

    static void upgradeWeaponPackets(
            CombatView combat, UUID weaponId, int delta, DamageType overrideType) {
        List<DamagePacket> existing = combat.pendingDamagePackets();
        List<DamagePacket> rebuilt = new ArrayList<>(existing.size());
        boolean changed = false;
        for (DamagePacket p : existing) {
            if ((weaponId.equals(p.weaponEntityId()) || weaponId.equals(p.sourceEntityId()))
                    && p.initialAmount() > 0) {
                int newAmt = Math.max(0, p.initialAmount() + delta);
                if (newAmt <= 0) {
                    changed = true;
                    continue;
                }
                DamageType newType = overrideType != null ? overrideType : p.damageType();
                DamagePacket updated = p.withDamageType(newType);
                if (newAmt != updated.initialAmount()) {
                    updated = updated.withInitialAmount(newAmt);
                }
                if (updated != p) {
                    changed = true;
                }
                rebuilt.add(updated);
            } else {
                rebuilt.add(p);
            }
        }
        if (changed) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(rebuilt));
        }
    }

    static List<View> weaponsOf(View host) {
        return host.attachedViews().stream()
                .filter(a -> a.isInPlay() && !a.isContested()
                        && a.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .toList();
    }

    static List<View> weaponsOn(View subject) {
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && v.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .toList();
    }

    static CombatEffectDefinition.Builder wrapStrikeWithOptionalGrants(
            String id, StrikeDefinition strike, boolean withManeuver, PressDirection pressDir) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id).strikeDefinition(strike);
        if (withManeuver || pressDir != null) {
            b.duration(CombatEffectDuration.ROUND);
            List<CombatStep> steps = new ArrayList<>();
            if (withManeuver) {
                steps.add(CombatStep.DETERMINE_RANGE);
                b.maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
            }
            steps.add(CombatStep.CHOOSE_STRIKES);
            if (pressDir != null) {
                b.pressGrant(PressGrant.builder("press")
                        .direction(pressDir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
            }
            b.usableSteps(steps.toArray(CombatStep[]::new));
        } else {
            b.duration(CombatEffectDuration.STRIKE)
                    .usableSteps(CombatStep.CHOOSE_STRIKES)
                    .initialUses(1);
        }
        return b;
    }
}
