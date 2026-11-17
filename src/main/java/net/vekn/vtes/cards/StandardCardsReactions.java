package net.vekn.vtes.cards;

import java.util.Map;

/**
 * Registry helper for standard Reaction library cards.
 */
final class StandardCardsReactions {
    private StandardCardsReactions() {
    }

    /**
     * Registers standard Reaction cards into the provided map.
     *
     * @param cards the target map
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
        registerPart2(cards);
        registerPart3(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100005").name("Abandoning the Flesh").type("Combat / Reaction").disciplines("dem"));
        add(cards, CardBuilder.create("100092").name("Army of Apparitions").type("Reaction").disciplines("chi"));
        add(cards, CardBuilder.create("100118").name("Aversion").type("Reaction").disciplines("val cel").bloodCost(1));
        add(cards, CardBuilder.create("100122").name("Babble").type("Reaction").disciplines("dem"));
        add(cards, CardBuilder.create("102218").name("Bait and Switch").type("Reaction"));
        add(cards, CardBuilder.create("100132").name("Banner of Neutrality").type("Reaction"));
        add(cards, CardBuilder.create("100161").name("Bind the Night-Walker").type("Reaction"));
        add(cards, CardBuilder.create("100171").name("Black Sunrise").type("Reaction").disciplines("qui"));
        add(cards, CardBuilder.create("100189").name("Bliss").type("Combat / Reaction").disciplines("dom pre"));
        add(cards, CardBuilder.create("100224").name("Bloodstorm of Chorazin").type("Reaction").clan("Baali").burnOption());
        add(cards, CardBuilder.create("100272").name("Burnt Offerings").type("Reaction").disciplines("aus").bloodCost(1));
        add(cards, CardBuilder.create("100283").name("Camaraderie").type("Reaction").disciplines("san"));
        add(cards, CardBuilder.create("100293").name("Car Bomb").type("Reaction"));
        add(cards, CardBuilder.create("100295").name("Cardinal Sin: Failure of Mission").type("Reaction").bloodCost(2));
        add(cards, CardBuilder.create("100296").name("Cardinal Sin: Insubordination").type("Reaction"));
        add(cards, CardBuilder.create("100308").name("Cats' Guidance").type("Reaction").disciplines("ani"));
        add(cards, CardBuilder.create("100404").name("Conflict of Interests").type("Reaction"));
        add(cards, CardBuilder.create("100406").name("Confusion of the Eye").type("Reaction").disciplines("obf"));
        add(cards, CardBuilder.create("100417").name("Consume the Dead").type("Action / Reaction").clan("Nagaraja").burnOption());
        add(cards, CardBuilder.create("100432").name("Coterie Tactics").type("Reaction"));
        add(cards, CardBuilder.create("100437").name("Covincraft").type("Reaction").clan("Kiasyd"));
        add(cards, CardBuilder.create("100447").name("Crimson Fury").type("Combat / Reaction").disciplines("ani").bloodCost(1));
        add(cards, CardBuilder.create("100498").name("Darksight").type("Reaction").disciplines("obt").bloodCost(1));
        add(cards, CardBuilder.create("102219").name("Deep Ecology").type("Reaction").disciplines("ani for pro"));
        add(cards, CardBuilder.create("100518").name("Deflection").type("Reaction").disciplines("dom").bloodCost(1));
        add(cards, CardBuilder.create("100519").name("Delaying Tactics").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("100523").name("Denial of Aphrodite's Favor").type("Combat / Reaction").disciplines("dom for"));
        add(cards, CardBuilder.create("100532").name("Detect Authority").type("Reaction").disciplines("ani ser tha"));
        add(cards, CardBuilder.create("100534").name("Determine").type("Reaction").disciplines("viz").convictionCost(1));
        add(cards, CardBuilder.create("100542").name("Diabolic Lure").type("Reaction").disciplines("dai aus"));
        add(cards, CardBuilder.create("102353").name("Dogged Pursuit").type("Reaction").clan("Ravnos").disciplines("ani"));
        add(cards, CardBuilder.create("100578").name("Draba").type("Action / Reaction").disciplines("chi").bloodCost(1));
        add(cards, CardBuilder.create("100586").name("Dread Gaze").type("Reaction").disciplines("pre"));
        add(cards, CardBuilder.create("100598").name("Eagle's Sight").type("Reaction").disciplines("aus"));
        add(cards, CardBuilder.create("100599").name("Ears of the Hare").type("Reaction").disciplines("spi pro"));
        add(cards, CardBuilder.create("100610").name("Ecstasy").type("Reaction").disciplines("ser"));
        add(cards, CardBuilder.create("100618").name("Elder Intervention").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("100619").name("Elder Kindred Network").type("Reaction").clan("Ventrue"));
        add(cards, CardBuilder.create("100621").name("Elder Michaelis's Hold").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("100628").name("Eluding the Arms of Morpheus").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("100644").name("Enhanced Senses").type("Reaction").disciplines("aus"));
        add(cards, CardBuilder.create("100648").name("Ensconced").type("Action / Reaction").disciplines("vis"));
        add(cards, CardBuilder.create("102319").name("Ensnare a Beast").type("Reaction").disciplines("ani cel"));
        add(cards, CardBuilder.create("100668").name("Evil Eye").type("Combat / Reaction").disciplines("mal").bloodCost(1).burnOption());
        add(cards, CardBuilder.create("100675").name("Extortion").type("Reaction").disciplines("ser").bloodCost(1));
        add(cards, CardBuilder.create("100680").name("Eyes of Argus").type("Reaction").disciplines("aus"));
        add(cards, CardBuilder.create("100683").name("Eyes of the Beast").type("Reaction").disciplines("pro"));
        add(cards, CardBuilder.create("100684").name("Eyes of the Dead").type("Reaction").disciplines("nec"));
        add(cards, CardBuilder.create("100685").name("Eyes of the Night").type("Reaction").disciplines("obt"));
        add(cards, CardBuilder.create("102222").name("Eyes of the Wild").type("Reaction").clan("Gangrel"));
        add(cards, CardBuilder.create("100690").name("Faerie Wards").type("Reaction").disciplines("myt aus").bloodCost(2));
        add(cards, CardBuilder.create("100694").name("Falcon's Eye").type("Reaction").disciplines("spi ani"));
        add(cards, CardBuilder.create("100699").name("Familial Bond").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("100705").name("Fast Reaction").type("Reaction").disciplines("aus"));
        add(cards, CardBuilder.create("100706").name("Fata Amria").type("Combat / Reaction").disciplines("chi").bloodCost(1));
        add(cards, CardBuilder.create("100729").name("Fillip").type("Reaction"));
        add(cards, CardBuilder.create("100730").name("Final Loosening").type("Reaction").disciplines("aus dem for"));
        add(cards, CardBuilder.create("100755").name("Folderol").type("Reaction").disciplines("myt aus"));
        add(cards, CardBuilder.create("100757").name("Follow the Blood").type("Reaction"));
        add(cards, CardBuilder.create("100760").name("Forced Awakening").type("Reaction"));
        add(cards, CardBuilder.create("100762").name("Forced Vigilance").type("Reaction").disciplines("for").bloodCost(1));
        add(cards, CardBuilder.create("100778").name("Foul Blood").type("Reaction").disciplines("qui").bloodCost(1));
        add(cards, CardBuilder.create("100792").name("Friend of Mine").type("Reaction").disciplines("for nec obt").bloodCost(1));
        add(cards, CardBuilder.create("100797").name("Funeral Wake").type("Reaction").disciplines("nec").bloodCost(1));
        add(cards, CardBuilder.create("100815").name("Gestalt").type("Reaction").disciplines("san"));
        add(cards, CardBuilder.create("100835").name("Glare of Lies").type("Reaction").disciplines("aus obe"));
        add(cards, CardBuilder.create("100863").name("Guard Dogs").type("Reaction").disciplines("ani"));
        add(cards, CardBuilder.create("100868").name("Guardian Vigil").type("Reaction").disciplines("aus cel for"));
        add(cards, CardBuilder.create("100887").name("Hard Case").type("Reaction").disciplines("for").bloodCost(1));
        add(cards, CardBuilder.create("100920").name("Hide the Heart").type("Reaction").disciplines("val aus"));
        add(cards, CardBuilder.create("100948").name("Ignis Fatuus").type("Reaction").disciplines("chi").bloodCost(1));
        add(cards, CardBuilder.create("100957").name("Immaculate Vitae").type("Reaction").disciplines("qui").bloodCost(2));
        add(cards, CardBuilder.create("100995").name("Instinctive Reaction").type("Reaction").disciplines("ani"));
        add(cards, CardBuilder.create("100998").name("Internal Recursion").type("Reaction").disciplines("tem pre").bloodCost(1));
        add(cards, CardBuilder.create("101009").name("Iron Heart").type("Reaction").disciplines("pot pre").bloodCost(1));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101010").name("Irregular Protocol").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("101038").name("Keep it Simple").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("101049").name("Kindred Coercion").type("Reaction").disciplines("dom").bloodCost("X"));
        add(cards, CardBuilder.create("101058").name("King's Favor").type("Reaction").clan("Guruhi"));
        add(cards, CardBuilder.create("101088").name("Legacy of Power").type("Reaction").bloodCost(3));
        add(cards, CardBuilder.create("101093").name("Legwork").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("101126").name("Lost in Translation").type("Reaction").bloodCost(2));
        add(cards, CardBuilder.create("101130").name("Loyalist").type("Reaction").clan("Ventrue antitribu"));
        add(cards, CardBuilder.create("101156").name("Malkavian Rider Clause").type("Reaction").clan("Malkavian").bloodCost(1));
        add(cards, CardBuilder.create("101195").name("Melange").type("Reaction").disciplines("aus"));
        add(cards, CardBuilder.create("101201").name("Mental Maze").type("Reaction").disciplines("obf").bloodCost(1));
        add(cards, CardBuilder.create("101218").name("Ministry").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("101221").name("Minor Irritation").type("Reaction"));
        add(cards, CardBuilder.create("101227").name("Mistaken Identity").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("101259").name("My Enemy's Enemy").type("Reaction").disciplines("aus"));
        add(cards, CardBuilder.create("101274").name("Nest of Eagles").type("Reaction").clan("Banu Haqim"));
        add(cards, CardBuilder.create("101275").name("Netwar").type("Reaction").disciplines("aus chi dem"));
        add(cards, CardBuilder.create("102254").name("Night Terrors").type("Reaction").clan("Ravnos").disciplines("obf pre").bloodCost(1));
        add(cards, CardBuilder.create("101309").name("Obedience").type("Reaction").disciplines("dom"));
        add(cards, CardBuilder.create("101321").name("On the Qui Vive").type("Reaction"));
        add(cards, CardBuilder.create("102256").name("One With the Land").type("Reaction").clan("Tzimisce").disciplines("pro"));
        add(cards, CardBuilder.create("101322").name("Open Dossier").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("101325").name("Ophidian Gaze").type("Reaction").disciplines("pre ser"));
        add(cards, CardBuilder.create("102230").name("Organized Resistance").type("Reaction"));
        add(cards, CardBuilder.create("101343").name("Pack Tactics").type("Reaction").bloodCost(1));
        add(cards, CardBuilder.create("102231").name("Party Out Of Bounds").type("Reaction").disciplines("obf pre pro"));
        add(cards, CardBuilder.create("101374").name("Patrol").type("Reaction").disciplines("fli"));
        add(cards, CardBuilder.create("101381").name("Peacemaker").type("Reaction").disciplines("obe pre"));
        add(cards, CardBuilder.create("101406").name("Poison Pill").type("Reaction"));
        add(cards, CardBuilder.create("101413").name("Political Backlash").type("Reaction"));
        add(cards, CardBuilder.create("101428").name("Power of All").type("Reaction").bloodCost(2));
        add(cards, CardBuilder.create("101475").name("Precognition").type("Reaction").disciplines("aus"));
        add(cards, CardBuilder.create("101477").name("Predator's Communion").type("Reaction").disciplines("abo"));
        add(cards, CardBuilder.create("102214").name("Protected District").type("Reaction"));
        add(cards, CardBuilder.create("101501").name("Protection Racket").type("Reaction"));
        add(cards, CardBuilder.create("101506").name("Pseudo-Blindness").type("Reaction").disciplines("chi").bloodCost(1));
        add(cards, CardBuilder.create("101516").name("Pulling Strings").type("Reaction").disciplines("dom"));
        add(cards, CardBuilder.create("101521").name("Purification").type("Action / Reaction").disciplines("qui"));
        add(cards, CardBuilder.create("101531").name("Quicken Sight").type("Reaction").disciplines("aus cel"));
        add(cards, CardBuilder.create("101547").name("Rat's Warning").type("Reaction").disciplines("ani"));
        add(cards, CardBuilder.create("101559").name("Read the Winds").type("Reaction").disciplines("ani aus").bloodCost(1));
        add(cards, CardBuilder.create("101578").name("Redirection").type("Reaction").disciplines("dom"));
        add(cards, CardBuilder.create("101581").name("Reform Body").type("Combat / Reaction").disciplines("vic"));
        add(cards, CardBuilder.create("101623").name("Revelation of Despair").type("Reaction").disciplines("ser"));
        add(cards, CardBuilder.create("101633").name("Rewind Time").type("Reaction").disciplines("tem pre").bloodCost(2));
        add(cards, CardBuilder.create("101651").name("Rooftop Shadow").type("Reaction").disciplines("cel").bloodCost(1));
        add(cards, CardBuilder.create("101674").name("Salt of Thoth").type("Reaction").clan("Tremere").bloodCost(2));
        add(cards, CardBuilder.create("101683").name("Savannah Runner").type("Reaction").disciplines("cel"));
        add(cards, CardBuilder.create("101691").name("Scobax").type("Reaction").disciplines("str pre"));
        add(cards, CardBuilder.create("101701").name("Scry the Hearthstone").type("Reaction").disciplines("vis tha"));
        add(cards, CardBuilder.create("101706").name("Second Tradition: Domain").type("Reaction"));
        add(cards, CardBuilder.create("101717").name("Sense the Savage Way").type("Reaction").disciplines("ani"));
        add(cards, CardBuilder.create("102339").name("Sentry Signal").type("Reaction").disciplines("ani tha").bloodCost(1));
        add(cards, CardBuilder.create("101730").name("Set's Call").type("Reaction").disciplines("ser"));
        add(cards, CardBuilder.create("102294").name("Shadow Sentinel").type("Reaction").disciplines("obl"));
        add(cards, CardBuilder.create("101754").name("Shape Mastery").type("Combat / Reaction").disciplines("pro"));
        add(cards, CardBuilder.create("101758").name("Shattered Mirror").type("Reaction").disciplines("dem"));
        add(cards, CardBuilder.create("101766").name("Shilmulo Deception").type("Reaction").disciplines("chi"));
        add(cards, CardBuilder.create("101783").name("Sins of the Cauchemar").type("Reaction").disciplines("aus").bloodCost(1));
        add(cards, CardBuilder.create("101824").name("Sonar").type("Reaction").disciplines("pro"));
        add(cards, CardBuilder.create("101837").name("Sound of a Breaking Oath").type("Action / Reaction").disciplines("aus dom"));
        add(cards, CardBuilder.create("101840").name("Speak with Spirits").type("Reaction").disciplines("spi ani"));
        add(cards, CardBuilder.create("101850").name("Spirit's Touch").type("Reaction").disciplines("aus"));
        add(cards, CardBuilder.create("101864").name("Steadfastness").type("Reaction").disciplines("for"));
        add(cards, CardBuilder.create("101887").name("Strix").type("Reaction").disciplines("str").bloodCost(1).burnOption());
        add(cards, CardBuilder.create("101899").name("Summon Spirit Beast").type("Combat / Reaction").disciplines("spi ani").bloodCost("X"));
        add(cards, CardBuilder.create("101906").name("Supernatural Resistance").type("Combat / Reaction").burnOption());
        add(cards, CardBuilder.create("101909").name("Surprise Influence").type("Reaction"));
        add(cards, CardBuilder.create("101926").name("Tainted Vitae").type("Reaction").clan("Ministry").bloodCost(2));
        add(cards, CardBuilder.create("101929").name("Taking the Skin: Vulture").type("Reaction").disciplines("abo").bloodCost(1));
        add(cards, CardBuilder.create("101948").name("Telepathic Counter").type("Reaction").disciplines("aus"));
        add(cards, CardBuilder.create("101949").name("Telepathic Misdirection").type("Reaction").disciplines("aus").bloodCost(1));
        add(cards, CardBuilder.create("101959").name("Terra Incognita").type("Reaction"));
        add(cards, CardBuilder.create("100505").name("The Deadliest Sin").type("Reaction"));
        add(cards, CardBuilder.create("101233").name("The Mole").type("Reaction").disciplines("ani cel dom"));
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101307").name("The Oath").type("Combat / Reaction"));
        add(cards, CardBuilder.create("102216").name("The Warrens").type("Reaction").clan("Nosferatu").bloodCost(1));
        add(cards, CardBuilder.create("101967").name("Their Master's Voice").type("Reaction").clan("Tremere / Tremere antitribu"));
        add(cards, CardBuilder.create("101999").name("Touch of Pain").type("Reaction").disciplines("pot").bloodCost(1));
        add(cards, CardBuilder.create("102000").name("Tourette's Voice").type("Reaction").disciplines("mel aus"));
        add(cards, CardBuilder.create("102014").name("Treachery").type("Reaction").disciplines("pre"));
        add(cards, CardBuilder.create("102016").name("Treat the Sick Mind").type("Action / Reaction").disciplines("obe dem"));
        add(cards, CardBuilder.create("102284").name("Truth in Darkness").type("Reaction").disciplines("obl"));
        add(cards, CardBuilder.create("102043").name("Truth in Ink").type("Reaction"));
        add(cards, CardBuilder.create("102069").name("Undying Thirst").type("Reaction").clan("Baali").burnOption());
        add(cards, CardBuilder.create("102081").name("Unseen Hibernation").type("Reaction").disciplines("abo").bloodCost(1));
        add(cards, CardBuilder.create("102096").name("Veil of Silence").type("Reaction").disciplines("qui").bloodCost(1));
        add(cards, CardBuilder.create("102098").name("Veiled Sight").type("Reaction").disciplines("chi").bloodCost(2));
        add(cards, CardBuilder.create("102101").name("Vendetta").type("Reaction").clan("Brujah antitribu"));
        add(cards, CardBuilder.create("102105").name("Venetian Conference").type("Reaction").clan("Giovanni").bloodCost(1));
        add(cards, CardBuilder.create("102265").name("Visions of Zapathasura").type("Reaction").disciplines("obf pre").bloodCost(1));
        add(cards, CardBuilder.create("102129").name("Voice of Madness").type("Reaction").disciplines("dem").bloodCost(1));
        add(cards, CardBuilder.create("102130").name("Voices of the Castle").type("Reaction").disciplines("vis tha"));
        add(cards, CardBuilder.create("102137").name("Wake with Evening's Freshness").type("Reaction"));
        add(cards, CardBuilder.create("102154").name("Watch Commander").type("Reaction"));
        add(cards, CardBuilder.create("102186").name("Winged Second").type("Reaction").disciplines("fli"));
        add(cards, CardBuilder.create("102197").name("Wrong and Crosswise").type("Reaction").disciplines("dem").bloodCost(1));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
