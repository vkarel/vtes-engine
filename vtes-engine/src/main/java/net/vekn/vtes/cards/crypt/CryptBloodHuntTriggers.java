package net.vekn.vtes.cards.crypt;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.ReferendumView;

/**
 * Card-specific {@link net.vekn.vtes.triggers.TriggerType#BLOOD_HUNT_START} and
 * {@link net.vekn.vtes.triggers.TriggerType#DIABLERIE_COMPLETED} trigger factories attached
 * directly to crypt card definitions.
 */
final class CryptBloodHuntTriggers {

    private CryptBloodHuntTriggers() {
    }

    private static ReferendumView resolveCandidateReferendum(Game game, TriggerContext context) {
        UUID refId = context.subjectId();
        if (refId == null || !game.hasView(refId)) {
            return null;
        }
        return game.getView(refId) instanceof ReferendumView ref ? ref : null;
    }

    static TriggerDefinitionBuilder forbidBloodHuntWhenDiablerized(String cardId, String cardName) {
        return TriggerDefinitionBuilder.create(cardId + ":no_blood_hunt_when_diablerized")
                .name(cardName + ": No Blood Hunt If Diablerized")
                .onBloodHuntStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(self -> {
                            if (context.victimId().filter(self.id()::equals).isPresent()) {
                                ReferendumView ref = resolveCandidateReferendum(game, context);
                                if (ref != null) {
                                    ref.cancelBloodHuntStart();
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder theoBellForbidBloodHuntTrigger() {
        return TriggerDefinitionBuilder.create("201362:no_blood_hunt_with_prince_or_justicar")
                .name("Theo Bell: No Blood Hunt While Controlling Ready Prince or Justicar")
                .onBloodHuntStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(theo -> {
                            if (!context.diableristId().filter(theo.id()::equals).isPresent()) {
                                return;
                            }
                            UUID ctrlId = theo.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId == null) {
                                return;
                            }
                            boolean hasPrinceOrJusticar = game.views().anyMatch(v ->
                                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isContested()
                                            && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && CardRequirements.isVampire().test(game, v)
                                            && CardRequirements.hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(game, v));
                            if (hasPrinceOrJusticar) {
                                ReferendumView ref = resolveCandidateReferendum(game, context);
                                if (ref != null) {
                                    ref.cancelBloodHuntStart();
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder stylesMargsBloodHuntVotesForTrigger() {
        return TriggerDefinitionBuilder.create("201321:blood_hunt_votes_for")
                .name("Styles Margs: Blood Hunt Starts With +2 Votes in Favor")
                .onBloodHuntStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(styles -> {
                            if (context.diableristId().filter(styles.id()::equals).isPresent()) {
                                ReferendumView ref = resolveCandidateReferendum(game, context);
                                if (ref != null) {
                                    ref.addInitialVotesFor(2);
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder controllerBloodHuntBonusVotesTrigger(
            String cardId, String cardName, int bonusVotes) {
        return TriggerDefinitionBuilder.create(cardId + ":blood_hunt_controller_votes")
                .name(cardName + ": Controller Gets +" + bonusVotes + " Votes on Blood Hunt")
                .onBloodHuntStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(self -> {
                            if (!context.diableristId().filter(self.id()::equals).isPresent()) {
                                return;
                            }
                            UUID ctrlId = self.optionalId(Attributes.CONTROLLER).orElse(null);
                            ReferendumView ref = resolveCandidateReferendum(game, context);
                            if (ctrlId != null && ref != null) {
                                ref.addPlayerBonusVotes(ctrlId, bonusVotes);
                            }
                        }));
    }

    static TriggerDefinitionBuilder smudgeDiablerieTrigger() {
        return TriggerDefinitionBuilder.create("201301:diablerie_older_strength")
                .name("Smudge the Ignored: +1 Strength After Diablerizing Older Vampire")
                .onDiablerieCompleted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(smudge -> {
                            if (context.victimCapacity() > smudge.integerValue(Attributes.CAPACITY, 0).value()) {
                                smudge.set(Attributes.SMUDGE_DIABLERIE_BONUS, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder sandraWhiteDiablerieTrigger() {
        return TriggerDefinitionBuilder.create("201232:diablerie_older_burn_pool")
                .name("Sandra White: Victim's Controller Burns 1 Pool on Older Diablerie")
                .onDiablerieCompleted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(sandra -> {
                            if (context.victimCapacity() <= sandra.integerValue(Attributes.CAPACITY, 0).value()) {
                                return;
                            }
                            context.victimId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .flatMap(victim -> victim.optionalId(Attributes.CONTROLLER)
                                            .or(() -> victim.optionalId(Attributes.OWNER)))
                                    .map(game.view()::player)
                                    .ifPresent(victimCtrl -> StandardGameActions.payPool(game, victimCtrl, 1));
                        }));
    }

    static TriggerDefinitionBuilder tylerDiablerieTrigger() {
        return TriggerDefinitionBuilder.create("201397:diablerie_unlock_and_blood")
                .name("Tyler: Unlock and Gain 1 Blood on Diablerie")
                .onDiablerieCompleted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(tyler -> {
                            tyler.set(Attributes.LOCKED, false);
                            StandardGameActions.gainBloodCapped(tyler, 1);
                        }));
    }

    static TriggerDefinitionBuilder mictlantecuhtliDiablerieTrigger() {
        return TriggerDefinitionBuilder.create("200984:diablerie_other_vampires_blood")
                .name("Mictlantecuhtli: Other Ready Controlled Vampires Gain 1 Blood on Diablerie")
                .onDiablerieCompleted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(mictlan -> {
                            UUID ctrlId = mictlan.controllerId();
                            if (ctrlId == null) {
                                return;
                            }
                            game.views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !v.id().equals(mictlan.id()))
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(game, v))
                                    .toList()
                                    .forEach(other -> StandardGameActions.gainBloodCapped(other, 1));
                        }));
    }
}
