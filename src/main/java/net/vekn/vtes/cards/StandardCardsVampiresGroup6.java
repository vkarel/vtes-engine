package net.vekn.vtes.cards;

import java.util.Map;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;

/**
 * Registry helper for standard Vampire crypt cards of Group 6.
 */
final class StandardCardsVampiresGroup6 {

    private StandardCardsVampiresGroup6() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
        registerPart2(cards);
        registerPart3(cards);
        registerPart4(cards);
        registerPart5(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201661")
                .name("\"Coach\" Tyrone Soros (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("obf pre"));

        add(cards, CardBuilder.create("201725")
                .name("\"Mother\" Anja Giovanni (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom pot AUS FOR OBL"));

        add(cards, CardBuilder.create("201733")
                .name("Aaradhya, The Callous Tyrant (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(10)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("ANI DOM FOR POT PRE")
                .path("Power and the Inner Voice")
                .bleed(2));

        add(cards, CardBuilder.create("201734")
                .name("Abderrahim, Death's Hand (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("tha AUS DOM OBL POT")
                .path("Death and the Soul")
                .strength(2));

        add(cards, CardBuilder.create("200007")
                .name("Abid bin Haji, Scholar of Mirrors (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS CEL OBF QUI"));

        add(cards, CardBuilder.create("201623")
                .name("Abraham DuSable (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS DOM FOR THA"));

        add(cards, CardBuilder.create("201634")
                .name("Abraham Mellon (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("for tha AUS DOM OBF"));

        add(cards, CardBuilder.create("201635")
                .name("Adelino Da Silva (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot pre tha"));

        add(cards, CardBuilder.create("201636")
                .name("Adisa (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf"));

        add(cards, CardBuilder.create("200015")
                .name("Adri, The Seeker (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(2)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("for"));

        add(cards, CardBuilder.create("201664")
                .name("Adrino Manauara (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Manaus")
                .disciplines("pot ANI DOM PRO"));

        add(cards, CardBuilder.create("201735")
                .name("Aelswith, The Irresistible (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("pot AUS DOM FOR OBF")
                .path("Cathari"));

        add(cards, CardBuilder.create("201736")
                .name("Agnieszka, Tempter of Legions (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Gdansk")
                .disciplines("for pot AUS OBF PRE PRO")
                .path("Cathari")
                .bleed(2));

        add(cards, CardBuilder.create("201708")
                .name("Aintzane Arriaga (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("DOM OBL POT"));

        add(cards, CardBuilder.create("201737")
                .name("Aitana, The Unholy (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for tha AUS OBL")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("200039")
                .name("Alab\u00e1strom (G6)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus cel for POT VIS"));

        add(cards, CardBuilder.create("200042")
                .name("Alcoan (G6)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for AUS CEL NEC"));

        add(cards, CardBuilder.create("201717")
                .name("Alek K\u00f6nig (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(3)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("OBL"));

        add(cards, CardBuilder.create("201529")
                .name("Alexa Draper (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Melbourne")
                .disciplines("for pot DOM PRE"));

        add(cards, CardBuilder.create("201530")
                .name("Alexander Silverson (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Birmingham")
                .disciplines("pre AUS DOM OBF"));

        add(cards, CardBuilder.create("201738")
                .name("Algirdas, The Solar Prophet (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("pot ANI CEL THA")
                .path("Caine"));

        add(cards, CardBuilder.create("201531")
                .name("Alice Chen (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Nairobi")
                .disciplines("dom obf FOR PRE"));

        add(cards, CardBuilder.create("201576")
                .name("Aline G\u00e4deke (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Mannheim")
                .disciplines("cel POT PRE"));

        add(cards, CardBuilder.create("201577")
                .name("Aluc Romas de Leon (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus obf pro PRE"));

        add(cards, CardBuilder.create("201624")
                .name("Amelia Locke (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel dom FOR PRE"));

        add(cards, CardBuilder.create("201532")
                .name("Andi Liu (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Taipei")
                .disciplines("aus obf pre DOM"));

        add(cards, CardBuilder.create("200089")
                .name("Angel Chavarria (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(3)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("THN"));

        add(cards, CardBuilder.create("200093")
                .name("Angelique (G6)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("AUS FOR NEC SER THA"));

        add(cards, CardBuilder.create("201657")
                .name("Anita Wainwright (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("cel pre"));

        add(cards, CardBuilder.create("201693")
                .name("Annabelle Triabell (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(9)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom for AUS CEL PRE"));

        add(cards, CardBuilder.create("201739")
                .name("Anousha, The Maniac (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("dom ANI PRO THA")
                .path("Caine")
                .strength(2));

        add(cards, CardBuilder.create("200119")
                .name("Anu Diptinatpa (G6)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus vic DOM NEC"));

        add(cards, CardBuilder.create("201740")
                .name("Anxo Vilela (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("dom obl AUS THA")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("201709")
                .name("Araceli \"Celia\" Rivera (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom obl"));

        add(cards, CardBuilder.create("200134")
                .name("Ariel (G6)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("AUS FOR VAL"));

        add(cards, CardBuilder.create("200136")
                .name("Arishat (G6)")
                .type("Vampire")
                .clan("Baali")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("DAI OBF PRE")
                .infernal());

        add(cards, CardBuilder.create("201655")
                .name("Arjun Shah (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("obf THA"));

        add(cards, CardBuilder.create("201533")
                .name("Ashley (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom obf"));

        add(cards, CardBuilder.create("201741")
                .name("Ashur-uballit, Son of the Abyss (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(10)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("AUS DOM FOR OBL THA")
                .path("Death and the Soul")
                .bleed(2));

        add(cards, CardBuilder.create("201578")
                .name("Asmin Kobane (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom obf tha CEL"));

        add(cards, CardBuilder.create("201579")
                .name("Atiena (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Mombasa")
                .disciplines("obf pot pre CEL"));

        add(cards, CardBuilder.create("201534")
                .name("Aunt Linda (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("obf POT"));

        add(cards, CardBuilder.create("201535")
                .name("Ayelech (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Addis Ababa")
                .disciplines("AUS DOM THA"));

        add(cards, CardBuilder.create("201637")
                .name("Ayse Dhanial (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("200156")
                .name("Azrael (G6)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for AUS VAL"));

        add(cards, CardBuilder.create("201710")
                .name("Azucena (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("pot DOM OBL"));

        add(cards, CardBuilder.create("201536")
                .name("Baixinho (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obf"));

        add(cards, CardBuilder.create("201537")
                .name("Belinde (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Copenhagen")
                .disciplines("ani aus pot OBF"));

        add(cards, CardBuilder.create("201524")
                .name("Benedito, a Lanterna (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Fortaleza")
                .disciplines("ani aus obf POT"));

        add(cards, CardBuilder.create("201742")
                .name("Berenguela, The Vicious (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ANI OBF POT")
                .path("Caine"));

        add(cards, CardBuilder.create("200195")
                .name("Bez Dunsirn (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(2)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("POT"));

        add(cards, CardBuilder.create("201580")
                .name("Bijou (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel tha"));

        add(cards, CardBuilder.create("201525")
                .name("Bituin (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Manila")
                .disciplines("ani cel dom THA"));

        add(cards, CardBuilder.create("201528")
                .name("Boles\u0142aw Gutowski (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani aus cel dom obf pre"));

        add(cards, CardBuilder.create("201711")
                .name("Braden White (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom obl pot"));

        add(cards, CardBuilder.create("201581")
                .name("Brandon Grime (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pot pre tha CEL"));

        add(cards, CardBuilder.create("201667")
                .name("Branimira (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Sofia")
                .disciplines("dom pre pro ANI"));

        add(cards, CardBuilder.create("201538")
                .name("Bret Stryker (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("CEL PRE"));

        add(cards, CardBuilder.create("200219")
                .name("Brigitte Mandisa (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("for obf thn NEC"));

        add(cards, CardBuilder.create("201539")
                .name("Brock Sterling (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("FOR"));

        add(cards, CardBuilder.create("200229")
                .name("Byzar (G6)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(10)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("dom pre AUS FOR NEC OBF")
                .stealth(1));

        add(cards, CardBuilder.create("200241")
                .name("Cao Nguyen (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("SER"));

        add(cards, CardBuilder.create("201521")
                .name("Casey Snyder (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Columbus")
                .disciplines("ani cel for PRO"));

        add(cards, CardBuilder.create("201540")
                .name("Catalina Vega (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Buenos Aires")
                .disciplines("for AUS CEL PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201626")
                .name("Cedrick Calhoun (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("pot ANI DOM OBF"));

        add(cards, CardBuilder.create("200264")
                .name("Chalcedony (G6)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("FOR POT THA VIS"));

        add(cards, CardBuilder.create("201541")
                .name("Chelsea Blake (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel for pre DOM"));

        add(cards, CardBuilder.create("201542")
                .name("Chrysanthemum (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom AUS THA"));

        add(cards, CardBuilder.create("201638")
                .name("Chun Hei (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("CEL POT PRE")
                .strength(2));

        add(cards, CardBuilder.create("201669")
                .name("Clara Hjortsh\u00f8j (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani aus dom PRO"));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201743")
                .name("Coco Thorn (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("dom for obf")
                .path("Cathari"));

        add(cards, CardBuilder.create("201543")
                .name("Colette (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom AUS OBF"));

        add(cards, CardBuilder.create("201744")
                .name("Concordia (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("for pot DOM PRE")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("200294")
                .name("Count Jocalo (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("NEC OBF PRE SER THA")
                .bleed(2));

        add(cards, CardBuilder.create("201745")
                .name("Crossbreaker (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("ANI OBF POT THA")
                .path("Caine"));

        add(cards, CardBuilder.create("201582")
                .name("Crystal Lynn (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("OBF PRE PRO"));

        add(cards, CardBuilder.create("201746")
                .name("Cyan Sin (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(2)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("cel")
                .path("Cathari"));

        add(cards, CardBuilder.create("201729")
                .name("Dafina Hanganu (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Constanza")
                .disciplines("for DOM OBL POT"));

        add(cards, CardBuilder.create("201747")
                .name("Damian (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Pittsburgh")
                .disciplines("for pre DOM OBL POT")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201639")
                .name("Daria (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani AUS OBF"));

        add(cards, CardBuilder.create("201583")
                .name("Dario Ziggler (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani pro tha FOR"));

        add(cards, CardBuilder.create("200338")
                .name("Desiree Narayan, Anarch Historian (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani cel for nec CHI"));

        add(cards, CardBuilder.create("201748")
                .name("Devorah (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("cel for pot PRE")
                .path("Cathari"));

        add(cards, CardBuilder.create("200341")
                .name("Dhita Choudhair (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus ANI CHI"));

        add(cards, CardBuilder.create("201584")
                .name("Doctor Morocco (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("cel obf pre PRO"));

        add(cards, CardBuilder.create("200356")
                .name("Domenic Giovanni (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec POT"));

        add(cards, CardBuilder.create("201544")
                .name("Donny Kowalczyk (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Pittsburgh")
                .disciplines("cel dom obf AUS"));

        add(cards, CardBuilder.create("200370")
                .name("Dorka (G6)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for san vic")
                .sterile());

        add(cards, CardBuilder.create("200371")
                .name("Dovey Ebfwe (G6)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ani for PRE SPI")
                .blackHand()
                .sterile());

        add(cards, CardBuilder.create("200382")
                .name("Dr. Oliver Genet (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot DOM NEC"));

        add(cards, CardBuilder.create("201546")
                .name("Dr. Stephen Norton (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus OBF"));

        add(cards, CardBuilder.create("201695")
                .name("D\u00f3nal O'Connor (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Dublin")
                .disciplines("CEL DOM POT"));

        add(cards, CardBuilder.create("201730")
                .name("Egidia Arr\u00fa (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("pro DOM OBL POT")
                .strength(2));

        add(cards, CardBuilder.create("201749")
                .name("El Monse\u00f1or (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("dom OBL")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("201585")
                .name("Elen Kamjian (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("CEL POT"));

        add(cards, CardBuilder.create("201586")
                .name("Elisha Tucker (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Pittsburgh")
                .disciplines("cel obf pro PRE"));

        add(cards, CardBuilder.create("201750")
                .name("Eulogio S\u00e1nchez de los Reyes (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("AUS DOM OBL THA")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("201627")
                .name("Evan Klein (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom pre OBF"));

        add(cards, CardBuilder.create("201587")
                .name("Farah Sarroub (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Detroit")
                .disciplines("aus obf CEL THA"));

        add(cards, CardBuilder.create("201588")
                .name("Faruq Abd al-Qadir (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("cel obf POT PRE PRO")
                .strength(2));

        add(cards, CardBuilder.create("201616")
                .name("Fiorenza Savona (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus for DOM PRE"));

        add(cards, CardBuilder.create("200469")
                .name("Flavia, Avenging Angel (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("CEL OBF QUI"));

        add(cards, CardBuilder.create("201547")
                .name("Fl\u00e1vio Gon\u00e7alves (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("S\u00e3o Paulo")
                .disciplines("aus for CEL PRE"));

        add(cards, CardBuilder.create("201751")
                .name("Fotini Katsikaris (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for pot AUS DOM OBF")
                .path("Cathari"));

        add(cards, CardBuilder.create("201696")
                .name("Fran\u00e7ois Villon (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Paris")
                .disciplines("ani obf pot AUS CEL PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201752")
                .name("Frau Sch\u00e4del (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus dom for OBL THA")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("200487")
                .name("Gabi (G6)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for SAN VIC")
                .sterile());

        add(cards, CardBuilder.create("201527")
                .name("Gabriel Tremblay (G6)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus pot pro")
                .stealth(-1));

        add(cards, CardBuilder.create("201718")
                .name("Gebeyehu Abdu (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("for AUS OBL"));

        add(cards, CardBuilder.create("201548")
                .name("Gelasia Fotiou (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("obf pre AUS DOM"));

        add(cards, CardBuilder.create("200512")
                .name("Ghede (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("FOR OBF POT PRE SER"));

        add(cards, CardBuilder.create("201617")
                .name("Gilbert Duane (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Miami")
                .disciplines("AUS DOM OBF"));

        add(cards, CardBuilder.create("201753")
                .name("Glissando (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("obf pre AUS CEL")
                .path("Cathari"));

        add(cards, CardBuilder.create("201712")
                .name("Gnaeus Aemilius Augustinus (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(9)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Lima")
                .disciplines("tha DOM OBL POT PRO"));

        add(cards, CardBuilder.create("201754")
                .name("Gostoso (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for obf pot PRE")
                .path("Cathari"));

        add(cards, CardBuilder.create("201755")
                .name("Gra\u017cyna \"Butcher\" Olesi\u0144ska (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("pro ANI THA")
                .path("Caine"));

        add(cards, CardBuilder.create("200537")
                .name("Greer Worder (G6)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("obt MYT"));

        add(cards, CardBuilder.create("201589")
                .name("Greg Mazouni (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf tha"));

        add(cards, CardBuilder.create("201522")
                .name("Grimgroth (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(10)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("for AUS DOM PRE THA")
                .bleed(3));

        add(cards, CardBuilder.create("200541")
                .name("Grotesque (G6)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("for pot vis")
                .nonUnique());

        add(cards, CardBuilder.create("201642")
                .name("Gwenllian Arwyn (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(9)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani dom for CEL POT PRE")
                .strength(2));

        add(cards, CardBuilder.create("200563")
                .name("Handsome Dan (G6)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus cel for pot vis"));

        add(cards, CardBuilder.create("201590")
                .name("Hanna Nokelainen (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani for pro"));

        add(cards, CardBuilder.create("200570")
                .name("Harlan Graves (G6)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("mel pre FOR"));

        add(cards, CardBuilder.create("201756")
                .name("Hekla \"Bonecrusher\" J\u00f3nasd\u00f3ttir (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("cel POT THA")
                .path("Caine"));

        add(cards, CardBuilder.create("201731")
                .name("Hel-Bl\u00e1 (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(9)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf AUS FOR OBL POT"));

        add(cards, CardBuilder.create("200585")
                .name("Helen Fairchild (G6)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("cel obf pre spi")
                .sterile());

        add(cards, CardBuilder.create("201591")
                .name("Hesha Ruhadze (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani aus obf PRE PRO"));

        add(cards, CardBuilder.create("200598")
                .name("Hillanvale (G6)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("obf FOR MEL"));

        add(cards, CardBuilder.create("201719")
                .name("Hiromitsu Asano (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for obl"));

        add(cards, CardBuilder.create("201720")
                .name("Holliday \"Burgundy\" Hall (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus FOR OBL"));

        add(cards, CardBuilder.create("201549")
                .name("Horace Radcliffe (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("obf ANI POT"));

        add(cards, CardBuilder.create("201550")
                .name("Horst von Br\u00fchl (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Mannheim")
                .disciplines("aus dom pre FOR"));

        add(cards, CardBuilder.create("201757")
                .name("Huldu, The Desecrator (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("obf tha AUS FOR OBL")
                .path("Death and the Soul")
                .bleed(2));

        add(cards, CardBuilder.create("200615")
                .name("Iago Castille (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ANI CHI FOR OBT")
                .intercept(1));

        add(cards, CardBuilder.create("200630")
                .name("Imanna (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("cel for pre OBF QUI"));

        add(cards, CardBuilder.create("201592")
                .name("Indira (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("PRO"));

        add(cards, CardBuilder.create("201551")
                .name("In\u00eas Trist\u00e3o (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Rio de Janeiro")
                .disciplines("aus dom pre THA"));

        add(cards, CardBuilder.create("201523")
                .name("Jacques Rouge (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Versailles")
                .disciplines("ani pot pre OBF"));

        add(cards, CardBuilder.create("201628")
                .name("Jason \"Son\" Newberry (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pre AUS DOM OBF")
                .bleed(2));
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200685")
                .name("Jean Lisle (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot FOR OBF THN"));

        add(cards, CardBuilder.create("201593")
                .name("Jenny Silver (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("obf PRE PRO"));

        add(cards, CardBuilder.create("201595")
                .name("Joaqu\u00edn de C\u00e1diz (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("for pro"));

        add(cards, CardBuilder.create("200725")
                .name("Josette (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot pre FOR OBF THN"));

        add(cards, CardBuilder.create("200728")
                .name("Jozz (G6)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(2)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec"));

        add(cards, CardBuilder.create("201758")
                .name("J\u00fcrgen, The Libertine (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Mannheim")
                .disciplines("obf AUS CEL PRE")
                .path("Cathari"));

        add(cards, CardBuilder.create("201596")
                .name("Kalinda (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("tha CEL OBF"));

        add(cards, CardBuilder.create("201759")
                .name("Kalyani, Agent of Doom (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obf pot ANI CEL THA")
                .path("Caine")
                .strength(2));

        add(cards, CardBuilder.create("201713")
                .name("Kamaluddin (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for pot DOM OBL"));

        add(cards, CardBuilder.create("201597")
                .name("Kamile Paukstys (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani for PRO")
                .bleed(2));

        add(cards, CardBuilder.create("201621")
                .name("Karl Schrekt (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(10)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.VOTES_2)
                .disciplines("AUS DOM FOR PRE THA")
                .intercept(1));

        add(cards, CardBuilder.create("200756")
                .name("Karmenita Yoryari (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Lisbon")
                .disciplines("ANI CHI DEM FOR"));

        add(cards, CardBuilder.create("201598")
                .name("Kasim Bayar (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("aus pot CEL OBF THA")
                .bleed(2));

        add(cards, CardBuilder.create("201604")
                .name("Kassandra Tassaki (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Thessaloniki")
                .disciplines("obf CEL THA"));

        add(cards, CardBuilder.create("201552")
                .name("Kathy Glens (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel tha PRE"));

        add(cards, CardBuilder.create("201659")
                .name("Keegan (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus cel ANI FOR PRO"));

        add(cards, CardBuilder.create("201599")
                .name("Khadija Al-Kindi (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("CEL OBF THA"));

        add(cards, CardBuilder.create("201760")
                .name("Khin Aye (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("dom for POT PRE")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("200781")
                .name("Khurshid (G6)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("AUS FOR NEC POT")
                .strength(3));

        add(cards, CardBuilder.create("201574")
                .name("Kuy\u00e9n (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Santiago")
                .disciplines("ANI PRO"));

        add(cards, CardBuilder.create("200801")
                .name("La Viuda Blanca (G6)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for obf AUS NEC"));

        add(cards, CardBuilder.create("201643")
                .name("Lady Scarlett Churchill (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for PRE"));

        add(cards, CardBuilder.create("200808")
                .name("Lailah (G6)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus VAL"));

        add(cards, CardBuilder.create("201553")
                .name("Larissa Moreira (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pot ANI OBF"));

        add(cards, CardBuilder.create("201554")
                .name("Lauren (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("201761")
                .name("Lawbringer (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ani pro")
                .path("Caine"));

        add(cards, CardBuilder.create("200828")
                .name("Legba (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Port-au-Prince")
                .disciplines("obf PRE SER THA"));

        add(cards, CardBuilder.create("201721")
                .name("Lenelle, Mambo of Birmingham (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus FOR OBL"));

        add(cards, CardBuilder.create("201555")
                .name("Lenny Burkhead (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("obf pot pre ANI")
                .bleed(2));

        add(cards, CardBuilder.create("201526")
                .name("Leumeah (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Canberra")
                .disciplines("cel for pot PRE"));

        add(cards, CardBuilder.create("201762")
                .name("Lika, The Purger (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("dom pot")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201556")
                .name("Lloyd Brooks (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus pot DOM THA"));

        add(cards, CardBuilder.create("201763")
                .name("Loyiso, The Ruthless (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ani POT")
                .path("Caine"));

        add(cards, CardBuilder.create("200888")
                .name("Lupo Giovanni (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom pot pre NEC"));

        add(cards, CardBuilder.create("200891")
                .name("Lydia, Grand Praetor (G6)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(9)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("dom pre AUS FOR POT TEM"));

        add(cards, CardBuilder.create("201764")
                .name("Lyyli Y\u00f6syd\u00e4n (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("dom for obl POT")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("200897")
                .name("Madeleine Giovanni (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(9)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("CEL DOM NEC POT PRO"));

        add(cards, CardBuilder.create("201557")
                .name("Madison (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("DOM FOR PRE"));

        add(cards, CardBuilder.create("201633")
                .name("Maila (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel AUS PRE"));

        add(cards, CardBuilder.create("200901")
                .name("Malachai (G6)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pot pre VIS"));

        add(cards, CardBuilder.create("200908")
                .name("Mambo Jeanne (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(9)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("FOR NEC OBF THN")
                .bleed(2));

        add(cards, CardBuilder.create("201600")
                .name("Marcel (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("obf pre pro"));

        add(cards, CardBuilder.create("201722")
                .name("Marchesa Liliana (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(9)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom ANI AUS FOR OBL")
                .bleed(2));

        add(cards, CardBuilder.create("201677")
                .name("Marialena (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani DOM PRO"));

        add(cards, CardBuilder.create("200928")
                .name("Marie-Pierre (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("for nec THN"));

        add(cards, CardBuilder.create("201601")
                .name("Martina Srnankova (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani FOR PRO"));

        add(cards, CardBuilder.create("200944")
                .name("Martino della Passaglia (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf DOM NEC POT"));

        add(cards, CardBuilder.create("201714")
                .name("Mar\u00eda del Toro (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Barcelona")
                .disciplines("DOM OBL POT"));

        add(cards, CardBuilder.create("201630")
                .name("Mason Ha (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel dom THA"));

        add(cards, CardBuilder.create("201602")
                .name("Massimiliano (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Belo Horizonte")
                .disciplines("pro ANI FOR")
                .strength(2));

        add(cards, CardBuilder.create("201558")
                .name("Massimo Falconi (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel pre"));

        add(cards, CardBuilder.create("201631")
                .name("Mateo Garc\u00eda (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(2)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("pre"));

        add(cards, CardBuilder.create("200959")
                .name("Mateusz Kazimirski, Biker of Blood (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("qui CEL"));

        add(cards, CardBuilder.create("200961")
                .name("Matthew (G6)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel AUS FOR OBE"));

        add(cards, CardBuilder.create("201559")
                .name("Meaghan (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf"));

        add(cards, CardBuilder.create("201603")
                .name("Melech (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pro OBF"));

        add(cards, CardBuilder.create("201644")
                .name("Mickey Wheeler (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani cel for pro"));

        add(cards, CardBuilder.create("200988")
                .name("Mikael Birkholm (G6)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for pot PRE TEM"));

        add(cards, CardBuilder.create("201605")
                .name("Milton Fox (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pre pro"));

        add(cards, CardBuilder.create("201560")
                .name("Min-seo (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel"));

        add(cards, CardBuilder.create("200997")
                .name("Missy Shillingford (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Pittsburgh")
                .disciplines("obf pre AUS SER"));

        add(cards, CardBuilder.create("200998")
                .name("Mister Schwartz (G6)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("for obf NEC THN"));

        add(cards, CardBuilder.create("201645")
                .name("Mithras (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(11)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("DOM FOR POT PRE THA")
                .bleed(3)
                .strength(2));

        add(cards, CardBuilder.create("201561")
                .name("Mkhokheli (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Cape Town")
                .disciplines("aus cel for PRE"));

        add(cards, CardBuilder.create("201723")
                .name("Monica Giovanni (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS FOR OBL"));

        add(cards, CardBuilder.create("201724")
                .name("Mora, the Death Seer (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani AUS FOR OBL")
                .bleed(2));

        add(cards, CardBuilder.create("201028")
                .name("Myrna Goldman (G6)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ANI DOM MYT OBT")
                .bleed(2));

        add(cards, CardBuilder.create("201784")
                .name("M\u00e1ddji, Mistress of Szlachtas (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("for ANI DOM PRO"));

        add(cards, CardBuilder.create("201765")
                .name("Nadezhda (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus obl")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("201031")
                .name("Nahum Enosh (G6)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(10)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pre AUS OBE OBF VAL")
                .bleed(2));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201562")
                .name("Naomi Stewart (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom FOR PRE"));

        add(cards, CardBuilder.create("201563")
                .name("Nassir (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus THA"));

        add(cards, CardBuilder.create("201606")
                .name("Nathan Turner (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani PRO"));

        add(cards, CardBuilder.create("201632")
                .name("Nathaniel Bordruff (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani DOM OBF POT"));

        add(cards, CardBuilder.create("201607")
                .name("Nayarana (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel THA"));

        add(cards, CardBuilder.create("201678")
                .name("Neserian (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("cel pro ANI DOM"));

        add(cards, CardBuilder.create("201564")
                .name("Nik Sikko (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre"));

        add(cards, CardBuilder.create("201705")
                .name("Nikolaus Vermeulen (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Brussels")
                .disciplines("for obf ANI POT"));

        add(cards, CardBuilder.create("201061")
                .name("Nitidas (G6)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ani dom myt obt pre"));

        add(cards, CardBuilder.create("201608")
                .name("Nonu Dis (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("for OBF PRE PRO")
                .bleed(2));

        add(cards, CardBuilder.create("201069")
                .name("Nuriel (G6)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("cel dom AUS FOR VAL"));

        add(cards, CardBuilder.create("201609")
                .name("Octane (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("CEL POT PRE"));

        add(cards, CardBuilder.create("201656")
                .name("Oluwafunmilayo (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Lagos")
                .disciplines("AUS CEL OBF THA"));

        add(cards, CardBuilder.create("201080")
                .name("Omer (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf CEL QUI"));

        add(cards, CardBuilder.create("201766")
                .name("Onkabetse, Arriviste (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(4)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for pot pre")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201565")
                .name("Oshri Dahan (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for pre"));

        add(cards, CardBuilder.create("201646")
                .name("Oskar Anasov (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot ANI OBF")
                .stealth(1));

        add(cards, CardBuilder.create("201767")
                .name("Osvaldo K\u00fchnemann (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for pot CEL PRE")
                .path("Cathari"));

        add(cards, CardBuilder.create("201726")
                .name("Parijat, the Dark Oracle (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS DOM FOR OBL"));

        add(cards, CardBuilder.create("201566")
                .name("Patrik S\u00f6derberg (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for tha AUS"));

        add(cards, CardBuilder.create("201727")
                .name("Peter St. John (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(2)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("obl"));

        add(cards, CardBuilder.create("201130")
                .name("Porphyry (G6)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("vis POT"));

        add(cards, CardBuilder.create("201682")
                .name("Prentis Derby (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(4)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani dom pro"));

        add(cards, CardBuilder.create("201768")
                .name("Przemys\u0142aw, War Beast (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel tha ANI PRO")
                .path("Caine"));

        add(cards, CardBuilder.create("201647")
                .name("Queen Anne (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(10)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("London")
                .disciplines("aus obf DOM FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201660")
                .name("Ragnar Nordstrom (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("cel pot ANI FOR PRO"));

        add(cards, CardBuilder.create("201769")
                .name("Rasha Tarabzouni (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obl pre DOM POT")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201610")
                .name("Rayne (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(2)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pot"));

        add(cards, CardBuilder.create("201648")
                .name("Regina Blake (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS PRE"));

        add(cards, CardBuilder.create("201770")
                .name("Rexton \"Savage\" Abernathy (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Geneva")
                .disciplines("cel DOM POT PRE")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201649")
                .name("Richard de Worde (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("tha ANI OBF POT"));

        add(cards, CardBuilder.create("201715")
                .name("Rinaldo Albizzi (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pre DOM OBL POT")
                .intercept(1));

        add(cards, CardBuilder.create("201732")
                .name("Roger de Camden (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(10)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Edinburgh")
                .disciplines("AUS FOR OBF OBL PRE"));

        add(cards, CardBuilder.create("201567")
                .name("Rosalina Cortez (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(3)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("THA"));

        add(cards, CardBuilder.create("201650")
                .name("Rose Abawi (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf pre"));

        add(cards, CardBuilder.create("201651")
                .name("Rowena (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani pot FOR PRO"));

        add(cards, CardBuilder.create("201611")
                .name("Ruslan Fedorenko (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(2)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pro"));

        add(cards, CardBuilder.create("201568")
                .name("Ryan (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obf pot"));

        add(cards, CardBuilder.create("201786")
                .name("Saankal\u00e1xt (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus ANI DOM PRO"));

        add(cards, CardBuilder.create("201658")
                .name("Saku Pihlajam\u00e4ki (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Helsinki")
                .disciplines("for pro CEL POT PRE"));

        add(cards, CardBuilder.create("201771")
                .name("Sakura, The Merciless (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus pot DOM OBL THA")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("201227")
                .name("Salvatore Giovanni (G6)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom NEC POT"));

        add(cards, CardBuilder.create("201233")
                .name("Sanjay Chakrabarti (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani CHI"));

        add(cards, CardBuilder.create("201253")
                .name("Scout Youngwood (G6)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("for qui MEL OBF PRE"));

        add(cards, CardBuilder.create("201266")
                .name("Serenna the White (G6)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(8)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani dem AUS FOR OBE"));

        add(cards, CardBuilder.create("201662")
                .name("Sergio Bueno (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Santo Domingo")
                .disciplines("aus pot OBF PRE PRO"));

        add(cards, CardBuilder.create("201772")
                .name("Serhat Gunde, Combat Junkie (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("for tha ANI OBF POT")
                .path("Caine"));

        add(cards, CardBuilder.create("201272")
                .name("Shahara al-Rashwa (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre OBF SER"));

        add(cards, CardBuilder.create("201274")
                .name("Shalmath (G6)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(10)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("POT PRE TEM"));

        add(cards, CardBuilder.create("201612")
                .name("Siarhei Levchenko (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pot CEL PRE"));

        add(cards, CardBuilder.create("201287")
                .name("Silas (G6)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus dom val FOR"));

        add(cards, CardBuilder.create("201652")
                .name("Sri Sansa (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus tha DOM"));

        add(cards, CardBuilder.create("201569")
                .name("Sully (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom obf"));

        add(cards, CardBuilder.create("201773")
                .name("Surapong (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(2)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("ani")
                .path("Caine"));

        add(cards, CardBuilder.create("201688")
                .name("Susie Kano (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(3)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("ani dom"));

        add(cards, CardBuilder.create("201774")
                .name("Suwira (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(2)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("pre")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201570")
                .name("Sybren van Oosten (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Rotterdam")
                .disciplines("dom tha FOR PRE"));

        add(cards, CardBuilder.create("201330")
                .name("Sylvie Helgon (G6)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus vic ANI PRE PRO SPI")
                .sterile());

        add(cards, CardBuilder.create("201571")
                .name("Tamoszius (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus CEL PRE"));

        add(cards, CardBuilder.create("201654")
                .name("Tegyrius, Vizier (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(10)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.VOTES_2)
                .disciplines("AUS CEL FOR PRE THA")
                .strength(2));

        add(cards, CardBuilder.create("201545")
                .name("The Dowager (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus pot ANI OBF"));

        add(cards, CardBuilder.create("201641")
                .name("The Guardian (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani cel pot"));

        add(cards, CardBuilder.create("200605")
                .name("The Horde (G6)")
                .type("Vampire")
                .clan("Baali")
                .capacity(3)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("dai obf pre")
                .infernal()
                .nonUnique());

        add(cards, CardBuilder.create("201411")
                .name("The unnamed (G6)")
                .type("Vampire")
                .clan("Baali")
                .capacity(10)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("CEL DAI OBF PRE PRO")
                .infernal());

        add(cards, CardBuilder.create("201613")
                .name("Theo Bell (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus dom CEL POT PRE")
                .strength(2));

        add(cards, CardBuilder.create("201728")
                .name("Tommaso Sforza (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom for AUS OBL THA"));

        add(cards, CardBuilder.create("201572")
                .name("Trevon Parker (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS DOM THA"));

        add(cards, CardBuilder.create("201653")
                .name("Valerius (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(9)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel pot DOM FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201614")
                .name("Valeriya Zinovieva (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Moscow")
                .disciplines("cel pre pro POT")
                .strength(2));

        add(cards, CardBuilder.create("201433")
                .name("Veejay Vinod (G6)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(3)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS"));
    }

    private static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201777")
                .name("Verrix, Naughty Boy (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel obf pro AUS PRE")
                .path("Cathari"));

        add(cards, CardBuilder.create("201437")
                .name("Vestgeir (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(10)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("ANI CHI FOR PRE THA")
                .bleed(2));

        add(cards, CardBuilder.create("201453")
                .name("Viri (G6)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("san vic")
                .sterile());

        add(cards, CardBuilder.create("201615")
                .name("Vivian VI (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Johannesburg")
                .disciplines("obf tha PRE PRO"));

        add(cards, CardBuilder.create("201776")
                .name("V\u011bnceslava, The Implacable (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(9)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Ostrava")
                .disciplines("cel DOM FOR POT PRE")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201594")
                .name("Warmaksan (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Algiers")
                .disciplines("cel obf THA"));

        add(cards, CardBuilder.create("201573")
                .name("Wauneka (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("ani aus obf POT"));

        add(cards, CardBuilder.create("201690")
                .name("Whisper (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("pro ANI DOM"));

        add(cards, CardBuilder.create("201471")
                .name("Winterlich (G6)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus dom for MYT OBT"));

        add(cards, CardBuilder.create("201472")
                .name("Wise Frog (G6)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel qui OBF"));

        add(cards, CardBuilder.create("201480")
                .name("Xeper, Sultan of Lepers (G6)")
                .type("Vampire")
                .clan("Baali")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani dai pro OBF PRE")
                .infernal());

        add(cards, CardBuilder.create("201778")
                .name("Ximena (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("obf pre")
                .path("Cathari"));

        add(cards, CardBuilder.create("201716")
                .name("Yewon Ong (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Singapore")
                .disciplines("for DOM OBL POT"));

        add(cards, CardBuilder.create("201779")
                .name("Yurena, The Boor (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(2)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("tha")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("201780")
                .name("Zbigniew, Hunter of Mekhet (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("aus dom tha OBL")
                .path("Death and the Soul"));

        add(cards, CardBuilder.create("201508")
                .name("Zizi (G6)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(3)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("san vic")
                .sterile());

        add(cards, CardBuilder.create("200021")
                .name("\u00c1gi (G6)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(6)
                .group(6)
                .sect(Sect.SABBAT)
                .disciplines("FOR SAN VIC")
                .sterile());

        add(cards, CardBuilder.create("201665")
                .name("\u00c1ngel Guerrero (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Ciudad Ju\u00e1rez")
                .disciplines("ANI DOM PRO"));

        add(cards, CardBuilder.create("201775")
                .name("\u00dcress\u00e9g (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Budapest")
                .disciplines("dom for CEL POT PRE")
                .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201787")
                .name("Addison Payne (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("obf pot DOM FOR PRE"));

        add(cards, CardBuilder.create("201788")
                .name("Aisling Sturbridge (G6)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel dom obf AUS THA"));

        add(cards, CardBuilder.create("201789")
                .name("Ar\u00edete (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .path("Caine")
                .disciplines("ANI CEL PRO THA")
                .path("Caine"));

        add(cards, CardBuilder.create("201793")
                .name("Carter Vanderweyden (G6)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pro AUS DOM OBF"));

        add(cards, CardBuilder.create("201795")
                .name("Durok (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("aus dom ANI CEL PRO"));

        add(cards, CardBuilder.create("201797")
                .name("Elie Sansaricq (G6)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(6)
                .sect(Sect.ANARCH)
                .disciplines("dom tha OBF PRE PRO"));

        add(cards, CardBuilder.create("201801")
                .name("Julia Sowinski (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("obl pot DOM"));

        add(cards, CardBuilder.create("201802")
                .name("Kaiser (G6)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(6)
                .sect(Sect.CAMARILLA)
                .disciplines("for pro ANI OBF POT"));

        add(cards, CardBuilder.create("201803")
                .name("Kali (G6)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani obf PRE"));

        add(cards, CardBuilder.create("201806")
                .name("Lu\u00edza (G6)")
                .type("Vampire")
                .clan("Hecata")
                .capacity(4)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("obl AUS"));

        add(cards, CardBuilder.create("201807")
                .name("Marcela (G6)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("S\u00e3o Jos\u00e9")
                .path("Caine")
                .disciplines("ANI CEL PRO")
                .path("Caine"));

        add(cards, CardBuilder.create("201808")
                .name("Maria Quit\u00e9ria (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(6)
                .sect(Sect.SABBAT)
                .path("Cathari")
                .disciplines("AUS CEL POT PRE")
                .path("Cathari"));

        add(cards, CardBuilder.create("201809")
                .name("Mel, a Guerreira Vibrante (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Campina Grande")
                .disciplines("CEL DOM POT PRE"));

        add(cards, CardBuilder.create("201814")
                .name("Rey, o Mentor (G6)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Juiz de Fora")
                .disciplines("CEL POT")
                .strength(2));

        add(cards, CardBuilder.create("201817")
                .name("Tereza Rossi (G6)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Curitiba")
                .path("Power and the Inner Voice")
                .disciplines("for DOM POT PRE")
                .path("Power and the Inner Voice")
                .strength(2));

        add(cards, CardBuilder.create("201818")
                .name("Tharmas (G6)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani dom OBL POT"));

        add(cards, CardBuilder.create("201819")
                .name("Thomas Arturo (G6)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(6)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel AUS PRE"));

        add(cards, CardBuilder.create("201823")
                .name("Vritra (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(6)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus ANI DOM PRO")
                .strength(2));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
