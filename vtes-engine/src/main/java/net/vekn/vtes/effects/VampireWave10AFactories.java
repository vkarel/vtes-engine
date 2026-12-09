package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 3 vampire special-text abilities introduced in Wave 10A.
 * <p>
 * Covers active abilities, combat effects, triggers, and serialized markers for 20 Group 3
 * vampires:
 * <ul>
 *   <li>{@code 200017} Aeron (close-range +1 environmental damage on strike resolution + 1 blood for press)</li>
 *   <li>{@code 200044} Alejandro Aguirre (lock before range in outside combat for 1 unpreventable damage each)</li>
 *   <li>{@code 200051} Alfred Benezri (-1 strength in combat with an ally)</li>
 *   <li>{@code 200052} Alfred Benezri (ADV) (lock before range to end combat between two other Sabbat vampires; MERGED Archbishop + polling burn 1 blood for +1 vote)</li>
 *   <li>{@code 200057} Allonzo Montoya (+1 stealth on [ser] actions; cannot block undirected — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200061} Alonzo Guillen (unlock/discard phase: burn The Edge to look at another Methuselah's hand)</li>
 *   <li>{@code 200072} Amelia, The Blood Red Tears (after combat, opposing minion burns 1 blood/life — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200078} Anastasz di Zagreb (-1 vote if another Justicar ready via {@link VampireSpecialRules}; ranged strike steal 1 blood)</li>
 *   <li>{@code 200103} Annabelle Triabell (+1 stealth action, 1 blood: Toreador +1 bleed for turn, unlocks on success)</li>
 *   <li>{@code 200115} Antonino (+1 stealth on undirected actions — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200118} Antonio Veradas (+1 stealth equipping weapon via {@link VampireSpecialRules}; discard phase burn 1 blood to unlock)</li>
 *   <li>{@code 200166} Barbaro Lucchese (+1 stealth change clan to Tremere antitribu; +1 stealth D taint counter -> infernal at 2)</li>
 *   <li>{@code 200171} Barth (prey/predator cap &lt;= 3 vampires -1 stealth while ready and unlocked — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200184} Beckett (ADV) (+X hand size per Gehenna in play via {@link VampireSpecialRules}; leave ready -> discard hand)</li>
 *   <li>{@code 200213} Boss Callihan (ADV) (-1 intercept vs Sabbat via {@link VampireSpecialRules}; MERGED Baron of New York)</li>
 *   <li>{@code 200252} Casino Reeds (move up to 3 blood to younger uncontrolled Nosferatu; +1 damage with ranged strikes via {@link VampireSpecialRules})</li>
 *   <li>{@code 200274} Christopher Houghton (once/combat burn 1 blood before range for first strike; unlock choose ready minion for +2 intercept)</li>
 *   <li>{@code 200302} Cristos Mantigo (+1 stealth search library for equipment to hand, discard down to hand size, shuffle)</li>
 *   <li>{@code 200316} Danielle Diron (unlock phase at 0 blood -> +2 blood — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200317} Danielle Diron (ADV) (polling burn 1 blood for +1 vote once/referendum; MERGED Baron of Berlin)</li>
 * </ul>
 */
public final class VampireWave10AFactories {

    /** Serialized game attribute counting Annabelle Triabell's (+1) Toreador bleed bonuses this turn. */
    public static final String ANNABELLE_TOREADOR_BLEED_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("annabelleToreadorBleedTurn");

    /** Serialized vampire attribute storing the last player UUID whose hand Alonzo Guillen inspected. */
    public static final String ALONZO_LAST_REVEALED_PLAYER = "alonzoLastRevealedPlayer";

    /** Serialized vampire attribute storing the last hand summary Alonzo Guillen inspected. */
    public static final String ALONZO_LAST_REVEALED_HAND = "alonzoLastRevealedHand";

    /** Serialized minion attribute counting Barbaro Lucchese's taint counters. */
    public static final String BARBARO_TAINT_COUNTERS = "barbaroTaintCounters";

    /** Serialized vampire attribute storing the minion UUID Christopher Houghton marked during unlock. */
    public static final String CHRISTOPHER_MARKED_MINION = "christopherMarkedMinion";

    /** Serialized vampire attribute storing the referendum UUID in which Alfred (ADV) used his polling ability. */
    private static final String ALFRED_ADV_USED_REF = "usedRef:200052";

    /** Serialized vampire attribute storing the referendum UUID in which Danielle (ADV) used her polling ability. */
    private static final String DANIELLE_ADV_USED_REF = "usedRef:200317";

    private VampireWave10AFactories() {
    }

    /**
     * Builds the combat effect of {@code Aeron} ({@code 200017}): opposing minions take +1
     * environmental damage during strike resolution at close range, and once each combat Aeron may
     * burn 1 blood for a press.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder aeronCombatEffect() {
        return CombatEffectDefinition.builder("200017:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200017:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .bloodCost(1)
                        .build())
                .onStrikeResolve((game, combat, effect) -> {
                    if (combat.range() != CombatRange.CLOSE) {
                        return;
                    }
                    UUID aeronId = effect.subjectId().orElse(null);
                    if (aeronId == null || !game.hasView(aeronId)) {
                        return;
                    }
                    View aeron = game.getView(aeronId);
                    if (aeron.isContested()) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(aeronId);
                    if (oppId == null || !game.hasView(oppId)) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    if (opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                        return;
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(oppId)
                            .sourceKind(DamageSourceKind.CARD)
                            .sourceEntityId(aeronId)
                            .sourceCardId("200017")
                            .damageType(DamageType.NORMAL)
                            .initialAmount(1)
                            .build());
                });
    }

    /**
     * Builds the pre-range ability of {@code Alejandro Aguirre} ({@code 200044}): if ready, lock
     * before range is determined in any combat that does not involve him to inflict 1 unpreventable
     * damage on each combatant.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alejandroPreRangeDamage() {
        return GameActionDefinitionBuilder.create("200044:pre_range_damage")
                .name("Alejandro Aguirre: Lock Before Range to Inflict 1 Unpreventable Damage on Each Combatant")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE)
                                .filter(c -> !c.isCombatant(provider.id()))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(alejandro -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            alejandro.set(Attributes.LOCKED, true);
                            for (UUID targetId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(targetId)
                                        .sourceKind(DamageSourceKind.CARD)
                                        .sourceEntityId(alejandro.id())
                                        .sourceCardId("200044")
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(1)
                                        .unpreventable(true)
                                        .build());
                            }
                        })));
    }

    /**
     * Builds the conditional strength penalty of {@code Alfred Benezri} ({@code 200051}):
     * {@code -1} strength in combat with an ally.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect alfredAllyStrengthPenalty() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || host.game() == null) {
                    return value;
                }
                Game game = host.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return value;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !game.hasView(oppId)
                        || !CardRequirements.isAlly().test(game, game.getView(oppId))) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(Math.max(0, base - 1)), "Alfred Benezri (-1 strength vs ally)");
            }
        };
    }

    /**
     * Builds the pre-range combat-ending ability of {@code Alfred Benezri (ADV)} ({@code 200052}):
     * if ready, lock before range is determined to end combat involving two other Sabbat vampires.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alfredAdvEndSabbatCombat() {
        return GameActionDefinitionBuilder.create("200052:end_sabbat_combat")
                .name("Alfred Benezri (ADV): Lock Before Range to End Combat Between Two Other Sabbat Vampires")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || combat.step() != CombatStep.BEFORE_RANGE
                            || combat.isCombatant(provider.id())) {
                        return false;
                    }
                    View m1 = game.getView(combat.actingMinionId());
                    View m2 = game.getView(combat.defendingMinionId());
                    return CardRequirements.isVampire().test(game, m1)
                            && CardRequirements.hasSect(Sect.SABBAT).test(game, m1)
                            && CardRequirements.isVampire().test(game, m2)
                            && CardRequirements.hasSect(Sect.SABBAT).test(game, m2);
                })
                .evaluate((game, av) -> av.provider().ifPresent(alfred -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            alfred.set(Attributes.LOCKED, true);
                            combat.enterEndOfCombat();
                        })));
    }

    /**
     * Builds a polling-step ability allowing a ready vampire to burn 1 blood for {@code +1} vote
     * during a non-auto-passing referendum (used by {@code Alfred Benezri (ADV) [MERGED]} and
     * {@code Danielle Diron (ADV)}).
     *
     * @param actionId       unique game action identifier
     * @param label          human-readable action name
     * @param usedRefAttr    serialized vampire attribute storing the referendum UUID once used
     * @param requireMerged  {@code true} if the ability is gated on {@link Attributes#MERGED}
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder pollingBurnBloodForVote(
            String actionId, String label, String usedRefAttr, boolean requireMerged) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(label)
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || (requireMerged && !provider.optionalBoolean(Attributes.MERGED, false))
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)) {
                        return false;
                    }
                    return !ref.id().toString().equals(provider.optionalString(usedRefAttr).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(vamp -> game.view().currentReferendum()
                        .ifPresent(ref -> {
                            if (vamp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(vamp, 1);
                                vamp.set(usedRefAttr, ref.id().toString());
                                ref.addMinionBonusVotes(vamp.id(), 1);
                            }
                        })));
    }

    /**
     * Builds the {@code [MERGED]} polling ability of {@code Alfred Benezri (ADV)} ({@code 200052}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alfredAdvMergedPollingVote() {
        return pollingBurnBloodForVote(
                "200052:merged_vote",
                "Alfred Benezri (MERGED): Burn 1 Blood for +1 Vote",
                ALFRED_ADV_USED_REF,
                true);
    }

    /**
     * Builds the polling ability of {@code Danielle Diron (ADV)} ({@code 200317}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder danielleAdvPollingVote() {
        return pollingBurnBloodForVote(
                "200317:polling_vote",
                "Danielle Diron (ADV): Burn 1 Blood for +1 Vote",
                DANIELLE_ADV_USED_REF,
                false);
    }

    /**
     * Builds the Edge-burning hand-inspection ability of {@code Alonzo Guillen} ({@code 200061}):
     * during your unlock phase or discard phase, if ready, burn The Edge to look at another
     * Methuselah's hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alonzoBurnEdgeLookAtHand() {
        return GameActionDefinitionBuilder.create("200061:burn_edge_look")
                .name("Alonzo Guillen: Burn The Edge to Look at Another Methuselah's Hand")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.game().view().players().stream()
                                .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    Phase phase = game.view().phase();
                    return provider != null
                            && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !provider.isContested()
                            && subject != null
                            && subject.id().equals(provider.controllerId())
                            && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            && (phase == Phase.UNLOCK || phase == Phase.DISCARD)
                            && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                            && game.view().players().stream()
                                    .anyMatch(p -> !p.isOusted() && !p.id().equals(subject.id()));
                })
                .evaluate((game, av) -> av.provider().ifPresent(alonzo -> {
                    UUID targetPid = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                    if (targetPid == null) {
                        return;
                    }
                    game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                    PlayerView target = game.view().player(targetPid);
                    String handSummary = target == null || target.hand().isEmpty()
                            ? "(empty hand)"
                            : String.join(", ", target.hand().stream()
                                    .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                                    .toList());
                    alonzo.set(ALONZO_LAST_REVEALED_PLAYER, targetPid);
                    alonzo.set(ALONZO_LAST_REVEALED_HAND, handSummary);
                    game.view().recordActionStatusLog(
                            alonzo.controllerId(),
                            alonzo.id(),
                            "alonzo_look_hand",
                            "Alonzo Guillen: looked at target Methuselah's hand",
                            handSummary);
                }));
    }

    /**
     * Builds the innate ranged blood-stealing strike of {@code Anastasz di Zagreb} ({@code 200078}):
     * strike, ranged: steal 1 blood.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder anastaszRangedStealStrike() {
        return CombatEffectDefinition.builder("200078:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("200078:steal_1", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            if (CardRequirements.isVampire().test(game, opp)) {
                                int stolen = Math.min(1, opp.optionalInteger(Attributes.BLOOD, 0));
                                if (stolen > 0) {
                                    StandardGameActions.payBlood(opp, stolen);
                                    StandardGameActions.gainBloodCapped(striker, stolen);
                                }
                            }
                        })
                        .build());
    }

    /**
     * Builds the +1 bleed action of {@code Annabelle Triabell} ({@code 200103}): +1 stealth action
     * costing 1 blood that gives all Toreador vampires +1 bleed for the remainder of the turn and
     * unlocks Annabelle on success.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder annabelleToreadorBleedAction() {
        String actionId = "200103:toreador_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Annabelle Triabell: Give Toreador +1 Bleed This Turn (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(annabelle -> {
                            if (annabelle.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(annabelle, 1);
                                int cur = game.view().optionalInteger(ANNABELLE_TOREADOR_BLEED_TURN, 0);
                                game.view().set(ANNABELLE_TOREADOR_BLEED_TURN, cur + 1);
                                annabelle.set(Attributes.LOCKED, false);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(), canPayBlood(1)));
    }

    /**
     * Builds the discard-phase unlock ability of {@code Antonio Veradas} ({@code 200118}): during
     * your discard phase, burn 1 blood to unlock Antonio.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder antonioDiscardUnlock() {
        return GameActionDefinitionBuilder.create("200118:discard_unlock")
                .name("Antonio Veradas: Burn 1 Blood to Unlock During Discard Phase")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD)
                .evaluate((game, av) -> av.provider().ifPresent(antonio -> {
                    if (antonio.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(antonio, 1);
                        antonio.set(Attributes.LOCKED, false);
                    }
                }));
    }

    /**
     * Builds the clan-change action of {@code Barbaro Lucchese} ({@code 200166}): +1 stealth
     * undirected action changing Barbaro's clan to {@code Tremere antitribu}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder barbaroChangeClanAction() {
        String actionId = "200166:change_clan";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Barbaro Lucchese: Change Clan to Tremere antitribu (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion()
                                .ifPresent(barbaro -> barbaro.set(Attributes.CLAN, "Tremere antitribu"))))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()));
    }

    /**
     * Builds the taint-counter action of {@code Barbaro Lucchese} ({@code 200166}): +1 stealth
     * directed action putting 1 taint counter on a minion; at 2 taint counters, burn them and the
     * minion becomes infernal.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder barbaroTaintAction() {
        String actionId = "200166:taint_minion";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Barbaro Lucchese: Put 1 Taint Counter on a Minion (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            int counters = target.optionalInteger(BARBARO_TAINT_COUNTERS, 0) + 1;
                            if (counters >= 2) {
                                target.set(BARBARO_TAINT_COUNTERS, (String) null);
                                target.set("infernal", true);
                            } else {
                                target.set(BARBARO_TAINT_COUNTERS, counters);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> CardRequirements.isMinion().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()));
    }

    /**
     * Builds the leave-ready trigger of {@code Beckett (ADV)} ({@code 200184}): when Beckett
     * leaves the ready region, discard your hand.
     *
     * @return configured {@link TriggerDefinition}
     */
    public static TriggerDefinition beckettAdvLeaveReadyTrigger() {
        return TriggerDefinitionBuilder.create("200184:leave_ready_discard_hand")
                .onMinionLeaveReady()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(beckett -> {
                    PlayerView ctrl = game.view().player(beckett.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    for (CardView card : List.copyOf(ctrl.hand())) {
                        card.moveTo(Region.ASH_HEAP);
                    }
                    ctrl.reconcile();
                }))
                .build();
    }

    /**
     * Builds the blood-transfer action of {@code Casino Reeds} ({@code 200252}): move up to 3
     * blood from Casino to a younger Nosferatu in your uncontrolled region as an action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder casinoTransferBloodAction() {
        String actionId = "200252:transfer_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Casino Reeds: Move Up to 3 Blood to a Younger Uncontrolled Nosferatu")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(casino -> {
                            UUID targetId = action.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            View target = game.getView(targetId);
                            int requested = action.optionalInteger(Attributes.AMOUNT, 3);
                            int move = Math.min(Math.max(1, Math.min(3, requested)),
                                    casino.optionalInteger(Attributes.BLOOD, 0));
                            if (move > 0) {
                                StandardGameActions.payBlood(casino, move);
                                target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + move);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject().map(casino -> findYoungerUncontrolledNosferatu(av.game(), casino))
                                .orElse(List.of()))
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(av -> av.subject()
                                .map(c -> Math.max(1, Math.min(3, c.optionalInteger(Attributes.BLOOD, 0))))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> actor != null && !findYoungerUncontrolledNosferatu(game, actor).isEmpty()));
    }

    private static List<UUID> findYoungerUncontrolledNosferatu(Game game, View casino) {
        int cap = casino.integerValue(Attributes.CAPACITY, 0).value();
        UUID ctrlId = casino.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Nosferatu").test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-combat pre-range first-strike ability of {@code Christopher Houghton}
     * ({@code 200274}): burn 1 blood before range is determined to strike with first strike that
     * round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder christopherFirstStrikeAbility() {
        String actionId = "200274:first_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Christopher Houghton: Burn 1 Blood Before Range for First Strike This Round")
                .combat(CombatEffectDefinition.builder("200274:fs_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.BEFORE_RANGE),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isUsedInCombat(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(chris -> {
                    StandardGameActions.payBlood(chris, 1);
                    chris.markUsedInCombat(actionId);
                }));
    }

    /**
     * Builds the unlock-phase minion-marking ability of {@code Christopher Houghton}
     * ({@code 200274}): during your unlock phase, choose a ready minion to get {@code +2}
     * intercept attempting to block it until your next unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder christopherUnlockMarkMinion() {
        String actionId = "200274:mark_minion";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Christopher Houghton: Choose Ready Minion for +2 Intercept Until Next Unlock")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> CardRequirements.isMinion().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !provider.isUsedThisTurn(actionId))
                .evaluate((game, av) -> av.provider().ifPresent(chris -> av.optionalId(Attributes.TARGET_MINION)
                        .ifPresent(targetId -> {
                            chris.set(CHRISTOPHER_MARKED_MINION, targetId);
                            chris.markUsedThisTurn(actionId);
                        })));
    }

    /**
     * Builds the library-search action of {@code Cristos Mantigo} ({@code 200302}): +1 stealth
     * action searching your library for an equipment card, moving it to your hand, discarding down
     * to your hand size, and shuffling your library afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder cristosSearchEquipmentAction() {
        String actionId = "200302:search_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Cristos Mantigo: Search Library for Equipment to Hand (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(cristos -> {
                            UUID cardId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (cardId == null || !game.hasView(cardId)) {
                                return;
                            }
                            View equip = game.getView(cardId);
                            PlayerView ctrl = game.view().player(cristos.controllerId());
                            if (ctrl == null
                                    || equip.optionalEnum(Attributes.REGION, Region.class, null) != Region.LIBRARY) {
                                return;
                            }
                            equip.set(Attributes.INDEX, ctrl.hand().size());
                            equip.moveTo(Region.HAND);
                            ctrl.reconcile();
                            int maxHand = ctrl.effectiveHandSize();
                            while (ctrl.hand().size() > maxHand) {
                                CardView discard = ctrl.hand().stream()
                                        .filter(c -> !c.id().equals(equip.id()))
                                        .findFirst()
                                        .orElse(ctrl.hand().getFirst());
                                discard.moveTo(Region.ASH_HEAP);
                                ctrl.reconcile();
                            }
                            ctrl.shuffle(ctrl.library());
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.subject().map(cristos -> {
                            PlayerView ctrl = av.game().view().player(cristos.controllerId());
                            return ctrl == null ? List.<UUID>of() : ctrl.library().stream()
                                    .filter(c -> c.optionalCard()
                                            .map(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)))
                                            .orElse(false))
                                    .map(CardView::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null && ctrl.library().stream()
                                    .anyMatch(c -> c.optionalCard()
                                            .map(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)))
                                            .orElse(false));
                        }));
    }
}
