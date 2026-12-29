package net.vekn.vtes.cards;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests verifying VTES stealth and intercept play-legality rules:
 * <ul>
 *     <li>Built-in / passive stealth and intercept on minions and permanents are always counted.</li>
 *     <li>Game actions granting stealth are only usable during {@link ActionState#BLOCK_ATTEMPT}
 *         when {@code intercept >= stealth}, unless the card explicitly states stealth can be
 *         gained even if not needed.</li>
 *     <li>Game actions granting intercept are only usable during {@link ActionState#BLOCK_ATTEMPT}
 *         when {@code stealth > intercept}, unless the card explicitly states intercept can be
 *         gained even if not needed.</li>
 *     <li>Multi-mode cards (Bonding, Confusion, Fata Morgana) allow their bleed-only mode anytime
 *         during a bleed while gating their stealth-granting mode to when stealth is needed.</li>
 *     <li>Forced March inferior is only usable in {@link ActionState#POST_ACTION}, while superior
 *         is only usable when stealth is needed.</li>
 * </ul>
 */
class StealthInterceptGatingTest {

    private static final String VAMPIRE = "200105"; // Anson

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void stealthModifiersRequireBlockAttemptAndInterceptAtLeastStealth() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE, 8);
        actor.set(Disciplines.OBLIVION, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.CELERITY, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR);
        CardView blocker = t.spawnVampire(t.bob(), VAMPIRE, 8);

        CardView veil = t.spawnHandCard(t.alice(), "102285"); // Where the Veil Thins
        CardView faceless = t.spawnHandCard(t.alice(), "100687"); // Faceless Night
        CardView forcedMarch = t.spawnHandCard(t.alice(), "100761"); // Forced March

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);

        // Before any block attempt: none of the stealth-granting modes (or post-action Forced March) are usable
        assertThat(isUsable(t, "102285", actor, veil)).isFalse();
        assertThat(isUsable(t, "102285_2", actor, veil)).isFalse();
        assertThat(isUsable(t, "100687", actor, faceless)).isFalse();
        assertThat(isUsable(t, "100687_2", actor, faceless)).isFalse();
        assertThat(isUsable(t, "100761", actor, forcedMarch)).isFalse();
        assertThat(isUsable(t, "100761_2", actor, forcedMarch)).isFalse();

        // Bob declares block (stealth 0 vs intercept 0 -> stealth IS needed)
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());

        assertThat(bleed.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(isUsable(t, "102285", actor, veil)).isTrue();
        assertThat(isUsable(t, "102285_2", actor, veil)).isTrue();
        assertThat(isUsable(t, "100687", actor, faceless)).isTrue();
        assertThat(isUsable(t, "100687_2", actor, faceless)).isTrue();
        assertThat(isUsable(t, "100761_2", actor, forcedMarch)).isTrue();
        // Forced March [cel][for] is still NOT usable during BLOCK_ATTEMPT (only POST_ACTION)
        assertThat(isUsable(t, "100761", actor, forcedMarch)).isFalse();

        // Play Where the Veil Thins -> stealth 1 > intercept 0 -> stealth no longer needed
        t.playAction(t.alice(), "102285", actor, veil);
        assertThat(bleed.stealth()).isEqualTo(1);
        assertThat(isUsable(t, "100687", actor, faceless)).isFalse();
        assertThat(isUsable(t, "100687_2", actor, faceless)).isFalse();
        assertThat(isUsable(t, "100761_2", actor, forcedMarch)).isFalse();

        // Advance impulse until POST_ACTION where Forced March [cel][for] becomes usable
        int guard = 0;
        while (t.game().view().currentAction().isPresent()
                && t.currentAction().state() != ActionState.POST_ACTION
                && guard++ < 20) {
            ActionView cur = t.currentAction();
            var imp = cur.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            if (cur.state() == ActionState.SELECT_BLOCKERS && cur.canPlayerDeclineBlocks(imp)) {
                t.declineBlocks(t.player(imp));
            } else if (cur.canPlayerCeaseBlock(imp)) {
                t.ceaseBlock(t.player(imp));
            } else {
                t.passActionImpulse(t.player(imp));
            }
        }
        assertThat(t.game().view().currentAction()).isPresent();
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);
        assertThat(isUsable(t, "100761", actor, forcedMarch)).isTrue();
        assertThat(isUsable(t, "100761_2", actor, forcedMarch)).isFalse();
        t.playAction(t.alice(), "100761", actor, forcedMarch);
        assertThat(actor.optionalBoolean(Attributes.LOCKED, true)).isFalse();
    }

    @Test
    void dualModeBleedModifiersAllowBleedModeAnytimeAndGateStealthMode() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE, 8);
        actor.set(Disciplines.DOMINATE, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.DEMENTATION, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.CHIMERSTRY, DisciplineLevel.SUPERIOR);
        CardView blocker = t.spawnVampire(t.bob(), VAMPIRE, 8);

        CardView bonding = t.spawnHandCard(t.alice(), "100236");
        CardView confusion = t.spawnHandCard(t.alice(), "100405");
        CardView fata = t.spawnHandCard(t.alice(), "100707");

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);

        // Outside BLOCK_ATTEMPT: bleed-only modes are usable; stealth-granting modes are NOT
        assertThat(isUsable(t, "100236", actor, bonding)).isTrue();
        assertThat(isUsable(t, "100236_2", actor, bonding)).isFalse();
        assertThat(isUsable(t, "100405", actor, confusion)).isTrue();
        assertThat(isUsable(t, "100405_2", actor, confusion)).isFalse();
        assertThat(isUsable(t, "100707", actor, fata)).isFalse();
        assertThat(isUsable(t, "100707_2", actor, fata)).isTrue();
        assertThat(isUsable(t, "100707_3", actor, fata)).isFalse();

        // During BLOCK_ATTEMPT (stealth 0 vs intercept 0): stealth-granting modes become usable
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());

        assertThat(isUsable(t, "100236_2", actor, bonding)).isTrue();
        assertThat(isUsable(t, "100405_2", actor, confusion)).isTrue();
        assertThat(isUsable(t, "100707", actor, fata)).isTrue();
        assertThat(isUsable(t, "100707_3", actor, fata)).isTrue();

        // Once actor has stealth > intercept, stealth modes become unusable again while bleed-only remains usable
        bleed.set(Attributes.STEALTH, 1);
        assertThat(isUsable(t, "100236", actor, bonding)).isTrue();
        assertThat(isUsable(t, "100236_2", actor, bonding)).isFalse();
        assertThat(isUsable(t, "100405", actor, confusion)).isTrue();
        assertThat(isUsable(t, "100405_2", actor, confusion)).isFalse();
        assertThat(isUsable(t, "100707", actor, fata)).isFalse();
        assertThat(isUsable(t, "100707_2", actor, fata)).isTrue();
        assertThat(isUsable(t, "100707_3", actor, fata)).isFalse();
    }

    @Test
    void interceptReactionsRequireStealthGreaterThanInterceptExceptExplicitEvenIfNotNeeded() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE, 8);
        actor.set(Disciplines.PROTEAN, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.OBFUSCATE, DisciplineLevel.INFERIOR);
        actor.set(Attributes.SECT, Sect.ANARCH);
        CardView blocker = t.spawnVampire(t.bob(), VAMPIRE, 8);
        blocker.set(Disciplines.AUSPEX, DisciplineLevel.SUPERIOR);
        blocker.set(Attributes.SECT, Sect.ANARCH);

        CardView enhancedSenses = t.spawnHandCard(t.bob(), "100644");
        CardView guardianVigil = t.spawnHandCard(t.bob(), "100868");
        CardView formOfTheCobra = t.spawnHandCard(t.alice(), "102224");
        CardView memoryRift = t.spawnHandCard(t.alice(), "101199");

        // Passive stealth/intercept on minions is always counted
        actor.set(Attributes.STEALTH, 1);
        blocker.set(Attributes.INTERCEPT, 1);

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        assertThat(bleed.stealth()).isEqualTo(1);

        // Explicit "even if stealth is not yet needed" modifiers work outside BLOCK_ATTEMPT
        assertThat(isUsable(t, "102224_2", actor, formOfTheCobra)).isTrue();
        assertThat(isUsable(t, "101199", actor, memoryRift)).isTrue();

        // Bob declares block: passive stealth(1) vs passive intercept(1) -> intercept is NOT needed
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.bob());

        assertThat(bleed.stealth()).isEqualTo(1);
        assertThat(bleed.intercept()).isEqualTo(1);
        // Standard intercept reaction is NOT usable when stealth <= intercept
        assertThat(isUsable(t, "100644", blocker, enhancedSenses)).isFalse();
        assertThat(isUsable(t, "100644_2", blocker, enhancedSenses)).isFalse();
        // Guardian Vigil [aus] explicitly says "even if intercept is not yet needed" -> IS usable!
        assertThat(isUsable(t, "100868", blocker, guardianVigil)).isTrue();

        // Increase stealth to 2 -> stealth(2) > intercept(1) -> Enhanced Senses becomes usable
        actor.set(Attributes.STEALTH, 2);
        assertThat(bleed.stealth()).isEqualTo(2);
        assertThat(isUsable(t, "100644", blocker, enhancedSenses)).isTrue();
        assertThat(isUsable(t, "100644_2", blocker, enhancedSenses)).isTrue();

        // Creepshow Casino ("even if stealth is not yet needed" on undirected action) works outside BLOCK_ATTEMPT
        CardTestHarness tHunt = CardTestHarness.twoPlayer();
        CardView hunter = tHunt.spawnVampire(tHunt.alice(), VAMPIRE, 5);
        CardView casino = tHunt.spawnInPlayCard(tHunt.alice(), "100444");
        tHunt.enterMinionPhase(tHunt.alice());
        tHunt.chooseAction(tHunt.alice(), StandardGameActions.HUNT, hunter);
        assertThat(isUsable(tHunt, StandardGameActions.CREEPSHOW_CASINO_STEALTH, hunter, casino)).isTrue();
    }
}
