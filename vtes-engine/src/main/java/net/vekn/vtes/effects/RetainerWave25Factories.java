package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Factory methods for Wave 25 — the final 15 remaining {@code Retainer} cards in the VTES
 * card pool (bringing the {@code Retainer} category to 100%).
 *
 * <ul>
 *   <li>{@code 100286} — Camarilla Vitae Slave</li>
 *   <li>{@code 100331} — Charigger, The Axe</li>
 *   <li>{@code 100593} — Duma Rafiki</li>
 *   <li>{@code 100776} — Fortune Teller</li>
 *   <li>{@code 100817} — Ghoul Escort</li>
 *   <li>{@code 100818} — Ghoul Messenger</li>
 *   <li>{@code 100819} — Ghoul Retainer</li>
 *   <li>{@code 100956} — Ilomba</li>
 *   <li>{@code 100978} — Infernal Familiar</li>
 *   <li>{@code 101182} — Masquer</li>
 *   <li>{@code 101264} — Nar-Sheptha</li>
 *   <li>{@code 101484} — Priestess of Sekhmet</li>
 *   <li>{@code 101576} — Redcap Wilder</li>
 *   <li>{@code 101853} — Spiritual Protector</li>
 *   <li>{@code 101914} — Swarm</li>
 * </ul>
 */
public final class RetainerWave25Factories {

    private RetainerWave25Factories() {
    }

