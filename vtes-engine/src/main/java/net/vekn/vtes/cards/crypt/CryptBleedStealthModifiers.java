package net.vekn.vtes.cards.crypt;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireWave10CFactories;
import net.vekn.vtes.effects.VampireWave10GFactories;
import net.vekn.vtes.effects.VampireWave11EFactories;
import net.vekn.vtes.effects.VampireWave13AFactories;
import net.vekn.vtes.effects.VampireWave13BFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Reusable {@link ActionModifier} factories for passive bleed deltas and passive stealth deltas
 * attached directly to crypt card definitions.
 */
final class CryptBleedStealthModifiers {

    private CryptBleedStealthModifiers() {
    }

    // =========================================================================
    // Bleed Modifiers
    // =========================================================================

    static ActionModifier bleedVsTargetWithReadyClan(String clan, int delta) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.id().equals(actingMinion.id())
                        && ActionModifier.controlsReadyClanVampire(game, targetPlayer.id(), clan)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier bleedVsTargetWithReadySect(Sect sect, int delta) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasSect = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasSect(sect).test(game, v));
                return hasSect ? delta : 0;
            }
        };
    }

    static ActionModifier bleedVsTargetWithInPlayClans(int delta, String... clans) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasClan = game.views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && targetPid.equals(v.controllerId())
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasAnyClan(clans).test(game, v));
                return hasClan ? delta : 0;
            }
        };
    }

    static ActionModifier mergedFlatBleed(int delta) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.id().equals(actingMinion.id())
                        && actingMinion.optionalBoolean(Attributes.MERGED, false)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier defensiveClanBleedAura(int delta, String... attackerClans) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && targetPlayer.id().equals(source.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.hasAnyClan(attackerClans).test(game, actingMinion)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier defensiveTitledBleedAura(int delta) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && targetPlayer.id().equals(source.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, actingMinion)
                        && CardRequirements.isTitled().test(game, actingMinion)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier stravinskyBleedVsYoungerTzimisce() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                int stravCap = actingMinion.integerValue(Attributes.CAPACITY, 0).value();
                UUID targetPid = targetPlayer.id();
                boolean hasYounger = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasClan("Tzimisce").test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() < stravCap);
                return hasYounger ? 1 : 0;
            }
        };
    }

    static ActionModifier vasilisGiovanniBleedAura() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && CardRequirements.hasClan("Giovanni").test(game, actingMinion)
                        && ActionModifier.controlsReadyClanVampire(game, targetPlayer.id(), "Brujah")
                        ? 1
                        : 0;
            }
        };
    }

    static ActionModifier yongSunAdvAshHeapVampiresBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                return (int) targetPlayer.ashHeap().stream()
                        .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                        .count();
            }
        };
    }

    static ActionModifier bleedVsEdgeHolder(int delta) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.id().equals(actingMinion.id())
                        && game.view().optionalId(Attributes.EDGE_HOLDER)
                                .map(targetPlayer.id()::equals)
                                .orElse(false)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier arrietteNoOrunPenalty() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                boolean hasOrun = actingMinion.attachedViews().stream()
                        .anyMatch(att -> att.isInPlay()
                                && VampireWave13AFactories.CARD_ORUN.equals(
                                        att.optionalString(Attributes.CARD_ID).orElse(null)));
                return hasOrun ? 0 : -1;
            }
        };
    }

    static ActionModifier fairuzaTargetHasReadyMinionPenalty() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasReadyMinion = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isMinion().test(game, v));
                return hasReadyMinion ? -1 : 0;
            }
        };
    }

    static ActionModifier zubeidaNoBigVampireBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasBig = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() > 6);
                return hasBig ? 0 : 1;
            }
        };
    }

    static ActionModifier maryAnneInnerCircleBleedAura() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && CardRequirements.isVampire().test(game, actingMinion)
                        && !actingMinion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && actingMinion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.INNER_CIRCLE
                        ? -2
                        : 0;
            }
        };
    }

    static ActionModifier ozzyDieRollModifier() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                int roll = actingMinion.optionalInteger(VampireWave10CFactories.OZZY_DIE_RESULT, 0);
                return (roll == 5 || roll == 6) ? -1 : 0;
            }

            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                int roll = actingMinion.optionalInteger(VampireWave10CFactories.OZZY_DIE_RESULT, 0);
                return (roll == 1 || roll == 2) ? 1 : 0;
            }
        };
    }

    static ActionModifier maldavisTargetPrimogenPenalty() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasPrimogen = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN);
                return hasPrimogen ? -1 : 0;
            }
        };
    }

    static ActionModifier marcusVitelSabbatBleedAura(boolean advancedMerged) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    return 0;
                }
                if (advancedMerged) {
                    if (!source.optionalBoolean(Attributes.MERGED, false)
                            || !CardRequirements.hasSect(Sect.SABBAT).test(game, source)) {
                        return 0;
                    }
                } else {
                    if (source.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                            || source.enumValue(Attributes.TITLE, Title.class, null).value() != Title.PRINCE) {
                        return 0;
                    }
                }
                UUID actorCtrl = actingMinion.controllerId();
                if (actorCtrl == null || !actorCtrl.equals(source.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return 0;
                }
                if (!CardRequirements.isVampire().test(game, actingMinion)
                        || !CardRequirements.hasSect(Sect.SABBAT).test(game, actingMinion)) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean targetHasCamarilla = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, v));
                return targetHasCamarilla ? 1 : 0;
            }
        };
    }

    static ActionModifier martinFranckelNoTremerePenalty() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasTremere = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasAnyClan("Tremere", "Tremere antitribu").test(game, v));
                return hasTremere ? 0 : -1;
            }
        };
    }

    static ActionModifier actionDefBleedBonus(String actionDefId, int delta, boolean requireSelf) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (requireSelf && !source.id().equals(actingMinion.id())) {
                    return 0;
                }
                return actionDefId.equals(action.actionDefinitionId()) ? delta : 0;
            }
        };
    }

    static ActionModifier virstaniaGargoyleBleedBonus() {
        return actionDefBleedBonus(VampireWave10GFactories.VIRSTANIA_GARGOYLE_BLEED, 1, false);
    }

    static ActionModifier kalindaBleedBonus() {
        return actionDefBleedBonus(VampireWave11EFactories.KALINDA_BLEED_ACTION, 1, true);
    }

    static ActionModifier cybeleBleedBonus() {
        return actionDefBleedBonus(VampireWave13BFactories.CYBELE_BLEED_ACTION, 2, true);
    }

    static ActionModifier corneliusNonCamarillaBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasNonCam = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && v.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA);
                return hasNonCam ? 1 : 0;
            }
        };
    }

    static ActionModifier mollyPreyNonCamarillaBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id()) || actingMinion.controllerId() == null) {
                    return 0;
                }
                PlayerView ctrl = game.view().player(actingMinion.controllerId());
                UUID preyId = ctrl != null ? ctrl.preyId() : null;
                if (preyId == null) {
                    return 0;
                }
                boolean preyHasNonCam = game.views().anyMatch(v ->
                        (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                && !v.isContested()
                                && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && v.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA);
                return preyHasNonCam ? 1 : 0;
            }
        };
    }

    static ActionModifier countGermaineAdvBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean matches = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.isTitled().test(game, v)
                                && !CardRequirements.hasSect(Sect.INDEPENDENT).test(game, v)
                                && !CardRequirements.hasSect(Sect.ANARCH).test(game, v));
                return matches ? 2 : 0;
            }
        };
    }

    static ActionModifier kemintiriBleedAndStealthVsVentrue() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.id().equals(actingMinion.id())
                        && ActionModifier.controlsInPlayVentrue(game, targetPlayer.id())
                        ? 1
                        : 0;
            }

            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || action.actionKind() != ActionKind.BLEED) {
                    return 0;
                }
                UUID targetPid = action.effectiveTargetPlayerId()
                        .or(() -> Optional.ofNullable(actingMinion.controllerId())
                                .map(game.view()::player)
                                .map(PlayerView::prey)
                                .map(PlayerView::id))
                        .orElse(null);
                return targetPid != null && ActionModifier.controlsInPlayVentrue(game, targetPid) ? 1 : 0;
            }
        };
    }

    // =========================================================================
    // Stealth Modifiers
    // =========================================================================

    static ActionModifier flatStealth(int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) ? delta : 0;
            }
        };
    }

    static ActionModifier mergedFlatStealth(int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && actingMinion.optionalBoolean(Attributes.MERGED, false)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier stealthOnActionKind(ActionKind kind, int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) && action.actionKind() == kind ? delta : 0;
            }
        };
    }

    static ActionModifier stealthOnNonActionKind(ActionKind excludedKind, int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) && action.actionKind() != excludedKind ? delta : 0;
            }
        };
    }

    static ActionModifier stealthOnActionDefinition(String actionDefId, int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) && actionDefId.equals(action.actionDefinitionId())
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier stealthOnUndirected(int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) && !action.isDirected() ? delta : 0;
            }
        };
    }

    static ActionModifier stealthOnDirected(int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) && action.isDirected() ? delta : 0;
            }
        };
    }

    static ActionModifier stealthOnDiscipline(String disciplineKey, int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && ActionModifier.actionRequiresDiscipline(game, action, disciplineKey)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier stealthOnRecruitOrEmploy(int delta, boolean strictActionKind) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                boolean match = strictActionKind
                        ? (action.actionKind() == ActionKind.EMPLOY || action.actionKind() == ActionKind.RECRUIT)
                        : ActionModifier.isRecruitOrEmployAction(game, action);
                return match ? delta : 0;
            }
        };
    }

    static ActionModifier annabelleG6LockedToreadorStealthAura() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return !source.id().equals(actingMinion.id())
                        && source.optionalBoolean(Attributes.LOCKED, false)
                        && Objects.equals(actingMinion.controllerId(), source.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.hasClan("Toreador").test(game, actingMinion)
                        ? 1
                        : 0;
            }
        };
    }

    static ActionModifier carmenNonCamarillaEquipStealthAura() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && action.actionKind() == ActionKind.EQUIP
                        && Objects.equals(actingMinion.controllerId(), source.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, actingMinion)
                        && !CardRequirements.hasSect(Sect.CAMARILLA).test(game, actingMinion)
                        ? 1
                        : 0;
            }
        };
    }

    static ActionModifier ondineBleedWithEdgeStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && action.actionKind() == ActionKind.BLEED
                        && actingMinion.controllerId() != null
                        && actingMinion.controllerId().equals(game.view().edgeHolderId().orElse(null))
                        ? 1
                        : 0;
            }
        };
    }

    static ActionModifier phaedymeBleedCamarillaStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || action.actionKind() != ActionKind.BLEED) {
                    return 0;
                }
                UUID bleedTargetId = action.effectiveTargetPlayerId().orElse(null);
                if (bleedTargetId == null) {
                    return 0;
                }
                boolean hasCam = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && bleedTargetId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, v));
                return hasCam ? 1 : 0;
            }
        };
    }

    static ActionModifier kalilaLocationDirectedStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && action.isDirected()
                        && action.targetCard().flatMap(View::optionalCard).map(Card::isLocation).orElse(false)
                        ? 1
                        : 0;
            }
        };
    }

    static ActionModifier antonioWeaponEquipStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && action.actionKind() == ActionKind.EQUIP
                        && action.sourceCard().flatMap(View::optionalCard)
                                .or(() -> action.optionalCardId().map(game.cards()::byId))
                                .flatMap(Card::weaponDefinition)
                                .isPresent()
                        ? 1
                        : 0;
            }
        };
    }

    static ActionModifier barthNeighborSmallVampireStealthPenalty() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.optionalBoolean(Attributes.LOCKED, false)) {
                    return 0;
                }
                if (!CardRequirements.isVampire().test(game, actingMinion)
                        || actingMinion.integerValue(Attributes.CAPACITY, 0).value() > 3) {
                    return 0;
                }
                UUID actorCtrl = actingMinion.optionalId(Attributes.CONTROLLER).orElse(null);
                UUID barthCtrl = source.optionalId(Attributes.CONTROLLER).orElse(null);
                if (actorCtrl == null || barthCtrl == null || barthCtrl.equals(actorCtrl)) {
                    return 0;
                }
                PlayerView bp = game.view().player(barthCtrl);
                if (bp == null || bp.isOusted()) {
                    return 0;
                }
                boolean isPrey = bp.prey() != null && actorCtrl.equals(bp.prey().id());
                boolean isPred = bp.predator() != null && actorCtrl.equals(bp.predator().id());
                return (isPrey || isPred) ? -1 : 0;
            }
        };
    }

    static ActionModifier kestrelleNoSabbatDirectedStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || !action.isDirected()) {
                    return 0;
                }
                UUID targetPid = ActionModifier.resolveDirectedTargetPlayerId(action);
                return targetPid != null && !ActionModifier.controlsReadySabbatVampire(game, targetPid) ? 1 : 0;
            }
        };
    }

    static ActionModifier directedTargetTitleStealth(int delta, Title... titles) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || !action.isDirected()) {
                    return 0;
                }
                UUID targetPid = ActionModifier.resolveDirectedTargetPlayerId(action);
                if (targetPid == null) {
                    return 0;
                }
                boolean hasTitle = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasAnyTitle(titles).test(game, v));
                return hasTitle ? delta : 0;
            }
        };
    }

    static ActionModifier adhiamboWeaponOrEnterCombatStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                boolean isWeaponEquip = action.sourceCard()
                        .flatMap(View::optionalCard)
                        .flatMap(Card::weaponDefinition)
                        .isPresent();
                boolean isEnterCombat = action.actionKind() == ActionKind.ENTER_COMBAT
                        || (action.actionDefinitionId() != null
                                && action.actionDefinitionId().endsWith(":enter_combat"));
                return (isWeaponEquip || isEnterCombat) ? 1 : 0;
            }
        };
    }

    static ActionModifier suhailahPreyPrinceOrJusticarStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                PlayerView ctrl = actingMinion.optionalId(Attributes.CONTROLLER)
                        .map(game.view()::player)
                        .orElse(null);
                PlayerView prey = ctrl != null ? ctrl.prey() : null;
                if (prey == null || prey.isOusted()) {
                    return 0;
                }
                boolean preyHasHighTitle = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(game, v));
                return preyHasHighTitle ? 1 : 0;
            }
        };
    }

    static ActionModifier vasantasenaBleedNoTitledStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || action.actionKind() != ActionKind.BLEED) {
                    return 0;
                }
                UUID targetPid = ActionModifier.resolveDirectedTargetPlayerId(action);
                if (targetPid == null) {
                    return 0;
                }
                boolean hasTitled = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.isTitled().test(game, v));
                return hasTitled ? 0 : 1;
            }
        };
    }

    static ActionModifier katarinaOtherReadyPrinceStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID ctrlId = actingMinion.controllerId();
                boolean hasOtherPrince = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.id().equals(actingMinion.id())
                                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE);
                return hasOtherPrince ? 1 : 0;
            }
        };
    }

    static ActionModifier weirichControlledPrimogenStealthAura() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && Objects.equals(actingMinion.controllerId(), source.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, actingMinion)
                        && !actingMinion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && actingMinion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN
                        ? 1
                        : 0;
            }
        };
    }

    static ActionModifier geninaDiablerieOrUndirectedStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && (action.actionKind() == ActionKind.DIABLERIE || !action.isDirected())
                        ? 1
                        : 0;
            }
        };
    }

    static ActionModifier joaquinaEquipStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && (action.actionKind() == ActionKind.EQUIP
                                || action.sourceCard().flatMap(View::optionalCard)
                                        .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false))
                        ? 1
                        : 0;
            }
        };
    }

    static ActionModifier eurayleUnlockOwnMinionStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && VampireWave13BFactories.EURAYLE_UNLOCK_ACTION.equals(action.actionDefinitionId())
                        && action.targetMinion()
                                .map(t -> Objects.equals(actingMinion.controllerId(), t.controllerId()))
                                .orElse(false)
                        ? 2
                        : 0;
            }
        };
    }

    static ActionModifier standardHuntStealth(int delta) {
        return stealthOnActionDefinition(StandardGameActions.HUNT, delta);
    }
}
