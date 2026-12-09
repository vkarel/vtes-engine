package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave10AFactories;
import net.vekn.vtes.effects.VampireWave10BFactories;
import net.vekn.vtes.effects.VampireWave10CFactories;
import net.vekn.vtes.effects.VampireWave10DFactories;
import net.vekn.vtes.effects.VampireWave10EFactories;
import net.vekn.vtes.effects.VampireWave10FFactories;
import net.vekn.vtes.effects.VampireWave10GFactories;
import net.vekn.vtes.effects.VampireWave10HFactories;
import net.vekn.vtes.effects.VampireWave10IFactories;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Vampire crypt cards of Group 3.
 */
final class StandardCardsVampiresGroup3 {

    private StandardCardsVampiresGroup3() {
    }

    static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200012")
                .name("Adelaide Davis (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dem obf"));

        // Aeron (200017): close-range +1 environmental damage on strike resolution + once/combat burn 1 blood for press
        add(cards, CardBuilder.create("200017")
                .name("Aeron (G3)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("London")
                .disciplines("aus pro ANI OBF POT")
                .combatEffect(VampireWave10AFactories.aeronCombatEffect()));

        // Alan Sovereign (ADV) (200041): equip pool cost from controlled investments; MERGED master phase move 1 counter from any investment to pool
        add(cards, CardBuilder.create("200041")
                .name("Alan Sovereign (G3 ADV)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("for pre AUS DOM")
                .advanced()
                .providedGameAction(VampireWave10HFactories.alanAdvEquipFromInvestment())
                .providedGameAction(VampireWave10HFactories.alanAdvMergedMasterWithdraw()));

        // Alan Sovereign (200040): +1 counter on played investment cards (via VampireSpecialRules)
        add(cards, CardBuilder.create("200040")
                .name("Alan Sovereign (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("for pre AUS DOM"));

        // Alejandro Aguirre (200044): lock before range in outside combat for 1 unpreventable damage each
        add(cards, CardBuilder.create("200044")
                .name("Alejandro Aguirre (G3)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("ani aus dom tha")
                .providedGameAction(VampireWave10AFactories.alejandroPreRangeDamage()));

        // Alfred Benezri (ADV) (200052): lock before range to end combat between two other Sabbat vampires; MERGED Archbishop + polling vote
        add(cards, CardBuilder.create("200052")
                .name("Alfred Benezri (G3 ADV)")
                .type("Vampire")
                .clan("Pander")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("aus dom PRE THA")
                .advanced()
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.ARCHBISHOP, "Alfred Benezri (MERGED: Archbishop of Montreal)"))
                .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                        "Montreal", "Alfred Benezri (MERGED: Archbishop of Montreal)"))
                .providedGameAction(VampireWave10AFactories.alfredAdvEndSabbatCombat())
                .providedGameAction(VampireWave10AFactories.alfredAdvMergedPollingVote()));

        // Alfred Benezri (200051): -1 strength in combat with an ally
        add(cards, CardBuilder.create("200051")
                .name("Alfred Benezri (G3)")
                .type("Vampire")
                .clan("Pander")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("aus dom PRE THA")
                .attributeEffect(VampireWave10AFactories.alfredAllyStrengthPenalty()));

        add(cards, CardBuilder.create("200053")
                .name("Ali Kar (G3)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(3)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf qui")
                .bloodCursed());

        add(cards, CardBuilder.create("200056")
                .name("Allison Maller (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot pre"));

        // Allonzo Montoya (200057): +1 stealth on [ser] actions; cannot block undirected actions via VampireSpecialRules
        add(cards, CardBuilder.create("200057")
                .name("Allonzo Montoya (G3)")
                .type("Vampire")
                .clan("Abomination")
                .capacity(6)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus OBF SER")
                .scarce()
                .sterile());

        add(cards, CardBuilder.create("200058")
                .name("Almiro Suarez (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(2)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus"));

        // Alonzo Guillen (200061): unlock/discard phase burn The Edge to look at another Methuselah's hand
        add(cards, CardBuilder.create("200061")
                .name("Alonzo Guillen (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ani for pot OBF")
                .providedGameAction(VampireWave10AFactories.alonzoBurnEdgeLookAtHand()));

        // Amelia, The Blood Red Tears (200072): after combat, opposing minion burns 1 blood/life via VampireSpecialRules
        add(cards, CardBuilder.create("200072")
                .name("Amelia, The Blood Red Tears (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obf POT"));

        add(cards, CardBuilder.create("200075")
                .name("Ana Rita Monta\u00f1a (G3)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus dom obf VIC"));

        // Anastasz di Zagreb (200078): -1 vote if another Justicar ready via VampireSpecialRules; ranged steal 1 blood strike
        add(cards, CardBuilder.create("200078")
                .name("Anastasz di Zagreb (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("ani cel dom AUS THA")
                .combatEffect(VampireWave10AFactories.anastaszRangedStealStrike()));

        // Angelo (200094): wildcard Blood Brother circle; D action burn location; cannot have/use retainers (via VampireSpecialRules)
        add(cards, CardBuilder.create("200094")
                .name("Angelo (G3)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(7)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot vic CEL FOR SAN")
                .redList()
                .sterile()
                .gameAction(VampireWave10HFactories.angeloBurnLocationAction()));

        // Annabelle Triabell (200103): +1 stealth action (1 blood) giving Toreador +1 bleed this turn and unlocking on success
        add(cards, CardBuilder.create("200103")
                .name("Annabelle Triabell (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom for AUS CEL PRE")
                .gameAction(VampireWave10AFactories.annabelleToreadorBleedAction()));

        add(cards, CardBuilder.create("200110")
                .name("Antoinette, She Who Watches (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel obf AUS PRE"));

        // Antonino (200115): +1 stealth on undirected actions via VampireSpecialRules
        add(cards, CardBuilder.create("200115")
                .name("Antonino (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani pre pro FOR"));

        // Antonio Veradas (200118): +1 stealth equipping weapon via VampireSpecialRules; discard phase burn 1 blood to unlock
        add(cards, CardBuilder.create("200118")
                .name("Antonio Veradas (G3)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obf CEL POT PRE")
                .providedGameAction(VampireWave10AFactories.antonioDiscardUnlock()));

        // Ardan Lane (200128): steals +1 additional blood on [tha] blood-stealing strikes (via VampireSpecialRules)
        add(cards, CardBuilder.create("200128")
                .name("Ardan Lane (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom obf pre AUS THA"));

        // Aristotle de Laurent (200137): while ready, each Methuselah gets +1 hand size (via VampireSpecialRules); +1 stealth
        add(cards, CardBuilder.create("200137")
                .name("Aristotle de Laurent (G3)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("pot AUS DEM OBF PRE")
                .stealth(1));

        add(cards, CardBuilder.create("200139")
                .name("Arnold Simpson (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(2)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("pot"));

        add(cards, CardBuilder.create("200165")
                .name("Banjoko (G3)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("obt pot DOM")
                .blackHand()
                .seraph());

        // Barbaro Lucchese (200166): +1 stealth change clan; +1 stealth D taint counter -> infernal at 2
        add(cards, CardBuilder.create("200166")
                .name("Barbaro Lucchese (G3)")
                .type("Vampire")
                .clan("Baali")
                .capacity(5)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("dai obf pre tha")
                .infernal()
                .gameAction(VampireWave10AFactories.barbaroChangeClanAction())
                .gameAction(VampireWave10AFactories.barbaroTaintAction()));

        // Barth (200171): prey/predator cap <= 3 vampires get -1 stealth while Barth is ready & unlocked via VampireSpecialRules
        add(cards, CardBuilder.create("200171")
                .name("Barth (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel PRE"));

        // Beckett (ADV) (200184): +X hand size per Gehenna card in play via VampireSpecialRules; leave ready -> discard hand
        add(cards, CardBuilder.create("200184")
                .name("Beckett (G3 ADV)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel tha ANI FOR PRO")
                .advanced()
                .trigger(VampireWave10AFactories.beckettAdvLeaveReadyTrigger()));

        add(cards, CardBuilder.create("200183")
                .name("Beckett (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel ANI FOR PRO")
                .gameAction(GameActionDefinitionBuilder.create("200183:draw_three")
                        .name("Beckett: Draw 3 Cards and Discard Down to Hand Size")
                        .action(ActionDefinition.builder("200183:draw_three")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(player -> {
                                    int toDraw = Math.min(3, player.library().size());
                                    if (toDraw > 0) {
                                        List<CardView> drawn = List.copyOf(player.library().subList(0, toDraw));
                                        int nextHandIdx = player.hand().size();
                                        for (CardView card : drawn) {
                                            card.moveTo(Region.HAND);
                                            card.set(Attributes.INDEX, nextHandIdx++);
                                        }
                                        List<CardView> remaining = player.library().stream()
                                                .filter(c -> !drawn.contains(c))
                                                .toList();
                                        for (int i = 0; i < remaining.size(); i++) {
                                            remaining.get(i).set(Attributes.INDEX, i);
                                        }
                                        player.reconcile();
                                    }
                                    if (player.hand().size() > player.handSize()) {
                                        player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                        if (game.view().currentGameAction().isEmpty()) {
                                            game.view().newGameAction(net.vekn.vtes.messages.ChooseGameAction.builder()
                                                    .gameId(game.id())
                                                    .playerId(player.id())
                                                    .actionId(StandardGameActions.FRAGMENT_DISCARD)
                                                    .subjectId(player.id())
                                                    .build());
                                        }
                                    }
                                })))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())));

        // Blackhorse Tanner (200204): once/turn place just-drawn card on bottom of library & draw a new card
        add(cards, CardBuilder.create("200204")
                .name("Blackhorse Tanner (G3)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("AUS DOM FOR")
                .blackHand()
                .providedGameAction(VampireWave10IFactories.blackhorseBottomRedraw()));

        add(cards, CardBuilder.create("200211")
                .name("Bobby Lemon (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(4)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("pro ANI"));

        // Boss Callihan (ADV) (200213): Anarch; -1 intercept vs Sabbat via VampireSpecialRules; MERGED Baron of New York
        add(cards, CardBuilder.create("200213")
                .name("Boss Callihan (G3 ADV)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(3)
                .sect(Sect.ANARCH)
                .disciplines("dom for pro PRE")
                .advanced()
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.BARON, "Boss Callihan (MERGED: Baron of New York)"))
                .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                        "New York", "Boss Callihan (MERGED: Baron of New York)")));

        // Boss Callihan (200212): cannot rescue other vampires from torpor via VampireSpecialRules
        add(cards, CardBuilder.create("200212")
                .name("Boss Callihan (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for pro PRE"));

        add(cards, CardBuilder.create("200214")
                .name("Bothwell (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani for"));

        // Brunhilde (ADV) (200224): Go Anarch costs 0 blood for controlled vampires; MERGED D enter combat with non-Anarch
        add(cards, CardBuilder.create("200224")
                .name("Brunhilde (G3 ADV)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(3)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Stockholm")
                .disciplines("pre ANI FOR PRO")
                .advanced()
                .costModifier(VampireWave10BFactories.brunhildeGoAnarchCostModifier())
                .gameAction(VampireWave10BFactories.brunhildeMergedEnterCombat()));

        // Brunhilde (200223): +1 bleed vs Methuselah controlling a ready Ventrue (via VampireSpecialRules); +1 strength
        add(cards, CardBuilder.create("200223")
                .name("Brunhilde (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre ANI FOR PRO")
                .strength(2));

        // Carna, The Princess Witch (200248): unlock phase burn one of her retainers for +2 blood; +1 intercept
        add(cards, CardBuilder.create("200248")
                .name("Carna, The Princess Witch (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("AUS DOM THA")
                .intercept(1)
                .providedGameAction(VampireWave10EFactories.carnaBurnRetainerUnlock()));

        // Casino Reeds (200252): transfer up to 3 blood to younger uncontrolled Nosferatu; +1 ranged strike damage via VampireSpecialRules
        add(cards, CardBuilder.create("200252")
                .name("Casino Reeds (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Seattle")
                .disciplines("cel dem ANI OBF POT")
                .gameAction(VampireWave10AFactories.casinoTransferBloodAction()));

        // Castiel (200255): before range without melee weapon, equip melee weapon from hand
        add(cards, CardBuilder.create("200255")
                .name("Castiel (G3)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("for AUS VAL")
                .providedGameAction(VampireWave10HFactories.castielCombatEquipMelee()));

        add(cards, CardBuilder.create("200256")
                .name("Catherine du Bois (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("for obf pre DOM"));

        add(cards, CardBuilder.create("200266")
                .name("Charice Fontaigne (G3)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("for pot AUS DOM"));

        // Christopher Houghton (200274): once/combat burn 1 blood before range for first strike; unlock mark minion for +2 intercept
        add(cards, CardBuilder.create("200274")
                .name("Christopher Houghton (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("pot AUS CEL DOM PRE PRO")
                .gameAction(VampireWave10AFactories.christopherFirstStrikeAbility())
                .providedGameAction(VampireWave10AFactories.christopherUnlockMarkMinion()));

        add(cards, CardBuilder.create("200276")
                .name("Clarissa Steinburgen (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obf"));

        // Cock Robin (200284): once/turn unlocks after successful [ani] action (via VampireSpecialRules); +1 strength
        add(cards, CardBuilder.create("200284")
                .name("Cock Robin (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("aus for ANI OBF POT")
                .strength(2));

        add(cards, CardBuilder.create("200285")
                .name("Cohn Rose (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom pre THA"));

        add(cards, CardBuilder.create("200299")
                .name("Creamy Jade (G3)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus cel vic PRE"));

        // Cristos Mantigo (200302): +1 stealth search library for equipment to hand, discard down to hand size, shuffle
        add(cards, CardBuilder.create("200302")
                .name("Cristos Mantigo (G3)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus cel dom obf pre")
                .gameAction(VampireWave10AFactories.cristosSearchEquipmentAction()));

        // Danielle Diron (ADV) (200317): polling burn 1 blood for +1 vote once/referendum; MERGED Baron of Berlin
        add(cards, CardBuilder.create("200317")
                .name("Danielle Diron (G3 ADV)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(3)
                .sect(Sect.ANARCH)
                .disciplines("aus cel chi for ANI PRO")
                .advanced()
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.BARON, "Danielle Diron (MERGED: Baron of Berlin)"))
                .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                        "Berlin", "Danielle Diron (MERGED: Baron of Berlin)"))
                .providedGameAction(VampireWave10AFactories.danielleAdvPollingVote()));

        // Danielle Diron (200316): 1 vote (titled); unlock phase at 0 blood -> +2 blood via VampireSpecialRules
        add(cards, CardBuilder.create("200316")
                .name("Danielle Diron (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("chi for ANI PRO"));

        add(cards, CardBuilder.create("200324")
                .name("Darva Felispa (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ani pot"));

        add(cards, CardBuilder.create("200326")
                .name("David Morgan, The Scourge (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus pot")
                .attributeEffect(StandardCardsVampiresGroup6.intDeltaEffect(
                        Attributes.INTERCEPT,
                        1,
                        "David Morgan, The Scourge",
                        host -> host.isInPlay()
                                && !host.isContested()
                                && host.game() != null
                                && host.game().view().currentAction()
                                        .flatMap(ActionView::actingMinion)
                                        .filter(actor -> isVampire().test(host.game(), actor)
                                                && actor.integerValue(Attributes.CAPACITY, 0).value() <= 2)
                                        .isPresent())));

        add(cards, CardBuilder.create("200329")
                .name("Dela Eden (G3)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.LAIBON)
                .disciplines("cel dom AUS FOR VAL")
                .strength(2));

        // Delizbieta of the Dark Eyes (200332): +1 intercept on actions directed at controlled Ravnos via VampireSpecialRules
        add(cards, CardBuilder.create("200332")
                .name("Delizbieta of the Dark Eyes (G3)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(7)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("ANI CHI FOR PRE"));

        add(cards, CardBuilder.create("200342")
                .name("Diana Vick (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom pre"));

        // Doctor Streck (200351): after successful bleed, target Methuselah discards 1 card at random via VampireSpecialRules
        add(cards, CardBuilder.create("200351")
                .name("Doctor Streck (G3)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus pot CEL OBF PRE"));

        add(cards, CardBuilder.create("200373")
                .name("Dr. Allan Woodstock (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus for PRO"));

        add(cards, CardBuilder.create("200374")
                .name("Dr. Douglas Netchurch (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dem dom AUS OBF"));

        // Dr. Julius Sutphen (ADV) (200379): Sabbat; directed action burn 1 blood for +1 stealth; MERGED Archbishop + +1 strength vs Camarilla
        add(cards, CardBuilder.create("200379")
                .name("Dr. Julius Sutphen (G3 ADV)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("dom obt POT")
                .advanced()
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.ARCHBISHOP, "Dr. Julius Sutphen (MERGED: Archbishop of Atlanta)"))
                .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                        "Atlanta", "Dr. Julius Sutphen (MERGED: Archbishop of Atlanta)"))
                .attributeEffect(VampireWave10BFactories.juliusAdvMergedCamarillaStrength())
                .providedGameAction(VampireWave10BFactories.juliusAdvBurnBloodForStealth()));

        // Dr. Julius Sutphen (200378): younger vampires must burn 1 blood to attempt to block via VampireSpecialRules
        add(cards, CardBuilder.create("200378")
                .name("Dr. Julius Sutphen (G3)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("dom obt POT"));

        add(cards, CardBuilder.create("200396")
                .name("Earl (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for pot"));

        add(cards, CardBuilder.create("200400")
                .name("Eddie Gaines (G3)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dem pot")
                .attributeEffect(Attributes.SKIP_UNLOCK_AFTER_HUNT, 1));

        // Edith Blount (200401): if Enid Blount is ready & controlled, 1 optional maneuver + 1 optional press each combat
        add(cards, CardBuilder.create("200401")
                .name("Edith Blount (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel pot vic")
                .combatEffect(VampireWave10BFactories.edithBlountCombatGrants()));

        // Edward Neally (200402): master action for +1 EOT hand size; +1 stealth D action (1 blood) to look at prey's hand
        add(cards, CardBuilder.create("200402")
                .name("Edward Neally (G3)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus pre DOM FOR")
                .providedGameAction(VampireWave10BFactories.edwardNeallyMasterHandSize())
                .gameAction(VampireWave10BFactories.edwardNeallyLookPreyHand()));

        // Edward Vignes (200403): burn [dom] card from hand to cause directed action at Edward to fail
        add(cards, CardBuilder.create("200403")
                .name("Edward Vignes (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("for DOM PRE")
                .providedGameAction(VampireWave10BFactories.edwardVignesBurnDomToFailAction()));

        add(cards, CardBuilder.create("200406")
                .name("Ehrich Weiss (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom tha"));

        add(cards, CardBuilder.create("200407")
                .name("Elena Gutierrez (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom pre"));

        add(cards, CardBuilder.create("200408")
                .name("Elena Mendoza Vasquez (G3)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("dom obt AUS THA"));

        // Elizabeth Dimitros (200414): Hesha Ruhadze cannot block Elizabeth via VampireSpecialRules
        add(cards, CardBuilder.create("200414")
                .name("Elizabeth Dimitros (G3)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf SER"));

        add(cards, CardBuilder.create("200415")
                .name("Elizabeth Westcott (G3)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("ani cel vic AUS"));

        // Ellison Humboldt (200417): Princes cannot block (via VampireSpecialRules); once/referendum burn 1 blood to force ready Prince's votes/ballots
        add(cards, CardBuilder.create("200417")
                .name("Ellison Humboldt (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pro ANI OBF POT PRE")
                .providedGameAction(VampireWave10HFactories.ellisonForcePrinceVotes()));

        add(cards, CardBuilder.create("200418")
                .name("Ember Wright (G3)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(3)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus dom"));
    }

    static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200420")
                .name("Emerson Wilkershire III (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(2)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("pre"));

        add(cards, CardBuilder.create("200422")
                .name("Enam (G3)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Cordoba")
                .disciplines("cel obf pre QUI")
                .bloodCursed());

        // Enid Blount (200423): if Edith Blount is ready & controlled, Edith may burn 1 blood for +1 stealth
        add(cards, CardBuilder.create("200423")
                .name("Enid Blount (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom pre vic")
                .providedGameAction(VampireWave10BFactories.enidBlountEdithStealth()));

        // Erebus (200428): Wraith allies and retainers cost 1 fewer blood or pool
        add(cards, CardBuilder.create("200428")
                .name("Erebus (G3)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(7)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("dem AUS FOR NEC")
                .costModifier(VampireWave10BFactories.erebusWraithDiscount()));

        // Erichtho (200431): Mage allies and retainers cost 1 fewer blood or pool
        add(cards, CardBuilder.create("200431")
                .name("Erichtho (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf AUS DOM THA")
                .costModifier(VampireWave10BFactories.erichthoMageDiscount()));

        // Erlik (200434): as enters play, distribute up to 5 blood to uncontrolled Harbingers of Skulls; +1 bleed; +1 hand size (via VampireSpecialRules)
        add(cards, CardBuilder.create("200434")
                .name("Erlik (G3)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(10)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("AUS CEL FOR NEC THN")
                .bleed(2)
                .providedGameAction(VampireWave10HFactories.erlikEnterPlayDistribute()));

        // Esau (200436): when declaring bleed, burn 1 blood to flip a coin (heads -> +1 bleed); +1 bleed
        add(cards, CardBuilder.create("200436")
                .name("Esau (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS DEM DOM OBF PRE")
                .bleed(2)
                .providedGameAction(VampireWave10FFactories.esauCoinFlipBleed()));

        add(cards, CardBuilder.create("200442")
                .name("Eugenio Estevez (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for AUS THA"));

        add(cards, CardBuilder.create("200444")
                .name("Evan Klein (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dem pre OBF"));

        // Eze, The Demon Prince (200448): +1 vote + once/turn mandatory unlock after non-hunt action via VampireSpecialRules
        add(cards, CardBuilder.create("200448")
                .name("Eze, The Demon Prince (G3)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(11)
                .group(3)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("aus ANI NEC POT PRE THA"));

        add(cards, CardBuilder.create("200449")
                .name("Ezekiel, Lord of Montreal (G3)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("obf pot PRE SER")
                .blackHand());

        // Falhu Shibaba (200456): any Laibon may take a D action (1 blood) to lock Falhu and skip next unlock
        add(cards, CardBuilder.create("200456")
                .name("Falhu Shibaba (G3)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(8)
                .group(3)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("ani CEL CHI FOR PRE")
                .providedGameAction(VampireWave10BFactories.falhuShibabaLockAction()));

        // Feo Ramos (200462): during controller's unlock phase, older opponent Sabbat vampire can burn 1 blood to lock Feo
        add(cards, CardBuilder.create("200462")
                .name("Feo Ramos (G3)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus")
                .providedGameAction(VampireWave10BFactories.feoRamosOpponentLock()));

        // Fleurdumal (200470): if blocked, burn 1 blood before combat for opposing controller open hand
        add(cards, CardBuilder.create("200470")
                .name("Fleurdumal (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Miami")
                .disciplines("cel tha AUS DEM PRE")
                .providedGameAction(VampireWave10HFactories.fleurdumalOpenHand()));

        // Gemini (200499): during unlock phase, move 1 blood from prey's uncontrolled minion to prey's pool
        add(cards, CardBuilder.create("200499")
                .name("Gemini (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obt pot OBF")
                .providedGameAction(VampireWave10BFactories.geminiUnlockMoveBloodToPool()));

        // General Perfidio Díos (200500): burn 1 blood to unlock and attempt to block action directed at controlled location
        add(cards, CardBuilder.create("200500")
                .name("General Perfidio D\u00edos (G3)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("dem obf AUS")
                .providedGameAction(VampireWave10GFactories.perfidioUnlockToBlockLocation()));

        // Gengis (ADV) (200503): blocked by titled vampire -> skips next unlock via VampireSpecialRules; MERGED +1 level aus & cel
        add(cards, CardBuilder.create("200503")
                .name("Gengis (G3 ADV)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(3)
                .sect(Sect.ANARCH)
                .disciplines("aus cel pot")
                .advanced()
                .attributeEffect(VampireWave10BFactories.mergedDisciplineLevelUpEffect(
                        Disciplines.AUSPEX, "Gengis (MERGED: +1 Auspex)"))
                .attributeEffect(VampireWave10BFactories.mergedDisciplineLevelUpEffect(
                        Disciplines.CELERITY, "Gengis (MERGED: +1 Celerity)")));

        add(cards, CardBuilder.create("200502")
                .name("Gengis (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel pot")
                .providedGameAction(GameActionDefinitionBuilder.create("200502:take_control")
                        .name("Gengis: Unlock and Take Control Until End of Turn")
                        .action(ActionDefinition.builder("200502:take_control")
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(g -> g.isInPlay() && !g.isContested())
                                        .ifPresent(gengis -> {
                                            UUID prevCtrlId = gengis.optionalId(Attributes.CONTROLLER).orElse(null);
                                            UUID newCtrlId = action.actingPlayerId();
                                            gengis.set(Attributes.LOCKED, false);
                                            if (prevCtrlId != null && !prevCtrlId.equals(newCtrlId)) {
                                                if (gengis.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).isEmpty()) {
                                                    gengis.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, prevCtrlId);
                                                }
                                                gengis.set(Attributes.CONTROLLER, newCtrlId);
                                                game.checkContest(gengis);
                                                game.view().player(prevCtrlId).reconcile();
                                                game.view().player(newCtrlId).reconcile();
                                            }
                                            gengis.reconcile();
                                        })))
                        .assignable(vampireOfClan("Brujah"))
                        .usable((game, provider, subject) -> game != null
                                && provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && isReady().test(game, provider)
                                && isReadyAndUnlocked().test(game, subject)
                                && !subject.controllerId().equals(provider.controllerId()))));

        // Genina, The Red Poet (200504): Blood Hunt -> torpor instead of burn; +1 stealth on diablerie & undirected (via VampireSpecialRules)
        add(cards, CardBuilder.create("200504")
                .name("Genina, The Red Poet (G3)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus cel for CHI OBF THN")
                .redList());

        add(cards, CardBuilder.create("200510")
                .name("Gerard Rafin (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ani for OBF POT")
                .providedGameAction(GameActionDefinitionBuilder.create("200510:look_prey_hand")
                        .name("Gerard Rafin: Look at Random Card from Prey's Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> game != null
                                && provider != null
                                && isReady().test(game, provider)
                                && !provider.isContested()
                                && subject instanceof PlayerView player
                                && provider.controllerId().equals(player.id())
                                && game.view().phase() == Phase.UNLOCK
                                && player.id().equals(game.view().activePlayerId())
                                && !provider.isUsedThisTurn("200510:look")
                                && player.prey() != null
                                && !player.prey().hand().isEmpty())
                        .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                            if (!(actionView.controller() instanceof PlayerView player) || player.prey() == null) {
                                return;
                            }
                            List<CardView> preyHand = player.prey().hand();
                            if (preyHand.isEmpty()) {
                                return;
                            }
                            CardView chosen = preyHand.get(
                                    ThreadLocalRandom.current().nextInt(preyHand.size()));
                            provider.markUsedThisTurn("200510:look");
                            provider.set(Attributes.LAST_REVEALED_CARD, chosen.id());
                            String cardName = chosen.optionalCard().map(Card::name).orElse("card");
                            game.view().appendCurrentActionLogDetail(
                                    "Gerard Rafin looks at " + cardName + " in prey's hand");
                        }))));

        add(cards, CardBuilder.create("200526")
                .name("Glycon (G3)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel for OBF POT SER")
                .gameAction(VampireAbilityFactories.enterCombatAction(
                        "200526", "Glycon: Enter Combat with Locked Minion", 0, 0,
                        (actor, target) -> isMinion().test(actor.game(), target)
                                && isLocked().test(actor.game(), target))));

        // Gracis Nostinus (200532): younger vampire failing to block locks at end of action (via VampireSpecialRules)
        add(cards, CardBuilder.create("200532")
                .name("Gracis Nostinus (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus for DOM PRE"));

        add(cards, CardBuilder.create("200552")
                .name("Gustavo Morales (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(4)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani cel for"));

        // Hanna Redmonds (200564): older opposing vampire gets 1 optional maneuver or press on round 1
        add(cards, CardBuilder.create("200564")
                .name("Hanna Redmonds (G3)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(2)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("obf tha")
                .combatEffect(VampireWave10GFactories.hannaOpponentRound1Grant()));

        // Harry Reese (200574): +1 damage on damage-dealing strikes vs non-mortal allies (via VampireSpecialRules)
        add(cards, CardBuilder.create("200574")
                .name("Harry Reese (G3)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel obf FOR PRO"));

        // Hartmut Stover (200575): vampires voting against his referendum burn 1 blood (via VampireSpecialRules); discard phase burn Edge for +1 pool
        add(cards, CardBuilder.create("200575")
                .name("Hartmut Stover (G3)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(10)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Berlin")
                .disciplines("dom for CEL OBF PRO")
                .providedGameAction(VampireWave10HFactories.hartmutDiscardEdgeForPool()));

        // Helena (ADV) (200587): no blood cost for [aus]/[dom] reactions; MERGED immune to demon damage & +1 level [dai]/[obt]
        add(cards, CardBuilder.create("200587")
                .name("Helena (G3 ADV)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("dai obf pre tha AUS CEL DOM")
                .advanced()
                .infernal()
                .costModifier(VampireWave10HFactories.helenaAdvFreeAusDomReactions())
                .attributeEffect(VampireWave10HFactories.helenaAdvMergedDisciplinePlusOne(
                        Disciplines.DAIMOINON, "Helena (ADV) [MERGED: +1 Daimoinon]"))
                .attributeEffect(VampireWave10HFactories.helenaAdvMergedDisciplinePlusOne(
                        Disciplines.OBTENEBRATION, "Helena (ADV) [MERGED: +1 Obtenebration]")));

        // Helena (200586): locked & ready burn 1 blood to wake for blocking / [aus] reactions; +1 bleed
        add(cards, CardBuilder.create("200586")
                .name("Helena (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("obf pre tha AUS CEL DOM")
                .bleed(2)
                .gameAction(VampireWave10HFactories.helenaWakeForAus()));

        // Henri Lavenant (200589): +1 hand size while in combat via VampireSpecialRules
        add(cards, CardBuilder.create("200589")
                .name("Henri Lavenant (G3)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("pot qui DOM OBT")
                .blackHand());

        // Henry Taylor (200590): after action resolution, move a combat card Henry played from ash heap to top of library
        add(cards, CardBuilder.create("200590")
                .name("Henry Taylor (G3)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel pre pro POT")
                .providedGameAction(VampireWave10IFactories.henryRecoverCombatCard()));

        add(cards, CardBuilder.create("200595")
                .name("Hester Reed (G3)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(3)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("obt pot"));

        // Horatio Ballard (200604): if untitled Camarilla, +1 stealth political action to become Prince of Chicago
        add(cards, CardBuilder.create("200604")
                .name("Horatio Ballard (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus DOM FOR PRE")
                .gameAction(VampireWave10BFactories.horatioBecomePrinceOfChicago()));

        add(cards, CardBuilder.create("200606")
                .name("Horrock (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("vic ANI PRO")
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200606", "pro", false)));

        add(cards, CardBuilder.create("200608")
                .name("Hrothulf (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom pot pro CEL FOR PRE")
                .gameAction(GameActionDefinitionBuilder.create("200608:enter_combat")
                        .name("Hrothulf: Burn the Edge to Enter Combat")
                        .action(ActionDefinition.builder("200608:enter_combat")
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    PlayerView actorPlayer = action.actingPlayer().orElse(null);
                                    if (actorPlayer == null || !controlsEdge().test(game, actorPlayer)) {
                                        game.view().appendCurrentActionLogDetail(
                                                "Hrothulf's action fizzles (controller no longer has the Edge)");
                                        return;
                                    }
                                    game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .assignable(isVampire())
                        .usable((game, subject) -> game != null
                                && subject != null
                                && !subject.isContested()
                                && isReadyAndUnlocked().test(game, subject)
                                && controlsEdge().test(game, game.view().player(subject.controllerId()))
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && isMinion().test(game, v)
                                        && isReady().test(game, v)
                                        && !subject.controllerId().equals(v.controllerId())))
                        .argumentValidator(Attributes.TARGET_MINION,
                                (actionView, valueStr) -> StandardGameActions
                                        .minionTargetValidator(isReady())
                                        .test(actionView, valueStr)
                                        && !actionView.controllerId().equals(
                                                actionView.game()
                                                        .getView(UUID.fromString(valueStr.trim()))
                                                        .controllerId()))));

        // Ignazio Giovanni (200624): D enter combat with predator/prey vampire (cap <= 6); +1 strength
        add(cards, CardBuilder.create("200624")
                .name("Ignazio Giovanni (G3)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(9)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf DOM FOR NEC POT")
                .strength(2)
                .gameAction(VampireWave10FFactories.ignazioEnterCombatAction()));

        // Ilyana Ravidovich (200629): +2 controller votes on Blood Hunt on Ilyana (via VampireSpecialRules); once/action burn 1 blood for +1 intercept
        add(cards, CardBuilder.create("200629")
                .name("Ilyana Ravidovich (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom for pre")
                .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                        "200629", "Ilyana Ravidovich", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200633")
                .name("Ingram Frizer (G3)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("ani pot AUS OBF")
                .blackHand());

        // Ira Rivers (200639): +1 intercept vs political actions (via VampireSpecialRules); on playing [aus] card, draw 1 extra card & discard down
        add(cards, CardBuilder.create("200639")
                .name("Ira Rivers (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Dallas")
                .disciplines("ani pre AUS CEL")
                .providedGameAction(VampireWave10HFactories.iraAusExtraDraw()));

        // J. Oswald "Ozzy" Hyde-White (200651): unlock d6 (1-2: +1 stealth; 5-6: -1 bleed & +1 strength)
        add(cards, CardBuilder.create("200651")
                .name("J. Oswald \"Ozzy\" Hyde-White (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom pre AUS FOR OBF")
                .attributeEffect(VampireWave10CFactories.ozzyRollStrengthBonus()));

        // Jacob, The Glitch (200661): +4 capacity while controlled; predator master action + discard master -> redraw hand
        add(cards, CardBuilder.create("200661")
                .name("Jacob, The Glitch (G3)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(2)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("THA")
                .attributeEffect(VampireWave10CFactories.jacobControlledCapacityBonus())
                .providedGameAction(VampireWave10CFactories.jacobPredatorHandWipe()));

        // Jalan-Aajav (200667): once/round burn 1 blood to treat agg damage as normal; 1 optional press each combat
        add(cards, CardBuilder.create("200667")
                .name("Jalan-Aajav (G3)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("ani CEL FOR POT PRO")
                .blackHand()
                .seraph()
                .combatEffect(VampireWave10GFactories.jalanOptionalPress())
                .providedGameAction(VampireWave10GFactories.roundTreatAggravatedAsNormal(
                        "200667:agg_as_normal",
                        "Jalan-Aajav: Burn 1 Blood to Treat Aggravated Damage as Normal This Round")));

        // Jara Drory (200677): unlock phase burn 1 blood to swap random predator hand card with predator ash heap card
        add(cards, CardBuilder.create("200677")
                .name("Jara Drory (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus pot ANI OBF")
                .providedGameAction(VampireWave10HFactories.jaraUnlockSwapPredatorCard()));

        // Jaroslav Pascek (200678): +2 damage with melee weapons (via VampireSpecialRules); D action: 1 damage to each of prey's Sabbat vampires; +1 intercept
        add(cards, CardBuilder.create("200678")
                .name("Jaroslav Pascek (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("for obf CEL POT PRE")
                .intercept(1)
                .gameAction(VampireWave10FFactories.jaroslavDamagePreySabbat()));

        // Jason, The World's Voice (200679): blocker burns 1 blood after combat via VampireSpecialRules; once/action burn 1 blood for +1 bleed
        add(cards, CardBuilder.create("200679")
                .name("Jason, The World's Voice (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for AUS DEM OBF")
                .providedGameAction(VampireWave10CFactories.jasonBurnBloodForBleed()));

        add(cards, CardBuilder.create("200692")
                .name("Jeremiah Noble (G3)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("obt pre CEL POT"));

        // Jeremy MacNeil (ADV) (200694): D enter combat with younger predator/prey vampire; MERGED Baron of Los Angeles
        add(cards, CardBuilder.create("200694")
                .name("Jeremy MacNeil (G3 ADV)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(3)
                .sect(Sect.ANARCH)
                .disciplines("cel chi AUS POT PRE")
                .advanced()
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.BARON, "Jeremy MacNeil (MERGED: Baron of Los Angeles)"))
                .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                        "Los Angeles", "Jeremy MacNeil (MERGED: Baron of Los Angeles)"))
                .gameAction(VampireWave10CFactories.jeremyMacNeilEnterCombat()));

        add(cards, CardBuilder.create("200693")
                .name("Jeremy MacNeil (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("cel chi AUS POT PRE"));

        // Jeremy Talbot (200695): unlock phase even pool -> +1 blood, odd pool -> -1 blood via VampireSpecialRules
        add(cards, CardBuilder.create("200695")
                .name("Jeremy Talbot (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dem obf"));

        // Jesse Menks (200698): unlocks when controller plays a Gehenna card (via VampireSpecialRules)
        add(cards, CardBuilder.create("200698")
                .name("Jesse Menks (G3)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Amsterdam")
                .disciplines("ani AUS DOM FOR"));

        add(cards, CardBuilder.create("200701")
                .name("Jes\u00fas Alcal\u00e1 (G3)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(2)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel"));

        // Joaquin Murietta (200708): round 1 optional limited additional strike; long-range gun +1 damage via VampireSpecialRules
        add(cards, CardBuilder.create("200708")
                .name("Joaquin Murietta (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("obf pre qui AUS CEL")
                .gameAction(VampireWave10CFactories.joaquinRound1AdditionalStrike()));

        // John Paleologus (200716): unlock phase burn 2 blood to burn 1 pool from prey
        add(cards, CardBuilder.create("200716")
                .name("John Paleologus (G3)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Istanbul")
                .disciplines("pot ANI AUS CEL VIC")
                .providedGameAction(VampireWave10CFactories.johnPaleologusUnlockBurnPreyPool()));

        // Joseph O'Grady (200724): polling step burn 1 blood for +1 vote (once/referendum); +1 strength
        add(cards, CardBuilder.create("200724")
                .name("Joseph O'Grady (G3)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus cel DOM FOR")
                .strength(2)
                .providedGameAction(VampireWave10FFactories.josephPollingVote()));

        // Joshua Tarnopolski (200726): allies & retainers cost -1 pool/blood; +2 strength vs Sabbat vampire
        add(cards, CardBuilder.create("200726")
                .name("Joshua Tarnopolski (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("obf pot CEL PRE")
                .costModifier(VampireWave10CFactories.joshuaAllyRetainerDiscount())
                .attributeEffect(VampireWave10CFactories.joshuaSabbatStrengthBonus()));

        // Juggler (200733): once/combat burn 1 blood for maneuver; once/combat at long range burn 1 blood to dodge + limited additional strike
        add(cards, CardBuilder.create("200733")
                .name("Juggler (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("obf pot CEL DOM")
                .combatEffect(VampireWave10IFactories.jugglerManeuverCombatEffect())
                .gameAction(VampireWave10IFactories.jugglerLongRangeDodgeAndStrike()));

        // Julio Martinez (200736): Sabbat bishop; burn 1 blood for +1 intercept blocking Camarilla vampire (repeatable); +1 strength
        add(cards, CardBuilder.create("200736")
                .name("Julio Martinez (G3)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("nec ANI DOM OBF POT")
                .strength(2)
                .providedGameAction(VampireWave10FFactories.julioBurnBloodForInterceptVsCamarilla()));

        // Kahina the Sorceress (200742): +1 stealth political action inflicting 1 damage on corrupted minions
        add(cards, CardBuilder.create("200742")
                .name("Kahina the Sorceress (G3)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(9)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("nec pre AUS DOM OBF SER")
                .gameAction(VampireWave10CFactories.kahinaCorruptionReferendum()));

        // Karsh (ADV) (200758): play Blood Hunt from hand/ash heap as prince; +3 votes in blood hunts; cannot block infernal; MERGED Imperator (3 votes) +1 intercept
        add(cards, CardBuilder.create("200758")
                .name("Karsh (G3 ADV)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ANI CEL FOR POT PRO")
                .advanced()
                .gameAction(VampireWave10IFactories.karshAdvPlayBloodHunt()));

        // Karsh (200757): D enter combat with locked opponent non-Camarilla vampire; once/round burn 1 blood to treat agg as normal
        add(cards, CardBuilder.create("200757")
                .name("Karsh (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ANI CEL FOR POT PRO")
                .gameAction(VampireWave10GFactories.karshEnterCombatLockedNonCamarilla())
                .providedGameAction(VampireWave10GFactories.roundTreatAggravatedAsNormal(
                        "200757:agg_as_normal",
                        "Karsh: Burn 1 Blood to Treat Aggravated Damage as Normal This Round")));

        // Katarina Kornfeld (200762): +1 stealth if controller controls another ready prince via VampireSpecialRules
        add(cards, CardBuilder.create("200762")
                .name("Katarina Kornfeld (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("ani DOM FOR PRE"));

        // Katherine Stoddard (200764): once/turn discard [aus] card from hand and draw back up
        add(cards, CardBuilder.create("200764")
                .name("Katherine Stoddard (G3)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(4)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("dom for")
                .blackHand()
                .providedGameAction(VampireWave10CFactories.katherineDiscardAusToDraw()));

        // Kazimir Savostin (200766): if Kazimir blocks, 1 optional press in resulting combat
        add(cards, CardBuilder.create("200766")
                .name("Kazimir Savostin (G3)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("ani pot AUS VIC")
                .blackHand()
                .seraph()
                .combatEffect(VampireWave10CFactories.kazimirBlockerPress()));

        // Khalid (200776): master phase spend master action + discard [obf] card from hand for +1 pool
        add(cards, CardBuilder.create("200776")
                .name("Khalid (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("tha ANI AUS OBF POT")
                .providedGameAction(VampireWave10FFactories.khalidMasterDiscardObfForPool()));

        // Khalu (200779): burn 5 blood reflex to cancel a minion card played by predator or prey (no cost paid)
        add(cards, CardBuilder.create("200779")
                .name("Khalu (G3)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(7)
                .group(3)
                .sect(Sect.LAIBON)
                .disciplines("ani pro AUS CEL POT")
                .providedGameAction(VampireWave10IFactories.khaluCancelPredPreyCard()));

        // Kisha Bhimji (200785): -1 stealth on non-hunt actions (via VampireSpecialRules)
        add(cards, CardBuilder.create("200785")
                .name("Kisha Bhimji (G3)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(5)
                .group(3)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("cel obf pot AUS"));

        add(cards, CardBuilder.create("200794")
                .name("Krid (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(2)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("obf"));

        // Kurt Densch (200795): unlock phase burn 1 blood to move top card of library to bottom; +1 intercept
        add(cards, CardBuilder.create("200795")
                .name("Kurt Densch (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ani aus cel OBF POT")
                .intercept(1)
                .providedGameAction(VampireWave10FFactories.kurtUnlockScryBottom()));

        // Kyoko Shinsegawa (200798): cannot hunt normally (via VampireSpecialRules); +1 stealth D special hunt stealing 1 blood from another ready vampire
        add(cards, CardBuilder.create("200798")
                .name("Kyoko Shinsegawa (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel dom for")
                .gameAction(VampireWave10GFactories.kyokoSpecialHuntAction()));

        add(cards, CardBuilder.create("200803")
                .name("Ladislas Toth, The Torch (G3)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Frankfurt")
                .disciplines("for AUS DOM THA"));

        add(cards, CardBuilder.create("200812")
                .name("Lana Butcher (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for"));
    }

    static void registerPart3(Map<String, Card> cards) {
        // Len Konopka (201622): +1 transfer if ready at start of influence phase
        add(cards, CardBuilder.create("201622")
                .name("Len Konopka (G3)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("dom ser ANI OBF POT")
                .blackHand()
                .attributeEffect(Attributes.INFLUENCE_BONUS_TRANSFERS, 1));

        add(cards, CardBuilder.create("200834")
                .name("Lia Milliner (G3)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(3)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom nec"));

        // Lille Haake (200835): +1 bleed vs Methuselah with ready Sabbat (via VampireSpecialRules); master phase discard a hand card
        add(cards, CardBuilder.create("200835")
                .name("Lille Haake (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("nec pre AUS DOM THA")
                .providedGameAction(VampireWave10FFactories.lilleMasterDiscardCard()));

        // Lisa Noble (200839): -1 strength on round 1 of combat
        add(cards, CardBuilder.create("200839")
                .name("Lisa Noble (G3)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ani")
                .attributeEffect(VampireWave10CFactories.lisaNobleRound1StrengthPenalty()));

        // Lisandro Giovanni (200840): play cards requiring Samedi or Ventrue antitribu; +1 stealth
        add(cards, CardBuilder.create("200840")
                .name("Lisandro Giovanni (G3)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(9)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("DOM FOR NEC POT THN")
                .stealth(1)
                .playAsClan("Samedi")
                .playAsClan("Ventrue antitribu"));

        add(cards, CardBuilder.create("200853")
                .name("Lord Ashton (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pro ANI")
                .providedGameAction(GameActionDefinitionBuilder.create("200853:discipline_search")
                        .name("Lord Ashton: Search Library for Animalism, Fortitude, or Protean Discipline Master")
                        .action(ActionDefinition.builder("200853:discipline_search")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    PlayerView actorPlayer = action.actingPlayer().orElse(null);
                                    View chosen = action.targetCard().orElse(null);
                                    if (actor == null || actorPlayer == null || chosen == null) {
                                        return;
                                    }
                                    if (chosen.optionalEnum(Attributes.REGION, Region.class, null) != Region.LIBRARY
                                            || !actorPlayer.id().equals(chosen.ownerId())) {
                                        return;
                                    }
                                    chosen.moveTo(Region.IN_PLAY);
                                    actor.attachView(chosen);
                                    actor.reconcile();
                                    actorPlayer.reconcile();
                                    actorPlayer.shuffle(actorPlayer.library());
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .filter(c -> Set.of("100070", "100774", "101498")
                                                .contains(c.optionalString(Attributes.CARD_ID).orElse("")))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan("Gangrel"))
                        .usable((game, provider, subject) -> game != null
                                && provider != null
                                && subject != null
                                && !provider.id().equals(subject.id())
                                && isReady().test(game, provider)
                                && !provider.isContested()
                                && isReadyAndUnlocked().test(game, subject)
                                && game.view().player(subject.controllerId()).library().stream()
                                        .anyMatch(c -> Set.of("100070", "100774", "101498")
                                                .contains(c.optionalString(Attributes.CARD_ID).orElse(""))))));

        // Lucas Halton (200868): once/turn burn 1 blood instead of locking for a successful block
        add(cards, CardBuilder.create("200868")
                .name("Lucas Halton (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Houston")
                .disciplines("qui AUS CEL DOM THA")
                .providedGameAction(VampireWave10GFactories.lucasBurnBloodStayUnlocked()));

        // Lucina (200872): +1 strength vs cap <= 4 vampire; unlock with Edge -> +1 blood via VampireSpecialRules
        add(cards, CardBuilder.create("200872")
                .name("Lucina (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel pro AUS PRE")
                .attributeEffect(VampireWave10CFactories.lucinaYoungerVampStrengthBonus()));

        // Lucinde, Alastor (200873): D enter combat with opponent non-Camarilla vampire; unlock burn Edge -> +1 blood
        add(cards, CardBuilder.create("200873")
                .name("Lucinde, Alastor (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("obf pot tha DOM FOR PRE")
                .gameAction(VampireWave10CFactories.lucindeEnterCombatAction())
                .providedGameAction(VampireWave10CFactories.lucindeUnlockBurnEdgeForBlood()));

        add(cards, CardBuilder.create("200896")
                .name("Madame Guil (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("for pot ser AUS CEL PRE")
                .bleed(2));

        // Maldavis (ADV) (200904): Primogen +1 vote in her referendums via VampireSpecialRules; MERGED Baron of Chicago
        add(cards, CardBuilder.create("200904")
                .name("Maldavis (G3 ADV)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(4)
                .group(3)
                .sect(Sect.ANARCH)
                .disciplines("for pre AUS")
                .advanced()
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.BARON, "Maldavis (MERGED: Baron of Chicago)"))
                .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                        "Chicago", "Maldavis (MERGED: Baron of Chicago)")));

        // Maldavis (200903): any ready primogen may burn 1 blood from Maldavis (+1 stealth D); -1 bleed vs ready primogen
        add(cards, CardBuilder.create("200903")
                .name("Maldavis (G3)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("for pre AUS")
                .providedGameAction(VampireWave10CFactories.maldavisPrimogenBurnBlood()));

        // Marcel de Breau (200909): after Gehenna event played, if controller has The Edge, gain 1 pool; +1 bleed
        add(cards, CardBuilder.create("200909")
                .name("Marcel de Breau (G3)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Paris")
                .disciplines("ani pro CEL POT PRE")
                .bleed(2)
                .providedGameAction(VampireWave10HFactories.marcelGehennaPool()));

        // Marcus Vitel (ADV) (200916): Sabbat; any Brujah D enter combat with Marcus; MERGED ready Sabbat -> controlled Sabbat +1 bleed vs Camarilla
        add(cards, CardBuilder.create("200916")
                .name("Marcus Vitel (G3 ADV)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(10)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("DOM FOR OBF OBT POT PRE")
                .advanced()
                .providedGameAction(VampireWave10CFactories.marcusAdvBrujahEnterCombat()));

        // Marcus Vitel (200915): +1 stealth D burn retainer; ready prince -> controlled Sabbat +1 bleed vs Camarilla
        add(cards, CardBuilder.create("200915")
                .name("Marcus Vitel (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Washington")
                .disciplines("DOM FOR OBF OBT PRE")
                .gameAction(VampireWave10CFactories.marcusVitelBurnRetainerAction()));

        // Maria Stone (ADV) (200923): -1 strength, sterile; MERGED: negates -1 strength & superior Spiritus [SPI]
        add(cards, CardBuilder.create("200923")
                .name("Maria Stone (G3 ADV)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel obf pre pro spi FOR")
                .advanced()
                .sterile()
                .strength(0)
                .attributeEffect(VampireWave10FFactories.mariaAdvMergedStrength())
                .attributeEffect(VampireWave10FFactories.mariaAdvMergedSpiritus()));

        add(cards, CardBuilder.create("200922")
                .name("Maria Stone (G3)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel obf pro FOR"));

        add(cards, CardBuilder.create("200926")
                .name("Mariano Pomposo (G3)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(4)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus cel pot")
                .blackHand());

        // Marie Faucigny (200927): once/combat burn 1 blood to strike: dodge; non-weapon equipment cost -1 blood/pool
        add(cards, CardBuilder.create("200927")
                .name("Marie Faucigny (G3)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Geneva")
                .disciplines("dem tha AUS OBF")
                .costModifier(VampireWave10CFactories.marieFaucignyNonWeaponEquipDiscount())
                .gameAction(VampireWave10CFactories.marieFaucignyBurnForDodge()));

        add(cards, CardBuilder.create("200931")
                .name("Marino Reymundo V\u00e1squez (G3)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Barcelona")
                .disciplines("ani AUS DOM NEC THA")
                .bleed(2));

        // Maris Streck (200935): burn 1 blood for +1 intercept on blocking minion; +1 stealth action peek/rearrange top 5 library cards
        add(cards, CardBuilder.create("200935")
                .name("Maris Streck (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("ani dem dom AUS OBF")
                .providedGameAction(VampireWave10GFactories.marisBurnBloodForIntercept())
                .gameAction(VampireWave10GFactories.marisRearrangeTop5Action()));

        // Mark Decker (200937): additional +1 strength in combat with a werewolf; +1 strength
        add(cards, CardBuilder.create("200937")
                .name("Mark Decker (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Milwaukee")
                .disciplines("ani for obf pot CEL PRO")
                .strength(2)
                .attributeEffect(VampireWave10FFactories.markDeckerWerewolfStrength()));

        // Marlena (200939): does not lock on recruit ally action; max 1 recruit ally action/turn (via VampireSpecialRules)
        add(cards, CardBuilder.create("200939")
                .name("Marlena (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre POT"));

        // Marthe Dizier (200942): when combat involving Marthe ends, burn 1 blood to move a card she played from ash heap to hand; +1 bleed
        add(cards, CardBuilder.create("200942")
                .name("Marthe Dizier (G3)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(10)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("pro AUS CEL OBF PRE")
                .blackHand()
                .bleed(2)
                .providedGameAction(VampireWave10IFactories.martheRecoverCombatCard()));

        // Martin Franckel (200943): -1 bleed vs Methuselah controlling neither ready Tremere nor ready Tremere antitribu (via VampireSpecialRules)
        add(cards, CardBuilder.create("200943")
                .name("Martin Franckel (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("tha AUS"));

        add(cards, CardBuilder.create("200952")
                .name("Masika St. John (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("THA"));

        // Matata (200957): 1 optional press each combat; +1 strength
        add(cards, CardBuilder.create("200957")
                .name("Matata (G3)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(9)
                .group(3)
                .sect(Sect.LAIBON)
                .disciplines("aus cel obf ABO ANI FOR")
                .strength(2)
                .combatEffect(VampireWave10FFactories.matataOptionalPress()));

        // Mateusz Gryzbowsky (200958): at long range, strikes inflict 1 less damage (via VampireSpecialRules); +2 strength
        add(cards, CardBuilder.create("200958")
                .name("Mateusz Gryzbowsky (G3)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("ANI OBF POT")
                .strength(3));

        // Maxwell (200966): once/turn burn 1 blood for +1 stealth on [pre] action; untitled Camarilla +1 stealth Prince of Chicago referendum
        add(cards, CardBuilder.create("200966")
                .name("Maxwell (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("CEL FOR POT PRE PRO")
                .providedGameAction(VampireWave10DFactories.maxwellPreStealth())
                .gameAction(VampireWave10DFactories.maxwellBecomePrinceOfChicago()));

        add(cards, CardBuilder.create("200967")
                .name("Mazz (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre"));

        // Menele (ADV) (200976): while Helena ready, minion cards cost -1 blood; MERGED strike: steal 2 blood/life
        add(cards, CardBuilder.create("200976")
                .name("Menele (G3 ADV)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(10)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom CEL POT PRE THA")
                .advanced()
                .costModifier(VampireWave10DFactories.meneleHelenaBloodDiscount())
                .combatEffect(VampireWave10DFactories.meneleMergedStealStrike()));

        // Menele (200975): unlock phase move 2 blood to a younger uncontrolled vampire; +1 bleed
        add(cards, CardBuilder.create("200975")
                .name("Menele (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom CEL POT PRE THA")
                .bleed(2)
                .providedGameAction(VampireWave10FFactories.meneleUnlockMoveBloodToUncontrolled()));

        // Michael Luther (200982): lock during referendum to force a Camarilla vampire's votes/ballots; draw 1 & discard down when entering combat
        add(cards, CardBuilder.create("200982")
                .name("Michael Luther (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus pre")
                .providedGameAction(VampireWave10IFactories.michaelLockForceCamarillaVotes())
                .providedGameAction(VampireWave10IFactories.michaelCombatDraw()));

        // Midget (200985): while acting or in combat, animal retainers lose their abilities (via VampireSpecialRules); Infernal
        add(cards, CardBuilder.create("200985")
                .name("Midget (G3)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(3)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("obf pre DEM")
                .infernal());

        // Miguel Santo Domingo (200987): during bleed, burn 1 blood to give another controlled acting Sabbat vampire +1 bleed
        add(cards, CardBuilder.create("200987")
                .name("Miguel Santo Domingo (G3)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel for POT PRE")
                .providedGameAction(VampireWave10DFactories.miguelBoostSabbatBleed()));

        add(cards, CardBuilder.create("200990")
                .name("Milo, The Invisible Horror (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf"));

        // Mina Grotius (200992): predator/prey vampire burned -> +3 blood (via VampireSpecialRules); once/action burn 1 blood for +1 bleed
        add(cards, CardBuilder.create("200992")
                .name("Mina Grotius (G3)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(6)
                .group(3)
                .sect(Sect.LAIBON)
                .disciplines("cel FOR NEC")
                .providedGameAction(VampireWave10DFactories.minaBurnBloodForBleed()));

        // Mithras (201001): +2 votes (via VampireSpecialRules); once/action burn 2 blood reflex to cancel younger vampire's reaction card; +2 bleed; +1 strength
        add(cards, CardBuilder.create("201001")
                .name("Mithras (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(11)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("DOM FOR POT PRE QUI")
                .bleed(3)
                .strength(2)
                .providedGameAction(VampireWave10IFactories.mithrasCancelYoungerReaction()));

        // Montano (201006): [obt] cards cost -1 blood; burn 1 blood to give controlled acting minion +1 stealth (even locked/torpor); +1 bleed
        add(cards, CardBuilder.create("201006")
                .name("Montano (G3)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(11)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("ANI DOM FOR OBT POT")
                .bleed(2)
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201006", "obt", false))
                .providedGameAction(VampireWave10FFactories.montanoBurnBloodForStealth()));

        add(cards, CardBuilder.create("201014")
                .name("Mouse (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(2)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("ani"));

        add(cards, CardBuilder.create("201029")
                .name("Nadima (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus FOR PRO SER")
                .intercept(1));

        // Nahir (201030): master phase action + 1 pool -> +1 research counter (+1 hand size each, even in torpor); +1 bleed
        add(cards, CardBuilder.create("201030")
                .name("Nahir (G3)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(10)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("tha ANI DOM OBT POT")
                .bleed(2)
                .providedGameAction(VampireWave10FFactories.nahirMasterResearchCounter()));

        // Nedal, The Careless (201040): combat cards Nedal plays are not replaced until controller's next unlock phase (via VampireSpecialRules)
        add(cards, CardBuilder.create("201040")
                .name("Nedal, The Careless (G3)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("cel nec"));

        add(cards, CardBuilder.create("201055")
                .name("Nicholas Chang (G3)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(2)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus"));

        // Olga Triminov (201075): Black Hand vampires can steal Olga as a D action costing 1 pool
        add(cards, CardBuilder.create("201075")
                .name("Olga Triminov (G3)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("vic")
                .providedGameAction(VampireWave10DFactories.olgaBlackHandStealAction()));

        // Oliver Thrace (201076): opposing vampires cannot S:CE; once/action burn [tha] card from hand for +1 bleed
        add(cards, CardBuilder.create("201076")
                .name("Oliver Thrace (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("nec obf pot AUS DOM THA")
                .combatEffect(VampireWave10DFactories.oliverForbidsOpposingSce())
                .providedGameAction(VampireWave10DFactories.oliverBurnThaForBleed()));

        // Owain Evans, The Wanderer (201087): during any Methuselah's unlock phase while ready, move 1 blood to a vampire they control
        add(cards, CardBuilder.create("201087")
                .name("Owain Evans, The Wanderer (G3)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel pre AUS DOM FOR")
                .providedGameAction(VampireWave10DFactories.owainAnyUnlockBlood()));

        add(cards, CardBuilder.create("201111")
                .name("Persia, The Beautiful Statue (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf DEM")
                .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                        "201111", "Persia", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        // Pieter van Dorn (201125): D action: burn 1 blood from a ready Tremere
        add(cards, CardBuilder.create("201125")
                .name("Pieter van Dorn (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom pre tha")
                .gameAction(VampireWave10DFactories.pieterBurnTremereBlood()));

        add(cards, CardBuilder.create("201126")
                .name("Piotr Andreikov (G3)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(2)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus")
                .blackHand());

        add(cards, CardBuilder.create("201135")
                .name("Pug Jackson (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for pre CEL POT"));

        // Quentin King III (ADV) (201142): MERGED unlock move 1 blood to ready older vampire; once/action burn 1 blood for +1 bleed
        add(cards, CardBuilder.create("201142")
                .name("Quentin King III (G3 ADV)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre AUS DEM OBF")
                .advanced()
                .providedGameAction(VampireWave10DFactories.quentinAdvMergedUnlockBlood())
                .providedGameAction(VampireWave10DFactories.quentinAdvMergedBleed()));

        add(cards, CardBuilder.create("201141")
                .name("Quentin King III (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Boston")
                .disciplines("obf pre AUS DEM"));

        // Quincy, The Trapper (201144): burn predator/prey ally with two +1 stealth D actions
        add(cards, CardBuilder.create("201144")
                .name("Quincy, The Trapper (G3)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(4)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("dom myt obt")
                .gameAction(VampireWave10GFactories.quincyTrapAllyAction()));

        // Rachel Brandywine (201148): end of discard phase shuffle discarded cards back into library; +1 bleed
        add(cards, CardBuilder.create("201148")
                .name("Rachel Brandywine (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Cleveland")
                .disciplines("ani AUS DEM OBF PRO")
                .bleed(2)
                .providedGameAction(VampireWave10IFactories.rachelShuffleDiscarded()));

        // Rebekah (201170): polling step discard [aus] card from hand for +2 votes (once/referendum); Blood cursed
        add(cards, CardBuilder.create("201170")
                .name("Rebekah (G3)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Athens")
                .disciplines("AUS CEL DOM OBF QUI")
                .bloodCursed()
                .providedGameAction(VampireWave10DFactories.rebekahPollingDiscardAusForVotes()));

        add(cards, CardBuilder.create("201196")
                .name("Rodolfo (G3)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("pro AUS DEM OBF")
                .bleed(2));

        add(cards, CardBuilder.create("201198")
                .name("Roger Farnsworth (G3)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(4)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus OBF")
                .blackHand());

        // Rosa Martínez (201204): unlock phase if another ready controlled vampire is a Regent, +1 blood (via VampireSpecialRules); +1 bleed
        add(cards, CardBuilder.create("201204")
                .name("Rosa Mart\u00ednez (G3)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("AUS CEL FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201212")
                .name("Ruth McGinley (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus cel obf DEM")
                .attributeEffect(Attributes.GUN_FIRST_STRIKE, 1));

        add(cards, CardBuilder.create("201218")
                .name("Sabrina (G3)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(4)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus cel pre"));

        add(cards, CardBuilder.create("201222")
                .name("Saiz (G3)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(3)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus dom"));

        // Sandra White (201232): diablerizing an older vampire burns 1 pool from victim's controller (via VampireSpecialRules)
        add(cards, CardBuilder.create("201232")
                .name("Sandra White (G3)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(3)
                .sect(Sect.CAMARILLA));

        add(cards, CardBuilder.create("201234")
                .name("Sanjo (G3)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(6)
                .group(3)
                .sect(Sect.LAIBON)
                .disciplines("abo chi ANI FOR"));

        // Sarah Raines (201239): optional maneuver and optional press vs mage ally
        add(cards, CardBuilder.create("201239")
                .name("Sarah Raines (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(2)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("for")
                .combatEffect(VampireWave10GFactories.sarahVsMageAllyCombat()));

        add(cards, CardBuilder.create("201251")
                .name("Scarlet Carson O'Toole (G3)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(4)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("pro CEL"));

        // Selena (201261): damage inflicted by a werewolf is aggravated (via VampireSpecialRules)
        add(cards, CardBuilder.create("201261")
                .name("Selena (G3)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("AUS DOM THA")
                .blackHand());

        add(cards, CardBuilder.create("201289")
                .name("Sir Henry Johnson (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus pot pre"));

        // Sir Ralph Hamilton (201291): +1 strength vs younger Camarilla vampire; Ministries +1 bleed vs controller (via VampireSpecialRules)
        add(cards, CardBuilder.create("201291")
                .name("Sir Ralph Hamilton (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("cel ser POT PRE")
                .attributeEffect(VampireWave10DFactories.ralphYoungerCamarillaStrength()));

        add(cards, CardBuilder.create("201294")
                .name("Sister Evelyn (G3)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(3)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus dom"));
    }

    static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201296")
                .name("Skryta Zyleta (G3)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("obf pot pro CEL")
                .blackHand());

        // Smallpox Griet (201299): consecutive-round hand damage adds pox counter; 1 damage on unlock; burn counters if Smallpox leaves ready (via VampireSpecialRules)
        add(cards, CardBuilder.create("201299")
                .name("Smallpox Griet (G3)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("thn ANI CEL OBF POT"));

        add(cards, CardBuilder.create("201302")
                .name("Sobayifa (G3)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(8)
                .group(3)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("aus pot pro spi ANI PRE"));

        // Soldat (201304): burn The Edge to give any Black Hand vampire an optional maneuver
        add(cards, CardBuilder.create("201304")
                .name("Soldat (G3)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel dom obf POT PRO")
                .blackHand()
                .combatEffect(VampireWave10EFactories.soldatManeuverEffect())
                .providedGameAction(VampireWave10EFactories.soldatBurnEdgeForManeuver()));

        add(cards, CardBuilder.create("201307")
                .name("Sophia Watson (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf pro ANI FOR"));

        add(cards, CardBuilder.create("201317")
                .name("Steve Booth (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("pot pre pro CEL"));

        // Sundown (ADV) (201326): [MERGED] polling step discard a political action card to force any vampire to abstain
        add(cards, CardBuilder.create("201326")
                .name("Sundown (G3 ADV)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(3)
                .sect(Sect.ANARCH)
                .disciplines("obf pre ANI POT")
                .advanced()
                .providedGameAction(VampireWave10IFactories.sundownAdvMergedAbstain()));

        // Sundown (201325): polling step burn 1 blood for +1 vote (once/referendum)
        add(cards, CardBuilder.create("201325")
                .name("Sundown (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("obf pre ANI POT")
                .providedGameAction(VampireWave10DFactories.sundownPollingVote()));

        add(cards, CardBuilder.create("201328")
                .name("Suzanne Kadim (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom obf CEL PRE")
                .bleed(2));

        // Szechenyi Jolán, Mother of Horrors (201333): after successful recruit/employ, can unlock during discard phase
        add(cards, CardBuilder.create("201333")
                .name("Szechenyi Jol\u00e1n, Mother of Horrors (G3)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel for pro ANI AUS VIC")
                .providedGameAction(VampireWave10EFactories.jolanDiscardUnlock()));

        // Sébastien Goulet (ADV) (201258): +1 stealth on recruit/employ (via VampireSpecialRules); MERGED +1 stealth D steal ally/retainer
        add(cards, CardBuilder.create("201258")
                .name("S\u00e9bastien Goulet (G3 ADV)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel pre pro DOM OBF")
                .advanced()
                .gameAction(VampireWave10DFactories.sebastienAdvMergedStealAllyOrRetainer()));

        // Sébastien Goulet (201257): allies & retainers cost -1 blood/pool; once/action burn 1 blood for +1 bleed
        add(cards, CardBuilder.create("201257")
                .name("S\u00e9bastien Goulet (G3)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel pre pro DOM OBF")
                .costModifier(VampireWave10DFactories.sebastienAllyRetainerDiscount())
                .providedGameAction(VampireWave10DFactories.sebastienBurnBloodForBleed()));

        // Tabitha Fisk (201335): unlock phase: controlled archbishop may move 1 blood to Tabitha
        add(cards, CardBuilder.create("201335")
                .name("Tabitha Fisk (G3)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(4)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("obt pot pro")
                .providedGameAction(VampireWave10DFactories.tabithaArchbishopBloodTransfer()));

        // Tammy Walenski (201338): 1 optional maneuver each combat
        add(cards, CardBuilder.create("201338")
                .name("Tammy Walenski (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("nec tha ANI OBF POT")
                .combatEffect(VampireWave10DFactories.tammyOptionalManeuver()));

        // Tarbaby Jack (201343): +1 transfer if ready at start of influence phase
        add(cards, CardBuilder.create("201343")
                .name("Tarbaby Jack (G3)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("dom ser ANI OBF POT")
                .banned()
                .blackHand()
                .attributeEffect(Attributes.INFLUENCE_BONUS_TRANSFERS, 1));

        add(cards, CardBuilder.create("201350")
                .name("Tayshawn Kearns (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf pot"));

        // Teresita, The Godmother (201354): Sabbat Black Hand Seraph; +1 intercept vs Camarilla vampires (via VampireSpecialRules)
        add(cards, CardBuilder.create("201354")
                .name("Teresita, The Godmother (G3)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("for ANI OBF POT")
                .blackHand()
                .seraph());

        // Terrell Harding (201356): +1 stealth D action: steal 1 blood from a younger vampire
        add(cards, CardBuilder.create("201356")
                .name("Terrell Harding (G3)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel dom obf AUS THA")
                .gameAction(VampireWave10DFactories.terrellStealBloodAction()));

        add(cards, CardBuilder.create("200287")
                .name("The Colonel (G3)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel dem obf AUS")
                .blackHand());

        add(cards, CardBuilder.create("201205")
                .name("The Rose (G3)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus PRE VIC"));

        // Tobias Smith (201375): action to give another non-titled controlled Sabbat vampire (cap >= 6) the title of Bishop
        add(cards, CardBuilder.create("201375")
                .name("Tobias Smith (G3)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("pot DOM OBT PRE")
                .gameAction(VampireWave10EFactories.tobiasGrantBishopAction()));

        add(cards, CardBuilder.create("201377")
                .name("Tock (G3)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(4)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("obf pot pre"));

        add(cards, CardBuilder.create("201381")
                .name("Tony (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom obf AUS DEM"));

        // Torvus Bloodbeard (201384): during any Methuselah's minion phase, burn The Edge to unlock Torvus; +1 strength
        add(cards, CardBuilder.create("201384")
                .name("Torvus Bloodbeard (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(9)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot ANI FOR OBF PRO")
                .strength(2)
                .providedGameAction(VampireWave10EFactories.torvusBurnEdgeUnlock()));

        // Tupdog (201393): [vis] -1 blood; D enter combat with any minion; non-unique; Flight; end of minion phase burns & replaces from crypt
        add(cards, CardBuilder.create("201393")
                .name("Tupdog (G3)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(1)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("POT VIS")
                .slave("Tremere antitribu")
                .nonUnique()
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201393", "vis", false))
                .gameAction(VampireWave10GFactories.tupdogEnterCombatAnyMinion())
                .trigger(VampireWave10GFactories.tupdogEndMinionPhaseTrigger()));

        // Tyler (201397): diablerie unlocks & +1 blood (via VampireSpecialRules); once/turn burn 1 blood for +1 bleed or +1 vote
        add(cards, CardBuilder.create("201397")
                .name("Tyler (G3)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom for obt CEL POT PRE")
                .providedGameAction(VampireWave10EFactories.tylerBurnBloodForBleed())
                .providedGameAction(VampireWave10EFactories.tylerBurnBloodForVote()));

        add(cards, CardBuilder.create("201407")
                .name("Una (G3)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Dublin")
                .disciplines("dem ANI FOR PRE PRO")
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201407", "for", true)));

        add(cards, CardBuilder.create("201408")
                .name("Uncle George (G3)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("aus dom obf DEM"));

        // Valkyrie (201423): cannot perform directed actions unless Brunhilde is ready (via VampireSpecialRules); non-unique; +1 strength
        add(cards, CardBuilder.create("201423")
                .name("Valkyrie (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(4)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pre pro")
                .nonUnique()
                .strength(2));

        add(cards, CardBuilder.create("201424")
                .name("Valois Sang, The Watcher (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("nec tha AUS DOM"));

        // Velya, The Flayer (201434): once/combat press step discard [aus] card for 1 press
        add(cards, CardBuilder.create("201434")
                .name("Velya, The Flayer (G3)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(9)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("for ANI AUS PRE VIC")
                .combatEffect(VampireWave10EFactories.velyaPressEffect())
                .providedGameAction(VampireWave10EFactories.velyaDiscardAusForPress()));

        // Venere Carboni (201435): if in torpor during unlock phase, burn 1 blood to move to ready region
        add(cards, CardBuilder.create("201435")
                .name("Venere Carboni (G3)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("ani AUS CEL PRE")
                .providedGameAction(VampireWave10EFactories.venereTorporUnlock()));

        // Victorine Lafourcade (201445): burn The Edge to fail bleed by cap <= 4 vampire; 1 optional press each combat
        add(cards, CardBuilder.create("201445")
                .name("Victorine Lafourcade (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Atlanta")
                .disciplines("tha DOM FOR PRE")
                .providedGameAction(VampireWave10EFactories.victorineBurnEdgeFailBleed())
                .combatEffect(VampireWave10EFactories.victorineOptionalPress()));

        // Virstania, The Great Mother (201454): slave Gargoyle +1 stealth remove slave & become Independent; non-slave Gargoyle +1 bleed costing 1 blood
        add(cards, CardBuilder.create("201454")
                .name("Virstania, The Great Mother (G3)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom pre vic AUS THA")
                .providedGameAction(VampireWave10GFactories.virstaniaFreeSlaveGargoyleAction())
                .providedGameAction(VampireWave10GFactories.virstaniaNonSlaveGargoyleBleed()));

        // Vlad Tepes (201456): plays/uses cards requiring a title or sect as if meeting that requirement (via CardRequirements); +1 bleed
        add(cards, CardBuilder.create("201456")
                .name("Vlad Tepes (G3)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(10)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus ANI DOM PRO THA VIC")
                .bleed(2));

        add(cards, CardBuilder.create("201461")
                .name("Wah Chun-Yuen (G3)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(5)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("cel dom pre POT")
                .blackHand());

        // Weirich Waldburg (201465): while ready, primogen you control get +1 stealth (via VampireSpecialRules)
        add(cards, CardBuilder.create("201465")
                .name("Weirich Waldburg (G3)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("cel DOM FOR PRE"));

        // William Biltmore (201469): once/action burn 1 blood for +1 stealth; +1 bleed
        add(cards, CardBuilder.create("201469")
                .name("William Biltmore (G3)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(9)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("dom AUS DEM OBF THA")
                .bleed(2)
                .providedGameAction(VampireWave10EFactories.williamBurnBloodForStealth()));

        add(cards, CardBuilder.create("201474")
                .name("Wolfgang (G3)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("for obf pot"));

        // Xaviar (ADV) (201478): can unlock after a referendum called by him passes
        add(cards, CardBuilder.create("201478")
                .name("Xaviar (G3 ADV)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(3)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("aus cel pot ABO ANI FOR PRO")
                .advanced()
                .providedGameAction(VampireWave10EFactories.xaviarPostReferendumUnlock()));

        add(cards, CardBuilder.create("201477")
                .name("Xaviar (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("aus cel pot ANI FOR PRO")
                .combatEffect(CombatEffectDefinition.builder("201477:prevent")
                        .duration(CombatEffectDuration.COMBAT)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(
                                        DamageSourceKind.MINION,
                                        DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create("201477:strength")
                        .name("Xaviar: Burn 2 Blood for +2 Strength")
                        .combat(CombatEffectDefinition.builder("201477:strength")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 2, "+2 strength from Xaviar")
                                .onAttach((game, combat, effect) -> effect.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 2))))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                canPayBlood(2),
                                (game, subject) -> game != null
                                        && subject != null
                                        && !subject.isContested()
                                        && game.view().currentCombat()
                                                .map(c -> c.attachedEffects().stream().noneMatch(e ->
                                                        "201477:strength".equals(e.definitionId())
                                                                && Optional.of(subject.id()).equals(e.subjectId())))
                                                .orElse(false)))));

        add(cards, CardBuilder.create("201483")
                .name("Yasmin the Black (G3)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("dom pre AUS THA")
                .blackHand());

        // Yazid Tamari (ADV) (201486): +1 stealth during directed actions (via VampireSpecialRules); MERGED Anarch
        add(cards, CardBuilder.create("201486")
                .name("Yazid Tamari (G3 ADV)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("ani dom obf CEL QUI")
                .advanced()
                .blackHand()
                .attributeEffect(VampireWave10EFactories.yazidMergedAnarchSect()));

        add(cards, CardBuilder.create("201485")
                .name("Yazid Tamari (G3)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("ani dom obf CEL QUI")
                .blackHand()
                .seraph()
                .bleed(2));

        // Yitzak (201487): D action to lock a younger vampire (skips its next unlock)
        add(cards, CardBuilder.create("201487")
                .name("Yitzak (G3)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(7)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("pre AUS CEL THA")
                .gameAction(VampireWave10EFactories.yitzakLockYoungerAction()));

        // Yseult (201492): after replacing a [mel] card Yseult played, draw 1 extra card; cannot block vampires capacity 5+ (via VampireSpecialRules)
        add(cards, CardBuilder.create("201492")
                .name("Yseult (G3)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(6)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("FOR MEL PRE")
                .providedGameAction(VampireWave10IFactories.yseultMelExtraDraw()));

        add(cards, CardBuilder.create("201496")
                .name("Yvette, The Hopeless (G3)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(3)
                .group(3)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel"));

        // Zayyat, The Sandstorm (201502): +1 stealth action move up to 3 blood to younger uncontrolled vampire; once/turn burn 2 blood for +2 stealth
        add(cards, CardBuilder.create("201502")
                .name("Zayyat, The Sandstorm (G3)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("aus qui tha ANI FOR PRO")
                .gameAction(VampireWave10EFactories.zayyatTransferToUncontrolled())
                .providedGameAction(VampireWave10EFactories.zayyatBurn2For2Stealth()));

        // Zhara (201505): leave torpor action costs Zhara 1 less blood (via VampireSpecialRules)
        add(cards, CardBuilder.create("201505")
                .name("Zhara (G3)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(4)
                .group(3)
                .sect(Sect.LAIBON)
                .disciplines("ani for pre"));

        add(cards, CardBuilder.create("201507")
                .name("Zip (G3)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(2)
                .group(3)
                .sect(Sect.SABBAT)
                .disciplines("ani"));

        // Étienne Fauberge (200439): directed actions at Étienne cost +1 blood; hand strikes agg vs Baali/Ministry (via VampireSpecialRules)
        add(cards, CardBuilder.create("200439")
                .name("\u00c9tienne Fauberge (G3)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(3)
                .sect(Sect.INDEPENDENT)
                .disciplines("ANI CEL CHI FOR"));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
