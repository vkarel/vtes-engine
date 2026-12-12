package net.vekn.vtes.cards.library.modifier;

import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;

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

static void attachKholo(Game game, View subject, UUID cardId) {
        if (game == null || subject == null || cardId == null || !game.hasView(cardId)) {
            return;
        }
        View card = game.getView(cardId);
        card.set(Attributes.CONTROLLER, subject.controllerId());
        card.moveTo(Region.IN_PLAY);
        subject.attachView(card);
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
                            return subject != null
                                    && (Optional.of(subject.id()).equals(ga.subjectId())
                                            || Optional.of(subject.id())
                                                    .equals(ga.optionalId(Attributes.TARGET_MINION)));
                        }))
                .evaluate((game, av) -> {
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
        if (subject != null && Optional.of(subject.id()).equals(action.blockingMinionId())) {
            subject.set(Attributes.LOCKED, false);
        }
        game.view().currentReferendum().ifPresent(ReferendumView::finishCancelledAndCleanup);
        action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
        action.fail();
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
        int cap = candidate.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> !v.id().equals(candidate.id()))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> hasSect(Sect.LAIBON).test(game, v))
                .filter(v -> hasClan(clan).test(game, v))
                .filter(v -> !isTitled().test(game, v))
                .noneMatch(v -> v.integerValue(Attributes.CAPACITY, 0).value() > cap);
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
        BiPredicate<Game, View> eligibleKholo = (game, subject) -> game != null
                && subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !subject.isContested()
                && hasSect(Sect.LAIBON).test(game, subject)
                && hasClan(clan).test(game, subject)
                && !isTitled().test(game, subject)
                && isOldestReadyUntitledLaibonOfClan(game, subject, clan)
                && inActiveNonAutoPassReferendum(game);

        return CardBuilder.create(id)
                .name(name)
                .type("Action Modifier / Reaction")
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
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name(name + " (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> attachKholo(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.SOURCE_CARD).orElse(null))))
                        .assignable(allOf(vampireOfClan(clan), vampireOfSect(Sect.LAIBON)))
                        .usable(eligibleKholo))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name(name + " (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> attachKholo(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.SOURCE_CARD).orElse(null))))
                        .assignable(allOf(vampireOfClan(clan), vampireOfSect(Sect.LAIBON)))
                        .usable(eligibleKholo));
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
            return action.actingMinion().orElse(null);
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
        View currentHost = kholoCard.attachedTo().orElse(null);
        boolean hostLeaving = currentHost != null && currentHost.id().equals(leavingMinionId);
        boolean hostStillValid = currentHost != null
                && !hostLeaving
                && currentHost.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !currentHost.isContested()
                && hasSect(Sect.LAIBON).test(game, currentHost)
                && hasClan(clan).test(game, currentHost);
        int hostCap = hostStillValid ? currentHost.integerValue(Attributes.CAPACITY, 0).value() : -1;

        Optional<View> bestCandidate = game.views()
                .filter(v -> currentHost == null || !v.id().equals(currentHost.id()))
                .filter(v -> !v.id().equals(leavingMinionId))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> hasSect(Sect.LAIBON).test(game, v))
                .filter(v -> hasClan(clan).test(game, v))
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
                game.reconcile();
            }
        }
    }
}
