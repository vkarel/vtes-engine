package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Wave 13F Group 5 vampire special-text abilities (completing Group 5 to 100%):
 * <ul>
 *   <li>{@code 201048} Nergal: once each turn, reduce the cost of a card he plays by 1 blood</li>
 *   <li>{@code 201129} Porphyrion: as he enters play, search library for Treaty of Laibach ({@code 102018}),
 *       reveal and move to hand, shuffle and discard down</li>
 *   <li>{@code 201138} Qawiyya el-Ghaduba: once per minion phase, burn 2 blood to unlock</li>
 *   <li>{@code 201267} Sergei Voshkov, The Eye: when blocking, look at acting Methuselah's hand and
 *       optionally burn 1 blood to discard 1 action card before block resolution</li>
 *   <li>{@code 201320} Strohmann: while acting, reaction cards requiring {@code [aus]} cost +1 blood</li>
 *   <li>{@code 200385} The Dracon: {@code [vic]} cards cost -1 blood</li>
 *   <li>{@code 201429} Vasiliy Vasilevich: optional unlock after successfully bleeding prey</li>
 *   <li>{@code 201446} Vidal Jarbeaux: once per requirement per game, meet any clan, sect, or
 *       non-infernal vampire trait requirement to play a card</li>
 *   <li>{@code 201482} Xipe Totec: +1 stealth D action costing 1 blood to steal an ally or retainer</li>
 *   <li>{@code 201504} Zelios: while ready, lock Zelios to pay the pool cost of a location with his blood</li>
 * </ul>
 */
public final class VampireWave13FFactories {

    /** Card ID of {@code Treaty of Laibach} searched by {@code Porphyrion}. */
    public static final String CARD_TREATY_OF_LAIBACH = "102018";

    /** Serialized boolean attribute on {@code Porphyrion} once his enter-play search has been armed. */
    public static final String PORPHYRION_ENTER_PLAY_HANDLED = "porphyrionEnterPlayHandled";

    /** Serialized boolean attribute on {@code Porphyrion} while his optional Treaty search is available. */
    public static final String PORPHYRION_SEARCH_READY = "porphyrionSearchReady";

    /** Serialized card ID attribute on {@code Porphyrion} recording the revealed Treaty card. */
    public static final String PORPHYRION_REVEALED_CARD = "porphyrionRevealedCard";

    /** Serialized comma-separated card IDs on {@code Sergei Voshkov} recording the acting player's revealed hand. */
    public static final String SERGEI_REVEALED_HAND =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("sergeiRevealedHand");

    /** Serialized action+attempt marker on {@code Sergei Voshkov} enforcing once-per-block-attempt discard. */
    public static final String SERGEI_USED_BLOCK =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("sergeiUsedBlock");

    /** Serialized boolean marker on {@code Vasiliy Vasilevich} when eligible to unlock after bleeding prey. */
    public static final String VASILIY_UNLOCK_READY =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("vasiliyUnlockReady");

    /** Serialized comma-separated persistent list of requirements already met by {@code Vidal Jarbeaux} this game. */
    public static final String VIDAL_USED_REQUIREMENTS = "vidalUsedRequirements";

    /** Serialized active requirement token currently claimed by {@code Vidal Jarbeaux} for the next card play. */
    public static final String VIDAL_ACTIVE_REQUIREMENT =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("vidalActiveRequirement");

    /** Option argument key for {@code Vidal Jarbeaux}'s requirement claim action. */
    public static final String VIDAL_CLAIM_OPTION = "vidalClaimOption";

    private static final String NERGAL_PAY_ACTION_ID = "201048:reduce_blood_cost";

