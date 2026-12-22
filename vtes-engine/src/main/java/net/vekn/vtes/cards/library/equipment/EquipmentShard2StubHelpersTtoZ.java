package net.vekn.vtes.cards.library.equipment;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.EnumAttributeEffect;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Factory methods and engine hooks for Equipment Shard 2 Slice 3 ({@code Tinglestripe}
 * {@code 101985} through {@code Zaire River Ferry} {@code 102203}): all 8 Slice 3 stub
 * implementations and all 5 substantive Slice 3 remediations.
 */
public final class EquipmentShard2StubHelpersTtoZ {

    /**
     * Comma-separated list of vampire Discipline names temporarily granted ({@code +1} level each)
     * by burning {@code Vial of Elder Vitae} ({@code 102114}), expiring at the start of the
     * controller's next unlock phase.
     */
    public static final String VIAL_ELDER_VITAE_DISCIPLINES =
            MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("vialElderVitaeDisciplines");

    /**
     * Attribute on {@code Vial of Zapathasura's Vitae} ({@code 102391}) caching the bearer minion
     * UUID so burn triggers still identify the vampire after detachment.
     */
    public static final String VIAL_ZAPATHASURA_BEARER = "vialZapathasuraBearer";

    /**
     * Turn-scoped unlock-phase marker on {@code Weirding Stone} ({@code 102170}) indicating its
     * library peek was already used during the active Methuselah's unlock phase.
     */
    public static final String WEIRDING_STONE_USED =
            MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("weirdingStoneUsed");

    /**
     * Turn-scoped unlock-phase marker on {@code Weirding Stone} ({@code 102170}) storing the UUID
     * of the peeked top Master card eligible to be burned for 1 blood.
     */
    public static final String WEIRDING_STONE_PEEKED_MASTER =
            MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("weirdingStonePeekedMaster");

    /**
     * Attribute on {@code Wooden Stake} ({@code 102192}) recording {@code combatId:round:pass}
     * when this Stake resolved its melee strike so only Stake damage is counted.
     */
    public static final String WOODEN_STAKE_STRUCK_PASS = "woodenStakeStruckPass";

    /**
     * Attribute on {@code Wooden Stake} ({@code 102192}) recording the combat UUID associated with
     * {@link Attributes#WOODEN_STAKE_COMBAT_DAMAGE}.
     */
    public static final String WOODEN_STAKE_COMBAT_ID = "woodenStakeCombatId";

    private static final String CARD_VIAL_ZAPATHASURA = "102391";
    private static final String CARD_ZAIRE_RIVER_FERRY = "102203";
    private static final String CARD_TARGET_RETAINER_AIM = "101941:aim";
    private static final String HAVEN_SUBTYPE = "Haven";
    private static final String MASTER_TYPE = "Master";
    private static final String RETAINER_TYPE = "Retainer";
    private static final String VEHICLE_SUBTYPE = "Vehicle";
    private static final String CLAN_LASOMBRA = "Lasombra";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_TREMERE = "Tremere";
    private static final String CLAN_TREMERE_ANTITRIBU = "Tremere antitribu";
    private static final String CLAN_TZIMISCE = "Tzimisce";

    private static final List<String> SORTED_VAMPIRE_DISCIPLINES = Disciplines.VAMPIRE_DISCIPLINES.stream()
            .sorted(Comparator.naturalOrder())
            .toList();

    private EquipmentShard2StubHelpersTtoZ() {
    }