    /**
     * Builds {@code Camarilla Vitae Slave} ({@code 100286}): Lasombra Retainer, cost 2 blood,
     * 1 life. Grants +1 capacity. During controller's master phase, may choose an inferior
     * Discipline on the employer to elevate to superior until controller's next master phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder camarillaVitaeSlave(String id) {
        return CardBuilder.create(id)
                .name("Camarilla Vitae Slave")
                .type("Retainer")
                .clan("Lasombra")
                .bloodCost(2)
                .life(1)
                .attributeEffect(deltaEffect(Attributes.CAPACITY, 1, "+1 capacity from Camarilla Vitae Slave"))
                .gameAction(employRetainer(2, 0, 1, null, vampireOfClan("Lasombra"), readyWithBlood(2)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":boost_discipline")
                        .name("Camarilla Vitae Slave: Boost Inferior Discipline")
                        .use()
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .options(av -> av.provider()
                                        .flatMap(View::attachedTo)
                                        .map(host -> inferiorDisciplinesOf(host).stream()
                                                .map(d -> new ArgumentPromptSpec.OptionItem(d, d))
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.MASTER).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && provider.attachedTo()
                                        .filter(host -> host.isInPlay()
                                                && host.optionalString(Attributes.VITAE_SLAVE_BOOSTED_DISCIPLINE).isEmpty()
                                                && !inferiorDisciplinesOf(host).isEmpty())
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().flatMap(View::attachedTo).ifPresent(host -> {
                            String disc = av.optionalString(Attributes.OPTION).orElse(null);
                            if (disc != null && !disc.isBlank()) {
                                host.set(Attributes.VITAE_SLAVE_BOOSTED_DISCIPLINE, disc);
                            }
                        })));
    }

    /**
     * Builds {@code Charigger, The Axe} ({@code 100331}): Giovanni unique wraith Retainer, 1 life.
     * +1 stealth when hunting. Minions controlled by prey that would be burned are removed from
     * game instead with +1 soul counter on Charigger; employer gets +1 bleed per soul counter.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chariggerTheAxe(String id) {
        return CardBuilder.create(id)
                .name("Charigger, The Axe")
                .type("Retainer")
                .subtype("Wraith")
                .unique()
                .clan("Giovanni")
                .life(1)
                .exilePreyBurnedMinionForCounter()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> value) {
                        if (host == null) {
                            return value;
                        }
                        ActionView action = host.game().view().currentAction().orElse(null);
                        if (action == null
                                || action.actionKind() != ActionKind.HUNT
                                || !host.id().equals(action.actingMinionId())) {
                            return value;
                        }
                        int cur = Integer.parseInt(value.value());
                        return value.alter(String.valueOf(cur + 1), "+1 hunt stealth from Charigger, The Axe");
                    }
                })
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> value) {
                        if (provider == null) {
                            return value;
                        }
                        int souls = provider.optionalInteger(Attributes.COUNTERS, 0);
                        if (souls <= 0) {
                            return value;
                        }
                        int cur = Integer.parseInt(value.value());
                        return value.alter(String.valueOf(cur + souls),
                                "+" + souls + " bleed from Charigger, The Axe");
                    }
                })
                .gameAction(employRetainer(0, 0, 1, null, vampireOfClan("Giovanni"), isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Duma Rafiki} ({@code 100593}): Akunanse animal Retainer, cost 1 blood, 2 life.
     * During strike resolution at close range, burns a weapon controlled by the opposing minion
     * or inflicts 1 retainer damage on the opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dumaRafiki(String id) {
        return CardBuilder.create(id)
                .name("Duma Rafiki")
                .type("Retainer")
                .subtype("Animal")
                .clan("Akunanse")
                .bloodCost(1)
                .life(2)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .onStrikeResolve((game, combat, effect) -> {
                            if (combat.range() != CombatRange.CLOSE) {
                                return;
                            }
                            View source = effect.sourceCardId()
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (source == null || !source.isInPlay() || source.isContested()) {
                                return;
                            }
                            effect.subjectId().ifPresent(ownerId -> {
                                if (!combat.isCombatant(ownerId)) {
                                    return;
                                }
                                UUID oppId = combat.opposingMinionId(ownerId);
                                View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                                if (opp == null) {
                                    return;
                                }
                                Optional<View> oppWeapon = opp.attachedViews().stream()
                                        .filter(att -> att.isInPlay() && !att.isContested())
                                        .filter(att -> att.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                                        .findFirst();
                                if (oppWeapon.isPresent()) {
                                    StandardGameActions.burnPermanentToAshHeap(game, oppWeapon.get());
                                    game.reconcile();
                                } else {
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(oppId)
                                            .sourceKind(DamageSourceKind.RETAINER)
                                            .sourceEntityId(source.id())
                                            .sourceCardId(id)
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(1)
                                            .build());
                                }
                            });
                        })
                        .build())
                .gameAction(employRetainer(1, 0, 2, null, vampireOfClan("Akunanse"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Fortune Teller} ({@code 100776}): Ravnos mortal Retainer, cost 1 blood, 1 life.
     * During your minion phase, once per turn you may look at one random card from your prey's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fortuneTeller(String id) {
        return CardBuilder.create(id)
                .name("Fortune Teller")
                .type("Retainer")
                .subtype("Mortal")
                .clan("Ravnos")
                .bloodCost(1)
                .life(1)
                .gameAction(employRetainer(1, 0, 1, null, vampireOfClan("Ravnos"), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Fortune Teller: Look at Random Card in Prey's Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.MINION).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && provider.optionalInteger(Attributes.CARD_PLAYED_THIS_ROUND, -1)
                                        != game.view().optionalInteger(Attributes.ROUND, 0)
                                && !game.view().player(subject.id()).prey().hand().isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView ctrl = game.view().player(provider.controllerId());
                            List<CardView> preyHand = ctrl.prey().hand();
                            if (preyHand.isEmpty()) {
                                return;
                            }
                            CardView picked = preyHand.get(ThreadLocalRandom.current().nextInt(preyHand.size()));
                            game.view().set(Attributes.LAST_REVEALED_CARD, picked.id());
                            provider.set(Attributes.CARD_PLAYED_THIS_ROUND,
                                    game.view().optionalInteger(Attributes.ROUND, 0));
                        })));
    }

    /**
     * Builds {@code Ghoul Escort} ({@code 100817}): Ghoul Retainer, 4 life, requires a ready
     * vampire. When blocked, the vampire may burn this retainer and unlock instead of entering
     * combat (does not unlock the blocker).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ghoulEscort(String id) {
        return CardBuilder.create(id)
                .name("Ghoul Escort")
                .type("Retainer")
                .subtype("Ghoul")
                .life(4)
                .gameAction(employRetainer(0, 0, 4, null, isVampire(), isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":escape")
                        .name("Ghoul Escort: Burn to Unlock and Avoid Combat")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.ACTION_BLOCKED)
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .filter(a -> !a.definition().skipsCombatOnBlock())
                                        .isPresent())
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            if (host != null) {
                                host.set(Attributes.LOCKED, false);
                            }
                            if (action != null) {
                                action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
                                action.fail();
                            }
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Ghoul Messenger} ({@code 100818}): Laibon Ghoul Retainer, 1 life. Employer
     * may move it to another ready vampire as a +1 stealth action (directed if controlled by
     * another Methuselah): on success, new employer gains 1 blood and actor unlocks at end of turn;
     * if blocked, combat is skipped, Messenger burns, and blocker does not lock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ghoulMessenger(String id) {
        return CardBuilder.create(id)
                .name("Ghoul Messenger")
                .type("Retainer")
                .subtype("Ghoul")
                .life(1)
                .gameAction(employRetainer(0, 0, 1, null, vampireOfSect(Sect.LAIBON), isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":deliver")
                        .name("Ghoul Messenger: Deliver to Another Ready Vampire")
                        .action(ActionDefinition.builder(id + ":deliver")
                                .baseStealth(1)
                                .skipsCombatOnBlock(true)
                                .onBlocked((game, action, blocker) -> {
                                    if (blocker != null) {
                                        blocker.set(Attributes.LOCKED, false);
                                    }
                                    action.sourceCard()
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    game.reconcile();
                                })
                                .directed((game, action) -> action != null
                                        && action.targetMinion()
                                                .map(t -> !action.actingPlayerId().equals(t.controllerId()))
                                                .orElse(false))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View target = action.targetMinion().orElse(null);
                                    View messenger = action.sourceCard().orElse(null);
                                    if (actor == null || target == null || messenger == null || !target.isInPlay()) {
                                        return;
                                    }
                                    messenger.attachedTo().ifPresent(prev -> prev.detachView(messenger));
                                    messenger.set(Attributes.CONTROLLER, target.controllerId());
                                    target.attachView(messenger);
                                    StandardGameActions.gainBloodCapped(target, 1);
                                    actor.set(Attributes.GHOUL_MESSENGER_UNLOCK_EOT, true);
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> isVampire().test(av.game(), v))
                                        .filter(v -> av.subjectId().map(sid -> !sid.equals(v.id())).orElse(true))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && inPhase(Phase.MINION).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)));
    }

    /**
     * Builds {@code Ghoul Retainer} ({@code 100819}): Ghoul Retainer, cost 2 pool, 2 life, 1
     * strength. During initial strike resolution each round, inflicts 1 damage at close range or
     * uses an unused weapon equipped on the employer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ghoulRetainer(String id) {
        return CardBuilder.create(id)
                .name("Ghoul Retainer")
                .type("Retainer")
                .subtype("Ghoul")
                .poolCost(2)
                .life(2)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .onStrikeResolve((game, combat, effect) -> {
                            if (combat.strikePass() > 0) {
                                return;
                            }
                            View source = effect.sourceCardId()
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (source == null || !source.isInPlay() || source.isContested()) {
                                return;
                            }
                            effect.subjectId().ifPresent(ownerId -> {
                                if (!combat.isCombatant(ownerId) || !game.hasView(ownerId)) {
                                    return;
                                }
                                View employer = game.getView(ownerId);
                                UUID oppId = combat.opposingMinionId(ownerId);
                                UUID usedWeaponId = combat.declaredStrike(ownerId)
                                        .map(DeclaredStrike::weaponCardId)
                                        .orElse(null);
                                Optional<View> unusedWeapon = employer.attachedViews().stream()
                                        .filter(att -> att.isInPlay() && !att.isContested())
                                        .filter(att -> !att.id().equals(usedWeaponId))
                                        .filter(att -> att.optionalCard()
                                                .flatMap(Card::weaponDefinition)
                                                .map(w -> w.strike().allowedRanges().contains(combat.range()))
                                                .orElse(false))
                                        .findFirst();
                                if (unusedWeapon.isPresent()) {
                                    WeaponDefinition wDef = unusedWeapon.get().optionalCard()
                                            .flatMap(Card::weaponDefinition).orElseThrow();
                                    StrikeDefinition sDef = wDef.strike();
                                    int dmg = sDef.fixedDamage().isPresent()
                                            ? sDef.fixedDamage().getAsInt()
                                            : 1 + sDef.bonusDamage().orElse(0);
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(oppId)
                                            .sourceKind(DamageSourceKind.RETAINER)
                                            .sourceEntityId(source.id())
                                            .sourceCardId(id)
                                            .damageType(sDef.damageType().orElse(DamageType.NORMAL))
                                            .initialAmount(Math.max(1, dmg))
                                            .build());
                                } else if (combat.range() == CombatRange.CLOSE) {
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(oppId)
                                            .sourceKind(DamageSourceKind.RETAINER)
                                            .sourceEntityId(source.id())
                                            .sourceCardId(id)
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(1)
                                            .build());
                                }
                            });
                        })
                        .build())
                .gameAction(employRetainer(0, 2, 2, null, isMinion(), readyWithPool(2)));
    }

    /**
     * Builds {@code Ilomba} ({@code 100956}): Laibon animal Retainer, 1 life. Put on any ready
     * minion (+1 stealth Ⓓ if controlled by another Methuselah; max 1 per minion). If Ilomba
     * would burn life or be burned, the host minion burns blood/life instead (or burns).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ilomba(String id) {
        return CardBuilder.create(id)
                .name("Ilomba")
                .type("Retainer")
                .subtype("Animal")
                .life(1)
                .hostTakesRetainerLoss()
                .gameAction(employOnAnyMinion(id, 0, 1, vampireOfSect(Sect.LAIBON), isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Infernal Familiar} ({@code 100978}): {@code [tha]} Demon Retainer, cost 2
     * blood, 2 life. Allows employer to play a card requiring 1 missing basic Discipline, placing
     * an investment counter each time; burns employer if investment counters exceed capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder infernalFamiliar(String id) {
        return CardBuilder.create(id)
                .name("Infernal Familiar")
                .type("Retainer")
                .subtype("Demon")
                .disciplines("tha")
                .bloodCost(2)
                .life(2)
                .gameAction(employRetainer(2, 0, 2, null, vampireWith("tha"), readyWithBlood(2)));
    }

    /**
     * Builds {@code Masquer} ({@code 101182}): {@code [nec]} Wraith Retainer, cost 1 blood, 1 life
     * ({@code [NEC]} 2 life). Immune to non-aggravated damage, +1 intercept to employer, and may
     * be burned during a block attempt to give any blocking minion +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder masquer(String id) {
        return CardBuilder.create(id)
                .name("Masquer")
                .type("Retainer")
                .subtype("Wraith")
                .disciplines("nec")
                .bloodCost(1)
                .life(1)
                .immuneToNonAggravated()
                .attributeEffect(deltaEffect(Attributes.INTERCEPT, 1, "+1 intercept from Masquer"))
                .gameAction(employRetainer(1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("nec"), readyWithBlood(1)))
                .gameAction(employRetainer(1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("nec"), readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_intercept")
                        .name("Masquer: Burn for +1 Intercept")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                        .filter(a -> a.blockingMinionId().isPresent())
                                        .isPresent())
                        .evaluate((game, av) -> {
                            game.view().currentAction().ifPresent(action -> action.set(
                                    Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1));
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Nar-Sheptha} ({@code 101264}): Banu Haqim unique wraith Retainer, cost 1 pool,
     * 1 life. While this vampire is in combat, controller gets +2 hand size and opposing minion is
     * considered the acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder narSheptha(String id) {
        return CardBuilder.create(id)
                .name("Nar-Sheptha")
                .type("Retainer")
                .subtype("Wraith")
                .unique()
                .clan("Banu Haqim")
                .poolCost(1)
                .life(1)
                .gameAction(employRetainer(0, 1, 1, null, vampireOfClan("Banu Haqim"), readyWithPool(1)));
    }

    /**
     * Builds {@code Priestess of Sekhmet} ({@code 101484}): Ministry mortal Retainer, cost 1 blood,
     * 1 life (max 1 per vampire). +1 bleed against a Methuselah controlling a ready Camarilla
     * vampire; while employer bleeds, Camarilla vampires get -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder priestessOfSekhmet(String id) {
        BiPredicate<Game, View> noPriestessYet = (game, subject) -> subject != null
                && subject.attachedViews().stream()
                        .noneMatch(att -> att.isInPlay()
                                && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));

        return CardBuilder.create(id)
                .name("Priestess of Sekhmet")
                .type("Retainer")
                .subtype("Mortal")
                .clan("Ministry")
                .bloodCost(1)
                .life(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> value) {
                        if (host == null) {
                            return value;
                        }
                        ActionView action = host.game().view().currentAction().orElse(null);
                        if (action == null
                                || action.actionKind() != ActionKind.BLEED
                                || !host.id().equals(action.actingMinionId())) {
                            return value;
                        }
                        UUID targetPlayerId = action.targetPlayerId().orElse(null);
                        if (targetPlayerId == null) {
                            return value;
                        }
                        boolean targetControlsCam = host.game().views().anyMatch(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && vampireOfSect(Sect.CAMARILLA).test(host.game(), v));
                        if (!targetControlsCam) {
                            return value;
                        }
                        int cur = Integer.parseInt(value.value());
                        return value.alter(String.valueOf(cur + 1), "+1 bleed from Priestess of Sekhmet");
                    }
                })
                .actionModifier(new ActionModifier() {
                    @Override
                    public int actorInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (action == null || action.actionKind() != ActionKind.BLEED
                                || !source.optionalId(Attributes.ATTACHED_TO).map(actor.id()::equals).orElse(false)) {
                            return 0;
                        }
                        return CardRequirements.isVampire().test(game, blocker)
                                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, blocker)
                                ? -1
                                : 0;
                    }
                })
                .gameAction(employRetainer(1, 0, 1, null,
                        vampireOfClan("Ministry"), allOf(readyWithBlood(1), noPriestessYet)));
    }

    /**
     * Builds {@code Redcap Wilder} ({@code 101576}): {@code [myt]} Changeling Retainer, cost 2
     * blood ({@code [MYT]} 1 blood), 2 life. Vampires with capacity less than 7 must burn 1 blood
     * to attempt to block the employer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder redcapWilder(String id) {
        return CardBuilder.create(id)
                .name("Redcap Wilder")
                .type("Retainer")
                .subtype("Changeling")
                .disciplines("myt")
                .bloodCost(2)
                .life(2)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockAttemptBloodCost(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        if (actor == null
                                || !source.optionalId(Attributes.ATTACHED_TO).map(actor.id()::equals).orElse(false)) {
                            return 0;
                        }
                        return CardRequirements.isVampire().test(game, candidateBlocker)
                                && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value() < 7
                                ? 1
                                : 0;
                    }
                })
                .gameAction(employRetainer(2, 0, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("myt"), readyWithBlood(2)))
                .gameAction(employRetainer(1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("myt"), readyWithBlood(1)));
    }

    /**
     * Builds {@code Spiritual Protector} ({@code 101853}): Giovanni unique wraith Retainer, cost
     * 3 blood, 1 life. Immune to non-aggravated damage; minions blocking or blocked by employer
     * cannot use equipment during the resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spiritualProtector(String id) {
        return CardBuilder.create(id)
                .name("Spiritual Protector")
                .type("Retainer")
                .subtype("Wraith")
                .unique()
                .clan("Giovanni")
                .bloodCost(3)
                .life(1)
                .immuneToNonAggravated()
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .forbidsStrike((game, combat, effectView, striker, candidate) -> {
                            boolean fromBlock = combat.parentAction()
                                    .map(a -> a.outcome().orElse(null) == ActionOutcome.BLOCKED)
                                    .orElse(false);
                            if (!fromBlock || candidate.kind() != StrikeKind.WEAPON_STRIKE) {
                                return Optional.empty();
                            }
                            UUID employerId = effectView.subjectId().orElse(null);
                            if (employerId != null && !employerId.equals(striker.id())) {
                                return Optional.of("Cannot use equipment against Spiritual Protector's employer");
                            }
                            return Optional.empty();
                        })
                        .build())
                .gameAction(employRetainer(3, 0, 1, null, vampireOfClan("Giovanni"), readyWithBlood(3)));
    }

    /**
     * Builds {@code Swarm} ({@code 101914}): Laibon animal Retainer, cost 1 blood, 1 life. Put on
     * any ready minion (+1 stealth Ⓓ if controlled by another Methuselah; max 1 per minion). If
     * blocked, attaches to acting minion immediately with no cost paid. During host's unlock phase,
     * if Swarm has more than 1 life it burns 1 life; otherwise it steals 1 blood or life from host.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swarm(String id) {
        return CardBuilder.create(id)
                .name("Swarm")
                .type("Retainer")
                .subtype("Animal")
                .bloodCost(1)
                .life(1)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Swarm: Burn 1 Life or Steal 1 Blood/Life")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                net.vekn.vtes.cards.CardRequirements.inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                net.vekn.vtes.cards.CardRequirements.isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock")
                                && subject != null
                                && provider.attachedTo()
                                        .filter(host -> host.isInPlay()
                                                && subject.id().equals(host.controllerId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(swarm -> {
                            swarm.markUsedThisTurn(id + ":unlock");
                            View host = swarm.attachedTo().orElse(null);
                            if (host == null || !host.isInPlay()) {
                                return;
                            }
                            int life = swarm.optionalInteger(Attributes.LIFE, 1);
                            if (life > 1) {
                                swarm.set(Attributes.LIFE, life - 1);
                            } else {
                                boolean hostIsVamp = isVampire().test(game, host);
                                String attr = hostIsVamp ? Attributes.BLOOD : Attributes.LIFE;
                                int cur = host.optionalInteger(attr, 0);
                                if (cur >= 1) {
                                    host.set(attr, cur - 1);
                                    swarm.set(Attributes.LIFE, life + 1);
                                    if (!hostIsVamp && cur - 1 <= 0) {
                                        host.burn(Region.ASH_HEAP);
                                    }
                                }
                            }
                            game.reconcile();
                        })))
                .gameAction(employOnAnyMinion(id, 1, 1, vampireOfSect(Sect.LAIBON), readyWithBlood(1),
                        (game, action, blocker) -> action.actingMinion()
                                .ifPresent(actor -> action.sourceCard().ifPresent(swarm -> {
                                    boolean alreadyHasSwarm = actor.attachedViews().stream()
                                            .anyMatch(att -> att.isInPlay()
                                                    && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                                    if (!alreadyHasSwarm) {
                                        swarm.set(Attributes.CONTROLLER, actor.controllerId());
                                        swarm.set(Attributes.LIFE, 1);
                                        swarm.moveTo(Region.IN_PLAY);
                                        actor.attachView(swarm);
                                        game.reconcile();
                                    }
                                }))));
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static GameActionDefinitionBuilder employRetainer(
            int bloodCost,
            int poolCost,
            int life,
            String effectLevel,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                game, action, bloodCost, poolCost, life, effectLevel)))
                .assignable(assignable)
                .usable(usable)
                .usable(StandardGameActions.handProviderUsable());
    }

    private static GameActionDefinitionBuilder employOnAnyMinion(
            String cardId,
            int bloodCost,
            int life,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable) {
        return employOnAnyMinion(cardId, bloodCost, life, assignable, usable, null);
    }

    private static GameActionDefinitionBuilder employOnAnyMinion(
            String cardId,
            int bloodCost,
            int life,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable,
            ActionDefinition.BlockedHandler onBlocked) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .onBlocked(onBlocked)
                        .directed((game, action) -> action != null
                                && action.targetMinion()
                                        .map(t -> !action.actingPlayerId().equals(t.controllerId()))
                                        .orElse(false))
                        .resolveAction((game, action) -> {
                            View target = action.targetMinion().or(() -> action.actingMinion()).orElse(null);
                            View card = action.sourceCard().orElse(null);
                            if (target == null || card == null || !target.isInPlay()) {
                                return;
                            }
                            if (bloodCost > 0) {
                                action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, bloodCost));
                            }
                            card.set(Attributes.CONTROLLER, target.controllerId());
                            card.set(Attributes.LIFE, life);
                            card.moveTo(Region.IN_PLAY);
                            target.attachView(card);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> isMinion().test(av.game(), v))
                                .filter(v -> v.attachedViews().stream().noneMatch(att -> att.isInPlay()
                                        && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(usable)
                .usable(StandardGameActions.handProviderUsable());
    }

    private static List<String> inferiorDisciplinesOf(View vampire) {
        if (vampire == null) {
            return List.of();
        }
        return Disciplines.ALL.stream()
                .filter(d -> vampire.enumValue(d, DisciplineLevel.class, DisciplineLevel.NONE).value()
                        == DisciplineLevel.INFERIOR)
                .toList();
    }

    private static AttributeEffect deltaEffect(String attribute, int delta, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                int current = Integer.parseInt(value.value());
                return value.alter(String.valueOf(current + delta), description);
            }
        };
    }
}
