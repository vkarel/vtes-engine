package net.vekn.vtes.cards;

import java.util.Map;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;

/**
 * Registry helper for standard Vampire crypt cards of Group 7.
 */
final class StandardCardsVampiresGroup7 {

    private StandardCardsVampiresGroup7() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201663")
                .name("Abaddon (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(8)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pot AUS DOM FOR"));

        add(cards, CardBuilder.create("200076")
                .name("Anarch Convert (ANY)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group("ANY")
                .sect(Sect.ANARCH));

        add(cards, CardBuilder.create("201666")
                .name("Aniel (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("for AUS DOM"));

        add(cards, CardBuilder.create("201781")
                .name("Barachiel (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(7)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani AUS DOM FOR"));

        add(cards, CardBuilder.create("201625")
                .name("Carmelita Neillson (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre AUS"));

        add(cards, CardBuilder.create("201668")
                .name("Castellan (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel dom AUS FOR"));

        add(cards, CardBuilder.create("201694")
                .name("Diana Iadanza (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(9)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("AUS CEL FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201782")
                .name("Djeneba (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(9)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf ANI AUS DOM FOR")
                .stealth(1));

        add(cards, CardBuilder.create("201670")
                .name("Doc Martina (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("for pre ANI OBF"));

        add(cards, CardBuilder.create("201671")
                .name("Dominica (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(3)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for"));

        add(cards, CardBuilder.create("201672")
                .name("Gathii (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obf ANI PRE"));

        add(cards, CardBuilder.create("201783")
                .name("Hafthor Thorsteinsson (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(7)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("pot ANI OBF PRE")
                .intercept(1));

        add(cards, CardBuilder.create("201697")
                .name("Ian Carfax (G7)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("for pro AUS DOM THA")
                .intercept(1));

        add(cards, CardBuilder.create("201673")
                .name("Ilonka (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(7)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("tha AUS DOM FOR"));

        add(cards, CardBuilder.create("201674")
                .name("Jean-Fran\u00e7ois (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("ani obf pre"));

        add(cards, CardBuilder.create("201698")
                .name("Juliet Parr (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(9)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("cel pot AUS DOM OBF"));

        add(cards, CardBuilder.create("201699")
                .name("Kazuki Hanabira (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(2)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("aus"));

        add(cards, CardBuilder.create("201629")
                .name("Kevin Jackson (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Chicago")
                .disciplines("DOM FOR PRE"));

        add(cards, CardBuilder.create("201675")
                .name("Luciano Carvalho (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("pre ANI OBF"));

        add(cards, CardBuilder.create("201700")
                .name("Lucinde, Alastor (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(10)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("obf pot tha DOM FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201676")
                .name("Malachi (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS DOM FOR"));

        add(cards, CardBuilder.create("201702")
                .name("Marcos Belegrad (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Bogota")
                .disciplines("ani AUS CEL PRE"));

        add(cards, CardBuilder.create("201703")
                .name("Modius (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Gary")
                .disciplines("obf AUS CEL PRE"));

        add(cards, CardBuilder.create("201704")
                .name("Molly MacDonald (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(10)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("ANI OBF POT PRO")
                .strength(2));

        add(cards, CardBuilder.create("201052")
                .name("New Blood (ANY)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(2)
                .group("ANY")
                .sect(Sect.SABBAT)
                .disciplines("san")
                .sterile());

        add(cards, CardBuilder.create("201785")
                .name("Noluthando (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("aus cel ANI OBF PRE"));

        add(cards, CardBuilder.create("201618")
                .name("Okulos (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani pot OBF"));

        add(cards, CardBuilder.create("201679")
                .name("Oleg Kaprizov (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obf pre"));

        add(cards, CardBuilder.create("201680")
                .name("Opikun (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(5)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom FOR"));

        add(cards, CardBuilder.create("201681")
                .name("Phaibun (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("ani OBF PRE"));

        add(cards, CardBuilder.create("201683")
                .name("Roberto Rivamonte (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("ANI OBF PRE"));

        add(cards, CardBuilder.create("201684")
                .name("Roy (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(2)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obf"));

        add(cards, CardBuilder.create("201685")
                .name("Sakhar (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom AUS FOR"));

        add(cards, CardBuilder.create("201686")
                .name("Seraphina (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(8)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel tha AUS DOM FOR"));

        add(cards, CardBuilder.create("201706")
                .name("Silvian Popescu (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("cel PRE"));

        add(cards, CardBuilder.create("201687")
                .name("Sreelekha (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("ANI FOR OBF PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201689")
                .name("Trung Chau Pham (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("ANI"));

        add(cards, CardBuilder.create("201707")
                .name("Valentina Osako (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(3)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("PRE"));

        add(cards, CardBuilder.create("201619")
                .name("Victoria Ash (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel dom PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201691")
                .name("Yael (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(4)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom for"));

        add(cards, CardBuilder.create("201692")
                .name("Zafira (G7)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obf PRE"));

        add(cards, CardBuilder.create("201790")
                .name("Bruxa Branca (G7)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(5)
                .group(7)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS FOR"));

        add(cards, CardBuilder.create("201792")
                .name("Caique (G7)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("dom"));

        add(cards, CardBuilder.create("201791")
                .name("Ca\u00e7ador de Raposas (G7)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(7)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Belo Horizonte")
                .path("Caine")
                .disciplines("ANI OBF THA")
                .path("Caine"));

        add(cards, CardBuilder.create("201794")
                .name("Dorinha, a Confusa (G7)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("obl"));

        add(cards, CardBuilder.create("201796")
                .name("Eduardo, o Or\u00e1culo Mascarado (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("AUS DOM FOR OBF"));

        add(cards, CardBuilder.create("201798")
                .name("Gianni D'Angelo (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("dom obf pot ANI"));

        add(cards, CardBuilder.create("201799")
                .name("Hellene Panhard (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("New York")
                .disciplines("AUS DOM FOR PRE"));

        add(cards, CardBuilder.create("201800")
                .name("Hope (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom"));

        add(cards, CardBuilder.create("201804")
                .name("Katherine Wiese (G7)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("CEL FOR POT PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201805")
                .name("Luana do Lago (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Bras\u00edlia")
                .disciplines("pot ANI OBF"));

        add(cards, CardBuilder.create("201810")
                .name("O Encourado (G7)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for ANI OBF POT"));

        add(cards, CardBuilder.create("201811")
                .name("O Grande Arquiteto (G7)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(7)
                .sect(Sect.SABBAT)
                .path("Cathari")
                .disciplines("CEL FOR PRE PRO")
                .path("Cathari"));

        add(cards, CardBuilder.create("201812")
                .name("Padraic Conroy (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(7)
                .sect(Sect.ANARCH)
                .disciplines("dom obf AUS"));

        add(cards, CardBuilder.create("201813")
                .name("Qadir al-Asmai (G7)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("aus pot CEL PRE"));

        add(cards, CardBuilder.create("201815")
                .name("Samira (G7)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel pre tha OBF"));

        add(cards, CardBuilder.create("201816")
                .name("Sydnelson (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(7)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("S\u00e3o Jo\u00e3o de Meriti")
                .disciplines("dom FOR PRE"));

        add(cards, CardBuilder.create("201820")
                .name("Torque (G7)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(7)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("New York")
                .disciplines("pre CEL POT"));

        add(cards, CardBuilder.create("201821")
                .name("Tubar\u00e3o (G7)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(7)
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .city("Recife")
                .disciplines("dom AUS OBF"));

        add(cards, CardBuilder.create("201822")
                .name("Valerie Duval (G7)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(7)
                .sect(Sect.CAMARILLA)
                .disciplines("DOM FOR POT PRE"));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
