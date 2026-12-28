package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.library.LibraryActionHelpers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasEquippableLibraryEquipment;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.makeTheMisereAction;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;
import static net.vekn.vtes.effects.standard.StandardGameActions.resolveBleedAction;

/**
 * Standard Action library card registrations (38 cards, alphabetical).
 */
public final class ActionCardsMtoO {

    private ActionCardsMtoO() {
    }

    /**
     * Registers part 1 of ActionCardsMtoO (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, ActionShard5StubHelpersM.madmansQuill("101138"));

        add(cards, CardBuilder.create("101143")
                .name("Magic of the Smith")
                .type("Action")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(LibraryActionHelpers::resolveMagicOfTheSmith))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, subject) -> hasEquippableLibraryEquipment(game, subject)))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(LibraryActionHelpers.magicOfTheSmithTargetArgument()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(3)
                                .directed(false)
                                .resolveAction(LibraryActionHelpers::resolveMagicOfTheSmith))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, subject) -> hasEquippableLibraryEquipment(game, subject)))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(LibraryActionHelpers.magicOfTheSmithTargetArgument())));

        add(cards, CardBuilder.create("101147")
                .name("Make the Misere")
                .type("Action")
                .sect(Sect.ANARCH)
                .disciplines("cel obf pot")
                .combatEffect(CombatEffectDefinition.builder("101147:maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("101147:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder("101147:strength")
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, 1, "Make the Misere [pot] (+1 strength)"))
                .gameAction(makeTheMisereAction()));

        add(cards, mantleOfTheBestialMajesty("101161"));

        add(cards, ActionShard5StubHelpersM.markOfDamnation("101166"));

        add(cards, markedTerritory("101170"));

        add(cards, martialRitus("101173"));

        add(cards, masaiBloodMilk("101176"));

        add(cards, ActionShard5StubHelpersM.masochism("101180"));

        add(cards, massReality("101185"));

        add(cards, CardBuilder.create("101193")
                .name("Media Influence")
                .type("Action")
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("pre"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    UUID playerId = action.actingPlayerId();
                                    game.views()
                                            .filter(v -> v.optionalId(Attributes.CONTROLLER)
                                                    .map(playerId::equals)
                                                    .orElse(false))
                                            .filter(v -> !v.isAnyContested()
                                                    && isVampire().test(game, v)
                                                    && isReadyAndUnlocked().test(game, v))
                                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                                }))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, memorysFadingGlimpse("101200"));

        add(cards, mesmerize("101205"));

        add(cards, mesuBedshet("101206"));

        add(cards, mindNumb("101211"));

        add(cards, mindOfAChild("101212"));

        add(cards, ActionShard5StubHelpersM.mindOfAKiller("101213"));

        add(cards, ActionShard5StubHelpersM.minorCurse("101220"));

        add(cards, ActionShard5StubHelpersM.monomancy("101241"));

        add(cards, monstrousForm("102253"));

        add(cards, ActionShard5StubHelpersM.movementOfTheSlowBody("101247"));

        add(cards, ActionShard5StubHelpersM.mozambiqueAllure("101248"));

        add(cards, ActionShard5StubHelpersM.muriciasCall("101255"));

        add(cards, ActionShard5StubHelpersM.museOfFlame("101257"));

        add(cards, ActionShard5StubHelpersM.mustajib("101258"));

        add(cards, ActionShard5StubHelpersNtoO.theNameForgotten("101263"));

        add(cards, newManagement("101280"));

        add(cards, newMoonSigil("101281"));

        add(cards, nightMoves("101283"));

        add(cards, ActionShard5StubHelpersNtoO.nightmareCurse("101284"));

        add(cards, ActionShard5StubHelpersNtoO.noSecretsFromTheMagaji("101291"));

        add(cards, ActionShard5StubHelpersNtoO.noseOfTheHound("101296"));

        add(cards, ActionShard5StubHelpersNtoO.nosferatuBestial("101297"));

        add(cards, nosferatuPerformanceArt("101301"));

        add(cards, ofNobleBlood("101315"));
    }

    /**
     * Registers part 2 of ActionCardsMtoO (3 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, ActionShard5StubHelpersNtoO.offKilter("101316"));

        add(cards, openWar("101324"));

        add(cards, ActionShard5StubHelpersNtoO.oppugnantNight("101327"));
    }

    private static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    private static boolean isFreeOrCostOne(Card card) {
        String rawBlood = card.get(Card.BLOOD_COST);
        String rawPool = card.get(Card.POOL_COST);
        if ("X".equalsIgnoreCase(rawBlood) || "X".equalsIgnoreCase(rawPool)) {
            return false;
        }
        int blood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int pool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        return blood + pool <= 1;
    }

    /**
     * Builds {@code Mantle of the Bestial Majesty} ({@code 101161}): 1 blood, +1 stealth;
     * {@code [pro]} unlock acting vampire and hand strikes are aggravated until next unlock;
     * {@code [PRO]} as above, and +1 strength until next unlock. Card burns to ash heap on
     * resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mantleOfTheBestialMajesty(String id) {
        return ActionCardHelpers.actionCard(id, "Mantle of the Bestial Majesty", "pro", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                    actor.set(Attributes.MANTLE_BESTIAL_AGG_UNTIL_UNLOCK, true);
                                    game.reconcile();
                                }))
                        .assignable(vampireWith("pro"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                    actor.set(Attributes.MANTLE_BESTIAL_AGG_UNTIL_UNLOCK, true);
                                    actor.set(Attributes.MANTLE_BESTIAL_STR_UNTIL_UNLOCK,
                                            actor.optionalInteger(Attributes.MANTLE_BESTIAL_STR_UNTIL_UNLOCK, 0) + 1);
                                    game.reconcile();
                                }))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Marked Territory} ({@code 101170}): Gangrel antitribu, +2 stealth, max 1 per
     * vampire; attach to acting vampire and unlock; burn for {@code +2} intercept during an action
     * directed at controller or controller's card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder markedTerritory(String id) {
        return ActionCardHelpers.actionCard(id, "Marked Territory", null, "Gangrel antitribu", 0, false, false)
                .maxOnePerMinion()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (!isReady().test(game, actor)
                                            || !notHasAttachedCard(id).test(game, actor)) {
                                        return;
                                    }
                                    ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                            game, action, actor, actor.controllerId(), null);
                                    actor.set(Attributes.LOCKED, false);
                                    game.reconcile();
                                }))
                        .assignable(vampireOfClan(Clan.GANGREL_ANTITRIBU))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Marked Territory: Burn for +2 Intercept")
                        .inPlayProvidedAbility()
                        .reaction(ActionEffectDefinition.reaction()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.INTERCEPT, 2, "Marked Territory (+2 intercept)")))
                        .assignable(isVampire())
                        .usable(isBlockingMinion())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentAction()
                                        .filter(ActionView::isDirected)
                                        .filter(a -> a.effectiveTargetPlayerId()
                                                .map(subject.controllerId()::equals)
                                                .orElse(false)
                                                || a.targetPlayerIds().contains(subject.controllerId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code Martial Ritus} ({@code 101173}): 1 blood, +1 stealth, requires ready Sabbat
     * vampire; directed if targeting another Methuselah's vampire ({@code [LSJ 20090324]}); attach
     * to a younger Sabbat vampire ({@code +1} strength while Sabbat) and unlock acting vampire;
     * mandatory unlock-phase burn during controller's next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder martialRitus(String id) {
        BiPredicate<View, View> youngerSabbat = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !v.isAnyContested()
                && hasSect(Sect.SABBAT).test(actor.game(), v)
                && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor);
        return ActionCardHelpers.actionCard(id, "Martial Ritus", null, null, 1, false, false)
                .sect(Sect.SABBAT)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, 1, "Martial Ritus (+1 strength)",
                        v -> v != null && hasSect(Sect.SABBAT).test(v.game(), v)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && action.targetMinion()
                                                .map(t -> !action.actingPlayerId().equals(t.controllerId()))
                                                .orElse(false))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> youngerSabbat.test(actor, t))
                                            .ifPresent(target -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                    game, action, target, action.actingPlayerId(), null));
                                    actor.set(Attributes.LOCKED, false);
                                    game.reconcile();
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(youngerSabbat))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView_Wave16(youngerSabbat)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Martial Ritus: Burn at Unlock")
                        .inPlayProvidedAbility()
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn("unlock_burn")
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn("unlock_burn");
                            StandardGameActions.burnPermanentToAshHeap(game, src);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Masai Blood Milk} ({@code 101176}): 1 blood, +1 stealth, Laibon, Unique;
     * attach to acting Laibon; burn as +1 stealth Laibon action ({@code [LSJ 20080604]}) for
     * permanent +1 strength; mandatory burn during controller's next turn's discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder masaiBloodMilk(String id) {
        return ActionCardHelpers.actionCard(id, "Masai Blood Milk", null, null, 1, 0, true, false)
                .sect(Sect.LAIBON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (!isReady().test(game, actor) || !hasSect(Sect.LAIBON).test(game, actor)) {
                                        return;
                                    }
                                    int turn = game.view().turnNumber();
                                    ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                            game, action, actor, actor.controllerId(),
                                            c -> c.set(Attributes.MASAI_MILK_PLAYED_TURN, turn));
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":drink")
                        .name("Masai Blood Milk: Burn for +1 Strength")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":drink")
                                .baseStealth(1)
                                .directed(false)
                                .requiredSect(Sect.LAIBON)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    ActionCardHelpers.findActionSource(game, action)
                                            .filter(src -> src.isInPlay()
                                                    && !src.isAnyContested()
                                                    && src.attachedToId().map(actor.id()::equals).orElse(false))
                                            .ifPresent(src -> {
                                                actor.set(Attributes.PERMANENT_STRENGTH_BONUS,
                                                        actor.optionalInteger(Attributes.PERMANENT_STRENGTH_BONUS, 0) + 1);
                                                StandardGameActions.burnPermanentToAshHeap(game, src);
                                                game.reconcile();
                                            });
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard_burn")
                        .name("Masai Blood Milk: Burn During Next Turn's Discard Phase")
                        .inPlayProvidedAbility()
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.DISCARD),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject.id().equals(provider.controllerId())
                                && game.view().turnNumber() > provider.optionalInteger(
                                        Attributes.MASAI_MILK_PLAYED_TURN, Integer.MAX_VALUE))
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            StandardGameActions.burnPermanentToAshHeap(game, src);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Mass Reality} ({@code 101185}): 2 blood; {@code [chi]} put in play (minions
     * you control inflict +1 damage with weapons each strike; any minion can burn as Ⓓ action);
     * {@code [CHI]} +2 weapon strike damage (multiple copies stack per {@code [LSJ 20020904]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder massReality(String id) {
        return ActionCardHelpers.actionCard(id, "Mass Reality", "chi", null, 2, 0, false, false)
                .combatModifier(new CombatModifier() {
                    @Override
                    public int weaponStrikeDamageDelta(
                            Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                        if (source == null || striker == null || weapon == null) {
                            return 0;
                        }
                        if (!Objects.equals(source.controllerId(), striker.controllerId())) {
                            return 0;
                        }
                        boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                source.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                        return sup ? 2 : 1;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action,
                                            card -> card.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR));
                                    action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                }))
                        .assignable(vampireWith("chi"))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action,
                                            card -> card.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR));
                                    action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                }))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(ActionCardHelpers.burnCardAsDirectedAction(id, "Mass Reality"));
    }

    private static GameActionDefinitionBuilder memorysFadingAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            PlayerView prey = action.actingPlayer().prey();
                            if (prey == null || prey.isOusted()) {
                                return;
                            }
                            action.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                    .filter(unc -> unc.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                            && prey.id().equals(unc.controllerId()))
                                    .ifPresent(unc -> {
                                        int blood = unc.optionalInteger(Attributes.BLOOD, 0);
                                        unc.set(Attributes.BLOOD, 0);
                                        int toPrey = blood;
                                        if (superior && blood > 0) {
                                            StandardGameActions.gainBloodCapped(action.actingMinion(), 1);
                                            toPrey = blood - 1;
                                        }
                                        gainPool(prey, toPrey);
                                        // [SFC 19960919]: Any cards on the target minion are burned.
                                        for (View att : List.copyOf(unc.attachedViews())) {
                                            StandardGameActions.burnPermanentToAshHeap(game, att);
                                        }
                                        boolean isCryptCard = unc.optionalCard()
                                                .map(Card::isCrypt)
                                                .orElse(true);
                                        if (!isCryptCard) {
                                            // [LSJ 20041201]: Library cards cannot be put in the crypt.
                                            unc.moveTo(Region.ASH_HEAP);
                                        } else {
                                            int nextIdx = prey.crypt().stream()
                                                    .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                                                    .max()
                                                    .orElse(-1) + 1;
                                            // [LSJ 20030422]: Merged vampire unmerges; base goes above ADV, ADV on bottom.
                                            if (unc.optionalBoolean(Attributes.MERGED, false)) {
                                                UUID mergedEntityId = unc.optionalId(Attributes.MERGED_ENTITY_ID).orElse(null);
                                                unc.set(Attributes.MERGED, (String) null);
                                                unc.set(Attributes.MERGED_CARD_ID, (String) null);
                                                unc.set(Attributes.MERGED_ENTITY_ID, (UUID) null);
                                                if (mergedEntityId != null && game.hasView(mergedEntityId)) {
                                                    View baseCopy = game.getView(mergedEntityId);
                                                    baseCopy.set(Attributes.BLOOD, 0);
                                                    baseCopy.set(Attributes.INDEX, nextIdx++);
                                                    baseCopy.moveTo(Region.CRYPT);
                                                }
                                            }
                                            unc.set(Attributes.INDEX, nextIdx);
                                            unc.moveTo(Region.CRYPT);
                                        }
                                        prey.reconcile();
                                        game.reconcile();
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .candidates(av -> preyUncontrolledIds(av.game(), av.controllerId()))
                        .build())
                .assignable(superior ? vampireWithSuperior("obf") : vampireWith("obf"))
                .usable(allOf(readyWithBlood(3),
                        (game, s) -> !preyUncontrolledIds(game, s.controllerId()).isEmpty()))
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds {@code Memory's Fading Glimpse} ({@code 101200}): 3 blood; {@code [obf]} Ⓓ move an
     * uncontrolled minion from prey's uncontrolled region to bottom of crypt and move all its
     * blood to prey's pool; {@code [OBF]} move 1 of its blood to acting vampire instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder memorysFadingGlimpse(String id) {
        return ActionCardHelpers.actionCard(id, "Memory's Fading Glimpse", "obf", null, 3, false, false)
                .gameAction(memorysFadingAction(false))
                .gameAction(memorysFadingAction(true));
    }

    /**
     * Builds {@code Mesmerize} ({@code 101205}): +1 stealth; {@code [dom]} Ⓓ steal equipment from
     * an ally; {@code [DOM]} Ⓓ steal equipment from a younger vampire ({@code [RTR 19980928]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mesmerize(String id) {
        BiPredicate<View, View> equipOnAlly = (actor, v) -> ActionCardHelpers.isEquipment_ActionWave14(v)
                && !v.isAnyContested()
                && LibraryCardSupport.canReceiveEquipmentOrRetainer(actor.game(), v, actor)
                && !actor.game().wouldSelfContest(actor.controllerId(), v)
                && v.attachedToId()
                        .flatMap(hid -> LibraryCardSupport.findView_ActionWave14(actor.game(), hid))
                        .filter(host -> !host.isAnyContested()
                                && isAlly().test(actor.game(), host)
                                && isReady().test(actor.game(), host))
                        .isPresent();
        BiPredicate<View, View> equipOnYoungerVamp = (actor, v) -> ActionCardHelpers.isEquipment_ActionWave14(v)
                && !v.isAnyContested()
                && LibraryCardSupport.canReceiveEquipmentOrRetainer(actor.game(), v, actor)
                && !actor.game().wouldSelfContest(actor.controllerId(), v)
                && v.attachedToId()
                        .flatMap(hid -> LibraryCardSupport.findView_ActionWave14(actor.game(), hid))
                        .filter(host -> !host.isAnyContested()
                                && isVampire().test(actor.game(), host)
                                && isReady().test(actor.game(), host)
                                && LibraryCardSupport.capacityOf(host) < LibraryCardSupport.capacityOf(actor))
                        .isPresent();
        return ActionCardHelpers.actionCard(id, "Mesmerize", "dom", null, 0, 0, false)
                .gameAction(stealEquipmentAction(equipOnAlly, vampireWith("dom")))
                .gameAction(stealEquipmentAction(equipOnYoungerVamp, vampireWithSuperior("dom")));
    }

    /**
     * Builds {@code Mesu Bedshet} ({@code 101206}): Ministry, 1 blood, +1 stealth; reveal top card
     * of crypt; if Ministry, move to uncontrolled and add 2 blood if younger; else shuffle crypt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mesuBedshet(String id) {
        return ActionCardHelpers.actionCard(id, "Mesu Bedshet", null, "Ministry", 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    if (ctrl.crypt().isEmpty()) {
                                        return;
                                    }
                                    CardView top = ctrl.crypt().getFirst();
                                    String revealedName = top.optionalCard().map(Card::name).orElse("card");
                                    boolean isMinistry = top.optionalCard()
                                            .flatMap(c -> Clan.fromName(c.get(Card.CLAN)))
                                            .filter(Clan.MINISTRY::equals)
                                            .isPresent();
                                    if (isMinistry) {
                                        CardView drawn = ctrl.drawCryptCard().orElse(null);
                                        if (drawn != null) {
                                            int actorCap = ActionCardHelpers.capacityOf(action.actingMinion());
                                            boolean younger = ActionCardHelpers.capacityOf(drawn) < actorCap;
                                            if (younger) {
                                                drawn.set(Attributes.BLOOD,
                                                        drawn.optionalInteger(Attributes.BLOOD, 0) + 2);
                                            }
                                            game.view().appendCurrentActionLogDetail(
                                                    "Revealed " + revealedName + " (Ministry) -> uncontrolled"
                                                            + (younger ? " (+2 blood)" : ""));
                                        }
                                        ctrl.reconcile();
                                    } else {
                                        game.view().appendCurrentActionLogDetail(
                                                "Revealed " + revealedName + " (not Ministry) -> shuffled crypt");
                                        ctrl.shuffle(ctrl.crypt());
                                    }
                                    game.reconcile();
                                }))
                        .assignable(vampireOfClan(Clan.MINISTRY))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !game.view().player(s.controllerId()).crypt().isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Mind Numb} ({@code 101211}): 1 blood; {@code [pre]} Ⓓ lock a ready unlocked
     * vampire and place a stun counter on them (does not unlock during next unlock phase);
     * {@code [PRE]} as above at {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mindNumb(String id) {
        BiPredicate<Game, View> unlockedVamp = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isVampire().test(game, v)
                && !v.optionalBoolean(Attributes.LOCKED, false);
        return CardBuilder.create(id)
                .name("Mind Numb")
                .type(CardTypes.ACTION)
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(mindNumbMode(0, vampireWith("pre"), unlockedVamp))
                .gameAction(mindNumbMode(1, vampireWithSuperior("pre"), unlockedVamp));
    }

    private static GameActionDefinitionBuilder mindNumbMode(
            int stealth, BiPredicate<Game, View> assignable, BiPredicate<Game, View> unlockedVamp) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> unlockedVamp.test(game, t))
                                .ifPresent(target -> {
                                    target.set(Attributes.LOCKED, true);
                                    target.set(Attributes.STUN_COUNTERS,
                                            target.optionalInteger(Attributes.STUN_COUNTERS, 0) + 1);
                                    game.reconcile();
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> unlockedVamp.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), existsViewMatching(unlockedVamp)))
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds {@code Mind of a Child} ({@code 101212}): 3 blood; {@code [dem]} Ⓓ attach to a ready
     * vampire (cannot play cards requiring Disciplines; vampires can burn as +1 stealth action);
     * {@code [DEM]} as above, and -1 capacity (minimum 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mindOfAChild(String id) {
        return ActionCardHelpers.actionCard(id, "Mind of a Child", "dem", null, 3, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.CAPACITY, -1, "Mind of a Child (-1 capacity)", Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(mindOfAChildMode(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("dem")))
                .gameAction(mindOfAChildMode(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("dem")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Mind of a Child")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && ActionCardHelpers.findActionSource(game, action)
                                                .flatMap(View::attachedTo)
                                                .map(h -> !action.actingPlayerId().equals(h.controllerId()))
                                                .orElse(false))
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .evaluate((game, av) -> av.provider()
                                .flatMap(View::attachedTo)
                                .ifPresent(h -> {
                                    if (!av.controllerId().equals(h.controllerId())) {
                                        av.set(Attributes.TARGET_PLAYER, h.controllerId());
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)));
    }

    private static GameActionDefinitionBuilder mindOfAChildMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                .filter(t -> isReady().test(game, t)
                                        && isVampire().test(game, t)
                                        && !t.isAnyContested())
                                .ifPresent(target -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                        game, action, target, target.controllerId(),
                                        card -> card.setEffectLevel(level)))))
                .assignable(assignable)
                .usable(allOf(readyWithBlood(3), existsViewMatching(allOf(isReady(), isVampire()))))
                .usable(StandardGameActions.handProviderUsable())
                .argument(ActionCardHelpers.readyVampireTargetArg());
    }

    /**
     * Builds {@code Monstrous Form} ({@code 102253}): Action / Combat; {@code [dom][pro]} once per
     * round combat card (+1 strength this combat, cancel-safe per {@code [ANK 20190104]});
     * {@code [DOM][PRO]} +1 stealth action attaching to acting vampire (lock to get +1 strength,
     * 1 maneuver, or 1 press).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder monstrousForm(String id) {
        return CardBuilder.create(id)
                .name("Monstrous Form")
                .type("Action / Combat")
                .disciplines("dom pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":inf_strength")
                                .duration(CombatEffectDuration.COMBAT)
                                .initialUses(-1)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Monstrous Form")
                                .build())
                        .assignable(vampireWithAll("dom", "pro"))
                        .usable(notPlayedCombatCardInRound(id))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                        game, action, action.actingMinion(), action.actingPlayerId(), null)))
                        .assignable(vampireWithAllSuperior("dom", "pro"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":strength")
                        .name("Monstrous Form: Lock for +1 Strength")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":strength_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(-1)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Monstrous Form")
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isUnlockedAttachedMonstrousForm(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":maneuver")
                        .name("Monstrous Form: Lock for 1 Maneuver")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":maneuver_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(1)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isUnlockedAttachedMonstrousForm(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":press")
                        .name("Monstrous Form: Lock for 1 Press")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":press_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(1)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isUnlockedAttachedMonstrousForm(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    private static boolean isUnlockedAttachedMonstrousForm(Game game, View provider, View subject) {
        return provider != null
                && subject != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false);
    }

    /**
     * Builds {@code New Management} ({@code 101280}): do not replace until after this action
     * ({@code [LSJ 20001120]}); take control of a location that is free or costs 1 blood or pool
     * (may target own location per {@code [LSJ 20080803-2]}; relocates attached locations per
     * {@code [RTR 19980623]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder newManagement(String id) {
        BiPredicate<View, View> cheapLocation = (actor, v) -> v.isInPlay()
                && !v.isAnyContested()
                && isLocationPermanent().test(actor.game(), v)
                && v.optionalCard().map(ActionCardsMtoO::isFreeOrCostOne).orElse(false);
        return CardBuilder.create(id)
                .name("New Management")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterAction()
                        .action(ActionDefinition.builder()
                                .directed((game, action) -> action != null
                                        && action.targetCard()
                                                .map(c -> !action.actingPlayerId().equals(c.controllerId()))
                                                .orElse(false))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                            .filter(loc -> cheapLocation.test(actor, loc))
                                            .ifPresent(loc -> MinionActionResolvers.transferPermanentControl(
                                                    game, loc, action.actingPlayer()));
                                }))
                        .argument(ActionCardHelpers.actorScopedCardArgument_ActionWave14(cheapLocation))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), LibraryCardSupport.existsActorScopedView(cheapLocation)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code New Moon Sigil} ({@code 101281}): 2 blood, burn option, +1 stealth, max 1 per
     * vampire; {@code [spi]} attach to a vampire you control (ready or torpor) for 1 optional
     * maneuver each combat; {@code [SPI]} also allows burning 2 blood via {@code PAY_COST} for +1
     * stealth during an action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder newMoonSigil(String id) {
        BiPredicate<View, View> ownVamp = (actor, v) -> {
            Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
            return isVampire().test(actor.game(), v)
                    && (r == Region.READY || r == Region.TORPOR)
                    && !v.isAnyContested()
                    && actor.controllerId().equals(v.controllerId())
                    && notHasAttachedCard(id).test(actor.game(), v);
        };
        return ActionCardHelpers.actionCard(id, "New Moon Sigil", "spi", null, 2, false, true)
                .maxOnePerMinion()
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(newMoonSigilPlayMode(ownVamp, Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("spi")))
                .gameAction(newMoonSigilPlayMode(ownVamp, Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("spi")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("New Moon Sigil: Burn 2 Blood for +1 Stealth")
                        .inPlayProvidedAbility()
                        .variableBloodCost((game, av) -> 2)
                        .modifier(ActionEffectDefinition.modifier()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.STEALTH, 1, "New Moon Sigil (+1 stealth)")))
                        .assignable(isVampire())
                        .usable(canPayBlood(2))
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && Attributes.EFFECT_LEVEL_SUPERIOR
                                        .equals(provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .isPresent()));
    }

    private static GameActionDefinitionBuilder newMoonSigilPlayMode(
            BiPredicate<View, View> ownVamp, String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.targetMinion()
                                    .filter(target -> ownVamp.test(actor, target))
                                    .ifPresent(target -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                            game, action, target, target.controllerId(),
                                            c -> c.setEffectLevel(level)));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire you control")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> ownVamp.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(2), ActionCardHelpers.existsActorScopedView_Wave16(ownVamp)))
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds {@code Night Moves} ({@code 101283}): {@code [obf]} Ⓓ bleed predator or prey at +3
     * stealth (excess above 1 pool ignored via {@link Attributes#MAX_BLEED_POOL_BURN});
     * {@code [OBF]} as above at +6 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nightMoves(String id) {
        return ActionCardHelpers.actionCard(id, "Night Moves", "obf", 0)
                .gameAction(nightMovesAction(3, vampireWith("obf")))
                .gameAction(nightMovesAction(6, vampireWithSuperior("obf")));
    }

    private static GameActionDefinitionBuilder nightMovesAction(int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .bleed()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.set(Attributes.MAX_BLEED_POOL_BURN, 1);
                            resolveBleedAction(game, action);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> predatorOrPreyIds(av.game(), av.controllerId()))
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, s) -> game != null && s != null
                                && !predatorOrPreyIds(game, s.controllerId()).isEmpty()))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static List<UUID> predatorOrPreyIds(Game game, UUID controllerId) {
        PlayerView ctrl = game.view().player(controllerId);
        List<UUID> targets = new ArrayList<>(2);
        if (ctrl.prey() != null && !ctrl.prey().isOusted()) {
            targets.add(ctrl.prey().id());
        }
        if (ctrl.predator() != null && !ctrl.predator().isOusted()
                && !targets.contains(ctrl.predator().id())) {
            targets.add(ctrl.predator().id());
        }
        return targets;
    }

    /**
     * Builds {@code Nosferatu Performance Art} ({@code 101301}): cost 2, Nosferatu (+1 stealth if
     * capacity > 5); Ⓓ send a Toreador to torpor OR burn a location requiring Toreador.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nosferatuPerformanceArt(String id) {
        BiPredicate<Game, View> readyToreador = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReady().test(game, v)
                && hasClan(Clan.TOREADOR).test(game, v);
        BiPredicate<Game, View> toreadorLocation = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isLocationPermanent().test(game, v)
                && v.optionalCard()
                        .flatMap(c -> Clan.fromName(c.get(Card.CLAN)))
                        .filter(Clan.TOREADOR::equals)
                        .isPresent();
        return ActionCardHelpers.actionCard(id, "Nosferatu Performance Art", null, 2)
                .clan("Nosferatu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth((game, action) -> action != null
                                        && action.actingMinion().integerValue(Attributes.CAPACITY, 0).value() > 5
                                        ? 1 : 0)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyToreador.test(game, t))
                                        .ifPresent(target -> game.queue().push(Events.changeMinionRegion(
                                                target.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT)))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Toreador vampire to send to torpor")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyToreador.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(readyToreador)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth((game, action) -> action != null
                                        && action.actingMinion().integerValue(Attributes.CAPACITY, 0).value() > 5
                                        ? 1 : 0)
                                .directed(true)
                                .burnsLocation()
                                .resolveAction((game, action) -> action.targetCard()
                                        .filter(loc -> toreadorLocation.test(game, loc))
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Toreador location to burn")
                                .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> toreadorLocation.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(toreadorLocation)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Of Noble Blood} ({@code 101315}): 1 blood, +1 stealth, requires ready
     * Primogen, Title; directed if targeting another Methuselah's vampire ({@code [ANK 20190606]});
     * attach to a non-titled non-Caitiff Camarilla vampire with capacity > 5 to represent Primogen.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ofNobleBlood(String id) {
        BiPredicate<Game, View> targetVamp = (game, v) -> v != null
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReady().test(game, v)
                && hasSect(Sect.CAMARILLA).test(game, v)
                && isNonTitled().test(game, v)
                && !hasClan(Clan.CAITIFF).test(game, v)
                && ActionCardHelpers.capacityOf(v) > 5;
        return ActionCardHelpers.actionCard(id, "Of Noble Blood", null, null, 1, false, false)
                .title(Title.PRIMOGEN)
                .subtype("Title")
                .attributeEffect(Attributes.TITLE, Title.PRIMOGEN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && action.targetMinion()
                                                .map(t -> !action.actingPlayerId().equals(t.controllerId()))
                                                .orElse(false))
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(v -> targetVamp.test(game, v))
                                        .ifPresent(v -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                game, action, v, v.controllerId(), null))))
                        .argument(ActionCardHelpers.inPlayMinionArgument_Wave16(targetVamp))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(targetVamp)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Open War} ({@code 101324}): Baron, +1 stealth, once per game (cancel-safe);
     * Anarchs can enter combat (Ⓓ) or burn a location (2 pool, Ⓓ, requires Anarch per
     * {@code [LSJ 20080604]}); Methuselahs can use a master phase action to move 1 pool counter
     * onto Open War (at 4 counters, burn and gain 4 pool).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder openWar(String id) {
        return CardBuilder.create(id)
                .name("Open War")
                .type(CardTypes.ACTION)
                .title(Title.BARON)
                .oncePerGame()
                .survivesZeroCounters()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    game.view().set(Attributes.OPEN_WAR_PLAYED, true);
                                    action.sourceCard().ifPresent(card -> {
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.moveTo(Region.IN_PLAY);
                                        card.syncProvidedGameActions();
                                        game.reconcile();
                                        game.view().fireTriggersNow(TriggerContext.of(
                                                TriggerType.CARD_ENTER_PLAY, card.id()));
                                    });
                                }))
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null
                                        && !game.view().optionalBoolean(Attributes.OPEN_WAR_PLAYED, false)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Open War: Enter Combat")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .requiredSect(Sect.ANARCH)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null
                                        && game.views().anyMatch(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && isMinion().test(game, v)
                                                && isReady().test(game, v)
                                                && !subject.controllerId().equals(v.controllerId()))))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("Open War: Burn Location")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn_location")
                                .directed(true)
                                .burnsLocation()
                                .requiredSect(Sect.ANARCH)
                                .variablePoolCost((game, action) -> 2)
                                .resolveAction((game, action) -> action.targetCard()
                                        .filter(loc -> loc.isInPlay()
                                                && !loc.isAnyContested()
                                                && isLocationPermanent().test(game, loc))
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(
                                readyWithPool(2),
                                (game, subject) -> game != null
                                        && game.views().anyMatch(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && isLocationPermanent().test(game, v))))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider))
                        .argument(StandardGameActions.anyInPlayLocationTargetArgument(Attributes.TARGET_CARD)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Open War: Move 1 Pool Counter")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                hasMasterAction(),
                                canPayPool(1),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider))
                        .evaluate((game, av) -> av.provider().ifPresent(openWar -> {
                            if (!(av.controller() instanceof PlayerView player)) {
                                return;
                            }
                            player.set(Attributes.MASTER_ACTIONS,
                                    Math.max(0, player.optionalInteger(Attributes.MASTER_ACTIONS, 0) - 1));
                            StandardGameActions.payPool(game, player, 1);
                            GameEventHandler.enqueueCheckGameState(game);
                            int counters = openWar.optionalInteger(Attributes.COUNTERS, 0) + 1;
                            openWar.set(Attributes.COUNTERS, counters);
                            if (counters >= 4) {
                                StandardGameActions.burnPermanentToAshHeap(game, openWar);
                                if (!player.isOusted()) {
                                    player.set(Attributes.POOL, player.pool() + 4);
                                }
                            }
                            game.reconcile();
                        })));
    }

    private static List<UUID> preyUncontrolledIds(Game game, UUID controllerId) {
        PlayerView prey = game.view().player(controllerId).prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return prey.uncontrolledViews().stream().map(View::id).toList();
    }

    private static GameActionDefinitionBuilder stealEquipmentAction(
            BiPredicate<View, View> filter, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                    .filter(eq -> filter.test(actor, eq))
                                    .ifPresent(eq -> LibraryCardSupport.transferEquipmentOrRetainer(game, eq, actor));
                        }))
                .argument(ActionCardHelpers.actorScopedCardArgument_ActionWave14(filter))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), LibraryCardSupport.existsActorScopedView(filter)))
                .usable(StandardGameActions.handProviderUsable());
    }
}
