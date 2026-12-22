package net.vekn.vtes.cards;

import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Wave 25 — the final 15 {@code Retainer} cards:
 * <ul>
 *   <li>{@code 100286} — Camarilla Vitae Slave</li>
 *   <li>{@code 100331} — Charigger, The Axe</li>
 *   <li>{@code 100593} — Duma Rafiki</li>
 *   <li>{@code 100776} — Fortune Teller</li>
 *   <li>{@code 100817} — Ghoul Escort</li>
 *   <li>{@code 100818} — Ghoul Messenger</li>
 *   <li>{@code 100819} — Ghoul Retainer</li>
 *   <li>{@code 100956} — Ilomba</li>
 *   <li>{@code 100978} — Infernal Familiar</li>
 *   <li>{@code 101182} — Masquer</li>
 *   <li>{@code 101264} — Nar-Sheptha</li>
 *   <li>{@code 101484} — Priestess of Sekhmet</li>
 *   <li>{@code 101576} — Redcap Wilder</li>
 *   <li>{@code 101853} — Spiritual Protector</li>
 *   <li>{@code 101914} — Swarm</li>
 * </ul>
 */
class RetainerWave25Test {

    private static final String VAMPIRE_IND = "200001";
    private static final String VAMPIRE_ANARCH = "200024";
    private static final String WEAPON_MAGNUM = "100001"; // .44 Magnum (2R ranged weapon)

