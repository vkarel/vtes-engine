package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireWave10IFactories;
import net.vekn.vtes.effects.VampireWave11FFactories;
import net.vekn.vtes.effects.VampireWave11GFactories;
import net.vekn.vtes.effects.VampireWave12CFactories;
import net.vekn.vtes.effects.VampireWave12DFactories;
import net.vekn.vtes.effects.VampireWave12EFactories;
import net.vekn.vtes.effects.VampireWave13DFactories;
import net.vekn.vtes.effects.VampireWave13FFactories;
import net.vekn.vtes.effects.VampireWave9BFactories;
import net.vekn.vtes.effects.VampireWave9DFactories;
import net.vekn.vtes.effects.VampireWave9EFactories;
import net.vekn.vtes.effects.VampireWave9FFactories;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Card-specific {@link net.vekn.vtes.triggers.TriggerType#STATE_CHECK} (and paired lifecycle)
 * trigger factories attached directly to crypt card definitions.
 */
final class CryptStateCheckTriggers {

    private static final Set<String> JOHANN_FORBIDDEN_CARDS = Set.of("100610", "101023", "102198");

    private CryptStateCheckTriggers() {
    }

    static TriggerDefinitionBuilder grotesqueBoundLocationTrigger() {
        return TriggerDefinitionBuilder.create("200541:bound_location_check")
                .name("Grotesque: Remove From Game If Bound Location Lost")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .ifPresent(g -> {
                            UUID locId = g.optionalId(Attributes.GROTESQUE_LOCATION).orElse(null);
                            if (locId == null) {
                                return;
                            }
                            UUID ctrlId = g.optionalId(Attributes.CONTROLLER).orElse(null);
                            boolean stillControlled = game.hasView(locId)
                                    && game.getView(locId).isInPlay()
                                    && ctrlId != null
                                    && ctrlId.equals(game.getView(locId).optionalId(Attributes.CONTROLLER).orElse(null));
                            if (!stillControlled) {
                                g.burn(Region.REMOVED);
                            }
                        }));
    }

    static TriggerDefinitionBuilder alMuntathirClanLimitTrigger() {
        return TriggerDefinitionBuilder.create("200038:true_brujah_limit")
                .name("Al-Muntathir: Burn If Controller Controls 4+ True Brujah")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(al -> {
                            UUID ctrlId = al.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId == null) {
                                return;
                            }
                            long count = game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(game, v))
                                    .filter(v -> CardRequirements.hasClan("True Brujah").test(game, v))
                                    .count();
                            if (count >= 4) {
                                al.burn(Region.ASH_HEAP);
                            }
                        }));
    }

    static TriggerDefinitionBuilder obaluayeClanLimitTrigger() {
        return TriggerDefinitionBuilder.create("201070:salubri_limit")
                .name("Obaluaye: Burn If Controller Controls 4+ Salubri")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(ob -> {
                            UUID ctrlId = ob.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId == null) {
                                return;
                            }
                            long count = game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(game, v))
                                    .filter(v -> CardRequirements.hasClan("Salubri").test(game, v))
                                    .count();
                            if (count >= 4) {
                                ob.burn(Region.ASH_HEAP);
                            }
                        }));
    }

    static TriggerDefinitionBuilder smallpoxPoxCleanupOnStateCheckTrigger() {
        return TriggerDefinitionBuilder.create("201299:pox_cleanup_state_check")
                .name("Smallpox Griet: Burn Pox Counters When Not Ready")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> clearPoxCountersIfNoReadySmallpox(game));
    }

    static TriggerDefinitionBuilder smallpoxPoxCleanupOnLeaveReadyTrigger() {
        return TriggerDefinitionBuilder.create("201299:pox_cleanup_leave_ready")
                .name("Smallpox Griet: Burn Pox Counters When Leaving Ready")
                .onMinionLeaveReady()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> clearPoxCountersIfNoReadySmallpox(game));
    }

    private static void clearPoxCountersIfNoReadySmallpox(Game game) {
        boolean smallpoxReady = game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && "201299".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!smallpoxReady) {
            game.views()
                    .filter(v -> v.optionalInteger(VampireWave10IFactories.SMALLPOX_POX_COUNTERS, 0) > 0)
                    .toList()
                    .forEach(v -> v.set(VampireWave10IFactories.SMALLPOX_POX_COUNTERS, (String) null));
        }
    }

    static TriggerDefinitionBuilder solomonGreyEnterPlayPoolTrigger() {
        return TriggerDefinitionBuilder.create("200383:enter_play_burn_pool")
                .name("Dr. Solomon Grey: Burn 1 Pool on Entering Play")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .filter(v -> !v.optionalBoolean(VampireWave9BFactories.SOLOMON_ENTER_PLAY_PAID, false))
                        .ifPresent(sol -> {
                            sol.set(VampireWave9BFactories.SOLOMON_ENTER_PLAY_PAID, true);
                            UUID ctrlId = sol.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId != null) {
                                PlayerView ctrl = game.view().player(ctrlId);
                                if (ctrl != null) {
                                    StandardGameActions.payPool(game, ctrl, 1);
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder newBloodEnterPlayCircleTrigger() {
        return TriggerDefinitionBuilder.create("201052:enter_play_circle")
                .name("New Blood: Arm Circle Choice on Entering Play in Influence Phase")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.optionalBoolean(VampireWave13DFactories.NEW_BLOOD_ENTER_PLAY_HANDLED, false))
                        .ifPresent(nb -> {
                            if (game.view().phase() != Phase.INFLUENCE) {
                                return;
                            }
                            UUID activeId = game.view().activePlayerId();
                            if (activeId != null && activeId.equals(nb.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                nb.set(VampireWave13DFactories.NEW_BLOOD_ENTER_PLAY_HANDLED, true);
                                nb.set(VampireWave13DFactories.NEW_BLOOD_CIRCLE_PENDING, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder porphyrionEnterPlayTrigger() {
        return TriggerDefinitionBuilder.create("201129:enter_play_search_treaty")
                .name("Porphyrion: Arm Treaty of Laibach Search on Entering Play")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() || v.isAnyContested())
                        .filter(v -> !v.optionalBoolean(VampireWave13FFactories.PORPHYRION_ENTER_PLAY_HANDLED, false))
                        .ifPresent(p -> {
                            p.set(VampireWave13FFactories.PORPHYRION_ENTER_PLAY_HANDLED, true);
                            p.set(VampireWave13FFactories.PORPHYRION_SEARCH_READY, true);
                        }));
    }

    static TriggerDefinitionBuilder josephDiGiaccomoLocationUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200722:master_location_unlock")
                .name("Joseph DiGiaccomo: Unlock When Master Location Enters Play")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(joseph -> {
                            List<View> newMasterLocations = game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.optionalBoolean(VampireWave9BFactories.LOCATION_ENTERED_TRACKED, false))
                                    .filter(v -> v.optionalCard()
                                            .map(c -> c.isLocation() && "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                                            .orElse(false))
                                    .toList();
                            if (!newMasterLocations.isEmpty()) {
                                for (View loc : newMasterLocations) {
                                    loc.set(VampireWave9BFactories.LOCATION_ENTERED_TRACKED, true);
                                }
                                joseph.set(Attributes.LOCKED, false);
                            }
                        }));
    }

    static TriggerDefinitionBuilder paoloSardenzoWraithBloodTrigger() {
        return TriggerDefinitionBuilder.create("201092:wraith_enter_play_blood")
                .name("Paolo Sardenzo: Gain 1 Blood When Wraith Enters Play")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(paolo -> {
                            List<View> newWraiths = game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.optionalBoolean(VampireWave9DFactories.WRAITH_ENTERED_TRACKED, false))
                                    .filter(v -> {
                                        String sub = v.optionalString(Card.SUBTYPE)
                                                .or(() -> v.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                                                .orElse("");
                                        return "Wraith".equalsIgnoreCase(sub);
                                    })
                                    .toList();
                            if (!newWraiths.isEmpty()) {
                                for (View wraith : newWraiths) {
                                    wraith.set(VampireWave9DFactories.WRAITH_ENTERED_TRACKED, true);
                                }
                                StandardGameActions.gainBloodCapped(paolo, newWraiths.size());
                            }
                        }));
    }

    static TriggerDefinitionBuilder lynnThompsonNoHavenTrigger() {
        return TriggerDefinitionBuilder.create("200893:no_haven")
                .name("Lynn Thompson: Burn Attached Havens")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(lynn -> {
                            for (View att : List.copyOf(lynn.attachedViews())) {
                                if (att.isInPlay() && att.optionalCard()
                                        .map(c -> "Haven".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                        .orElse(false)) {
                                    lynn.detachView(att);
                                    att.burn(Region.ASH_HEAP);
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder johannMathesonForbiddenAttachmentsTrigger() {
        return TriggerDefinitionBuilder.create("200712:burn_forbidden_attachments")
                .name("Johann Matheson: Burn Ecstasy, The Jones, and XTC-Laced Blood")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(johann -> {
                            for (View att : List.copyOf(johann.attachedViews())) {
                                if (att.isInPlay() && att.optionalString(Attributes.CARD_ID)
                                        .map(JOHANN_FORBIDDEN_CARDS::contains)
                                        .orElse(false)) {
                                    johann.detachView(att);
                                    att.burn(Region.ASH_HEAP);
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder seterpenreEnterPlayTrigger() {
        return TriggerDefinitionBuilder.create("201269:enter_play_disciplines")
                .name("Seterpenre: Arm Master Discipline Search on Entering Play")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .filter(v -> !v.optionalBoolean(VampireWave9EFactories.SETERPENRE_ENTER_SEEN, false))
                        .ifPresent(seter -> {
                            seter.set(VampireWave9EFactories.SETERPENRE_ENTER_SEEN, true);
                            seter.set(VampireWave9EFactories.SETERPENRE_ENTER_PENDING, true);
                        }));
    }

    static TriggerDefinitionBuilder selaArchbishopTrigger() {
        return TriggerDefinitionBuilder.create("201259:archbishop_prey_bishops_burn")
                .name("Sela: Prey's Ready Bishops Burn 1 Blood on Becoming Archbishop")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> !v.optionalBoolean(VampireWave12CFactories.SELA_ARCHBISHOP_FIRED, false))
                        .filter(v -> CardRequirements.hasTitle(Title.ARCHBISHOP).test(game, v))
                        .ifPresent(sela -> {
                            sela.set(VampireWave12CFactories.SELA_ARCHBISHOP_FIRED, true);
                            PlayerView ctrl = sela.optionalId(Attributes.CONTROLLER)
                                    .map(game.view()::player)
                                    .orElse(null);
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            if (prey != null && !prey.isOusted()) {
                                game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> CardRequirements.isVampire().test(game, v))
                                        .filter(v -> CardRequirements.hasTitle(Title.BISHOP).test(game, v))
                                        .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .toList()
                                        .forEach(b -> StandardGameActions.payBlood(b, 1));
                            }
                        }));
    }

    static TriggerDefinitionBuilder lenaRoweNoTitleTrigger() {
        return TriggerDefinitionBuilder.create("200830:cannot_receive_title")
                .name("Lena Rowe: Cannot Receive Any Title")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .filter(v -> v.optionalString(Attributes.TITLE).isPresent())
                        .ifPresent(lena -> {
                            lena.set(Attributes.TITLE, (String) null);
                            lena.set(Attributes.CITY, (String) null);
                        }));
    }

    static TriggerDefinitionBuilder leandroLoseTransfersTrigger() {
        return TriggerDefinitionBuilder.create("200826:enforce_lose_transfers")
                .name("Leandro: Enforce Lose-All-Transfers Penalty in Influence Phase")
                .onStateCheck()
                .effect((game, trigger, context) -> {
                    if (game.view().phase() != Phase.INFLUENCE) {
                        return;
                    }
                    game.view().optionalId(Attributes.ACTIVE_PLAYER)
                            .map(game.view()::player)
                            .filter(p -> p.optionalBoolean(VampireWave12DFactories.LEANDRO_LOSE_TRANSFERS, false))
                            .ifPresent(p -> {
                                if (p.transfers() > 0) {
                                    p.set(Attributes.TRANSFERS, 0);
                                }
                                p.set(VampireWave12DFactories.LEANDRO_LOSE_TRANSFERS, (String) null);
                            });
                });
    }

    static TriggerDefinitionBuilder parmenidesEnterPlayControlTrigger() {
        return TriggerDefinitionBuilder.create("201095:enter_play_predator_control")
                .name("Parmenides: Predator Takes Control on Entering Play From Uncontrolled")
                .onStateCheck()
                .includeUncontrolled()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(parm -> {
                    Region r = parm.optionalEnum(Attributes.REGION, Region.class, null);
                    if (r == Region.UNCONTROLLED) {
                        parm.set(VampireWave12EFactories.PARMENIDES_WAS_UNCONTROLLED, true);
                    } else if (r == Region.READY
                            && parm.optionalBoolean(VampireWave12EFactories.PARMENIDES_WAS_UNCONTROLLED, false)) {
                        parm.set(VampireWave12EFactories.PARMENIDES_WAS_UNCONTROLLED, (String) null);
                        PlayerView owner = parm.ownerId() != null ? game.view().player(parm.ownerId()) : null;
                        PlayerView pred = owner != null ? owner.predator() : null;
                        if (pred != null && !pred.isOusted() && !pred.id().equals(owner.id())) {
                            parm.set(Attributes.CONTROLLER, pred.id());
                            parm.set(VampireWave12EFactories.PARMENIDES_RETURN_ON_UNLOCK, true);
                        }
                    }
                }));
    }

    static TriggerDefinitionBuilder toriLongwoodPostMinionLockTrigger() {
        return TriggerDefinitionBuilder.create("201383:post_minion_lock")
                .name("Tori Longwood: Lock After Minion Phase If Did Not Act")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(tori -> {
                            Phase curPhase = game.view().phase();
                            if (curPhase != Phase.INFLUENCE && curPhase != Phase.DISCARD) {
                                return;
                            }
                            UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                            if (activeId == null
                                    || !activeId.equals(tori.optionalId(Attributes.CONTROLLER).orElse(null))
                                    || tori.optionalBoolean(VampireWave12EFactories.TORI_ACTED_THIS_TURN, false)
                                    || tori.optionalBoolean(VampireWave12EFactories.TORI_POST_MINION_CHECKED, false)) {
                                return;
                            }
                            tori.set(Attributes.LOCKED, true);
                            tori.set(VampireWave12EFactories.TORI_POST_MINION_CHECKED, true);
                        }));
    }

    static TriggerDefinitionBuilder jackDawsonEnterReadyEquipTrigger() {
        return TriggerDefinitionBuilder.create("200653:enter_ready_arm_equip")
                .name("Jack Dawson: Arm Weapon Equip When Entering Ready From Uncontrolled")
                .onStateCheck()
                .includeUncontrolled()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(jack -> {
                    Region r = jack.optionalEnum(Attributes.REGION, Region.class, null);
                    if (r == Region.UNCONTROLLED) {
                        jack.set(VampireWave11GFactories.JACK_DAWSON_WAS_UNCONTROLLED, true);
                    } else if (r == Region.READY
                            && !jack.isContested()
                            && jack.optionalBoolean(VampireWave11GFactories.JACK_DAWSON_WAS_UNCONTROLLED, false)
                            && !jack.optionalBoolean(VampireWave11GFactories.JACK_DAWSON_EQUIP_HANDLED, false)) {
                        jack.set(VampireWave11GFactories.JACK_DAWSON_EQUIP_HANDLED, true);
                        jack.set(VampireWave11GFactories.JACK_DAWSON_EQUIP_READY, true);
                    }
                }));
    }

    static TriggerDefinitionBuilder jimmyDunnBurnOlderCopyTrigger() {
        return TriggerDefinitionBuilder.create("200705:burn_older_copy")
                .name("Jimmy Dunn: Burn Older Copy Instead of Contesting")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .ifPresent(jimmy -> {
                            int seq = jimmy.optionalInteger(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, 0);
                            if (seq == 0) {
                                seq = game.view().optionalInteger(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, 0) + 1;
                                game.view().set(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, seq);
                                jimmy.set(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, seq);
                            }
                            final int currentSeq = seq;
                            game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.id().equals(jimmy.id()))
                                    .filter(v -> "200705".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .filter(v -> {
                                        int otherSeq = v.optionalInteger(VampireWave11GFactories.JIMMY_DUNN_ENTER_SEQ, 0);
                                        return otherSeq > 0 && otherSeq < currentSeq;
                                    })
                                    .toList()
                                    .forEach(older -> older.burn(Region.ASH_HEAP));
                        }));
    }

    static TriggerDefinitionBuilder verbruchEnterPlayTrigger() {
        return TriggerDefinitionBuilder.create("201436:enter_play_tremere_search")
                .name("Verbruch: Arm Tremere Crypt Search on Entering Play")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .filter(v -> !v.optionalBoolean(VampireWave9EFactories.VERBRUCH_ENTER_SEEN, false))
                        .ifPresent(verbruch -> {
                            verbruch.set(VampireWave9EFactories.VERBRUCH_ENTER_SEEN, true);
                            verbruch.set(VampireWave9EFactories.VERBRUCH_ENTER_PENDING, true);
                        }));
    }

    static TriggerDefinitionBuilder hagarStoneStateCheckReleaseTrigger() {
        return TriggerDefinitionBuilder.create("200560:state_check_release_delayed")
                .name("Hagar Stone: Release Delayed Replacements When Locked, Contested, or Not Ready")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalBoolean(VampireWave9FFactories.HAGAR_DELAYED_DRAW, false))
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                || v.isContested()
                                || v.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(hagar -> {
                            hagar.set(VampireWave9FFactories.HAGAR_DELAYED_DRAW, (String) null);
                            hagar.optionalId(Attributes.CONTROLLER).ifPresent(ctrlId -> {
                                PlayerView ctrl = game.view().player(ctrlId);
                                if (ctrl != null) {
                                    ctrl.releaseDelayedHagarReplacements();
                                }
                                GameEventHandler.enqueueDrawToHandSize(game, ctrlId);
                            });
                        }));
    }

    static TriggerDefinitionBuilder juliusBurnInTorporTrigger() {
        return TriggerDefinitionBuilder.create("200737:burn_in_torpor")
                .name("Julius: Burn If in Torpor")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        .ifPresent(julius -> julius.burn(Region.ASH_HEAP)));
    }

    static TriggerDefinitionBuilder damaskenosTitleBurnMinistryTrigger() {
        return TriggerDefinitionBuilder.create("200310:title_burn_ministry")
                .name("Damaskenos: Burn Blood From Ready Ministry on Prince of Cairo or Malkavian Justicar")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> !v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                        .ifPresent(dam -> {
                            Title title = dam.enumValue(Attributes.TITLE, Title.class, null).value();
                            String city = dam.optionalString(Attributes.CITY).orElse("");
                            if (title == Title.PRINCE
                                    && "Cairo".equalsIgnoreCase(city.trim())
                                    && !dam.optionalBoolean(VampireWave11FFactories.DAMASKENOS_PRINCE_CAIRO_FIRED, false)) {
                                dam.set(VampireWave11FFactories.DAMASKENOS_PRINCE_CAIRO_FIRED, true);
                                burnBloodFromReadyMinistry(game, 1);
                            }
                            if (title == Title.JUSTICAR
                                    && CardRequirements.hasClan("Malkavian").test(game, dam)
                                    && !dam.optionalBoolean(VampireWave11FFactories.DAMASKENOS_JUSTICAR_FIRED, false)) {
                                dam.set(VampireWave11FFactories.DAMASKENOS_JUSTICAR_FIRED, true);
                                burnBloodFromReadyMinistry(game, 2);
                            }
                        }));
    }

    private static void burnBloodFromReadyMinistry(Game game, int amount) {
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Ministry").test(game, v))
                .toList()
                .forEach(min -> {
                    int burn = Math.min(amount, min.optionalInteger(Attributes.BLOOD, 0));
                    if (burn > 0) {
                        StandardGameActions.payBlood(min, burn);
                    }
                });
    }
}
