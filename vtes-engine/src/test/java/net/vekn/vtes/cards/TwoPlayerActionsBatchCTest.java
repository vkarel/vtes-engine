package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end tests for Batch C of the 2-Player allowed Action cards.
 */
class TwoPlayerActionsBatchCTest {

        private record TwoPlayerFixture(
                        Game game,
                        PlayerView alice,
                        UUID aliceExtId,
                        PlayerView bob,
                        UUID bobExtId,
                        View aliceVamp,
                        View bobVamp) {
        }

        private TwoPlayerFixture createFixture(String aliceVampId, String bobVampId) {
                Cards standard = StandardCards.create();
                Map<String, Card> cardMap = new HashMap<>();
                for (String id : List.of(
                                "100046", // Ambush
                                "100713", // Fee Stake: Corte
                                "100714", // Fee Stake: Los Angeles
                                "100716", // Fee Stake: Perth
                                "102232", // The Platinum Protocol
                                "102247", // Break the Bonds
                                "102262", // Touch of Valeren
                                "102267", // The Vozhd of Sofia (Ally, life 5)
                                "102286", // Aggressive Corpse (Ally, life 3)
                                "102293", // Bone Shambler (Zombie Ally)
                                "102295", // Shroud of Decay
                                "102320", // Enthrall
                                "102335", // Putrescent Sustenance
                                "200015", // Adri, The Seeker
                                "201528", // Boleslaw Gutowski (Anarch, ani/obf/pre, cap 6)
                                "201576", // Aline Gadeke (Anarch, cap 7)
                                "201577", // Aluc Romas de Leon (Anarch, obf/pro/PRE, cap 5)
                                "201663", // Abaddon (Salubri, FOR)
                                "201702", // Marcos Belegrad (Prince)
                                "201711", // Braden White (obl)
                                "201734", // Abderrahim (Path of Death and the Soul, OBL/tha)
                                "201735", // Aelswith (Path of Cathari, OBF)
                                aliceVampId,
                                bobVampId)) {
                        cardMap.put(id, standard.byId(id));
                }

                Cards repo = new CardsRepository(cardMap);
                Environment env = Environment.builder()
                                .cards(repo)
                                .gameActionDefinitions(StandardGameActions.create(repo))
                                .actionDefinitions(StandardGameActions.actionDefinitions(repo))
                                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(repo))
                                .referendumDefinitions(StandardGameActions.referendumDefinitions(repo))
                                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(repo))
                                .triggerDefinitions(StandardTriggers.create(repo))
                                .views(Views.instance())
                                .build();
                UUID gameId = UUID.randomUUID();
                Game game = new Game.Builder()
                                .environment(env)
                                .id(gameId)
                                .entity(Entity.builder()
                                                .id(gameId)
                                                .type(EntityType.GAME)
                                                .attribute(Attributes.OWNER, gameId)
                                                .attribute(Attributes.CONTROLLER, gameId)
                                                .build())
                                .build();

                GameView gv = game.view();
                gv.set(Attributes.PHASE, Phase.MINION);
                gv.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION);

                Entity aliceEntity = EntityUtils.player("Alice", UUID.randomUUID());
                Entity bobEntity = EntityUtils.player("Bob", UUID.randomUUID());
                game.registerEntity(aliceEntity);
                game.registerEntity(bobEntity);

                PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
                PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);
                alice.set(Attributes.POOL, 30);
                bob.set(Attributes.POOL, 30);
                alice.set(Attributes.PREY, bob.id());
                alice.set(Attributes.PREDATOR, bob.id());
                bob.set(Attributes.PREY, alice.id());
                bob.set(Attributes.PREDATOR, alice.id());
                gv.setActivePlayer(alice.id());

                View aliceVamp = createMinion(game, alice, aliceVampId, Region.READY, 4);
                View bobVamp = createMinion(game, bob, bobVampId, Region.READY, 4);
                game.reconcile();

                return new TwoPlayerFixture(game, alice, alice.playerExternalId(), bob, bob.playerExternalId(),
                                aliceVamp, bobVamp);
        }

        private View createMinion(Game game, PlayerView owner, String cardId, Region region, int blood) {
                Entity e = EntityUtils.card(cardId, region, owner.id());
                e.set(Attributes.BLOOD, String.valueOf(blood));
                game.registerEntity(e);
                owner.reconcile();
                return game.getView(e.id());
        }

        private View createCard(Game game, PlayerView owner, String cardId, Region region) {
                Entity e = EntityUtils.card(cardId, region, owner.id());
                if (region == Region.HAND || region == Region.ASH_HEAP || region == Region.CRYPT) {
                        e.set(Attributes.INDEX, "0");
                } else if (region == Region.IN_PLAY || region == Region.READY) {
                        e.set(Attributes.LOCKED, "false");
                }
                game.registerEntity(e);
                if (region == Region.IN_PLAY) {
                        owner.attachView(game.getView(e.id()));
                }
                owner.reconcile();
                return game.getView(e.id());
        }

        private void drain(Game game) {
                int guard = 0;
                while (game.handleEvent() && guard++ < 100) {
                        // drain
                }
        }

        private void passAllCancel(Game game) {
                int guard = 0;
                while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 10) {
                        UUID prio = game.view().priorityPlayerId().orElseThrow();
                        game.queue().push(Events.passCancelPriority(prio));
                        drain(game);
                }
        }

        private void passAllActionImpulse(Game game, PlayerView first, PlayerView second) {
                UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
                UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
                for (int i = 0; i < 8; i++) {
                        ActionView current = game.view().currentAction().orElse(null);
                        if (current == null) {
                                return;
                        }
                        UUID impulse = current.impulsePlayerId().orElse(null);
                        if (impulse == null) {
                                return;
                        }
                        if (impulse.equals(first.id())) {
                                game.input().receive(firstExt, PassActionImpulse.builder()
                                                .gameId(game.id()).playerId(first.id()).build());
                        } else {
                                game.input().receive(secondExt, PassActionImpulse.builder()
                                                .gameId(game.id()).playerId(second.id()).build());
                        }
                        drain(game);
                }
        }

        private List<GameActionDefinition> usableDefinitions(Game game, View provider, View subject) {
                return provider.optionalString(Attributes.CARD_ID)
                                .map(game.cards()::byId)
                                .map(card -> card.gameActions(game)
                                                .filter(def -> def.isAssignable(game, subject)
                                                                && def.isUsable(game, provider, subject))
                                                .toList())
                                .orElse(List.of());
        }

        @Test
        void feeStakesGrantBaronTitleAndBurnReferendumPenalizesNonAnarchTitles() {
                TwoPlayerFixture f = createFixture("201577", "201702"); // Aluc (Anarch cap 5), Marcos (Prince)
                View corte = createCard(f.game(), f.alice(), "100713", Region.HAND);
                View la = createCard(f.game(), f.alice(), "100714", Region.HAND);
                View perth = createCard(f.game(), f.alice(), "100716", Region.HAND);

                assertThat(usableDefinitions(f.game(), la, f.aliceVamp())).hasSize(1);
                assertThat(usableDefinitions(f.game(), perth, f.aliceVamp())).hasSize(1);

                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .actionId(usableDefinitions(f.game(), corte, f.aliceVamp()).getFirst().id())
                                .subjectId(f.aliceVamp().id()).providerId(corte.id()).build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());
                passAllActionImpulse(f.game(), f.alice(), f.bob());

                assertThat(corte.region()).isEqualTo(Region.IN_PLAY);
                assertThat(corte.attachedToId()).contains(f.aliceVamp().id());
                assertThat(f.aliceVamp().enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
                assertThat(f.aliceVamp().value(Attributes.CITY, null).value()).isEqualTo("Corte");

                // Call the burn referendum with a Prince (bobVamp): Prince normally has 2
                // votes,
                // penalized by -1 to 1 vote during fee_stake_burn, while Baron has 2 votes!
                f.game().view().setActivePlayer(f.bob().id());
                f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.bob().id())
                                .actionId("fee_stake_burn:100713")
                                .subjectId(f.bobVamp().id()).providerId(corte.id()).build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());
                passAllActionImpulse(f.game(), f.bob(), f.alice());

                ReferendumView ref = f.game().view().currentReferendum().orElseThrow();
                assertThat(ref.totalVotesForMinion(f.bobVamp())).isEqualTo(1); // Prince 2 - 1 = 1
                assertThat(ref.totalVotesForMinion(f.aliceVamp())).isEqualTo(2); // Baron = 2

                // Advance PRE_POLLING -> POLLING by passing referendum impulses
                for (int i = 0; i < 2; i++) {
                        UUID imp = ref.impulsePlayerId().orElseThrow();
                        f.game().queue().push(Events.passReferendumImpulse(imp));
                        drain(f.game());
                }

                // Vote FOR with bobVamp (1 FOR) and pass remaining impulses -> passes and burns
                // Fee Stake: Corte
                f.aliceVamp().set(Attributes.LOCKED, false);
                f.game().queue().push(Events.castVotes(f.bob().id(), f.bobVamp().id(), VoteSide.FOR, 1, false));
                drain(f.game());
                for (int i = 0; i < 2; i++) {
                        if (f.game().view().currentReferendum().isEmpty()) {
                                break;
                        }
                        UUID imp = f.game().view().currentReferendum().get().impulsePlayerId().orElse(null);
                        if (imp == null) {
                                break;
                        }
                        f.game().queue().push(Events.passReferendumImpulse(imp));
                        drain(f.game());
                }

                assertThat(corte.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(f.aliceVamp().enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
                assertThat(f.aliceVamp().value(Attributes.CITY, null).value()).isNull();
        }

        @Test
        void platinumProtocolAppliesObfPreAndProCorruptionCounter() {
                TwoPlayerFixture f = createFixture("201577", "201711"); // Aluc (Anarch, obf/pro/PRE)
                View pp = createCard(f.game(), f.alice(), "102232", Region.HAND);
                List<GameActionDefinition> defs = usableDefinitions(f.game(), pp, f.aliceVamp());
                // Aluc has obf, pre, pro -> single multi-discipline action with EFFECT_DISCIPLINES argument
                assertThat(defs).hasSize(1);

                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .actionId(defs.getFirst().id())
                                .subjectId(f.aliceVamp().id()).providerId(pp.id()).build());
                drain(f.game());
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.EFFECT_DISCIPLINES).value("obf,pre,pro").build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());

                ActionView action = f.game().view().currentAction().orElseThrow();
                assertThat(action.stealth()).isEqualTo(1);
                passAllActionImpulse(f.game(), f.alice(), f.bob());

                // +1 bleed -> 2 pool lost; pro prompt opens to place 1 corruption counter
                assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(28);
                assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                                .isEqualTo(StandardGameActions.PLATINUM_PROTOCOL_CORRUPT);

                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
                drain(f.game());

                assertThat(StandardGameActions.corruptionCounters(f.bobVamp(), f.alice().id())).isEqualTo(1);
        }

        @Test
        void breakTheBondsBleedsLocksTargetMinionAndAddsBloodToUncontrolled() {
                TwoPlayerFixture f = createFixture("201528", "201711"); // Boleslaw (Anarch, ani/obf/pre)
                View uncontrolled = createMinion(f.game(), f.alice(), "200015", Region.UNCONTROLLED, 0);
                View btb = createCard(f.game(), f.alice(), "102247", Region.HAND);
                List<GameActionDefinition> defs = usableDefinitions(f.game(), btb, f.aliceVamp());
                assertThat(defs).hasSize(1);

                // Select all three disciplines: ani + obf + pre
                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .actionId(defs.getFirst().id())
                                .subjectId(f.aliceVamp().id()).providerId(btb.id()).build());
                drain(f.game());
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.EFFECT_DISCIPLINES).value("ani,obf,pre").build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());
                passAllActionImpulse(f.game(), f.alice(), f.bob());

                assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(28);
                assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                                .isEqualTo(StandardGameActions.BREAK_THE_BONDS_LOCK);

                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
                drain(f.game());
                assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();

                assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                                .isEqualTo(StandardGameActions.BREAK_THE_BONDS_BLOOD);
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_CARD).value(uncontrolled.id().toString()).build());
                drain(f.game());
                assertThat(uncontrolled.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        }

        @Test
        void touchOfValerenAddsThreeLifeCappedAtStartingLifeAndPreventsDamageForOtherMinion() {
                TwoPlayerFixture f = createFixture("201663", "201711"); // Abaddon (Salubri, FOR)
                View aliceAlly = createCard(f.game(), f.alice(), "102267", Region.READY); // The Vozhd of Sofia (life 5)
                aliceAlly.set(Attributes.LIFE, 3);
                View tovAction = createCard(f.game(), f.alice(), "102262", Region.HAND);

                List<GameActionDefinition> actionDefs = usableDefinitions(f.game(), tovAction, f.aliceVamp()).stream()
                                .filter(d -> d.type() == net.vekn.vtes.enums.GameActionType.ACTION)
                                .toList();
                assertThat(actionDefs).hasSize(1);

                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .actionId(actionDefs.getFirst().id())
                                .subjectId(f.aliceVamp().id()).providerId(tovAction.id()).build());
                drain(f.game());
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_MINION).value(aliceAlly.id().toString()).build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());
                passAllActionImpulse(f.game(), f.alice(), f.bob());

                // Capped at starting life 5 (3 + 3 -> 5)
                assertThat(aliceAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);

                // [FOR] [COMBAT]: Abaddon outside combat protects aliceAlly in combat with
                // pending minion damage
                CombatView combat = CombatView.builder(f.game())
                                .actingMinionId(aliceAlly.id())
                                .defendingMinionId(f.bobVamp().id())
                                .actingPlayerId(f.alice().id())
                                .defendingPlayerId(f.bob().id())
                                .step(CombatStep.DAMAGE_RESOLUTION)
                                .build();
                combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(1)
                                .sourceEntityId(f.bobVamp().id())
                                .targetMinionId(aliceAlly.id())
                                .initialAmount(3)
                                .damageType(DamageType.NORMAL)
                                .sourceKind(DamageSourceKind.MINION)
                                .build());
                f.game().view().setCurrentCombat(combat.id());
                f.game().view().setWindow(GameWindow.COMBAT_DAMAGE_RESOLUTION);
                combat.set(Attributes.IMPULSE_PLAYER, f.alice().id());
                f.game().reconcile();

                View tovCombat = createCard(f.game(), f.alice(), "102262", Region.HAND);
                List<GameActionDefinition> combatDefs = usableDefinitions(f.game(), tovCombat, f.aliceVamp()).stream()
                                .filter(d -> d.type() == net.vekn.vtes.enums.GameActionType.COMBAT)
                                .toList();
                assertThat(combatDefs).hasSize(1); // Only [FOR] is usable since Abaddon is not in combat

                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .actionId(combatDefs.getFirst().id())
                                .subjectId(f.aliceVamp().id()).providerId(tovCombat.id()).build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());

                CombatEffectView attached = combat.attachedEffects().stream()
                                .filter(e -> "102262:prevent_other".equals(e.definitionId()))
                                .findFirst()
                                .orElseThrow();
                assertThat(attached.subjectId()).contains(aliceAlly.id());
                assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        }

        @Test
        void shroudOfDecayDiscardsAtInferiorAndRemovesAshHeapForThreePoolAtSuperior() {
                TwoPlayerFixture f = createFixture("201711", "201711"); // Braden (obl)
                View h1 = createCard(f.game(), f.bob(), "100046", Region.HAND);
                View h2 = createCard(f.game(), f.bob(), "100046", Region.HAND);
                View sd1 = createCard(f.game(), f.alice(), "102295", Region.HAND);

                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .actionId(usableDefinitions(f.game(), sd1, f.aliceVamp()).getFirst().id())
                                .subjectId(f.aliceVamp().id()).providerId(sd1.id()).build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());
                passAllActionImpulse(f.game(), f.alice(), f.bob());

                assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(28);
                // Bob discards 2 cards of their choice
                assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                                .isEqualTo(StandardGameActions.SHROUD_OF_DECAY_DISCARD);
                f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.bob().id())
                                .argumentName(Attributes.TARGET_CARD).value(h1.id().toString()).build());
                drain(f.game());
                f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.bob().id())
                                .argumentName(Attributes.TARGET_CARD).value(h2.id().toString()).build());
                drain(f.game());
                assertThat(h1.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(h2.region()).isEqualTo(Region.ASH_HEAP);

                // [OBL]: remove 7 cards from prey's ash heap to burn 3 pool
                View abderrahim = createMinion(f.game(), f.alice(), "201734", Region.READY, 4); // OBL
                for (int i = 0; i < 5; i++) {
                        createCard(f.game(), f.bob(), "100046", Region.ASH_HEAP);
                }
                assertThat(f.bob().ashHeap()).hasSize(7);
                View sd2 = createCard(f.game(), f.alice(), "102295", Region.HAND);
                List<GameActionDefinition> supDefs = usableDefinitions(f.game(), sd2, abderrahim);
                assertThat(supDefs).hasSize(2);

                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .actionId(supDefs.get(1).id())
                                .subjectId(abderrahim.id()).providerId(sd2.id()).build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());
                passAllActionImpulse(f.game(), f.alice(), f.bob());

                assertThat(f.bob().ashHeap()).isEmpty();
                assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(25);
        }

        @Test
        void enthrallBleedsPlusOneAndSuperiorBurnsOneBloodToDrawFromCrypt() {
                TwoPlayerFixture f = createFixture("201735", "201711"); // Aelswith (Path of Cathari, OBF)
                View cryptCard = createCard(f.game(), f.alice(), "200015", Region.CRYPT);
                View enthrall = createCard(f.game(), f.alice(), "102320", Region.HAND);

                List<GameActionDefinition> defs = usableDefinitions(f.game(), enthrall, f.aliceVamp());
                assertThat(defs).hasSize(2);

                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .actionId(defs.get(1).id())
                                .subjectId(f.aliceVamp().id()).providerId(enthrall.id()).build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());
                passAllActionImpulse(f.game(), f.alice(), f.bob());

                assertThat(f.bob().optionalInteger(Attributes.POOL, 0)).isEqualTo(28);
                assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                                .isEqualTo(StandardGameActions.ENTHRALL_DRAW_CRYPT);

                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.ENTHRALL_CHOICE).value("YES").build());
                drain(f.game());

                assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
                assertThat(cryptCard.region()).isEqualTo(Region.UNCONTROLLED);
        }

        @Test
        void putrescentSustenanceRemovesAshHeapAllyToGainBloodOrZombieLife() {
                TwoPlayerFixture f = createFixture("201734", "201711"); // Abderrahim (Path of Death and the Soul,
                                                                        // OBL/tha)
                f.aliceVamp().set(Attributes.BLOOD, 2);
                View ashAlly1 = createCard(f.game(), f.bob(), "102293", Region.ASH_HEAP);
                View ashAlly2 = createCard(f.game(), f.bob(), "102293", Region.ASH_HEAP);
                View zombie = createCard(f.game(), f.alice(), "102293", Region.READY);
                zombie.set(Attributes.LIFE, 1);

                // [OBL]: remove ashAlly1 to gain 3 blood on Abderrahim (2 -> 5)
                View ps1 = createCard(f.game(), f.alice(), "102335", Region.HAND);
                List<GameActionDefinition> defs = usableDefinitions(f.game(), ps1, f.aliceVamp());
                assertThat(defs).hasSize(2);

                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .actionId(defs.get(1).id())
                                .subjectId(f.aliceVamp().id()).providerId(ps1.id()).build());
                drain(f.game());
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_CARD).value(ashAlly1.id().toString()).build());
                drain(f.game());
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());
                passAllActionImpulse(f.game(), f.alice(), f.bob());

                assertThat(ashAlly1.region()).isEqualTo(Region.REMOVED);
                assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

                // [OBL]: remove ashAlly2 to add 3 life to Zombie ally (1 -> 4)
                f.aliceVamp().set(Attributes.LOCKED, false);
                View ps2 = createCard(f.game(), f.alice(), "102335", Region.HAND);
                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .actionId(usableDefinitions(f.game(), ps2, f.aliceVamp()).get(1).id())
                                .subjectId(f.aliceVamp().id()).providerId(ps2.id()).build());
                drain(f.game());
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_CARD).value(ashAlly2.id().toString()).build());
                drain(f.game());
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_MINION).value(zombie.id().toString()).build());
                drain(f.game());
                passAllCancel(f.game());
                drain(f.game());
                passAllActionImpulse(f.game(), f.alice(), f.bob());

                assertThat(ashAlly2.region()).isEqualTo(Region.REMOVED);
                assertThat(zombie.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        }
}