    private static final List<ArgumentPromptSpec.OptionItem> VIDAL_REQUIREMENT_OPTIONS = List.of(
            new ArgumentPromptSpec.OptionItem("sect:CAMARILLA", "Sect: Camarilla"),
            new ArgumentPromptSpec.OptionItem("sect:SABBAT", "Sect: Sabbat"),
            new ArgumentPromptSpec.OptionItem("sect:INDEPENDENT", "Sect: Independent"),
            new ArgumentPromptSpec.OptionItem("sect:ANARCH", "Sect: Anarch"),
            new ArgumentPromptSpec.OptionItem("sect:LAIBON", "Sect: Laibon"),
            new ArgumentPromptSpec.OptionItem("title:PRIMOGEN", "Title: Primogen"),
            new ArgumentPromptSpec.OptionItem("title:PRINCE", "Title: Prince"),
            new ArgumentPromptSpec.OptionItem("title:JUSTICAR", "Title: Justicar"),
            new ArgumentPromptSpec.OptionItem("title:INNER_CIRCLE", "Title: Inner Circle"),
            new ArgumentPromptSpec.OptionItem("title:BISHOP", "Title: Bishop"),
            new ArgumentPromptSpec.OptionItem("title:ARCHBISHOP", "Title: Archbishop"),
            new ArgumentPromptSpec.OptionItem("title:PRISCUS", "Title: Priscus"),
            new ArgumentPromptSpec.OptionItem("title:CARDINAL", "Title: Cardinal"),
            new ArgumentPromptSpec.OptionItem("title:REGENT", "Title: Regent"),
            new ArgumentPromptSpec.OptionItem("title:BARON", "Title: Baron"),
            new ArgumentPromptSpec.OptionItem("title:MAGAJI", "Title: Magaji"),
            new ArgumentPromptSpec.OptionItem("title:VOTES_1", "Title: 1 Vote"),
            new ArgumentPromptSpec.OptionItem("title:VOTES_2", "Title: 2 Votes"),
            new ArgumentPromptSpec.OptionItem("trait:blackHand", "Trait: Black Hand"),
            new ArgumentPromptSpec.OptionItem("trait:seraph", "Trait: Seraph"),
            new ArgumentPromptSpec.OptionItem("trait:redList", "Trait: Red List"),
            new ArgumentPromptSpec.OptionItem("trait:scarce", "Trait: Scarce"),
            new ArgumentPromptSpec.OptionItem("trait:sterile", "Trait: Sterile"),
            new ArgumentPromptSpec.OptionItem("clan:Assamite", "Clan: Banu Haqim / Assamite"),
            new ArgumentPromptSpec.OptionItem("clan:Banu Haqim", "Clan: Banu Haqim"),
            new ArgumentPromptSpec.OptionItem("clan:Baali", "Clan: Baali"),
            new ArgumentPromptSpec.OptionItem("clan:Brujah", "Clan: Brujah"),
            new ArgumentPromptSpec.OptionItem("clan:Brujah antitribu", "Clan: Brujah antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Gangrel", "Clan: Gangrel"),
            new ArgumentPromptSpec.OptionItem("clan:Gangrel antitribu", "Clan: Gangrel antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Giovanni", "Clan: Giovanni"),
            new ArgumentPromptSpec.OptionItem("clan:Hecata", "Clan: Hecata"),
            new ArgumentPromptSpec.OptionItem("clan:Lasombra", "Clan: Lasombra"),
            new ArgumentPromptSpec.OptionItem("clan:Malkavian", "Clan: Malkavian"),
            new ArgumentPromptSpec.OptionItem("clan:Malkavian antitribu", "Clan: Malkavian antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Ministry", "Clan: Ministry"),
            new ArgumentPromptSpec.OptionItem("clan:Nosferatu", "Clan: Nosferatu"),
            new ArgumentPromptSpec.OptionItem("clan:Nosferatu antitribu", "Clan: Nosferatu antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Ravnos", "Clan: Ravnos"),
            new ArgumentPromptSpec.OptionItem("clan:Salubri", "Clan: Salubri"),
            new ArgumentPromptSpec.OptionItem("clan:Salubri antitribu", "Clan: Salubri antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Toreador", "Clan: Toreador"),
            new ArgumentPromptSpec.OptionItem("clan:Toreador antitribu", "Clan: Toreador antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Tremere", "Clan: Tremere"),
            new ArgumentPromptSpec.OptionItem("clan:Tremere antitribu", "Clan: Tremere antitribu"),
            new ArgumentPromptSpec.OptionItem("clan:Tzimisce", "Clan: Tzimisce"),
            new ArgumentPromptSpec.OptionItem("clan:Ventrue", "Clan: Ventrue"),
            new ArgumentPromptSpec.OptionItem("clan:Ventrue antitribu", "Clan: Ventrue antitribu"));

