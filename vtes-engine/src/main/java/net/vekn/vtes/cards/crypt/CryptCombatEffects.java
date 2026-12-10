package net.vekn.vtes.cards.crypt;

import java.util.Locale;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.DeclaredStrike;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Reusable combat {@link AttributeEffect} and {@link CombatModifier} factories attached directly to
 * crypt card definitions.
 */
final class CryptCombatEffects {

    @FunctionalInterface
    interface CombatStrengthCondition {
        boolean test(Game game, CombatView combat, View self, View opposing);
    }

    private CryptCombatEffects() {
    }

    static boolean isWerewolf(View minion) {
        if (minion == null) {
            return false;
        }
        String sub = minion.optionalString(Card.SUBTYPE)
                .or(() -> minion.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                .orElse("");
        if (sub != null && sub.toLowerCase(Locale.ROOT).contains("werewolf")) {
            return true;
        }
        String name = minion.optionalCard().map(Card::name).orElse("");
        return name != null && name.toLowerCase(Locale.ROOT).contains("werewolf");
    }

    static AttributeEffect combatStrengthDelta(int delta, String reason, CombatStrengthCondition condition) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (host == null || host.isContested()) {
                    return current;
                }
                Game game = host.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return current;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                View opp = (oppId != null && game.hasView(oppId)) ? game.getView(oppId) : null;
                if (!condition.test(game, combat, host, opp)) {
                    return current;
                }
                int cur = Integer.parseInt(current.value());
                return current.alter(String.valueOf(cur + delta), reason);
            }
        };
    }

    static AttributeEffect strengthVsClan(int delta, String cardName, String... clans) {
        String sign = delta > 0 ? "+" + delta : String.valueOf(delta);
        return combatStrengthDelta(delta, sign + " strength (" + cardName + ")",
                (game, combat, self, opp) -> opp != null && CardRequirements.hasAnyClan(clans).test(game, opp));
    }

    static AttributeEffect strengthVsCamarillaVampire(String cardName) {
        return combatStrengthDelta(1, "+1 strength vs Camarilla vampire (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && CardRequirements.hasSect(Sect.CAMARILLA).test(game, opp));
    }

    static AttributeEffect strengthVsAllyOrCamarillaVampire(String cardName) {
        return combatStrengthDelta(1, "+1 strength vs ally or Camarilla vampire (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && (CardRequirements.isAlly().test(game, opp)
                                || (CardRequirements.isVampire().test(game, opp)
                                        && CardRequirements.hasSect(Sect.CAMARILLA).test(game, opp))));
    }

    static AttributeEffect strengthVsYoungerVampire(String cardName) {
        return combatStrengthDelta(1, "+1 strength vs younger vampire (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && opp.integerValue(Attributes.CAPACITY, 0).value()
                                < self.integerValue(Attributes.CAPACITY, 0).value());
    }

    static AttributeEffect strengthVsAllyOrYoungerVampire(String cardName) {
        return combatStrengthDelta(1, "+1 strength vs ally or younger vampire (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && (CardRequirements.isAlly().test(game, opp)
                                || (CardRequirements.isVampire().test(game, opp)
                                        && opp.integerValue(Attributes.CAPACITY, 0).value()
                                                < self.integerValue(Attributes.CAPACITY, 0).value())));
    }

    static AttributeEffect strengthVsWerewolf(String cardName) {
        return combatStrengthDelta(1, "+1 strength vs werewolf (" + cardName + ")",
                (game, combat, self, opp) -> isWerewolf(opp));
    }

    static AttributeEffect strengthVsTitledVampire(String cardName) {
        return combatStrengthDelta(1, "+1 strength vs titled vampire (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && CardRequirements.isTitled().test(game, opp));
    }

    static AttributeEffect strengthVsRedList(String cardName) {
        return combatStrengthDelta(1, "+1 strength vs Red List minion (" + cardName + ")",
                (game, combat, self, opp) -> opp != null && CardRequirements.isRedList().test(game, opp));
    }

    static AttributeEffect strengthAfterRoundOne(String cardName) {
        return combatStrengthDelta(1, "+1 strength after round 1 (" + cardName + ")",
                (game, combat, self, opp) -> combat.round() > 1);
    }

    static AttributeEffect basilOlderOpponentStrengthAura() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null || host == null || provider.isContested() || host.isContested()
                        || provider.id().equals(host.id())) {
                    return current;
                }
                Game game = host.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())
                        || !provider.id().equals(combat.opposingMinionId(host.id()))) {
                    return current;
                }
                if (!CardRequirements.isVampire().test(game, host)
                        || host.integerValue(Attributes.CAPACITY, 0).value()
                                <= provider.integerValue(Attributes.CAPACITY, 0).value()) {
                    return current;
                }
                int cur = Integer.parseInt(current.value());
                return current.alter(String.valueOf(cur + 1), "+1 strength vs Basil");
            }
        };
    }

    // =========================================================================
    // CombatModifier Factories
    // =========================================================================

    static CombatModifier firstStrikeAlways() {
        return new CombatModifier() {
            @Override
            public boolean hasFirstStrike(Game game, CombatView combat, View source, View striker, View opposing) {
                return source.id().equals(striker.id());
            }
        };
    }

    static CombatModifier firstStrikeVsYoungerVampire() {
        return new CombatModifier() {
            @Override
            public boolean hasFirstStrike(Game game, CombatView combat, View source, View striker, View opposing) {
                return source.id().equals(striker.id())
                        && CardRequirements.isVampire().test(game, opposing)
                        && opposing.integerValue(Attributes.CAPACITY, 0).value()
                                < striker.integerValue(Attributes.CAPACITY, 0).value();
            }
        };
    }

    static CombatModifier firstStrikeVsWerewolf() {
        return new CombatModifier() {
            @Override
            public boolean hasFirstStrike(Game game, CombatView combat, View source, View striker, View opposing) {
                return source.id().equals(striker.id()) && isWerewolf(opposing);
            }
        };
    }

    static CombatModifier meleeWeaponDamageBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id())
                        && weapon.weaponType() == WeaponDefinition.WeaponType.MELEE
                        ? delta
                        : 0;
            }
        };
    }

    static CombatModifier meleeWeaponUndodgeable() {
        return new CombatModifier() {
            @Override
            public boolean isWeaponStrikeUndodgeable(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id())
                        && weapon.weaponType() == WeaponDefinition.WeaponType.MELEE;
            }
        };
    }

    static CombatModifier rangedStrikeDamageBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id())
                        && weapon.strike().allowedRanges().contains(CombatRange.LONG)
                        ? delta
                        : 0;
            }

            @Override
            public int effectStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
                return source.id().equals(striker.id())
                        && strikeDef.allowedRanges().contains(CombatRange.LONG)
                        ? delta
                        : 0;
            }
        };
    }

    static CombatModifier rangedStrikeStealBloodBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int stealBloodStrikeBonus(
                    Game game, View source, View striker, View strikeSource, String strikeId) {
                if (!source.id().equals(striker.id())) {
                    return 0;
                }
                Card card = resolveStrikeCard(game, strikeSource, strikeId);
                boolean ranged = card != null && card.gameActions(game)
                        .anyMatch(d -> d.combatEffectDefinition()
                                .flatMap(CombatEffectDefinition::strikeDefinition)
                                .map(sd -> sd.allowedRanges().contains(CombatRange.LONG))
                                .orElse(false));
                return ranged ? delta : 0;
            }
        };
    }

    static CombatModifier longRangeRangedWeaponDamageBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id())
                        && combat != null
                        && combat.range() == CombatRange.LONG
                        && weapon.weaponType() == WeaponDefinition.WeaponType.RANGED
                        ? delta
                        : 0;
            }
        };
    }

    static CombatModifier longRangeStrikeDamageDelta(int delta) {
        return new CombatModifier() {
            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id())
                        && combat != null
                        && combat.range() == CombatRange.LONG
                        ? delta
                        : 0;
            }

            @Override
            public int effectStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
                return source.id().equals(striker.id())
                        && combat != null
                        && combat.range() == CombatRange.LONG
                        ? delta
                        : 0;
            }
        };
    }

    static CombatModifier damageVsNonMortalAlly(int delta) {
        return new CombatModifier() {
            @Override
            public int handStrikeDamageDelta(Game game, CombatView combat, View source, View striker) {
                return source.id().equals(striker.id()) && isOpposingNonMortalAlly(game, combat, striker.id())
                        ? delta
                        : 0;
            }

            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id()) && isOpposingNonMortalAlly(game, combat, striker.id())
                        ? delta
                        : 0;
            }

            @Override
            public int effectStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
                return source.id().equals(striker.id()) && isOpposingNonMortalAlly(game, combat, striker.id())
                        ? delta
                        : 0;
            }
        };
    }

    static CombatModifier bloodSorceryStrikeDamageBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int effectStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
                return source.id().equals(striker.id())
                        && isBloodSorceryStrike(game, combat, striker, strikeDef)
                        ? delta
                        : 0;
            }
        };
    }

    static CombatModifier bloodSorceryStealBloodBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int stealBloodStrikeBonus(
                    Game game, View source, View striker, View strikeSource, String strikeId) {
                if (!source.id().equals(striker.id())) {
                    return 0;
                }
                Card card = resolveStrikeCard(game, strikeSource, strikeId);
                return card != null && card.get(Disciplines.BLOOD_SORCERY) != null
                        && !card.get(Disciplines.BLOOD_SORCERY).isBlank()
                        ? delta
                        : 0;
            }
        };
    }

    static CombatModifier aggravatedHandVsClans(String... clans) {
        return new CombatModifier() {
            @Override
            public boolean isHandStrikeAggravated(Game game, CombatView combat, View source, View striker) {
                if (!source.id().equals(striker.id())) {
                    return false;
                }
                UUID oppId = combat.opposingMinionId(striker.id());
                if (oppId == null || !game.hasView(oppId)) {
                    return false;
                }
                return CardRequirements.hasAnyClan(clans).test(game, game.getView(oppId));
            }
        };
    }

    static CombatModifier oncePerCombatTreatAggravatedAsNormal(int amount) {
        return new CombatModifier() {
            @Override
            public int aggravatedConvertedToNormal(
                    Game game, CombatView combat, View source, View target, int remainingAgg) {
                if (!source.id().equals(target.id())
                        || combat.optionalBoolean(Attributes.MERRILL_AGG_TREATED_NORMAL, false)) {
                    return 0;
                }
                combat.set(Attributes.MERRILL_AGG_TREATED_NORMAL, true);
                return Math.min(amount, remainingAgg);
            }
        };
    }

    static CombatModifier immuneToAllyAndRetainerDamage() {
        return new CombatModifier() {
            @Override
            public boolean isImmuneToDamage(
                    Game game, CombatView combat, View source, DamagePacket packet, View target) {
                if (!source.id().equals(target.id())) {
                    return false;
                }
                UUID dmgSrcId = packet.sourceEntityId();
                return dmgSrcId != null && game.hasView(dmgSrcId)
                        && isAllyOrRetainer(game, game.getView(dmgSrcId));
            }

            @Override
            public boolean isImmuneToSourceDamage(Game game, View source, View target, View damageSource) {
                return source.id().equals(target.id()) && isAllyOrRetainer(game, damageSource);
            }
        };
    }

    static CombatModifier immuneToWeaponDamage() {
        return new CombatModifier() {
            @Override
            public boolean isImmuneToDamage(
                    Game game, CombatView combat, View source, DamagePacket packet, View target) {
                if (!source.id().equals(target.id())) {
                    return false;
                }
                UUID dmgSrcId = packet.sourceEntityId();
                if (dmgSrcId != null && game.hasView(dmgSrcId)
                        && game.getView(dmgSrcId).optionalCard()
                                .map(c -> c.weaponDefinition().isPresent()).orElse(false)) {
                    return true;
                }
                if (combat != null && packet.sourceKind() == DamageSourceKind.MINION) {
                    UUID oppId = combat.opposingMinionId(target.id());
                    return oppId != null && combat.declaredStrike(oppId)
                            .map(s -> s.kind() == StrikeKind.WEAPON_STRIKE || s.weaponCardId() != null)
                            .orElse(false);
                }
                return false;
            }

            @Override
            public boolean isImmuneToSourceDamage(Game game, View source, View target, View damageSource) {
                return source.id().equals(target.id())
                        && damageSource.optionalCard().map(c -> c.weaponDefinition().isPresent()).orElse(false);
            }
        };
    }

    static CombatModifier mergedImmuneToDemonDamage() {
        return new CombatModifier() {
            @Override
            public boolean isImmuneToDamage(
                    Game game, CombatView combat, View source, DamagePacket packet, View target) {
                if (!source.id().equals(target.id())
                        || !target.optionalBoolean(Attributes.MERGED, false)) {
                    return false;
                }
                UUID dmgSrcId = packet.sourceEntityId();
                if (dmgSrcId == null || !game.hasView(dmgSrcId)) {
                    return false;
                }
                return game.getView(dmgSrcId).optionalCard().map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    if (sub != null && sub.toLowerCase(Locale.ROOT).contains("demon")) {
                        return true;
                    }
                    String name = c.name();
                    return name != null && name.toLowerCase(Locale.ROOT).contains("demon");
                }).orElse(false);
            }
        };
    }

    static CombatModifier werewolfDamageAggravated() {
        return new CombatModifier() {
            @Override
            public boolean shouldUpgradeDamageToAggravated(
                    Game game, CombatView combat, View source, DamagePacket packet, View target) {
                if (!source.id().equals(target.id())) {
                    return false;
                }
                UUID dmgSrcId = packet.sourceEntityId();
                return dmgSrcId != null && game.hasView(dmgSrcId) && isWerewolf(game.getView(dmgSrcId));
            }
        };
    }

    static CombatModifier suppressOpposingRetainersInCombat() {
        return new CombatModifier() {
            @Override
            public boolean suppressesPermanent(Game game, View source, View permanent) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    return false;
                }
                Card card = permanent.optionalCard().orElse(null);
                if (card == null || !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                    return false;
                }
                UUID hostId = permanent.optionalId(Attributes.ATTACHED_TO).orElse(null);
                if (hostId == null) {
                    return false;
                }
                return game.view().currentCombat()
                        .filter(c -> c.isCombatant(hostId))
                        .map(c -> source.id().equals(c.opposingMinionId(hostId)))
                        .orElse(false);
            }
        };
    }

    static CombatModifier suppressAnimalRetainersWhileActingOrInCombat() {
        return new CombatModifier() {
            @Override
            public boolean suppressesPermanent(Game game, View source, View permanent) {
                Card card = permanent.optionalCard().orElse(null);
                if (card == null || !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                    return false;
                }
                String sub = card.get(Card.SUBTYPE);
                if (sub == null || !sub.toLowerCase(Locale.ROOT).contains("animal")) {
                    return false;
                }
                boolean acting = game.view().currentAction()
                        .flatMap(ActionView::actingMinion)
                        .filter(a -> source.id().equals(a.id()))
                        .isPresent();
                if (acting) {
                    return true;
                }
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && game.view().currentCombat()
                                .map(c -> c.isCombatant(source.id()))
                                .orElse(false);
            }
        };
    }

    private static boolean isOpposingNonMortalAlly(Game game, CombatView combat, UUID strikerId) {
        if (combat == null) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(strikerId);
        if (oppId == null || !game.hasView(oppId)) {
            return false;
        }
        View opp = game.getView(oppId);
        if (!CardRequirements.isAlly().test(game, opp)) {
            return false;
        }
        String subtype = opp.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse("");
        return subtype == null || !subtype.toLowerCase(Locale.ROOT).contains("mortal");
    }

    private static boolean isBloodSorceryStrike(
            Game game, CombatView combat, View striker, StrikeDefinition strikeDef) {
        if (combat != null) {
            Card src = combat.declaredStrike(striker.id())
                    .flatMap(DeclaredStrike::optionalSourceCardId)
                    .filter(game::hasView)
                    .map(game::getView)
                    .flatMap(View::optionalCard)
                    .orElse(null);
            if (src != null && src.get(Disciplines.BLOOD_SORCERY) != null
                    && !src.get(Disciplines.BLOOD_SORCERY).isBlank()) {
                return true;
            }
        }
        String defId = strikeDef.id();
        int colon = defId != null ? defId.indexOf(':') : -1;
        if (colon > 0) {
            Card card = safeCardById(game, defId.substring(0, colon));
            return card != null && card.get(Disciplines.BLOOD_SORCERY) != null
                    && !card.get(Disciplines.BLOOD_SORCERY).isBlank();
        }
        return false;
    }

    static CombatModifier forbidOpposingCombatantDisciplines(String... disciplines) {
        java.util.Set<String> banned = java.util.Set.of(disciplines);
        return new CombatModifier() {
            @Override
            public boolean isDisciplineUsageForbidden(
                    Game game, CombatView combat, View source, View subject, String disciplineKey) {
                if (!banned.contains(disciplineKey) || !combat.isCombatant(subject.id())) {
                    return false;
                }
                UUID oppId = combat.opposingMinionId(subject.id());
                return source.id().equals(oppId);
            }
        };
    }

    static CombatModifier kevinJacksonVsBrujahStrength() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                if (opponent == null) {
                    return 0;
                }
                if (source.id().equals(minion.id())
                        && CardRequirements.isVampire().test(game, opponent)
                        && CardRequirements.hasClan("Brujah").test(game, opponent)) {
                    return 1;
                }
                if (source.id().equals(opponent.id())
                        && CardRequirements.isVampire().test(game, minion)
                        && CardRequirements.hasClan("Brujah").test(game, minion)) {
                    return 1;
                }
                return 0;
            }
        };
    }

    static CombatModifier ragnarStrengthVsAllyOrYounger() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                if (!source.id().equals(minion.id()) || opponent == null) {
                    return 0;
                }
                boolean oppAlly = CardRequirements.isAlly().test(game, opponent);
                boolean oppYounger = CardRequirements.isVampire().test(game, opponent)
                        && opponent.integerValue(Attributes.CAPACITY, 0).value()
                                < minion.integerValue(Attributes.CAPACITY, 0).value();
                return oppAlly || oppYounger ? 1 : 0;
            }
        };
    }

    static CombatModifier royStrengthVsTitled() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                if (!source.id().equals(minion.id()) || opponent == null) {
                    return 0;
                }
                return CardRequirements.isVampire().test(game, opponent)
                        && CardRequirements.isTitled().test(game, opponent)
                        ? 1
                        : 0;
            }
        };
    }

    static net.vekn.vtes.triggers.TriggerDefinitionBuilder caiqueCombatStartDiscardTrigger() {
        return net.vekn.vtes.triggers.TriggerDefinitionBuilder.create("201792:combat_start_discard")
                .name("Caique: Controller Discards 1 Random Card on Entering Combat")
                .onCombatStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(caique -> {
                            boolean inCombat = context.actingMinionId().map(caique.id()::equals).orElse(false)
                                    || context.defendingMinionId().map(caique.id()::equals).orElse(false);
                            if (!inCombat) {
                                return;
                            }
                            java.util.List<net.vekn.vtes.views.CardView> hand = game.view()
                                    .player(caique.controllerId()).hand();
                            if (!hand.isEmpty()) {
                                hand.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(hand.size()))
                                        .moveTo(net.vekn.vtes.enums.Region.ASH_HEAP);
                            }
                        }));
    }

    static net.vekn.vtes.triggers.TriggerDefinitionBuilder padraicBlockOlderCombatStartDiscardTrigger() {
        return net.vekn.vtes.triggers.TriggerDefinitionBuilder.create("201812:block_older_discard")
                .name("Padraic Conroy: Controller Discards 1 Random Card When Blocking Older Vampire")
                .onCombatStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(padraic -> {
                            if (!context.combatFromBlock()
                                    || !context.defendingMinionId().map(padraic.id()::equals).orElse(false)) {
                                return;
                            }
                            View acting = context.actingMinionId().filter(game::hasView)
                                    .map(game::getView).orElse(null);
                            if (acting == null
                                    || !CardRequirements.isVampire().test(game, acting)
                                    || acting.integerValue(Attributes.CAPACITY, 0).value()
                                            <= padraic.integerValue(Attributes.CAPACITY, 0).value()) {
                                return;
                            }
                            java.util.List<net.vekn.vtes.views.CardView> hand = game.view()
                                    .player(padraic.controllerId()).hand();
                            if (!hand.isEmpty()) {
                                hand.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(hand.size()))
                                        .moveTo(net.vekn.vtes.enums.Region.ASH_HEAP);
                            }
                        }));
    }

    private static Card resolveStrikeCard(Game game, View source, String strikeId) {
        Card card = null;
        if (source != null) {
            card = source.optionalCard()
                    .or(() -> source.optionalString(Attributes.CARD_ID).map(id -> safeCardById(game, id)))
                    .or(() -> source.optionalId(Attributes.SOURCE_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .flatMap(View::optionalCard))
                    .orElse(null);
        }
        if (card == null && strikeId != null && !strikeId.isBlank()) {
            int colon = strikeId.indexOf(':');
            String prefix = colon > 0 ? strikeId.substring(0, colon) : strikeId;
            card = safeCardById(game, prefix);
        }
        return card;
    }

    private static Card safeCardById(Game game, String id) {
        if (game == null || id == null || id.isBlank()) {
            return null;
        }
        try {
            return game.cards().byId(id);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static boolean isAllyOrRetainer(Game game, View source) {
        if (CardRequirements.isAlly().test(game, source)) {
            return true;
        }
        return source.optionalCard()
                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }
}