    /**
     * Builds {@code Tinglestripe} ({@code 101985}): non-gun ranged weapon requiring Mytherceria
     * ({@code [myt]}/{@code [MYT]}), usable to strike only once each round ({@code [ANK 20230316]});
     * {@code [myt]} grants a {@code 2R} strike, while {@code [MYT]} grants either {@code 2R} or
     * {@code 1R} with 1 optional maneuver each combat (unusable if the strike cannot be used per
     * {@code [LSJ 20021028]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tinglestripe(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition primary2R = StrikeDefinition.fixedDamage(
                id + ":strike",
                StrikeKind.WEAPON_STRIKE,
                2,
                DamageType.NORMAL,
                EquipmentCardHelpers.BOTH_RANGES,
                false);

        StrikeDefinition alt1R = StrikeDefinition.builder(id + ":strike_1r", StrikeKind.SPECIAL)
                .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                .fixedDamage(1)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    View weapon = resolveSourceCard(game, source).orElse(null);
                    if (weapon != null) {
                        combat.markWeaponUsedThisRound(weapon.id());
                    }
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int weaponBonus = weapon != null
                            ? weapon.optionalCard().flatMap(Card::weaponDefinition)
                            .map(w -> CombatModifier.weaponStrikeDamageBonus(game, combat, striker, weapon, w))
                            .orElse(0)
                            : 0;
                    int amount = Math.max(0, 1 + weaponBonus);
                    if (amount <= 0) {
                        return;
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(combat.opposingMinionId(striker.id()))
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(id)
                            .weaponEntityId(weapon != null ? weapon.id() : null)
                            .damageType(DamageType.NORMAL)
                            .initialAmount(amount)
                            .build());
                })
                .build();

        CombatEffectDefinition superiorMode = CombatEffectDefinition.builder(id + ":strike_1r")
                .duration(CombatEffectDuration.COMBAT)
                .autoAttachInCombat(true)
                .strikeDefinition(alt1R)
                .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combatView, minion, source) -> combatView instanceof CombatView combat
                                && canUseSuperiorTinglestripeMode(game, combat, minion, source))
                        .build())
                .forbidsStrike((game, combat, eff, striker, candidate) -> {
                    if (!eff.id().equals(candidate.sourceCardId())) {
                        return Optional.empty();
                    }
                    return canUseSuperiorTinglestripeMode(game, combat, striker, eff)
                            ? Optional.empty()
                            : Optional.of("Tinglestripe superior 1R strike is not currently usable");
                })
                .build();

        return CardBuilder.create(id)
                .name("Tinglestripe")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .disciplines("myt")
                .notGun()
                .weapon(WeaponDefinition.builder(primary2R)
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .oncePerRound(true))
                .combatEffect(superiorMode)
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf")
                        .name("Tinglestripe [myt]")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 0, 0, Attributes.EFFECT_LEVEL_INFERIOR)))
                        .assignable(vampireWith("myt"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Tinglestripe [MYT]")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 0, 0, Attributes.EFFECT_LEVEL_SUPERIOR)))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds the remediated {@code Treasured Samadji} ({@code 102015}): unique Ravnos equipment
     * (1 pool); {@code +1} bleed guarded on Ravnos vampire host ({@code [ANK 20180719-3]}); once
     * each combat {@code 102015:dodge} strike checking attached ready bearer, equipment prohibition,
     * combat window, and strike restrictions.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder treasuredSamadji(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Treasured Samadji", 1, 0, true, false, false, CLAN_RAVNOS,
                        vampireOfClan(Clan.RAVNOS), null)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                        host -> host != null && vampireOfClan(Clan.RAVNOS).test(host.game(), host))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":dodge")
                        .name("Treasured Samadji: Strike: Dodge")
                        .use()
                        .allowOutOfTurn()
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !vampireOfClan(Clan.RAVNOS).test(game, subject)
                                    || subject.isAnyContested()
                                    || game.view().currentGameAction().isPresent()
                                    || !game.view().currentWindow().isCombatWindow()
                                    || provider.isUsedInCombat("dodge")) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null
                                    || !combat.isCombatant(subject.id())
                                    || combat.step() != CombatStep.CHOOSE_STRIKES
                                    || combat.isEquipmentForbidden(subject.id())
                                    || combat.isEquipmentLockedUntilNextRound(provider)
                                    || !Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                                    || combat.declaredStrike(subject.id()).isPresent()) {
                                return false;
                            }
                            boolean committedAllows = combat.strikePass() > 0
                                    || combat.committedStrikeSource(subject.id())
                                    .map(provider.id()::equals)
                                    .orElse(true);
                            if (!committedAllows) {
                                return false;
                            }
                            StrikeCandidate dodge = StrikeCandidate.builder(StrikeKind.DODGE)
                                    .sourceCardId(provider.id())
                                    .build();
                            return combat.strikeRestrictionReason(subject.id(), dodge).isEmpty();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            CombatView combat = game.view().mandatoryCurrentCombat();
                            provider.markUsedInCombat("dodge");
                            combat.chooseStrike(
                                    av.controllerId(), StrikeKind.DODGE, null, provider.id(), null, false, false);
                        })));
    }

    /**
     * Builds the remediated {@code Unlicensed Taxicab} ({@code 102078}): 0-cost Vehicle equipped
     * with {@code ActionKind.EQUIP} at {@code +1} additional stealth (base stealth {@code 2}),
     * granting {@code +1} stealth on hunt, recruit, and employ actions; burns immediately when
     * blocked by a Prince or Archbishop (handled in {@link ActionView}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder unlicensedTaxicab(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Unlicensed Taxicab")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .vehicle()
                .subtype(VEHICLE_SUBTYPE)
                .actionModifier(LibraryActionModifiers.attachedHuntOrRecruitOrEmployStealth(1))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 0, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), not(hasAttachedVehicle())))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds the remediated {@code Veneficorum Artum Sanguis} ({@code 102102}): unique equipment;
     * vampire bearer has superior Blood Sorcery ({@code [THA]}); any Tremere or Tremere antitribu
     * may enter combat with the opposing ready bearer as a {@code (D)} action requiring those clans
     * ({@code [LSJ 20080604]}), capturing {@link Attributes#TARGET_MINION} at announcement.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder veneficorumArtumSanguis(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> tremereReq = anyOf(
                vampireOfClan(Clan.TREMERE), vampireOfClan(Clan.TREMERE_ANTITRIBU));
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Veneficorum Artum Sanguis", 0, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Veneficorum Artum Sanguis: Enter Combat with Bearer")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .requiredClans(CLAN_TREMERE, CLAN_TREMERE_ANTITRIBU)
                                .resolveAction((game, action) ->
                                        StandardGameActions.resolveEnterCombatAction(game, action)))
                        .assignable(tremereReq)
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null || !isReadyAndUnlocked().test(game, subject)
                                    || subject.isAnyContested()) {
                                return false;
                            }
                            return provider.attachedTo()
                                    .filter(bearer -> !bearer.id().equals(subject.id())
                                            && !Objects.equals(subject.controllerId(), bearer.controllerId())
                                            && isReady().test(game, bearer)
                                            && !bearer.isAnyContested())
                                    .isPresent();
                        })
                        .evaluate((game, av) -> av.provider()
                                .flatMap(View::attachedToId)
                                .ifPresent(bid -> av.set(Attributes.TARGET_MINION, bid))));
    }

    /**
     * Builds {@code Vial of Elder Vitae} ({@code 102114}): 1-pool equipment; bearer vampire may
     * burn this card to gain {@code +1} level of any vampire Discipline not already at superior
     * until controller's next unlock phase.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vialOfElderVitae(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Vial of Elder Vitae", 1, 0, false, false, false, null, isMinion(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Vial of Elder Vitae: Burn for +1 Level of a Discipline")
                        .use()
                        .allowOutOfTurn()
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .description("Choose a Discipline not already at superior level to gain +1 level")
                                .options(av -> av.subject()
                                        .map(vamp -> eligibleElderVitaeDisciplines(vamp).stream()
                                                .map(d -> new ArgumentPromptSpec.OptionItem(d, d))
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !isVampire().test(game, subject)
                                    || subject.isAnyContested()
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat != null && combat.isCombatant(subject.id())
                                    && (combat.isEquipmentForbidden(subject.id())
                                    || combat.isEquipmentLockedUntilNextRound(provider))) {
                                return false;
                            }
                            return !eligibleElderVitaeDisciplines(subject).isEmpty();
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            if (provider == null || subject == null || !provider.isInPlay()) {
                                return;
                            }
                            String chosen = normalizeVampireDiscipline(
                                    av.optionalString(Attributes.OPTION).orElse(null));
                            List<String> eligible = eligibleElderVitaeDisciplines(subject);
                            if (chosen == null || !eligible.contains(chosen)) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            String existing = subject.optionalString(VIAL_ELDER_VITAE_DISCIPLINES).orElse("");
                            String updated = existing.isBlank() ? chosen : existing + "," + chosen;
                            subject.set(VIAL_ELDER_VITAE_DISCIPLINES, updated);
                            game.reconcile();
                        }));
    }

    /**
     * Returns dynamic {@link AttributeEffect}s for any active {@code Vial of Elder Vitae}
     * ({@code 102114}) temporary Discipline boosts stored on {@code host}. Intended to be invoked
     * from {@link CardView#extraAttributeEffects()}.
     *
     * @param host candidate card view, may be null
     * @return list of {@code +1} Discipline level effects (empty when none active)
     */
    public static List<AttributeEffect> vialOfElderVitaeExtraEffects(View host) {
        if (host == null || !host.isInPlay() || host.isAnyContested()) {
            return List.of();
        }
        String raw = host.optionalString(VIAL_ELDER_VITAE_DISCIPLINES).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        List<AttributeEffect> effects = new ArrayList<>();
        for (String token : raw.split(",")) {
            String disc = normalizeVampireDiscipline(token);
            if (disc != null) {
                effects.add(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return disc;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return incrementDisciplineValue(current, "Vial of Elder Vitae");
                    }
                });
            }
        }
        return effects;
    }

    /**
     * Builds the remediated {@code Vial of Garou Blood} ({@code 102115}): 1-pool equipment;
     * {@code 102115:burn} uses {@code .use().allowOutOfTurn()} (not {@code .combat(...)}) so it
     * neither records a played combat card nor over-gates on {@code canGainLimitedAdditionalStrike},
     * while checking {@code !combat.isEquipmentForbidden} and {@code currentGameAction().isEmpty()}.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vialOfGarouBlood(String id) {
        Objects.requireNonNull(id, "Card id is null");
        CombatEffectDefinition.Builder garouEffect = CombatEffectDefinition.builder(id + ":effect")
                .duration(CombatEffectDuration.COMBAT)
                .autoAttachInCombat(false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, 1, "Vial of Garou Blood (+1 strength)"))
                .limitedAdditionalStrike(true)
                .equipmentForbidden(true)
                .onAttach((game, combat, effect) -> effect.subjectId()
                        .filter(combat::canGainLimitedAdditionalStrike)
                        .ifPresent(combat::addLimitedAdditionalStrike));

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Vial of Garou Blood", 1, 0, false, false, false, null, isMinion(), null)
                .combatEffect(garouEffect)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Vial of Garou Blood: Burn for +1 Strength & Additional Strike")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !isVampire().test(game, subject)
                                    || subject.isAnyContested()
                                    || game.view().currentGameAction().isPresent()
                                    || !game.view().currentWindow().isCombatWindow()) {
                                return false;
                            }
                            return game.view().currentCombat()
                                    .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                            && c.isCombatant(subject.id())
                                            && Optional.of(subject.controllerId()).equals(c.impulsePlayerId())
                                            && !c.isEquipmentForbidden(subject.id())
                                            && !c.isEquipmentLockedUntilNextRound(provider))
                                    .isPresent();
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (provider == null || subject == null || combat == null || !provider.isInPlay()) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            combat.attachEffect(id + ":effect", subject.id(), provider.id(), id);
                            combat.recordImpulsePlay(subject.controllerId());
                        }));
    }

    /**
     * Builds {@code Vial of Zapathasura's Vitae} ({@code 102391}): unique Ravnos equipment
     * (1 pool); chooses Animalism ({@code [ani]}), Obfuscate ({@code [obf]}), or Presence
     * ({@code [pre]}) stored in {@link Attributes#VIAL_ZAPATHASURA_DISCIPLINE}; Ravnos-guarded
     * {@code +1} strength and {@code +1} level of chosen Discipline; cannot be moved or stolen;
     * sends bearer vampire to torpor when burned.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vialOfZapathasurasVitae(String id) {
        Objects.requireNonNull(id, "Card id is null");
        List<ArgumentPromptSpec.OptionItem> disciplineOptions = List.of(
                new ArgumentPromptSpec.OptionItem(Disciplines.ANIMALISM, "Animalism"),
                new ArgumentPromptSpec.OptionItem(Disciplines.OBFUSCATE, "Obfuscate"),
                new ArgumentPromptSpec.OptionItem(Disciplines.PRESENCE, "Presence"));

        return CardBuilder.create(id)
                .name("Vial of Zapathasura's Vitae")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .clan(CLAN_RAVNOS)
                .poolCost(1)
                .unique()
                .attributeEffect(Attributes.STRENGTH, 1,
                        host -> host != null && vampireOfClan(Clan.RAVNOS).test(host.game(), host))
                .attributeEffect(zapathasuraDisciplineEffect(Disciplines.ANIMALISM, "ani"))
                .attributeEffect(zapathasuraDisciplineEffect(Disciplines.OBFUSCATE, "obf"))
                .attributeEffect(zapathasuraDisciplineEffect(Disciplines.PRESENCE, "pre"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveAttachCard(game, action, 0, 1, 0, null);
                                    action.sourceCard().ifPresent(vial -> {
                                        String chosen = normalizeZapathasuraDiscipline(
                                                action.optionalString(Attributes.OPTION).orElse(null));
                                        if (chosen != null) {
                                            vial.set(Attributes.VIAL_ZAPATHASURA_DISCIPLINE, chosen);
                                        }
                                        vial.set(VIAL_ZAPATHASURA_BEARER, action.actingMinionId());
                                    });
                                }))
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .description("Choose Animalism, Obfuscate, or Presence for Vial of Zapathasura's Vitae")
                                .options(disciplineOptions)
                                .build())
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":choose_discipline")
                        .name("Vial of Zapathasura's Vitae: Choose Discipline ([ani], [obf], or [pre])")
                        .use()
                        .allowOutOfTurn()
                        .mandatory()
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .description("Choose Animalism, Obfuscate, or Presence for Vial of Zapathasura's Vitae")
                                .options(disciplineOptions)
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null && subject.id().equals(provider.controllerId())
                                && game.view().currentGameAction().isEmpty()
                                && provider.optionalString(Attributes.VIAL_ZAPATHASURA_DISCIPLINE)
                                .filter(s -> !s.isBlank()).isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(vial -> {
                            String chosen = normalizeZapathasuraDiscipline(
                                    av.optionalString(Attributes.OPTION).orElse(Disciplines.ANIMALISM));
                            vial.set(Attributes.VIAL_ZAPATHASURA_DISCIPLINE,
                                    chosen != null ? chosen : Disciplines.ANIMALISM);
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":sync_bearer")
                        .name("Vial of Zapathasura's Vitae: Track Bearer")
                        .onStateCheck()
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(vial -> vial.attachedToId()
                                        .ifPresent(bid -> vial.set(VIAL_ZAPATHASURA_BEARER, bid)))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_to_torpor")
                        .name("Vial of Zapathasura's Vitae: Send Bearer Vampire to Torpor on Burn")
                        .onCardBurned()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(vial -> onVialOfZapathasuraBurned(game, vial))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_cleanup")
                        .name("Vial of Zapathasura's Vitae: Clear Chosen Discipline on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(vial ->
                                vial.set(Attributes.VIAL_ZAPATHASURA_DISCIPLINE, (String) null))));
    }

    /**
     * Handles the burn trigger of {@code Vial of Zapathasura's Vitae} ({@code 102391}), sending its
     * bearer vampire to torpor. Idempotent via {@link #VIAL_ZAPATHASURA_BEARER}; intended to be
     * invoked both from the card's {@code onCardBurned} trigger and from
     * {@code ActionModifierReactionHelpers.burnPermanentToAshHeap} before detachment.
     *
     * @param game      active game instance
     * @param permanent burned permanent card view
     */
    public static void onVialOfZapathasuraBurned(Game game, View permanent) {
        if (game == null || permanent == null
                || !CARD_VIAL_ZAPATHASURA.equals(permanent.optionalString(Attributes.CARD_ID).orElse(null))) {
            return;
        }
        UUID bearerId = permanent.optionalId(Attributes.ATTACHED_TO)
                .or(() -> permanent.optionalId(VIAL_ZAPATHASURA_BEARER))
                .orElse(null);
        permanent.set(VIAL_ZAPATHASURA_BEARER, (UUID) null);
        permanent.set(Attributes.VIAL_ZAPATHASURA_DISCIPLINE, (String) null);
        if (bearerId == null || !game.hasView(bearerId)) {
            return;
        }
        View bearer = game.getView(bearerId);
        if (isVampire().test(game, bearer)
                && bearer.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
            game.queue().push(Events.changeMinionRegion(
                    bearer.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        }
    }

    /**
     * Builds {@code Waxen Poetica} ({@code 102162}): unique non-gun ranged weapon (1 pool) dealing
     * {@code 2R} aggravated damage; not usable against a vampire with Celerity ({@code [cel]}), an
     * ally, or a retainer; burns after resolution ({@code [LSJ 20001127-2]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder waxenPoetica(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                .fixedDamage(2)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() != StrikeKind.DODGE) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .weaponEntityId(source != null ? source.id() : null)
                                .damageType(DamageType.AGGRAVATED)
                                .initialAmount(2)
                                .build());
                    }
                    if (source != null && source.isInPlay()) {
                        StandardGameActions.burnPermanentToAshHeap(game, source);
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Waxen Poetica", 1, 0, true, false, false, null, isMinion(), null)
                .notGun()
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.RANGED))
                .combatModifier(new CombatModifier() {
                    @Override
                    public Optional<String> strikeDeclarationProhibitionReason(
                            Game game, CombatView combat, View source, View striker, StrikeCandidate candidate) {
                        if (source == null || !source.id().equals(candidate.weaponCardId()) || striker == null) {
                            return Optional.empty();
                        }
                        boolean targetingRetainer = combat.attachedEffects().stream()
                                .anyMatch(e -> CARD_TARGET_RETAINER_AIM.equals(e.definitionId())
                                        && Optional.of(striker.id()).equals(e.subjectId())
                                        && e.optionalId(Attributes.TARGET_RETAINER_ID).isPresent());
                        if (targetingRetainer) {
                            return Optional.of("Waxen Poetica is not usable against a retainer");
                        }
                        UUID oppId = combat.opposingMinionId(striker.id());
                        View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                        if (opp == null) {
                            return Optional.empty();
                        }
                        if (opp.optionalCard().map(c -> LibraryCardSupport.hasCardType(c, RETAINER_TYPE)).orElse(false)) {
                            return Optional.of("Waxen Poetica is not usable against a retainer");
                        }
                        if (isAlly().test(game, opp)
                                || opp.optionalBoolean(Attributes.TEMP_COMBAT_ALLY, false)
                                || opp.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
                            return Optional.of("Waxen Poetica is not usable against an ally");
                        }
                        if (isVampire().test(game, opp)
                                && CardRequirements.effectiveDisciplineLevel(opp, Disciplines.CELERITY)
                                != DisciplineLevel.NONE) {
                            return Optional.of("Waxen Poetica is not usable against a vampire with Celerity");
                        }
                        return Optional.empty();
                    }
                });
    }

    /**
     * Builds {@code Weirding Stone} ({@code 102170}): Tzimisce equipment (1 blood); during any
     * Methuselah's unlock phase, controller may look at the top card of that Methuselah's library,
     * and if it is a Master card, the bearer vampire ({@code [ANK 20180719-3]}) may burn 1 blood to
     * burn it.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder weirdingStone(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Weirding Stone", 0, 1, false, false, false, CLAN_TZIMISCE,
                        vampireOfClan(Clan.TZIMISCE), null)
                .trigger(TriggerDefinitionBuilder.create(id + ":cleanup_unlock")
                        .name("Weirding Stone: Clear Unlock Phase Peek State")
                        .onPhaseEnd(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(stone -> clearWeirdingStonePeek(game, stone))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_cleanup")
                        .name("Weirding Stone: Clear Peek State on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(stone -> clearWeirdingStonePeek(game, stone))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Weirding Stone: Look at Top Card of Active Methuselah's Library")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !subject.id().equals(provider.controllerId())
                                    || game.view().phase() != Phase.UNLOCK
                                    || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                                    || game.view().currentGameAction().isPresent()
                                    || provider.optionalBoolean(WEIRDING_STONE_USED, false)) {
                                return false;
                            }
                            View bearer = provider.attachedTo().orElse(null);
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, bearer)
                                    || !isVampire().test(game, bearer)
                                    || bearer.isAnyContested()) {
                                return false;
                            }
                            UUID activeId = game.view().activePlayerId();
                            return activeId != null && game.hasView(activeId)
                                    && !game.view().player(activeId).library().isEmpty();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(stone -> {
                            stone.set(WEIRDING_STONE_USED, true);
                            UUID activeId = game.view().activePlayerId();
                            if (activeId == null || !game.hasView(activeId)) {
                                return;
                            }
                            PlayerView active = game.view().player(activeId);
                            if (active.library().isEmpty()) {
                                return;
                            }
                            CardView top = active.library().getFirst();
                            top.set(Attributes.PRIVATE_PEEK_VIEWER, stone.controllerId());
                            boolean isMaster = top.optionalCard()
                                    .map(c -> LibraryCardSupport.hasCardType(c, MASTER_TYPE))
                                    .orElse(false);
                            stone.set(WEIRDING_STONE_PEEKED_MASTER, isMaster ? top.id() : null);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_master")
                        .name("Weirding Stone: Burn 1 Blood to Burn Top Master Card")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !isVampire().test(game, subject)
                                    || subject.isAnyContested()
                                    || game.view().phase() != Phase.UNLOCK
                                    || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                                    || game.view().currentGameAction().isPresent()
                                    || !canPayBlood(1).test(game, subject)) {
                                return false;
                            }
                            return resolveWeirdingStoneTopMaster(game, provider).isPresent();
                        })
                        .evaluate((game, av) -> {
                            View stone = av.provider().orElse(null);
                            View bearer = av.subject().orElse(null);
                            if (stone == null || bearer == null || !canPayBlood(1).test(game, bearer)) {
                                return;
                            }
                            CardView topMaster = resolveWeirdingStoneTopMaster(game, stone).orElse(null);
                            if (topMaster == null) {
                                return;
                            }
                            StandardGameActions.payBlood(bearer, 1);
                            stone.set(WEIRDING_STONE_PEEKED_MASTER, (UUID) null);
                            topMaster.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                            UUID ownerId = topMaster.ownerId();
                            topMaster.moveTo(Region.ASH_HEAP);
                            if (game.hasView(ownerId)) {
                                game.view().player(ownerId).reconcile();
                            }
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Winchester Mansion} ({@code 102184}): unique equipment-location (0 cost);
     * vampire bearer has superior Dementation ({@code [DEM]}); at the end of controller's master
     * phase, if controller did not play a Master card from hand during that phase
     * ({@link Attributes#MASTER_PLAYED_FROM_HAND_THIS_TURN}), bearer vampire burns 1 blood.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder winchesterMansion(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Winchester Mansion", 0, 0, true, true, false, null, isMinion(), null)
                .attributeEffect(Disciplines.DEMENTATION, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .trigger(TriggerDefinitionBuilder.create(id + ":master_phase_end_burn")
                        .name("Winchester Mansion: Burn 1 Blood if No Master Card Played From Hand")
                        .onPhaseEnd(Phase.MASTER)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(mansion -> {
                            if (!mansion.isInPlay() || mansion.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, mansion)) {
                                return;
                            }
                            UUID activeId = context.subjectId() != null
                                    ? context.subjectId()
                                    : game.view().activePlayerId();
                            if (!Objects.equals(mansion.controllerId(), activeId)) {
                                return;
                            }
                            PlayerView ctrl = game.hasView(mansion.controllerId())
                                    ? game.view().player(mansion.controllerId())
                                    : null;
                            boolean playedMasterFromHand = game.view()
                                    .optionalBoolean(Attributes.MASTER_PLAYED_FROM_HAND_THIS_TURN, false)
                                    || (ctrl != null
                                    && ctrl.optionalBoolean(Attributes.MASTER_PLAYED_FROM_HAND_THIS_TURN, false));
                            if (playedMasterFromHand) {
                                return;
                            }
                            mansion.attachedTo()
                                    .filter(bearer -> bearer.isInPlay() && isVampire().test(game, bearer))
                                    .ifPresent(bearer -> StandardGameActions.payBlood(bearer, 1));
                        })));
    }

    /**
     * Builds {@code Wooden Stake} ({@code 102192}): 0-cost melee weapon ({@code strength} damage);
     * if this weapon inflicts more than 1 point of damage cumulatively to an opposing vampire in a
     * combat (tracked in {@link Attributes#WOODEN_STAKE_COMBAT_DAMAGE}), that vampire is sent to
     * torpor, does not unlock normally while in torpor ({@link Attributes#NO_UNLOCK_IN_TORPOR},
     * persisting even if the Stake burns or moves per {@code [LSJ 19980831]}/{@code [LSJ 20050114]}),
     * and the Stake transfers to them (or burns if they cannot have equipment per
     * {@code [LSJ 19980831]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder woodenStake(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .bonusDamage(0)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()));
                    if (amount <= 0) {
                        return;
                    }
                    if (source != null) {
                        source.set(WOODEN_STAKE_STRUCK_PASS,
                                combat.id() + ":" + combat.round() + ":" + combat.strikePass());
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(combat.opposingMinionId(striker.id()))
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(id)
                            .weaponEntityId(source != null ? source.id() : null)
                            .damageType(DamageType.NORMAL)
                            .initialAmount(amount)
                            .build());
                })
                .build();

        CombatEffectDefinition stakeTracker = CombatEffectDefinition.builder(id + ":stake_tracker")
                .duration(CombatEffectDuration.COMBAT)
                .autoAttachInCombat(true)
                .onDamageInflicted((game, combat, eff, victimId, totalDamage, opposingStrikeDamage, fromHand) ->
                        handleWoodenStakeDamageInflicted(
                                game, combat, eff, victimId, opposingStrikeDamage, fromHand))
                .onCombatEnd((game, combat, eff) -> resolveSourceCard(game, eff)
                        .ifPresent(EquipmentShard2StubHelpersTtoZ::clearWoodenStakeTracking))
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Wooden Stake", 0, 0, false, false, false, null, isMinion(), null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatEffect(stakeTracker)
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_cleanup")
                        .name("Wooden Stake: Clear Combat Damage Tracking on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(EquipmentShard2StubHelpersTtoZ::clearWoodenStakeTracking)));
    }

    /**
     * Builds the remediated {@code Writ of Acceptance} ({@code 102196}): 0-cost equipment with
     * {@code ActionKind.EQUIP} and {@code handProviderUsable()}; overrides bearer sect to
     * {@link Sect#CAMARILLA} strictly when bearer is a vampire.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder writOfAcceptance(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Writ of Acceptance", 0, 0, false, false, false, null, isMinion(), null)
                .attributeEffect(EnumAttributeEffect.set(
                        Attributes.SECT,
                        Sect.CAMARILLA,
                        "Camarilla from Writ of Acceptance",
                        host -> host != null && isVampire().test(host.game(), host)));
    }

    /**
     * Builds {@code Zaire River Ferry} ({@code 102203}): unique Lasombra Haven location-equipment
     * (2 blood, max 1 Haven per vampire); lock as a directed action targeting this Lasombra is
     * announced ({@link ActionState#AS_THE_ACTION_IS_ANNOUNCED}, {@code [LSJ 20081105]},
     * {@code [ANK 20190425]}) to fail that action; lock to give this Lasombra {@code +1} stealth.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder zaireRiverFerry(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Zaire River Ferry")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .clan(CLAN_LASOMBRA)
                .bloodCost(2)
                .unique()
                .location()
                .subtype(HAVEN_SUBTYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 2, 0, 0, null)))
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable(allOf(readyWithBlood(2), not(hasAttachedHaven())))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Zaire River Ferry: Lock to Fail Directed Action")
                        .use()
                        .allowOutOfTurn()
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable((game, provider, subject) -> {
                            if (!isUsableUnlockedLasombraLocation(game, provider, subject)
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentCombat().isPresent()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            return isDirectedAnnouncementAtBearer(action, subject)
                                    && Optional.of(subject.controllerId()).equals(action.impulsePlayerId());
                        })
                        .evaluate((game, av) -> {
                            View ferry = av.provider().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (ferry == null || action == null
                                    || ferry.optionalBoolean(Attributes.LOCKED, false)
                                    || action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED) {
                                return;
                            }
                            ferry.set(Attributes.LOCKED, true);
                            action.failFromEffect();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Zaire River Ferry: Lock for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "Zaire River Ferry (+1 stealth)"))
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable((game, provider, subject) -> isUsableUnlockedLasombraLocation(game, provider, subject)
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentAction()
                                .filter(a -> subject.id().equals(a.actingMinionId()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(ferry -> ferry.set(Attributes.LOCKED, true))));
    }

    /**
     * Returns {@code true} when {@code playerId} controls an unlocked, in-play {@code Zaire River
     * Ferry} ({@code 102203}) attached to a ready Lasombra targeted by {@code action} during
     * {@link ActionState#AS_THE_ACTION_IS_ANNOUNCED}. Intended to be invoked from
     * {@link ActionView#hasPlayableAnnouncementReaction(UUID)} so impulse passes to the defending
     * player after the acting player passes ({@code [LSJ 20081105]}, {@code [ANK 20190425]}).
     *
     * @param game     active game instance
     * @param action   ongoing action view
     * @param playerId candidate defending Methuselah UUID
     * @return {@code true} if {@code playerId} can activate {@code 102203:fail_action} right now
     */
    public static boolean hasPlayableZaireRiverFerryAnnouncement(Game game, ActionView action, UUID playerId) {
        if (game == null || action == null || playerId == null
                || !action.isDirected()
                || action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || game.view().currentGameAction().isPresent()
                || game.view().currentCombat().isPresent()) {
            return false;
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && CARD_ZAIRE_RIVER_FERRY.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .anyMatch(ferry -> ferry.attachedTo()
                        .filter(bearer -> playerId.equals(bearer.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isUsableUnlockedLasombraLocation(game, ferry, bearer)
                                && isDirectedAnnouncementAtBearer(action, bearer))
                        .isPresent());
    }

    private static boolean canUseSuperiorTinglestripeMode(
            Game game, CombatView combat, View striker, View source) {
        View weapon = resolveSourceCard(game, source).orElse(null);
        if (game == null || combat == null || striker == null || weapon == null) {
            return false;
        }
        if (!weapon.isInPlay() || weapon.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, weapon)
                || weapon.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                || !weapon.attachedToId().map(striker.id()::equals).orElse(false)) {
            return false;
        }
        if (!Attributes.EFFECT_LEVEL_SUPERIOR.equals(weapon.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
            return false;
        }
        if (combat.isWeaponForbidden(striker.id())
                || combat.isEquipmentLockedUntilNextRound(weapon)
                || combat.hasUsedWeaponThisRound(weapon.id())) {
            return false;
        }
        return combat.round() != 1
                || !Optional.of(weapon.id()).equals(combat.optionalId(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON));
    }

    private static List<String> eligibleElderVitaeDisciplines(View vampire) {
        if (vampire == null) {
            return List.of();
        }
        List<String> eligible = new ArrayList<>();
        for (String disc : SORTED_VAMPIRE_DISCIPLINES) {
            if (CardRequirements.effectiveDisciplineLevel(vampire, disc) != DisciplineLevel.SUPERIOR) {
                eligible.add(disc);
            }
        }
        return eligible;
    }

    private static String normalizeVampireDiscipline(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim();
        if ("Thaumaturgy".equalsIgnoreCase(trimmed)) {
            return Disciplines.BLOOD_SORCERY;
        }
        for (String disc : SORTED_VAMPIRE_DISCIPLINES) {
            if (disc.equalsIgnoreCase(trimmed)) {
                return disc;
            }
        }
        if (trimmed.length() == 3) {
            try {
                String resolved = DisciplineHelper.toDiscipline(trimmed);
                return Disciplines.VAMPIRE_DISCIPLINES.contains(resolved) ? resolved : null;
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        return null;
    }

    private static String normalizeZapathasuraDiscipline(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "ani", "animalism" -> Disciplines.ANIMALISM;
            case "obf", "obfuscate" -> Disciplines.OBFUSCATE;
            case "pre", "presence" -> Disciplines.PRESENCE;
            default -> null;
        };
    }

    private static AttributeEffect zapathasuraDisciplineEffect(String disciplineName, String code) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return disciplineName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null || host == null || !vampireOfClan(Clan.RAVNOS).test(host.game(), host)) {
                    return current;
                }
                String stored = provider.optionalString(Attributes.VIAL_ZAPATHASURA_DISCIPLINE).orElse("");
                if (!disciplineName.equalsIgnoreCase(stored) && !code.equalsIgnoreCase(stored)) {
                    return current;
                }
                return incrementDisciplineValue(current, "Vial of Zapathasura's Vitae");
            }
        };
    }

    private static Value<String> incrementDisciplineValue(Value<String> current, String sourceName) {
        DisciplineLevel level = DisciplineLevel.NONE;
        if (current != null && current.value() != null && !current.value().isBlank()) {
            try {
                level = DisciplineLevel.valueOf(current.value().trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                level = DisciplineLevel.NONE;
            }
        }
        DisciplineLevel next = level == DisciplineLevel.NONE ? DisciplineLevel.INFERIOR : DisciplineLevel.SUPERIOR;
        if (next == level && current != null) {
            return current;
        }
        return current != null
                ? current.alter(next.toString(), "+1 level from " + sourceName)
                : Value.of(next.toString(), "+1 level from " + sourceName);
    }

    private static Optional<CardView> resolveWeirdingStoneTopMaster(Game game, View stone) {
        if (game == null || stone == null) {
            return Optional.empty();
        }
        UUID peekedId = stone.optionalId(WEIRDING_STONE_PEEKED_MASTER).orElse(null);
        UUID activeId = game.view().activePlayerId();
        if (peekedId == null || activeId == null || !game.hasView(activeId)) {
            return Optional.empty();
        }
        PlayerView active = game.view().player(activeId);
        if (active.library().isEmpty()) {
            return Optional.empty();
        }
        CardView top = active.library().getFirst();
        if (!peekedId.equals(top.id())) {
            return Optional.empty();
        }
        boolean isMaster = top.optionalCard()
                .map(c -> LibraryCardSupport.hasCardType(c, MASTER_TYPE))
                .orElse(false);
        return isMaster ? Optional.of(top) : Optional.empty();
    }

    private static void clearWeirdingStonePeek(Game game, View stone) {
        stone.optionalId(WEIRDING_STONE_PEEKED_MASTER)
                .filter(game::hasView)
                .map(game::getView)
                .ifPresent(card -> card.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null));
        stone.set(WEIRDING_STONE_USED, (String) null);
        stone.set(WEIRDING_STONE_PEEKED_MASTER, (UUID) null);
    }

    private static void handleWoodenStakeDamageInflicted(
            Game game,
            CombatView combat,
            CombatEffectView eff,
            UUID victimId,
            int opposingStrikeDamage,
            boolean fromHand) {
        UUID bearerId = eff.subjectId().orElse(null);
        if (bearerId == null || victimId == null || opposingStrikeDamage <= 0 || fromHand
                || !victimId.equals(combat.opposingMinionId(bearerId))
                || !game.hasView(victimId)) {
            return;
        }
        View victim = game.getView(victimId);
        if (!isVampire().test(game, victim)) {
            return;
        }
        View weapon = resolveSourceCard(game, eff).orElse(null);
        if (weapon == null || !weapon.isInPlay() || weapon.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, weapon)) {
            return;
        }
        String expectedPass = combat.id() + ":" + combat.round() + ":" + combat.strikePass();
        if (!expectedPass.equals(weapon.optionalString(WOODEN_STAKE_STRUCK_PASS).orElse(null))) {
            return;
        }
        weapon.set(WOODEN_STAKE_STRUCK_PASS, (String) null);

        int previous = readWoodenStakeCombatDamage(weapon, combat.id(), victimId);
        int cumulative = previous + opposingStrikeDamage;
        weapon.set(WOODEN_STAKE_COMBAT_ID, combat.id());
        weapon.set(Attributes.WOODEN_STAKE_COMBAT_DAMAGE, victimId + ":" + cumulative);
        if (cumulative <= 1) {
            return;
        }
        // [LSJ 19980831] / [LSJ 20050114]: Mark NO_UNLOCK_IN_TORPOR before transfer so it still
        // applies even if the Stake burns upon transfer to a vampire that cannot have equipment.
        victim.set(Attributes.NO_UNLOCK_IN_TORPOR, 1);
        PendingRegionChange existing = combat.pendingRegionChange(victimId).orElse(null);
        if (existing == null || existing.targetRegion() != Region.ASH_HEAP) {
            combat.recordPendingRegionChange(
                    new PendingRegionChange(victimId, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        }
        clearWoodenStakeTracking(weapon);
        LibraryCardSupport.transferEquipmentOrRetainer(game, weapon, victim, true);
    }

    private static int readWoodenStakeCombatDamage(View weapon, UUID combatId, UUID targetId) {
        if (!Optional.of(combatId).equals(weapon.optionalId(WOODEN_STAKE_COMBAT_ID))) {
            return 0;
        }
        String encoded = weapon.optionalString(Attributes.WOODEN_STAKE_COMBAT_DAMAGE).orElse("");
        String prefix = targetId + ":";
        if (!encoded.startsWith(prefix)) {
            return 0;
        }
        try {
            return Integer.parseInt(encoded.substring(prefix.length()).trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static void clearWoodenStakeTracking(View weapon) {
        weapon.set(WOODEN_STAKE_STRUCK_PASS, (String) null);
        weapon.set(WOODEN_STAKE_COMBAT_ID, (UUID) null);
        weapon.set(Attributes.WOODEN_STAKE_COMBAT_DAMAGE, (String) null);
    }

    private static BiPredicate<Game, View> hasAttachedHaven() {
        return (game, minion) -> minion != null && minion.attachedViews().stream()
                .anyMatch(att -> att.isInPlay() && !att.isAnyContested()
                        && att.optionalCard().map(c -> c.hasSubtype(HAVEN_SUBTYPE)).orElse(false));
    }

    private static boolean isUsableUnlockedLasombraLocation(Game game, View provider, View subject) {
        return game != null
                && provider != null && provider.isInPlay() && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject != null && isReady().test(game, subject)
                && !subject.isAnyContested()
                && vampireOfClan(Clan.LASOMBRA).test(game, subject)
                && provider.attachedToId().map(subject.id()::equals).orElse(false);
    }

    private static boolean isDirectedAnnouncementAtBearer(ActionView action, View bearer) {
        if (action == null || bearer == null || !action.isDirected()
                || action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED) {
            return false;
        }
        return action.targetMinionId().map(bearer.id()::equals).orElse(false)
                || action.optionalId(Attributes.TARGET).map(bearer.id()::equals).orElse(false);
    }

    private static Optional<View> resolveSourceCard(Game game, View source) {
        if (game == null || source == null) {
            return Optional.empty();
        }
        if (source instanceof CombatEffectView ce) {
            return ce.sourceCardId().filter(game::hasView).map(game::getView);
        }
        return Optional.of(source);
    }
}