    @Test
    void shouldRegisterAllFifteenRetainerCardsAsImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : new String[]{
                "100286", "100331", "100593", "100776", "100817",
                "100818", "100819", "100956", "100978", "101182",
                "101264", "101484", "101576", "101853", "101914"}) {
            assertThat(t.cards().byId(id).isImplemented()).as("card %s", id).isTrue();
        }
    }

    @Test
    void shouldGrantCapacityAndBoostDisciplineWithCamarillaVitaeSlaveAndCaptureSoulsWithCharigger() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lasombra = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        lasombra.set(Card.CLAN, "Lasombra");
        lasombra.set(Attributes.CAPACITY, 5);
        lasombra.set(Disciplines.DOMINATE, "INFERIOR");
        CardView slave = t.spawnInPlayCard(t.alice(), "100286");
        lasombra.attachView(slave);

        assertThat(lasombra.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(6);
        t.enterMasterPhase(t.alice(), 1);
        t.playAction(t.alice(), "100286:boost_discipline", t.alice(), slave,
                CardTestHarness.Arg.of(Attributes.OPTION, Disciplines.DOMINATE));
        assertThat(CardRequirements.vampireWithSuperior("dom").test(t.game(), lasombra)).isTrue();

        // Charigger, The Axe (100331): +1 hunt stealth, removes prey's burning minion for +1 soul counter -> +1 bleed
        CardView gio = t.spawnVampire(t.alice(), VAMPIRE_ANARCH, 5);
        gio.set(Card.CLAN, "Giovanni");
        CardView charigger = t.spawnInPlayCard(t.alice(), "100331");
        gio.attachView(charigger);
        CardView preyMinion = t.spawnVampire(t.bob(), VAMPIRE_IND, 1);

        preyMinion.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        assertThat(preyMinion.region()).isEqualTo(Region.REMOVED);
        assertThat(charigger.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), gio);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        gio.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.HUNT, gio, null);
        assertThat(t.currentAction().stealth()).isEqualTo(2); // 1 inherent hunt + 1 Charigger
    }

    @Test
    void shouldBurnOpposingWeaponWithDumaRafikiPeekHandWithFortuneTellerAndUseUnusedWeaponWithGhoulRetainer() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aku = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        aku.set(Card.CLAN, "Akunanse");
        CardView duma = t.spawnInPlayCard(t.alice(), "100593");
        duma.set(Attributes.LIFE, 2);
        aku.attachView(duma);
        CardView ghoulRet = t.spawnInPlayCard(t.alice(), "100819");
        ghoulRet.set(Attributes.LIFE, 2);
        aku.attachView(ghoulRet);
        CardView magnum = t.spawnInPlayCard(t.alice(), WEAPON_MAGNUM);
        aku.attachView(magnum);

        CardView opp = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 6);
        CardView oppWeapon = t.spawnInPlayCard(t.bob(), WEAPON_MAGNUM);
        opp.attachView(oppWeapon);

        CombatView combat = t.startStandaloneCombat(aku, opp);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        // Duma Rafiki burned oppWeapon at close range; Ghoul Retainer used unused .44 Magnum (2 dmg) + 1 hand = 3 dmg!
        assertThat(oppWeapon.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t.finishCombat();

        // Fortune Teller (100776): peeks at random card in prey's hand during minion phase
        CardView ft = t.spawnInPlayCard(t.alice(), "100776");
        aku.attachView(ft);
        CardView preyCard = t.spawnHandCard(t.bob(), "100401");
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100776:peek", t.alice(), ft);
        assertThat(t.game().view().optionalId(Attributes.LAST_REVEALED_CARD)).contains(preyCard.id());
    }

    @Test
    void shouldEscapeCombatWithGhoulEscortAndDeliverOrCancelWithGhoulMessenger() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        CardView escort = t.spawnInPlayCard(t.alice(), "100817");
        escort.set(Attributes.LIFE, 4);
        actor.attachView(escort);
        CardView blocker = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob());
        t.currentAction().declareBlocked(t.alice().id());
        t.game().handleAllEvents();
        t.passActionImpulseTo(t.alice());

        // Ghoul Escort burns to unlock actor and avoid combat (blocker remains locked!)
        t.playAction(t.alice(), "100817:escape", actor, escort);
        assertThat(escort.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(blocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().currentCombat()).isEmpty();

        // Ghoul Messenger (100818): delivers to another ready vampire (+1 blood, actor unlocks at EOT)
        CardView allyVamp = t.spawnVampire(t.alice(), VAMPIRE_ANARCH, 2);
        allyVamp.set(Attributes.CAPACITY, 6);
        CardView messenger = t.spawnInPlayCard(t.alice(), "100818");
        messenger.set(Attributes.LIFE, 1);
        actor.attachView(messenger);

        t.playAction(t.alice(), "100818:deliver", actor, messenger,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, allyVamp.id().toString()));
        t.resolveCurrentActionUnblocked();

        assertThat(allyVamp.attachedViews()).contains(messenger);
        assertThat(allyVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(actor.optionalBoolean(Attributes.GHOUL_MESSENGER_UNLOCK_EOT, false)).isTrue();
    }

    @Test
    void shouldRedirectBurnWithIlombaAndAllowMissingDisciplineWithInfernalFamiliar() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMPIRE_IND, 4);
        vamp.set(Attributes.CAPACITY, 2);
        CardView ilomba = t.spawnInPlayCard(t.alice(), "100956");
        ilomba.set(Attributes.LIFE, 1);
        vamp.attachView(ilomba);

        // Burning Ilomba instead burns 1 blood from host and leaves Ilomba in play!
        ilomba.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        assertThat(ilomba.region()).isEqualTo(Region.IN_PLAY);
        assertThat(vamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Infernal Familiar (100978): vampire does not actually possess [dom] ([LSJ 19980303]),
        // but can play Conditioning [dom] from hand
        CardView familiar = t.spawnInPlayCard(t.alice(), "100978");
        familiar.set(Attributes.LIFE, 2);
        vamp.attachView(familiar);
        assertThat(CardRequirements.vampireWith("dom").test(t.game(), vamp)).isFalse();

        CardView cond = t.spawnHandCard(t.alice(), "100401");
        assertThat(t.game().gameActionDefinitions().byId("100401").isAssignable(t.game(), vamp)).isTrue();
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), vamp);
        t.playAction(t.alice(), "100401", vamp, cond);
        assertThat(familiar.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
    }

    @Test
    void shouldProtectMasquerFromNormalDamageGrantInterceptAndSwapActingMinionWithNarSheptha() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView blocker = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);
        CardView masquer = t.spawnInPlayCard(t.bob(), "101182");
        masquer.set(Attributes.LIFE, 1);
        blocker.attachView(masquer);
        CardView otherBobVamp = t.spawnVampire(t.bob(), VAMPIRE_IND, 5);
        CardView masquer2 = t.spawnInPlayCard(t.bob(), "101182");
        masquer2.set(Attributes.LIFE, 1);
        otherBobVamp.attachView(masquer2);
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        CardView nar = t.spawnInPlayCard(t.alice(), "101264");
        nar.set(Attributes.LIFE, 1);
        actor.attachView(nar);

        // Masquer grants +1 intercept; burning another Masquer when stealth > intercept gives +1 more intercept (= 2)
        actor.set(Attributes.STEALTH, 2);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), blocker);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.playAction(t.bob(), "101182:burn_intercept", t.bob(), masquer2);
        assertThat(t.currentAction().intercept()).isEqualTo(2);
        assertThat(masquer2.region()).isEqualTo(Region.ASH_HEAP);

        // Enter combat: Nar-Sheptha gives Alice +2 effective hand size and makes opposing minion (blocker) the acting minion!
        int aliceHandBefore = t.alice().effectiveHandSize();
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());
        CombatView combat = t.currentCombat();
        assertThat(combat.actingMinionId()).isEqualTo(blocker.id());
        assertThat(t.alice().effectiveHandSize()).isEqualTo(aliceHandBefore + 2);
        t.resolveHandStrikeCombat();
        assertThat(t.alice().effectiveHandSize()).isEqualTo(aliceHandBefore);
    }

    @Test
    void shouldApplyPriestessBleedPenaltyRedcapCostSpiritualProtectorEquipmentBanAndSwarmUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        actor.set(Attributes.SECT, Sect.LAIBON);
        CardView priestess = t.spawnInPlayCard(t.alice(), "101484");
        CardView redcap = t.spawnInPlayCard(t.alice(), "101576");
        CardView protector = t.spawnInPlayCard(t.alice(), "101853");
        actor.attachView(priestess);
        actor.attachView(redcap);
        actor.attachView(protector);

        CardView camBlocker = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);
        camBlocker.set(Attributes.SECT, Sect.CAMARILLA);
        camBlocker.set(Attributes.CAPACITY, 5); // < 7 => must pay 1 blood for Redcap Wilder!
        camBlocker.set(Attributes.INTERCEPT, 1);
        CardView camWeapon = t.spawnInPlayCard(t.bob(), WEAPON_MAGNUM);
        camBlocker.attachView(camWeapon);

        // Bleed Bob (who controls a ready Camarilla vampire) -> +1 bleed from Priestess of Sekhmet
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), camBlocker);
        // Redcap Wilder burned 1 blood from cap-5 blocker; Priestess reduced Camarilla intercept 1 -> 0
        assertThat(camBlocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(t.currentAction().intercept()).isZero();
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());

        // Spiritual Protector forbids weapon strikes by opposing minion in combat resulting from a block!
        CombatView combat = t.currentCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThatThrownBy(() -> t.chooseWeaponStrike(t.bob(), camWeapon))
                .isInstanceOf(RuntimeException.class);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Masquer/Spiritual Protector immunity to non-aggravated damage (tested on protector)
        CombatView c2 = t.startStandaloneCombat(actor, camBlocker);
        c2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(c2.nextDamageSequence())
                .targetMinionId(protector.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(camBlocker.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        t.resolveHandStrikeCombat();
        assertThat(protector.region()).isEqualTo(Region.IN_PLAY);

        // Swarm (101914): steals 1 blood on host unlock when life == 1 (life -> 2), burns 1 life next unlock (life -> 1)
        CardView swarm = t.spawnInPlayCard(t.bob(), "101914");
        swarm.set(Attributes.LIFE, 1);
        camBlocker.attachView(swarm);
        int bloodBefore = camBlocker.optionalInteger(Attributes.BLOOD, 0);
        t.enterUnlockPhase(t.bob());
        t.playAction(t.bob(), "101914:unlock", t.bob(), swarm);
        assertThat(camBlocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore - 1);
        assertThat(swarm.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        t.enterUnlockPhase(t.bob());
        t.playAction(t.bob(), "101914:unlock", t.bob(), swarm);
        assertThat(swarm.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
    }
}