    private VampireWave13FFactories() {
    }

    /**
     * Builds the {@link CostModifier.AlternateCostSource} for {@code Nergal} ({@code 201048}):
     * once each turn, Nergal can reduce the cost of a card he plays by 1 blood.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource nergalAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                if (context == null || context.payingMinion() == null || context.sourceCardView() == null
                        || context.sourceCardView().isInPlay()) {
                    return 0;
                }
                View minion = context.payingMinion();
                if (!minion.isContested()
                        && "201048".equals(minion.optionalString(Attributes.CARD_ID).orElse(null))
                        && !minion.isUsedThisTurn(NERGAL_PAY_ACTION_ID)) {
                    return 1;
                }
                return 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return 0;
            }
        };
    }

    /**
     * Builds the {@code PAY_COST} blood-reduction action for {@code Nergal} ({@code 201048}):
     * once each turn, reduce the remaining blood cost of a card Nergal is playing by 1.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder nergalPayBlood() {
        return GameActionDefinitionBuilder.create(NERGAL_PAY_ACTION_ID)
                .name("Nergal: Reduce Blood Cost of Played Card by 1 (Once Each Turn)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.isUsedThisTurn(NERGAL_PAY_ACTION_ID)
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    return CardCostCalculator.findActivePayCostView(game)
                            .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                            .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                                    .map(provider.id()::equals)
                                    .orElse(false))
                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(src -> !src.isInPlay())
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(nergal -> {
                    nergal.markUsedThisTurn(NERGAL_PAY_ACTION_ID);
                    CardCostCalculator.reduceRemainingCost(game, 1, 0);
                }));
    }

    /**
     * Builds the enter-play search ability of {@code Porphyrion} ({@code 201129}): as Porphyrion
     * enters play (even before contest per LSJ 20080526), search controller's library for
     * {@code Treaty of Laibach} ({@code 102018}), reveal it, move it to hand, shuffle library, and
     * enforce hand-size discard.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder porphyrionSearchTreaty() {
        return GameActionDefinitionBuilder.create("201129:search_treaty")
                .name("Porphyrion: Search Library for Treaty of Laibach")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.optionalBoolean(PORPHYRION_SEARCH_READY, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null && ctrl.library().stream()
                            .anyMatch(c -> CARD_TREATY_OF_LAIBACH.equals(
                                    c.optionalString(Attributes.CARD_ID).orElse(null)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(porphyrion -> {
                    porphyrion.set(PORPHYRION_SEARCH_READY, (String) null);
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    CardView treaty = ctrl.library().stream()
                            .filter(c -> CARD_TREATY_OF_LAIBACH.equals(
                                    c.optionalString(Attributes.CARD_ID).orElse(null)))
                            .findFirst()
                            .orElse(null);
                    if (treaty != null) {
                        porphyrion.set(PORPHYRION_REVEALED_CARD, treaty.id().toString());
                        treaty.set(Attributes.INDEX, ctrl.hand().size());
                        treaty.moveTo(Region.HAND);
                    }
                    List<CardView> remaining = new ArrayList<>(ctrl.library());
                    Collections.shuffle(remaining);
                    for (int i = 0; i < remaining.size(); i++) {
                        remaining.get(i).set(Attributes.INDEX, i);
                    }
                    ctrl.reconcile();
                }));
    }

    /**
     * Builds the minion-phase unlock ability of {@code Qawiyya el-Ghaduba} ({@code 201138}):
     * once per minion phase (per ANK 20190207), burn 2 blood to unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder qawiyyaMinionPhaseUnlock() {
        String actionId = "201138:minion_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Qawiyya el-Ghaduba: Burn 2 Blood to Unlock (Once per Minion Phase)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(qawiyya -> {
                    StandardGameActions.payBlood(qawiyya, 2);
                    qawiyya.set(Attributes.LOCKED, false);
                    qawiyya.markUsedThisTurn(actionId);
                }));
    }

    /**
     * Builds the block-inspection and discard ability of {@code Sergei Voshkov, The Eye}
     * ({@code 201267}): when Sergei is blocking, look at the acting Methuselah's hand and burn 1
     * blood to discard 1 action card from it before block resolution.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder sergeiBlockDiscardAction() {
        return GameActionDefinitionBuilder.create("201267:block_discard_action")
                .name("Sergei Voshkov: Inspect Acting Methuselah's Hand & Burn 1 Blood to Discard 1 Action Card")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an Action card from the acting Methuselah's hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.game().view().currentAction()
                                .map(a -> av.game().view().player(a.actingPlayerId()))
                                .map(p -> p.hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(VampireWave13FFactories::isActionCard)
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || (action.state() != ActionState.BLOCK_ATTEMPT
                                    && action.state() != ActionState.ACTION_BLOCKED)
                            || !action.blockingMinionId().map(provider.id()::equals).orElse(false)) {
                        return false;
                    }
                    String blockToken = action.id() + ":" + action.blockAttempt();
                    if (blockToken.equals(provider.optionalString(SERGEI_USED_BLOCK).orElse(null))) {
                        return false;
                    }
                    PlayerView actingPlayer = game.view().player(action.actingPlayerId());
                    return actingPlayer != null && actingPlayer.hand().stream()
                            .anyMatch(c -> c.optionalCard()
                                    .map(VampireWave13FFactories::isActionCard)
                                    .orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(sergei -> game.view().currentAction()
                        .ifPresent(action -> {
                            PlayerView actingPlayer = game.view().player(action.actingPlayerId());
                            if (actingPlayer == null) {
                                return;
                            }
                            String revealed = actingPlayer.hand().stream()
                                    .map(c -> c.optionalString(Attributes.CARD_ID).orElse(""))
                                    .filter(s -> !s.isBlank())
                                    .collect(Collectors.joining(","));
                            sergei.set(SERGEI_REVEALED_HAND, revealed);
                            StandardGameActions.payBlood(sergei, 1);
                            UUID cardId = av.mandatoryId(Attributes.TARGET_CARD);
                            StandardGameActions.discardCardFromHandWithoutDraw(game, actingPlayer.id(), cardId);
                            sergei.set(SERGEI_USED_BLOCK, action.id() + ":" + action.blockAttempt());
                        })));
    }

    private static boolean isActionCard(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        if (type == null) {
            return false;
        }
        for (String part : type.split("/")) {
            if ("Action".equalsIgnoreCase(part.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Builds the Auspex reaction cost surcharge of {@code Strohmann} ({@code 201320}): while
     * Strohmann is acting, reaction cards requiring Auspex {@code [aus]} cost 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier strohmannAuspexReactionTax() {
        return context -> {
            Game game = context.game();
            if (game == null
                    || context.actionType() != GameActionType.REACTION
                    || context.card() == null
                    || context.card().get(Disciplines.AUSPEX) == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.sourceCardView() != null && context.sourceCardView().isInPlay()) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean strohmannActing = game.view().currentAction()
                    .flatMap(ActionView::actingMinion)
                    .filter(a -> !a.isContested()
                            && "201320".equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                    .isPresent();
            return strohmannActing ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the Vicissitude {@code [vic]} blood-cost discount of {@code The Dracon}
     * ({@code 200385}): cards requiring {@code [vic]} cost The Dracon 1 fewer blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier theDraconVicDiscount() {
        return context -> {
            if (context.payingMinion() == null
                    || context.card() == null
                    || context.payingMinion().isContested()) {
                return CostModifier.CostDelta.ZERO;
            }
            if ("200385".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))
                    && context.card().get(Disciplines.VICISSITUDE) != null) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the optional post-bleed unlock ability of {@code Vasiliy Vasilevich} ({@code 201429}):
     * unlock after successfully bleeding controller's prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder vasiliyPostBleedUnlock() {
        return GameActionDefinitionBuilder.create("201429:post_bleed_unlock")
                .name("Vasiliy Vasilevich: Unlock After Successfully Bleeding Your Prey")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(VASILIY_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(vasiliy -> {
                    vasiliy.set(Attributes.LOCKED, false);
                    vasiliy.set(VASILIY_UNLOCK_READY, (String) null);
                }));
    }

    /**
     * Builds the once-per-requirement-per-game requirement-meeting action of {@code Vidal Jarbeaux}
     * ({@code 201446}): choose a clan, sect, title, or non-infernal vampire trait that Vidal has
     * not yet met this game to satisfy that requirement for the next card play.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder vidalClaimRequirement() {
        return GameActionDefinitionBuilder.create("201446:claim_requirement")
                .name("Vidal Jarbeaux: Meet a Clan, Sect, or Non-Infernal Trait Requirement (Once per Game Each)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(OptionChoiceArgument.builder(VIDAL_CLAIM_OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose a clan, sect, title, or non-infernal trait for Vidal Jarbeaux to meet")
                        .options(VIDAL_REQUIREMENT_OPTIONS)
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(vidal -> {
                    String chosen = av.optionalString(VIDAL_CLAIM_OPTION).orElse("");
                    if (chosen.isBlank() || chosen.toLowerCase().contains("infernal")) {
                        return;
                    }
                    Set<String> used = parseVidalUsed(vidal);
                    if (used.contains(chosen)) {
                        return;
                    }
                    used.add(chosen);
                    vidal.set(VIDAL_USED_REQUIREMENTS, String.join(",", used));
                    vidal.set(VIDAL_ACTIVE_REQUIREMENT, chosen);
                }));
    }

    private static Set<String> parseVidalUsed(View vidal) {
        String raw = vidal.optionalString(VIDAL_USED_REQUIREMENTS).orElse("");
        Set<String> used = new LinkedHashSet<>();
        if (!raw.isBlank()) {
            Arrays.stream(raw.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .forEach(used::add);
        }
        return used;
    }

    /**
     * Tests whether {@code subject} is {@code Vidal Jarbeaux} ({@code 201446}) currently meeting
     * the specified clan requirement.
     *
     * @param subject minion view
     * @param clan    required clan name
     * @return {@code true} if Vidal is actively meeting {@code clan}
     */
    public static boolean vidalMeetsClan(View subject, String clan) {
        if (subject == null || clan == null || subject.isContested()
                || !"201446".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        String active = subject.optionalString(VIDAL_ACTIVE_REQUIREMENT).orElse("");
        return active.equalsIgnoreCase("clan:" + clan);
    }

    /**
     * Tests whether {@code subject} is {@code Vidal Jarbeaux} ({@code 201446}) currently meeting
     * the specified sect requirement (directly or via an active title's underlying sect).
     *
     * @param subject minion view
     * @param sect    required sect
     * @return {@code true} if Vidal is actively meeting {@code sect}
     */
    public static boolean vidalMeetsSect(View subject, Sect sect) {
        if (subject == null || sect == null || subject.isContested()
                || !"201446".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        String active = subject.optionalString(VIDAL_ACTIVE_REQUIREMENT).orElse("");
        if (active.equalsIgnoreCase("sect:" + sect.name())) {
            return true;
        }
        if (active.startsWith("title:")) {
            try {
                Title t = Title.valueOf(active.substring("title:".length()));
                return t.sect() == sect;
            } catch (IllegalArgumentException ignored) {
                return false;
            }
        }
        return false;
    }

    /**
     * Tests whether {@code subject} is {@code Vidal Jarbeaux} ({@code 201446}) currently meeting
     * any title requirement.
     *
     * @param subject minion view
     * @return {@code true} if Vidal is actively meeting a title
     */
    public static boolean vidalMeetsAnyTitle(View subject) {
        if (subject == null || subject.isContested()
                || !"201446".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        return subject.optionalString(VIDAL_ACTIVE_REQUIREMENT).orElse("").startsWith("title:");
    }

    /**
     * Tests whether {@code subject} is {@code Vidal Jarbeaux} ({@code 201446}) currently meeting
     * the specified title requirement.
     *
     * @param subject minion view
     * @param title   required title
     * @return {@code true} if Vidal is actively meeting {@code title}
     */
    public static boolean vidalMeetsTitle(View subject, Title title) {
        if (subject == null || title == null || subject.isContested()
                || !"201446".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        return ("title:" + title.name()).equals(subject.optionalString(VIDAL_ACTIVE_REQUIREMENT).orElse(""));
    }

    /**
     * Tests whether {@code subject} is {@code Vidal Jarbeaux} ({@code 201446}) currently meeting
     * the specified non-infernal vampire trait requirement.
     *
     * @param subject        minion view
     * @param traitAttribute trait attribute key (e.g. {@code "blackHand"}, {@code "redList"})
     * @return {@code true} if Vidal is actively meeting {@code traitAttribute}
     */
    public static boolean vidalMeetsTrait(View subject, String traitAttribute) {
        if (subject == null || traitAttribute == null || "infernal".equalsIgnoreCase(traitAttribute)
                || subject.isContested()
                || !"201446".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        return ("trait:" + traitAttribute).equalsIgnoreCase(
                subject.optionalString(VIDAL_ACTIVE_REQUIREMENT).orElse(""));
    }

    /**
     * Builds the steal-ally-or-retainer directed action of {@code Xipe Totec} ({@code 201482}):
     * +1 stealth directed action costing 1 blood to steal an in-play ally or retainer controlled
     * by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder xipeStealAllyOrRetainer() {
        String actionId = "201482:steal_ally_or_retainer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Xipe Totec: Steal an Ally or Retainer (+1 Stealth, Cost 1 Blood, D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(xipe -> {
                            StandardGameActions.payBlood(xipe, 1);
                            action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(View::isInPlay)
                                    .ifPresent(target -> {
                                        if (CardRequirements.isAlly().test(game, target)) {
                                            target.set(Attributes.CONTROLLER, xipe.controllerId());
                                        } else {
                                            target.attachedToId()
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(oldHost -> oldHost.detachView(target));
                                            target.set(Attributes.CONTROLLER, xipe.controllerId());
                                            xipe.attachView(target);
                                        }
                                        game.reconcile();
                                    });
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an in-play ally or retainer controlled by another Methuselah to steal")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findStealableAlliesOrRetainers(av.game(), av.controllerId()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findStealableAlliesOrRetainers(game, subject.controllerId()).isEmpty()));
    }

    private static List<UUID> findStealableAlliesOrRetainers(Game game, UUID controllerId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> !controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> (CardRequirements.isAlly().test(game, v)
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        || v.optionalCard()
                                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@link CostModifier.AlternateCostSource} for {@code Zelios} ({@code 201504}):
     * if Zelios is ready and unlocked, controller can lock him to pay the pool cost of a location
     * with Zelios's blood instead.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource zeliosAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                if (context == null || context.game() == null || context.payingPlayer() == null
                        || context.card() == null || !context.card().isLocation()) {
                    return 0;
                }
                UUID payerId = context.payingPlayer().id();
                return context.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                        .filter(v -> payerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> "201504".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .mapToInt(v -> v.optionalInteger(Attributes.BLOOD, 0))
                        .sum();
            }
        };
    }

    /**
     * Builds the {@code PAY_COST} pool-payment action for {@code Zelios} ({@code 201504}): lock
     * ready unlocked Zelios to pay the remaining pool cost of a location using Zelios's blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder zeliosPayLocationPool() {
        return GameActionDefinitionBuilder.create("201504:pay_location_pool")
                .name("Zelios: Lock to Pay Location Pool Cost with Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    return CardCostCalculator.findActivePayCostView(game)
                            .filter(pay -> subject.id().equals(
                                    pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                            .filter(pay -> pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0)
                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                            .filter(game::hasView)
                            .map(game::getView)
                            .flatMap(View::optionalCard)
                            .filter(Card::isLocation)
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(zelios -> CardCostCalculator
                        .findActivePayCostView(game)
                        .ifPresent(pay -> {
                            int remainingPool = pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
                            int bloodAvail = zelios.optionalInteger(Attributes.BLOOD, 0);
                            int paid = Math.min(remainingPool, bloodAvail);
                            if (paid > 0) {
                                StandardGameActions.payBlood(zelios, paid);
                                zelios.set(Attributes.LOCKED, true);
                                CardCostCalculator.reduceRemainingCost(game, 0, paid);
                            }
                        })));
    }
}
