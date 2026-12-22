package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;

/**
 * Helper implementations for complex cards and remediated stubs in Combat Shard 6
 * ({@link CombatCardsTtoZ}).
 */
public final class CombatShard6StubHelpers {

    private CombatShard6StubHelpers() {
    }

    // -------------------------------------------------------------------------
    // Shared Aim Helpers (101938-101942)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} may play an Aim card ({@code 101938}-{@code 101942}): active
     * combat in {@link CombatStep#CHOOSE_STRIKES}, {@code subject} is a combatant without a
     * declared strike in the current strike pass, and has not already played (or had canceled, per
     * {@code [ANK 20190104]}) any Aim card in this strike pass.
     *
     * @return usability predicate for Aim combat cards
     */
    public static BiPredicate<Game, View> canPlayAimCard() {
        return (game, subject) -> game != null && subject != null
                && isReady().test(game, subject)
                && game.view().currentCombat()
                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                        && c.isCombatant(subject.id())
                        && c.declaredStrike(subject.id()).isEmpty()
                        && !c.hasPlayedAimInStrikePass(subject.id()))
                .isPresent();
    }

    /**
     * Lists all in-play, uncontested retainers attached to {@code minion}.
     *
     * @param minion opposing combatant minion view
     * @return immutable list of retainer views
     */
    public static List<View> retainersOn(View minion) {
        if (minion == null) {
            return List.of();
        }
        return minion.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested() && CombatCardHelpers.isRetainerView(v))
                .toList();
    }

    /**
     * Builds the optional opposing weapon choice argument for {@code Target Hand} ({@code 101938}),
     * automatically skipped when the opposing minion has no weapons.
     *
     * @return conditional 0..1 {@link GameActionArgument}
     */
    public static GameActionArgument targetHandWeaponArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an opposing weapon to destroy if damage is inflicted")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> CombatCardHelpers.weaponsOn(opp).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build()
                .when(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> !CombatCardHelpers.weaponsOn(opp).isEmpty())
                        .orElse(false));
    }

    /**
     * Copies the optional chosen opposing weapon UUID onto {@link Attributes#TARGET_HAND_WEAPON_CHOICE}
     * on the attached {@code Target Hand} ({@code 101938}) effect view.
     *
     * @param eff attached {@code 101938:aim} effect view
     */
    public static void attachTargetHandChoice(CombatEffectView eff) {
        eff.optionalId(Attributes.TARGET_CARD)
                .ifPresent(wid -> eff.set(Attributes.TARGET_HAND_WEAPON_CHOICE, wid));
    }

    /**
     * Builds the optional next-round range choice argument ({@code "NONE"}, {@code "CLOSE"},
     * {@code "LONG"}) for {@code Target Head} ({@code 101939}).
     *
     * @return configured {@link OptionChoiceArgument}
     */
    public static OptionChoiceArgument targetHeadRangeArgument() {
        return OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                .description("Choose whether to set the range for the next round")
                .options(List.of(
                        new ArgumentPromptSpec.OptionItem("NONE", "Do not set next round range"),
                        new ArgumentPromptSpec.OptionItem("CLOSE", "Set next round range to Close"),
                        new ArgumentPromptSpec.OptionItem("LONG", "Set next round range to Long")))
                .build();
    }

    /**
     * Stores the normalized next-round range choice onto {@link Attributes#TARGET_HEAD_RANGE_CHOICE}
     * on the attached {@code Target Head} ({@code 101939}) effect view.
     *
     * @param eff attached {@code 101939:aim} effect view
     */
    public static void attachTargetHeadChoice(CombatEffectView eff) {
        String raw = eff.optionalString(Attributes.OPTION).orElse("NONE").trim().toUpperCase(Locale.ROOT);
        if ("CLOSE".equals(raw) || "LONG".equals(raw)) {
            eff.set(Attributes.TARGET_HEAD_RANGE_CHOICE, raw);
        } else {
            eff.set(Attributes.TARGET_HEAD_RANGE_CHOICE, "NONE");
        }
    }

    /**
     * Builds the optional opposing retainer target choice argument for {@code Target Retainer}
     * ({@code 101941}), automatically skipped when the opposing minion has no retainers.
     *
     * @return conditional 0..1 {@link GameActionArgument}
     */
    public static GameActionArgument targetRetainerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an opposing retainer to target with this strike")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> retainersOn(opp).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build()
                .when(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> !retainersOn(opp).isEmpty())
                        .orElse(false));
    }

    /**
     * Copies the optional chosen opposing retainer UUID onto {@link Attributes#TARGET_RETAINER_ID}
     * on the attached {@code Target Retainer} ({@code 101941}) effect view.
     *
     * @param eff attached {@code 101941:aim} effect view
     */
    public static void attachTargetRetainerChoice(CombatEffectView eff) {
        eff.optionalId(Attributes.TARGET_CARD)
                .ifPresent(rid -> eff.set(Attributes.TARGET_RETAINER_ID, rid));
    }

    // -------------------------------------------------------------------------
    // Terror Frenzy [ANI] (101960) & Wave of Lethargy (102161) Cost Modifiers
    // -------------------------------------------------------------------------

    /**
     * Builds the source-aware {@link CostModifier} for {@code Terror Frenzy [ANI]} ({@code 101960}):
     * charges {@code +1 blood} only when {@code source} is an attached {@link CombatEffectView}
     * targeting the paying vampire (preventing double-charging when both combatants play it) and
     * the played card is a hand-played Combat card (including Combat {@code [REFLEX]} cards).
     *
     * @return source-aware {@link CostModifier}
     */
    public static CostModifier terrorFrenzyCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (!(source instanceof CombatEffectView eff)
                        || ctx == null
                        || ctx.game() == null
                        || ctx.payingMinion() == null
                        || !isVampire().test(ctx.game(), ctx.payingMinion())) {
                    return CostDelta.ZERO;
                }
                if (!Optional.of(ctx.payingMinion().id()).equals(eff.subjectId())) {
                    return CostDelta.ZERO;
                }
                if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                boolean isCombatCard = ctx.card() != null
                        ? (ctx.card().get(Card.TYPE) != null && ctx.card().get(Card.TYPE).contains("Combat"))
                        : ctx.actionType() == GameActionType.COMBAT;
                return isCombatCard ? CostDelta.blood(1) : CostDelta.ZERO;
            }
        };
    }

    /**
     * Builds the source- and mode-aware {@link CostModifier} for {@code Wave of Lethargy}
     * ({@code 102161}): taxes hand-played combat cards played by the opposing vampire when the
     * played {@link GameActionDefinition}'s combat effect grants a maneuver, press, or (at
     * {@code [QUI]}) a strike.
     *
     * @param includeStrikes {@code true} for {@code [QUI]}, {@code false} for {@code [qui]}
     * @return source- and mode-aware {@link CostModifier}
     */
    public static CostModifier waveOfLethargyCostModifier(boolean includeStrikes) {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (!(source instanceof CombatEffectView eff)
                        || ctx == null
                        || ctx.game() == null
                        || ctx.payingMinion() == null
                        || ctx.actionType() != GameActionType.COMBAT) {
                    return CostDelta.ZERO;
                }
                if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                CombatView combat = ctx.game().view().currentCombat().orElse(null);
                if (combat == null
                        || !combat.isCombatant(ctx.payingMinion().id())
                        || !isVampire().test(ctx.game(), ctx.payingMinion())) {
                    return CostDelta.ZERO;
                }
                UUID oppId = combat.opposingMinionId(ctx.payingMinion().id());
                if (!Optional.of(oppId).equals(eff.subjectId())) {
                    return CostDelta.ZERO;
                }
                GameActionDefinition def = ctx.gameActionDefinition();
                boolean matches;
                if (def != null) {
                    matches = def.combatEffectDefinition()
                            .map(d -> matchesWaveOfLethargyEffect(d, includeStrikes))
                            .orElse(false);
                } else if (ctx.card() != null) {
                    matches = ctx.card().definedCombatEffectDefinitions().stream()
                            .anyMatch(d -> matchesWaveOfLethargyEffect(d, includeStrikes));
                } else {
                    matches = false;
                }
                return matches ? CostDelta.blood(1) : CostDelta.ZERO;
            }
        };
    }

    private static boolean matchesWaveOfLethargyEffect(CombatEffectDefinition d, boolean includeStrikes) {
        return !d.maneuverGrants().isEmpty()
                || !d.pressGrants().isEmpty()
                || (includeStrikes && d.strikeDefinition().isPresent());
    }

    // -------------------------------------------------------------------------
    // Tortured Confession (101996)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} may play {@code Tortured Confession} ({@code 101996}):
     * ready, not being burned or going to torpor ({@code [RTR 19950622]}), and the opposing
     * combatant is a vampire going into torpor.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> canPlayTorturedConfession() {
        return (game, subject) -> {
            if (game == null || subject == null || !isReady().test(game, subject)) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null
                    || !combat.isCombatant(subject.id())
                    || combat.pendingRegionChange(subject.id()).isPresent()) {
                return false;
            }
            UUID oppId = combat.opposingMinionId(subject.id());
            if (!game.hasView(oppId)) {
                return false;
            }
            View opp = game.getView(oppId);
            return isVampire().test(game, opp)
                    && (opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                    || combat.isGoingToTorpor(oppId));
        };
    }

    /**
     * Builds the optional hand-inspection choice ({@code "YES"}/{@code "NO"}) for
     * {@code Tortured Confession} ({@code 101996}).
     *
     * @return configured {@link OptionChoiceArgument}
     */
    public static OptionChoiceArgument torturedConfessionChoiceArgument() {
        return OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                .description("Choose whether to look at the opposing vampire's controller's hand")
                .options(List.of(
                        new ArgumentPromptSpec.OptionItem("YES", "Look at opposing controller's hand"),
                        new ArgumentPromptSpec.OptionItem("NO", "Do not look")))
                .build();
    }

    /**
     * Resolves {@code Tortured Confession} ({@code 101996}): records the optional hand reveal in
     * {@link Attributes#TORTURED_CONFESSION_REVEALED_HAND} and combat log when {@code "YES"} is
     * selected, then transitions combat to {@link CombatStep#END_OF_COMBAT}.
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code 101996:confess} effect view
     */
    public static void attachTorturedConfession(Game game, CombatView combat, CombatEffectView eff) {
        eff.subject().ifPresent(subject -> {
            String choice = eff.optionalString(Attributes.OPTION).orElse("YES").trim();
            UUID oppId = combat.opposingMinionId(subject.id());
            if ("YES".equalsIgnoreCase(choice) && game.hasView(oppId)) {
                View opp = game.getView(oppId);
                UUID viewerPlayerId = subject.controllerId();
                UUID oppCtrlId = opp.controllerId();
                if (viewerPlayerId != null && oppCtrlId != null) {
                    CombatShard4StubHelpers.appendCsvToken(
                            combat,
                            Attributes.TORTURED_CONFESSION_REVEALED_HAND,
                            viewerPlayerId + ":" + oppCtrlId);
                    PlayerView oppCtrl = game.view().player(oppCtrlId);
                    String actorName = subject.optionalCard().map(Card::name).orElse("Vampire");
                    combat.recordCombatLog("CARD", subject.id(),
                            actorName + " uses Tortured Confession to look at opponent's hand ("
                                    + oppCtrl.hand().size() + " cards)");
                }
            }
            combat.enterEndOfCombat();
        });
    }

    // -------------------------------------------------------------------------
    // Touch of Oblivion (102283)
    // -------------------------------------------------------------------------

    /**
     * Resolves the unlock-phase counter burn for {@code Touch of Oblivion [obl]} ({@code 102283}):
     * burns 1 counter only when the host is locked and not already prevented from unlocking by
     * another effect, cleanly burning the card to ash heap when its counters reach 0.
     *
     * @param game current game instance
     * @param card attached {@code Touch of Oblivion} card view
     */
    public static void resolveTouchOfOblivionUnlock(Game game, View card) {
        if (game == null || card == null || !card.isInPlay() || card.isContested()) {
            return;
        }
        int counters = card.optionalInteger(Attributes.COUNTERS, 0);
        if (counters <= 0) {
            return;
        }
        card.attachedTo()
                .filter(host -> host.isInPlay()
                        && host.optionalBoolean(Attributes.LOCKED, false)
                        && !host.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)
                        && host.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value() <= 1)
                .ifPresent(host -> {
                    int remaining = counters - 1;
                    if (remaining > 0) {
                        card.set(Attributes.COUNTERS, remaining);
                    } else {
                        card.set(Attributes.COUNTERS, (String) null);
                        StandardGameActions.burnPermanentToAshHeap(game, card);
                    }
                });
    }

    /**
     * Resolves {@code Touch of Oblivion [OBL]} ({@code 102283}): sends an opposing vampire to
     * torpor (respecting {@code Undead Persistence} / {@code Undying Tenacity} per
     * {@code [LSJ 20090622-2]}), burns an opposing ally (or mortal-ally vampire), and has no
     * effect on an opposing Imbued.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking vampire view
     * @param opposing opposing declared strike
     */
    public static void resolveTouchOfOblivionSuperior(
            Game game, CombatView combat, View striker, DeclaredStrike opposing) {
        if (opposing.kind() == StrikeKind.DODGE) {
            return;
        }
        UUID oppId = combat.opposingMinionId(striker.id());
        if (!game.hasView(oppId)) {
            return;
        }
        View opp = game.getView(oppId);
        boolean alreadyBurned = combat.pendingRegionChange(oppId)
                .map(c -> c.targetRegion() == Region.ASH_HEAP || c.targetRegion() == Region.REMOVED)
                .orElse(false);
        if (alreadyBurned) {
            return;
        }
        if (opp.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false) || isAlly().test(game, opp)) {
            combat.recordPendingRegionChange(new PendingRegionChange(
                    oppId, Region.ASH_HEAP, RegionChangeCause.UNMENDED_DAMAGE));
        } else if (isVampire().test(game, opp)) {
            if (!combat.hasUndeadPersistence(oppId)) {
                combat.recordPendingRegionChange(new PendingRegionChange(
                        oppId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        }
    }

    // -------------------------------------------------------------------------
    // Tracker's Mark (102003) & Unholy Penance (102072)
    // -------------------------------------------------------------------------

    /**
     * Tests whether the opposing combatant has lost blood or life due to damage in the current
     * combat for {@code Tracker's Mark} ({@code 102003}).
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> opposingLostBloodOrLifeToDamageInCombat() {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> {
                    UUID oppId = c.opposingMinionId(subject.id());
                    return c.bloodLostToDamageThisRound(oppId) > 0
                            || c.bloodLostToDamageThisCombat(oppId) > 0;
                })
                .orElse(false);
    }

    /**
     * Builds the provided {@code Ⓓ enter combat} action for {@code Tracker's Mark}
     * ({@code 102003}): usable by the Salubri antitribu marker when the marked host is a ready
     * Tremere or Baali controlled by another Methuselah, counting as requiring Salubri antitribu
     * ({@code [LSJ 20080604]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder trackersMarkEnterCombatAction() {
        return GameActionDefinitionBuilder.create("102003:enter_combat")
                .name("Tracker's Mark: Enter Combat")
                .action(ActionDefinition.builder("102003:enter_combat")
                        .enterCombat()
                        .directed(true)
                        .requiredClan("Salubri antitribu")
                        .resolveAction((game, action) -> action.sourceCard()
                                .filter(c -> c.isInPlay() && !c.isContested())
                                .flatMap(View::attachedTo)
                                .filter(host -> host.isInPlay()
                                        && !host.isAnyContested()
                                        && host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .ifPresent(host -> CombatView.createFromAction(game, action, host.id(), false)))
                        .build())
                .assignable(vampireOfClan(Clan.SALUBRI_ANTITRIBU))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && Optional.of(subject.id()).equals(provider.optionalId(Attributes.TRACKERS_MARK_MARKER))
                        && isReadyAndUnlocked().test(game, subject)
                        && inPhase(Phase.MINION).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && inWindow(GameWindow.MINION_PHASE_ACTION).test(game, subject)
                        && noActiveGameAction().test(game, subject)
                        && provider.attachedTo()
                        .filter(host -> host.isInPlay()
                                && !host.isAnyContested()
                                && !Objects.equals(subject.controllerId(), host.controllerId())
                                && host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && isVampire().test(game, host)
                                && (hasClan(Clan.TREMERE).test(game, host)
                                || hasClan(Clan.BAALI).test(game, host)))
                        .isPresent())
                .evaluate((game, av) -> av.provider().flatMap(View::attachedTo).ifPresent(host -> {
                    av.set(Attributes.TARGET_MINION, host.id());
                    av.set(Attributes.TARGET_PLAYER, host.controllerId());
                }));
    }

    /**
     * Builds the host {@code +1 stealth} undirected burn action shared by attached
     * {@code Tracker's Mark} ({@code 102003}) and {@code Unholy Penance} ({@code 102072}), reading
     * the attached card via {@code action.sourceCard()} (backed by {@code sourceCardId()}).
     *
     * @param id   KRCG card identifier
     * @param name display name of the card
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnAttachedCardAction(String id, String name) {
        return GameActionDefinitionBuilder.create(id + ":burn")
                .name("Burn " + name)
                .action(ActionDefinition.builder(id + ":burn")
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.sourceCard()
                                .filter(View::isInPlay)
                                .ifPresent(card -> {
                                    card.set(Attributes.TRACKERS_MARK_MARKER, (UUID) null);
                                    card.set(Attributes.UNHOLY_PENANCE_OWNER, (UUID) null);
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                }))
                        .build())
                .assignable(isMinion())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        noActiveGameAction()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && Objects.equals(provider.attachedToId().orElse(null), subject.id()));
    }

    /**
     * Queues {@code Unholy Penance [PRE]} ({@code 102072}) for post-combat attachment onto the
     * opposing minion via {@link Attributes#UNHOLY_PENANCE_PENDING} (unconditionally even if the
     * opponent dodged, and canceled automatically if combat continues or another combat is queued
     * per {@code [RTR 20020501]} / {@code [ANK 20250613-2]}).
     *
     * @param game    current game instance
     * @param combat  active combat view
     * @param striker striking vampire view
     * @param source  strike combat effect view
     */
    public static void queueUnholyPenanceAttach(
            Game game, CombatView combat, View striker, View source) {
        if (source == null || striker == null) {
            return;
        }
        UUID oppId = combat.opposingMinionId(striker.id());
        UUID cardId = source.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (cardId != null && oppId != null && game.hasView(cardId)) {
            CombatShard4StubHelpers.appendCsvToken(
                    combat,
                    Attributes.UNHOLY_PENANCE_PENDING,
                    cardId + ":" + striker.id() + ":" + oppId);
        }
    }

    // -------------------------------------------------------------------------
    // Tranquility (102008)
    // -------------------------------------------------------------------------

    /**
     * Builds the non-combatant frenzy cancellation action for {@code Tranquility} ({@code 102008}).
     *
     * @param superior   {@code true} for {@code [DOM]}, {@code false} for {@code [dom]}
     * @param pressEndId combat effect definition ID for the optional {@code [DOM]} press to end
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tranquilityCancelAction(boolean superior, String pressEndId) {
        return GameActionDefinitionBuilder.create()
                .combat()
                .nonCombatant()
                .cancelWindow()
                .assignable(superior
                        ? net.vekn.vtes.cards.CardRequirements.vampireWithSuperior("dom")
                        : net.vekn.vtes.cards.CardRequirements.vampireWith("dom"))
                .usable(allOf(isReady(), (game, subject) -> {
                    if (game == null || subject == null
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat != null && combat.isCombatant(subject.id())) {
                        return false;
                    }
                    return game.view().currentGameAction()
                            .flatMap(LibraryCardSupport::cancelWindowCard)
                            .map(Card::isFrenzy)
                            .orElse(false);
                }))
                .usable(StandardGameActions.handProviderUsable())
                .evaluate((game, av) -> {
                    if (superior) {
                        CombatView combat = game.view().currentCombat().orElse(null);
                        GameActionView parent = av.parent();
                        if (combat != null && parent != null) {
                            UUID targetId = resolveFrenzyTarget(combat, parent);
                            if (targetId != null && combat.isCombatant(targetId)) {
                                CombatCardHelpers.attachCombatSubEffect(
                                        game, combat, pressEndId, CombatEffectDuration.ROUND,
                                        targetId, 1, "102008");
                            }
                        }
                    }
                    av.cancelParent();
                });
    }

    private static UUID resolveFrenzyTarget(CombatView combat, GameActionView parent) {
        UUID explicitTarget = parent.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (explicitTarget != null) {
            return explicitTarget;
        }
        UUID parentSubject = parent.subjectId().orElse(null);
        if (parentSubject != null
                && parent.definition().type() == GameActionType.COMBAT
                && combat.isCombatant(parentSubject)) {
            return combat.opposingMinionId(parentSubject);
        }
        return parentSubject;
    }

    // -------------------------------------------------------------------------
    // Twisting the Knife (102051)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code packet} is an own hand-strike or melee-weapon-strike damage packet
     * inflicted by {@code strikerId} onto {@code oppId}.
     *
     * @param game      current game instance
     * @param strikerId striking vampire UUID
     * @param oppId     opposing combatant UUID
     * @param packet    candidate pending damage packet
     * @return {@code true} when eligible for {@code Twisting the Knife} ({@code 102051})
     */
    public static boolean isOwnHandOrMeleePacket(
            Game game, UUID strikerId, UUID oppId, DamagePacket packet) {
        if (packet == null
                || !oppId.equals(packet.targetMinionId())
                || packet.sourceKind() != DamageSourceKind.MINION
                || !strikerId.equals(packet.sourceEntityId())) {
            return false;
        }
        if (packet.fromHandStrike()) {
            return true;
        }
        UUID weaponId = packet.weaponEntityId();
        return weaponId != null
                && game.hasView(weaponId)
                && game.getView(weaponId).optionalCard()
                .flatMap(Card::weaponDefinition)
                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                .orElse(false);
    }

    /**
     * Tests whether {@code subject} is currently inflicting 3 or more unprevented hand/melee strike
     * damage ({@code [LSJ 20020215]}) for {@code Twisting the Knife} ({@code 102051}).
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> twistingTheKnifeInflictedThreePlus() {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> {
                    UUID oppId = c.opposingMinionId(subject.id());
                    return c.pendingDamagePackets().stream()
                            .filter(p -> isOwnHandOrMeleePacket(game, subject.id(), oppId, p))
                            .mapToInt(DamagePacket::remaining)
                            .sum() >= 3;
                })
                .orElse(false);
    }

    /**
     * Boosts the first matching unprevented own hand/melee strike packet by {@code delta} using
     * {@link DamagePacket#withInitialAmount(int)} so all packet flags and metadata are preserved.
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param strikerId striking vampire UUID
     * @param delta     positive damage increment
     */
    public static void boostOwnHandOrMeleePacket(
            Game game, CombatView combat, UUID strikerId, int delta) {
        UUID oppId = combat.opposingMinionId(strikerId);
        for (DamagePacket p : combat.pendingDamagePackets()) {
            if (isOwnHandOrMeleePacket(game, strikerId, oppId, p) && p.remaining() > 0) {
                combat.updateDamagePacket(p.withInitialAmount(p.initialAmount() + delta));
                return;
            }
        }
    }

    // -------------------------------------------------------------------------
    // Vitae Block (102127)
    // -------------------------------------------------------------------------

    /**
     * Builds the bounded blood-transfer choice argument ({@code 0..min(maxBlood, oppBlood)}) for
     * {@code Vitae Block [obe]/[OBE]} ({@code 102127}).
     *
     * @param maxBlood maximum blood movable ({@code 2} for {@code [obe]}, {@code 3} for {@code [OBE]})
     * @return configured {@link NumberRangeArgument}
     */
    public static NumberRangeArgument vitaeBlockAmountArgument(int maxBlood) {
        return NumberRangeArgument.builder(Attributes.AMOUNT)
                .description("Choose how much blood to move from the opposing vampire")
                .min(0)
                .max(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> Math.min(maxBlood, opp.optionalInteger(Attributes.BLOOD, 0)))
                        .orElse(0))
                .unit("blood")
                .build();
    }

    /**
     * Attaches {@code Vitae Block [obe]/[OBE]} ({@code 102127}) in play and moves the chosen
     * blood amount (clamped to {@code 0..min(maxBlood, oppBlood)}) from the opposing vampire onto
     * the card.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param eff      attached combat effect view
     * @param maxBlood maximum blood movable
     */
    public static void attachVitaeBlockObe(
            Game game, CombatView combat, CombatEffectView eff, int maxBlood) {
        eff.subject().ifPresent(s -> {
            View opp = game.getView(combat.opposingMinionId(s.id()));
            int oppBlood = opp.optionalInteger(Attributes.BLOOD, 0);
            int requested = eff.optionalInteger(Attributes.AMOUNT, maxBlood);
            int moved = Math.max(0, Math.min(Math.min(maxBlood, oppBlood), requested));
            if (moved > 0) {
                StandardGameActions.payBlood(opp, moved);
            }
            eff.optionalId(Attributes.SOURCE_CARD)
                    .flatMap(cid -> CombatCardHelpers.findView(game, cid))
                    .ifPresent(card -> {
                        card.set(Attributes.BLOOD, moved);
                        card.set(Attributes.TARGET_MINION, opp.id());
                        card.moveTo(Region.IN_PLAY);
                        PlayerView ctrl = game.view().player(s.controllerId());
                        ctrl.attachView(card);
                        ctrl.reconcile();
                    });
        });
    }

    /**
     * Resolves {@code Vitae Block}'s ({@code 102127}) unlock-phase blood return and burn,
     * verifying the target vampire is still in play and clearing stale attributes before burning.
     *
     * @param game current game instance
     * @param src  in-play {@code Vitae Block} card view
     */
    public static void resolveVitaeBlockUnlockReturn(Game game, View src) {
        int stored = src.optionalInteger(Attributes.BLOOD, 0);
        if (stored > 0) {
            src.optionalId(Attributes.TARGET_MINION)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(View::isInPlay)
                    .ifPresent(opp -> StandardGameActions.gainBloodCapped(opp, stored));
        }
        src.set(Attributes.BLOOD, (String) null);
        src.set(Attributes.TARGET_MINION, (UUID) null);
        StandardGameActions.burnPermanentToAshHeap(game, src);
    }

    // -------------------------------------------------------------------------
    // Voracious Vermin (102266)
    // -------------------------------------------------------------------------

    /**
     * Builds the optional opposing weapon choice argument for {@code Voracious Vermin [ANI]}
     * ({@code 102266}), automatically skipped when the opposing minion has no weapons.
     *
     * @return conditional 0..1 {@link GameActionArgument}
     */
    public static GameActionArgument voraciousVerminWeaponArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an opposing weapon to burn with the additional strike")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> CombatCardHelpers.weaponsOn(opp).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build()
                .when(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> !CombatCardHelpers.weaponsOn(opp).isEmpty())
                        .orElse(false));
    }

    /**
     * Resolves {@code Voracious Vermin [ANI]}'s ({@code 102266}) additional ranged burn-weapon
     * strike, honoring the chosen weapon if still attached and uncontested, falling back to the
     * opposing struck weapon or first attached weapon, and burning cleanly via
     * {@link StandardGameActions#burnPermanentToAshHeap(Game, View)}.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking vampire view
     * @param source   additional strike combat effect view
     * @param opposing opposing declared strike
     */
    public static void resolveVoraciousVerminBurnWeapon(
            Game game, CombatView combat, View striker, View source, DeclaredStrike opposing) {
        if (opposing.kind() == StrikeKind.DODGE) {
            return;
        }
        View opponent = game.getView(combat.opposingMinionId(striker.id()));
        Optional<View> targetWeapon = Optional.ofNullable(source)
                .flatMap(s -> s.optionalId(Attributes.TARGET_CARD))
                .flatMap(id -> opponent.attachedViews().stream()
                        .filter(v -> id.equals(v.id()) && v.isInPlay() && !v.isContested()
                                && v.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                        .findFirst())
                .or(() -> opposing.optionalWeaponCardId()
                        .flatMap(id -> opponent.attachedViews().stream()
                                .filter(v -> id.equals(v.id()) && v.isInPlay() && !v.isContested())
                                .findFirst()))
                .or(() -> CombatCardHelpers.weaponsOn(opponent).stream().findFirst());
        targetWeapon.ifPresent(weapon -> StandardGameActions.burnPermanentToAshHeap(game, weapon));
    }

    // -------------------------------------------------------------------------
    // Wall of Filth (102347)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} can burn the attached {@code Wall of Filth} ({@code 102347})
     * {@code provider} in {@link CombatStep#DAMAGE_RESOLUTION} to prevent pending damage, checking
     * packet prevention filters (normal-only at inferior, normal/aggravated at superior, excluding
     * unpreventable damage).
     *
     * @param game     current game instance
     * @param provider attached {@code Wall of Filth} card view
     * @param subject  host vampire view
     * @return {@code true} when usable
     */
    public static boolean canBurnWallOfFilth(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay() || provider.isContested()
                || !Objects.equals(provider.attachedToId().orElse(null), subject.id())) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null
                || combat.step() != CombatStep.DAMAGE_RESOLUTION
                || !combat.isCombatant(subject.id())) {
            return false;
        }
        boolean superior = DisciplineLevel.SUPERIOR.equals(
                provider.optionalEnum(Attributes.EFFECT_LEVEL, DisciplineLevel.class, null));
        Set<String> discs = Set.of("pro", "tha");
        return combat.pendingDamagePackets().stream().anyMatch(p ->
                subject.id().equals(p.targetMinionId())
                        && p.remaining() > 0
                        && !p.unpreventable()
                        && !p.onlyEquipmentOrStrikePreventable()
                        && (superior || p.damageType() == DamageType.NORMAL)
                        && p.allowsPreventionByDisciplines(discs));
    }

    /**
     * Resolves burning {@code Wall of Filth} ({@code 102347}) to attach a {@link CombatEffectDuration#STRIKE}
     * prevention effect and cleanly burn the card to ash heap (clearing {@link Attributes#EFFECT_LEVEL}).
     *
     * @param game       current game instance
     * @param actionView resolving burn action view
     */
    public static void resolveBurnWallOfFilth(Game game, GameActionView actionView) {
        CombatView combat = game.view().mandatoryCurrentCombat();
        View subject = actionView.subject().orElse(null);
        View card = actionView.provider()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .orElseGet(() -> subject == null ? null : subject.attachedViews().stream()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .findFirst()
                        .orElse(null));
        if (subject == null || card == null) {
            return;
        }
        boolean superior = DisciplineLevel.SUPERIOR.equals(
                card.optionalEnum(Attributes.EFFECT_LEVEL, DisciplineLevel.class, null));
        CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(superior ? "102347:prevent_sup" : "102347:prevent_inf")
                .duration(CombatEffectDuration.STRIKE)
                .usesRemaining(1)
                .index(combat.nextEffectSequence())
                .subjectId(subject.id())
                .sourceCardId(card.id())
                .cardId("102347")
                .build();
        card.set(Attributes.EFFECT_LEVEL, (String) null);
        StandardGameActions.burnPermanentToAshHeap(game, card);
        combat.reconcile();
    }

    /**
     * Builds the {@link CombatEffectDuration#STRIKE} damage-prevention effect definition for
     * {@code Wall of Filth} ({@code 102347}).
     *
     * @param defId    effect definition ID
     * @param superior {@code true} for normal+aggravated prevention, {@code false} for normal-only
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder wallOfFilthPreventEffect(String defId, boolean superior) {
        DamagePreventionSpec.Builder spec = DamagePreventionSpec.builder("prevent")
                .amount(2)
                .duration(CombatEffectDuration.STRIKE)
                .allowedSources(
                        DamageSourceKind.MINION,
                        DamageSourceKind.RETAINER,
                        DamageSourceKind.CARD)
                .usage(CombatGrantUsage.SINGLE_USE);
        if (superior) {
            spec.allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED);
        } else {
            spec.allowedTypes(DamageType.NORMAL);
        }
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .preventionSpec(spec.build());
    }

    // -------------------------------------------------------------------------
    // Weighted Walking Stick (102169) & Zip Gun (102208)
    // -------------------------------------------------------------------------

    /**
     * Tests that neither equipment nor weapons are forbidden for {@code subject} in the active
     * combat.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> notEquipmentOrWeaponForbidden() {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .map(c -> !c.isEquipmentForbidden(subject.id()) && !c.isWeaponForbidden(subject.id()))
                .orElse(false);
    }

    /**
     * Resolves {@code Weighted Walking Stick} ({@code 102169}) strike: respects weapon
     * suppression ({@code [LSJ 20100519]}), queues {@code strength + 1} normal damage tagged with
     * {@code weaponEntityId}, and attaches the {@code 102169:counter_burn} sub-effect so counter
     * burning runs in {@code onDamageQueued} after melee modifiers/reductions and before damage
     * prevention.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking minion view
     * @param source   attached {@code Weighted Walking Stick} weapon card view
     * @param opposing opposing declared strike
     */
    public static void resolveWeightedWalkingStickStrike(
            Game game, CombatView combat, View striker, View source, DeclaredStrike opposing) {
        if (opposing.kind() == StrikeKind.DODGE
                || opposing.kind() == StrikeKind.COMBAT_ENDS
                || combat.isWeaponDamageSuppressedThisRound(striker.id())
                || (source != null && combat.isWeaponIdSuppressedThisRound(source.id()))) {
            return;
        }
        int baseAmount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
        if (baseAmount > 0) {
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(combat.opposingMinionId(striker.id()))
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(striker.id())
                    .sourceCardId("102169")
                    .weaponEntityId(source != null ? source.id() : null)
                    .damageType(DamageType.NORMAL)
                    .initialAmount(baseAmount)
                    .build());
        }
        if (source != null && source.isInPlay()) {
            boolean alreadyAttached = combat.attachedEffects().stream()
                    .anyMatch(e -> "102169:counter_burn".equals(e.definition().id())
                            && Objects.equals(source.id(), e.sourceCardId().orElse(null)));
            if (!alreadyAttached) {
                CombatEffectView.builder(game)
                        .combatId(combat.id())
                        .definitionId("102169:counter_burn")
                        .duration(CombatEffectDuration.COMBAT)
                        .usesRemaining(-1)
                        .index(combat.nextEffectSequence())
                        .subjectId(striker.id())
                        .sourceCardId(source.id())
                        .cardId("102169")
                        .build();
                combat.reconcile();
            }
        }
    }

    /**
     * Runs in {@code onDamageQueued} for {@code Weighted Walking Stick} ({@code 102169}): burns 1
     * counter for each point of post-modifier strike damage inflicted by the stick (even if later
     * prevented or against an immune target per {@code [ANK 20210324-1]}, but not reduced/suppressed
     * damage per {@code [LSJ 20100519]}), burning the stick cleanly to ash heap when counters hit 0
     * ({@code [ANK 20201229-2]}).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param eff    attached {@code 102169:counter_burn} effect view
     */
    public static void applyWeightedWalkingStickCounterBurn(
            Game game, CombatView combat, CombatEffectView eff) {
        UUID strikerId = eff.subjectId().orElse(null);
        UUID stickId = eff.sourceCardId().orElse(null);
        if (strikerId == null || stickId == null || !game.hasView(stickId)) {
            return;
        }
        View stick = game.getView(stickId);
        if (!stick.isInPlay()) {
            return;
        }
        int totalInflicted = 0;
        for (DamagePacket p : combat.pendingDamagePackets()) {
            if (stickId.equals(p.weaponEntityId())
                    && !strikerId.equals(p.targetMinionId())
                    && p.initialAmount() > 0) {
                String pktKey = "102169:pkt:" + stickId + ":" + p.packetId();
                if (!combat.hasRoundUsedAction(pktKey)) {
                    combat.markRoundUsedAction(pktKey);
                    totalInflicted += p.initialAmount();
                }
            }
        }
        if (totalInflicted > 0) {
            int remaining = Math.max(0, stick.optionalInteger(Attributes.COUNTERS, 0) - totalInflicted);
            if (remaining > 0) {
                stick.set(Attributes.COUNTERS, remaining);
            } else {
                stick.set(Attributes.COUNTERS, (String) null);
                stick.set(Attributes.ACTS_AS_EQUIPMENT_IN_PLAY, (String) null);
                StandardGameActions.burnPermanentToAshHeap(game, stick);
            }
        }
    }

    /**
     * Resolves {@code Zip Gun} ({@code 102208}) strike: queues 1 environmental recoil damage
     * ({@link DamageSourceKind#CARD}) to the bearer once per combat per gun
     * ({@code [LSJ 19970801] [LSJ 20100310]}), then queues 1R normal damage to the opposing minion
     * when not dodged or ended by S:CE.
     *
     * @param combat   active combat view
     * @param striker  striking minion view
     * @param source   attached {@code Zip Gun} weapon card view
     * @param opposing opposing declared strike
     */
    public static void resolveZipGunStrike(
            CombatView combat, View striker, View source, DeclaredStrike opposing) {
        UUID gunId = source != null ? source.id() : null;
        if (gunId != null && !hasZipGunRecoilFired(combat, gunId)) {
            CombatShard4StubHelpers.appendCsvToken(combat, Attributes.ZIP_GUN_RECOIL_USED, gunId.toString());
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(striker.id())
                    .sourceKind(DamageSourceKind.CARD)
                    .sourceEntityId(gunId)
                    .sourceCardId("102208")
                    .weaponEntityId(gunId)
                    .damageType(DamageType.NORMAL)
                    .initialAmount(1)
                    .build());
        }
        if (opposing.kind() != StrikeKind.DODGE && opposing.kind() != StrikeKind.COMBAT_ENDS) {
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(combat.opposingMinionId(striker.id()))
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(striker.id())
                    .sourceCardId("102208")
                    .weaponEntityId(gunId)
                    .damageType(DamageType.NORMAL)
                    .initialAmount(1)
                    .build());
        }
    }

    private static boolean hasZipGunRecoilFired(CombatView combat, UUID gunId) {
        String raw = combat.optionalString(Attributes.ZIP_GUN_RECOIL_USED).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        String token = gunId.toString();
        for (String part : raw.split(",")) {
            if (token.equals(part.trim())) {
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Withering (102188)
    // -------------------------------------------------------------------------

    /**
     * Builds the {@code [thn]}/{@code [THN]} strike combat effect for {@code Withering}
     * ({@code 102188}): inflicts hand-strike damage tagged with {@code fromHandStrike(true)} and
     * queues deferred post-simultaneous-strike attachment via
     * {@link Attributes#WITHERING_PENDING_ATTACH} ({@code [LSJ 20020211]}).
     *
     * @param defId    combat effect definition ID
     * @param cardId   source card identifier ({@code "102188"})
     * @param superior {@code true} for {@code [THN]}, {@code false} for {@code [thn]}
     * @return configured {@link CombatEffectDefinition}
     */
    public static CombatEffectDefinition witheringThnEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.HAND_STRIKE)
                        .allowedRanges(LibraryCardSupport.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                                    + combat.handStrikeDamageBonus(striker.id()));
                            if (dmg > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(cardId)
                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                        .initialAmount(dmg)
                                        .fromHandStrike(true)
                                        .build());
                            }
                            if (source != null) {
                                UUID cardEntityId = source.optionalId(Attributes.SOURCE_CARD).orElse(null);
                                if (cardEntityId != null && game.hasView(cardEntityId)) {
                                    CombatShard4StubHelpers.appendCsvToken(
                                            combat,
                                            Attributes.WITHERING_PENDING_ATTACH,
                                            cardEntityId + ":" + oppId + ":" + superior);
                                }
                            }
                        })
                        .build())
                .build();
    }

    /**
     * Builds the optional opposing Master: Discipline choice argument for {@code Weakness [QUI]}
     * ({@code 102163}), automatically skipped when the opposing vampire has no uncontested
     * Master: Discipline cards.
     *
     * @param isMasterDiscipline predicate identifying Master: Discipline card views
     * @return conditional 0..1 {@link GameActionArgument}
     */
    public static GameActionArgument optionalOpposingMasterDisciplineArgument(
            java.util.function.Predicate<View> isMasterDiscipline) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a Master: Discipline card on the opposing vampire to burn")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> opp.attachedViews().stream()
                                .filter(v -> v.isInPlay() && !v.isContested() && isMasterDiscipline.test(v))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build()
                .when(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> opp.attachedViews().stream()
                                .anyMatch(v -> v.isInPlay() && !v.isContested() && isMasterDiscipline.test(v)))
                        .orElse(false));
    }

    /**
     * Builds the press-grant effect definition for {@code Twisting the Knife [POT]} ({@code 102051}).
     *
     * @param defId    combat effect definition ID
     * @param superior {@code true} for {@code [POT]}, {@code false} for {@code [pot]}
     * @return configured {@link CombatEffectDefinition}
     */
    public static CombatEffectDefinition twistingKnifeEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .onAttach((game, combat, eff) -> eff.subjectId()
                        .ifPresent(sid -> boostOwnHandOrMeleePacket(game, combat, sid, 1)));
        if (superior) {
            b.pressGrant(PressGrant.builder("twist_press")
                    .direction(PressDirection.EITHER)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b.build();
    }
}
