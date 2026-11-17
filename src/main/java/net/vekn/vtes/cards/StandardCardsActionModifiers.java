package net.vekn.vtes.cards;

import java.util.Map;

/**
 * Registry helper for standard Action Modifier library cards.
 */
final class StandardCardsActionModifiers {
    private StandardCardsActionModifiers() {
    }

    /**
     * Registers standard Action Modifier cards into the provided map.
     *
     * @param cards the target map
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
        registerPart2(cards);
        registerPart3(cards);
        registerPart4(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102308").name("Absolute Tyranny").type("Action Modifier / Reaction").disciplines("pot pre").bloodCost(1));
        add(cards, CardBuilder.create("100016").name("Acheron Vortex").type("Action Modifier").clan("Harbinger of Skulls"));
        add(cards, CardBuilder.create("100022").name("Adhocracy").type("Action Modifier").disciplines("ani chi pot"));
        add(cards, CardBuilder.create("100031").name("Aire of Elation").type("Action Modifier").disciplines("pre").bloodCost(1));
        add(cards, CardBuilder.create("100034").name("Akunanse Kholo").type("Action Modifier / Reaction").clan("Akunanse"));
        add(cards, CardBuilder.create("100036").name("Alacrity").type("Action Modifier").disciplines("cel").bloodCost(2));
        add(cards, CardBuilder.create("102274").name("Amici Noctis").type("Action Modifier").clan("Lasombra"));
        add(cards, CardBuilder.create("100062").name("Ancestor's Insight").type("Action Modifier / Reaction").disciplines("aus"));
        add(cards, CardBuilder.create("100069").name("Animal Magnetism").type("Action Modifier").disciplines("ani obf"));
        add(cards, CardBuilder.create("100078").name("Approximation of Loyalty").type("Action Modifier").disciplines("pre").bloodCost(1));
        add(cards, CardBuilder.create("100102").name("As the Crow").type("Action Modifier").disciplines("fli"));
        add(cards, CardBuilder.create("100111").name("Aura Absorption").type("Action Modifier / Reaction").disciplines("myt aus"));
        add(cards, CardBuilder.create("100112").name("Aura of Invincibility").type("Action Modifier").bloodCost(1));
        add(cards, CardBuilder.create("100119").name("Awe").type("Action Modifier").disciplines("pre").bloodCost("X"));
        add(cards, CardBuilder.create("100144").name("Bear-Baiting").type("Action Modifier").bloodCost(1));
        add(cards, CardBuilder.create("100146").name("Beast Meld").type("Action Modifier").disciplines("ani pro").bloodCost(2));
        add(cards, CardBuilder.create("100157").name("Bewitching Oration").type("Action Modifier").disciplines("pre"));
        add(cards, CardBuilder.create("100174").name("Blade Clot").type("Action Modifier / Combat"));
        add(cards, CardBuilder.create("100177").name("Blanket of Night").type("Action Modifier").disciplines("obt").bloodCost(1));
        add(cards, CardBuilder.create("100193").name("Blood Awakening").type("Action Modifier / Reaction").disciplines("qui").bloodCost(1));
        add(cards, CardBuilder.create("100195").name("Blood Brother Ambush").type("Action Modifier").clan("Brujah antitribu").bloodCost(2));
        add(cards, CardBuilder.create("100236").name("Bonding").type("Action Modifier").disciplines("dom"));
        add(cards, CardBuilder.create("100249").name("Breath of Thanatos").type("Action Modifier / Combat").disciplines("nec").bloodCost(1));
        add(cards, CardBuilder.create("100251").name("Bribes").type("Action Modifier"));
        add(cards, CardBuilder.create("100270").name("Burning Touch").type("Action Modifier / Combat").disciplines("val tha"));
        add(cards, CardBuilder.create("100274").name("Business Pressure").type("Action Modifier").disciplines("pre"));
        add(cards, CardBuilder.create("100279").name("Call of the Hungry Dead").type("Action Modifier").disciplines("nec"));
        add(cards, CardBuilder.create("100323").name("Change of Target").type("Action Modifier"));
        add(cards, CardBuilder.create("100324").name("Changeling").type("Action Modifier").disciplines("vic"));
        add(cards, CardBuilder.create("100337").name("Cheval de Bataille").type("Action Modifier"));
        add(cards, CardBuilder.create("100350").name("Circumspect Revelation").type("Action Modifier"));
        add(cards, CardBuilder.create("100352").name("Claiming the Body").type("Action Modifier").disciplines("san").bloodCost(1));
        add(cards, CardBuilder.create("100354").name("Clan Loyalty").type("Action Modifier").bloodCost(1));
        add(cards, CardBuilder.create("100362").name("Cloak the Gathering").type("Action Modifier").disciplines("obf"));
        add(cards, CardBuilder.create("100364").name("Closed Session").type("Action Modifier"));
        add(cards, CardBuilder.create("100380").name("Command").type("Action Modifier").disciplines("dom"));
        add(cards, CardBuilder.create("100381").name("Command of the Beast").type("Action Modifier").disciplines("dom"));
        add(cards, CardBuilder.create("100401").name("Conditioning").type("Action Modifier").disciplines("dom").bloodCost(1));
        add(cards, CardBuilder.create("100405").name("Confusion").type("Action Modifier").disciplines("dem"));
        add(cards, CardBuilder.create("100412").name("Conscripted Statue").type("Action Modifier").disciplines("vis"));
        add(cards, CardBuilder.create("102288").name("Consign to Oblivion").type("Action Modifier").disciplines("obl").bloodCost(1));
        add(cards, CardBuilder.create("100433").name("Council of Seraphim").type("Action Modifier").burnOption());
        add(cards, CardBuilder.create("100446").name("CrimethInc.").type("Action Modifier").disciplines("pro qui tha"));
        add(cards, CardBuilder.create("100450").name("Crocodile's Tongue").type("Action Modifier").disciplines("aus"));
        add(cards, CardBuilder.create("100478").name("Cryptic Rider").type("Action Modifier").bloodCost(1));
        add(cards, CardBuilder.create("100492").name("Daring the Dawn").type("Action Modifier").disciplines("for"));
        add(cards, CardBuilder.create("100501").name("Dawn Operation").type("Action Modifier").disciplines("for"));
        add(cards, CardBuilder.create("100502").name("Day Operation").type("Action Modifier").disciplines("for").bloodCost(1));
        add(cards, CardBuilder.create("100513").name("Deed the Heart's Desire").type("Action Modifier").disciplines("qui").bloodCost(1));
        add(cards, CardBuilder.create("100524").name("Deny").type("Action Modifier / Combat").disciplines("dem"));
        add(cards, CardBuilder.create("100540").name("Devil-Channel: Throat").type("Action Modifier").disciplines("abo").bloodCost(1));
        add(cards, CardBuilder.create("100544").name("Din of the Damned").type("Action Modifier").clan("Harbinger of Skulls"));
        add(cards, CardBuilder.create("100547").name("Dirty Little Secrets").type("Action Modifier").clan("Nosferatu antitribu"));
        add(cards, CardBuilder.create("100550").name("Disarming Presence").type("Action Modifier").disciplines("pre"));
        add(cards, CardBuilder.create("100565").name("Divine Image").type("Action Modifier").disciplines("ser").bloodCost(1));
        add(cards, CardBuilder.create("100571").name("Domain of Evernight").type("Action Modifier").disciplines("tem obf"));
        add(cards, CardBuilder.create("102316").name("Dominant Personality").type("Action Modifier").disciplines("pot pre"));
        add(cards, CardBuilder.create("100584").name("Draught of the Soul").type("Action Modifier / Combat").disciplines("aus qui"));
        add(cards, CardBuilder.create("100595").name("Dusk Work").type("Action Modifier").burnOption());
        add(cards, CardBuilder.create("100600").name("Earth Control").type("Action Modifier").disciplines("pro").bloodCost(1));
        add(cards, CardBuilder.create("100608").name("Echo of Harmonies").type("Action Modifier").disciplines("mel pre").bloodCost(1));
        add(cards, CardBuilder.create("100613").name("Edge of the World").type("Action Modifier").clan("Guruhi"));
        add(cards, CardBuilder.create("100617").name("Elder Impersonation").type("Action Modifier").disciplines("obf").bloodCost(1));
        add(cards, CardBuilder.create("100638").name("Emissary").type("Action Modifier"));
        add(cards, CardBuilder.create("100639").name("Empowering the Puppet King").type("Action Modifier").disciplines("dom").bloodCost(1));
        add(cards, CardBuilder.create("102221").name("Enchanting Gaze").type("Action Modifier").disciplines("pre pro"));
        add(cards, CardBuilder.create("100645").name("Enkil Cog").type("Action Modifier"));
        add(cards, CardBuilder.create("100649").name("Ensemble").type("Action Modifier").clan("Daughter of Cacophony").bloodCost(1));
        add(cards, CardBuilder.create("100664").name("Esteem").type("Action Modifier"));
        add(cards, CardBuilder.create("100670").name("Excellent Thirst").type("Action Modifier"));
        add(cards, CardBuilder.create("100682").name("Eyes of Chaos").type("Action Modifier").disciplines("dem"));
        add(cards, CardBuilder.create("100686").name("Eyes of the Serpent").type("Action Modifier / Combat").disciplines("ser"));
        add(cards, CardBuilder.create("100687").name("Faceless Night").type("Action Modifier").disciplines("obf"));
        add(cards, CardBuilder.create("100689").name("Fae Contortion").type("Action Modifier / Combat").disciplines("myt obt"));
        add(cards, CardBuilder.create("100697").name("False Resonance").type("Action Modifier").disciplines("chi").bloodCost(1));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100707").name("Fata Morgana").type("Action Modifier").disciplines("chi").bloodCost(1));
        add(cards, CardBuilder.create("102321").name("Fever Pitch").type("Action Modifier").disciplines("for pre").bloodCost(1));
        add(cards, CardBuilder.create("100756").name("Follow the Alpha").type("Action Modifier").clan("Gangrel antitribu"));
        add(cards, CardBuilder.create("100758").name("Force of Personality").type("Action Modifier / Combat").disciplines("pre").bloodCost(1));
        add(cards, CardBuilder.create("102250").name("Forced Confessional").type("Action Modifier").clan("Salubri").disciplines("dom"));
        add(cards, CardBuilder.create("100761").name("Forced March").type("Action Modifier").disciplines("cel for"));
        add(cards, CardBuilder.create("100765").name("Foreshadowing Destruction").type("Action Modifier").disciplines("dom"));
        add(cards, CardBuilder.create("100767").name("Forger's Hammer").type("Action Modifier").disciplines("pot"));
        add(cards, CardBuilder.create("100769").name("Forgotten Labyrinth").type("Action Modifier").disciplines("obf").bloodCost(1));
        add(cards, CardBuilder.create("102223").name("Form of the Bat").type("Action Modifier / Reaction").disciplines("pro"));
        add(cards, CardBuilder.create("102224").name("Form of the Cobra").type("Action Modifier / Combat").disciplines("pro"));
        add(cards, CardBuilder.create("100773").name("Form of the Serpent").type("Action Modifier / Combat").disciplines("ser").bloodCost(1));
        add(cards, CardBuilder.create("100788").name("Freak Drive").type("Action Modifier").disciplines("for").bloodCost(1));
        add(cards, CardBuilder.create("100802").name("Gang Tactics").type("Action Modifier").clan("Nosferatu antitribu"));
        add(cards, CardBuilder.create("100820").name("Ghouled").type("Action Modifier").bloodCost(1));
        add(cards, CardBuilder.create("100825").name("Gift of Bellona").type("Action Modifier").disciplines("val aus"));
        add(cards, CardBuilder.create("100828").name("Gift of Sleep").type("Action Modifier / Reaction").disciplines("obe obf"));
        add(cards, CardBuilder.create("102325").name("Gifts From Hereafter").type("Action Modifier").disciplines("dom obl"));
        add(cards, CardBuilder.create("102355").name("Go-getter").type("Action Modifier").clan("Ravnos").disciplines("obf"));
        add(cards, CardBuilder.create("100874").name("Guruhi Kholo").type("Action Modifier / Reaction").clan("Guruhi"));
        add(cards, CardBuilder.create("100877").name("Hag's Wrinkles").type("Action Modifier").disciplines("thn obf"));
        add(cards, CardBuilder.create("100878").name("Hall of Hades' Court").type("Action Modifier / Reaction").disciplines("tem dom").bloodCost(1));
        add(cards, CardBuilder.create("100899").name("Hay Ride").type("Action Modifier").disciplines("san").bloodCost(1));
        add(cards, CardBuilder.create("100905").name("Heart's Desire").type("Action Modifier").disciplines("aus chi").bloodCost(1));
        add(cards, CardBuilder.create("102328").name("Hedonism").type("Action Modifier").disciplines("for pre"));
        add(cards, CardBuilder.create("100916").name("Hidden Lurker").type("Action Modifier").disciplines("obf"));
        add(cards, CardBuilder.create("100921").name("Hide the Mind").type("Action Modifier / Combat").disciplines("obf"));
        add(cards, CardBuilder.create("100924").name("High Aye").type("Action Modifier").burnOption());
        add(cards, CardBuilder.create("100927").name("High Orun").type("Action Modifier / Reaction").burnOption());
        add(cards, CardBuilder.create("100936").name("Horrific Countenance").type("Action Modifier").disciplines("pro").bloodCost(4));
        add(cards, CardBuilder.create("100947").name("I am Legion").type("Action Modifier").disciplines("dai obf").bloodCost(1));
        add(cards, CardBuilder.create("100950").name("Igoli's Loyalty").type("Action Modifier").clan("Ishtarri").bloodCost(1));
        add(cards, CardBuilder.create("100974").name("Inevitability of the Void").type("Action Modifier").disciplines("aus nec"));
        add(cards, CardBuilder.create("100987").name("Innocent Bystander").type("Action Modifier").clan("Ventrue antitribu"));
        add(cards, CardBuilder.create("100992").name("Inspire Greatness").type("Action Modifier").disciplines("pot pre").bloodCost(1));
        add(cards, CardBuilder.create("100994").name("Instantaneous Transformation").type("Action Modifier").disciplines("cel pro"));
        add(cards, CardBuilder.create("101001").name("Into Thin Air").type("Action Modifier").disciplines("obf"));
        add(cards, CardBuilder.create("102251").name("Invigorate").type("Action Modifier").disciplines("ani dom pro"));
        add(cards, CardBuilder.create("101008").name("Iron Glare").type("Action Modifier").disciplines("pot pre"));
        add(cards, CardBuilder.create("101011").name("Ishtarri Kholo").type("Action Modifier / Reaction").clan("Ishtarri"));
        add(cards, CardBuilder.create("101051").name("Kindred Manipulation").type("Action Modifier").clan("Ventrue antitribu").bloodCost(1));
        add(cards, CardBuilder.create("101064").name("Knotted Cord").type("Action Modifier / Reaction"));
        add(cards, CardBuilder.create("101075").name("Lay Low").type("Action Modifier / Combat").bloodCost(1));
        add(cards, CardBuilder.create("101098").name("Leverage").type("Action Modifier"));
        add(cards, CardBuilder.create("101116").name("Lobotomy").type("Action Modifier").disciplines("vic"));
        add(cards, CardBuilder.create("101122").name("Loose Cannon").type("Action Modifier").disciplines("dem tha vic").bloodCost(1));
        add(cards, CardBuilder.create("101125").name("Lost in Crowds").type("Action Modifier").disciplines("obf"));
        add(cards, CardBuilder.create("102273").name("Loup").type("Action Modifier").clan("Toreador"));
        add(cards, CardBuilder.create("101141").name("Madrigal").type("Action Modifier / Reaction").disciplines("mel pre"));
        add(cards, CardBuilder.create("102331").name("Magnetic Authority").type("Action Modifier").disciplines("dom pot"));
        add(cards, CardBuilder.create("101146").name("Make an Example").type("Action Modifier").clan("Guruhi"));
        add(cards, CardBuilder.create("101159").name("Malleable Visage").type("Action Modifier").disciplines("vic").bloodCost(1));
        add(cards, CardBuilder.create("101162").name("Mantle of the Moon").type("Action Modifier").clan("Ravnos").bloodCost(4));
        add(cards, CardBuilder.create("101169").name("Marked Path").type("Action Modifier").disciplines("obf"));
        add(cards, CardBuilder.create("101177").name("Masca").type("Action Modifier").disciplines("str obf").bloodCost(1));
        add(cards, CardBuilder.create("101179").name("Mask of a Thousand Faces").type("Action Modifier").disciplines("obf"));
        add(cards, CardBuilder.create("101186").name("Massassi's Honor").type("Action Modifier").clan("Osebo"));
        add(cards, CardBuilder.create("101199").name("Memory Rift").type("Action Modifier").disciplines("dem obf pre"));
        add(cards, CardBuilder.create("101216").name("Mind Tricks").type("Action Modifier").disciplines("dem").bloodCost(1));
        add(cards, CardBuilder.create("101214").name("Mind of the Wilds").type("Action Modifier").disciplines("ani aus"));
        add(cards, CardBuilder.create("101222").name("Mirror Image").type("Action Modifier / Combat").disciplines("chi").bloodCost(1));
        add(cards, CardBuilder.create("101223").name("Mirror Walk").type("Action Modifier").disciplines("tha"));
        add(cards, CardBuilder.create("101224").name("Mirror's Visage").type("Action Modifier").disciplines("chi").bloodCost(1));
        add(cards, CardBuilder.create("101230").name("Mob Rule").type("Action Modifier / Reaction"));
        add(cards, CardBuilder.create("101234").name("Mole's Tunneling").type("Action Modifier").disciplines("spi ani").bloodCost(1));
        add(cards, CardBuilder.create("101236").name("Momentary Delay").type("Action Modifier"));
        add(cards, CardBuilder.create("101239").name("Monkey Wrench").type("Action Modifier").bloodCost("X"));
        add(cards, CardBuilder.create("101245").name("Mouthpiece").type("Action Modifier").disciplines("dom"));
        add(cards, CardBuilder.create("101256").name("Murmur of the False Will").type("Action Modifier / Reaction").disciplines("dom"));
        add(cards, CardBuilder.create("101276").name("Neutral Guard").type("Action Modifier").disciplines("obe for").bloodCost(1));
        add(cards, CardBuilder.create("101282").name("Ni Dieu ni Ma\u00eetre").type("Action Modifier").disciplines("ani for vic"));
        add(cards, CardBuilder.create("101286").name("Nightshades").type("Action Modifier").disciplines("obt"));
        add(cards, CardBuilder.create("101290").name("No Confidence").type("Action Modifier"));
        add(cards, CardBuilder.create("101304").name("Notorious Brutality").type("Action Modifier").bloodCost(1));
        add(cards, CardBuilder.create("102255").name("Obedient Flesh").type("Action Modifier / Combat").disciplines("dom pro").bloodCost(1));
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101313").name("Occlusion").type("Action Modifier / Combat").disciplines("chi"));
        add(cards, CardBuilder.create("101318").name("Old Friends").type("Action Modifier").disciplines("obf").bloodCost(1));
        add(cards, CardBuilder.create("102278").name("Ominous Chorus").type("Action Modifier / Reaction").clan("Lasombra"));
        add(cards, CardBuilder.create("101332").name("Osebo Kholo").type("Action Modifier / Reaction").clan("Osebo"));
        add(cards, CardBuilder.create("102300").name("Paths in Two Worlds").type("Action Modifier").disciplines("obl"));
        add(cards, CardBuilder.create("101378").name("Patterns in the Chaos").type("Action Modifier").disciplines("dem"));
        add(cards, CardBuilder.create("101382").name("Penitent Resilience").type("Action Modifier / Combat").disciplines("for obe"));
        add(cards, CardBuilder.create("101386").name("Perfect Clarity").type("Action Modifier").disciplines("tha").bloodCost(2));
        add(cards, CardBuilder.create("101387").name("Perfect Paragon").type("Action Modifier").disciplines("pre").bloodCost(1));
        add(cards, CardBuilder.create("101389").name("Permanency").type("Action Modifier").disciplines("chi"));
        add(cards, CardBuilder.create("101397").name("Phantom Speaker").type("Action Modifier").disciplines("mel chi"));
        add(cards, CardBuilder.create("101402").name("Plasmic Form").type("Action Modifier / Combat").disciplines("vic").bloodCost(1));
        add(cards, CardBuilder.create("101405").name("Pocket Out of Time").type("Action Modifier").disciplines("tem obt"));
        add(cards, CardBuilder.create("101429").name("Power of One").type("Action Modifier").disciplines("obt pot pre").bloodCost(1));
        add(cards, CardBuilder.create("101478").name("Predator's Mastery").type("Action Modifier").disciplines("abo"));
        add(cards, CardBuilder.create("101479").name("Predator's Transformation").type("Action Modifier / Combat").disciplines("abo"));
        add(cards, CardBuilder.create("101490").name("Private Audience").type("Action Modifier"));
        add(cards, CardBuilder.create("101494").name("Promise of 1528").type("Action Modifier / Reaction").clan("Giovanni"));
        add(cards, CardBuilder.create("101496").name("Propaganda of the Deed").type("Action Modifier"));
        add(cards, CardBuilder.create("101503").name("Provision of the Silsila").type("Action Modifier / Reaction").clan("Banu Haqim"));
        add(cards, CardBuilder.create("101505").name("Psalm of the Damned").type("Action Modifier").disciplines("mal pre"));
        add(cards, CardBuilder.create("101511").name("Psychomachia").type("Action Modifier").disciplines("dai pre").bloodCost(1));
        add(cards, CardBuilder.create("101533").name("Quicksilver Contemplation").type("Action Modifier / Reaction").disciplines("aus tem").bloodCost(1));
        add(cards, CardBuilder.create("101540").name("Random Patterns").type("Action Modifier / Reaction").disciplines("aus dem"));
        add(cards, CardBuilder.create("101541").name("Rant!").type("Action Modifier"));
        add(cards, CardBuilder.create("101542").name("Rapid Change").type("Action Modifier / Combat").disciplines("pro").bloodCost(1));
        add(cards, CardBuilder.create("101565").name("Rebirth").type("Action Modifier"));
        add(cards, CardBuilder.create("101572").name("Recurring Contemplation").type("Action Modifier").disciplines("tem pre"));
        add(cards, CardBuilder.create("101573").name("Red Herring").type("Action Modifier").disciplines("chi").bloodCost(1));
        add(cards, CardBuilder.create("102337").name("Relentlessness").type("Action Modifier").disciplines("cel for").bloodCost(1));
        add(cards, CardBuilder.create("101606").name("Repulsion").type("Action Modifier").disciplines("obe pre"));
        add(cards, CardBuilder.create("101610").name("Resist Earth's Grasp").type("Action Modifier / Combat").disciplines("cel").bloodCost(1));
        add(cards, CardBuilder.create("101622").name("Revelation of Desire").type("Action Modifier").disciplines("ser"));
        add(cards, CardBuilder.create("102233").name("Revelation of the Serpent").type("Action Modifier").disciplines("pre pro"));
        add(cards, CardBuilder.create("101642").name("Ritual of the Bitter Rose").type("Action Modifier / Combat"));
        add(cards, CardBuilder.create("101673").name("Safe Passage").type("Action Modifier").disciplines("obe for"));
        add(cards, CardBuilder.create("101686").name("Scalpel Tongue").type("Action Modifier / Reaction").disciplines("cel pre").bloodCost(1));
        add(cards, CardBuilder.create("101692").name("Scorn of Adonis").type("Action Modifier").clan("Toreador"));
        add(cards, CardBuilder.create("101702").name("Scrying of Secrets").type("Action Modifier").disciplines("aus").bloodCost(1));
        add(cards, CardBuilder.create("101712").name("Seduction").type("Action Modifier").disciplines("dom"));
        add(cards, CardBuilder.create("102338").name("Seeds of Terror").type("Action Modifier").disciplines("obf pre").bloodCost(1));
        add(cards, CardBuilder.create("101718").name("Sense the Sin").type("Action Modifier / Reaction").disciplines("dai aus"));
        add(cards, CardBuilder.create("101724").name("Seraph's Second").type("Action Modifier"));
        add(cards, CardBuilder.create("101725").name("Serenading the Kami").type("Action Modifier").disciplines("tha").bloodCost(1));
        add(cards, CardBuilder.create("101736").name("Shadow Boxing").type("Action Modifier / Combat").disciplines("obf pot"));
        add(cards, CardBuilder.create("102280").name("Shadow Cast").type("Action Modifier").disciplines("obl"));
        add(cards, CardBuilder.create("102281").name("Shadow Cloak").type("Action Modifier").disciplines("obl"));
        add(cards, CardBuilder.create("101743").name("Shadow Play").type("Action Modifier").disciplines("obt").bloodCost(1));
        add(cards, CardBuilder.create("101764").name("Shell Game").type("Action Modifier").disciplines("san"));
        add(cards, CardBuilder.create("101773").name("Shroud Mastery").type("Action Modifier").disciplines("nec"));
        add(cards, CardBuilder.create("101774").name("Shroud of Absence").type("Action Modifier").disciplines("dom obt"));
        add(cards, CardBuilder.create("101775").name("Shroud of Night").type("Action Modifier").disciplines("obt"));
        add(cards, CardBuilder.create("101776").name("Shroudsight").type("Action Modifier").disciplines("nec"));
        add(cards, CardBuilder.create("101786").name("Siren's Lure").type("Action Modifier").disciplines("mel cel"));
        add(cards, CardBuilder.create("101794").name("Skin of the Chameleon").type("Action Modifier").disciplines("vis tha").bloodCost(1));
        add(cards, CardBuilder.create("101797").name("Slake the Thirst").type("Action Modifier / Combat").disciplines("san"));
        add(cards, CardBuilder.create("101804").name("Sleep Unseen").type("Action Modifier").disciplines("obf").bloodCost(1));
        add(cards, CardBuilder.create("101813").name("Smoke and Mirrors").type("Action Modifier").disciplines("chi obf obt"));
        add(cards, CardBuilder.create("101818").name("Soar").type("Action Modifier").disciplines("fli"));
        add(cards, CardBuilder.create("101836").name("Soul Stealing").type("Action Modifier / Combat").disciplines("nec"));
        add(cards, CardBuilder.create("101843").name("Spectral Divination").type("Action Modifier / Reaction").disciplines("nec").bloodCost(1));
        add(cards, CardBuilder.create("101854").name("Spoils of War").type("Action Modifier").clan("Brujah antitribu"));
        add(cards, CardBuilder.create("101857").name("Spying Mission").type("Action Modifier").disciplines("obf"));
        add(cards, CardBuilder.create("101858").name("Squirrel Balance").type("Action Modifier").disciplines("spi cel").bloodCost(1));
        add(cards, CardBuilder.create("101867").name("Stealth Ritus").type("Action Modifier").bloodCost(1));
        add(cards, CardBuilder.create("101870").name("Stiff Contempt").type("Action Modifier").clan("Samedi"));
        add(cards, CardBuilder.create("101875").name("Stone Travel").type("Action Modifier").disciplines("myt obt"));
        add(cards, CardBuilder.create("101880").name("Strange Day").type("Action Modifier").bloodCost(2));
        add(cards, CardBuilder.create("102282").name("Stygian Shroud").type("Action Modifier").disciplines("obl"));
        add(cards, CardBuilder.create("102341").name("Subversion").type("Action Modifier").disciplines("cel pre"));
        add(cards, CardBuilder.create("101894").name("Succulent Vitae").type("Action Modifier").disciplines("qui"));
        add(cards, CardBuilder.create("101907").name("Suppressing Fire").type("Action Modifier"));
        add(cards, CardBuilder.create("101913").name("Swallowed by the Night").type("Action Modifier / Combat").disciplines("obf"));
        add(cards, CardBuilder.create("102342").name("Swift Cover").type("Action Modifier / Combat").disciplines("cel obf"));
        add(cards, CardBuilder.create("101916").name("Swiftness of the Stag").type("Action Modifier / Combat").disciplines("spi cel"));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101925").name("Tainted Spring").type("Action Modifier").disciplines("ani").bloodCost(1));
        add(cards, CardBuilder.create("101928").name("Taking the Skin: Minion").type("Action Modifier / Combat").disciplines("abo"));
        add(cards, CardBuilder.create("101935").name("Tangle Atropos' Hand").type("Action Modifier").disciplines("tem pot").bloodCost(1));
        add(cards, CardBuilder.create("101951").name("Telepathic Vote Counting").type("Action Modifier").disciplines("aus"));
        add(cards, CardBuilder.create("101957").name("Tenebrous Form").type("Action Modifier").disciplines("obt").bloodCost(1));
        add(cards, CardBuilder.create("100097").name("The Art of Memory").type("Action Modifier"));
        add(cards, CardBuilder.create("100622").name("The Eldest Are Kholo").type("Action Modifier / Reaction").clan("Ravnos"));
        add(cards, CardBuilder.create("100849").name("The Grandest Trick").type("Action Modifier").clan("Kiasyd").bloodCost(2).burnOption());
        add(cards, CardBuilder.create("100873").name("The Guruhi Are the Land").type("Action Modifier").clan("Guruhi"));
        add(cards, CardBuilder.create("101062").name("The Kiss of Ra").type("Action Modifier").disciplines("for").bloodCost(3));
        add(cards, CardBuilder.create("101226").name("The Missing Voice").type("Action Modifier").disciplines("mel cel"));
        add(cards, CardBuilder.create("101575").name("The Red Question").type("Action Modifier").bloodCost(1).burnOption());
        add(cards, CardBuilder.create("101805").name("The Sleeping Mind").type("Action Modifier").disciplines("dom").bloodCost(1));
        add(cards, CardBuilder.create("101975").name("Those Who Endure Judge").type("Action Modifier").bloodCost(1));
        add(cards, CardBuilder.create("101978").name("Threats").type("Action Modifier").disciplines("dom"));
        add(cards, CardBuilder.create("101998").name("Touch of Clarity").type("Action Modifier / Reaction").disciplines("dem").bloodCost(1));
        add(cards, CardBuilder.create("102011").name("Transfusion").type("Action Modifier").disciplines("thn nec").bloodCost(1));
        add(cards, CardBuilder.create("102026").name("Trochomancy").type("Action Modifier").disciplines("aus nec"));
        add(cards, CardBuilder.create("102041").name("True Love's Face").type("Action Modifier").disciplines("obf pre"));
        add(cards, CardBuilder.create("102044").name("Truth of a Thousand Lies").type("Action Modifier").disciplines("ser").bloodCost(2));
        add(cards, CardBuilder.create("102058").name("Uncontrollable Rage").type("Action Modifier").disciplines("pro").bloodCost(2));
        add(cards, CardBuilder.create("102059").name("Uncontrolled Impulse").type("Action Modifier").clan("Ishtarri").bloodCost(1));
        add(cards, CardBuilder.create("102062").name("Under My Skin").type("Action Modifier").disciplines("thn obf").bloodCost(1));
        add(cards, CardBuilder.create("102064").name("Under the Skin").type("Action Modifier").disciplines("aus pre"));
        add(cards, CardBuilder.create("102070").name("Unexpected Coalition").type("Action Modifier / Reaction").clan("Brujah antitribu"));
        add(cards, CardBuilder.create("102073").name("Unholy Radiance").type("Action Modifier / Reaction").burnOption());
        add(cards, CardBuilder.create("102077").name("Unleash the Hounds").type("Action Modifier").disciplines("vis dom"));
        add(cards, CardBuilder.create("102263").name("Unleashing the Bestial Soul").type("Action Modifier").clan("Salubri").disciplines("dom").bloodCost(1));
        add(cards, CardBuilder.create("102346").name("Unthinkable Humiliation").type("Action Modifier").disciplines("pot pre"));
        add(cards, CardBuilder.create("102097").name("Veil the Legions").type("Action Modifier").disciplines("obf"));
        add(cards, CardBuilder.create("102100").name("Velvet Tongue").type("Action Modifier / Reaction").disciplines("ser"));
        add(cards, CardBuilder.create("102104").name("Venenation").type("Action Modifier").disciplines("ser").bloodCost(1));
        add(cards, CardBuilder.create("102124").name("Virtuosa").type("Action Modifier").disciplines("mel pre").bloodCost(3));
        add(cards, CardBuilder.create("102264").name("Visions of Gehenna").type("Action Modifier").clan("Ravnos").disciplines("pre"));
        add(cards, CardBuilder.create("102131").name("Voter Captivation").type("Action Modifier").disciplines("pre"));
        add(cards, CardBuilder.create("102138").name("Walk of Caine").type("Action Modifier").disciplines("san"));
        add(cards, CardBuilder.create("102140").name("Walk through Arcadia").type("Action Modifier").clan("Malkavian antitribu").bloodCost(1));
        add(cards, CardBuilder.create("102143").name("Wanderer's Counsel").type("Action Modifier / Reaction").clan("Akunanse"));
        add(cards, CardBuilder.create("102168").name("Weigh the Heart").type("Action Modifier").disciplines("aus ser"));
        add(cards, CardBuilder.create("102285").name("Where the Veil Thins").type("Action Modifier").disciplines("obl"));
        add(cards, CardBuilder.create("102183").name("Will-o'-the-Wisp").type("Action Modifier").disciplines("chi").bloodCost("X"));
        add(cards, CardBuilder.create("102204").name("Zapaderin").type("Action Modifier").clan("Ravnos").bloodCost(1));
        add(cards, CardBuilder.create("102205").name("Zephyr").type("Action Modifier").disciplines("cel"));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
