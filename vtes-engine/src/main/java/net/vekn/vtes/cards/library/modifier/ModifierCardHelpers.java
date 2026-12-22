package net.vekn.vtes.cards.library.modifier;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.ActionModifierReactionHelpers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared templates, predicates, and helpers for Modifier library cards.
 */
public final class ModifierCardHelpers {

    private ModifierCardHelpers() {
    }

    static final String ACTION_MODIFIER_TYPE = "Action Modifier";

    static final String AM_REACT_TYPE = "Action Modifier / Reaction";

    static final String AM_TYPE = "Action Modifier";

    static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);

    static final String ORUN_CARD_ID = "101331";

    static BiPredicate<Game, View> afterSuccessfulAction() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::outcome)
                .filter(o -> o == ActionOutcome.SUCCESSFUL)
                .isPresent();
    }

    static void attachKholo(Game game, View subject, UUID cardId, String clan) {
        if (game == null || subject == null || cardId == null || !game.hasView(cardId)) {
            return;
        }
        View card = game.getView(cardId);
        card.set(Attributes.CONTROLLER, subject.controllerId());
        card.moveTo(Region.IN_PLAY);
        subject.attachView(card);
        game.checkContest(card);
        game.checkTitleContest(Title.KHOLO, null, clan);
        game.reconcile();
    }

    static GameActionDefinitionBuilder cancelFrenzyOnSelfAction(String defId, String name) {
        return GameActionDefinitionBuilder.create(defId)
                .name(name)
                .use()
                .assignable(vampireWith("abo"))
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(
                        isReady(),
                        inWindow(GameWindow.CANCEL_WINDOW),
                        hasPriority(),
                        (game, subject) -> {
                            GameActionView ga = game.view().currentGameAction().orElse(null);
                            if (ga == null
                                    || !ga.provider().flatMap(View::optionalCard).map(Card::isFrenzy).orElse(false)) {
                                return false;
                            }
                            if (subject == null) {
                                return false;
                            }
                            if (Optional.of(subject.id()).equals(ga.subjectId())
                                    || Optional.of(subject.id())
                                    .equals(ga.optionalId(Attributes.TARGET_MINION))) {
                                return true;
                            }
                            // [LSJ 20051113]: Combat frenzy cards played by opposing combatant (e.g. Terror Frenzy)
                            return ga.definition().type() == GameActionType.COMBAT
                                    && game.view().currentCombat()
                                    .filter(c -> ga.subjectId()
                                            .map(casterId -> subject.id().equals(c.opposingMinionId(casterId)))
                                            .orElse(false))
                                    .isPresent();
                        }))
                .evaluate((game, av) -> {
                    GameActionView parent = av.parent();
                    if (parent != null && parent.definition().type() != GameActionType.ACTION) {
                        parent.set(Attributes.COST_STILL_PAID, true);
                    }
                    av.cancelParent();
                    av.provider().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        card.optionalId(Attributes.OWNER)
                                .map(game.view()::player)
                                .ifPresent(PlayerView::reconcile);
                    });
                });
    }

    static int countOrunOn(View subject) {
        if (subject == null) {
            return 0;
        }
        return (int) subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> ORUN_CARD_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    static AttributeEffect deltaEffect(String attribute, int delta, String description) {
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

    static void endActionImmediately(Game game, ActionView action, View subject) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Optional<ReferendumView> refOpt = game.view().currentReferendum();
        if (refOpt.isPresent()) {
            refOpt.get().endUnsuccessfullyAndCleanup();
        } else {
            action.endImmediatelyUnsuccessfully();
        }
    }

    static boolean inActiveNonAutoPassReferendum(Game game) {
        return game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.PRE_POLLING
                        || ref.state() == ReferendumState.POLLING)
                .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                .isPresent();
    }

    static boolean inPoliticalPollingBeforeVotes(Game game) {
        return game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.POLLING)
                .filter(ref -> ref.actionId().isPresent())
                .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                .filter(ref -> ref.castVotes().isEmpty() && ref.castBallots().isEmpty())
                .isPresent();
    }

    static boolean inPoliticalPollingReferendum(Game game) {
        return game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.POLLING)
                .filter(ref -> ref.actionId().isPresent())
                .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                .isPresent();
    }

    static BiPredicate<Game, View> isHuntAction() {
        return (game, s) -> game.view().currentAction()
                .map(a -> a.definition().actionKind() == ActionKind.HUNT)
                .orElse(false);
    }

    static boolean isOldestReadyUntitledLaibonOfClan(Game game, View candidate, String clan) {
        Clan requiredClan = parseClanOrThrow(clan);
        int cap = candidate.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> !v.id().equals(candidate.id()))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> hasSect(Sect.LAIBON).test(game, v))
                .filter(v -> hasClan(requiredClan).test(game, v))
                .filter(v -> !isTitled().test(game, v))
                .noneMatch(v -> v.integerValue(Attributes.CAPACITY, 0).value() > cap);
    }

    private static Clan parseClanOrThrow(String clan) {
        return Clan.fromName(clan)
                .orElseThrow(() -> new IllegalArgumentException("Unknown clan: " + clan));
    }

    static boolean isPreyPlayer(Game game, UUID controllerId, UUID targetPlayerId) {
        if (game == null || controllerId == null || targetPlayerId == null) {
            return false;
        }
        PlayerView ctrl = game.view().player(controllerId);
        return ctrl != null && targetPlayerId.equals(ctrl.prey().id());
    }

    /**
     * Builds a Laibon Kholo title card ({@code Akunanse Kholo 100034}, {@code Guruhi Kholo 100874},
     * {@code Ishtarri Kholo 101011}, {@code Osebo Kholo 101332}): only usable during a referendum,
     * usable by a locked vampire. Attaches to this ready untitled Laibon of {@code clan} (when no
     * older ready untitled Laibon of {@code clan} exists) to grant the unique Laibon title of Kholo
     * (2 votes). Relocates automatically to the oldest ready untitled Laibon of {@code clan} when
     * its host leaves play or an older eligible candidate enters play.
     *
     * @param id   KRCG card identifier
     * @param name card display name
     * @param clan required Laibon clan name
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kholo(String id, String name, String clan) {
        Clan requiredClan = parseClanOrThrow(clan);
        BiPredicate<Game, View> eligibleKholo = (game, subject) -> game != null
                && subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !subject.isContested()
                && hasSect(Sect.LAIBON).test(game, subject)
                && hasClan(requiredClan).test(game, subject)
                && !isTitled().test(game, subject)
                && isOldestReadyUntitledLaibonOfClan(game, subject, clan)
                && inActiveNonAutoPassReferendum(game);

        return CardBuilder.create(id)
                .name(name)
                .type("Action Modifier / Reaction")
                .unique()
                .sect(Sect.LAIBON)
                .clan(clan)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.TITLE;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value.alter(Title.KHOLO.name(), name + " (Kholo, 2 votes)");
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":relocate_leave")
                        .onMinionLeaveReady()
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .ifPresent(card -> relocateKholoIfNeeded(
                                        game, card, clan, ctx.subjectId())))
                        .build())
                .trigger(TriggerDefinitionBuilder.create(id + ":relocate_enter")
                        .type(TriggerType.CARD_ENTER_PLAY)
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .ifPresent(card -> relocateKholoIfNeeded(game, card, clan, null)))
                        .build())
                .trigger(TriggerDefinitionBuilder.create(id + ":relocate_state")
                        .type(TriggerType.STATE_CHECK)
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .ifPresent(card -> relocateKholoIfNeeded(game, card, clan, null)))
                        .build())
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name(name + " (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> attachKholo(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.SOURCE_CARD).orElse(null), clan)))
                        .assignable(allOf(vampireOfClan(requiredClan), vampireOfSect(Sect.LAIBON)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(eligibleKholo)
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                attachKholo(game, av.subject().orElse(null),
                                        av.providerId().orElse(null), clan);
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod_nonacting")
                        .name(name + " (Action Modifier, Non-Acting)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> attachKholo(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.SOURCE_CARD).orElse(null), clan)))
                        .assignable(allOf(vampireOfClan(requiredClan), vampireOfSect(Sect.LAIBON)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(eligibleKholo)
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                attachKholo(game, av.subject().orElse(null),
                                        av.providerId().orElse(null), clan);
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name(name + " (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> attachKholo(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.SOURCE_CARD).orElse(null), clan)))
                        .assignable(allOf(vampireOfClan(requiredClan), vampireOfSect(Sect.LAIBON)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(eligibleKholo)
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                attachKholo(game, av.subject().orElse(null),
                                        av.providerId().orElse(null), clan);
                            }
                        }));
    }

    static void markUsedThisTurn(Game game, View subject, String cardId) {
        if (subject != null) {
            subject.markUsedThisTurn(cardId);
        }
    }

    static CardBuilder modifierCard(String id, String name, String disciplines, int bloodCost) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder b = CardBuilder.create(id).name(name).type(ACTION_MODIFIER_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        return b;
    }

    static BiPredicate<Game, View> notUsedThisTurn(String cardId) {
        return (game, subject) -> subject != null && !subject.isUsedThisTurn(cardId);
    }

    static View opposingCombatCandidate(ActionView action, View subject) {
        if (action == null || subject == null) {
            return null;
        }
        if (subject.id().equals(action.actingMinionId())) {
            return action.blockingMinion().orElse(null);
        }
        if (Optional.of(subject.id()).equals(action.blockingMinionId())) {
            return action.actingMinion();
        }
        return null;
    }

    static BiPredicate<Game, View> outcomeIs(ActionOutcome expected) {
        return (game, subject) -> game != null
                && game.view().currentAction()
                .map(a -> a.outcome().orElse(null) == expected)
                .orElse(false);
    }

    static void relocateKholoIfNeeded(Game game, View kholoCard, String clan, UUID leavingMinionId) {
        if (game == null || kholoCard == null || !kholoCard.isInPlay()) {
            return;
        }
        Clan requiredClan = parseClanOrThrow(clan);
        View currentHost = kholoCard.attachedTo().orElse(null);
        boolean hostLeaving = currentHost != null && currentHost.id().equals(leavingMinionId);
        boolean hostStillValid = currentHost != null
                && !hostLeaving
                && currentHost.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !currentHost.isContested()
                && hasSect(Sect.LAIBON).test(game, currentHost)
                && hasClan(requiredClan).test(game, currentHost);
        int hostCap = hostStillValid ? currentHost.integerValue(Attributes.CAPACITY, 0).value() : -1;

        Optional<View> bestCandidate = game.views()
                .filter(v -> currentHost == null || !v.id().equals(currentHost.id()))
                .filter(v -> !v.id().equals(leavingMinionId))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> hasSect(Sect.LAIBON).test(game, v))
                .filter(v -> hasClan(requiredClan).test(game, v))
                .filter(v -> !isTitled().test(game, v))
                .max(Comparator.comparingInt(v -> v.integerValue(Attributes.CAPACITY, 0).value()));

        if (bestCandidate.isPresent()) {
            View nextHost = bestCandidate.get();
            int nextCap = nextHost.integerValue(Attributes.CAPACITY, 0).value();
            if (!hostStillValid || nextCap > hostCap) {
                if (currentHost != null) {
                    currentHost.detachView(kholoCard);
                }
                kholoCard.set(Attributes.CONTROLLER, nextHost.controllerId());
                nextHost.attachView(kholoCard);
                game.checkTitleContest(Title.KHOLO, null, clan);
                game.reconcile();
            }
        }
    }

    static final String AYE_CARD_ID = "100120";

    /**
     * Returns all ready, unlocked, uncontested {@code Aye} ({@code 100120}) cards attached to {@code subject}.
     *
     * @param subject candidate Laibon minion view
     * @return list of unlocked attached {@code Aye} views
     */
    static List<View> unlockedAyeOn(View subject) {
        if (subject == null) {
            return List.of();
        }
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && AYE_CARD_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
    }

    /**
     * Returns {@code true} when the current {@link GameWindow#CANCEL_WINDOW} parent action is a
     * reaction card played by an ally or a vampire with capacity 6 or less
     * (for {@code Approximation of Loyalty [PRE]} {@code 100078}).
     *
     * @param game current game instance
     * @return {@code true} if cancellable by {@code Approximation of Loyalty [PRE]}
     */
    static boolean isReactionPlayedByCap6OrAlly(Game game) {
        if (game == null || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            return false;
        }
        GameActionView ga = game.view().currentGameAction().orElse(null);
        if (ga == null || ga.definition().type() != GameActionType.REACTION) {
            return false;
        }
        View subject = ga.subject().orElse(null);
        if (subject == null) {
            return false;
        }
        if (isAlly().test(game, subject)) {
            return true;
        }
        return isVampire().test(game, subject)
                && subject.integerValue(Attributes.CAPACITY, 0).value() <= 6;
    }

    /**
     * Returns {@code true} when {@code game} is in {@link GameWindow#CANCEL_WINDOW} and the parent
     * action is a reaction card requiring Auspex or Dementation ({@code False Resonance} {@code 100697}).
     *
     * @param game current game instance
     * @return {@code true} if cancellable by {@code False Resonance}
     */
    static boolean isReactionRequiringAusOrDem(Game game) {
        return ActionModifierReactionHelpers.isCancelWindowAusOrDemReaction(game);
    }

    private static final Set<String> MORTAL_ALLY_CARD_IDS = Set.of(
            "100083", "100090", "100259", "100276", "100298", "100434", "100607", "100661",
            "100844", "100875", "100983", "101063", "101094", "101129", "101197", "101231",
            "101250", "101270", "101411", "101412", "101650", "101687", "101799", "101910",
            "101961", "102087", "102173", "102202", "102217", "102234", "102235", "102237",
            "102239", "102245", "102367", "102380", "102389");

    /**
     * Returns {@code true} if {@code card} is a mortal ally library card (not a monster/ghoul/wraith/zombie/demon/etc.).
     *
     * @param card candidate library card
     * @return {@code true} if mortal ally
     */
    static boolean isMortalAllyCard(Card card) {
        if (card == null || !"Ally".equals(card.get(Card.TYPE))) {
            return false;
        }
        String sub = card.get(Card.SUBTYPE);
        return "Mortal".equalsIgnoreCase(sub) || MORTAL_ALLY_CARD_IDS.contains(card.id());
    }

    /**
     * Returns {@code true} when {@code action} is an action to equip with a weapon, optionally restricted
     * to weapons played from hand and/or non-unique melee weapons.
     *
     * @param action             ongoing action view
     * @param fromHandOnly       {@code true} to require the weapon card be played from hand
     * @param nonUniqueMeleeOnly {@code true} to require a non-unique melee weapon
     * @return {@code true} when the action matches
     */
    static int cardBloodCost(Card card) {
        if (card == null) {
            return 0;
        }
        String raw = card.get(Card.BLOOD_COST);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    static int cardPoolCost(Card card) {
        if (card == null) {
            return 0;
        }
        String raw = card.get(Card.POOL_COST);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    static boolean isWeaponEquipAction(ActionView action, boolean fromHandOnly, boolean nonUniqueMeleeOnly) {
        if (action == null) {
            return false;
        }
        Card sourceCard = action.sourceCard().flatMap(View::optionalCard).orElse(null);
        if (sourceCard != null && "Equipment".equals(sourceCard.get(Card.TYPE))) {
            WeaponDefinition weapon = sourceCard.weaponDefinition().orElse(null);
            if (weapon == null) {
                return false;
            }
            if (nonUniqueMeleeOnly
                    && (sourceCard.isUnique() || weapon.weaponType() != WeaponDefinition.WeaponType.MELEE)) {
                return false;
            }
            return true;
        }
        if (fromHandOnly || nonUniqueMeleeOnly) {
            return false;
        }
        // [ANK 20170326]: [val] Gift of Bellona can also be used when fetching a weapon from another minion.
        return action.actionKind() == ActionKind.EQUIP
                && action.targetCard()
                .flatMap(View::optionalCard)
                .flatMap(Card::weaponDefinition)
                .isPresent();
    }

    /**
     * Tests whether {@code action} qualifies for {@code The Grandest Trick} ({@code 100849}):
     * does not cost blood and does not require a vampire, clan, or Discipline.
     *
     * @param game   current game instance
     * @param action ongoing action view
     * @return {@code true} when eligible
     */
    static boolean actionAllowsGrandestTrick(Game game, ActionView action) {
        if (game == null || action == null) {
            return false;
        }
        Card card = action.sourceCard().flatMap(View::optionalCard).orElse(null);
        if (card != null) {
            if (cardBloodCost(card) > 0) {
                return false;
            }
            if (card.get(Attributes.CLAN) != null && !card.get(Attributes.CLAN).isBlank()) {
                return false;
            }
            for (String d : Disciplines.ALL) {
                if (card.get(d) != null) {
                    return false;
                }
            }
            String cardId = card.id();
            GameActionDefinition def = game.gameActionDefinitions().findById(action.definition().id()).orElse(null);
            if (def != null && def.requiredDisciplines() != null && !def.requiredDisciplines().isEmpty()) {
                return false;
            }
            // Political action cards and vampire-only action cards require a vampire; standard actions
            // like Hunt or Diablerie also require a vampire.
            if (action.actionKind() == ActionKind.POLITICAL
                    || action.actionKind() == ActionKind.HUNT
                    || action.actionKind() == ActionKind.RESCUE
                    || action.actionKind() == ActionKind.DIABLERIE) {
                return false;
            }
            if (cardId != null && card.get(Attributes.SECT) != null && !card.get(Attributes.SECT).isBlank()) {
                return false;
            }
            return true;
        }
        // Innate actions: bleed, equip, etc. are usable by allies; Hunt/Rescue/Diablerie/Leave Torpor require a vampire.
        ActionKind kind = action.actionKind();
        return kind == ActionKind.BLEED
                || kind == ActionKind.EQUIP
                || kind == ActionKind.EMPLOY
                || kind == ActionKind.RECRUIT
                || kind == ActionKind.ENTER_COMBAT
                || kind == ActionKind.OTHER;
    }

    /**
     * Moves a played action modifier card ({@code Blood Brother Ambush 100195} or
     * {@code Conscripted Statue [VIS] 100412}) into play as a temporary combat ally controlled by
     * {@code action.actingPlayerId()}, redirecting combat to occur between this ally and the blocking minion.
     *
     * @param game            current game instance
     * @param action          blocked action view
     * @param sourceCardId    played modifier card entity UUID
     * @param life            starting life of the temporary ally
     * @param strength        strength of the temporary ally
     * @param playAsVampDiscs optional {@link Attributes#PLAY_AS_VAMPIRE_DISCIPLINES} string (e.g. {@code "pot"})
     * @param playAsVampCap   optional {@link Attributes#PLAY_AS_VAMPIRE_CAPACITY} value
     */
    static void redirectBlockedCombatToTempAlly(
            Game game,
            ActionView action,
            UUID sourceCardId,
            int life,
            int strength,
            String playAsVampDiscs,
            int playAsVampCap) {
        if (game == null || action == null || sourceCardId == null || !game.hasView(sourceCardId)) {
            return;
        }
        View card = game.getView(sourceCardId);
        card.set(Attributes.CONTROLLER, action.actingPlayerId());
        card.set(Attributes.TEMP_COMBAT_ALLY, true);
        card.set(Attributes.LIFE, life);
        card.set(Attributes.STRENGTH, strength);
        card.set(Attributes.LOCKED, false);
        if (playAsVampDiscs != null && !playAsVampDiscs.isBlank()) {
            card.set(Attributes.PLAY_AS_VAMPIRE_DISCIPLINES, playAsVampDiscs);
            if (playAsVampCap > 0) {
                card.set(Attributes.PLAY_AS_VAMPIRE_CAPACITY, playAsVampCap);
            }
        }
        card.moveTo(Region.READY);
        action.set(Attributes.SLAVE_INTERCEPTOR, card.id());
        action.actingPlayer().reconcile();
        game.reconcile();
    }
}
