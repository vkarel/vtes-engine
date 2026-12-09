package net.vekn.vtes.views;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MarkerLifetimesTest {

    @Test
    void shouldValidateMarkerKeyAndEncodeLifetimePrefix() {
        MarkerKey eot = MarkerKey.untilTurnEnd("myFlag");
        assertThat(eot.name()).isEqualTo("myFlag");
        assertThat(eot.lifetime()).isEqualTo(MarkerLifetime.DISCARD_PHASE_END_GLOBAL);
        assertThat(eot.attributeKey()).isEqualTo("tmp:eot:myFlag");

        assertThat(MarkerKey.untilActionEnd("a").attributeKey()).isEqualTo("tmp:action:a");
        assertThat(MarkerKey.untilCombatEnd("c").attributeKey()).isEqualTo("tmp:combat:c");
        assertThat(MarkerKey.untilControllerUnlock("u").attributeKey()).isEqualTo("tmp:unlock_ctrl:u");
        assertThat(MarkerKey.untilNextUnlock("n").attributeKey()).isEqualTo("tmp:unlock:n");
        assertThat(MarkerKey.untilUnlockPhaseEnd("ue").attributeKey()).isEqualTo("tmp:unlock_end:ue");
        assertThat(MarkerKey.untilMasterPhaseEnd("m").attributeKey()).isEqualTo("tmp:master_end:m");
        assertThat(MarkerKey.untilActiveTurnEnd("ea").attributeKey()).isEqualTo("tmp:eot_active:ea");
        assertThat(MarkerKey.untilOwnerTurnEnd("eo").attributeKey()).isEqualTo("tmp:eot_owner:eo");

        assertThatThrownBy(() -> MarkerKey.untilTurnEnd("  "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MarkerKey("x", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldReadWriteAndExpireMarkersByScopeAndLifetime() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity alice = EntityUtils.player("Alice", gameId);
        Entity bob = EntityUtils.player("Bob", gameId);
        Entity aliceVamp = EntityUtils.card("200001", Region.READY, alice.id());
        Entity bobVamp = EntityUtils.card("200002", Region.READY, bob.id());
        Entity stolenVamp = EntityUtils.card("200003", Region.READY, alice.id());
        stolenVamp.set(Attributes.CONTROLLER, bob.id().toString());

        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameId)
                .entity(gameEntity)
                .entity(alice)
                .entity(bob)
                .entity(aliceVamp)
                .entity(bobVamp)
                .entity(stolenVamp)
                .build();
        game.queue().push(Events.gameInit());
        game.handleAllEvents();

        PlayerView aliceView = game.view().player(alice.id());
        View aliceMinion = game.getView(aliceVamp.id());
        View bobMinion = game.getView(bobVamp.id());
        View stolenMinion = game.getView(stolenVamp.id());

        MarkerKey actionFlag = MarkerKey.untilActionEnd("actFlag");
        MarkerKey combatCount = MarkerKey.untilCombatEnd("cmbCount");
        MarkerKey ctrlUnlockId = MarkerKey.untilControllerUnlock("ctrlTarget");
        MarkerKey ownerEotFlag = MarkerKey.untilOwnerTurnEnd("ownerRevive");
        MarkerKey globalEotText = MarkerKey.untilTurnEnd("globalNote");

        UUID targetId = UUID.randomUUID();
        aliceMinion.setMarker(actionFlag, true);
        bobMinion.setMarker(combatCount, 3);
        aliceMinion.setMarker(ctrlUnlockId, targetId);
        bobMinion.setMarker(ctrlUnlockId, targetId);
        stolenMinion.setMarker(ownerEotFlag, true);
        aliceView.setMarker(globalEotText, "active");

        assertThat(aliceMinion.markerBoolean(actionFlag, false)).isTrue();
        assertThat(bobMinion.markerInteger(combatCount, 0)).isEqualTo(3);
        assertThat(aliceMinion.markerId(ctrlUnlockId)).contains(targetId);
        assertThat(aliceView.markerString(globalEotText)).contains("active");

        // Action end expires only ACTION_END markers
        game.view().clearCurrentAction();
        assertThat(aliceMinion.markerBoolean(actionFlag, false)).isFalse();
        assertThat(bobMinion.markerInteger(combatCount, 0)).isEqualTo(3);

        // Combat end expires only COMBAT_END markers
        game.view().clearCurrentCombat();
        assertThat(bobMinion.markerInteger(combatCount, 0)).isZero();

        // Controller-scoped unlock expiration clears Alice's minion but preserves Bob's
        MarkerLifetimes.expireForPlayer(game, MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER, alice.id());
        assertThat(aliceMinion.markerId(ctrlUnlockId)).isEmpty();
        assertThat(bobMinion.markerId(ctrlUnlockId)).contains(targetId);

        // Owner-scoped discard expiration clears Alice-owned permanent even while controlled by Bob
        game.view().set(Attributes.ACTIVE_PLAYER, alice.id());
        game.view().setPhase(Phase.DISCARD);
        game.view().setPhase(Phase.UNLOCK);
        game.handleAllEvents();

        assertThat(stolenMinion.markerBoolean(ownerEotFlag, false)).isFalse();
        assertThat(aliceView.markerString(globalEotText)).isEmpty();
        assertThat(bobMinion.markerId(ctrlUnlockId)).contains(targetId);

        // Explicit clearMarker() helper works independently
        bobMinion.clearMarker(ctrlUnlockId);
        assertThat(bobMinion.markerId(ctrlUnlockId)).isEmpty();
    }
}
